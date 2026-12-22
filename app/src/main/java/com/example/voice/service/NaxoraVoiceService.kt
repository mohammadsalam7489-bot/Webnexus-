package com.example.voice.service

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.voice.NaxoraVoiceAssistantManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Background Foreground Service (`foregroundServiceType="microphone"`) enabling hands-free
 * "Hey Naxora" voice control while the user is in Free Fire, switching apps, or screen-locked,
 * plus one-tap notification quick controls (Talk, Next, Pause/Resume, Vol-, Vol+, Stop).
 */
class NaxoraVoiceService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var assistantManager: NaxoraVoiceAssistantManager
    private var wakeLock: android.os.PowerManager.WakeLock? = null

    override fun onCreate() {
        super.onCreate()
        assistantManager = NaxoraVoiceAssistantManager.getInstance(this)
        ensureChannel()
        _isRunning.value = true
        runCatching {
            val pm = getSystemService(Context.POWER_SERVICE) as? android.os.PowerManager
            wakeLock = pm?.newWakeLock(
                android.os.PowerManager.PARTIAL_WAKE_LOCK,
                "NaxoraMusic::VoiceAssistantWakeLock"
            )?.apply {
                setReferenceCounted(false)
                acquire(4L * 60L * 60L * 1000L) // Safe 4-hour max cap
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action.orEmpty()
        if (action == ACTION_STOP_SERVICE) {
            assistantManager.stopWakeWordLoop()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
            return START_NOT_STICKY
        }

        val hasMic = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasMic) {
            stopSelf()
            return START_NOT_STICKY
        }

        val gamingMode = intent?.getBooleanExtra(EXTRA_GAMING_MODE, assistantManager.uiState.value.isGamingModeActive)
            ?: assistantManager.uiState.value.isGamingModeActive

        promoteToForeground(gamingMode)
        _isRunning.value = true

        when (action) {
            ACTION_TALK_NOW -> {
                assistantManager.triggerPushToTalk()
            }
            ACTION_NEXT_TRACK -> {
                serviceScope.launch { assistantManager.playbackController.nextTrack() }
            }
            ACTION_TOGGLE_PLAY_PAUSE -> {
                serviceScope.launch {
                    val snap = assistantManager.playbackController.getNowPlayingSnapshot()
                    if (snap.isPlaying) {
                        assistantManager.playbackController.pause()
                    } else {
                        assistantManager.playbackController.resume()
                    }
                }
            }
            ACTION_VOL_DOWN -> {
                assistantManager.playbackController.adjustVolume(up = false, steps = 2)
            }
            ACTION_VOL_UP -> {
                assistantManager.playbackController.adjustVolume(up = true, steps = 2)
            }
            else -> {
                assistantManager.startWakeWordLoop(gamingMode = gamingMode)
            }
        }

        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        _isRunning.value = false
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
        assistantManager.stopWakeWordLoop()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun promoteToForeground(gamingMode: Boolean) {
        val notification = buildNotification(gamingMode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val fgsType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MICROPHONE
            } else {
                0
            }
            if (fgsType != 0) {
                startForeground(NOTIFICATION_ID, notification, fgsType)
            } else {
                startForeground(NOTIFICATION_ID, notification)
            }
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun buildNotification(gamingMode: Boolean): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            REQ_OPEN,
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_VOICE_ASSISTANT, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val talkIntent = PendingIntent.getActivity(
            this,
            REQ_TALK,
            Intent(this, MainActivity::class.java).apply {
                action = ACTION_ASK_NAXORA
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
                putExtra(EXTRA_OPEN_VOICE_ASSISTANT, true)
                putExtra(EXTRA_START_VOICE_COMMAND, true)
            },
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextIntent = servicePendingIntent(ACTION_NEXT_TRACK, REQ_NEXT)
        val volDownIntent = servicePendingIntent(ACTION_VOL_DOWN, REQ_VOLDOWN)
        val stopIntent = servicePendingIntent(ACTION_STOP_SERVICE, REQ_STOP)

        val title = if (gamingMode) {
            getString(R.string.voice_gaming_mode_title) + " • Voice Active"
        } else {
            getString(R.string.voice_assistant_title) + " • Say \"Hey Naxora\""
        }
        val body = if (gamingMode) {
            "Say \"Hey Naxora, next song\" or \"lower the volume\" hands-free while using other apps"
        } else {
            "Hands-free music voice listening • Tap Talk or use quick controls"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(R.drawable.ic_music_note, "Talk", talkIntent)
            .addAction(R.drawable.ic_music_note, "Next", nextIntent)
            .addAction(R.drawable.ic_music_note, "Vol -", volDownIntent)
            .addAction(R.drawable.ic_music_note, "Stop", stopIntent)
            .build()
    }

    private fun servicePendingIntent(action: String, reqCode: Int): PendingIntent {
        val intent = Intent(this, NaxoraVoiceService::class.java).apply {
            this.action = action
        }
        return PendingIntent.getService(
            this,
            reqCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = getSystemService(NotificationManager::class.java) ?: return
            if (manager.getNotificationChannel(CHANNEL_ID) == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    getString(R.string.voice_channel_name),
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Hands-free Hey Naxora voice assistant controls"
                    setSound(null, null)
                    setShowBadge(false)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    companion object {
        const val EXTRA_GAMING_MODE = "extra_gaming_mode"
        const val EXTRA_OPEN_VOICE_ASSISTANT = "extra_open_voice_assistant"
        const val EXTRA_START_VOICE_COMMAND = "extra_start_voice_command"
        const val ACTION_ASK_NAXORA = "com.example.voice.action.ASK_NAXORA"
        private const val ACTION_START = "com.example.voice.action.START"
        private const val ACTION_TALK_NOW = "com.example.voice.action.TALK_NOW"
        private const val ACTION_NEXT_TRACK = "com.example.voice.action.NEXT_TRACK"
        private const val ACTION_TOGGLE_PLAY_PAUSE = "com.example.voice.action.TOGGLE_PLAY_PAUSE"
        private const val ACTION_VOL_DOWN = "com.example.voice.action.VOL_DOWN"
        private const val ACTION_VOL_UP = "com.example.voice.action.VOL_UP"
        private const val ACTION_STOP_SERVICE = "com.example.voice.action.STOP"

        private const val CHANNEL_ID = "naxora_voice_assistant_channel_v1"
        private const val NOTIFICATION_ID = 4088

        private const val REQ_OPEN = 5101
        private const val REQ_TALK = 5102
        private const val REQ_NEXT = 5103
        private const val REQ_VOLDOWN = 5104
        private const val REQ_STOP = 5105

        private val _isRunning = MutableStateFlow(false)
        val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

        fun start(context: Context, gamingMode: Boolean = false): Boolean {
            val hasMic = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasMic) return false

            val intent = Intent(context, NaxoraVoiceService::class.java).apply {
                action = ACTION_START
                putExtra(EXTRA_GAMING_MODE, gamingMode)
            }
            return runCatching {
                ContextCompat.startForegroundService(context, intent)
                true
            }.getOrDefault(false)
        }

        fun stop(context: Context) {
            val intent = Intent(context, NaxoraVoiceService::class.java).apply {
                action = ACTION_STOP_SERVICE
            }
            runCatching { context.startService(intent) }
        }
    }
}
