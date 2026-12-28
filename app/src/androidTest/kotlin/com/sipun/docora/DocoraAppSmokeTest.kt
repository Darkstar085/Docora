package com.sipun.docora

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DocoraAppSmokeTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun homeDisplaysHeroAndSwitchesTabsAndSettings() {
        composeRule.onNodeWithText("Open a document").assertIsDisplayed()
        composeRule.onNodeWithText("Open").assertIsDisplayed()

        composeRule.onNode(hasClickAction() and hasText("Files")).performClick()
        composeRule.onNodeWithText("Documents on your device").assertIsDisplayed()

        composeRule.onNode(hasClickAction() and hasText("Recent")).performClick()
        composeRule.onNodeWithText("Recently opened documents").assertIsDisplayed()

        composeRule.onNode(hasClickAction() and hasText("Home")).performClick()
        composeRule.onNodeWithText("Open a document").assertIsDisplayed()

        composeRule.onNode(hasClickAction() and hasContentDescription("Settings")).performClick()
        composeRule.onNodeWithText("Appearance, permissions, and updates").assertIsDisplayed()
        composeRule.onNode(hasClickAction() and hasContentDescription("Back")).performClick()
        composeRule.onNodeWithText("Appearance, permissions, and updates").assertDoesNotExist()
    }
}
