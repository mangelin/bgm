package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PlayerFormRulesTest {
    @Test
    fun acceptsCompletePlayerWithValidEmailAndIsoBirthdate() {
        assertTrue(isValidPlayer("Ada", "Lovelace", "Ada", "ada@example.com", "1815-12-10", "F"))
    }

    @Test
    fun rejectsMissingOrInvalidRequiredPlayerFields() {
        assertFalse(isValidPlayer("", "Lovelace", "Ada", "ada@example.com", "1815-12-10", "F"))
        assertFalse(isValidPlayer("Ada", "Lovelace", "Ada", "not-an-email", "1815-12-10", "F"))
        assertFalse(isValidPlayer("Ada", "Lovelace", "Ada", "ada@example.com", "1815-02-30", "F"))
        assertFalse(isValidPlayer("Ada", "Lovelace", "Ada", "ada@example.com", "1815-12-10", "X"))
    }

    @Test
    fun requiresAtLeastOneGameSpaceForPlayer() {
        assertTrue(isValidPlayerGameSpaceSelection(setOf(1L)))
        assertTrue(isValidPlayerGameSpaceSelection(setOf(1L, 2L)))
        assertFalse(isValidPlayerGameSpaceSelection(emptySet()))
    }

    @Test
    fun mapsGenderLabels() {
        assertEquals("Male", playerGenderLabel("M"))
        assertEquals("Female", playerGenderLabel("F"))
        assertEquals("Non Applicable", playerGenderLabel("N"))
        assertEquals(listOf("M", "F", "N"), PLAYER_GENDERS)
    }
}
