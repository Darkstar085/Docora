package com.sipun.docora

import androidx.compose.ui.graphics.Color
import com.sipun.docora.ui.screens.WordFormatState
import com.sipun.docora.ui.screens.WordPageSetup
import com.sipun.docora.ui.screens.WordSelectionState
import com.sipun.docora.ui.screens.parseWordColorChoices
import com.sipun.docora.ui.screens.parseWordComments
import com.sipun.docora.ui.screens.parseWordFindState
import com.sipun.docora.ui.screens.parseWordFormatState
import com.sipun.docora.ui.screens.parseWordHexColor
import com.sipun.docora.ui.screens.parseWordPageSetup
import com.sipun.docora.ui.screens.parseWordReviewState
import com.sipun.docora.ui.screens.parseWordSelectionState
import com.sipun.docora.ui.screens.parseWordWordCount
import com.sipun.docora.ui.screens.pxToWordPagePoint
import com.sipun.docora.ui.screens.wordHexMatches
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WordModelsTest {

    @Test
    fun parsesFormatStateSnakeCaseAndFlags() {
        val json = """
            {
              "font": "Calibri",
              "size": 12.5,
              "bold": true,
              "italic": false,
              "underline": true,
              "strikethrough": true,
              "subscript": false,
              "superscript": true,
              "color": "2E7CF6",
              "highlight": "yellow",
              "style_name": "Heading 1",
              "align": "center",
              "rtl": true,
              "bullets": false,
              "numbering": true,
              "multilevel": true,
              "line_spacing": "1.15",
              "space_before": 6.0,
              "space_after": 8.0,
              "first_line": -18.0,
              "in_table": true,
              "object": "picture",
              "object_inline": true,
              "object_icon": false,
              "story": "header",
              "cell_valign": "middle",
              "note_here": "footnote"
            }
        """.trimIndent()

        val state = parseWordFormatState(json)
        assertEquals("Calibri", state.font)
        assertEquals(12.5f, state.size ?: 0f, 0.001f)
        assertTrue(state.bold)
        assertFalse(state.italic)
        assertTrue(state.underline)
        assertTrue(state.strikethrough)
        assertFalse(state.subscript)
        assertTrue(state.superscript)
        assertEquals("2E7CF6", state.color)
        assertEquals("yellow", state.highlight)
        assertEquals("Heading 1", state.styleName)
        assertEquals("center", state.align)
        assertTrue(state.rtl)
        assertFalse(state.bullets)
        assertTrue(state.numbering)
        assertTrue(state.multilevel)
        assertEquals("1.15", state.lineSpacing)
        assertEquals(6.0f, state.spaceBefore, 0.001f)
        assertEquals(8.0f, state.spaceAfter, 0.001f)
        assertEquals(-18.0f, state.firstLine, 0.001f)
        assertTrue(state.inTable)
        assertEquals("picture", state.objectKind)
        assertTrue(state.objectInline)
        assertFalse(state.objectIcon)
        assertEquals("header", state.story)
        assertEquals("middle", state.cellValign)
        assertEquals("footnote", state.noteHere)
    }

    @Test
    fun parsesFormatStateCamelCaseAndMixedNulls() {
        val json = """
            {
              "font": null,
              "size": null,
              "strike": true,
              "color": null,
              "highlight": null,
              "styleName": "Quote",
              "lineSpacing": "1.5",
              "spaceBefore": 4,
              "spaceAfter": 10,
              "firstLine": 12,
              "inTable": false,
              "objectKind": null,
              "cellValign": null
            }
        """.trimIndent()

        val state = parseWordFormatState(json)
        assertNull(state.font)
        assertNull(state.size)
        assertTrue(state.strikethrough)
        assertNull(state.color)
        assertNull(state.highlight)
        assertEquals("Quote", state.styleName)
        assertEquals("1.5", state.lineSpacing)
        assertEquals(4f, state.spaceBefore, 0.001f)
        assertEquals(10f, state.spaceAfter, 0.001f)
        assertEquals(12f, state.firstLine, 0.001f)
        assertEquals(WordFormatState().align, state.align)
    }

    @Test
    fun parsesSelectionViewCollapsedAndRange() {
        val collapsedJson = """
            {
              "collapsed": true,
              "focus": {"page": 1, "x": 108.5, "top": 240.0, "height": 14.0, "width": 0.0},
              "anchor": null,
              "rects": []
            }
        """.trimIndent()
        val collapsed = parseWordSelectionState(collapsedJson)
        assertTrue(collapsed.collapsed)
        assertNotNull(collapsed.focusRect)
        assertEquals(1, collapsed.focusRect?.page)
        assertEquals(108.5f, collapsed.focusRect?.x ?: 0f, 0.001f)
        assertEquals(240.0f, collapsed.focusRect?.top ?: 0f, 0.001f)
        assertNull(collapsed.anchorRect)
        assertTrue(collapsed.selectionRects.isEmpty())

        val rangeJson = """
            {
              "collapsed": false,
              "focusRect": {"page": 0, "x": 320.0, "top": 140.0, "height": 13.5, "width": 0.0},
              "anchorRect": {"page": 0, "x": 72.0, "top": 120.0, "height": 13.5, "width": 0.0},
              "selectionRects": [
                {"page": 0, "x": 72.0, "y": 120.0, "width": 468.0, "height": 13.5},
                {"page": 0, "x": 72.0, "y": 140.0, "width": 248.0, "height": 13.5}
              ],
              "object_frame": {"page": 0, "x": 100.0, "y": 200.0, "width": 150.0, "height": 80.0},
              "equation": {"page": 0, "x": 90.0, "y": 300.0, "width": 60.0, "height": 20.0}
            }
        """.trimIndent()
        val range = parseWordSelectionState(rangeJson)
        assertFalse(range.collapsed)
        assertEquals(320.0f, range.focusRect?.x ?: 0f, 0.001f)
        assertEquals(72.0f, range.anchorRect?.x ?: 0f, 0.001f)
        assertEquals(2, range.selectionRects.size)
        assertEquals(468.0f, range.selectionRects[0].width, 0.001f)
        assertEquals(150.0f, range.objectFrame?.width ?: 0f, 0.001f)
        assertEquals(60.0f, range.equationRect?.width ?: 0f, 0.001f)
    }

    @Test
    fun parsesFindViewMatchesAndEmptyState() {
        val json = """
            {
              "count": 3,
              "current": 1,
              "matches": [
                {"page": 0, "x": 72.0, "y": 100.0, "width": 44.0, "height": 12.0},
                {"page": 1, "x": 110.0, "y": 220.0, "width": 44.0, "height": 12.0}
              ],
              "current_rects": [
                {"page": 1, "x": 110.0, "y": 220.0, "width": 44.0, "height": 12.0}
              ],
              "current_lines": [
                {"page": 1, "x": 72.0, "y": 218.0, "width": 468.0, "height": 16.0}
              ]
            }
        """.trimIndent()
        val find = parseWordFindState(json)
        assertEquals(3, find.count)
        assertEquals(1, find.current)
        assertEquals(2, find.matches.size)
        assertEquals(1, find.currentRects.size)
        assertEquals(1, find.currentLines.size)
        assertEquals(468.0f, find.currentLines[0].width, 0.001f)

        val emptyFind = parseWordFindState("""{"count": -2, "current": null}""")
        assertEquals(0, emptyFind.count)
        assertNull(emptyFind.current)
    }

    @Test
    fun parsesCommentsArrayAndEscapedStrings() {
        val json = """
            [
              {
                "id": 4,
                "author": "Alice Rivera",
                "initials": "AR",
                "date": "2026-12-14",
                "dateUtc": "2026-12-14T10:15:00Z",
                "resolved": false,
                "parent": null,
                "text": "Check \"Q4\" totals\nLine 2 \u2014 urgent",
                "anchor": {"story": "body", "path": [2], "off": 5, "page": 2}
              },
              {
                "id": 5,
                "author": "Bob",
                "initials": "B",
                "date": "2026-12-14",
                "resolved": true,
                "parent": 4,
                "text": "Updated",
                "anchor": null
              },
              {
                "author": "MissingIdShouldSkip"
              }
            ]
        """.trimIndent()

        val comments = parseWordComments(json)
        assertEquals(2, comments.size)
        assertEquals(4, comments[0].id)
        assertEquals("Alice Rivera", comments[0].author)
        assertEquals("AR", comments[0].initials)
        assertFalse(comments[0].resolved)
        assertNull(comments[0].parent)
        assertEquals("Check \"Q4\" totals\nLine 2 \u2014 urgent", comments[0].text)
        assertEquals(2, comments[0].anchorPage)

        assertEquals(5, comments[1].id)
        assertTrue(comments[1].resolved)
        assertEquals(4, comments[1].parent)
        assertNull(comments[1].anchorPage)

        val wrapped = parseWordComments("""{"comments":[{"id":9,"author":"C","text":"Note"}]}""")
        assertEquals(1, wrapped.size)
        assertEquals(9, wrapped[0].id)
    }

    @Test
    fun parsesWordCountAndClampsNegativeValues() {
        val json = """
            {
              "pages": 4,
              "words": 1240,
              "characters": 6890,
              "charactersWithSpaces": 8120,
              "paragraphs": 38,
              "lines": 112,
              "includeTextBoxes": true
            }
        """.trimIndent()
        val wc = parseWordWordCount(json)
        assertEquals(4, wc.pages)
        assertEquals(1240, wc.words)
        assertEquals(6890, wc.characters)
        assertEquals(8120, wc.charactersWithSpaces)
        assertEquals(38, wc.paragraphs)
        assertEquals(112, wc.lines)
        assertTrue(wc.includeTextBoxes)

        val negative = parseWordWordCount("""{"pages":-1,"words":-5,"characters_with_spaces":10}""")
        assertEquals(0, negative.pages)
        assertEquals(0, negative.words)
        assertEquals(10, negative.charactersWithSpaces)
    }

    @Test
    fun parsesPageSetupSnakeAndCamelCase() {
        val json = """
            {
              "width": 792.0,
              "height": 612.0,
              "landscape": true,
              "margin_top": 36.0,
              "margin_bottom": 36.0,
              "margin_left": 54.0,
              "margin_right": 54.0
            }
        """.trimIndent()
        val setup = parseWordPageSetup(json)
        assertEquals(792f, setup.width, 0.001f)
        assertEquals(612f, setup.height, 0.001f)
        assertTrue(setup.landscape)
        assertEquals(36f, setup.marginTop, 0.001f)
        assertEquals(54f, setup.marginLeft, 0.001f)

        val fallback = parseWordPageSetup("invalid json")
        assertEquals(WordPageSetup(), fallback)
    }

    @Test
    fun parsesColorChoicesMatrixStandardAndHighlights() {
        val json = """
            {
              "theme": [
                [
                  {"name": "FFFFFF", "hex": "FFFFFF", "label": "White"},
                  {"name": "4472C4", "hex": "4472C4", "label": "Accent 1"}
                ],
                [
                  {"hex": "D9E1F2"}
                ]
              ],
              "standard": [
                {"name": "C00000", "hex": "C00000", "label": "Dark Red"},
                {"name": "broken"}
              ],
              "highlights": [
                {"name": "yellow", "hex": "FFFF00", "label": "Yellow"}
              ]
            }
        """.trimIndent()
        val choices = parseWordColorChoices(json)
        assertEquals(2, choices.theme.size)
        assertEquals(2, choices.theme[0].size)
        assertEquals("Accent 1", choices.theme[0][1].label)
        assertEquals("D9E1F2", choices.theme[1][0].name)
        assertEquals(1, choices.standard.size)
        assertEquals("C00000", choices.standard[0].hex)
        assertEquals(1, choices.highlights.size)
        assertEquals("yellow", choices.highlights[0].name)
    }

    @Test
    fun parsesReviewStateAndEdgeCases() {
        val json = """
            {
              "track_changes": true,
              "show_markup": false,
              "markup": "allMarkup",
              "comments": 7,
              "revisions": 12,
              "comment_here": true
            }
        """.trimIndent()
        val review = parseWordReviewState(json)
        assertTrue(review.trackChanges)
        assertFalse(review.showMarkup)
        assertEquals("allMarkup", review.markup)
        assertEquals(7, review.comments)
        assertEquals(12, review.revisions)
        assertTrue(review.commentHere)

        assertEquals(WordSelectionState(), parseWordSelectionState(""))
        assertEquals(WordFormatState(), parseWordFormatState("{broken"))
        assertTrue(parseWordComments("not-json").isEmpty())
    }

    @Test
    fun parsesHexColorsAndPagePointConversion() {
        assertEquals(Color(0xFF7050B8), parseWordHexColor("#7050B8"))
        assertEquals(Color(0xFF2E7CF6), parseWordHexColor("2E7CF6"))
        assertEquals(Color(0x80FFFFFF), parseWordHexColor("#80FFFFFF"))
        assertNull(parseWordHexColor("auto"))
        assertNull(parseWordHexColor(null))
        assertTrue(wordHexMatches("FF0000", "#ff0000"))
        assertTrue(wordHexMatches("#2E7CF6", "2e7cf6"))
        assertFalse(wordHexMatches(null, "#FF0000"))

        val mid = pxToWordPagePoint(500f, 500f, 1000f, 1000f, 612f, 792f)
        assertEquals(306f, mid.first, 0.01f)
        assertEquals(396f, mid.second, 0.01f)

        val clamped = pxToWordPagePoint(-20f, 1200f, 1000f, 1000f, 612f, 792f)
        assertEquals(0f, clamped.first, 0.01f)
        assertEquals(792f, clamped.second, 0.01f)

        val zero = pxToWordPagePoint(100f, 100f, 0f, 1000f, 612f, 792f)
        assertEquals(0f to 0f, zero)
    }
}
