package com.bgm.personal.ui

import com.bgm.personal.data.MatchOutcomeSummary
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class HomeMatchResultPresentationTest {
    @Test
    fun winnerMatchShowsWinnerNameAndNoPodium() {
        val outcomes = listOf(outcome(kind = "WINNER", playerId = 7, place = 1, nickname = "Ada"))

        assertEquals("Ada", winnerName(outcomes))
        assertEquals(emptyList<MatchOutcomeSummary>(), podiumPlacements(outcomes))
    }

    @Test
    fun podiumMatchReturnsPlacementsInOrderWithoutWinnerBadge() {
        val outcomes = listOf(
            outcome(kind = "PODIUM", playerId = 3, place = 3, nickname = "Cam"),
            outcome(kind = "PODIUM", playerId = 1, place = 1, nickname = "Ada"),
            outcome(kind = "PODIUM", playerId = 2, place = 2, nickname = "Bea"),
        )

        assertNull(winnerName(outcomes))
        assertEquals(listOf(1, 2, 3), podiumPlacements(outcomes).map { it.place })
    }

    private fun outcome(kind: String, playerId: Long, place: Int, nickname: String) =
        MatchOutcomeSummary(
            matchId = 10,
            kind = kind,
            playerId = playerId,
            place = place,
            name = nickname,
            nickname = nickname,
        )
}
