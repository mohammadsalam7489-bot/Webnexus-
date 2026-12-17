package com.example.service

import com.example.model.MusicTrack
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared in-process state bridge between [MusicPlaybackService] (notification RGB toggle
 * & live playback metadata) and the root Compose UI ([com.example.MainActivity] /
 * [com.example.ui.components.BmwRgbAmbientOverlay]).
 */
object MusicRgbStateHolder {
    private val _isRgbShowActive = MutableStateFlow(false)
    val isRgbShowActive: StateFlow<Boolean> = _isRgbShowActive.asStateFlow()

    private val _openCustomizerRequested = MutableStateFlow(false)
    val openCustomizerRequested: StateFlow<Boolean> = _openCustomizerRequested.asStateFlow()

    private val _configVersion = MutableStateFlow(0L)
    val configVersion: StateFlow<Long> = _configVersion.asStateFlow()

    private val _activeTrack = MutableStateFlow<MusicTrack?>(null)
    val activeTrack: StateFlow<MusicTrack?> = _activeTrack.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _queueTracks = MutableStateFlow<List<MusicTrack>>(emptyList())
    val queueTracks: StateFlow<List<MusicTrack>> = _queueTracks.asStateFlow()

    fun setActive(active: Boolean) {
        _isRgbShowActive.value = active
        if (!active) {
            _openCustomizerRequested.value = false
        }
    }

    fun toggle(): Boolean {
        val next = !_isRgbShowActive.value
        _isRgbShowActive.value = next
        if (!next) {
            _openCustomizerRequested.value = false
        }
        return next
    }

    fun requestOpenCustomizer() {
        _isRgbShowActive.value = true
        _openCustomizerRequested.value = true
    }

    fun consumeOpenCustomizerRequest() {
        _openCustomizerRequested.value = false
    }

    fun notifyConfigChanged() {
        _configVersion.value = _configVersion.value + 1L
    }

    fun updatePlaybackSnapshot(
        currentTrack: MusicTrack?,
        playing: Boolean,
        queue: List<MusicTrack>
    ) {
        _activeTrack.value = currentTrack
        _isPlaying.value = playing
        _queueTracks.value = queue
    }
}
