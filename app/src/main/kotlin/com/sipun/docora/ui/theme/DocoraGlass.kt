package com.sipun.docora.ui.theme

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.itshedimisawi.vitro.Glass
import io.github.itshedimisawi.vitro.GlassAppearance
import io.github.itshedimisawi.vitro.GlassBackdrop
import io.github.itshedimisawi.vitro.LocalGlassDarkTheme
import io.github.itshedimisawi.vitro.glassBackdrop
import io.github.itshedimisawi.vitro.glassEffect
import kotlinx.coroutines.launch

val LocalLiquidGlassEnabled = staticCompositionLocalOf { false }
val LocalGlassBackdrop = compositionLocalOf<GlassBackdrop?> { null }
val LocalInsideGlassBackdrop = staticCompositionLocalOf { false }

@Composable
fun rememberDocoraGlass(
    tint: Color = Color.Unspecified,
    interactive: Boolean = false,
    clear: Boolean = false,
    dimmed: Float = 0f,
    forceDark: Boolean = false,
    blurRadius: Dp? = null
): Glass {
    val enabled = LocalLiquidGlassEnabled.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return remember(enabled, isDark, tint, interactive, clear, dimmed, forceDark, blurRadius) {
        if (!enabled) {
            Glass.Identity
        } else {
            val base = if (clear) Glass.Clear else Glass.Regular
            var glass = base.copy(
                blurRadius = blurRadius ?: if (clear) 8.dp else 12.dp,
                refractionHeight = if (clear) 12.dp else 14.dp,
                refractionAmount = if (clear) 22.dp else 28.dp,
                dispersion = 0.03f,
                saturation = if (clear) 1.18f else 1.24f,
                brightness = when {
                    forceDark || isDark -> if (clear) 0.02f else -0.02f
                    clear -> 0.04f
                    tint.isSpecified -> 0.06f
                    else -> 0.14f
                },
                highlightIntensity = if (forceDark || isDark) 1.20f else 1.15f
            )
            if (forceDark) {
                glass = glass.copy(appearance = GlassAppearance.Dark)
            }
            if (tint.isSpecified) {
                glass = glass.tint(tint)
            } else if (!isDark && !forceDark && !clear) {
                glass = glass.tint(Color.White.copy(alpha = 0.30f))
            } else if ((isDark || forceDark) && !clear) {
                glass = glass.tint(Color.White.copy(alpha = 0.06f))
            }
            if (dimmed > 0f) {
                glass = glass.dimmed(dimmed)
            }
            if (interactive) {
                glass = glass.interactive()
            }
            if (!isDark && !forceDark) {
                glass = glass.copy(
                    shadowRadius = if (tint.isSpecified) 10.dp else 8.dp,
                    shadowOffset = if (tint.isSpecified) 3.dp else 2.dp,
                    shadowOpacity = if (tint.isSpecified) 0.09f else 0.055f
                )
            }
            glass
        }
    }
}

fun Modifier.docoraGlassBackdrop(
    backdrop: GlassBackdrop?,
    enabled: Boolean
): Modifier = if (enabled && backdrop != null) this.glassBackdrop(backdrop) else this

@Composable
fun Modifier.docoraGlassSurface(
    shape: CornerBasedShape = RoundedCornerShape(34.dp),
    tint: Color = Color.Unspecified,
    interactive: Boolean = false,
    clear: Boolean = false,
    dimmed: Float = 0f,
    forceDark: Boolean = false,
    blurRadius: Dp? = null,
    useBackdrop: Boolean = true,
    fallbackBackground: Color = DocoraColors.Surface,
    fallbackBorder: BorderStroke? = null
): Modifier {
    val enabled = LocalLiquidGlassEnabled.current
    val backdrop = LocalGlassBackdrop.current
    val insideBackdrop = LocalInsideGlassBackdrop.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    if (!enabled) {
        return this
            .clip(shape)
            .background(fallbackBackground, shape)
            .let { mod -> if (fallbackBorder != null) mod.border(fallbackBorder, shape) else mod }
    }
    if (useBackdrop && backdrop != null && !insideBackdrop) {
        return this.glassEffect(
            backdrop = backdrop,
            glass = rememberDocoraGlass(
                tint = tint,
                interactive = interactive,
                clear = clear,
                dimmed = dimmed,
                forceDark = forceDark,
                blurRadius = blurRadius
            ),
            shape = shape
        )
    }
    val fill = when {
        tint.isSpecified -> tint
        forceDark || isDark -> Color.White.copy(alpha = 0.06f)
        else -> Color.White.copy(alpha = 0.56f)
    }
    val rim = Brush.verticalGradient(
        colors = if (forceDark || isDark) {
            listOf(
                Color.White.copy(alpha = 0.22f),
                Color.White.copy(alpha = 0.06f),
                Color.White.copy(alpha = 0.12f)
            )
        } else {
            listOf(
                Color.White.copy(alpha = 0.85f),
                DocoraColors.Outline.copy(alpha = 0.35f),
                Color.White.copy(alpha = 0.55f)
            )
        }
    )
    return this
        .clip(shape)
        .background(fill, shape)
        .border(0.85.dp, rim, shape)
}

@Composable
fun docoraGlassCardColor(defaultColor: Color = DocoraColors.Surface): Color {
    val enabled = LocalLiquidGlassEnabled.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    return if (!enabled) defaultColor
    else if (isDark) Color.White.copy(alpha = 0.055f)
    else Color.White.copy(alpha = 0.58f)
}

@Composable
fun docoraGlassBorder(defaultBorder: BorderStroke = BorderStroke(1.dp, DocoraColors.Outline)): BorderStroke {
    val enabled = LocalLiquidGlassEnabled.current
    val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
    if (!enabled) return defaultBorder
    return BorderStroke(
        width = 0.85.dp,
        brush = Brush.verticalGradient(
            colors = if (isDark) {
                listOf(
                    Color.White.copy(alpha = 0.20f),
                    Color.White.copy(alpha = 0.06f),
                    Color.White.copy(alpha = 0.11f)
                )
            } else {
                listOf(
                    Color.White.copy(alpha = 0.85f),
                    DocoraColors.Outline.copy(alpha = 0.35f),
                    Color.White.copy(alpha = 0.50f)
                )
            }
        )
    )
}

@Composable
fun docoraGlassSelectedColor(
    defaultColor: Color = DocoraColors.PrimaryContainer,
    glassAlpha: Float = 0.14f
): Color = if (LocalLiquidGlassEnabled.current) DocoraColors.Primary.copy(alpha = glassAlpha) else defaultColor

@Composable
fun docoraViewerGlassColor(defaultColor: Color): Color =
    if (LocalLiquidGlassEnabled.current) Color(0x4D12171E) else defaultColor

@Composable
fun docoraViewerGlassBorder(defaultColor: Color): BorderStroke =
    if (!LocalLiquidGlassEnabled.current) BorderStroke(1.dp, defaultColor)
    else BorderStroke(
        width = 0.85.dp,
        brush = Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.36f),
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.20f)
            )
        )
    )

@Composable
fun docoraOverlayGlassColor(defaultColor: Color = DocoraColors.Surface): Color =
    if (LocalLiquidGlassEnabled.current) Color(0xEB12161E) else defaultColor

@Composable
fun docoraMenuShape(): CornerBasedShape =
    if (LocalLiquidGlassEnabled.current) RoundedCornerShape(22.dp) else RoundedCornerShape(12.dp)

@Composable
fun docoraMenuBorder(): BorderStroke? =
    if (LocalLiquidGlassEnabled.current) BorderStroke(0.85.dp, Color.White.copy(alpha = 0.22f)) else null

@Composable
fun docoraSheetRowColor(defaultColor: Color = DocoraColors.SurfaceTinted): Color =
    if (LocalLiquidGlassEnabled.current) Color.White.copy(alpha = 0.12f) else defaultColor

@Composable
fun docoraSheetRowBorder(defaultBorder: BorderStroke? = null): BorderStroke? =
    if (LocalLiquidGlassEnabled.current) BorderStroke(0.85.dp, Color.White.copy(alpha = 0.20f))
    else defaultBorder

@Composable
fun docoraSheetTextColor(defaultColor: Color = DocoraColors.TextPrimary): Color =
    if (LocalLiquidGlassEnabled.current) Color.White else defaultColor

@Composable
fun docoraSheetSecondaryTextColor(defaultColor: Color = DocoraColors.TextSecondary): Color =
    if (LocalLiquidGlassEnabled.current) Color.White.copy(alpha = 0.78f) else defaultColor

@Composable
fun docoraSheetHeaderColor(defaultColor: Color = DocoraColors.Primary): Color =
    if (LocalLiquidGlassEnabled.current) Color.White else defaultColor

val DocoraViewerPillTint: Color = Color(0x5212171E)

@Composable
fun docoraGlassSwitchColors(): SwitchColors {
    val glassOn = LocalLiquidGlassEnabled.current
    return if (glassOn) {
        SwitchDefaults.colors(
            checkedThumbColor = Color.White,
            checkedTrackColor = DocoraColors.Primary,
            checkedBorderColor = Color.Transparent,
            uncheckedThumbColor = Color.White.copy(alpha = 0.90f),
            uncheckedTrackColor = Color.White.copy(alpha = 0.16f),
            uncheckedBorderColor = Color.White.copy(alpha = 0.30f)
        )
    } else {
        SwitchDefaults.colors(checkedTrackColor = DocoraColors.Primary)
    }
}

@Composable
fun isDocoraGlassActive(): Boolean =
    LocalLiquidGlassEnabled.current && LocalGlassBackdrop.current != null

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DocoraGlassBottomSheetOverlay(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = DocoraColors.Surface,
    content: @Composable ColumnScope.() -> Unit
) {
    val useGlass = isDocoraGlassActive()
    if (useGlass) {
        val isDark = LocalGlassDarkTheme.current ?: isSystemInDarkTheme()
        val progress = remember { Animatable(0f) }
        val dragOffset = remember { Animatable(0f) }
        val scope = rememberCoroutineScope()
        val density = LocalDensity.current
        val dismissThresholdPx = with(density) { 96.dp.toPx() }
        val noOpInteraction = remember { MutableInteractionSource() }
        val glassTint = if (isDark) {
            Color(0x8A12161E)
        } else {
            Color.White.copy(alpha = 0.56f)
        }
        val glassBorder = BorderStroke(
            0.85.dp,
            if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.85f)
        )
        val sheetShape = RoundedCornerShape(30.dp)

        LaunchedEffect(Unit) {
            progress.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = 0.9f, stiffness = 380f)
            )
        }

        BackHandler(onBack = onDismissRequest)

        Box(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Color.Black.copy(alpha = (if (isDark) 0.44f else 0.22f) * progress.value)
                    )
                    .clickable(
                        interactionSource = noOpInteraction,
                        indication = null,
                        onClick = onDismissRequest
                    )
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .widthIn(max = 640.dp)
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .heightIn(max = 460.dp)
                    .then(modifier)
                    .graphicsLayer {
                        alpha = progress.value
                        translationY = ((1f - progress.value) * 160f) + dragOffset.value
                    }
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .docoraGlassSurface(
                            shape = sheetShape,
                            tint = glassTint,
                            blurRadius = 18.dp,
                            fallbackBackground = containerColor
                        )
                        .border(glassBorder, sheetShape)
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .draggable(
                                orientation = Orientation.Vertical,
                                state = rememberDraggableState { delta ->
                                    scope.launch {
                                        dragOffset.snapTo((dragOffset.value + delta).coerceAtLeast(0f))
                                    }
                                },
                                onDragStopped = { velocity ->
                                    if (dragOffset.value > dismissThresholdPx || velocity > 1200f) {
                                        onDismissRequest()
                                    } else {
                                        scope.launch {
                                            dragOffset.animateTo(
                                                targetValue = 0f,
                                                animationSpec = spring(
                                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                                    stiffness = 420f
                                                )
                                            )
                                        }
                                    }
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(DocoraColors.TextSecondary.copy(alpha = 0.36f))
                        )
                    }
                    CompositionLocalProvider(
                        LocalContentColor provides DocoraColors.TextPrimary,
                        LocalInsideGlassBackdrop provides true
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            content = content
                        )
                    }
                }
            }
        }
    } else {
        val sheetState = rememberBottomSheetState(
            initialValue = SheetValue.Hidden,
            enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
        )
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = sheetState,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            containerColor = containerColor,
            dragHandle = {
                BottomSheetDefaults.DragHandle(
                    color = DocoraColors.Outline,
                    modifier = Modifier.padding(top = 10.dp, bottom = 4.dp)
                )
            },
            content = content
        )
    }
}
