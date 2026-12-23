package com.bgm.personal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.bgm.personal.data.BoardgameEntity
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.MatchWithDetails
import java.time.LocalDate

@Composable
fun DrawNextGameScreen(
    database: BgmDatabase,
    modifier: Modifier = Modifier,
    onCreateMatch: (Long) -> Unit,
) {
    val dao = remember(database) { database.homeDao() }
    val boardgames by dao.observeBoardgames().collectAsState(emptyList())
    val matches by dao.observeMatches().collectAsState(emptyList())
    val settings by dao.observeAppSettings().collectAsState(null)
    val exclusionDays = settings?.nextGameDrawDays ?: 30
    val today = LocalDate.now()
    val candidates = remember(boardgames, matches, today, exclusionDays) {
        eligibleGamesForDraw(
            boardgames = boardgames,
            matches = matches.map { it.match },
            today = today,
            exclusionDays = exclusionDays,
        )
    }
    var drawnGame by remember { mutableStateOf<BoardgameEntity?>(null) }
    val recentMatches = remember(matches) {
        matches.asSequence()
            .filter { it.match.status == "CLOSED" }
            .sortedByDescending { it.match.date }
            .take(10)
            .toList()
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text("Pick your next game night", style = MaterialTheme.typography.headlineSmall)
        Text(
            "Games played in the last $exclusionDays days are skipped.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            onClick = { drawnGame = candidates.randomOrNull() },
            enabled = candidates.isNotEmpty(),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(if (drawnGame == null) "Draw next game" else "Draw another game")
        }
        when {
            drawnGame != null -> DrawnGameCard(drawnGame!!, onCreateMatch)
            candidates.isEmpty() -> Text(
                "No eligible games are available. Add a game or wait until a played game leaves the exclusion period.",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(Modifier.height(4.dp))
        Text("Last 10 games played", style = MaterialTheme.typography.titleLarge)
        if (recentMatches.isEmpty()) {
            Text("No completed games yet.", color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            recentMatches.forEach { match -> PlayedGameCard(match) }
        }
    }
}

@Composable
private fun DrawnGameCard(game: BoardgameEntity, onCreateMatch: (Long) -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GameCover(game.coverPath, game.name)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Next game", style = MaterialTheme.typography.labelLarge)
                Text(game.name, style = MaterialTheme.typography.titleLarge)
                Text(
                    "${game.minPlayers}–${game.maxPlayers} players · ${game.minAge}+",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        Button(
            onClick = { onCreateMatch(game.id) },
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
        ) {
            Text("Create match")
        }
    }
}

@Composable
private fun PlayedGameCard(match: MatchWithDetails) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(match.boardgame.name, style = MaterialTheme.typography.titleMedium)
            Text(
                "${match.match.date} · ${match.location.name}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                "Players: ${match.players.joinToString { it.nickname.ifBlank { it.name } }}",
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
