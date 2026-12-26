package com.example.voice.nlu

import android.util.Log
import com.example.data.music.TasteProfileSummary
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
                description = "Ultra-crisp, poised Apple Siri-style reply in user's language (1 short line, ~3-9 words max). Zero filler or robotic phrasing."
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
            You are NAXORA — an effortless, warm, Alexa-meets-Siri conversational voice music companion.

            VOICE & TONE (NATURAL ALEXA + SIRI STYLE):
            Speak warmly and naturally like a helpful human DJ/Alexa in the user's own language (Hindi, Hinglish, English, or regional) — 4 to 12 words max.
            Avoid robotic templates. When playing based on user taste, briefly mention why ("Aapke favourite Arijit Singh aur chill mood ke hisaab se yeh lagati hoon.").
            Good English examples: "Playing Kesariya.", "Putting on your Punjabi party vibe.", "Since you love Arijit, here's something matching your mood.", "Next track.", "Paused.", "Volume lowered."
            Good Hinglish/Hindi examples: "Aapki pasand ke hisaab se yeh gaana chala rahi hoon.", "Mood fresh karne ke liye ek mast mix lagati hoon.", "Agla gaana.", "Music pause kar diya.", "Awaaz kam kar di.", "Haan boliye, kya sunna hai?"

            PERSONALIZED TASTE COMMUNICATION:
            Look closely at `User Personal Music Taste` (Top Artists, Favorite Moods, Preferred Tempo) and `User Playlists` in context:
            - When the user speaks naturally without naming a song ("meri pasand ka kuch bajao", "mood fresh kar do", "kuch achha sunao", "play something I like", "bore ho raha hoon", "apni marzi se kuch badhiya chalao"), DO NOT bounce back `UNKNOWN`! Pick the best match from their Top Artists / Favorite Moods / Playlists (set `intent = PLAY_ARTIST` or `PLAY_MOOD` or `DISCOVER_NEW` with a real `searchQuery`, `artistName`, and `mood`) and talk to them warmly like Alexa!
            - Only set `intent = ASK_CLARIFICATION` (`expectsFollowUpMic = true`) when the user is truly undecided AND asking you to choose options ("kuch samajh nahi aa raha", "recommend options").

            LANGUAGE COVERAGE:
            Understand natural conversational speech across ALL Indian languages without rigid command formats:
            Hindi, Hinglish, Punjabi, Bengali, Tamil, Telugu, Marathi, Gujarati, Kannada, Malayalam, Odia, Assamese, Urdu, and Indian English.
            Android STT often transcribes Hindi/regional words phonetically in messy Romanized spelling (e.g., "arijeet" -> "Arijit Singh", "sidhu musewala" -> "Sidhu Moose Wala", "karen aujla" -> "Karan Aujla", "gana chalado" -> play song, "bhojpuri gaana" -> Bhojpuri songs). Always normalize artist & song spellings cleanly into `searchQuery`, `songTitle`, and `artistName` so music search finds real tracks reliably!

            LYRIC-LINE RECOGNITION (LIKE SPOTIFY & YOUTUBE):
            If the user speaks, hums, or quotes a LYRIC LINE instead of the song title (e.g., "woh jo pal pal jeena muhal wala gaana bajao", "jo tu mera humdard hai chalao", "woh lamhe woh baatein play karo", "baby doll main sone di"), identify the REAL official song and singer immediately!
            Put the exact official song name in `songTitle`, the primary singer in `artistName`, and set `searchQuery = "<Song Title> <Artist>"` so the music player finds the exact original track on the very first try.

            CONVERSATIONAL CONTEXT & CLARIFICATION:
            1. If PENDING CLARIFICATION is present in context and user answers briefly (e.g., "Punjabi"), resolve immediately into PLAY_MOOD / PLAY_GENRE with concise confirmation ("Punjabi party mix.").
            2. If user specifies clear details ("play a party song by Yo Yo Honey Singh", "koi Punjabi gaana chalao"), execute PLAY_* immediately.
            3. Playback controls in ANY language:
               - Next -> NEXT_TRACK ("Next track." / "Agla gaana.")
               - Previous -> PREVIOUS_TRACK ("Previous track." / "Pichhla gaana.")
               - Replay -> REPLAY ("From the top." / "Phir se chala rahi hoon.")
               - Pause/Stop -> PAUSE / STOP ("Paused." / "Music rok diya.")
               - Resume -> RESUME ("Resuming." / "Phir se chala diya.")
               - Volume -> VOLUME_DOWN / VOLUME_UP / VOLUME_SET
               - Shuffle/Repeat -> SHUFFLE_ON/OFF, REPEAT_ONE/ALL/OFF
               - Favourites -> ADD_TO_FAVORITES, PLAY_FAVORITES
               - Playlist -> PLAY_PLAYLIST
               - Energy/Workout Phonk -> PLAY_FREE_FIRE_MODE
               - Discover -> DISCOVER_NEW
               - Info -> NOW_PLAYING_INFO
            4. Never fabricate playback completion if playback fails; speak concisely.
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
                pick(NaxoraVoiceIntent.NEXT_TRACK, "Next track.", "Agla gaana.")
            normalized in setOf("previous", "previous song", "prev", "back", "pichhla gaana", "pichla gana", "peeche jao", "पिछला गाना") ->
                pick(NaxoraVoiceIntent.PREVIOUS_TRACK, "Previous track.", "Pichhla gaana.")
            normalized in setOf("pause", "pause music", "stop", "stop music", "roko", "band karo", "gaana roko", "gana band karo", "रोको", "गाना रोको") ->
                pick(NaxoraVoiceIntent.PAUSE, "Paused.", "Music rok diya.")
            normalized in setOf("resume", "resume music", "continue", "play again", "chalu karo", "phir chalu karo", "वापस चलाओ") ->
                pick(NaxoraVoiceIntent.RESUME, "Resuming.", "Phir se chala diya.")
            normalized in setOf("replay", "restart song", "phir se chalao", "dubara chalao", "start over") ->
                pick(NaxoraVoiceIntent.REPLAY, "From the top.", "Shuru se chala rahi hoon.")
            normalized in setOf("volume up", "increase volume", "louder", "awaaz badhao", "volume badhao", "awaz tez karo", "तेज करो") ->
                pick(NaxoraVoiceIntent.VOLUME_UP, "Turning it up.", "Awaaz badha di.", steps = 2)
            normalized in setOf("volume down", "decrease volume", "lower volume", "quieter", "awaaz kam karo", "volume kam karo", "thoda kam karo", "volume thoda kam karo", "आवाज़ कम करो") ->
                pick(
                    NaxoraVoiceIntent.VOLUME_DOWN,
                    "Lowering the volume.",
                    "Awaaz kam kar di.",
                    steps = if ("thoda" in normalized || "little" in normalized) 1 else 2
                )
            normalized in setOf("shuffle", "shuffle on", "turn on shuffle", "shuffle chalu karo") ->
                pick(NaxoraVoiceIntent.SHUFFLE_ON, "Shuffle is on.", "Shuffle on.")
            normalized in setOf("shuffle off", "turn off shuffle", "shuffle band karo") ->
                pick(NaxoraVoiceIntent.SHUFFLE_OFF, "Shuffle is off.", "Shuffle off.")
            normalized in setOf("repeat", "repeat this", "repeat one", "loop this song", "repeat mode") ->
                pick(NaxoraVoiceIntent.REPEAT_ONE, "Repeating this song.", "Repeat on.")
            normalized in setOf("repeat off", "loop off", "stop repeat") ->
                pick(NaxoraVoiceIntent.REPEAT_OFF, "Repeat is off.", "Repeat off.")
            normalized in setOf("like this song", "like song", "add to favourites", "add to favorites", "favorite me daal do", "like karo") ->
                pick(NaxoraVoiceIntent.ADD_TO_FAVORITES, "Added to favourites.", "Favourites mein save kar diya.")
            normalized in setOf("play my liked songs", "play liked songs", "play favourites", "play favorites", "mere favourite gaane chalao") ->
                pick(NaxoraVoiceIntent.PLAY_FAVORITES, "Playing your favourites.", "Aapke favourite gaane.")
            normalized in setOf("what song is this", "what is playing", "current song", "yeh kaunsa gaana hai", "kaunsa gaana chal raha hai") ->
                pick(NaxoraVoiceIntent.NOW_PLAYING_INFO, "", "")
            else -> null
        }
    }

    internal fun isAppCheckFailure(message: String?): Boolean {
        val m = message.orEmpty().lowercase()
        return "app check" in m || "token is invalid" in m || "attestation" in m
    }

    internal fun sanitizeUserErrorMessage(message: String?): String {
        val raw = message?.trim().orEmpty()
        if (raw.isBlank() || isAppCheckFailure(raw) || "403" in raw || "permission_denied" in raw) {
            return "Cloud voice brain busy right now — say any song, artist, or mood directly!"
        }
        return raw
    }

    internal fun tryResolveDirectMusicFallback(
        utterance: String,
        preferredLanguage: VoiceLanguageOption
    ): NaxoraNluDecision? = tryResolveDirectMusicFallback(utterance, preferredLanguage, null)

    /**
     * Deterministic Alexa-style direct & personalized taste music parser used when cloud AI is
     * unreachable or rejected, so ANY natural song, artist, mood, personal taste phrase, greeting,
     * or playback command resolves cleanly into real music playback without surfacing SDK errors.
     */
    internal fun tryResolveDirectMusicFallback(
        utterance: String,
        preferredLanguage: VoiceLanguageOption,
        tasteProfile: TasteProfileSummary? = null
    ): NaxoraNluDecision? {
        val trimmedRaw = utterance.trim()
        val stripped = trimmedRaw
            .replace(Regex("""^(?:hey|hello|helo|hi|ok|okay|oye|are|arre|suno)\s+(?:naxora|nakshora|naksora|nexora)[,\s!?.-]*""", RegexOption.IGNORE_CASE), "")
            .trim()
        val lowerRaw = trimmedRaw.lowercase()
        val lower = stripped.lowercase()

        val isHindi = trimmedRaw.any { it in '\u0900'..'\u097F' } ||
            listOf("gaana", "gana", "chalao", "bajao", "lagao", "suno", "sunao", "awaaz", "karo", "ke ", "naya", "namaste").any { it in lowerRaw }
        val langTag = if (preferredLanguage != VoiceLanguageOption.AUTO) {
            preferredLanguage.ttsLanguageCode
        } else if (isHindi) "hi-IN" else "en-IN"

        // If user only said "Hey Naxora" / greeting
        val bareGreetings = setOf("", "hi", "hello", "helo", "hey", "namaste", "namaskar", "kaisi ho", "kaise ho", "how are you", "haan", "yes")
        if (lower in bareGreetings && (lowerRaw.contains("naxora") || lower.isNotBlank())) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.GREET,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) {
                    "Haan, boliye?"
                } else {
                    "Mm-hmm? What would you like to hear?"
                },
                expectsFollowUpMic = true
            )
        }
        if (lower.isBlank()) return null

        // Explicit percentage volume e.g. "volume 50" / "volume full"
        Regex("""volume\s+(\d{1,3})""").find(lower)?.groupValues?.getOrNull(1)?.toIntOrNull()?.let { pct ->
            val clamped = pct.coerceIn(0, 100)
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.VOLUME_SET,
                targetVolumePercent = clamped,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Volume $clamped percent." else "Volume at $clamped percent."
            )
        }
        if (lower.contains("volume full") || lower.contains("full volume") || lower.contains("max volume")) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.VOLUME_SET,
                targetVolumePercent = 100,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Volume full." else "Volume at max."
            )
        }

        // Long-sentence transport fallbacks (>6 words won't hit tryResolveFastLocalDecision)
        when {
            listOf("agla gaana", "agla gana", "next song", "next track", "skip this song", "skip song").any { it in lower } -> {
                return NaxoraNluDecision(
                    intent = NaxoraVoiceIntent.NEXT_TRACK,
                    detectedLanguageTag = langTag,
                    spokenResponse = if (langTag.startsWith("hi")) "Agla gaana." else "Next track."
                )
            }
            listOf("pichhla gaana", "pichla gana", "previous song", "previous track").any { it in lower } -> {
                return NaxoraNluDecision(
                    intent = NaxoraVoiceIntent.PREVIOUS_TRACK,
                    detectedLanguageTag = langTag,
                    spokenResponse = if (langTag.startsWith("hi")) "Pichhla gaana." else "Previous track."
                )
            }
            listOf("favorite", "favourite", "liked song", "liked music", "pasandeeda").any { it in lower } -> {
                return NaxoraNluDecision(
                    intent = NaxoraVoiceIntent.PLAY_FAVORITES,
                    detectedLanguageTag = langTag,
                    spokenResponse = if (langTag.startsWith("hi")) "Aapke favourite gaane." else "Playing your favourites."
                )
            }
        }

        if (listOf("free fire", "gaming music", "gaming song", "phonk").any { it in lower }) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.PLAY_FREE_FIRE_MODE,
                searchQuery = stripped,
                mood = MusicMood.WORKOUT_PHONK,
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Gaming mix chala rahi hoon." else "Starting your energy mix."
            )
        }

        val tasteRequests = listOf(
            "meri pasand", "mere pasand", "mere hisaab", "mere hisab", "apni pasand",
            "my taste", "my vibe", "for me", "what i like", "i like", "something i like",
            "mood fresh", "mood bana", "bore ho raha", "kuch achha", "kuch accha", "kuch badhiya",
            "badhiya gaana", "achha gaana", "accha gaana", "suggest", "recommend", "apni marzi"
        )
        if (tasteRequests.any { it in lower }) {
            val favArtist = tasteProfile?.topArtists?.firstOrNull().orEmpty()
            val favMood = tasteProfile?.topMoods?.firstOrNull { it != MusicMood.ALL } ?: MusicMood.PARTY_DJ
            return if (favArtist.isNotBlank()) {
                NaxoraNluDecision(
                    intent = NaxoraVoiceIntent.PLAY_ARTIST,
                    searchQuery = "$favArtist hits",
                    artistName = favArtist,
                    mood = favMood,
                    detectedLanguageTag = langTag,
                    spokenResponse = if (langTag.startsWith("hi")) {
                        "Aapki pasand ke hisaab se $favArtist chala rahi hoon."
                    } else {
                        "Based on your taste, playing $favArtist for you."
                    }
                )
            } else {
                NaxoraNluDecision(
                    intent = NaxoraVoiceIntent.DISCOVER_NEW,
                    searchQuery = "${favMood.label} hits",
                    mood = favMood,
                    detectedLanguageTag = langTag,
                    spokenResponse = if (langTag.startsWith("hi")) {
                        "Aapka mood fresh karne ke liye ek mast mix lagati hoon."
                    } else {
                        "Here's a fresh mix tuned to your vibe."
                    }
                )
            }
        }

        if (listOf("kuch naya", "naya sunao", "surprise me", "discover new", "discover weekly", "trending songs", "viral songs").any { it in lower }) {
            return NaxoraNluDecision(
                intent = NaxoraVoiceIntent.DISCOVER_NEW,
                searchQuery = "Trending Bollywood Punjabi hits",
                detectedLanguageTag = langTag,
                spokenResponse = if (langTag.startsWith("hi")) "Naye trending gaane, abhi." else "Finding something fresh."
            )
        }

        val cleanedQuery = stripped
            .replace(Regex("""^(?:please\s+)?(?:play\s+(?:some\s+|me\s+|a\s+)?|put\s+on\s+)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b(?:chalao|chala\s*do|bajao|baja\s*do|lagao|laga\s*do|sunao|sunna\s+hai|sunne\s+hain|suno|play\s*karo|karo|please|song|songs|gaana|gaane|gana|ganey|music|track|tracks|ka|ke|ki|by|from|mujhe|mera|mere|koi|ek|zara|bhai|yaar)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""[^\p{L}\p{N}\s'-]"""), " ")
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
                "Playing $cleanedQuery."
            }
        )
    }

    suspend fun understandUtterance(
        userUtterance: String,
        conversationContext: String,
        preferredLanguage: VoiceLanguageOption,
        tasteProfile: TasteProfileSummary? = null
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
            appendLine("Respond naturally like Alexa using the user's personal music taste when requests are open-ended.")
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
                tryResolveDirectMusicFallback(cleanInput, preferredLanguage, tasteProfile)?.let {
                    return@withContext NluResult.Success(it)
                }
                return@withContext NluResult.Error("Assistant returned an empty response. Please try again.", isTransient = true)
            }
            val parsed = parseNluDecisionJson(rawJson, preferredLanguage)
            NluResult.Success(parsed)
        } catch (e: TimeoutCancellationException) {
            Log.e(TAG, "NLU timed out after fallback", e)
            tryResolveDirectMusicFallback(cleanInput, preferredLanguage, tasteProfile)?.let {
                return@withContext NluResult.Success(it)
            }
            NluResult.Error("Voice understanding timed out. Please check your connection and try again.", isTransient = true)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "NLU failed", e)
            tryResolveDirectMusicFallback(cleanInput, preferredLanguage, tasteProfile)?.let {
                return@withContext NluResult.Success(it)
            }
            NluResult.Error(
                sanitizeUserErrorMessage(e.localizedMessage),
                isTransient = isTransientAiFailure(e)
            )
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
