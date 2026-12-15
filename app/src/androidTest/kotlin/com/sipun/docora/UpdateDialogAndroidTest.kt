package com.sipun.docora

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.data.AppReleaseInfo
import com.sipun.docora.ui.components.DownloadProgressDialog
import com.sipun.docora.ui.components.SettingsDialog
import com.sipun.docora.ui.components.UpToDateDialog
import com.sipun.docora.ui.components.UpdateAvailableDialog
import com.sipun.docora.ui.theme.DocoraTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class UpdateDialogAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleRelease(apkUrl: String? = "https://example.com/docora.apk") = AppReleaseInfo(
        versionName = "2.0.0",
        title = "Docora 2.0.0",
        notes = "Faster PDF rendering and new settings.",
        releaseDate = "2026-12-15",
        htmlUrl = "https://github.com/Darkstar085/Docora/releases/tag/v2.0.0",
        apkUrl = apkUrl,
        apkSizeBytes = 10 * 1024 * 1024L
    )

    @Test
    fun updateAvailableDialog_showsReleaseDetailsAndDownloadAction() {
        var downloadClicked = false
        var dismissed = false

        composeRule.setContent {
            DocoraTheme {
                UpdateAvailableDialog(
                    release = sampleRelease(),
                    currentVersion = "1.0.0",
                    isDownloaded = false,
                    onDownloadOrOpen = { downloadClicked = true },
                    onInstall = {},
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("Update available").assertIsDisplayed()
        composeRule.onNodeWithText("Docora v2.0.0 is ready (you have v1.0.0).").assertIsDisplayed()
        composeRule.onNodeWithText("2026-12-15").assertIsDisplayed()
        composeRule.onNodeWithText("Faster PDF rendering and new settings.").assertIsDisplayed()

        composeRule.onNodeWithText("Download").performClick()
        assertTrue(downloadClicked)

        composeRule.onNodeWithText("Later").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun updateAvailableDialog_downloadedShowsInstallAndFallbackShowsOpen() {
        var installClicked = false

        composeRule.setContent {
            DocoraTheme {
                UpdateAvailableDialog(
                    release = sampleRelease(),
                    currentVersion = "1.0.0",
                    isDownloaded = true,
                    onDownloadOrOpen = {},
                    onInstall = { installClicked = true },
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Update ready").assertIsDisplayed()
        composeRule.onNodeWithText("Install").performClick()
        assertTrue(installClicked)
    }

    @Test
    fun updateAvailableDialog_withoutApkUrlShowsOpenButton() {
        var openClicked = false

        composeRule.setContent {
            DocoraTheme {
                UpdateAvailableDialog(
                    release = sampleRelease(apkUrl = null),
                    currentVersion = "1.0.0",
                    isDownloaded = false,
                    onDownloadOrOpen = { openClicked = true },
                    onInstall = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("Open").performClick()
        assertTrue(openClicked)
    }

    @Test
    fun downloadProgressDialog_showsPercentAndCancels() {
        var cancelled = false

        composeRule.setContent {
            DocoraTheme {
                DownloadProgressDialog(
                    versionName = "2.0.0",
                    downloadedBytes = 500L,
                    totalBytes = 1000L,
                    onCancel = { cancelled = true }
                )
            }
        }

        composeRule.onNodeWithText("Downloading update").assertIsDisplayed()
        composeRule.onNodeWithText("Docora v2.0.0").assertIsDisplayed()
        composeRule.onNodeWithText("50%").assertIsDisplayed()
        composeRule.onNodeWithText("Cancel").performClick()
        assertTrue(cancelled)
    }

    @Test
    fun upToDateDialog_displaysVersionAndDismisses() {
        var dismissed = false

        composeRule.setContent {
            DocoraTheme {
                UpToDateDialog(
                    currentVersion = "1.0.0",
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("You're up to date").assertIsDisplayed()
        composeRule.onNodeWithText("Docora v1.0.0 is already the latest version.").assertIsDisplayed()
        composeRule.onNodeWithText("OK").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun settingsDialog_showsCheckingState() {
        composeRule.setContent {
            DocoraTheme {
                SettingsDialog(
                    currentVersion = "1.0.0",
                    isChecking = true,
                    onCheckForUpdates = {},
                    onDismiss = {}
                )
            }
        }

        composeRule.onNodeWithText("App updates").assertIsDisplayed()
        composeRule.onNodeWithText("Current version v1.0.0").assertIsDisplayed()
        composeRule.onNodeWithText("Checking…").assertIsDisplayed().assertIsNotEnabled()
    }
}
