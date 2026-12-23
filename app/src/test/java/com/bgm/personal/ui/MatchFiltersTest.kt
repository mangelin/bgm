package com.bgm.personal.ui

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import com.bgm.personal.data.PlayerGameSpaceCrossRef
import org.junit.Test

class MatchFiltersTest {
    @Test
    fun matchPlayersAreLimitedToTheSelectedGameSpace() {
        val memberships = listOf(
            PlayerGameSpaceCrossRef(playerId = 1, gameSpaceId = 10),
            PlayerGameSpaceCrossRef(playerId = 2, gameSpaceId = 10),
            PlayerGameSpaceCrossRef(playerId = 2, gameSpaceId = 20),
            PlayerGameSpaceCrossRef(playerId = 3, gameSpaceId = 20),
        )

        assertTrue(playerIdsForGameSpace(10, memberships) == setOf(1L, 2L))
        assertTrue(playerIdsForGameSpace(20, memberships) == setOf(2L, 3L))
        assertTrue(playerIdsForGameSpace(null, memberships).isEmpty())
    }

    @Test
    fun filtersByGameDateGameSpaceAndLocation() {
        val filters = MatchFilters(
            boardgameId = 12,
            fromDate = "2026-01-01",
            toDate = "2026-12-31",
            gameSpaceId = 3,
            locationId = 8,
        )

        assertTrue(matchesMatchFilters(12, "2026-06-02", 3, 8, filters))
        assertFalse(matchesMatchFilters(11, "2026-06-02", 3, 8, filters))
        assertFalse(matchesMatchFilters(12, "2025-12-31", 3, 8, filters))
        assertFalse(matchesMatchFilters(12, "2026-06-02", 4, 8, filters))
        assertFalse(matchesMatchFilters(12, "2026-06-02", 3, 9, filters))
    }

    @Test
    fun requestedBoardgameIsPreselectedForNewMatch() {
        assertTrue(initialMatchBoardgameId(null, 42, 1) == 42L)
        assertTrue(initialMatchBoardgameId(null, null, 1) == 1L)
        assertTrue(initialMatchBoardgameId(7, 42, 1) == 7L)
    }

    @Test
    fun emptyFiltersIncludeAllMatches() {
        assertTrue(matchesMatchFilters(12, "2026-06-02", 3, 8, MatchFilters()))
    }
}
