package com.bgm.personal.ui

import android.graphics.Paint as AndroidPaint
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.MatchOutcomeSummary
import com.bgm.personal.data.MatchWithDetails

@Composable
fun StatisticsScreen(database: BgmDatabase, modifier: Modifier = Modifier) {
    val dao = remember(database) { database.homeDao() }
    val players by dao.observePlayers().collectAsState(emptyList())
    val playerSpaces by dao.observePlayerGameSpaces().collectAsState(emptyList())
    val matches by dao.observeMatches().collectAsState(emptyList())
    val boardgames by dao.observeBoardgames().collectAsState(emptyList())
    val gameSpaces by dao.observeGameSpaces().collectAsState(emptyList())
    val outcomes by dao.observeMatchOutcomes().collectAsState(emptyList())
    val settings by dao.observeAppSettings().collectAsState(null)
    val pointsConfig = MatchPointsConfig(
        singleWinnerPoints = settings?.singleWinnerPoints ?: DEFAULT_SINGLE_WINNER_POINTS,
        podiumFirstPoints = settings?.podiumFirstPoints ?: DEFAULT_PODIUM_FIRST_POINTS,
        podiumSecondPoints = settings?.podiumSecondPoints ?: DEFAULT_PODIUM_SECOND_POINTS,
        podiumThirdPoints = settings?.podiumThirdPoints ?: DEFAULT_PODIUM_THIRD_POINTS,
    )

    var selectedGameSpaceId by remember { mutableStateOf<Long?>(null) }
    var selectedGameId by remember { mutableStateOf("all") }
    var selectedYear by remember { mutableStateOf("all") }
    var selectedMonth by remember { mutableStateOf("all") }
    var selectedLocationId by remember { mutableStateOf("all") }

    val gameSpaceId = gameSpaces.firstOrNull { it.id == selectedGameSpaceId }?.id
        ?: gameSpaces.firstOrNull { it.isDefault }?.id
        ?: gameSpaces.firstOrNull()?.id
    val scopedPlayerIds = playerIdsForGameSpace(gameSpaceId, playerSpaces)
    val scopedPlayers = players.filter { it.id in scopedPlayerIds }
    val scopedMatches = matches.filter {
        it.match.status == "CLOSED" && it.gameSpace.id == gameSpaceId
    }
    val outcomesByMatch = outcomes.groupBy { it.matchId }
    val playerPoints = scorePlayers(scopedPlayers.map { it.id }, scopedMatches, outcomesByMatch, pointsConfig)
    val rankedPlayers = scopedPlayers.sortedWith(
        compareByDescending<com.bgm.personal.data.PlayerEntity> { playerPoints[it.id] ?: 0 }
            .thenBy { it.nickname.ifBlank { it.name } },
    )
    val selectedGamePoints = if (selectedGameId == "all") {
        playerPoints
    } else {
        scorePlayers(
            scopedPlayers.map { it.id },
            scopedMatches.filter { it.boardgame.id.toString() == selectedGameId },
            outcomesByMatch,
            pointsConfig,
        )
    }

    val years = scopedMatches.map { it.match.date.take(4) }
        .filter { it.length == 4 }
        .distinct()
        .sortedDescending()
    val locations = scopedMatches.map { it.location }.distinctBy { it.id }.sortedBy { it.name }
    val monthOptions = (1..12).map { it.toString().padStart(2, '0') }
    val filteredForCounts = scopedMatches.filter { match ->
        (selectedYear == "all" || match.match.date.take(4) == selectedYear) &&
            (selectedMonth == "all" || match.match.date.getOrNull(5)?.let { match.match.date.substring(5, 7) } == selectedMonth) &&
            (selectedLocationId == "all" || match.location.id.toString() == selectedLocationId)
    }
    val matchCounts = boardgames.map { game ->
        game.name to filteredForCounts.count { it.boardgame.id == game.id }
    }
    val cumulativeRows = cumulativePointsByDate(scopedMatches, outcomesByMatch, pointsConfig)

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Text("Statistics", style = MaterialTheme.typography.headlineSmall)
        StatisticsDropdown(
            label = "GameSpace",
            selectedValue = gameSpaces.firstOrNull { it.id == gameSpaceId }?.name ?: "None",
            options = gameSpaces.map { it.id.toString() to it.name },
            onSelected = { selectedGameSpaceId = it.toLongOrNull() },
        )

        Text("Player points", style = MaterialTheme.typography.titleLarge)
        if (rankedPlayers.isEmpty()) {
            Text("No players found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Card {
                Column(Modifier.fillMaxWidth().padding(12.dp)) {
                    rankedPlayers.forEachIndexed { index, player ->
                        val points = playerPoints[player.id] ?: 0
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Text("${index + 1}.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Box(
                                Modifier.size(18.dp).background(parsePlayerColor(player.color), CircleShape),
                            )
                            Text(
                                player.nickname.ifBlank { "${player.name} ${player.surname}".trim() },
                                modifier = Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text("$points pts", style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            }
        }

        Text("Points by player", style = MaterialTheme.typography.titleLarge)
        Text(
            "Winner: ${pointsConfig.singleWinnerPoints} pts · Podium: ${pointsConfig.podiumFirstPoints} for gold, ${pointsConfig.podiumSecondPoints} for silver, ${pointsConfig.podiumThirdPoints} for bronze",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodySmall,
        )
        StatisticsDropdown(
            label = "Boardgame",
            selectedValue = if (selectedGameId == "all") "All games"
            else boardgames.firstOrNull { it.id.toString() == selectedGameId }?.name ?: "All games",
            options = listOf("all" to "All games") + boardgames.map { it.id.toString() to it.name },
            onSelected = { selectedGameId = it },
        )
        val maxPoints = selectedGamePoints.values.maxOrNull()?.coerceAtLeast(1) ?: 1
        if (scopedPlayers.isEmpty()) {
            Text("No players to chart.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            Card {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    scopedPlayers.forEach { player ->
                        ScoreBar(
                            label = player.nickname.ifBlank { player.name },
                            points = selectedGamePoints[player.id] ?: 0,
                            maxPoints = maxPoints,
                            color = parsePlayerColor(player.color),
                        )
                    }
                }
            }
        }

        Text("Matches played by boardgame", style = MaterialTheme.typography.titleLarge)
        StatisticsDropdown(
            label = "Year",
            selectedValue = if (selectedYear == "all") "All years" else selectedYear,
            options = listOf("all" to "All years") + years.map { it to it },
            onSelected = { selectedYear = it },
        )
        StatisticsDropdown(
            label = "Month",
            selectedValue = if (selectedMonth == "all") "All months" else selectedMonth,
            options = listOf("all" to "All months") + monthOptions.map { it to it },
            onSelected = { selectedMonth = it },
        )
        StatisticsDropdown(
            label = "Location",
            selectedValue = if (selectedLocationId == "all") "All locations"
            else locations.firstOrNull { it.id.toString() == selectedLocationId }?.name ?: "All locations",
            options = listOf("all" to "All locations") + locations.map { it.id.toString() to it.name },
            onSelected = { selectedLocationId = it },
        )
        if (boardgames.isEmpty()) {
            Text("No boardgames found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            val maxMatches = matchCounts.maxOfOrNull { it.second }?.coerceAtLeast(1) ?: 1
            Card {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    matchCounts.forEach { (name, count) ->
                        ScoreBar(
                            label = name,
                            points = count,
                            maxPoints = maxMatches,
                            color = MaterialTheme.colorScheme.primary,
                            valueSuffix = "matches",
                        )
                    }
                }
            }
        }

        Text("Points over time", style = MaterialTheme.typography.titleLarge)
        Text("Cumulative points by match date", color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (cumulativeRows.isEmpty()) {
            Text("No match results yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            PointsOverTimeChart(scopedPlayers, cumulativeRows)
        }
    }
}

@Composable
private fun PointsOverTimeChart(
    players: List<com.bgm.personal.data.PlayerEntity>,
    rows: List<Pair<String, Map<Long, Int>>>,
) {
    val axisColor = MaterialTheme.colorScheme.onSurfaceVariant.toArgb()
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val maxPoints = rows.maxOfOrNull { (_, values) -> values.values.maxOrNull() ?: 0 }
        ?.coerceAtLeast(1) ?: 1

    Card {
        Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Canvas(Modifier.fillMaxWidth().height(230.dp)) {
                val left = 34.dp.toPx()
                val right = 10.dp.toPx()
                val top = 10.dp.toPx()
                val bottom = 28.dp.toPx()
                val plotWidth = (size.width - left - right).coerceAtLeast(1f)
                val plotHeight = (size.height - top - bottom).coerceAtLeast(1f)
                val plotBottom = top + plotHeight
                val labelPaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = axisColor
                    textSize = 11.sp.toPx()
                    textAlign = AndroidPaint.Align.RIGHT
                }
                val datePaint = AndroidPaint(AndroidPaint.ANTI_ALIAS_FLAG).apply {
                    color = axisColor
                    textSize = 10.sp.toPx()
                    textAlign = AndroidPaint.Align.CENTER
                }

                for (step in 0..4) {
                    val fraction = step / 4f
                    val y = plotBottom - plotHeight * fraction
                    drawLine(
                        color = gridColor,
                        start = Offset(left, y),
                        end = Offset(size.width - right, y),
                        strokeWidth = 1.dp.toPx(),
                    )
                    val value = (maxPoints * fraction).toInt()
                    drawIntoCanvas { canvas ->
                        canvas.nativeCanvas.drawText(
                            value.toString(),
                            left - 6.dp.toPx(),
                            y + 4.dp.toPx(),
                            labelPaint,
                        )
                    }
                }

                val dateLabelIndices = if (rows.size <= 5) {
                    rows.indices.toList()
                } else {
                    (0..4).map { it * (rows.lastIndex) / 4 }.distinct()
                }
                drawIntoCanvas { canvas ->
                    dateLabelIndices.forEach { index ->
                        val x = left + plotWidth * (index + 1) / rows.size
                        val date = rows[index].first
                        canvas.nativeCanvas.drawText(date, x, size.height - 4.dp.toPx(), datePaint)
                    }
                }

                val strokeWidth = 2.5.dp.toPx()
                val dashLength = 8.dp.toPx()
                val pointRadius = 3.dp.toPx()

                rows.forEachIndexed { index, (_, values) ->
                    val startX = if (index == 0) left else left + plotWidth * index / rows.size
                    val endX = left + plotWidth * (index + 1) / rows.size
                    val prevValues = if (index == 0) emptyMap() else rows[index - 1].second

                    val segmentGroups = players.groupBy { player ->
                        (prevValues[player.id] ?: 0) to (values[player.id] ?: 0)
                    }
                    segmentGroups.forEach { (scores, group) ->
                        val startY = plotBottom - plotHeight * scores.first / maxPoints
                        val endY = plotBottom - plotHeight * scores.second / maxPoints
                        val start = Offset(startX, startY)
                        val end = Offset(endX, endY)
                        if (group.size == 1) {
                            drawLine(
                                color = parsePlayerColor(group.first().color),
                                start = start,
                                end = end,
                                strokeWidth = strokeWidth,
                                cap = StrokeCap.Round,
                            )
                        } else {
                            val count = group.size
                            val intervals = floatArrayOf(dashLength, dashLength * (count - 1))
                            group.forEachIndexed { playerIndex, player ->
                                val phase = ((count - playerIndex) % count) * dashLength
                                drawLine(
                                    color = parsePlayerColor(player.color),
                                    start = start,
                                    end = end,
                                    strokeWidth = strokeWidth,
                                    cap = StrokeCap.Butt,
                                    pathEffect = PathEffect.dashPathEffect(intervals, phase),
                                )
                            }
                        }
                    }

                    val pointGroups = players.groupBy { player -> values[player.id] ?: 0 }
                    pointGroups.forEach { (score, group) ->
                        val y = plotBottom - plotHeight * score / maxPoints
                        val center = Offset(endX, y)
                        if (group.size == 1) {
                            drawCircle(
                                color = parsePlayerColor(group.first().color),
                                radius = pointRadius,
                                center = center,
                            )
                        } else {
                            val sweep = 360f / group.size
                            val topLeft = Offset(center.x - pointRadius, center.y - pointRadius)
                            val arcSize = androidx.compose.ui.geometry.Size(pointRadius * 2, pointRadius * 2)
                            group.forEachIndexed { playerIndex, player ->
                                drawArc(
                                    color = parsePlayerColor(player.color),
                                    startAngle = playerIndex * sweep - 90f,
                                    sweepAngle = sweep,
                                    useCenter = true,
                                    topLeft = topLeft,
                                    size = arcSize,
                                )
                            }
                        }
                    }
                }
            }

            players.forEach { player ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier.size(10.dp).background(parsePlayerColor(player.color), CircleShape),
                    )
                    Text(
                        player.nickname.ifBlank { player.name },
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }
    }
}

@Composable
private fun StatisticsDropdown(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>,
    onSelected: (String) -> Unit,
) {
    var expanded by remember(label) { mutableStateOf(false) }
    Box {
        OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text("$label: $selectedValue", maxLines = 1)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, title) ->
                DropdownMenuItem(
                    text = { Text(title) },
                    onClick = {
                        onSelected(value)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun ScoreBar(
    label: String,
    points: Int,
    maxPoints: Int,
    color: Color,
    valueSuffix: String = "pts",
) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
            Text(label, modifier = Modifier.weight(1f), maxLines = 1)
            Text("$points $valueSuffix", style = MaterialTheme.typography.labelLarge)
        }
        Box(
            Modifier.fillMaxWidth().height(8.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHighest, RoundedCornerShape(4.dp)),
        ) {
            if (points > 0) {
                Box(
                    Modifier.fillMaxWidth((points.toFloat() / maxPoints).coerceIn(0f, 1f))
                        .height(8.dp)
                        .background(color, RoundedCornerShape(4.dp)),
                )
            }
        }
    }
}

private fun scorePlayers(
    playerIds: List<Long>,
    matches: List<MatchWithDetails>,
    outcomesByMatch: Map<Long, List<MatchOutcomeSummary>>,
    pointsConfig: MatchPointsConfig,
): Map<Long, Int> {
    val scores = playerIds.associateWith { 0 }.toMutableMap()
    matches.forEach { match ->
        outcomesByMatch[match.match.id].orEmpty().forEach { outcome ->
            scores[outcome.playerId] = (scores[outcome.playerId] ?: 0) +
                pointsForPlacement(outcome.kind, outcome.place, pointsConfig)
        }
    }
    return scores
}

private fun cumulativePointsByDate(
    matches: List<MatchWithDetails>,
    outcomesByMatch: Map<Long, List<MatchOutcomeSummary>>,
    pointsConfig: MatchPointsConfig,
): List<Pair<String, Map<Long, Int>>> {
    val cumulative = mutableMapOf<Long, Int>()
    return matches.groupBy { it.match.date }.toSortedMap().mapNotNull { (date, dateMatches) ->
        val results = dateMatches.flatMap { outcomesByMatch[it.match.id].orEmpty() }
        if (results.isEmpty()) return@mapNotNull null
        results.forEach { outcome ->
            cumulative[outcome.playerId] = (cumulative[outcome.playerId] ?: 0) +
                pointsForPlacement(outcome.kind, outcome.place, pointsConfig)
        }
        date to cumulative.toMap()
    }
}

private fun parsePlayerColor(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }
        .getOrDefault(Color(0xFF6366F1))
