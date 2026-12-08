package com.example

import com.example.data.network.AppUpdateChecker
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateCheckerTest {

    @Test
    fun `normalizeVersion strips v prefix and prerelease suffixes`() {
        assertEquals("1.0.4", AppUpdateChecker.normalizeVersion("v1.0.4"))
        assertEquals("2.1.0", AppUpdateChecker.normalizeVersion(" V2.1.0-beta1 "))
        assertEquals("1.0.12", AppUpdateChecker.normalizeVersion("1.0.12+build5"))
    }

    @Test
    fun `isNewerVersion compares semantic version segments accurately`() {
        assertTrue(AppUpdateChecker.isNewerVersion("v1.0.1", "1.0.0"))
        assertTrue(AppUpdateChecker.isNewerVersion("v1.0.10", "1.0.2"))
        assertTrue(AppUpdateChecker.isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(AppUpdateChecker.isNewerVersion("V2.0.0", "1.9.9"))
        assertTrue(AppUpdateChecker.isNewerVersion("v1.2", "1.0.9"))

        assertFalse(AppUpdateChecker.isNewerVersion("v1.0.0", "1.0.0"))
        assertFalse(AppUpdateChecker.isNewerVersion("v1.0.2", "1.0.3"))
        assertFalse(AppUpdateChecker.isNewerVersion("v0.9.9", "1.0.0"))
    }
}
