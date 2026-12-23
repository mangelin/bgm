package com.bgm.personal.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DatePickerFieldTest {
    @Test
    fun datePickerConversionKeepsIsoDateInUtc() {
        val millis = pickerMillisForDate("2026-03-08")

        assertEquals("2026-03-08", dateFromPickerMillis(requireNotNull(millis)))
    }

    @Test
    fun emptyOrInvalidDateHasNoInitialSelection() {
        assertNull(pickerMillisForDate(""))
        assertNull(pickerMillisForDate("not-a-date"))
    }
}
