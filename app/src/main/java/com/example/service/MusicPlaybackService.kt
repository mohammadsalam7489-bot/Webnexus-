package com.example.service

import android.Manifest
import android.app.ActivityOptions
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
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
import com.google.common.util.concurrent.Futures
import com.google.common.util.concurrent.ListenableFuture
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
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

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()
        ensureRgbCompanionChannel()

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
                        updateRgbCompanionNotification()
                    }

                    override fun onTimelineChanged(timeline: Timeline, reason: Int) {
                        updateRgbCompanionNotification()
                    }

                    override fun onIsPlayingChanged(isPlaying: Boolean) {
                        updateRgbCompanionNotification()
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                        }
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

        mediaSession = MediaSession.Builder(this, player)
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
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    private fun buildSessionActivityPendingIntent(): PendingIntent {
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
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
            putExtra(EXTRA_OPEN_MUSIC_STUDIO, true)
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
                    putExtra(EXTRA_OPEN_MUSIC_STUDIO, true)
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

    private fun ensureRgbCompanionChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(RGB_COMPANION_CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    RGB_COMPANION_CHANNEL_ID,
                    getString(R.string.music_rgb_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Quick ON/OFF toggle for full-screen Car RGB Light Show"
                    setShowBadge(false)
                    enableLights(false)
                    enableVibration(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    private fun updateRgbCompanionNotification() {
        val player = mediaSession?.player
        if (player == null || player.mediaItemCount == 0 || player.playbackState == Player.STATE_IDLE) {
            cancelRgbCompanionNotification()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val isActive = MusicRgbStateHolder.isRgbShowActive.value
        val trackTitle = player.currentMediaItem?.mediaMetadata?.title?.toString()?.takeIf { it.isNotBlank() }
        val openRgbPendingIntent = buildOpenRgbPendingIntent()
        val turnOffRgbPendingIntent = buildTurnOffRgbServicePendingIntent()

        val builder = NotificationCompat.Builder(this, RGB_COMPANION_CHANNEL_ID)
            .setSmallIcon(if (isActive) R.drawable.ic_rgb_on else R.drawable.ic_rgb_off)
            .setContentTitle(if (isActive) "Car RGB Show • ON" else "Car RGB Show • OFF")
            .setContentText(
                if (isActive) {
                    "Light Show active${trackTitle?.let { " • $it" } ?: ""} • Tap to Turn OFF"
                } else {
                    "Tap to Turn ON full-screen Car RGB${trackTitle?.let { " • $it" } ?: ""}"
                }
            )
            .setContentIntent(if (isActive) turnOffRgbPendingIntent else openRgbPendingIntent)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .setCategory(NotificationCompat.CATEGORY_STATUS)

        if (isActive) {
            builder.addAction(R.drawable.ic_rgb_off, "Turn OFF RGB", turnOffRgbPendingIntent)
            builder.addAction(R.drawable.ic_rgb_on, "Open RGB", openRgbPendingIntent)
        } else {
            builder.addAction(R.drawable.ic_rgb_on, "Turn ON RGB", openRgbPendingIntent)
        }

        try {
            NotificationManagerCompat.from(this).notify(RGB_COMPANION_NOTIFICATION_ID, builder.build())
        } catch (_: SecurityException) {
        }
    }

    private fun cancelRgbCompanionNotification() {
        try {
            NotificationManagerCompat.from(this).cancel(RGB_COMPANION_NOTIFICATION_ID)
        } catch (_: Exception) {
        }
    }

    companion object {
        const val EXTRA_OPEN_MUSIC_STUDIO = "extra_open_music_studio"
        const val EXTRA_OPEN_RGB_SHOW = "extra_open_rgb_show"
        const val EXTRA_TOGGLE_RGB_SHOW = "extra_toggle_rgb_show"
        const val EXTRA_SET_RGB_SHOW = "extra_set_rgb_show"
        const val ACTION_TURN_OFF_RGB = "com.example.action.TURN_OFF_RGB"
        const val CUSTOM_COMMAND_RGB_SHOW = "com.example.action.RGB_SHOW"
        private const val RGB_COMPANION_CHANNEL_ID = "webnexus_rgb_control_channel"
        private const val RGB_COMPANION_NOTIFICATION_ID = 4022
        private const val SESSION_REQUEST_CODE = 4012
        private const val RGB_OPEN_REQUEST_CODE = 4015
        private const val RGB_OFF_REQUEST_CODE = 4016
    }
}
