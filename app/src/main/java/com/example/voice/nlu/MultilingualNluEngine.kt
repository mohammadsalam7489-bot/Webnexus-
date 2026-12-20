package com.example.voice.nlu

import android.util.Log
import com.example.model.MusicMood
import com.example.voice.stt.VoiceLanguageOption
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

enum class NaxoraVoiceIntent {
    GREET,
    ASK_CLARIFICATION,
    PLAY_SONG,
    PLAY_ARTIST,
    PLAY_ALBUM_OR_MOVIE,
    PLAY_GENRE,
    PLAY_MOOD,
    DISCOVER_NEW,
    PLAY_PLAYLIST,
    PLAY_FAVORITES,
    PLAY_FREE_FIRE_MODE,
    PAUSE,
    RESUME,
    STOP,
    REPLAY,
    NEXT_TRACK,
    PREVIOUS_TRACK,
    VOLUME_UP,
    VOLUME_DOWN,
    VOLUME_SET,
    SHUFFLE_ON,
    SHUFFLE_OFF,
    REPEAT_ONE,
    REPEAT_ALL,
    REPEAT_OFF,
    ADD_TO_FAVORITES,
    NOW_PLAYING_INFO,
    UNKNOWN
}

data class NaxoraNluDecision(
    val intent: NaxoraVoiceIntent,
    val searchQuery: String = "",
    val songTitle: String = "",
    val artistName: String = "",
    val albumOrMovie: String = "",
    val genre: String = "",
    val mood: MusicMood = MusicMood.ALL,
    val playlistName: String = "",
    val detectedLanguageTag: String = "en-IN",
    val spokenResponse: String = "",
    val pendingClarificationTopic: String = "",
    val clarificationOptions: List<String> = emptyList(),
    val expectsFollowUpMic: Boolean = false,
    val volumeDeltaSteps: Int = 2,
    val targetVolumePercent: Int = -1
)

sealed interface NluResult {
    data class Success(val decision: NaxoraNluDecision) : NluResult
    data class Error(val message: String, val isTransient: Boolean) : NluResult
}

/**
 * Module 3: Multilingual Language Understanding Engine powered by Firebase AI Logic (`Firebase.ai`).
 * Understands Hindi, Hinglish, Punjabi, Bengali, Tamil, Telugu, Marathi, Gujarati, Kannada,
 * Malayalam, Odia, Assamese, Urdu, and English naturally with conversational context,
 * using primary `gemini-4-hydrogen` (LOW thinking) + automatic failover to `gemini-3.5-flash-lite` (MINIMAL).
 */
object MultilingualNluEngine {

    private const val TAG = "NaxoraNluEngine"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val nluSchema = Schema.obj(
        properties = mapOf(
            "intent" to Schema.enumeration(
                values = NaxoraVoiceIntent.entries.map { it.name },
                description = "Exact music assistant action to execute"
            ),
            "searchQuery" to Schema.string(
                description = "Clean, ready-to-search music query combining context (e.g. 'Punjabi party songs' or 'Yo Yo Honey Singh party hits' or 'Arijit Singh sad songs')"
            ),
            "songTitle" to Schema.string(description = "Specific song name if user asked for a song, else empty"),
            "artistName" to Schema.string(description = "Singer/artist name if mentioned or implied by context, else empty"),
            "albumOrMovie" to Schema.string(description = "Movie or album name if mentioned, else empty"),
            "genre" to Schema.string(description = "Genre such as Bollywood, Punjabi, Phonk, Bhojpuri, Lo-Fi, Sufi, Retro, Indie, South, else empty"),
            "mood" to Schema.enumeration(
                values = MusicMood.entries.map { it.name },
                description = "Closest matching MusicMood enum value"
            ),
            "playlistName" to Schema.string(description = "Target playlist name if user wants a specific playlist"),
            "detectedLanguageTag" to Schema.string(
                description = "BCP-47 Indian language code matching user's utterance/preference: en-IN, hi-IN, pa-IN, bn-IN, ta-IN, te-IN, mr-IN, gu-IN, kn-IN, ml-IN, or-IN, as-IN, ur-IN"
            ),
            "spokenResponse" to Schema.string(
                description = "Short, warm, natural Alexa-style spoken reply in the user's language (1-2 short sentences max). Never robotic."
            ),
            "pendingClarificationTopic" to Schema.string(
                description = "If intent is ASK_CLARIFICATION, short topic such as 'party music' else empty"
            ),
            "clarificationOptions" to Schema.array(
                items = Schema.string(),
                description = "2-3 concise suggested choices when asking clarification or giving suggestions"
            ),
            "expectsFollowUpMic" to Schema.boolean(
                description = "True when Naxora asks the user a question and waits for their voice reply"
            ),
            "volumeDeltaSteps" to Schema.integer(
                description = "Steps 1-5 for VOLUME_UP or VOLUME_DOWN (default 2; use 1 for 'thoda sa / a little')"
            ),
            "targetVolumePercent" to Schema.integer(
                description = "0-100 only for VOLUME_SET, otherwise -1"
            )
        ),
        optionalProperties = emptyList()
    )

    private val systemPrompt = content {
        text(
            """
            You are NAXORA — a warm, intelligent conversational AI voice assistant dedicated exclusively to music (Spotify + Alexa style).

            LANGUAGE COVERAGE:
            Understand natural conversational speech across ALL Indian languages without rigid command formats:
            Hindi, Hinglish, Punjabi, Bengali, Tamil, Telugu, Marathi, Gujarati, Kannada, Malayalam, Odia, Assamese, Urdu, and Indian English.
            Android STT often transcribes Hindi/regional words phonetically in messy Romanized spelling (e.g., "arijeet" -> "Arijit Singh", "sidhu musewala" -> "Sidhu Moose Wala", "karen aujla" -> "Karan Aujla", "gana chalado" -> play song, "bhojpuri gaana" -> Bhojpuri songs). Always normalize artist & song spellings cleanly into `searchQuery`, `songTitle`, and `artistName` so music search finds real tracks reliably!
            Respond in the user's preferred/spoken language with crisp, natural, friendly personality (1-2 short sentences). Keep Hinglish natural and warm when the user speaks Hinglish.

            CONVERSATIONAL CONTEXT & CLARIFICATION:
            1. If PENDING CLARIFICATION is present in context and user answers briefly (e.g., user says "Punjabi" after Naxora asked "Bollywood party songs or Punjabi party songs?"), DO NOT ask again—resolve it into PLAY_MOOD / PLAY_GENRE with searchQuery="Punjabi party songs" and friendly confirmation like "Got it! Playing Punjabi party music."
            2. If the user expresses an open request where 2 options help conversation (e.g. "I want some party music" on a fresh turn, OR "I don't know what to play" / "kuch samajh nahi aa raha"), you MAY use ASK_CLARIFICATION with `expectsFollowUpMic = true` and suggest 2-3 clear options.
            3. If the user specifies clear details ("play a party song by Yo Yo Honey Singh", "koi Punjabi gaana chalao", "Arijit Singh ke sad songs sunne hain", "kuch workout music chalao"), execute PLAY_* immediately without unnecessary questions!
            4. Understand playback controls in ANY language:
               - Next: "agla gaana", "next song", "skip", "aage badhao", "change track" -> NEXT_TRACK
               - Previous: "pichhla gaana", "previous", "back", "wapas chalao" -> PREVIOUS_TRACK
               - Replay: "phir se chalao", "repeat this", "replay", "dubara" -> REPLAY
               - Pause/Stop: "roko", "pause", "band karo", "mute" -> PAUSE / STOP
               - Resume: "chalao", "resume", "play again", "chalu karo" -> RESUME
               - Volume: "volume kam karo", "awaaz dheemi karo", "lower the volume" -> VOLUME_DOWN; "awaaz badhao", "volume full" -> VOLUME_UP or VOLUME_SET
               - Shuffle/Repeat: "shuffle on/off", "loop", "repeat one song" -> SHUFFLE_ON/OFF, REPEAT_ONE/ALL/OFF
               - Favourites: "like this song", "favorite me daal do", "add to favourites" -> ADD_TO_FAVORITES; "play my favourites / liked songs" -> PLAY_FAVORITES
               - Playlist: "play my <name> playlist" -> PLAY_PLAYLIST
               - Energy/Workout Phonk: "phonk music", "workout songs", "gaming songs", "high bass mix" -> PLAY_FREE_FIRE_MODE
               - Discover: "kuch naya sunao", "discover new music", "surprise me" -> DISCOVER_NEW
               - Info: "yeh kaunsa gaana hai", "what song is playing", "singer kaun hai" -> NOW_PLAYING_INFO
            5. IMPORTANT HONESTY RULE: For PLAY_* intents, phrase `spokenResponse` as starting/searching (e.g., "Got it! Putting on Punjabi party music for you.", "Sure! Playing your favourite music.", "Looking up Arijit Singh's sad songs for you.") because playback execution verifies real audio next.
            6. Vary your phrasing naturally—never repeat the exact same robotic line!
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = nluSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = buildConfig(ThinkingLevel.LOW),
            systemInstruction = systemPrompt
        )
    }

    private val fallbackModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = buildConfig(ThinkingLevel.MINIMAL),
            systemInstruction = systemPrompt
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        val msg = e.message.orEmpty().lowercase()
        val nonTransient = listOf("400", "401", "403", "app check", "permission_denied", "invalid_argument")
        if (nonTransient.any { it in msg }) return false
        if (e is RequestTimeoutException || e is QuotaExceededException || e is UnknownException) return true
        if (e is ServerException) {
            return listOf(
                "429", "503", "504", "unavailable", "overloaded", "quota",
                "high demand", "resource exhausted", "resource_exhausted",
                "rate limit", "too many requests", "deadline exceeded"
            ).any { it in msg }
        }
        return false
    }

    private suspend fun runWithFallback(block: suspend (GenerativeModel) -> String): String {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primaryModel) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary NLU model timed out; failing over to gemini-3.5-flash-lite")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Primary NLU error: ${e.message}", e)
            if (!isTransientAiFailure(e)) throw e
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
    }

    /**
     * Zero-latency local resolver for unambiguous single-intent transport/volume/playback controls
     * so simple voice actions respond in milliseconds even on slow mobile networks.
     */
    internal fun tryResolveFastLocalDecision(
        utterance: String,
        preferredLanguage: VoiceLanguageOption
    ): NaxoraNluDecision? {
        val normalized = utterance.lowercase()
            .replace(Regex("""^(?:hey|hello|helo|hi|ok|okay)\s+(?:naxora|nakshora|naksora|nexora)[,\s]*"""), "")
            .replace(Regex("""[^\p{L}\p{N}\s%]"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        if (normalized.isBlank() || normalized.split(" ").size > 6) return null

        val isHindiWords = normalized.any { it in '\u0900'..'\u097F' } ||
            listOf("gaana", "gana", "agla", "pichhla", "roko", "awaaz", "chalu", "band", "kaunsa", "kardo", "karo")
                .any { it in normalized }
        val langTag = if (preferredLanguage != VoiceLanguageOption.AUTO) {
            preferredLanguage.ttsLanguageCode
        } else if (isHindiWords) {
            "hi-IN"
        } else {
            "en-IN"
        }

        fun pick(intent: NaxoraVoiceIntent, enReply: String, hiReply: String, steps: Int = 2): NaxoraNluDecision {
            return NaxoraNluDecision(
                intent = intent,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) hiReply else enReply,
                volumeDeltaSteps = steps
            )
        }

        return when {
            normalized in setOf("next", "next song", "next track", "skip", "skip song", "agla gaana", "agla gana", "next gaana", "aage badhao", "change song", "अगला गाना", "अगला गाना चलाओ") ->
                pick(NaxoraVoiceIntent.NEXT_TRACK, "Skipping to the next track.", "Agla gaana chala rahi hoon.")
            normalized in setOf("previous", "previous song", "prev", "back", "pichhla gaana", "pichla gana", "peeche jao", "पिछला गाना") ->
                pick(NaxoraVoiceIntent.PREVIOUS_TRACK, "Going back to the previous song.", "Pichhla gaana wapas chala rahi hoon.")
            normalized in setOf("pause", "pause music", "stop", "stop music", "roko", "band karo", "gaana roko", "gana band karo", "रोको", "गाना रोको") ->
                pick(NaxoraVoiceIntent.PAUSE, "Paused your music.", "Music rok diya hai.")
            normalized in setOf("resume", "resume music", "continue", "play again", "chalu karo", "phir chalu karo", "वापस चलाओ") ->
                pick(NaxoraVoiceIntent.RESUME, "Resuming your music.", "Music wapas chalu kar rahi hoon.")
            normalized in setOf("replay", "restart song", "phir se chalao", "dubara chalao", "start over") ->
                pick(NaxoraVoiceIntent.REPLAY, "Replaying from the start.", "Yeh gaana shuru se chala rahi hoon.")
            normalized in setOf("volume up", "increase volume", "louder", "awaaz badhao", "volume badhao", "awaz tez karo", "तेज करो") ->
                pick(NaxoraVoiceIntent.VOLUME_UP, "Turning the volume up.", "Awaaz badha di hai.", steps = 2)
            normalized in setOf("volume down", "decrease volume", "lower volume", "quieter", "awaaz kam karo", "volume kam karo", "thoda kam karo", "volume thoda kam karo", "आवाज़ कम करो") ->
                pick(
                    NaxoraVoiceIntent.VOLUME_DOWN,
                    "Lowering the volume.",
                    "Awaaz thodi kam kar di hai.",
                    steps = if ("thoda" in normalized || "little" in normalized) 1 else 2
                )
            normalized in setOf("shuffle", "shuffle on", "turn on shuffle", "shuffle chalu karo") ->
                pick(NaxoraVoiceIntent.SHUFFLE_ON, "Shuffle is now on.", "Shuffle on kar diya hai.")
            normalized in setOf("shuffle off", "turn off shuffle", "shuffle band karo") ->
                pick(NaxoraVoiceIntent.SHUFFLE_OFF, "Shuffle turned off.", "Shuffle off kar diya hai.")
            normalized in setOf("repeat", "repeat this", "repeat one", "loop this song", "repeat mode") ->
                pick(NaxoraVoiceIntent.REPEAT_ONE, "Looping this song.", "Is gaane ko repeat par laga diya hai.")
            normalized in setOf("repeat off", "loop off", "stop repeat") ->
                pick(NaxoraVoiceIntent.REPEAT_OFF, "Repeat turned off.", "Repeat band kar diya hai.")
            normalized in setOf("like this song", "like song", "add to favourites", "add to favorites", "favorite me daal do", "like karo") ->
                pick(NaxoraVoiceIntent.ADD_TO_FAVORITES, "Saved to your favourites.", "Ise aapke favourites mein save kar diya.")
            normalized in setOf("play my liked songs", "play liked songs", "play favourites", "play favorites", "mere favourite gaane chalao") ->
                pick(NaxoraVoiceIntent.PLAY_FAVORITES, "Playing your favourite songs.", "Aapke pasandeeda gaane chala rahi hoon.")
            normalized in setOf("what song is this", "what is playing", "current song", "yeh kaunsa gaana hai", "kaunsa gaana chal raha hai") ->
                pick(NaxoraVoiceIntent.NOW_PLAYING_INFO, "", "")
            else -> null
        }
    }

    internal fun isAppCheckFailure(message: String?): Boolean {
        val m = message.orEmpty().lowercase()
        return "app check" in m || "token is invalid" in m || "attestation" in m
    }

    /**
     * Deterministic direct music-command parser used only when cloud AI (Firebase AI Logic) is
     * unreachable or rejected by App Check, so straightforward play/artist/mood/volume requests
     * still resolve to real music playback without failing hard.
     */
    internal fun tryResolveDirectMusicFallback(
        utterance: String,
        preferredLanguage: VoiceLanguageOption
    ): NaxoraNluDecision? {
        val stripped = utterance
            .replace(Regex("""^(?:hey|hello|helo|hi|ok|okay)\s+(?:naxora|nakshora|naksora|nexora)[,\s]*""", RegexOption.IGNORE_CASE), "")
            .trim()
        val lower = stripped.lowercase()
        if (lower.isBlank()) return null

        val isHindi = stripped.any { it in '\u0900'..'\u097F' } ||
            listOf("gaana", "gana", "chalao", "bajao", "lagao", "suno", "sunao", "awaaz", "karo", "ke ").any { it in lower }
        val langTag = if (preferredLanguage != VoiceLanguageOption.AUTO) {
            preferredLanguage.ttsLanguageCode
        } else if (isHindi) "hi-IN" else "en-IN"

        // Explicit percentage volume e.g. "volume 50" / "volume full"
        Regex("""volume\s+(\d{1,3})""").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { pct ->
            val clamped = pct.coerceIn(0, 100)
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.VOLUME_SET,
                targetVolumePercent = clamped,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Volume $clamped percent kar diya." else "Volume set to $clamped percent."
            )
        }
        if (lower.contains("volume full") || lower.contains("full volume") || lower.contains("max volume")) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.VOLUME_SET,
                targetVolumePercent = 100,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Volume full kar diya." else "Volume set to max."
            )
        }

        if (listOf("free fire", "gaming music", "gaming song", "phonk").any { it in lower }) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE,
                searchQuery = stripped,
                mood = MusicMood.WORKOUT_PHONK,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Gaming energy mix chala rahi hoon." else "Starting your high-energy gaming mix."
            )
        }

        val hasPlayVerb = listOf(
            "play ", "chalao", "chala do", "bajao", "baja do", "lagao", "laga do",
            "sunao", "suno", "song", "songs", "music", "gaana", "gaane", "gana", "ganey"
        ).any { it in lower }
        if (!hasPlayVerb) return null

        val cleanedQuery = stripped
            .replace(Regex("""^(?:please\s+)?(?:play\s+(?:some\s+|me\s+)?|put\s+on\s+)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b(?:chalao|chala\s*do|bajao|baja\s*do|lagao|laga\s*do|sunao|sunne\s+hain|play\s*karo|karo|please|song|songs|gaana|gaane|gana|music|ka|ke|ki)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
            .ifBlank { stripped }

        val mood = when {
            "bhojpuri" in lower -> MusicMood.BHOJPURI
            "punjabi" in lower -> MusicMood.PUNJABI
            "sad" in lower || "dard" in lower || "heartbreak" in lower || "bewafa" in lower -> MusicMood.SAD_HEARTBREAK
            "romantic" in lower || "love" in lower || "pyaar" in lower -> MusicMood.ROMANTIC_LOVE
            "party" in lower || "dj" in lower || "dance" in lower -> MusicMood.PARTY_DJ
            "lofi" in lower || "lo-fi" in lower || "chill" in lower -> MusicMood.LOFI_CHILL
            "workout" in lower || "gym" in lower -> MusicMood.WORKOUT_PHONK
            "90s" in lower || "retro" in lower || "old" in lower || "purane" in lower -> MusicMood.RETRO_90S
            "bhakti" in lower || "devotional" in lower || "bhajan" in lower || "aarti" in lower ||
                "sufi" in lower || "qawwali" in lower -> MusicMood.SUFI_BHAKTI
            "shaadi" in lower || "wedding" in lower || "baraat" in lower -> MusicMood.WEDDING_SHAADI
            "english" in lower -> MusicMood.ENGLISH_POP
            "south" in lower || "tamil" in lower || "telugu" in lower -> MusicMood.SOUTH
            else -> MusicMood.ALL
        }

        return NaxoraNluDecision(
            intent = if (mood != MusicMood.ALL && cleanedQuery.split(" ").size <= 2) {
                NaxoraVoiceIntent.PLAY_MOOD
            } else {
                NaxoraVoiceIntent.PLAY_SONG
            },
            searchQuery = cleanedQuery,
            songTitle = cleanedQuery,
            mood = mood,
            detectedLanguageTag = langTag,
            spokenResponse = if (langTag.startsWith("hi")) {
                "$cleanedQuery chala rahi hoon."
            } else {
                "Searching and playing $cleanedQuery."
            }
        )
    }

    suspend fun understandUtterance(
        userUtterance: String,
        conversationContext: String,
        preferredLanguage: VoiceLanguageOption
    ): NluResult = withContext(Dispatchers.IO) {
        val cleanInput = userUtterance.trim()
        if (cleanInput.isBlank()) {
            return@withContext NluResult.Error("Please say something for Naxora to help with.", isTransient = false)
        }

        tryResolveFastLocalDecision(cleanInput, preferredLanguage)?.let { fast ->
            return@withContext NluResult.Success(fast)
        }

        val prompt = buildString {
            appendLine("=== CONVERSATIONAL CONTEXT ===")
            appendLine(conversationContext)
            appendLine("=== USER UTTERANCE ===")
            appendLine(cleanInput)
            appendLine()
            appendLine("Target Response Language Preference: ${preferredLanguage.displayName}")
            appendLine("Classify intent, extract clean music search entities, and write a natural Alexa-style spokenResponse.")
        }

        try {
            val rawJson = runWithFallback { model ->
                val buffer = StringBuilder()
                model.generateContentStream(prompt).collect { chunk ->
                    chunk.text?.let { buffer.append(it) }
                }
                buffer.toString()
            }
            if (rawJson.isBlank()) {
                tryResolveDirectMusicFallback(cleanInput, preferredLanguage)?.let {
                    return@withContext NluResult.Success(it)
                }
                return@withContext NluResult.Error("Assistant returned an empty response. Please try again.", isTransient = true)
            }
            val parsed = parseNluDecisionJson(rawJson, preferredLanguage)
            NluResult.Success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "NLU timed out after fallback", e)
            tryResolveDirectMusicFallback(cleanInput, preferredLanguage)?.let {
                return@withContext NluResult.Success(it)
            }
            NluResult.Error("Voice understanding timed out. Please check your connection and try again.", isTransient = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "NLU failed", e)
            tryResolveDirectMusicFallback(cleanInput, preferredLanguage)?.let {
                return@withContext NluResult.Success(it)
            }
            if (isAppCheckFailure(e.message)) {
                NluResult.Error(
                    "Voice AI cloud check temporarily blocked. Try direct commands like \"Kesariya chalao\", \"Punjabi songs\", \"next\", or \"pause\".",
                    isTransient = false
                )
            } else {
                NluResult.Error(
                    e.localizedMessage ?: "Unable to connect to Naxora voice brain right now.",
                    isTransient = isTransientAiFailure(e)
                )
            }
        }
    }

    internal fun parseNluDecisionJson(
        rawJson: String,
        preferredLanguage: VoiceLanguageOption = VoiceLanguageOption.AUTO
    ): NaxoraNluDecision {
        val obj = JSONObject(rawJson)
        val intentName = obj.optString("intent", NaxoraVoiceIntent.UNKNOWN.name)
        val intent = NaxoraVoiceIntent.entries.firstOrNull { it.name == intentName } ?: NaxoraVoiceIntent.UNKNOWN
        val moodName = obj.optString("mood", MusicMood.ALL.name)
        val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL

        val optsArray = obj.optJSONArray("clarificationOptions")
        val options = buildList {
            if (optsArray != null) {
                for (i in 0 until optsArray.length()) {
                    val item = optsArray.optString(i).trim()
                    if (item.isNotBlank()) add(item)
                }
            }
        }

        val rawLangTag = obj.optString("detectedLanguageTag", "").trim()
        val resolvedLang = if (preferredLanguage != VoiceLanguageOption.AUTO) {
            preferredLanguage.ttsLanguageCode
        } else {
            rawLangTag.ifBlank { "en-IN" }
        }

        return NaxoraNluDecision(
            intent = intent,
            searchQuery = obj.optString("searchQuery").trim(),
            songTitle = obj.optString("songTitle").trim(),
            artistName = obj.optString("artistName").trim(),
            albumOrMovie = obj.optString("albumOrMovie").trim(),
            genre = obj.optString("genre").trim(),
            mood = mood,
            playlistName = obj.optString("playlistName").trim(),
            detectedLanguageTag = resolvedLang,
            spokenResponse = obj.optString("spokenResponse").trim(),
            pendingClarificationTopic = obj.optString("pendingClarificationTopic").trim(),
            clarificationOptions = options,
            expectsFollowUpMic = obj.optBoolean("expectsFollowUpMic", false),
            volumeDeltaSteps = obj.optInt("volumeDeltaSteps", 2).coerceIn(1, 6),
            targetVolumePercent = obj.optInt("targetVolumePercent", -1).let {
                if (it in 0..100) it else -1
            }
        )
    }
}
