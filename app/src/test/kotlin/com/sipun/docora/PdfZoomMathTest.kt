package com.sipun.docora

import com.sipun.docora.ui.screens.MAX_PDF_BITMAP_EDGE
import com.sipun.docora.ui.screens.MAX_PDF_BITMAP_PIXELS
import com.sipun.docora.ui.screens.MAX_PDF_RENDER_SCALE
import com.sipun.docora.ui.screens.clampPdfPan
import com.sipun.docora.ui.screens.clampRenderScaleForPage
import com.sipun.docora.ui.screens.consumePanTowardZero
import com.sipun.docora.ui.screens.shouldRerenderPage
import com.sipun.docora.ui.screens.targetRenderScaleForZoom
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PdfZoomMathTest {

    @Test
    fun clampPdfPanResetsAtOrBelowThreshold() {
        assertEquals(0f to 0f, clampPdfPan(120f, -80f, 1.0f, 1000, 2000))
        assertEquals(0f to 0f, clampPdfPan(120f, -80f, 1.02f, 1000, 2000))
    }

    @Test
    fun clampPdfPanClampsToViewportHalfOverflowWhenZoomed() {
        val (x1, y1) = clampPdfPan(900f, -1500f, 2f, 1000, 2000)
        assertEquals(500f, x1, 0.001f)
        assertEquals(-1000f, y1, 0.001f)

        val (x2, y2) = clampPdfPan(-900f, 1500f, 2f, 1000, 2000)
        assertEquals(-500f, x2, 0.001f)
        assertEquals(1000f, y2, 0.001f)
    }

    @Test
    fun targetRenderScaleCapsAtMaxScale() {
        assertEquals(1.5f, targetRenderScaleForZoom(0.8f), 0.001f)
        assertEquals(1.5f, targetRenderScaleForZoom(1.0f), 0.001f)
        assertEquals(2.25f, targetRenderScaleForZoom(1.5f), 0.001f)
        assertEquals(MAX_PDF_RENDER_SCALE, targetRenderScaleForZoom(3.0f), 0.001f)
        assertEquals(MAX_PDF_RENDER_SCALE, targetRenderScaleForZoom(4.0f), 0.001f)
    }

    @Test
    fun shouldRerenderPageRespectsVersionAndScaleDelta() {
        assertTrue(shouldRerenderPage(1, 1.5f, 2, 1.5f))
        assertTrue(shouldRerenderPage(1, 1.5f, 1, 2.0f))
        assertFalse(shouldRerenderPage(1, 1.5f, 1, 1.7f))
        assertFalse(shouldRerenderPage(1, 1.5f, 1, 1.5f))
    }

    @Test
    fun consumePanTowardZeroReclaimsMarginBeforeScrollingList() {
        val (pan1, rem1) = consumePanTowardZero(dy = -120f, panY = 50f)
        assertEquals(0f, pan1, 0.001f)
        assertEquals(-70f, rem1, 0.001f)

        val (pan2, rem2) = consumePanTowardZero(dy = 120f, panY = -50f)
        assertEquals(0f, pan2, 0.001f)
        assertEquals(70f, rem2, 0.001f)

        val (pan3, rem3) = consumePanTowardZero(dy = -30f, panY = 50f)
        assertEquals(20f, pan3, 0.001f)
        assertEquals(0f, rem3, 0.001f)

        val (pan4, rem4) = consumePanTowardZero(dy = -80f, panY = 0f)
        assertEquals(0f, pan4, 0.001f)
        assertEquals(-80f, rem4, 0.001f)
    }

    @Test
    fun clampRenderScaleForPageKeepsLargePagesUnderCanvasLimit() {
        assertEquals(3.0f, clampRenderScaleForPage(3.0f, 612f, 792f), 0.001f)

        val giantScale = clampRenderScaleForPage(3.0f, 1800f, 2500f)
        assertTrue(giantScale < 3.0f)
        assertTrue(1800f * giantScale <= MAX_PDF_BITMAP_EDGE + 0.5f)
        assertTrue(2500f * giantScale <= MAX_PDF_BITMAP_EDGE + 0.5f)
        assertTrue((1800f * giantScale) * (2500f * giantScale) <= MAX_PDF_BITMAP_PIXELS + 100f)

        val ultraWideScale = clampRenderScaleForPage(3.0f, 4000f, 400f)
        assertTrue(4000f * ultraWideScale <= MAX_PDF_BITMAP_EDGE + 0.5f)
    }
}
