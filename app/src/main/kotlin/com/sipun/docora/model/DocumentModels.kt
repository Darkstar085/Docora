package com.sipun.docora.model

import android.net.Uri
import androidx.annotation.StringRes
import com.sipun.docora.R
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class DocTab(@param:StringRes val labelRes: Int) {
    HOME(R.string.tab_home),
    FILES(R.string.tab_files),
    RECENT(R.string.tab_recent)
}

enum class DocCategory(
    @param:StringRes val labelRes: Int,
    @param:StringRes val filterLabelRes: Int
) {
    PDF(R.string.category_pdf, R.string.category_pdf),
    WORD(R.string.category_word, R.string.category_word),
    SPREADSHEET(R.string.category_spreadsheet, R.string.category_spreadsheets),
    PRESENTATION(R.string.category_presentation, R.string.category_presentations),
    TEXT(R.string.category_text, R.string.category_text_files);

    companion object {
        fun fromExtension(ext: String): DocCategory? = when (ext.lowercase(Locale.ROOT)) {
            "pdf" -> PDF
            "docx", "doc", "odt", "rtf" -> WORD
            "xlsx", "xls", "xlsm", "xlsb", "ods", "csv", "tsv" -> SPREADSHEET
            "pptx" -> PRESENTATION
            "txt", "md" -> TEXT
            else -> null
        }
    }
}

enum class SortOption(@param:StringRes val labelRes: Int) {
    NAME_ASC(R.string.sort_name_asc),
    NAME_DESC(R.string.sort_name_desc),
    DATE_NEWEST(R.string.sort_date_newest),
    DATE_OLDEST(R.string.sort_date_oldest),
    SIZE_LARGEST(R.string.sort_size_largest),
    SIZE_SMALLEST(R.string.sort_size_smallest),
    FILE_TYPE(R.string.sort_file_type)
}

enum class FileViewMode {
    LIST,
    GRID,
    FOLDERS
}

enum class RecentGroup(@param:StringRes val titleRes: Int) {
    TODAY(R.string.recent_group_today),
    YESTERDAY(R.string.recent_group_yesterday),
    EARLIER(R.string.recent_group_earlier)
}

data class DeviceDocument(
    val id: String,
    val uriString: String,
    val name: String,
    val extension: String,
    val category: DocCategory,
    val sizeBytes: Long,
    val modifiedMillis: Long,
    val sourceLabel: String,
    val canModify: Boolean
) {
    val uri: Uri get() = Uri.parse(uriString)
}

data class RecentDocument(
    val uriString: String,
    val name: String,
    val extension: String,
    val category: DocCategory,
    val sizeBytes: Long,
    val lastOpenedMillis: Long
)

data class OpenDocument(
    val name: String,
    val path: String,
    val format: String,
    val pages: Int,
    val sourceUri: Uri? = null,
    val sheets: List<String> = emptyList(),
    val activeSheet: Int = 0
)

data class SheetColumn(val index: Int, val size: Float)

data class SheetRow(val index: Int, val size: Float)

data class SheetCell(
    val row: Int,
    val column: Int,
    val text: String,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val numeric: Boolean = false,
    val color: String? = null,
    val fill: String? = null
)

data class SpreadsheetViewportData(
    val sheetName: String,
    val columns: List<SheetColumn>,
    val rows: List<SheetRow>,
    val cells: List<SheetCell>
)

data class PresentationSlide(val title: String, val paragraphs: List<String>)

data class PdfSearchMatch(val page: Int, val text: String)

data class PdfBookmarkItem(val title: String, val level: Int, val page: Int?)

data class PdfCommentItem(
    val page: Int,
    val index: Int,
    val kind: String,
    val contents: String
)

enum class PdfToolMode(val title: String) {
    NONE(""),
    EDIT_TEXT("Edit PDF"),
    COMMENT("Comment"),
    HIGHLIGHT("Highlight"),
    DRAW("Draw")
}

enum class MarkupKind(val label: String, val commandType: String) {
    HIGHLIGHT("Highlight", "highlight"),
    UNDERLINE("Underline", "underline"),
    STRIKEOUT("Strike out", "strikeout"),
    COPY("Copy", "copy")
}

enum class CommentPlaceKind(val label: String, val commandType: String) {
    NOTE("Note", "note"),
    TEXTBOX("Add text", "page_add_text"),
    STAMP("Stamp", "stamp")
}

data class PdfPageSize(val width: Float, val height: Float, val rotation: Int)

data class PdfParagraph(
    val index: Int,
    val text: String,
    val editorText: String,
    val left: Float,
    val top: Float,
    val right: Float,
    val bottom: Float
)

data class PdfFormOption(
    val exportValue: String,
    val label: String
)

data class PdfFormWidget(
    val field: String,
    val kind: String,
    val page: Int,
    val rect: List<Float>,
    val exportValue: String,
    val on: Boolean,
    val value: String,
    val options: List<PdfFormOption>,
    val readOnly: Boolean,
    val multiline: Boolean,
    val password: Boolean,
    val maxLength: Int?,
    val editable: Boolean,
    val multiSelect: Boolean
)

object SupportedFormatsSpec {
    val openDocumentMimeTypes = arrayOf(
        "application/pdf",
        "application/msword",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.oasis.opendocument.text",
        "application/rtf",
        "text/plain",
        "text/markdown",
        "application/vnd.ms-excel",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.ms-excel.sheet.macroEnabled.12",
        "application/vnd.oasis.opendocument.spreadsheet",
        "text/csv",
        "text/tab-separated-values",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation"
    )

    val supportedExtensions = setOf(
        "pdf",
        "docx", "doc", "odt", "rtf", "txt", "md",
        "xlsx", "xls", "xlsm", "xlsb", "ods", "csv", "tsv",
        "pptx"
    )

    val formatRows = listOf(
        listOf("PDF", "DOCX", "DOC", "ODT", "RTF", "TXT", "MD"),
        listOf("XLSX", "XLS", "XLSM", "XLSB", "ODS", "CSV", "TSV", "PPTX")
    )
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = bytes / 1024.0
    if (kb < 1024.0) return String.format(Locale.getDefault(), "%.0f KB", kb.coerceAtLeast(1.0))
    val mb = kb / 1024.0
    if (mb < 1024.0) return String.format(Locale.getDefault(), "%.1f MB", mb)
    val gb = mb / 1024.0
    return String.format(Locale.getDefault(), "%.2f GB", gb)
}

fun formatModifiedDate(millis: Long): String {
    if (millis <= 0L) return "Unknown date"
    val formatter = SimpleDateFormat("MMM d, yyyy, h:mm a", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatShortDate(millis: Long): String {
    if (millis <= 0L) return "Unknown"
    val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
    return formatter.format(Date(millis))
}

fun formatRecentTime(millis: Long, group: RecentGroup): String {
    if (millis <= 0L) return ""
    val pattern = when (group) {
        RecentGroup.TODAY, RecentGroup.YESTERDAY -> "h:mm a"
        RecentGroup.EARLIER -> "MMM d, yyyy"
    }
    return SimpleDateFormat(pattern, Locale.getDefault()).format(Date(millis))
}

fun recentGroupFor(millis: Long, nowMillis: Long = System.currentTimeMillis()): RecentGroup {
    val startOfToday = Calendar.getInstance().apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }.timeInMillis
    val startOfYesterday = startOfToday - 24L * 60L * 60L * 1000L
    return when {
        millis >= startOfToday -> RecentGroup.TODAY
        millis >= startOfYesterday -> RecentGroup.YESTERDAY
        else -> RecentGroup.EARLIER
    }
}

fun filterAndSortDocuments(
    documents: List<DeviceDocument>,
    sortOption: SortOption,
    filterCategory: DocCategory?
): List<DeviceDocument> {
    val filtered = if (filterCategory == null) {
        documents
    } else {
        documents.filter { it.category == filterCategory }
    }
    return when (sortOption) {
        SortOption.NAME_ASC -> filtered.sortedBy { it.name.lowercase(Locale.ROOT) }
        SortOption.NAME_DESC -> filtered.sortedByDescending { it.name.lowercase(Locale.ROOT) }
        SortOption.DATE_NEWEST -> filtered.sortedByDescending { it.modifiedMillis }
        SortOption.DATE_OLDEST -> filtered.sortedBy { it.modifiedMillis }
        SortOption.SIZE_LARGEST -> filtered.sortedByDescending { it.sizeBytes }
        SortOption.SIZE_SMALLEST -> filtered.sortedBy { it.sizeBytes }
        SortOption.FILE_TYPE -> filtered.sortedWith(
            compareBy<DeviceDocument> { it.category.ordinal }
                .thenBy { it.extension }
                .thenBy { it.name.lowercase(Locale.ROOT) }
        )
    }
}
