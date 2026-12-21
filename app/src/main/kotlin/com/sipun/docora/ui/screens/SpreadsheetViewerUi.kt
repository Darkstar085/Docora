package com.sipun.docora.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CallMerge
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.WrapText
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDropDown
import androidx.compose.material.icons.rounded.BorderAll
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FindReplace
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.Functions
import androidx.compose.material.icons.rounded.GridOn
import androidx.compose.material.icons.rounded.LayersClear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.TableRows
import androidx.compose.material.icons.rounded.VerticalAlignBottom
import androidx.compose.material.icons.rounded.VerticalAlignCenter
import androidx.compose.material.icons.rounded.VerticalAlignTop
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraGlassBottomSheetOverlay
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraSheetHeaderColor
import com.sipun.docora.ui.theme.docoraSheetRowBorder
import com.sipun.docora.ui.theme.docoraSheetRowColor
import com.sipun.docora.ui.theme.docoraSheetTextColor
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private val ExcelViewerSurface = Color(0xFF1E2229)
private val ExcelViewerBorder = Color(0xFF303640)
private val ExcelViewerMutedText = Color(0xFFB5BCC9)
private val ExcelSheetBg = Color(0xFF14161B)
private val ExcelSheetHeaderBg = Color(0xFF1E222A)
private val ExcelSheetGridColor = Color(0xFF2C303A)
private val ExcelSheetSelectedColor = Color(0xFF6B8AFE)
private val ExcelSheetTabSelectedBg = Color(0xFF293B54)
private val ExcelSearchMatchBg = Color(0xFF3E3563)
private val ExcelSearchActiveBg = Color(0xFF564491)

data class ExcelBorderEdge(
    val stroke: String = "thin",
    val colorHex: String? = null
)

data class ExcelCellBorders(
    val left: ExcelBorderEdge? = null,
    val top: ExcelBorderEdge? = null,
    val right: ExcelBorderEdge? = null,
    val bottom: ExcelBorderEdge? = null
)

data class ExcelCellView(
    val row: Int,
    val col: Int,
    val text: String = "",
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Int = 0,
    val strike: Boolean = false,
    val numeric: Boolean = false,
    val across: String = "General",
    val down: String = "Bottom",
    val wrap: Boolean = false,
    val autoColor: Boolean = true,
    val colorHex: String? = null,
    val fillHex: String? = null,
    val borders: ExcelCellBorders = ExcelCellBorders(),
    val filterButton: Boolean = false,
    val filtered: Boolean = false,
    val fontSize: Float = 11f,
    val font: String = "",
    val centred: Boolean = false,
    val indent: Int = 0,
    val comment: Boolean = false,
    val link: Boolean = false
)

data class ExcelMergeRange(
    val firstRow: Int,
    val firstCol: Int,
    val lastRow: Int,
    val lastCol: Int
) {
    fun contains(row: Int, col: Int): Boolean =
        row in firstRow..lastRow && col in firstCol..lastCol

    val rowSpan: Int get() = (lastRow - firstRow + 1).coerceAtLeast(1)
    val colSpan: Int get() = (lastCol - firstCol + 1).coerceAtLeast(1)
}

data class ExcelSheetTab(
    val name: String,
    val hidden: Boolean = false,
    val protectedSheet: Boolean = false,
    val tabColorHex: String? = null
)

data class ExcelSheetView(
    val frozenRows: Int = 0,
    val frozenCols: Int = 0,
    val usedRows: Int = 0,
    val usedCols: Int = 0,
    val gridlines: Boolean = true,
    val headings: Boolean = true,
    val showFormulas: Boolean = false,
    val autofilter: Boolean = false,
    val defaultColWidth: Float = 96f,
    val defaultRowHeight: Float = 30f
)

data class ExcelAxisLine(
    val index: Int,
    val size: Float,
    val start: Float = 0f
)

data class ExcelViewportState(
    val sheetName: String = "Sheet1",
    val rows: List<ExcelAxisLine> = emptyList(),
    val columns: List<ExcelAxisLine> = emptyList(),
    val cells: List<ExcelCellView> = emptyList(),
    val merges: List<ExcelMergeRange> = emptyList(),
    val sheetView: ExcelSheetView = ExcelSheetView(),
    val revision: Long = 0L
)

data class ExcelSelectionState(
    val activeRow: Int = 0,
    val activeCol: Int = 0,
    val startRow: Int = 0,
    val startCol: Int = 0,
    val endRow: Int = 0,
    val endCol: Int = 0,
    val nameBox: String = "A1",
    val formula: String = "",
    val editable: Boolean = true
) {
    val rangeRef: String
        get() = excelRangeRef(
            min(startRow, endRow),
            min(startCol, endCol),
            max(startRow, endRow),
            max(startCol, endCol)
        )

    val activeCellRef: String get() = excelCellRef(activeRow, activeCol)

    fun contains(row: Int, col: Int): Boolean {
        val rMin = min(startRow, endRow)
        val rMax = max(startRow, endRow)
        val cMin = min(startCol, endCol)
        val cMax = max(startCol, endCol)
        return row in rMin..rMax && col in cMin..cMax
    }

    val isMultiCell: Boolean get() = startRow != endRow || startCol != endCol
}

data class ExcelSelectionStats(
    val count: Long = 0L,
    val numeric: Long = 0L,
    val sum: String = "",
    val average: String = "",
    val max: String = "",
    val min: String = ""
) {
    val hasDisplayValues: Boolean
        get() = count > 1L || sum.isNotBlank() || average.isNotBlank()
}

data class ExcelFormatState(
    val font: String = "Calibri",
    val size: Float = 11f,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strike: Boolean = false,
    val across: String = "General",
    val down: String = "Bottom",
    val wrap: Boolean = false,
    val merged: Boolean = false,
    val indent: Int = 0,
    val numberKind: String = "General",
    val numberCode: String = "General",
    val rowHeight: Float = 20f,
    val colWidth: Float = 9f
)

data class ExcelColorSwatch(
    val colorCommand: String,
    val hex: String
)

data class ExcelColorChoices(
    val theme: List<List<ExcelColorSwatch>> = emptyList(),
    val standard: List<ExcelColorSwatch> = emptyList()
) {
    companion object {
        fun default(): ExcelColorChoices {
            val stdHexes = listOf(
                "#C00000", "#FF0000", "#FFC000", "#FFFF00", "#92D050",
                "#00B050", "#00B0F0", "#0070C0", "#002060", "#7030A0"
            )
            val themeRows = listOf(
                listOf("#FFFFFF", "#000000", "#E7E6E6", "#44546A", "#4472C4", "#ED7D31", "#A5A5A5", "#FFC000", "#5B9BD5", "#70AD47"),
                listOf("#D9D9D9", "#7F7F7F", "#AEAAAA", "#D6DCE4", "#D9E1F2", "#FCE4D6", "#EDEDED", "#FFF2CC", "#DDEBF7", "#E2EFDA"),
                listOf("#BFBFBF", "#595959", "#757171", "#ACB9CA", "#B4C6E7", "#F8CBAD", "#DBDBDB", "#FFE699", "#BDD7EE", "#C6E0B4"),
                listOf("#808080", "#262626", "#3A3838", "#333F4F", "#305496", "#C65911", "#7B7B7B", "#BF8F00", "#2F75B5", "#548235")
            )
            return ExcelColorChoices(
                theme = themeRows.map { row -> row.map { ExcelColorSwatch(it, it) } },
                standard = stdHexes.map { ExcelColorSwatch(it, it) }
            )
        }
    }
}

data class ExcelFunctionItem(
    val name: String,
    val category: String = "",
    val signature: String = "",
    val description: String = ""
) {
    companion object {
        fun defaultCatalog(): List<ExcelFunctionItem> = listOf(
            ExcelFunctionItem("SUM", "Math", "SUM(number1, [number2], ...)", "Adds all numbers in a range."),
            ExcelFunctionItem("AVERAGE", "Stats", "AVERAGE(number1, [number2], ...)", "Returns the arithmetic mean."),
            ExcelFunctionItem("COUNT", "Stats", "COUNT(value1, [value2], ...)", "Counts cells that contain numbers."),
            ExcelFunctionItem("COUNTA", "Stats", "COUNTA(value1, [value2], ...)", "Counts non-empty cells."),
            ExcelFunctionItem("MIN", "Stats", "MIN(number1, [number2], ...)", "Returns the smallest number."),
            ExcelFunctionItem("MAX", "Stats", "MAX(number1, [number2], ...)", "Returns the largest number."),
            ExcelFunctionItem("IF", "Logical", "IF(logical_test, value_if_true, [value_if_false])", "Checks a condition."),
            ExcelFunctionItem("SUMIF", "Math", "SUMIF(range, criteria, [sum_range])", "Sums cells matching criteria."),
            ExcelFunctionItem("COUNTIF", "Stats", "COUNTIF(range, criteria)", "Counts cells matching criteria."),
            ExcelFunctionItem("XLOOKUP", "Lookup", "XLOOKUP(lookup_value, lookup_array, return_array)", "Finds matching items."),
            ExcelFunctionItem("VLOOKUP", "Lookup", "VLOOKUP(lookup_value, table_array, col_index_num, [range_lookup])", "Vertical lookup."),
            ExcelFunctionItem("INDEX", "Lookup", "INDEX(array, row_num, [col_num])", "Returns value at row/column."),
            ExcelFunctionItem("MATCH", "Lookup", "MATCH(lookup_value, lookup_array, [match_type])", "Searches for an item position."),
            ExcelFunctionItem("ROUND", "Math", "ROUND(number, num_digits)", "Rounds a number to digits."),
            ExcelFunctionItem("CONCAT", "Text", "CONCAT(text1, [text2], ...)", "Joins text strings."),
            ExcelFunctionItem("LEFT", "Text", "LEFT(text, [num_chars])", "Returns leftmost characters."),
            ExcelFunctionItem("TODAY", "Date", "TODAY()", "Returns the current date."),
            ExcelFunctionItem("NOW", "Date", "NOW()", "Returns current date and time.")
        )
    }
}

data class ExcelFindMatch(
    val sheet: String = "",
    val cell: String = "",
    val value: String = ""
)

data class ExcelFindResult(
    val sheet: String = "",
    val cell: String = "",
    val value: String = "",
    val count: Int = 0,
    val matches: List<ExcelFindMatch> = emptyList(),
    val replaced: Int = 0
)

data class ExcelFilterValue(
    val text: String,
    val shown: Boolean = true
)

data class ExcelSheetInfo(
    val sheets: List<ExcelSheetTab> = emptyList(),
    val activeSheet: Int = 0,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val undoLabel: String? = null,
    val redoLabel: String? = null,
    val dirty: Boolean = false
)

enum class ExcelToolSection(val label: String) {
    ALL("All"),
    FORMAT("Format"),
    ROWS_COLS("Rows & Cols"),
    FREEZE_VIEW("Freeze & View"),
    DATA_EXPORT("Data & Export")
}

fun excelColLetter(col: Int): String {
    if (col < 0) return "A"
    var index = col + 1
    val letters = StringBuilder()
    while (index > 0) {
        val remainder = (index - 1) % 26
        letters.insert(0, ('A'.code + remainder).toChar())
        index = (index - 1) / 26
    }
    return letters.toString()
}

fun excelCellRef(row: Int, col: Int): String = "${excelColLetter(col)}${row.coerceAtLeast(0) + 1}"

fun excelRangeRef(startRow: Int, startCol: Int, endRow: Int, endCol: Int): String {
    val r1 = min(startRow, endRow).coerceAtLeast(0)
    val c1 = min(startCol, endCol).coerceAtLeast(0)
    val r2 = max(startRow, endRow).coerceAtLeast(0)
    val c2 = max(startCol, endCol).coerceAtLeast(0)
    return if (r1 == r2 && c1 == c2) {
        excelCellRef(r1, c1)
    } else {
        "${excelCellRef(r1, c1)}:${excelCellRef(r2, c2)}"
    }
}

fun excelArgbToHex(argb: Long): String {
    val unsigned = argb and 0xFFFFFFFFL
    val a = (unsigned ushr 24) and 0xFFL
    val rgb = unsigned and 0xFFFFFFL
    return if (a == 0xFFL || a == 0L) {
        String.format(Locale.ROOT, "#%06X", rgb)
    } else {
        String.format(Locale.ROOT, "#%08X", unsigned)
    }
}

fun normalizeExcelHex(raw: Any?): String? = when (raw) {
    is Number -> {
        val v = raw.toLong()
        val u = v and 0xFFFFFFFFL
        if (u == 0L) null else excelArgbToHex(v)
    }
    is String -> {
        val trimmed = raw.trim()
        if (trimmed.isEmpty() || trimmed.equals("null", ignoreCase = true) || trimmed.equals("none", ignoreCase = true)) {
            null
        } else {
            val clean = trimmed.removePrefix("#")
            if (clean.length == 6 || clean.length == 8) {
                if (clean.all { it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F' }) {
                    "#${clean.uppercase(Locale.ROOT)}"
                } else null
            } else null
        }
    }
    else -> null
}

fun colorLuminance(hex: String?): Double? {
    val clean = normalizeExcelHex(hex)?.removePrefix("#") ?: return null
    val rgb = if (clean.length == 8) clean.substring(2) else clean
    if (rgb.length != 6) return null
    val r = rgb.substring(0, 2).toIntOrNull(16) ?: return null
    val g = rgb.substring(2, 4).toIntOrNull(16) ?: return null
    val b = rgb.substring(4, 6).toIntOrNull(16) ?: return null
    return 0.299 * r + 0.587 * g + 0.114 * b
}

fun isLightColorHex(hex: String?): Boolean {
    val luminance = colorLuminance(hex) ?: return false
    return luminance >= 140.0
}

fun resolveCellTextColorHex(cell: ExcelCellView): String {
    if (cell.autoColor) {
        return if (cell.fillHex != null && isLightColorHex(cell.fillHex)) "#1C1F26" else "#ECEFF4"
    }
    val explicit = normalizeExcelHex(cell.colorHex)
    if (explicit != null) {
        val lum = colorLuminance(explicit) ?: 255.0
        if (cell.fillHex == null && lum < 35.0) {
            return "#ECEFF4"
        }
        return explicit
    }
    return if (cell.fillHex != null && isLightColorHex(cell.fillHex)) "#1C1F26" else "#ECEFF4"
}

private fun parseColorOrNull(hex: String?): Color? {
    val clean = normalizeExcelHex(hex)?.removePrefix("#") ?: return null
    val value = clean.toLongOrNull(16) ?: return null
    return if (clean.length == 6) {
        Color(0xFF000000L or value)
    } else {
        Color(value)
    }
}

private class MiniJsonReader(private val src: String) {
    private var pos = 0

    fun parse(): Any? {
        skipWs()
        if (pos >= src.length) return null
        return readValue()
    }

    private fun skipWs() {
        while (pos < src.length && src[pos].isWhitespace()) pos++
    }

    private fun readValue(): Any? {
        skipWs()
        if (pos >= src.length) return null
        return when (val ch = src[pos]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't', 'f' -> readBoolean()
            'n' -> readNull()
            '-', in '0'..'9' -> readNumber()
            else -> throw IllegalArgumentException("Unexpected char '$ch' at $pos")
        }
    }

    private fun readObject(): Map<String, Any?> {
        pos++
        val map = LinkedHashMap<String, Any?>()
        skipWs()
        if (pos < src.length && src[pos] == '}') {
            pos++
            return map
        }
        while (pos < src.length) {
            skipWs()
            if (pos >= src.length || src[pos] != '"') break
            val key = readString()
            skipWs()
            if (pos < src.length && src[pos] == ':') pos++
            map[key] = readValue()
            skipWs()
            if (pos < src.length && src[pos] == ',') {
                pos++
            } else if (pos < src.length && src[pos] == '}') {
                pos++
                break
            } else {
                break
            }
        }
        return map
    }

    private fun readArray(): List<Any?> {
        pos++
        val list = ArrayList<Any?>()
        skipWs()
        if (pos < src.length && src[pos] == ']') {
            pos++
            return list
        }
        while (pos < src.length) {
            list.add(readValue())
            skipWs()
            if (pos < src.length && src[pos] == ',') {
                pos++
            } else if (pos < src.length && src[pos] == ']') {
                pos++
                break
            } else {
                break
            }
        }
        return list
    }

    private fun readString(): String {
        pos++
        val sb = StringBuilder()
        while (pos < src.length) {
            val ch = src[pos++]
            if (ch == '"') return sb.toString()
            if (ch == '\\' && pos < src.length) {
                when (val esc = src[pos++]) {
                    '"' -> sb.append('"')
                    '\\' -> sb.append('\\')
                    '/' -> sb.append('/')
                    'b' -> sb.append('\b')
                    'f' -> sb.append('\u000C')
                    'n' -> sb.append('\n')
                    'r' -> sb.append('\r')
                    't' -> sb.append('\t')
                    'u' -> {
                        if (pos + 4 <= src.length) {
                            val code = src.substring(pos, pos + 4).toIntOrNull(16)
                            if (code != null) sb.append(code.toChar())
                            pos += 4
                        }
                    }
                    else -> sb.append(esc)
                }
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    private fun readBoolean(): Boolean {
        return if (src.startsWith("true", pos)) {
            pos += 4
            true
        } else if (src.startsWith("false", pos)) {
            pos += 5
            false
        } else {
            throw IllegalArgumentException("Invalid boolean at $pos")
        }
    }

    private fun readNull(): Any? {
        if (src.startsWith("null", pos)) {
            pos += 4
            return null
        }
        throw IllegalArgumentException("Invalid null at $pos")
    }

    private fun readNumber(): Number {
        val start = pos
        var isFloat = false
        if (pos < src.length && src[pos] == '-') pos++
        while (pos < src.length) {
            val c = src[pos]
            if (c in '0'..'9') {
                pos++
            } else if (c == '.' || c == 'e' || c == 'E' || c == '+' || c == '-') {
                if (c == '-' && pos == start) break
                isFloat = true
                pos++
            } else {
                break
            }
        }
        val token = src.substring(start, pos)
        return if (isFloat) {
            token.toDoubleOrNull() ?: 0.0
        } else {
            token.toLongOrNull() ?: token.toDoubleOrNull() ?: 0L
        }
    }
}

private fun safeParseJson(json: String): Any? {
    if (json.isBlank()) return null
    return runCatching { MiniJsonReader(json).parse() }.getOrNull()
}

@Suppress("UNCHECKED_CAST")
private fun Any?.asJsonObj(): Map<String, Any?>? = this as? Map<String, Any?>

@Suppress("UNCHECKED_CAST")
private fun Any?.asJsonList(): List<Any?>? = this as? List<Any?>

private fun Map<String, Any?>.anyOf(vararg keys: String): Any? {
    for (k in keys) {
        if (containsKey(k)) return this[k]
    }
    return null
}

private fun Map<String, Any?>.str(vararg keys: String, default: String = ""): String {
    val v = anyOf(*keys) ?: return default
    return when (v) {
        is String -> v
        is Number, is Boolean -> v.toString()
        else -> default
    }
}

private fun Map<String, Any?>.optStr(vararg keys: String): String? {
    val v = anyOf(*keys) ?: return null
    val s = v.toString().trim()
    return if (s.isEmpty() || s.equals("null", ignoreCase = true)) null else s
}

private fun Map<String, Any?>.bool(vararg keys: String, default: Boolean = false): Boolean {
    return when (val v = anyOf(*keys)) {
        is Boolean -> v
        is Number -> v.toInt() != 0
        is String -> v.equals("true", ignoreCase = true) || v == "1"
        else -> default
    }
}

private fun Map<String, Any?>.intVal(vararg keys: String, default: Int = 0): Int {
    return when (val v = anyOf(*keys)) {
        is Number -> v.toInt()
        is String -> v.toIntOrNull() ?: default
        else -> default
    }
}

private fun Map<String, Any?>.longVal(vararg keys: String, default: Long = 0L): Long {
    return when (val v = anyOf(*keys)) {
        is Number -> v.toLong()
        is String -> v.toLongOrNull() ?: default
        else -> default
    }
}

private fun Map<String, Any?>.floatVal(vararg keys: String, default: Float = 0f): Float {
    return when (val v = anyOf(*keys)) {
        is Number -> v.toFloat()
        is String -> v.toFloatOrNull() ?: default
        else -> default
    }
}

private fun buildJsonObject(vararg entries: Pair<String, Any?>): String {
    val sb = StringBuilder("{")
    var first = true
    for ((key, value) in entries) {
        if (value == null) continue
        if (!first) sb.append(',')
        first = false
        sb.append('"').append(escapeJsonString(key)).append("\":")
        appendJsonValue(sb, value)
    }
    sb.append('}')
    return sb.toString()
}

private fun appendJsonValue(sb: StringBuilder, value: Any?) {
    when (value) {
        null -> sb.append("null")
        is Boolean, is Int, is Long, is Float, is Double -> sb.append(value.toString())
        is String -> sb.append('"').append(escapeJsonString(value)).append('"')
        is List<*> -> {
            sb.append('[')
            value.forEachIndexed { idx, item ->
                if (idx > 0) sb.append(',')
                appendJsonValue(sb, item)
            }
            sb.append(']')
        }
        is Map<*, *> -> {
            sb.append('{')
            var first = true
            for ((k, v) in value) {
                if (v == null) continue
                if (!first) sb.append(',')
                first = false
                sb.append('"').append(escapeJsonString(k.toString())).append("\":")
                appendJsonValue(sb, v)
            }
            sb.append('}')
        }
        else -> sb.append('"').append(escapeJsonString(value.toString())).append('"')
    }
}

private fun escapeJsonString(text: String): String {
    val sb = StringBuilder(text.length)
    for (ch in text) {
        when (ch) {
            '"' -> sb.append("\\\"")
            '\\' -> sb.append("\\\\")
            '\n' -> sb.append("\\n")
            '\r' -> sb.append("\\r")
            '\t' -> sb.append("\\t")
            else -> sb.append(ch)
        }
    }
    return sb.toString()
}

private fun parseBorderEdge(raw: Any?): ExcelBorderEdge? {
    val obj = raw.asJsonObj() ?: return null
    val stroke = obj.str("stroke", "style", default = "thin")
    val color = normalizeExcelHex(obj.anyOf("colorHex", "color", "argb"))
    return ExcelBorderEdge(stroke = stroke, colorHex = color)
}

private fun parseMergeRange(raw: Any?): ExcelMergeRange? {
    val obj = raw.asJsonObj() ?: return null
    val fr = obj.intVal("firstRow", "first_row", "startRow", default = -1)
    val fc = obj.intVal("firstCol", "first_col", "startCol", default = -1)
    val lr = obj.intVal("lastRow", "last_row", "endRow", default = fr)
    val lc = obj.intVal("lastCol", "last_col", "endCol", default = fc)
    if (fr < 0 || fc < 0) return null
    return ExcelMergeRange(
        firstRow = min(fr, lr),
        firstCol = min(fc, lc),
        lastRow = max(fr, lr),
        lastCol = max(fc, lc)
    )
}

fun parseExcelSheetViewObject(obj: Map<String, Any?>?): ExcelSheetView {
    if (obj == null) return ExcelSheetView()
    return ExcelSheetView(
        frozenRows = obj.intVal("frozenRows", "frozen_rows", default = 0).coerceAtLeast(0),
        frozenCols = obj.intVal("frozenCols", "frozen_cols", default = 0).coerceAtLeast(0),
        usedRows = obj.intVal("usedRows", "used_rows", default = 0).coerceAtLeast(0),
        usedCols = obj.intVal("usedCols", "used_cols", default = 0).coerceAtLeast(0),
        gridlines = obj.bool("gridlines", default = true),
        headings = obj.bool("headings", default = true),
        showFormulas = obj.bool("showFormulas", "show_formulas", default = false),
        autofilter = obj.bool("autofilter", default = false),
        defaultColWidth = obj.floatVal("defaultColWidth", "default_col_width", default = 96f),
        defaultRowHeight = obj.floatVal("defaultRowHeight", "default_row_height", default = 30f)
    )
}

fun parseExcelSheetViewJson(json: String): ExcelSheetView =
    parseExcelSheetViewObject(safeParseJson(json).asJsonObj())

fun parseExcelViewportJson(json: String): ExcelViewportState {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelViewportState()
    val rows = root.anyOf("rows").asJsonList().orEmpty().mapIndexedNotNull { idx, item ->
        val obj = item.asJsonObj() ?: return@mapIndexedNotNull null
        ExcelAxisLine(
            index = obj.intVal("index", default = idx),
            size = obj.floatVal("size", default = 30f),
            start = obj.floatVal("start", default = 0f)
        )
    }
    val columns = root.anyOf("columns", "cols").asJsonList().orEmpty().mapIndexedNotNull { idx, item ->
        val obj = item.asJsonObj() ?: return@mapIndexedNotNull null
        ExcelAxisLine(
            index = obj.intVal("index", default = idx),
            size = obj.floatVal("size", default = 96f),
            start = obj.floatVal("start", default = 0f)
        )
    }
    val cells = root.anyOf("cells").asJsonList().orEmpty().mapNotNull { item ->
        val c = item.asJsonObj() ?: return@mapNotNull null
        val row = c.intVal("row", default = -1)
        val col = c.intVal("col", "column", default = -1)
        if (row < 0 || col < 0) return@mapNotNull null
        val bordersObj = c.anyOf("borders").asJsonObj()
        val borders = ExcelCellBorders(
            left = parseBorderEdge(bordersObj?.get("left") ?: c.anyOf("left")),
            top = parseBorderEdge(bordersObj?.get("top") ?: c.anyOf("top")),
            right = parseBorderEdge(bordersObj?.get("right") ?: c.anyOf("right")),
            bottom = parseBorderEdge(bordersObj?.get("bottom") ?: c.anyOf("bottom"))
        )
        val underlineVal = when (val u = c.anyOf("underline")) {
            is Boolean -> if (u) 1 else 0
            is Number -> u.toInt()
            else -> 0
        }
        ExcelCellView(
            row = row,
            col = col,
            text = c.str("text", default = ""),
            bold = c.bool("bold", default = false),
            italic = c.bool("italic", default = false),
            underline = underlineVal,
            strike = c.bool("strike", "strikethrough", default = false),
            numeric = c.bool("numeric", default = false),
            across = c.str("across", default = "General"),
            down = c.str("down", default = "Bottom"),
            wrap = c.bool("wrap", default = false),
            autoColor = c.bool("autoColor", "auto_color", default = c.anyOf("colorHex", "color") == null),
            colorHex = normalizeExcelHex(c.anyOf("colorHex", "color")),
            fillHex = normalizeExcelHex(c.anyOf("fillHex", "fill")),
            borders = borders,
            filterButton = c.bool("filterButton", "filter_button", default = false),
            filtered = c.bool("filtered", default = false),
            fontSize = c.floatVal("fontSize", "size", default = 11f).coerceIn(6f, 72f),
            font = c.str("font", default = ""),
            centred = c.bool("centred", "centered", default = false),
            indent = c.intVal("indent", default = 0),
            comment = c.bool("comment", default = false),
            link = c.bool("link", default = false)
        )
    }
    val merges = root.anyOf("merges").asJsonList().orEmpty().mapNotNull { parseMergeRange(it) }
    val sheetView = parseExcelSheetViewObject(root.anyOf("sheetView", "sheet_view").asJsonObj())
    return ExcelViewportState(
        sheetName = root.str("sheetName", "sheet", default = "Sheet1"),
        rows = rows,
        columns = columns,
        cells = cells,
        merges = merges,
        sheetView = sheetView,
        revision = root.longVal("revision", default = 0L)
    )
}

fun parseExcelSheetInfoJson(json: String): ExcelSheetInfo {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelSheetInfo()
    val sheets = root.anyOf("sheets").asJsonList().orEmpty().mapNotNull { item ->
        when (item) {
            is String -> ExcelSheetTab(name = item)
            is Map<*, *> -> {
                val obj = item.asJsonObj() ?: return@mapNotNull null
                ExcelSheetTab(
                    name = obj.str("name", default = "Sheet"),
                    hidden = obj.bool("hidden", default = false),
                    protectedSheet = obj.bool("protectedSheet", "protected", "isProtected", default = false),
                    tabColorHex = normalizeExcelHex(obj.anyOf("tabColorHex", "tabColor", "tab_color"))
                )
            }
            else -> null
        }
    }
    return ExcelSheetInfo(
        sheets = sheets,
        activeSheet = root.intVal("activeSheet", "active_sheet", default = 0),
        canUndo = root.bool("canUndo", "can_undo", default = false),
        canRedo = root.bool("canRedo", "can_redo", default = false),
        undoLabel = root.optStr("undoLabel", "undo_label"),
        redoLabel = root.optStr("redoLabel", "redo_label"),
        dirty = root.bool("dirty", default = false)
    )
}

fun parseExcelSelectionJson(json: String): ExcelSelectionState {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelSelectionState()
    val activeRow = root.intVal("activeRow", "active_row", default = 0).coerceAtLeast(0)
    val activeCol = root.intVal("activeCol", "active_col", default = 0).coerceAtLeast(0)
    val ranges = root.anyOf("ranges").asJsonList().orEmpty().mapNotNull { parseMergeRange(it) }
    val lastRange = ranges.lastOrNull()
    val startRow = root.intVal("startRow", "start_row", default = lastRange?.firstRow ?: activeRow).coerceAtLeast(0)
    val startCol = root.intVal("startCol", "start_col", default = lastRange?.firstCol ?: activeCol).coerceAtLeast(0)
    val endRow = root.intVal("endRow", "end_row", default = lastRange?.lastRow ?: activeRow).coerceAtLeast(0)
    val endCol = root.intVal("endCol", "end_col", default = lastRange?.lastCol ?: activeCol).coerceAtLeast(0)
    val fallbackName = excelRangeRef(startRow, startCol, endRow, endCol)
    return ExcelSelectionState(
        activeRow = activeRow,
        activeCol = activeCol,
        startRow = min(startRow, endRow),
        startCol = min(startCol, endCol),
        endRow = max(startRow, endRow),
        endCol = max(startCol, endCol),
        nameBox = root.str("nameBox", "name_box", default = fallbackName).ifBlank { fallbackName },
        formula = root.str("formula", default = ""),
        editable = root.bool("editable", default = true)
    )
}

fun parseExcelSelectionStatsJson(json: String): ExcelSelectionStats? {
    val parsed = safeParseJson(json) ?: return null
    val root = parsed.asJsonObj() ?: return null
    val count = root.longVal("count", default = 0L)
    val numeric = root.longVal("numeric", default = 0L)
    if (count == 0L && numeric == 0L && root.str("sum").isEmpty()) return null
    return ExcelSelectionStats(
        count = count,
        numeric = numeric,
        sum = root.str("sum", default = ""),
        average = root.str("average", "avg", default = ""),
        max = root.str("max", default = ""),
        min = root.str("min", default = "")
    )
}

fun parseExcelFormatStateJson(json: String): ExcelFormatState {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelFormatState()
    return ExcelFormatState(
        font = root.str("font", default = "Calibri").ifBlank { "Calibri" },
        size = root.floatVal("size", default = 11f),
        bold = root.bool("bold", default = false),
        italic = root.bool("italic", default = false),
        underline = root.bool("underline", default = false),
        strike = root.bool("strike", "strikethrough", default = false),
        across = root.str("across", default = "General"),
        down = root.str("down", default = "Bottom"),
        wrap = root.bool("wrap", default = false),
        merged = root.bool("merged", default = false),
        indent = root.intVal("indent", default = 0),
        numberKind = root.str("numberKind", "number_kind", default = "General").ifBlank { "General" },
        numberCode = root.str("numberCode", "number_code", default = "General"),
        rowHeight = root.floatVal("rowHeight", "row_height", default = 20f),
        colWidth = root.floatVal("colWidth", "col_width", default = 9f)
    )
}

private fun parseSwatchItem(item: Any?): ExcelColorSwatch? {
    return when (item) {
        is String -> {
            val hex = normalizeExcelHex(item) ?: return null
            ExcelColorSwatch(colorCommand = hex, hex = hex)
        }
        is Map<*, *> -> {
            val obj = item.asJsonObj() ?: return null
            val hex = normalizeExcelHex(obj.anyOf("hex", "argb", "color")) ?: return null
            val cmd = obj.str("color", "colorCommand", default = hex).ifBlank { hex }
            ExcelColorSwatch(colorCommand = cmd, hex = hex)
        }
        else -> null
    }
}

fun parseExcelColorChoicesJson(json: String): ExcelColorChoices {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelColorChoices.default()
    val theme = root.anyOf("theme").asJsonList().orEmpty().map { rowAny ->
        rowAny.asJsonList().orEmpty().mapNotNull { parseSwatchItem(it) }
    }.filter { it.isNotEmpty() }
    val standard = root.anyOf("standard").asJsonList().orEmpty().mapNotNull { parseSwatchItem(it) }
    return if (theme.isEmpty() && standard.isEmpty()) {
        ExcelColorChoices.default()
    } else {
        ExcelColorChoices(theme = theme, standard = standard)
    }
}

fun parseExcelFunctionsJson(json: String): List<ExcelFunctionItem> {
    val parsed = safeParseJson(json)
    val list = parsed.asJsonList()
        ?: parsed.asJsonObj()?.anyOf("functions", "items", "results").asJsonList()
        ?: return emptyList()
    return list.mapNotNull { item ->
        val obj = item.asJsonObj() ?: return@mapNotNull null
        val name = obj.str("name", default = "").trim()
        if (name.isEmpty()) return@mapNotNull null
        ExcelFunctionItem(
            name = name,
            category = obj.str("category", default = ""),
            signature = obj.str("signature", default = "$name()"),
            description = obj.str("description", default = "")
        )
    }
}

fun parseExcelFindResultJson(json: String): ExcelFindResult {
    val root = safeParseJson(json).asJsonObj() ?: return ExcelFindResult()
    val matches = root.anyOf("results", "matches").asJsonList().orEmpty().mapNotNull { item ->
        val obj = item.asJsonObj() ?: return@mapNotNull null
        val cell = obj.str("cell", default = "")
        if (cell.isEmpty()) return@mapNotNull null
        ExcelFindMatch(
            sheet = obj.str("sheet", default = ""),
            cell = cell,
            value = obj.str("value", "text", default = "")
        )
    }
    return ExcelFindResult(
        sheet = root.str("sheet", default = matches.firstOrNull()?.sheet.orEmpty()),
        cell = root.str("cell", default = matches.firstOrNull()?.cell.orEmpty()),
        value = root.str("value", default = matches.firstOrNull()?.value.orEmpty()),
        count = root.intVal("count", default = matches.size),
        matches = matches,
        replaced = root.intVal("replaced", default = 0)
    )
}

fun parseExcelFilterValuesJson(json: String): List<ExcelFilterValue> {
    val parsed = safeParseJson(json)
    val list = parsed.asJsonList()
        ?: parsed.asJsonObj()?.anyOf("values", "items").asJsonList()
        ?: return emptyList()
    return list.mapNotNull { item ->
        when (item) {
            is String -> ExcelFilterValue(text = item, shown = true)
            is Map<*, *> -> {
                val obj = item.asJsonObj() ?: return@mapNotNull null
                ExcelFilterValue(
                    text = obj.str("text", "value", default = ""),
                    shown = obj.bool("shown", "checked", "selected", default = true)
                )
            }
            else -> null
        }
    }
}

@Composable
fun SpreadsheetRichGrid(
    viewport: ExcelViewportState?,
    selection: ExcelSelectionState,
    searchQuery: String = "",
    activeFindCell: String? = null,
    onTapCell: (row: Int, col: Int, cell: ExcelCellView?) -> Unit,
    onDoubleTapCell: (row: Int, col: Int, cell: ExcelCellView?) -> Unit,
    onSelectRowHeader: (row: Int) -> Unit = {},
    onSelectColHeader: (col: Int) -> Unit = {},
    onTapColHeaderMenu: (col: Int) -> Unit = {},
    onTapRowHeaderMenu: (row: Int) -> Unit = {},
    onTapFilterButton: (row: Int, col: Int) -> Unit = { _, _ -> },
    onRequestViewportWindow: ((firstRow: Int, firstCol: Int, lastRow: Int, lastCol: Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    if (viewport == null) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = DocoraColors.Primary)
        }
        return
    }

    val hScroll = rememberScrollState()
    val vScroll = rememberLazyListState()
    var sheetZoom by remember { mutableFloatStateOf(1f) }

    val cellLookup = remember(viewport.cells) {
        viewport.cells.associateBy { it.row to it.col }
    }
    val rowMetaMap = remember(viewport.rows) {
        viewport.rows.associateBy { it.index }
    }
    val colMetaMap = remember(viewport.columns) {
        viewport.columns.associateBy { it.index }
    }
    val mergeLookup = remember(viewport.merges) {
        buildMap {
            for (m in viewport.merges) {
                for (r in m.firstRow..m.lastRow) {
                    for (c in m.firstCol..m.lastCol) {
                        put(r to c, m)
                    }
                }
            }
        }
    }

    val rowCount = maxOf(
        (viewport.rows.maxOfOrNull { it.index } ?: -1) + 1,
        viewport.sheetView.usedRows,
        35
    )
    val colCount = maxOf(
        (viewport.columns.maxOfOrNull { it.index } ?: -1) + 1,
        viewport.sheetView.usedCols,
        10
    )
    val frozenRows = viewport.sheetView.frozenRows.coerceIn(0, (rowCount - 1).coerceAtLeast(0))
    val frozenCols = viewport.sheetView.frozenCols.coerceIn(0, (colCount - 1).coerceAtLeast(0))

    val showHeadings = viewport.sheetView.headings
    val rowHeaderWidth = if (showHeadings) (40f * sheetZoom).dp else 0.dp
    val colHeaderHeight = if (showHeadings) (28f * sheetZoom).dp else 0.dp

    fun colWidthDp(col: Int): Dp {
        val raw = colMetaMap[col]?.size ?: viewport.sheetView.defaultColWidth
        return (raw.coerceIn(52f, 280f) * sheetZoom).dp
    }

    fun rowHeightDp(row: Int): Dp {
        val raw = rowMetaMap[row]?.size ?: viewport.sheetView.defaultRowHeight
        return (raw.coerceIn(24f, 140f) * sheetZoom).dp
    }

    if (onRequestViewportWindow != null) {
        val density = LocalDensity.current
        val hScrollCol = remember(hScroll.value, viewport.columns, frozenCols, colCount, sheetZoom, density) {
            val targetPx = hScroll.value.toFloat()
            var acc = 0f
            var col = frozenCols
            while (col < colCount) {
                val wPx = with(density) { colWidthDp(col).toPx() }
                if (acc + wPx > targetPx) break
                acc += wPx
                col++
            }
            col
        }
        val firstLoadedRow = viewport.rows.minOfOrNull { it.index } ?: 0
        val lastLoadedRow = viewport.rows.maxOfOrNull { it.index } ?: 0
        val firstLoadedCol = viewport.columns.minOfOrNull { it.index } ?: 0
        val lastLoadedCol = viewport.columns.maxOfOrNull { it.index } ?: 0

        LaunchedEffect(vScroll.firstVisibleItemIndex, hScrollCol, firstLoadedRow, lastLoadedRow, firstLoadedCol, lastLoadedCol, rowCount, colCount) {
            val firstVis = vScroll.firstVisibleItemIndex + frozenRows
            val needsRowDown = firstVis + 35 > lastLoadedRow && lastLoadedRow + 1 < rowCount
            val needsRowUp = firstVis < firstLoadedRow + 8 && firstLoadedRow > 0
            val needsColRight = hScrollCol + 8 > lastLoadedCol && lastLoadedCol + 1 < colCount
            val needsColLeft = hScrollCol < firstLoadedCol + 2 && firstLoadedCol > frozenCols
            if (needsRowDown || needsRowUp || needsColRight || needsColLeft) {
                val reqFirstRow = (firstVis - 20).coerceAtLeast(0)
                val reqLastRow = (reqFirstRow + 99).coerceAtMost((rowCount - 1).coerceAtLeast(0))
                val reqFirstCol = (hScrollCol - 4).coerceAtLeast(0)
                val reqLastCol = (reqFirstCol + 29).coerceAtMost((colCount - 1).coerceAtLeast(0))
                onRequestViewportWindow(reqFirstRow, reqFirstCol, reqLastRow, reqLastCol)
            }
        }
    }

    @Composable
    fun RenderCellSlice(r: Int, c: Int, rowHeight: Dp) {
        val merge = mergeLookup[r to c]
        if (merge != null && c > merge.firstCol) return

        val width = if (merge != null) {
            (merge.firstCol..merge.lastCol).sumOf { colWidthDp(it).value.toDouble() }.dp
        } else {
            colWidthDp(c)
        }

        val anchorRow = merge?.firstRow ?: r
        val anchorCol = merge?.firstCol ?: c
        val cell = cellLookup[anchorRow to anchorCol] ?: ExcelCellView(anchorRow, anchorCol)
        val isAnchorSlice = merge == null || (r == merge.firstRow && c == merge.firstCol)
        val isActive = selection.activeRow == anchorRow && selection.activeCol == anchorCol
        val inSelection = if (merge != null) {
            selection.contains(merge.firstRow, merge.firstCol) || selection.contains(r, c)
        } else {
            selection.contains(r, c)
        }
        val ref = excelCellRef(anchorRow, anchorCol)
        val isActiveFind = activeFindCell != null && activeFindCell.equals(ref, ignoreCase = true)
        val matchesSearch = searchQuery.isNotBlank() &&
            cell.text.contains(searchQuery, ignoreCase = true)

        val fillColor = parseColorOrNull(cell.fillHex)
        val baseBg = when {
            isActiveFind -> ExcelSearchActiveBg
            matchesSearch -> ExcelSearchMatchBg
            fillColor != null -> fillColor
            else -> ExcelSheetBg
        }

        val resolvedTextColor = if (isActiveFind || matchesSearch) {
            Color(0xFFF4F6FA)
        } else {
            parseColorOrNull(resolveCellTextColorHex(cell)) ?: Color(0xFFECEFF4)
        }
        val showGrid = viewport.sheetView.gridlines
        val leftEdge = cell.borders.left
        val rightEdge = cell.borders.right
        val topEdge = if (merge == null || r == merge.firstRow) cell.borders.top else null
        val bottomEdge = if (merge == null || r == merge.lastRow) cell.borders.bottom else null

        var overflowWidth = width
        if (merge == null && isAnchorSlice && cell.text.isNotEmpty() && !cell.numeric && !cell.wrap) {
            var nextCol = c + 1
            while (nextCol < colCount && nextCol <= c + 5 &&
                cellLookup[r to nextCol]?.text.isNullOrEmpty() &&
                mergeLookup[r to nextCol] == null
            ) {
                overflowWidth += colWidthDp(nextCol)
                nextCol++
            }
        }

        val hAlign = resolveHorizontalAlignment(cell)
        val vAlign = resolveVerticalAlignment(cell)
        val boxAlignment = combineAlignment(hAlign, vAlign)
        val decorations = buildList {
            if (cell.underline > 0) add(TextDecoration.Underline)
            if (cell.strike) add(TextDecoration.LineThrough)
        }
        val textDecoration = if (decorations.isEmpty()) TextDecoration.None else TextDecoration.combine(decorations)

        Box(
            modifier = Modifier
                .width(width)
                .height(rowHeight)
                .zIndex(if (isActive) 3f else if (overflowWidth > width) 1f else 0f)
                .background(baseBg)
                .then(
                    if (inSelection && !isActive) {
                        Modifier.background(ExcelSheetSelectedColor.copy(alpha = 0.16f))
                    } else Modifier
                )
                .drawBehind {
                    val gridStroke = 0.5.dp.toPx()
                    if (showGrid) {
                        if (leftEdge == null && c == anchorCol) {
                            drawLine(ExcelSheetGridColor, Offset(0f, 0f), Offset(0f, size.height), gridStroke)
                        }
                        if (topEdge == null && (merge == null || r == merge.firstRow)) {
                            drawLine(ExcelSheetGridColor, Offset(0f, 0f), Offset(size.width, 0f), gridStroke)
                        }
                        if (rightEdge == null) {
                            drawLine(ExcelSheetGridColor, Offset(size.width, 0f), Offset(size.width, size.height), gridStroke)
                        }
                        if (bottomEdge == null && (merge == null || r == merge.lastRow)) {
                            drawLine(ExcelSheetGridColor, Offset(0f, size.height), Offset(size.width, size.height), gridStroke)
                        }
                    }
                    fun drawEdge(edge: ExcelBorderEdge?, start: Offset, end: Offset) {
                        if (edge == null) return
                        val strokePx = when (edge.stroke.lowercase(Locale.ROOT)) {
                            "medium" -> 2.dp.toPx()
                            "thick" -> 3.dp.toPx()
                            "hair" -> 0.75.dp.toPx()
                            else -> 1.25.dp.toPx()
                        }
                        val edgeColor = parseColorOrNull(edge.colorHex) ?: Color(0xFFD0D5E0)
                        val effect = when (edge.stroke.lowercase(Locale.ROOT)) {
                            "dashed", "mediumdashed" -> PathEffect.dashPathEffect(floatArrayOf(8f, 5f))
                            "dotted" -> PathEffect.dashPathEffect(floatArrayOf(3f, 4f))
                            else -> null
                        }
                        drawLine(edgeColor, start, end, strokeWidth = strokePx, pathEffect = effect)
                    }
                    drawEdge(leftEdge, Offset(0f, 0f), Offset(0f, size.height))
                    drawEdge(topEdge, Offset(0f, 0f), Offset(size.width, 0f))
                    drawEdge(rightEdge, Offset(size.width, 0f), Offset(size.width, size.height))
                    drawEdge(bottomEdge, Offset(0f, size.height), Offset(size.width, size.height))

                    if (isActive || isActiveFind) {
                        val ringColor = if (isActive) ExcelSheetSelectedColor else Color(0xFF9F85FF)
                        val w = 2.dp.toPx()
                        drawRect(
                            color = ringColor,
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = w)
                        )
                    } else if (inSelection) {
                        val selStroke = 1.dp.toPx()
                        val selColor = ExcelSheetSelectedColor.copy(alpha = 0.8f)
                        val rMin = min(selection.startRow, selection.endRow)
                        val rMax = max(selection.startRow, selection.endRow)
                        val cMin = min(selection.startCol, selection.endCol)
                        val cMax = max(selection.startCol, selection.endCol)
                        if (r == rMin) drawLine(selColor, Offset(0f, 0f), Offset(size.width, 0f), selStroke)
                        if (r == rMax) drawLine(selColor, Offset(0f, size.height), Offset(size.width, size.height), selStroke)
                        if (c == cMin) drawLine(selColor, Offset(0f, 0f), Offset(0f, size.height), selStroke)
                        if (c == cMax) drawLine(selColor, Offset(size.width, 0f), Offset(size.width, size.height), selStroke)
                    }
                }
                .pointerInput(anchorRow, anchorCol, cell) {
                    detectTapGestures(
                        onTap = { onTapCell(anchorRow, anchorCol, cellLookup[anchorRow to anchorCol]) },
                        onDoubleTap = { onDoubleTapCell(anchorRow, anchorCol, cellLookup[anchorRow to anchorCol]) }
                    )
                }
                .padding(
                    start = (6 + cell.indent * 8).dp,
                    end = if (cell.filterButton && isAnchorSlice) 22.dp else 6.dp,
                    top = 2.dp,
                    bottom = 2.dp
                ),
            contentAlignment = boxAlignment
        ) {
            if (isAnchorSlice && cell.text.isNotEmpty()) {
                val textAlign = when (hAlign) {
                    Alignment.End -> TextAlign.End
                    Alignment.CenterHorizontally -> TextAlign.Center
                    else -> TextAlign.Start
                }
                Text(
                    text = cell.text,
                    color = resolvedTextColor,
                    fontSize = (cell.fontSize * sheetZoom).coerceIn(8f, 26f).sp,
                    fontWeight = if (cell.bold) FontWeight.Bold else FontWeight.Normal,
                    fontStyle = if (cell.italic) FontStyle.Italic else FontStyle.Normal,
                    textDecoration = textDecoration,
                    textAlign = textAlign,
                    maxLines = if (cell.wrap) 6 else 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = if (cell.numeric || cell.wrap || merge != null || hAlign != Alignment.Start) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .wrapContentWidth(align = Alignment.Start, unbounded = true)
                            .widthIn(max = (overflowWidth - 10.dp).coerceAtLeast(24.dp))
                    }
                )
            }
            if (isAnchorSlice && cell.filterButton) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(18.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .background(
                            if (cell.filtered) ExcelSheetSelectedColor.copy(alpha = 0.25f)
                            else ExcelSheetHeaderBg.copy(alpha = 0.85f)
                        )
                        .clickable { onTapFilterButton(anchorRow, anchorCol) },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (cell.filtered) Icons.Rounded.FilterAlt else Icons.Rounded.ArrowDropDown,
                        contentDescription = "Filter column",
                        tint = if (cell.filtered) ExcelSheetSelectedColor else ExcelViewerMutedText,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }

    @Composable
    fun RenderGridRow(r: Int) {
        val rh = rowHeightDp(r)
        val rowSelected = r in min(selection.startRow, selection.endRow)..max(selection.startRow, selection.endRow)
        val isFreezeBoundaryRow = frozenRows > 0 && r == frozenRows - 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    if (isFreezeBoundaryRow) {
                        drawLine(
                            color = ExcelSheetSelectedColor.copy(alpha = 0.7f),
                            start = Offset(0f, size.height),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                }
        ) {
            if (showHeadings) {
                Box(
                    modifier = Modifier
                        .width(rowHeaderWidth)
                        .height(rh)
                        .background(if (rowSelected) ExcelSheetTabSelectedBg else ExcelSheetHeaderBg)
                        .border(0.5.dp, ExcelSheetGridColor)
                        .pointerInput(r, rowSelected) {
                            detectTapGestures(
                                onTap = {
                                    if (rowSelected && selection.startCol == 0) {
                                        onTapRowHeaderMenu(r)
                                    } else {
                                        onSelectRowHeader(r)
                                    }
                                },
                                onLongPress = { onTapRowHeaderMenu(r) }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${r + 1}",
                        color = if (rowSelected) Color.White else Color(0xFF9EA4B0),
                        fontSize = (11f * sheetZoom).coerceIn(8f, 16f).sp,
                        fontWeight = if (rowSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
            if (frozenCols > 0) {
                Row(
                    modifier = Modifier.drawBehind {
                        drawLine(
                            color = ExcelSheetSelectedColor.copy(alpha = 0.7f),
                            start = Offset(size.width, 0f),
                            end = Offset(size.width, size.height),
                            strokeWidth = 1.5.dp.toPx()
                        )
                    }
                ) {
                    for (c in 0 until frozenCols) {
                        RenderCellSlice(r, c, rh)
                    }
                }
            }
            Row(modifier = Modifier.weight(1f).horizontalScroll(hScroll)) {
                for (c in frozenCols until colCount) {
                    RenderCellSlice(r, c, rh)
                }
            }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExcelSheetBg)
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    do {
                        val event = awaitPointerEvent()
                        if (event.changes.count { it.pressed } >= 2) {
                            val zoomChange = event.calculateZoom()
                            if (zoomChange != 1f) {
                                sheetZoom = (sheetZoom * zoomChange).coerceIn(0.65f, 2.5f)
                                event.changes.forEach { it.consume() }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
    ) {
        if (showHeadings) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExcelSheetHeaderBg)
                    .border(0.5.dp, ExcelSheetGridColor)
            ) {
                Box(
                    modifier = Modifier
                        .width(rowHeaderWidth)
                        .height(colHeaderHeight)
                        .border(0.5.dp, ExcelSheetGridColor)
                )
                if (frozenCols > 0) {
                    Row(
                        modifier = Modifier.drawBehind {
                            drawLine(
                                color = ExcelSheetSelectedColor.copy(alpha = 0.7f),
                                start = Offset(size.width, 0f),
                                end = Offset(size.width, size.height),
                                strokeWidth = 1.5.dp.toPx()
                            )
                        }
                    ) {
                        for (c in 0 until frozenCols) {
                            ColHeaderBox(
                                col = c,
                                width = colWidthDp(c),
                                height = colHeaderHeight,
                                zoom = sheetZoom,
                                selected = c in min(selection.startCol, selection.endCol)..max(selection.startCol, selection.endCol),
                                onSelectColHeader = onSelectColHeader,
                                onTapColHeaderMenu = onTapColHeaderMenu
                            )
                        }
                    }
                }
                Row(modifier = Modifier.weight(1f).horizontalScroll(hScroll)) {
                    for (c in frozenCols until colCount) {
                        ColHeaderBox(
                            col = c,
                            width = colWidthDp(c),
                            height = colHeaderHeight,
                            zoom = sheetZoom,
                            selected = c in min(selection.startCol, selection.endCol)..max(selection.startCol, selection.endCol),
                            onSelectColHeader = onSelectColHeader,
                            onTapColHeaderMenu = onTapColHeaderMenu
                        )
                    }
                }
            }
        }

        for (r in 0 until frozenRows) {
            RenderGridRow(r)
        }

        LazyColumn(
            state = vScroll,
            modifier = Modifier.fillMaxSize()
        ) {
            items(count = (rowCount - frozenRows).coerceAtLeast(0)) { offset ->
                RenderGridRow(offset + frozenRows)
            }
        }
    }
}

@Composable
private fun ColHeaderBox(
    col: Int,
    width: Dp,
    height: Dp,
    zoom: Float,
    selected: Boolean,
    onSelectColHeader: (Int) -> Unit,
    onTapColHeaderMenu: (Int) -> Unit
) {
    val letter = excelColLetter(col)
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(if (selected) ExcelSheetTabSelectedBg else ExcelSheetHeaderBg)
            .border(0.5.dp, ExcelSheetGridColor)
            .pointerInput(col, selected) {
                detectTapGestures(
                    onTap = {
                        if (selected) onTapColHeaderMenu(col) else onSelectColHeader(col)
                    },
                    onLongPress = { onTapColHeaderMenu(col) }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = letter,
            color = if (selected) Color.White else Color(0xFF9EA4B0),
            fontSize = (11f * zoom).coerceIn(8f, 18f).sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

private fun resolveHorizontalAlignment(cell: ExcelCellView): Alignment.Horizontal {
    return when (cell.across.lowercase(Locale.ROOT)) {
        "left" -> Alignment.Start
        "center", "centeracross", "distributed", "justify" -> Alignment.CenterHorizontally
        "right" -> Alignment.End
        else -> when {
            cell.numeric -> Alignment.End
            cell.centred -> Alignment.CenterHorizontally
            else -> Alignment.Start
        }
    }
}

private fun resolveVerticalAlignment(cell: ExcelCellView): Alignment.Vertical {
    return when (cell.down.lowercase(Locale.ROOT)) {
        "top" -> Alignment.Top
        "center", "middle", "distributed", "justify" -> Alignment.CenterVertically
        else -> Alignment.Bottom
    }
}

private fun combineAlignment(h: Alignment.Horizontal, v: Alignment.Vertical): Alignment {
    return when {
        v == Alignment.Top && h == Alignment.Start -> Alignment.TopStart
        v == Alignment.Top && h == Alignment.CenterHorizontally -> Alignment.TopCenter
        v == Alignment.Top && h == Alignment.End -> Alignment.TopEnd
        v == Alignment.CenterVertically && h == Alignment.Start -> Alignment.CenterStart
        v == Alignment.CenterVertically && h == Alignment.CenterHorizontally -> Alignment.Center
        v == Alignment.CenterVertically && h == Alignment.End -> Alignment.CenterEnd
        v == Alignment.Bottom && h == Alignment.Start -> Alignment.BottomStart
        v == Alignment.Bottom && h == Alignment.CenterHorizontally -> Alignment.BottomCenter
        else -> Alignment.BottomEnd
    }
}

@Composable
fun SpreadsheetRichFormulaBar(
    selection: ExcelSelectionState,
    formulaInput: String,
    onFormulaInputChange: (String) -> Unit,
    onCommitFormula: () -> Unit,
    onCancelFormula: () -> Unit,
    onOpenFunctionPicker: () -> Unit,
    onQuickAutoSum: (String) -> Unit = {},
    selectionStats: ExcelSelectionStats? = null,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    var hasFocus by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (selectionStats != null && selectionStats.hasDisplayValues) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = ExcelViewerSurface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, ExcelViewerBorder)
            ) {
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatsBadge("Count", selectionStats.count.toString())
                    if (selectionStats.sum.isNotBlank()) StatsBadge("Sum", selectionStats.sum)
                    if (selectionStats.average.isNotBlank()) StatsBadge("Avg", selectionStats.average)
                    if (selectionStats.min.isNotBlank()) StatsBadge("Min", selectionStats.min)
                    if (selectionStats.max.isNotBlank()) StatsBadge("Max", selectionStats.max)
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = ExcelViewerSurface,
            border = BorderStroke(1.dp, ExcelViewerBorder)
        ) {
            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = ExcelSheetTabSelectedBg,
                        border = BorderStroke(1.dp, ExcelSheetSelectedColor.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = selection.nameBox.ifBlank { selection.activeCellRef },
                            color = ExcelSheetSelectedColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }

                    Surface(
                        onClick = onOpenFunctionPicker,
                        shape = RoundedCornerShape(10.dp),
                        color = Color(0xFF282D37),
                        border = BorderStroke(1.dp, ExcelViewerBorder)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Functions,
                                contentDescription = "Function picker",
                                tint = ExcelSheetSelectedColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Text("fx", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    val fieldModifier = Modifier
                        .weight(1f)
                        .then(if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier)
                        .onFocusChanged { hasFocus = it.isFocused }

                    OutlinedTextField(
                        value = formulaInput,
                        onValueChange = onFormulaInputChange,
                        enabled = selection.editable,
                        singleLine = true,
                        placeholder = {
                            Text(
                                text = if (selection.editable) "Enter value or =FORMULA()" else "Protected cell",
                                color = ExcelViewerMutedText,
                                fontSize = 13.sp
                            )
                        },
                        textStyle = TextStyle(color = Color.White, fontSize = 13.5.sp),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onCommitFormula() }),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            disabledTextColor = ExcelViewerMutedText,
                            focusedContainerColor = Color(0xFF151920),
                            unfocusedContainerColor = Color(0xFF151920),
                            disabledContainerColor = Color(0xFF151920),
                            focusedBorderColor = ExcelSheetSelectedColor,
                            unfocusedBorderColor = ExcelViewerBorder,
                            cursorColor = Color.White
                        ),
                        modifier = fieldModifier
                    )

                    if (selection.editable && (hasFocus || formulaInput != selection.formula)) {
                        IconButton(onClick = onCancelFormula, modifier = Modifier.size(32.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cancel formula edit",
                                tint = ExcelViewerMutedText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = onCommitFormula,
                        enabled = selection.editable,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = "Apply formula or value",
                            tint = if (selection.editable) Color(0xFF5EE09A) else Color(0xFF6F7582),
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                AnimatedVisibility(visible = hasFocus || formulaInput.startsWith("=")) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("SUM", "AVERAGE", "COUNT", "MAX", "MIN").forEach { fn ->
                            Surface(
                                onClick = { onQuickAutoSum(fn) },
                                shape = RoundedCornerShape(10.dp),
                                color = Color(0xFF282D37),
                                border = BorderStroke(1.dp, ExcelViewerBorder)
                            ) {
                                Text(
                                    text = fn,
                                    color = ExcelSheetSelectedColor,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
private fun StatsBadge(label: String, value: String) {
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = ExcelViewerMutedText, fontSize = 11.sp)
        Text(value, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SpreadsheetFindReplaceBar(
    findWhat: String,
    onFindWhatChange: (String) -> Unit,
    replaceWith: String,
    onReplaceWithChange: (String) -> Unit,
    matchCase: Boolean,
    onMatchCaseChange: (Boolean) -> Unit,
    wholeCell: Boolean,
    onWholeCellChange: (Boolean) -> Unit,
    lookInFormulas: Boolean,
    onLookInFormulasChange: (Boolean) -> Unit,
    withinWorkbook: Boolean,
    onWithinWorkbookChange: (Boolean) -> Unit,
    findResult: ExcelFindResult? = null,
    onFindNext: () -> Unit,
    onReplace: () -> Unit,
    onReplaceAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showReplace by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = ExcelViewerSurface,
        border = BorderStroke(1.dp, ExcelViewerBorder)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = findWhat,
                    onValueChange = onFindWhatChange,
                    singleLine = true,
                    placeholder = { Text("Find in sheet...", color = ExcelViewerMutedText, fontSize = 13.sp) },
                    textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { onFindNext() }),
                    shape = RoundedCornerShape(12.dp),
                    colors = darkFieldColors(),
                    modifier = Modifier.weight(1f)
                )
                TextButton(onClick = onFindNext, enabled = findWhat.isNotEmpty()) {
                    Text("Next", color = if (findWhat.isNotEmpty()) ExcelSheetSelectedColor else ExcelViewerMutedText)
                }
                IconButton(onClick = { showReplace = !showReplace }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.FindReplace,
                        contentDescription = "Toggle replace",
                        tint = if (showReplace) ExcelSheetSelectedColor else ExcelViewerMutedText,
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(onClick = onClose, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close find", tint = Color.White, modifier = Modifier.size(19.dp))
                }
            }

            if (findResult != null) {
                val summary = when {
                    findResult.replaced > 0 -> "Replaced ${findResult.replaced} occurrence(s)"
                    findResult.count > 0 && findResult.cell.isNotBlank() ->
                        "${findResult.sheet.ifBlank { "Sheet" }}!${findResult.cell} · ${findResult.count} match(es)"
                    findWhat.isNotBlank() -> "No matches found"
                    else -> ""
                }
                if (summary.isNotEmpty()) {
                    Text(summary, color = ExcelViewerMutedText, fontSize = 11.5.sp)
                }
            }

            AnimatedVisibility(visible = showReplace) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedTextField(
                        value = replaceWith,
                        onValueChange = onReplaceWithChange,
                        singleLine = true,
                        placeholder = { Text("Replace with...", color = ExcelViewerMutedText, fontSize = 13.sp) },
                        textStyle = TextStyle(color = Color.White, fontSize = 13.sp),
                        shape = RoundedCornerShape(12.dp),
                        colors = darkFieldColors(),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onReplace, enabled = findWhat.isNotEmpty()) {
                        Text("Replace", color = ExcelSheetSelectedColor, fontSize = 12.sp)
                    }
                    TextButton(onClick = onReplaceAll, enabled = findWhat.isNotEmpty()) {
                        Text("All", color = ExcelSheetSelectedColor, fontSize = 12.sp)
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                DarkFilterChip(selected = matchCase, label = "Aa Case", onClick = { onMatchCaseChange(!matchCase) })
                DarkFilterChip(selected = wholeCell, label = "Whole cell", onClick = { onWholeCellChange(!wholeCell) })
                DarkFilterChip(
                    selected = lookInFormulas,
                    label = if (lookInFormulas) "In: Formulas" else "In: Values",
                    onClick = { onLookInFormulasChange(!lookInFormulas) }
                )
                DarkFilterChip(
                    selected = withinWorkbook,
                    label = if (withinWorkbook) "Scope: Workbook" else "Scope: Sheet",
                    onClick = { onWithinWorkbookChange(!withinWorkbook) }
                )
            }
        }
    }
}

@Composable
private fun DarkFilterChip(selected: Boolean, label: String, onClick: () -> Unit) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(label, fontSize = 11.sp) },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color(0xFF252A33),
            labelColor = ExcelViewerMutedText,
            selectedContainerColor = ExcelSheetTabSelectedBg,
            selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = ExcelViewerBorder,
            selectedBorderColor = ExcelSheetSelectedColor
        )
    )
}

@Composable
private fun darkFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = Color.White,
    unfocusedTextColor = Color.White,
    focusedContainerColor = Color(0xFF151920),
    unfocusedContainerColor = Color(0xFF151920),
    focusedBorderColor = ExcelSheetSelectedColor,
    unfocusedBorderColor = ExcelViewerBorder,
    cursorColor = Color.White
)

@Composable
fun SpreadsheetRichBottomDock(
    sheets: List<ExcelSheetTab>,
    activeSheetIndex: Int,
    canUndo: Boolean = true,
    canRedo: Boolean = true,
    busy: Boolean = false,
    onSelectSheet: (Int) -> Unit,
    onAddSheet: () -> Unit,
    onRenameSheet: (Int, String) -> Unit,
    onChangeSheetTabColor: (Int, String?) -> Unit,
    onDuplicateSheet: (Int) -> Unit,
    onHideSheet: (Int) -> Unit,
    onDeleteSheet: (Int) -> Unit,
    onOpenFormatSheet: () -> Unit,
    onOpenFxDataSheet: () -> Unit,
    onOpenRowsColsSheet: () -> Unit,
    onOpenFindReplace: () -> Unit,
    onOpenMoreSheet: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuSheetIndex by remember { mutableStateOf<Int?>(null) }
    var renameTargetIndex by remember { mutableStateOf<Int?>(null) }
    var colorTargetIndex by remember { mutableStateOf<Int?>(null) }

    val visibleSheets = remember(sheets) {
        sheets.mapIndexedNotNull { idx, tab -> if (!tab.hidden) idx to tab else null }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = ExcelViewerSurface,
            border = BorderStroke(1.dp, ExcelViewerBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                LazyRow(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(visibleSheets, key = { it.first }) { (index, tab) ->
                        val selected = index == activeSheetIndex
                        val tabColor = parseColorOrNull(tab.tabColorHex)
                        Box {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (selected) ExcelSheetTabSelectedBg else Color.Transparent)
                                    .pointerInput(index, selected) {
                                        detectTapGestures(
                                            onTap = {
                                                if (selected) menuSheetIndex = index else onSelectSheet(index)
                                            },
                                            onLongPress = { menuSheetIndex = index }
                                        )
                                    }
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (tabColor != null) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(tabColor)
                                    )
                                }
                                if (tab.protectedSheet) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Protected",
                                        tint = ExcelViewerMutedText,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                                Text(
                                    text = tab.name,
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                    maxLines = 1
                                )
                            }

                            DropdownMenu(
                                expanded = menuSheetIndex == index,
                                onDismissRequest = { menuSheetIndex = null },
                                containerColor = DocoraColors.Surface
                            ) {
                                DropdownMenuItem(
                                    text = { Text("Rename") },
                                    leadingIcon = { Icon(Icons.Rounded.Edit, null) },
                                    onClick = {
                                        menuSheetIndex = null
                                        renameTargetIndex = index
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Tab Color") },
                                    leadingIcon = { Icon(Icons.Rounded.Palette, null) },
                                    onClick = {
                                        menuSheetIndex = null
                                        colorTargetIndex = index
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Duplicate") },
                                    leadingIcon = { Icon(Icons.Rounded.ContentCopy, null) },
                                    onClick = {
                                        menuSheetIndex = null
                                        onDuplicateSheet(index)
                                    }
                                )
                                if (visibleSheets.size > 1) {
                                    DropdownMenuItem(
                                        text = { Text("Hide") },
                                        leadingIcon = { Icon(Icons.Rounded.VisibilityOff, null) },
                                        onClick = {
                                            menuSheetIndex = null
                                            onHideSheet(index)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Delete", color = DocoraColors.Error) },
                                        leadingIcon = { Icon(Icons.Rounded.DeleteOutline, null, tint = DocoraColors.Error) },
                                        onClick = {
                                            menuSheetIndex = null
                                            onDeleteSheet(index)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onAddSheet,
                    enabled = !busy,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = "Add sheet",
                        tint = ExcelSheetSelectedColor,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = ExcelViewerSurface,
            border = BorderStroke(1.dp, ExcelViewerBorder)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onUndo,
                    enabled = !busy && canUndo,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        tint = if (!busy && canUndo) Color.White else Color(0xFF6F7582),
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = !busy && canRedo,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        tint = if (!busy && canRedo) Color.White else Color(0xFF6F7582),
                        modifier = Modifier.size(20.dp)
                    )
                }
                RichDockButton(Icons.Rounded.FormatColorText, "Format", !busy, onOpenFormatSheet)
                RichDockButton(Icons.Rounded.Functions, "fx & Data", !busy, onOpenFxDataSheet)
                RichDockButton(Icons.Rounded.TableRows, "Rows/Cols", !busy, onOpenRowsColsSheet)
                RichDockButton(Icons.Rounded.Search, "Find", !busy, onOpenFindReplace)
                RichDockButton(Icons.Rounded.MoreHoriz, "More", !busy, onOpenMoreSheet)
            }
        }
    }

    renameTargetIndex?.let { idx ->
        val currentName = sheets.getOrNull(idx)?.name.orEmpty()
        var newName by remember(idx) { mutableStateOf(currentName) }
        AlertDialog(
            onDismissRequest = { renameTargetIndex = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Rename Sheet", style = MaterialTheme.typography.titleLarge) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Sheet name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onRenameSheet(idx, newName.trim())
                        renameTargetIndex = null
                    },
                    enabled = newName.trim().isNotEmpty()
                ) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { renameTargetIndex = null }) { Text("Cancel") }
            }
        )
    }

    colorTargetIndex?.let { idx ->
        val palette = listOf(
            null to "None",
            "#7050B8" to "Purple",
            "#2E7CF6" to "Blue",
            "#2E9E5B" to "Green",
            "#E67E22" to "Orange",
            "#E5484D" to "Red",
            "#F5B400" to "Gold"
        )
        AlertDialog(
            onDismissRequest = { colorTargetIndex = null },
            containerColor = DocoraColors.Surface,
            shape = RoundedCornerShape(22.dp),
            title = { Text("Tab Color", style = MaterialTheme.typography.titleLarge) },
            text = {
                Column(
                    modifier = Modifier
                        .heightIn(max = 320.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    palette.forEach { (hex, label) ->
                        val swatchColor = parseColorOrNull(hex)
                        Surface(
                            onClick = {
                                onChangeSheetTabColor(idx, hex)
                                colorTargetIndex = null
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = DocoraColors.SurfaceTinted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor ?: Color.Transparent)
                                        .border(1.dp, DocoraColors.Outline, CircleShape)
                                )
                                Text(label, color = DocoraColors.TextPrimary)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { colorTargetIndex = null }) { Text("Close") }
            }
        )
    }
}

@Composable
private fun RichDockButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 7.dp, vertical = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (enabled) Color.White else Color(0xFF6F7582),
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(2.dp))
        Text(
            text = label,
            color = if (enabled) Color.White else Color(0xFF6F7582),
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SpreadsheetToolsBottomSheet(
    initialSection: ExcelToolSection = ExcelToolSection.ALL,
    cellRef: String,
    selectionRef: String,
    cellFormat: ExcelFormatState,
    sheetView: ExcelSheetView,
    colorChoices: ExcelColorChoices = ExcelColorChoices.default(),
    onDismiss: () -> Unit,
    onRunCommand: (command: String, argsJson: String) -> Unit,
    onSaveAsFormat: (extension: String) -> Unit,
    onExportPdfFitToPage: () -> Unit = { onSaveAsFormat("pdf") },
    onShare: () -> Unit = {},
    onRefresh: () -> Unit = {},
    onOpenFunctionPicker: () -> Unit = {},
    onOpenFindReplace: () -> Unit = {}
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    var colorTarget by remember { mutableStateOf("fill") }
    val targetRange = selectionRef.ifBlank { cellRef }
    val rowNumber = cellRef.filter(Char::isDigit).toIntOrNull() ?: 1
    val colLetter = cellRef.takeWhile(Char::isLetter).ifBlank { "A" }

    DocoraGlassBottomSheetOverlay(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 20.dp)
        ) {
            item {
                Text(
                    text = "Spreadsheet Tools ($targetRange)",
                    style = MaterialTheme.typography.titleLarge,
                    color = docoraSheetTextColor()
                )
            }

            item {
                val glassOn = LocalLiquidGlassEnabled.current
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ExcelToolSection.entries) { section ->
                        val selected = section == activeSection
                        FilterChip(
                            selected = selected,
                            onClick = { activeSection = section },
                            label = { Text(section.label, fontSize = 12.sp) },
                            border = if (glassOn) {
                                BorderStroke(
                                    0.85.dp,
                                    if (selected) Color.Transparent else Color.White.copy(alpha = 0.22f)
                                )
                            } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = if (glassOn) Color.White.copy(alpha = 0.12f) else Color.Unspecified,
                                labelColor = if (glassOn) Color.White else Color.Unspecified,
                                selectedContainerColor = if (glassOn) DocoraColors.Primary else DocoraColors.PrimaryContainer,
                                selectedLabelColor = if (glassOn) Color.White else DocoraColors.PrimaryPressed
                            )
                        )
                    }
                }
            }

            if (activeSection == ExcelToolSection.ALL || activeSection == ExcelToolSection.FORMAT) {
                item { SheetSectionHeader("Text & Cell Format") }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormatTogglePill(Icons.Rounded.FormatBold, "Bold", cellFormat.bold) {
                            onRunCommand("home.bold", buildJsonObject("range" to targetRange))
                        }
                        FormatTogglePill(Icons.Rounded.FormatItalic, "Italic", cellFormat.italic) {
                            onRunCommand("home.italic", buildJsonObject("range" to targetRange))
                        }
                        FormatTogglePill(Icons.Rounded.FormatUnderlined, "Underline", cellFormat.underline) {
                            onRunCommand("home.underline", buildJsonObject("range" to targetRange))
                        }
                        FormatTogglePill(Icons.Rounded.FormatStrikethrough, "Strike", cellFormat.strike) {
                            onRunCommand("home.strikethrough", buildJsonObject("range" to targetRange))
                        }
                        FormatTogglePill(Icons.AutoMirrored.Rounded.WrapText, "Wrap", cellFormat.wrap) {
                            onRunCommand("home.wrapText", buildJsonObject("range" to targetRange))
                        }
                        FormatTogglePill(
                            Icons.AutoMirrored.Rounded.CallMerge,
                            if (cellFormat.merged) "Unmerge" else "Merge",
                            cellFormat.merged
                        ) {
                            val cmd = if (cellFormat.merged) "home.unmergeCells" else "home.mergeCenter"
                            onRunCommand(cmd, buildJsonObject("range" to targetRange))
                        }
                    }
                }

                item {
                    SheetSectionHeader("Font & Size (${cellFormat.font} · ${cellFormat.size.toInt()}pt)")
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LazyRow(
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(listOf("Calibri", "Arial", "Inter", "Roboto", "Georgia", "Courier New")) { fontName ->
                                val selected = cellFormat.font.equals(fontName, ignoreCase = true)
                                Surface(
                                    onClick = {
                                        onRunCommand("home.fontName", buildJsonObject("range" to targetRange, "name" to fontName))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (selected) {
                                        if (LocalLiquidGlassEnabled.current) DocoraColors.Primary else DocoraColors.PrimaryContainer
                                    } else docoraSheetRowColor()
                                ) {
                                    Text(
                                        fontName,
                                        fontSize = 12.sp,
                                        color = if (LocalLiquidGlassEnabled.current) Color.White
                                            else if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                        Surface(
                            onClick = { onRunCommand("home.decreaseFontSize", buildJsonObject("range" to targetRange)) },
                            shape = RoundedCornerShape(10.dp),
                            color = DocoraColors.SurfaceTinted
                        ) {
                            Text("A-", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                        Surface(
                            onClick = { onRunCommand("home.increaseFontSize", buildJsonObject("range" to targetRange)) },
                            shape = RoundedCornerShape(10.dp),
                            color = DocoraColors.SurfaceTinted
                        ) {
                            Text("A+", fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }

                item { SheetSectionHeader("Text & Fill Colors") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FormatTogglePill(Icons.Rounded.FormatColorFill, "Fill Color", colorTarget == "fill") {
                                colorTarget = "fill"
                            }
                            FormatTogglePill(Icons.Rounded.FormatColorText, "Text Color", colorTarget == "font") {
                                colorTarget = "font"
                            }
                            Surface(
                                onClick = {
                                    val cmd = if (colorTarget == "fill") "home.fillColor" else "home.fontColor"
                                    val arg = if (colorTarget == "fill") "none" else "auto"
                                    onRunCommand(cmd, buildJsonObject("range" to targetRange, "color" to arg))
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = DocoraColors.SurfaceTinted
                            ) {
                                Text(
                                    if (colorTarget == "fill") "No Fill" else "Auto",
                                    fontSize = 12.sp,
                                    color = DocoraColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }

                        val swatches = (colorChoices.standard + colorChoices.theme.flatten()).distinctBy { it.hex }.take(20)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            swatches.forEach { swatch ->
                                val c = parseColorOrNull(swatch.hex) ?: Color.Gray
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(1.dp, DocoraColors.Outline, CircleShape)
                                        .clickable {
                                            val cmd = if (colorTarget == "fill") "home.fillColor" else "home.fontColor"
                                            onRunCommand(cmd, buildJsonObject("range" to targetRange, "color" to swatch.hex))
                                        }
                                )
                            }
                        }
                    }
                }

                item { SheetSectionHeader("Alignment & Borders") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FormatTogglePill(Icons.AutoMirrored.Rounded.FormatAlignLeft, "Left", cellFormat.across == "Left") {
                                onRunCommand("home.alignLeft", buildJsonObject("range" to targetRange))
                            }
                            FormatTogglePill(Icons.Rounded.FormatAlignCenter, "Center", cellFormat.across == "Center") {
                                onRunCommand("home.alignCenter", buildJsonObject("range" to targetRange))
                            }
                            FormatTogglePill(Icons.AutoMirrored.Rounded.FormatAlignRight, "Right", cellFormat.across == "Right") {
                                onRunCommand("home.alignRight", buildJsonObject("range" to targetRange))
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FormatTogglePill(Icons.Rounded.VerticalAlignTop, "Top", cellFormat.down == "Top") {
                                onRunCommand("home.alignTop", buildJsonObject("range" to targetRange))
                            }
                            FormatTogglePill(Icons.Rounded.VerticalAlignCenter, "Middle", cellFormat.down == "Center") {
                                onRunCommand("home.alignMiddle", buildJsonObject("range" to targetRange))
                            }
                            FormatTogglePill(Icons.Rounded.VerticalAlignBottom, "Bottom", cellFormat.down == "Bottom") {
                                onRunCommand("home.alignBottom", buildJsonObject("range" to targetRange))
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "All" to "all",
                                "Outside" to "outside",
                                "Thick Box" to "thickOutside",
                                "Bottom" to "bottom",
                                "Top & Bottom" to "topBottom",
                                "No Border" to "none"
                            ).forEach { (label, preset) ->
                                Surface(
                                    onClick = {
                                        onRunCommand("home.borders", buildJsonObject("range" to targetRange, "preset" to preset))
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = docoraSheetRowColor(),
                                    border = docoraSheetRowBorder()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(Icons.Rounded.BorderAll, null, tint = docoraSheetHeaderColor(), modifier = Modifier.size(15.dp))
                                        Text(label, fontSize = 12.sp, color = docoraSheetTextColor())
                                    }
                                }
                            }
                        }
                    }
                }

                item { SheetSectionHeader("Number Format (${cellFormat.numberKind})") }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("General", "Number", "Currency", "Percentage", "Short Date", "Time", "Text").forEach { fmt ->
                            val selected = cellFormat.numberKind.equals(fmt, ignoreCase = true) ||
                                (fmt == "Short Date" && cellFormat.numberKind.equals("Date", ignoreCase = true))
                            Surface(
                                onClick = {
                                    onRunCommand("home.numberFormat", buildJsonObject("range" to targetRange, "format" to fmt))
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = when {
                                    LocalLiquidGlassEnabled.current && selected -> DocoraColors.Primary
                                    LocalLiquidGlassEnabled.current -> docoraSheetRowColor()
                                    selected -> DocoraColors.PrimaryContainer
                                    else -> DocoraColors.SurfaceTinted
                                },
                                border = if (selected && LocalLiquidGlassEnabled.current) null else docoraSheetRowBorder()
                            ) {
                                Text(
                                    fmt,
                                    fontSize = 12.sp,
                                    color = if (LocalLiquidGlassEnabled.current) Color.White
                                        else if (selected) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                )
                            }
                        }
                        Surface(
                            onClick = { onRunCommand("home.increaseDecimal", buildJsonObject("range" to targetRange)) },
                            shape = RoundedCornerShape(10.dp),
                            color = docoraSheetRowColor(),
                            border = docoraSheetRowBorder()
                        ) {
                            Text(".0+", fontSize = 12.sp, color = docoraSheetTextColor(), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                        Surface(
                            onClick = { onRunCommand("home.decreaseDecimal", buildJsonObject("range" to targetRange)) },
                            shape = RoundedCornerShape(10.dp),
                            color = docoraSheetRowColor(),
                            border = docoraSheetRowBorder()
                        ) {
                            Text(".0-", fontSize = 12.sp, color = docoraSheetTextColor(), fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp))
                        }
                    }
                }
            }

            if (activeSection == ExcelToolSection.ALL || activeSection == ExcelToolSection.ROWS_COLS) {
                item { SheetSectionHeader("Rows & Columns") }
                item {
                    SheetActionRow(Icons.Rounded.TableRows, "Insert row above ($rowNumber)") {
                        onDismiss()
                        onRunCommand("home.insertRows", buildJsonObject("rows" to "$rowNumber:$rowNumber"))
                    }
                    SheetActionRow(Icons.Rounded.ViewColumn, "Insert column left ($colLetter)") {
                        onDismiss()
                        onRunCommand("home.insertColumns", buildJsonObject("cols" to "$colLetter:$colLetter"))
                    }
                    SheetActionRow(Icons.Rounded.DeleteOutline, "Delete row $rowNumber") {
                        onDismiss()
                        onRunCommand("home.deleteRows", buildJsonObject("rows" to "$rowNumber:$rowNumber"))
                    }
                    SheetActionRow(Icons.Rounded.DeleteOutline, "Delete column $colLetter") {
                        onDismiss()
                        onRunCommand("home.deleteColumns", buildJsonObject("cols" to "$colLetter:$colLetter"))
                    }
                    SheetActionRow(Icons.Rounded.TableRows, "AutoFit row height") {
                        onDismiss()
                        onRunCommand("home.autofitRowHeight", buildJsonObject("rows" to "$rowNumber:$rowNumber"))
                    }
                    SheetActionRow(Icons.Rounded.ViewColumn, "AutoFit column width") {
                        onDismiss()
                        onRunCommand("home.autofitColumnWidth", buildJsonObject("cols" to "$colLetter:$colLetter"))
                    }
                    SheetActionRow(Icons.Rounded.LayersClear, "Clear contents ($targetRange)") {
                        onDismiss()
                        onRunCommand("edit.clearContents", buildJsonObject("range" to targetRange))
                    }
                    SheetActionRow(Icons.Rounded.LayersClear, "Clear formats ($targetRange)") {
                        onDismiss()
                        onRunCommand("edit.clearFormats", buildJsonObject("range" to targetRange))
                    }
                }
            }

            if (activeSection == ExcelToolSection.ALL || activeSection == ExcelToolSection.FREEZE_VIEW) {
                item { SheetSectionHeader("Freeze & View") }
                item {
                    SheetActionRow(Icons.Rounded.AcUnit, "Freeze top row") {
                        onDismiss()
                        onRunCommand("view.freezeTopRow", "{}")
                    }
                    SheetActionRow(Icons.Rounded.AcUnit, "Freeze first column") {
                        onDismiss()
                        onRunCommand("view.freezeFirstColumn", "{}")
                    }
                    SheetActionRow(Icons.Rounded.AcUnit, "Freeze panes at $cellRef") {
                        onDismiss()
                        onRunCommand("view.freezePanes", buildJsonObject("cell" to cellRef))
                    }
                    SheetActionRow(Icons.Rounded.AcUnit, "Unfreeze panes") {
                        onDismiss()
                        onRunCommand("view.unfreezePanes", "{}")
                    }
                    SheetActionRow(
                        Icons.Rounded.Functions,
                        if (sheetView.showFormulas) "Hide formulas (show values)" else "Show formulas"
                    ) {
                        onDismiss()
                        onRunCommand("formulas.showFormulas", buildJsonObject("on" to !sheetView.showFormulas))
                    }
                    SheetActionRow(
                        Icons.Rounded.GridOn,
                        if (sheetView.gridlines) "Hide gridlines" else "Show gridlines"
                    ) {
                        onDismiss()
                        onRunCommand("view.gridlines", buildJsonObject("on" to !sheetView.gridlines))
                    }
                }
            }

            if (activeSection == ExcelToolSection.ALL || activeSection == ExcelToolSection.DATA_EXPORT) {
                item { SheetSectionHeader("Data & Formulas") }
                item {
                    SheetActionRow(Icons.Rounded.SwapVert, "Sort A–Z") {
                        onDismiss()
                        onRunCommand("data.sortAscending", buildJsonObject("range" to targetRange))
                    }
                    SheetActionRow(Icons.Rounded.SwapVert, "Sort Z–A") {
                        onDismiss()
                        onRunCommand("data.sortDescending", buildJsonObject("range" to targetRange))
                    }
                    SheetActionRow(
                        Icons.Rounded.FilterAlt,
                        if (sheetView.autofilter) "Toggle AutoFilter (Active)" else "Enable AutoFilter"
                    ) {
                        onDismiss()
                        onRunCommand("data.filter", buildJsonObject("range" to targetRange))
                    }
                    SheetActionRow(Icons.Rounded.Calculate, "Calculate Now") {
                        onDismiss()
                        onRunCommand("formulas.calculateNow", "{}")
                    }
                    SheetActionRow(Icons.Rounded.Functions, "Insert Function (fx)") {
                        onDismiss()
                        onOpenFunctionPicker()
                    }
                    SheetActionRow(Icons.Rounded.Search, "Find & Replace") {
                        onDismiss()
                        onOpenFindReplace()
                    }
                }

                item { SheetSectionHeader("Save & Export") }
                item {
                    SheetActionRow(Icons.Rounded.SaveAs, "Save as XLSX") {
                        onDismiss()
                        onSaveAsFormat("xlsx")
                    }
                    SheetActionRow(Icons.Rounded.SaveAs, "Export as CSV") {
                        onDismiss()
                        onSaveAsFormat("csv")
                    }
                    SheetActionRow(Icons.Rounded.PictureAsPdf, "Export PDF (fit to page)") {
                        onDismiss()
                        onExportPdfFitToPage()
                    }
                    SheetActionRow(Icons.Rounded.Share, "Share document") {
                        onDismiss()
                        onShare()
                    }
                    SheetActionRow(Icons.Rounded.Refresh, "Refresh sheet") {
                        onDismiss()
                        onRefresh()
                    }
                }
            }
        }
    }
}

@Composable
private fun SheetSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = docoraSheetHeaderColor(),
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
    )
}

@Composable
private fun SheetActionRow(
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
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = docoraSheetHeaderColor(),
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(label, style = MaterialTheme.typography.bodyLarge, color = docoraSheetTextColor())
        }
    }
}

@Composable
private fun FormatTogglePill(
    icon: ImageVector,
    label: String,
    active: Boolean,
    onClick: () -> Unit
) {
    val glassOn = LocalLiquidGlassEnabled.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = when {
            glassOn && active -> DocoraColors.Primary
            glassOn -> Color.White.copy(alpha = 0.12f)
            active -> DocoraColors.PrimaryContainer
            else -> DocoraColors.SurfaceTinted
        },
        border = when {
            glassOn && active -> null
            glassOn -> BorderStroke(0.85.dp, Color.White.copy(alpha = 0.20f))
            active -> BorderStroke(1.dp, DocoraColors.Primary)
            else -> null
        }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (glassOn) Color.White else if (active) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal,
                color = if (active) DocoraColors.PrimaryPressed else DocoraColors.TextPrimary
            )
        }
    }
}

@Composable
fun SpreadsheetColumnFilterDialog(
    columnLabel: String,
    columnIndex: Int,
    values: List<ExcelFilterValue>,
    onSortAscending: () -> Unit,
    onSortDescending: () -> Unit,
    onApplyFilter: (selectedValues: List<String>, includeBlanks: Boolean) -> Unit,
    onClearFilter: () -> Unit,
    onDismiss: () -> Unit
) {
    var search by remember { mutableStateOf("") }
    val checkedMap = remember(columnIndex, values) {
        mutableStateMapOf<String, Boolean>().apply {
            values.forEach { put(it.text, it.shown) }
        }
    }
    val visibleItems = remember(values, search) {
        if (search.isBlank()) values
        else values.filter {
            val label = it.text.ifEmpty { "(Blanks)" }
            label.contains(search, ignoreCase = true)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text(
                text = "Filter $columnLabel",
                style = MaterialTheme.typography.titleLarge,
                color = DocoraColors.TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = { onSortAscending(); onDismiss() },
                        shape = RoundedCornerShape(12.dp),
                        color = DocoraColors.SurfaceTinted,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Sort A–Z",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                    Surface(
                        onClick = { onSortDescending(); onDismiss() },
                        shape = RoundedCornerShape(12.dp),
                        color = DocoraColors.SurfaceTinted,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            "Sort Z–A",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 9.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Search values") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = {
                        val allChecked = visibleItems.all { checkedMap[it.text] == true }
                        visibleItems.forEach { checkedMap[it.text] = !allChecked }
                    }) {
                        Text(if (visibleItems.all { checkedMap[it.text] == true }) "Clear All" else "Select All")
                    }
                    TextButton(onClick = {
                        onClearFilter()
                        onDismiss()
                    }) {
                        Text("Clear Filter", color = DocoraColors.Error)
                    }
                }

                HorizontalDivider(color = DocoraColors.Outline)

                if (visibleItems.isEmpty()) {
                    Text("No matching values.", style = MaterialTheme.typography.bodyMedium)
                } else {
                    LazyColumn(modifier = Modifier.heightIn(max = 260.dp)) {
                        items(visibleItems) { item ->
                            val isChecked = checkedMap[item.text] == true
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { checkedMap[item.text] = !isChecked }
                                    .padding(vertical = 4.dp, horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = isChecked,
                                    onCheckedChange = { checkedMap[item.text] = it }
                                )
                                Text(
                                    text = item.text.ifEmpty { "(Blanks)" },
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DocoraColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = {
                val includeBlanks = checkedMap[""] == true
                val selected = values.filter { it.text.isNotEmpty() && checkedMap[it.text] == true }.map { it.text }
                onApplyFilter(selected, includeBlanks)
                onDismiss()
            }) {
                Text("Apply")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun SpreadsheetFunctionPickerDialog(
    functions: List<ExcelFunctionItem>,
    onSelectFunction: (ExcelFunctionItem) -> Unit,
    onQuickAutoSum: (String) -> Unit,
    onSearchQueryChange: ((String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val catalog = remember(functions) {
        functions.ifEmpty { ExcelFunctionItem.defaultCatalog() }
    }
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }

    val categories = remember(catalog) {
        listOf("All") + catalog.mapNotNull { it.category.takeIf(String::isNotBlank) }.distinct()
    }

    val filtered = remember(catalog, query, selectedCategory) {
        catalog.filter { fn ->
            val catOk = selectedCategory == "All" || fn.category.equals(selectedCategory, ignoreCase = true)
            val qOk = query.isBlank() ||
                fn.name.contains(query, ignoreCase = true) ||
                fn.description.contains(query, ignoreCase = true)
            catOk && qOk
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DocoraColors.Surface,
        shape = RoundedCornerShape(22.dp),
        title = {
            Text("Insert Function (fx)", style = MaterialTheme.typography.titleLarge, color = DocoraColors.TextPrimary)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("AutoSum", style = MaterialTheme.typography.labelMedium, color = DocoraColors.Primary)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("SUM", "AVERAGE", "COUNT", "MAX", "MIN")) { fn ->
                        Surface(
                            onClick = {
                                onQuickAutoSum(fn)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = DocoraColors.PrimaryContainer
                        ) {
                            Text(
                                text = fn,
                                color = DocoraColors.PrimaryPressed,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = {
                        query = it
                        onSearchQueryChange?.invoke(it)
                    },
                    label = { Text("Search functions") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = cat == selectedCategory,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat, fontSize = 11.5.sp) }
                        )
                    }
                }

                LazyColumn(
                    modifier = Modifier.heightIn(max = 280.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { it.name }) { fn ->
                        Surface(
                            onClick = {
                                onSelectFunction(fn)
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = DocoraColors.SurfaceTinted,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = fn.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DocoraColors.PrimaryPressed
                                    )
                                    if (fn.category.isNotBlank()) {
                                        Text(
                                            text = fn.category,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DocoraColors.TextSecondary
                                        )
                                    }
                                }
                                if (fn.signature.isNotBlank()) {
                                    Text(
                                        text = fn.signature,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DocoraColors.TextPrimary
                                    )
                                }
                                if (fn.description.isNotBlank()) {
                                    Text(
                                        text = fn.description,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DocoraColors.TextSecondary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
