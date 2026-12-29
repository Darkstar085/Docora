package com.sipun.docora

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.provider.OpenableColumns
import android.provider.Settings
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sipun.docora.data.AppReleaseInfo
import com.sipun.docora.data.AppTheme
import com.sipun.docora.data.AppUpdater
import com.sipun.docora.data.DocoraRepository
import com.sipun.docora.data.FilesPreferences
import com.sipun.docora.data.PptxSlideDetail
import com.sipun.docora.data.ThemePreferences
import com.sipun.docora.data.ThemeState
import com.sipun.docora.data.UpdateCheckResult
import com.sipun.docora.engine.DocoraException
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.engine.RenderedPage
import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.DocTab
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.OpenDocument
import com.sipun.docora.model.PdfBookmarkItem
import com.sipun.docora.model.PdfCommentItem
import com.sipun.docora.model.PdfFormOption
import com.sipun.docora.model.PdfFormWidget
import com.sipun.docora.model.PdfPageSize
import com.sipun.docora.model.PdfParagraph
import com.sipun.docora.model.PdfSearchMatch
import com.sipun.docora.model.RecentDocument
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.SupportedFormatsSpec
import com.sipun.docora.model.filterAndSortDocuments
import com.sipun.docora.ui.components.DownloadProgressDialog
import com.sipun.docora.ui.components.FloatingPillNavigation
import com.sipun.docora.ui.components.UpToDateDialog
import com.sipun.docora.ui.components.UpdateAvailableDialog
import com.sipun.docora.ui.screens.DocumentViewerScreen
import com.sipun.docora.ui.screens.ExcelColorChoices
import com.sipun.docora.ui.screens.ExcelFilterValue
import com.sipun.docora.ui.screens.ExcelFindResult
import com.sipun.docora.ui.screens.ExcelFormatState
import com.sipun.docora.ui.screens.ExcelFunctionItem
import com.sipun.docora.ui.screens.ExcelSelectionState
import com.sipun.docora.ui.screens.ExcelSelectionStats
import com.sipun.docora.ui.screens.ExcelSheetInfo
import com.sipun.docora.ui.screens.ExcelViewportState
import com.sipun.docora.ui.screens.FilesScreen
import com.sipun.docora.ui.screens.HomeScreen
import com.sipun.docora.ui.screens.ReadableOutputDialog
import com.sipun.docora.ui.screens.RecentScreen
import com.sipun.docora.ui.screens.SettingsScreen
import com.sipun.docora.ui.screens.WordColorChoices
import com.sipun.docora.ui.screens.WordCommentItem
import com.sipun.docora.ui.screens.WordFindState
import com.sipun.docora.ui.screens.WordFormatState
import com.sipun.docora.ui.screens.WordNavKey
import com.sipun.docora.ui.screens.WordPageSetup
import com.sipun.docora.ui.screens.WordReviewState
import com.sipun.docora.ui.screens.WordSelectionState
import com.sipun.docora.ui.screens.WordWordCount
import com.sipun.docora.ui.screens.excelColLetter
import com.sipun.docora.ui.screens.parseExcelColorChoicesJson
import com.sipun.docora.ui.screens.parseExcelFilterValuesJson
import com.sipun.docora.ui.screens.parseExcelFindResultJson
import com.sipun.docora.ui.screens.parseExcelFormatStateJson
import com.sipun.docora.ui.screens.parseExcelFunctionsJson
import com.sipun.docora.ui.screens.parseExcelSelectionJson
import com.sipun.docora.ui.screens.parseExcelSelectionStatsJson
import com.sipun.docora.ui.screens.parseExcelSheetInfoJson
import com.sipun.docora.ui.screens.parseExcelViewportJson
import com.sipun.docora.ui.screens.parseWordColorChoices
import com.sipun.docora.ui.screens.parseWordComments
import com.sipun.docora.ui.screens.parseWordFindState
import com.sipun.docora.ui.screens.parseWordFormatState
import com.sipun.docora.ui.screens.parseWordPageSetup
import com.sipun.docora.ui.screens.parseWordReviewState
import com.sipun.docora.ui.screens.parseWordSelectionState
import com.sipun.docora.ui.screens.parseWordWordCount
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraTheme
import com.sipun.docora.ui.theme.LocalGlassBackdrop
import com.sipun.docora.ui.theme.docoraGlassBackdrop
import io.github.itshedimisawi.vitro.rememberGlassBackdrop
import java.io.File
import java.util.Locale
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class MainActivity : ComponentActivity() {
    private val engine by lazy { DocoraSession() }
    private val repository by lazy { DocoraRepository(applicationContext) }
    private var pendingViewUri by mutableStateOf<Uri?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) {
            pendingViewUri = extractViewDocumentUri(intent)
        }
        setContent {
            val themePrefs = remember { ThemePreferences(applicationContext) }
            var themeState by remember { mutableStateOf(themePrefs.load()) }
            val isDarkTheme = when (themeState.theme) {
                AppTheme.DARK -> true
                AppTheme.LIGHT -> false
                AppTheme.SYSTEM -> isSystemInDarkTheme()
            }
            DocoraTheme(themeState = themeState) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DocoraColors.Background
                ) {
                    DocoraApp(
                        repository = repository,
                        engine = engine,
                        themeState = themeState,
                        isDarkTheme = isDarkTheme,
                        pendingViewUri = pendingViewUri,
                        onViewUriConsumed = { pendingViewUri = null },
                        onThemeChange = {
                            themePrefs.setTheme(it)
                            themeState = themeState.copy(theme = it)
                        },
                        onPureBlackChange = {
                            themePrefs.setPureBlack(it)
                            themeState = themeState.copy(pureBlack = it)
                        },
                        onDynamicColorChange = {
                            themePrefs.setDynamicColor(it)
                            themeState = themeState.copy(dynamicColor = it)
                        },
                        onAccentColorChange = {
                            themePrefs.setAccentColor(it)
                            themeState = themeState.copy(accentColor = it)
                        },
                        onLiquidGlassChange = {
                            themePrefs.setLiquidGlass(it)
                            themeState = themeState.copy(liquidGlass = it)
                        }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractViewDocumentUri(intent)?.let { pendingViewUri = it }
    }
}

internal fun isSupportedDocumentScheme(scheme: String?): Boolean =
    scheme == "content" || scheme == "file"

internal fun extractViewDocumentUri(intent: Intent?): Uri? {
    if (intent?.action != Intent.ACTION_VIEW) return null
    val uri = intent.data ?: return null
    return if (isSupportedDocumentScheme(uri.scheme)) uri else null
}

private data class PasswordPromptState(
    val uri: Uri?,
    val path: String,
    val name: String,
    val sizeBytes: Long,
    val extension: String,
    val wrongPassword: Boolean = false
)

private data class ParsedWordDocInfo(
    val pages: Int,
    val pageSizes: List<PdfPageSize>,
    val dirty: Boolean,
    val canUndo: Boolean,
    val canRedo: Boolean
)

@Composable
private fun DocoraApp(
    repository: DocoraRepository,
    engine: DocoraSession,
    themeState: ThemeState,
    isDarkTheme: Boolean,
    pendingViewUri: Uri?,
    onViewUriConsumed: () -> Unit,
    onThemeChange: (AppTheme) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onAccentColorChange: (Long) -> Unit,
    onLiquidGlassChange: (Boolean) -> Unit
) {
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(DocTab.HOME) }
    var showSettings by remember { mutableStateOf(false) }

    val appContext = LocalContext.current.applicationContext
    val updater = remember(appContext) { AppUpdater(appContext) }
    val currentVersion = remember(updater) { updater.currentVersionName() }
    var isCheckingUpdates by remember { mutableStateOf(false) }
    var availableUpdate by remember { mutableStateOf<AppReleaseInfo?>(null) }
    var downloadedApk by remember { mutableStateOf<File?>(null) }
    var isDownloadingUpdate by remember { mutableStateOf(false) }
    var downloadBytes by remember { mutableStateOf(0L) }
    var downloadTotalBytes by remember { mutableStateOf(0L) }
    var downloadJob by remember { mutableStateOf<Job?>(null) }
    var showUpToDate by remember { mutableStateOf(false) }

    val initialPrefs = remember { repository.loadFilesPreferences() }
    var sortOption by remember { mutableStateOf(initialPrefs.sortOption) }
    var filterCategory by remember { mutableStateOf(initialPrefs.filterCategory) }
    var viewMode by remember { mutableStateOf(initialPrefs.viewMode) }
    var recentFilter by remember { mutableStateOf<DocCategory?>(null) }

    var allDeviceDocs by remember { mutableStateOf<List<DeviceDocument>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var hasStoragePermission by remember { mutableStateOf(repository.hasAllFilesAccess()) }
    var hasFolderAccess by remember { mutableStateOf(repository.hasPersistedFolders()) }

    var recentDocs by remember { mutableStateOf(repository.loadRecentDocuments()) }
    var unavailableRecent by remember { mutableStateOf<RecentDocument?>(null) }
    var openError by remember { mutableStateOf<String?>(null) }
    var commandOutput by remember { mutableStateOf<Pair<String, String>?>(null) }
    var passwordPrompt by remember { mutableStateOf<PasswordPromptState?>(null) }

    var document by remember { mutableStateOf<OpenDocument?>(null) }
    var renderVersion by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }

    var pdfSearchMatches by remember { mutableStateOf<List<PdfSearchMatch>>(emptyList()) }
    var pdfSearchIndex by remember { mutableIntStateOf(0) }
    var pdfBookmarks by remember { mutableStateOf<List<PdfBookmarkItem>?>(null) }
    var pdfComments by remember { mutableStateOf<List<PdfCommentItem>?>(null) }
    var pdfPageSizes by remember { mutableStateOf<List<PdfPageSize>>(emptyList()) }
    var pdfParagraphs by remember { mutableStateOf<Map<Int, List<PdfParagraph>>>(emptyMap()) }
    var pdfFormWidgets by remember { mutableStateOf<List<PdfFormWidget>?>(null) }
    var readingMode by remember { mutableStateOf("off") }

    var wordPageSizes by remember { mutableStateOf<List<PdfPageSize>>(emptyList()) }
    var wordEditMode by remember { mutableStateOf(false) }
    var wordCanUndo by remember { mutableStateOf(false) }
    var wordCanRedo by remember { mutableStateOf(false) }
    var wordDirty by remember { mutableStateOf(false) }
    var wordSelectionState by remember { mutableStateOf(WordSelectionState()) }
    var wordFormatState by remember { mutableStateOf(WordFormatState()) }
    var wordPageSetup by remember { mutableStateOf(WordPageSetup()) }
    var wordColorChoices by remember { mutableStateOf(WordColorChoices()) }
    var wordReviewState by remember { mutableStateOf(WordReviewState()) }
    var wordFindState by remember { mutableStateOf(WordFindState()) }
    var wordTextBefore by remember { mutableStateOf("") }
    var wordSelectedText by remember { mutableStateOf("") }
    var wordTextAfter by remember { mutableStateOf("") }
    var wordIsMobileView by remember { mutableStateOf(false) }
    var wordIsDarkPage by remember { mutableStateOf(false) }
    var wordComments by remember { mutableStateOf<List<WordCommentItem>?>(null) }
    var wordCount by remember { mutableStateOf<WordWordCount?>(null) }

    var excelViewport by remember { mutableStateOf<ExcelViewportState?>(null) }
    var excelSheetInfo by remember { mutableStateOf(ExcelSheetInfo()) }
    var excelSelection by remember { mutableStateOf(ExcelSelectionState()) }
    var excelSelectionStats by remember { mutableStateOf<ExcelSelectionStats?>(null) }
    var excelFormatState by remember { mutableStateOf(ExcelFormatState()) }
    var excelColorChoices by remember { mutableStateOf(ExcelColorChoices.default()) }
    var excelFindResult by remember { mutableStateOf<ExcelFindResult?>(null) }
    var excelFunctions by remember { mutableStateOf<List<ExcelFunctionItem>>(emptyList()) }
    var excelFilterDialog by remember { mutableStateOf<Triple<String, Int, List<ExcelFilterValue>>?>(null) }
    var excelWindow by remember { mutableStateOf(intArrayOf(0, 0, 79, 19)) }

    var richSlides by remember { mutableStateOf<List<PptxSlideDetail>>(emptyList()) }

    var isSpeaking by remember { mutableStateOf(false) }
    var exportMode by remember { mutableStateOf("copy") }

    val context = LocalContext.current
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    var ttsReady by remember { mutableStateOf(false) }
    val tts = remember {
        var instance: TextToSpeech? = null
        instance = TextToSpeech(context) { initStatus ->
            if (initStatus == TextToSpeech.SUCCESS) {
                instance?.language = Locale.getDefault()
                ttsReady = true
            }
        }
        instance.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {
                mainHandler.post { isSpeaking = true }
            }

            override fun onDone(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                mainHandler.post { isSpeaking = false }
            }
        })
        instance
    }
    DisposableEffect(tts) {
        onDispose {
            tts.stop()
            tts.shutdown()
        }
    }

    fun parseWordDocInfo(raw: String): ParsedWordDocInfo {
        val obj = JSONObject(raw)
        val arr = obj.optJSONArray("pageSizes") ?: obj.optJSONArray("pages")
        val sizes = if (arr != null) {
            List(arr.length()) { i ->
                val p = arr.getJSONObject(i)
                PdfPageSize(
                    width = p.optDouble("width", 612.0).toFloat(),
                    height = p.optDouble("height", 792.0).toFloat(),
                    rotation = 0
                )
            }
        } else emptyList()
        val count = when {
            obj.has("pageCount") -> obj.optInt("pageCount", sizes.size.coerceAtLeast(1))
            sizes.isNotEmpty() && obj.optInt("pages", 0) <= 0 -> sizes.size
            else -> obj.optInt("pages", sizes.size.coerceAtLeast(1))
        }
        return ParsedWordDocInfo(
            pages = count.coerceAtLeast(1),
            pageSizes = sizes,
            dirty = obj.optBoolean("dirty", false),
            canUndo = obj.optBoolean("canUndo", false),
            canRedo = obj.optBoolean("canRedo", false)
        )
    }

    suspend fun loadPdfPageSizes(): List<PdfPageSize> = withContext(Dispatchers.IO) {
        val raw = engine.pdfPageSizes()
        val arr = JSONArray(raw)
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            PdfPageSize(
                width = o.optDouble("width", 595.0).toFloat(),
                height = o.optDouble("height", 842.0).toFloat(),
                rotation = o.optInt("rotation", 0)
            )
        }
    }

    suspend fun fetchPdfParagraphs(pageOneBased: Int): List<PdfParagraph> = withContext(Dispatchers.IO) {
        val raw = engine.execute(
            "text_paragraphs",
            JSONObject().put("page", pageOneBased).toString()
        )
        val arr = JSONObject(raw).optJSONArray("paragraphs") ?: return@withContext emptyList()
        List(arr.length()) { i ->
            val o = arr.getJSONObject(i)
            val rect = o.optJSONArray("rect")
            val left = rect?.optDouble(0, 0.0)?.toFloat() ?: 0f
            val top = rect?.optDouble(1, 0.0)?.toFloat() ?: 0f
            val right = rect?.optDouble(2, 0.0)?.toFloat() ?: 0f
            val bottom = rect?.optDouble(3, 0.0)?.toFloat() ?: 0f
            PdfParagraph(
                index = o.optInt("paragraph", i + 1),
                text = o.optString("text"),
                editorText = o.optString("editor_text", o.optString("text")),
                left = left,
                top = top,
                right = right,
                bottom = bottom
            )
        }
    }

    suspend fun syncWordState(refreshPages: Boolean = false, refreshRender: Boolean = false) {
        val snapshot = withContext(Dispatchers.IO) {
            val sel = parseWordSelectionState(engine.wordSelectionView())
            val fmt = parseWordFormatState(engine.wordFormatState())
            val rev = parseWordReviewState(engine.wordReviewState())
            val setup = parseWordPageSetup(engine.wordPageSetup())
            val around = JSONObject(engine.wordTextAround(48u, 48u))
            val info = if (refreshPages) parseWordDocInfo(engine.documentInfo()) else null
            listOf(sel, fmt, rev, setup, around, info)
        }
        wordSelectionState = snapshot[0] as WordSelectionState
        wordFormatState = snapshot[1] as WordFormatState
        wordReviewState = snapshot[2] as WordReviewState
        wordPageSetup = snapshot[3] as WordPageSetup
        val around = snapshot[4] as JSONObject
        wordTextBefore = around.optString("before", "")
        wordSelectedText = around.optString("selected", "")
        wordTextAfter = around.optString("after", "")
        val info = snapshot[5] as ParsedWordDocInfo?
        if (info != null) {
            wordPageSizes = info.pageSizes
            wordDirty = info.dirty
            wordCanUndo = info.canUndo
            wordCanRedo = info.canRedo
            document = document?.copy(pages = info.pages)
        }
        if (refreshRender) {
            renderVersion++
        }
    }

    suspend fun syncExcelState(refreshViewport: Boolean = true, window: IntArray = excelWindow) {
        val result = withContext(Dispatchers.IO) {
            val info = parseExcelSheetInfoJson(engine.sheetInfo())
            val sel = parseExcelSelectionJson(engine.sheetSelection())
            val stats = runCatching { parseExcelSelectionStatsJson(engine.sheetSelectionStats()) }.getOrNull()
            val fmt = runCatching { parseExcelFormatStateJson(engine.sheetCellFormat()) }.getOrDefault(ExcelFormatState())
            val vp = if (refreshViewport) {
                parseExcelViewportJson(
                    engine.spreadsheetViewport(
                        window[0].coerceAtLeast(0).toUInt(),
                        window[1].coerceAtLeast(0).toUInt(),
                        window[2].coerceAtLeast(window[0]).toUInt(),
                        window[3].coerceAtLeast(window[1]).toUInt()
                    )
                )
            } else null
            listOf(info, sel, stats, fmt, vp)
        }
        val info = result[0] as ExcelSheetInfo
        excelSheetInfo = info
        excelSelection = result[1] as ExcelSelectionState
        excelSelectionStats = result[2] as ExcelSelectionStats?
        excelFormatState = result[3] as ExcelFormatState
        val vp = result[4] as ExcelViewportState?
        if (vp != null) {
            excelViewport = vp
        }
        document = document?.copy(
            activeSheet = info.activeSheet,
            sheets = info.sheets.filter { !it.hidden }.map { it.name }
        )
    }

    fun clearOpenDocumentState() {
        tts.stop()
        isSpeaking = false
        document = null
        richSlides = emptyList()
        pdfPageSizes = emptyList()
        pdfParagraphs = emptyMap()
        pdfFormWidgets = null
        wordPageSizes = emptyList()
        wordEditMode = false
        wordIsMobileView = false
        wordIsDarkPage = false
        wordDirty = false
        wordCanUndo = false
        wordCanRedo = false
        wordFindState = WordFindState()
        wordComments = null
        wordCount = null
        excelViewport = null
        excelSheetInfo = ExcelSheetInfo()
        excelSelection = ExcelSelectionState()
        excelSelectionStats = null
        excelFindResult = null
        excelFilterDialog = null
    }

    val filesListState = rememberLazyListState()
    val filesGridState = rememberLazyGridState()
    val recentListState = rememberLazyListState()

    val view = LocalView.current
    val isDarkViewer = document?.format == "spreadsheet" || (document?.format == "word" && wordIsDarkPage)
    SideEffect {
        val window = (view.context as? Activity)?.window
        if (window != null) {
            val controller = WindowCompat.getInsetsController(window, view)
            val useLightBars = if (document != null) !isDarkViewer else !isDarkTheme
            controller.isAppearanceLightStatusBars = useLightBars
            controller.isAppearanceLightNavigationBars = useLightBars
        }
    }

    fun refreshLibrary() {
        scope.launch {
            isScanning = true
            scanError = null
            try {
                val scanned = withContext(Dispatchers.IO) { repository.scanDeviceDocuments() }
                allDeviceDocs = scanned
                hasStoragePermission = repository.hasAllFilesAccess()
                hasFolderAccess = repository.hasPersistedFolders()
            } catch (e: Exception) {
                scanError = e.message ?: "Failed to scan documents."
            } finally {
                isScanning = false
            }
        }
    }

    LaunchedEffect(Unit) {
        refreshLibrary()
    }

    LaunchedEffect(Unit) {
        when (val result = updater.checkForUpdate()) {
            is UpdateCheckResult.UpdateAvailable -> {
                availableUpdate = result.release
                downloadedApk = null
            }
            else -> Unit
        }
    }

    val installPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val apk = downloadedApk
        if (apk != null && apk.exists() && updater.canInstallPackages()) {
            updater.installApk(apk)
        }
    }

    fun installOrRequestPermission(apk: File) {
        if (updater.canInstallPackages()) {
            updater.installApk(apk)
        } else {
            installPermissionLauncher.launch(updater.installPermissionIntent())
        }
    }

    fun checkForUpdatesManually() {
        if (isCheckingUpdates) return
        scope.launch {
            isCheckingUpdates = true
            try {
                when (val result = updater.checkForUpdate()) {
                    is UpdateCheckResult.UpdateAvailable -> {
                        availableUpdate = result.release
                        downloadedApk = null
                    }
                    UpdateCheckResult.UpToDate -> {
                        showUpToDate = true
                    }
                    is UpdateCheckResult.Error -> {
                        openError = result.message
                    }
                }
            } finally {
                isCheckingUpdates = false
            }
        }
    }

    fun startUpdateDownload(release: AppReleaseInfo) {
        val apkUrl = release.apkUrl
        if (apkUrl.isNullOrBlank()) {
            val browserIntent = Intent(Intent.ACTION_VIEW, Uri.parse(release.htmlUrl))
            context.startActivity(browserIntent)
            availableUpdate = null
            return
        }
        downloadJob?.cancel()
        isDownloadingUpdate = true
        downloadBytes = 0L
        downloadTotalBytes = release.apkSizeBytes
        downloadJob = scope.launch {
            try {
                val apkFile = updater.downloadApk(apkUrl) { bytes, total ->
                    downloadBytes = bytes
                    if (total > 0L) downloadTotalBytes = total
                }
                downloadedApk = apkFile
                isDownloadingUpdate = false
                installOrRequestPermission(apkFile)
            } catch (_: CancellationException) {
                isDownloadingUpdate = false
            } catch (e: Exception) {
                isDownloadingUpdate = false
                openError = e.message ?: "Unable to download update."
            }
        }
    }

    fun openCopiedDocument(
        uri: Uri?,
        path: String,
        name: String,
        sizeBytes: Long,
        ext: String,
        password: String?
    ) {
        scope.launch {
            busy = true
            try {
                var parsedWord: ParsedWordDocInfo? = null
                val openedDoc = if (ext == "pptx") {
                    val loadedSlides = withContext(Dispatchers.IO) {
                        repository.readRichPresentation(File(path))
                    }
                    richSlides = loadedSlides
                    OpenDocument(name, path, "presentation", loadedSlides.size, uri)
                } else {
                    richSlides = emptyList()
                    val raw = withContext(Dispatchers.IO) {
                        engine.openWithPassword(path, password)
                    }
                    val info = JSONObject(raw)
                    val format = info.optString("format")
                    val sheetsArray = info.optJSONArray("sheets")
                    val sheetNames = if (sheetsArray != null) {
                        List(sheetsArray.length()) { i -> sheetsArray.optString(i) }
                    } else emptyList()
                    if (format == "word") {
                        parsedWord = parseWordDocInfo(raw)
                    }
                    OpenDocument(
                        name = name,
                        path = path,
                        format = format,
                        pages = parsedWord?.pages ?: info.optInt("pages"),
                        sourceUri = uri,
                        sheets = sheetNames,
                        activeSheet = info.optInt("activeSheet", 0)
                    )
                }

                passwordPrompt = null
                document = openedDoc
                pdfSearchMatches = emptyList()
                pdfSearchIndex = 0
                pdfBookmarks = null
                pdfComments = null
                pdfParagraphs = emptyMap()
                pdfFormWidgets = null
                readingMode = "off"
                wordEditMode = false
                wordIsMobileView = false
                wordIsDarkPage = false
                wordFindState = WordFindState()
                wordComments = null
                wordCount = null
                excelViewport = null
                excelFindResult = null
                excelFilterDialog = null
                excelWindow = intArrayOf(0, 0, 79, 19)

                when (openedDoc.format) {
                    "pdf" -> pdfPageSizes = loadPdfPageSizes()
                    "word" -> {
                        pdfPageSizes = emptyList()
                        wordPageSizes = parsedWord?.pageSizes.orEmpty()
                        wordDirty = parsedWord?.dirty ?: false
                        wordCanUndo = parsedWord?.canUndo ?: false
                        wordCanRedo = parsedWord?.canRedo ?: false
                        wordColorChoices = withContext(Dispatchers.IO) {
                            runCatching { parseWordColorChoices(engine.wordColorChoices()) }
                                .getOrDefault(WordColorChoices())
                        }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }
                    "spreadsheet" -> {
                        pdfPageSizes = emptyList()
                        excelColorChoices = withContext(Dispatchers.IO) {
                            runCatching { parseExcelColorChoicesJson(engine.sheetColorChoices()) }
                                .getOrDefault(ExcelColorChoices.default())
                        }
                        excelFunctions = withContext(Dispatchers.IO) {
                            runCatching { parseExcelFunctionsJson(engine.execute("formulas.functions", "{}")) }
                                .getOrDefault(emptyList())
                        }
                        syncExcelState(refreshViewport = true)
                    }
                    else -> pdfPageSizes = emptyList()
                }

                tts.stop()
                isSpeaking = false
                renderVersion++
                status = "Opened $name"

                if (uri != null) {
                    val category = DocCategory.fromExtension(ext) ?: when (openedDoc.format) {
                        "pdf" -> DocCategory.PDF
                        "presentation" -> DocCategory.PRESENTATION
                        "spreadsheet" -> DocCategory.SPREADSHEET
                        else -> DocCategory.WORD
                    }
                    recentDocs = withContext(Dispatchers.IO) {
                        repository.addRecentDocument(
                            RecentDocument(
                                uriString = uri.toString(),
                                name = name,
                                extension = ext,
                                category = category,
                                sizeBytes = sizeBytes,
                                lastOpenedMillis = System.currentTimeMillis()
                            )
                        )
                    }
                }
            } catch (_: DocoraException.NeedsPassword) {
                passwordPrompt = PasswordPromptState(uri, path, name, sizeBytes, ext, wrongPassword = false)
            } catch (_: DocoraException.WrongPassword) {
                passwordPrompt = PasswordPromptState(uri, path, name, sizeBytes, ext, wrongPassword = true)
            } catch (error: Exception) {
                passwordPrompt = null
                document = null
                openError = error.message ?: "Unable to open this document."
            } finally {
                busy = false
            }
        }
    }

    fun openUri(uri: Uri) {
        scope.launch {
            openError = null
            busy = true
            try {
                withContext(Dispatchers.IO) { repository.tryPersistDocumentPermission(uri) }
                val copied = withContext(Dispatchers.IO) { repository.copyDocument(uri) }
                val ext = copied.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                busy = false
                openCopiedDocument(uri, copied.file.absolutePath, copied.name, copied.sizeBytes, ext, null)
            } catch (error: Exception) {
                busy = false
                document = null
                openError = error.message ?: "Unable to open this document."
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) openUri(uri)
    }

    LaunchedEffect(pendingViewUri) {
        val uri = pendingViewUri ?: return@LaunchedEffect
        onViewUriConsumed()
        openUri(uri)
    }

    val addFolderLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) {
            repository.persistFolderPermission(treeUri)
            hasFolderAccess = true
            refreshLibrary()
        }
    }

    val allFilesAccessLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        val granted = repository.hasAllFilesAccess()
        hasStoragePermission = granted
        if (granted) {
            refreshLibrary()
        }
    }

    val legacyStoragePermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        val granted = repository.hasAllFilesAccess()
        hasStoragePermission = granted
        if (granted) {
            refreshLibrary()
        }
    }

    fun requestStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val appIntent = Intent(
                Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION,
                Uri.fromParts("package", context.packageName, null)
            )
            val fallbackIntent = Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
            val targetIntent = if (appIntent.resolveActivity(context.packageManager) != null) {
                appIntent
            } else {
                fallbackIntent
            }
            allFilesAccessLauncher.launch(targetIntent)
        } else {
            legacyStoragePermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.READ_EXTERNAL_STORAGE,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE
                )
            )
        }
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = repository.hasAllFilesAccess()
                if (granted != hasStoragePermission) {
                    hasStoragePermission = granted
                    refreshLibrary()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val exportDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val current = document
        val mode = exportMode
        exportMode = "copy"
        if (uri != null && current != null) {
            scope.launch {
                busy = true
                try {
                    withContext(Dispatchers.IO) {
                        val outputName = context.contentResolver.query(
                            uri,
                            arrayOf(OpenableColumns.DISPLAY_NAME),
                            null,
                            null,
                            null
                        )?.use { cursor ->
                            if (cursor.moveToFirst()) {
                                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                                if (index >= 0) cursor.getString(index) else null
                            } else null
                        }
                        val extension = (outputName ?: current.name).substringAfterLast('.', "")
                            .lowercase(Locale.ROOT)
                            .takeIf { it.matches(Regex("[a-z0-9]{1,10}")) } ?: "bin"

                        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                            when {
                                current.format == "presentation" -> {
                                    if (extension == "pdf") {
                                        repository.exportPresentationToPdf(richSlides, output)
                                    } else {
                                        File(current.path).inputStream().use { it.copyTo(output) }
                                    }
                                }
                                current.format == "word" -> {
                                    val bytes = engine.wordExportBytes("export.$extension")
                                    output.write(bytes)
                                }
                                current.format == "spreadsheet" && extension == "pdf" -> {
                                    val args = if (mode == "sheet_pdf_fit") """{"fitToPage":true}""" else "{}"
                                    output.write(engine.sheetExportPdfBytes(args))
                                }
                                else -> {
                                    val targetExt = when {
                                        mode.startsWith("office:") -> mode.removePrefix("office:")
                                        mode.startsWith("extract:") -> "pdf"
                                        else -> extension
                                    }
                                    val temporary = File.createTempFile("docora-export-", ".$targetExt", context.cacheDir)
                                    try {
                                        when {
                                            mode == "compress" -> {
                                                engine.execute(
                                                    "doc_reduce",
                                                    JSONObject().put("path", temporary.absolutePath).toString()
                                                )
                                            }
                                            mode.startsWith("office:") -> {
                                                engine.execute(
                                                    "doc_export_office",
                                                    JSONObject().put("path", temporary.absolutePath).toString()
                                                )
                                            }
                                            mode.startsWith("extract:") -> {
                                                val page = mode.removePrefix("extract:").toIntOrNull() ?: 1
                                                engine.execute(
                                                    "page_extract",
                                                    JSONObject()
                                                        .put("pages", JSONArray().put(page))
                                                        .put("out", temporary.absolutePath)
                                                        .put("open", false)
                                                        .toString()
                                                )
                                            }
                                            else -> engine.save(temporary.absolutePath)
                                        }
                                        temporary.inputStream().use { it.copyTo(output) }
                                    } finally {
                                        temporary.delete()
                                    }
                                }
                            }
                        } ?: error("Unable to write to the selected location.")
                    }
                    status = when {
                        mode == "compress" -> "Compressed PDF saved."
                        mode.startsWith("office:") -> "Exported to .${mode.removePrefix("office:")}"
                        mode.startsWith("extract:") -> "Extracted page saved."
                        else -> "Saved a copy."
                    }
                } catch (error: Exception) {
                    status = error.message ?: "Unable to save the document."
                } finally {
                    busy = false
                }
            }
        }
    }

    val filteredSortedDocs = remember(allDeviceDocs, sortOption, filterCategory) {
        filterAndSortDocuments(allDeviceDocs, sortOption, filterCategory)
    }

    fun updatePreferences(
        newSort: SortOption = sortOption,
        newFilter: DocCategory? = filterCategory,
        newViewMode: FileViewMode = viewMode
    ) {
        sortOption = newSort
        filterCategory = newFilter
        viewMode = newViewMode
        repository.saveFilesPreferences(FilesPreferences(newSort, newFilter, newViewMode))
    }

    BackHandler(
        enabled = showSettings || unavailableRecent != null || openError != null ||
            passwordPrompt != null || document != null || selectedTab != DocTab.HOME
    ) {
        when {
            showSettings -> showSettings = false
            unavailableRecent != null -> unavailableRecent = null
            openError != null -> openError = null
            passwordPrompt != null -> passwordPrompt = null
            document != null -> clearOpenDocumentState()
            selectedTab != DocTab.HOME -> selectedTab = DocTab.HOME
        }
    }

    val currentDocument = document
    if (currentDocument != null) {
        DocumentViewerScreen(
            document = currentDocument,
            renderVersion = renderVersion,
            busy = busy,
            status = status,
            isSpeaking = isSpeaking,
            renderPage = { pageIndex, scale ->
                withContext(Dispatchers.IO) {
                    runCatching { engine.renderPage(pageIndex.toUInt(), scale).toBitmap() }
                        .onFailure { Log.w("DocoraRender", "renderPage($pageIndex, $scale) failed", it) }
                        .getOrNull()
                }
            },
            onBack = { clearOpenDocumentState() },
            onShare = {
                currentDocument.sourceUri?.let { repository.shareUri(it, currentDocument.name) }
                    ?: run { status = "Save a copy first to share this document." }
            },
            onSaveCopy = {
                exportMode = "copy"
                exportDocumentLauncher.launch(currentDocument.name)
            },
            onSaveAsFormat = { extension ->
                exportMode = "copy"
                val baseName = currentDocument.name.substringBeforeLast('.', currentDocument.name)
                exportDocumentLauncher.launch("$baseName.$extension")
            },
            onRefresh = {
                scope.launch {
                    busy = true
                    try {
                        when (currentDocument.format) {
                            "spreadsheet" -> syncExcelState(refreshViewport = true)
                            "presentation" -> {
                                richSlides = withContext(Dispatchers.IO) {
                                    repository.readRichPresentation(File(currentDocument.path))
                                }
                            }
                            "word" -> syncWordState(refreshPages = true, refreshRender = true)
                            else -> renderVersion++
                        }
                        status = "Document refreshed"
                    } catch (error: Exception) {
                        status = error.message ?: "Refresh failed"
                    } finally {
                        busy = false
                    }
                }
            },
            onToggleReadAloud = { pageOneBased ->
                if (isSpeaking) {
                    tts.stop()
                    isSpeaking = false
                    status = "Stopped reading aloud"
                } else {
                    scope.launch {
                        try {
                            val text = withContext(Dispatchers.IO) {
                                when (currentDocument.format) {
                                    "word" -> engine.wordPlainText()
                                    "presentation" -> {
                                        val s = richSlides.getOrNull(pageOneBased - 1)
                                        if (s == null) ""
                                        else buildString {
                                            if (s.title.isNotBlank()) append(s.title).append(". ")
                                            if (s.subtitle.isNotBlank()) append(s.subtitle).append(". ")
                                            s.flatParagraphs.forEach { append(it).append(". ") }
                                            if (isBlank() && s.speakerNotes.isNotBlank()) append(s.speakerNotes)
                                        }
                                    }
                                    else -> engine.pdfPlainText((pageOneBased - 1).coerceAtLeast(0).toUInt())
                                }
                            }.trim()
                            if (text.isEmpty()) {
                                status = "No selectable text found to read aloud"
                            } else if (!ttsReady) {
                                status = "Speech engine is initializing..."
                            } else {
                                isSpeaking = true
                                tts.speak(text.take(3900), TextToSpeech.QUEUE_FLUSH, null, "docora-read-$pageOneBased")
                                status = when (currentDocument.format) {
                                    "word" -> "Reading document aloud"
                                    "presentation" -> "Reading slide $pageOneBased aloud"
                                    else -> "Reading page $pageOneBased aloud"
                                }
                            }
                        } catch (error: Exception) {
                            isSpeaking = false
                            status = error.message ?: "Unable to read aloud"
                        }
                    }
                }
            },
            onRunEngineCommand = { command, arguments ->
                scope.launch {
                    busy = true
                    try {
                        if (command == "ocr_recognize") {
                            val ocrCheck = withContext(Dispatchers.IO) {
                                JSONObject(engine.execute("ocr_status", "{}"))
                            }
                            if (!ocrCheck.optBoolean("available", false)) {
                                commandOutput = "OCR Unavailable" to
                                    "On-device OCR models are not installed in this build. You can still extract selectable text using 'Extract page text'."
                                return@launch
                            }
                        }
                        val result = withContext(Dispatchers.IO) {
                            when (command) {
                                "pdf_outline" -> engine.pdfOutline()
                                "pdf_comments" -> engine.pdfComments()
                                "document_info" -> engine.documentInfo()
                                else -> engine.execute(command, arguments)
                            }
                        }
                        if (command !in setOf("pdf_outline", "pdf_comments", "document_info", "text_find", "text_extract", "text_word_count", "sign_list", "doc_audit_redactions")) {
                            pdfParagraphs = emptyMap()
                            renderVersion++
                        }

                        when (command) {
                            "text_find" -> {
                                val obj = JSONObject(result)
                                val arr = obj.optJSONArray("matches")
                                val parsed = if (arr != null) {
                                    List(arr.length()) { i ->
                                        val m = arr.getJSONObject(i)
                                        PdfSearchMatch(m.optInt("page", 1), m.optString("text"))
                                    }
                                } else emptyList()
                                pdfSearchMatches = parsed
                                pdfSearchIndex = 0
                                status = if (parsed.isEmpty()) "No matches found" else "Found ${parsed.size} matches"
                            }
                            "text_extract" -> {
                                val obj = JSONObject(result)
                                val pagesArr = obj.optJSONArray("pages")
                                val extracted = buildString {
                                    if (pagesArr != null) {
                                        for (i in 0 until pagesArr.length()) {
                                            val p = pagesArr.getJSONObject(i)
                                            val text = p.optString("text").trim()
                                            if (text.isNotEmpty()) {
                                                if (isNotEmpty()) append("\n\n")
                                                append("Page ${p.optInt("page", i + 1)}:\n").append(text)
                                            }
                                        }
                                    }
                                }.ifBlank { "No selectable text found on this page (it may be a scanned image)." }
                                commandOutput = "Extracted page text" to extracted
                                status = "Text extracted"
                            }
                            "text_word_count" -> {
                                val obj = JSONObject(result)
                                val total = obj.optJSONObject("total")
                                val words = total?.optInt("words", 0) ?: 0
                                val chars = total?.optInt("characters", 0) ?: 0
                                val noSpaces = total?.optInt("characters_without_spaces", 0) ?: 0
                                commandOutput = "Word count" to
                                    "Words: $words\nCharacters (with spaces): $chars\nCharacters (no spaces): $noSpaces"
                                status = "$words words"
                            }
                            "sign_list" -> {
                                val obj = JSONObject(result)
                                val sigs = obj.optJSONArray("signatures")
                                val summary = if (sigs == null || sigs.length() == 0) {
                                    "No digital signatures found in this document."
                                } else {
                                    buildString {
                                        for (i in 0 until sigs.length()) {
                                            val s = sigs.getJSONObject(i)
                                            append("${i + 1}. ${s.optString("signer", "Signer")} — ${s.optString("status", "Signed")}\n")
                                        }
                                    }.trim()
                                }
                                commandOutput = "Document signatures" to summary
                                status = "Signature check complete"
                            }
                            "doc_audit_redactions" -> {
                                commandOutput = "Redaction audit" to result
                                status = "Audit complete"
                            }
                            "sign_id_create" -> {
                                status = "Digital ID created"
                            }
                            "sign_document" -> {
                                val outPath = runCatching { JSONObject(arguments).optString("out") }.getOrNull()
                                commandOutput = "PDF signed" to if (!outPath.isNullOrBlank()) {
                                    "Signed PDF saved to:\n$outPath"
                                } else "Document signed."
                                status = "PDF signed"
                            }
                            "ocr_recognize" -> {
                                commandOutput = "OCR result" to result.ifBlank { "OCR complete." }
                                status = "OCR complete"
                            }
                            else -> status = "$command complete"
                        }
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to run $command"
                    } finally {
                        busy = false
                    }
                }
            },
            pdfSearchMatches = pdfSearchMatches,
            pdfSearchIndex = pdfSearchIndex,
            pdfBookmarks = pdfBookmarks,
            pdfComments = pdfComments,
            pdfPageSizes = pdfPageSizes,
            pdfParagraphs = pdfParagraphs,
            pdfFormWidgets = pdfFormWidgets,
            readingMode = readingMode,
            onLoadPdfParagraphs = { pageOneBased ->
                scope.launch {
                    runCatching { fetchPdfParagraphs(pageOneBased) }
                        .onSuccess { list -> pdfParagraphs = pdfParagraphs + (pageOneBased to list) }
                }
            },
            onSelectDragPdf = { pageZeroBased, sx, sy, ex, ey ->
                withContext(Dispatchers.IO) {
                    val raw = engine.pdfSelectDrag(pageZeroBased.toUInt(), sx, sy, ex, ey)
                    if (raw == "null" || raw.isBlank()) null
                    else {
                        val obj = JSONObject(raw)
                        val text = obj.optString("text", "")
                        val arr = obj.optJSONArray("rects")
                        val rects = if (arr != null) {
                            List(arr.length()) { i -> arr.optDouble(i, 0.0).toFloat() }
                        } else emptyList()
                        text to rects
                    }
                }
            },
            onEditPdfParagraph = { pageOneBased, paragraph, newText ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "text_edit",
                                JSONObject()
                                    .put("page", pageOneBased)
                                    .put("paragraph", paragraph.index)
                                    .put("text", newText)
                                    .toString()
                            )
                        }
                        val reloaded = runCatching { fetchPdfParagraphs(pageOneBased) }.getOrNull()
                        pdfParagraphs = if (reloaded != null) pdfParagraphs + (pageOneBased to reloaded) else pdfParagraphs - pageOneBased
                        renderVersion++
                        status = "Updated paragraph on page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to edit paragraph"
                    } finally {
                        busy = false
                    }
                }
            },
            onAddPdfTextAt = { pageOneBased, x, y, text ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "page_add_text",
                                JSONObject()
                                    .put("page", pageOneBased)
                                    .put("at", JSONArray().put(x.toDouble()).put(y.toDouble()))
                                    .put("text", text)
                                    .toString()
                            )
                        }
                        val reloaded = runCatching { fetchPdfParagraphs(pageOneBased) }.getOrNull()
                        pdfParagraphs = if (reloaded != null) pdfParagraphs + (pageOneBased to reloaded) else pdfParagraphs - pageOneBased
                        renderVersion++
                        status = "Added text on page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to add text"
                    } finally {
                        busy = false
                    }
                }
            },
            onAddPdfNoteAt = { pageOneBased, x, y, note ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "comment_add",
                                JSONObject()
                                    .put("page", pageOneBased)
                                    .put("type", "note")
                                    .put("at", JSONArray().put(x.toDouble()).put(y.toDouble()))
                                    .put("contents", note)
                                    .toString()
                            )
                        }
                        renderVersion++
                        status = "Note added on page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to add note"
                    } finally {
                        busy = false
                    }
                }
            },
            onAddPdfStampAt = { pageOneBased, x, y, stamp ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "comment_add",
                                JSONObject()
                                    .put("page", pageOneBased)
                                    .put("type", "stamp")
                                    .put("stamp", stamp)
                                    .put("at", JSONArray().put(x.toDouble()).put(y.toDouble()))
                                    .toString()
                            )
                        }
                        renderVersion++
                        status = "Stamp added on page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to add stamp"
                    } finally {
                        busy = false
                    }
                }
            },
            onMarkPdfQuads = { pageOneBased, commandType, flatRects, previewText ->
                scope.launch {
                    busy = true
                    try {
                        val quadsJson = JSONArray()
                        flatRects.chunked(4).forEach { rect ->
                            if (rect.size == 4) {
                                val x0 = rect[0].toDouble()
                                val y0 = rect[1].toDouble()
                                val x1 = rect[2].toDouble()
                                val y1 = rect[3].toDouble()
                                quadsJson.put(
                                    JSONArray()
                                        .put(x0).put(y0)
                                        .put(x1).put(y0)
                                        .put(x0).put(y1)
                                        .put(x1).put(y1)
                                )
                            }
                        }
                        if (quadsJson.length() > 0) {
                            withContext(Dispatchers.IO) {
                                engine.execute(
                                    "comment_add",
                                    JSONObject()
                                        .put("page", pageOneBased)
                                        .put("type", commandType)
                                        .put("quads", quadsJson)
                                        .toString()
                                )
                            }
                            renderVersion++
                            val snippet = previewText.replace(Regex("\\s+"), " ").trim().take(32)
                            status = if (snippet.isNotEmpty()) {
                                "${commandType.replaceFirstChar { it.uppercase() }} \"$snippet\""
                            } else "Marked page $pageOneBased"
                        }
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to mark selection"
                    } finally {
                        busy = false
                    }
                }
            },
            onAddPdfInk = { pageOneBased, strokes, colorHex, widthPt ->
                scope.launch {
                    busy = true
                    try {
                        val strokesJson = JSONArray()
                        strokes.forEach { stroke ->
                            val ptsJson = JSONArray()
                            stroke.forEach { pt -> ptsJson.put(JSONArray().put(pt[0]).put(pt[1])) }
                            strokesJson.put(ptsJson)
                        }
                        val args = JSONObject()
                            .put("page", pageOneBased)
                            .put("type", "ink")
                            .put("strokes", strokesJson)
                            .put("color", colorHex)
                            .put("width", widthPt.toDouble())
                            .toString()
                        withContext(Dispatchers.IO) { engine.execute("comment_add", args) }
                        renderVersion++
                        status = "Drawing saved on page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to save drawing"
                    } finally {
                        busy = false
                    }
                }
            },
            onRotatePdfPage = { pageOneBased ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "page_rotate",
                                JSONObject().put("degrees", 90).put("pages", JSONArray().put(pageOneBased)).toString()
                            )
                        }
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = pdfParagraphs - pageOneBased
                        renderVersion++
                        status = "Rotated page $pageOneBased 90°"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to rotate"
                    } finally {
                        busy = false
                    }
                }
            },
            onDuplicatePdfPage = { pageOneBased ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("page_duplicate", JSONObject().put("pages", JSONArray().put(pageOneBased)).toString())
                        }
                        val info = withContext(Dispatchers.IO) { JSONObject(engine.documentInfo()) }
                        document = currentDocument.copy(pages = info.optInt("pages", currentDocument.pages + 1))
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Duplicated page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to duplicate page"
                    } finally {
                        busy = false
                    }
                }
            },
            onInsertBlankPdfPage = { atPosition ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("page_insert_blank", JSONObject().put("at", atPosition).toString())
                        }
                        val info = withContext(Dispatchers.IO) { JSONObject(engine.documentInfo()) }
                        document = currentDocument.copy(pages = info.optInt("pages", currentDocument.pages + 1))
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Blank page inserted"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to insert blank page"
                    } finally {
                        busy = false
                    }
                }
            },
            onDeletePdfPage = { pageOneBased ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("page_delete", JSONObject().put("pages", JSONArray().put(pageOneBased)).toString())
                        }
                        val info = withContext(Dispatchers.IO) { JSONObject(engine.documentInfo()) }
                        document = currentDocument.copy(pages = info.optInt("pages", (currentDocument.pages - 1).coerceAtLeast(1)))
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Deleted page $pageOneBased"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to delete page"
                    } finally {
                        busy = false
                    }
                }
            },
            onReversePdfPages = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("page_reverse", "{}") }
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Page order reversed"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to reverse pages"
                    } finally {
                        busy = false
                    }
                }
            },
            onCropPdfMargins = { pageOneBased ->
                scope.launch {
                    busy = true
                    try {
                        val size = pdfPageSizes.getOrNull(pageOneBased - 1) ?: PdfPageSize(595f, 842f, 0)
                        val inset = 24f
                        if (size.width <= inset * 3 || size.height <= inset * 3) {
                            status = "Page $pageOneBased is already too small to trim margins"
                        } else {
                            withContext(Dispatchers.IO) {
                                engine.execute(
                                    "page_set_box",
                                    JSONObject()
                                        .put("pages", JSONArray().put(pageOneBased))
                                        .put("box", "crop")
                                        .put(
                                            "rect",
                                            JSONArray()
                                                .put(inset.toDouble())
                                                .put(inset.toDouble())
                                                .put((size.width - inset).toDouble())
                                                .put((size.height - inset).toDouble())
                                        )
                                        .toString()
                                )
                            }
                            pdfPageSizes = loadPdfPageSizes()
                            pdfParagraphs = pdfParagraphs - pageOneBased
                            renderVersion++
                            status = "Trimmed margins on page $pageOneBased"
                        }
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to trim margins"
                    } finally {
                        busy = false
                    }
                }
            },
            onCompressPdf = {
                exportMode = "compress"
                val baseName = currentDocument.name.substringBeforeLast('.', currentDocument.name)
                exportDocumentLauncher.launch("$baseName-compressed.pdf")
            },
            onFlattenPdf = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("doc_flatten", "{}") }
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Annotations & forms flattened"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to flatten PDF"
                    } finally {
                        busy = false
                    }
                }
            },
            onUndoPdf = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("edit_undo", "{}") }
                        val info = withContext(Dispatchers.IO) { JSONObject(engine.documentInfo()) }
                        document = currentDocument.copy(pages = info.optInt("pages", currentDocument.pages))
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Undone"
                    } catch (error: Exception) {
                        status = error.message ?: "Nothing to undo"
                    } finally {
                        busy = false
                    }
                }
            },
            onRedoPdf = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("edit_redo", "{}") }
                        val info = withContext(Dispatchers.IO) { JSONObject(engine.documentInfo()) }
                        document = currentDocument.copy(pages = info.optInt("pages", currentDocument.pages))
                        pdfPageSizes = loadPdfPageSizes()
                        pdfParagraphs = emptyMap()
                        renderVersion++
                        status = "Redone"
                    } catch (error: Exception) {
                        status = error.message ?: "Nothing to redo"
                    } finally {
                        busy = false
                    }
                }
            },
            onPrevSearchMatch = {
                if (pdfSearchMatches.isNotEmpty()) {
                    pdfSearchIndex = (pdfSearchIndex - 1 + pdfSearchMatches.size) % pdfSearchMatches.size
                }
            },
            onNextSearchMatch = {
                if (pdfSearchMatches.isNotEmpty()) {
                    pdfSearchIndex = (pdfSearchIndex + 1) % pdfSearchMatches.size
                }
            },
            onClearSearchMatches = {
                pdfSearchMatches = emptyList()
                pdfSearchIndex = 0
            },
            onOpenBookmarks = {
                scope.launch {
                    busy = true
                    try {
                        val raw = withContext(Dispatchers.IO) { engine.pdfOutline() }
                        pdfBookmarks = parsePdfBookmarksJson(raw)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to load bookmarks"
                    } finally {
                        busy = false
                    }
                }
            },
            onDismissBookmarks = { pdfBookmarks = null },
            onAddBookmark = { pageOneBased, title ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("bookmark_add", JSONObject().put("page", pageOneBased).put("title", title).toString())
                        }
                        val raw = withContext(Dispatchers.IO) { engine.pdfOutline() }
                        pdfBookmarks = parsePdfBookmarksJson(raw)
                        status = "Bookmark added"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to add bookmark"
                    } finally {
                        busy = false
                    }
                }
            },
            onOpenComments = {
                scope.launch {
                    busy = true
                    try {
                        val raw = withContext(Dispatchers.IO) { engine.pdfComments() }
                        pdfComments = parsePdfCommentsJson(raw)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to load comments"
                    } finally {
                        busy = false
                    }
                }
            },
            onDismissComments = { pdfComments = null },
            onDeleteComment = { item ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "comment_delete",
                                JSONObject().put("page", item.page + 1).put("index", item.index + 1).toString()
                            )
                        }
                        renderVersion++
                        val raw = withContext(Dispatchers.IO) { engine.pdfComments() }
                        pdfComments = parsePdfCommentsJson(raw)
                        status = "Comment deleted"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to delete comment"
                    } finally {
                        busy = false
                    }
                }
            },
            onSetReadingMode = { mode ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("view_reading_colors", JSONObject().put("mode", mode).toString())
                        }
                        readingMode = mode
                        renderVersion++
                        status = if (mode == "off") "Original colors" else "Reading mode: $mode"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to change reading mode"
                    } finally {
                        busy = false
                    }
                }
            },
            onProtectPdf = { password ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("doc_protect", JSONObject().put("open_password", password).toString())
                        }
                        status = "Password set (save a copy to write protected PDF)"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to protect PDF"
                    } finally {
                        busy = false
                    }
                }
            },
            onUnprotectPdf = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("doc_unprotect", "{}") }
                        status = "Protection removed (save a copy to apply)"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to remove protection"
                    } finally {
                        busy = false
                    }
                }
            },
            onOpenFormFiller = { _ ->
                scope.launch {
                    busy = true
                    try {
                        val widgets = withContext(Dispatchers.IO) {
                            buildList {
                                for (p in 0 until currentDocument.pages.coerceIn(1, 50)) {
                                    addAll(parsePdfWidgetsJson(engine.pdfWidgets(p.toUInt())))
                                }
                            }
                        }
                        pdfFormWidgets = widgets
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to read form fields"
                    } finally {
                        busy = false
                    }
                }
            },
            onDismissFormFiller = { pdfFormWidgets = null },
            onSubmitFormValues = { values ->
                scope.launch {
                    busy = true
                    try {
                        val valuesJson = JSONObject()
                        values.forEach { (k, v) ->
                            when (v) {
                                is List<*> -> valuesJson.put(k, JSONArray(v))
                                else -> valuesJson.put(k, v)
                            }
                        }
                        withContext(Dispatchers.IO) {
                            engine.execute("form_fill", JSONObject().put("values", valuesJson).toString())
                        }
                        renderVersion++
                        status = "Form fields updated"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to fill form fields"
                    } finally {
                        busy = false
                    }
                }
            },
            onExportPdfToOffice = { format ->
                exportMode = "office:$format"
                val baseName = currentDocument.name.substringBeforeLast('.', currentDocument.name)
                exportDocumentLauncher.launch("$baseName.$format")
            },
            onExtractPdfPage = { pageOneBased ->
                exportMode = "extract:$pageOneBased"
                val baseName = currentDocument.name.substringBeforeLast('.', currentDocument.name)
                exportDocumentLauncher.launch("$baseName-page$pageOneBased.pdf")
            },
            wordPageSizes = wordPageSizes,
            wordEditMode = wordEditMode,
            wordCanUndo = wordCanUndo,
            wordCanRedo = wordCanRedo,
            wordDirty = wordDirty,
            wordSelectionState = wordSelectionState,
            wordFormatState = wordFormatState,
            wordPageSetup = wordPageSetup,
            wordColorChoices = wordColorChoices,
            wordReviewState = wordReviewState,
            wordFindState = wordFindState,
            wordTextBefore = wordTextBefore,
            wordSelectedText = wordSelectedText,
            wordTextAfter = wordTextAfter,
            wordIsMobileView = wordIsMobileView,
            wordIsDarkPage = wordIsDarkPage,
            wordComments = wordComments,
            wordCount = wordCount,
            onSetWordEditMode = { active ->
                wordEditMode = active
                if (active) {
                    scope.launch {
                        runCatching { syncWordState(refreshPages = false, refreshRender = false) }.let {}
                    }
                }
            },
            onWordTapPage = { page, x, y ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordTapAt(page.toUInt(), x, y, false) }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }.onFailure { status = it.message ?: "Tap failed" }
                }
            },
            onWordDoubleTapPage = { page, x, y ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordSelectAt(page.toUInt(), x, y, "word") }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }.onFailure { status = it.message ?: "Selection failed" }
                }
            },
            onWordLongPressPage = { page, x, y ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordSelectAt(page.toUInt(), x, y, "paragraph") }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }.onFailure { status = it.message ?: "Selection failed" }
                }
            },
            onWordDragSelectionHandle = { end, page, x, y ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.wordSetSelectionEnd(end, page.toUInt(), x, y)
                        }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }.onFailure { status = it.message ?: "Selection drag failed" }
                }
            },
            onWordCommitText = { text ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordTypeText(text) }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.onFailure { status = it.message ?: "Typing failed" }
                }
            },
            onWordDeleteSurrounding = { before, after ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.wordDeleteAround(before.coerceAtLeast(0).toUInt(), after.coerceAtLeast(0).toUInt())
                        }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.onFailure { status = it.message ?: "Delete failed" }
                }
            },
            onWordBackspace = {
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.execute("text.backspace", "{}") }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.let {}
                }
            },
            onWordDeleteForward = {
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.execute("text.delete", "{}") }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.let {}
                }
            },
            onWordEnter = {
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.execute("text.newParagraph", "{}") }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.let {}
                }
            },
            onWordTab = { shift ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.execute(if (shift) "text.backTab" else "text.tab", "{}")
                        }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.let {}
                }
            },
            onWordNavigateKey = { dir, extend ->
                val cmd = when (dir) {
                    WordNavKey.LEFT -> "caret.left"
                    WordNavKey.RIGHT -> "caret.right"
                    WordNavKey.UP -> "caret.up"
                    WordNavKey.DOWN -> "caret.down"
                    WordNavKey.HOME -> "caret.home"
                    WordNavKey.END -> "caret.end"
                    WordNavKey.PAGE_UP -> "caret.pageUp"
                    WordNavKey.PAGE_DOWN -> "caret.pageDown"
                }
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.execute(cmd, JSONObject().put("extend", extend).toString())
                        }
                        syncWordState(refreshPages = false, refreshRender = false)
                    }.let {}
                }
            },
            onWordShortcut = { combo ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordRunShortcut(combo) }
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.let {}
                }
            },
            onWordCommand = { cmd, args, _ ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute(cmd, args) }
                        syncWordState(refreshPages = true, refreshRender = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to run $cmd"
                    } finally {
                        busy = false
                    }
                }
            },
            onWordFind = { query, matchCase, wholeWord ->
                scope.launch {
                    runCatching {
                        val fv = withContext(Dispatchers.IO) {
                            engine.execute(
                                "edit.find",
                                JSONObject()
                                    .put("text", query)
                                    .put("matchCase", matchCase)
                                    .put("wholeWord", wholeWord)
                                    .toString()
                            )
                            engine.wordFindView()
                        }
                        wordFindState = parseWordFindState(fv)
                    }.onFailure { status = it.message ?: "Search failed" }
                }
            },
            onWordFindNext = {
                scope.launch {
                    runCatching {
                        val fv = withContext(Dispatchers.IO) {
                            engine.execute("edit.findNext", "{}")
                            engine.wordFindView()
                        }
                        wordFindState = parseWordFindState(fv)
                    }.let {}
                }
            },
            onWordFindPrev = {
                scope.launch {
                    runCatching {
                        val fv = withContext(Dispatchers.IO) {
                            engine.execute("edit.findPrevious", "{}")
                            engine.wordFindView()
                        }
                        wordFindState = parseWordFindState(fv)
                    }.let {}
                }
            },
            onWordReplace = { query, replacement, matchCase, wholeWord ->
                scope.launch {
                    runCatching {
                        val fv = withContext(Dispatchers.IO) {
                            engine.execute(
                                "edit.replace",
                                JSONObject()
                                    .put("text", query)
                                    .put("with", replacement)
                                    .put("matchCase", matchCase)
                                    .put("wholeWord", wholeWord)
                                    .toString()
                            )
                            engine.wordFindView()
                        }
                        wordFindState = parseWordFindState(fv)
                        syncWordState(refreshPages = true, refreshRender = true)
                    }.onFailure { status = it.message ?: "Replace failed" }
                }
            },
            onWordReplaceAll = { query, replacement, matchCase, wholeWord ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute(
                                "edit.replaceAll",
                                JSONObject()
                                    .put("text", query)
                                    .put("with", replacement)
                                    .put("matchCase", matchCase)
                                    .put("wholeWord", wholeWord)
                                    .toString()
                            )
                        }
                        val replaced = runCatching { JSONObject(raw).optInt("replaced", 0) }.getOrDefault(0)
                        wordFindState = withContext(Dispatchers.IO) { parseWordFindState(engine.wordFindView()) }
                        syncWordState(refreshPages = true, refreshRender = true)
                        status = "Replaced $replaced occurrences"
                    }.onFailure { status = it.message ?: "Replace all failed" }
                }
            },
            onWordClearFind = {
                scope.launch {
                    runCatching { withContext(Dispatchers.IO) { engine.wordClearFind() } }.let {}
                    wordFindState = WordFindState()
                }
            },
            onWordSetMobileView = { mobile, widthPt ->
                scope.launch {
                    busy = true
                    try {
                        val raw = withContext(Dispatchers.IO) {
                            engine.wordSetView(if (mobile) "mobile" else "print", widthPt)
                        }
                        val parsed = parseWordDocInfo(raw)
                        wordIsMobileView = mobile
                        wordPageSizes = parsed.pageSizes
                        document = currentDocument.copy(pages = parsed.pages)
                        syncWordState(refreshPages = false, refreshRender = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to switch view mode"
                    } finally {
                        busy = false
                    }
                }
            },
            onWordSetDarkPage = { dark ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.wordSetDark(dark) }
                        wordIsDarkPage = dark
                        renderVersion++
                    }.onFailure { status = it.message ?: "Unable to toggle dark pages" }
                }
            },
            onWordNewTemplate = { template ->
                scope.launch {
                    busy = true
                    try {
                        val raw = withContext(Dispatchers.IO) { engine.wordNew(template) }
                        val parsed = parseWordDocInfo(raw)
                        wordPageSizes = parsed.pageSizes
                        wordDirty = parsed.dirty
                        wordCanUndo = parsed.canUndo
                        wordCanRedo = parsed.canRedo
                        wordEditMode = false
                        wordIsMobileView = false
                        wordIsDarkPage = false
                        wordFindState = WordFindState()
                        wordComments = null
                        wordCount = null
                        document = currentDocument.copy(
                            name = "$template.docx",
                            pages = parsed.pages,
                            sourceUri = null
                        )
                        syncWordState(refreshPages = false, refreshRender = true)
                        status = "Created $template document"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to create template"
                    } finally {
                        busy = false
                    }
                }
            },
            onOpenWordComments = {
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) { engine.execute("review.comments", "{}") }
                        wordComments = parseWordComments(raw)
                    }.onFailure { status = it.message ?: "Unable to load comments" }
                }
            },
            onDismissWordComments = { wordComments = null },
            onAddWordComment = { text ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute("review.newComment", JSONObject().put("text", text).toString())
                            engine.execute("review.comments", "{}")
                        }
                        wordComments = parseWordComments(raw)
                        syncWordState(refreshPages = false, refreshRender = true)
                    }.onFailure { status = it.message ?: "Unable to add comment" }
                }
            },
            onReplyWordComment = { id, text ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute("review.reply", JSONObject().put("id", id).put("text", text).toString())
                            engine.execute("review.comments", "{}")
                        }
                        wordComments = parseWordComments(raw)
                        syncWordState(refreshPages = false, refreshRender = true)
                    }.onFailure { status = it.message ?: "Unable to reply to comment" }
                }
            },
            onResolveWordComment = { id, resolved ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute("review.resolveComment", JSONObject().put("id", id).put("value", resolved).toString())
                            engine.execute("review.comments", "{}")
                        }
                        wordComments = parseWordComments(raw)
                        syncWordState(refreshPages = false, refreshRender = true)
                    }.onFailure { status = it.message ?: "Unable to update comment" }
                }
            },
            onDeleteWordComment = { id ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute("review.deleteComment", JSONObject().put("id", id).toString())
                            engine.execute("review.comments", "{}")
                        }
                        wordComments = parseWordComments(raw)
                        syncWordState(refreshPages = false, refreshRender = true)
                    }.onFailure { status = it.message ?: "Unable to delete comment" }
                }
            },
            onOpenWordCount = { includeTextBoxes ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute(
                                "review.wordCount",
                                JSONObject().put("includeTextBoxes", includeTextBoxes).toString()
                            )
                        }
                        wordCount = parseWordWordCount(raw)
                    }.onFailure { status = it.message ?: "Unable to count words" }
                }
            },
            onDismissWordCount = { wordCount = null },
            excelViewport = excelViewport,
            excelSheetInfo = excelSheetInfo,
            excelSelection = excelSelection,
            excelSelectionStats = excelSelectionStats,
            excelFormatState = excelFormatState,
            excelColorChoices = excelColorChoices,
            excelFindResult = excelFindResult,
            excelFunctions = excelFunctions,
            excelFilterDialog = excelFilterDialog,
            onSelectSheet = { index ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("sheet.activate", JSONObject().put("sheet", index).toString())
                        }
                        excelWindow = intArrayOf(0, 0, 79, 19)
                        syncExcelState(refreshViewport = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to switch sheet"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelTapCell = { row, col ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.sheetSelect(row.toUInt(), col.toUInt(), false) }
                        syncExcelState(refreshViewport = false)
                    }.onFailure { status = it.message ?: "Selection failed" }
                }
            },
            onExcelDoubleTapCell = { row, col ->
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) { engine.sheetSelect(row.toUInt(), col.toUInt(), false) }
                        syncExcelState(refreshViewport = false)
                    }.onFailure { status = it.message ?: "Selection failed" }
                }
            },
            onExcelSelectRow = { row ->
                val maxCol = (excelViewport?.sheetView?.usedCols ?: 25).coerceAtLeast(25)
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.sheetSelectRange(row.toUInt(), 0u, row.toUInt(), maxCol.toUInt())
                        }
                        syncExcelState(refreshViewport = false)
                    }.let {}
                }
            },
            onExcelSelectCol = { col ->
                val maxRow = (excelViewport?.sheetView?.usedRows ?: 100).coerceAtLeast(100)
                scope.launch {
                    runCatching {
                        withContext(Dispatchers.IO) {
                            engine.sheetSelectRange(0u, col.toUInt(), maxRow.toUInt(), col.toUInt())
                        }
                        syncExcelState(refreshViewport = false)
                    }.let {}
                }
            },
            onExcelTapFilter = { row, col ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.sheetFilterColumn(row.toUInt(), col.toUInt())
                        }
                        val values = parseExcelFilterValuesJson(raw)
                        excelFilterDialog = Triple("Column ${excelColLetter(col)}", col, values)
                    }.onFailure { status = it.message ?: "Unable to load column filter" }
                }
            },
            onExcelRequestViewportWindow = { firstRow, firstCol, lastRow, lastCol ->
                val nextWindow = intArrayOf(firstRow, firstCol, lastRow, lastCol)
                excelWindow = nextWindow
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.spreadsheetViewport(
                                firstRow.coerceAtLeast(0).toUInt(),
                                firstCol.coerceAtLeast(0).toUInt(),
                                lastRow.coerceAtLeast(firstRow).toUInt(),
                                lastCol.coerceAtLeast(firstCol).toUInt()
                            )
                        }
                        excelViewport = parseExcelViewportJson(raw)
                    }.let {}
                }
            },
            onExcelCommitFormula = { input ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.sheetCommit(input, "down") }
                        syncExcelState(refreshViewport = true)
                        status = "Cell updated"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to update cell"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelCommand = { cmd, args ->
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute(cmd, args) }
                        syncExcelState(refreshViewport = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to run $cmd"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelFindNext = { what, matchCase, wholeCell, lookInFormulas, withinWorkbook ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute(
                                "edit.find",
                                JSONObject()
                                    .put("what", what)
                                    .put("matchCase", matchCase)
                                    .put("wholeCell", wholeCell)
                                    .put("lookIn", if (lookInFormulas) "formulas" else "values")
                                    .put("within", if (withinWorkbook) "workbook" else "sheet")
                                    .toString()
                            )
                        }
                        excelFindResult = parseExcelFindResultJson(raw)
                        syncExcelState(refreshViewport = true)
                    }.onFailure { status = it.message ?: "Find failed" }
                }
            },
            onExcelReplace = { what, withText, matchCase, wholeCell, all, withinWorkbook ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute(
                                "edit.replace",
                                JSONObject()
                                    .put("what", what)
                                    .put("with", withText)
                                    .put("matchCase", matchCase)
                                    .put("wholeCell", wholeCell)
                                    .put("all", all)
                                    .put("within", if (withinWorkbook) "workbook" else "sheet")
                                    .toString()
                            )
                        }
                        excelFindResult = parseExcelFindResultJson(raw)
                        syncExcelState(refreshViewport = true)
                    }.onFailure { status = it.message ?: "Replace failed" }
                }
            },
            onExcelSearchFunctions = { query ->
                scope.launch {
                    runCatching {
                        val raw = withContext(Dispatchers.IO) {
                            engine.execute("formulas.functions", JSONObject().put("search", query).toString())
                        }
                        excelFunctions = parseExcelFunctionsJson(raw)
                    }.let {}
                }
            },
            onExcelDismissFilter = { excelFilterDialog = null },
            onExcelApplyFilter = { colIdx, selectedValues, includeBlanks ->
                scope.launch {
                    busy = true
                    try {
                        val arr = JSONArray().apply { selectedValues.forEach { put(it) } }
                        withContext(Dispatchers.IO) {
                            engine.execute(
                                "data.filterBy",
                                JSONObject()
                                    .put("column", excelColLetter(colIdx))
                                    .put("values", arr)
                                    .put("blanks", includeBlanks)
                                    .toString()
                            )
                        }
                        syncExcelState(refreshViewport = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to apply filter"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelClearFilter = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) { engine.execute("data.clearFilter", "{}") }
                        syncExcelState(refreshViewport = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to clear filter"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelSortColumn = { colIdx, ascending ->
                scope.launch {
                    busy = true
                    try {
                        val colLetter = excelColLetter(colIdx)
                        withContext(Dispatchers.IO) {
                            engine.sheetSelect(0u, colIdx.toUInt(), false)
                            engine.execute(
                                if (ascending) "data.sortAscending" else "data.sortDescending",
                                JSONObject().put("column", colLetter).toString()
                            )
                        }
                        syncExcelState(refreshViewport = true)
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to sort column"
                    } finally {
                        busy = false
                    }
                }
            },
            onExcelClearFind = { excelFindResult = null },
            onExcelExportPdfFitToPage = {
                exportMode = "sheet_pdf_fit"
                val baseName = currentDocument.name.substringBeforeLast('.', currentDocument.name)
                exportDocumentLauncher.launch("$baseName.pdf")
            },
            richSlides = richSlides
        )
    } else if (showSettings) {
        SettingsScreen(
            currentVersion = currentVersion,
            isCheckingUpdates = isCheckingUpdates,
            themeState = themeState,
            hasStoragePermission = hasStoragePermission,
            canInstallUpdates = updater.canInstallPackages(),
            onThemeChange = onThemeChange,
            onPureBlackChange = onPureBlackChange,
            onDynamicColorChange = onDynamicColorChange,
            onAccentColorChange = onAccentColorChange,
            onLiquidGlassChange = onLiquidGlassChange,
            onRequestStoragePermission = { requestStoragePermission() },
            onOpenInstallPermissionSettings = {
                installPermissionLauncher.launch(updater.installPermissionIntent())
            },
            onCheckForUpdates = { checkForUpdatesManually() },
            onBack = { showSettings = false }
        )
    } else {
        DocoraMainTabs(
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            busy = busy,
            themeState = themeState,
            filteredSortedDocs = filteredSortedDocs,
            isScanning = isScanning,
            scanError = scanError,
            hasStoragePermission = hasStoragePermission,
            hasFolderAccess = hasFolderAccess,
            sortOption = sortOption,
            filterCategory = filterCategory,
            viewMode = viewMode,
            filesListState = filesListState,
            filesGridState = filesGridState,
            recentDocs = recentDocs,
            recentFilter = recentFilter,
            recentListState = recentListState,
            onSelectRecentFilter = { recentFilter = it },
            onSortChange = { updatePreferences(newSort = it) },
            onFilterChange = { updatePreferences(newFilter = it) },
            onViewModeChange = { updatePreferences(newViewMode = it) },
            onRescan = { refreshLibrary() },
            onRequestStoragePermission = { requestStoragePermission() },
            onAddFolder = { addFolderLauncher.launch(null) },
            onOpenDocumentClick = { openDocumentLauncher.launch(SupportedFormatsSpec.openDocumentMimeTypes) },
            onOpenDocument = { doc -> openUri(doc.uri) },
            onShareDocument = { doc -> repository.shareDocument(doc) },
            onRenameDocument = { doc, newName ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { repository.renameDocument(doc, newName) }
                    if (ok) refreshLibrary()
                    else openError = "Unable to rename \"${doc.name}\"."
                }
            },
            onDeleteDocument = { doc ->
                scope.launch {
                    val ok = withContext(Dispatchers.IO) { repository.deleteDocument(doc) }
                    if (ok) {
                        recentDocs = withContext(Dispatchers.IO) {
                            repository.removeRecentDocument(doc.uri.toString())
                        }
                        refreshLibrary()
                    } else {
                        openError = "Unable to delete \"${doc.name}\"."
                    }
                }
            },
            onOpenRecent = { item ->
                scope.launch {
                    val uri = Uri.parse(item.uriString)
                    val accessible = withContext(Dispatchers.IO) { repository.isUriAccessible(uri) }
                    if (accessible) openUri(uri)
                    else unavailableRecent = item
                }
            },
            onRemoveRecent = { item ->
                scope.launch {
                    recentDocs = withContext(Dispatchers.IO) {
                        repository.removeRecentDocument(item.uriString)
                    }
                }
            },
            onClearAllRecent = {
                scope.launch {
                    recentDocs = withContext(Dispatchers.IO) {
                        repository.clearRecentDocuments()
                    }
                }
            },
            onSettingsClick = { showSettings = true }
        )
    }

    DocoraAppDialogs(
        isDownloadingUpdate = isDownloadingUpdate,
        availableUpdate = availableUpdate,
        downloadedApk = downloadedApk,
        currentVersion = currentVersion,
        downloadBytes = downloadBytes,
        downloadTotalBytes = downloadTotalBytes,
        showUpToDate = showUpToDate,
        passwordPrompt = passwordPrompt,
        busy = busy,
        unavailableRecent = unavailableRecent,
        openError = openError,
        commandOutput = commandOutput,
        onCancelDownload = {
            downloadJob?.cancel()
            isDownloadingUpdate = false
        },
        onDownloadOrOpenUpdate = { startUpdateDownload(it) },
        onInstallUpdate = { installOrRequestPermission(it) },
        onDismissUpdate = {
            availableUpdate = null
            downloadedApk = null
        },
        onDismissUpToDate = { showUpToDate = false },
        onDismissPassword = { passwordPrompt = null },
        onSubmitPassword = { prompt, passwordDraft ->
            openCopiedDocument(
                uri = prompt.uri,
                path = prompt.path,
                name = prompt.name,
                sizeBytes = prompt.sizeBytes,
                ext = prompt.extension,
                password = passwordDraft
            )
        },
        onDismissUnavailableRecent = { unavailableRecent = null },
        onRemoveUnavailableRecent = { target ->
            unavailableRecent = null
            scope.launch {
                recentDocs = withContext(Dispatchers.IO) {
                    repository.removeRecentDocument(target.uriString)
                }
            }
        },
        onDismissOpenError = { openError = null },
        onDismissCommandOutput = { commandOutput = null }
    )
}

@Composable
private fun DocoraMainTabs(
    selectedTab: DocTab,
    onSelectTab: (DocTab) -> Unit,
    busy: Boolean,
    themeState: ThemeState,
    filteredSortedDocs: List<DeviceDocument>,
    isScanning: Boolean,
    scanError: String?,
    hasStoragePermission: Boolean,
    hasFolderAccess: Boolean,
    sortOption: SortOption,
    filterCategory: DocCategory?,
    viewMode: FileViewMode,
    filesListState: androidx.compose.foundation.lazy.LazyListState,
    filesGridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    recentDocs: List<RecentDocument>,
    recentFilter: DocCategory?,
    recentListState: androidx.compose.foundation.lazy.LazyListState,
    onSelectRecentFilter: (DocCategory?) -> Unit,
    onSortChange: (SortOption) -> Unit,
    onFilterChange: (DocCategory?) -> Unit,
    onViewModeChange: (FileViewMode) -> Unit,
    onRescan: () -> Unit,
    onRequestStoragePermission: () -> Unit,
    onAddFolder: () -> Unit,
    onOpenDocumentClick: () -> Unit,
    onOpenDocument: (DeviceDocument) -> Unit,
    onShareDocument: (DeviceDocument) -> Unit,
    onRenameDocument: (DeviceDocument, String) -> Unit,
    onDeleteDocument: (DeviceDocument) -> Unit,
    onOpenRecent: (RecentDocument) -> Unit,
    onRemoveRecent: (RecentDocument) -> Unit,
    onClearAllRecent: () -> Unit,
    onSettingsClick: () -> Unit
) {
    val navBottomInset = PaddingValues(bottom = 92.dp)
    val glassBackdrop = rememberGlassBackdrop()
    Box(modifier = Modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .docoraGlassBackdrop(glassBackdrop, enabled = themeState.liquidGlass)
                .background(DocoraColors.Background)
        ) {
            when (selectedTab) {
                DocTab.HOME -> HomeScreen(
                    busy = busy,
                    bottomInset = navBottomInset,
                    onOpenDocumentClick = onOpenDocumentClick,
                    onSettingsClick = onSettingsClick,
                    modifier = Modifier.navigationBarsPadding()
                )
                DocTab.FILES -> FilesScreen(
                    documents = filteredSortedDocs,
                    isScanning = isScanning,
                    scanError = scanError,
                    hasStoragePermission = hasStoragePermission,
                    hasFolderAccess = hasFolderAccess,
                    sortOption = sortOption,
                    filterCategory = filterCategory,
                    viewMode = viewMode,
                    listState = filesListState,
                    gridState = filesGridState,
                    bottomInset = navBottomInset,
                    onSortChange = onSortChange,
                    onFilterChange = onFilterChange,
                    onViewModeChange = onViewModeChange,
                    onRescan = onRescan,
                    onRequestStoragePermission = onRequestStoragePermission,
                    onAddFolder = onAddFolder,
                    onOpenDocument = onOpenDocument,
                    onShareDocument = onShareDocument,
                    onRenameDocument = onRenameDocument,
                    onDeleteDocument = onDeleteDocument,
                    onSettingsClick = onSettingsClick,
                    modifier = Modifier.navigationBarsPadding()
                )
                DocTab.RECENT -> RecentScreen(
                    recentDocuments = recentDocs,
                    selectedCategory = recentFilter,
                    listState = recentListState,
                    bottomInset = navBottomInset,
                    onSelectCategory = onSelectRecentFilter,
                    onOpenRecent = onOpenRecent,
                    onRemoveRecent = onRemoveRecent,
                    onClearAllRecent = onClearAllRecent,
                    onOpenPicker = onOpenDocumentClick,
                    onSettingsClick = onSettingsClick,
                    modifier = Modifier.navigationBarsPadding()
                )
            }
        }

        CompositionLocalProvider(LocalGlassBackdrop provides glassBackdrop) {
            FloatingPillNavigation(
                selectedTab = selectedTab,
                onSelectTab = onSelectTab,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}

@Composable
private fun DocoraAppDialogs(
    isDownloadingUpdate: Boolean,
    availableUpdate: AppReleaseInfo?,
    downloadedApk: File?,
    currentVersion: String,
    downloadBytes: Long,
    downloadTotalBytes: Long,
    showUpToDate: Boolean,
    passwordPrompt: PasswordPromptState?,
    busy: Boolean,
    unavailableRecent: RecentDocument?,
    openError: String?,
    commandOutput: Pair<String, String>?,
    onCancelDownload: () -> Unit,
    onDownloadOrOpenUpdate: (AppReleaseInfo) -> Unit,
    onInstallUpdate: (File) -> Unit,
    onDismissUpdate: () -> Unit,
    onDismissUpToDate: () -> Unit,
    onDismissPassword: () -> Unit,
    onSubmitPassword: (PasswordPromptState, String) -> Unit,
    onDismissUnavailableRecent: () -> Unit,
    onRemoveUnavailableRecent: (RecentDocument) -> Unit,
    onDismissOpenError: () -> Unit,
    onDismissCommandOutput: () -> Unit
) {
    if (isDownloadingUpdate && availableUpdate != null) {
        DownloadProgressDialog(
            versionName = availableUpdate.versionName,
            downloadedBytes = downloadBytes,
            totalBytes = downloadTotalBytes,
            onCancel = onCancelDownload
        )
    } else if (availableUpdate != null) {
        UpdateAvailableDialog(
            release = availableUpdate,
            currentVersion = currentVersion,
            isDownloaded = downloadedApk != null && downloadedApk.exists(),
            onDownloadOrOpen = { onDownloadOrOpenUpdate(availableUpdate) },
            onInstall = {
                if (downloadedApk != null && downloadedApk.exists()) {
                    onInstallUpdate(downloadedApk)
                }
            },
            onDismiss = onDismissUpdate
        )
    }

    if (showUpToDate) {
        UpToDateDialog(
            currentVersion = currentVersion,
            onDismiss = onDismissUpToDate
        )
    }

    passwordPrompt?.let { prompt ->
        val passwordState = rememberTextFieldState("")
        LaunchedEffect(prompt.path, prompt.wrongPassword) {
            passwordState.edit { replace(0, length, "") }
        }
        val passwordDraft = passwordState.text.toString()
        AlertDialog(
            onDismissRequest = onDismissPassword,
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text(stringResource(R.string.dialog_password_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Column {
                    Text(
                        stringResource(R.string.dialog_password_message, prompt.name),
                        style = MaterialTheme.typography.bodyMedium,
                        color = DocoraColors.TextSecondary
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedSecureTextField(
                        state = passwordState,
                        label = { Text(stringResource(R.string.dialog_password_label)) },
                        isError = prompt.wrongPassword,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (prompt.wrongPassword) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            stringResource(R.string.dialog_password_wrong),
                            style = MaterialTheme.typography.bodySmall,
                            color = DocoraColors.Error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = passwordDraft.isNotEmpty() && !busy,
                    onClick = { onSubmitPassword(prompt, passwordDraft) }
                ) { Text(stringResource(R.string.action_open)) }
            },
            dismissButton = {
                TextButton(onClick = onDismissPassword) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    unavailableRecent?.let { item ->
        AlertDialog(
            onDismissRequest = onDismissUnavailableRecent,
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text(stringResource(R.string.dialog_file_unavailable_title), style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    stringResource(R.string.dialog_file_unavailable_message, item.name),
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(onClick = { onRemoveUnavailableRecent(item) }) {
                    Text(stringResource(R.string.recent_remove), color = DocoraColors.Error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissUnavailableRecent) { Text(stringResource(R.string.action_cancel)) }
            }
        )
    }

    openError?.let { message ->
        AlertDialog(
            onDismissRequest = onDismissOpenError,
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text(stringResource(R.string.dialog_action_unavailable_title), style = MaterialTheme.typography.titleLarge) },
            text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = onDismissOpenError) { Text(stringResource(R.string.action_ok)) }
            }
        )
    }

    commandOutput?.let { (title, body) ->
        ReadableOutputDialog(
            title = title,
            body = body,
            onDismiss = onDismissCommandOutput
        )
    }
}

private fun parsePdfBookmarksJson(raw: String): List<PdfBookmarkItem> {
    if (raw.isBlank() || raw == "null") return emptyList()
    val arr = JSONArray(raw)
    return List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        PdfBookmarkItem(
            title = o.optString("title"),
            level = o.optInt("level", 0),
            page = if (o.isNull("page")) null else o.optInt("page")
        )
    }
}

private fun parsePdfCommentsJson(raw: String): List<PdfCommentItem> {
    if (raw.isBlank() || raw == "null") return emptyList()
    val arr = JSONArray(raw)
    return List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        PdfCommentItem(
            page = o.optInt("page", 0),
            index = o.optInt("index", 0),
            kind = o.optString("kind", o.optString("subtype", "Note")),
            contents = o.optString("contents").takeIf { it != "null" }.orEmpty()
        )
    }
}

private fun parsePdfWidgetsJson(raw: String): List<PdfFormWidget> {
    if (raw.isBlank() || raw == "null") return emptyList()
    val arr = JSONArray(raw)
    return List(arr.length()) { i ->
        val o = arr.getJSONObject(i)
        val rectArr = o.optJSONArray("rect")
        val rect = if (rectArr != null) {
            List(rectArr.length()) { j -> rectArr.optDouble(j, 0.0).toFloat() }
        } else emptyList()
        val optsArr = o.optJSONArray("options")
        val options = if (optsArr != null) {
            List(optsArr.length()) { j ->
                val opt = optsArr.getJSONObject(j)
                PdfFormOption(
                    exportValue = opt.optString("export", ""),
                    label = opt.optString("label", "")
                )
            }
        } else emptyList()
        PdfFormWidget(
            field = o.optString("field", "Field ${i + 1}"),
            kind = o.optString("kind", "text"),
            page = o.optInt("page", 0),
            rect = rect,
            exportValue = o.optString("export", ""),
            on = o.optBoolean("on", false),
            value = o.optString("value", "").takeIf { it != "null" }.orEmpty(),
            options = options,
            readOnly = o.optBoolean("readOnly", false),
            multiline = o.optBoolean("multiline", false),
            password = o.optBoolean("password", false),
            maxLength = if (o.isNull("maxLength")) null else o.optInt("maxLength"),
            editable = o.optBoolean("editable", true),
            multiSelect = o.optBoolean("multiSelect", false)
        )
    }
}

private const val MAX_CANVAS_BITMAP_BYTES = 64L * 1024L * 1024L
private const val MAX_CANVAS_BITMAP_EDGE = 4096

private fun RenderedPage.toBitmap(): Bitmap {
    val w = width.toInt()
    val h = height.toInt()
    val output = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    output.copyPixelsFromBuffer(java.nio.ByteBuffer.wrap(rgba))
    val bytes = w.toLong() * h.toLong() * 4L
    if (bytes <= MAX_CANVAS_BITMAP_BYTES && w <= MAX_CANVAS_BITMAP_EDGE && h <= MAX_CANVAS_BITMAP_EDGE) {
        return output
    }
    val edgeScale = MAX_CANVAS_BITMAP_EDGE.toDouble() / maxOf(w, h).toDouble()
    val areaScale = kotlin.math.sqrt(MAX_CANVAS_BITMAP_BYTES.toDouble() / bytes.toDouble())
    val scale = minOf(edgeScale, areaScale).coerceAtMost(1.0)
    val scaledW = (w * scale).toInt().coerceAtLeast(1)
    val scaledH = (h * scale).toInt().coerceAtLeast(1)
    val scaled = Bitmap.createScaledBitmap(output, scaledW, scaledH, true)
    if (scaled !== output) output.recycle()
    return scaled
}

internal fun cellReference(row: Int, column: Int): String {
    var index = column + 1
    val letters = StringBuilder()
    while (index > 0) {
        val remainder = (index - 1) % 26
        letters.insert(0, ('A'.code + remainder).toChar())
        index = (index - 1) / 26
    }
    return "$letters${row + 1}"
}
