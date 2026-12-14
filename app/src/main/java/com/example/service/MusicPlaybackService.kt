package com.example.service

import android.app.PendingIntent
import android.content.Intent
import androidx.annotation.OptIn
import android.net.Uri
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultDataSource
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.ResolvingDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.session.DefaultMediaNotificationProvider
import androidx.media3.session.MediaSession
import androidx.media3.session.MediaSessionService
import com.example.MainActivity
import com.example.R
import com.example.data.network.MusicOnlineSearchService

/**
 * Foreground Media3 [MediaSessionService] that keeps WebNexus Music playing when
 * the app is backgrounded or screen-locked, and exposes Spotify-style system
 * notification bar & lock screen controls (Play/Pause, Previous, Next, Seek, Artwork).
 */
class MusicPlaybackService : MediaSessionService() {

    private var mediaSession: MediaSession? = null

    @OptIn(UnstableApi::class)
    override fun onCreate() {
        super.onCreate()

        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent("WebNexusMusic/1.0")
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(15_000)
            .setReadTimeoutMs(15_000)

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

        val player = ExoPlayer.Builder(this)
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
                repeatMode = Player.REPEAT_MODE_ALL
                addListener(object : Player.Listener {
                    override fun onMediaItemTransition(mediaItem: androidx.media3.common.MediaItem?, reason: Int) {
                        if (reason == Player.MEDIA_ITEM_TRANSITION_REASON_AUTO) {
                            MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                        }
                    }

                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) {
                            MusicSleepTimerManager.consumeStopAfterCurrentTrackIfArmed()
                        }
                    }
                })
            }

        MusicSleepTimerManager.attachPauseCallback {
            player.pause()
        }

        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_MUSIC_STUDIO, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }

        val sessionActivityPendingIntent = PendingIntent.getActivity(
            this,
            SESSION_REQUEST_CODE,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val rgbIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(EXTRA_OPEN_MUSIC_STUDIO, true)
            putExtra(EXTRA_OPEN_RGB_SHOW, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val rgbPendingIntent = PendingIntent.getActivity(
            this,
            RGB_REQUEST_CODE,
            rgbIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notificationProvider = object : DefaultMediaNotificationProvider(this) {
            override fun addNotificationActions(
                mediaSession: MediaSession,
                mediaButtons: com.google.common.collect.ImmutableList<androidx.media3.session.CommandButton>,
                builder: androidx.core.app.NotificationCompat.Builder,
                actionFactory: androidx.media3.session.MediaNotification.ActionFactory
            ): IntArray {
                val compactIndices = super.addNotificationActions(mediaSession, mediaButtons, builder, actionFactory)
                builder.addAction(
                    R.drawable.ic_music_note,
                    "Car RGB Show",
                    rgbPendingIntent
                )
                return compactIndices
            }
        }.apply {
            setSmallIcon(R.drawable.ic_music_note)
        }
        setMediaNotificationProvider(notificationProvider)

        val rgbCommand = androidx.media3.session.SessionCommand(CUSTOM_COMMAND_RGB_SHOW, android.os.Bundle.EMPTY)
        val rgbButton = androidx.media3.session.CommandButton.Builder()
            .setDisplayName("Car RGB Show")
            .setIconResId(R.drawable.ic_music_note)
            .setSessionCommand(rgbCommand)
            .build()

        val sessionCallback = object : MediaSession.Callback {
            override fun onConnect(
                session: MediaSession,
                controller: MediaSession.ControllerInfo
            ): MediaSession.ConnectionResult {
                val availableCommands = androidx.media3.session.MediaSession.ConnectionResult.DEFAULT_SESSION_COMMANDS.buildUpon()
                    .add(rgbCommand)
                    .build()
                return MediaSession.ConnectionResult.AcceptedResultBuilder(session)
                    .setAvailableSessionCommands(availableCommands)
                    .setCustomLayout(listOf(rgbButton))
                    .build()
            }

            override fun onCustomCommand(
                session: MediaSession,
                controller: MediaSession.ControllerInfo,
                customCommand: androidx.media3.session.SessionCommand,
                args: android.os.Bundle
            ): com.google.common.util.concurrent.ListenableFuture<androidx.media3.session.SessionResult> {
                if (customCommand.customAction == CUSTOM_COMMAND_RGB_SHOW) {
                    try {
                        startActivity(rgbIntent)
                    } catch (_: Exception) {
                    }
                    return com.google.common.util.concurrent.Futures.immediateFuture(
                        androidx.media3.session.SessionResult(androidx.media3.session.SessionResult.RESULT_SUCCESS)
                    )
                }
                return super.onCustomCommand(session, controller, customCommand, args)
            }
        }

        mediaSession = MediaSession.Builder(this, player)
            .setSessionActivity(sessionActivityPendingIntent)
            .setCallback(sessionCallback)
            .build()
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
            pauseAllPlayersAndStopSelf()
        }
    }

    override fun onDestroy() {
        MusicSleepTimerManager.detachPauseCallback()
        mediaSession?.run {
            player.release()
            release()
            mediaSession = null
        }
        super.onDestroy()
    }

    companion object {
        const val EXTRA_OPEN_MUSIC_STUDIO = "extra_open_music_studio"
        const val EXTRA_OPEN_RGB_SHOW = "extra_open_rgb_show"
        const val CUSTOM_COMMAND_RGB_SHOW = "com.example.action.RGB_SHOW"
        private const val SESSION_REQUEST_CODE = 4012
        private const val RGB_REQUEST_CODE = 4015
    }
}
