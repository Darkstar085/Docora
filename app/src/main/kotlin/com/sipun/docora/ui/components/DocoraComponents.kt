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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.DocTab
import com.sipun.docora.ui.theme.DocoraColors

object DocoraIcons {
    val Home: ImageVector by lazy {
        vectorIcon("Home") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 10.5f)
                lineTo(12f, 3f)
                lineTo(21f, 10.5f)
                moveTo(5f, 9.5f)
                verticalLineTo(20f)
                horizontalLineTo(19f)
                verticalLineTo(9.5f)
                moveTo(9.5f, 20f)
                verticalLineTo(14f)
                horizontalLineTo(14.5f)
                verticalLineTo(20f)
            }
        }
    }

    val Folder: ImageVector by lazy {
        vectorIcon("Folder") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 6.5f)
                curveTo(3f, 5.4f, 3.9f, 4.5f, 5f, 4.5f)
                horizontalLineTo(9.5f)
                lineTo(11.5f, 7f)
                horizontalLineTo(19f)
                curveTo(20.1f, 7f, 21f, 7.9f, 21f, 9f)
                verticalLineTo(17.5f)
                curveTo(21f, 18.6f, 20.1f, 19.5f, 19f, 19.5f)
                horizontalLineTo(5f)
                curveTo(3.9f, 19.5f, 3f, 18.6f, 3f, 17.5f)
                close()
            }
        }
    }

    val Recent: ImageVector by lazy {
        vectorIcon("Recent") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 21f)
                curveTo(16.97f, 21f, 21f, 16.97f, 21f, 12f)
                curveTo(21f, 7.03f, 16.97f, 3f, 12f, 3f)
                curveTo(7.03f, 3f, 3f, 7.03f, 3f, 12f)
                curveTo(3f, 16.97f, 7.03f, 21f, 12f, 21f)
                close()
                moveTo(12f, 7f)
                verticalLineTo(12f)
                lineTo(15.5f, 14f)
            }
        }
    }

    val Settings: ImageVector by lazy {
        vectorIcon("Settings") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(12f, 15f)
                curveTo(13.66f, 15f, 15f, 13.66f, 15f, 12f)
                curveTo(15f, 10.34f, 13.66f, 9f, 12f, 9f)
                curveTo(10.34f, 9f, 9f, 10.34f, 9f, 12f)
                curveTo(9f, 13.66f, 10.34f, 15f, 12f, 15f)
                close()
                moveTo(19.4f, 15f)
                lineTo(20.8f, 16f)
                lineTo(19f, 19f)
                lineTo(17.3f, 18.4f)
                lineTo(15.6f, 19.4f)
                lineTo(15.2f, 21.2f)
                horizontalLineTo(11.8f)
                lineTo(11.4f, 19.4f)
                lineTo(9.7f, 18.4f)
                lineTo(8f, 19f)
                lineTo(6.2f, 16f)
                lineTo(7.6f, 15f)
                verticalLineTo(13f)
                lineTo(6.2f, 12f)
                lineTo(8f, 9f)
                lineTo(9.7f, 9.6f)
                lineTo(11.4f, 8.6f)
                lineTo(11.8f, 6.8f)
                horizontalLineTo(15.2f)
                lineTo(15.6f, 8.6f)
                lineTo(17.3f, 9.6f)
                lineTo(19f, 9f)
                lineTo(20.8f, 12f)
                lineTo(19.4f, 13f)
                close()
            }
        }
    }

    val Sort: ImageVector by lazy {
        vectorIcon("Sort") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(7f, 4f)
                verticalLineTo(20f)
                moveTo(7f, 4f)
                lineTo(4f, 7f)
                moveTo(7f, 4f)
                lineTo(10f, 7f)
                moveTo(17f, 20f)
                verticalLineTo(4f)
                moveTo(17f, 20f)
                lineTo(14f, 17f)
                moveTo(17f, 20f)
                lineTo(20f, 17f)
            }
        }
    }

    val Filter: ImageVector by lazy {
        vectorIcon("Filter") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(3f, 5f)
                horizontalLineTo(21f)
                lineTo(14f, 13f)
                verticalLineTo(19f)
                lineTo(10f, 21f)
                verticalLineTo(13f)
                close()
            }
        }
    }

    val ListView: ImageVector by lazy {
        vectorIcon("List") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round
            ) {
                moveTo(4f, 7f)
                horizontalLineTo(5f)
                moveTo(9f, 7f)
                horizontalLineTo(20f)
                moveTo(4f, 12f)
                horizontalLineTo(5f)
                moveTo(9f, 12f)
                horizontalLineTo(20f)
                moveTo(4f, 17f)
                horizontalLineTo(5f)
                moveTo(9f, 17f)
                horizontalLineTo(20f)
            }
        }
    }

    val GridView: ImageVector by lazy {
        vectorIcon("Grid") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.8f,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(4f, 4f)
                horizontalLineTo(10f)
                verticalLineTo(10f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 4f)
                horizontalLineTo(20f)
                verticalLineTo(10f)
                horizontalLineTo(14f)
                close()
                moveTo(4f, 14f)
                horizontalLineTo(10f)
                verticalLineTo(20f)
                horizontalLineTo(4f)
                close()
                moveTo(14f, 14f)
                horizontalLineTo(20f)
                verticalLineTo(20f)
                horizontalLineTo(14f)
                close()
            }
        }
    }

    val ChevronDown: ImageVector by lazy {
        vectorIcon("ChevronDown") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(6f, 9f)
                lineTo(12f, 15f)
                lineTo(18f, 9f)
            }
        }
    }

    val MoreVert: ImageVector by lazy {
        vectorIcon("More") {
            path(fill = SolidColor(Color.Black)) {
                moveTo(12f, 6.5f)
                arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 6.5f)
                close()
                moveTo(12f, 12f)
                arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 12f)
                close()
                moveTo(12f, 17.5f)
                arcTo(1.5f, 1.5f, 0f, true, true, 11.99f, 17.5f)
                close()
            }
        }
    }

    val ArrowBack: ImageVector by lazy {
        vectorIcon("Back") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 2f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(19f, 12f)
                horizontalLineTo(5f)
                moveTo(11f, 6f)
                lineTo(5f, 12f)
                lineTo(11f, 18f)
            }
        }
    }

    val Refresh: ImageVector by lazy {
        vectorIcon("Refresh") {
            path(
                stroke = SolidColor(Color.Black),
                strokeLineWidth = 1.9f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round
            ) {
                moveTo(20f, 12f)
                arcTo(8f, 8f, 0f, true, true, 17.6f, 6.3f)
                moveTo(20f, 4f)
                verticalLineTo(9f)
                horizontalLineTo(15f)
            }
        }
    }

    private fun vectorIcon(name: String, block: ImageVector.Builder.() -> Unit): ImageVector =
        ImageVector.Builder(
            name = name,
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f
        ).apply(block).build()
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
        IconButton(
            onClick = onSettingsClick,
            modifier = Modifier
                .size(48.dp)
                .semantics { contentDescription = "Settings" }
        ) {
            Icon(
                imageVector = DocoraIcons.Settings,
                contentDescription = "Settings",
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 14.dp,
                    shape = RoundedCornerShape(34.dp),
                    ambientColor = DocoraColors.Primary.copy(alpha = 0.14f),
                    spotColor = DocoraColors.Primary.copy(alpha = 0.18f)
                ),
            shape = RoundedCornerShape(34.dp),
            color = DocoraColors.Surface,
            border = BorderStroke(1.dp, DocoraColors.Outline.copy(alpha = 0.7f))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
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
                            .height(56.dp)
                            .clip(RoundedCornerShape(28.dp))
                            .background(
                                if (selected) DocoraColors.PrimaryContainer
                                else Color.Transparent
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
                            Icon(
                                imageVector = icon,
                                contentDescription = tab.label,
                                tint = if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                text = tab.label,
                                fontSize = 11.sp,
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
    val letter = when (category) {
        DocCategory.PDF -> "PDF"
        DocCategory.WORD -> "W"
        DocCategory.SPREADSHEET -> "X"
        DocCategory.PRESENTATION -> "P"
        DocCategory.TEXT -> "T"
    }
    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(size * 0.27f))
            .background(bgColor),
        contentAlignment = Alignment.Center
    ) {
        if (category == DocCategory.PDF) {
            Canvas(modifier = Modifier.size(size * 0.56f)) {
                val w = this.size.width
                val h = this.size.height
                val p = Path().apply {
                    moveTo(w * 0.45f, h * 0.12f)
                    cubicTo(w * 0.58f, h * 0.42f, w * 0.25f, h * 0.78f, w * 0.15f, h * 0.72f)
                    cubicTo(w * 0.08f, h * 0.68f, w * 0.42f, h * 0.52f, w * 0.85f, h * 0.62f)
                    cubicTo(w * 0.92f, h * 0.64f, w * 0.72f, h * 0.82f, w * 0.52f, h * 0.52f)
                    close()
                }
                drawPath(
                    path = p,
                    color = Color.White,
                    style = Stroke(width = w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        } else {
            Text(
                text = letter,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.43f).sp
            )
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
                Text("X", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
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
                Text("W", color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Bold)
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
                text = "Settings",
                style = MaterialTheme.typography.titleLarge,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Text(
                text = "Settings will be available in a future update.",
                style = MaterialTheme.typography.bodyLarge,
                color = DocoraColors.TextSecondary
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Back", color = DocoraColors.Primary, fontWeight = FontWeight.SemiBold)
            }
        }
    )
}
