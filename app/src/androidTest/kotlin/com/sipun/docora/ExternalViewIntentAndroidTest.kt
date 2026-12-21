package com.sipun.docora

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ExternalViewIntentAndroidTest {

    @get:Rule
    val composeRule = createEmptyComposeRule()

    @Test
    fun manifestResolvesSupportedMimeTypesAndExtensions() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val pm = context.packageManager
        val pkg = context.packageName

        val mimeSamples = listOf(
            "application/pdf",
            "application/msword",
            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
            "application/vnd.oasis.opendocument.text",
            "application/rtf",
            "text/rtf",
            "text/plain",
            "text/markdown",
            "text/x-markdown",
            "application/vnd.ms-excel",
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
            "application/vnd.ms-excel.sheet.macroEnabled.12",
            "application/vnd.ms-excel.sheet.binary.macroEnabled.12",
            "application/vnd.oasis.opendocument.spreadsheet",
            "text/csv",
            "text/tab-separated-values",
            "application/vnd.openxmlformats-officedocument.presentationml.presentation"
        )
        mimeSamples.forEach { mime ->
            val contentIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse("content://com.example.files/sample"), mime)
            }
            val fileIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(Uri.parse("file:///storage/emulated/0/Download/sample"), mime)
            }
            assertTrue("content:// missing for $mime", resolvesToDocora(pm, pkg, contentIntent))
            assertTrue("file:// missing for $mime", resolvesToDocora(pm, pkg, fileIntent))
        }

        val octetExtensions = listOf("pdf", "docx", "xlsx", "xlsb", "md", "PPTX")
        octetExtensions.forEach { ext ->
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(
                    Uri.parse("content://com.example.files/sample.$ext"),
                    "application/octet-stream"
                )
            }
            assertTrue("octet-stream missing for .$ext", resolvesToDocora(pm, pkg, intent))
        }
    }

    @Test
    fun extractViewDocumentUriFiltersActionAndScheme() {
        val contentUri = Uri.parse("content://com.example.files/doc.pdf")
        val fileUri = Uri.parse("file:///sdcard/doc.pdf")
        val httpUri = Uri.parse("https://example.com/doc.pdf")

        assertEquals(contentUri, extractViewDocumentUri(Intent(Intent.ACTION_VIEW, contentUri)))
        assertEquals(fileUri, extractViewDocumentUri(Intent(Intent.ACTION_VIEW, fileUri)))
        assertNull(extractViewDocumentUri(Intent(Intent.ACTION_VIEW, httpUri)))
        assertNull(extractViewDocumentUri(Intent(Intent.ACTION_MAIN, contentUri)))
        assertNull(extractViewDocumentUri(Intent(Intent.ACTION_VIEW)))
        assertNull(extractViewDocumentUri(null))
    }

    @Test
    fun launchingWithActionViewOpensDocument() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val sampleFile = File(context.cacheDir, "external-open-test.txt").apply {
            writeText("Hello from external open intent.")
        }
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setClass(context, MainActivity::class.java)
                setDataAndType(Uri.fromFile(sampleFile), "text/plain")
            }
            ActivityScenario.launch<MainActivity>(intent).use {
                composeRule.waitUntil(timeoutMillis = 15_000) {
                    try {
                        composeRule.onNodeWithText("external-open-test.txt").assertIsDisplayed()
                        true
                    } catch (_: AssertionError) {
                        false
                    }
                }
            }
        } finally {
            sampleFile.delete()
        }
    }

    private fun resolvesToDocora(pm: PackageManager, pkg: String, intent: Intent): Boolean =
        pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
            .any { it.activityInfo.packageName == pkg }
}
