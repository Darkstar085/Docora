package com.sipun.docora.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object DocoraColors {
    val Background = Color(0xFFFBF8FF)
    val Surface = Color(0xFFFFFFFF)
    val SurfaceTinted = Color(0xFFF4EFFC)
    val SurfaceSoft = Color(0xFFEDE6FA)
    val Primary = Color(0xFF7050B8)
    val PrimaryPressed = Color(0xFF5B3E9B)
    val PrimaryContainer = Color(0xFFE9DFFA)
    val OnPrimary = Color(0xFFFFFFFF)
    val TextPrimary = Color(0xFF211D29)
    val TextSecondary = Color(0xFF6D6878)
    val Outline = Color(0xFFE3DCF0)
    val Error = Color(0xFFC62828)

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

private val DocoraColorScheme = lightColorScheme(
    primary = DocoraColors.Primary,
    onPrimary = DocoraColors.OnPrimary,
    primaryContainer = DocoraColors.PrimaryContainer,
    onPrimaryContainer = DocoraColors.PrimaryPressed,
    secondary = DocoraColors.PrimaryPressed,
    onSecondary = Color.White,
    secondaryContainer = DocoraColors.SurfaceSoft,
    onSecondaryContainer = DocoraColors.TextPrimary,
    background = DocoraColors.Background,
    onBackground = DocoraColors.TextPrimary,
    surface = DocoraColors.Surface,
    onSurface = DocoraColors.TextPrimary,
    surfaceVariant = DocoraColors.SurfaceTinted,
    onSurfaceVariant = DocoraColors.TextSecondary,
    outline = DocoraColors.Outline,
    outlineVariant = DocoraColors.Outline,
    error = DocoraColors.Error
)

private val DocoraTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        color = DocoraColors.TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        color = DocoraColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.Bold,
        color = DocoraColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = DocoraColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.Normal,
        color = DocoraColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = DocoraColors.TextSecondary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = DocoraColors.TextSecondary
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
fun DocoraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DocoraColorScheme,
        typography = DocoraTypography,
        shapes = DocoraShapes,
        content = content
    )
}
