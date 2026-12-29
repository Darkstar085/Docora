package com.sipun.docora.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDecay
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BorderColor
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sipun.docora.data.PptxSlideDetail
import com.sipun.docora.model.CommentPlaceKind
import com.sipun.docora.model.MarkupKind
import com.sipun.docora.model.OpenDocument
import com.sipun.docora.model.PdfBookmarkItem
import com.sipun.docora.model.PdfCommentItem
import com.sipun.docora.model.PdfFormWidget
import com.sipun.docora.model.PdfPageSize
import com.sipun.docora.model.PdfParagraph
import com.sipun.docora.model.PdfSearchMatch
import com.sipun.docora.model.PdfToolMode
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraViewerPillTint
import com.sipun.docora.ui.theme.LocalGlassBackdrop
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassBackdrop
import com.sipun.docora.ui.theme.docoraGlassSurface
import com.sipun.docora.ui.theme.docoraMenuBorder
import com.sipun.docora.ui.theme.docoraMenuShape
import com.sipun.docora.ui.theme.docoraOverlayGlassColor
import com.sipun.docora.ui.theme.docoraViewerGlassBorder
import com.sipun.docora.ui.theme.docoraViewerGlassColor
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.sqrt
import org.json.JSONArray
import org.json.JSONObject

private val ViewerSurface = Color(0xFF1E2229)
private val ViewerBorder = Color(0xFF303640)
private val ViewerMutedText = Color(0xFFB5BCC9)
private val SheetBg = Color(0xFF14161B)
private val SheetHeaderBg = Color(0xFF1E222A)
private val SheetSelectedColor = Color(0xFF6B8AFE)
private val SheetTabSelectedBg = Color(0xFF293B54)

@Composable
fun DocumentViewerScreen(
    document: OpenDocument,
    renderVersion: Int,
    busy: Boolean,
    status: String,
    isSpeaking: Boolean,
    renderPage: suspend (Int, Float) -> Bitmap?,
    onBack: () -> Unit,
    onShare: () -> Unit,
    onSaveCopy: () -> Unit,
    onSaveAsFormat: (String) -> Unit,
    onRefresh: () -> Unit,
    onToggleReadAloud: (Int) -> Unit,
    onRunEngineCommand: (String, String) -> Unit,
    pdfSearchMatches: List<PdfSearchMatch> = emptyList(),
    pdfSearchIndex: Int = 0,
    pdfBookmarks: List<PdfBookmarkItem>? = null,
    pdfComments: List<PdfCommentItem>? = null,
    pdfPageSizes: List<PdfPageSize> = emptyList(),
    pdfParagraphs: Map<Int, List<PdfParagraph>> = emptyMap(),
    pdfFormWidgets: List<PdfFormWidget>? = null,
    readingMode: String = "off",
    onLoadPdfParagraphs: (Int) -> Unit = {},
    onSelectDragPdf: suspend (Int, Float, Float, Float, Float) -> Pair<String, List<Float>>? = { _, _, _, _, _ -> null },
    onEditPdfParagraph: (Int, PdfParagraph, String) -> Unit = { _, _, _ -> },
    onAddPdfTextAt: (Int, Float, Float, String) -> Unit = { _, _, _, _ -> },
    onAddPdfNoteAt: (Int, Float, Float, String) -> Unit = { _, _, _, _ -> },
    onAddPdfStampAt: (Int, Float, Float, String) -> Unit = { _, _, _, _ -> },
    onMarkPdfQuads: (Int, String, List<Float>, String) -> Unit = { _, _, _, _ -> },
    onAddPdfInk: (Int, List<List<List<Double>>>, String, Float) -> Unit = { _, _, _, _ -> },
    onRotatePdfPage: (Int) -> Unit = {},
    onDuplicatePdfPage: (Int) -> Unit = {},
    onInsertBlankPdfPage: (Int) -> Unit = {},
    onDeletePdfPage: (Int) -> Unit = {},
    onReversePdfPages: () -> Unit = {},
    onCropPdfMargins: (Int) -> Unit = {},
    onCompressPdf: () -> Unit = {},
    onFlattenPdf: () -> Unit = {},
    onUndoPdf: () -> Unit = {},
    onRedoPdf: () -> Unit = {},
    onPrevSearchMatch: () -> Unit = {},
    onNextSearchMatch: () -> Unit = {},
    onClearSearchMatches: () -> Unit = {},
    onOpenBookmarks: () -> Unit = {},
    onDismissBookmarks: () -> Unit = {},
    onAddBookmark: (Int, String) -> Unit = { _, _ -> },
    onOpenComments: () -> Unit = {},
    onDismissComments: () -> Unit = {},
    onDeleteComment: (PdfCommentItem) -> Unit = {},
    onSetReadingMode: (String) -> Unit = {},
    onProtectPdf: (String) -> Unit = {},
    onUnprotectPdf: () -> Unit = {},
    onOpenFormFiller: (Int) -> Unit = {},
    onDismissFormFiller: () -> Unit = {},
    onSubmitFormValues: (Map<String, Any>) -> Unit = {},
    onExportPdfToOffice: (String) -> Unit = {},
    onExtractPdfPage: (Int) -> Unit = {},
    wordPageSizes: List<PdfPageSize> = emptyList(),
    wordEditMode: Boolean = false,
    wordCanUndo: Boolean = false,
    wordCanRedo: Boolean = false,
    wordDirty: Boolean = false,
    wordSelectionState: WordSelectionState = WordSelectionState(),
    wordFormatState: WordFormatState = WordFormatState(),
    wordPageSetup: WordPageSetup = WordPageSetup(),
    wordColorChoices: WordColorChoices = WordColorChoices(),
    wordReviewState: WordReviewState = WordReviewState(),
    wordFindState: WordFindState = WordFindState(),
    wordTextBefore: String = "",
    wordSelectedText: String = "",
    wordTextAfter: String = "",
    wordIsMobileView: Boolean = false,
    wordIsDarkPage: Boolean = false,
    wordComments: List<WordCommentItem>? = null,
    wordCount: WordWordCount? = null,
    onSetWordEditMode: (Boolean) -> Unit = {},
    onWordTapPage: (Int, Float, Float) -> Unit = { _, _, _ -> },
    onWordDoubleTapPage: (Int, Float, Float) -> Unit = { _, _, _ -> },
    onWordLongPressPage: (Int, Float, Float) -> Unit = { _, _, _ -> },
    onWordDragSelectionHandle: (String, Int, Float, Float) -> Unit = { _, _, _, _ -> },
    onWordCommitText: (String) -> Unit = {},
    onWordDeleteSurrounding: (Int, Int) -> Unit = { _, _ -> },
    onWordBackspace: () -> Unit = {},
    onWordDeleteForward: () -> Unit = {},
    onWordEnter: () -> Unit = {},
    onWordTab: (Boolean) -> Unit = {},
    onWordNavigateKey: (WordNavKey, Boolean) -> Unit = { _, _ -> },
    onWordShortcut: (String) -> Unit = {},
    onWordCommand: (String, String, Boolean) -> Unit = { _, _, _ -> },
    onWordFind: (String, Boolean, Boolean) -> Unit = { _, _, _ -> },
    onWordFindNext: () -> Unit = {},
    onWordFindPrev: () -> Unit = {},
    onWordReplace: (String, String, Boolean, Boolean) -> Unit = { _, _, _, _ -> },
    onWordReplaceAll: (String, String, Boolean, Boolean) -> Unit = { _, _, _, _ -> },
    onWordClearFind: () -> Unit = {},
    onWordSetMobileView: (Boolean, Float) -> Unit = { _, _ -> },
    onWordSetDarkPage: (Boolean) -> Unit = {},
    onWordNewTemplate: (String) -> Unit = {},
    onOpenWordComments: () -> Unit = {},
    onDismissWordComments: () -> Unit = {},
    onAddWordComment: (String) -> Unit = {},
    onReplyWordComment: (Int, String) -> Unit = { _, _ -> },
    onResolveWordComment: (Int, Boolean) -> Unit = { _, _ -> },
    onDeleteWordComment: (Int) -> Unit = {},
    onSelectWordComment: (WordCommentItem) -> Unit = {},
    onOpenWordCount: (Boolean) -> Unit = {},
    onDismissWordCount: () -> Unit = {},
    excelViewport: ExcelViewportState? = null,
    excelSheetInfo: ExcelSheetInfo = ExcelSheetInfo(),
    excelSelection: ExcelSelectionState = ExcelSelectionState(),
    excelSelectionStats: ExcelSelectionStats? = null,
    excelFormatState: ExcelFormatState = ExcelFormatState(),
    excelColorChoices: ExcelColorChoices = ExcelColorChoices.default(),
    excelFindResult: ExcelFindResult? = null,
    excelFunctions: List<ExcelFunctionItem> = emptyList(),
    excelFilterDialog: Triple<String, Int, List<ExcelFilterValue>>? = null,
    onSelectSheet: (Int) -> Unit = {},
    onExcelTapCell: (Int, Int) -> Unit = { _, _ -> },
    onExcelDoubleTapCell: (Int, Int) -> Unit = { _, _ -> },
    onExcelSelectRow: (Int) -> Unit = {},
    onExcelSelectCol: (Int) -> Unit = {},
    onExcelTapFilter: (Int, Int) -> Unit = { _, _ -> },
    onExcelRequestViewportWindow: (Int, Int, Int, Int) -> Unit = { _, _, _, _ -> },
    onExcelCommitFormula: (String) -> Unit = {},
    onExcelCommand: (String, String) -> Unit = { _, _ -> },
    onExcelFindNext: (String, Boolean, Boolean, Boolean, Boolean) -> Unit = { _, _, _, _, _ -> },
    onExcelReplace: (String, String, Boolean, Boolean, Boolean, Boolean) -> Unit = { _, _, _, _, _, _ -> },
    onExcelSearchFunctions: (String) -> Unit = {},
    onExcelDismissFilter: () -> Unit = {},
    onExcelApplyFilter: (Int, List<String>, Boolean) -> Unit = { _, _, _ -> },
    onExcelClearFilter: () -> Unit = {},
    onExcelSortColumn: (Int, Boolean) -> Unit = { col, asc ->
        onExcelCommand(
            if (asc) "data.sortAscending" else "data.sortDescending",
            JSONObject().put("column", excelColLetter(col)).toString()
        )
    },
    onExcelClearFind: () -> Unit = {},
    onExcelExportPdfFitToPage: () -> Unit = {},
    richSlides: List<PptxSlideDetail> = emptyList(),
    modifier: Modifier = Modifier
) {
    var chromeVisible by remember { mutableStateOf(true) }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchBar by remember { mutableStateOf(false) }
    var showPageThumbnails by remember { mutableStateOf(false) }
    var pdfToolMode by remember(document.path) { mutableStateOf(PdfToolMode.NONE) }
    var markupKind by remember { mutableStateOf(MarkupKind.HIGHLIGHT) }
    var commentPlaceKind by remember { mutableStateOf(CommentPlaceKind.NOTE) }
    var drawColorHex by remember { mutableStateOf("#E53935") }
    var drawWidthPt by remember { mutableFloatStateOf(3f) }
    val inkStrokesByPage = remember(document.path) { mutableStateMapOf<Int, List<List<Offset>>>() }
    var pendingPlacement by remember { mutableStateOf<Triple<Int, Float, Float>?>(null) }
    var placementDraft by remember { mutableStateOf("") }
    var editingParagraph by remember { mutableStateOf<Pair<Int, PdfParagraph>?>(null) }
    var paragraphDraft by remember { mutableStateOf("") }
    var showMoreSheet by remember { mutableStateOf(false) }
    var showReadingModeDialog by remember { mutableStateOf(false) }
    var showProtectDialog by remember { mutableStateOf(false) }

    var wordToolsSection by remember(document.path) { mutableStateOf<WordToolsSection?>(null) }
    var wordFocusRequestKey by remember(document.path) { mutableIntStateOf(0) }
    var wordShowFindReplace by remember(document.path) { mutableStateOf(false) }
    var wordFindQuery by remember(document.path) { mutableStateOf("") }
    var wordReplaceDraft by remember(document.path) { mutableStateOf("") }
    var wordFindMatchCase by remember(document.path) { mutableStateOf(false) }
    var wordFindWholeWord by remember(document.path) { mutableStateOf(false) }
    var wordShowReplaceRow by remember(document.path) { mutableStateOf(false) }

    var excelFormulaInput by remember(
        document.path,
        excelSheetInfo.activeSheet,
        excelSelection.activeRow,
        excelSelection.activeCol,
        excelSelection.formula
    ) {
        mutableStateOf(excelSelection.formula)
    }
    var excelShowFindReplace by remember(document.path) { mutableStateOf(false) }
    var excelFindWhat by remember(document.path) { mutableStateOf("") }
    var excelReplaceWith by remember(document.path) { mutableStateOf("") }
    var excelMatchCase by remember(document.path) { mutableStateOf(false) }
    var excelWholeCell by remember(document.path) { mutableStateOf(false) }
    var excelLookInFormulas by remember(document.path) { mutableStateOf(false) }
    var excelWithinWorkbook by remember(document.path) { mutableStateOf(false) }
    var excelToolsSection by remember(document.path) { mutableStateOf<ExcelToolSection?>(null) }
    var excelShowFunctionPicker by remember(document.path) { mutableStateOf(false) }
    val formulaFocusRequester = remember { FocusRequester() }

    var pptxShowNotes by remember(document.path) { mutableStateOf(false) }
    var pptxFullscreen by remember(document.path) { mutableStateOf(false) }
    var pptxShowToolsSheet by remember(document.path) { mutableStateOf(false) }
    var pptxSearchIndex by remember(document.path) { mutableIntStateOf(0) }

    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val screenWidthPt = LocalConfiguration.current.screenWidthDp.toFloat().coerceAtLeast(320f)
    val pageListState = rememberLazyListState()
    val currentVisiblePage by remember(document.pages) {
        derivedStateOf { pageListState.firstVisibleItemIndex }
    }

    val pptxSearchMatches = remember(richSlides, searchQuery, document.format) {
        if (document.format != "presentation" || searchQuery.isBlank()) {
            emptyList()
        } else {
            richSlides.mapIndexedNotNull { idx, slide ->
                if (slide.searchText.contains(searchQuery, ignoreCase = true)) idx else null
            }
        }
    }
    val activePptxMatchSlide = pptxSearchMatches.getOrNull(pptxSearchIndex) ?: -1

    LaunchedEffect(pdfToolMode, currentVisiblePage, renderVersion) {
        if (document.format == "pdf" && pdfToolMode == PdfToolMode.EDIT_TEXT) {
            onLoadPdfParagraphs(currentVisiblePage + 1)
        }
    }

    LaunchedEffect(pdfSearchIndex, pdfSearchMatches) {
        val target = pdfSearchMatches.getOrNull(pdfSearchIndex)?.page ?: return@LaunchedEffect
        if (target in 1..document.pages) {
            pageListState.animateScrollToItem(target - 1)
        }
    }

    LaunchedEffect(wordFindState.current, wordFindState.currentRects) {
        val page = wordFindState.currentRects.firstOrNull()?.page ?: return@LaunchedEffect
        if (page in 0 until document.pages) {
            pageListState.animateScrollToItem(page)
        }
    }

    val subtitle = when (document.format) {
        "pdf", "word" -> "Page ${currentVisiblePage + 1} of ${document.pages.coerceAtLeast(1)}"
        "presentation" -> "Slide ${currentVisiblePage + 1} of ${richSlides.size.coerceAtLeast(1)}"
        else -> excelSheetInfo.sheets.getOrNull(excelSheetInfo.activeSheet)?.name
            ?: document.sheets.getOrNull(document.activeSheet)
            ?: excelViewport?.sheetName?.takeIf { it.isNotBlank() && it.toIntOrNull() == null }
            ?: "Sheet1"
    }

    val viewerBackdrop = rememberGlassBackdrop()
    val liquidGlassEnabled = LocalLiquidGlassEnabled.current
    if (document.format == "spreadsheet") {
        Column(
            modifier = modifier
                .fillMaxSize()
                .docoraGlassBackdrop(viewerBackdrop, enabled = liquidGlassEnabled)
                .background(SheetBg)
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (excelShowFindReplace) {
                    SpreadsheetFindReplaceBar(
                        findWhat = excelFindWhat,
                        onFindWhatChange = { excelFindWhat = it },
                        replaceWith = excelReplaceWith,
                        onReplaceWithChange = { excelReplaceWith = it },
                        matchCase = excelMatchCase,
                        onMatchCaseChange = { excelMatchCase = it },
                        wholeCell = excelWholeCell,
                        onWholeCellChange = { excelWholeCell = it },
                        lookInFormulas = excelLookInFormulas,
                        onLookInFormulasChange = { excelLookInFormulas = it },
                        withinWorkbook = excelWithinWorkbook,
                        onWithinWorkbookChange = { excelWithinWorkbook = it },
                        findResult = excelFindResult,
                        onFindNext = {
                            onExcelFindNext(
                                excelFindWhat,
                                excelMatchCase,
                                excelWholeCell,
                                excelLookInFormulas,
                                excelWithinWorkbook
                            )
                        },
                        onReplace = {
                            onExcelReplace(
                                excelFindWhat,
                                excelReplaceWith,
                                excelMatchCase,
                                excelWholeCell,
                                false,
                                excelWithinWorkbook
                            )
                        },
                        onReplaceAll = {
                            onExcelReplace(
                                excelFindWhat,
                                excelReplaceWith,
                                excelMatchCase,
                                excelWholeCell,
                                true,
                                excelWithinWorkbook
                            )
                        },
                        onClose = {
                            excelShowFindReplace = false
                            excelFindWhat = ""
                            onExcelClearFind()
                        }
                    )
                } else {
                    ArtefactTopPillBar(
                        title = document.name,
                        subtitle = subtitle,
                        showSearch = true,
                        onBack = onBack,
                        onSearch = { excelShowFindReplace = true },
                        onShare = onShare,
                        onSaveCopy = onSaveCopy,
                        onRefresh = onRefresh
                    )
                }
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                SpreadsheetRichGrid(
                    viewport = excelViewport,
                    selection = excelSelection,
                    searchQuery = excelFindWhat,
                    activeFindCell = excelFindResult?.cell?.takeIf { it.isNotBlank() },
                    onTapCell = { row, col, _ -> onExcelTapCell(row, col) },
                    onDoubleTapCell = { row, col, _ ->
                        onExcelDoubleTapCell(row, col)
                        runCatching { formulaFocusRequester.requestFocus() }.let {}
                    },
                    onSelectRowHeader = onExcelSelectRow,
                    onSelectColHeader = onExcelSelectCol,
                    onTapColHeaderMenu = { col ->
                        onExcelSelectCol(col)
                        excelToolsSection = ExcelToolSection.ROWS_COLS
                    },
                    onTapRowHeaderMenu = { row ->
                        onExcelSelectRow(row)
                        excelToolsSection = ExcelToolSection.ROWS_COLS
                    },
                    onTapFilterButton = onExcelTapFilter,
                    onRequestViewportWindow = onExcelRequestViewportWindow,
                    modifier = Modifier.fillMaxSize()
                )
                if (status.isNotBlank() && !status.startsWith("Opened ")) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = docoraViewerGlassColor(ViewerSurface),
                        border = docoraViewerGlassBorder(ViewerBorder),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 8.dp, start = 16.dp, end = 16.dp)
                    ) {
                        Text(
                            text = status,
                            color = Color.White,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SpreadsheetRichFormulaBar(
                    selection = excelSelection,
                    formulaInput = excelFormulaInput,
                    onFormulaInputChange = { excelFormulaInput = it },
                    onCommitFormula = { onExcelCommitFormula(excelFormulaInput) },
                    onCancelFormula = { excelFormulaInput = excelSelection.formula },
                    onOpenFunctionPicker = { excelShowFunctionPicker = true },
                    onQuickAutoSum = { fn ->
                        onExcelCommand("formulas.autoSum", JSONObject().put("function", fn).toString())
                    },
                    selectionStats = excelSelectionStats,
                    focusRequester = formulaFocusRequester
                )
                val sheetTabs = excelSheetInfo.sheets.ifEmpty {
                    document.sheets.map { ExcelSheetTab(name = it) }
                }
                SpreadsheetRichBottomDock(
                    sheets = sheetTabs,
                    activeSheetIndex = excelSheetInfo.activeSheet.coerceAtLeast(0),
                    canUndo = excelSheetInfo.canUndo,
                    canRedo = excelSheetInfo.canRedo,
                    busy = busy,
                    onSelectSheet = onSelectSheet,
                    onAddSheet = { onExcelCommand("home.insertSheet", "{}") },
                    onRenameSheet = { idx, newName ->
                        onExcelCommand(
                            "sheet.rename",
                            JSONObject().put("sheet", idx).put("name", newName).toString()
                        )
                    },
                    onChangeSheetTabColor = { idx, hex ->
                        onExcelCommand(
                            "sheet.tabColor",
                            JSONObject().put("sheet", idx).put("color", hex ?: "none").toString()
                        )
                    },
                    onDuplicateSheet = { idx ->
                        onExcelCommand(
                            "sheet.move",
                            JSONObject()
                                .put("sheet", idx)
                                .put("to", sheetTabs.size)
                                .put("copy", true)
                                .toString()
                        )
                    },
                    onHideSheet = { idx ->
                        onExcelCommand("sheet.hide", JSONObject().put("sheet", idx).toString())
                    },
                    onDeleteSheet = { idx ->
                        onExcelCommand("home.deleteSheet", JSONObject().put("sheet", idx).toString())
                    },
                    onOpenFormatSheet = { excelToolsSection = ExcelToolSection.FORMAT },
                    onOpenFxDataSheet = { excelToolsSection = ExcelToolSection.DATA_EXPORT },
                    onOpenRowsColsSheet = { excelToolsSection = ExcelToolSection.ROWS_COLS },
                    onOpenFindReplace = { excelShowFindReplace = !excelShowFindReplace },
                    onOpenMoreSheet = { excelToolsSection = ExcelToolSection.ALL },
                    onUndo = { onExcelCommand("edit.undo", "{}") },
                    onRedo = { onExcelCommand("edit.redo", "{}") }
                )
            }
        }
    } else {
        val pageBg = if (document.format == "word" && wordIsDarkPage) SheetBg else Color(0xFFF5F5F7)
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(pageBg)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .docoraGlassBackdrop(viewerBackdrop, enabled = liquidGlassEnabled)
                    .background(pageBg)
            ) {
            when (document.format) {
                "pdf", "word" -> {
                    val isWord = document.format == "word"
                    if (isWord) {
                        WordEditorInputBridge(
                            active = wordEditMode,
                            focusRequestKey = wordFocusRequestKey,
                            surroundingBefore = wordTextBefore,
                            selectedText = wordSelectedText,
                            surroundingAfter = wordTextAfter,
                            onCommitText = onWordCommitText,
                            onDeleteSurrounding = onWordDeleteSurrounding,
                            onBackspace = onWordBackspace,
                            onDeleteForward = onWordDeleteForward,
                            onEnter = onWordEnter,
                            onTab = onWordTab,
                            onNavigateKey = onWordNavigateKey,
                            onShortcut = onWordShortcut
                        )
                    }
                    ContinuousPageReader(
                        pageCount = document.pages.coerceAtLeast(1),
                        renderVersion = renderVersion,
                        listState = pageListState,
                        renderPage = renderPage,
                        isWord = isWord,
                        wordEditMode = wordEditMode,
                        wordSelectionState = wordSelectionState,
                        wordFindState = wordFindState,
                        onWordTapPage = onWordTapPage,
                        onWordDoubleTapPage = onWordDoubleTapPage,
                        onWordLongPressPage = onWordLongPressPage,
                        onWordDragSelectionHandle = onWordDragSelectionHandle,
                        pdfToolMode = if (document.format == "pdf") pdfToolMode else PdfToolMode.NONE,
                        pageSizes = if (isWord) wordPageSizes else pdfPageSizes,
                        pdfParagraphs = pdfParagraphs,
                        drawColorHex = drawColorHex,
                        drawWidthPt = drawWidthPt,
                        inkStrokesByPage = inkStrokesByPage,
                        onToggleChrome = {
                            if (pdfToolMode == PdfToolMode.NONE && (!isWord || !wordEditMode)) {
                                chromeVisible = !chromeVisible
                            }
                        },
                        onTapPageInEdit = { pageIdx, xPt, yPt ->
                            val hit = pdfParagraphs[pageIdx + 1]?.firstOrNull { p ->
                                xPt in (p.left - 4f)..(p.right + 4f) && yPt in (p.top - 4f)..(p.bottom + 4f)
                            }
                            if (hit != null) {
                                editingParagraph = (pageIdx + 1) to hit
                                paragraphDraft = hit.editorText.ifBlank { hit.text }
                            } else {
                                pendingPlacement = Triple(pageIdx + 1, xPt, yPt)
                                placementDraft = ""
                            }
                        },
                        onTapPageInComment = { pageIdx, xPt, yPt ->
                            if (commentPlaceKind == CommentPlaceKind.STAMP) {
                                onAddPdfStampAt(pageIdx + 1, xPt, yPt, "approved")
                            } else {
                                pendingPlacement = Triple(pageIdx + 1, xPt, yPt)
                                placementDraft = ""
                            }
                        },
                        onSelectDrag = onSelectDragPdf,
                        onCommitSelection = { pageIdx, text, rects ->
                            if (markupKind == MarkupKind.COPY) {
                                val clipboard = context.getSystemService(ClipboardManager::class.java)
                                clipboard?.setPrimaryClip(ClipData.newPlainText("PDF selection", text))
                            } else {
                                onMarkPdfQuads(pageIdx + 1, markupKind.commandType, rects, text)
                            }
                        },
                        onAddInkStroke = { pageIdx, pts ->
                            val prev = inkStrokesByPage[pageIdx].orEmpty()
                            inkStrokesByPage[pageIdx] = prev + listOf(pts)
                        }
                    )
                }
                "presentation" -> {
                    PresentationRichSlideReader(
                        slides = richSlides,
                        listState = pageListState,
                        searchQuery = searchQuery,
                        activeMatchSlideIndex = activePptxMatchSlide,
                        showSpeakerNotes = pptxShowNotes,
                        onToggleChrome = { chromeVisible = !chromeVisible }
                    )
                }
            }
            }

            CompositionLocalProvider(LocalGlassBackdrop provides viewerBackdrop) {
            AnimatedVisibility(
                visible = chromeVisible || pdfToolMode != PdfToolMode.NONE || (document.format == "word" && (wordEditMode || wordShowFindReplace)),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.TopCenter)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (document.format == "pdf" && pdfToolMode != PdfToolMode.NONE) {
                        PdfActiveToolTopBar(
                            toolTitle = pdfToolMode.title,
                            onDone = {
                                if (pdfToolMode == PdfToolMode.DRAW && inkStrokesByPage.isNotEmpty()) {
                                    val entries = inkStrokesByPage.toMap()
                                    inkStrokesByPage.clear()
                                    entries.forEach { (pageIdx, pageStrokes) ->
                                        val payload = pageStrokes.map { stroke ->
                                            stroke.map { pt -> listOf(pt.x.toDouble(), pt.y.toDouble()) }
                                        }
                                        onAddPdfInk(pageIdx + 1, payload, drawColorHex, drawWidthPt)
                                    }
                                }
                                pdfToolMode = PdfToolMode.NONE
                            },
                            onUndo = onUndoPdf,
                            onRedo = onRedoPdf
                        )
                    } else if (document.format == "word" && wordShowFindReplace) {
                        WordFindReplaceBar(
                            query = wordFindQuery,
                            replaceText = wordReplaceDraft,
                            findState = wordFindState,
                            matchCase = wordFindMatchCase,
                            wholeWord = wordFindWholeWord,
                            showReplace = wordShowReplaceRow,
                            onQueryChange = { q ->
                                wordFindQuery = q
                                if (q.isBlank()) onWordClearFind()
                                else onWordFind(q, wordFindMatchCase, wordFindWholeWord)
                            },
                            onReplaceTextChange = { wordReplaceDraft = it },
                            onToggleMatchCase = {
                                wordFindMatchCase = !wordFindMatchCase
                                if (wordFindQuery.isNotBlank()) {
                                    onWordFind(wordFindQuery, wordFindMatchCase, wordFindWholeWord)
                                }
                            },
                            onToggleWholeWord = {
                                wordFindWholeWord = !wordFindWholeWord
                                if (wordFindQuery.isNotBlank()) {
                                    onWordFind(wordFindQuery, wordFindMatchCase, wordFindWholeWord)
                                }
                            },
                            onToggleReplace = { wordShowReplaceRow = !wordShowReplaceRow },
                            onFindPrev = onWordFindPrev,
                            onFindNext = onWordFindNext,
                            onReplace = {
                                onWordReplace(wordFindQuery, wordReplaceDraft, wordFindMatchCase, wordFindWholeWord)
                            },
                            onReplaceAll = {
                                onWordReplaceAll(wordFindQuery, wordReplaceDraft, wordFindMatchCase, wordFindWholeWord)
                            },
                            onClose = {
                                wordShowFindReplace = false
                                wordFindQuery = ""
                                onWordClearFind()
                            }
                        )
                    } else if (document.format == "word" && wordEditMode) {
                        WordActiveTopBar(
                            title = document.name,
                            styleLabel = wordFormatState.styleName?.takeIf { it.isNotBlank() },
                            canUndo = wordCanUndo,
                            canRedo = wordCanRedo,
                            dirty = wordDirty,
                            onDone = { onSetWordEditMode(false) },
                            onUndo = { onWordCommand("edit.undo", "{}", true) },
                            onRedo = { onWordCommand("edit.redo", "{}", true) }
                        )
                    } else if (showSearchBar && document.format in setOf("pdf", "presentation")) {
                        val matchSummary = when (document.format) {
                            "pdf" -> if (pdfSearchMatches.isNotEmpty()) {
                                val hit = pdfSearchMatches.getOrNull(pdfSearchIndex)
                                "${pdfSearchIndex + 1}/${pdfSearchMatches.size} · p.${hit?.page ?: 1}"
                            } else null
                            "presentation" -> if (pptxSearchMatches.isNotEmpty()) {
                                "${pptxSearchIndex + 1}/${pptxSearchMatches.size} · s.${activePptxMatchSlide + 1}"
                            } else if (searchQuery.isNotBlank()) "0 matches" else null
                            else -> null
                        }
                        val canStep = when (document.format) {
                            "pdf" -> pdfSearchMatches.isNotEmpty()
                            "presentation" -> pptxSearchMatches.isNotEmpty()
                            else -> false
                        }
                        ViewerSearchTopBar(
                            query = searchQuery,
                            matchSummary = matchSummary,
                            canStepMatches = canStep,
                            onQueryChange = {
                                searchQuery = it
                                pptxSearchIndex = 0
                                if (it.isBlank()) onClearSearchMatches()
                            },
                            onSearch = {
                                if (document.format == "pdf" && searchQuery.isNotBlank()) {
                                    onRunEngineCommand(
                                        "text_find",
                                        JSONObject().put("query", searchQuery).toString()
                                    )
                                } else if (document.format == "presentation" && pptxSearchMatches.isNotEmpty()) {
                                    pptxSearchIndex = 0
                                }
                            },
                            onPrevMatch = {
                                if (document.format == "presentation" && pptxSearchMatches.isNotEmpty()) {
                                    pptxSearchIndex = (pptxSearchIndex - 1 + pptxSearchMatches.size) % pptxSearchMatches.size
                                } else {
                                    onPrevSearchMatch()
                                }
                            },
                            onNextMatch = {
                                if (document.format == "presentation" && pptxSearchMatches.isNotEmpty()) {
                                    pptxSearchIndex = (pptxSearchIndex + 1) % pptxSearchMatches.size
                                } else {
                                    onNextSearchMatch()
                                }
                            },
                            onClose = {
                                showSearchBar = false
                                searchQuery = ""
                                pptxSearchIndex = 0
                                onClearSearchMatches()
                            }
                        )
                    } else {
                        ArtefactTopPillBar(
                            title = document.name,
                            subtitle = subtitle,
                            showSearch = document.format in setOf("pdf", "word", "presentation"),
                            onBack = onBack,
                            onSearch = {
                                if (document.format == "word") wordShowFindReplace = true
                                else showSearchBar = true
                            },
                            onShare = onShare,
                            onSaveCopy = onSaveCopy,
                            onRefresh = onRefresh
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = chromeVisible || pdfToolMode != PdfToolMode.NONE || (document.format == "word" && wordEditMode),
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .imePadding()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (status.isNotBlank() && !status.startsWith("Opened ")) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = docoraViewerGlassColor(ViewerSurface),
                            border = docoraViewerGlassBorder(ViewerBorder)
                        ) {
                            Text(
                                text = status,
                                color = Color.White,
                                fontSize = 12.sp,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (document.format == "pdf" && showPageThumbnails) {
                        PageThumbnailStrip(
                            pageCount = document.pages,
                            renderVersion = renderVersion,
                            renderPage = { pageIdx -> renderPage(pageIdx, 0.7f) },
                            onSelectPage = { page ->
                                scope.launch { pageListState.animateScrollToItem(page) }
                            }
                        )
                    }
                    when (document.format) {
                        "pdf" -> {
                            if (pdfToolMode != PdfToolMode.NONE) {
                                PdfActiveToolSubBar(
                                    mode = pdfToolMode,
                                    markupKind = markupKind,
                                    commentPlaceKind = commentPlaceKind,
                                    drawColorHex = drawColorHex,
                                    drawWidthPt = drawWidthPt,
                                    hasInk = inkStrokesByPage.values.any { it.isNotEmpty() },
                                    onSelectMarkup = { markupKind = it },
                                    onSelectCommentPlace = { commentPlaceKind = it },
                                    onOpenCommentsList = onOpenComments,
                                    onSelectDrawColor = { drawColorHex = it },
                                    onSelectDrawWidth = { drawWidthPt = it },
                                    onUndoInk = {
                                        val lastKey = inkStrokesByPage.keys.lastOrNull {
                                            inkStrokesByPage[it]?.isNotEmpty() == true
                                        }
                                        if (lastKey != null) {
                                            val list = inkStrokesByPage[lastKey].orEmpty()
                                            inkStrokesByPage[lastKey] = list.dropLast(1)
                                        }
                                    },
                                    onClearInk = { inkStrokesByPage.clear() }
                                )
                            } else {
                                PdfBottomDock(
                                    busy = busy,
                                    onEditPdf = { pdfToolMode = PdfToolMode.EDIT_TEXT },
                                    onComment = { pdfToolMode = PdfToolMode.COMMENT },
                                    onHighlight = { pdfToolMode = PdfToolMode.HIGHLIGHT },
                                    onDraw = { pdfToolMode = PdfToolMode.DRAW },
                                    onMore = { showMoreSheet = true }
                                )
                            }
                        }
                        "word" -> {
                            if (wordEditMode) {
                                WordQuickFormatBar(
                                    formatState = wordFormatState,
                                    isSpeaking = isSpeaking,
                                    onToggleBold = { onWordCommand("format.bold", "{}", false) },
                                    onToggleItalic = { onWordCommand("format.italic", "{}", false) },
                                    onToggleUnderline = { onWordCommand("format.underline", "{}", false) },
                                    onToggleStrikethrough = { onWordCommand("format.strikethrough", "{}", false) },
                                    onOpenHighlight = { wordToolsSection = WordToolsSection.FORMAT },
                                    onOpenTextColor = { wordToolsSection = WordToolsSection.FORMAT },
                                    onToggleBullets = {
                                        val args = if (wordFormatState.bullets) """{"off":true}""" else """{"kind":"bullet"}"""
                                        onWordCommand("para.bullets", args, false)
                                    },
                                    onToggleNumbering = {
                                        val args = if (wordFormatState.numbering) """{"off":true}""" else """{"kind":"numbered"}"""
                                        onWordCommand("para.numbering", args, false)
                                    },
                                    onCycleAlign = {
                                        val next = when (wordFormatState.align.lowercase(Locale.ROOT)) {
                                            "left" -> "center"
                                            "center" -> "right"
                                            "right" -> "justify"
                                            else -> "left"
                                        }
                                        onWordCommand("para.align", JSONObject().put("value", next).toString(), false)
                                    },
                                    onIndent = { onWordCommand("para.indent", "{}", false) },
                                    onOutdent = { onWordCommand("para.outdent", "{}", false) },
                                    onInsertTable = { wordToolsSection = WordToolsSection.INSERT },
                                    onAddComment = onOpenWordComments,
                                    onOpenFind = { wordShowFindReplace = true },
                                    onToggleReadAloud = { onToggleReadAloud(currentVisiblePage + 1) },
                                    onOpenMoreTools = { wordToolsSection = WordToolsSection.ALL },
                                    onShowKeyboard = { wordFocusRequestKey++ }
                                )
                            } else {
                                WordBottomDock(
                                    busy = busy,
                                    editingActive = wordEditMode,
                                    onEdit = {
                                        onSetWordEditMode(true)
                                        wordFocusRequestKey++
                                    },
                                    onFormat = { wordToolsSection = WordToolsSection.FORMAT },
                                    onInsert = { wordToolsSection = WordToolsSection.INSERT },
                                    onReview = { wordToolsSection = WordToolsSection.REVIEW },
                                    onMore = { wordToolsSection = WordToolsSection.ALL }
                                )
                            }
                        }
                        "presentation" -> {
                            PresentationBottomDock(
                                busy = busy,
                                notesVisible = pptxShowNotes,
                                isSpeaking = isSpeaking,
                                onPresent = { pptxFullscreen = true },
                                onSlides = { pptxShowToolsSheet = true },
                                onToggleNotes = { pptxShowNotes = !pptxShowNotes },
                                onToggleReadAloud = { onToggleReadAloud(currentVisiblePage + 1) },
                                onMore = { pptxShowToolsSheet = true }
                            )
                        }
                    }
                }
            }
            }
        }
    }

    editingParagraph?.let { (pageOneBased, para) ->
        AlertDialog(
            onDismissRequest = { editingParagraph = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Edit paragraph (Page $pageOneBased)") },
            text = {
                OutlinedTextField(
                    value = paragraphDraft,
                    onValueChange = { paragraphDraft = it },
                    label = { Text("Paragraph text") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onEditPdfParagraph(pageOneBased, para, paragraphDraft)
                        editingParagraph = null
                    },
                    enabled = paragraphDraft.isNotBlank()
                ) { Text("Apply") }
            },
            dismissButton = {
                TextButton(onClick = { editingParagraph = null }) { Text("Cancel") }
            }
        )
    }

    pendingPlacement?.let { (pageOneBased, xPt, yPt) ->
        val isAddingText = pdfToolMode == PdfToolMode.EDIT_TEXT ||
            (pdfToolMode == PdfToolMode.COMMENT && commentPlaceKind == CommentPlaceKind.TEXTBOX)
        AlertDialog(
            onDismissRequest = { pendingPlacement = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = {
                Text(if (isAddingText) "Add text on page $pageOneBased" else "Add note on page $pageOneBased")
            },
            text = {
                OutlinedTextField(
                    value = placementDraft,
                    onValueChange = { placementDraft = it },
                    label = { Text(if (isAddingText) "Text" else "Note") },
                    minLines = 2,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (isAddingText) {
                            onAddPdfTextAt(pageOneBased, xPt, yPt, placementDraft)
                        } else {
                            onAddPdfNoteAt(pageOneBased, xPt, yPt, placementDraft)
                        }
                        placementDraft = ""
                        pendingPlacement = null
                    },
                    enabled = placementDraft.isNotBlank()
                ) { Text("Place") }
            },
            dismissButton = {
                TextButton(onClick = { pendingPlacement = null }) { Text("Cancel") }
            }
        )
    }

    if (showMoreSheet && document.format == "pdf") {
        CompositionLocalProvider(LocalGlassBackdrop provides viewerBackdrop) {
        PdfMoreToolsBottomSheet(
            currentPageOneBased = currentVisiblePage + 1,
            pageCount = document.pages,
            isSpeaking = isSpeaking,
            onDismiss = { showMoreSheet = false },
            onToggleThumbnails = { showPageThumbnails = !showPageThumbnails },
            onRotatePage = { onRotatePdfPage(currentVisiblePage + 1) },
            onDuplicatePage = { onDuplicatePdfPage(currentVisiblePage + 1) },
            onInsertBlankPage = { onInsertBlankPdfPage(currentVisiblePage + 2) },
            onDeletePage = { onDeletePdfPage(currentVisiblePage + 1) },
            onReversePages = onReversePdfPages,
            onCropMargins = { onCropPdfMargins(currentVisiblePage + 1) },
            onToggleReadAloud = { onToggleReadAloud(currentVisiblePage + 1) },
            onOpenReadingMode = { showReadingModeDialog = true },
            onOpenBookmarks = onOpenBookmarks,
            onOpenComments = onOpenComments,
            onExtractPageText = {
                onRunEngineCommand(
                    "text_extract",
                    JSONObject()
                        .put("pages", JSONArray().put(currentVisiblePage + 1))
                        .toString()
                )
            },
            onWordCount = { onRunEngineCommand("text_word_count", "{}") },
            onCompressPdf = onCompressPdf,
            onSaveAsPdf = { onSaveAsFormat("pdf") },
            onOpenProtect = { showProtectDialog = true },
            onFlatten = onFlattenPdf,
            onListSignatures = { onRunEngineCommand("sign_list", "{}") },
            onRefresh = onRefresh,
            onRunEngineCommand = onRunEngineCommand,
            onOpenFormFiller = { onOpenFormFiller(currentVisiblePage + 1) },
            onExportPdfToOffice = onExportPdfToOffice,
            onExtractCurrentPage = onExtractPdfPage
        )
        }
    }

    pdfBookmarks?.let { items ->
        PdfBookmarksDialog(
            currentPage = currentVisiblePage + 1,
            bookmarks = items,
            onSelectPage = { zeroBasedPage ->
                scope.launch { pageListState.animateScrollToItem(zeroBasedPage) }
            },
            onAddBookmark = { title -> onAddBookmark(currentVisiblePage + 1, title) },
            onDismiss = onDismissBookmarks
        )
    }

    pdfComments?.let { items ->
        PdfCommentsDialog(
            comments = items,
            onJumpToPage = { zeroBasedPage ->
                scope.launch { pageListState.animateScrollToItem(zeroBasedPage) }
            },
            onDeleteComment = onDeleteComment,
            onDismiss = onDismissComments
        )
    }

    pdfFormWidgets?.let { widgets ->
        PdfFormFillerDialog(
            widgets = widgets,
            onSubmit = onSubmitFormValues,
            onDismiss = onDismissFormFiller
        )
    }

    if (showReadingModeDialog) {
        PdfReadingModeDialog(
            currentMode = readingMode,
            onSelectMode = onSetReadingMode,
            onDismiss = { showReadingModeDialog = false }
        )
    }

    if (showProtectDialog) {
        PdfProtectDialog(
            onProtect = onProtectPdf,
            onRemoveProtection = onUnprotectPdf,
            onDismiss = { showProtectDialog = false }
        )
    }

    wordToolsSection?.let { initialSection ->
        CompositionLocalProvider(LocalGlassBackdrop provides viewerBackdrop) {
        WordToolsBottomSheet(
            formatState = wordFormatState,
            pageSetup = wordPageSetup,
            colorChoices = wordColorChoices,
            reviewState = wordReviewState,
            isMobileView = wordIsMobileView,
            isDarkPage = wordIsDarkPage,
            isSpeaking = isSpeaking,
            initialSection = initialSection,
            onDismiss = { wordToolsSection = null },
            onSelectStyle = { style ->
                onWordCommand("para.style", JSONObject().put("style", style).toString(), true)
            },
            onClearFormatting = { onWordCommand("format.clear", "{}", false) },
            onSelectFont = { font ->
                onWordCommand("format.font", JSONObject().put("name", font).toString(), false)
            },
            onFontSizeChange = { pt ->
                onWordCommand("format.size", JSONObject().put("size", pt.toDouble()).toString(), true)
            },
            onGrowFont = { onWordCommand("format.growFont", "{}", true) },
            onShrinkFont = { onWordCommand("format.shrinkFont", "{}", true) },
            onToggleBold = { onWordCommand("format.bold", "{}", false) },
            onToggleItalic = { onWordCommand("format.italic", "{}", false) },
            onToggleUnderline = { onWordCommand("format.underline", "{}", false) },
            onToggleStrikethrough = { onWordCommand("format.strikethrough", "{}", false) },
            onToggleSubscript = { onWordCommand("format.subscript", "{}", false) },
            onToggleSuperscript = { onWordCommand("format.superscript", "{}", false) },
            onSelectTextColor = { color ->
                onWordCommand("format.color", JSONObject().put("color", color).toString(), false)
            },
            onSelectHighlightColor = { color ->
                onWordCommand("format.highlight", JSONObject().put("color", color).toString(), false)
            },
            onAlign = { align ->
                onWordCommand("para.align", JSONObject().put("value", align).toString(), false)
            },
            onToggleBullets = {
                val args = if (wordFormatState.bullets) """{"off":true}""" else """{"kind":"bullet"}"""
                onWordCommand("para.bullets", args, false)
            },
            onToggleNumbering = {
                val args = if (wordFormatState.numbering) """{"off":true}""" else """{"kind":"numbered"}"""
                onWordCommand("para.numbering", args, false)
            },
            onIndent = { onWordCommand("para.indent", "{}", false) },
            onOutdent = { onWordCommand("para.outdent", "{}", false) },
            onToggleRtl = { rtl ->
                onWordCommand(if (rtl) "para.rtl" else "para.ltr", "{}", false)
            },
            onLineSpacing = { spacing ->
                onWordCommand("para.lineSpacing", JSONObject().put("value", spacing.toDouble()).toString(), true)
            },
            onToggleSpaceAfter = {
                val cmd = if (wordFormatState.spaceAfter > 0f) "para.removeSpaceAfter" else "para.spacing"
                val args = if (wordFormatState.spaceAfter > 0f) "{}" else """{"after":8}"""
                onWordCommand(cmd, args, true)
            },
            onInsertTable = { rows, cols ->
                onWordCommand(
                    "insert.table",
                    JSONObject().put("rows", rows).put("cols", cols).toString(),
                    true
                )
            },
            onTableCommand = { cmd, args -> onWordCommand(cmd, args, true) },
            onInsertLink = { url, text ->
                val args = JSONObject().put("url", url)
                if (text.isNotBlank()) args.put("text", text)
                onWordCommand("insert.link", args.toString(), false)
            },
            onInsertPageBreak = { onWordCommand("insert.pageBreak", "{}", true) },
            onInsertFootnote = { onWordCommand("references.footnote", "{}", true) },
            onInsertEndnote = { onWordCommand("references.endnote", "{}", true) },
            onEditHeader = {
                onWordCommand("insert.editHeader", JSONObject().put("page", currentVisiblePage).toString(), true)
                onSetWordEditMode(true)
            },
            onEditFooter = {
                onWordCommand("insert.editFooter", JSONObject().put("page", currentVisiblePage).toString(), true)
                onSetWordEditMode(true)
            },
            onSetMobileView = { mobile -> onWordSetMobileView(mobile, screenWidthPt) },
            onSetDarkPage = onWordSetDarkPage,
            onSetMargins = { preset ->
                onWordCommand("layout.margins", JSONObject().put("preset", preset).toString(), true)
            },
            onSetOrientation = { value ->
                onWordCommand("layout.orientation", JSONObject().put("value", value).toString(), true)
            },
            onToggleTrackChanges = { enabled ->
                onWordCommand("review.trackChanges", JSONObject().put("value", enabled).toString(), true)
            },
            onSetMarkupMode = { mode ->
                onWordCommand("review.markup", JSONObject().put("value", mode).toString(), true)
            },
            onAcceptChange = { onWordCommand("review.accept", "{}", true) },
            onRejectChange = { onWordCommand("review.reject", "{}", true) },
            onAcceptAllChanges = { onWordCommand("review.acceptAll", "{}", true) },
            onRejectAllChanges = { onWordCommand("review.rejectAll", "{}", true) },
            onOpenComments = onOpenWordComments,
            onOpenWordCount = { onOpenWordCount(false) },
            onToggleReadAloud = { onToggleReadAloud(currentVisiblePage + 1) },
            onSaveCopy = onSaveCopy,
            onSaveAsFormat = onSaveAsFormat,
            onNewTemplate = onWordNewTemplate,
            onShare = onShare,
            onRefresh = onRefresh
        )
        }
    }

    wordComments?.let { comments ->
        WordCommentsDialog(
            comments = comments,
            onAddComment = onAddWordComment,
            onReplyComment = onReplyWordComment,
            onResolveComment = onResolveWordComment,
            onDeleteComment = onDeleteWordComment,
            onSelectComment = { item ->
                onSelectWordComment(item)
                val targetPage = item.anchorPage
                if (targetPage != null && targetPage in 0 until document.pages) {
                    scope.launch { pageListState.animateScrollToItem(targetPage) }
                }
            },
            onDismiss = onDismissWordComments
        )
    }

    wordCount?.let { count ->
        WordCountDialog(
            wordCount = count,
            onToggleIncludeTextBoxes = { include -> onOpenWordCount(include) },
            onDismiss = onDismissWordCount
        )
    }

    excelToolsSection?.let { section ->
        CompositionLocalProvider(LocalGlassBackdrop provides viewerBackdrop) {
        SpreadsheetToolsBottomSheet(
            initialSection = section,
            cellRef = excelSelection.nameBox.ifBlank { excelCellRef(excelSelection.activeRow, excelSelection.activeCol) },
            selectionRef = excelRangeRef(
                excelSelection.startRow,
                excelSelection.startCol,
                excelSelection.endRow,
                excelSelection.endCol
            ),
            cellFormat = excelFormatState,
            sheetView = excelViewport?.sheetView ?: ExcelSheetView(),
            colorChoices = excelColorChoices,
            onDismiss = { excelToolsSection = null },
            onRunCommand = onExcelCommand,
            onSaveAsFormat = onSaveAsFormat,
            onExportPdfFitToPage = onExcelExportPdfFitToPage,
            onShare = onShare,
            onRefresh = onRefresh,
            onOpenFunctionPicker = { excelShowFunctionPicker = true },
            onOpenFindReplace = { excelShowFindReplace = true }
        )
        }
    }

    excelFilterDialog?.let { (colLabel, colIdx, values) ->
        SpreadsheetColumnFilterDialog(
            columnLabel = colLabel,
            columnIndex = colIdx,
            values = values,
            onSortAscending = { onExcelSortColumn(colIdx, true) },
            onSortDescending = { onExcelSortColumn(colIdx, false) },
            onApplyFilter = { selected, includeBlanks ->
                onExcelApplyFilter(colIdx, selected, includeBlanks)
            },
            onClearFilter = onExcelClearFilter,
            onDismiss = onExcelDismissFilter
        )
    }

    if (excelShowFunctionPicker) {
        SpreadsheetFunctionPickerDialog(
            functions = excelFunctions,
            onSelectFunction = { fn ->
                excelFormulaInput = "=${fn.name}("
                excelShowFunctionPicker = false
                runCatching { formulaFocusRequester.requestFocus() }.let {}
            },
            onQuickAutoSum = { fn ->
                excelShowFunctionPicker = false
                onExcelCommand("formulas.autoSum", JSONObject().put("function", fn).toString())
            },
            onSearchQueryChange = onExcelSearchFunctions,
            onDismiss = { excelShowFunctionPicker = false }
        )
    }

    if (pptxShowToolsSheet && document.format == "presentation") {
        CompositionLocalProvider(LocalGlassBackdrop provides viewerBackdrop) {
        PresentationToolsBottomSheet(
            slides = richSlides,
            currentSlideIndex = currentVisiblePage,
            isSpeaking = isSpeaking,
            onDismiss = { pptxShowToolsSheet = false },
            onJumpToSlide = { idx ->
                scope.launch { pageListState.animateScrollToItem(idx) }
            },
            onStartPresent = { pptxFullscreen = true },
            onSearchInDeck = { showSearchBar = true },
            onToggleReadAloud = { onToggleReadAloud(currentVisiblePage + 1) },
            onExportPdf = { onSaveAsFormat("pdf") },
            onSaveCopyPptx = { onSaveAsFormat("pptx") },
            onShare = onShare,
            onRefresh = onRefresh
        )
        }
    }

    if (pptxFullscreen && document.format == "presentation") {
        PresentationFullscreenOverlay(
            slides = richSlides,
            initialSlideIndex = currentVisiblePage,
            onDismiss = { pptxFullscreen = false }
        )
    }
}

@Composable
private fun PdfFormFillerDialog(
    widgets: List<PdfFormWidget>,
    onSubmit: (Map<String, Any>) -> Unit,
    onDismiss: () -> Unit
) {
    val groupedFields = remember(widgets) {
        widgets.groupBy { it.field }.entries.map { (field, items) ->
            field to items
        }.filter { (_, items) ->
            val kind = items.first().kind.lowercase(Locale.ROOT)
            kind != "button" && kind != "signature"
        }
    }
    val textValues = remember(groupedFields) {
        mutableStateMapOf<String, String>().apply {
            groupedFields.forEach { (field, items) ->
                val first = items.first()
                val kind = first.kind.lowercase(Locale.ROOT)
                if (kind == "radio") {
                    val active = items.firstOrNull { it.on }?.exportValue
                        ?: first.value.takeIf { it.isNotBlank() }
                        ?: ""
                    put(field, active)
                } else {
                    put(field, first.value)
                }
            }
        }
    }
    val boolValues = remember(groupedFields) {
        mutableStateMapOf<String, Boolean>().apply {
            groupedFields.forEach { (field, items) ->
                put(field, items.first().on)
            }
        }
    }
    val multiValues = remember(groupedFields) {
        mutableStateMapOf<String, Set<String>>().apply {
            groupedFields.forEach { (field, items) ->
                val first = items.first()
                if (first.multiSelect) {
                    val initSet = first.value.split(',').map { it.trim() }.filter { it.isNotEmpty() }.toSet()
                    put(field, initSet)
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = { Text("Fill PDF form fields", style = MaterialTheme.typography.titleLarge) },
        text = {
            if (groupedFields.isEmpty()) {
                Text(
                    "No fillable form fields found in this document.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DocoraColors.TextSecondary
                )
            } else {
                LazyColumn(
                    modifier = Modifier.heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(groupedFields, key = { it.first }) { (field, items) ->
                        val w = items.first()
                        val kind = w.kind.lowercase(Locale.ROOT)
                        when {
                            kind.contains("check") -> {
                                val checked = boolValues[field] ?: w.on
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(DocoraColors.SurfaceTinted)
                                        .clickable(enabled = !w.readOnly) { boolValues[field] = !checked }
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        enabled = !w.readOnly,
                                        onCheckedChange = { boolValues[field] = it }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(field, style = MaterialTheme.typography.bodyMedium)
                                        Text("Page ${w.page + 1}", style = MaterialTheme.typography.bodySmall, color = DocoraColors.TextSecondary)
                                    }
                                }
                            }
                            kind == "radio" -> {
                                val radioOptions = items.flatMap { item ->
                                    if (item.options.isNotEmpty()) item.options.map { it.exportValue.ifBlank { it.label } to it.label.ifBlank { it.exportValue } }
                                    else listOf(item.exportValue.ifBlank { "On" } to item.exportValue.ifBlank { "Option" })
                                }.distinctBy { it.first }
                                val selected = textValues[field].orEmpty()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("$field (Page ${w.page + 1})", style = MaterialTheme.typography.labelMedium, color = DocoraColors.Primary)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        radioOptions.forEach { (optVal, optLabel) ->
                                            FilterChip(
                                                selected = selected == optVal,
                                                enabled = !w.readOnly,
                                                onClick = { textValues[field] = if (selected == optVal) "" else optVal },
                                                label = { Text(optLabel) }
                                            )
                                        }
                                    }
                                }
                            }
                            w.multiSelect && w.options.isNotEmpty() -> {
                                val selectedSet = multiValues[field].orEmpty()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("$field (Page ${w.page + 1})", style = MaterialTheme.typography.labelMedium, color = DocoraColors.Primary)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        w.options.forEach { opt ->
                                            val optVal = opt.exportValue.ifBlank { opt.label }
                                            val isSel = optVal in selectedSet
                                            FilterChip(
                                                selected = isSel,
                                                enabled = !w.readOnly,
                                                onClick = {
                                                    multiValues[field] = if (isSel) selectedSet - optVal else selectedSet + optVal
                                                },
                                                label = { Text(opt.label.ifBlank { optVal }) }
                                            )
                                        }
                                    }
                                }
                            }
                            w.options.isNotEmpty() -> {
                                val selected = textValues[field].orEmpty()
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("$field (Page ${w.page + 1})", style = MaterialTheme.typography.labelMedium, color = DocoraColors.Primary)
                                    Row(
                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        w.options.forEach { opt ->
                                            val optVal = opt.exportValue.ifBlank { opt.label }
                                            FilterChip(
                                                selected = selected == optVal,
                                                enabled = !w.readOnly,
                                                onClick = { textValues[field] = optVal },
                                                label = { Text(opt.label.ifBlank { optVal }) }
                                            )
                                        }
                                    }
                                }
                            }
                            else -> {
                                if (w.password) {
                                    val passwordState = rememberTextFieldState(textValues[field].orEmpty())
                                    LaunchedEffect(passwordState.text) {
                                        val next = passwordState.text.toString()
                                        val max = w.maxLength
                                        val clamped = if (max != null && max > 0) next.take(max) else next
                                        if (clamped != next) {
                                            passwordState.edit { replace(0, length, clamped) }
                                        }
                                        textValues[field] = clamped
                                    }
                                    OutlinedSecureTextField(
                                        state = passwordState,
                                        enabled = !w.readOnly,
                                        label = { Text("$field (p.${w.page + 1})") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                } else {
                                    OutlinedTextField(
                                        value = textValues[field].orEmpty(),
                                        onValueChange = { next ->
                                            val max = w.maxLength
                                            textValues[field] = if (max != null && max > 0) next.take(max) else next
                                        },
                                        enabled = !w.readOnly,
                                        label = { Text("$field (p.${w.page + 1})") },
                                        singleLine = !w.multiline,
                                        minLines = if (w.multiline) 2 else 1,
                                        maxLines = 4,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (groupedFields.isNotEmpty()) {
                TextButton(onClick = {
                    val result = linkedMapOf<String, Any>()
                    groupedFields.forEach { (field, items) ->
                        val w = items.first()
                        val kind = w.kind.lowercase(Locale.ROOT)
                        when {
                            kind.contains("check") -> result[field] = boolValues[field] ?: w.on
                            kind == "radio" -> {
                                val v = textValues[field].orEmpty()
                                if (v.isNotEmpty()) result[field] = v
                            }
                            w.multiSelect && w.options.isNotEmpty() -> {
                                result[field] = multiValues[field].orEmpty().toList()
                            }
                            else -> result[field] = textValues[field].orEmpty()
                        }
                    }
                    onSubmit(result)
                    onDismiss()
                }) { Text("Apply") }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun ArtefactTopPillBar(
    title: String,
    subtitle: String,
    showSearch: Boolean,
    onBack: () -> Unit,
    onSearch: () -> Unit,
    onShare: () -> Unit,
    onSaveCopy: () -> Unit,
    onRefresh: () -> Unit
) {
    var moreExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .docoraGlassSurface(
                    shape = CircleShape,
                    tint = DocoraViewerPillTint,
                    interactive = true,
                    clear = false,
                    dimmed = 0f,
                    forceDark = true,
                    blurRadius = 12.dp,
                    fallbackBackground = ViewerSurface,
                    fallbackBorder = BorderStroke(1.dp, ViewerBorder)
                )
                .clickable(onClick = onBack)
                .semantics { contentDescription = "Back" },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .docoraGlassSurface(
                    shape = RoundedCornerShape(28.dp),
                    tint = DocoraViewerPillTint,
                    clear = false,
                    dimmed = 0f,
                    forceDark = true,
                    blurRadius = 12.dp,
                    fallbackBackground = ViewerSurface,
                    fallbackBorder = BorderStroke(1.dp, ViewerBorder)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                val compactBadge = Regex("(?:Page|Slide)\\s+(\\d+)\\s+of\\s+(\\d+)")
                    .matchEntire(subtitle)
                    ?.let { "${it.groupValues[1]} / ${it.groupValues[2]}" }
                    ?: subtitle
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.22f))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = compactBadge,
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        Box(
            modifier = Modifier.docoraGlassSurface(
                shape = RoundedCornerShape(28.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = ViewerSurface,
                fallbackBorder = BorderStroke(1.dp, ViewerBorder)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (showSearch) {
                    IconButton(
                        onClick = onSearch,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = "Search",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Box {
                    IconButton(
                        onClick = { moreExpanded = true },
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MoreHoriz,
                            contentDescription = "More",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = moreExpanded,
                        onDismissRequest = { moreExpanded = false },
                        shape = docoraMenuShape(),
                        containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
                        border = docoraMenuBorder()
                    ) {
                        val itemColor = if (LocalLiquidGlassEnabled.current) Color.White else DocoraColors.TextPrimary
                        DropdownMenuItem(
                            text = { Text("Share", color = itemColor) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Share, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                moreExpanded = false
                                onShare()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Save copy", color = itemColor) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Save, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                moreExpanded = false
                                onSaveCopy()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Refresh", color = itemColor) },
                            leadingIcon = {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = itemColor, modifier = Modifier.size(18.dp))
                            },
                            onClick = {
                                moreExpanded = false
                                onRefresh()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewerSearchTopBar(
    query: String,
    matchSummary: String?,
    canStepMatches: Boolean,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit,
    onPrevMatch: () -> Unit,
    onNextMatch: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(28.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = ViewerSurface,
                fallbackBorder = BorderStroke(1.dp, ViewerBorder)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Search,
                contentDescription = null,
                tint = ViewerMutedText,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            val queryState = remember(query) { TextFieldState(query) }
            LaunchedEffect(queryState.text) {
                val next = queryState.text.toString()
                if (next != query) onQueryChange(next)
            }
            BasicTextField(
                state = queryState,
                lineLimits = TextFieldLineLimits.SingleLine,
                textStyle = TextStyle(color = Color.White, fontSize = 15.sp),
                cursorBrush = SolidColor(Color.White),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                onKeyboardAction = { onSearch() },
                modifier = Modifier.weight(1f),
                decorator = { inner ->
                    if (queryState.text.isEmpty()) {
                        Text("Search document…", color = ViewerMutedText, fontSize = 15.sp)
                    }
                    inner()
                }
            )
            if (matchSummary != null) {
                Text(
                    text = matchSummary,
                    color = ViewerMutedText,
                    fontSize = 11.sp,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
            if (canStepMatches) {
                IconButton(onClick = onPrevMatch, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous match", tint = Color.White)
                }
                IconButton(onClick = onNextMatch, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next match", tint = Color.White)
                }
            } else {
                IconButton(onClick = onSearch, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Search, contentDescription = "Find", tint = Color.White)
                }
            }
            IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close search",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
private fun PdfActiveToolTopBar(
    toolTitle: String,
    onDone: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onDone,
            shape = RoundedCornerShape(24.dp),
            color = DocoraColors.Primary,
            border = if (LocalLiquidGlassEnabled.current) null else BorderStroke(1.dp, ViewerBorder),
            modifier = Modifier.height(44.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Rounded.Check, contentDescription = "Done", tint = Color.White, modifier = Modifier.size(18.dp))
                Text("Done", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(
            modifier = Modifier
                .weight(1f)
                .height(44.dp)
                .docoraGlassSurface(
                    shape = RoundedCornerShape(24.dp),
                    tint = DocoraViewerPillTint,
                    clear = false,
                    dimmed = 0f,
                    forceDark = true,
                    blurRadius = 12.dp,
                    fallbackBackground = ViewerSurface,
                    fallbackBorder = BorderStroke(1.dp, ViewerBorder)
                )
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(toolTitle, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            }
        }
        Box(
            modifier = Modifier.docoraGlassSurface(
                shape = RoundedCornerShape(24.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = ViewerSurface,
                fallbackBorder = BorderStroke(1.dp, ViewerBorder)
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onUndo, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = "Undo", tint = Color.White, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onRedo, modifier = Modifier.size(44.dp)) {
                    Icon(Icons.AutoMirrored.Rounded.Redo, contentDescription = "Redo", tint = Color.White, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
private fun PdfActiveToolSubBar(
    mode: PdfToolMode,
    markupKind: MarkupKind,
    commentPlaceKind: CommentPlaceKind,
    drawColorHex: String,
    drawWidthPt: Float,
    hasInk: Boolean,
    onSelectMarkup: (MarkupKind) -> Unit,
    onSelectCommentPlace: (CommentPlaceKind) -> Unit,
    onOpenCommentsList: () -> Unit,
    onSelectDrawColor: (String) -> Unit,
    onSelectDrawWidth: (Float) -> Unit,
    onUndoInk: () -> Unit,
    onClearInk: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(26.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = ViewerSurface,
                fallbackBorder = BorderStroke(1.dp, ViewerBorder)
            )
    ) {
        when (mode) {
            PdfToolMode.EDIT_TEXT -> {
                Text(
                    text = "Tap a paragraph to edit text, or tap anywhere else to insert text",
                    color = Color.White,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                )
            }
            PdfToolMode.COMMENT -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (commentPlaceKind == CommentPlaceKind.STAMP) "Tap anywhere on a page to place Approved stamp"
                        else "Tap anywhere on a page to place ${commentPlaceKind.label.lowercase()}",
                        color = ViewerMutedText,
                        fontSize = 11.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        CommentPlaceKind.entries.forEach { kind ->
                            val selected = kind == commentPlaceKind
                            Surface(
                                onClick = { onSelectCommentPlace(kind) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) SheetTabSelectedBg else Color.Transparent
                            ) {
                                Text(
                                    text = kind.label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = onOpenCommentsList,
                            shape = RoundedCornerShape(16.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                text = "List",
                                color = SheetSelectedColor,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            PdfToolMode.HIGHLIGHT -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Drag your finger across text on the page to ${markupKind.label.lowercase()}",
                        color = ViewerMutedText,
                        fontSize = 11.sp
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        MarkupKind.entries.forEach { kind ->
                            val selected = kind == markupKind
                            Surface(
                                onClick = { onSelectMarkup(kind) },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) SheetTabSelectedBg else Color.Transparent
                            ) {
                                Text(
                                    text = kind.label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
            PdfToolMode.DRAW -> {
                val colors = listOf(
                    "#E53935" to Color(0xFFE53935),
                    "#1E88E5" to Color(0xFF1E88E5),
                    "#2E9E5B" to Color(0xFF2E9E5B),
                    "#111111" to Color(0xFF111111)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        colors.forEach { (hex, c) ->
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(if (drawColorHex == hex) 2.dp else 1.dp, Color.White, CircleShape)
                                    .clickable { onSelectDrawColor(hex) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
                        listOf(2f, 4f, 7f).forEach { w ->
                            Surface(
                                onClick = { onSelectDrawWidth(w) },
                                shape = CircleShape,
                                color = if (drawWidthPt == w) SheetTabSelectedBg else Color.Transparent
                            ) {
                                Text(
                                    text = "${w.toInt()}pt",
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = onUndoInk,
                            enabled = hasInk,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                text = "Undo",
                                color = if (hasInk) Color.White else ViewerMutedText,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            )
                        }
                        Surface(
                            onClick = onClearInk,
                            enabled = hasInk,
                            shape = RoundedCornerShape(14.dp),
                            color = Color.Transparent
                        ) {
                            Text(
                                text = "Clear",
                                color = if (hasInk) Color(0xFFFF8A80) else ViewerMutedText,
                                fontSize = 12.sp,
                                maxLines = 1,
                                softWrap = false,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }
            PdfToolMode.NONE -> Unit
        }
    }
}

@Composable
private fun PdfBottomDock(
    busy: Boolean,
    onEditPdf: () -> Unit,
    onComment: () -> Unit,
    onHighlight: () -> Unit,
    onDraw: () -> Unit,
    onMore: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(30.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = ViewerSurface,
                fallbackBorder = BorderStroke(1.dp, ViewerBorder)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DockToolButton(Icons.Rounded.EditNote, "Edit PDF", !busy, onEditPdf)
            DockToolButton(Icons.Outlined.ChatBubbleOutline, "Comment", !busy, onComment)
            DockToolButton(Icons.Rounded.BorderColor, "Highlight", !busy, onHighlight)
            DockToolButton(Icons.Rounded.Brush, "Draw", !busy, onDraw)
            DockToolButton(Icons.Rounded.Apps, "More", !busy, onMore)
        }
    }
}

@Composable
private fun PageThumbnailStrip(
    pageCount: Int,
    renderVersion: Int,
    renderPage: suspend (Int) -> Bitmap?,
    onSelectPage: (Int) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = docoraViewerGlassColor(ViewerSurface),
        border = docoraViewerGlassBorder(ViewerBorder)
    ) {
        LazyRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            itemsIndexed(List(pageCount.coerceAtLeast(0)) { it }) { index, _ ->
                var bitmap by remember(index, renderVersion) { mutableStateOf<Bitmap?>(null) }
                LaunchedEffect(index, renderVersion) {
                    bitmap = renderPage(index)
                }
                Column(
                    modifier = Modifier
                        .width(54.dp)
                        .clickable { onSelectPage(index) },
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    bitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = "Page ${index + 1}",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(68.dp)
                        )
                    } ?: Box(
                        Modifier
                            .fillMaxWidth()
                            .height(68.dp)
                            .background(SheetHeaderBg)
                    )
                    Text("${index + 1}", color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
private fun DockToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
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
            tint = if (enabled) Color.White else Color(0xFF6F7582),
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = if (enabled) Color.White else Color(0xFF6F7582),
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

internal const val MIN_PDF_ZOOM = 1f
internal const val MAX_PDF_ZOOM = 4f
internal const val ZOOM_ACTIVE_THRESHOLD = 1.02f
internal const val MAX_PDF_RENDER_SCALE = 3.0f
internal const val MAX_PDF_BITMAP_PIXELS = 12_000_000f
internal const val MAX_PDF_BITMAP_EDGE = 4096f

internal fun clampRenderScaleForPage(
    requestedScale: Float,
    pageWidthPt: Float,
    pageHeightPt: Float
): Float {
    val w = pageWidthPt.coerceAtLeast(1f)
    val h = pageHeightPt.coerceAtLeast(1f)
    val edgeCap = MAX_PDF_BITMAP_EDGE / maxOf(w, h)
    val areaCap = sqrt(MAX_PDF_BITMAP_PIXELS / (w * h))
    return requestedScale.coerceAtMost(minOf(edgeCap, areaCap)).coerceAtLeast(0.25f)
}

internal fun clampPdfPan(
    x: Float,
    y: Float,
    zoom: Float,
    width: Int,
    height: Int
): Pair<Float, Float> {
    if (zoom <= ZOOM_ACTIVE_THRESHOLD) return 0f to 0f
    val maxX = ((zoom - 1f) * width / 2f).coerceAtLeast(0f)
    val maxY = ((zoom - 1f) * height / 2f).coerceAtLeast(0f)
    return x.coerceIn(-maxX, maxX) to y.coerceIn(-maxY, maxY)
}

internal fun targetRenderScaleForZoom(zoom: Float): Float =
    (1.5f * zoom).coerceIn(1.5f, MAX_PDF_RENDER_SCALE)

internal fun shouldRerenderPage(
    currentVersion: Int,
    currentScale: Float,
    targetVersion: Int,
    targetScale: Float
): Boolean = currentVersion != targetVersion || abs(targetScale - currentScale) > 0.35f

internal fun consumePanTowardZero(dy: Float, panY: Float): Pair<Float, Float> = when {
    panY > 0f && dy < 0f -> {
        val used = (-dy).coerceAtMost(panY)
        (panY - used) to (dy + used)
    }
    panY < 0f && dy > 0f -> {
        val used = dy.coerceAtMost(-panY)
        (panY + used) to (dy - used)
    }
    else -> panY to dy
}

@Composable
internal fun ContinuousPageReader(
    pageCount: Int,
    renderVersion: Int,
    listState: LazyListState,
    renderPage: suspend (Int, Float) -> Bitmap?,
    isWord: Boolean,
    wordEditMode: Boolean,
    wordSelectionState: WordSelectionState,
    wordFindState: WordFindState,
    onWordTapPage: (Int, Float, Float) -> Unit,
    onWordDoubleTapPage: (Int, Float, Float) -> Unit,
    onWordLongPressPage: (Int, Float, Float) -> Unit,
    onWordDragSelectionHandle: (String, Int, Float, Float) -> Unit,
    pdfToolMode: PdfToolMode,
    pageSizes: List<PdfPageSize>,
    pdfParagraphs: Map<Int, List<PdfParagraph>>,
    drawColorHex: String,
    drawWidthPt: Float,
    inkStrokesByPage: Map<Int, List<List<Offset>>>,
    onToggleChrome: () -> Unit,
    onTapPageInEdit: (Int, Float, Float) -> Unit,
    onTapPageInComment: (Int, Float, Float) -> Unit,
    onSelectDrag: suspend (Int, Float, Float, Float, Float) -> Pair<String, List<Float>>?,
    onCommitSelection: (Int, String, List<Float>) -> Unit,
    onAddInkStroke: (Int, List<Offset>) -> Unit
) {
    val pageBitmaps = remember { mutableStateMapOf<Int, Triple<Int, Float, Bitmap?>>() }
    val zoomAnim = remember { Animatable(MIN_PDF_ZOOM) }
    var settledZoom by remember { mutableFloatStateOf(MIN_PDF_ZOOM) }
    var isPinching by remember { mutableStateOf(false) }
    var settledRenderScale by remember { mutableFloatStateOf(1.5f) }
    var panX by remember { mutableFloatStateOf(0f) }
    var panY by remember { mutableFloatStateOf(0f) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }
    val scope = rememberCoroutineScope()
    var flingJob by remember { mutableStateOf<Job?>(null) }
    val isZoomed by remember { derivedStateOf { zoomAnim.value > ZOOM_ACTIVE_THRESHOLD } }

    var activeSelectionPage by remember(pdfToolMode) { mutableStateOf<Int?>(null) }
    var activeSelectionRects by remember(pdfToolMode) { mutableStateOf<List<Float>>(emptyList()) }
    var activeInkPage by remember(pdfToolMode) { mutableStateOf<Int?>(null) }
    var activeInkStroke by remember(pdfToolMode) { mutableStateOf<List<Offset>>(emptyList()) }

    LaunchedEffect(settledZoom, isPinching) {
        if (!isPinching) {
            delay(180)
            val desired = targetRenderScaleForZoom(settledZoom)
            if (abs(desired - settledRenderScale) > 0.35f) {
                settledRenderScale = desired
            }
        }
    }

    fun clampPan(x: Float, y: Float, z: Float): Pair<Float, Float> =
        clampPdfPan(x, y, z, containerSize.width, containerSize.height)

    fun applyZoomedVerticalDrag(dy: Float, z: Float) {
        if (dy == 0f || z <= ZOOM_ACTIVE_THRESHOLD) return
        val maxY = ((z - 1f) * containerSize.height / 2f).coerceAtLeast(0f)
        val (afterCenterPan, remainingDy) = consumePanTowardZero(dy, panY)
        val consumedList = if (remainingDy != 0f) {
            listState.dispatchRawDelta(-remainingDy / z)
        } else {
            0f
        }
        val leftoverScreenDy = remainingDy + consumedList * z
        panY = (afterCenterPan + leftoverScreenDy).coerceIn(-maxY, maxY)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .onSizeChanged { containerSize = it }
            .pointerInput(pdfToolMode, isWord, wordEditMode) {
                if (pdfToolMode == PdfToolMode.NONE && (!isWord || !wordEditMode)) {
                    detectTapGestures(
                        onTap = { onToggleChrome() },
                        onDoubleTap = { tapOffset ->
                            flingJob?.cancel()
                            isPinching = false
                            val current = zoomAnim.value
                            val target = if (current > 1.2f) MIN_PDF_ZOOM else 2.2f
                            val (targetPanX, targetPanY) = if (target <= ZOOM_ACTIVE_THRESHOLD) {
                                0f to 0f
                            } else {
                                clampPan(
                                    (containerSize.width / 2f - tapOffset.x) * (target - 1f),
                                    (containerSize.height / 2f - tapOffset.y) * (target - 1f),
                                    target
                                )
                            }
                            settledZoom = target
                            scope.launch {
                                val startX = panX
                                val startY = panY
                                val startZ = current
                                zoomAnim.animateTo(
                                    targetValue = target,
                                    animationSpec = spring(stiffness = Spring.StiffnessMediumLow)
                                ) {
                                    val fraction = if (target == startZ) 1f else (value - startZ) / (target - startZ)
                                    val (cx, cy) = clampPan(
                                        startX + (targetPanX - startX) * fraction,
                                        startY + (targetPanY - startY) * fraction,
                                        value
                                    )
                                    panX = cx
                                    panY = cy
                                }
                            }
                        }
                    )
                }
            }
            .pointerInput(pdfToolMode) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    flingJob?.cancel()
                    val velocityTracker = VelocityTracker()
                    var didDragZoomed = false
                    var didPinch = false
                    do {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.count { it.pressed }
                        if (pressed >= 2) {
                            isPinching = true
                            didPinch = true
                            val zoomChange = event.calculateZoom()
                            val panChange = event.calculatePan()
                            val newZoom = (zoomAnim.value * zoomChange).coerceIn(MIN_PDF_ZOOM, MAX_PDF_ZOOM)
                            val (clampedX, clampedY) = clampPan(panX + panChange.x, panY + panChange.y, newZoom)
                            scope.launch { zoomAnim.snapTo(newZoom) }
                            panX = clampedX
                            panY = clampedY
                            event.changes.forEach { it.consume() }
                        } else if (pdfToolMode == PdfToolMode.NONE && pressed == 1 && zoomAnim.value > ZOOM_ACTIVE_THRESHOLD) {
                            isPinching = false
                            val panChange = event.calculatePan()
                            if (panChange != Offset.Zero) {
                                didDragZoomed = true
                                val primary = event.changes.firstOrNull { it.pressed }
                                if (primary != null) {
                                    velocityTracker.addPosition(primary.uptimeMillis, primary.position)
                                }
                                val curZoom = zoomAnim.value
                                val (clampedX, _) = clampPan(panX + panChange.x, panY, curZoom)
                                panX = clampedX
                                applyZoomedVerticalDrag(panChange.y, curZoom)
                                event.changes.forEach { it.consume() }
                            }
                        } else {
                            isPinching = false
                        }
                    } while (event.changes.any { it.pressed })
                    isPinching = false
                    if (didPinch) {
                        settledZoom = zoomAnim.value
                    }
                    if (didDragZoomed && pdfToolMode == PdfToolMode.NONE && zoomAnim.value > ZOOM_ACTIVE_THRESHOLD) {
                        val vy = velocityTracker.calculateVelocity().y
                        if (abs(vy) > 120f) {
                            val z = zoomAnim.value
                            val decay = exponentialDecay<Float>(frictionMultiplier = 1.1f)
                            flingJob = scope.launch {
                                var prev = 0f
                                AnimationState(initialValue = 0f, initialVelocity = vy)
                                    .animateDecay(decay) {
                                        val delta = value - prev
                                        prev = value
                                        applyZoomedVerticalDrag(delta, z)
                                    }
                            }
                        }
                    }
                }
            }
    ) {
        LazyColumn(
            state = listState,
            userScrollEnabled = pdfToolMode == PdfToolMode.NONE && !isZoomed,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    val z = zoomAnim.value
                    scaleX = z
                    scaleY = z
                    translationX = panX
                    translationY = panY
                },
            contentPadding = PaddingValues(top = 78.dp, bottom = 112.dp, start = 4.dp, end = 4.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(pageCount) { pageIndex ->
                val pagePt = pageSizes.getOrNull(pageIndex) ?: PdfPageSize(612f, 792f, 0)
                val targetScale = clampRenderScaleForPage(settledRenderScale, pagePt.width, pagePt.height)
                LaunchedEffect(pageIndex, renderVersion, targetScale) {
                    val existing = pageBitmaps[pageIndex]
                    if (existing == null || shouldRerenderPage(existing.first, existing.second, renderVersion, targetScale)) {
                        val bmp = renderPage(pageIndex, targetScale)
                        if (bmp != null) {
                            pageBitmaps[pageIndex] = Triple(renderVersion, targetScale, bmp)
                        } else if (existing == null) {
                            pageBitmaps[pageIndex] = Triple(renderVersion, targetScale, null)
                        }
                    }
                }

                val entry = pageBitmaps[pageIndex]
                val bmp = entry?.third
                var pageBoxPx by remember { mutableStateOf(IntSize.Zero) }

                fun pxToPt(px: Offset): Offset {
                    val w = pageBoxPx.width.coerceAtLeast(1)
                    val h = pageBoxPx.height.coerceAtLeast(1)
                    return Offset(
                        x = (px.x / w) * pagePt.width,
                        y = (px.y / h) * pagePt.height
                    )
                }

                Surface(
                    shape = RoundedCornerShape(4.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    if (bmp != null) {
                        val aspect = (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.4f, 2.5f)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(aspect)
                                .onSizeChanged { pageBoxPx = it }
                                .pointerInput(pdfToolMode, pagePt) {
                                    if (pdfToolMode == PdfToolMode.EDIT_TEXT || pdfToolMode == PdfToolMode.COMMENT) {
                                        detectTapGestures { pos ->
                                            val pt = pxToPt(pos)
                                            if (pdfToolMode == PdfToolMode.EDIT_TEXT) {
                                                onTapPageInEdit(pageIndex, pt.x, pt.y)
                                            } else {
                                                onTapPageInComment(pageIndex, pt.x, pt.y)
                                            }
                                        }
                                    }
                                }
                                .pointerInput(pdfToolMode, pagePt) {
                                    if (pdfToolMode == PdfToolMode.HIGHLIGHT || pdfToolMode == PdfToolMode.DRAW) {
                                        awaitEachGesture {
                                            val down = awaitFirstDown(requireUnconsumed = false)
                                            if (pdfToolMode == PdfToolMode.HIGHLIGHT) {
                                                val startPt = pxToPt(down.position)
                                                activeSelectionPage = pageIndex
                                                activeSelectionRects = emptyList()
                                                var lastPt = startPt
                                                var dragJob: kotlinx.coroutines.Job? = null
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val pressed = event.changes.filter { it.pressed }
                                                    if (pressed.size > 1) {
                                                        dragJob?.cancel()
                                                        activeSelectionRects = emptyList()
                                                        break
                                                    }
                                                    val change = pressed.firstOrNull() ?: break
                                                    change.consume()
                                                    lastPt = pxToPt(change.position)
                                                    if (dragJob == null || !dragJob.isActive) {
                                                        val curEnd = lastPt
                                                        dragJob = scope.launch {
                                                            val res = onSelectDrag(pageIndex, startPt.x, startPt.y, curEnd.x, curEnd.y)
                                                            if (res != null) {
                                                                activeSelectionRects = res.second
                                                            }
                                                        }
                                                    }
                                                }
                                                dragJob?.cancel()
                                                val endSnapshot = lastPt
                                                scope.launch {
                                                    val final = onSelectDrag(pageIndex, startPt.x, startPt.y, endSnapshot.x, endSnapshot.y)
                                                    if (final != null && final.second.isNotEmpty()) {
                                                        onCommitSelection(pageIndex, final.first, final.second)
                                                    }
                                                    activeSelectionPage = null
                                                    activeSelectionRects = emptyList()
                                                }
                                            } else {
                                                val firstPt = pxToPt(down.position)
                                                activeInkPage = pageIndex
                                                activeInkStroke = listOf(firstPt)
                                                while (true) {
                                                    val event = awaitPointerEvent()
                                                    val pressed = event.changes.filter { it.pressed }
                                                    if (pressed.size > 1) {
                                                        activeInkStroke = emptyList()
                                                        break
                                                    }
                                                    val change = pressed.firstOrNull() ?: break
                                                    change.consume()
                                                    activeInkStroke = activeInkStroke + pxToPt(change.position)
                                                }
                                                if (activeInkStroke.size >= 2) {
                                                    onAddInkStroke(pageIndex, activeInkStroke)
                                                }
                                                activeInkPage = null
                                                activeInkStroke = emptyList()
                                            }
                                        }
                                    }
                                }
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Document page ${pageIndex + 1}",
                                contentScale = ContentScale.FillWidth,
                                modifier = Modifier.fillMaxSize()
                            )

                            if (isWord) {
                                WordInteractivePageOverlay(
                                    pageIndex = pageIndex,
                                    pageWidthPt = pagePt.width,
                                    pageHeightPt = pagePt.height,
                                    selectionState = wordSelectionState,
                                    findState = wordFindState,
                                    interactive = wordEditMode,
                                    modifier = Modifier.fillMaxSize(),
                                    onTapPage = onWordTapPage,
                                    onDoubleTapPage = onWordDoubleTapPage,
                                    onLongPressPage = onWordLongPressPage,
                                    onDragSelectionHandle = onWordDragSelectionHandle
                                )
                            }

                            if (pdfToolMode != PdfToolMode.NONE) {
                                Canvas(modifier = Modifier.fillMaxSize()) {
                                    val sx = size.width / pagePt.width.coerceAtLeast(1f)
                                    val sy = size.height / pagePt.height.coerceAtLeast(1f)

                                    if (pdfToolMode == PdfToolMode.EDIT_TEXT) {
                                        pdfParagraphs[pageIndex + 1].orEmpty().forEach { p ->
                                            drawRect(
                                                color = Color(0x333B82F6),
                                                topLeft = Offset(p.left * sx, p.top * sy),
                                                size = Size((p.right - p.left) * sx, (p.bottom - p.top) * sy)
                                            )
                                            drawRect(
                                                color = Color(0xAA2563EB),
                                                topLeft = Offset(p.left * sx, p.top * sy),
                                                size = Size((p.right - p.left) * sx, (p.bottom - p.top) * sy),
                                                style = Stroke(
                                                    width = 2f,
                                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f), 0f)
                                                )
                                            )
                                        }
                                    }

                                    if (pdfToolMode == PdfToolMode.HIGHLIGHT && activeSelectionPage == pageIndex) {
                                        var i = 0
                                        while (i + 3 < activeSelectionRects.size) {
                                            val x0 = activeSelectionRects[i] * sx
                                            val y0 = activeSelectionRects[i + 1] * sy
                                            val x1 = activeSelectionRects[i + 2] * sx
                                            val y1 = activeSelectionRects[i + 3] * sy
                                            drawRect(
                                                color = Color(0x66FFEB3B),
                                                topLeft = Offset(x0, y0),
                                                size = Size((x1 - x0).coerceAtLeast(2f), (y1 - y0).coerceAtLeast(2f))
                                            )
                                            i += 4
                                        }
                                    }

                                    if (pdfToolMode == PdfToolMode.DRAW) {
                                        val inkColor = parseHexColorOrNull(drawColorHex) ?: Color(0xFFE53935)
                                        val strokeWidthPx = drawWidthPt * sx
                                        fun paintPts(pts: List<Offset>) {
                                            if (pts.size < 2) return
                                            val path = Path().apply {
                                                moveTo(pts[0].x * sx, pts[0].y * sy)
                                                for (k in 1 until pts.size) lineTo(pts[k].x * sx, pts[k].y * sy)
                                            }
                                            drawPath(
                                                path = path,
                                                color = inkColor,
                                                style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                            )
                                        }
                                        inkStrokesByPage[pageIndex].orEmpty().forEach(::paintPts)
                                        if (activeInkPage == pageIndex) {
                                            paintPts(activeInkStroke)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(460.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            if (entry == null) {
                                CircularProgressIndicator(
                                    color = DocoraColors.Primary,
                                    modifier = Modifier.size(28.dp)
                                )
                            } else {
                                Text(
                                    text = "Unable to render page ${pageIndex + 1}",
                                    color = DocoraColors.TextSecondary,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun parseHexColorOrNull(hex: String?): Color? {
    if (hex.isNullOrBlank()) return null
    return runCatching {
        val cleaned = hex.trim()
        val normalized = if (cleaned.startsWith("#")) cleaned else "#$cleaned"
        Color(android.graphics.Color.parseColor(normalized))
    }.getOrNull()
}
