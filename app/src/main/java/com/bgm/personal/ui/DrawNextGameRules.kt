package com.bgm.personal.ui

import com.bgm.personal.data.BoardgameEntity
import com.bgm.personal.data.MatchEntity
import java.time.LocalDate

internal fun eligibleGamesForDraw(
    boardgames: List<BoardgameEntity>,
    matches: List<MatchEntity>,
    today: LocalDate,
    exclusionDays: Int,
): List<BoardgameEntity> {
    val firstEligibleDate = today.minusDays(exclusionDays.coerceAtLeast(1).toLong() - 1)
    val recentlyPlayedBoardgameIds = matches.asSequence()
        .filter { it.status == "CLOSED" }
        .mapNotNull { match -> runCatching { LocalDate.parse(match.date) to match.boardgameId }.getOrNull() }
        .filter { (date, _) -> !date.isBefore(firstEligibleDate) && !date.isAfter(today) }
        .map { (_, boardgameId) -> boardgameId }
        .toSet()

    val eligibleBoardgames = boardgames.filter { it.eligibleForDraw }
    val notRecentlyPlayed = eligibleBoardgames.filter { it.id !in recentlyPlayedBoardgameIds }
    return notRecentlyPlayed.ifEmpty { eligibleBoardgames }
}

internal const val DEFAULT_NEXT_GAME_DRAW_DAYS = 30
internal const val MIN_NEXT_GAME_DRAW_DAYS = 1
internal const val MAX_NEXT_GAME_DRAW_DAYS = 365

internal fun isValidNextGameDrawDays(days: Int): Boolean =
    days in MIN_NEXT_GAME_DRAW_DAYS..MAX_NEXT_GAME_DRAW_DAYS
