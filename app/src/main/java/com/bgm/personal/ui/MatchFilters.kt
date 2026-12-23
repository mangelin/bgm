package com.bgm.personal.ui

import com.bgm.personal.data.PlayerGameSpaceCrossRef

data class MatchFilters(
    val boardgameId: Long? = null,
    val fromDate: String = "",
    val toDate: String = "",
    val gameSpaceId: Long? = null,
    val locationId: Long? = null,
)

internal fun playerIdsForGameSpace(
    gameSpaceId: Long?,
    memberships: List<PlayerGameSpaceCrossRef>,
): Set<Long> =
    if (gameSpaceId == null) emptySet()
    else memberships.filter { it.gameSpaceId == gameSpaceId }.map { it.playerId }.toSet()

internal fun initialMatchBoardgameId(
    existingMatchBoardgameId: Long?,
    requestedBoardgameId: Long?,
    firstAvailableBoardgameId: Long?,
): Long? = existingMatchBoardgameId ?: requestedBoardgameId ?: firstAvailableBoardgameId

internal fun matchesMatchFilters(
    boardgameId: Long,
    date: String,
    gameSpaceId: Long,
    locationId: Long,
    filters: MatchFilters,
): Boolean =
    (filters.boardgameId == null || filters.boardgameId == boardgameId) &&
        (filters.fromDate.isBlank() || date >= filters.fromDate) &&
        (filters.toDate.isBlank() || date <= filters.toDate) &&
        (filters.gameSpaceId == null || filters.gameSpaceId == gameSpaceId) &&
        (filters.locationId == null || filters.locationId == locationId)
