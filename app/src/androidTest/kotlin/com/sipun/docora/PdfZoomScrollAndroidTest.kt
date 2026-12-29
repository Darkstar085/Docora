package com.sipun.docora

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.model.PdfPageSize
import com.sipun.docora.model.PdfToolMode
import com.sipun.docora.ui.screens.ContinuousPageReader
import com.sipun.docora.ui.screens.WordFindState
import com.sipun.docora.ui.screens.WordSelectionState
import com.sipun.docora.ui.theme.DocoraTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PdfZoomScrollAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun fakePageBitmap(pageIndex: Int): Bitmap {
        val color = if (pageIndex % 2 == 0) Color.WHITE else Color.LTGRAY
        return Bitmap.createBitmap(400, 600, Bitmap.Config.ARGB_8888).apply {
            eraseColor(color)
        }
    }

    @Test
    fun zoomedReaderScrollsToNextAndPreviousPages() {
        lateinit var listState: LazyListState
        val renderedScales = mutableListOf<Float>()

        composeRule.setContent {
            listState = rememberLazyListState()
            DocoraTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    ContinuousPageReader(
                        pageCount = 5,
                        renderVersion = 1,
                        listState = listState,
                        renderPage = { pageIndex, scale ->
                            renderedScales += scale
                            fakePageBitmap(pageIndex)
                        },
                        isWord = false,
                        wordEditMode = false,
                        wordSelectionState = WordSelectionState(),
                        wordFindState = WordFindState(),
                        onWordTapPage = { _, _, _ -> },
                        onWordDoubleTapPage = { _, _, _ -> },
                        onWordLongPressPage = { _, _, _ -> },
                        onWordDragSelectionHandle = { _, _, _, _ -> },
                        pdfToolMode = PdfToolMode.NONE,
                        pageSizes = List(5) { PdfPageSize(612f, 792f, 0) },
                        pdfParagraphs = emptyMap(),
                        drawColorHex = "#E53935",
                        drawWidthPt = 2f,
                        inkStrokesByPage = emptyMap(),
                        onToggleChrome = {},
                        onTapPageInEdit = { _, _, _ -> },
                        onTapPageInComment = { _, _, _ -> },
                        onSelectDrag = { _, _, _, _, _ -> null },
                        onCommitSelection = { _, _, _ -> },
                        onAddInkStroke = { _, _ -> }
                    )
                }
            }
        }

        composeRule.waitForIdle()
        assertEquals(0, listState.firstVisibleItemIndex)

        val root = composeRule.onRoot()
        root.performTouchInput { doubleClick(center) }
        composeRule.waitForIdle()

        repeat(6) {
            root.performTouchInput {
                swipeUp(startY = bottom * 0.85f, endY = top + height * 0.1f, durationMillis = 150)
            }
            composeRule.waitForIdle()
        }

        assertTrue(
            "Expected zoomed reader to scroll past page 1, was index=${listState.firstVisibleItemIndex}, offset=${listState.firstVisibleItemScrollOffset}",
            listState.firstVisibleItemIndex >= 1
        )

        val maxAfterScrollDown = listState.firstVisibleItemIndex
        repeat(6) {
            root.performTouchInput {
                swipeDown(startY = top + height * 0.15f, endY = bottom * 0.9f, durationMillis = 150)
            }
            composeRule.waitForIdle()
        }

        assertTrue(
            "Expected zoomed reader to scroll back toward page 1 (was $maxAfterScrollDown, now index=${listState.firstVisibleItemIndex}, offset=${listState.firstVisibleItemScrollOffset})",
            listState.firstVisibleItemIndex < maxAfterScrollDown
        )

        assertTrue(
            "Expected render scales to be capped at 3.0f, got $renderedScales",
            renderedScales.all { it <= 3.0f }
        )
    }
}
