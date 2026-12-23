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
}
