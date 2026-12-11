package com.example.data.local

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson

/**
 * Safely imports user-selected local audio files (MP3/M4A/WAV/FLAC/OGG) via Android's
 * zero-permission Storage Access Framework (SAF) and persists metadata across restarts.
 */
object LocalPhoneAudioHelper {

    private const val PREF_SAVED_PHONE_TRACKS = "saved_phone_tracks_json"

    fun importAudioUris(context: Context, uris: List<Uri>): List<MusicTrack> {
        val resolver = context.contentResolver
        return uris.mapNotNull { uri ->
            try {
                try {
                    resolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                } catch (_: SecurityException) {
                    // Some providers only grant session-scoped read access; still allow immediate playback
                }

                var displayName = ""
                resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0) displayName = cursor.getString(idx).orEmpty()
                    }
                }

                var metaTitle = ""
                var metaArtist = ""
                var metaAlbum = ""
                var durationMs = 0L

                val mmr = MediaMetadataRetriever()
                try {
                    mmr.setDataSource(context, uri)
                    metaTitle = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE).orEmpty().trim()
                    metaArtist = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST).orEmpty().trim()
                    metaAlbum = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM).orEmpty().trim()
                    durationMs = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                } catch (_: Exception) {
                } finally {
                    try {
                        mmr.release()
                    } catch (_: Exception) {
                    }
                }

                val fallbackTitle = displayName
                    .substringBeforeLast('.')
                    .replace('_', ' ')
                    .trim()
                    .ifBlank { "My Audio Track" }

                val finalTitle = metaTitle.ifBlank { fallbackTitle }
                val finalArtist = metaArtist.ifBlank { "Phone Audio" }
                val finalAlbum = metaAlbum.ifBlank { "Local Device MP3" }
                val safeDurationMs = durationMs.coerceAtLeast(1_000L)
                val sec = safeDurationMs / 1000L
                val durationLabel = if (durationMs > 0L) "%d:%02d".format(sec / 60L, sec % 60L) else "Full"
                val uriStr = uri.toString()

                MusicTrack(
                    id = "phone_${uriStr.hashCode()}",
                    title = finalTitle,
                    artist = finalArtist,
                    album = finalAlbum,
                    mood = MusicMood.ALL,
                    language = "Offline MP3",
                    durationLabel = durationLabel,
                    durationMillis = safeDurationMs,
                    bpm = 100,
                    artworkUrl = null,
                    previewAudioUrl = uriStr,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(finalTitle, finalArtist),
                    accentHex = 0xFF22E58A,
                    isOnlineLive = false,
                    isFullStream = true,
                    sourceBadge = "Offline • Ad-Free",
                    releaseYear = "Local"
                )
            } catch (_: Exception) {
                null
            }
        }
    }

    fun serializeTracks(tracks: List<MusicTrack>): String {
        val sb = StringBuilder()
        sb.append('[')
        tracks.forEachIndexed { idx, t ->
            if (idx > 0) sb.append(',')
            sb.append('{')
            sb.append("\"id\":").append(SimpleJson.escape(t.id)).append(',')
            sb.append("\"title\":").append(SimpleJson.escape(t.title)).append(',')
            sb.append("\"artist\":").append(SimpleJson.escape(t.artist)).append(',')
            sb.append("\"album\":").append(SimpleJson.escape(t.album)).append(',')
            sb.append("\"durationLabel\":").append(SimpleJson.escape(t.durationLabel)).append(',')
            sb.append("\"durationMillis\":").append(t.durationMillis).append(',')
            sb.append("\"uri\":").append(SimpleJson.escape(t.previewAudioUrl.orEmpty()))
            sb.append('}')
        }
        sb.append(']')
        return sb.toString()
    }

    @Suppress("UNCHECKED_CAST")
    fun deserializeTracks(rawJson: String): List<MusicTrack> {
        if (rawJson.isBlank()) return emptyList()
        return try {
            val arr = SimpleJson.parse(rawJson) as? List<Any?> ?: return emptyList()
            arr.mapNotNull { entry ->
                val obj = entry as? Map<String, Any?> ?: return@mapNotNull null
                val uri = (obj["uri"] as? String)?.trim().orEmpty()
                val title = (obj["title"] as? String)?.trim().orEmpty()
                if (uri.isBlank() || title.isBlank()) return@mapNotNull null
                val artist = (obj["artist"] as? String)?.trim().orEmpty().ifBlank { "Phone Audio" }
                val album = (obj["album"] as? String)?.trim().orEmpty().ifBlank { "Local Device MP3" }
                val id = (obj["id"] as? String)?.trim().orEmpty().ifBlank { "phone_${uri.hashCode()}" }
                val durationLabel = (obj["durationLabel"] as? String)?.trim().orEmpty().ifBlank { "Full" }
                val durationMillis = (obj["durationMillis"] as? Number)?.toLong() ?: 180_000L

                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    mood = MusicMood.ALL,
                    language = "Offline MP3",
                    durationLabel = durationLabel,
                    durationMillis = durationMillis,
                    bpm = 100,
                    artworkUrl = null,
                    previewAudioUrl = uri,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = 0xFF22E58A,
                    isOnlineLive = false,
                    isFullStream = true,
                    sourceBadge = "Offline • Ad-Free",
                    releaseYear = "Local"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadSavedPhoneTracks(context: Context): List<MusicTrack> {
        val prefs = context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
        return deserializeTracks(prefs.getString(PREF_SAVED_PHONE_TRACKS, "").orEmpty())
    }

    fun savePhoneTracks(context: Context, tracks: List<MusicTrack>) {
        val prefs = context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString(PREF_SAVED_PHONE_TRACKS, serializeTracks(tracks)).apply()
    }
}
