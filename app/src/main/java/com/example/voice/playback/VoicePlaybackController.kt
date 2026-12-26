package com.example.voice.playback

import android.content.ComponentName
import android.content.Context
import android.media.AudioManager
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.example.data.local.MusicCatalogRepository
import com.example.data.music.BlockedTracksStore
import com.example.data.music.MusicLocalPlaylistStore
import com.example.data.music.MusicPlaylist
import com.example.data.music.TrackFilterLogic
import com.example.data.network.MusicOnlineSearchService
import com.example.model.MusicTrack
import com.example.service.MusicMediaMapper
import com.example.service.MusicPlaybackService
import com.example.voice.context.NowPlayingSnapshot
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

sealed interface PlaybackExecutionResult {
    data class Success(
        val track: MusicTrack,
        val detail: String
    ) : PlaybackExecutionResult

    data class Failure(val reason: String) : PlaybackExecutionResult
}

/**
 * UI bridge attached by [com.example.ui.screens.MusicPremiumScreen] when foregrounded.
 * When the UI is detached (background, locked screen, inside Free Fire),
 * [VoicePlaybackController] automatically falls back to direct [MusicPlaybackService] control.
 */
interface VoicePlaybackBridge {
    fun getMediaController(): MediaController?
    fun getFavoriteIds(): Set<String>
    fun getFavoriteTracks(): List<MusicTrack>
    fun getCustomPlaylists(): List<MusicPlaylist>
    fun getCachedMoodTracks(): List<MusicTrack>
    fun toggleFavorite(track: MusicTrack): Boolean
    fun playNext(): Boolean
    fun playPrevious(): Boolean
    fun setShuffle(enabled: Boolean)
    fun setRepeatMode(mode: Int)
    fun openGamingTab()
}

/**
 * Module 6: Music Playback Controller.
 * Executes verified playback actions against Media3 [MusicPlaybackService], controls device media volume,
 * manages shuffle/repeat/favourites/playlists, and NEVER confirms a song is playing until
 * ExoPlayer genuinely reports playback ready or active playing state.
 */
class VoicePlaybackController(private val context: Context) {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val playlistStore = MusicLocalPlaylistStore(appContext)
    private val blockedTracksStore = BlockedTracksStore(appContext)
    private val prefs = appContext.getSharedPreferences(BlockedTracksStore.PREFS_NAME, Context.MODE_PRIVATE)
    private val prewarmScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    private var prewarmJob: Job? = null

    @Volatile
    private var bridge: VoicePlaybackBridge? = null

    @Volatile
    private var directController: MediaController? = null

    fun getBlockedIds(): Set<String> = blockedTracksStore.loadBlockedIds()

    fun getBlockedKeys(): Set<String> = blockedTracksStore.loadBlockedKeys()

    fun attachBridge(playbackBridge: VoicePlaybackBridge) {
        this.bridge = playbackBridge
    }

    fun detachBridge(playbackBridge: VoicePlaybackBridge) {
        if (this.bridge === playbackBridge) {
            this.bridge = null
        }
    }

    suspend fun getOrConnectController(): MediaController? = withContext(Dispatchers.Main) {
        bridge?.getMediaController()?.let { return@withContext it }
        directController?.takeIf { it.isConnected }?.let { return@withContext it }

        val deferred = CompletableDeferred<MediaController?>()
        val token = SessionToken(appContext, ComponentName(appContext, MusicPlaybackService::class.java))
        val future = MediaController.Builder(appContext, token).buildAsync()
        future.addListener(
            {
                runCatching {
                    val controller = future.get()
                    directController = controller
                    deferred.complete(controller)
                }.onFailure {
                    deferred.complete(null)
                }
            },
            ContextCompat.getMainExecutor(appContext)
        )
        withTimeoutOrNull(3_000L) { deferred.await() }
    }

    fun getAvailablePlaylists(): List<MusicPlaylist> {
        return bridge?.getCustomPlaylists() ?: playlistStore.loadAll()
    }

    fun getFavoriteTracks(): List<MusicTrack> {
        bridge?.let { b ->
            val tracks = b.getFavoriteTracks()
            if (tracks.isNotEmpty()) return tracks
        }
        return emptyList()
    }

    fun getCachedMoodTracks(): List<MusicTrack> = bridge?.getCachedMoodTracks().orEmpty()

    fun openGamingModeTab() {
        bridge?.openGamingTab()
    }

    fun getVolumePercent(): Int {
        val am = audioManager ?: return 70
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC).coerceIn(0, max)
        return ((cur * 100f) / max.toFloat()).toInt()
    }

    fun adjustVolume(up: Boolean, steps: Int = 2): Int {
        val am = audioManager ?: return 70
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val cur = am.getStreamVolume(AudioManager.STREAM_MUSIC)
        val delta = steps.coerceIn(1, maxOf(1, max / 2))
        val target = if (up) (cur + delta).coerceAtMost(max) else (cur - delta).coerceAtLeast(0)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        return ((target * 100f) / max.toFloat()).toInt()
    }

    fun setVolumePercent(percent: Int): Int {
        val am = audioManager ?: return 70
        val clampedPct = percent.coerceIn(0, 100)
        val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
        val target = ((clampedPct / 100f) * max.toFloat()).toInt().coerceIn(0, max)
        runCatching {
            am.setStreamVolume(AudioManager.STREAM_MUSIC, target, 0)
        }
        return ((target * 100f) / max.toFloat()).toInt()
    }

    suspend fun getNowPlayingSnapshot(): NowPlayingSnapshot = withContext(Dispatchers.Main) {
        val controller = getOrConnectController()
        val track = MusicMediaMapper.fromMediaItem(controller?.currentMediaItem)
        val favIds = bridge?.getFavoriteIds()
            ?: prefs.getStringSet("favorite_track_ids", emptySet()).orEmpty()
        NowPlayingSnapshot(
            title = track?.title.orEmpty(),
            artist = track?.artist.orEmpty(),
            album = track?.album.orEmpty(),
            mood = track?.mood ?: com.example.model.MusicMood.ALL,
            isPlaying = controller?.isPlaying == true,
            isFavorite = track != null && track.id in favIds,
            volumePercent = getVolumePercent()
        )
    }

    suspend fun getCurrentTrack(): MusicTrack? = withContext(Dispatchers.Main) {
        MusicMediaMapper.fromMediaItem(getOrConnectController()?.currentMediaItem)
    }

    suspend fun pause(): Boolean = withContext(Dispatchers.Main) {
        val controller = getOrConnectController() ?: return@withContext false
        if (controller.mediaItemCount == 0 && !controller.isPlaying) return@withContext false
        controller.pause()
        true
    }

    suspend fun resume(): PlaybackExecutionResult = withContext(Dispatchers.Main) {
        val controller = getOrConnectController()
            ?: return@withContext PlaybackExecutionResult.Failure("Music player is starting up. Try again.")
        val current = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
            ?: return@withContext PlaybackExecutionResult.Failure("No song is loaded right now. Tell me a song to play.")
        if (controller.playbackState == Player.STATE_IDLE) {
            controller.prepare()
        }
        controller.play()
        val confirmed = awaitPlaybackConfirmation(controller)
        if (confirmed) {
            PlaybackExecutionResult.Success(current, "Resumed ${current.title}")
        } else {
            PlaybackExecutionResult.Failure("Couldn't resume ${current.title}. Want me to pick another song?")
        }
    }

    suspend fun replayCurrent(): PlaybackExecutionResult = withContext(Dispatchers.Main) {
        val controller = getOrConnectController()
            ?: return@withContext PlaybackExecutionResult.Failure("Player unavailable right now.")
        val current = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
            ?: return@withContext PlaybackExecutionResult.Failure("Nothing is playing right now to replay.")
        controller.seekTo(0L)
        if (controller.playbackState == Player.STATE_IDLE) {
            controller.prepare()
        }
        controller.play()
        val confirmed = awaitPlaybackConfirmation(controller)
        if (confirmed) {
            PlaybackExecutionResult.Success(current, "Replaying ${current.title}")
        } else {
            PlaybackExecutionResult.Failure("Failed to restart ${current.title}.")
        }
    }

    suspend fun nextTrack(): PlaybackExecutionResult = withContext(Dispatchers.Main) {
        val controller = getOrConnectController()
        if (controller != null && controller.hasNextMediaItem()) {
            controller.seekToNextMediaItem()
            controller.play()
            val confirmed = awaitPlaybackConfirmation(controller)
            val next = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
            if (confirmed && next != null) {
                return@withContext PlaybackExecutionResult.Success(next, "Playing ${next.title}")
            }
        }
        val handledByBridge = bridge?.playNext() == true
        if (handledByBridge) {
            delay(450L)
            val now = getCurrentTrack()
            if (now != null) {
                return@withContext PlaybackExecutionResult.Success(now, "Switched to ${now.title}")
            }
        }
        PlaybackExecutionResult.Failure("No upcoming song in the queue right now.")
    }

    suspend fun previousTrack(): PlaybackExecutionResult = withContext(Dispatchers.Main) {
        val controller = getOrConnectController()
        if (controller != null && (controller.hasPreviousMediaItem() || controller.mediaItemCount > 0)) {
            controller.seekToPreviousMediaItem()
            controller.play()
            val confirmed = awaitPlaybackConfirmation(controller)
            val prev = MusicMediaMapper.fromMediaItem(controller.currentMediaItem)
            if (confirmed && prev != null) {
                return@withContext PlaybackExecutionResult.Success(prev, "Playing ${prev.title}")
            }
        }
        val handledByBridge = bridge?.playPrevious() == true
        if (handledByBridge) {
            delay(450L)
            val now = getCurrentTrack()
            if (now != null) {
                return@withContext PlaybackExecutionResult.Success(now, "Back to ${now.title}")
            }
        }
        PlaybackExecutionResult.Failure("No previous track in the queue right now.")
    }

    suspend fun setShuffle(enabled: Boolean): Boolean = withContext(Dispatchers.Main) {
        bridge?.setShuffle(enabled)
        val controller = getOrConnectController()
        controller?.shuffleModeEnabled = enabled
        controller != null || bridge != null
    }

    suspend fun setRepeatMode(mode: Int): Boolean = withContext(Dispatchers.Main) {
        bridge?.setRepeatMode(mode)
        val controller = getOrConnectController()
        controller?.repeatMode = mode
        controller != null || bridge != null
    }

    suspend fun addCurrentToFavorites(): Pair<Boolean, MusicTrack?> = withContext(Dispatchers.Main) {
        val current = getCurrentTrack() ?: return@withContext false to null
        val b = bridge
        if (b != null) {
            val isNowFav = if (current.id in b.getFavoriteIds()) true else b.toggleFavorite(current)
            return@withContext isNowFav to current
        }
        val existing = prefs.getStringSet("favorite_track_ids", emptySet()).orEmpty().toMutableSet()
        existing.add(current.id)
        prefs.edit().putStringSet("favorite_track_ids", existing).apply()
        true to current
    }

    /**
     * Resolves playable streams from [rawTracks], sends them to Media3 [MediaController],
     * starts playback, and verifies real player readiness/playing state before confirming success.
     */
    suspend fun playTracksVerified(
        rawTracks: List<MusicTrack>,
        shuffle: Boolean = false,
        fillSpotifyRadioUpNext: Boolean = false,
        excludeTitleHints: Set<String> = emptySet()
    ): PlaybackExecutionResult {
        prewarmJob?.cancel()
        prewarmJob = null

        val blockedIds = getBlockedIds()
        val blockedKeys = getBlockedKeys()
        val allowed = TrackFilterLogic.filterOutBlocked(rawTracks, blockedIds, blockedKeys)
        if (allowed.isEmpty()) {
            return PlaybackExecutionResult.Failure("No matching unblocked tracks were found.")
        }
        val deduplicated = TrackFilterLogic.deduplicateBySimilarTitle(allowed)
        val ordered = if (shuffle) deduplicated.shuffled() else deduplicated
        val controller = getOrConnectController()
            ?: return PlaybackExecutionResult.Failure("Playback service is not connected right now.")

        var firstPlayableTrack: MusicTrack? = null
        var firstResolvedUrl: String? = null

        for (candidate in ordered.take(4)) {
            val resolved = resolveTrackPlayableUrl(candidate)
            if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                firstPlayableTrack = candidate.copy(previewAudioUrl = resolved, isFullStream = true)
                firstResolvedUrl = resolved
                break
            }
        }

        val leadTrack = firstPlayableTrack ?: return PlaybackExecutionResult.Failure(
            "Unable to load an audio stream for \"${ordered.first().title}\"."
        )

        val allTitleHints = (excludeTitleHints + leadTrack.title)
            .map { it.trim() }
            .filter { it.length >= 3 }
            .toSet()

        val smartQueue = if (shuffle) {
            listOf(leadTrack) + TrackFilterLogic.deduplicateBySimilarTitle(
                ordered.filterNot { cand ->
                    cand.id == leadTrack.id ||
                        allTitleHints.any { hint -> TrackFilterLogic.titlesAreTooSimilar(hint, cand.title) }
                }
            )
        } else {
            TrackFilterLogic.buildSameLanguageMoodQueue(
                leadTrack = leadTrack,
                candidatePool = ordered,
                blockedIds = blockedIds,
                blockedKeys = blockedKeys,
                extraBlockedTitleHints = allTitleHints
            )
        }

        val mediaItems = buildList {
            MusicMediaMapper.toMediaItem(leadTrack, firstResolvedUrl)?.let { add(it) }
            smartQueue.drop(1).forEach { track ->
                val raw = track.previewAudioUrl
                if (!raw.isNullOrBlank() && !raw.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                    MusicMediaMapper.toMediaItem(track)?.let { add(it) }
                }
            }
        }

        if (mediaItems.isEmpty()) {
            return PlaybackExecutionResult.Failure("No valid media stream was available.")
        }

        val started = withContext(Dispatchers.Main) {
            bridge?.setShuffle(shuffle)
            controller.shuffleModeEnabled = shuffle
            controller.playbackParameters = PlaybackParameters.DEFAULT
            controller.setMediaItems(mediaItems, 0, 0L)
            controller.prepare()
            controller.play()
            awaitPlaybackConfirmation(controller)
        }

        if (!started) {
            return PlaybackExecutionResult.Failure(
                "Stream failed to start for \"${leadTrack.title}\"."
            )
        }

        // Prewarm remaining queue items AND fetch Spotify-style different-name Up-Next Radio
        // strictly in the background so Naxora confirms playback instantly!
        val leadId = leadTrack.id
        val remainingWebYt = smartQueue.drop(1).filter {
            it.previewAudioUrl.isNullOrBlank() || it.previewAudioUrl.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)
        }.take(8)
        val shouldFetchRadio = fillSpotifyRadioUpNext || smartQueue.size < 6
        if (remainingWebYt.isNotEmpty() || shouldFetchRadio) {
            val initialIds = smartQueue.map { it.id }.toMutableSet()
            val initialTitles = smartQueue.map { it.title }.toMutableList().apply { addAll(allTitleHints) }
            prewarmJob = prewarmScope.launch {
                for (pending in remainingWebYt) {
                    if (!isActive) break
                    if (TrackFilterLogic.isBlocked(pending, getBlockedIds(), getBlockedKeys())) continue
                    val resolved = resolveTrackPlayableUrl(pending)
                    if (!isActive) break
                    if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                        val item = MusicMediaMapper.toMediaItem(
                            pending.copy(previewAudioUrl = resolved, isFullStream = true),
                            resolved
                        )
                        if (item != null) {
                            withContext(Dispatchers.Main) {
                                runCatching {
                                    if (controller.currentMediaItem?.mediaId == leadId) {
                                        controller.addMediaItem(item)
                                    }
                                }
                            }
                        }
                    }
                }

                if (shouldFetchRadio && isActive) {
                    val detectedMood = MusicCatalogRepository.detectGroupFromTrackOrQuery(
                        trackTitle = leadTrack.title,
                        trackArtist = leadTrack.artist,
                        trackLanguage = leadTrack.language,
                        trackMood = leadTrack.mood,
                        queryHint = null
                    )
                    val radioHits = MusicOnlineSearchService.fetchSmartUpNextTracks(
                        seedTrack = leadTrack,
                        detectedMood = detectedMood,
                        excludeCanonicalKeys = initialTitles.map { TrackFilterLogic.canonicalTitleKey(it) }.toSet(),
                        page = 0,
                        excludeTitleHints = initialTitles.toSet()
                    )
                    if (!isActive) return@launch
                    val curBlockedIds = getBlockedIds()
                    val curBlockedKeys = getBlockedKeys()
                    val acceptedTitles = initialTitles.toMutableList()
                    val freshRadio = radioHits.filter { cand ->
                        cand.id !in initialIds &&
                            !cand.isLiveRadio &&
                            !TrackFilterLogic.isBlocked(cand, curBlockedIds, curBlockedKeys) &&
                            acceptedTitles.none { prev -> TrackFilterLogic.titlesAreTooSimilar(prev, cand.title) } &&
                            run {
                                initialIds += cand.id
                                acceptedTitles += cand.title
                                true
                            }
                    }.take(12)

                    for (radioTrack in freshRadio) {
                        if (!isActive) break
                        val resolved = resolveTrackPlayableUrl(radioTrack)
                        if (!isActive) break
                        if (resolved.isNotBlank() && !resolved.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                            val item = MusicMediaMapper.toMediaItem(
                                radioTrack.copy(previewAudioUrl = resolved, isFullStream = true),
                                resolved
                            )
                            if (item != null) {
                                withContext(Dispatchers.Main) {
                                    runCatching {
                                        if (controller.currentMediaItem?.mediaId == leadId) {
                                            controller.addMediaItem(item)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        return PlaybackExecutionResult.Success(
            track = leadTrack,
            detail = "Playing \"${leadTrack.title}\" by ${leadTrack.artist}"
        )
    }

    private suspend fun resolveTrackPlayableUrl(track: MusicTrack): String {
        val raw = track.previewAudioUrl.orEmpty()
        if (raw.startsWith("content://") || raw.startsWith("file://")) return raw
        if (raw.isNotBlank() && !raw.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) return raw

        return withTimeoutOrNull(4_000L) {
            if (raw.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                val primary = MusicOnlineSearchService.resolveFinalStreamUrl(raw, track.isLiveRadio)
                if (!primary.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                    primary
                } else {
                    MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
                }
            } else {
                MusicOnlineSearchService.findFirstPlayableFullStream(track.title, track.artist).orEmpty()
            }
        }.orEmpty()
    }

    private suspend fun awaitPlaybackConfirmation(controller: Player): Boolean {
        if (controller.isPlaying) return true
        val deferred = CompletableDeferred<Boolean>()
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (isPlaying && !deferred.isCompleted) deferred.complete(true)
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && controller.playWhenReady && !deferred.isCompleted) {
                    deferred.complete(true)
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (!deferred.isCompleted) deferred.complete(false)
            }
        }
        controller.addListener(listener)
        val result = try {
            withTimeoutOrNull(4_500L) { deferred.await() }
                ?: (controller.isPlaying || (controller.playbackState == Player.STATE_READY && controller.playWhenReady))
        } finally {
            controller.removeListener(listener)
        }
        return result
    }

    fun releaseDirectController() {
        prewarmJob?.cancel()
        prewarmJob = null
        directController?.release()
        directController = null
    }
}
