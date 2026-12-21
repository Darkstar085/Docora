package com.sipun.docora.ui.screens

import android.content.Context
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.BaseInputConnection
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.drag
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Article
import androidx.compose.material.icons.automirrored.rounded.FormatAlignLeft
import androidx.compose.material.icons.automirrored.rounded.FormatAlignRight
import androidx.compose.material.icons.automirrored.rounded.FormatIndentDecrease
import androidx.compose.material.icons.automirrored.rounded.FormatIndentIncrease
import androidx.compose.material.icons.automirrored.rounded.FormatListBulleted
import androidx.compose.material.icons.automirrored.rounded.MergeType
import androidx.compose.material.icons.automirrored.rounded.NoteAdd
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AddBox
import androidx.compose.material.icons.rounded.AddComment
import androidx.compose.material.icons.rounded.BorderAll
import androidx.compose.material.icons.rounded.BorderClear
import androidx.compose.material.icons.rounded.BorderOuter
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatAlignCenter
import androidx.compose.material.icons.rounded.FormatAlignJustify
import androidx.compose.material.icons.rounded.FormatBold
import androidx.compose.material.icons.rounded.FormatClear
import androidx.compose.material.icons.rounded.FormatColorFill
import androidx.compose.material.icons.rounded.FormatColorText
import androidx.compose.material.icons.rounded.FormatItalic
import androidx.compose.material.icons.rounded.FormatLineSpacing
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.FormatStrikethrough
import androidx.compose.material.icons.rounded.FormatUnderlined
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MoreHoriz
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SaveAs
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Subscript
import androidx.compose.material.icons.rounded.Superscript
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.TextFormat
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.sipun.docora.ui.theme.DocoraColors
import com.sipun.docora.ui.theme.DocoraGlassBottomSheetOverlay
import com.sipun.docora.ui.theme.DocoraViewerPillTint
import com.sipun.docora.ui.theme.LocalLiquidGlassEnabled
import com.sipun.docora.ui.theme.docoraGlassSurface
import com.sipun.docora.ui.theme.docoraGlassSwitchColors
import com.sipun.docora.ui.theme.docoraOverlayGlassColor
import com.sipun.docora.ui.theme.docoraSheetHeaderColor
import com.sipun.docora.ui.theme.docoraSheetRowBorder
import com.sipun.docora.ui.theme.docoraSheetRowColor
import com.sipun.docora.ui.theme.docoraSheetSecondaryTextColor
import com.sipun.docora.ui.theme.docoraSheetTextColor
import com.sipun.docora.ui.theme.docoraViewerGlassBorder
import com.sipun.docora.ui.theme.docoraViewerGlassColor
import java.util.Locale
import kotlin.math.hypot

private val WordViewerSurface = Color(0xFF1E2229)
private val WordViewerBorder = Color(0xFF303640)
private val WordViewerMutedText = Color(0xFFB5BCC9)
private val WordViewerDisabled = Color(0xFF6F7582)

data class WordCaretBox(
    val page: Int = 0,
    val x: Float = 0f,
    val top: Float = 0f,
    val height: Float = 0f,
    val width: Float = 0f
)

data class WordPageRect(
    val page: Int = 0,
    val x: Float = 0f,
    val y: Float = 0f,
    val width: Float = 0f,
    val height: Float = 0f
)

data class WordFormatState(
    val font: String? = null,
    val size: Float? = null,
    val bold: Boolean = false,
    val italic: Boolean = false,
    val underline: Boolean = false,
    val strikethrough: Boolean = false,
    val subscript: Boolean = false,
    val superscript: Boolean = false,
    val color: String? = null,
    val highlight: String? = null,
    val styleName: String? = null,
    val align: String = "left",
    val rtl: Boolean = false,
    val bullets: Boolean = false,
    val numbering: Boolean = false,
    val multilevel: Boolean = false,
    val lineSpacing: String = "1.0",
    val spaceBefore: Float = 0f,
    val spaceAfter: Float = 0f,
    val firstLine: Float = 0f,
    val inTable: Boolean = false,
    val objectKind: String? = null,
    val objectInline: Boolean = false,
    val objectIcon: Boolean = false,
    val story: String = "body",
    val cellValign: String? = null,
    val noteHere: String? = null
)

data class WordSelectionState(
    val collapsed: Boolean = true,
    val focusRect: WordCaretBox? = null,
    val anchorRect: WordCaretBox? = null,
    val selectionRects: List<WordPageRect> = emptyList(),
    val objectFrame: WordPageRect? = null,
    val equationRect: WordPageRect? = null
)

data class WordFindState(
    val count: Int = 0,
    val current: Int? = null,
    val matches: List<WordPageRect> = emptyList(),
    val currentRects: List<WordPageRect> = emptyList(),
    val currentLines: List<WordPageRect> = emptyList()
)

data class WordCommentItem(
    val id: Int,
    val author: String = "",
    val initials: String = "",
    val date: String = "",
    val dateUtc: String = "",
    val resolved: Boolean = false,
    val parent: Int? = null,
    val text: String = "",
    val anchorPage: Int? = null
)

data class WordWordCount(
    val pages: Int = 0,
    val words: Int = 0,
    val characters: Int = 0,
    val charactersWithSpaces: Int = 0,
    val paragraphs: Int = 0,
    val lines: Int = 0,
    val includeTextBoxes: Boolean = false
)

data class WordPageSetup(
    val width: Float = 612f,
    val height: Float = 792f,
    val landscape: Boolean = false,
    val marginTop: Float = 72f,
    val marginBottom: Float = 72f,
    val marginLeft: Float = 72f,
    val marginRight: Float = 72f
)

data class WordColorSwatch(
    val name: String,
    val hex: String,
    val label: String = ""
)

data class WordColorChoices(
    val theme: List<List<WordColorSwatch>> = emptyList(),
    val standard: List<WordColorSwatch> = emptyList(),
    val highlights: List<WordColorSwatch> = emptyList()
)

data class WordReviewState(
    val trackChanges: Boolean = false,
    val showMarkup: Boolean = true,
    val markup: String = "simpleMarkup",
    val comments: Int = 0,
    val revisions: Int = 0,
    val commentHere: Boolean = false
)

enum class WordNavKey {
    LEFT,
    RIGHT,
    UP,
    DOWN,
    HOME,
    END,
    PAGE_UP,
    PAGE_DOWN
}

enum class WordToolsSection(val label: String) {
    ALL("All"),
    FORMAT("Format"),
    INSERT("Insert"),
    LAYOUT("Layout"),
    REVIEW("Review"),
    FILE("Export")
}

private class WordJsonReader(private val src: String) {
    private var idx = 0

    fun parse(): Any? {
        skipWs()
        if (idx >= src.length) return null
        val value = readValue()
        skipWs()
        return if (idx == src.length) value else null
    }

    private fun skipWs() {
        while (idx < src.length && src[idx].isWhitespace()) idx++
    }

    private fun readValue(): Any? {
        skipWs()
        if (idx >= src.length) throw IllegalArgumentException("Unexpected end")
        return when (val ch = src[idx]) {
            '{' -> readObject()
            '[' -> readArray()
            '"' -> readString()
            't' -> readLiteral("true", true)
            'f' -> readLiteral("false", false)
            'n' -> readLiteral("null", null)
            '-', in '0'..'9' -> readNumber()
            else -> throw IllegalArgumentException("Unexpected char: $ch")
        }
    }

    private fun readObject(): Map<String, Any?> {
        idx++
        val map = LinkedHashMap<String, Any?>()
        skipWs()
        if (idx < src.length && src[idx] == '}') {
            idx++
            return map
        }
        while (idx < src.length) {
            skipWs()
            if (idx >= src.length || src[idx] != '"') throw IllegalArgumentException("Expected key")
            val key = readString()
            skipWs()
            if (idx >= src.length || src[idx] != ':') throw IllegalArgumentException("Expected :")
            idx++
            map[key] = readValue()
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else if (idx < src.length && src[idx] == '}') {
                idx++
                return map
            } else {
                throw IllegalArgumentException("Expected , or }")
            }
        }
        throw IllegalArgumentException("Unterminated object")
    }

    private fun readArray(): List<Any?> {
        idx++
        val list = ArrayList<Any?>()
        skipWs()
        if (idx < src.length && src[idx] == ']') {
            idx++
            return list
        }
        while (idx < src.length) {
            list.add(readValue())
            skipWs()
            if (idx < src.length && src[idx] == ',') {
                idx++
            } else if (idx < src.length && src[idx] == ']') {
                idx++
                return list
            } else {
                throw IllegalArgumentException("Expected , or ]")
            }
        }
        throw IllegalArgumentException("Unterminated array")
    }

    private fun readString(): String {
        idx++
        val sb = StringBuilder()
        while (idx < src.length) {
            val ch = src[idx++]
            when (ch) {
                '"' -> return sb.toString()
                '\\' -> {
                    if (idx >= src.length) throw IllegalArgumentException("Unterminated escape")
                    when (val esc = src[idx++]) {
                        '"', '\\', '/' -> sb.append(esc)
                        'b' -> sb.append('\b')
                        'f' -> sb.append('\u000C')
                        'n' -> sb.append('\n')
                        'r' -> sb.append('\r')
                        't' -> sb.append('\t')
                        'u' -> {
                            if (idx + 4 > src.length) throw IllegalArgumentException("Bad unicode")
                            val code = src.substring(idx, idx + 4).toInt(16)
                            sb.append(code.toChar())
                            idx += 4
                        }
                        else -> throw IllegalArgumentException("Bad escape: $esc")
                    }
                }
                else -> sb.append(ch)
            }
        }
        throw IllegalArgumentException("Unterminated string")
    }

    private fun readLiteral(expected: String, result: Any?): Any? {
        if (!src.regionMatches(idx, expected, 0, expected.length)) {
            throw IllegalArgumentException("Expected $expected")
        }
        idx += expected.length
        return result
    }

    private fun readNumber(): Number {
        val start = idx
        if (src[idx] == '-') idx++
        while (idx < src.length && src[idx].isDigit()) idx++
        var isFloat = false
        if (idx < src.length && src[idx] == '.') {
            isFloat = true
            idx++
            while (idx < src.length && src[idx].isDigit()) idx++
        }
        if (idx < src.length && (src[idx] == 'e' || src[idx] == 'E')) {
            isFloat = true
            idx++
            if (idx < src.length && (src[idx] == '+' || src[idx] == '-')) idx++
            while (idx < src.length && src[idx].isDigit()) idx++
        }
        val token = src.substring(start, idx)
        return if (isFloat) {
            token.toDouble()
        } else {
            token.toLongOrNull() ?: token.toDouble()
        }
    }
}

private fun parseJsonAny(json: String): Any? {
    val trimmed = json.trim()
    if (trimmed.isEmpty()) return null
    return runCatching { WordJsonReader(trimmed).parse() }.getOrNull()
}

@Suppress("UNCHECKED_CAST")
private fun Any?.asObj(): Map<String, Any?>? = this as? Map<String, Any?>

@Suppress("UNCHECKED_CAST")
private fun Any?.asArr(): List<Any?>? = this as? List<Any?>

private fun Map<String, Any?>.str(vararg keys: String): String? {
    for (k in keys) {
        val v = this[k]
        if (v is String) return v
    }
    return null
}

private fun Map<String, Any?>.bool(vararg keys: String): Boolean? {
    for (k in keys) {
        val v = this[k]
        if (v is Boolean) return v
    }
    return null
}

private fun Map<String, Any?>.intVal(vararg keys: String): Int? {
    for (k in keys) {
        val v = this[k]
        if (v is Number) return v.toInt()
    }
    return null
}

private fun Map<String, Any?>.floatVal(vararg keys: String): Float? {
    for (k in keys) {
        val v = this[k]
        if (v is Number) {
            val f = v.toFloat()
            if (f.isFinite()) return f
        }
    }
    return null
}

private fun parseCaretBox(raw: Any?): WordCaretBox? {
    val obj = raw.asObj() ?: return null
    val page = obj.intVal("page") ?: 0
    val x = obj.floatVal("x") ?: 0f
    val top = obj.floatVal("top", "y") ?: 0f
    val height = obj.floatVal("height") ?: 0f
    val width = obj.floatVal("width") ?: 0f
    return WordCaretBox(page = page, x = x, top = top, height = height, width = width)
}

private fun parsePageRect(raw: Any?): WordPageRect? {
    val obj = raw.asObj() ?: return null
    val page = obj.intVal("page") ?: 0
    val x = obj.floatVal("x") ?: 0f
    val y = obj.floatVal("y", "top") ?: 0f
    val width = obj.floatVal("width") ?: 0f
    val height = obj.floatVal("height") ?: 0f
    return WordPageRect(page = page, x = x, y = y, width = width, height = height)
}

private fun parsePageRectList(raw: Any?): List<WordPageRect> =
    raw.asArr()?.mapNotNull(::parsePageRect) ?: emptyList()

private fun parseSwatch(raw: Any?): WordColorSwatch? {
    val obj = raw.asObj() ?: return null
    val hex = obj.str("hex", "color") ?: return null
    val name = obj.str("name") ?: hex
    val label = obj.str("label") ?: name
    return WordColorSwatch(name = name, hex = hex, label = label)
}

fun parseWordFormatState(json: String): WordFormatState {
    val obj = parseJsonAny(json).asObj() ?: return WordFormatState()
    return WordFormatState(
        font = obj.str("font"),
        size = obj.floatVal("size"),
        bold = obj.bool("bold") ?: false,
        italic = obj.bool("italic") ?: false,
        underline = obj.bool("underline") ?: false,
        strikethrough = obj.bool("strikethrough", "strike") ?: false,
        subscript = obj.bool("subscript") ?: false,
        superscript = obj.bool("superscript") ?: false,
        color = obj.str("color"),
        highlight = obj.str("highlight"),
        styleName = obj.str("style_name", "styleName", "style"),
        align = obj.str("align") ?: "left",
        rtl = obj.bool("rtl") ?: false,
        bullets = obj.bool("bullets") ?: false,
        numbering = obj.bool("numbering") ?: false,
        multilevel = obj.bool("multilevel") ?: false,
        lineSpacing = obj.str("line_spacing", "lineSpacing") ?: "1.0",
        spaceBefore = obj.floatVal("space_before", "spaceBefore") ?: 0f,
        spaceAfter = obj.floatVal("space_after", "spaceAfter") ?: 0f,
        firstLine = obj.floatVal("first_line", "firstLine") ?: 0f,
        inTable = obj.bool("in_table", "inTable") ?: false,
        objectKind = obj.str("object", "objectKind"),
        objectInline = obj.bool("object_inline", "objectInline") ?: false,
        objectIcon = obj.bool("object_icon", "objectIcon") ?: false,
        story = obj.str("story") ?: "body",
        cellValign = obj.str("cell_valign", "cellValign"),
        noteHere = obj.str("note_here", "noteHere")
    )
}

fun parseWordSelectionState(json: String): WordSelectionState {
    val obj = parseJsonAny(json).asObj() ?: return WordSelectionState()
    val focus = parseCaretBox(obj["focusRect"] ?: obj["focus"])
    val anchor = parseCaretBox(obj["anchorRect"] ?: obj["anchor"])
    val rects = parsePageRectList(obj["selectionRects"] ?: obj["rects"])
    val objFrame = parsePageRect(obj["objectFrame"] ?: obj["object_frame"])
    val eqRect = parsePageRect(obj["equationRect"] ?: obj["equation"])
    val collapsed = obj.bool("collapsed") ?: rects.isEmpty()
    return WordSelectionState(
        collapsed = collapsed,
        focusRect = focus,
        anchorRect = anchor,
        selectionRects = rects,
        objectFrame = objFrame,
        equationRect = eqRect
    )
}

fun parseWordFindState(json: String): WordFindState {
    val obj = parseJsonAny(json).asObj() ?: return WordFindState()
    return WordFindState(
        count = (obj.intVal("count") ?: 0).coerceAtLeast(0),
        current = obj.intVal("current", "index"),
        matches = parsePageRectList(obj["matches"]),
        currentRects = parsePageRectList(obj["currentRects"] ?: obj["current_rects"]),
        currentLines = parsePageRectList(obj["currentLines"] ?: obj["current_lines"])
    )
}

fun parseWordComments(json: String): List<WordCommentItem> {
    val parsed = parseJsonAny(json) ?: return emptyList()
    val list = parsed.asArr() ?: parsed.asObj()?.get("comments").asArr() ?: return emptyList()
    return list.mapNotNull { entry ->
        val obj = entry.asObj() ?: return@mapNotNull null
        val id = obj.intVal("id") ?: return@mapNotNull null
        val anchorPage = obj.intVal("anchorPage", "anchor_page", "page")
            ?: obj["anchor"].asObj()?.intVal("page")
        WordCommentItem(
            id = id,
            author = obj.str("author") ?: "",
            initials = obj.str("initials") ?: "",
            date = obj.str("date") ?: "",
            dateUtc = obj.str("dateUtc", "date_utc") ?: "",
            resolved = obj.bool("resolved") ?: false,
            parent = obj.intVal("parent"),
            text = obj.str("text") ?: "",
            anchorPage = anchorPage
        )
    }
}

fun parseWordWordCount(json: String): WordWordCount {
    val obj = parseJsonAny(json).asObj() ?: return WordWordCount()
    return WordWordCount(
        pages = (obj.intVal("pages") ?: 0).coerceAtLeast(0),
        words = (obj.intVal("words") ?: 0).coerceAtLeast(0),
        characters = (obj.intVal("characters") ?: 0).coerceAtLeast(0),
        charactersWithSpaces = (obj.intVal("charactersWithSpaces", "characters_with_spaces") ?: 0).coerceAtLeast(0),
        paragraphs = (obj.intVal("paragraphs") ?: 0).coerceAtLeast(0),
        lines = (obj.intVal("lines") ?: 0).coerceAtLeast(0),
        includeTextBoxes = obj.bool("includeTextBoxes", "include_text_boxes") ?: false
    )
}

fun parseWordPageSetup(json: String): WordPageSetup {
    val obj = parseJsonAny(json).asObj() ?: return WordPageSetup()
    return WordPageSetup(
        width = obj.floatVal("width") ?: 612f,
        height = obj.floatVal("height") ?: 792f,
        landscape = obj.bool("landscape") ?: false,
        marginTop = obj.floatVal("margin_top", "marginTop") ?: 72f,
        marginBottom = obj.floatVal("margin_bottom", "marginBottom") ?: 72f,
        marginLeft = obj.floatVal("margin_left", "marginLeft") ?: 72f,
        marginRight = obj.floatVal("margin_right", "marginRight") ?: 72f
    )
}

fun parseWordColorChoices(json: String): WordColorChoices {
    val obj = parseJsonAny(json).asObj() ?: return WordColorChoices()
    val theme = obj["theme"].asArr()?.map { row ->
        row.asArr()?.mapNotNull(::parseSwatch) ?: emptyList()
    } ?: emptyList()
    val standard = obj["standard"].asArr()?.mapNotNull(::parseSwatch) ?: emptyList()
    val highlights = obj["highlights"].asArr()?.mapNotNull(::parseSwatch) ?: emptyList()
    return WordColorChoices(theme = theme, standard = standard, highlights = highlights)
}

fun parseWordReviewState(json: String): WordReviewState {
    val obj = parseJsonAny(json).asObj() ?: return WordReviewState()
    return WordReviewState(
        trackChanges = obj.bool("track_changes", "trackChanges") ?: false,
        showMarkup = obj.bool("show_markup", "showMarkup") ?: true,
        markup = obj.str("markup") ?: "simpleMarkup",
        comments = (obj.intVal("comments") ?: 0).coerceAtLeast(0),
        revisions = (obj.intVal("revisions") ?: 0).coerceAtLeast(0),
        commentHere = obj.bool("comment_here", "commentHere") ?: false
    )
}

fun parseWordHexColor(hex: String?): Color? {
    val clean = hex?.trim()?.removePrefix("#") ?: return null
    return when (clean.length) {
        6 -> clean.toLongOrNull(16)?.let { Color(0xFF000000L or it) }
        8 -> clean.toLongOrNull(16)?.let { Color(it) }
        else -> null
    }
}

fun wordHexMatches(a: String?, b: String?): Boolean {
    val cleanA = a?.trim()?.removePrefix("#") ?: return false
    val cleanB = b?.trim()?.removePrefix("#") ?: return false
    return cleanA.isNotEmpty() && cleanA.equals(cleanB, ignoreCase = true)
}

fun pxToWordPagePoint(
    offsetX: Float,
    offsetY: Float,
    viewWidthPx: Float,
    viewHeightPx: Float,
    pageWidthPt: Float,
    pageHeightPt: Float
): Pair<Float, Float> {
    if (viewWidthPx <= 0f || viewHeightPx <= 0f || pageWidthPt <= 0f || pageHeightPt <= 0f) {
        return 0f to 0f
    }
    val xPt = ((offsetX / viewWidthPx) * pageWidthPt).coerceIn(0f, pageWidthPt)
    val yPt = ((offsetY / viewHeightPx) * pageHeightPt).coerceIn(0f, pageHeightPt)
    return xPt to yPt
}

private class WordBridgeInputView(context: Context) : View(context) {
    var surroundingBefore: String = ""
    var selectedText: String = ""
    var surroundingAfter: String = ""
    var onCommitText: (String) -> Unit = {}
    var onComposingText: (String) -> Unit = {}
    var onDeleteSurrounding: (Int, Int) -> Unit = { _, _ -> }
    var onBackspace: () -> Unit = {}
    var onDeleteForward: () -> Unit = {}
    var onEnter: () -> Unit = {}
    var onTab: (Boolean) -> Unit = {}
    var onNavigateKey: (WordNavKey, Boolean) -> Unit = { _, _ -> }
    var onShortcut: (String) -> Unit = {}

    private var composingBuffer: String = ""

    init {
        isFocusable = true
        isFocusableInTouchMode = true
    }

    override fun onCheckIsTextEditor(): Boolean = true

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection {
        outAttrs.inputType = EditorInfo.TYPE_CLASS_TEXT or
            EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE or
            EditorInfo.TYPE_TEXT_FLAG_CAP_SENTENCES or
            EditorInfo.TYPE_TEXT_FLAG_AUTO_CORRECT
        outAttrs.imeOptions = EditorInfo.IME_ACTION_NONE or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        return object : BaseInputConnection(this, true) {
            override fun commitText(text: CharSequence?, newCursorPosition: Int): Boolean {
                val value = text?.toString().orEmpty()
                if (composingBuffer.isNotEmpty()) {
                    composingBuffer = ""
                    onComposingText("")
                }
                if (value.isNotEmpty()) {
                    onCommitText(value)
                }
                return true
            }

            override fun setComposingText(text: CharSequence?, newCursorPosition: Int): Boolean {
                val value = text?.toString().orEmpty()
                composingBuffer = value
                onComposingText(value)
                return true
            }

            override fun finishComposingText(): Boolean {
                if (composingBuffer.isNotEmpty()) {
                    val text = composingBuffer
                    composingBuffer = ""
                    onComposingText("")
                    onCommitText(text)
                }
                return true
            }

            override fun deleteSurroundingText(beforeLength: Int, afterLength: Int): Boolean {
                val before = beforeLength.coerceAtLeast(0)
                val after = afterLength.coerceAtLeast(0)
                if (before > 0 || after > 0) {
                    onDeleteSurrounding(before, after)
                }
                return true
            }

            override fun getTextBeforeCursor(n: Int, flags: Int): CharSequence =
                surroundingBefore.takeLast(n.coerceAtLeast(0))

            override fun getTextAfterCursor(n: Int, flags: Int): CharSequence =
                surroundingAfter.take(n.coerceAtLeast(0))

            override fun getSelectedText(flags: Int): CharSequence? =
                selectedText.takeIf { it.isNotEmpty() }

            override fun sendKeyEvent(event: KeyEvent): Boolean {
                if (handleKey(event)) return true
                return super.sendKeyEvent(event)
            }
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (handleKey(event)) return true
        return super.onKeyDown(keyCode, event)
    }

    private fun handleKey(event: KeyEvent): Boolean {
        if (event.action != KeyEvent.ACTION_DOWN) return false
        if (event.isCtrlPressed) {
            val combo = when (event.keyCode) {
                KeyEvent.KEYCODE_B -> "Ctrl+B"
                KeyEvent.KEYCODE_I -> "Ctrl+I"
                KeyEvent.KEYCODE_U -> "Ctrl+U"
                KeyEvent.KEYCODE_Z -> if (event.isShiftPressed) "Ctrl+Y" else "Ctrl+Z"
                KeyEvent.KEYCODE_Y -> "Ctrl+Y"
                KeyEvent.KEYCODE_F -> "Ctrl+F"
                KeyEvent.KEYCODE_A -> "Ctrl+A"
                KeyEvent.KEYCODE_C -> "Ctrl+C"
                KeyEvent.KEYCODE_X -> "Ctrl+X"
                KeyEvent.KEYCODE_V -> "Ctrl+V"
                else -> null
            }
            if (combo != null) {
                onShortcut(combo)
                return true
            }
        }
        val extend = event.isShiftPressed
        when (event.keyCode) {
            KeyEvent.KEYCODE_DEL -> {
                onBackspace()
                return true
            }
            KeyEvent.KEYCODE_FORWARD_DEL -> {
                onDeleteForward()
                return true
            }
            KeyEvent.KEYCODE_ENTER, KeyEvent.KEYCODE_NUMPAD_ENTER -> {
                onEnter()
                return true
            }
            KeyEvent.KEYCODE_TAB -> {
                onTab(extend)
                return true
            }
            KeyEvent.KEYCODE_DPAD_LEFT -> {
                onNavigateKey(WordNavKey.LEFT, extend)
                return true
            }
            KeyEvent.KEYCODE_DPAD_RIGHT -> {
                onNavigateKey(WordNavKey.RIGHT, extend)
                return true
            }
            KeyEvent.KEYCODE_DPAD_UP -> {
                onNavigateKey(WordNavKey.UP, extend)
                return true
            }
            KeyEvent.KEYCODE_DPAD_DOWN -> {
                onNavigateKey(WordNavKey.DOWN, extend)
                return true
            }
            KeyEvent.KEYCODE_MOVE_HOME -> {
                onNavigateKey(WordNavKey.HOME, extend)
                return true
            }
            KeyEvent.KEYCODE_MOVE_END -> {
                onNavigateKey(WordNavKey.END, extend)
                return true
            }
            KeyEvent.KEYCODE_PAGE_UP -> {
                onNavigateKey(WordNavKey.PAGE_UP, extend)
                return true
            }
            KeyEvent.KEYCODE_PAGE_DOWN -> {
                onNavigateKey(WordNavKey.PAGE_DOWN, extend)
                return true
            }
        }
        if (!event.isCtrlPressed && !event.isAltPressed) {
            val ch = event.unicodeChar
            if (ch != 0 && !Character.isISOControl(ch)) {
                onCommitText(ch.toChar().toString())
                return true
            }
        }
        return false
    }
}

@Composable
fun WordEditorInputBridge(
    active: Boolean,
    focusRequestKey: Int = 0,
    surroundingBefore: String = "",
    selectedText: String = "",
    surroundingAfter: String = "",
    onCommitText: (String) -> Unit,
    onComposingText: (String) -> Unit = {},
    onDeleteSurrounding: (before: Int, after: Int) -> Unit,
    onBackspace: () -> Unit,
    onDeleteForward: () -> Unit,
    onEnter: () -> Unit,
    onTab: (shift: Boolean) -> Unit,
    onNavigateKey: (direction: WordNavKey, extend: Boolean) -> Unit = { _, _ -> },
    onShortcut: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var hostView by remember { mutableStateOf<WordBridgeInputView?>(null) }

    val curCommit by rememberUpdatedState(onCommitText)
    val curComposing by rememberUpdatedState(onComposingText)
    val curDeleteSurrounding by rememberUpdatedState(onDeleteSurrounding)
    val curBackspace by rememberUpdatedState(onBackspace)
    val curDeleteForward by rememberUpdatedState(onDeleteForward)
    val curEnter by rememberUpdatedState(onEnter)
    val curTab by rememberUpdatedState(onTab)
    val curNavigate by rememberUpdatedState(onNavigateKey)
    val curShortcut by rememberUpdatedState(onShortcut)

    AndroidView(
        modifier = modifier.size(1.dp),
        factory = { context ->
            WordBridgeInputView(context).also { hostView = it }
        },
        update = { view ->
            hostView = view
            view.surroundingBefore = surroundingBefore
            view.selectedText = selectedText
            view.surroundingAfter = surroundingAfter
            view.onCommitText = { curCommit(it) }
            view.onComposingText = { curComposing(it) }
            view.onDeleteSurrounding = { b, a -> curDeleteSurrounding(b, a) }
            view.onBackspace = { curBackspace() }
            view.onDeleteForward = { curDeleteForward() }
            view.onEnter = { curEnter() }
            view.onTab = { curTab(it) }
            view.onNavigateKey = { dir, ext -> curNavigate(dir, ext) }
            view.onShortcut = { curShortcut(it) }
        }
    )

    LaunchedEffect(active, focusRequestKey, hostView) {
        val view = hostView ?: return@LaunchedEffect
        val imm = view.context.getSystemService(InputMethodManager::class.java)
        if (active) {
            view.requestFocus()
            imm?.showSoftInput(view, 0)
        } else {
            imm?.hideSoftInputFromWindow(view.windowToken, 0)
            view.clearFocus()
        }
    }
}

@Composable
fun WordInteractivePageOverlay(
    pageIndex: Int,
    pageWidthPt: Float,
    pageHeightPt: Float,
    selectionState: WordSelectionState,
    findState: WordFindState,
    interactive: Boolean,
    modifier: Modifier = Modifier,
    onTapPage: (page: Int, xPt: Float, yPt: Float) -> Unit,
    onDoubleTapPage: (page: Int, xPt: Float, yPt: Float) -> Unit = { _, _, _ -> },
    onLongPressPage: (page: Int, xPt: Float, yPt: Float) -> Unit = { _, _, _ -> },
    onDragSelectionHandle: (end: String, page: Int, xPt: Float, yPt: Float) -> Unit = { _, _, _, _ -> }
) {
    val curSelection by rememberUpdatedState(selectionState)
    val curPageWidth by rememberUpdatedState(pageWidthPt)
    val curPageHeight by rememberUpdatedState(pageHeightPt)
    val curTap by rememberUpdatedState(onTapPage)
    val curDoubleTap by rememberUpdatedState(onDoubleTapPage)
    val curLongPress by rememberUpdatedState(onLongPressPage)
    val curDragHandle by rememberUpdatedState(onDragSelectionHandle)

    val density = LocalDensity.current
    val handleHitRadiusPx = with(density) { 26.dp.toPx() }
    val handleRadiusPx = with(density) { 6.dp.toPx() }
    val caretStrokePx = with(density) { 2.dp.toPx() }

    val blinkTransition = rememberInfiniteTransition(label = "wordCaret")
    val caretAlpha by blinkTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 530),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wordCaretAlpha"
    )

    Box(
        modifier = modifier
            .then(
                if (interactive) {
                    Modifier
                        .pointerInput(pageIndex) {
                            awaitEachGesture {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val sel = curSelection
                                val pw = curPageWidth
                                val ph = curPageHeight
                                if (!sel.collapsed && pw > 0f && ph > 0f && size.width > 0 && size.height > 0) {
                                    val sx = size.width.toFloat() / pw
                                    val sy = size.height.toFloat() / ph
                                    val anchorPx = sel.anchorRect?.takeIf { it.page == pageIndex }?.let {
                                        Offset(it.x * sx, (it.top + it.height) * sy)
                                    }
                                    val focusPx = sel.focusRect?.takeIf { it.page == pageIndex }?.let {
                                        Offset(it.x * sx, (it.top + it.height) * sy)
                                    }
                                    val anchorDist = anchorPx?.let { hypot(down.position.x - it.x, down.position.y - it.y) }
                                    val focusDist = focusPx?.let { hypot(down.position.x - it.x, down.position.y - it.y) }
                                    val targetEnd = when {
                                        focusDist != null && focusDist <= handleHitRadiusPx &&
                                            (anchorDist == null || focusDist <= anchorDist) -> "focus"
                                        anchorDist != null && anchorDist <= handleHitRadiusPx -> "anchor"
                                        else -> null
                                    }
                                    if (targetEnd != null) {
                                        down.consume()
                                        drag(down.id) { change ->
                                            change.consume()
                                            val (xPt, yPt) = pxToWordPagePoint(
                                                change.position.x,
                                                change.position.y,
                                                size.width.toFloat(),
                                                size.height.toFloat(),
                                                pw,
                                                ph
                                            )
                                            curDragHandle(targetEnd, pageIndex, xPt, yPt)
                                        }
                                    }
                                }
                            }
                        }
                        .pointerInput(pageIndex) {
                            detectTapGestures(
                                onTap = { offset ->
                                    val (xPt, yPt) = pxToWordPagePoint(
                                        offset.x,
                                        offset.y,
                                        size.width.toFloat(),
                                        size.height.toFloat(),
                                        curPageWidth,
                                        curPageHeight
                                    )
                                    curTap(pageIndex, xPt, yPt)
                                },
                                onDoubleTap = { offset ->
                                    val (xPt, yPt) = pxToWordPagePoint(
                                        offset.x,
                                        offset.y,
                                        size.width.toFloat(),
                                        size.height.toFloat(),
                                        curPageWidth,
                                        curPageHeight
                                    )
                                    curDoubleTap(pageIndex, xPt, yPt)
                                },
                                onLongPress = { offset ->
                                    val (xPt, yPt) = pxToWordPagePoint(
                                        offset.x,
                                        offset.y,
                                        size.width.toFloat(),
                                        size.height.toFloat(),
                                        curPageWidth,
                                        curPageHeight
                                    )
                                    curLongPress(pageIndex, xPt, yPt)
                                }
                            )
                        }
                } else {
                    Modifier
                }
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (pageWidthPt <= 0f || pageHeightPt <= 0f) return@Canvas
            val sx = size.width / pageWidthPt
            val sy = size.height / pageHeightPt

            findState.matches.forEach { rect ->
                if (rect.page == pageIndex) {
                    drawRect(
                        color = Color(0x55FBBF24),
                        topLeft = Offset(rect.x * sx, rect.y * sy),
                        size = Size((rect.width * sx).coerceAtLeast(2f), (rect.height * sy).coerceAtLeast(2f))
                    )
                }
            }
            findState.currentLines.forEach { rect ->
                if (rect.page == pageIndex) {
                    drawRect(
                        color = Color(0x33FF9800),
                        topLeft = Offset(rect.x * sx, rect.y * sy),
                        size = Size((rect.width * sx).coerceAtLeast(2f), (rect.height * sy).coerceAtLeast(2f))
                    )
                }
            }
            findState.currentRects.forEach { rect ->
                if (rect.page == pageIndex) {
                    val topLeft = Offset(rect.x * sx, rect.y * sy)
                    val rectSize = Size((rect.width * sx).coerceAtLeast(2f), (rect.height * sy).coerceAtLeast(2f))
                    drawRect(color = Color(0x77FF9800), topLeft = topLeft, size = rectSize)
                    drawRect(color = Color(0xFFE65100), topLeft = topLeft, size = rectSize, style = Stroke(width = 2f))
                }
            }

            selectionState.equationRect?.takeIf { it.page == pageIndex }?.let { rect ->
                drawRoundRect(
                    color = DocoraColors.Primary.copy(alpha = 0.14f),
                    topLeft = Offset(rect.x * sx, rect.y * sy),
                    size = Size((rect.width * sx).coerceAtLeast(4f), (rect.height * sy).coerceAtLeast(4f)),
                    cornerRadius = CornerRadius(4f, 4f)
                )
            }

            selectionState.selectionRects.forEach { rect ->
                if (rect.page == pageIndex) {
                    drawRect(
                        color = DocoraColors.Primary.copy(alpha = 0.28f),
                        topLeft = Offset(rect.x * sx, rect.y * sy),
                        size = Size((rect.width * sx).coerceAtLeast(2f), (rect.height * sy).coerceAtLeast(2f))
                    )
                }
            }

            selectionState.objectFrame?.takeIf { it.page == pageIndex }?.let { rect ->
                val topLeft = Offset(rect.x * sx, rect.y * sy)
                val rectSize = Size((rect.width * sx).coerceAtLeast(4f), (rect.height * sy).coerceAtLeast(4f))
                drawRect(
                    color = DocoraColors.Primary,
                    topLeft = topLeft,
                    size = rectSize,
                    style = Stroke(width = 3f)
                )
            }

            if (interactive) {
                selectionState.focusRect?.takeIf { it.page == pageIndex }?.let { caret ->
                    val alpha = if (selectionState.collapsed) caretAlpha else 1f
                    val caretColor = DocoraColors.Primary.copy(alpha = alpha)
                    val cx = caret.x * sx
                    val cy = caret.top * sy
                    if (caret.width > 0f && caret.height <= 0f) {
                        drawLine(
                            color = caretColor,
                            start = Offset(cx, cy),
                            end = Offset((caret.x + caret.width) * sx, cy),
                            strokeWidth = caretStrokePx
                        )
                    } else {
                        val h = (caret.height * sy).coerceAtLeast(12f)
                        drawLine(
                            color = caretColor,
                            start = Offset(cx, cy),
                            end = Offset(cx, cy + h),
                            strokeWidth = caretStrokePx
                        )
                    }
                    if (!selectionState.collapsed) {
                        val h = (caret.height * sy).coerceAtLeast(12f)
                        drawCircle(
                            color = DocoraColors.Primary,
                            radius = handleRadiusPx,
                            center = Offset(cx, cy + h + handleRadiusPx)
                        )
                    }
                }
                if (!selectionState.collapsed) {
                    selectionState.anchorRect?.takeIf { it.page == pageIndex }?.let { anchor ->
                        val ax = anchor.x * sx
                        val ay = anchor.top * sy
                        val h = (anchor.height * sy).coerceAtLeast(12f)
                        drawLine(
                            color = DocoraColors.Primary,
                            start = Offset(ax, ay),
                            end = Offset(ax, ay + h),
                            strokeWidth = caretStrokePx
                        )
                        drawCircle(
                            color = DocoraColors.Primary,
                            radius = handleRadiusPx,
                            center = Offset(ax, ay + h + handleRadiusPx)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun WordActiveTopBar(
    title: String = "Word Edit",
    styleLabel: String? = null,
    canUndo: Boolean,
    canRedo: Boolean,
    dirty: Boolean = false,
    onDone: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onDone,
            shape = RoundedCornerShape(24.dp),
            color = DocoraColors.Primary,
            border = if (LocalLiquidGlassEnabled.current) null else BorderStroke(1.dp, WordViewerBorder),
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
                    fallbackBackground = WordViewerSurface,
                    fallbackBorder = BorderStroke(1.dp, WordViewerBorder)
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (dirty) "$title *" else title,
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (!styleLabel.isNullOrBlank()) {
                    Spacer(Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = DocoraColors.Primary.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = styleLabel,
                            color = DocoraColors.PrimaryContainer,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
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
                fallbackBackground = WordViewerSurface,
                fallbackBorder = BorderStroke(1.dp, WordViewerBorder)
            )
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onUndo, enabled = canUndo, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) Color.White else WordViewerDisabled,
                        modifier = Modifier.size(20.dp)
                    )
                }
                IconButton(onClick = onRedo, enabled = canRedo, modifier = Modifier.size(44.dp)) {
                    Icon(
                        Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) Color.White else WordViewerDisabled,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun WordQuickFormatBar(
    formatState: WordFormatState,
    isSpeaking: Boolean = false,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrikethrough: () -> Unit,
    onOpenHighlight: () -> Unit,
    onOpenTextColor: () -> Unit,
    onToggleBullets: () -> Unit,
    onToggleNumbering: () -> Unit,
    onCycleAlign: () -> Unit,
    onIndent: () -> Unit,
    onOutdent: () -> Unit,
    onInsertTable: () -> Unit,
    onAddComment: () -> Unit,
    onOpenFind: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onOpenMoreTools: () -> Unit,
    onShowKeyboard: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(24.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = WordViewerSurface,
                fallbackBorder = BorderStroke(1.dp, WordViewerBorder)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onShowKeyboard != null) {
                QuickFormatButton(Icons.Rounded.Keyboard, "Keyboard", false, onShowKeyboard)
            }
            QuickFormatButton(Icons.Rounded.FormatBold, "Bold", formatState.bold, onToggleBold)
            QuickFormatButton(Icons.Rounded.FormatItalic, "Italic", formatState.italic, onToggleItalic)
            QuickFormatButton(Icons.Rounded.FormatUnderlined, "Underline", formatState.underline, onToggleUnderline)
            QuickFormatButton(Icons.Rounded.FormatStrikethrough, "Strikethrough", formatState.strikethrough, onToggleStrikethrough)
            QuickFormatButton(
                Icons.Rounded.FormatColorFill,
                "Highlight",
                !formatState.highlight.isNullOrBlank() && formatState.highlight != "none",
                onOpenHighlight,
                accentColor = parseWordHexColor(formatState.highlight)
            )
            QuickFormatButton(
                Icons.Rounded.FormatColorText,
                "Text color",
                !formatState.color.isNullOrBlank() && formatState.color != "auto",
                onOpenTextColor,
                accentColor = parseWordHexColor(formatState.color)
            )
            QuickFormatButton(Icons.AutoMirrored.Rounded.FormatListBulleted, "Bullets", formatState.bullets, onToggleBullets)
            QuickFormatButton(Icons.Rounded.FormatListNumbered, "Numbering", formatState.numbering, onToggleNumbering)
            val alignIcon = when (formatState.align.lowercase(Locale.ROOT)) {
                "center" -> Icons.Rounded.FormatAlignCenter
                "right" -> Icons.AutoMirrored.Rounded.FormatAlignRight
                "justify", "distribute" -> Icons.Rounded.FormatAlignJustify
                else -> Icons.AutoMirrored.Rounded.FormatAlignLeft
            }
            QuickFormatButton(alignIcon, "Alignment", false, onCycleAlign)
            QuickFormatButton(Icons.AutoMirrored.Rounded.FormatIndentIncrease, "Indent", false, onIndent)
            QuickFormatButton(Icons.AutoMirrored.Rounded.FormatIndentDecrease, "Outdent", false, onOutdent)
            QuickFormatButton(Icons.Rounded.TableChart, "Table", formatState.inTable, onInsertTable)
            QuickFormatButton(Icons.Rounded.AddComment, "Comment", false, onAddComment)
            QuickFormatButton(Icons.Rounded.Search, "Find", false, onOpenFind)
            QuickFormatButton(
                if (isSpeaking) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                "Read aloud",
                isSpeaking,
                onToggleReadAloud
            )
            QuickFormatButton(Icons.Rounded.MoreHoriz, "More tools", false, onOpenMoreTools)
        }
    }
}

@Composable
private fun QuickFormatButton(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onClick: () -> Unit,
    accentColor: Color? = null
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (active) DocoraColors.Primary else Color.Transparent
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = Color.White,
                modifier = Modifier.size(19.dp)
            )
            if (accentColor != null) {
                Spacer(Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .width(14.dp)
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(accentColor)
                )
            }
        }
    }
}

@Composable
fun WordBottomDock(
    busy: Boolean,
    editingActive: Boolean = false,
    onEdit: () -> Unit,
    onFormat: () -> Unit,
    onInsert: () -> Unit,
    onReview: () -> Unit,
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
                fallbackBackground = WordViewerSurface,
                fallbackBorder = BorderStroke(1.dp, WordViewerBorder)
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            WordDockToolButton(
                icon = Icons.Rounded.EditNote,
                label = "Edit",
                enabled = !busy,
                selected = editingActive,
                onClick = onEdit
            )
            WordDockToolButton(
                icon = Icons.Rounded.TextFormat,
                label = "Format",
                enabled = !busy,
                onClick = onFormat
            )
            WordDockToolButton(
                icon = Icons.Rounded.AddBox,
                label = "Insert",
                enabled = !busy,
                onClick = onInsert
            )
            WordDockToolButton(
                icon = Icons.Rounded.RateReview,
                label = "Review",
                enabled = !busy,
                onClick = onReview
            )
            WordDockToolButton(
                icon = Icons.Rounded.MoreHoriz,
                label = "More",
                enabled = !busy,
                onClick = onMore
            )
        }
    }
}

@Composable
private fun WordDockToolButton(
    icon: ImageVector,
    label: String,
    enabled: Boolean,
    selected: Boolean = false,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) DocoraColors.Primary.copy(alpha = 0.25f) else Color.Transparent)
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = when {
                !enabled -> WordViewerDisabled
                selected -> DocoraColors.PrimaryContainer
                else -> Color.White
            },
            modifier = Modifier.size(21.dp)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            text = label,
            color = when {
                !enabled -> WordViewerDisabled
                selected -> DocoraColors.PrimaryContainer
                else -> Color.White
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1
        )
    }
}

@Composable
fun WordFindReplaceBar(
    query: String,
    replaceText: String,
    findState: WordFindState,
    matchCase: Boolean,
    wholeWord: Boolean,
    showReplace: Boolean,
    onQueryChange: (String) -> Unit,
    onReplaceTextChange: (String) -> Unit,
    onToggleMatchCase: () -> Unit,
    onToggleWholeWord: () -> Unit,
    onToggleReplace: () -> Unit,
    onFindPrev: () -> Unit,
    onFindNext: () -> Unit,
    onReplace: () -> Unit,
    onReplaceAll: () -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    val counterText = if (findState.count == 0) {
        "0 of 0"
    } else {
        val currentOneBased = ((findState.current ?: 0) + 1).coerceIn(1, findState.count)
        "$currentOneBased of ${findState.count}"
    }
    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedBorderColor = DocoraColors.Primary,
        unfocusedBorderColor = WordViewerBorder,
        cursorColor = DocoraColors.PrimaryContainer,
        focusedPlaceholderColor = WordViewerMutedText,
        unfocusedPlaceholderColor = WordViewerMutedText
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .docoraGlassSurface(
                shape = RoundedCornerShape(22.dp),
                tint = DocoraViewerPillTint,
                clear = false,
                dimmed = 0f,
                forceDark = true,
                blurRadius = 12.dp,
                fallbackBackground = WordViewerSurface,
                fallbackBorder = BorderStroke(1.dp, WordViewerBorder)
            )
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                IconButton(onClick = onToggleReplace, modifier = Modifier.size(34.dp)) {
                    Icon(
                        imageVector = if (showReplace) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Toggle replace",
                        tint = WordViewerMutedText,
                        modifier = Modifier.size(20.dp)
                    )
                }
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = { Text("Find in document", fontSize = 13.sp, maxLines = 1) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose, modifier = Modifier.size(34.dp)) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close find", tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DarkFilterChip(label = "Match case", selected = matchCase, onClick = onToggleMatchCase)
                    DarkFilterChip(label = "Whole word", selected = wholeWord, onClick = onToggleWholeWord)
                }
                Text(
                    text = counterText,
                    color = WordViewerMutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    softWrap = false,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
                IconButton(
                    onClick = onFindPrev,
                    enabled = findState.count > 0,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowUp,
                        contentDescription = "Previous match",
                        tint = if (findState.count > 0) Color.White else WordViewerDisabled
                    )
                }
                IconButton(
                    onClick = onFindNext,
                    enabled = findState.count > 0,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        Icons.Rounded.KeyboardArrowDown,
                        contentDescription = "Next match",
                        tint = if (findState.count > 0) Color.White else WordViewerDisabled
                    )
                }
            }

            AnimatedVisibility(visible = showReplace) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = replaceText,
                        onValueChange = onReplaceTextChange,
                        placeholder = { Text("Replace with", fontSize = 13.sp) },
                        singleLine = true,
                        colors = fieldColors,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        onClick = onReplace,
                        enabled = query.isNotEmpty() && findState.count > 0,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = DocoraColors.PrimaryContainer)
                    ) {
                        Text("Replace", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                    TextButton(
                        onClick = onReplaceAll,
                        enabled = query.isNotEmpty() && findState.count > 0,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                        colors = ButtonDefaults.textButtonColors(contentColor = DocoraColors.PrimaryContainer)
                    ) {
                        Text("All", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun DarkFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) DocoraColors.Primary else Color(0xFF262B34),
        border = BorderStroke(1.dp, if (selected) DocoraColors.Primary else WordViewerBorder)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else WordViewerMutedText,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordToolsBottomSheet(
    formatState: WordFormatState,
    pageSetup: WordPageSetup,
    colorChoices: WordColorChoices,
    reviewState: WordReviewState = WordReviewState(),
    isMobileView: Boolean,
    isDarkPage: Boolean,
    isSpeaking: Boolean,
    initialSection: WordToolsSection = WordToolsSection.ALL,
    onDismiss: () -> Unit,
    onSelectStyle: (String) -> Unit,
    onClearFormatting: () -> Unit,
    onSelectFont: (String) -> Unit,
    onFontSizeChange: (Float) -> Unit,
    onGrowFont: () -> Unit,
    onShrinkFont: () -> Unit,
    onToggleBold: () -> Unit,
    onToggleItalic: () -> Unit,
    onToggleUnderline: () -> Unit,
    onToggleStrikethrough: () -> Unit,
    onToggleSubscript: () -> Unit,
    onToggleSuperscript: () -> Unit,
    onSelectTextColor: (String) -> Unit,
    onSelectHighlightColor: (String) -> Unit,
    onAlign: (String) -> Unit,
    onToggleBullets: () -> Unit,
    onToggleNumbering: () -> Unit,
    onIndent: () -> Unit,
    onOutdent: () -> Unit,
    onToggleRtl: (Boolean) -> Unit,
    onLineSpacing: (Float) -> Unit,
    onToggleSpaceAfter: () -> Unit,
    onInsertTable: (rows: Int, cols: Int) -> Unit,
    onTableCommand: (String, String) -> Unit,
    onInsertLink: (url: String, text: String) -> Unit,
    onInsertPageBreak: () -> Unit,
    onInsertFootnote: () -> Unit,
    onInsertEndnote: () -> Unit,
    onEditHeader: () -> Unit,
    onEditFooter: () -> Unit,
    onSetMobileView: (Boolean) -> Unit,
    onSetDarkPage: (Boolean) -> Unit,
    onSetMargins: (String) -> Unit,
    onSetOrientation: (String) -> Unit,
    onToggleTrackChanges: (Boolean) -> Unit,
    onSetMarkupMode: (String) -> Unit,
    onAcceptChange: () -> Unit,
    onRejectChange: () -> Unit,
    onAcceptAllChanges: () -> Unit,
    onRejectAllChanges: () -> Unit,
    onOpenComments: () -> Unit,
    onOpenWordCount: () -> Unit,
    onToggleReadAloud: () -> Unit,
    onSaveCopy: () -> Unit,
    onSaveAsFormat: (String) -> Unit,
    onNewTemplate: (String) -> Unit,
    onShare: () -> Unit,
    onRefresh: () -> Unit
) {
    var activeSection by remember(initialSection) { mutableStateOf(initialSection) }
    var showLinkEditor by remember { mutableStateOf(false) }
    var linkUrl by remember { mutableStateOf("") }
    var linkText by remember { mutableStateOf("") }
    var showTablePicker by remember { mutableStateOf(false) }
    var pickedRows by remember { mutableIntStateOf(3) }
    var pickedCols by remember { mutableIntStateOf(3) }

    val showFormat = activeSection == WordToolsSection.ALL || activeSection == WordToolsSection.FORMAT
    val showInsert = activeSection == WordToolsSection.ALL || activeSection == WordToolsSection.INSERT
    val showLayout = activeSection == WordToolsSection.ALL || activeSection == WordToolsSection.LAYOUT
    val showReview = activeSection == WordToolsSection.ALL || activeSection == WordToolsSection.REVIEW
    val showFile = activeSection == WordToolsSection.ALL || activeSection == WordToolsSection.FILE

    val glassOn = LocalLiquidGlassEnabled.current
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
                    text = "Word Tools",
                    style = MaterialTheme.typography.titleLarge,
                    color = if (glassOn) Color.White else DocoraColors.TextPrimary
                )
            }
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WordToolsSection.entries.forEach { section ->
                        val isSelected = activeSection == section
                        FilterChip(
                            selected = isSelected,
                            onClick = { activeSection = section },
                            label = { Text(section.label) },
                            border = if (glassOn) {
                                BorderStroke(
                                    0.85.dp,
                                    if (isSelected) Color.Transparent else Color.White.copy(alpha = 0.22f)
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

            if (showFormat) {
                item { WordToolSectionHeader("Styles & Headings") }
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf(
                            "Normal",
                            "Heading 1",
                            "Heading 2",
                            "Heading 3",
                            "Title",
                            "Subtitle",
                            "Quote"
                        ).forEach { style ->
                            val selected = formatState.styleName.equals(style, ignoreCase = true)
                            WordSheetPill(
                                label = style,
                                selected = selected,
                                onClick = { onSelectStyle(style) }
                            )
                        }
                        WordSheetPill(
                            label = "Clear formatting",
                            selected = false,
                            icon = Icons.Rounded.FormatClear,
                            onClick = onClearFormatting
                        )
                    }
                }

                item { WordToolSectionHeader("Font & Colors") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Aptos", "Calibri", "Times New Roman", "Arial", "Georgia", "Consolas").forEach { font ->
                                WordSheetPill(
                                    label = font,
                                    selected = formatState.font.equals(font, ignoreCase = true),
                                    onClick = { onSelectFont(font) }
                                )
                            }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WordSheetPill(label = "A-", selected = false, onClick = onShrinkFont)
                            WordSheetPill(
                                label = formatState.size?.let { "${it.toInt()} pt" } ?: "Size",
                                selected = formatState.size != null,
                                onClick = {}
                            )
                            WordSheetPill(label = "A+", selected = false, onClick = onGrowFont)
                            listOf(10f, 11f, 12f, 14f, 16f, 18f, 24f).forEach { pt ->
                                WordSheetPill(
                                    label = "${pt.toInt()}",
                                    selected = formatState.size == pt,
                                    onClick = { onFontSizeChange(pt) }
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WordSheetPill("Bold", formatState.bold, Icons.Rounded.FormatBold, onToggleBold)
                            WordSheetPill("Italic", formatState.italic, Icons.Rounded.FormatItalic, onToggleItalic)
                            WordSheetPill("Underline", formatState.underline, Icons.Rounded.FormatUnderlined, onToggleUnderline)
                            WordSheetPill("Strike", formatState.strikethrough, Icons.Rounded.FormatStrikethrough, onToggleStrikethrough)
                            WordSheetPill("Sub", formatState.subscript, Icons.Rounded.Subscript, onToggleSubscript)
                            WordSheetPill("Super", formatState.superscript, Icons.Rounded.Superscript, onToggleSuperscript)
                        }
                        Text(
                            text = "Text color",
                            style = MaterialTheme.typography.labelMedium,
                            color = DocoraColors.TextSecondary
                        )
                        val textSwatches = remember(colorChoices) {
                            val fromEngine = colorChoices.standard.ifEmpty {
                                colorChoices.theme.firstOrNull().orEmpty()
                            }
                            fromEngine.ifEmpty { defaultTextSwatches() }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WordSheetPill(
                                label = "Auto",
                                selected = formatState.color == null || formatState.color == "auto",
                                onClick = { onSelectTextColor("auto") }
                            )
                            textSwatches.forEach { swatch ->
                                val c = parseWordHexColor(swatch.hex) ?: DocoraColors.TextPrimary
                                val isSel = wordHexMatches(formatState.color, swatch.hex)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) DocoraColors.Primary else DocoraColors.Outline,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectTextColor(swatch.name) }
                                )
                            }
                        }
                        Text(
                            text = "Highlight",
                            style = MaterialTheme.typography.labelMedium,
                            color = DocoraColors.TextSecondary
                        )
                        val hlSwatches = remember(colorChoices) {
                            colorChoices.highlights.ifEmpty { defaultHighlightSwatches() }
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WordSheetPill(
                                label = "None",
                                selected = formatState.highlight == null || formatState.highlight == "none",
                                onClick = { onSelectHighlightColor("none") }
                            )
                            hlSwatches.forEach { swatch ->
                                val c = parseWordHexColor(swatch.hex) ?: Color.Yellow
                                val isSel = wordHexMatches(formatState.highlight, swatch.hex) ||
                                    formatState.highlight.equals(swatch.name, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(c)
                                        .border(
                                            width = if (isSel) 2.5.dp else 1.dp,
                                            color = if (isSel) DocoraColors.Primary else DocoraColors.Outline,
                                            shape = CircleShape
                                        )
                                        .clickable { onSelectHighlightColor(swatch.name) }
                                )
                            }
                        }
                    }
                }

                item { WordToolSectionHeader("Paragraph & Spacing") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WordSheetPill("Left", formatState.align == "left", Icons.AutoMirrored.Rounded.FormatAlignLeft) { onAlign("left") }
                            WordSheetPill("Center", formatState.align == "center", Icons.Rounded.FormatAlignCenter) { onAlign("center") }
                            WordSheetPill("Right", formatState.align == "right", Icons.AutoMirrored.Rounded.FormatAlignRight) { onAlign("right") }
                            WordSheetPill("Justify", formatState.align == "justify", Icons.Rounded.FormatAlignJustify) { onAlign("justify") }
                            WordSheetPill("Bullets", formatState.bullets, Icons.AutoMirrored.Rounded.FormatListBulleted, onToggleBullets)
                            WordSheetPill("Numbering", formatState.numbering, Icons.Rounded.FormatListNumbered, onToggleNumbering)
                            WordSheetPill("Indent", false, Icons.AutoMirrored.Rounded.FormatIndentIncrease, onIndent)
                            WordSheetPill("Outdent", false, Icons.AutoMirrored.Rounded.FormatIndentDecrease, onOutdent)
                            WordSheetPill("RTL", formatState.rtl, onClick = { onToggleRtl(!formatState.rtl) })
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Rounded.FormatLineSpacing,
                                contentDescription = null,
                                tint = DocoraColors.Primary,
                                modifier = Modifier.size(18.dp)
                            )
                            listOf(1.0f, 1.15f, 1.5f, 2.0f).forEach { spacing ->
                                val label = if (spacing == 1.0f) "1.0" else spacing.toString()
                                WordSheetPill(
                                    label = label,
                                    selected = formatState.lineSpacing == label,
                                    onClick = { onLineSpacing(spacing) }
                                )
                            }
                            WordSheetPill(
                                label = if (formatState.spaceAfter > 0f) "Remove space after" else "Add space after",
                                selected = formatState.spaceAfter > 0f,
                                onClick = onToggleSpaceAfter
                            )
                        }
                    }
                }
            }

            if (showInsert) {
                item { WordToolSectionHeader("Insert") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        WordToolSheetRow(
                            icon = Icons.Rounded.TableChart,
                            label = if (showTablePicker) "Hide table size picker" else "Insert table ($pickedRows x $pickedCols)"
                        ) {
                            showTablePicker = !showTablePicker
                        }
                        AnimatedVisibility(visible = showTablePicker) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = docoraSheetRowColor(),
                                border = docoraSheetRowBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Tap grid cell to insert $pickedRows x $pickedCols table",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DocoraColors.Primary
                                    )
                                    for (r in 1..6) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            for (c in 1..6) {
                                                val highlighted = r <= pickedRows && c <= pickedCols
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            if (highlighted) DocoraColors.PrimaryContainer else DocoraColors.Surface
                                                        )
                                                        .border(
                                                            1.dp,
                                                            if (highlighted) DocoraColors.Primary else DocoraColors.Outline,
                                                            RoundedCornerShape(6.dp)
                                                        )
                                                        .clickable {
                                                            pickedRows = r
                                                            pickedCols = c
                                                            onInsertTable(r, c)
                                                            showTablePicker = false
                                                            onDismiss()
                                                        }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (formatState.inTable) {
                            Text(
                                text = "Table actions",
                                style = MaterialTheme.typography.labelMedium,
                                color = DocoraColors.Primary
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                WordSheetPill("Row above", false) { onTableCommand("table.insertRowAbove", "{}") }
                                WordSheetPill("Row below", false) { onTableCommand("table.insertRowBelow", "{}") }
                                WordSheetPill("Col left", false) { onTableCommand("table.insertColumnLeft", "{}") }
                                WordSheetPill("Col right", false) { onTableCommand("table.insertColumnRight", "{}") }
                                WordSheetPill("Delete row", false) { onTableCommand("table.deleteRow", "{}") }
                                WordSheetPill("Delete col", false) { onTableCommand("table.deleteColumn", "{}") }
                                WordSheetPill("Delete table", false) { onTableCommand("table.deleteTable", "{}") }
                                WordSheetPill("Merge cells", false, Icons.AutoMirrored.Rounded.MergeType) { onTableCommand("table.merge", "{}") }
                                WordSheetPill("All borders", false, Icons.Rounded.BorderAll) { onTableCommand("table.borders", """{"kind":"all"}""") }
                                WordSheetPill("Outside", false, Icons.Rounded.BorderOuter) { onTableCommand("table.borders", """{"kind":"outside"}""") }
                                WordSheetPill("No borders", false, Icons.Rounded.BorderClear) { onTableCommand("table.borders", """{"kind":"none"}""") }
                                WordSheetPill("Shade soft", false) { onTableCommand("table.shading", """{"color":"EDE6FA"}""") }
                                WordSheetPill("Clear shade", false) { onTableCommand("table.shading", """{"color":null}""") }
                            }
                        }

                        WordToolSheetRow(Icons.Rounded.Link, "Insert hyperlink") {
                            showLinkEditor = !showLinkEditor
                        }
                        AnimatedVisibility(visible = showLinkEditor) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = docoraSheetRowColor(),
                                border = docoraSheetRowBorder(),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = linkUrl,
                                        onValueChange = { linkUrl = it },
                                        label = { Text("URL (https://...)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    OutlinedTextField(
                                        value = linkText,
                                        onValueChange = { linkText = it },
                                        label = { Text("Display text (optional)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                                        TextButton(onClick = { showLinkEditor = false }) { Text("Cancel") }
                                        TextButton(
                                            enabled = linkUrl.isNotBlank(),
                                            onClick = {
                                                onInsertLink(linkUrl.trim(), linkText.trim())
                                                linkUrl = ""
                                                linkText = ""
                                                showLinkEditor = false
                                                onDismiss()
                                            }
                                        ) { Text("Insert") }
                                    }
                                }
                            }
                        }
                        WordToolSheetRow(Icons.AutoMirrored.Rounded.NoteAdd, "Insert page break") {
                            onDismiss(); onInsertPageBreak()
                        }
                        WordToolSheetRow(Icons.Rounded.HistoryEdu, "Insert footnote") {
                            onDismiss(); onInsertFootnote()
                        }
                        WordToolSheetRow(Icons.Rounded.HistoryEdu, "Insert endnote") {
                            onDismiss(); onInsertEndnote()
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                WordToolSheetRow(Icons.AutoMirrored.Rounded.Article, "Edit header") {
                                    onDismiss(); onEditHeader()
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                WordToolSheetRow(Icons.AutoMirrored.Rounded.Article, "Edit footer") {
                                    onDismiss(); onEditFooter()
                                }
                            }
                        }
                    }
                }
            }

            if (showLayout) {
                item { WordToolSectionHeader("Layout & View") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = docoraSheetRowColor(),
                            border = docoraSheetRowBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.Smartphone, contentDescription = null, tint = docoraSheetHeaderColor(), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Mobile reflow view", style = MaterialTheme.typography.bodyLarge, color = docoraSheetTextColor())
                                    Text(
                                        if (isMobileView) "Reflowing text to screen width" else "Print page layout",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = docoraSheetSecondaryTextColor()
                                    )
                                }
                                Switch(
                                    checked = isMobileView,
                                    onCheckedChange = onSetMobileView,
                                    colors = docoraGlassSwitchColors()
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = docoraSheetRowColor(),
                            border = docoraSheetRowBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.DarkMode, contentDescription = null, tint = docoraSheetHeaderColor(), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text("Dark pages", style = MaterialTheme.typography.bodyLarge, color = docoraSheetTextColor(), modifier = Modifier.weight(1f))
                                Switch(
                                    checked = isDarkPage,
                                    onCheckedChange = onSetDarkPage,
                                    colors = docoraGlassSwitchColors()
                                )
                            }
                        }
                        Text(
                            text = "Margins (${pageSetup.width.toInt()} x ${pageSetup.height.toInt()} pt)",
                            style = MaterialTheme.typography.labelMedium,
                            color = docoraSheetSecondaryTextColor()
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("normal" to "Normal", "narrow" to "Narrow", "moderate" to "Moderate", "wide" to "Wide").forEach { (preset, label) ->
                                WordSheetPill(label = label, selected = false) { onSetMargins(preset) }
                            }
                            WordSheetPill(
                                label = if (pageSetup.landscape) "Portrait" else "Landscape",
                                selected = pageSetup.landscape,
                                icon = Icons.Rounded.ScreenRotation,
                                onClick = { onSetOrientation(if (pageSetup.landscape) "portrait" else "landscape") }
                            )
                        }
                    }
                }
            }

            if (showReview) {
                item { WordToolSectionHeader("Review") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = docoraSheetRowColor(),
                            border = docoraSheetRowBorder(),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Rounded.RateReview, contentDescription = null, tint = docoraSheetHeaderColor(), modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Track changes", style = MaterialTheme.typography.bodyLarge, color = docoraSheetTextColor())
                                    Text(
                                        "${reviewState.revisions} revisions · ${reviewState.comments} comments",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = DocoraColors.TextSecondary
                                    )
                                }
                                Switch(
                                    checked = reviewState.trackChanges,
                                    onCheckedChange = onToggleTrackChanges,
                                    colors = docoraGlassSwitchColors()
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "simpleMarkup" to "Simple Markup",
                                "allMarkup" to "All Markup",
                                "noMarkup" to "No Markup",
                                "original" to "Original"
                            ).forEach { (mode, label) ->
                                WordSheetPill(
                                    label = label,
                                    selected = reviewState.markup == mode,
                                    onClick = { onSetMarkupMode(mode) }
                                )
                            }
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            WordSheetPill("Accept", false, Icons.Rounded.Check, onAcceptChange)
                            WordSheetPill("Reject", false, Icons.Rounded.Close, onRejectChange)
                            WordSheetPill("Accept all", false, Icons.Rounded.DoneAll, onAcceptAllChanges)
                            WordSheetPill("Reject all", false, Icons.Rounded.DeleteOutline, onRejectAllChanges)
                        }
                        WordToolSheetRow(Icons.Rounded.AddComment, "Comments (${reviewState.comments})") {
                            onDismiss(); onOpenComments()
                        }
                        WordToolSheetRow(Icons.Rounded.FormatListNumbered, "Word count") {
                            onDismiss(); onOpenWordCount()
                        }
                    }
                }
            }

            if (showFile) {
                item { WordToolSectionHeader("Read Aloud & Export") }
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        WordToolSheetRow(
                            icon = if (isSpeaking) Icons.AutoMirrored.Rounded.VolumeOff else Icons.AutoMirrored.Rounded.VolumeUp,
                            label = if (isSpeaking) "Stop read aloud" else "Read document aloud"
                        ) {
                            onDismiss(); onToggleReadAloud()
                        }
                        WordToolSheetRow(Icons.Rounded.SaveAs, "Save copy") {
                            onDismiss(); onSaveCopy()
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("docx", "odt", "rtf", "html", "md", "txt", "pdf").forEach { ext ->
                                WordSheetPill("Save ${ext.uppercase(Locale.ROOT)}", false) {
                                    onDismiss(); onSaveAsFormat(ext)
                                }
                            }
                        }
                        Text(
                            text = "New from template",
                            style = MaterialTheme.typography.labelMedium,
                            color = DocoraColors.TextSecondary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("blank" to "Blank", "letter" to "Letter", "resume" to "Resume", "report" to "Report").forEach { (id, label) ->
                                WordSheetPill(label = label, selected = false, icon = Icons.Rounded.Description) {
                                    onDismiss(); onNewTemplate(id)
                                }
                            }
                        }
                        WordToolSheetRow(Icons.Rounded.Share, "Share document") {
                            onDismiss(); onShare()
                        }
                        WordToolSheetRow(Icons.Rounded.Refresh, "Refresh view") {
                            onDismiss(); onRefresh()
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun WordToolSectionHeader(title: String) {
    val glassOn = LocalLiquidGlassEnabled.current
    Text(
        text = title,
        style = MaterialTheme.typography.labelMedium,
        color = if (glassOn) Color.White else DocoraColors.Primary,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(top = 8.dp, bottom = 2.dp)
    )
}

@Composable
private fun WordToolSheetRow(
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
                tint = if (LocalLiquidGlassEnabled.current) Color.White else DocoraColors.Primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = if (LocalLiquidGlassEnabled.current) Color.White else DocoraColors.TextPrimary
            )
        }
    }
}

@Composable
private fun WordSheetPill(
    label: String,
    selected: Boolean,
    icon: ImageVector? = null,
    onClick: () -> Unit
) {
    val glassOn = LocalLiquidGlassEnabled.current
    val bgColor = when {
        glassOn && selected -> DocoraColors.Primary
        glassOn -> Color.White.copy(alpha = 0.11f)
        selected -> DocoraColors.PrimaryContainer
        else -> DocoraColors.SurfaceTinted
    }
    val border = when {
        glassOn && selected -> null
        glassOn -> BorderStroke(0.85.dp, Color.White.copy(alpha = 0.20f))
        else -> BorderStroke(1.dp, if (selected) DocoraColors.Primary else DocoraColors.Outline)
    }
    val contentColor = when {
        glassOn -> Color.White
        selected -> DocoraColors.PrimaryPressed
        else -> DocoraColors.TextPrimary
    }
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = border
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (glassOn) Color.White else if (selected) DocoraColors.PrimaryPressed else DocoraColors.Primary,
                    modifier = Modifier.size(16.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = contentColor,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
            )
        }
    }
}

private fun defaultTextSwatches(): List<WordColorSwatch> = listOf(
    WordColorSwatch("211D29", "211D29", "Charcoal"),
    WordColorSwatch("7050B8", "7050B8", "Purple"),
    WordColorSwatch("2E7CF6", "2E7CF6", "Blue"),
    WordColorSwatch("2E9E5B", "2E9E5B", "Green"),
    WordColorSwatch("E67E22", "E67E22", "Orange"),
    WordColorSwatch("C62828", "C62828", "Red")
)

private fun defaultHighlightSwatches(): List<WordColorSwatch> = listOf(
    WordColorSwatch("yellow", "FFFF00", "Yellow"),
    WordColorSwatch("brightGreen", "00FF00", "Bright Green"),
    WordColorSwatch("turquoise", "00FFFF", "Turquoise"),
    WordColorSwatch("pink", "FF00FF", "Pink"),
    WordColorSwatch("darkYellow", "808000", "Dark Yellow"),
    WordColorSwatch("gray25", "C0C0C0", "Light Gray")
)

@Composable
fun WordCommentsDialog(
    comments: List<WordCommentItem>,
    onAddComment: (String) -> Unit,
    onReplyComment: (id: Int, text: String) -> Unit,
    onResolveComment: (id: Int, resolved: Boolean) -> Unit,
    onDeleteComment: (id: Int) -> Unit,
    onSelectComment: (WordCommentItem) -> Unit = {},
    onDismiss: () -> Unit
) {
    var newCommentText by remember { mutableStateOf("") }
    var replyingToId by remember { mutableStateOf<Int?>(null) }
    var replyText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
        shape = RoundedCornerShape(22.dp),
        title = {
            Text("Comments (${comments.size})", style = MaterialTheme.typography.titleLarge)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = newCommentText,
                        onValueChange = { newCommentText = it },
                        label = { Text("Add comment at caret") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(
                        enabled = newCommentText.isNotBlank(),
                        onClick = {
                            onAddComment(newCommentText.trim())
                            newCommentText = ""
                        }
                    ) { Text("Post") }
                }

                if (comments.isEmpty()) {
                    Text(
                        text = "No comments in this document yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DocoraColors.TextSecondary
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.heightIn(max = 320.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(comments, key = { it.id }) { item ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = DocoraColors.SurfaceTinted,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectComment(item) }
                            ) {
                                Column(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Surface(
                                            shape = CircleShape,
                                            color = DocoraColors.PrimaryContainer,
                                            modifier = Modifier.size(24.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = item.initials.ifBlank { item.author.take(2).uppercase(Locale.ROOT) }.ifBlank { "?" },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DocoraColors.PrimaryPressed
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(8.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.author.ifBlank { "Reviewer" },
                                                style = MaterialTheme.typography.labelMedium,
                                                color = DocoraColors.TextPrimary
                                            )
                                            if (item.date.isNotBlank()) {
                                                Text(
                                                    text = item.date,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = DocoraColors.TextSecondary
                                                )
                                            }
                                        }
                                        if (item.resolved) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = DocoraColors.SheetGreenBg
                                            ) {
                                                Text(
                                                    text = "Resolved",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DocoraColors.SheetGreen,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = item.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DocoraColors.TextPrimary
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        IconButton(
                                            onClick = {
                                                replyingToId = if (replyingToId == item.id) null else item.id
                                                replyText = ""
                                            },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.AutoMirrored.Rounded.Reply,
                                                contentDescription = "Reply",
                                                tint = DocoraColors.Primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onResolveComment(item.id, !item.resolved) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.CheckCircleOutline,
                                                contentDescription = if (item.resolved) "Reopen" else "Resolve",
                                                tint = if (item.resolved) DocoraColors.SheetGreen else DocoraColors.Primary,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteComment(item.id) },
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Icon(
                                                Icons.Rounded.DeleteOutline,
                                                contentDescription = "Delete",
                                                tint = DocoraColors.Error,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    if (replyingToId == item.id) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            OutlinedTextField(
                                                value = replyText,
                                                onValueChange = { replyText = it },
                                                label = { Text("Reply") },
                                                singleLine = true,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(
                                                enabled = replyText.isNotBlank(),
                                                onClick = {
                                                    onReplyComment(item.id, replyText.trim())
                                                    replyingToId = null
                                                    replyText = ""
                                                }
                                            ) { Text("Send") }
                                        }
                                    }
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

@Composable
fun WordCountDialog(
    wordCount: WordWordCount,
    onToggleIncludeTextBoxes: (Boolean) -> Unit = {},
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = docoraOverlayGlassColor(DocoraColors.Surface),
        shape = RoundedCornerShape(22.dp),
        title = { Text("Word count", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 360.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                WordStatRow("Pages", wordCount.pages)
                WordStatRow("Words", wordCount.words)
                WordStatRow("Characters (no spaces)", wordCount.characters)
                WordStatRow("Characters (with spaces)", wordCount.charactersWithSpaces)
                WordStatRow("Paragraphs", wordCount.paragraphs)
                WordStatRow("Lines", wordCount.lines)
                Spacer(Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DocoraColors.SurfaceTinted,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Include text boxes & notes",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DocoraColors.TextPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = wordCount.includeTextBoxes,
                            onCheckedChange = onToggleIncludeTextBoxes,
                            colors = docoraGlassSwitchColors()
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

@Composable
private fun WordStatRow(label: String, value: Int) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = DocoraColors.SurfaceTinted,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = DocoraColors.TextSecondary,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = DocoraColors.Primary
            )
        }
    }
}
