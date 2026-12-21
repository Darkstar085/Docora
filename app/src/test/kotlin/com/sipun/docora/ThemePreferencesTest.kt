package com.sipun.docora

import com.sipun.docora.data.AppTheme
import com.sipun.docora.data.DocoraAccentPresets
import com.sipun.docora.data.ThemeState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemePreferencesTest {

    @Test
    fun accentPresetsContainTwelveDistinctColors() {
        assertEquals(12, DocoraAccentPresets.size)
        assertEquals(12, DocoraAccentPresets.distinct().size)
    }

    @Test
    fun themeStateDefaultsAreValid() {
        val state = ThemeState()
        assertEquals(AppTheme.SYSTEM, state.theme)
        assertFalse(state.pureBlack)
        assertTrue(state.dynamicColor)
        assertFalse(state.liquidGlass)
        assertEquals(DocoraAccentPresets.first(), state.accentColor)
    }
}
