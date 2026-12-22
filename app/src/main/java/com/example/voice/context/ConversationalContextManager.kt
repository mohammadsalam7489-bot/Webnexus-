package com.example.voice.context

import com.example.data.music.TasteProfileSummary
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.voice.stt.VoiceLanguageOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class VoiceTurnRole {
    USER,
    ASSISTANT
}

data class VoiceTurn(
    val id: String,
    val role: VoiceTurnRole,
    val text: String,
    val languageTag: String = "en-IN",
    val statusBadge: String? = null,
    val attachedTrack: MusicTrack? = null,
    val timestampMs: Long = System.currentTimeMillis()
)

data class NowPlayingSnapshot(
    val title: String = "",
    val artist: String = "",
    val album: String = "",
    val mood: MusicMood = MusicMood.ALL,
    val isPlaying: Boolean = false,
    val isFavorite: Boolean = false,
    val volumePercent: Int = 70
)

data class VoiceConversationState(
    val turns: List<VoiceTurn> = emptyList(),
    val preferredLanguage: VoiceLanguageOption = VoiceLanguageOption.AUTO,
    val activeLanguageTag: String = "en-IN",
    val pendingClarificationTopic: String? = null,
    val pendingOptions: List<String> = emptyList(),
    val lastArtist: String? = null,
    val lastMood: MusicMood? = null,
    val lastGenre: String? = null,
    val lastQuery: String? = null,
    val nowPlaying: NowPlayingSnapshot = NowPlayingSnapshot(),
    val tasteProfile: TasteProfileSummary? = null
)

/**
 * Module 4: Conversational Context Manager.
 * Maintains multi-turn voice dialog memory, follow-up clarification slots
 * (e.g., "I want party music" -> "Bollywood or Punjabi?" -> "Punjabi"),
 * preferred Indian response language, and active playback snapshot.
 */
class ConversationalContextManager {

    private val _state = MutableStateFlow(VoiceConversationState())
    val state: StateFlow<VoiceConversationState> = _state.asStateFlow()

    fun setPreferredLanguage(option: VoiceLanguageOption) {
        _state.value = _state.value.copy(
            preferredLanguage = option,
            activeLanguageTag = option.ttsLanguageCode
        )
    }

    fun updateNowPlaying(
        track: MusicTrack?,
        isPlaying: Boolean,
        isFavorite: Boolean,
        volumePercent: Int
    ) {
        _state.value = _state.value.copy(
            nowPlaying = NowPlayingSnapshot(
                title = track?.title.orEmpty(),
                artist = track?.artist.orEmpty(),
                album = track?.album.orEmpty(),
                mood = track?.mood ?: MusicMood.ALL,
                isPlaying = isPlaying,
                isFavorite = isFavorite,
                volumePercent = volumePercent
            )
        )
    }

    fun updateTasteProfile(summary: TasteProfileSummary) {
        _state.value = _state.value.copy(tasteProfile = summary)
    }

    fun appendUserTurn(text: String, languageTag: String = _state.value.activeLanguageTag) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        val nextTurns = (_state.value.turns + VoiceTurn(
            id = "u_${System.currentTimeMillis()}_${_state.value.turns.size}",
            role = VoiceTurnRole.USER,
            text = cleaned,
            languageTag = languageTag
        )).takeLast(14)
        _state.value = _state.value.copy(turns = nextTurns)
    }

    fun appendAssistantTurn(
        text: String,
        languageTag: String = _state.value.activeLanguageTag,
        statusBadge: String? = null,
        attachedTrack: MusicTrack? = null
    ) {
        val cleaned = text.trim()
        if (cleaned.isBlank()) return
        val nextTurns = (_state.value.turns + VoiceTurn(
            id = "a_${System.currentTimeMillis()}_${_state.value.turns.size}",
            role = VoiceTurnRole.ASSISTANT,
            text = cleaned,
            languageTag = languageTag,
            statusBadge = statusBadge,
            attachedTrack = attachedTrack
        )).takeLast(14)
        _state.value = _state.value.copy(turns = nextTurns)
    }

    fun recordResolvedMusicFocus(
        artist: String? = null,
        mood: MusicMood? = null,
        genre: String? = null,
        query: String? = null,
        detectedLanguageTag: String? = null,
        clearPendingClarification: Boolean = true
    ) {
        val current = _state.value
        val nextLang = if (current.preferredLanguage == VoiceLanguageOption.AUTO && !detectedLanguageTag.isNullOrBlank()) {
            detectedLanguageTag
        } else {
            current.activeLanguageTag
        }
        _state.value = current.copy(
            lastArtist = artist?.takeIf { it.isNotBlank() } ?: current.lastArtist,
            lastMood = mood?.takeIf { it != MusicMood.ALL } ?: current.lastMood,
            lastGenre = genre?.takeIf { it.isNotBlank() } ?: current.lastGenre,
            lastQuery = query?.takeIf { it.isNotBlank() } ?: current.lastQuery,
            activeLanguageTag = nextLang,
            pendingClarificationTopic = if (clearPendingClarification) null else current.pendingClarificationTopic,
            pendingOptions = if (clearPendingClarification) emptyList() else current.pendingOptions
        )
    }

    fun setPendingClarification(
        topic: String,
        options: List<String>,
        detectedLanguageTag: String? = null
    ) {
        val current = _state.value
        val nextLang = if (current.preferredLanguage == VoiceLanguageOption.AUTO && !detectedLanguageTag.isNullOrBlank()) {
            detectedLanguageTag
        } else {
            current.activeLanguageTag
        }
        _state.value = current.copy(
            pendingClarificationTopic = topic,
            pendingOptions = options,
            activeLanguageTag = nextLang
        )
    }

    fun clearConversation() {
        val current = _state.value
        _state.value = VoiceConversationState(
            preferredLanguage = current.preferredLanguage,
            activeLanguageTag = current.preferredLanguage.ttsLanguageCode,
            nowPlaying = current.nowPlaying
        )
    }

    fun buildPromptContext(
        availablePlaylistNames: List<String>,
        isGamingModeActive: Boolean
    ): String {
        val st = _state.value
        return buildString {
            appendLine("Preferred UI Language Setting: ${st.preferredLanguage.displayName} (${st.preferredLanguage.bcp47Tag})")
            appendLine("Free Fire Gaming Mode Active: $isGamingModeActive")
            if (st.nowPlaying.title.isNotBlank()) {
                appendLine(
                    "Currently Loaded Track: \"${st.nowPlaying.title}\" by ${st.nowPlaying.artist} " +
                        "(Album: ${st.nowPlaying.album}, Playing: ${st.nowPlaying.isPlaying}, " +
                        "Favorite: ${st.nowPlaying.isFavorite}, Volume: ${st.nowPlaying.volumePercent}%)"
                )
            } else {
                appendLine("Currently Loaded Track: NONE (nothing is playing yet), Volume: ${st.nowPlaying.volumePercent}%")
            }
            if (availablePlaylistNames.isNotEmpty()) {
                appendLine("User Playlists: ${availablePlaylistNames.take(10).joinToString(", ")}")
            }
            st.tasteProfile?.let { taste ->
                val artists = taste.topArtists.take(5)
                val moods = taste.topMoods.take(4).map { it.label }
                if (artists.isNotEmpty() || moods.isNotEmpty()) {
                    appendLine(
                        "User Personal Music Taste -> Top Artists: ${artists.joinToString(", ").ifBlank { "-" }}, " +
                            "Favorite Moods: ${moods.joinToString(", ").ifBlank { "-" }}, " +
                            "Preferred Tempo: ${taste.preferredBpm} BPM, Persona: ${taste.auraTitle}"
                    )
                }
            }
            if (!st.pendingClarificationTopic.isNullOrBlank()) {
                appendLine(
                    "PENDING CLARIFICATION: Naxora just asked the user about \"${st.pendingClarificationTopic}\" " +
                        "with choices: ${st.pendingOptions.joinToString(" OR ")}. " +
                        "If the user replies briefly (e.g., \"Punjabi\", \"Bollywood\", \"yes\", \"second one\"), " +
                        "combine it with \"${st.pendingClarificationTopic}\" and execute PLAY_MOOD / PLAY_GENRE immediately!"
                )
            }
            if (!st.lastArtist.isNullOrBlank() || st.lastMood != null || !st.lastGenre.isNullOrBlank()) {
                appendLine(
                    "Recent Music Context -> Artist: ${st.lastArtist ?: "-"}, " +
                        "Mood: ${st.lastMood?.label ?: "-"}, Genre: ${st.lastGenre ?: "-"}, Query: ${st.lastQuery ?: "-"}"
                )
            }
            val recentTurns = st.turns.takeLast(6)
            if (recentTurns.isNotEmpty()) {
                appendLine("Recent Conversation Turns:")
                recentTurns.forEach { t ->
                    appendLine("${t.role.name}: ${t.text}")
                }
            }
        }.trim()
    }
}
