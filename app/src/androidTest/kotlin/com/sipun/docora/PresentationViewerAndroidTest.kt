package com.sipun.docora

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.os.ParcelFileDescriptor
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sipun.docora.data.DocoraRepository
import com.sipun.docora.data.PptxBlock
import com.sipun.docora.data.PptxSlideDetail
import com.sipun.docora.data.PptxTextRun
import com.sipun.docora.ui.screens.PresentationBottomDock
import com.sipun.docora.ui.screens.PresentationFullscreenOverlay
import com.sipun.docora.ui.screens.PresentationRichSlideReader
import com.sipun.docora.ui.screens.PresentationToolsBottomSheet
import com.sipun.docora.ui.theme.DocoraTheme
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PresentationViewerAndroidTest {

    @get:Rule
    val composeRule = createComposeRule()

    private fun sampleSlides(): List<PptxSlideDetail> = listOf(
        PptxSlideDetail(
            title = "Quarterly Review",
            subtitle = "Mobile Office Suite",
            layoutName = "Title & Content",
            speakerNotes = "Highlight latency improvements",
            blocks = listOf(
                PptxBlock.Paragraph(
                    runs = listOf(PptxTextRun("Zero-jank scrolling", bold = true)),
                    isBullet = true
                ),
                PptxBlock.Table(
                    rows = listOf(
                        listOf("Metric", "Target"),
                        listOf("FPS", "60")
                    )
                ),
                PptxBlock.Shape(
                    presetName = "roundRect",
                    text = "Key Takeaway Box"
                )
            ),
            flatParagraphs = listOf("Zero-jank scrolling", "Metric | Target", "FPS | 60", "Key Takeaway Box"),
            searchText = "Quarterly Review\nMobile Office Suite\nZero-jank scrolling"
        ),
        PptxSlideDetail(
            title = "Next Milestones",
            subtitle = "Release Plan",
            blocks = listOf(
                PptxBlock.Paragraph(
                    runs = listOf(PptxTextRun("Ship parity suite")),
                    isNumbered = true,
                    numberIndex = 1
                )
            ),
            flatParagraphs = listOf("Ship parity suite"),
            searchText = "Next Milestones\nRelease Plan\nShip parity suite"
        )
    )

    @Test
    fun richSlideReaderDisplaysBlocksTablesShapesAndSpeakerNotes() {
        composeRule.setContent {
            DocoraTheme {
                PresentationRichSlideReader(
                    slides = sampleSlides(),
                    listState = rememberLazyListState()
                )
            }
        }

        composeRule.onNodeWithText("Slide 1").assertIsDisplayed()
        composeRule.onNodeWithText("Title & Content").assertIsDisplayed()
        composeRule.onNodeWithText("Quarterly Review").assertIsDisplayed()
        composeRule.onNodeWithText("Mobile Office Suite").assertIsDisplayed()
        composeRule.onNodeWithText("Zero-jank scrolling").assertIsDisplayed()
        composeRule.onNodeWithText("Metric").assertIsDisplayed()
        composeRule.onNodeWithText("Key Takeaway Box").assertIsDisplayed()

        composeRule.onNodeWithText("Notes").performClick()
        composeRule.onNodeWithText("Speaker Notes").assertIsDisplayed()
        composeRule.onNodeWithText("Highlight latency improvements").assertIsDisplayed()
    }

    @Test
    fun fullscreenOverlayNavigatesSlidesTogglesNotesAndExits() {
        var dismissed = false
        composeRule.setContent {
            DocoraTheme {
                PresentationFullscreenOverlay(
                    slides = sampleSlides(),
                    initialSlideIndex = 0,
                    onDismiss = { dismissed = true }
                )
            }
        }

        composeRule.onNodeWithText("Quarterly Review").assertIsDisplayed()
        composeRule.onNodeWithText("Notes").performClick()
        composeRule.onNodeWithText("Highlight latency improvements").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Next slide").performClick()
        composeRule.onNodeWithText("Next Milestones").assertIsDisplayed()

        composeRule.onNodeWithContentDescription("Previous slide").performClick()
        composeRule.onNodeWithText("Quarterly Review").assertIsDisplayed()

        composeRule.onNodeWithText("Exit").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun bottomDockAndToolsBottomSheetTriggerCallbacks() {
        val events = mutableListOf<String>()
        var showTools by mutableStateOf(false)

        composeRule.setContent {
            DocoraTheme {
                PresentationBottomDock(
                    busy = false,
                    notesVisible = false,
                    isSpeaking = false,
                    onPresent = { events += "present" },
                    onSlides = { events += "slides" },
                    onToggleNotes = { events += "notes" },
                    onToggleReadAloud = { events += "readAloud" },
                    onMore = {
                        events += "more"
                        showTools = true
                    }
                )
                if (showTools) {
                    PresentationToolsBottomSheet(
                        slides = sampleSlides(),
                        currentSlideIndex = 0,
                        isSpeaking = false,
                        onDismiss = { showTools = false },
                        onJumpToSlide = { events += "jump:$it" },
                        onStartPresent = { events += "startPresent" },
                        onSearchInDeck = { events += "search" },
                        onToggleReadAloud = { events += "sheetReadAloud" },
                        onExportPdf = { events += "exportPdf" },
                        onSaveCopyPptx = { events += "saveCopy" },
                        onShare = { events += "share" },
                        onRefresh = { events += "refresh" }
                    )
                }
            }
        }

        listOf("Present", "Slides", "Notes", "Read Aloud", "More").forEach { label ->
            composeRule.onNodeWithText(label).performClick()
        }

        composeRule.onNodeWithText("Presentation Tools").assertIsDisplayed()
        composeRule.onNodeWithText("Slide Overview (2)").assertIsDisplayed()
        composeRule.onNodeWithText("All (1)").performClick()
        composeRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasText("Export as PDF"))
        composeRule.onNodeWithText("Export as PDF").performClick()

        assertEquals(
            listOf("present", "slides", "notes", "readAloud", "more", "exportPdf"),
            events
        )
    }

    @Test
    fun repositoryParsesPptxAndExportsValidPdfVerifiedByPdfRenderer() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pptxFile = File(context.cacheDir, "presentation_smoke_test.pptx")
        val pdfFile = File(context.cacheDir, "presentation_smoke_out.pdf")
        try {
            writeSamplePptx(pptxFile)
            val slides = DocoraRepository.parsePresentationSlides(pptxFile)
            assertEquals(2, slides.size)
            assertEquals("Quarterly Review", slides[0].title)
            assertEquals("Speaker note one", slides[0].speakerNotes)
            assertTrue(slides[0].blocks.any { it is PptxBlock.Table })
            assertTrue(slides[0].blocks.any { it is PptxBlock.Shape })
            assertEquals("Next Milestones", slides[1].title)

            val repo = DocoraRepository(context)
            FileOutputStream(pdfFile).use { out ->
                repo.exportPresentationToPdf(slides, out)
            }
            assertTrue(pdfFile.length() > 500L)

            ParcelFileDescriptor.open(pdfFile, ParcelFileDescriptor.MODE_READ_ONLY).use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    assertEquals(2, renderer.pageCount)
                    renderer.openPage(0).use { page ->
                        assertTrue(page.width > 0)
                        assertTrue(page.height > 0)
                        val bitmap = Bitmap.createBitmap(page.width, page.height, Bitmap.Config.ARGB_8888)
                        bitmap.eraseColor(Color.WHITE)
                        page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        var nonWhitePixels = 0
                        for (y in 0 until bitmap.height step 4) {
                            for (x in 0 until bitmap.width step 4) {
                                if (bitmap.getPixel(x, y) != Color.WHITE) {
                                    nonWhitePixels++
                                }
                            }
                        }
                        bitmap.recycle()
                        assertTrue("Expected rendered PDF page to contain drawn content", nonWhitePixels > 20)
                    }
                }
            }
        } finally {
            pptxFile.delete()
            pdfFile.delete()
        }
    }

    private fun writeSamplePptx(target: File) {
        val entries = listOf(
            "ppt/presentation.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:presentation xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
                                xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <p:sldIdLst>
                    <p:sldId id="256" r:id="rId1"/>
                    <p:sldId id="257" r:id="rId2"/>
                  </p:sldIdLst>
                  <p:sldSz cx="12192000" cy="6858000"/>
                </p:presentation>
            """.trimIndent(),
            "ppt/_rels/presentation.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide1.xml"/>
                  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide2.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/slides/slide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld><p:spTree>
                    <p:sp>
                      <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                      <p:txBody><a:p><a:r><a:t>Quarterly Review</a:t></a:r></a:p></p:txBody>
                    </p:sp>
                    <p:sp>
                      <p:nvSpPr><p:cNvPr id="2" name="Shape"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
                      <p:spPr><a:prstGeom prst="roundRect"/><a:solidFill><a:srgbClr val="7050B8"/></a:solidFill></p:spPr>
                      <p:txBody><a:p><a:r><a:t>Highlight Shape</a:t></a:r></a:p></p:txBody>
                    </p:sp>
                    <p:graphicFrame>
                      <a:graphic><a:graphicData><a:tbl>
                        <a:tr><a:tc><a:txBody><a:p><a:r><a:t>Metric</a:t></a:r></a:p></a:txBody></a:tc></a:tr>
                        <a:tr><a:tc><a:txBody><a:p><a:r><a:t>60 FPS</a:t></a:r></a:p></a:txBody></a:tc></a:tr>
                      </a:tbl></a:graphicData></a:graphic>
                    </p:graphicFrame>
                  </p:spTree></p:cSld>
                </p:sld>
            """.trimIndent(),
            "ppt/slides/_rels/slide1.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/notesSlide" Target="../notesSlides/notesSlide1.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/notesSlides/notesSlide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:notes xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                         xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld><p:spTree>
                    <p:sp>
                      <p:nvSpPr><p:cNvPr id="2" name="Notes"/><p:cNvSpPr/><p:nvPr><p:ph type="body"/></p:nvPr></p:nvSpPr>
                      <p:txBody><a:p><a:r><a:t>Speaker note one</a:t></a:r></a:p></p:txBody>
                    </p:sp>
                  </p:spTree></p:cSld>
                </p:notes>
            """.trimIndent(),
            "ppt/slides/slide2.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld><p:spTree>
                    <p:sp>
                      <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                      <p:txBody><a:p><a:r><a:t>Next Milestones</a:t></a:r></a:p></p:txBody>
                    </p:sp>
                  </p:spTree></p:cSld>
                </p:sld>
            """.trimIndent()
        )
        ZipOutputStream(FileOutputStream(target)).use { zip ->
            entries.forEach { (name, xml) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(xml.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
    }
}
