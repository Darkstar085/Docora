package com.sipun.docora

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.engine.DocoraSession
import com.sipun.docora.ui.screens.WordActiveTopBar
import com.sipun.docora.ui.screens.WordBottomDock
import com.sipun.docora.ui.screens.WordColorChoices
import com.sipun.docora.ui.screens.WordCommentItem
import com.sipun.docora.ui.screens.WordCommentsDialog
import com.sipun.docora.ui.screens.WordCountDialog
import com.sipun.docora.ui.screens.WordFindReplaceBar
import com.sipun.docora.ui.screens.WordFindState
import com.sipun.docora.ui.screens.WordFormatState
import com.sipun.docora.ui.screens.WordPageSetup
import com.sipun.docora.ui.screens.WordQuickFormatBar
import com.sipun.docora.ui.screens.WordReviewState
import com.sipun.docora.ui.screens.WordToolsBottomSheet
import com.sipun.docora.ui.screens.WordToolsSection
import com.sipun.docora.ui.screens.WordWordCount
import com.sipun.docora.ui.screens.parseWordFindState
import com.sipun.docora.ui.screens.parseWordFormatState
import com.sipun.docora.ui.screens.parseWordSelectionState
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
class WordViewerAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun wordBottomDockFiresAllToolCallbacks() {
        val clicks = mutableListOf<String>()
        composeRule.setContent {
            DocoraTheme {
                WordBottomDock(
                    busy = false,
                    editingActive = true,
                    onEdit = { clicks += "edit" },
                    onFormat = { clicks += "format" },
                    onInsert = { clicks += "insert" },
                    onReview = { clicks += "review" },
                    onMore = { clicks += "more" }
                )
            }
        }

        listOf("Edit", "Format", "Insert", "Review", "More").forEach { label ->
            composeRule.onNodeWithText(label).performClick()
        }
        assertEquals(listOf("edit", "format", "insert", "review", "more"), clicks)
    }

    @Test
    fun wordActiveTopBarDisplaysTitleStyleAndUndoRedo() {
        val actions = mutableListOf<String>()
        composeRule.setContent {
            DocoraTheme {
                WordActiveTopBar(
                    title = "Report.docx",
                    styleLabel = "Heading 1",
                    canUndo = true,
                    canRedo = false,
                    dirty = true,
                    onDone = { actions += "done" },
                    onUndo = { actions += "undo" },
                    onRedo = { actions += "redo" }
                )
            }
        }

        composeRule.onNodeWithText("Report.docx *").assertIsDisplayed()
        composeRule.onNodeWithText("Heading 1").assertIsDisplayed()
        composeRule.onNodeWithText("Done").performClick()
        composeRule.onNodeWithContentDescription("Undo").performClick()
        composeRule.onNodeWithContentDescription("Redo").performClick()

        assertEquals(listOf("done", "undo"), actions)
    }

    @Test
    fun wordQuickFormatBarTriggersFormattingAndTools() {
        val events = mutableListOf<String>()
        composeRule.setContent {
            DocoraTheme {
                WordQuickFormatBar(
                    formatState = WordFormatState(bold = true, align = "center"),
                    isSpeaking = false,
                    onToggleBold = { events += "bold" },
                    onToggleItalic = { events += "italic" },
                    onToggleUnderline = { events += "underline" },
                    onToggleStrikethrough = { events += "strike" },
                    onOpenHighlight = { events += "highlight" },
                    onOpenTextColor = { events += "color" },
                    onToggleBullets = { events += "bullets" },
                    onToggleNumbering = { events += "numbering" },
                    onCycleAlign = { events += "align" },
                    onIndent = { events += "indent" },
                    onOutdent = { events += "outdent" },
                    onInsertTable = { events += "table" },
                    onAddComment = { events += "comment" },
                    onOpenFind = { events += "find" },
                    onToggleReadAloud = { events += "readAloud" },
                    onOpenMoreTools = { events += "more" },
                    onShowKeyboard = { events += "keyboard" }
                )
            }
        }

        listOf(
            "Keyboard", "Bold", "Italic", "Underline", "Strikethrough",
            "Highlight", "Text color", "Bullets", "Numbering", "Alignment",
            "Indent", "Outdent", "Table", "Comment", "Find", "Read aloud", "More tools"
        ).forEach { desc ->
            composeRule.onNodeWithContentDescription(desc).performScrollTo().performClick()
        }

        assertEquals(
            listOf(
                "keyboard", "bold", "italic", "underline", "strike",
                "highlight", "color", "bullets", "numbering", "align",
                "indent", "outdent", "table", "comment", "find", "readAloud", "more"
            ),
            events
        )
    }

    @Test
    fun wordFindReplaceBarHandlesSearchAndReplaceActions() {
        var query by mutableStateOf("alpha")
        var replaceText by mutableStateOf("beta")
        var matchCase by mutableStateOf(false)
        var wholeWord by mutableStateOf(false)
        var showReplace by mutableStateOf(false)
        val events = mutableListOf<String>()

        composeRule.setContent {
            DocoraTheme {
                WordFindReplaceBar(
                    query = query,
                    replaceText = replaceText,
                    findState = WordFindState(count = 3, current = 1),
                    matchCase = matchCase,
                    wholeWord = wholeWord,
                    showReplace = showReplace,
                    onQueryChange = { query = it },
                    onReplaceTextChange = { replaceText = it },
                    onToggleMatchCase = { matchCase = !matchCase },
                    onToggleWholeWord = { wholeWord = !wholeWord },
                    onToggleReplace = { showReplace = !showReplace },
                    onFindPrev = { events += "prev" },
                    onFindNext = { events += "next" },
                    onReplace = { events += "replace" },
                    onReplaceAll = { events += "replaceAll" },
                    onClose = { events += "close" }
                )
            }
        }

        composeRule.onNodeWithText("2 of 3").assertIsDisplayed()
        composeRule.onNodeWithText("Match case").performClick()
        composeRule.onNodeWithText("Whole word").performClick()
        assertTrue(matchCase)
        assertTrue(wholeWord)

        composeRule.onNodeWithContentDescription("Previous match").performClick()
        composeRule.onNodeWithContentDescription("Next match").performClick()
        composeRule.onNodeWithContentDescription("Toggle replace").performClick()
        composeRule.onNodeWithText("Replace").performClick()
        composeRule.onNodeWithText("All").performClick()
        composeRule.onNodeWithContentDescription("Close find").performClick()

        assertEquals(listOf("prev", "next", "replace", "replaceAll", "close"), events)
    }

    @Test
    fun wordToolsBottomSheetCoversFormatInsertLayoutReviewAndExportSections() {
        val events = mutableListOf<String>()
        var showSheet by mutableStateOf(true)
        composeRule.setContent {
            DocoraTheme {
                if (showSheet) {
                    WordToolsBottomSheet(
                        formatState = WordFormatState(styleName = "Normal"),
                        pageSetup = WordPageSetup(),
                        colorChoices = WordColorChoices(),
                        reviewState = WordReviewState(trackChanges = false, comments = 2, revisions = 1),
                        isMobileView = false,
                        isDarkPage = false,
                        isSpeaking = false,
                        initialSection = WordToolsSection.FORMAT,
                        onDismiss = { showSheet = false },
                        onSelectStyle = { events += "style:$it" },
                        onClearFormatting = { events += "clear" },
                        onSelectFont = { events += "font:$it" },
                        onFontSizeChange = { events += "size:$it" },
                        onGrowFont = { events += "grow" },
                        onShrinkFont = { events += "shrink" },
                        onToggleBold = { events += "bold" },
                        onToggleItalic = { events += "italic" },
                        onToggleUnderline = { events += "underline" },
                        onToggleStrikethrough = { events += "strike" },
                        onToggleSubscript = { events += "sub" },
                        onToggleSuperscript = { events += "super" },
                        onSelectTextColor = { events += "color:$it" },
                        onSelectHighlightColor = { events += "hl:$it" },
                        onAlign = { events += "align:$it" },
                        onToggleBullets = { events += "bullets" },
                        onToggleNumbering = { events += "numbering" },
                        onIndent = { events += "indent" },
                        onOutdent = { events += "outdent" },
                        onToggleRtl = { events += "rtl:$it" },
                        onLineSpacing = { events += "ls:$it" },
                        onToggleSpaceAfter = { events += "spaceAfter" },
                        onInsertTable = { r, c -> events += "table:${r}x$c" },
                        onTableCommand = { cmd, _ -> events += cmd },
                        onInsertLink = { u, _ -> events += "link:$u" },
                        onInsertPageBreak = { events += "pageBreak" },
                        onInsertFootnote = { events += "footnote" },
                        onInsertEndnote = { events += "endnote" },
                        onEditHeader = { events += "header" },
                        onEditFooter = { events += "footer" },
                        onSetMobileView = { events += "mobile:$it" },
                        onSetDarkPage = { events += "dark:$it" },
                        onSetMargins = { events += "margins:$it" },
                        onSetOrientation = { events += "orient:$it" },
                        onToggleTrackChanges = { events += "track:$it" },
                        onSetMarkupMode = { events += "markup:$it" },
                        onAcceptChange = { events += "accept" },
                        onRejectChange = { events += "reject" },
                        onAcceptAllChanges = { events += "acceptAll" },
                        onRejectAllChanges = { events += "rejectAll" },
                        onOpenComments = { events += "comments" },
                        onOpenWordCount = { events += "wordCount" },
                        onToggleReadAloud = { events += "readAloud" },
                        onSaveCopy = { events += "saveCopy" },
                        onSaveAsFormat = { events += "saveAs:$it" },
                        onNewTemplate = { events += "template:$it" },
                        onShare = { events += "share" },
                        onRefresh = { events += "refresh" }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Heading 1").performClick()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Center"))
        composeRule.onNodeWithText("Center").performClick()

        composeRule.onAllNodesWithText("Insert").onFirst().performClick()
        composeRule.onNodeWithText("Insert page break").performClick()
        assertTrue(events.containsAll(listOf("style:Heading 1", "align:center", "pageBreak")))

        composeRule.runOnIdle { showSheet = true }
        composeRule.onAllNodesWithText("Layout").onFirst().performClick()
        composeRule.onNodeWithText("Narrow").performClick()
        composeRule.onNodeWithText("Landscape").performClick()

        composeRule.onAllNodesWithText("Review").onFirst().performClick()
        composeRule.onNodeWithText("All Markup").performClick()
        composeRule.onNodeWithText("Word count").performClick()

        composeRule.runOnIdle { showSheet = true }
        composeRule.onAllNodesWithText("Export").onFirst().performScrollTo().performClick()
        composeRule.onAllNodes(hasScrollToNodeAction()).onFirst().performScrollToNode(hasText("Save DOCX"))
        composeRule.onNodeWithText("Save DOCX").performClick()

        assertTrue(events.containsAll(listOf("margins:narrow", "orient:landscape", "markup:allMarkup", "wordCount", "saveAs:docx")))
    }

    @Test
    fun wordCommentsAndCountDialogsWorkInteractively() {
        val actions = mutableListOf<String>()
        var showComments by mutableStateOf(true)
        var includeBoxes by mutableStateOf(false)

        composeRule.setContent {
            DocoraTheme {
                if (showComments) {
                    WordCommentsDialog(
                        comments = listOf(
                            WordCommentItem(
                                id = 7,
                                author = "Ada Lovelace",
                                initials = "AL",
                                date = "Today",
                                resolved = false,
                                text = "Check margin alignment"
                            )
                        ),
                        onAddComment = { actions += "add:$it" },
                        onReplyComment = { id, text -> actions += "reply:$id:$text" },
                        onResolveComment = { id, res -> actions += "resolve:$id:$res" },
                        onDeleteComment = { actions += "delete:$it" },
                        onDismiss = { showComments = false }
                    )
                } else {
                    WordCountDialog(
                        wordCount = WordWordCount(
                            pages = 3,
                            words = 420,
                            characters = 2100,
                            charactersWithSpaces = 2500,
                            paragraphs = 18,
                            lines = 45,
                            includeTextBoxes = includeBoxes
                        ),
                        onToggleIncludeTextBoxes = {
                            includeBoxes = it
                            actions += "boxes:$it"
                        },
                        onDismiss = { actions += "closeCount" }
                    )
                }
            }
        }

        composeRule.onNodeWithText("Comments (1)").assertIsDisplayed()
        composeRule.onNodeWithText("Check margin alignment").assertIsDisplayed()
        composeRule.onNodeWithText("Add comment at caret").performTextInput("Looks good")
        composeRule.onNodeWithText("Post").performClick()
        composeRule.onNodeWithContentDescription("Reply").performClick()
        composeRule.onNode(hasSetTextAction() and hasText("Reply")).performTextInput("Agreed")
        composeRule.onNodeWithText("Send").performClick()
        composeRule.onNodeWithContentDescription("Resolve").performClick()
        composeRule.onNodeWithText("Close").performClick()

        composeRule.onNodeWithText("Word count").assertIsDisplayed()
        composeRule.onNodeWithText("420").assertIsDisplayed()
        composeRule.onNode(isToggleable()).performClick()
        composeRule.onNodeWithText("Close").performClick()

        assertEquals(
            listOf("add:Looks good", "reply:7:Agreed", "resolve:7:true", "boxes:true", "closeCount"),
            actions
        )
    }

    @Test
    fun docoraSessionWordNewTypeFindAndExportRoundtrip() {
        val session = DocoraSession()
        val opened = JSONObject(session.wordNew("blank"))
        assertEquals("word", opened.getString("format"))
        assertTrue(opened.getInt("pages") >= 1)

        val afterTypeJson = session.wordTypeText("Hello Docora Word Engine")
        val afterTypeSel = parseWordSelectionState(afterTypeJson)
        assertTrue(afterTypeSel.collapsed)
        assertNotNull(afterTypeSel.focusRect)

        val fmt = parseWordFormatState(session.wordFormatState())
        assertTrue(fmt.align.isNotBlank())

        val selView = parseWordSelectionState(session.wordSelectionView())
        assertTrue(selView.collapsed)

        session.execute("edit.find", """{"text":"Docora","matchCase":false,"wholeWord":false}""")
        val findState = parseWordFindState(session.wordFindView())
        assertTrue(findState.count >= 1)

        val docxBytes = session.wordExportBytes("out.docx")
        assertTrue(docxBytes.size > 100)
        assertEquals('P'.code.toByte(), docxBytes[0])
        assertEquals('K'.code.toByte(), docxBytes[1])

        val context = ApplicationProvider.getApplicationContext<Context>()
        val txtFile = File(context.cacheDir, "word_smoke_test.txt")
        try {
            txtFile.writeText("Sample paragraph with Docora keyword inside.")
            val txtOpened = JSONObject(session.openWithPassword(txtFile.absolutePath, null))
            assertEquals("word", txtOpened.getString("format"))
            assertTrue(session.wordPlainText().contains("Docora keyword"))
        } finally {
            txtFile.delete()
        }
    }
}
