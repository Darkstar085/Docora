package com.sipun.docora

import com.sipun.docora.ui.screens.ExcelCellView
import com.sipun.docora.ui.screens.ExcelColorChoices
import com.sipun.docora.ui.screens.ExcelFunctionItem
import com.sipun.docora.ui.screens.ExcelMergeRange
import com.sipun.docora.ui.screens.excelArgbToHex
import com.sipun.docora.ui.screens.excelCellRef
import com.sipun.docora.ui.screens.excelColLetter
import com.sipun.docora.ui.screens.excelRangeRef
import com.sipun.docora.ui.screens.isLightColorHex
import com.sipun.docora.ui.screens.normalizeExcelHex
import com.sipun.docora.ui.screens.parseExcelColorChoicesJson
import com.sipun.docora.ui.screens.parseExcelFilterValuesJson
import com.sipun.docora.ui.screens.parseExcelFindResultJson
import com.sipun.docora.ui.screens.parseExcelFormatStateJson
import com.sipun.docora.ui.screens.parseExcelFunctionsJson
import com.sipun.docora.ui.screens.parseExcelSelectionJson
import com.sipun.docora.ui.screens.parseExcelSelectionStatsJson
import com.sipun.docora.ui.screens.parseExcelSheetInfoJson
import com.sipun.docora.ui.screens.parseExcelSheetViewJson
import com.sipun.docora.ui.screens.parseExcelViewportJson
import com.sipun.docora.ui.screens.resolveCellTextColorHex
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpreadsheetUiModelsTest {

    @Test
    fun formatsCellAndRangeReferences() {
        assertEquals("A", excelColLetter(0))
        assertEquals("Z", excelColLetter(25))
        assertEquals("AA", excelColLetter(26))
        assertEquals("A1", excelCellRef(0, 0))
        assertEquals("C5", excelCellRef(4, 2))
        assertEquals("B2", excelRangeRef(1, 1, 1, 1))
        assertEquals("A1:D4", excelRangeRef(3, 3, 0, 0))
    }

    @Test
    fun normalizesArgbAndHexColorsAndResolvesAutoContrast() {
        assertEquals("#000000", excelArgbToHex(-16777216L))
        assertEquals("#2E7CF6", excelArgbToHex(0xFF2E7CF6L))
        assertEquals("#80FF0000", excelArgbToHex(0x80FF0000L))
        assertNull(normalizeExcelHex(0))
        assertNull(normalizeExcelHex("none"))
        assertEquals("#AABBCC", normalizeExcelHex("aabbcc"))

        assertTrue(isLightColorHex("#FFFFFF"))
        assertTrue(isLightColorHex("#FFFF00"))
        assertFalse(isLightColorHex("#14161B"))

        val autoOnLightFill = ExcelCellView(0, 0, autoColor = true, fillHex = "#FFE699")
        assertEquals("#1C1F26", resolveCellTextColorHex(autoOnLightFill))

        val autoOnDarkFill = ExcelCellView(0, 0, autoColor = true, fillHex = "#1E222A")
        assertEquals("#ECEFF4", resolveCellTextColorHex(autoOnDarkFill))

        val explicitRed = ExcelCellView(0, 0, autoColor = false, colorHex = "#FF0000", fillHex = null)
        assertEquals("#FF0000", resolveCellTextColorHex(explicitRed))

        val explicitBlackNoFill = ExcelCellView(0, 0, autoColor = false, colorHex = "#000000", fillHex = null)
        assertEquals("#ECEFF4", resolveCellTextColorHex(explicitBlackNoFill))
    }

    @Test
    fun parsesViewportWithSheetViewMergesAndBorders() {
        val json = """
            {
              "sheet": "Revenue",
              "revision": 42,
              "rows": [{"index": 0, "start": 0.0, "size": 34.0}],
              "columns": [{"index": 0, "start": 0.0, "size": 120.0}, {"index": 1, "size": 90.0}],
              "sheetView": {
                "frozenRows": 1,
                "frozenCols": 2,
                "usedRows": 15,
                "usedCols": 6,
                "gridlines": false,
                "headings": true,
                "showFormulas": true,
                "autofilter": true
              },
              "merges": [
                {"firstRow": 0, "firstCol": 0, "lastRow": 0, "lastCol": 2},
                {"first_row": 5, "first_col": 3, "last_row": 2, "last_col": 1}
              ],
              "cells": [
                {
                  "row": 0,
                  "col": 0,
                  "text": "Q1 Total\nSummary",
                  "bold": true,
                  "italic": true,
                  "underline": 2,
                  "strike": true,
                  "numeric": false,
                  "across": "Center",
                  "down": "Middle",
                  "wrap": true,
                  "autoColor": false,
                  "colorHex": "#2E7CF6",
                  "fillHex": "#1E222A",
                  "filterButton": true,
                  "filtered": true,
                  "fontSize": 14.5,
                  "borders": {
                    "top": {"stroke": "medium", "color": "#FFFFFF"},
                    "bottom": {"stroke": "double", "color": -16777216}
                  }
                },
                {
                  "row": 1,
                  "column": 1,
                  "text": "1,250.00",
                  "numeric": true,
                  "underline": true,
                  "auto_color": true,
                  "fill": -256,
                  "left": {"stroke": "thin", "color": "#303640"}
                },
                {
                  "row": -1,
                  "col": 0,
                  "text": "invalid"
                }
              ]
            }
        """.trimIndent()

        val vp = parseExcelViewportJson(json)
        assertEquals("Revenue", vp.sheetName)
        assertEquals(42L, vp.revision)
        assertEquals(1, vp.rows.size)
        assertEquals(2, vp.columns.size)
        assertEquals(1, vp.sheetView.frozenRows)
        assertEquals(2, vp.sheetView.frozenCols)
        assertEquals(15, vp.sheetView.usedRows)
        assertEquals(6, vp.sheetView.usedCols)
        assertFalse(vp.sheetView.gridlines)
        assertTrue(vp.sheetView.headings)
        assertTrue(vp.sheetView.showFormulas)
        assertTrue(vp.sheetView.autofilter)

        assertEquals(2, vp.merges.size)
        assertEquals(ExcelMergeRange(0, 0, 0, 2), vp.merges[0])
        assertEquals(ExcelMergeRange(2, 1, 5, 3), vp.merges[1])
        assertTrue(vp.merges[0].contains(0, 1))
        assertEquals(3, vp.merges[0].colSpan)
        assertEquals(4, vp.merges[1].rowSpan)

        assertEquals(2, vp.cells.size)
        val c0 = vp.cells[0]
        assertEquals("Q1 Total\nSummary", c0.text)
        assertTrue(c0.bold)
        assertTrue(c0.italic)
        assertEquals(2, c0.underline)
        assertTrue(c0.strike)
        assertEquals("Center", c0.across)
        assertEquals("Middle", c0.down)
        assertTrue(c0.wrap)
        assertFalse(c0.autoColor)
        assertEquals("#2E7CF6", c0.colorHex)
        assertEquals("#1E222A", c0.fillHex)
        assertTrue(c0.filterButton)
        assertTrue(c0.filtered)
        assertEquals(14.5f, c0.fontSize, 0.01f)
        assertEquals("medium", c0.borders.top?.stroke)
        assertEquals("#FFFFFF", c0.borders.top?.colorHex)
        assertEquals("double", c0.borders.bottom?.stroke)
        assertEquals("#000000", c0.borders.bottom?.colorHex)

        val c1 = vp.cells[1]
        assertEquals(1, c1.row)
        assertEquals(1, c1.col)
        assertTrue(c1.numeric)
        assertEquals(1, c1.underline)
        assertTrue(c1.autoColor)
        assertEquals("#FFFF00", c1.fillHex)
        assertEquals("thin", c1.borders.left?.stroke)
    }

    @Test
    fun handlesMalformedAndEmptyViewportGracefully() {
        val empty = parseExcelViewportJson("")
        assertEquals("Sheet1", empty.sheetName)
        assertTrue(empty.cells.isEmpty())

        val broken = parseExcelViewportJson("{not valid json")
        assertEquals("Sheet1", broken.sheetName)
        assertTrue(broken.rows.isEmpty())

        val view = parseExcelSheetViewJson("""{"frozen_rows": 3, "frozen_cols": 1, "gridlines": true}""")
        assertEquals(3, view.frozenRows)
        assertEquals(1, view.frozenCols)
        assertTrue(view.gridlines)
    }

    @Test
    fun parsesSheetInfoTabsAndUndoRedo() {
        val json = """
            {
              "activeSheet": 1,
              "canUndo": true,
              "canRedo": false,
              "undoLabel": "Bold",
              "dirty": true,
              "sheets": [
                {"name": "Summary", "hidden": false, "protected": true, "tabColor": "#7050B8"},
                {"name": "HiddenData", "hidden": true, "protectedSheet": false, "tab_color": -16711936}
              ]
            }
        """.trimIndent()
        val info = parseExcelSheetInfoJson(json)
        assertEquals(1, info.activeSheet)
        assertTrue(info.canUndo)
        assertFalse(info.canRedo)
        assertEquals("Bold", info.undoLabel)
        assertTrue(info.dirty)
        assertEquals(2, info.sheets.size)
        assertEquals("Summary", info.sheets[0].name)
        assertTrue(info.sheets[0].protectedSheet)
        assertEquals("#7050B8", info.sheets[0].tabColorHex)
        assertTrue(info.sheets[1].hidden)
        assertEquals("#00FF00", info.sheets[1].tabColorHex)
    }

    @Test
    fun parsesSelectionStateAndRangesFallback() {
        val json = """
            {
              "active_row": 2,
              "active_col": 1,
              "ranges": [{"first_row": 1, "first_col": 0, "last_row": 4, "last_col": 2}],
              "name_box": "A2:C5",
              "formula": "=SUM(B1:B10)",
              "editable": false
            }
        """.trimIndent()
        val sel = parseExcelSelectionJson(json)
        assertEquals(2, sel.activeRow)
        assertEquals(1, sel.activeCol)
        assertEquals(1, sel.startRow)
        assertEquals(0, sel.startCol)
        assertEquals(4, sel.endRow)
        assertEquals(2, sel.endCol)
        assertEquals("A2:C5", sel.nameBox)
        assertEquals("A2:C5", sel.rangeRef)
        assertEquals("B3", sel.activeCellRef)
        assertEquals("=SUM(B1:B10)", sel.formula)
        assertFalse(sel.editable)
        assertTrue(sel.isMultiCell)
        assertTrue(sel.contains(3, 1))
        assertFalse(sel.contains(0, 0))
    }

    @Test
    fun parsesSelectionStatsAndHandlesNull() {
        assertNull(parseExcelSelectionStatsJson("null"))
        assertNull(parseExcelSelectionStatsJson("{}"))

        val stats = parseExcelSelectionStatsJson(
            """{"count": 6, "numeric": 5, "sum": "450.00", "average": "90.00", "max": "150", "min": "20"}"""
        )
        assertNotNull(stats)
        assertEquals(6L, stats!!.count)
        assertEquals(5L, stats.numeric)
        assertEquals("450.00", stats.sum)
        assertEquals("90.00", stats.average)
        assertEquals("150", stats.max)
        assertEquals("20", stats.min)
        assertTrue(stats.hasDisplayValues)
    }

    @Test
    fun parsesFormatStateAndColorChoices() {
        val fmt = parseExcelFormatStateJson(
            """
            {
              "font": "Inter",
              "size": 13.0,
              "bold": true,
              "italic": false,
              "underline": true,
              "strike": true,
              "across": "Right",
              "down": "Center",
              "wrap": true,
              "merged": true,
              "indent": 2,
              "numberKind": "Currency",
              "numberCode": "$#,##0.00",
              "rowHeight": 28.0,
              "colWidth": 14.5
            }
            """.trimIndent()
        )
        assertEquals("Inter", fmt.font)
        assertEquals(13f, fmt.size, 0.01f)
        assertTrue(fmt.bold)
        assertTrue(fmt.underline)
        assertTrue(fmt.strike)
        assertEquals("Right", fmt.across)
        assertEquals("Center", fmt.down)
        assertTrue(fmt.wrap)
        assertTrue(fmt.merged)
        assertEquals(2, fmt.indent)
        assertEquals("Currency", fmt.numberKind)
        assertEquals("$#,##0.00", fmt.numberCode)

        val colors = parseExcelColorChoicesJson(
            """
            {
              "theme": [[{"color": "{\"theme\":4,\"tint\":0.0}", "argb": -12303292}]],
              "standard": [{"color": "#FF0000", "argb": -65536}, "#00FF00"]
            }
            """.trimIndent()
        )
        assertEquals(1, colors.theme.size)
        assertEquals(2, colors.standard.size)
        assertEquals("#FF0000", colors.standard[0].hex)
        assertEquals("#00FF00", colors.standard[1].hex)

        val fallback = parseExcelColorChoicesJson("{}")
        assertEquals(ExcelColorChoices.default(), fallback)
    }

    @Test
    fun parsesFunctionsFindResultAndFilterValues() {
        val fns = parseExcelFunctionsJson(
            """
            [
              {"name": "SUM", "category": "Math", "signature": "SUM(n1, [n2])", "description": "Adds numbers"},
              {"name": "", "category": "Ignored"}
            ]
            """.trimIndent()
        )
        assertEquals(1, fns.size)
        assertEquals("SUM", fns[0].name)
        assertEquals("Math", fns[0].category)
        assertTrue(ExcelFunctionItem.defaultCatalog().any { it.name == "XLOOKUP" })

        val find = parseExcelFindResultJson(
            """
            {
              "sheet": "Revenue",
              "cell": "C4",
              "value": "Total",
              "count": 2,
              "results": [
                {"sheet": "Revenue", "cell": "C4", "value": "Total"},
                {"sheet": "Revenue", "cell": "C10", "value": "Subtotal"}
              ],
              "replaced": 1
            }
            """.trimIndent()
        )
        assertEquals("Revenue", find.sheet)
        assertEquals("C4", find.cell)
        assertEquals(2, find.count)
        assertEquals(2, find.matches.size)
        assertEquals(1, find.replaced)

        val filterVals = parseExcelFilterValuesJson(
            """[{"text": "North", "shown": true}, {"text": "", "shown": false}, "South"]"""
        )
        assertEquals(3, filterVals.size)
        assertEquals("North", filterVals[0].text)
        assertTrue(filterVals[0].shown)
        assertEquals("", filterVals[1].text)
        assertFalse(filterVals[1].shown)
        assertEquals("South", filterVals[2].text)
        assertTrue(filterVals[2].shown)
    }
}
