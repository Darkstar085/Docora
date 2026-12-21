package com.sipun.docora.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.R
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.DocTab
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassSurface

object DocoraIcons {
    val Home: ImageVector = Icons.Rounded.Home
    val Folder: ImageVector = Icons.Rounded.Folder
    val Recent: ImageVector = Icons.Rounded.Schedule
    val Settings: ImageVector = Icons.Outlined.Settings
    val Sort: ImageVector = Icons.Rounded.SwapVert
    val Filter: ImageVector = Icons.Rounded.FilterList
    val ListView: ImageVector = Icons.AutoMirrored.Rounded.FormatListBulleted
    val GridView: ImageVector = Icons.Rounded.GridView
    val ChevronDown: ImageVector = Icons.Rounded.KeyboardArrowDown
    val MoreVert: ImageVector = Icons.Rounded.MoreVert
    val ArrowBack: ImageVector = Icons.AutoMirrored.Rounded.ArrowBack
    val Refresh: ImageVector = Icons.Rounded.Refresh
}

@Composable
fun DocoraTopBar(
    title: String,
    subtitle: String,
    onSettingsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(start = 20.dp, end = 12.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineLarge,
                color = DocoraColors.TextPrimary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = DocoraColors.TextSecondary
            )
        }
        val settingsLabel = stringResource(R.string.settings_title)
        val glassEnabled = LocalLiquidGlassEnabled.current
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(48.dp)
                .let { mod ->
                    if (glassEnabled) {
                        mod.docoraGlassSurface(
                            shape = CircleShape,
                            interactive = true,
                            useBackdrop = false
                        )
                    } else {
                        mod
                    }
                }
                .semantics { contentDescription = settingsLabel }
        ) {
            Icon(
                imageVector = DocoraIcons.Settings,
                contentDescription = settingsLabel,
                tint = DocoraColors.TextPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun FloatingPillNavigation(
    selectedTab: DocTab,
    onSelectTab: (DocTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val glassEnabled = LocalLiquidGlassEnabled.current
    val pillShape = RoundedCornerShape(34.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .let { mod ->
                    if (glassEnabled) {
                        mod.docoraGlassSurface(
                            shape = pillShape,
                            interactive = true,
                            useBackdrop = true
                        )
                    } else {
                        mod
                            .shadow(
                                elevation = 14.dp,
                                shape = pillShape,
                                ambientColor = DocoraColors.Primary.copy(alpha = 0.14f),
                                spotColor = DocoraColors.Primary.copy(alpha = 0.18f)
                            )
                            .docoraGlassSurface(
                                shape = pillShape,
                                useBackdrop = false,
                                fallbackBackground = DocoraColors.Surface,
                                fallbackBorder = BorderStroke(1.dp, DocoraColors.Outline.copy(alpha = 0.7f))
                            )
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DocTab.entries.forEach { tab ->
                    val selected = tab == selectedTab
                    val icon = when (tab) {
                        DocTab.HOME -> DocoraIcons.Home
                        DocTab.FILES -> DocoraIcons.Folder
                        DocTab.RECENT -> DocoraIcons.Recent
                    }
                    val interaction = remember { MutableInteractionSource() }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(58.dp)
                            .clip(RoundedCornerShape(29.dp))
                            .background(
                                when {
                                    selected && glassEnabled -> DocoraColors.Primary.copy(alpha = 0.13f)
                                    selected -> DocoraColors.PrimaryContainer
                                    else -> Color.Transparent
                                }
                            )
                            .clickable(
                                interactionSource = interaction,
                                indication = null,
                                role = Role.Tab,
                                onClick = { onSelectTab(tab) }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            val tabLabel = stringResource(tab.labelRes)
                            Box(
                                modifier = Modifier.size(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = tabLabel,
                                    tint = if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(Modifier.height(3.dp))
                            Text(
                                text = tabLabel,
                                fontSize = 11.sp,
                                lineHeight = 13.sp,
                                maxLines = 1,
                                softWrap = false,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FileTypeBadge(
    category: DocCategory,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val bgColor = when (category) {
        DocCategory.PDF -> DocoraColors.PdfRed
        DocCategory.WORD -> DocoraColors.WordBlue
        DocCategory.SPREADSHEET -> DocoraColors.SheetGreen
        DocCategory.PRESENTATION -> DocoraColors.SlideOrange
        DocCategory.TEXT -> DocoraColors.TextSlate
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        when (category) {
            DocCategory.PDF -> {
                Canvas(modifier = Modifier.fillMaxWidth().height(size)) {
                    val w = this.size.width
                    val h = this.size.height
                    val fold = w * 0.26f
                    val foldPath = Path().apply {
                        moveTo(w - fold, 0f)
                        lineTo(w, fold)
                        lineTo(w - fold, fold)
                        close()
                    }
                    drawPath(foldPath, color = Color.White.copy(alpha = 0.28f))
                }
                Text(
                    text = stringResource(R.string.category_pdf),
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = (size.value * 0.28f).sp,
                    letterSpacing = (-0.3).sp
                )
            }
            DocCategory.WORD -> {
                Canvas(modifier = Modifier.size(size * 0.54f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val fold = w * 0.28f
                    val page = Path().apply {
                        moveTo(w * 0.14f, h * 0.06f)
                        lineTo(w * 0.86f - fold, h * 0.06f)
                        lineTo(w * 0.86f, h * 0.06f + fold)
                        lineTo(w * 0.86f, h * 0.94f)
                        lineTo(w * 0.14f, h * 0.94f)
                        close()
                    }
                    drawPath(
                        path = page,
                        color = Color.White,
                        style = Stroke(width = w * 0.095f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                    )
                    val barH = h * 0.085f
                    val radius = CornerRadius(barH / 2f, barH / 2f)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.28f, h * 0.36f),
                        size = Size(w * 0.44f, barH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.28f, h * 0.53f),
                        size = Size(w * 0.44f, barH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.28f, h * 0.70f),
                        size = Size(w * 0.28f, barH),
                        cornerRadius = radius
                    )
                }
            }
            DocCategory.SPREADSHEET -> {
                Canvas(modifier = Modifier.size(size * 0.54f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val strokeW = w * 0.09f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.08f, h * 0.12f),
                        size = Size(w * 0.84f, h * 0.76f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = strokeW)
                    )
                    drawRect(
                        color = Color.White.copy(alpha = 0.28f),
                        topLeft = Offset(w * 0.08f, h * 0.12f),
                        size = Size(w * 0.84f, h * 0.24f)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.08f, h * 0.37f),
                        end = Offset(w * 0.92f, h * 0.37f),
                        strokeWidth = strokeW * 0.85f
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.08f, h * 0.62f),
                        end = Offset(w * 0.92f, h * 0.62f),
                        strokeWidth = strokeW * 0.85f
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.42f, h * 0.12f),
                        end = Offset(w * 0.42f, h * 0.88f),
                        strokeWidth = strokeW * 0.85f
                    )
                }
            }
            DocCategory.PRESENTATION -> {
                Canvas(modifier = Modifier.size(size * 0.54f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val strokeW = w * 0.095f
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.08f, h * 0.14f),
                        size = Size(w * 0.84f, h * 0.56f),
                        cornerRadius = CornerRadius(w * 0.10f, w * 0.10f),
                        style = Stroke(width = strokeW)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.24f, h * 0.38f),
                        size = Size(w * 0.12f, h * 0.20f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.44f, h * 0.28f),
                        size = Size(w * 0.12f, h * 0.30f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.64f, h * 0.33f),
                        size = Size(w * 0.12f, h * 0.25f),
                        cornerRadius = CornerRadius(w * 0.03f, w * 0.03f)
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.50f, h * 0.70f),
                        end = Offset(w * 0.50f, h * 0.88f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(w * 0.32f, h * 0.88f),
                        end = Offset(w * 0.68f, h * 0.88f),
                        strokeWidth = strokeW,
                        cap = StrokeCap.Round
                    )
                }
            }
            DocCategory.TEXT -> {
                Canvas(modifier = Modifier.size(size * 0.54f)) {
                    val w = this.size.width
                    val h = this.size.height
                    val barH = h * 0.11f
                    val radius = CornerRadius(barH / 2f, barH / 2f)
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.10f, h * 0.16f),
                        size = Size(w * 0.80f, barH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.10f, h * 0.37f),
                        size = Size(w * 0.65f, barH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.10f, h * 0.58f),
                        size = Size(w * 0.80f, barH),
                        cornerRadius = radius
                    )
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(w * 0.10f, h * 0.79f),
                        size = Size(w * 0.48f, barH),
                        cornerRadius = radius
                    )
                }
            }
        }
    }
}

@Composable
fun OpenDocumentIllustration(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(210.dp, 150.dp)) {
            drawOval(
                color = DocoraColors.SurfaceSoft,
                topLeft = Offset(size.width * 0.05f, size.height * 0.18f),
                size = Size(size.width * 0.90f, size.height * 0.72f)
            )
            drawCircle(
                color = DocoraColors.PrimaryContainer.copy(alpha = 0.6f),
                radius = size.minDimension * 0.34f,
                center = Offset(size.width * 0.52f, size.height * 0.44f)
            )
        }

        Surface(
            modifier = Modifier
                .offset(x = (-48).dp, y = 4.dp)
                .rotate(-11f)
                .size(72.dp, 86.dp),
            shape = RoundedCornerShape(18.dp),
            color = DocoraColors.PdfRed,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                FileTypeBadge(category = DocCategory.PDF, size = 48.dp)
            }
        }

        Surface(
            modifier = Modifier
                .offset(x = 46.dp, y = 6.dp)
                .rotate(11f)
                .size(72.dp, 86.dp),
            shape = RoundedCornerShape(18.dp),
            color = DocoraColors.SheetGreen,
            shadowElevation = 8.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                FileTypeBadge(category = DocCategory.SPREADSHEET, size = 48.dp)
            }
        }

        Surface(
            modifier = Modifier
                .offset(y = (-8).dp)
                .size(78.dp, 92.dp),
            shape = RoundedCornerShape(20.dp),
            color = DocoraColors.WordBlue,
            shadowElevation = 12.dp
        ) {
            Box(contentAlignment = Alignment.Center) {
                FileTypeBadge(category = DocCategory.WORD, size = 52.dp)
            }
        }
    }
}

@Composable
fun SettingsPlaceholderDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = stringResource(R.string.settings_title),
                style = MaterialTheme.typography.titleLarge,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Text(
                text = stringResource(R.string.settings_placeholder_message),
                style = MaterialTheme.typography.bodyLarge,
                color = DocoraColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.action_back), color = DocoraColors.Primary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
