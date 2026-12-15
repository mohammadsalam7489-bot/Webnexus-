package com.example.service

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Shared in-process state bridge between [MusicPlaybackService] (notification RGB toggle)
 * and the Compose UI ([com.example.MainActivity] / [com.example.ui.screens.MusicPremiumScreen]).
 */
object MusicRgbStateHolder {
    private val _isRgbShowActive = MutableStateFlow(false)
    val isRgbShowActive: StateFlow<Boolean> = _isRgbShowActive.asStateFlow()

    fun setActive(active: Boolean) {
        _isRgbShowActive.value = active
    }

    fun toggle(): Boolean {
        val next = !_isRgbShowActive.value
        _isRgbShowActive.value = next
        return next
    }
}
