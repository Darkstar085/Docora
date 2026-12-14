package com.sipun.docora.data

import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.util.Xml
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.PresentationSlide
import com.sipun.docora.model.RecentDocument
import com.sipun.docora.model.SheetCell
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.SupportedFormatsSpec
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Locale
import java.util.UUID
import java.util.zip.ZipFile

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
            }
        }
    }

    fun tryPersistDocumentPermission(uri: Uri) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }

    fun isUriAccessible(uri: Uri): Boolean =
        runCatching {
            context.contentResolver.openInputStream(uri)?.use { true } ?: false
        }.getOrDefault(false)

    fun scanDeviceDocuments(): List<DeviceDocument> {
        val collected = LinkedHashMap<String, DeviceDocument>()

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
        }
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
        }
    }

    fun renameDocument(doc: DeviceDocument, newName: String): Boolean {
        val trimmed = newName.trim()
        if (trimmed.isEmpty()) return false
        return runCatching {
            DocumentsContract.renameDocument(context.contentResolver, doc.uri, trimmed) != null
        }.getOrDefault(false)
    }

    fun deleteDocument(doc: DeviceDocument): Boolean =
        runCatching {
            if (DocumentsContract.isDocumentUri(context, doc.uri)) {
                DocumentsContract.deleteDocument(context.contentResolver, doc.uri)
            } else {
                context.contentResolver.delete(doc.uri, null, null) > 0
            }
        }.getOrDefault(false)

    fun shareDocument(doc: DeviceDocument) {
        val mime = context.contentResolver.getType(doc.uri) ?: "*/*"
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, doc.uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share ${doc.name}").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun copyDocument(uri: Uri): CopiedDocument {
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
        val safeName = name.replace(Regex("[^A-Za-z0-9._ -]"), "_")
        val folder = File(context.filesDir, "documents").apply { mkdirs() }
        val file = File(folder, "${UUID.randomUUID()}-$safeName")
        context.contentResolver.openInputStream(uri)?.use { input ->
            file.outputStream().use { output -> input.copyTo(output) }
        } ?: error("Unable to read the selected document.")
        val actualSize = if (size > 0L) size else file.length()
        return CopiedDocument(name, file, actualSize)
    }

    fun readPresentation(file: File): List<PresentationSlide> {
        ZipFile(file).use { archive ->
            val entries = java.util.Collections.list(archive.entries())
                .filter { it.name.startsWith("ppt/slides/slide") && it.name.endsWith(".xml") }
                .sortedBy {
                    it.name.substringAfter("slide").substringBefore(".").toIntOrNull()
                        ?: Int.MAX_VALUE
                }
            if (entries.isEmpty()) error("No slides were found in this PowerPoint file.")
            return entries.map { entry ->
                val paragraphs = mutableListOf<String>()
                archive.getInputStream(entry).use { input ->
                    val parser = Xml.newPullParser()
                    parser.setInput(input, "UTF-8")
                    var paragraph = StringBuilder()
                    var event = parser.eventType
                    while (event != org.xmlpull.v1.XmlPullParser.END_DOCUMENT) {
                        when (event) {
                            org.xmlpull.v1.XmlPullParser.START_TAG ->
                                if (parser.name == "t") paragraph.append(parser.nextText())
                            org.xmlpull.v1.XmlPullParser.END_TAG -> if (parser.name == "p") {
                                paragraph.toString().trim().takeIf { it.isNotEmpty() }
                                    ?.let(paragraphs::add)
                                paragraph = StringBuilder()
                            }
                        }
                        event = parser.next()
                    }
                }
                PresentationSlide(paragraphs.firstOrNull().orEmpty(), paragraphs.drop(1))
            }
        }
    }

    fun readCells(engine: DocoraSession): List<SheetCell> {
        val raw = JSONObject(engine.execute("sheet.read", JSONObject().toString()))
        val rows = raw.optJSONArray("cells") ?: return emptyList()
        return List(rows.length()) { index ->
            val cell = rows.getJSONObject(index)
            SheetCell(cell.getInt("row"), cell.getInt("column"), cell.optString("text"))
        }
    }

    fun cellReference(row: Int, column: Int): String = com.sipun.docora.cellReference(row, column)
}
