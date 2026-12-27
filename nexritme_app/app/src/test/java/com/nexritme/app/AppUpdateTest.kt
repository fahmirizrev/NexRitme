package com.nexritme.app

import com.nexritme.app.update.AppUpdater
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdateTest {
    @Test
    fun newerReleaseIsDetected() {
        assertTrue(AppUpdater.isNewer("0.3.0", "0.2.0-dev"))
        assertTrue(AppUpdater.isNewer("0.2.0", "0.2.0-dev"))
        assertTrue(AppUpdater.isNewer("1.0.0", "0.9.9"))
    }

    @Test
    fun sameOrOlderIsNotAnUpdate() {
        assertFalse(AppUpdater.isNewer("0.2.0", "0.2.0"))
        assertFalse(AppUpdater.isNewer("0.1.0-beta", "0.2.0-dev"))
        assertFalse(AppUpdater.isNewer("0.2.0-dev", "0.2.0"))
    }
}
