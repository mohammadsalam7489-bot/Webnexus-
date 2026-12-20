package com.example.analytics

import android.content.Context
import android.os.Bundle
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.auth.FirebaseUser

/**
 * Firebase Analytics tracker for Naxora Music.
 * Sends real active-user telemetry (User ID, Google auth login, screen views, searches,
 * music playback, playlists, favorites, and voice commands) directly to Firebase / Google Analytics.
 */
object AnalyticsTracker {

    @Volatile
    private var collectionEnabledApplied = false

    private fun instance(context: Context): FirebaseAnalytics? {
        return try {
            FirebaseAnalytics.getInstance(context.applicationContext).also { fa ->
                if (!collectionEnabledApplied) {
                    fa.setAnalyticsCollectionEnabled(true)
                    collectionEnabledApplied = true
                }
            }
        } catch (_: Throwable) {
            null
        }
    }

    fun initialize(context: Context) {
        instance(context)
    }

    fun onUserAuthenticated(context: Context, user: FirebaseUser, viaInteractiveSignIn: Boolean = false) {
        try {
            val fa = instance(context) ?: return
            fa.setUserId(user.uid)
            fa.setUserProperty("auth_provider", "google")
            fa.setUserProperty("app_edition", "naxora_music")
            if (viaInteractiveSignIn) {
                val bundle = Bundle().apply {
                    putString(FirebaseAnalytics.Param.METHOD, "google")
                }
                fa.logEvent(FirebaseAnalytics.Event.LOGIN, bundle)
            }
        } catch (_: Throwable) {
        }
    }

    fun onUserSignedOut(context: Context) {
        try {
            val fa = instance(context) ?: return
            fa.logEvent("user_sign_out", Bundle())
            fa.setUserId(null)
        } catch (_: Throwable) {
        }
    }

    fun logScreenView(context: Context, screenName: String) {
        try {
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
                putString(FirebaseAnalytics.Param.SCREEN_CLASS, "MainActivity")
            }
            instance(context)?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
        } catch (_: Throwable) {
        }
    }

    fun logSearch(context: Context, query: String) {
        try {
            val clean = query.trim()
            if (clean.isBlank()) return
            val bundle = Bundle().apply {
                putString(FirebaseAnalytics.Param.SEARCH_TERM, clean.take(100))
            }
            instance(context)?.logEvent(FirebaseAnalytics.Event.SEARCH, bundle)
        } catch (_: Throwable) {
        }
    }

    fun logMusicPlay(context: Context, title: String, isLiveRadio: Boolean) {
        try {
            val bundle = Bundle().apply {
                putString("track_title", title.take(80))
                putString("stream_type", if (isLiveRadio) "live_radio" else "music")
            }
            instance(context)?.logEvent("music_play", bundle)
        } catch (_: Throwable) {
        }
    }

    fun logVoiceCommand(context: Context, intentName: String, languageTag: String) {
        try {
            val bundle = Bundle().apply {
                putString("voice_intent", intentName.take(40))
                putString("language_tag", languageTag.take(16))
            }
            instance(context)?.logEvent("voice_command", bundle)
        } catch (_: Throwable) {
        }
    }

    fun logPlaylistCreated(context: Context) {
        try {
            instance(context)?.logEvent("playlist_create", Bundle())
        } catch (_: Throwable) {
        }
    }

    fun logFavoriteToggle(context: Context, liked: Boolean) {
        try {
            val bundle = Bundle().apply {
                putString("action", if (liked) "like" else "unlike")
            }
            instance(context)?.logEvent("favorite_toggle", bundle)
        } catch (_: Throwable) {
        }
    }

    fun logRgbShowToggle(context: Context, enabled: Boolean, editionId: String? = null) {
        try {
            val bundle = Bundle().apply {
                putString("rgb_state", if (enabled) "on" else "off")
                if (!editionId.isNullOrBlank()) {
                    putString("car_edition", editionId)
                }
            }
            instance(context)?.logEvent("car_rgb_toggle", bundle)
        } catch (_: Throwable) {
        }
    }
}
