package com.sipun.docora.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.SpeakerNotes
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.data.PptxBlock
import com.sipun.docora.data.PptxSlideDetail
import com.sipun.docora.data.PptxTextRun
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraGlassBottomSheetOverlay
import com.sipun.docora.ui.theme.DocoraViewerPillTint
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassSurface
import com.sipun.docora.ui.theme.docoraSheetHeaderColor
import com.sipun.docora.ui.theme.docoraSheetRowBorder
import com.sipun.docora.ui.theme.docoraSheetRowColor
import com.sipun.docora.ui.theme.docoraSheetTextColor
import kotlinx.coroutines.launch

private val PptxViewerSurface = Color(0xFF1E2229)
private val PptxViewerBorder = Color(0xFF303640)
private val PptxViewerMutedText = Color(0xFFB5BCC9)
private val PptxFullscreenBg = Color(0xFF0E1015)

@Composable
fun PresentationRichSlideReader(
    slides: List<PptxSlideDetail>,
    listState: LazyListState,
    searchQuery: String = "",
    activeMatchSlideIndex: Int = -1,
    showSpeakerNotes: Boolean = false,
    onToggleChrome: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val expandedNotes = remember { mutableStateMapOf<Int, Boolean>() }

    LaunchedEffect(activeMatchSlideIndex) {
        if (activeMatchSlideIndex in slides.indices) {
            listState.animateScrollToItem(activeMatchSlideIndex)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .clickable(onClick = onToggleChrome),
        contentPadding = PaddingValues(top = 82.dp, bottom = 96.dp, start = 14.dp, end = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        itemsIndexed(slides) { index, slide ->
            val isActiveMatch = index == activeMatchSlideIndex
            val hasSearchMatch = searchQuery.isNotBlank() &&
                slide.searchText.contains(searchQuery, ignoreCase = true)
            val notesExpanded = expandedNotes[index] ?: showSpeakerNotes

            SlideDetailCard(
                slide = slide,
                slideNumber = index + 1,
                searchQuery = searchQuery,
                isHighlighted = isActiveMatch || hasSearchMatch,
                isActiveMatch = isActiveMatch,
                notesExpanded = notesExpanded,
                onToggleNotes = {
                    expandedNotes[index] = !notesExpanded
                }
            )
        }
    }
}

@Composable
private fun SlideDetailCard(
    slide: PptxSlideDetail,
    slideNumber: Int,
    searchQuery: String,
    isHighlighted: Boolean,
    isActiveMatch: Boolean,
    notesExpanded: Boolean,
    onToggleNotes: () -> Unit
) {
    val bgColor = parseComposeHexColor(slide.backgroundColorHex) ?: DocoraColors.Surface
    val darkBg = bgColor.luminance() < 0.42f
    val primaryText = if (darkBg) Color.White else DocoraColors.TextPrimary
    val secondaryText = if (darkBg) Color(0xFFD2D8E4) else DocoraColors.TextSecondary
    val outlineColor = when {
        isActiveMatch -> DocoraColors.Primary
        isHighlighted -> DocoraColors.Primary.copy(alpha = 0.6f)
        darkBg -> Color.White.copy(alpha = 0.14f)
        else -> DocoraColors.Outline
    }
    val borderWidth = if (isActiveMatch) 2.dp else 1.dp
    val aspectRatio = (slide.slideWidthPt / slide.slideHeightPt).coerceIn(1.1f, 2.2f)

    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val minCardHeight = (maxWidth / aspectRatio).coerceAtLeast(210.dp)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = bgColor,
            border = BorderStroke(borderWidth, outlineColor),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = minCardHeight)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = if (darkBg) Color.White.copy(alpha = 0.14f) else DocoraColors.PrimaryContainer
                        ) {
                            Text(
                                text = "Slide $slideNumber",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (darkBg) Color.White else DocoraColors.PrimaryPressed,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        if (slide.layoutName.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (darkBg) Color.White.copy(alpha = 0.10f) else DocoraColors.SlideOrangeBg
                            ) {
                                Text(
                                    text = slide.layoutName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (darkBg) Color(0xFFFFD6A8) else DocoraColors.SlideOrange,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }

                    if (slide.speakerNotes.isNotBlank()) {
                        Surface(
                            onClick = onToggleNotes,
                            shape = RoundedCornerShape(999.dp),
                            color = if (notesExpanded) {
                                DocoraColors.Primary
                            } else if (darkBg) {
                                Color.White.copy(alpha = 0.12f)
                            } else {
                                DocoraColors.SurfaceTinted
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.SpeakerNotes,
                                    contentDescription = "Toggle speaker notes",
                                    tint = if (notesExpanded || darkBg) Color.White else DocoraColors.Primary,
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = "Notes",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (notesExpanded || darkBg) Color.White else DocoraColors.Primary
                                )
                            }
                        }
                    }
                }

                SlideBodyContent(
                    slide = slide,
                    slideNumber = slideNumber,
                    searchQuery = searchQuery,
                    primaryText = primaryText,
                    secondaryText = secondaryText,
                    darkBg = darkBg
                )

                AnimatedVisibility(visible = notesExpanded && slide.speakerNotes.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (darkBg) Color.Black.copy(alpha = 0.28f) else DocoraColors.SurfaceTinted,
                        border = BorderStroke(
                            1.dp,
                            if (darkBg) Color.White.copy(alpha = 0.12f) else DocoraColors.Outline
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Speaker Notes",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = if (darkBg) Color(0xFFD6C8FF) else DocoraColors.Primary
                            )
                            Text(
                                text = highlightSearchMatches(
                                    text = slide.speakerNotes,
                                    query = searchQuery,
                                    highlightBg = DocoraColors.PrimaryContainer,
                                    highlightFg = DocoraColors.PrimaryPressed
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = secondaryText
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideBodyContent(
    slide: PptxSlideDetail,
    slideNumber: Int,
    searchQuery: String,
    primaryText: Color,
    secondaryText: Color,
    darkBg: Boolean
) {
    val highlightBg = if (darkBg) DocoraColors.Primary else DocoraColors.PrimaryContainer
    val highlightFg = if (darkBg) Color.White else DocoraColors.PrimaryPressed

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (slide.title.isNotBlank()) {
            Text(
                text = highlightSearchMatches(slide.title, searchQuery, highlightBg, highlightFg),
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.Bold,
                color = primaryText
            )
        } else if (slide.blocks.isEmpty()) {
            Text(
                text = "Slide $slideNumber",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = primaryText
            )
        }

        if (slide.subtitle.isNotBlank()) {
            Text(
                text = highlightSearchMatches(slide.subtitle, searchQuery, highlightBg, highlightFg),
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = secondaryText
            )
        }

        slide.blocks.forEach { block ->
            when (block) {
                is PptxBlock.Paragraph -> {
                    val indentDp = (block.level * 14).dp
                    val prefix = when {
                        block.isNumbered -> "${block.numberIndex ?: 1}."
                        block.isBullet -> block.bulletChar ?: "•"
                        else -> null
                    }
                    val align = when (block.alignment) {
                        "center" -> TextAlign.Center
                        "right" -> TextAlign.End
                        "justify" -> TextAlign.Justify
                        else -> TextAlign.Start
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = indentDp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        if (prefix != null) {
                            Text(
                                text = prefix,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (darkBg) Color(0xFFD6C8FF) else DocoraColors.Primary
                            )
                        }
                        Text(
                            text = buildStyledParagraphText(
                                runs = block.runs,
                                query = searchQuery,
                                defaultColor = primaryText,
                                highlightBg = highlightBg,
                                highlightFg = highlightFg
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            textAlign = align,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                is PptxBlock.Table -> {
                    SlideTableBlock(
                        rows = block.rows,
                        searchQuery = searchQuery,
                        primaryText = primaryText,
                        darkBg = darkBg,
                        highlightBg = highlightBg,
                        highlightFg = highlightFg
                    )
                }

                is PptxBlock.Shape -> {
                    val shapeFill = parseComposeHexColor(block.fillColorHex)
                        ?: if (darkBg) Color.White.copy(alpha = 0.08f) else DocoraColors.SurfaceTinted
                    val shapeDark = shapeFill.luminance() < 0.42f
                    val shapeTextColor = if (shapeDark) Color.White else DocoraColors.TextPrimary
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = shapeFill,
                        border = BorderStroke(
                            1.dp,
                            if (darkBg) Color.White.copy(alpha = 0.18f) else DocoraColors.Primary.copy(alpha = 0.35f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (block.text.isNotBlank()) {
                                Text(
                                    text = highlightSearchMatches(block.text, searchQuery, highlightBg, highlightFg),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = shapeTextColor
                                )
                            } else {
                                Text(
                                    text = block.presetName,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (shapeDark) Color(0xFFD2D8E4) else DocoraColors.TextSecondary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SlideTableBlock(
    rows: List<List<String>>,
    searchQuery: String,
    primaryText: Color,
    darkBg: Boolean,
    highlightBg: Color,
    highlightFg: Color
) {
    val borderColor = if (darkBg) Color.White.copy(alpha = 0.18f) else DocoraColors.Outline
    val headerBg = if (darkBg) Color.White.copy(alpha = 0.10f) else DocoraColors.SurfaceSoft
    val colCount = rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .border(1.dp, borderColor, RoundedCornerShape(10.dp))
    ) {
        rows.forEachIndexed { rowIndex, row ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (rowIndex == 0) headerBg else Color.Transparent)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (colIndex in 0 until colCount) {
                    val cellText = row.getOrNull(colIndex).orEmpty()
                    Text(
                        text = highlightSearchMatches(cellText, searchQuery, highlightBg, highlightFg),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (rowIndex == 0) FontWeight.SemiBold else FontWeight.Normal,
                        color = primaryText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
            if (rowIndex < rows.lastIndex) {
                HorizontalDivider(color = borderColor, thickness = 1.dp)
            }
        }
    }
}

@Composable
fun PresentationFullscreenOverlay(
    slides: List<PptxSlideDetail>,
    initialSlideIndex: Int = 0,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (slides.isEmpty()) return
    val pagerState = rememberPagerState(
        initialPage = initialSlideIndex.coerceIn(0, slides.lastIndex),
        pageCount = { slides.size }
    )
    val coroutineScope = rememberCoroutineScope()
    var showNotesPeek by remember { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(PptxFullscreenBg)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { page ->
            val slide = slides[page]
            val bgColor = parseComposeHexColor(slide.backgroundColorHex) ?: DocoraColors.Surface
            val darkBg = bgColor.luminance() < 0.42f
            val primaryText = if (darkBg) Color.White else DocoraColors.TextPrimary
            val secondaryText = if (darkBg) Color(0xFFD2D8E4) else DocoraColors.TextSecondary
            val aspectRatio = (slide.slideWidthPt / slide.slideHeightPt).coerceIn(1.1f, 2.2f)

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 68.dp),
                contentAlignment = Alignment.Center
            ) {
                val matchHeight = maxHeight > 0.dp && (maxWidth / maxHeight) > aspectRatio
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = bgColor,
                    border = BorderStroke(1.dp, PptxViewerBorder),
                    modifier = (if (matchHeight) Modifier.fillMaxHeight() else Modifier.fillMaxWidth())
                        .aspectRatio(aspectRatio, matchHeightConstraintsFirst = matchHeight)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SlideBodyContent(
                            slide = slide,
                            slideNumber = page + 1,
                            searchQuery = "",
                            primaryText = primaryText,
                            secondaryText = secondaryText,
                            darkBg = darkBg
                        )
                    }
                }
            }
        }

        Row(modifier = Modifier.fillMaxSize()) {
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .clickable(enabled = pagerState.currentPage > 0) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage - 1)
                        }
                    }
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .width(56.dp)
                    .fillMaxHeight()
                    .clickable(enabled = pagerState.currentPage < slides.lastIndex) {
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(pagerState.currentPage + 1)
                        }
                    }
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = PptxViewerSurface,
                border = BorderStroke(1.dp, PptxViewerBorder)
            ) {
                Text(
                    text = "${pagerState.currentPage + 1} / ${slides.size}",
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                )
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val currentNotes = slides[pagerState.currentPage].speakerNotes
                if (currentNotes.isNotBlank()) {
                    Surface(
                        onClick = { showNotesPeek = !showNotesPeek },
                        shape = RoundedCornerShape(999.dp),
                        color = if (showNotesPeek) DocoraColors.Primary else PptxViewerSurface,
                        border = BorderStroke(1.dp, PptxViewerBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.SpeakerNotes,
                                contentDescription = "Speaker notes",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Notes",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }

                Surface(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(999.dp),
                    color = PptxViewerSurface,
                    border = BorderStroke(1.dp, PptxViewerBorder),
                    modifier = Modifier.semantics { contentDescription = "Exit presentation" }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Exit",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val currentNotes = slides[pagerState.currentPage].speakerNotes
            AnimatedVisibility(visible = showNotesPeek && currentNotes.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PptxViewerSurface.copy(alpha = 0.96f),
                    border = BorderStroke(1.dp, PptxViewerBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = currentNotes,
                        color = PptxViewerMutedText,
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(999.dp),
                color = PptxViewerSurface,
                border = BorderStroke(1.dp, PptxViewerBorder)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage > 0) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage > 0
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Previous slide",
                            tint = if (pagerState.currentPage > 0) Color.White else Color(0xFF6F7582)
                        )
                    }
                    Text(
                        text = "${pagerState.currentPage + 1} / ${slides.size}",
                        color = Color.White,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    IconButton(
                        onClick = {
                            if (pagerState.currentPage < slides.lastIndex) {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        enabled = pagerState.currentPage < slides.lastIndex
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Next slide",
                            tint = if (pagerState.currentPage < slides.lastIndex) Color.White else Color(0xFF6F7582)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PresentationBottomDock(
    busy: Boolean,
    notesVisible: Boolean,
    isSpeaking: Boolean,
    onPresent: () -> Unit,
    onSlides: () -> Unit,
    onToggleNotes: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onMore: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(30.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = PptxViewerSurface,
                fallbackBorder = BorderStroke(1.dp, PptxViewerBorder)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            PptxDockToolButton(
                icon = Icons.Rounded.PlayArrow,
                label = "Present",
                enabled = !busy,
                active = false,
                onClick = onPresent
            )
            PptxDockToolButton(
                icon = Icons.Rounded.GridView,
                label = "Slides",
                enabled = !busy,
                active = false,
                onClick = onSlides
            )
            PptxDockToolButton(
                icon = Icons.AutoMirrored.Rounded.SpeakerNotes,
                label = "Notes",
                enabled = !busy,
                active = notesVisible,
                onClick = onToggleNotes
            )
            PptxDockToolButton(
                icon = if (isSpeaking) Icons.Rounded.Stop else Icons.AutoMirrored.Rounded.VolumeUp,
                label = if (isSpeaking) "Stop" else "Read Aloud",
                enabled = !busy,
                active = isSpeaking,
                onClick = onToggleReadAloud
            )
            PptxDockToolButton(
                icon = Icons.Rounded.MoreHoriz,
                label = "More",
                enabled = !busy,
                active = false,
                onClick = onMore
            )
        }
    }
}

@Composable
private fun PptxDockToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    active: Boolean,
    onClick: () -> Unit
) {
    val tint = when {
        !enabled -> Color(0xFF6F7582)
        active -> DocoraColors.PrimaryContainer
        else -> Color.White
    }
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = tint,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PresentationToolsBottomSheet(
    slides: List<PptxSlideDetail>,
    currentSlideIndex: Int,
    isSpeaking: Boolean,
    onDismiss: () -> Unit,
    onJumpToSlide: (Int) -> Unit,
    onStartPresent: () -> Unit,
    onSearchInDeck: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onExportPdf: () -> Unit,
    onSaveCopyPptx: () -> Unit,
    onShare: () -> Unit,
    onRefresh: () -> Unit
) {
    var showAllNotes by remember { mutableStateOf(false) }
    var showAllSlides by remember { mutableStateOf(false) }
    val safeIndex = currentSlideIndex.coerceIn(0, (slides.size - 1).coerceAtLeast(0))
    val currentNotes = slides.getOrNull(safeIndex)?.speakerNotes.orEmpty()
    val slidesWithNotes = remember(slides) {
        slides.mapIndexedNotNull { idx, slide ->
            slide.speakerNotes.takeIf { it.isNotBlank() }?.let { idx to it }
        }
    }
    val visibleSlides = if (showAllSlides || slides.size <= 6) {
        slides.mapIndexed { idx, slide -> idx to slide }
    } else {
        slides.take(6).mapIndexed { idx, slide -> idx to slide }
    }

    DocoraGlassBottomSheetOverlay(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Text(
                    text = "Presentation Tools",
                    style = MaterialTheme.typography.titleLarge,
                    color = docoraSheetTextColor(),
                    modifier = Modifier.padding(bottom = 2.dp)
                )
            }

            if (slides.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PptxSectionHeader("Slide Overview (${slides.size})")
                        if (slides.size > 6) {
                            Surface(
                                onClick = { showAllSlides = !showAllSlides },
                                shape = RoundedCornerShape(999.dp),
                                color = DocoraColors.SurfaceTinted
                            ) {
                                Text(
                                    text = if (showAllSlides) "Show less" else "All ${slides.size}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocoraColors.Primary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        visibleSlides.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { (index, slide) ->
                                    val selected = index == safeIndex
                                    Surface(
                                        onClick = {
                                            onDismiss()
                                            onJumpToSlide(index)
                                        },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) DocoraColors.PrimaryContainer else DocoraColors.SurfaceTinted,
                                        border = BorderStroke(
                                            width = if (selected) 1.5.dp else 1.dp,
                                            color = if (selected) DocoraColors.Primary else DocoraColors.Outline
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "Slide ${index + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = DocoraColors.PrimaryPressed
                                                )
                                                if (slide.speakerNotes.isNotBlank()) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Rounded.SpeakerNotes,
                                                        contentDescription = "Has notes",
                                                        tint = DocoraColors.Primary,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = slide.title.ifBlank {
                                                    slide.flatParagraphs.firstOrNull() ?: "Untitled slide"
                                                },
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = DocoraColors.TextPrimary,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                                if (pair.size == 1) {
                                    Spacer(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            item {
                PptxSectionHeader("Speaker Notes")
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DocoraColors.SurfaceTinted,
                    border = BorderStroke(1.dp, DocoraColors.Outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Slide ${safeIndex + 1}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = DocoraColors.Primary
                            )
                            if (slidesWithNotes.isNotEmpty()) {
                                Surface(
                                    onClick = { showAllNotes = !showAllNotes },
                                    shape = RoundedCornerShape(999.dp),
                                    color = DocoraColors.Surface
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = if (showAllNotes) "Current only" else "All (${slidesWithNotes.size})",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DocoraColors.Primary
                                        )
                                        Icon(
                                            imageVector = if (showAllNotes) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = null,
                                            tint = DocoraColors.Primary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                            }
                        }
                        if (!showAllNotes) {
                            Text(
                                text = currentNotes.ifBlank { "No speaker notes for this slide." },
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (currentNotes.isNotBlank()) DocoraColors.TextPrimary else DocoraColors.TextSecondary
                            )
                        } else {
                            slidesWithNotes.forEach { (idx, notes) ->
                                Surface(
                                    onClick = {
                                        onDismiss()
                                        onJumpToSlide(idx)
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = DocoraColors.Surface,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp)) {
                                        Text(
                                            text = "Slide ${idx + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DocoraColors.Primary
                                        )
                                        Text(
                                            text = notes,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = DocoraColors.TextPrimary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { PptxSectionHeader("Present & Navigate") }
            item {
                PptxToolSheetRow(Icons.Rounded.Slideshow, "Present full screen") {
                    onDismiss()
                    onStartPresent()
                }
                PptxToolSheetRow(Icons.Rounded.Search, "Search in deck") {
                    onDismiss()
                    onSearchInDeck()
                }
                PptxToolSheetRow(
                    Icons.AutoMirrored.Rounded.VolumeUp,
                    if (isSpeaking) "Stop read aloud" else "Read slide ${safeIndex + 1} aloud"
                ) {
                    onDismiss()
                    onToggleReadAloud()
                }
            }

            item { PptxSectionHeader("Export & File") }
            item {
                PptxToolSheetRow(Icons.Rounded.PictureAsPdf, "Export as PDF") {
                    onDismiss()
                    onExportPdf()
                }
                PptxToolSheetRow(Icons.Rounded.SaveAs, "Save copy (.pptx)") {
                    onDismiss()
                    onSaveCopyPptx()
                }
                PptxToolSheetRow(Icons.Rounded.Share, "Share") {
                    onDismiss()
                    onShare()
                }
                PptxToolSheetRow(Icons.Rounded.Refresh, "Refresh") {
                    onDismiss()
                    onRefresh()
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PptxSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = DocoraColors.Primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun PptxToolSheetRow(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = docoraSheetRowColor(),
        border = docoraSheetRowBorder(),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = docoraSheetHeaderColor(),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = DocoraColors.TextPrimary
            )
        }
    }
}

private fun buildStyledParagraphText(
    runs: List<PptxTextRun>,
    query: String,
    defaultColor: Color,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString {
    val fullText = runs.joinToString("") { it.text }
    return buildAnnotatedString {
        var offset = 0
        runs.forEach { run ->
            append(run.text)
            val end = offset + run.text.length
            if (end > offset) {
                val runColor = parseComposeHexColor(run.colorHex) ?: defaultColor
                addStyle(
                    style = SpanStyle(
                        color = runColor,
                        fontWeight = if (run.bold) FontWeight.Bold else null,
                        fontStyle = if (run.italic) FontStyle.Italic else null,
                        fontSize = run.fontSizePt?.coerceIn(11f, 28f)?.sp ?: androidx.compose.ui.unit.TextUnit.Unspecified
                    ),
                    start = offset,
                    end = end
                )
            }
            offset = end
        }
        applySearchHighlights(this, fullText, query, highlightBg, highlightFg)
    }
}

private fun highlightSearchMatches(
    text: String,
    query: String,
    highlightBg: Color,
    highlightFg: Color
): AnnotatedString = buildAnnotatedString {
    append(text)
    applySearchHighlights(this, text, query, highlightBg, highlightFg)
}

private fun applySearchHighlights(
    builder: AnnotatedString.Builder,
    text: String,
    query: String,
    highlightBg: Color,
    highlightFg: Color
) {
    if (query.isBlank()) return
    var startIndex = 0
    while (startIndex < text.length) {
        val found = text.indexOf(query, startIndex = startIndex, ignoreCase = true)
        if (found < 0) break
        val end = found + query.length
        builder.addStyle(
            style = SpanStyle(
                background = highlightBg,
                color = highlightFg,
                fontWeight = FontWeight.SemiBold
            ),
            start = found,
            end = end
        )
        startIndex = end
    }
}

private fun parseComposeHexColor(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    val clean = hex.trim().removePrefix("#")
    if (clean.length != 6) return null
    val rgb = clean.toLongOrNull(16) ?: return null
    return Color((0xFF000000L or rgb).toInt())
}
