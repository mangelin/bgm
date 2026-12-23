package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LocationFormRulesTest {
    @Test
    fun requiresNonBlankLocationName() {
        assertTrue(isValidLocationName("Home"))
        assertTrue(isValidLocationName(" Home "))
        assertFalse(isValidLocationName(""))
        assertFalse(isValidLocationName("   "))
    }
}
