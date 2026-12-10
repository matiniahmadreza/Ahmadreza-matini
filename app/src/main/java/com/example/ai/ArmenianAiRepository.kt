package com.example.ai

import android.util.Log
import com.example.data.ConversationLesson
import com.example.data.DifficultyLevel
import com.example.data.ExerciseType
import com.example.data.GrammarExample
import com.example.data.InteractiveQuestion
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "ArmenianAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class RolePlayFeedback(
    val originalUserText: String,
    val isNatural: Boolean,
    val correctedArmenian: String,
    val correctedPronunciation: String,
    val explanationPersian: String,
    val extraExampleArmenian: String,
    val extraExamplePronunciation: String,
    val extraExampleTranslation: String,
    val partnerReplyArmenian: String,
    val partnerReplyPronunciation: String,
    val partnerReplyTranslation: String
)

class ArmenianAiRepository {

    private val systemPrompt = content {
        text(
            """
            You are a personal Eastern Armenian language tutor for a Persian-speaking student living in Armenia (Yerevan).
            STRICT RULES:
            1. Teach ONLY Modern Eastern Armenian (spoken in Armenia), NEVER Western Armenian.
            2. Write all explanations, instructions, and feedback in natural, friendly Persian (Farsi).
            3. ESSENTIAL TEACHING RULE: For EVERY Armenian word, phrase, sentence, or example you write, ALWAYS include ALL THREE:
               - Armenian spelling (e.g. Բարև ձեզ)
               - Persian phonetic pronunciation in Persian script (NEVER English/Latin transliteration! Clearly mark non-Persian sounds like ծ=تْس, ձ=دْز, ց=تْسِ نفس‌دار, ռ=رِ غلتان, ը=اُ کوتاه)
               - Persian translation
            4. Prefer practical everyday spoken Eastern Armenian used in Yerevan while distinguishing formal vs informal speech when relevant.
            5. Correct inaccurate or unnatural Armenian constructively without overwhelming the student.
            6. Adapt difficulty to the student's current level, completed lessons, and recent mistakes.
            """.trimIndent()
        )
    }

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val rolePlaySchema = Schema.obj(
        properties = mapOf(
            "isNatural" to Schema.boolean(description = "True if the student's Armenian sentence is natural and grammatically acceptable"),
            "correctedArmenian" to Schema.string(description = "The corrected or natural Eastern Armenian version of the student's response"),
            "correctedPronunciation" to Schema.string(description = "Persian phonetic script pronunciation of correctedArmenian"),
            "explanationPersian" to Schema.string(description = "Concise Persian explanation of the mistake or praise if natural"),
            "extraExampleArmenian" to Schema.string(description = "One additional practical Eastern Armenian example"),
            "extraExamplePronunciation" to Schema.string(description = "Persian phonetic pronunciation of the extra example"),
            "extraExampleTranslation" to Schema.string(description = "Persian translation of the extra example"),
            "partnerReplyArmenian" to Schema.string(description = "The AI conversation partner's next natural Eastern Armenian line"),
            "partnerReplyPronunciation" to Schema.string(description = "Persian phonetic pronunciation of partnerReplyArmenian"),
            "partnerReplyTranslation" to Schema.string(description = "Persian translation of partnerReplyArmenian")
        )
    )

    private fun createRolePlayModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = rolePlaySchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryRolePlayModel by lazy {
        createRolePlayModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackRolePlayModel by lazy {
        createRolePlayModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val adaptiveExerciseSchema = Schema.obj(
        properties = mapOf(
            "promptPersian" to Schema.string(description = "Question prompt in Persian"),
            "armenianPrompt" to Schema.string(description = "Optional Armenian context sentence"),
            "armenianPromptPronunciation" to Schema.string(description = "Persian phonetic pronunciation of armenianPrompt"),
            "option1Armenian" to Schema.string(),
            "option1Pronunciation" to Schema.string(),
            "option1Translation" to Schema.string(),
            "option2Armenian" to Schema.string(),
            "option2Pronunciation" to Schema.string(),
            "option2Translation" to Schema.string(),
            "option3Armenian" to Schema.string(),
            "option3Pronunciation" to Schema.string(),
            "option3Translation" to Schema.string(),
            "correctOptionIndex" to Schema.integer(description = "0, 1, or 2"),
            "explanationPersian" to Schema.string(description = "Clear Persian explanation of why the answer is right")
        )
    )

    private fun createExerciseModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            systemInstruction = systemPrompt,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = adaptiveExerciseSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            }
        )

    private val primaryExerciseModel by lazy {
        createExerciseModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }

    private val fallbackExerciseModel by lazy {
        createExerciseModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamTutorReply(
        userMessage: String,
        learnerLevel: String,
        completedGrammar: List<String>,
        weakTopics: List<String>,
        recentMistakes: List<String>,
        knownWordsSample: List<String>,
        history: List<Content>
    ): Flow<String> = flow {
        val contextualPrompt = """
            [پروفایل زبان‌آموز]
            سطح فعلی: $learnerLevel
            درس‌های گرامر تکمیل‌شده: ${completedGrammar.joinToString(", ").ifBlank { "مقدماتی" }}
            نقاط ضعف: ${weakTopics.joinToString(", ").ifBlank { "تعیین نشده" }}
            اشتباهات اخیر: ${recentMistakes.take(6).joinToString(" | ").ifBlank { "ندارد" }}
            برخی واژگان آموخته‌شده برای استفاده در مثال‌ها: ${knownWordsSample.take(10).joinToString("، ")}
            
            پرسش یا پیام زبان‌آموز:
            $userMessage
        """.trimIndent()

        // Use runWithFallback with streaming chunks
        try {
            val buffer = StringBuilder()
            withTimeout(PRIMARY_TIMEOUT_MS) {
                val chat = primaryChatModel.startChat(history = history)
                chat.sendMessageStream(contextualPrompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        emit(buffer.toString())
                    }
                }
            }
            if (buffer.isBlank()) {
                throw IllegalStateException("پاسخ خالی از مدل دریافت شد.")
            }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary chat stream timed out; falling back", e)
            streamFallbackChat(contextualPrompt, history) { emit(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary chat stream failed transiently; falling back", e)
            streamFallbackChat(contextualPrompt, history) { emit(it) }
        }
    }

    private suspend fun streamFallbackChat(
        prompt: String,
        history: List<Content>,
        onUpdate: suspend (String) -> Unit
    ) {
        val buffer = StringBuilder()
        withTimeout(FALLBACK_TIMEOUT_MS) {
            val chat = fallbackChatModel.startChat(history = history)
            chat.sendMessageStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onUpdate(buffer.toString())
                }
            }
        }
        if (buffer.isBlank()) {
            throw IllegalStateException("پاسخ خالی از مدل جایگزین دریافت شد.")
        }
    }

    suspend fun evaluateRolePlayTurn(
        lesson: ConversationLesson,
        recentTurnsSummary: String,
        userInput: String
    ): RolePlayFeedback {
        val prompt = """
            Role-play scenario: ${lesson.rolePlayContext}
            Lesson title (Persian): ${lesson.title}
            Recent conversation:
            $recentTurnsSummary
            
            Student's response (may be in Eastern Armenian or Persian/mixed):
            "$userInput"
            
            Evaluate the student's sentence gently and constructively in Persian.
            Remember: EVERY Armenian text MUST have Persian phonetic pronunciation in Persian script (no Latin letters!).
            Keep corrections focused on the main point so the student isn't overwhelmed.
            Then provide the partner's next natural Eastern Armenian reply in the role-play.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryRolePlayModel, fallbackRolePlayModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = JSONObject(jsonStr)
        return RolePlayFeedback(
            originalUserText = userInput,
            isNatural = json.optBoolean("isNatural", false),
            correctedArmenian = json.optString("correctedArmenian", userInput),
            correctedPronunciation = json.optString("correctedPronunciation", ""),
            explanationPersian = json.optString("explanationPersian", ""),
            extraExampleArmenian = json.optString("extraExampleArmenian", ""),
            extraExamplePronunciation = json.optString("extraExamplePronunciation", ""),
            extraExampleTranslation = json.optString("extraExampleTranslation", ""),
            partnerReplyArmenian = json.optString("partnerReplyArmenian", ""),
            partnerReplyPronunciation = json.optString("partnerReplyPronunciation", ""),
            partnerReplyTranslation = json.optString("partnerReplyTranslation", "")
        )
    }

    suspend fun generateAdaptiveRevisionQuestion(
        level: DifficultyLevel,
        weakTopics: List<String>,
        recentMistakes: List<String>
    ): InteractiveQuestion {
        val prompt = """
            Generate ONE multiple-choice Eastern Armenian revision question for a Persian speaker.
            Level: ${level.code}
            Weak topics: ${weakTopics.joinToString(", ").ifBlank { "Pronouns, Verbs, Everyday shopping" }}
            Recent mistakes: ${recentMistakes.take(5).joinToString(" | ").ifBlank { "None yet" }}
            
            All options MUST have Eastern Armenian text, Persian phonetic script pronunciation, and Persian translation.
        """.trimIndent()

        val jsonStr = runWithFallback(primaryExerciseModel, fallbackExerciseModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }
        val json = JSONObject(jsonStr)
        val options = listOf(
            GrammarExample(
                json.getString("option1Armenian"),
                json.getString("option1Pronunciation"),
                json.getString("option1Translation")
            ),
            GrammarExample(
                json.getString("option2Armenian"),
                json.getString("option2Pronunciation"),
                json.getString("option2Translation")
            ),
            GrammarExample(
                json.getString("option3Armenian"),
                json.getString("option3Pronunciation"),
                json.getString("option3Translation")
            )
        )
        val correctIdx = json.optInt("correctOptionIndex", 0).coerceIn(0, 2)
        return InteractiveQuestion(
            id = "ai_q_${System.currentTimeMillis()}",
            type = ExerciseType.MULTIPLE_CHOICE,
            topic = weakTopics.firstOrNull() ?: "مرور هوشمند",
            promptPersian = json.getString("promptPersian"),
            armenianPrompt = json.optString("armenianPrompt", ""),
            armenianPromptPronunciation = json.optString("armenianPromptPronunciation", ""),
            options = options,
            correctOptionIndex = correctIdx,
            expectedArmenianAnswer = options[correctIdx].armenian,
            expectedPronunciation = options[correctIdx].persianPronunciation,
            expectedTranslation = options[correctIdx].persianTranslation,
            explanationPersian = json.getString("explanationPersian")
        )
    }
}
