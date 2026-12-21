package com.sipun.docora.data

import android.content.Context
import androidx.annotation.StringRes
import com.sipun.docora.R

enum class AppTheme(@param:StringRes val labelRes: Int) {
    DARK(R.string.theme_dark),
    LIGHT(R.string.theme_light),
    SYSTEM(R.string.theme_system)
}

data class ThemeState(
    val theme: AppTheme = AppTheme.SYSTEM,
    val pureBlack: Boolean = false,
    val dynamicColor: Boolean = false,
    val accentColor: Long = DocoraAccentPresets.first(),
    val liquidGlass: Boolean = true
)

val DocoraAccentPresets: List<Long> = listOf(
    0xFF0072FFL,
    0xFF1E7EA0L,
    0xFF667EEAL,
    0xFF8E44ADL,
    0xFF662D91L,
    0xFFE25454L,
    0xFFC31432L,
    0xFFFF5E62L,
    0xFFFF8A00L,
    0xFF11998EL,
    0xFF34D1BFL,
    0xFF43E97BL
)

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("docora_theme_prefs", Context.MODE_PRIVATE)

    fun load(): ThemeState {
        val themeName = prefs.getString(KEY_THEME, AppTheme.SYSTEM.name) ?: AppTheme.SYSTEM.name
        val theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.SYSTEM)
        val pureBlack = prefs.getBoolean(KEY_PURE_BLACK, false)
        val dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, false)
        val accentColor = prefs.getLong(KEY_ACCENT_COLOR, DocoraAccentPresets.first())
        val liquidGlass = prefs.getBoolean(KEY_LIQUID_GLASS, true)
        return ThemeState(
            theme = theme,
            pureBlack = pureBlack,
            dynamicColor = dynamicColor,
            accentColor = accentColor,
            liquidGlass = liquidGlass
        )
    }

    fun setTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME, theme.name).apply()
    }

    fun setPureBlack(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_PURE_BLACK, enabled).apply()
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_DYNAMIC_COLOR, enabled).apply()
    }

    fun setAccentColor(colorArgb: Long) {
        prefs.edit().putLong(KEY_ACCENT_COLOR, colorArgb).apply()
    }

    fun setLiquidGlass(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LIQUID_GLASS, enabled).apply()
    }

    private companion object {
        const val KEY_THEME = "theme"
        const val KEY_PURE_BLACK = "pure_black"
        const val KEY_DYNAMIC_COLOR = "dynamic_color"
        const val KEY_ACCENT_COLOR = "accent_color"
        const val KEY_LIQUID_GLASS = "liquid_glass"
    }
}
