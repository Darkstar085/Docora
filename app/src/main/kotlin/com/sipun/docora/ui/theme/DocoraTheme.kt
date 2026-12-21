package com.sipun.docora.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.data.AppTheme
import com.sipun.docora.data.ThemeState
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme

object DocoraColors {
    var Background by mutableStateOf(Color(0xFFFBF8FF))
    var Surface by mutableStateOf(Color(0xFFFFFFFF))
    var SurfaceTinted by mutableStateOf(Color(0xFFF4EFFC))
    var SurfaceSoft by mutableStateOf(Color(0xFFEDE6FA))
    var Primary by mutableStateOf(Color(0xFF7050B8))
    var PrimaryPressed by mutableStateOf(Color(0xFF5B3E9B))
    var PrimaryContainer by mutableStateOf(Color(0xFFE9DFFA))
    var OnPrimary by mutableStateOf(Color(0xFFFFFFFF))
    var TextPrimary by mutableStateOf(Color(0xFF211D29))
    var TextSecondary by mutableStateOf(Color(0xFF6D6878))
    var Outline by mutableStateOf(Color(0xFFE3DCF0))
    var Error by mutableStateOf(Color(0xFFC62828))

    val PdfRed = Color(0xFFE5484D)
    val PdfRedBg = Color(0xFFFDECEC)
    val WordBlue = Color(0xFF2E7CF6)
    val WordBlueBg = Color(0xFFEAF2FE)
    val SheetGreen = Color(0xFF2E9E5B)
    val SheetGreenBg = Color(0xFFE8F7EE)
    val SlideOrange = Color(0xFFE67E22)
    val SlideOrangeBg = Color(0xFFFEF2E6)
    val TextSlate = Color(0xFF5F5B6B)
    val TextSlateBg = Color(0xFFF1EFF6)
}

private fun buildTypography(textPrimary: Color, textSecondary: Color) = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        color = textPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        color = textPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        color = textPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = textPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = textPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = textSecondary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = textSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium
    )
)

private val DocoraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun DocoraTheme(
    themeState: ThemeState = ThemeState(),
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (themeState.theme) {
        AppTheme.DARK -> true
        AppTheme.LIGHT -> false
        AppTheme.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (themeState.dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val base = if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        if (darkTheme && themeState.pureBlack) {
            base.copy(
                background = Color.Black,
                surface = Color(0xFF0B0B0E),
                surfaceVariant = Color(0xFF15151A)
            )
        } else {
            base
        }
    } else {
        val seed = Color(themeState.accentColor)
        if (darkTheme) {
            val primary = lerp(seed, Color.White, 0.25f)
            val container = lerp(seed, Color.Black, 0.62f)
            val onPrimary = if (primary.luminance() > 0.55f) Color(0xFF141218) else Color.White
            val bg = if (themeState.pureBlack) Color.Black else Color(0xFF121116)
            val surf = if (themeState.pureBlack) Color(0xFF0C0C0F) else Color(0xFF1A1820)
            val surfVar = if (themeState.pureBlack) Color(0xFF16161B) else Color(0xFF24212C)
            darkColorScheme(
                primary = primary,
                onPrimary = onPrimary,
                primaryContainer = container,
                onPrimaryContainer = lerp(seed, Color.White, 0.72f),
                secondary = lerp(seed, Color.White, 0.35f),
                onSecondary = onPrimary,
                secondaryContainer = surfVar,
                onSecondaryContainer = Color(0xFFECEAF2),
                background = bg,
                onBackground = Color(0xFFF2EFF7),
                surface = surf,
                onSurface = Color(0xFFF2EFF7),
                surfaceVariant = surfVar,
                onSurfaceVariant = Color(0xFFA9A3B5),
                outline = if (themeState.pureBlack) Color(0xFF27272F) else Color(0xFF34303E),
                outlineVariant = if (themeState.pureBlack) Color(0xFF27272F) else Color(0xFF34303E),
                error = Color(0xFFEF5350)
            )
        } else {
            val onPrimary = if (seed.luminance() > 0.6f) Color(0xFF1A1721) else Color.White
            val container = lerp(seed, Color.White, 0.82f)
            val pressed = lerp(seed, Color.Black, 0.18f)
            lightColorScheme(
                primary = seed,
                onPrimary = onPrimary,
                primaryContainer = container,
                onPrimaryContainer = pressed,
                secondary = pressed,
                onSecondary = Color.White,
                secondaryContainer = lerp(seed, Color.White, 0.88f),
                onSecondaryContainer = Color(0xFF211D29),
                background = lerp(seed, Color.White, 0.96f),
                onBackground = Color(0xFF211D29),
                surface = Color.White,
                onSurface = Color(0xFF211D29),
                surfaceVariant = lerp(seed, Color.White, 0.91f),
                onSurfaceVariant = Color(0xFF6D6878),
                outline = lerp(seed, Color.White, 0.78f),
                outlineVariant = lerp(seed, Color.White, 0.78f),
                error = Color(0xFFC62828)
            )
        }
    }

    DocoraColors.Background = colorScheme.background
    DocoraColors.Surface = colorScheme.surface
    DocoraColors.SurfaceTinted = colorScheme.surfaceVariant
    DocoraColors.SurfaceSoft = colorScheme.secondaryContainer
    DocoraColors.Primary = colorScheme.primary
    DocoraColors.PrimaryPressed = colorScheme.onPrimaryContainer
    DocoraColors.PrimaryContainer = colorScheme.primaryContainer
    DocoraColors.OnPrimary = colorScheme.onPrimary
    DocoraColors.TextPrimary = colorScheme.onSurface
    DocoraColors.TextSecondary = colorScheme.onSurfaceVariant
    DocoraColors.Outline = colorScheme.outline
    DocoraColors.Error = colorScheme.error

    CompositionLocalProvider(
        LocalLiquidGlassEnabled provides themeState.liquidGlass,
        LocalGlassDarkTheme provides darkTheme
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildTypography(colorScheme.onSurface, colorScheme.onSurfaceVariant),
            shapes = DocoraShapes,
            content = content
        )
    }
}
