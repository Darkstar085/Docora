package com.sipun.docora

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.sipun.docora.data.AppTheme
import com.sipun.docora.data.DocoraAccentPresets
import com.sipun.docora.data.ThemePreferences
import com.sipun.docora.data.ThemeState
import com.sipun.docora.ui.screens.SettingsScreen
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsAndThemeAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appearanceSubPage_switchesThemePureBlackAndDynamicColor() {
        var state by mutableStateOf(
            ThemeState(
                theme = AppTheme.LIGHT,
                pureBlack = false,
                dynamicColor = false,
                accentColor = DocoraAccentPresets.first()
            )
        )

        composeRule.setContent {
            DocoraTheme(themeState = state) {
                SettingsScreen(
                    currentVersion = "1.0.0",
                    isCheckingUpdates = false,
                    themeState = state,
                    hasStoragePermission = true,
                    canInstallUpdates = false,
                    onThemeChange = { state = state.copy(theme = it) },
                    onPureBlackChange = { state = state.copy(pureBlack = it) },
                    onDynamicColorChange = { state = state.copy(dynamicColor = it) },
                    onAccentColorChange = { state = state.copy(accentColor = it) },
                    onLiquidGlassChange = { state = state.copy(liquidGlass = it) },
                    onRequestStoragePermission = {},
                    onOpenInstallPermissionSettings = {},
                    onCheckForUpdates = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Appearance").performClick()
        composeRule.onNodeWithText("THEME").assertIsDisplayed()
        composeRule.onNodeWithText("Pure black").assertDoesNotExist()
        composeRule.onNodeWithText("Accent color").assertIsDisplayed()
        composeRule.onNodeWithContentDescription("Selected accent").assertIsDisplayed()

        composeRule.onNodeWithText("Dark").performClick()
        composeRule.waitForIdle()
        assertEquals(AppTheme.DARK, state.theme)
        composeRule.onNodeWithText("Pure black").assertIsDisplayed()

        composeRule.onAllNodes(isToggleable())[0].performClick()
        composeRule.waitForIdle()
        assertTrue(state.pureBlack)
        assertEquals(Color.Black, DocoraColors.Background)

        composeRule.onAllNodes(isToggleable())[1].performClick()
        composeRule.waitForIdle()
        assertTrue(state.dynamicColor)
        composeRule.onNodeWithText("Accent color").assertDoesNotExist()

        composeRule.onNodeWithText("Liquid Glass").assertIsDisplayed()
        composeRule.onAllNodes(isToggleable())[2].performClick()
        composeRule.waitForIdle()
        assertFalse(state.liquidGlass)
    }

    @Test
    fun permissionsSubPage_showsStatusAndTriggersCallbacks() {
        var storageClicked = false
        var installClicked = false

        composeRule.setContent {
            DocoraTheme {
                SettingsScreen(
                    currentVersion = "1.0.0",
                    isCheckingUpdates = false,
                    themeState = ThemeState(),
                    hasStoragePermission = true,
                    canInstallUpdates = false,
                    onThemeChange = {},
                    onPureBlackChange = {},
                    onDynamicColorChange = {},
                    onAccentColorChange = {},
                    onLiquidGlassChange = {},
                    onRequestStoragePermission = { storageClicked = true },
                    onOpenInstallPermissionSettings = { installClicked = true },
                    onCheckForUpdates = {},
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("Permissions").performClick()
        composeRule.onNodeWithText("All-files storage").assertIsDisplayed()
        composeRule.onNodeWithText("Allowed").assertIsDisplayed()
        composeRule.onNodeWithText("Install app updates").assertIsDisplayed()
        composeRule.onNodeWithText("Allow").assertIsDisplayed()

        composeRule.onNodeWithText("All-files storage").performClick()
        composeRule.onNodeWithText("Install app updates").performClick()
        assertTrue(storageClicked)
        assertTrue(installClicked)

        composeRule.onNode(hasClickAction() and hasContentDescription("Back")).performClick()
        composeRule.onNodeWithText("Appearance, permissions, and updates").assertIsDisplayed()
    }

    @Test
    fun aboutSubPage_displaysVersionAndTriggersUpdateCheck() {
        var checkClicked = false
        var checking by mutableStateOf(false)

        composeRule.setContent {
            DocoraTheme {
                SettingsScreen(
                    currentVersion = "1.2.3",
                    isCheckingUpdates = checking,
                    themeState = ThemeState(),
                    hasStoragePermission = false,
                    canInstallUpdates = false,
                    onThemeChange = {},
                    onPureBlackChange = {},
                    onDynamicColorChange = {},
                    onAccentColorChange = {},
                    onLiquidGlassChange = {},
                    onRequestStoragePermission = {},
                    onOpenInstallPermissionSettings = {},
                    onCheckForUpdates = {
                        checkClicked = true
                        checking = true
                    },
                    onBack = {}
                )
            }
        }

        composeRule.onNodeWithText("About").performClick()
        composeRule.onNodeWithText("Version 1.2.3").assertIsDisplayed()
        composeRule.onNodeWithText("Check for updates").performClick()
        assertTrue(checkClicked)
        composeRule.onNodeWithText("Checking…").assertIsDisplayed().assertIsNotEnabled()
    }

    @Test
    fun themePreferences_persistsAndRestoresStateOnDevice() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val prefs = ThemePreferences(context)
        val original = prefs.load()
        try {
            val accent = DocoraAccentPresets[2]
            prefs.setTheme(AppTheme.DARK)
            prefs.setPureBlack(true)
            prefs.setDynamicColor(false)
            prefs.setAccentColor(accent)
            prefs.setLiquidGlass(true)

            val loaded = prefs.load()
            assertEquals(AppTheme.DARK, loaded.theme)
            assertTrue(loaded.pureBlack)
            assertEquals(false, loaded.dynamicColor)
            assertEquals(accent, loaded.accentColor)
            assertTrue(loaded.liquidGlass)
        } finally {
            prefs.setTheme(original.theme)
            prefs.setPureBlack(original.pureBlack)
            prefs.setDynamicColor(original.dynamicColor)
            prefs.setAccentColor(original.accentColor)
            prefs.setLiquidGlass(original.liquidGlass)
        }
    }
}
