package com.example.service

import android.net.Uri
import android.os.Bundle
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import com.example.model.MusicMood
import com.example.model.MusicTrack

/**
 * Bidirectional mapper between [MusicTrack] and Media3 [MediaItem] so
 * [MusicPlaybackService] and the Android system notification / lock screen
 * carry full track metadata, cover art URI, and live-radio flags even when
 * the app UI is closed or recreated.
 */
object MusicMediaMapper {

    private const val EXTRA_TRACK_ID = "wn_track_id"
    private const val EXTRA_ALBUM = "wn_album"
    private const val EXTRA_MOOD = "wn_mood"
    private const val EXTRA_LANGUAGE = "wn_language"
    private const val EXTRA_DURATION_LABEL = "wn_duration_label"
    private const val EXTRA_DURATION_MILLIS = "wn_duration_millis"
    private const val EXTRA_BPM = "wn_bpm"
    private const val EXTRA_ARTWORK_URL = "wn_artwork_url"
    private const val EXTRA_PREVIEW_URL = "wn_preview_url"
    private const val EXTRA_EXTERNAL_URL = "wn_external_url"
    private const val EXTRA_ACCENT_HEX = "wn_accent_hex"
    private const val EXTRA_IS_ONLINE_LIVE = "wn_is_online_live"
    private const val EXTRA_IS_FULL_STREAM = "wn_is_full_stream"
    private const val EXTRA_SOURCE_BADGE = "wn_source_badge"
    private const val EXTRA_RELEASE_YEAR = "wn_release_year"
    private const val EXTRA_VIRAL_BADGE = "wn_viral_badge"
    private const val EXTRA_IS_LIVE_RADIO = "wn_is_live_radio"

    fun toMediaItem(track: MusicTrack, resolvedStreamUrl: String? = null): MediaItem? {
        val streamUri = resolvedStreamUrl?.takeIf { it.isNotBlank() }
            ?: track.previewAudioUrl?.takeIf { it.isNotBlank() }
            ?: return null

        val extras = Bundle().apply {
            putString(EXTRA_TRACK_ID, track.id)
            putString(EXTRA_ALBUM, track.album)
            putString(EXTRA_MOOD, track.mood.name)
            putString(EXTRA_LANGUAGE, track.language)
            putString(EXTRA_DURATION_LABEL, track.durationLabel)
            putLong(EXTRA_DURATION_MILLIS, track.durationMillis)
            putInt(EXTRA_BPM, track.bpm)
            putString(EXTRA_ARTWORK_URL, track.artworkUrl)
            putString(EXTRA_PREVIEW_URL, streamUri)
            putString(EXTRA_EXTERNAL_URL, track.externalListenUrl)
            putLong(EXTRA_ACCENT_HEX, track.accentHex)
            putBoolean(EXTRA_IS_ONLINE_LIVE, track.isOnlineLive)
            putBoolean(EXTRA_IS_FULL_STREAM, track.isFullStream)
            putString(EXTRA_SOURCE_BADGE, track.sourceBadge)
            putString(EXTRA_RELEASE_YEAR, track.releaseYear)
            putString(EXTRA_VIRAL_BADGE, track.viralBadge)
            putBoolean(EXTRA_IS_LIVE_RADIO, track.isLiveRadio)
        }

        val metadataBuilder = MediaMetadata.Builder()
            .setTitle(track.title)
            .setArtist(track.artist)
            .setAlbumTitle(track.album)
            .setDisplayTitle(track.title)
            .setSubtitle(track.artist)
            .setIsPlayable(true)
            .setIsBrowsable(false)
            .setExtras(extras)

        track.artworkUrl?.takeIf { it.startsWith("https://", ignoreCase = true) || it.startsWith("http://", ignoreCase = true) }
            ?.let { art ->
                metadataBuilder.setArtworkUri(Uri.parse(art))
            }

        return MediaItem.Builder()
            .setMediaId(track.id)
            .setUri(streamUri)
            .setMediaMetadata(metadataBuilder.build())
            .build()
    }

    fun fromMediaItem(item: MediaItem?): MusicTrack? {
        if (item == null) return null
        val meta = item.mediaMetadata
        val extras = meta.extras
        val id = extras?.getString(EXTRA_TRACK_ID)?.takeIf { it.isNotBlank() }
            ?: item.mediaId.takeIf { it.isNotBlank() }
            ?: return null

        val moodName = extras?.getString(EXTRA_MOOD)
        val mood = MusicMood.entries.firstOrNull { it.name == moodName } ?: MusicMood.ALL
        val title = meta.title?.toString()?.takeIf { it.isNotBlank() } ?: "Playing Track"
        val artist = meta.artist?.toString()?.takeIf { it.isNotBlank() } ?: "WebNexus Studio"
        val album = extras?.getString(EXTRA_ALBUM)?.takeIf { it.isNotBlank() }
            ?: meta.albumTitle?.toString()
            ?: "WebNexus Music"

        return MusicTrack(
            id = id,
            title = title,
            artist = artist,
            album = album,
            mood = mood,
            language = extras?.getString(EXTRA_LANGUAGE) ?: "Full Audio",
            durationLabel = extras?.getString(EXTRA_DURATION_LABEL) ?: "Full",
            durationMillis = extras?.getLong(EXTRA_DURATION_MILLIS) ?: 0L,
            bpm = extras?.getInt(EXTRA_BPM) ?: 100,
            artworkUrl = extras?.getString(EXTRA_ARTWORK_URL) ?: meta.artworkUri?.toString(),
            previewAudioUrl = extras?.getString(EXTRA_PREVIEW_URL) ?: item.localConfiguration?.uri?.toString(),
            externalListenUrl = extras?.getString(EXTRA_EXTERNAL_URL) ?: "",
            accentHex = extras?.getLong(EXTRA_ACCENT_HEX) ?: 0xFF00E5FF,
            isOnlineLive = extras?.getBoolean(EXTRA_IS_ONLINE_LIVE) ?: true,
            isFullStream = extras?.getBoolean(EXTRA_IS_FULL_STREAM) ?: true,
            sourceBadge = extras?.getString(EXTRA_SOURCE_BADGE) ?: "Full • Ad-Free",
            releaseYear = extras?.getString(EXTRA_RELEASE_YEAR) ?: "2026",
            viralBadge = extras?.getString(EXTRA_VIRAL_BADGE),
            isLiveRadio = extras?.getBoolean(EXTRA_IS_LIVE_RADIO) ?: false
        )
    }
}
