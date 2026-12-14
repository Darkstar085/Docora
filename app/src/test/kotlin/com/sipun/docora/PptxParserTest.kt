package com.sipun.docora

import com.sipun.docora.data.DocoraRepository
import com.sipun.docora.data.PptxBlock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.io.FileOutputStream
import java.util.zip.ZipEntry
import java.util.zip.ZipException
import java.util.zip.ZipOutputStream

class PptxParserTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun ordersSlidesFromPresentationRelsAndParsesSlideDimensions() {
        val file = createPptx(
            "ppt/presentation.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:presentation xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
                                xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <p:sldIdLst>
                    <p:sldId id="256" r:id="rId3"/>
                    <p:sldId id="257" r:id="rId1"/>
                    <p:sldId id="258" r:id="rId2"/>
                  </p:sldIdLst>
                  <p:sldSz cx="12192000" cy="6858000"/>
                </p:presentation>
            """.trimIndent(),
            "ppt/_rels/presentation.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide1.xml"/>
                  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide2.xml"/>
                  <Relationship Id="rId3" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="slides/slide3.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/slides/slide1.xml" to simpleTitleSlide("Second"),
            "ppt/slides/slide2.xml" to simpleTitleSlide("Third"),
            "ppt/slides/slide3.xml" to simpleTitleSlide("First")
        )

        val slides = DocoraRepository.parsePresentationSlides(file)
        assertEquals(listOf("First", "Second", "Third"), slides.map { it.title })
        assertEquals(960f, slides[0].slideWidthPt, 0.01f)
        assertEquals(540f, slides[0].slideHeightPt, 0.01f)
    }

    @Test
    fun parsesTitleSubtitleRunsBulletsAndNumbering() {
        val file = createPptx(
            "ppt/presentation.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:presentation xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
                                xmlns:r="http://schemas.openxmlformats.org/officeDocument/2006/relationships">
                  <p:sldIdLst>
                    <p:sldId id="256" r:id="rId1"/>
                  </p:sldIdLst>
                  <p:sldSz cx="9144000" cy="6858000"/>
                </p:presentation>
            """.trimIndent(),
            "ppt/_rels/presentation.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slide" Target="/ppt/slides/slide1.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/slides/slide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld>
                    <p:spTree>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="ctrTitle"/></p:nvPr></p:nvSpPr>
                        <p:txBody>
                          <a:p><a:r><a:t>Q4 Roadmap</a:t></a:r></a:p>
                        </p:txBody>
                      </p:sp>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="2" name="Subtitle"/><p:cNvSpPr/><p:nvPr><p:ph type="subTitle"/></p:nvPr></p:nvSpPr>
                        <p:txBody>
                          <a:p><a:r><a:t>Engineering Review</a:t></a:r></a:p>
                        </p:txBody>
                      </p:sp>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="3" name="Content"/><p:cNvSpPr/><p:nvPr><p:ph type="body"/></p:nvPr></p:nvSpPr>
                        <p:txBody>
                          <a:p>
                            <a:pPr lvl="0" algn="ctr"><a:buNone/></a:pPr>
                            <a:r>
                              <a:rPr b="1" i="1" sz="2400"><a:solidFill><a:srgbClr val="7050B8"/></a:solidFill></a:rPr>
                              <a:t>Key Highlights</a:t>
                            </a:r>
                          </a:p>
                          <a:p>
                            <a:pPr lvl="1"><a:buChar char="▸"/></a:pPr>
                            <a:r><a:t>Faster startup</a:t></a:r>
                          </a:p>
                          <a:p>
                            <a:pPr lvl="0"><a:buAutoNum type="arabicPeriod" startAt="3"/></a:pPr>
                            <a:r><a:t>Step three</a:t></a:r>
                          </a:p>
                          <a:p>
                            <a:pPr lvl="0"><a:buAutoNum type="arabicPeriod"/></a:pPr>
                            <a:r><a:t>Step four</a:t></a:r>
                          </a:p>
                        </p:txBody>
                      </p:sp>
                    </p:spTree>
                  </p:cSld>
                </p:sld>
            """.trimIndent()
        )

        val slide = DocoraRepository.parsePresentationSlides(file).single()
        assertEquals(720f, slide.slideWidthPt, 0.01f)
        assertEquals(540f, slide.slideHeightPt, 0.01f)
        assertEquals("Q4 Roadmap", slide.title)
        assertEquals("Engineering Review", slide.subtitle)

        val paragraphs = slide.blocks.filterIsInstance<PptxBlock.Paragraph>()
        assertEquals(4, paragraphs.size)

        val heading = paragraphs[0]
        assertFalse(heading.isBullet)
        assertFalse(heading.isNumbered)
        assertEquals("center", heading.alignment)
        assertEquals(0, heading.level)
        val run = heading.runs.single()
        assertTrue(run.bold)
        assertTrue(run.italic)
        assertEquals(24f, run.fontSizePt ?: 0f, 0.01f)
        assertEquals("#7050B8", run.colorHex)

        val bullet = paragraphs[1]
        assertTrue(bullet.isBullet)
        assertEquals("▸", bullet.bulletChar)
        assertEquals(1, bullet.level)

        val num1 = paragraphs[2]
        assertTrue(num1.isNumbered)
        assertEquals(3, num1.numberIndex)

        val num2 = paragraphs[3]
        assertTrue(num2.isNumbered)
        assertEquals(4, num2.numberIndex)
    }

    @Test
    fun parsesTablesAndPresetShapes() {
        val file = createPptx(
            "ppt/slides/slide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld>
                    <p:spTree>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                        <p:txBody><a:p><a:r><a:t>Metrics</a:t></a:r></a:p></p:txBody>
                      </p:sp>
                      <p:graphicFrame>
                        <a:graphic>
                          <a:graphicData>
                            <a:tbl>
                              <a:tr>
                                <a:tc><a:txBody><a:p><a:r><a:t>Quarter</a:t></a:r></a:p></a:txBody></a:tc>
                                <a:tc><a:txBody><a:p><a:r><a:t>Users</a:t></a:r></a:p></a:txBody></a:tc>
                              </a:tr>
                              <a:tr>
                                <a:tc><a:txBody><a:p><a:r><a:t>Q1</a:t></a:r></a:p></a:txBody></a:tc>
                                <a:tc><a:txBody><a:p><a:r><a:t>12,500</a:t></a:r></a:p></a:txBody></a:tc>
                              </a:tr>
                            </a:tbl>
                          </a:graphicData>
                        </a:graphic>
                      </p:graphicFrame>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="2" name="Callout"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>
                        <p:spPr>
                          <a:prstGeom prst="roundRect"/>
                          <a:solidFill><a:srgbClr val="E9DFFA"/></a:solidFill>
                        </p:spPr>
                        <p:txBody><a:p><a:r><a:t>Target exceeded</a:t></a:r></a:p></p:txBody>
                      </p:sp>
                    </p:spTree>
                  </p:cSld>
                </p:sld>
            """.trimIndent()
        )

        val slide = DocoraRepository.parsePresentationSlides(file).single()
        assertEquals("Metrics", slide.title)
        assertEquals(2, slide.blocks.size)

        val table = slide.blocks[0] as PptxBlock.Table
        assertEquals(listOf(listOf("Quarter", "Users"), listOf("Q1", "12,500")), table.rows)

        val shape = slide.blocks[1] as PptxBlock.Shape
        assertEquals("roundRect", shape.presetName)
        assertEquals("Target exceeded", shape.text)
        assertEquals("#E9DFFA", shape.fillColorHex)
        assertTrue(slide.flatParagraphs.contains("Quarter | Users"))
        assertTrue(slide.flatParagraphs.contains("Target exceeded"))
        assertTrue(slide.searchText.contains("12,500"))
    }

    @Test
    fun parsesLayoutBackgroundAndSpeakerNotesExcludingSlideNumber() {
        val file = createPptx(
            "ppt/slides/slide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                       xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld>
                    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="1E2229"/></a:solidFill></p:bgPr></p:bg>
                    <p:spTree>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                        <p:txBody><a:p><a:r><a:t>Dark Theme Slide</a:t></a:r></a:p></p:txBody>
                      </p:sp>
                    </p:spTree>
                  </p:cSld>
                </p:sld>
            """.trimIndent(),
            "ppt/slides/_rels/slide1.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout1.xml"/>
                  <Relationship Id="rId2" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/notesSlide" Target="../notesSlides/notesSlide1.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/slideLayouts/slideLayout1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                             xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
                             type="obj">
                  <p:cSld name="Title and Content">
                    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="FBF8FF"/></a:solidFill></p:bgPr></p:bg>
                  </p:cSld>
                </p:sldLayout>
            """.trimIndent(),
            "ppt/notesSlides/notesSlide1.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:notes xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                         xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
                  <p:cSld>
                    <p:spTree>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="1" name="Notes"/><p:cNvSpPr/><p:nvPr><p:ph type="body"/></p:nvPr></p:nvSpPr>
                        <p:txBody>
                          <a:p><a:r><a:t>Mention Q4 launch timeline.</a:t></a:r></a:p>
                          <a:p><a:r><a:t>Pause for questions.</a:t></a:r></a:p>
                        </p:txBody>
                      </p:sp>
                      <p:sp>
                        <p:nvSpPr><p:cNvPr id="2" name="Slide Num"/><p:cNvSpPr/><p:nvPr><p:ph type="sldNum"/></p:nvPr></p:nvSpPr>
                        <p:txBody><a:p><a:r><a:t>1</a:t></a:r></a:p></p:txBody>
                      </p:sp>
                    </p:spTree>
                  </p:cSld>
                </p:notes>
            """.trimIndent()
        )

        val slide = DocoraRepository.parsePresentationSlides(file).single()
        assertEquals("Title and Content", slide.layoutName)
        assertEquals("#1E2229", slide.backgroundColorHex)
        assertEquals("Mention Q4 launch timeline.\nPause for questions.", slide.speakerNotes)
        assertFalse(slide.speakerNotes.contains("\n1"))
        assertTrue(slide.searchText.contains("Mention Q4 launch timeline."))
    }

    @Test
    fun fallsBackToNumericSlideOrderAndLayoutBackgroundWhenSlideBgAbsent() {
        val file = createPptx(
            "ppt/slides/slide2.xml" to simpleTitleSlide("Slide Two"),
            "ppt/slides/slide1.xml" to simpleTitleSlide("Slide One"),
            "ppt/slides/_rels/slide1.xml.rels" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships">
                  <Relationship Id="rId1" Type="http://schemas.openxmlformats.org/officeDocument/2006/relationships/slideLayout" Target="../slideLayouts/slideLayout2.xml"/>
                </Relationships>
            """.trimIndent(),
            "ppt/slideLayouts/slideLayout2.xml" to """
                <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
                <p:sldLayout xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
                             xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main"
                             type="secHdr">
                  <p:cSld>
                    <p:bg><p:bgPr><a:solidFill><a:srgbClr val="F4EFFC"/></a:solidFill></p:bgPr></p:bg>
                  </p:cSld>
                </p:sldLayout>
            """.trimIndent()
        )

        val slides = DocoraRepository.parsePresentationSlides(file)
        assertEquals(listOf("Slide One", "Slide Two"), slides.map { it.title })
        assertEquals("Section Header", slides[0].layoutName)
        assertEquals("#F4EFFC", slides[0].backgroundColorHex)
        assertNull(slides[1].backgroundColorHex)
    }

    @Test
    fun throwsForEmptyOrCorruptPptx() {
        val emptyPptx = createPptx(
            "[Content_Types].xml" to "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\"/>"
        )
        assertThrows(IllegalStateException::class.java) {
            DocoraRepository.parsePresentationSlides(emptyPptx)
        }

        val corrupt = tempFolder.newFile("corrupt.pptx").apply {
            writeText("not a zip archive")
        }
        assertThrows(ZipException::class.java) {
            DocoraRepository.parsePresentationSlides(corrupt)
        }
    }

    private fun simpleTitleSlide(title: String): String = """
        <?xml version="1.0" encoding="UTF-8" standalone="yes"?>
        <p:sld xmlns:a="http://schemas.openxmlformats.org/drawingml/2006/main"
               xmlns:p="http://schemas.openxmlformats.org/presentationml/2006/main">
          <p:cSld>
            <p:spTree>
              <p:sp>
                <p:nvSpPr><p:cNvPr id="1" name="Title"/><p:cNvSpPr/><p:nvPr><p:ph type="title"/></p:nvPr></p:nvSpPr>
                <p:txBody><a:p><a:r><a:t>$title</a:t></a:r></a:p></p:txBody>
              </p:sp>
            </p:spTree>
          </p:cSld>
        </p:sld>
    """.trimIndent()

    private fun createPptx(vararg entries: Pair<String, String>): File {
        val file = tempFolder.newFile("deck_${System.nanoTime()}.pptx")
        ZipOutputStream(FileOutputStream(file)).use { zip ->
            entries.forEach { (name, content) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(content.toByteArray(Charsets.UTF_8))
                zip.closeEntry()
            }
        }
        return file
    }
}
