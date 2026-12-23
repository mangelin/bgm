package com.bgm.personal.ui

import com.bgm.personal.data.MatchOutcomeSummary

internal fun podiumPlacements(outcomes: List<MatchOutcomeSummary>): List<MatchOutcomeSummary> =
    outcomes.filter { it.kind == "PODIUM" }.sortedBy { it.place }

internal fun winnerName(outcomes: List<MatchOutcomeSummary>): String? =
    outcomes.firstOrNull { it.kind == "WINNER" }?.let { it.nickname.ifBlank { it.name } }
