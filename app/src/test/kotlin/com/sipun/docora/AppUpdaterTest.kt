package com.sipun.docora

import com.sipun.docora.data.AppUpdater
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AppUpdaterTest {

    @Test
    fun versionComparisonDetectsNewerReleases() {
        assertTrue(AppUpdater.isNewerVersion("1.0.1", "1.0.0"))
        assertTrue(AppUpdater.isNewerVersion("1.1.0", "1.0.9"))
        assertTrue(AppUpdater.isNewerVersion("2.0.0", "1.9.9"))
        assertTrue(AppUpdater.isNewerVersion("1.1", "1.0.5"))
    }

    @Test
    fun versionComparisonRejectsSameOrOlderReleases() {
        assertFalse(AppUpdater.isNewerVersion("1.0.0", "1.0.0"))
        assertFalse(AppUpdater.isNewerVersion("1.0", "1.0.0"))
        assertFalse(AppUpdater.isNewerVersion("1.0.0", "1.0.1"))
        assertFalse(AppUpdater.isNewerVersion("0.9.9", "1.0.0"))
    }
}
