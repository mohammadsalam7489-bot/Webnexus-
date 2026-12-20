package com.example.data.local

import android.content.Context
import android.os.Environment
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicMood
import com.example.model.MusicTrack
import com.example.util.SimpleJson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream
import java.net.URI
import java.util.concurrent.TimeUnit

/**
 * 100% Free, Subscription-Free Offline Music Manager.
 *
 * Leaves Spotify's restrictive paid model behind:
 * 1. ZERO COST / NO SUBSCRIPTION: Download any online track (JioSaavn 320kbps, Audius, Archive, etc.)
 *    directly to high-quality local storage.
 * 2. NO DRM EXPIRATION: Files stay permanent without Spotify's 30-day online check-in killswitch.
 * 3. NO ADS & UNLIMITED SKIPS: Full offline repeat, shuffle, and instant 0ms track switching.
 * 4. MOOD RGB COCKPIT OFFLINE: Full Supercar Cockpit (Hyper Tach, Carbon GT, Pure OLED)
 *    and beat-reactive 4-corner neon lasers operate fully in offline airplane mode.
 * 5. DEVICE MP3 HARMONY: Merges user-imported phone MP3s and downloaded tracks into one unified vault.
 */
object OfflineMusicManager {

    private const val PREF_OFFLINE_TRACKS = "saved_offline_downloads_json"
    private const val OFFLINE_DIR_NAME = "webnexus_offline_music"

    private val client: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(45, TimeUnit.SECONDS)
            .followRedirects(true)
            .build()
    }

    private val _downloadedTracks = MutableStateFlow<List<MusicTrack>>(emptyList())
    val downloadedTracks: StateFlow<List<MusicTrack>> = _downloadedTracks.asStateFlow()

    private val _downloadingIds = MutableStateFlow<Set<String>>(emptySet())
    val downloadingIds: StateFlow<Set<String>> = _downloadingIds.asStateFlow()

    private var isInitialized = false

    fun init(context: Context) {
        if (!isInitialized) {
            _downloadedTracks.value = loadDownloadedTracks(context)
            isInitialized = true
        }
    }

    fun isDownloaded(trackId: String): Boolean {
        val clean = trackId.removePrefix("offline_")
        return _downloadedTracks.value.any {
            it.id == trackId || it.id == "offline_$clean" || it.id.removePrefix("offline_") == clean
        }
    }

    fun isDownloading(trackId: String): Boolean {
        val clean = trackId.removePrefix("offline_")
        return _downloadingIds.value.any {
            it == trackId || it == clean || it.removePrefix("offline_") == clean
        }
    }

    fun getDownloadedTrack(trackId: String): MusicTrack? {
        val clean = trackId.removePrefix("offline_")
        return _downloadedTracks.value.firstOrNull {
            it.id == trackId || it.id == "offline_$clean" || it.id.removePrefix("offline_") == clean
        }
    }

    fun getOfflineDirectory(context: Context): File {
        val extDir = context.getExternalFilesDir(Environment.DIRECTORY_MUSIC)
        val dir = if (extDir != null && (extDir.exists() || extDir.mkdirs())) {
            File(extDir, OFFLINE_DIR_NAME)
        } else {
            File(context.filesDir, OFFLINE_DIR_NAME)
        }
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    suspend fun downloadTrack(
        context: Context,
        track: MusicTrack,
        onStatus: (String) -> Unit = {}
    ): Result<MusicTrack> = withContext(Dispatchers.IO) {
        val cleanId = track.id.removePrefix("offline_")
        if (track.isLiveRadio) {
            return@withContext Result.failure(IllegalArgumentException("24/7 Live Radio cannot be downloaded as an offline track."))
        }

        // Already downloaded check
        val existing = getDownloadedTrack(cleanId)
        if (existing != null) {
            val fileExists = try {
                val uri = existing.previewAudioUrl.orEmpty()
                if (uri.startsWith("file:")) {
                    val f = File(URI(uri))
                    f.exists() && f.length() > 1024L
                } else {
                    true
                }
            } catch (_: Exception) {
                false
            }
            if (fileExists) {
                onStatus("Already in Offline Vault")
                return@withContext Result.success(existing)
            }
        }

        _downloadingIds.value = _downloadingIds.value + cleanId
        onStatus("Resolving full audio stream...")
        try {
            var streamUrl = track.previewAudioUrl.orEmpty()
            if (streamUrl.startsWith("webyt://") || streamUrl.isBlank()) {
                val resolved = MusicOnlineSearchService.resolveFinalStreamUrl(track.previewAudioUrl.orEmpty())
                if (!resolved.isNullOrBlank()) {
                    streamUrl = resolved
                }
            }
            if (!track.isFullStream && !track.isLiveRadio) {
                MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist)?.let { full ->
                    streamUrl = full
                }
            }

            if (streamUrl.isBlank() || streamUrl.startsWith("content://") || streamUrl.startsWith("file://")) {
                throw IllegalStateException("Stream URL is not downloadable: $streamUrl")
            }

            onStatus("Downloading audio...")
            val dir = getOfflineDirectory(context)
            val extension = when {
                streamUrl.contains(".mp4", ignoreCase = true) || streamUrl.contains("saavn", ignoreCase = true) -> "m4a"
                streamUrl.contains(".m4a", ignoreCase = true) -> "m4a"
                streamUrl.contains(".flac", ignoreCase = true) -> "flac"
                streamUrl.contains(".ogg", ignoreCase = true) -> "ogg"
                else -> "mp3"
            }
            val safeId = cleanId.replace(Regex("[^a-zA-Z0-9_]"), "_").take(48)
            val targetFile = File(dir, "offline_${safeId}.$extension")

            val request = Request.Builder()
                .url(streamUrl)
                .header("User-Agent", "NaxoraMusic/1.0 (Android; OfflineVault)")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    throw IllegalStateException("HTTP error ${response.code} during audio download")
                }
                val body = response.body ?: throw IllegalStateException("Empty audio response body")
                FileOutputStream(targetFile).use { fos ->
                    body.byteStream().copyTo(fos)
                }
            }

            val localUri = targetFile.toURI().toString()
            val offlineTrack = track.copy(
                id = "offline_$cleanId",
                previewAudioUrl = localUri,
                isOnlineLive = false,
                isFullStream = true,
                sourceBadge = "Offline • 320kbps",
                language = track.language.ifBlank { "Offline Audio" }
            )

            val current = _downloadedTracks.value.filterNot {
                it.id == offlineTrack.id || it.id == cleanId
            }
            val updated = current + offlineTrack
            _downloadedTracks.value = updated
            saveDownloadedTracks(context, updated)

            onStatus("Saved to Offline Vault!")
            Result.success(offlineTrack)
        } catch (e: Exception) {
            runCatching {
                val safeId = cleanId.replace(Regex("[^a-zA-Z0-9_]"), "_").take(48)
                getOfflineDirectory(context).listFiles()?.forEach { f ->
                    if (f.name.startsWith("offline_${safeId}.") && f.length() < 1024L) {
                        f.delete()
                    }
                }
            }
            Result.failure(e)
        } finally {
            _downloadingIds.value = _downloadingIds.value - cleanId
        }
    }

    fun removeDownloadedTrack(context: Context, trackId: String): Boolean {
        val clean = trackId.removePrefix("offline_")
        val match = _downloadedTracks.value.firstOrNull {
            it.id == trackId || it.id == "offline_$clean" || it.id.removePrefix("offline_") == clean
        } ?: return false

        try {
            val uriStr = match.previewAudioUrl.orEmpty()
            if (uriStr.startsWith("file:")) {
                val f = File(URI(uriStr))
                if (f.exists()) f.delete()
            }
        } catch (_: Exception) {
        }

        val updated = _downloadedTracks.value.filterNot { it.id == match.id }
        _downloadedTracks.value = updated
        saveDownloadedTracks(context, updated)
        return true
    }

    fun clearAllDownloads(context: Context) {
        try {
            val dir = getOfflineDirectory(context)
            dir.listFiles()?.forEach { if (it.isFile) it.delete() }
        } catch (_: Exception) {
        }
        _downloadedTracks.value = emptyList()
        saveDownloadedTracks(context, emptyList())
    }

    fun getOfflineTotalSizeBytes(context: Context): Long {
        return try {
            val dir = getOfflineDirectory(context)
            dir.walkTopDown().filter { it.isFile }.sumOf { it.length() }
        } catch (_: Exception) {
            0L
        }
    }

    fun formatBytes(bytes: Long): String {
        return when {
            bytes <= 0L -> "0 MB"
            bytes < 1024 * 1024 -> "%.1f KB".format(bytes / 1024.0)
            bytes < 1024 * 1024 * 1024 -> "%.1f MB".format(bytes / (1024.0 * 1024.0))
            else -> "%.2f GB".format(bytes / (1024.0 * 1024.0 * 1024.0))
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
            sb.append("\"mood\":").append(SimpleJson.escape(t.mood.name)).append(',')
            sb.append("\"language\":").append(SimpleJson.escape(t.language)).append(',')
            sb.append("\"durationLabel\":").append(SimpleJson.escape(t.durationLabel)).append(',')
            sb.append("\"durationMillis\":").append(t.durationMillis).append(',')
            sb.append("\"bpm\":").append(t.bpm).append(',')
            sb.append("\"artworkUrl\":").append(SimpleJson.escape(t.artworkUrl.orEmpty())).append(',')
            sb.append("\"uri\":").append(SimpleJson.escape(t.previewAudioUrl.orEmpty())).append(',')
            sb.append("\"accentHex\":").append(t.accentHex)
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
                val artist = (obj["artist"] as? String)?.trim().orEmpty().ifBlank { "Offline Artist" }
                val album = (obj["album"] as? String)?.trim().orEmpty().ifBlank { "Offline Vault" }
                val id = (obj["id"] as? String)?.trim().orEmpty().ifBlank { "offline_${uri.hashCode()}" }
                val moodName = (obj["mood"] as? String)?.trim().orEmpty()
                val mood = try {
                    MusicMood.valueOf(moodName)
                } catch (_: Exception) {
                    MusicMood.ALL
                }
                val language = (obj["language"] as? String)?.trim().orEmpty().ifBlank { "Offline Audio" }
                val durationLabel = (obj["durationLabel"] as? String)?.trim().orEmpty().ifBlank { "Full" }
                val durationMillis = (obj["durationMillis"] as? Number)?.toLong() ?: 180_000L
                val bpm = (obj["bpm"] as? Number)?.toInt() ?: 110
                val artworkUrl = (obj["artworkUrl"] as? String)?.trim()?.takeIf { it.isNotBlank() }
                val accentHex = (obj["accentHex"] as? Number)?.toLong() ?: 0xFF00E5FF

                MusicTrack(
                    id = id,
                    title = title,
                    artist = artist,
                    album = album,
                    mood = mood,
                    language = language,
                    durationLabel = durationLabel,
                    durationMillis = durationMillis,
                    bpm = bpm,
                    artworkUrl = artworkUrl,
                    previewAudioUrl = uri,
                    externalListenUrl = MusicCatalogRepository.buildYoutubeMusicSearchUrl(title, artist),
                    accentHex = accentHex,
                    isOnlineLive = false,
                    isFullStream = true,
                    sourceBadge = "Offline • 320kbps",
                    releaseYear = "Offline"
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadDownloadedTracks(context: Context): List<MusicTrack> {
        val prefs = context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
        val json = prefs.getString(PREF_OFFLINE_TRACKS, "").orEmpty()
        return deserializeTracks(json)
    }

    fun saveDownloadedTracks(context: Context, tracks: List<MusicTrack>) {
        val prefs = context.getSharedPreferences("webnexus_music_prefs", Context.MODE_PRIVATE)
        prefs.edit().putString(PREF_OFFLINE_TRACKS, serializeTracks(tracks)).apply()
    }
}
