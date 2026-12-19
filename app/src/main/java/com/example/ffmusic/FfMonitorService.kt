package com.example.ffmusic

import android.app.PendingIntent
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Lightweight Foreground Service that detects when Free Fire becomes the foreground app
 * using Android [UsageStatsManager] when FF Music Mode is enabled.
 *
 * Battery optimization:
 * - Pauses polling completely when screen is OFF.
 * - Uses 1.8s polling interval only while interactive screen is ON.
 * - Allocates zero ExoPlayer or overlay resources until user presses START MUSIC.
 */
class FfMonitorService : Service() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val stateMachine = FfDetectionStateMachine(closeGraceMs = 3_500L)
    private var monitorJob: Job? = null
    private var ffModeEnabled = false
    private var autoStartOnFfLaunch = false
    private var isScreenInteractive = true

    private val screenReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent?) {
            when (intent?.action) {
                Intent.ACTION_SCREEN_OFF -> {
                    isScreenInteractive = false
                }
                Intent.ACTION_SCREEN_ON,
                Intent.ACTION_USER_PRESENT -> {
                    isScreenInteractive = true
                }
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        FfMusicRuntimeBus.ensureNotificationChannels(this)
        val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager
        isScreenInteractive = pm?.isInteractive ?: true

        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_OFF)
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_USER_PRESENT)
        }
        ContextCompat.registerReceiver(this, screenReceiver, filter, ContextCompat.RECEIVER_NOT_EXPORTED)

        startForegroundSafely()

        scope.launch {
            FfMusicPreferencesStore.observe(applicationContext).collectLatest { prefs ->
                ffModeEnabled = prefs.enabled
                autoStartOnFfLaunch = prefs.autoStartOnFfLaunch
                if (!prefs.enabled) {
                    cancelDetectedNotification()
                    FfMusicPlaybackService.stopSessionSafely(applicationContext)
                    FfMusicRuntimeBus.update {
                        it.copy(freeFireDetected = false, detectedPackage = null)
                    }
                    stopSelf()
                }
            }
        }

        monitorJob = scope.launch {
            var lastCheckedPkg: String? = null
            while (isActive) {
                if (!ffModeEnabled) {
                    delay(1_000L)
                    continue
                }
                if (!isScreenInteractive) {
                    delay(2_500L)
                    continue
                }
                if (!FfPermissionHelper.hasUsageStatsPermission(applicationContext)) {
                    delay(4_000L)
                    continue
                }

                val nowMs = System.currentTimeMillis()
                val fgPkg = queryForegroundPackage(nowMs) ?: lastCheckedPkg
                if (!fgPkg.isNullOrBlank()) {
                    lastCheckedPkg = fgPkg
                }

                when (
                    val event = stateMachine.onForegroundPackage(
                        ffModeEnabled = ffModeEnabled,
                        foregroundPackage = fgPkg,
                        nowMs = nowMs,
                        ownPackageName = packageName
                    )
                ) {
                    is FfDetectionEvent.ShowDetectedNotification -> {
                        FfMusicRuntimeBus.update {
                            it.copy(freeFireDetected = true, detectedPackage = event.packageName)
                        }
                        if (autoStartOnFfLaunch) {
                            FfMusicPlaybackService.startMusic(applicationContext)
                        }
                        showFreeFireDetectedNotification(event.packageName)
                    }
                    FfDetectionEvent.StopSessionAndPause -> {
                        cancelDetectedNotification()
                        FfMusicRuntimeBus.update {
                            it.copy(freeFireDetected = false, detectedPackage = null)
                        }
                        FfMusicPlaybackService.stopSessionSafely(applicationContext)
                    }
                    FfDetectionEvent.NoOp -> Unit
                }

                delay(POLL_INTERVAL_MS)
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_DISABLE_FF_MODE) {
            scope.launch {
                FfMusicPreferencesStore.setEnabled(applicationContext, false)
                cancelDetectedNotification()
                FfMusicPlaybackService.stopSessionSafely(applicationContext)
                stopSelf()
            }
            return START_NOT_STICKY
        }
        startForegroundSafely()
        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        runCatching { unregisterReceiver(screenReceiver) }
        monitorJob?.cancel()
        scope.cancel()
        cancelDetectedNotification()
        super.onDestroy()
    }

    private fun startForegroundSafely() {
        val openSettingsIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(FfMusicRuntimeBus.EXTRA_OPEN_FF_MUSIC_SETTINGS, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            REQ_OPEN_SETTINGS,
            openSettingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val disableIntent = Intent(this, FfMonitorService::class.java).apply {
            action = ACTION_DISABLE_FF_MODE
        }
        val disablePending = PendingIntent.getService(
            this,
            REQ_DISABLE_MODE,
            disableIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, FfMusicRuntimeBus.CHANNEL_MONITOR_ID)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle("Naxora FF Mode Active")
            .setContentText("Waiting for Free Fire launch • Tap to configure")
            .setContentIntent(openPending)
            .setOngoing(true)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_MIN)
            .addAction(0, "Turn Off", disablePending)
            .build()

        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
                startForeground(
                    FfMusicRuntimeBus.NOTIF_MONITOR_ID,
                    notification,
                    ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
                )
            } else {
                startForeground(FfMusicRuntimeBus.NOTIF_MONITOR_ID, notification)
            }
        }
    }

    private fun showFreeFireDetectedNotification(detectedPackage: String) {
        if (!FfPermissionHelper.hasNotificationPermission(this)) return

        val startMusicIntent = Intent(this, FfMusicPlaybackService::class.java).apply {
            action = FfMusicPlaybackService.ACTION_START_FF_MUSIC
        }
        val startPending = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            PendingIntent.getForegroundService(
                this,
                REQ_START_MUSIC,
                startMusicIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        } else {
            PendingIntent.getService(
                this,
                REQ_START_MUSIC,
                startMusicIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        val notNowIntent = Intent(this, FfBootAndActionReceiver::class.java).apply {
            action = FfMusicRuntimeBus.ACTION_NOT_NOW
        }
        val notNowPending = PendingIntent.getBroadcast(
            this,
            REQ_NOT_NOW,
            notNowIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val openSettingsIntent = Intent(this, MainActivity::class.java).apply {
            putExtra(FfMusicRuntimeBus.EXTRA_OPEN_FF_MUSIC_SETTINGS, true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val openPending = PendingIntent.getActivity(
            this,
            REQ_DETECT_TAP,
            openSettingsIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val editionLabel = if (detectedPackage == "com.dts.freefiremax") "Free Fire MAX" else "Free Fire"
        val notification = NotificationCompat.Builder(this, FfMusicRuntimeBus.CHANNEL_DETECT_ID)
            .setSmallIcon(R.drawable.ic_music_note)
            .setContentTitle("NAXORA – FREE FIRE DETECTED")
            .setContentText("Ready for your gaming music? ($editionLabel)")
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText("Ready for your gaming music? Tap START MUSIC to launch your dedicated FF playlist and floating controller.")
            )
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setCategory(NotificationCompat.CATEGORY_EVENT)
            .setAutoCancel(true)
            .setContentIntent(openPending)
            .addAction(0, "START MUSIC", startPending)
            .addAction(0, "NOT NOW", notNowPending)
            .build()

        runCatching {
            NotificationManagerCompat.from(this).notify(FfMusicRuntimeBus.NOTIF_DETECTED_ID, notification)
        }
    }

    private fun cancelDetectedNotification() {
        runCatching {
            NotificationManagerCompat.from(this).cancel(FfMusicRuntimeBus.NOTIF_DETECTED_ID)
        }
    }

    private fun queryForegroundPackage(nowMs: Long): String? {
        return runCatching {
            val usm = getSystemService(Context.USAGE_STATS_SERVICE) as? UsageStatsManager ?: return null
            // Primary: accurate UsageEvents transitions over the last 12 seconds
            val events = usm.queryEvents(nowMs - 12_000L, nowMs)
            val event = UsageEvents.Event()
            var latestPkg: String? = null
            var latestTime = 0L
            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val isForegroundEvent =
                    event.eventType == UsageEvents.Event.ACTIVITY_RESUMED ||
                        (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                            @Suppress("DEPRECATION")
                            event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND)
                if (isForegroundEvent && event.timeStamp >= latestTime) {
                    latestTime = event.timeStamp
                    latestPkg = event.packageName
                }
            }
            if (!latestPkg.isNullOrBlank()) return latestPkg

            // Fallback: most recently used package in the last 30 seconds
            val stats = usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                nowMs - 30_000L,
                nowMs
            )
            stats?.maxByOrNull { it.lastTimeUsed }?.packageName
        }.getOrNull()
    }

    companion object {
        const val ACTION_DISABLE_FF_MODE = "com.example.ffmusic.ACTION_DISABLE_FF_MODE"
        private const val POLL_INTERVAL_MS = 1_800L
        private const val REQ_OPEN_SETTINGS = 7201
        private const val REQ_DISABLE_MODE = 7202
        private const val REQ_START_MUSIC = 7203
        private const val REQ_NOT_NOW = 7204
        private const val REQ_DETECT_TAP = 7205

        fun startSafely(context: Context) {
            if (!FfPermissionHelper.hasUsageStatsPermission(context)) return
            runCatching {
                val intent = Intent(context, FfMonitorService::class.java)
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stopSafely(context: Context) {
            runCatching {
                context.stopService(Intent(context, FfMonitorService::class.java))
            }
        }
    }
}
