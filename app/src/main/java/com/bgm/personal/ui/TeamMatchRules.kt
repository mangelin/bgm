package com.bgm.personal.ui

import com.bgm.personal.data.MatchOutcomeSummary
import com.bgm.personal.data.MatchTeamWithPlayers

internal data class TeamDraft(
    val localId: Int,
    val name: String,
    val playerIds: Set<Long> = emptySet(),
)

internal fun defaultTeamName(index: Int): String = "Team #${index + 1}"

internal fun togglePlayerInTeam(
    teams: List<TeamDraft>,
    teamLocalId: Int,
    playerId: Long,
): List<TeamDraft> = teams.map { team ->
    if (team.localId == teamLocalId) {
        val nextPlayers = if (playerId in team.playerIds) {
            team.playerIds - playerId
        } else {
            team.playerIds + playerId
        }
        team.copy(playerIds = nextPlayers)
    } else {
        team.copy(playerIds = team.playerIds - playerId)
    }
}

internal fun areTeamsValid(teams: List<TeamDraft>): Boolean {
    if (teams.size < 2) return false
    if (teams.any { it.playerIds.isEmpty() }) return false
    val allPlayers = teams.flatMap { it.playerIds }
    return allPlayers.size == allPlayers.toSet().size
}

internal fun normalizeTeamDrafts(teams: List<TeamDraft>): List<TeamDraft> =
    teams.mapIndexed { index, team ->
        team.copy(name = team.name.trim().ifBlank { defaultTeamName(index) })
    }

internal fun expandTeamPlacements(
    teams: List<MatchTeamWithPlayers>,
    teamPlaceByTeamId: Map<Long, Int>,
): Map<Long, Int> = buildMap {
    teams.forEach { teamWithPlayers ->
        val place = teamPlaceByTeamId[teamWithPlayers.team.id] ?: return@forEach
        teamWithPlayers.players.forEach { player ->
            put(player.id, place)
        }
    }
}

internal fun teamOutcomesFromPlayerOutcomes(
    teams: List<MatchTeamWithPlayers>,
    outcomes: List<MatchOutcomeSummary>,
): List<MatchOutcomeSummary> {
    if (teams.isEmpty() || outcomes.isEmpty()) return outcomes
    val placeByPlayer = outcomes.associateBy { it.playerId }
    val kind = outcomes.first().kind
    val matchId = outcomes.first().matchId
    return teams.mapNotNull { teamWithPlayers ->
        val place = teamWithPlayers.players.firstNotNullOfOrNull { placeByPlayer[it.id]?.place }
            ?: return@mapNotNull null
        MatchOutcomeSummary(
            matchId = matchId,
            kind = kind,
            playerId = -teamWithPlayers.team.id,
            place = place,
            name = teamWithPlayers.team.name,
            nickname = teamWithPlayers.team.name,
        )
    }.sortedBy { it.place }
}
