package com.example.data.music

import android.content.Context
import android.speech.tts.TextToSpeech
import android.util.Log
import com.example.data.network.MusicOnlineSearchService
import com.example.data.network.MusicOnlineSearchState
import com.example.model.MusicMood
import com.example.model.MusicTrack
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
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

sealed interface AiDjUiState {
    data object Idle : AiDjUiState
    data class Loading(val statusLabel: String) : AiDjUiState
    data class Success(val payload: AiDjShowPayload) : AiDjUiState
    data class Error(val message: String) : AiDjUiState
}

/**
 * Personalized AI DJ & Discover Weekly generator powered by Firebase AI Logic (`Firebase.ai`),
 * turning the listener's real TasteProfileSummary into curated commentary + playable full tracks.
 */
object MusicAiDjService {

    private const val TAG = "NaxoraAiDj"
    private const val PRIMARY_TIMEOUT_MS = 25_000L
    private const val FALLBACK_TIMEOUT_MS = 35_000L

    private val aiDjSchema = Schema.obj(
        properties = mapOf(
            "hostGreeting" to Schema.string(description = "Warm 1-2 sentence DJ greeting in friendly Hinglish/English referencing listener vibe"),
            "mixHeadline" to Schema.string(description = "Punchy title for this AI DJ session (max 50 chars)"),
            "segments" to Schema.array(
                description = "4 to 5 curated music segments with DJ intro line + exact searchable song/artist query",
                items = Schema.obj(
                    properties = mapOf(
                        "introLine" to Schema.string(description = "Short natural radio-DJ commentary introducing this pick"),
                        "vibeTitle" to Schema.string(description = "2-4 word vibe label like Late Night Drive"),
                        "searchQuery" to Schema.string(description = "Exact real song + artist query e.g. 'Apna Bana Le Arijit Singh'"),
                        "moodName" to Schema.enumeration(
                            values = MusicMood.entries.map { it.name },
                            description = "Closest MusicMood enum name"
                        )
                    ),
                    optionalProperties = emptyList()
                )
            ),
            "discoverWeeklyQueries" to Schema.array(
                description = "6 fresh song+artist search queries tailored for Discover Weekly (avoiding stale overplayed picks)",
                items = Schema.string(description = "Real playable song or artist query")
            )
        ),
        optionalProperties = emptyList()
    )

    private val systemPrompt = content {
        text(
            """
            You are DJ Naxora — an energetic, culturally fluent Indian & global music curator.
            Given the user's real listening profile (top artists, favorite moods, preferred BPM, liked songs), create:
            1. A personalized DJ Set of 5 distinct real playable Indian/global tracks (Bollywood, Punjabi, Indie, Bhojpuri, South, Lo-Fi, or Pop matching their taste).
            2. A 6-song "Discover Weekly" slate of fresh discovery tracks matching their aura without repeating their most obvious track titles verbatim.
            Keep `introLine` punchy and conversational (1-2 sentences max). Every `searchQuery` MUST be a real, popular, searchable song name + artist.
            """.trimIndent()
        )
    }

    private fun buildConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = aiDjSchema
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
        val nonTransientHints = listOf("400", "401", "403", "app check", "permission_denied", "invalid_argument")
        if (nonTransientHints.any { it in msg }) {
            return false
        }
        if (e is RequestTimeoutException || e is QuotaExceededException || e is UnknownException) {
            return true
        }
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
            Log.w(TAG, "Primary AI DJ model timed out; failing over to gemini-3.5-flash-lite")
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Primary AI DJ model error: ${e.message}", e)
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary AI DJ model transient error (${e.javaClass.simpleName}); failing over")
        }
        return try {
            withTimeout(FALLBACK_TIMEOUT_MS) { block(fallbackModel) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Fallback AI DJ model error: ${e.message}", e)
            throw e
        }
    }

    suspend fun generatePersonalizedShow(
        summary: TasteProfileSummary,
        moodPromptOverride: String? = null
    ): AiDjShowPayload = withContext(Dispatchers.IO) {
        val topArtists = summary.topArtists.ifEmpty { listOf("Arijit Singh", "Karan Aujla", "Diljit Dosanjh") }
        val topMoods = summary.topMoods.ifEmpty { listOf(MusicMood.BOLLYWOOD, MusicMood.PUNJABI) }
        val recentTitles = summary.topTracks.take(5).map { "${it.first.title} by ${it.first.artist}" }

        val userPrompt = buildString {
            appendLine("Listener Profile:")
            appendLine("- Aura Persona: ${summary.auraTitle}")
            appendLine("- Top Artists: ${topArtists.joinToString(", ")}")
            appendLine("- Top Moods: ${topMoods.joinToString(", ") { it.label }}")
            appendLine("- Preferred Tempo: ${summary.preferredBpm} BPM")
            if (recentTitles.isNotEmpty()) {
                appendLine("- Heavy Rotation Tracks: ${recentTitles.joinToString("; ")}")
            }
            if (!moodPromptOverride.isNullOrBlank()) {
                appendLine("- User Requested Session Mood: $moodPromptOverride")
            }
            appendLine("Generate the personalized DJ Set + Discover Weekly queries now.")
        }

        val rawJson = try {
            runWithFallback { model ->
                val sb = StringBuilder()
                model.generateContentStream(userPrompt).collect { chunk ->
                    chunk.text?.let { sb.append(it) }
                }
                sb.toString()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "AI DJ cloud unavailable (${e.message}); using taste-profile smart curation", e)
            ""
        }

        val parsed = if (rawJson.isNotBlank()) {
            runCatching { parseAiDjJson(rawJson) }.getOrNull()
        } else {
            null
        } ?: buildTasteDrivenFallbackScript(summary, moodPromptOverride)

        // Resolve queries into REAL playable tracks using MusicOnlineSearchService
        coroutineScope {
            val resolvedSegmentsDeferred = parsed.segments.map { seg ->
                async {
                    val track = resolveQueryToPlayableTrack(seg.searchQuery)
                    seg.copy(matchedTrack = track)
                }
            }
            val discoverTracksDeferred = parsed.discoverWeeklyQueries.map { q ->
                async { resolveQueryToPlayableTrack(q) }
            }
            val resolvedSegments = resolvedSegmentsDeferred.awaitAll()
            val discoverTracks = discoverTracksDeferred.awaitAll()
                .filterNotNull()
                .distinctBy { it.id }

            parsed.copy(
                segments = resolvedSegments,
                discoverWeeklyTracks = discoverTracks
            )
        }
    }

    internal fun buildTasteDrivenFallbackScript(
        summary: TasteProfileSummary,
        moodPromptOverride: String?
    ): AiDjShowPayload {
        val artists = summary.topArtists.ifEmpty { listOf("Diljit Dosanjh", "Arijit Singh", "Karan Aujla") }
        val moods = summary.topMoods.ifEmpty { listOf(MusicMood.PUNJABI, MusicMood.BOLLYWOOD, MusicMood.PARTY_DJ) }
        val focusLabel = moodPromptOverride?.takeIf { it.isNotBlank() } ?: moods.first().label

        val baseQueries = buildList {
            if (!moodPromptOverride.isNullOrBlank()) {
                add("$moodPromptOverride latest hits")
            }
            artists.take(3).forEach { artist ->
                add("$artist best songs")
            }
            moods.take(2).forEach { mood ->
                add("${mood.label} superhit songs")
            }
        }.distinct().take(5)

        val segments = baseQueries.mapIndexed { index, q ->
            val mood = moods.getOrElse(index % moods.size) { MusicMood.ALL }
            val intro = when (index) {
                0 -> "Swagat hai DJ Naxora booth mein! Shuru karte hain $focusLabel vibe ke saath."
                1 -> "Aapke favourite artist mix se agla dhamakedar track aa raha hai."
                2 -> "Speed aur rhythm ko set rakhne ke liye ek fresh pick!"
                else -> "Yeh track aapke listening mood se bilkul match karega."
            }
            AiDjSegment(
                introLine = intro,
                vibeTitle = if (index == 0) focusLabel else mood.label,
                searchQuery = q,
                mood = mood
            )
        }

        val weeklyQueries = listOf(
            "${artists.firstOrNull() ?: "Diljit Dosanjh"} new trending song",
            "${artists.getOrNull(1) ?: "Arijit Singh"} soulful hit",
            "${moods.first().label} viral hits",
            "Karan Aujla latest Punjabi track",
            "Bollywood chill drive songs",
            "Shreya Ghoshal romantic hit"
        ).distinct()

        return AiDjShowPayload(
            hostGreeting = "Hey! DJ Naxora ready hai — aapki pasand ke hisaab se live $focusLabel mix taiyaar hai.",
            mixHeadline = "$focusLabel Mix",
            segments = segments,
            discoverWeeklyQueries = weeklyQueries
        )
    }

    private suspend fun resolveQueryToPlayableTrack(query: String): MusicTrack? {
        suspend fun searchBest(q: String): MusicTrack? {
            val res = MusicOnlineSearchService.searchOnlineSongs(q)
            val tracks = (res as? MusicOnlineSearchState.Results)?.tracks.orEmpty()
            return tracks.firstOrNull { !it.previewAudioUrl.isNullOrBlank() && !it.artworkUrl.isNullOrBlank() }
                ?: tracks.firstOrNull { !it.previewAudioUrl.isNullOrBlank() }
                ?: tracks.firstOrNull()
        }
        return try {
            val primary = searchBest(query)
            if (primary != null) {
                primary
            } else {
                val simplified = query.trim().split(Regex("\\s+")).take(3).joinToString(" ")
                if (simplified.isNotBlank() && !simplified.equals(query.trim(), ignoreCase = true)) {
                    searchBest(simplified)
                } else {
                    null
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }

    private fun parseAiDjJson(rawJson: String): AiDjShowPayload {
        val root = JSONObject(rawJson)
        val greeting = root.optString("hostGreeting", "Welcome back to your Naxora DJ booth!")
        val headline = root.optString("mixHeadline", "Your Custom Naxora Mix")

        val segmentsArr = root.optJSONArray("segments")
        val segments = buildList {
            if (segmentsArr != null) {
                for (i in 0 until segmentsArr.length()) {
                    val obj = segmentsArr.optJSONObject(i) ?: continue
                    val query = obj.optString("searchQuery").trim()
                    if (query.isBlank()) continue
                    val moodName = obj.optString("moodName")
                    val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL
                    add(
                        AiDjSegment(
                            introLine = obj.optString("introLine", "Spinning this next track for your vibe."),
                            vibeTitle = obj.optString("vibeTitle", "Fresh Spin"),
                            searchQuery = query,
                            mood = mood
                        )
                    )
                }
            }
        }

        val weeklyArr = root.optJSONArray("discoverWeeklyQueries")
        val weeklyQueries = buildList {
            if (weeklyArr != null) {
                for (i in 0 until weeklyArr.length()) {
                    val q = weeklyArr.optString(i).trim()
                    if (q.isNotBlank()) add(q)
                }
            }
        }

        return AiDjShowPayload(
            hostGreeting = greeting,
            mixHeadline = headline,
            segments = segments,
            discoverWeeklyQueries = weeklyQueries
        )
    }
}

/**
 * Clean on-device TextToSpeech wrapper for spoken DJ commentary intros with ducking callbacks.
 */
class DjVoiceSpeaker(
    context: Context,
    private val onSpeakingStateChanged: (Boolean) -> Unit = {}
) {
    private var tts: TextToSpeech? = null
    @Volatile
    private var isReady = false

    init {
        try {
            tts = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    try {
                        tts?.language = Locale("en", "IN")
                        tts?.setSpeechRate(1.02f)
                        tts?.setOnUtteranceProgressListener(object : android.speech.tts.UtteranceProgressListener() {
                            override fun onStart(utteranceId: String?) {
                                onSpeakingStateChanged(true)
                            }

                            override fun onDone(utteranceId: String?) {
                                onSpeakingStateChanged(false)
                            }

                            @Deprecated("Deprecated in Java")
                            override fun onError(utteranceId: String?) {
                                onSpeakingStateChanged(false)
                            }

                            override fun onError(utteranceId: String?, errorCode: Int) {
                                onSpeakingStateChanged(false)
                            }
                        })
                    } catch (_: Exception) {}
                    isReady = true
                }
            }
        } catch (_: Exception) {
            tts = null
        }
    }

    fun speak(line: String) {
        if (!isReady || line.isBlank()) return
        onSpeakingStateChanged(true)
        val result = tts?.speak(line, TextToSpeech.QUEUE_FLUSH, null, "dj_${System.currentTimeMillis()}")
        if (result != TextToSpeech.SUCCESS) {
            onSpeakingStateChanged(false)
        }
    }

    fun stop() {
        onSpeakingStateChanged(false)
        tts?.stop()
    }

    fun release() {
        onSpeakingStateChanged(false)
        tts?.stop()
        tts?.shutdown()
        tts = null
        isReady = false
    }
}
