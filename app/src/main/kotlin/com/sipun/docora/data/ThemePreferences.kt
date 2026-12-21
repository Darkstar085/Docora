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
    val dynamicColor: Boolean = true,
    val accentColor: Long = 0xFF7050B8L,
    val liquidGlass: Boolean = false
)

val DocoraAccentPresets: List<Long> = listOf(
    0xFF7050B8L,
    0xFF4F46E5L,
    0xFF2563EBL,
    0xFF0284C7L,
    0xFF0D9488L,
    0xFF16A34AL,
    0xFF65A30DL,
    0xFFD97706L,
    0xFFEA580CL,
    0xFFDC2626L,
    0xFFE11D48L,
    0xFF9333EAL
)

class ThemePreferences(context: Context) {
    private val prefs = context.getSharedPreferences("docora_theme_prefs", Context.MODE_PRIVATE)

    fun load(): ThemeState {
        val themeName = prefs.getString(KEY_THEME, AppTheme.SYSTEM.name) ?: AppTheme.SYSTEM.name
        val theme = runCatching { AppTheme.valueOf(themeName) }.getOrDefault(AppTheme.SYSTEM)
        val pureBlack = prefs.getBoolean(KEY_PURE_BLACK, false)
        val dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true)
        val accentColor = prefs.getLong(KEY_ACCENT_COLOR, DocoraAccentPresets.first())
        val liquidGlass = prefs.getBoolean(KEY_LIQUID_GLASS, false)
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
