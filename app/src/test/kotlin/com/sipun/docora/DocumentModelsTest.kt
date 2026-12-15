package com.sipun.docora

import com.sipun.docora.model.DeviceDocument
import com.sipun.docora.model.DocCategory
import com.sipun.docora.model.FileViewMode
import com.sipun.docora.model.RecentGroup
import com.sipun.docora.model.SortOption
import com.sipun.docora.model.SupportedFormatsSpec
import com.sipun.docora.model.filterAndSortDocuments
import com.sipun.docora.model.formatFileSize
import com.sipun.docora.model.recentGroupFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class DocumentModelsTest {

    @Test
    fun mapsSupportedExtensionsToCategories() {
        assertEquals(DocCategory.PDF, DocCategory.fromExtension("pdf"))
        assertEquals(DocCategory.PDF, DocCategory.fromExtension("PDF"))
        assertEquals(DocCategory.WORD, DocCategory.fromExtension("docx"))
        assertEquals(DocCategory.WORD, DocCategory.fromExtension("odt"))
        assertEquals(DocCategory.SPREADSHEET, DocCategory.fromExtension("xlsx"))
        assertEquals(DocCategory.SPREADSHEET, DocCategory.fromExtension("csv"))
        assertEquals(DocCategory.PRESENTATION, DocCategory.fromExtension("pptx"))
        assertEquals(DocCategory.TEXT, DocCategory.fromExtension("txt"))
        assertEquals(DocCategory.TEXT, DocCategory.fromExtension("md"))
        assertNull(DocCategory.fromExtension("exe"))
        assertNull(DocCategory.fromExtension(""))
    }

    @Test
    fun advertisedFormatsAreAllSupported() {
        val advertised = SupportedFormatsSpec.formatRows
            .flatten()
            .map { it.lowercase(Locale.ROOT) }
        assertTrue(advertised.isNotEmpty())
        advertised.forEach { ext ->
            assertTrue("Missing extension $ext", ext in SupportedFormatsSpec.supportedExtensions)
            assertNotNull("Missing category for $ext", DocCategory.fromExtension(ext))
        }
    }

    @Test
    fun formatsFileSizesReadable() {
        assertEquals("0 B", formatFileSize(0L))
        assertEquals("1 KB", formatFileSize(512L))
        assertEquals("2 KB", formatFileSize(2048L))
        assertEquals("1.5 MB", formatFileSize(1536L * 1024L))
        assertEquals("1.00 GB", formatFileSize(1024L * 1024L * 1024L))
    }

    @Test
    fun groupsRecentTimestampsByTodayYesterdayEarlier() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 14, 15, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val todayEarlier = now - 2L * 60L * 60L * 1000L
        val yesterday = now - 24L * 60L * 60L * 1000L
        val threeDaysAgo = now - 72L * 60L * 60L * 1000L

        assertEquals(RecentGroup.TODAY, recentGroupFor(todayEarlier, now))
        assertEquals(RecentGroup.YESTERDAY, recentGroupFor(yesterday, now))
        assertEquals(RecentGroup.EARLIER, recentGroupFor(threeDaysAgo, now))
    }

    @Test
    fun filtersAndSortsDeviceDocuments() {
        val docs = listOf(
            doc("b_notes.docx", "docx", DocCategory.WORD, 200L, 1000L),
            doc("a_budget.xlsx", "xlsx", DocCategory.SPREADSHEET, 500L, 3000L),
            doc("c_proposal.pdf", "pdf", DocCategory.PDF, 100L, 2000L)
        )

        assertEquals(
            listOf("a_budget.xlsx", "b_notes.docx", "c_proposal.pdf"),
            filterAndSortDocuments(docs, SortOption.NAME_ASC, null).map { it.name }
        )
        assertEquals(
            listOf("c_proposal.pdf", "b_notes.docx", "a_budget.xlsx"),
            filterAndSortDocuments(docs, SortOption.NAME_DESC, null).map { it.name }
        )
        assertEquals(
            listOf("a_budget.xlsx", "c_proposal.pdf", "b_notes.docx"),
            filterAndSortDocuments(docs, SortOption.DATE_NEWEST, null).map { it.name }
        )
        assertEquals(
            listOf("b_notes.docx", "c_proposal.pdf", "a_budget.xlsx"),
            filterAndSortDocuments(docs, SortOption.DATE_OLDEST, null).map { it.name }
        )
        assertEquals(
            listOf("a_budget.xlsx", "b_notes.docx", "c_proposal.pdf"),
            filterAndSortDocuments(docs, SortOption.SIZE_LARGEST, null).map { it.name }
        )
        assertEquals(
            listOf("c_proposal.pdf", "b_notes.docx", "a_budget.xlsx"),
            filterAndSortDocuments(docs, SortOption.SIZE_SMALLEST, null).map { it.name }
        )
        assertEquals(
            listOf("c_proposal.pdf", "b_notes.docx", "a_budget.xlsx"),
            filterAndSortDocuments(docs, SortOption.FILE_TYPE, null).map { it.name }
        )
        assertEquals(
            listOf("c_proposal.pdf"),
            filterAndSortDocuments(docs, SortOption.NAME_ASC, DocCategory.PDF).map { it.name }
        )
    }

    @Test
    fun fileViewModeIncludesFolders() {
        assertEquals(
            listOf(FileViewMode.LIST, FileViewMode.GRID, FileViewMode.FOLDERS),
            FileViewMode.entries
        )
    }

    private fun doc(
        name: String,
        ext: String,
        category: DocCategory,
        size: Long,
        modified: Long
    ) = DeviceDocument(
        id = name,
        uriString = "content://test/$name",
        name = name,
        extension = ext,
        category = category,
        sizeBytes = size,
        modifiedMillis = modified,
        sourceLabel = "Test",
        canModify = false
    )
}
