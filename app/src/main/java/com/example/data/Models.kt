package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

enum class DifficultyLevel(val code: String, val persianLabel: String) {
    A1("A1", "مبتدی (A1)"),
    A2("A2", "مقدماتی رو به متوسط (A2)"),
    B1("B1", "متوسط (B1)"),
    B2("B2", "فوق‌متوسط (B2)");

    companion object {
        fun fromCode(raw: String?): DifficultyLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: A1
    }
}

enum class LearningStatus(val persianLabel: String) {
    NEW("جدید"),
    LEARNING("در حال یادگیری"),
    REVIEW("مرور"),
    MASTERED("تسلط کامل");

    companion object {
        fun fromName(raw: String?): LearningStatus =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: NEW
    }
}

enum class VocabCategory(val persianTitle: String) {
    GREETINGS("کلمات پایه و احوالپرسی"),
    NUMBERS("اعداد و مقادیر"),
    TIME_DATES("روزها، ماه‌ها، تاریخ و زمان"),
    FAMILY("خانواده و روابط"),
    FOOD_DRINKS("غذا و نوشیدنی"),
    FRUITS_VEGETABLES("میوه‌ها و سبزیجات"),
    MEAT_BUTCHER("گوشت و قصابی"),
    SHOPPING_PRICES("خرید و قیمت‌ها"),
    WORK_PROFESSIONS("کار و مشاغل"),
    TRANSPORTATION("حمل‌ونقل"),
    HOUSE_RENTING("خانه و اجاره"),
    HEALTH_BODY("سلامت و بدن"),
    EMOTIONS_PERSONALITY("احساسات و شخصیت"),
    ADJECTIVES_OPPOSITES("صفت‌ها و متضادها"),
    ADVERBS_EXPRESSIONS("قیدها و اصطلاحات رایج"),
    QUESTION_WORDS("کلمات پرسشی"),
    VERBS("فعل‌های پرکاربرد"),
    DIRECTIONS_LOCATIONS("جهت‌ها و مکان‌ها"),
    DAILY_LIFE_ARMENIA("زندگی روزمره در ارمنستان");

    companion object {
        fun fromName(raw: String?): VocabCategory =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: GREETINGS
    }
}

@Keep
@IgnoreExtraProperties
data class VocabItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val armenian: String = "",
    val persianPronunciation: String = "",
    val persianMeaning: String = "",
    val englishMeaning: String = "",
    val partOfSpeech: String = "",
    val category: String = VocabCategory.GREETINGS.name,
    val exampleArmenian: String = "",
    val examplePronunciation: String = "",
    val exampleTranslation: String = "",
    val difficulty: String = DifficultyLevel.A1.name,
    val learningStatus: String = LearningStatus.NEW.name,
    val inLeitner: Boolean = false,
    val leitnerBox: Int = 1,
    val nextReviewEpochMs: Long = 0L,
    val lastReviewEpochMs: Long = 0L,
    val favorite: Boolean = false,
    val custom: Boolean = false,
    val deleted: Boolean = false,
    val customListName: String = "",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
) {
    val categoryEnum: VocabCategory get() = VocabCategory.fromName(category)
    val difficultyEnum: DifficultyLevel get() = DifficultyLevel.fromCode(difficulty)
    val statusEnum: LearningStatus get() = LearningStatus.fromName(learningStatus)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "armenian" to armenian.take(120),
        "persianPronunciation" to persianPronunciation.take(200),
        "persianMeaning" to persianMeaning.take(200),
        "englishMeaning" to englishMeaning.take(200),
        "partOfSpeech" to partOfSpeech.take(50),
        "category" to category.take(80),
        "exampleArmenian" to exampleArmenian.take(300),
        "examplePronunciation" to examplePronunciation.take(300),
        "exampleTranslation" to exampleTranslation.take(300),
        "difficulty" to difficulty.take(10),
        "learningStatus" to learningStatus.take(30),
        "inLeitner" to inLeitner,
        "leitnerBox" to leitnerBox.coerceIn(1, 5),
        "nextReviewEpochMs" to nextReviewEpochMs.coerceAtLeast(0L),
        "lastReviewEpochMs" to lastReviewEpochMs.coerceAtLeast(0L),
        "favorite" to favorite,
        "custom" to custom,
        "deleted" to deleted,
        "customListName" to customListName.take(80),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "armenian" to armenian.take(120),
        "persianPronunciation" to persianPronunciation.take(200),
        "persianMeaning" to persianMeaning.take(200),
        "englishMeaning" to englishMeaning.take(200),
        "partOfSpeech" to partOfSpeech.take(50),
        "category" to category.take(80),
        "exampleArmenian" to exampleArmenian.take(300),
        "examplePronunciation" to examplePronunciation.take(300),
        "exampleTranslation" to exampleTranslation.take(300),
        "difficulty" to difficulty.take(10),
        "learningStatus" to learningStatus.take(30),
        "inLeitner" to inLeitner,
        "leitnerBox" to leitnerBox.coerceIn(1, 5),
        "nextReviewEpochMs" to nextReviewEpochMs.coerceAtLeast(0L),
        "lastReviewEpochMs" to lastReviewEpochMs.coerceAtLeast(0L),
        "favorite" to favorite,
        "deleted" to deleted,
        "customListName" to customListName.take(80),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

enum class LeitnerRating(val persianLabel: String, val description: String) {
    FORGOT("فراموش کردم", "بازگشت به جعبه ۱ (مرور روزانه)"),
    DIFFICULT("سخت بود", "یک جعبه به عقب یا ماندن در جعبه فعلی"),
    REMEMBERED("یادم بود", "انتقال به جعبه بعدی"),
    EASY("آسان بود", "انتقال به جعبه بعدی و علامت یادگیری مطمئن")
}

object LeitnerScheduler {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun intervalDaysForBox(box: Int): Int = when (box.coerceIn(1, 5)) {
        1 -> 1
        2 -> 2
        3 -> 4
        4 -> 7
        else -> 14
    }

    fun applyRating(item: VocabItem, rating: LeitnerRating, nowMs: Long): VocabItem {
        val currentBox = item.leitnerBox.coerceIn(1, 5)
        val newBox = when (rating) {
            LeitnerRating.FORGOT -> 1
            LeitnerRating.DIFFICULT -> if (currentBox > 1) currentBox - 1 else 1
            LeitnerRating.REMEMBERED -> (currentBox + 1).coerceAtMost(5)
            LeitnerRating.EASY -> (currentBox + 1).coerceAtMost(5)
        }
        val newStatus = when {
            rating == LeitnerRating.FORGOT -> LearningStatus.LEARNING.name
            rating == LeitnerRating.EASY && newBox >= 4 -> LearningStatus.MASTERED.name
            newBox >= 2 -> LearningStatus.REVIEW.name
            else -> LearningStatus.LEARNING.name
        }
        val nextReview = nowMs + intervalDaysForBox(newBox) * DAY_MS
        return item.copy(
            inLeitner = true,
            leitnerBox = newBox,
            learningStatus = newStatus,
            lastReviewEpochMs = nowMs,
            nextReviewEpochMs = nextReview
        )
    }

    fun isDue(item: VocabItem, nowMs: Long): Boolean =
        item.inLeitner && !item.deleted && (item.nextReviewEpochMs == 0L || item.nextReviewEpochMs <= nowMs)
}

enum class GrammarGroup(val persianTitle: String) {
    FOUNDATIONS("پایه و الفبا"),
    SENTENCE_CONSTRUCTION("ساختار جمله"),
    PRONOUNS_CASES("ضمیرها و حالت‌های اسمی"),
    VERBS("فعل‌ها و زمان‌ها")
}

data class GrammarTableRow(
    val label: String,
    val armenian: String,
    val persianPronunciation: String,
    val persianMeaning: String
)

data class GrammarTable(
    val title: String,
    val rows: List<GrammarTableRow>
)

data class GrammarExample(
    val armenian: String,
    val persianPronunciation: String,
    val persianTranslation: String,
    val note: String = ""
)

data class GrammarMistake(
    val wrongArmenian: String,
    val wrongPronunciation: String,
    val correctArmenian: String,
    val correctPronunciation: String,
    val persianExplanation: String
)

data class GrammarQuestion(
    val id: String,
    val promptPersian: String,
    val armenianContext: String = "",
    val armenianContextPronunciation: String = "",
    val options: List<GrammarExample>,
    val correctIndex: Int,
    val explanationPersian: String
)

data class GrammarLesson(
    val id: String,
    val title: String,
    val group: GrammarGroup,
    val level: DifficultyLevel,
    val explanationPersian: String,
    val tables: List<GrammarTable>,
    val examples: List<GrammarExample>,
    val commonMistakes: List<GrammarMistake>,
    val quizQuestions: List<GrammarQuestion>
)

enum class ConversationCategory(val persianTitle: String) {
    INTRODUCING_YOURSELF("معرفی خود"),
    MEETING_NEW_PEOPLE("آشنایی با افراد جدید"),
    MAKING_FRIENDS("دوست‌یابی"),
    SHOPPING("خرید در فروشگاه"),
    FRUIT_SHOP_WORK("کار در میوه‌فروشی"),
    TALKING_TO_CUSTOMERS("صحبت با مشتریان"),
    VISITING_BUTCHER("مراجعه به قصابی"),
    ORDERING_FOOD("سفارش غذا"),
    TAKING_TAXI("تاکسی گرفتن"),
    PUBLIC_TRANSPORT("حمل‌ونقل عمومی"),
    RENTING_APARTMENT("اجاره آپارتمان"),
    TALKING_TO_LANDLORD("گفتگو با صاحب‌خانه"),
    GOING_TO_BANK("مراجعه به بانک"),
    VISITING_DOCTOR("مراجعه به پزشک"),
    ASKING_DIRECTIONS("پرسیدن آدرس"),
    TALKING_TO_COLLEAGUES("صحبت با همکاران"),
    MAKING_APPOINTMENTS("تعیین وقت ملاقات"),
    EVERYDAY_SOCIAL("مکالمات روزمره اجتماعی")
}

data class DialogueLine(
    val speaker: String,
    val armenian: String,
    val persianPronunciation: String,
    val persianTranslation: String
)

data class ConversationLesson(
    val id: String,
    val title: String,
    val category: ConversationCategory,
    val level: DifficultyLevel,
    val scenarioPersian: String,
    val dialogue: List<DialogueLine>,
    val keyVocabulary: List<GrammarExample>,
    val usefulExpressions: List<GrammarExample>,
    val rolePlayContext: String
)

data class ListeningExercise(
    val id: String,
    val title: String,
    val typeLabel: String,
    val level: DifficultyLevel,
    val armenian: String,
    val persianPronunciation: String,
    val persianTranslation: String,
    val tipPersian: String
)

enum class ExerciseType(val persianTitle: String) {
    MULTIPLE_CHOICE("چندگزینه‌ای"),
    FILL_IN_BLANK("جای خالی"),
    PERSIAN_TO_ARMENIAN("ترجمه فارسی به ارمنی"),
    ARMENIAN_TO_PERSIAN("ترجمه ارمنی به فارسی"),
    ARRANGE_WORDS("مرتب‌سازی کلمات جمله"),
    MATCH_OPPOSITES("تطبیق متضادها"),
    MATCH_MEANINGS("تطبیق لغت و معنی"),
    VERB_CONJUGATION("صرف فعل"),
    LISTENING_COMPREHENSION("درک شنیداری"),
    CONVERSATION_ROLE_PLAY("پاسخ در مکالمه")
}

data class InteractiveQuestion(
    val id: String,
    val type: ExerciseType,
    val topic: String,
    val promptPersian: String,
    val armenianPrompt: String = "",
    val armenianPromptPronunciation: String = "",
    val options: List<GrammarExample> = emptyList(),
    val correctOptionIndex: Int = 0,
    val expectedArmenianAnswer: String = "",
    val expectedPronunciation: String = "",
    val expectedTranslation: String = "",
    val wordTiles: List<String> = emptyList(),
    val explanationPersian: String = ""
)

@Keep
@IgnoreExtraProperties
data class ExploreResource(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val creator: String = "",
    val level: String = DifficultyLevel.A1.name,
    val contentType: String = "",
    val persianDescription: String = "",
    val duration: String = "",
    val url: String = "",
    val topics: List<String> = emptyList(),
    val saved: Boolean = false,
    val completed: Boolean = false,
    val progressPercent: Int = 0,
    val personalNote: String = "",
    val custom: Boolean = false,
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
) {
    val levelEnum: DifficultyLevel get() = DifficultyLevel.fromCode(level)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.take(160),
        "creator" to creator.take(100),
        "level" to level.take(10),
        "contentType" to contentType.take(50),
        "persianDescription" to persianDescription.take(500),
        "duration" to duration.take(40),
        "url" to url.take(500),
        "topics" to topics.take(15).map { it.take(60) },
        "saved" to saved,
        "completed" to completed,
        "progressPercent" to progressPercent.coerceIn(0, 100),
        "personalNote" to personalNote.take(1000),
        "custom" to custom,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )

    fun toUpdateMap(): Map<String, Any> = mapOf(
        "saved" to saved,
        "completed" to completed,
        "progressPercent" to progressPercent.coerceIn(0, 100),
        "personalNote" to personalNote.take(1000),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class QuizResultRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topic: String = "",
    val exerciseType: String = "",
    val score: Int = 0,
    val totalQuestions: Int = 0,
    val correctCount: Int = 0,
    val mistakes: List<String> = emptyList(),
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "topic" to topic.take(100),
        "exerciseType" to exerciseType.take(50),
        "score" to score.coerceIn(0, 100),
        "totalQuestions" to totalQuestions.coerceIn(1, 100),
        "correctCount" to correctCount.coerceIn(0, 100),
        "mistakes" to mistakes.take(30).map { it.take(200) },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class DailyPlanRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val dateKey: String = "",
    val goalMinutes: Int = 35,
    val completedTaskIds: List<String> = emptyList(),
    val minutesCompleted: Int = 0,
    val notes: String = "",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class UserProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "",
    val currentLevel: String = DifficultyLevel.A1.name,
    val dailyGoalMinutes: Int = 35,
    val streakDays: Int = 1,
    val lastActiveDate: String = "",
    val lastLessonId: String = "",
    val lastLessonTitle: String = "",
    val darkThemeMode: String = "SYSTEM",
    val ttsSpeechRate: Double = 0.9,
    val completedGrammarIds: List<String> = emptyList(),
    val completedConversationIds: List<String> = emptyList(),
    val weakTopics: List<String> = emptyList(),
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TutorMessageRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val role: String = "user",
    val text: String = "",
    val topic: String = "",
    @com.google.firebase.firestore.ServerTimestamp val createdAt: Timestamp? = null,
    @com.google.firebase.firestore.ServerTimestamp val updatedAt: Timestamp? = null
)

data class DailyTaskBlueprint(
    val id: String,
    val title: String,
    val subtitle: String,
    val suggestedMinutes: Int,
    val targetRoute: String
)
