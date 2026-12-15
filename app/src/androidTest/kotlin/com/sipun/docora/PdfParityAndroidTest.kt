package com.sipun.docora

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onLast
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.ui.screens.PdfMoreToolsBottomSheet
import com.sipun.docora.ui.theme.DocoraTheme
import java.io.File
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfParityAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val createdIdFiles = mutableListOf<File>()

    @After
    fun cleanupDigitalIds() {
        createdIdFiles.forEach { it.delete() }
        val context = ApplicationProvider.getApplicationContext<Context>()
        val idsDir = File(context.filesDir, "digital-ids")
        idsDir.listFiles()?.filter { it.name.startsWith("DocoraTest_") }?.forEach { it.delete() }
    }

    private fun openSheet(
        onRunEngineCommand: (String, String) -> Unit = { _, _ -> },
        onExportPdfToOffice: ((String) -> Unit)? = null,
        onExtractCurrentPage: ((Int) -> Unit)? = null
    ) {
        composeRule.setContent {
            DocoraTheme {
                PdfMoreToolsBottomSheet(
                    currentPageOneBased = 2,
                    pageCount = 5,
                    isSpeaking = false,
                    onDismiss = {},
                    onToggleThumbnails = {},
                    onRotatePage = {},
                    onDuplicatePage = {},
                    onInsertBlankPage = {},
                    onDeletePage = {},
                    onReversePages = {},
                    onCropMargins = {},
                    onToggleReadAloud = {},
                    onOpenReadingMode = {},
                    onOpenBookmarks = {},
                    onOpenComments = {},
                    onExtractPageText = {},
                    onWordCount = {},
                    onCompressPdf = {},
                    onSaveAsPdf = {},
                    onOpenProtect = {},
                    onFlatten = {},
                    onListSignatures = {},
                    onRefresh = {},
                    onRunEngineCommand = onRunEngineCommand,
                    onOpenFormFiller = {},
                    onExportPdfToOffice = onExportPdfToOffice,
                    onExtractCurrentPage = onExtractCurrentPage
                )
            }
        }
    }

    private fun scrollSheetToText(text: String): SemanticsNodeInteraction {
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText(text))
        return composeRule.onNodeWithText(text)
    }

    @Test
    fun fillAndSignDialogEmitsFillSignAddCommand() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Fill-and-Sign").performClick()
        composeRule.onNodeWithText("Fill & Sign (Page 2)").assertIsDisplayed()
        composeRule.onAllNodesWithText("Text").onFirst().performClick()
        composeRule.onNode(hasText("Text") and hasSetTextAction())
            .performTextInput("Signed Here")
        composeRule.onNodeWithText("Place").performClick()

        assertEquals(1, commands.size)
        assertEquals("fill_sign_add", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals(2, json.getInt("page"))
        assertEquals("text", json.getString("type"))
        assertEquals("Signed Here", json.getString("text"))
        assertEquals(200.0, json.getJSONArray("at").getDouble(0), 0.01)
        assertEquals(300.0, json.getJSONArray("at").getDouble(1), 0.01)
    }

    @Test
    fun redactDialogEmitsRedactMarkAndApplyCommands() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Redact text or PII").performClick()
        composeRule.onNodeWithText("Redact Text or PII").assertIsDisplayed()
        composeRule.onNodeWithText("Email addresses").performClick()
        composeRule.onNodeWithText("Current page only (p.2)").assertIsDisplayed()
        composeRule.onNodeWithText("Mark").performClick()

        assertEquals(1, commands.size)
        assertEquals("redact_mark", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals("email", json.getString("pattern"))
    }

    @Test
    fun redactDialogActionRowsEmitApplyClearAndAudit() {
        val commands = mutableListOf<Pair<String, String>>()
        var showSheet by mutableStateOf(true)
        composeRule.setContent {
            DocoraTheme {
                if (showSheet) {
                    PdfMoreToolsBottomSheet(
                        currentPageOneBased = 1,
                        pageCount = 2,
                        isSpeaking = false,
                        onDismiss = { showSheet = false },
                        onToggleThumbnails = {},
                        onRotatePage = {},
                        onDuplicatePage = {},
                        onInsertBlankPage = {},
                        onDeletePage = {},
                        onReversePages = {},
                        onCropMargins = {},
                        onToggleReadAloud = {},
                        onOpenReadingMode = {},
                        onOpenBookmarks = {},
                        onOpenComments = {},
                        onExtractPageText = {},
                        onWordCount = {},
                        onCompressPdf = {},
                        onSaveAsPdf = {},
                        onOpenProtect = {},
                        onFlatten = {},
                        onListSignatures = {},
                        onRefresh = {},
                        onRunEngineCommand = { cmd, args -> commands += cmd to args }
                    )
                }
            }
        }

        scrollSheetToText("Redact text or PII").performClick()
        composeRule.onNodeWithText("Apply redactions (permanent)").performScrollTo().performClick()
        assertEquals("redact_apply", commands.single().first)

        composeRule.runOnIdle { showSheet = true }
        scrollSheetToText("Redact text or PII").performClick()
        composeRule.onNodeWithText("Audit redactions").performScrollTo().performClick()
        assertEquals("doc_audit_redactions", commands.last().first)
    }

    @Test
    fun watermarkDialogEmitsDocWatermarkCommand() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Add watermark").performClick()
        composeRule.onNodeWithText("Add Watermark").assertIsDisplayed()
        composeRule.onNodeWithText("Apply").performClick()

        assertEquals(1, commands.size)
        assertEquals("doc_watermark", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals("CONFIDENTIAL", json.getString("text"))
        assertTrue(json.getDouble("opacity") > 0.0)
    }

    @Test
    fun headerFooterDialogEmitsDocHeaderFooterCommand() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Header & footer").performClick()
        composeRule.onNodeWithText("Header & Footer").assertIsDisplayed()
        composeRule.onNodeWithText("Header text (optional)").performTextInput("Docora Header")
        composeRule.onNodeWithText("Footer text (optional)").performTextInput("Page Footer")
        composeRule.onNodeWithText("Apply").performClick()

        assertEquals(1, commands.size)
        assertEquals("doc_header_footer", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals("Docora Header", json.getString("header_center"))
        assertEquals("Page Footer", json.getString("footer_center"))
    }

    @Test
    fun exportToOfficeDialogInvokesCallbackWithFormat() {
        var exportedFormat: String? = null
        openSheet(onExportPdfToOffice = { exportedFormat = it })

        scrollSheetToText("Export PDF to Office").performClick()
        composeRule.onNodeWithText("Export PDF to Office").assertIsDisplayed()
        composeRule.onNodeWithText("Word Document (.docx)").performClick()

        assertEquals("docx", exportedFormat)
    }

    @Test
    fun signPdfCreateIdDialogEmitsSignIdCreateCommand() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Sign PDF / Create Digital ID").performClick()
        composeRule.onNodeWithText("Digital Signature").assertIsDisplayed()
        composeRule.onAllNodesWithText("Create ID").onFirst().performClick()
        composeRule.onNodeWithText("Full name").performTextInput("DocoraTest User")
        composeRule.onNodeWithText("ID password (min 8 chars)").performTextInput("Pass12345")
        composeRule.onAllNodesWithText("Create ID").onLast().performClick()

        assertEquals(1, commands.size)
        assertEquals("sign_id_create", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals("DocoraTest User", json.getString("name"))
        assertEquals("Pass12345", json.getString("password"))
        assertTrue(json.getString("path").endsWith(".p12"))
        createdIdFiles += File(json.getString("path"))
    }

    @Test
    fun extractCurrentPageFallsBackToPageExtractCommand() {
        val commands = mutableListOf<Pair<String, String>>()
        openSheet(onRunEngineCommand = { cmd, args -> commands += cmd to args })

        scrollSheetToText("Extract current page (2)").performClick()

        assertEquals(1, commands.size)
        assertEquals("page_extract", commands[0].first)
        val json = JSONObject(commands[0].second)
        assertEquals(2, json.getJSONArray("pages").getInt(0))
    }
}
