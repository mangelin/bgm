package com.bgm.personal.ui

internal const val DEFAULT_SINGLE_WINNER_POINTS = 3
internal const val DEFAULT_PODIUM_FIRST_POINTS = 3
internal const val DEFAULT_PODIUM_SECOND_POINTS = 2
internal const val DEFAULT_PODIUM_THIRD_POINTS = 1
internal const val MIN_MATCH_POINTS = 0
internal const val MAX_MATCH_POINTS = 20

internal data class MatchPointsConfig(
    val singleWinnerPoints: Int = DEFAULT_SINGLE_WINNER_POINTS,
    val podiumFirstPoints: Int = DEFAULT_PODIUM_FIRST_POINTS,
    val podiumSecondPoints: Int = DEFAULT_PODIUM_SECOND_POINTS,
    val podiumThirdPoints: Int = DEFAULT_PODIUM_THIRD_POINTS,
)

internal fun isValidMatchPoints(points: Int): Boolean =
    points in MIN_MATCH_POINTS..MAX_MATCH_POINTS

internal fun pointsForPlacement(
    kind: String,
    place: Int,
    config: MatchPointsConfig = MatchPointsConfig(),
): Int = when (kind) {
    "WINNER" -> if (place == 1) config.singleWinnerPoints else 0
    "PODIUM" -> when (place) {
        1 -> config.podiumFirstPoints
        2 -> config.podiumSecondPoints
        3 -> config.podiumThirdPoints
        else -> 0
    }
    else -> 0
}
