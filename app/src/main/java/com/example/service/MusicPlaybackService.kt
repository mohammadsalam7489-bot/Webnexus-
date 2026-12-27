package com.example.service

import android.Manifest
import android.app.ActivityOptions
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ContentProvider
import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ProviderInfo
import android.database.Cursor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.annotation.OptIn
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.PlaybackParameters
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.database.StandaloneDatabaseProvider
import androidx.media3.datasource.DataSource
import androidx.media3.datasource.DataSpec
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.datasource.TransferListener
import androidx.media3.datasource.cache.CacheDataSource
import androidx.media3.datasource.cache.LeastRecentlyUsedCacheEvictor
import androidx.media3.datasource.cache.SimpleCache
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.extractor.DefaultExtractorsFactory
import androidx.media3.session.CommandButton
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import androidx.media3.session.SessionCommand
import androidx.media3.session.SessionResult
import com.example.MainActivity
import com.example.R
import com.example.analytics.AnalyticsTracker
import com.example.data.network.MusicOnlineSearchService
import com.example.ui.components.CarRgbPrefsStore
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.io.File
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Foreground Media3 [MediaSessionService] powering Naxora Music with:
 * - Persistent 150 MB disk [SimpleCache] so queued/replayed songs start with near-zero buffering.
 * - True Dual-Deck (A + B) Equal-Power DJ Overlap Crossfade (`3s` / `5s` / `8s`) while preserving
 *   full queue, system notification, lock screen controls, and Hardware EQ re-attachment.
 * - Voice-assistant & AI DJ smooth audio ducking + Companion RGB notification controls.
 */
@OptIn(UnstableApi::class)
class MusicPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastRgbNotificationFingerprint: String? = null

    private var streamCache: SimpleCache? = null
    private lateinit var deckA: ExoPlayer
    private lateinit var deckB: ExoPlayer
    private lateinit var activeDeck: ExoPlayer
    private lateinit var standbyDeck: ExoPlayer
    private var activeDeckListener: Player.Listener? = null

    private var crossfadeActive: Boolean = false
    private var crossfadeStartWallMs: Long = 0L
    private var crossfadeDurationMs: Long = 0L
    private var crossfadeOutgoingMediaId: String? = null
    private val retriedStreamRecoveryIds = mutableSetOf<String>()
    private var consecutiveErrorSkips: Int = 0

    private val musicAudioAttributes = AudioAttributes.Builder()
        .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
        .setUsage(C.USAGE_MEDIA)
        .build()

    override fun onCreate() {
        super.onCreate()
        ensureRgbCompanionChannel()
        MusicAudioFxController.init(this)

        val cacheDir = File(cacheDir, STREAM_CACHE_DIR).apply { mkdirs() }
        streamCache = runCatching {
            SimpleCache(
                cacheDir,
                LeastRecentlyUsedCacheEvictor(MAX_STREAM_CACHE_BYTES),
                StandaloneDatabaseProvider(this)
            )
        }.getOrNull()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("NaxoraMusic/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setKeepPostFor302Redirects(true)
            .setConnectTimeoutMs(7_000)
            .setReadTimeoutMs(12_000)

        val directDataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)
        val cachedHttpFactory = streamCache?.let { cache ->
            CacheDataSource.Factory()
                .setCache(cache)
                .setUpstreamDataSourceFactory(httpDataSourceFactory)
                .setFlags(CacheDataSource.FLAG_IGNORE_CACHE_ON_ERROR)
        }

        // Route progressive HTTP audio streams through SimpleCache while keeping local files & HLS direct
        val smartCacheRoutingFactory = DataSource.Factory {
            val direct = directDataSourceFactory.createDataSource()
            val cached = cachedHttpFactory?.createDataSource()
            object : DataSource {
                private var delegate: DataSource = direct

                override fun addTransferListener(transferListener: TransferListener) {
                    direct.addTransferListener(transferListener)
                    cached?.addTransferListener(transferListener)
                }

                override fun open(dataSpec: DataSpec): Long {
                    val uriStr = dataSpec.uri.toString().lowercase()
                    val isHttp = uriStr.startsWith("http://") || uriStr.startsWith("https://")
                    val isLiveOrPlaylist = uriStr.contains(".m3u8") || uriStr.contains(".pls") ||
                        uriStr.contains("radio") || uriStr.contains("stream?")
                    delegate = if (isHttp && !isLiveOrPlaylist && cached != null) cached else direct
                    return delegate.open(dataSpec)
                }

                override fun read(buffer: ByteArray, offset: Int, length: Int): Int =
                    delegate.read(buffer, offset, length)

                override fun getUri(): Uri? = delegate.uri

                override fun getResponseHeaders(): Map<String, List<String>> = delegate.responseHeaders

                override fun close() {
                    delegate.close()
                }
            }
        }

        val resolvingDataSourceFactory = ResolvingDataSource.Factory(smartCacheRoutingFactory) { dataSpec ->
            val rawUri = dataSpec.uri.toString()
            val upgraded = MusicOnlineSearchService.lookupUpgradedStreamUrl(rawUri)
            val candidateUri = upgraded ?: rawUri
            if (candidateUri.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                val videoId = candidateUri.removePrefix(MusicOnlineSearchService.WEBYT_SCHEME)
                val resolved = MusicOnlineSearchService.resolveWebYtStreamUrlBlocking(videoId)
                if (!resolved.isNullOrBlank() && (resolved.startsWith("https://") || resolved.startsWith("http://"))) {
                    dataSpec.withUri(Uri.parse(MusicOnlineSearchService.normalizeSaavnStreamUrl(resolved)))
                } else {
                    throw java.io.IOException("Stream mirror busy for webyt://$videoId")
                }
            } else {
                val normalized = MusicOnlineSearchService.normalizeSaavnStreamUrl(candidateUri)
                if (normalized != rawUri && (normalized.startsWith("https://") || normalized.startsWith("http://"))) {
                    dataSpec.withUri(Uri.parse(normalized))
                } else {
                    dataSpec
                }
            }
        }

        fun buildDeckPlayer(handleFocus: Boolean): ExoPlayer {
            val smoothLoadControl = DefaultLoadControl.Builder()
                .setBufferDurationsMs(
                    /* minBufferMs = */ 30_000,
                    /* maxBufferMs = */ 120_000,
                    /* bufferForPlaybackMs = */ 2_000,
                    /* bufferForPlaybackAfterRebufferMs = */ 4_000
                )
                .setBackBuffer(10_000, true)
                .setPrioritizeTimeOverSizeThresholds(true)
                .build()

            val extractorsFactory = DefaultExtractorsFactory()
                .setConstantBitrateSeekingEnabled(true)

            return ExoPlayer.Builder(this)
                .setLoadControl(smoothLoadControl)
                .setMediaSourceFactory(
                    DefaultMediaSourceFactory(this, extractorsFactory)
                        .setDataSourceFactory(resolvingDataSourceFactory)
                )
                .setAudioAttributes(musicAudioAttributes, /* handleAudioFocus = */ handleFocus)
                .setHandleAudioBecomingNoisy(handleFocus)
                .setWakeMode(C.WAKE_MODE_NETWORK)
                .build()
                .apply {
                    repeatMode = Player.REPEAT_MODE_OFF
                    playbackParameters = PlaybackParameters.DEFAULT
                }
        }

        deckA = buildDeckPlayer(handleFocus = true)
        deckB = buildDeckPlayer(handleFocus = false)
        activeDeck = deckA
        standbyDeck = deckB

        attachActiveDeckListener(activeDeck)
        MusicSleepTimerManager.attachPauseCallback {
            cancelActiveCrossfade(restoreActiveVolume = true)
            activeDeck.pause()
        }

        val rgbCommand = SessionCommand(CUSTOM_COMMAND_RGB_SHOW, Bundle.EMPTY)

        fun buildRgbButton(isActive: Boolean): CommandButton {
            return CommandButton.Builder()
                .setDisplayName(if (isActive) "RGB On" else "RGB Off")
                .setIconResId(if (isActive) R.drawable.ic_rgb_on else R.drawable.ic_rgb_off)
                .setSessionCommand(rgbCommand)
                .build()
        }

        val notificationProvider = DefaultMediaNotificationProvider(this).apply {
            setSmallIcon(R.drawable.ic_music_note)
        }
        setMediaNotificationProvider(notificationProvider)

        val sessionCallback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo
            ): MediaSession.ConnectionResult {
                val availableCommands = MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                    .add(rgbCommand)
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(availableCommands)
                    .setCustomLayout(listOf(buildRgbButton(MusicRgbStateHolder.isRgbShowActive.value)))
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: SessionCommand,
                args: Bundle
            ): ListenableFuture<SessionResult> {
                if (customCommand.customAction == CUSTOM_COMMAND_RGB_SHOW) {
                    val nowActive = MusicRgbStateHolder.toggle()
                    AnalyticsTracker.logRgbShowToggle(this@MusicPlaybackService, nowActive)
                    session.setCustomLayout(listOf(buildRgbButton(nowActive)))
                    session.setSessionActivity(
                        if (nowActive) buildOpenRgbPendingIntent() else buildSessionActivityPendingIntent()
                    )
                    updateRgbCompanionNotification()
                    if (nowActive) {
                        tryLaunchRgbActivity()
                    }
                    return Futures.immediateFuture(SessionResult(SessionResult.RESULT_SUCCESS))
                }
                return super.onCustomCommand(session, controller, customCommand, args)
            }
        }

        val sessionContext = createCarConnectionSafeContext(this)
        mediaSession = MediaSession.Builder(sessionContext, activeDeck)
            .setSessionActivity(
                if (MusicRgbStateHolder.isRgbShowActive.value) {
                    buildOpenRgbPendingIntent()
                } else {
                    buildSessionActivityPendingIntent()
                }
            )
            .setCallback(sessionCallback)
            .build()

        // Keep notification icon, session tap target, and Companion RGB card synchronized
        serviceScope.launch {
            MusicRgbStateHolder.isRgbShowActive.collectLatest { isActive ->
                mediaSession?.let { session ->
                    session.setCustomLayout(listOf(buildRgbButton(isActive)))
                    session.setSessionActivity(
                        if (isActive) buildOpenRgbPendingIntent() else buildSessionActivityPendingIntent()
                    )
                }
                updateRgbCompanionNotification()
            }
        }
        serviceScope.launch {
            MusicRgbStateHolder.configVersion.collectLatest {
                updateRgbCompanionNotification()
            }
        }

        // Dual-Deck Equal-Power DJ Crossfade + AI DJ / Voice Assistant Ducking loop
        serviceScope.launch {
            var lastAppliedActiveVolume = -1f
            while (true) {
                val duckFactor = MusicAudioFxController.djDuckFactor.value
                val crossfadeSec = MusicAudioFxController.state.value.crossfadeSeconds
                var nextDelayMs = if (duckFactor < 0.99f) 180L else 750L

                val current = activeDeck
                if (current.isPlaying) {
                    if (crossfadeActive) {
                        val elapsed = (System.currentTimeMillis() - crossfadeStartWallMs).coerceAtLeast(0L)
                        val durMs = crossfadeDurationMs.coerceAtLeast(1_000L)
                        val progress = (elapsed.toFloat() / durMs.toFloat()).coerceIn(0f, 1f)
                        val remainingOnOutgoing = if (current.duration > 0L) {
                            (current.duration - current.currentPosition).coerceAtLeast(0L)
                        } else {
                            Long.MAX_VALUE
                        }

                        if (progress >= 0.98f || remainingOnOutgoing <= 120L || current.playbackState == Player.STATE_ENDED) {
                            completeCrossfadeHandover(duckFactor)
                            lastAppliedActiveVolume = -1f
                            nextDelayMs = 250L
                        } else {
                            // Equal-power sin/cos DJ crossfade curve keeps total perceived loudness flat
                            val angle = progress * (PI / 2.0)
                            val outVol = (cos(angle).toFloat() * duckFactor).coerceIn(0.0f, 1.0f)
                            val inVol = (sin(angle).toFloat() * duckFactor).coerceIn(0.0f, 1.0f)
                            current.volume = outVol
                            standbyDeck.volume = inVol
                            lastAppliedActiveVolume = outVol
                            nextDelayMs = 60L
                        }
                    } else {
                        val isLive = MusicMediaMapper.fromMediaItem(current.currentMediaItem)?.isLiveRadio == true
                        val nextIdx = current.nextMediaItemIndex
                        if (crossfadeSec > 0 && !isLive && nextIdx != C.INDEX_UNSET) {
                            val fadeMs = crossfadeSec * 1000L
                            val dur = current.duration
                            val pos = current.currentPosition.coerceAtLeast(0L)
                            val currentId = current.currentMediaItem?.mediaId
                            if (dur > fadeMs * 2 + 2_000L && pos >= 0L) {
                                val remaining = dur - pos
                                if (remaining in 150L..fadeMs && currentId != crossfadeOutgoingMediaId) {
                                    beginDualDeckCrossfade(nextIdx = nextIdx, fadeMs = fadeMs, outgoingId = currentId)
                                    nextDelayMs = 60L
                                } else if (remaining <= fadeMs + 2_500L) {
                                    nextDelayMs = 150L
                                }
                            }
                        }

                        if (!crossfadeActive) {
                            val targetVolume = duckFactor.coerceIn(0.05f, 1.0f)
                            if (abs(targetVolume - lastAppliedActiveVolume) > 0.01f) {
                                current.volume = targetVolume
                                lastAppliedActiveVolume = targetVolume
                            }
                        }
                    }
                } else {
                    if (crossfadeActive) {
                        cancelActiveCrossfade(restoreActiveVolume = true)
                    }
                    val targetVolume = duckFactor.coerceIn(0.05f, 1.0f)
                    if (abs(targetVolume - lastAppliedActiveVolume) > 0.01f) {
                        current.volume = targetVolume
                        lastAppliedActiveVolume = targetVolume
                    }
                    nextDelayMs = 900L
                }

                delay(nextDelayMs)
            }
        }
    }

    private fun attachActiveDeckListener(target: ExoPlayer) {
        activeDeckListener?.let { prevListener ->
            runCatching { deckA.removeListener(prevListener) }
            runCatching { deckB.removeListener(prevListener) }
        }
        val listener = object : Player.Listener {
            override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_REPEAT &&
                    target.playbackParameters != PlaybackParameters.DEFAULT
                ) {
                    target.playbackParameters = PlaybackParameters.DEFAULT
                }
                if (reason != Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                    cancelActiveCrossfade(restoreActiveVolume = true)
                } else {
                    MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                }
                syncPlaybackSnapshot(target)
                updateRgbCompanionNotification()
            }

            override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                if (reason == Player.TIMELINE_CHANGE_REASON_PLAYLIST_CHANGED) {
                    cancelActiveCrossfade(restoreActiveVolume = true)
                }
                syncPlaybackSnapshot(target)
                updateRgbCompanionNotification()
            }

            override fun onIsPlayingChanged(isPlaying: Boolean) {
                if (!isPlaying && crossfadeActive) {
                    cancelActiveCrossfade(restoreActiveVolume = true)
                }
                syncPlaybackSnapshot(target)
                updateRgbCompanionNotification()
            }

            override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                if (!playWhenReady && crossfadeActive) {
                    cancelActiveCrossfade(restoreActiveVolume = true)
                }
                syncPlaybackSnapshot(target)
                updateRgbCompanionNotification()
            }

            override fun onAudioSessionIdChanged(audioSessionId: Int) {
                if (target === activeDeck) {
                    MusicAudioFxController.attachToAudioSession(this@MusicPlaybackService, audioSessionId)
                }
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_READY && target === activeDeck) {
                    MusicAudioFxController.attachToAudioSession(
                        this@MusicPlaybackService,
                        target.audioSessionId
                    )
                }
                if (playbackState == Player.STATE_READY && target === activeDeck) {
                    consecutiveErrorSkips = 0
                    target.currentMediaItem?.mediaId?.let { retriedStreamRecoveryIds.remove(it) }
                }
                if (playbackState == Player.STATE_ENDED && target === activeDeck) {
                    if (crossfadeActive) {
                        completeCrossfadeHandover(MusicAudioFxController.djDuckFactor.value)
                    } else {
                        MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                    }
                }
                syncPlaybackSnapshot(target)
                updateRgbCompanionNotification()
            }

            override fun onPlayerError(error: PlaybackException) {
                if (target !== activeDeck) return
                val failedItem = target.currentMediaItem ?: return
                val failedId = failedItem.mediaId
                val track = MusicMediaMapper.fromMediaItem(failedItem)
                val failedIdx = target.currentMediaItemIndex
                val resumePos = target.currentPosition.coerceAtLeast(0L)
                if (retriedStreamRecoveryIds.size > 50) retriedStreamRecoveryIds.clear()

                if (track != null && !track.isLiveRadio &&
                    track.previewAudioUrl?.startsWith("content://") != true &&
                    retriedStreamRecoveryIds.add(failedId)
                ) {
                    serviceScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                        MusicOnlineSearchService.invalidateCachedStream(track.previewAudioUrl)
                        val replacementUrl = runCatching {
                            MusicOnlineSearchService.findFirstPlayableFullStream(
                                title = track.title,
                                artist = track.artist,
                                excludeUrl = track.previewAudioUrl
                            )
                        }.getOrNull()

                        kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main.immediate) {
                            if (target === activeDeck && target.currentMediaItem?.mediaId == failedId) {
                                if (!replacementUrl.isNullOrBlank()) {
                                    MusicOnlineSearchService.registerStreamUpgrade(
                                        track.previewAudioUrl.orEmpty(),
                                        replacementUrl
                                    )
                                    val refreshedItem = MusicMediaMapper.toMediaItem(
                                        track.copy(previewAudioUrl = replacementUrl, isFullStream = true),
                                        replacementUrl
                                    )
                                    if (refreshedItem != null && failedIdx in 0 until target.mediaItemCount) {
                                        consecutiveErrorSkips = 0
                                        target.replaceMediaItem(failedIdx, refreshedItem)
                                        target.seekTo(failedIdx, resumePos)
                                        target.prepare()
                                        target.play()
                                        return@withContext
                                    }
                                }
                                if (target.hasNextMediaItem() && consecutiveErrorSkips < 3) {
                                    consecutiveErrorSkips++
                                    target.seekToNextMediaItem()
                                    target.prepare()
                                    target.play()
                                }
                            }
                        }
                    }
                } else if (target.hasNextMediaItem() && consecutiveErrorSkips < 3) {
                    consecutiveErrorSkips++
                    target.seekToNextMediaItem()
                    target.prepare()
                    target.play()
                }
            }
        }
        activeDeckListener = listener
        target.addListener(listener)
    }

    private fun beginDualDeckCrossfade(nextIdx: Int, fadeMs: Long, outgoingId: String?) {
        val current = activeDeck
        val incoming = standbyDeck
        val count = current.mediaItemCount
        if (nextIdx !in 0 until count) return

        val queueItems = (0 until count).map { idx -> current.getMediaItemAt(idx) }
        val nextItemTrack = MusicMediaMapper.fromMediaItem(queueItems[nextIdx])
        if (nextItemTrack?.isLiveRadio == true) return

        crossfadeActive = true
        crossfadeStartWallMs = System.currentTimeMillis()
        crossfadeDurationMs = fadeMs
        crossfadeOutgoingMediaId = outgoingId

        incoming.setAudioAttributes(musicAudioAttributes, /* handleAudioFocus = */ false)
        incoming.setHandleAudioBecomingNoisy(false)
        incoming.shuffleModeEnabled = current.shuffleModeEnabled
        incoming.repeatMode = current.repeatMode
        incoming.playbackParameters = PlaybackParameters.DEFAULT
        incoming.volume = 0f
        incoming.setMediaItems(queueItems, nextIdx, 0L)
        incoming.prepare()
        incoming.play()
    }

    private fun completeCrossfadeHandover(duckFactor: Float) {
        if (!crossfadeActive) return
        val outgoing = activeDeck
        val incoming = standbyDeck

        crossfadeActive = false
        crossfadeOutgoingMediaId = null

        outgoing.volume = 0f
        outgoing.pause()
        outgoing.clearMediaItems()
        outgoing.setAudioAttributes(musicAudioAttributes, /* handleAudioFocus = */ false)
        outgoing.setHandleAudioBecomingNoisy(false)

        incoming.setAudioAttributes(musicAudioAttributes, /* handleAudioFocus = */ true)
        incoming.setHandleAudioBecomingNoisy(true)
        incoming.volume = duckFactor.coerceIn(0.05f, 1.0f)

        activeDeck = incoming
        standbyDeck = outgoing
        attachActiveDeckListener(activeDeck)
        mediaSession?.setPlayer(activeDeck)
        MusicAudioFxController.attachToAudioSession(this, activeDeck.audioSessionId)
        MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
        syncPlaybackSnapshot(activeDeck)
        updateRgbCompanionNotification()
    }

    private fun cancelActiveCrossfade(restoreActiveVolume: Boolean) {
        if (!crossfadeActive) return
        crossfadeActive = false
        crossfadeOutgoingMediaId = null
        runCatching {
            standbyDeck.volume = 0f
            standbyDeck.pause()
            standbyDeck.clearMediaItems()
        }
        if (restoreActiveVolume) {
            activeDeck.volume = MusicAudioFxController.djDuckFactor.value.coerceIn(0.05f, 1.0f)
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_TURN_OFF_RGB -> {
                MusicRgbStateHolder.setActive(false)
                AnalyticsTracker.logRgbShowToggle(this, false)
                updateRgbCompanionNotification()
            }
        }
        return super.onStartCommand(intent, flags, startId)
    }

    override fun onGetSession(controllerInfo: MediaSession.ControllerInfo): MediaSession? {
        return mediaSession
    }

    override fun onTaskRemoved(rootIntent: Intent?) {
        val player = mediaSession?.player
        if (player == null ||
            !player.playWhenReady ||
            player.mediaItemCount == 0 ||
            player.playbackState == Player.STATE_ENDED
        ) {
            cancelRgbCompanionNotification()
            pauseAllPlayersAndStopSelf()
        }
    }

    override fun onDestroy() {
        cancelActiveCrossfade(restoreActiveVolume = false)
        cancelRgbCompanionNotification()
        serviceScope.cancel()
        MusicSleepTimerManager.detachPauseCallback()
        MusicAudioFxController.release()
        mediaSession?.run {
            release()
            mediaSession = null
        }
        runCatching { deckA.release() }
        runCatching { deckB.release() }
        runCatching {
            streamCache?.release()
            streamCache = null
        }
        super.onDestroy()
    }

    private fun buildSessionActivityPendingIntent(): PendingIntent {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_OPEN_MUSIC_STUDIO
            putExtra(EXTRA_OPEN_MUSIC_STUDIO, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            SESSION_REQUEST_CODE,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildOpenRgbPendingIntent(): PendingIntent {
        val openRgbOnIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_SHOW_RGB
            putExtra(EXTRA_SET_RGB_SHOW, true)
            putExtra(EXTRA_OPEN_RGB_SHOW, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            RGB_OPEN_REQUEST_CODE,
            openRgbOnIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildOpenRgbCustomizerPendingIntent(): PendingIntent {
        val openCustomizerIntent = Intent(this, MainActivity::class.java).apply {
            action = ACTION_SHOW_RGB_CUSTOMIZER
            putExtra(EXTRA_SET_RGB_SHOW, true)
            putExtra(EXTRA_OPEN_RGB_SHOW, true)
            putExtra(EXTRA_OPEN_RGB_CUSTOMIZER, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                Intent.FLAG_ACTIVITY_SINGLE_TOP or
                Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            this,
            RGB_CUSTOMIZE_REQUEST_CODE,
            openCustomizerIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun buildTurnOffRgbServicePendingIntent(): PendingIntent {
        val offIntent = Intent(this, MusicPlaybackService::class.java).apply {
            action = ACTION_TURN_OFF_RGB
        }
        return PendingIntent.getService(
            this,
            RGB_OFF_REQUEST_CODE,
            offIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun tryLaunchRgbActivity() {
        val pendingIntent = buildOpenRgbPendingIntent()
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                val options = ActivityOptions.makeBasic()
                    .setPendingIntentBackgroundActivityStartMode(
                        ActivityOptions.MODE_BACKGROUND_ACTIVITY_START_ALLOWED
                    )
                    .toBundle()
                pendingIntent.send(this, 0, null, null, null, null, options)
            } else {
                pendingIntent.send()
            }
        } catch (_: Exception) {
            try {
                val fallbackIntent = Intent(this, MainActivity::class.java).apply {
                    action = ACTION_SHOW_RGB
                    putExtra(EXTRA_SET_RGB_SHOW, true)
                    putExtra(EXTRA_OPEN_RGB_SHOW, true)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(fallbackIntent)
            } catch (_: Exception) {
            }
        }
    }

    private fun syncPlaybackSnapshot(player: Player) {
        val current = MusicMediaMapper.fromMediaItem(player.currentMediaItem)
        val queue = (0 until player.mediaItemCount).mapNotNull { idx ->
            MusicMediaMapper.fromMediaItem(player.getMediaItemAt(idx))
        }
        MusicRgbStateHolder.updatePlaybackSnapshot(
            currentTrack = current,
            playing = player.isPlaying,
            queue = queue
        )
    }

    private fun ensureRgbCompanionChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            runCatching { manager.deleteNotificationChannel(LEGACY_RGB_CHANNEL_ID) }
            if (manager.getNotificationChannel(RGB_COMPANION_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    RGB_COMPANION_CHANNEL_ID,
                    getString(R.string.music_rgb_channel_name),
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "ON/OFF toggle and Customize controls for Full-Screen Car RGB"
                    setSound(null, null)
                    setShowBadge(false)
                    enableLights(false)
                    enableVibration(false)
                    lockscreenVisibility = android.app.Notification.VISIBILITY_PUBLIC
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun updateRgbCompanionNotification() {
        val player = activeDeck
        val isActive = MusicRgbStateHolder.isRgbShowActive.value
        val hasLoadedTrack = player.mediaItemCount > 0 && player.playbackState != Player.STATE_IDLE
        if (!hasLoadedTrack && !isActive) {
            cancelRgbCompanionNotification()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val rgbConfig = CarRgbPrefsStore.load(this)
        val activeStyleLabel = if (rgbConfig.useGalleryLogo) "Custom PNG" else rgbConfig.edition.title
        val trackTitle = player.currentMediaItem?.mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() }
        val fingerprint = "$isActive|$activeStyleLabel|${rgbConfig.powerMode.id}|${trackTitle.orEmpty()}"
        if (fingerprint == lastRgbNotificationFingerprint) {
            return
        }
        lastRgbNotificationFingerprint = fingerprint

        val openRgbPendingIntent = buildOpenRgbPendingIntent()
        val openCustomizerPendingIntent = buildOpenRgbCustomizerPendingIntent()
        val turnOffRgbPendingIntent = buildTurnOffRgbServicePendingIntent()

        val builder = NotificationCompat.Builder(this, RGB_COMPANION_CHANNEL_ID)
            .setSmallIcon(if (isActive) R.drawable.ic_rgb_on else R.drawable.ic_rgb_off)
            .setContentTitle(
                if (isActive) "Car RGB • $activeStyleLabel • ON" else "Car RGB • $activeStyleLabel • OFF"
            )
            .setContentText(
                if (isActive) {
                    "Full-screen RGB active (${rgbConfig.powerMode.title})${trackTitle?.let { " • $it" } ?: ""} • Tap to Show or Turn OFF"
                } else {
                    "Tap to Turn ON full-screen RGB or Customize${trackTitle?.let { " • $it" } ?: ""}"
                }
            )
            .setContentIntent(openRgbPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_TRANSPORT)

        if (isActive) {
            builder.addAction(R.drawable.ic_rgb_off, "Turn OFF", turnOffRgbPendingIntent)
            builder.addAction(R.drawable.ic_rgb_on, "Customize", openCustomizerPendingIntent)
            builder.addAction(R.drawable.ic_rgb_on, "Show RGB", openRgbPendingIntent)
        } else {
            builder.addAction(R.drawable.ic_rgb_on, "Turn ON RGB", openRgbPendingIntent)
            builder.addAction(R.drawable.ic_rgb_on, "Customize", openCustomizerPendingIntent)
        }

        try {
            NotificationManagerCompat.from(this).notify(RGB_COMPANION_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun cancelRgbCompanionNotification() {
        lastRgbNotificationFingerprint = null
        try {
            NotificationManagerCompat.from(this).cancel(RGB_COMPANION_NOTIFICATION_ID)
        } catch (_: Exception) {
        }
    }

    private fun createCarConnectionSafeContext(base: Context): Context {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return base
        val providerPresent = runCatching {
            base.packageManager.resolveContentProvider(CAR_CONNECTION_AUTHORITY, 0) != null
        }.getOrDefault(false)
        if (providerPresent) return base

        val appBase = base.applicationContext
        val realResolver = appBase.contentResolver
        val stubProvider = object : ContentProvider() {
            override fun onCreate(): Boolean = true

            override fun query(
                uri: Uri,
                projection: Array<out String>?,
                selection: String?,
                selectionArgs: Array<out String>?,
                sortOrder: String?
            ): Cursor? {
                if (uri.authority == CAR_CONNECTION_AUTHORITY) {
                    return null
                }
                return realResolver.query(uri, projection, selection, selectionArgs, sortOrder)
            }

            override fun call(
                authority: String,
                method: String,
                arg: String?,
                extras: Bundle?
            ): Bundle? {
                return if (authority == CAR_CONNECTION_AUTHORITY) {
                    null
                } else {
                    realResolver.call(authority, method, arg, extras)
                }
            }

            override fun getType(uri: Uri): String? {
                return if (uri.authority == CAR_CONNECTION_AUTHORITY) null else realResolver.getType(uri)
            }

            override fun insert(uri: Uri, values: ContentValues?): Uri? =
                if (uri.authority == CAR_CONNECTION_AUTHORITY) null else realResolver.insert(uri, values)

            override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
                if (uri.authority == CAR_CONNECTION_AUTHORITY) 0 else realResolver.delete(uri, selection, selectionArgs)

            override fun update(
                uri: Uri,
                values: ContentValues?,
                selection: String?,
                selectionArgs: Array<out String>?
            ): Int = if (uri.authority == CAR_CONNECTION_AUTHORITY) 0 else realResolver.update(uri, values, selection, selectionArgs)
        }
        val providerInfo = ProviderInfo().apply {
            authority = "$CAR_CONNECTION_AUTHORITY;settings"
            packageName = appBase.packageName
            name = stubProvider::class.java.name
            exported = false
        }
        stubProvider.attachInfo(appBase, providerInfo)
        val safeResolver = ContentResolver.wrap(stubProvider)

        val safeAppContext = object : ContextWrapper(appBase) {
            override fun getApplicationContext(): Context = this
            override fun getContentResolver(): ContentResolver = safeResolver
        }

        return object : ContextWrapper(base) {
            override fun getApplicationContext(): Context = safeAppContext
        }
    }

    companion object {
        const val EXTRA_OPEN_MUSIC_STUDIO = "extra_open_music_studio"
        const val EXTRA_OPEN_RGB_SHOW = "extra_open_rgb_show"
        const val EXTRA_OPEN_RGB_CUSTOMIZER = "extra_open_rgb_customizer"
        const val EXTRA_TOGGLE_RGB_SHOW = "extra_toggle_rgb_show"
        const val EXTRA_SET_RGB_SHOW = "extra_set_rgb_show"
        const val ACTION_OPEN_MUSIC_STUDIO = "com.example.action.OPEN_MUSIC_STUDIO"
        const val ACTION_SHOW_RGB = "com.example.action.SHOW_RGB"
        const val ACTION_SHOW_RGB_CUSTOMIZER = "com.example.action.SHOW_RGB_CUSTOMIZER"
        const val ACTION_TURN_OFF_RGB = "com.example.action.TURN_OFF_RGB"
        const val CUSTOM_COMMAND_RGB_SHOW = "com.example.action.RGB_SHOW"
        private const val STREAM_CACHE_DIR = "naxora_stream_cache"
        private const val MAX_STREAM_CACHE_BYTES = 150L * 1024L * 1024L
        private const val CAR_CONNECTION_AUTHORITY = "androidx.car.app.connection"
        private const val LEGACY_RGB_CHANNEL_ID = "webnexus_rgb_control_channel"
        private const val RGB_COMPANION_CHANNEL_ID = "webnexus_rgb_control_v2"
        private const val RGB_COMPANION_NOTIFICATION_ID = 4022
        private const val SESSION_REQUEST_CODE = 4012
        private const val RGB_OPEN_REQUEST_CODE = 4015
        private const val RGB_OFF_REQUEST_CODE = 4016
        private const val RGB_CUSTOMIZE_REQUEST_CODE = 4017
    }
}
