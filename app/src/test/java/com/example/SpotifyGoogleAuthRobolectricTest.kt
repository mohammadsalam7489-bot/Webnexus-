package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.music.getDefaultWebClientId
import com.example.ui.components.music.SpotifyGoogleAuthScreen
import com.example.ui.theme.WebNexusTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class SpotifyGoogleAuthRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `default_web_client_id is present from google-services`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val clientId = getDefaultWebClientId(context)
        assertNotNull(clientId)
        assertFalse(clientId.isNullOrBlank())
    }

    @Test
    fun `SpotifyGoogleAuthScreen renders both Google sign-in buttons enabled immediately`() {
        composeRule.setContent {
            WebNexusTheme {
                SpotifyGoogleAuthScreen(onAuthenticated = {})
            }
        }

        composeRule.onNodeWithTag("spotify_google_auth_screen").assertIsDisplayed()
        composeRule.onNodeWithTag("spotify_google_continue_btn")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeRule.onNodeWithTag("spotify_google_browser_btn")
            .assertIsDisplayed()
            .assertIsEnabled()
        composeRule.onNodeWithTag("spotify_guest_continue_btn")
            .assertIsDisplayed()
            .assertIsEnabled()
    }

    @Test
    fun `Continue as Guest button triggers guest entry callback`() {
        var guestEntered = false
        composeRule.setContent {
            WebNexusTheme {
                SpotifyGoogleAuthScreen(
                    onAuthenticated = {},
                    onContinueAsGuest = { guestEntered = true }
                )
            }
        }

        composeRule.onNodeWithTag("spotify_guest_continue_btn").performClick()
        assertTrue(guestEntered)
    }
}
