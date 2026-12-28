package com.sipun.docora.data

import android.Manifest
import android.content.ContentResolver
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import android.text.Layout
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.StaticLayout
import android.text.TextPaint
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.PresentationSlide
import com.sipun.docora.model.RecentDocument
import com.sipun.docora.model.SheetCell
import com.sipun.docora.model.SheetColumn
import com.sipun.docora.model.SheetRow
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.SpreadsheetViewportData
import com.sipun.docora.model.SupportedFormatsSpec
import org.json.JSONArray
import org.json.JSONObject
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import java.io.File
import java.io.OutputStream
import java.nio.file.Files
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipFile
import javax.xml.XMLConstants
import javax.xml.parsers.DocumentBuilderFactory

data class FilesPreferences(
    val sortOption: SortOption = SortOption.DATE_NEWEST,
    val filterCategory: DocCategory? = null,
    val viewMode: FileViewMode = FileViewMode.LIST
)

data class CopiedDocument(
    val name: String,
    val file: File,
    val sizeBytes: Long
)

data class PptxTextRun(
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val fontSizePt: Float? = null,
    val colorHex: String? = null
)

sealed class PptxBlock {
    data class Paragraph(
        val runs: List<PptxTextRun>,
        val isBullet: Boolean = false,
        val bulletChar: String? = null,
        val isNumbered: Boolean = false,
        val numberIndex: Int? = null,
        val level: Int = 0,
        val alignment: String? = null
    ) : PptxBlock() {
        val text: String get() = runs.joinToString("") { it.text }
    }

    data class Table(
        val rows: List<List<String>>
    ) : PptxBlock()

    data class Shape(
        val presetName: String,
        val text: String,
        val fillColorHex: String? = null
    ) : PptxBlock()
}

data class PptxSlideDetail(
    val title: String,
    val subtitle: String = "",
    val blocks: List<PptxBlock> = emptyList(),
    val speakerNotes: String = "",
    val layoutName: String = "",
    val backgroundColorHex: String? = null,
    val slideWidthPt: Float = 960f,
    val slideHeightPt: Float = 540f,
    val flatParagraphs: List<String> = emptyList(),
    val searchText: String = ""
)

class DocoraRepository(private val context: Context) {
    private val prefs = context.getSharedPreferences("docora_ui_prefs", Context.MODE_PRIVATE)
    private val recentFile = File(context.filesDir, "recent_documents.json")

    fun loadFilesPreferences(): FilesPreferences {
        val sort = prefs.getString("sort_option", null)
            ?.let { runCatching { SortOption.valueOf(it) }.getOrNull() }
            ?: SortOption.DATE_NEWEST
        val filter = prefs.getString("filter_category", null)
            ?.let { runCatching { DocCategory.valueOf(it) }.getOrNull() }
        val viewMode = prefs.getString("view_mode", null)
            ?.let { runCatching { FileViewMode.valueOf(it) }.getOrNull() }
            ?: FileViewMode.LIST
        return FilesPreferences(sort, filter, viewMode)
    }

    fun saveFilesPreferences(preferences: FilesPreferences) {
        prefs.edit()
            .putString("sort_option", preferences.sortOption.name)
            .putString("filter_category", preferences.filterCategory?.name)
            .putString("view_mode", preferences.viewMode.name)
            .apply()
    }

    fun loadRecentDocuments(): List<RecentDocument> {
        if (!recentFile.exists()) return emptyList()
        return runCatching {
            val array = JSONArray(recentFile.readText())
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    val category = runCatching {
                        DocCategory.valueOf(obj.optString("category"))
                    }.getOrNull() ?: continue
                    add(
                        RecentDocument(
                            uriString = obj.getString("uri"),
                            name = obj.getString("name"),
                            extension = obj.optString("extension"),
                            category = category,
                            sizeBytes = obj.optLong("sizeBytes", 0L),
                            lastOpenedMillis = obj.optLong("lastOpenedMillis", 0L)
                        )
                    )
                }
            }.sortedByDescending { it.lastOpenedMillis }
        }.getOrDefault(emptyList())
    }

    fun addRecentDocument(item: RecentDocument): List<RecentDocument> {
        val updated = (listOf(item) + loadRecentDocuments().filterNot { it.uriString == item.uriString })
            .sortedByDescending { it.lastOpenedMillis }
            .take(50)
        persistRecent(updated)
        return updated
    }

    fun removeRecentDocument(uriString: String): List<RecentDocument> {
        val updated = loadRecentDocuments().filterNot { it.uriString == uriString }
        persistRecent(updated)
        return updated
    }

    fun clearRecentDocuments(): List<RecentDocument> {
        persistRecent(emptyList())
        return emptyList()
    }

    private fun persistRecent(items: List<RecentDocument>) {
        val array = JSONArray()
        items.forEach { doc ->
            array.put(
                JSONObject()
                    .put("uri", doc.uriString)
                    .put("name", doc.name)
                    .put("extension", doc.extension)
                    .put("category", doc.category.name)
                    .put("sizeBytes", doc.sizeBytes)
                    .put("lastOpenedMillis", doc.lastOpenedMillis)
            )
        }
        recentFile.writeText(array.toString())
    }

    fun hasAllFilesAccess(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.READ_EXTERNAL_STORAGE
            ) == PackageManager.PERMISSION_GRANTED
        }

    fun hasPersistedFolders(): Boolean =
        context.contentResolver.persistedUriPermissions.any { it.isReadPermission }

    fun persistFolderPermission(treeUri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching {
            context.contentResolver.takePersistableUriPermission(treeUri, flags)
        }.onFailure {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    treeUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }.let {}
        }
    }

    fun tryPersistDocumentPermission(uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }.let {}
    }

    fun isUriAccessible(uri: Uri): Boolean =
        runCatching {
            if (uri.scheme == ContentResolver.SCHEME_FILE) {
                uri.path?.let { File(it).canRead() } ?: false
            } else {
                context.contentResolver.openInputStream(uri)?.use { true } ?: false
            }
        }.getOrDefault(false)

    fun scanDeviceDocuments(): List<DeviceDocument> {
        val collected = LinkedHashMap<String, DeviceDocument>()

        if (hasAllFilesAccess()) {
            scanExternalStorage(collected)
        }

        for (perm in context.contentResolver.persistedUriPermissions) {
            if (!perm.isReadPermission) continue
            if (DocumentsContract.isTreeUri(perm.uri)) {
                val rootDocId = runCatching { DocumentsContract.getTreeDocumentId(perm.uri) }.getOrNull()
                    ?: continue
                scanTreeFolder(perm.uri, rootDocId, depth = 0, out = collected)
            }
        }

        scanMediaStore(collected)

        return collected.values.toList()
    }

    private fun scanExternalStorage(out: MutableMap<String, DeviceDocument>) {
        val root = runCatching { Environment.getExternalStorageDirectory() }.getOrNull() ?: return
        if (!root.exists() || !root.isDirectory) return

        val queue = ArrayDeque<Pair<File, Int>>()
        queue.add(root to 0)
        while (queue.isNotEmpty()) {
            val (dir, depth) = queue.removeFirst()
            if (depth > 10) continue
            val children = runCatching { dir.listFiles() }.getOrNull() ?: continue
            for (entry in children) {
                val name = entry.name
                if (name.startsWith(".")) continue
                if (entry.isDirectory) {
                    val isAppScopedAndroidDir =
                        dir.name == "Android" && (name == "data" || name == "obb")
                    val isSymlink = runCatching { Files.isSymbolicLink(entry.toPath()) }.getOrDefault(false)
                    if (!isAppScopedAndroidDir && !isSymlink) {
                        queue.add(entry to (depth + 1))
                    }
                    continue
                }
                if (!entry.isFile) continue
                val ext = entry.extension.lowercase(Locale.ROOT)
                if (ext !in SupportedFormatsSpec.supportedExtensions) continue
                val category = DocCategory.fromExtension(ext) ?: continue
                val size = entry.length()
                val modified = entry.lastModified()
                val fileUri = Uri.fromFile(entry)
                val dedupKey = "${name.lowercase(Locale.ROOT)}::$size"
                val relativeParent = entry.parentFile
                    ?.relativeToOrNull(root)
                    ?.path
                    ?.takeIf { it.isNotBlank() }
                    ?: "Internal storage"
                out.putIfAbsent(
                    dedupKey,
                    DeviceDocument(
                        id = fileUri.toString(),
                        uriString = fileUri.toString(),
                        name = name,
                        extension = ext,
                        category = category,
                        sizeBytes = size,
                        modifiedMillis = modified,
                        sourceLabel = relativeParent,
                        canModify = entry.canWrite()
                    )
                )
            }
        }
    }

    private fun scanTreeFolder(
        treeUri: Uri,
        parentDocumentId: String,
        depth: Int,
        out: MutableMap<String, DeviceDocument>
    ) {
        if (depth > 3) return
        val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            DocumentsContract.Document.COLUMN_FLAGS
        )
        runCatching {
            context.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                val flagsIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_FLAGS)

                while (cursor.moveToNext()) {
                    val docId = if (idIdx >= 0) cursor.getString(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else continue
                    val mime = if (mimeIdx >= 0) cursor.getString(mimeIdx) else ""
                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        scanTreeFolder(treeUri, docId, depth + 1, out)
                        continue
                    }
                    val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    if (ext !in SupportedFormatsSpec.supportedExtensions) continue
                    val category = DocCategory.fromExtension(ext) ?: continue
                    val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                    val modified = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
                    val flags = if (flagsIdx >= 0 && !cursor.isNull(flagsIdx)) cursor.getInt(flagsIdx) else 0
                    val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                    val dedupKey = "${name.lowercase(Locale.ROOT)}::$size"
                    val canModify = (flags and DocumentsContract.Document.FLAG_SUPPORTS_DELETE) != 0 ||
                        (flags and DocumentsContract.Document.FLAG_SUPPORTS_RENAME) != 0
                    out.putIfAbsent(
                        dedupKey,
                        DeviceDocument(
                            id = docUri.toString(),
                            uriString = docUri.toString(),
                            name = name,
                            extension = ext,
                            category = category,
                            sizeBytes = size,
                            modifiedMillis = modified,
                            sourceLabel = "Selected folder",
                            canModify = canModify
                        )
                    )
                }
            }
        }.let {}
    }

    private fun scanMediaStore(out: MutableMap<String, DeviceDocument>) {
        val collection = MediaStore.Files.getContentUri("external")
        val projection = arrayOf(
            MediaStore.Files.FileColumns._ID,
            MediaStore.Files.FileColumns.DISPLAY_NAME,
            MediaStore.Files.FileColumns.SIZE,
            MediaStore.Files.FileColumns.DATE_MODIFIED
        )
        runCatching {
            context.contentResolver.query(
                collection,
                projection,
                null,
                null,
                "${MediaStore.Files.FileColumns.DATE_MODIFIED} DESC"
            )?.use { cursor ->
                val idIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns._ID)
                val nameIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.SIZE)
                val modIdx = cursor.getColumnIndex(MediaStore.Files.FileColumns.DATE_MODIFIED)

                while (cursor.moveToNext()) {
                    val id = if (idIdx >= 0) cursor.getLong(idIdx) else continue
                    val name = if (nameIdx >= 0) cursor.getString(nameIdx) else continue
                    val ext = name.substringAfterLast('.', "").lowercase(Locale.ROOT)
                    if (ext !in SupportedFormatsSpec.supportedExtensions) continue
                    val category = DocCategory.fromExtension(ext) ?: continue
                    val size = if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) cursor.getLong(sizeIdx) else 0L
                    val modifiedSeconds = if (modIdx >= 0 && !cursor.isNull(modIdx)) cursor.getLong(modIdx) else 0L
                    val contentUri = ContentUris.withAppendedId(collection, id)
                    val dedupKey = "${name.lowercase(Locale.ROOT)}::$size"
                    out.putIfAbsent(
                        dedupKey,
                        DeviceDocument(
                            id = contentUri.toString(),
                            uriString = contentUri.toString(),
                            name = name,
                            extension = ext,
                            category = category,
                            sizeBytes = size,
                            modifiedMillis = modifiedSeconds * 1000L,
                            sourceLabel = "Device media library",
                            canModify = false
                        )
                    )
                }
            }
        }.let {}
    }

    fun renameDocument(doc: DeviceDocument, newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            if (doc.uri.scheme == ContentResolver.SCHEME_FILE) {
                val source = doc.uri.path?.let { File(it) } ?: return false
                val target = File(source.parentFile, trimmed)
                !target.exists() && source.renameTo(target)
            } else {
                DocumentsContract.renameDocument(context.contentResolver, doc.uri, trimmed) != null
            }
        }.getOrDefault(false)
    }

    fun deleteDocument(doc: DeviceDocument): Boolean =
        runCatching {
            if (doc.uri.scheme == ContentResolver.SCHEME_FILE) {
                doc.uri.path?.let { File(it).delete() } ?: false
            } else if (DocumentsContract.isDocumentUri(context, doc.uri)) {
                DocumentsContract.deleteDocument(context.contentResolver, doc.uri)
            } else {
                context.contentResolver.delete(doc.uri, null, null) > 0
            }
        }.getOrDefault(false)

    fun shareUri(uri: Uri, title: String) {
        val shareableUri = if (uri.scheme == ContentResolver.SCHEME_FILE) {
            val file = uri.path?.let { File(it) }
            if (file != null) {
                runCatching {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                }.getOrDefault(uri)
            } else {
                uri
            }
        } else {
            uri
        }
        val mime = context.contentResolver.getType(shareableUri) ?: "*/*"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, shareableUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share $title").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun shareDocument(doc: DeviceDocument) {
        shareUri(doc.uri, doc.name)
    }

    fun copyDocument(uri: Uri): CopiedDocument {
        if (uri.scheme == ContentResolver.SCHEME_FILE) {
            val sourceFile = uri.path?.let { File(it) }
                ?: error("Unable to read the selected document.")
            val name = sourceFile.name.ifBlank { "document" }
            val safeName = name.replace(Regex("[^A-Za-z0-9._ -]"), "_")
            val folder = File(context.filesDir, "documents").apply { mkdirs() }
            val destFile = File(folder, "${UUID.randomUUID()}-$safeName")
            sourceFile.inputStream().use { input ->
                destFile.outputStream().use { output -> input.copyTo(output) }
            }
            return CopiedDocument(name, destFile, sourceFile.length())
        }
        var name = "document"
        var size = 0L
        context.contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
            }
        }
        if (name == "document" || !name.contains('.')) {
            val fallbackName = uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
            if (fallbackName != null && fallbackName.contains('.')) {
                name = fallbackName
            } else {
                val mime = context.contentResolver.getType(uri)
                val ext = extensionForMimeType(mime)
                    ?: mime?.let { android.webkit.MimeTypeMap.getSingleton().getExtensionFromMimeType(it) }
                if (!ext.isNullOrBlank()) name = "$name.$ext"
            }
        }
        val safeName = name.replace(Regex("[^A-Za-z0-9._ -]"), "_")
        val folder = File(context.filesDir, "documents").apply { mkdirs() }
        val file = File(folder, "${UUID.randomUUID()}-$safeName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read the selected document.")
        val actualSize = if (size > 0L) size else file.length()
        return CopiedDocument(name, file, actualSize)
    }

    fun readPresentation(file: File): List<PresentationSlide> =
        readRichPresentation(file).map { slide ->
            if (slide.title.isNotBlank()) {
                PresentationSlide(slide.title, slide.flatParagraphs)
            } else {
                PresentationSlide(
                    slide.flatParagraphs.firstOrNull().orEmpty(),
                    slide.flatParagraphs.drop(1)
                )
            }
        }

    fun readRichPresentation(file: File): List<PptxSlideDetail> = parsePresentationSlides(file)

    fun exportPresentationToPdf(slides: List<PptxSlideDetail>, outputStream: OutputStream) {
        if (slides.isEmpty()) error("No slides to export.")
        val document = PdfDocument()
        try {
            slides.forEachIndexed { index, slide ->
                val pageWidth = slide.slideWidthPt.toInt().coerceIn(320, 2000)
                val pageHeight = slide.slideHeightPt.toInt().coerceIn(240, 2000)
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, index + 1).create()
                val page = document.startPage(pageInfo)
                drawSlideToPdfCanvas(page.canvas, slide, index, slides.size, pageWidth, pageHeight)
                document.finishPage(page)
            }
            document.writeTo(outputStream)
            outputStream.flush()
        } finally {
            document.close()
        }
    }

    private fun drawSlideToPdfCanvas(
        canvas: android.graphics.Canvas,
        slide: PptxSlideDetail,
        slideIndex: Int,
        slideCount: Int,
        pageWidth: Int,
        pageHeight: Int
    ) {
        val bgColor = parseAndroidHexColor(slide.backgroundColorHex) ?: AndroidColor.WHITE
        canvas.drawColor(bgColor)
        val darkBg = isDarkAndroidColor(bgColor)
        val defaultPrimary = if (darkBg) AndroidColor.WHITE else AndroidColor.rgb(33, 29, 41)
        val defaultSecondary = if (darkBg) AndroidColor.rgb(198, 204, 217) else AndroidColor.rgb(109, 104, 120)
        val accentColor = AndroidColor.rgb(112, 80, 184)

        val marginX = pageWidth * 0.06f
        val maxContentWidth = (pageWidth - marginX * 2).toInt().coerceAtLeast(100)
        val maxBottom = pageHeight - 36f
        var cursorY = pageHeight * 0.075f

        val titleText = slide.title.ifBlank { "Slide ${slideIndex + 1}" }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = defaultPrimary
            textSize = (pageHeight * 0.052f).coerceIn(18f, 32f)
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        cursorY += drawPdfStaticLayout(canvas, titleText, titlePaint, marginX, cursorY, maxContentWidth) + 8f

        if (slide.subtitle.isNotBlank() && cursorY < maxBottom) {
            val subtitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = defaultSecondary
                textSize = (pageHeight * 0.032f).coerceIn(13f, 20f)
            }
            cursorY += drawPdfStaticLayout(canvas, slide.subtitle, subtitlePaint, marginX, cursorY, maxContentWidth) + 12f
        } else {
            cursorY += 6f
        }

        val bodySize = (pageHeight * 0.028f).coerceIn(11f, 17f)
        for (block in slide.blocks) {
            if (cursorY >= maxBottom) break
            when (block) {
                is PptxBlock.Paragraph -> {
                    val indent = block.level * 18f
                    val availWidth = (maxContentWidth - indent).toInt().coerceAtLeast(80)
                    val prefix = when {
                        block.isNumbered -> "${block.numberIndex ?: 1}. "
                        block.isBullet -> "${block.bulletChar ?: "•"} "
                        else -> ""
                    }
                    val builder = SpannableStringBuilder(prefix)
                    for (run in block.runs) {
                        val start = builder.length
                        builder.append(run.text)
                        val end = builder.length
                        if (end > start) {
                            val style = when {
                                run.bold && run.italic -> Typeface.BOLD_ITALIC
                                run.bold -> Typeface.BOLD
                                run.italic -> Typeface.ITALIC
                                else -> Typeface.NORMAL
                            }
                            if (style != Typeface.NORMAL) {
                                builder.setSpan(StyleSpan(style), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            }
                            val runColor = parseAndroidHexColor(run.colorHex)
                            if (runColor != null) {
                                builder.setSpan(ForegroundColorSpan(runColor), start, end, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            }
                        }
                    }
                    val paraPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = defaultPrimary
                        textSize = block.runs.firstNotNullOfOrNull { it.fontSizePt }?.coerceIn(10f, 26f) ?: bodySize
                    }
                    val alignment = when (block.alignment) {
                        "center" -> Layout.Alignment.ALIGN_CENTER
                        "right" -> Layout.Alignment.ALIGN_OPPOSITE
                        else -> Layout.Alignment.ALIGN_NORMAL
                    }
                    cursorY += drawPdfStaticLayout(
                        canvas,
                        builder,
                        paraPaint,
                        marginX + indent,
                        cursorY,
                        availWidth,
                        alignment
                    ) + 6f
                }

                is PptxBlock.Table -> {
                    val colCount = block.rows.maxOfOrNull { it.size }?.coerceAtLeast(1) ?: 1
                    val colWidth = maxContentWidth.toFloat() / colCount
                    val cellPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = defaultPrimary
                        textSize = (bodySize * 0.88f).coerceAtLeast(10f)
                    }
                    val headerBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (darkBg) AndroidColor.rgb(48, 54, 64) else AndroidColor.rgb(237, 230, 250)
                        style = Paint.Style.FILL
                    }
                    val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (darkBg) AndroidColor.rgb(75, 82, 95) else AndroidColor.rgb(210, 200, 232)
                        style = Paint.Style.STROKE
                        strokeWidth = 1f
                    }
                    block.rows.forEachIndexed { rIdx, row ->
                        if (cursorY >= maxBottom) return@forEachIndexed
                        val layouts = (0 until colCount).map { cIdx ->
                            val text = row.getOrNull(cIdx).orEmpty()
                            val paint = if (rIdx == 0) {
                                TextPaint(cellPaint).apply {
                                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                                }
                            } else cellPaint
                            StaticLayout.Builder
                                .obtain(text, 0, text.length, paint, (colWidth - 12f).toInt().coerceAtLeast(30))
                                .build()
                        }
                        val rowHeight = (layouts.maxOfOrNull { it.height } ?: 16) + 12f
                        if (cursorY + rowHeight > maxBottom) return@forEachIndexed
                        if (rIdx == 0) {
                            canvas.drawRect(marginX, cursorY, marginX + maxContentWidth, cursorY + rowHeight, headerBgPaint)
                        }
                        layouts.forEachIndexed { cIdx, layout ->
                            val cellX = marginX + cIdx * colWidth
                            canvas.drawRect(cellX, cursorY, cellX + colWidth, cursorY + rowHeight, borderPaint)
                            canvas.save()
                            canvas.translate(cellX + 6f, cursorY + 6f)
                            layout.draw(canvas)
                            canvas.restore()
                        }
                        cursorY += rowHeight
                    }
                    cursorY += 10f
                }

                is PptxBlock.Shape -> {
                    val shapeText = block.text.ifBlank { block.presetName }
                    val shapeFill = parseAndroidHexColor(block.fillColorHex)
                        ?: if (darkBg) AndroidColor.rgb(42, 47, 58) else AndroidColor.rgb(244, 239, 252)
                    val shapeDark = isDarkAndroidColor(shapeFill)
                    val shapePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = if (shapeDark) AndroidColor.WHITE else AndroidColor.rgb(33, 29, 41)
                        textSize = bodySize
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    }
                    val textWidth = (maxContentWidth - 28).coerceAtLeast(60)
                    val layout = StaticLayout.Builder
                        .obtain(shapeText, 0, shapeText.length, shapePaint, textWidth)
                        .setAlignment(Layout.Alignment.ALIGN_CENTER)
                        .build()
                    val boxHeight = layout.height + 20f
                    if (cursorY + boxHeight <= maxBottom) {
                        val rect = RectF(marginX, cursorY, marginX + maxContentWidth, cursorY + boxHeight)
                        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = shapeFill
                            style = Paint.Style.FILL
                        }
                        val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                            color = accentColor
                            style = Paint.Style.STROKE
                            strokeWidth = 1.5f
                        }
                        canvas.drawRoundRect(rect, 12f, 12f, fillPaint)
                        canvas.drawRoundRect(rect, 12f, 12f, strokePaint)
                        canvas.save()
                        canvas.translate(marginX + 14f, cursorY + 10f)
                        layout.draw(canvas)
                        canvas.restore()
                        cursorY += boxHeight + 10f
                    }
                }
            }
        }

        val footerPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = defaultSecondary
            textSize = 11f
        }
        val footerY = pageHeight - 14f
        if (slide.layoutName.isNotBlank()) {
            canvas.drawText(slide.layoutName, marginX, footerY, footerPaint)
        }
        val pageLabel = "${slideIndex + 1} / $slideCount"
        val labelWidth = footerPaint.measureText(pageLabel)
        canvas.drawText(pageLabel, pageWidth - marginX - labelWidth, footerY, footerPaint)
    }

    private fun drawPdfStaticLayout(
        canvas: android.graphics.Canvas,
        text: CharSequence,
        paint: TextPaint,
        x: Float,
        y: Float,
        width: Int,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(alignment)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun parseAndroidHexColor(hex: String?): Int? {
        if (hex.isNullOrBlank()) return null
        return runCatching { AndroidColor.parseColor(hex) }.getOrNull()
    }

    private fun isDarkAndroidColor(color: Int): Boolean {
        val r = AndroidColor.red(color) / 255.0
        val g = AndroidColor.green(color) / 255.0
        val b = AndroidColor.blue(color) / 255.0
        return 0.2126 * r + 0.7152 * g + 0.0722 * b < 0.45
    }

    fun readSpreadsheetViewport(
        engine: DocoraSession,
        firstRow: Int = 0,
        firstColumn: Int = 0,
        lastRow: Int = 79,
        lastColumn: Int = 19
    ): SpreadsheetViewportData {
        val raw = JSONObject(
            engine.spreadsheetViewport(
                firstRow.toUInt(),
                firstColumn.toUInt(),
                lastRow.toUInt(),
                lastColumn.toUInt()
            )
        )
        val colArray = raw.optJSONArray("columns")
        val columns = if (colArray != null) {
            List(colArray.length()) { i ->
                val obj = colArray.getJSONObject(i)
                SheetColumn(obj.optInt("index", i), obj.optDouble("size", 96.0).toFloat())
            }
        } else emptyList()

        val rowArray = raw.optJSONArray("rows")
        val rows = if (rowArray != null) {
            List(rowArray.length()) { i ->
                val obj = rowArray.getJSONObject(i)
                SheetRow(obj.optInt("index", i), obj.optDouble("size", 36.0).toFloat())
            }
        } else emptyList()

        val cellArray = raw.optJSONArray("cells")
        val cells = if (cellArray != null) {
            List(cellArray.length()) { i ->
                val cell = cellArray.getJSONObject(i)
                SheetCell(
                    row = cell.getInt("row"),
                    column = cell.getInt("column"),
                    text = cell.optString("text"),
                    bold = cell.optBoolean("bold", false),
                    italic = cell.optBoolean("italic", false),
                    numeric = cell.optBoolean("numeric", false),
                    color = cell.optString("color").takeIf { it.isNotBlank() && it != "null" },
                    fill = cell.optString("fill").takeIf { it.isNotBlank() && it != "null" }
                )
            }
        } else emptyList()

        return SpreadsheetViewportData(
            sheetName = raw.optString("sheet", "Sheet1"),
            columns = columns,
            rows = rows,
            cells = cells
        )
    }

    fun cellReference(row: Int, column: Int): String = com.sipun.docora.cellReference(row, column)

    companion object {
        private const val REL_NS = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
        private const val EMU_PER_POINT = 12700f

        private data class PptxRelationship(val id: String, val type: String, val target: String)

        fun parsePresentationSlides(file: File): List<PptxSlideDetail> {
            ZipFile(file).use { archive ->
                val entryNames = java.util.Collections.list(archive.entries())
                    .map { it.name }
                    .toSet()

                var slideWidthPt = 960f
                var slideHeightPt = 540f
                val orderedSlidePaths = mutableListOf<String>()

                if ("ppt/presentation.xml" in entryNames) {
                    val presDoc = parseZipXml(archive, "ppt/presentation.xml")
                    val presRoot = presDoc?.documentElement
                    if (presRoot != null) {
                        val sldSz = presRoot.firstDescendant("sldSz")
                        if (sldSz != null) {
                            val cx = sldSz.getAttribute("cx").toFloatOrNull()
                            val cy = sldSz.getAttribute("cy").toFloatOrNull()
                            if (cx != null && cx > 0f && cy != null && cy > 0f) {
                                slideWidthPt = cx / EMU_PER_POINT
                                slideHeightPt = cy / EMU_PER_POINT
                            }
                        }
                        val presRels = readRelationships(archive, "ppt/_rels/presentation.xml.rels", "ppt")
                        val sldIdLst = presRoot.firstDescendant("sldIdLst")
                        sldIdLst?.childElements("sldId")?.forEach { sldId ->
                            val rId = readRelationshipId(sldId)
                            val rel = rId?.let { presRels[it] }
                            if (rel != null && rel.target in entryNames &&
                                (rel.type.endsWith("/slide") || rel.target.startsWith("ppt/slides/"))
                            ) {
                                orderedSlidePaths += rel.target
                            }
                        }
                    }
                }

                val fallbackSlides = entryNames
                    .filter { it.startsWith("ppt/slides/slide") && it.endsWith(".xml") }
                    .sortedBy {
                        it.substringAfter("ppt/slides/slide").substringBefore(".").toIntOrNull()
                            ?: Int.MAX_VALUE
                    }

                val finalSlidePaths = if (orderedSlidePaths.isNotEmpty()) {
                    val seen = orderedSlidePaths.toHashSet()
                    orderedSlidePaths + fallbackSlides.filter { it !in seen }
                } else {
                    fallbackSlides
                }

                if (finalSlidePaths.isEmpty()) error("No slides were found in this PowerPoint file.")

                return finalSlidePaths.map { slidePath ->
                    parseSingleSlide(archive, entryNames, slidePath, slideWidthPt, slideHeightPt)
                }
            }
        }

        private fun parseSingleSlide(
            archive: ZipFile,
            entryNames: Set<String>,
            slidePath: String,
            slideWidthPt: Float,
            slideHeightPt: Float
        ): PptxSlideDetail {
            val slideFileName = slidePath.substringAfterLast('/')
            val slideDir = slidePath.substringBeforeLast('/', "")
            val relsPath = if (slideDir.isEmpty()) "_rels/$slideFileName.rels" else "$slideDir/_rels/$slideFileName.rels"
            val slideRels = if (relsPath in entryNames) {
                readRelationships(archive, relsPath, slideDir)
            } else emptyMap()

            var layoutName = ""
            var layoutBgHex: String? = null
            val layoutRel = slideRels.values.firstOrNull {
                it.type.endsWith("/slideLayout") || it.target.contains("/slideLayouts/")
            }
            if (layoutRel != null && layoutRel.target in entryNames) {
                parseZipXml(archive, layoutRel.target)?.documentElement?.let { layoutRoot ->
                    val cSldName = layoutRoot.firstDescendant("cSld")?.getAttribute("name")?.trim().orEmpty()
                    val typeAttr = layoutRoot.getAttribute("type").trim()
                    layoutName = cSldName.ifBlank { humanizeLayoutType(typeAttr) }
                    layoutBgHex = extractBackgroundColorHex(layoutRoot)
                }
            }

            var speakerNotes = ""
            val notesRel = slideRels.values.firstOrNull {
                it.type.endsWith("/notesSlide") || it.target.contains("/notesSlides/")
            }
            if (notesRel != null && notesRel.target in entryNames) {
                parseZipXml(archive, notesRel.target)?.documentElement?.let { notesRoot ->
                    speakerNotes = extractSpeakerNotes(notesRoot)
                }
            }

            val slideDoc = parseZipXml(archive, slidePath)
                ?: return PptxSlideDetail(
                    title = "",
                    layoutName = layoutName,
                    backgroundColorHex = layoutBgHex,
                    slideWidthPt = slideWidthPt,
                    slideHeightPt = slideHeightPt,
                    speakerNotes = speakerNotes
                )
            val slideRoot = slideDoc.documentElement
            val slideBgHex = extractBackgroundColorHex(slideRoot) ?: layoutBgHex

            var title = ""
            var subtitle = ""
            val blocks = mutableListOf<PptxBlock>()

            val spTree = slideRoot.firstDescendant("spTree")
            if (spTree != null) {
                collectSpTreeContent(
                    container = spTree,
                    onTitle = { if (title.isBlank()) title = it },
                    onSubtitle = { if (subtitle.isBlank()) subtitle = it },
                    onBlock = { blocks += it }
                )
            }

            val flatParagraphs = buildList {
                if (subtitle.isNotBlank()) add(subtitle)
                blocks.forEach { block ->
                    when (block) {
                        is PptxBlock.Paragraph -> block.text.trim().takeIf { it.isNotEmpty() }?.let(::add)
                        is PptxBlock.Table -> block.rows.forEach { row ->
                            row.filter { it.isNotBlank() }.joinToString(" | ")
                                .takeIf { it.isNotBlank() }?.let(::add)
                        }
                        is PptxBlock.Shape -> block.text.trim().takeIf { it.isNotEmpty() }?.let(::add)
                    }
                }
            }

            val searchText = listOfNotNull(
                title.takeIf { it.isNotBlank() },
                subtitle.takeIf { it.isNotBlank() },
                *flatParagraphs.toTypedArray(),
                speakerNotes.takeIf { it.isNotBlank() }
            ).joinToString("\n")

            return PptxSlideDetail(
                title = title,
                subtitle = subtitle,
                blocks = blocks,
                speakerNotes = speakerNotes,
                layoutName = layoutName,
                backgroundColorHex = slideBgHex,
                slideWidthPt = slideWidthPt,
                slideHeightPt = slideHeightPt,
                flatParagraphs = flatParagraphs,
                searchText = searchText
            )
        }

        private fun collectSpTreeContent(
            container: Element,
            onTitle: (String) -> Unit,
            onSubtitle: (String) -> Unit,
            onBlock: (PptxBlock) -> Unit
        ) {
            container.childElements().forEach { child ->
                when (child.localNameOrTag()) {
                    "sp" -> parseShapeElement(child, onTitle, onSubtitle, onBlock)
                    "graphicFrame" -> parseGraphicFrame(child, onBlock)
                    "grpSp" -> collectSpTreeContent(child, onTitle, onSubtitle, onBlock)
                }
            }
        }

        private fun parseShapeElement(
            sp: Element,
            onTitle: (String) -> Unit,
            onSubtitle: (String) -> Unit,
            onBlock: (PptxBlock) -> Unit
        ) {
            val phEl = sp.firstDescendant("ph")
            val hasPlaceholder = phEl != null
            val phType = phEl?.getAttribute("type")?.trim()?.takeIf { it.isNotEmpty() }
                ?: if (hasPlaceholder) "body" else null

            val spPr = sp.childElements("spPr").firstOrNull()
            val presetGeom = spPr?.childElements("prstGeom")?.firstOrNull()?.getAttribute("prst")
                ?.trim()?.takeIf { it.isNotEmpty() }
            val fillHex = spPr?.let(::extractSolidFillHex)

            val txBody = sp.childElements("txBody").firstOrNull()
            val paragraphs = txBody?.let(::parseParagraphsFromTxBody).orEmpty()

            when (phType) {
                "title", "ctrTitle" -> {
                    val joined = paragraphs.joinToString("\n") { it.text.trim() }.trim()
                    if (joined.isNotEmpty()) onTitle(joined)
                    return
                }
                "subTitle" -> {
                    val joined = paragraphs.joinToString("\n") { it.text.trim() }.trim()
                    if (joined.isNotEmpty()) onSubtitle(joined)
                    return
                }
            }

            val isVisualShape = !hasPlaceholder && presetGeom != null && (fillHex != null || presetGeom != "rect")
            if (isVisualShape) {
                val shapeText = paragraphs.joinToString("\n") { it.text.trim() }.trim()
                onBlock(
                    PptxBlock.Shape(
                        presetName = presetGeom,
                        text = shapeText,
                        fillColorHex = fillHex
                    )
                )
            } else {
                paragraphs.forEach(onBlock)
            }
        }

        private fun parseGraphicFrame(frame: Element, onBlock: (PptxBlock) -> Unit) {
            val tbl = frame.firstDescendant("tbl") ?: return
            val rows = tbl.childElements("tr").mapNotNull { tr ->
                val cells = tr.childElements("tc").map { tc ->
                    val txBody = tc.childElements("txBody").firstOrNull()
                    if (txBody != null) {
                        txBody.childElements("p").mapNotNull { p ->
                            extractPlainParagraphText(p).takeIf { it.isNotEmpty() }
                        }.joinToString("\n")
                    } else ""
                }
                cells.takeIf { row -> row.any { it.isNotBlank() } || row.isNotEmpty() }
            }
            if (rows.isNotEmpty()) {
                onBlock(PptxBlock.Table(rows))
            }
        }

        private fun parseParagraphsFromTxBody(txBody: Element): List<PptxBlock.Paragraph> {
            val numberedCounters = IntArray(9)
            val result = mutableListOf<PptxBlock.Paragraph>()
            txBody.childElements("p").forEach { p ->
                val pPr = p.childElements("pPr").firstOrNull()
                val level = pPr?.getAttribute("lvl")?.toIntOrNull()?.coerceIn(0, 8) ?: 0
                val align = when (pPr?.getAttribute("algn")?.trim()) {
                    "ctr" -> "center"
                    "r" -> "right"
                    "just" -> "justify"
                    "l" -> "left"
                    else -> null
                }

                var isBullet = false
                var bulletChar: String? = null
                var isNumbered = false
                var numberIndex: Int? = null

                val buNone = pPr?.childElements("buNone")?.firstOrNull()
                val buAutoNum = pPr?.childElements("buAutoNum")?.firstOrNull()
                val buChar = pPr?.childElements("buChar")?.firstOrNull()

                when {
                    buNone != null -> {
                        numberedCounters[level] = 0
                    }
                    buAutoNum != null -> {
                        val startAt = buAutoNum.getAttribute("startAt").toIntOrNull() ?: 1
                        val next = if (numberedCounters[level] == 0) startAt else numberedCounters[level] + 1
                        numberedCounters[level] = next
                        for (i in (level + 1) until numberedCounters.size) numberedCounters[i] = 0
                        isNumbered = true
                        numberIndex = next
                    }
                    buChar != null -> {
                        numberedCounters[level] = 0
                        isBullet = true
                        bulletChar = buChar.getAttribute("char").ifBlank { "•" }
                    }
                    level > 0 -> {
                        numberedCounters[level] = 0
                        isBullet = true
                        bulletChar = "•"
                    }
                    else -> {
                        numberedCounters[level] = 0
                    }
                }

                val runs = mutableListOf<PptxTextRun>()
                p.childElements().forEach { child ->
                    when (child.localNameOrTag()) {
                        "r", "fld" -> {
                            val text = child.childElements("t").joinToString("") { it.textContent.orEmpty() }
                            if (text.isNotEmpty()) {
                                val rPr = child.childElements("rPr").firstOrNull()
                                val bold = rPr?.getAttribute("b")?.let { it == "1" || it.equals("true", true) } ?: false
                                val italic = rPr?.getAttribute("i")?.let { it == "1" || it.equals("true", true) } ?: false
                                val fontSizePt = rPr?.getAttribute("sz")?.toFloatOrNull()?.div(100f)
                                val colorHex = rPr?.let(::extractSolidFillHex)
                                runs += PptxTextRun(
                                    text = text,
                                    bold = bold,
                                    italic = italic,
                                    fontSizePt = fontSizePt,
                                    colorHex = colorHex
                                )
                            }
                        }
                        "br" -> runs += PptxTextRun("\n")
                    }
                }

                if (runs.joinToString("") { it.text }.isNotBlank()) {
                    result += PptxBlock.Paragraph(
                        runs = runs,
                        isBullet = isBullet,
                        bulletChar = bulletChar,
                        isNumbered = isNumbered,
                        numberIndex = numberIndex,
                        level = level,
                        alignment = align
                    )
                }
            }
            return result
        }

        private fun extractPlainParagraphText(p: Element): String {
            val sb = StringBuilder()
            p.childElements().forEach { child ->
                when (child.localNameOrTag()) {
                    "r", "fld" -> child.childElements("t").forEach { sb.append(it.textContent.orEmpty()) }
                    "br" -> sb.append('\n')
                }
            }
            return sb.toString().trim()
        }

        private fun extractSpeakerNotes(notesRoot: Element): String {
            val spTree = notesRoot.firstDescendant("spTree") ?: return ""
            val lines = mutableListOf<String>()
            spTree.childElements("sp").forEach { sp ->
                val phType = sp.firstDescendant("ph")?.getAttribute("type")?.trim()
                if (phType == "sldNum" || phType == "hdr" || phType == "ftr" || phType == "dt") {
                    return@forEach
                }
                val txBody = sp.childElements("txBody").firstOrNull() ?: return@forEach
                txBody.childElements("p").forEach { p ->
                    extractPlainParagraphText(p).takeIf { it.isNotEmpty() }?.let(lines::add)
                }
            }
            return lines.joinToString("\n")
        }

        private fun extractBackgroundColorHex(root: Element): String? {
            val bg = root.firstDescendant("bg") ?: return null
            val bgPr = bg.childElements("bgPr").firstOrNull() ?: return null
            return extractSolidFillHex(bgPr)
        }

        private fun extractSolidFillHex(parent: Element): String? {
            val solidFill = parent.childElements("solidFill").firstOrNull() ?: return null
            val srgb = solidFill.childElements("srgbClr").firstOrNull() ?: return null
            val raw = srgb.getAttribute("val").trim().removePrefix("#")
            if (raw.length != 6 || !raw.all { it.isDigit() || it.uppercaseChar() in 'A'..'F' }) return null
            return "#${raw.uppercase(Locale.ROOT)}"
        }

        private fun humanizeLayoutType(type: String): String = when (type) {
            "title", "ctrTitle" -> "Title Slide"
            "obj" -> "Title & Content"
            "twoCol", "twoObj" -> "Two Content"
            "secHdr" -> "Section Header"
            "blank" -> "Blank"
            "titleOnly" -> "Title Only"
            "" -> ""
            else -> type.replaceFirstChar { it.uppercaseChar() }
        }

        private fun readRelationships(
            archive: ZipFile,
            relsPath: String,
            baseDir: String
        ): Map<String, PptxRelationship> {
            val doc = parseZipXml(archive, relsPath) ?: return emptyMap()
            val map = linkedMapOf<String, PptxRelationship>()
            doc.documentElement.childElements("Relationship").forEach { rel ->
                val id = rel.getAttribute("Id").trim()
                val type = rel.getAttribute("Type").trim()
                val target = rel.getAttribute("Target").trim()
                if (id.isNotEmpty() && target.isNotEmpty()) {
                    map[id] = PptxRelationship(id, type, resolveZipPath(baseDir, target))
                }
            }
            return map
        }

        private fun resolveZipPath(baseDir: String, target: String): String {
            val clean = target.replace('\\', '/')
            if (clean.startsWith("/")) return clean.trimStart('/')
            val combined = if (baseDir.isEmpty()) clean else "$baseDir/$clean"
            val parts = ArrayDeque<String>()
            combined.split('/').forEach { segment ->
                when (segment) {
                    "", "." -> Unit
                    ".." -> if (parts.isNotEmpty()) parts.removeLast()
                    else -> parts.addLast(segment)
                }
            }
            return parts.joinToString("/")
        }

        private fun readRelationshipId(element: Element): String? {
            val nsId = element.getAttributeNS(REL_NS, "id").trim()
            if (nsId.isNotEmpty()) return nsId
            val prefixed = element.getAttribute("r:id").trim()
            if (prefixed.isNotEmpty()) return prefixed
            val attrs = element.attributes
            for (i in 0 until attrs.length) {
                val attr = attrs.item(i)
                val name = attr.nodeName
                if (name.endsWith(":id") && attr.nodeValue.isNotBlank()) {
                    return attr.nodeValue.trim()
                }
            }
            return null
        }

        private fun parseZipXml(archive: ZipFile, entryPath: String): Document? {
            val entry = archive.getEntry(entryPath) ?: return null
            val factory = DocumentBuilderFactory.newInstance().apply {
                isNamespaceAware = true
                runCatching { setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true) }.let {}
                runCatching { setFeature("http://apache.org/xml/features/disallow-doctype-decl", true) }.let {}
            }
            return archive.getInputStream(entry).use { input ->
                factory.newDocumentBuilder().parse(input)
            }
        }

        private fun Element.localNameOrTag(): String =
            localName ?: nodeName.substringAfter(':')

        private fun Element.childElements(localName: String? = null): List<Element> {
            val list = mutableListOf<Element>()
            val children = childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node.nodeType == Node.ELEMENT_NODE) {
                    val el = node as Element
                    if (localName == null || el.localNameOrTag() == localName) {
                        list += el
                    }
                }
            }
            return list
        }

        private fun Element.firstDescendant(localName: String): Element? {
            val children = childNodes
            for (i in 0 until children.length) {
                val node = children.item(i)
                if (node.nodeType == Node.ELEMENT_NODE) {
                    val el = node as Element
                    if (el.localNameOrTag() == localName) return el
                    el.firstDescendant(localName)?.let { return it }
                }
            }
            return null
        }
    }
}

internal fun extensionForMimeType(mime: String?): String? = when (mime) {
    "text/markdown", "text/x-markdown" -> "md"
    "application/vnd.ms-excel.sheet.binary.macroEnabled.12" -> "xlsb"
    "application/vnd.ms-excel.sheet.macroEnabled.12" -> "xlsm"
    "application/vnd.oasis.opendocument.text" -> "odt"
    "application/vnd.oasis.opendocument.spreadsheet" -> "ods"
    "text/tab-separated-values" -> "tsv"
    else -> null
}
