package com.sipun.docora

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.ui.screens.ExcelAxisLine
import com.sipun.docora.ui.screens.ExcelCellView
import com.sipun.docora.ui.screens.ExcelColorChoices
import com.sipun.docora.ui.screens.ExcelFilterValue
import com.sipun.docora.ui.screens.ExcelFindResult
import com.sipun.docora.ui.screens.ExcelFormatState
import com.sipun.docora.ui.screens.ExcelFunctionItem
import com.sipun.docora.ui.screens.ExcelSelectionState
import com.sipun.docora.ui.screens.ExcelSelectionStats
import com.sipun.docora.ui.screens.ExcelSheetTab
import com.sipun.docora.ui.screens.ExcelSheetView
import com.sipun.docora.ui.screens.ExcelToolSection
import com.sipun.docora.ui.screens.ExcelViewportState
import com.sipun.docora.ui.screens.SpreadsheetColumnFilterDialog
import com.sipun.docora.ui.screens.SpreadsheetFindReplaceBar
import com.sipun.docora.ui.screens.SpreadsheetFunctionPickerDialog
import com.sipun.docora.ui.screens.SpreadsheetRichBottomDock
import com.sipun.docora.ui.screens.SpreadsheetRichFormulaBar
import com.sipun.docora.ui.screens.SpreadsheetRichGrid
import com.sipun.docora.ui.screens.SpreadsheetToolsBottomSheet
import com.sipun.docora.ui.screens.parseExcelSelectionJson
import com.sipun.docora.ui.screens.parseExcelSelectionStatsJson
import com.sipun.docora.ui.screens.parseExcelViewportJson
import com.sipun.docora.ui.theme.DocoraTheme
import java.io.File
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SpreadsheetViewerAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun richGridRendersHeadersCellsAndFilterButton() {
        var tappedCell: Pair<Int, Int>? = null
        var tappedFilter: Pair<Int, Int>? = null
        val viewport = ExcelViewportState(
            sheetName = "Sales",
            rows = listOf(ExcelAxisLine(0, 32f), ExcelAxisLine(1, 32f)),
            columns = listOf(ExcelAxisLine(0, 110f), ExcelAxisLine(1, 110f)),
            cells = listOf(
                ExcelCellView(row = 0, col = 0, text = "Item", bold = true, filterButton = true),
                ExcelCellView(row = 0, col = 1, text = "Revenue", bold = true),
                ExcelCellView(row = 1, col = 0, text = "Laptop"),
                ExcelCellView(row = 1, col = 1, text = "1250", numeric = true)
            ),
            sheetView = ExcelSheetView(usedRows = 2, usedCols = 2, autofilter = true)
        )

        composeRule.setContent {
            DocoraTheme {
                SpreadsheetRichGrid(
                    viewport = viewport,
                    selection = ExcelSelectionState(activeRow = 1, activeCol = 0, startRow = 1, startCol = 0, endRow = 1, endCol = 0),
                    onTapCell = { r, c, _ -> tappedCell = r to c },
                    onDoubleTapCell = { _, _, _ -> },
                    onTapFilterButton = { r, c -> tappedFilter = r to c }
                )
            }
        }

        composeRule.onNodeWithText("A").assertIsDisplayed()
        composeRule.onNodeWithText("B").assertIsDisplayed()
        composeRule.onNodeWithText("Item").assertIsDisplayed()
        composeRule.onNodeWithText("1250").assertIsDisplayed()

        composeRule.onNodeWithText("Laptop").performClick()
        composeRule.waitUntil(timeoutMillis = 1_500) { tappedCell != null }
        assertEquals(1 to 0, tappedCell)

        composeRule.onNodeWithContentDescription("Filter column").performClick()
        assertEquals(0 to 0, tappedFilter)
    }

    @Test
    fun richFormulaBarShowsStatsPillFxButtonAndAutoSumChips() {
        var formulaInput by mutableStateOf("=SUM(1,2)")
        val events = mutableListOf<String>()

        composeRule.setContent {
            DocoraTheme {
                SpreadsheetRichFormulaBar(
                    selection = ExcelSelectionState(activeRow = 1, activeCol = 1, nameBox = "B2", formula = "=SUM(1,2)"),
                    formulaInput = formulaInput,
                    onFormulaInputChange = { formulaInput = it },
                    onCommitFormula = { events += "commit" },
                    onCancelFormula = { events += "cancel" },
                    onOpenFunctionPicker = { events += "fx" },
                    onQuickAutoSum = { events += "autosum:$it" },
                    selectionStats = ExcelSelectionStats(count = 3, numeric = 3, sum = "60", average = "20", min = "10", max = "30")
                )
            }
        }

        composeRule.onNodeWithText("B2").assertIsDisplayed()
        composeRule.onNodeWithText("Count").assertIsDisplayed()
        composeRule.onNodeWithText("60").assertIsDisplayed()
        composeRule.onNodeWithText("Avg").assertIsDisplayed()
        composeRule.onNodeWithText("20").assertIsDisplayed()

        composeRule.onNodeWithText("fx").performClick()
        composeRule.onNodeWithText("AVERAGE").performClick()
        composeRule.onNodeWithContentDescription("Apply formula or value").performClick()

        assertEquals(listOf("fx", "autosum:AVERAGE", "commit"), events)
    }

    @Test
    fun findReplaceBarTogglesChipsAndReplaceRow() {
        var findWhat by mutableStateOf("1250")
        var replaceWith by mutableStateOf("1500")
        var matchCase by mutableStateOf(false)
        var wholeCell by mutableStateOf(false)
        var lookInFormulas by mutableStateOf(false)
        var withinWorkbook by mutableStateOf(false)
        val events = mutableListOf<String>()

        composeRule.setContent {
            DocoraTheme {
                SpreadsheetFindReplaceBar(
                    findWhat = findWhat,
                    onFindWhatChange = { findWhat = it },
                    replaceWith = replaceWith,
                    onReplaceWithChange = { replaceWith = it },
                    matchCase = matchCase,
                    onMatchCaseChange = { matchCase = it },
                    wholeCell = wholeCell,
                    onWholeCellChange = { wholeCell = it },
                    lookInFormulas = lookInFormulas,
                    onLookInFormulasChange = { lookInFormulas = it },
                    withinWorkbook = withinWorkbook,
                    onWithinWorkbookChange = { withinWorkbook = it },
                    findResult = ExcelFindResult(sheet = "Sales", cell = "B2", value = "1250", count = 2),
                    onFindNext = { events += "next" },
                    onReplace = { events += "replace" },
                    onReplaceAll = { events += "all" },
                    onClose = { events += "close" }
                )
            }
        }

        composeRule.onNodeWithText("Sales!B2 · 2 match(es)").assertIsDisplayed()
        composeRule.onNodeWithText("Aa Case").performClick()
        composeRule.onNodeWithText("Whole cell").performClick()
        composeRule.onNodeWithText("In: Values").performClick()
        composeRule.onNodeWithText("Scope: Sheet").performClick()
        assertTrue(matchCase && wholeCell && lookInFormulas && withinWorkbook)

        composeRule.onNodeWithText("Next").performClick()
        composeRule.onNodeWithContentDescription("Toggle replace").performClick()
        composeRule.onNodeWithText("Replace").performClick()
        composeRule.onNodeWithText("All").performClick()
        composeRule.onNodeWithContentDescription("Close find").performClick()

        assertEquals(listOf("next", "replace", "all", "close"), events)
    }

    @Test
    fun richBottomDockHandlesSheetTabsMenuAndToolbarActions() {
        val events = mutableListOf<String>()
        composeRule.setContent {
            DocoraTheme {
                SpreadsheetRichBottomDock(
                    sheets = listOf(
                        ExcelSheetTab("Sheet1"),
                        ExcelSheetTab("Summary")
                    ),
                    activeSheetIndex = 0,
                    canUndo = true,
                    canRedo = true,
                    busy = false,
                    onSelectSheet = { events += "select:$it" },
                    onAddSheet = { events += "addSheet" },
                    onRenameSheet = { i, n -> events += "rename:$i:$n" },
                    onChangeSheetTabColor = { i, c -> events += "color:$i:$c" },
                    onDuplicateSheet = { events += "dup:$it" },
                    onHideSheet = { events += "hide:$it" },
                    onDeleteSheet = { events += "del:$it" },
                    onOpenFormatSheet = { events += "format" },
                    onOpenFxDataSheet = { events += "fxData" },
                    onOpenRowsColsSheet = { events += "rowsCols" },
                    onOpenFindReplace = { events += "find" },
                    onOpenMoreSheet = { events += "more" },
                    onUndo = { events += "undo" },
                    onRedo = { events += "redo" }
                )
            }
        }

        composeRule.onNodeWithText("Summary").performClick()
        composeRule.onNodeWithText("Sheet1").performClick()
        composeRule.onNodeWithText("Duplicate").performClick()
        composeRule.onNodeWithContentDescription("Add sheet").performClick()
        composeRule.onNodeWithContentDescription("Undo").performClick()
        composeRule.onNodeWithContentDescription("Redo").performClick()
        composeRule.onNodeWithText("Format").performClick()
        composeRule.onNodeWithText("fx & Data").performClick()
        composeRule.onNodeWithText("Rows/Cols").performClick()
        composeRule.onNodeWithText("Find").performClick()
        composeRule.onNodeWithText("More").performClick()

        assertEquals(
            listOf("select:1", "dup:0", "addSheet", "undo", "redo", "format", "fxData", "rowsCols", "find", "more"),
            events
        )
    }

    @Test
    fun toolsBottomSheetRunsCommandsAcrossSections() {
        val commands = mutableListOf<Pair<String, String>>()
        val exports = mutableListOf<String>()
        var showSheet by mutableStateOf(true)

        composeRule.setContent {
            DocoraTheme {
                if (showSheet) {
                    SpreadsheetToolsBottomSheet(
                        initialSection = ExcelToolSection.FORMAT,
                        cellRef = "A1",
                        selectionRef = "A1:B2",
                        cellFormat = ExcelFormatState(),
                        sheetView = ExcelSheetView(),
                        colorChoices = ExcelColorChoices.default(),
                        onDismiss = { showSheet = false },
                        onRunCommand = { cmd, args -> commands += cmd to args },
                        onSaveAsFormat = { exports += it },
                        onExportPdfFitToPage = { exports += "pdf_fit" }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Spreadsheet Tools (A1:B2)").assertIsDisplayed()
        composeRule.onNodeWithText("Bold").performClick()
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Currency"))
        composeRule.onNodeWithText("Currency").performClick()

        composeRule.onAllNodesWithText("Rows & Cols").onFirst().performClick()
        composeRule.onNodeWithText("Insert row above (1)").performClick()

        composeRule.runOnIdle { showSheet = true }
        composeRule.onAllNodesWithText("Freeze & View").onFirst().performClick()
        composeRule.onNodeWithText("Freeze top row").performClick()

        composeRule.runOnIdle { showSheet = true }
        composeRule.onAllNodesWithText("Data & Export").onFirst().performClick()
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Export PDF (fit to page)"))
        composeRule.onNodeWithText("Export PDF (fit to page)").performClick()

        assertTrue(commands.any { it.first == "home.bold" })
        assertTrue(commands.any { it.first == "home.numberFormat" && it.second.contains("Currency") })
        assertTrue(commands.any { it.first == "home.insertRows" })
        assertTrue(commands.any { it.first == "view.freezeTopRow" })
        assertEquals(listOf("pdf_fit"), exports)
    }

    @Test
    fun columnFilterAndFunctionPickerDialogsWork() {
        val events = mutableListOf<String>()
        var showFilter by mutableStateOf(true)

        composeRule.setContent {
            DocoraTheme {
                if (showFilter) {
                    SpreadsheetColumnFilterDialog(
                        columnLabel = "Column B",
                        columnIndex = 1,
                        values = listOf(
                            ExcelFilterValue("North", shown = true),
                            ExcelFilterValue("South", shown = false)
                        ),
                        onSortAscending = { events += "sortAsc" },
                        onSortDescending = { events += "sortDesc" },
                        onApplyFilter = { vals, _ -> events += "apply:${vals.joinToString(",")}" },
                        onClearFilter = { events += "clearFilter" },
                        onDismiss = { showFilter = false }
                    )
                } else {
                    SpreadsheetFunctionPickerDialog(
                        functions = ExcelFunctionItem.defaultCatalog(),
                        onSelectFunction = { events += "fn:${it.name}" },
                        onQuickAutoSum = { events += "quick:$it" },
                        onDismiss = { events += "dismissPicker" }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Filter Column B").assertIsDisplayed()
        composeRule.onNodeWithText("North").assertIsDisplayed()
        composeRule.onNodeWithText("Apply").performClick()

        composeRule.onNodeWithText("Insert Function (fx)").assertIsDisplayed()
        composeRule.onAllNodesWithText("Math").onFirst().performClick()
        composeRule.onNodeWithText("Search functions").performTextInput("ROUND")
        composeRule.onNode(hasText("ROUND") and !hasSetTextAction()).performClick()

        assertEquals(listOf("apply:North", "fn:ROUND", "dismissPicker"), events)
    }

    @Test
    fun docoraSessionSpreadsheetOpenSelectCommitViewportStatsAndPdfExport() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val csvFile = File(context.cacheDir, "sheet_smoke_test.csv")
        try {
            csvFile.writeText("Item,Qty,Price\nApples,2,5\nOranges,3,10\n")
            val session = DocoraSession()
            val opened = JSONObject(session.openWithPassword(csvFile.absolutePath, null))
            assertEquals("spreadsheet", opened.getString("format"))

            session.sheetSelect(3u, 1u, false)
            val committed = parseExcelSelectionJson(session.sheetCommit("=SUM(1,2)", "none"))
            assertEquals("=SUM(1,2)", committed.formula)

            val viewport = parseExcelViewportJson(session.spreadsheetViewport(0u, 0u, 10u, 5u))
            val computedCell = viewport.cells.firstOrNull { it.row == 3 && it.col == 1 }
            assertNotNull(computedCell)
            assertEquals("3", computedCell!!.text)

            session.sheetSelectRange(1u, 1u, 2u, 2u)
            val stats = parseExcelSelectionStatsJson(session.sheetSelectionStats())
            assertNotNull(stats)
            assertTrue(stats!!.count >= 4L)
            assertEquals("20", stats.sum)

            val pdfBytes = session.sheetExportPdfBytes("""{"fitToPage":true}""")
            assertTrue(pdfBytes.size > 100)
            assertEquals('%'.code.toByte(), pdfBytes[0])
            assertEquals('P'.code.toByte(), pdfBytes[1])
            assertEquals('D'.code.toByte(), pdfBytes[2])
            assertEquals('F'.code.toByte(), pdfBytes[3])
        } finally {
            csvFile.delete()
        }
    }
}
