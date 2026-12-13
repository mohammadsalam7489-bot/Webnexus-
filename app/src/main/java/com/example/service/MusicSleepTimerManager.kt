package com.example.service

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Background-safe Sleep Timer controller for [MusicPlaybackService].
 * Continues counting down even when the Music Studio UI is minimized or screen is off,
 * and stops/pauses playback cleanly once the timer reaches zero or after the current track ends.
 */
object MusicSleepTimerManager {

    private val scope: CoroutineScope by lazy {
        val dispatcher = try {
            Dispatchers.Main.immediate
        } catch (_: Throwable) {
            Dispatchers.Default
        }
        CoroutineScope(SupervisorJob() + dispatcher)
    }
    private var timerJob: Job? = null

    @Volatile
    private var onPausePlayback: (() -> Unit)? = null

    private val _remainingSeconds = MutableStateFlow<Long?>(null)
    val remainingSeconds: StateFlow<Long?> = _remainingSeconds.asStateFlow()

    private val _stopAfterCurrentTrack = MutableStateFlow(false)
    val stopAfterCurrentTrack: StateFlow<Boolean> = _stopAfterCurrentTrack.asStateFlow()

    private val _configuredMinutes = MutableStateFlow<Int?>(null)
    val configuredMinutes: StateFlow<Int?> = _configuredMinutes.asStateFlow()

    fun attachPauseCallback(callback: () -> Unit) {
        onPausePlayback = callback
    }

    fun detachPauseCallback() {
        onPausePlayback = null
    }

    fun startMinutesTimer(minutes: Int) {
        val safeMinutes = minutes.coerceIn(1, 720)
        timerJob?.cancel()
        _stopAfterCurrentTrack.value = false
        _configuredMinutes.value = safeMinutes
        val totalSeconds = safeMinutes * 60L
        _remainingSeconds.value = totalSeconds

        timerJob = scope.launch {
            var remaining = totalSeconds
            while (remaining > 0L) {
                delay(1_000L)
                remaining -= 1L
                _remainingSeconds.value = remaining
            }
            _remainingSeconds.value = null
            _configuredMinutes.value = null
            onPausePlayback?.invoke()
        }
    }

    fun enableStopAfterCurrentTrack() {
        timerJob?.cancel()
        _remainingSeconds.value = null
        _configuredMinutes.value = null
        _stopAfterCurrentTrack.value = true
    }

    fun consumeStopAfterCurrentTrackIfArmed(): Boolean {
        if (_stopAfterCurrentTrack.value) {
            _stopAfterCurrentTrack.value = false
            onPausePlayback?.invoke()
            return true
        }
        return false
    }

    fun cancelTimer() {
        timerJob?.cancel()
        timerJob = null
        _remainingSeconds.value = null
        _configuredMinutes.value = null
        _stopAfterCurrentTrack.value = false
    }

    fun formatCountdown(totalSeconds: Long): String {
        val safe = totalSeconds.coerceAtLeast(0L)
        val hours = safe / 3600L
        val mins = (safe % 3600L) / 60L
        val secs = safe % 60L
        return if (hours > 0L) {
            "%d:%02d:%02d".format(hours, mins, secs)
        } else {
            "%02d:%02d".format(mins, secs)
        }
    }
}
