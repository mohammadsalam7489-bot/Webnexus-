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
import androidx.media3.common.Player
import androidx.media3.common.Timeline
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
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

/**
 * Foreground Media3 [MediaSessionService] that keeps WebNexus Music playing when
 * the app is backgrounded or screen-locked, and exposes Spotify-style system
 * notification bar & lock screen controls plus a live [RGB] On/Off toggle button
 * and a reliable Companion RGB control notification.
 */
class MusicPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var lastRgbNotificationFingerprint: String? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        ensureRgbCompanionChannel()
        MusicAudioFxController.init(this)

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("WebNexusMusic/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(6_000)
            .setReadTimeoutMs(8_000)

        val baseDataSourceFactory = DefaultDataSource.Factory(this, httpDataSourceFactory)
        val resolvingDataSourceFactory = ResolvingDataSource.Factory(baseDataSourceFactory) { dataSpec ->
            val rawUri = dataSpec.uri.toString()
            if (rawUri.startsWith(MusicOnlineSearchService.WEBYT_SCHEME)) {
                val videoId = rawUri.removePrefix(MusicOnlineSearchService.WEBYT_SCHEME)
                val resolved = MusicOnlineSearchService.resolveWebYtStreamUrlBlocking(videoId)
                if (!resolved.isNullOrBlank() && (resolved.startsWith("https://") || resolved.startsWith("http://"))) {
                    dataSpec.withUri(Uri.parse(resolved))
                } else {
                    dataSpec
                }
            } else {
                dataSpec
            }
        }

        val snappyLoadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                /* minBufferMs = */ 15_000,
                /* maxBufferMs = */ 45_000,
                /* bufferForPlaybackMs = */ 900,
                /* bufferForPlaybackAfterRebufferMs = */ 1_800
            )
            .build()

        val player = ExoPlayer.Builder(this)
            .setLoadControl(snappyLoadControl)
            .setMediaSourceFactory(
                DefaultMediaSourceFactory(this).setDataSourceFactory(resolvingDataSourceFactory)
            )
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setContentType(C.AUDIO_CONTENT_TYPE_MUSIC)
                    .setUsage(C.USAGE_MEDIA)
                    .build(),
                /* handleAudioFocus = */ true
            )
            .setHandleAudioBecomingNoisy(true)
            .setWakeMode(C.WAKE_MODE_NETWORK)
            .build()
            .apply {
                repeatMode = Player.REPEAT_MODE_OFF
                addListener(object : Player.Listener {
                    override fun onMediaItemTransition(mediaItem: MediaItem?, reason: Int) {
                        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                            MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                        }
                        syncPlaybackSnapshot(this@apply)
                        updateRgbCompanionNotification()
                    }

                    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                        syncPlaybackSnapshot(this@apply)
                        updateRgbCompanionNotification()
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        syncPlaybackSnapshot(this@apply)
                        updateRgbCompanionNotification()
                    }

                    override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
                        syncPlaybackSnapshot(this@apply)
                        updateRgbCompanionNotification()
                    }

                    override fun onAudioSessionIdChanged(audioSessionId: Int) {
                        MusicAudioFxController.attachToAudioSession(this@MusicPlaybackService, audioSessionId)
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_READY) {
                            MusicAudioFxController.attachToAudioSession(
                                this@MusicPlaybackService,
                                this@apply.audioSessionId
                            )
                        }
                        if (playbackState == Player.STATE_ENDED) {
                            MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                        }
                        syncPlaybackSnapshot(this@apply)
                        updateRgbCompanionNotification()
                    }
                })
            }

        MusicSleepTimerManager.attachPauseCallback {
            player.pause()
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
        mediaSession = MediaSession.Builder(sessionContext, player)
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
        // Power-aware Smooth Crossfade + AI DJ ducking volume envelope
        serviceScope.launch {
            var lastAppliedVolume = -1f
            while (true) {
                val activePlayer = mediaSession?.player
                val duckFactor = MusicAudioFxController.djDuckFactor.value
                val crossfadeSec = MusicAudioFxController.state.value.crossfadeSeconds
                var fadeEnvelope = 1.0f
                var nextDelayMs = 1_000L

                if (activePlayer != null && activePlayer.isPlaying) {
                    val isDucking = duckFactor < 0.99f
                    if (crossfadeSec > 0) {
                        val item = activePlayer.currentMediaItem
                        val isLive = MusicMediaMapper.fromMediaItem(item)?.isLiveRadio == true
                        val hasNext = activePlayer.hasNextMediaItem()
                        if (!isLive && hasNext) {
                            val fadeMs = crossfadeSec * 1000L
                            val pos = activePlayer.currentPosition.coerceAtLeast(0L)
                            val dur = activePlayer.duration
                            if (dur > fadeMs * 2 && pos >= 0L) {
                                val remaining = dur - pos
                                if (remaining in 0L..fadeMs) {
                                    fadeEnvelope = (remaining.toFloat() / fadeMs.toFloat()).coerceIn(0.12f, 1.0f)
                                    nextDelayMs = 180L
                                } else if (pos < 1_200L) {
                                    fadeEnvelope = (pos.toFloat() / 1_200f).coerceIn(0.35f, 1.0f)
                                    nextDelayMs = 180L
                                } else if (remaining <= fadeMs + 2_500L) {
                                    nextDelayMs = 250L
                                } else {
                                    nextDelayMs = 900L
                                }
                            }
                        }
                    }
                    if (isDucking) {
                        nextDelayMs = minOf(nextDelayMs, 220L)
                    }
                    val targetVolume = (fadeEnvelope * duckFactor).coerceIn(0.05f, 1.0f)
                    if (kotlin.math.abs(targetVolume - lastAppliedVolume) > 0.01f) {
                        activePlayer.volume = targetVolume
                        lastAppliedVolume = targetVolume
                    }
                } else {
                    if (activePlayer != null && kotlin.math.abs(1.0f - lastAppliedVolume) > 0.01f) {
                        activePlayer.volume = 1.0f
                        lastAppliedVolume = 1.0f
                    }
                    nextDelayMs = 1_200L
                }
                delay(nextDelayMs)
            }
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

    @OptIn(UnstableApi::class)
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
        cancelRgbCompanionNotification()
        serviceScope.cancel()
        MusicSleepTimerManager.detachPauseCallback()
        MusicAudioFxController.release()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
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
        val player = mediaSession?.player
        val isActive = MusicRgbStateHolder.isRgbShowActive.value
        val hasLoadedTrack = player != null && player.mediaItemCount > 0 && player.playbackState != Player.STATE_IDLE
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
        val trackTitle = player?.currentMediaItem?.mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() }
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

    /**
     * Prevents Media3's [AndroidAutoConnectionStateObserver] from querying
     * `content://androidx.car.app.connection` on non-Android-Auto devices/emulators
     * (which causes ActivityThread to log "Failed to find provider info"), while leaving
     * real Android Auto devices untouched.
     */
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
