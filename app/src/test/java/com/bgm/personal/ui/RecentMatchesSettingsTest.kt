package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RecentMatchesSettingsTest {
    @Test
    fun acceptsCountsWithinSupportedRange() {
        assertTrue(isValidRecentMatchesCount(MIN_RECENT_MATCHES_COUNT))
        assertTrue(isValidRecentMatchesCount(DEFAULT_RECENT_MATCHES_COUNT))
        assertTrue(isValidRecentMatchesCount(MAX_RECENT_MATCHES_COUNT))
    }

    @Test
    fun rejectsCountsOutsideSupportedRange() {
        assertFalse(isValidRecentMatchesCount(MIN_RECENT_MATCHES_COUNT - 1))
        assertFalse(isValidRecentMatchesCount(MAX_RECENT_MATCHES_COUNT + 1))
    }
}
