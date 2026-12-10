package com.example.data

import com.example.firebase.OperationType
import com.example.firebase.handleFirestoreError
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun requireUserId(expectedUid: String? = null): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("کاربر باید با حساب گوگل وارد شده باشد.")
        if (expectedUid != null) {
            check(uid == expectedUid) { "تغییر حساب کاربری؛ عملیات متوقف شد." }
        }
        return uid
    }

    private fun todayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private fun yesterdayKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(System.currentTimeMillis() - 86_400_000L))

    // --- USER PROFILE ---
    fun observeUserProfile(userId: String): Flow<UserProfile?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid"
        emitAll(
            db.collection("users").document(uid)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(UserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                }
        )
    }

    suspend fun ensureUserProfile(userId: String, displayName: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid)
            val existing = docRef.get().await()
            val today = todayKey()
            if (!existing.exists()) {
                val payload = mapOf(
                    "userId" to uid,
                    "displayName" to displayName.take(120),
                    "currentLevel" to DifficultyLevel.A1.name,
                    "dailyGoalMinutes" to 35,
                    "streakDays" to 1,
                    "lastActiveDate" to today,
                    "lastLessonId" to "gram_alphabet",
                    "lastLessonTitle" to "الفبای ارمنی شرقی و تلفظ‌های خاص",
                    "darkThemeMode" to "SYSTEM",
                    "ttsSpeechRate" to 0.9,
                    "completedGrammarIds" to emptyList<String>(),
                    "completedConversationIds" to emptyList<String>(),
                    "weakTopics" to emptyList<String>(),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                docRef.set(payload).await()
            } else {
                val lastActive = existing.getString("lastActiveDate").orEmpty()
                val currentStreak = (existing.getLong("streakDays") ?: 1L).toInt()
                if (lastActive != today) {
                    val newStreak = if (lastActive == yesterdayKey()) currentStreak + 1 else 1
                    docRef.update(
                        mapOf(
                            "streakDays" to newStreak.coerceIn(1, 10000),
                            "lastActiveDate" to today,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    ).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updatePreferences(
        userId: String,
        currentLevel: String? = null,
        dailyGoalMinutes: Int? = null,
        darkThemeMode: String? = null,
        ttsSpeechRate: Double? = null
    ): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val updates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
            currentLevel?.let { updates["currentLevel"] = it }
            dailyGoalMinutes?.let { updates["dailyGoalMinutes"] = it.coerceIn(10, 180) }
            darkThemeMode?.let { updates["darkThemeMode"] = it }
            ttsSpeechRate?.let { updates["ttsSpeechRate"] = it.coerceIn(0.4, 2.0) }
            db.collection("users").document(uid).update(updates).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateLastLesson(userId: String, lessonId: String, lessonTitle: String): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "lastLessonId" to lessonId.take(100),
                    "lastLessonTitle" to lessonTitle.take(120),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markGrammarCompleted(userId: String, lessonId: String, currentList: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val updated = (currentList + lessonId).distinct().take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "completedGrammarIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun markConversationCompleted(userId: String, lessonId: String, currentList: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            val updated = (currentList + lessonId).distinct().take(50)
            db.collection("users").document(uid).update(
                mapOf(
                    "completedConversationIds" to updated,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun updateWeakTopics(userId: String, topics: List<String>): Result<Unit> {
        val path = "users/$userId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).update(
                mapOf(
                    "weakTopics" to topics.distinct().take(50).map { it.take(80) },
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- VOCABULARY & LEITNER ---
    fun observeVocabProgress(userId: String): Flow<List<VocabItem>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/vocabProgress"
        emitAll(
            db.collection("users").document(uid).collection("vocabProgress")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(VocabItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun saveVocabItem(userId: String, item: VocabItem): Result<Unit> {
        val docId = item.id.ifBlank { "custom_${System.currentTimeMillis()}" }
        val path = "users/$userId/vocabProgress/$docId"
        return try {
            val uid = requireUserId(userId)
            require(item.armenian.isNotBlank() && item.persianPronunciation.isNotBlank() && item.persianMeaning.isNotBlank()) {
                "فیلدهای لغت ارمنی، تلفظ فارسی و معنی فارسی الزامی هستند."
            }
            val docRef = db.collection("users").document(uid).collection("vocabProgress").document(docId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(item.toUpdateMap()).await()
            } else {
                docRef.set(item.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVocabItem(userId: String, item: VocabItem): Result<Unit> {
        val path = "users/$userId/vocabProgress/${item.id}"
        return try {
            val uid = requireUserId(userId)
            require(item.id.isNotBlank()) { "شناسه لغت نامعتبر است." }
            val docRef = db.collection("users").document(uid).collection("vocabProgress").document(item.id)
            if (item.custom) {
                docRef.delete().await()
            } else {
                val hidden = item.copy(deleted = true)
                val snapshot = docRef.get().await()
                if (snapshot.exists()) {
                    docRef.update(mapOf("deleted" to true, "updatedAt" to FieldValue.serverTimestamp())).await()
                } else {
                    docRef.set(hidden.toCreateMap(uid)).await()
                }
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- EXPLORE RESOURCES ---
    fun observeResources(userId: String): Flow<List<ExploreResource>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/resources"
        emitAll(
            db.collection("users").document(uid).collection("resources")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(ExploreResource::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun saveResource(userId: String, resource: ExploreResource): Result<Unit> {
        val docId = resource.id.ifBlank { "custom_res_${System.currentTimeMillis()}" }
        val path = "users/$userId/resources/$docId"
        return try {
            val uid = requireUserId(userId)
            require(resource.title.isNotBlank() && resource.url.isNotBlank()) {
                "عنوان و لینک منبع الزامی هستند."
            }
            val docRef = db.collection("users").document(uid).collection("resources").document(docId)
            val snapshot = docRef.get().await()
            if (snapshot.exists()) {
                docRef.update(resource.toUpdateMap()).await()
            } else {
                docRef.set(resource.toCreateMap(uid)).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- QUIZ RESULTS ---
    fun observeQuizResults(userId: String): Flow<List<QuizResultRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/quizResults"
        emitAll(
            db.collection("users").document(uid).collection("quizResults")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(QuizResultRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun saveQuizResult(userId: String, result: QuizResultRecord): Result<Unit> {
        val path = "users/$userId/quizResults"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("quizResults").document()
            docRef.set(result.toCreateMap(uid)).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    // --- DAILY PLAN ---
    fun observeDailyPlan(userId: String, dateKey: String): Flow<DailyPlanRecord?> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/dailyPlans/$dateKey"
        emitAll(
            db.collection("users").document(uid).collection("dailyPlans").document(dateKey)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObject(DailyPlanRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.GET, path, uid)
                }
        )
    }

    suspend fun saveDailyPlan(
        userId: String,
        dateKey: String,
        goalMinutes: Int,
        completedTaskIds: List<String>,
        minutesCompleted: Int,
        notes: String
    ): Result<Unit> {
        val path = "users/$userId/dailyPlans/$dateKey"
        return try {
            val uid = requireUserId(userId)
            val docRef = db.collection("users").document(uid).collection("dailyPlans").document(dateKey)
            val snapshot = docRef.get().await()
            val boundedTasks = completedTaskIds.distinct().take(20)
            val boundedMinutes = minutesCompleted.coerceIn(0, 600)
            val boundedGoal = goalMinutes.coerceIn(10, 180)
            val boundedNotes = notes.take(1000)
            if (snapshot.exists()) {
                docRef.update(
                    mapOf(
                        "goalMinutes" to boundedGoal,
                        "completedTaskIds" to boundedTasks,
                        "minutesCompleted" to boundedMinutes,
                        "notes" to boundedNotes,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "dateKey" to dateKey,
                        "goalMinutes" to boundedGoal,
                        "completedTaskIds" to boundedTasks,
                        "minutesCompleted" to boundedMinutes,
                        "notes" to boundedNotes,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- AI TUTOR MESSAGES ---
    fun observeTutorMessages(userId: String): Flow<List<TutorMessageRecord>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/tutorMessages"
        emitAll(
            db.collection("users").document(uid).collection("tutorMessages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(TutorMessageRecord::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }
                .catch { error ->
                    handleFlowError(error, OperationType.LIST, path, uid)
                }
        )
    }

    suspend fun addTutorMessage(userId: String, role: String, text: String, topic: String = "general"): Result<Unit> {
        val path = "users/$userId/tutorMessages"
        return try {
            val uid = requireUserId(userId)
            val validRole = if (role == "model") "model" else "user"
            val docRef = db.collection("users").document(uid).collection("tutorMessages").document()
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "role" to validRole,
                    "text" to text.take(6000).ifBlank { "..." },
                    "topic" to topic.take(80),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun clearTutorMessages(userId: String): Result<Unit> {
        val path = "users/$userId/tutorMessages"
        return try {
            val uid = requireUserId(userId)
            val docs = db.collection("users").document(uid).collection("tutorMessages").get().await()
            val batch = db.batch()
            docs.documents.forEach { batch.delete(it.reference) }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    private suspend fun handleFlowError(error: Throwable, op: OperationType, path: String, uid: String): Nothing {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, op, path)
        }
        throw error
    }
}
