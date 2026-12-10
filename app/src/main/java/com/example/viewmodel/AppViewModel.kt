package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.ArmenianAiRepository
import com.example.ai.RolePlayFeedback
import com.example.data.ConversationLesson
import com.example.data.DailyPlanRecord
import com.example.data.DailyTaskBlueprint
import com.example.data.DifficultyLevel
import com.example.data.ExploreResource
import com.example.data.InteractiveQuestion
import com.example.data.LearningRepository
import com.example.data.LearningStatus
import com.example.data.LeitnerRating
import com.example.data.LeitnerScheduler
import com.example.data.QuizResultRecord
import com.example.data.TutorMessageRecord
import com.example.data.UserProfile
import com.example.data.VocabItem
import com.example.data.curriculum.ConversationCurriculum
import com.example.data.curriculum.ExploreCurriculum
import com.example.data.curriculum.GrammarCurriculum
import com.example.data.curriculum.ListeningAndTestsCurriculum
import com.example.data.curriculum.VocabularyCurriculum
import com.google.firebase.ai.type.content
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TAG = "AppViewModel"

sealed interface DataUiState<out T> {
    data object Loading : DataUiState<Nothing>
    data class Success<T>(val data: T) : DataUiState<T>
    data class Error(val message: String) : DataUiState<Nothing>
}

sealed interface AiCallState {
    data object Idle : AiCallState
    data object Loading : AiCallState
    data class Streaming(val text: String) : AiCallState
    data class Error(val message: String) : AiCallState
}

data class RolePlayUiState(
    val activeLessonId: String? = null,
    val turns: List<RolePlayTurn> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

data class RolePlayTurn(
    val isUser: Boolean,
    val armenian: String,
    val pronunciation: String = "",
    val translation: String = "",
    val feedback: RolePlayFeedback? = null
)

class AppViewModel(
    private val repository: LearningRepository,
    private val aiRepository: ArmenianAiRepository,
    val currentUserId: String,
    val userDisplayName: String
) : ViewModel() {

    val todayDateKey: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _aiTutorState = MutableStateFlow<AiCallState>(AiCallState.Idle)
    val aiTutorState: StateFlow<AiCallState> = _aiTutorState.asStateFlow()

    private val _rolePlayState = MutableStateFlow(RolePlayUiState())
    val rolePlayState: StateFlow<RolePlayUiState> = _rolePlayState.asStateFlow()

    private val _adaptiveQuestion = MutableStateFlow<InteractiveQuestion?>(null)
    val adaptiveQuestion: StateFlow<InteractiveQuestion?> = _adaptiveQuestion.asStateFlow()

    private val _isGeneratingQuestion = MutableStateFlow(false)
    val isGeneratingQuestion: StateFlow<Boolean> = _isGeneratingQuestion.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureUserProfile(currentUserId, userDisplayName)
                .onFailure { e ->
                    _statusBanner.value = "خطا در همگام‌سازی پروفایل: ${e.localizedMessage}"
                }
        }
    }

    val userProfile: StateFlow<DataUiState<UserProfile>> = repository.observeUserProfile(currentUserId)
        .map<UserProfile?, DataUiState<UserProfile>> { profile ->
            DataUiState.Success(
                profile ?: UserProfile(
                    id = currentUserId,
                    userId = currentUserId,
                    displayName = userDisplayName
                )
            )
        }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(DataUiState.Error((fsErr ?: error).message ?: "خطا در بارگذاری پروفایل"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val mergedVocabulary: StateFlow<DataUiState<List<VocabItem>>> = repository.observeVocabProgress(currentUserId)
        .map<List<VocabItem>, DataUiState<List<VocabItem>>> { remoteItems ->
            val remoteById = remoteItems.associateBy { it.id }
            val mergedPreloaded = VocabularyCurriculum.preloadedVocabulary.mapNotNull { base ->
                val override = remoteById[base.id]
                when {
                    override == null -> base
                    override.deleted -> null
                    else -> override
                }
            }
            val preloadedIds = VocabularyCurriculum.preloadedVocabulary.mapTo(HashSet()) { it.id }
            val customItems = remoteItems.filter { it.id !in preloadedIds && !it.deleted }
            DataUiState.Success(mergedPreloaded + customItems)
        }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(DataUiState.Error((fsErr ?: error).message ?: "خطا در بارگذاری واژگان"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val mergedResources: StateFlow<DataUiState<List<ExploreResource>>> = repository.observeResources(currentUserId)
        .map<List<ExploreResource>, DataUiState<List<ExploreResource>>> { remoteList ->
            val remoteById = remoteList.associateBy { it.id }
            val mergedPreloaded = ExploreCurriculum.preloadedResources.map { base ->
                remoteById[base.id] ?: base
            }
            val preloadedIds = ExploreCurriculum.preloadedResources.mapTo(HashSet()) { it.id }
            val customOnes = remoteList.filter { it.id !in preloadedIds }
            DataUiState.Success(mergedPreloaded + customOnes)
        }
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            emit(DataUiState.Error((fsErr ?: error).message ?: "خطا در بارگذاری منابع اکسپلور"))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DataUiState.Loading)

    val quizResults: StateFlow<List<QuizResultRecord>> = repository.observeQuizResults(currentUserId)
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing quiz results", fsErr ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val dailyPlan: StateFlow<DailyPlanRecord?> = repository.observeDailyPlan(currentUserId, todayDateKey)
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing daily plan", fsErr ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)

    val tutorMessages: StateFlow<List<TutorMessageRecord>> = repository.observeTutorMessages(currentUserId)
        .catch { error ->
            val fsErr = unwrapFirestoreError(error)
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "Error observing tutor messages", fsErr ?: error)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val recommendedDailyTasks: StateFlow<List<DailyTaskBlueprint>> = combine(
        userProfile,
        mergedVocabulary,
        quizResults
    ) { profileState, vocabState, quizzes ->
        val profile = (profileState as? DataUiState.Success)?.data
        val vocab = (vocabState as? DataUiState.Success)?.data.orEmpty()
        val nowMs = System.currentTimeMillis()
        val dueCount = vocab.count { LeitnerScheduler.isDue(it, nowMs) }
        val goal = profile?.dailyGoalMinutes ?: 35
        val scale = goal / 40.0
        val weakGrammar = GrammarCurriculum.lessons.firstOrNull {
            it.id !in (profile?.completedGrammarIds.orEmpty())
        }
        val recentMistakeTopic = quizzes.flatMap { it.mistakes }.firstOrNull()?.substringBefore("|")

        listOf(
            DailyTaskBlueprint(
                id = "task_leitner",
                title = "مرور جعبه لایتنر (${if (dueCount > 0) "$dueCount کارت آماده" else "کارت‌های روزانه"})",
                subtitle = "تثبیت لغات در حافظه بلندمدت با تکرار فاصله‌دار",
                suggestedMinutes = (10 * scale).toInt().coerceAtLeast(5),
                targetRoute = "leitner"
            ),
            DailyTaskBlueprint(
                id = "task_vocab",
                title = "یادگیری لغات جدید (${if (recentMistakeTopic != null) "مرور: $recentMistakeTopic" else "واژگان کاربردی"})",
                subtitle = "تمرین تلفظ فارسی و مثال‌های زندگی در ارمنستان",
                suggestedMinutes = (10 * scale).toInt().coerceAtLeast(5),
                targetRoute = "vocabulary"
            ),
            DailyTaskBlueprint(
                id = "task_grammar",
                title = "درس گرامر: ${weakGrammar?.title ?: "مرور حالت‌ها و فعل‌ها"}",
                subtitle = "مطالعه جدول صرف و پاسخ به آزمون کوتاه درس",
                suggestedMinutes = (10 * scale).toInt().coerceAtLeast(5),
                targetRoute = "grammar"
            ),
            DailyTaskBlueprint(
                id = "task_conversation",
                title = "تمرین مکالمه و نقش‌آفرینی",
                subtitle = "گفتگوی واقعی با مربی هوشمند درباره موقعیت‌های روزمره",
                suggestedMinutes = (5 * scale).toInt().coerceAtLeast(5),
                targetRoute = "conversation"
            ),
            DailyTaskBlueprint(
                id = "task_listening",
                title = "شنیداری و سایه‌گویی (Shadowing)",
                subtitle = "گوش دادن و تکرار عبارات استاندارد ارمنی شرقی",
                suggestedMinutes = (5 * scale).toInt().coerceAtLeast(5),
                targetRoute = "listening"
            )
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    fun clearBanner() {
        _statusBanner.value = null
    }

    // --- VOCABULARY & LEITNER ACTIONS ---
    fun addToLeitner(item: VocabItem) {
        viewModelScope.launch {
            val updated = item.copy(
                userId = currentUserId,
                inLeitner = true,
                leitnerBox = if (item.inLeitner) item.leitnerBox else 1,
                learningStatus = if (item.statusEnum == LearningStatus.NEW) LearningStatus.LEARNING.name else item.learningStatus,
                nextReviewEpochMs = if (item.nextReviewEpochMs == 0L) System.currentTimeMillis() else item.nextReviewEpochMs
            )
            repository.saveVocabItem(currentUserId, updated)
                .onSuccess { _statusBanner.value = "کلمه «${item.armenian}» به جعبه ۱ لایتنر اضافه شد." }
                .onFailure { _statusBanner.value = "خطا در افزودن به لایتنر: ${it.localizedMessage}" }
        }
    }

    fun reviewLeitnerCard(item: VocabItem, rating: LeitnerRating) {
        viewModelScope.launch {
            val updated = LeitnerScheduler.applyRating(item, rating, System.currentTimeMillis())
                .copy(userId = currentUserId)
            repository.saveVocabItem(currentUserId, updated)
                .onFailure { _statusBanner.value = "خطا در ثبت مرور: ${it.localizedMessage}" }
        }
    }

    fun toggleFavorite(item: VocabItem) {
        viewModelScope.launch {
            val updated = item.copy(userId = currentUserId, favorite = !item.favorite)
            repository.saveVocabItem(currentUserId, updated)
                .onFailure { _statusBanner.value = "خطا در تغییر علاقه‌مندی: ${it.localizedMessage}" }
        }
    }

    fun updateLearningStatus(item: VocabItem, status: LearningStatus) {
        viewModelScope.launch {
            val updated = item.copy(userId = currentUserId, learningStatus = status.name)
            repository.saveVocabItem(currentUserId, updated)
                .onFailure { _statusBanner.value = "خطا در تغییر وضعیت: ${it.localizedMessage}" }
        }
    }

    fun saveCustomOrEditedVocab(item: VocabItem) {
        viewModelScope.launch {
            val prepared = item.copy(userId = currentUserId)
            repository.saveVocabItem(currentUserId, prepared)
                .onSuccess { _statusBanner.value = "واژه «${item.armenian}» ذخیره شد." }
                .onFailure { _statusBanner.value = "خطا در ذخیره واژه: ${it.localizedMessage}" }
        }
    }

    fun deleteVocab(item: VocabItem) {
        viewModelScope.launch {
            repository.deleteVocabItem(currentUserId, item)
                .onSuccess { _statusBanner.value = "واژه حذف شد." }
                .onFailure { _statusBanner.value = "خطا در حذف واژه: ${it.localizedMessage}" }
        }
    }

    // --- GRAMMAR & CONVERSATION PROGRESS ---
    fun openLesson(lessonId: String, lessonTitle: String) {
        viewModelScope.launch {
            repository.updateLastLesson(currentUserId, lessonId, lessonTitle)
        }
    }

    fun completeGrammarLesson(lessonId: String) {
        val current = (userProfile.value as? DataUiState.Success)?.data?.completedGrammarIds.orEmpty()
        viewModelScope.launch {
            repository.markGrammarCompleted(currentUserId, lessonId, current)
                .onSuccess { _statusBanner.value = "درس گرامر با موفقیت تکمیل شد!" }
        }
    }

    fun completeConversationLesson(lessonId: String) {
        val current = (userProfile.value as? DataUiState.Success)?.data?.completedConversationIds.orEmpty()
        viewModelScope.launch {
            repository.markConversationCompleted(currentUserId, lessonId, current)
                .onSuccess { _statusBanner.value = "درس مکالمه در پیشرفت شما ثبت شد." }
        }
    }

    // --- EXPLORE RESOURCES ---
    fun toggleSaveResource(resource: ExploreResource) {
        viewModelScope.launch {
            val updated = resource.copy(userId = currentUserId, saved = !resource.saved)
            repository.saveResource(currentUserId, updated)
                .onFailure { _statusBanner.value = "خطا در ذخیره منبع: ${it.localizedMessage}" }
        }
    }

    fun updateResourceProgress(resource: ExploreResource, completed: Boolean, progressPercent: Int, note: String) {
        viewModelScope.launch {
            val updated = resource.copy(
                userId = currentUserId,
                completed = completed,
                progressPercent = progressPercent.coerceIn(0, 100),
                personalNote = note
            )
            repository.saveResource(currentUserId, updated)
                .onSuccess { _statusBanner.value = "پیشرفت و یادداشت منبع ذخیره شد." }
                .onFailure { _statusBanner.value = "خطا در ذخیره یادداشت: ${it.localizedMessage}" }
        }
    }

    fun addCustomResource(
        title: String,
        creator: String,
        level: DifficultyLevel,
        contentType: String,
        description: String,
        url: String
    ) {
        viewModelScope.launch {
            val res = ExploreResource(
                id = "custom_res_${System.currentTimeMillis()}",
                userId = currentUserId,
                title = title,
                creator = creator.ifBlank { "منبع شخصی" },
                level = level.code,
                contentType = contentType.ifBlank { "منبع دلخواه" },
                persianDescription = description.ifBlank { "منبع اضافه‌شده توسط کاربر" },
                duration = "",
                url = url,
                topics = listOf("شخصی"),
                saved = true,
                custom = true
            )
            repository.saveResource(currentUserId, res)
                .onSuccess { _statusBanner.value = "منبع جدید اضافه و ذخیره شد." }
                .onFailure { _statusBanner.value = "خطا در افزودن منبع: ${it.localizedMessage}" }
        }
    }

    // --- QUIZ & TESTS ---
    fun saveQuizAttempt(topic: String, exerciseType: String, total: Int, correct: Int, mistakes: List<String>) {
        val score = if (total > 0) (correct * 100) / total else 0
        viewModelScope.launch {
            val record = QuizResultRecord(
                userId = currentUserId,
                topic = topic,
                exerciseType = exerciseType,
                score = score,
                totalQuestions = total.coerceAtLeast(1),
                correctCount = correct,
                mistakes = mistakes
            )
            repository.saveQuizResult(currentUserId, record)
            if (mistakes.isNotEmpty()) {
                val existingWeak = (userProfile.value as? DataUiState.Success)?.data?.weakTopics.orEmpty()
                repository.updateWeakTopics(currentUserId, existingWeak + topic)
            }
        }
    }

    fun generateAiRevisionQuestion() {
        viewModelScope.launch {
            _isGeneratingQuestion.value = true
            try {
                val profile = (userProfile.value as? DataUiState.Success)?.data
                val level = DifficultyLevel.fromCode(profile?.currentLevel)
                val weakTopics = profile?.weakTopics.orEmpty()
                val recentMistakes = quizResults.value.flatMap { it.mistakes }
                val question = aiRepository.generateAdaptiveRevisionQuestion(level, weakTopics, recentMistakes)
                _adaptiveQuestion.value = question
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Failed to generate adaptive question", e)
                _statusBanner.value = "خطا در تولید سؤال هوشمند: ${e.localizedMessage}"
            } finally {
                _isGeneratingQuestion.value = false
            }
        }
    }

    fun clearAdaptiveQuestion() {
        _adaptiveQuestion.value = null
    }

    // --- DAILY PLAN & SETTINGS ---
    fun toggleDailyTask(task: DailyTaskBlueprint) {
        viewModelScope.launch {
            val profileGoal = (userProfile.value as? DataUiState.Success)?.data?.dailyGoalMinutes ?: 35
            val currentPlan = dailyPlan.value
            val currentTasks = currentPlan?.completedTaskIds.orEmpty()
            val alreadyDone = task.id in currentTasks
            val newTasks = if (alreadyDone) currentTasks - task.id else (currentTasks + task.id).distinct()
            val currentMins = currentPlan?.minutesCompleted ?: 0
            val newMins = if (alreadyDone) (currentMins - task.suggestedMinutes).coerceAtLeast(0)
            else currentMins + task.suggestedMinutes
            repository.saveDailyPlan(
                userId = currentUserId,
                dateKey = todayDateKey,
                goalMinutes = currentPlan?.goalMinutes ?: profileGoal,
                completedTaskIds = newTasks,
                minutesCompleted = newMins,
                notes = currentPlan?.notes.orEmpty()
            )
        }
    }

    fun saveDailyNotes(notes: String) {
        viewModelScope.launch {
            val profileGoal = (userProfile.value as? DataUiState.Success)?.data?.dailyGoalMinutes ?: 35
            val currentPlan = dailyPlan.value
            repository.saveDailyPlan(
                userId = currentUserId,
                dateKey = todayDateKey,
                goalMinutes = currentPlan?.goalMinutes ?: profileGoal,
                completedTaskIds = currentPlan?.completedTaskIds.orEmpty(),
                minutesCompleted = currentPlan?.minutesCompleted ?: 0,
                notes = notes
            ).onSuccess { _statusBanner.value = "یادداشت روزانه ذخیره شد." }
        }
    }

    fun updatePreferences(
        level: DifficultyLevel? = null,
        dailyGoalMinutes: Int? = null,
        darkThemeMode: String? = null,
        ttsSpeechRate: Double? = null
    ) {
        viewModelScope.launch {
            repository.updatePreferences(
                userId = currentUserId,
                currentLevel = level?.code,
                dailyGoalMinutes = dailyGoalMinutes,
                darkThemeMode = darkThemeMode,
                ttsSpeechRate = ttsSpeechRate
            ).onSuccess { _statusBanner.value = "تنظیمات ذخیره شد." }
                .onFailure { _statusBanner.value = "خطا در ذخیره تنظیمات: ${it.localizedMessage}" }
        }
    }

    // --- AI PERSONAL TUTOR ---
    fun sendTutorMessage(message: String) {
        val trimmed = message.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            repository.addTutorMessage(currentUserId, "user", trimmed, "tutor")
            _aiTutorState.value = AiCallState.Loading
            try {
                val profile = (userProfile.value as? DataUiState.Success)?.data
                val vocab = (mergedVocabulary.value as? DataUiState.Success)?.data.orEmpty()
                val knownWords = vocab.filter { it.statusEnum != LearningStatus.NEW }.map { "${it.armenian} (${it.persianMeaning})" }
                val recentMistakes = quizResults.value.flatMap { it.mistakes }
                val historyContents = tutorMessages.value.takeLast(12).map { msg ->
                    content(msg.role) { text(msg.text) }
                }

                var finalReply = ""
                aiRepository.streamTutorReply(
                    userMessage = trimmed,
                    learnerLevel = profile?.currentLevel ?: "A1",
                    completedGrammar = profile?.completedGrammarIds.orEmpty(),
                    weakTopics = profile?.weakTopics.orEmpty(),
                    recentMistakes = recentMistakes,
                    knownWordsSample = knownWords,
                    history = historyContents
                ).collect { accumulated ->
                    finalReply = accumulated
                    _aiTutorState.value = AiCallState.Streaming(accumulated)
                }

                if (finalReply.isNotBlank()) {
                    repository.addTutorMessage(currentUserId, "model", finalReply, "tutor")
                    _aiTutorState.value = AiCallState.Idle
                } else {
                    _aiTutorState.value = AiCallState.Error("مدل پاسخی برنگرداند.")
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Tutor chat timed out", e)
                _aiTutorState.value = AiCallState.Error("زمان پاسخگویی به پایان رسید. لطفاً دوباره تلاش کنید.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tutor chat failed", e)
                _aiTutorState.value = AiCallState.Error(e.localizedMessage ?: "خطا در ارتباط با معلم هوشمند")
            }
        }
    }

    fun clearTutorChat() {
        viewModelScope.launch {
            repository.clearTutorMessages(currentUserId)
            _aiTutorState.value = AiCallState.Idle
        }
    }

    // --- CONVERSATION AI ROLE-PLAY ---
    fun startRolePlay(lesson: ConversationLesson) {
        val firstLine = lesson.dialogue.firstOrNull()
        val initialTurns = if (firstLine != null) {
            listOf(
                RolePlayTurn(
                    isUser = false,
                    armenian = firstLine.armenian,
                    pronunciation = firstLine.persianPronunciation,
                    translation = firstLine.persianTranslation
                )
            )
        } else emptyList()
        _rolePlayState.value = RolePlayUiState(activeLessonId = lesson.id, turns = initialTurns)
    }

    fun sendRolePlayResponse(lesson: ConversationLesson, userInput: String) {
        val trimmed = userInput.trim()
        if (trimmed.isBlank()) return
        val currentTurns = _rolePlayState.value.turns
        val summary = currentTurns.takeLast(6).joinToString("\n") {
            if (it.isUser) "Student: ${it.armenian}" else "Partner: ${it.armenian}"
        }
        _rolePlayState.value = _rolePlayState.value.copy(
            turns = currentTurns + RolePlayTurn(isUser = true, armenian = trimmed),
            isLoading = true,
            errorMessage = null
        )
        viewModelScope.launch {
            try {
                val feedback = aiRepository.evaluateRolePlayTurn(lesson, summary, trimmed)
                val updatedUserTurn = RolePlayTurn(
                    isUser = true,
                    armenian = trimmed,
                    feedback = feedback
                )
                val partnerTurn = RolePlayTurn(
                    isUser = false,
                    armenian = feedback.partnerReplyArmenian,
                    pronunciation = feedback.partnerReplyPronunciation,
                    translation = feedback.partnerReplyTranslation
                )
                val baseTurns = _rolePlayState.value.turns.dropLast(1)
                _rolePlayState.value = _rolePlayState.value.copy(
                    turns = baseTurns + updatedUserTurn + partnerTurn,
                    isLoading = false
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Role-play timed out", e)
                _rolePlayState.value = _rolePlayState.value.copy(
                    isLoading = false,
                    errorMessage = "زمان پاسخ مکالمه تمام شد. دوباره تلاش کنید."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Role-play failed", e)
                _rolePlayState.value = _rolePlayState.value.copy(
                    isLoading = false,
                    errorMessage = e.localizedMessage ?: "خطا در ارزیابی پاسخ مکالمه"
                )
            }
        }
    }

    private fun unwrapFirestoreError(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    fun getInitialGrammarLessons() = GrammarCurriculum.lessons
    fun getInitialConversations() = ConversationCurriculum.lessons
    fun getInitialListening() = ListeningAndTestsCurriculum.listeningExercises
    fun getInitialTestQuestions() = ListeningAndTestsCurriculum.testQuestions
}
