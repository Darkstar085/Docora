package com.sipun.docora

import org.junit.Assert.assertEquals
import org.junit.Test

class CellReferenceTest {
    @Test
    fun convertsColumnIndexesToSpreadsheetLabels() {
        assertEquals("A1", cellReference(0, 0))
        assertEquals("Z1", cellReference(0, 25))
        assertEquals("AA1", cellReference(0, 26))
        assertEquals("AZ4", cellReference(3, 51))
        assertEquals("AAA31", cellReference(30, 702))
    }
}
