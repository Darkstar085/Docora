package com.sipun.docora

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sipun.docora.data.DocoraRepository
import com.sipun.docora.data.FilesPreferences
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.DocTab
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.OpenDocument
import com.sipun.docora.model.PresentationSlide
import com.sipun.docora.model.RecentDocument
import com.sipun.docora.model.SheetCell
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.SupportedFormatsSpec
import com.sipun.docora.model.filterAndSortDocuments
import com.sipun.docora.ui.components.FloatingPillNavigation
import com.sipun.docora.ui.components.SettingsPlaceholderDialog
import com.sipun.docora.ui.screens.DocumentViewerScreen
import com.sipun.docora.ui.screens.FilesScreen
import com.sipun.docora.ui.screens.HomeScreen
import com.sipun.docora.ui.screens.RecentScreen
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.util.Locale

class MainActivity : ComponentActivity() {
    private val engine by lazy { DocoraSession() }
    private val repository by lazy { DocoraRepository(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        setContent {
            DocoraTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = DocoraColors.Background
                ) {
                    DocoraApp(repository = repository, engine = engine)
                }
            }
        }
    }
}

@Composable
private fun DocoraApp(repository: DocoraRepository, engine: DocoraSession) {
    val scope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableStateOf(DocTab.HOME) }
    var showSettings by remember { mutableStateOf(false) }

    val initialPrefs = remember { repository.loadFilesPreferences() }
    var sortOption by remember { mutableStateOf(initialPrefs.sortOption) }
    var filterCategory by remember { mutableStateOf(initialPrefs.filterCategory) }
    var viewMode by remember { mutableStateOf(initialPrefs.viewMode) }
    var recentFilter by remember { mutableStateOf<DocCategory?>(null) }

    var allDeviceDocs by remember { mutableStateOf<List<DeviceDocument>>(emptyList()) }
    var isScanning by remember { mutableStateOf(false) }
    var scanError by remember { mutableStateOf<String?>(null) }
    var hasFolderAccess by remember { mutableStateOf(repository.hasPersistedFolders()) }

    var recentDocs by remember { mutableStateOf(repository.loadRecentDocuments()) }
    var unavailableRecent by remember { mutableStateOf<RecentDocument?>(null) }
    var openError by remember { mutableStateOf<String?>(null) }

    var document by remember { mutableStateOf<OpenDocument?>(null) }
    var bitmap by remember { mutableStateOf<Bitmap?>(null) }
    var cells by remember { mutableStateOf<List<SheetCell>>(emptyList()) }
    var slides by remember { mutableStateOf<List<PresentationSlide>>(emptyList()) }
    var page by remember { mutableIntStateOf(0) }
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("") }
    var editingCell by remember { mutableStateOf<SheetCell?>(null) }
    var editCellValue by remember { mutableStateOf("") }
    var wordText by remember { mutableStateOf("") }
    var showWordEditor by remember { mutableStateOf(false) }

    val filesListState = rememberLazyListState()
    val filesGridState = rememberLazyGridState()
    val recentListState = rememberLazyListState()

    fun refreshLibrary() {
        scope.launch {
            isScanning = true
            scanError = null
            try {
                val scanned = withContext(Dispatchers.IO) { repository.scanDeviceDocuments() }
                allDeviceDocs = scanned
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

    fun openUri(uri: Uri) {
        scope.launch {
            busy = true
            try {
                withContext(Dispatchers.IO) { repository.tryPersistDocumentPermission(uri) }
                val copied = withContext(Dispatchers.IO) { repository.copyDocument(uri) }
                val ext = copied.name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                val (format, pageCount) = if (ext == "pptx") {
                    slides = withContext(Dispatchers.IO) { repository.readPresentation(copied.file) }
                    "presentation" to slides.size
                } else {
                    slides = emptyList()
                    val info = withContext(Dispatchers.IO) {
                        JSONObject(engine.open(copied.file.absolutePath))
                    }
                    info.optString("format") to info.optInt("pages")
                }
                document = OpenDocument(copied.name, copied.file.absolutePath, format, pageCount, uri)
                page = 0
                bitmap = null
                cells = emptyList()
                status = "Opened ${copied.name}"

                val category = DocCategory.fromExtension(ext) ?: when (format) {
                    "pdf" -> DocCategory.PDF
                    "presentation" -> DocCategory.PRESENTATION
                    "spreadsheet" -> DocCategory.SPREADSHEET
                    else -> DocCategory.WORD
                }
                recentDocs = withContext(Dispatchers.IO) {
                    repository.addRecentDocument(
                        RecentDocument(
                            uriString = uri.toString(),
                            name = copied.name,
                            extension = ext,
                            category = category,
                            sizeBytes = copied.sizeBytes,
                            lastOpenedMillis = System.currentTimeMillis()
                        )
                    )
                }
            } catch (error: Exception) {
                document = null
                openError = error.message ?: "Unable to open this document."
            } finally {
                busy = false
            }
        }
    }

    val openDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            openUri(uri)
        }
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

    val context = androidx.compose.ui.platform.LocalContext.current
    val exportDocumentLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("*/*")
    ) { uri ->
        val current = document
        if (uri != null && current != null) {
            scope.launch {
                busy = true
                try {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri, "wt")?.use { output ->
                            if (current.format == "presentation") {
                                File(current.path).inputStream().use { it.copyTo(output) }
                            } else {
                                val extension = current.name.substringAfterLast('.', "")
                                    .takeIf { it.matches(Regex("[A-Za-z0-9]{1,10}")) } ?: "bin"
                                val temporary = File.createTempFile("docora-export-", ".$extension", context.cacheDir)
                                try {
                                    engine.save(temporary.absolutePath)
                                    temporary.inputStream().use { it.copyTo(output) }
                                } finally {
                                    temporary.delete()
                                }
                            }
                        } ?: error("Unable to write to the selected location.")
                    }
                    status = "Saved a copy."
                } catch (error: Exception) {
                    status = error.message ?: "Unable to save the document."
                } finally {
                    busy = false
                }
            }
        }
    }

    LaunchedEffect(document?.path, page) {
        val current = document ?: return@LaunchedEffect
        if (current.format == "pdf" || current.format == "word") {
            bitmap = withContext(Dispatchers.IO) {
                runCatching { engine.renderPage(page.toUInt(), 1.35f).toBitmap() }.getOrNull()
            }
        }
    }

    LaunchedEffect(document?.path, document?.format) {
        if (document?.format == "spreadsheet") {
            cells = withContext(Dispatchers.IO) { repository.readCells(engine) }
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

    BackHandler(enabled = showSettings || unavailableRecent != null || openError != null || document != null || selectedTab != DocTab.HOME) {
        when {
            showSettings -> showSettings = false
            unavailableRecent != null -> unavailableRecent = null
            openError != null -> openError = null
            document != null -> {
                document = null
                bitmap = null
                cells = emptyList()
                slides = emptyList()
            }
            selectedTab != DocTab.HOME -> selectedTab = DocTab.HOME
        }
    }

    val currentDocument = document
    if (currentDocument != null) {
        DocumentViewerScreen(
            document = currentDocument,
            page = page,
            bitmap = bitmap,
            cells = cells,
            slides = slides,
            busy = busy,
            status = status,
            editingCell = editingCell,
            editCellValue = editCellValue,
            showWordEditor = showWordEditor,
            wordText = wordText,
            cellReference = repository::cellReference,
            onBack = {
                document = null
                bitmap = null
                cells = emptyList()
                slides = emptyList()
            },
            onPreviousPage = { page = (page - 1).coerceAtLeast(0) },
            onNextPage = { page = (page + 1).coerceAtMost((currentDocument.pages - 1).coerceAtLeast(0)) },
            onOpenWordEditor = { showWordEditor = true },
            onDismissWordEditor = { showWordEditor = false },
            onWordTextChange = { wordText = it },
            onInsertWordText = {
                scope.launch {
                    busy = true
                    try {
                        withContext(Dispatchers.IO) {
                            engine.execute("text.insert", JSONObject().put("text", wordText).toString())
                        }
                        bitmap = withContext(Dispatchers.IO) {
                            engine.renderPage(page.toUInt(), 1.35f).toBitmap()
                        }
                        wordText = ""
                        showWordEditor = false
                        status = "Text inserted"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to insert text"
                    } finally {
                        busy = false
                    }
                }
            },
            onSelectCell = { cell ->
                editingCell = cell
                editCellValue = cell.text
            },
            onDismissCellEditor = { editingCell = null },
            onEditCellValueChange = { editCellValue = it },
            onApplyCellEdit = {
                val selected = editingCell ?: return@DocumentViewerScreen
                scope.launch {
                    busy = true
                    try {
                        val args = JSONObject()
                            .put("cell", repository.cellReference(selected.row, selected.column))
                            .put("input", editCellValue)
                            .toString()
                        withContext(Dispatchers.IO) { engine.execute("cell.set", args) }
                        cells = withContext(Dispatchers.IO) { repository.readCells(engine) }
                        editingCell = null
                        status = "Cell updated"
                    } catch (error: Exception) {
                        status = error.message ?: "Unable to update cell"
                    } finally {
                        busy = false
                    }
                }
            },
            onSaveCopy = { exportDocumentLauncher.launch(currentDocument.name) },
            onRefresh = {
                scope.launch {
                    busy = true
                    try {
                        when (currentDocument.format) {
                            "spreadsheet" -> cells = withContext(Dispatchers.IO) { repository.readCells(engine) }
                            "presentation" -> status = "PowerPoint preview is read-only"
                            else -> bitmap = withContext(Dispatchers.IO) {
                                engine.renderPage(page.toUInt(), 1.35f).toBitmap()
                            }
                        }
                        status = "Document refreshed"
                    } catch (error: Exception) {
                        status = error.message ?: "Refresh failed"
                    } finally {
                        busy = false
                    }
                }
            }
        )
    } else {
        val navBottomInset = PaddingValues(bottom = 92.dp)
        Box(modifier = Modifier.fillMaxSize()) {
            when (selectedTab) {
                DocTab.HOME -> HomeScreen(
                    busy = busy,
                    bottomInset = navBottomInset,
                    onOpenDocumentClick = {
                        openDocumentLauncher.launch(SupportedFormatsSpec.openDocumentMimeTypes)
                    },
                    onSettingsClick = { showSettings = true },
                    modifier = Modifier.navigationBarsPadding()
                )
                DocTab.FILES -> FilesScreen(
                    documents = filteredSortedDocs,
                    isScanning = isScanning,
                    scanError = scanError,
                    hasFolderAccess = hasFolderAccess,
                    sortOption = sortOption,
                    filterCategory = filterCategory,
                    viewMode = viewMode,
                    listState = filesListState,
                    gridState = filesGridState,
                    bottomInset = navBottomInset,
                    onSortChange = { updatePreferences(newSort = it) },
                    onFilterChange = { updatePreferences(newFilter = it) },
                    onViewModeChange = { updatePreferences(newViewMode = it) },
                    onRescan = { refreshLibrary() },
                    onAddFolder = { addFolderLauncher.launch(null) },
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
                    onSettingsClick = { showSettings = true },
                    modifier = Modifier.navigationBarsPadding()
                )
                DocTab.RECENT -> RecentScreen(
                    recentDocuments = recentDocs,
                    selectedCategory = recentFilter,
                    listState = recentListState,
                    bottomInset = navBottomInset,
                    onSelectCategory = { recentFilter = it },
                    onOpenRecent = { item ->
                        scope.launch {
                            val uri = Uri.parse(item.uriString)
                            val accessible = withContext(Dispatchers.IO) { repository.isUriAccessible(uri) }
                            if (accessible) {
                                openUri(uri)
                            } else {
                                unavailableRecent = item
                            }
                        }
                    },
                    onRemoveRecent = { item ->
                        scope.launch {
                            recentDocs = withContext(Dispatchers.IO) {
                                repository.removeRecentDocument(item.uriString)
                            }
                        }
                    },
                    onOpenPicker = {
                        openDocumentLauncher.launch(SupportedFormatsSpec.openDocumentMimeTypes)
                    },
                    onSettingsClick = { showSettings = true },
                    modifier = Modifier.navigationBarsPadding()
                )
            }

            FloatingPillNavigation(
                selectedTab = selectedTab,
                onSelectTab = { selectedTab = it },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showSettings) {
        SettingsPlaceholderDialog(onDismiss = { showSettings = false })
    }

    unavailableRecent?.let { item ->
        AlertDialog(
            onDismissRequest = { unavailableRecent = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("File unavailable", style = MaterialTheme.typography.titleLarge) },
            text = {
                Text(
                    "\"${item.name}\" can no longer be accessed. It may have been moved, deleted, or had its permission revoked.",
                    style = MaterialTheme.typography.bodyLarge
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val target = item
                        unavailableRecent = null
                        scope.launch {
                            recentDocs = withContext(Dispatchers.IO) {
                                repository.removeRecentDocument(target.uriString)
                            }
                        }
                    }
                ) { Text("Remove from Recent", color = DocoraColors.Error) }
            },
            dismissButton = {
                TextButton(onClick = { unavailableRecent = null }) { Text("Cancel") }
            }
        )
    }

    openError?.let { message ->
        AlertDialog(
            onDismissRequest = { openError = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Action unavailable", style = MaterialTheme.typography.titleLarge) },
            text = { Text(message, style = MaterialTheme.typography.bodyLarge) },
            confirmButton = {
                TextButton(onClick = { openError = null }) { Text("OK") }
            }
        )
    }
}

private fun com.sipun.docora.engine.RenderedPage.toBitmap(): Bitmap {
    val output = Bitmap.createBitmap(width.toInt(), height.toInt(), Bitmap.Config.ARGB_8888)
    val pixels = IntArray(width.toInt() * height.toInt())
    for (index in pixels.indices) {
        val offset = index * 4
        val red = rgba[offset].toInt() and 0xff
        val green = rgba[offset + 1].toInt() and 0xff
        val blue = rgba[offset + 2].toInt() and 0xff
        val alpha = rgba[offset + 3].toInt() and 0xff
        pixels[index] = (alpha shl 24) or (red shl 16) or (green shl 8) or blue
    }
    output.setPixels(pixels, 0, width.toInt(), 0, 0, width.toInt(), height.toInt())
    return output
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
