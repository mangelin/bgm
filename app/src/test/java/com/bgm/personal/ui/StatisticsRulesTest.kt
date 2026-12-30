package com.bgm.personal.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class StatisticsRulesTest {
    @Test
    fun awardsThreePointsForSingleWinner() {
        assertEquals(3, pointsForPlacement("WINNER", 1))
        assertEquals(0, pointsForPlacement("WINNER", 2))
    }

    @Test
    fun awardsThreeTwoAndOnePointsForPodium() {
        assertEquals(3, pointsForPlacement("PODIUM", 1))
        assertEquals(2, pointsForPlacement("PODIUM", 2))
        assertEquals(1, pointsForPlacement("PODIUM", 3))
        assertEquals(0, pointsForPlacement("PODIUM", 4))
    }

    @Test
    fun unknownResultKindsAwardNoPoints() {
        assertEquals(0, pointsForPlacement("UNKNOWN", 1))
    }

    @Test
    fun awardsConfiguredPointsForSingleWinnerAndPodium() {
        val config = MatchPointsConfig(
            singleWinnerPoints = 5,
            podiumFirstPoints = 10,
            podiumSecondPoints = 6,
            podiumThirdPoints = 2,
        )
        assertEquals(5, pointsForPlacement("WINNER", 1, config))
        assertEquals(0, pointsForPlacement("WINNER", 2, config))
        assertEquals(10, pointsForPlacement("PODIUM", 1, config))
        assertEquals(6, pointsForPlacement("PODIUM", 2, config))
        assertEquals(2, pointsForPlacement("PODIUM", 3, config))
        assertEquals(0, pointsForPlacement("PODIUM", 4, config))
    }

    @Test
    fun validatesMatchPointsRange() {
        assertEquals(true, isValidMatchPoints(MIN_MATCH_POINTS))
        assertEquals(true, isValidMatchPoints(MAX_MATCH_POINTS))
        assertEquals(false, isValidMatchPoints(MIN_MATCH_POINTS - 1))
        assertEquals(false, isValidMatchPoints(MAX_MATCH_POINTS + 1))
    }
}
