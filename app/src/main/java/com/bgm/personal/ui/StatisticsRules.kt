package com.bgm.personal.ui

internal fun pointsForPlacement(kind: String, place: Int): Int = when (kind) {
    "WINNER" -> if (place == 1) 3 else 0
    "PODIUM" -> when (place) {
        1 -> 3
        2 -> 2
        3 -> 1
        else -> 0
    }
    else -> 0
}
