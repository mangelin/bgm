package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class GameSpaceFormRulesTest {
    @Test
    fun acceptsValidNameAndOptionalDescription() {
        assertTrue(GameSpaceFormRules.isValid(" Family ", "Shared games"))
        assertTrue(GameSpaceFormRules.isValid("Family", ""))
    }

    @Test
    fun rejectsBlankNameAndValuesOverWebLimits() {
        assertFalse(GameSpaceFormRules.isValid("  ", ""))
        assertFalse(GameSpaceFormRules.isValid("a".repeat(33), ""))
        assertFalse(GameSpaceFormRules.isValid("Family", "a".repeat(513)))
    }
}
