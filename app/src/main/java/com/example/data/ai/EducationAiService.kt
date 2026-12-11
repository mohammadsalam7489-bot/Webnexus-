package com.example.data.ai

import android.util.Log
import com.example.data.network.EducationalTopicSample
import com.example.data.network.UniversalEducationSearchService
import com.example.util.SimpleJson
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.UnknownException
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout

private const val TAG = "EducationAiService"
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

data class AiMcqItem(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class AiGeneratedLessonPack(
    val topicTitle: String,
    val simpleExplanation: String,
    val bulletNotes: List<String>,
    val keyTerms: List<Pair<String, String>>,
    val realLifeExample: String,
    val examTip: String,
    val practiceMcqs: List<AiMcqItem>,
    val modelUsed: String = "gemini-4-hydrogen",
    val cachedAtMillis: Long = System.currentTimeMillis()
) {
    fun toJsonString(): String {
        val sb = StringBuilder()
        sb.append('{')
        sb.append("\"topicTitle\":").append(SimpleJson.escape(topicTitle)).append(',')
        sb.append("\"simpleExplanation\":").append(SimpleJson.escape(simpleExplanation)).append(',')
        sb.append("\"bulletNotes\":[")
        bulletNotes.forEachIndexed { idx, note ->
            if (idx > 0) sb.append(',')
            sb.append(SimpleJson.escape(note))
        }
        sb.append("],\"keyTerms\":[")
        keyTerms.forEachIndexed { idx, (k, v) ->
            if (idx > 0) sb.append(',')
            sb.append("{\"term\":").append(SimpleJson.escape(k))
                .append(",\"meaning\":").append(SimpleJson.escape(v)).append('}')
        }
        sb.append("],\"realLifeExample\":").append(SimpleJson.escape(realLifeExample)).append(',')
        sb.append("\"examTip\":").append(SimpleJson.escape(examTip)).append(',')
        sb.append("\"practiceMcqs\":[")
        practiceMcqs.forEachIndexed { idx, m ->
            if (idx > 0) sb.append(',')
            sb.append("{\"question\":").append(SimpleJson.escape(m.question)).append(",\"options\":[")
            m.options.forEachIndexed { oIdx, opt ->
                if (oIdx > 0) sb.append(',')
                sb.append(SimpleJson.escape(opt))
            }
            sb.append("],\"correctIndex\":").append(m.correctIndex)
                .append(",\"explanation\":").append(SimpleJson.escape(m.explanation)).append('}')
        }
        sb.append("],\"modelUsed\":").append(SimpleJson.escape(modelUsed))
            .append(",\"cachedAtMillis\":").append(cachedAtMillis)
            .append('}')
        return sb.toString()
    }

    companion object {
        @Suppress("UNCHECKED_CAST")
        fun fromJsonString(raw: String, fallbackModelName: String = "gemini-4-hydrogen"): AiGeneratedLessonPack? {
            return try {
                val obj = SimpleJson.parse(raw) as? Map<String, Any?> ?: return null
                val title = (obj["topicTitle"] as? String)?.trim().orEmpty()
                val explanation = (obj["simpleExplanation"] as? String)?.trim().orEmpty()
                if (title.isBlank() || explanation.isBlank()) return null

                val notes = (obj["bulletNotes"] as? List<Any?>)
                    ?.mapNotNull { (it as? String)?.trim()?.ifBlank { null } }
                    .orEmpty()

                val terms = (obj["keyTerms"] as? List<Any?>)?.mapNotNull { item ->
                    val map = item as? Map<String, Any?> ?: return@mapNotNull null
                    val k = (map["term"] as? String)?.trim().orEmpty()
                    val v = (map["meaning"] as? String)?.trim().orEmpty()
                    if (k.isNotBlank() && v.isNotBlank()) k to v else null
                }.orEmpty()

                val mcqs = (obj["practiceMcqs"] as? List<Any?>)?.mapNotNull { item ->
                    val map = item as? Map<String, Any?> ?: return@mapNotNull null
                    val q = (map["question"] as? String)?.trim().orEmpty()
                    val opts = (map["options"] as? List<Any?>)
                        ?.mapNotNull { (it as? String)?.trim()?.ifBlank { null } }
                        .orEmpty()
                    if (q.isBlank() || opts.size < 2) return@mapNotNull null
                    val correct = ((map["correctIndex"] as? Number)?.toInt() ?: 0).coerceIn(0, opts.lastIndex)
                    val exp = (map["explanation"] as? String)?.trim().orEmpty().ifBlank { "Verified concept check." }
                    AiMcqItem(q, opts, correct, exp)
                }.orEmpty()

                AiGeneratedLessonPack(
                    topicTitle = title,
                    simpleExplanation = explanation,
                    bulletNotes = notes,
                    keyTerms = terms,
                    realLifeExample = (obj["realLifeExample"] as? String)?.trim().orEmpty(),
                    examTip = (obj["examTip"] as? String)?.trim().orEmpty(),
                    practiceMcqs = mcqs,
                    modelUsed = (obj["modelUsed"] as? String)?.trim().orEmpty().ifBlank { fallbackModelName },
                    cachedAtMillis = (obj["cachedAtMillis"] as? Number)?.toLong() ?: System.currentTimeMillis()
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

sealed interface EduAiFetchState {
    data object Idle : EduAiFetchState
    data class Loading(val streamedChars: Int = 0) : EduAiFetchState
    data class Success(
        val pack: AiGeneratedLessonPack,
        val fromCache: Boolean
    ) : EduAiFetchState
    data class ErrorWithWebBackup(
        val aiErrorMessage: String,
        val webBackup: EducationalTopicSample?
    ) : EduAiFetchState
}

sealed interface EduDoubtStreamState {
    data object Idle : EduDoubtStreamState
    data object Loading : EduDoubtStreamState
    data class Streaming(val text: String) : EduDoubtStreamState
    data class Success(val text: String, val modelUsed: String) : EduDoubtStreamState
    data class Error(val message: String, val webBackup: EducationalTopicSample? = null) : EduDoubtStreamState
}

/**
 * Firebase AI Logic (Gemini) service for Education Premium.
 * - Lazy initialization (`gemini-4-hydrogen` primary + `gemini-3.5-flash-lite` fallback)
 * - Streaming structured JSON (`Schema.obj`) & multi-turn doubt chat (`startChat` + `sendMessageStream`)
 * - Honest error reporting + automatic keyless Live Web Backup (`UniversalEducationSearchService`)
 *   when Gemini quota or network limits are hit.
 */
object EducationAiService {

    private val lessonPackSchema = Schema.obj(
        properties = mapOf(
            "topicTitle" to Schema.string(description = "Clear chapter or topic title in requested medium"),
            "simpleExplanation" to Schema.string(description = "Student-friendly crystal-clear explanation with step-by-step teaching"),
            "bulletNotes" to Schema.array(
                items = Schema.string(),
                description = "5 concise revision bullet notes or formulas"
            ),
            "keyTerms" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "term" to Schema.string(),
                        "meaning" to Schema.string()
                    )
                ),
                description = "3 to 4 important terms or definitions"
            ),
            "realLifeExample" to Schema.string(description = "Relatable Indian everyday life or textbook solved example"),
            "examTip" to Schema.string(description = "High-scoring board/school exam tip"),
            "practiceMcqs" to Schema.array(
                items = Schema.obj(
                    properties = mapOf(
                        "question" to Schema.string(),
                        "options" to Schema.array(items = Schema.string()),
                        "correctIndex" to Schema.integer(description = "0-based index of correct option (0-3)"),
                        "explanation" to Schema.string()
                    )
                ),
                description = "3 conceptual multiple choice questions with 4 options each"
            )
        )
    )

    private val tutorSystemPrompt = content {
        text(
            """
            You are an empathetic, accurate Indian school teacher inside WebNexus Education Premium (Class 1 to Class 12).
            Teach in the exact Medium requested (English, Hindi, Hinglish, Punjabi, or Marathi) so students from any town or village understand easily without coaching.
            Strict Rules:
            1. Stay 100% accurate to NCERT / CBSE / ICSE / Indian State Board school facts. Never invent historical dates, formulas, or poem lines if unsure.
            2. Keep explanations warm, simple, clear, and structured for school exams.
            3. For Hindi or Punjabi medium, write natural Devanagari or Gurmukhi (or easy Hinglish if requested).
            4. Keep JSON fields concise and well-formed within token budget.
            """.trimIndent()
        )
    }

    private fun structuredConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = lessonPackSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private fun chatConfig(level: ThinkingLevel) = generationConfig {
        maxOutputTokens = 2048
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryLessonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = structuredConfig(ThinkingLevel.LOW),
            systemInstruction = tutorSystemPrompt
        )
    }

    private val fallbackLessonModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = structuredConfig(ThinkingLevel.MINIMAL),
            systemInstruction = tutorSystemPrompt
        )
    }

    private val primaryChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = chatConfig(ThinkingLevel.LOW),
            systemInstruction = tutorSystemPrompt
        )
    }

    private val fallbackChatModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = chatConfig(ThinkingLevel.MINIMAL),
            systemInstruction = tutorSystemPrompt
        )
    }

    internal fun isTransientStatusOrMessage(rawMessage: String): Boolean {
        val message = rawMessage.lowercase()
        if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
            return false
        }
        return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
            TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
    }

    internal fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        val message = e.message.orEmpty()
        val lower = message.lowercase()
        if ("app check" in lower || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(lower)) {
            return false
        }
        if (e is UnknownException) {
            return true
        }
        if (e is ServerException) {
            return isTransientStatusOrMessage(message)
        }
        return false
    }

    internal fun formatFriendlyAiError(e: Throwable): String {
        val raw = e.message.orEmpty()
        val lower = raw.lowercase()
        return when {
            e is QuotaExceededException || "quota" in lower || "429" in lower || "resource_exhausted" in lower ->
                "Gemini AI daily/rate limit reached right now. Showing live web study backup (0 AI quota used)."
            "app check" in lower || "403" in lower ->
                "Gemini AI App Check attestation could not be verified right now. Showing live web study backup."
            e is TimeoutCancellationException || e is RequestTimeoutException ->
                "Gemini AI timed out due to slow network. Showing live web study backup below."
            else ->
                "Gemini AI unavailable (${raw.ifBlank { e.javaClass.simpleName }.take(85)}). Showing live web study backup."
        }
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel, String) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary, "gemini-4-hydrogen") }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary Gemini model timed out after ${PRIMARY_TIMEOUT_MS}ms; failing over to flash-lite", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary Gemini model hit transient error (${e.javaClass.simpleName}); failing over to flash-lite", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback, "gemini-3.5-flash-lite") }
    }

    /**
     * Fetches a complete structured AI lesson pack (with split-timeout failover & streaming),
     * falling back transparently to keyless Live Web Search (`UniversalEducationSearchService`)
     * if Gemini quota or network limits are reached.
     */
    suspend fun generateLessonPack(
        boardName: String,
        classNum: Int,
        subjectName: String,
        topicOrChapter: String,
        medium: String,
        onCharProgress: (Int) -> Unit = {}
    ): EduAiFetchState {
        val prompt = """
            Create a complete student study lesson pack in JSON for:
            - Board: $boardName
            - Class: $classNum
            - Subject: $subjectName
            - Chapter / Topic: $topicOrChapter
            - Teaching Medium: $medium
            Make the explanation easy to understand for a student studying without private tuition.
            Provide 5 concise revision notes, 3 key terms, 1 clear solved/real-life example, 1 exam tip, and 3 quality 4-option MCQs with explanations.
        """.trimIndent()

        return try {
            val (jsonStr, modelUsed) = runWithFallback(primaryLessonModel, fallbackLessonModel) { model, modelName ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onCharProgress(buffer.length)
                    }
                }
                buffer.toString() to modelName
            }

            if (jsonStr.isBlank()) {
                val backup = UniversalEducationSearchService.searchTopicLive("$topicOrChapter $subjectName", medium)
                return EduAiFetchState.ErrorWithWebBackup("Gemini AI returned an empty response. Showing live web study backup.", backup)
            }

            val parsed = AiGeneratedLessonPack.fromJsonString(jsonStr, modelUsed)
            if (parsed != null) {
                EduAiFetchState.Success(pack = parsed, fromCache = false)
            } else {
                val backup = UniversalEducationSearchService.searchTopicLive("$topicOrChapter $subjectName", medium)
                EduAiFetchState.ErrorWithWebBackup("Could not parse structured AI lesson. Showing live web study backup.", backup)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini lesson pack error", e)
            val errMsg = formatFriendlyAiError(e)
            val backup = UniversalEducationSearchService.searchTopicLive("$topicOrChapter $subjectName", medium)
            EduAiFetchState.ErrorWithWebBackup(errMsg, backup)
        }
    }

    /**
     * Multi-turn AI Doubt Solver using `startChat` + `sendMessageStream` with split-timeout failover.
     */
    suspend fun askDoubt(
        boardName: String,
        classNum: Int,
        subjectName: String,
        chapterTitle: String,
        medium: String,
        history: List<Content>,
        studentQuestion: String,
        onStreamingText: (String) -> Unit
    ): EduDoubtStreamState {
        val contextualQuestion = """
            [Context: $boardName | Class $classNum | $subjectName | Chapter: $chapterTitle | Medium: $medium]
            Student Doubt: $studentQuestion
            Answer clearly in $medium in 4-8 helpful sentences with an example or formula if relevant.
        """.trimIndent()

        return try {
            var usedModel = "gemini-4-hydrogen"
            val fullReply = runWithFallback(primaryChatModel, fallbackChatModel) { model, modelName ->
                usedModel = modelName
                val chat = model.startChat(history = history)
                val buffer = StringBuilder()
                chat.sendMessageStream(contextualQuestion).collect { chunk ->
                    val delta = chunk.text
                    if (!delta.isNullOrEmpty()) {
                        buffer.append(delta)
                        onStreamingText(buffer.toString())
                    }
                }
                buffer.toString()
            }

            if (fullReply.isNotBlank()) {
                EduDoubtStreamState.Success(text = fullReply, modelUsed = usedModel)
            } else {
                val backup = UniversalEducationSearchService.searchTopicLive(studentQuestion, medium)
                EduDoubtStreamState.Error("Gemini AI returned an empty response.", backup)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Gemini doubt chat error", e)
            val errMsg = formatFriendlyAiError(e)
            val backup = UniversalEducationSearchService.searchTopicLive(studentQuestion, medium)
            EduDoubtStreamState.Error(errMsg, backup)
        }
    }
}
