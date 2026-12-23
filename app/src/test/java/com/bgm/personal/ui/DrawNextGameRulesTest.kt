package com.bgm.personal.ui

import com.bgm.personal.data.BoardgameEntity
import com.bgm.personal.data.MatchEntity
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DrawNextGameRulesTest {
    private val today = LocalDate.parse("2026-12-22")

    @Test
    fun excludesGamesPlayedWithinConfiguredCalendarDays() {
        val recent = boardgame(1)
        val older = boardgame(2)
        val result = eligibleGamesForDraw(
            listOf(recent, older),
            listOf(match(recent.id, "2026-12-20")),
            today,
            exclusionDays = 3,
        )

        assertEquals(listOf(older.id), result.map { it.id })
    }

    @Test
    fun keepsGamesPlayedBeforeTheExclusionWindow() {
        val played = boardgame(1)
        val result = eligibleGamesForDraw(
            listOf(played),
            listOf(match(played.id, "2026-12-19")),
            today,
            exclusionDays = 3,
        )

        assertEquals(listOf(played.id), result.map { it.id })
    }

    @Test
    fun onlyClosedMatchesWithinTheWindowExcludeGames() {
        val scheduled = boardgame(1)
        val future = boardgame(2)
        val result = eligibleGamesForDraw(
            listOf(scheduled, future),
            listOf(
                match(scheduled.id, "2026-12-22", status = "SCHEDULED"),
                match(future.id, "2026-12-23"),
            ),
            today,
            exclusionDays = 30,
        )

        assertEquals(listOf(scheduled.id, future.id), result.map { it.id })
    }

    @Test
    fun skipsGamesMarkedIneligibleForDraw() {
        val ineligible = boardgame(1, eligible = false)
        val eligible = boardgame(2)

        val result = eligibleGamesForDraw(listOf(ineligible, eligible), emptyList(), today, 30)

        assertEquals(listOf(eligible.id), result.map { it.id })
    }

    @Test
    fun fallsBackToAllDrawEligibleGamesWhenRecentFilterRemovesEveryGame() {
        val first = boardgame(1)
        val second = boardgame(2)
        val notForDraw = boardgame(3, eligible = false)
        val result = eligibleGamesForDraw(
            listOf(first, second, notForDraw),
            listOf(match(first.id, "2026-12-22"), match(second.id, "2026-12-21")),
            today,
            exclusionDays = 30,
        )

        assertEquals(listOf(first.id, second.id), result.map { it.id })
    }

    private fun boardgame(id: Long, eligible: Boolean = true) = BoardgameEntity(
        id = id,
        code = "G$id",
        name = "Game $id",
        eligibleForDraw = eligible,
    )

    private fun match(boardgameId: Long, date: String, status: String = "CLOSED") = MatchEntity(
        boardgameId = boardgameId,
        gameSpaceId = 1,
        locationId = 1,
        date = date,
        status = status,
    )
}
