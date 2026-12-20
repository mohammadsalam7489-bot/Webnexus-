package com.example.data.music

import androidx.annotation.Keep
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class TasteSignalType {
    PLAY,
    COMPLETE,
    REPEAT,
    SKIP,
    LIKE
}

data class MusicPlaylist(
    val id: String,
    val name: String,
    val description: String = "",
    val coverColorHex: Long = 0xFF1DB954L,
    val tracks: List<MusicTrack> = emptyList(),
    val updatedAtMs: Long = System.currentTimeMillis()
)

data class ListeningHistoryEntry(
    val eventId: String,
    val track: MusicTrack,
    val eventType: TasteSignalType,
    val listenedMs: Long,
    val timestampMs: Long
)

data class TasteProfileSummary(
    val totalPlays: Int = 0,
    val totalMinutes: Int = 0,
    val moodScores: Map<MusicMood, Double> = emptyMap(),
    val artistScores: Map<String, Double> = emptyMap(),
    val languageScores: Map<String, Double> = emptyMap(),
    val preferredBpm: Int = 108,
    val topMoods: List<MusicMood> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val topTracks: List<Pair<MusicTrack, Int>> = emptyList(),
    val followedArtists: Set<String> = emptySet(),
    val auraTitle: String = "Sonic Explorer",
    val auraSubtitle: String = "Play a few tracks to train your personal taste profile."
)

data class MadeForYouMix(
    val id: String,
    val title: String,
    val subtitle: String,
    val mood: MusicMood,
    val queryTerms: List<String>,
    val accentHex: Long,
    val tracks: List<MusicTrack> = emptyList()
)

data class WrappedSummary(
    val totalMinutes: Int,
    val totalPlays: Int,
    val uniqueArtistsCount: Int,
    val uniqueTracksCount: Int,
    val topArtists: List<Pair<String, Int>>,
    val topTracks: List<Pair<MusicTrack, Int>>,
    val topMood: MusicMood,
    val moodBreakdown: List<Pair<MusicMood, Int>>,
    val avgBpm: Int,
    val personaTitle: String,
    val personaTagline: String,
    val accentHex: Long
)

data class AiDjSegment(
    val introLine: String,
    val vibeTitle: String,
    val searchQuery: String,
    val mood: MusicMood,
    val matchedTrack: MusicTrack? = null
)

data class AiDjShowPayload(
    val hostGreeting: String,
    val mixHeadline: String,
    val segments: List<AiDjSegment>,
    val discoverWeeklyQueries: List<String>,
    val discoverWeeklyTracks: List<MusicTrack> = emptyList()
)

data class ArtistAlbumSummary(
    val id: String,
    val title: String,
    val artist: String,
    val year: String,
    val artworkUrl: String?,
    val tracks: List<MusicTrack>
)

data class ArtistProfileBundle(
    val artistName: String,
    val bioTagline: String,
    val topTracks: List<MusicTrack>,
    val albums: List<ArtistAlbumSummary>,
    val relatedArtists: List<String>,
    val artworkUrl: String? = null,
    val fansLabel: String? = null,
    val biography: String? = null
)

data class PodcastShow(
    val showId: String,
    val title: String,
    val author: String,
    val category: String,
    val artworkUrl: String?,
    val feedUrl: String?
)

// --- Firestore Serialized Models ---

@Keep
@IgnoreExtraProperties
data class CloudPlaylistDoc(
    @DocumentId val docId: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val coverColorHex: Long = 0xFF1DB954L,
    val tracks: List<Map<String, Any?>> = emptyList(),
    val trackCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class BlendProfileDoc(
    @DocumentId val docId: String = "",
    val ownerId: String = "",
    val shareCode: String = "",
    val displayName: String = "",
    val topMoods: List<String> = emptyList(),
    val topArtists: List<String> = emptyList(),
    val topTrackTitles: List<String> = emptyList(),
    val seedTracks: List<Map<String, Any?>> = emptyList(),
    val totalMinutes: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CollabPlaylistDoc(
    @DocumentId val docId: String = "",
    val ownerId: String = "",
    val inviteCode: String = "",
    val title: String = "",
    val memberUids: List<String> = emptyList(),
    val memberNames: List<String> = emptyList(),
    val tracks: List<Map<String, Any?>> = emptyList(),
    val joinOpen: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class JamRoomDoc(
    @DocumentId val docId: String = "",
    val hostId: String = "",
    val hostName: String = "",
    val roomCode: String = "",
    val status: String = "ACTIVE",
    val participantUids: List<String> = emptyList(),
    val participantNames: List<String> = emptyList(),
    val currentTrack: Map<String, Any?>? = null,
    val playingState: Boolean = false,
    val positionMs: Long = 0L,
    val queueTracks: List<Map<String, Any?>> = emptyList(),
    val lastReaction: String? = null,
    val lastReactionBy: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

// --- Track Map Serialization (Never uses top-level "id" key to stay @DocumentId-safe) ---

fun MusicTrack.toFirestoreMap(): Map<String, Any> = mapOf(
    "trackId" to id.take(120),
    "title" to title.take(180),
    "artist" to artist.take(140),
    "album" to album.take(140),
    "moodName" to mood.name,
    "language" to language.take(50),
    "durationLabel" to durationLabel.take(20),
    "durationMillis" to durationMillis.coerceAtLeast(0L),
    "bpm" to bpm.coerceIn(40, 260),
    "artworkUrl" to artworkUrl?.take(500),
    "previewUrl" to previewAudioUrl?.take(1000),
    "accentHex" to accentHex,
    "sourceBadge" to sourceBadge.take(40)
).filterValues { it != null } as Map<String, Any>

fun trackFromFirestoreMap(raw: Map<String, Any?>?): MusicTrack? {
    if (raw == null) return null
    val trackId = (raw["trackId"] as? String)?.trim().orEmpty()
    val title = (raw["title"] as? String)?.trim().orEmpty()
    if (trackId.isBlank() || title.isBlank()) return null
    val artist = (raw["artist"] as? String)?.trim().orEmpty().ifBlank { "Artist" }
    val album = (raw["album"] as? String)?.trim().orEmpty().ifBlank { "Single" }
    val moodName = (raw["moodName"] as? String)?.trim().orEmpty()
    val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL
    val language = (raw["language"] as? String)?.trim().orEmpty().ifBlank { "Music" }
    val durationLabel = (raw["durationLabel"] as? String)?.trim().orEmpty().ifBlank { "Full" }
    val durationMillis = (raw["durationMillis"] as? Number)?.toLong() ?: 180_000L
    val bpm = (raw["bpm"] as? Number)?.toInt() ?: 108
    val artworkUrl = (raw["artworkUrl"] as? String)?.trim()?.takeIf { it.isNotBlank() }
    val previewUrl = (raw["previewUrl"] as? String)?.trim()?.takeIf { it.isNotBlank() }
    val accentHex = (raw["accentHex"] as? Number)?.toLong() ?: 0xFF1DB954L
    val sourceBadge = (raw["sourceBadge"] as? String)?.trim().orEmpty().ifBlank { "Full • Synced" }

    return MusicTrack(
        id = trackId,
        title = title,
        artist = artist,
        album = album,
        mood = mood,
        language = language,
        durationLabel = durationLabel,
        durationMillis = durationMillis,
        bpm = bpm,
        artworkUrl = artworkUrl,
        previewAudioUrl = previewUrl,
        externalListenUrl = "",
        accentHex = accentHex,
        isOnlineLive = previewUrl?.startsWith("http") == true || previewUrl?.startsWith("webyt://") == true,
        isFullStream = true,
        sourceBadge = sourceBadge,
        isLiveRadio = false
    )
}
