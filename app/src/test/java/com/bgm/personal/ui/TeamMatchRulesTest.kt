package com.bgm.personal.ui

import com.bgm.personal.data.MatchOutcomeSummary
import com.bgm.personal.data.MatchTeamEntity
import com.bgm.personal.data.MatchTeamWithPlayers
import com.bgm.personal.data.PlayerEntity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TeamMatchRulesTest {
    @Test
    fun generatesDefaultTeamNames() {
        assertEquals("Team #1", defaultTeamName(0))
        assertEquals("Team #2", defaultTeamName(1))
        assertEquals("Team #3", defaultTeamName(2))
    }

    @Test
    fun movingPlayerBetweenTeamsEnforcesSingleTeamMembership() {
        val initial = listOf(
            TeamDraft(localId = 1, name = "Team #1", playerIds = setOf(1L, 2L)),
            TeamDraft(localId = 2, name = "Team #2", playerIds = setOf(3L)),
        )

        val moved = togglePlayerInTeam(initial, teamLocalId = 2, playerId = 2L)
        assertEquals(setOf(1L), moved[0].playerIds)
        assertEquals(setOf(3L, 2L), moved[1].playerIds)

        val removed = togglePlayerInTeam(moved, teamLocalId = 2, playerId = 2L)
        assertEquals(setOf(1L), removed[0].playerIds)
        assertEquals(setOf(3L), removed[1].playerIds)
    }

    @Test
    fun validatesTeamDraftConstraints() {
        assertFalse(areTeamsValid(listOf(TeamDraft(1, "Team #1", setOf(1L)))))
        assertFalse(
            areTeamsValid(
                listOf(
                    TeamDraft(1, "Team #1", setOf(1L)),
                    TeamDraft(2, "Team #2", emptySet()),
                ),
            ),
        )
        assertFalse(
            areTeamsValid(
                listOf(
                    TeamDraft(1, "Team #1", setOf(1L, 2L)),
                    TeamDraft(2, "Team #2", setOf(2L, 3L)),
                ),
            ),
        )
        assertTrue(
            areTeamsValid(
                listOf(
                    TeamDraft(1, "Team #1", setOf(1L, 2L)),
                    TeamDraft(2, "Team #2", setOf(3L, 4L)),
                ),
            ),
        )
    }

    @Test
    fun normalizesBlankTeamNamesToDefaults() {
        val drafts = listOf(
            TeamDraft(1, "   ", setOf(1L)),
            TeamDraft(2, " Alpha ", setOf(2L)),
        )
        val normalized = normalizeTeamDrafts(drafts)
        assertEquals("Team #1", normalized[0].name)
        assertEquals("Alpha", normalized[1].name)
    }

    @Test
    fun expandsTeamPlacementsToEveryTeamMember() {
        val teamA = MatchTeamWithPlayers(
            team = MatchTeamEntity(id = 10, matchId = 1, name = "Alpha"),
            players = listOf(player(1), player(2)),
        )
        val teamB = MatchTeamWithPlayers(
            team = MatchTeamEntity(id = 20, matchId = 1, name = "Beta"),
            players = listOf(player(3)),
        )
        val teamC = MatchTeamWithPlayers(
            team = MatchTeamEntity(id = 30, matchId = 1, name = "Gamma"),
            players = listOf(player(4), player(5)),
        )

        val winnerPlaces = expandTeamPlacements(listOf(teamA, teamB), mapOf(10L to 1))
        assertEquals(mapOf(1L to 1, 2L to 1), winnerPlaces)

        val podiumPlaces = expandTeamPlacements(
            listOf(teamA, teamB, teamC),
            mapOf(20L to 1, 10L to 2, 30L to 3),
        )
        assertEquals(
            mapOf(3L to 1, 1L to 2, 2L to 2, 4L to 3, 5L to 3),
            podiumPlaces,
        )
    }

    @Test
    fun summarizesTeamOutcomesFromPlayerOutcomes() {
        val teamA = MatchTeamWithPlayers(
            team = MatchTeamEntity(id = 10, matchId = 1, name = "Alpha"),
            players = listOf(player(1), player(2)),
        )
        val teamB = MatchTeamWithPlayers(
            team = MatchTeamEntity(id = 20, matchId = 1, name = "Beta"),
            players = listOf(player(3)),
        )
        val outcomes = listOf(
            MatchOutcomeSummary(matchId = 1, kind = "PODIUM", playerId = 1, place = 2, name = "A", nickname = "A"),
            MatchOutcomeSummary(matchId = 1, kind = "PODIUM", playerId = 2, place = 2, name = "B", nickname = "B"),
            MatchOutcomeSummary(matchId = 1, kind = "PODIUM", playerId = 3, place = 1, name = "C", nickname = "C"),
        )

        val teamOutcomes = teamOutcomesFromPlayerOutcomes(listOf(teamA, teamB), outcomes)
        assertEquals(listOf("Beta", "Alpha"), teamOutcomes.map { it.name })
        assertEquals(listOf(1, 2), teamOutcomes.map { it.place })
    }

    private fun player(id: Long) = PlayerEntity(id = id, name = "P$id")
}
