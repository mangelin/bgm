package com.bgm.personal.ui

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryFormRulesTest {
    @Test
    fun categorySlugNormalizesName() {
        assertEquals("family-games", categorySlug("  Family   Games! "))
    }

    @Test
    fun categoryFormAcceptsWebLimits() {
        assertTrue(isValidCategory("A".repeat(32), "A".repeat(512)))
    }

    @Test
    fun categoryFormRejectsBlankOrOverlongValues() {
        assertFalse(isValidCategory("", "Description"))
        assertFalse(isValidCategory("Name", " "))
        assertFalse(isValidCategory("A".repeat(33), "Description"))
        assertFalse(isValidCategory("Name", "A".repeat(513)))
    }
}
