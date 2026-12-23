package com.bgm.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.room.withTransaction
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.GameSpaceEntity
import com.bgm.personal.data.LocationEntity
import com.bgm.personal.data.MatchEntity
import com.bgm.personal.data.MatchOutcomeSummary
import com.bgm.personal.data.MatchPlayerCrossRef
import com.bgm.personal.data.MatchWithDetails
import com.bgm.personal.data.PlayerEntity
import com.bgm.personal.data.PlayerGameSpaceCrossRef
import com.bgm.personal.data.ResultEntity
import com.bgm.personal.data.ResultPlacementEntity
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate

@Composable
fun MatchesScreen(
    database: BgmDatabase,
    modifier: Modifier = Modifier,
    initialBoardgameId: Long? = null,
    onInitialBoardgameHandled: () -> Unit = {},
) {
    val dao = remember(database) { database.homeDao() }
    val matches by dao.observeMatches().collectAsState(emptyList())
    val boardgames by dao.observeBoardgames().collectAsState(emptyList())
    val gameSpaces by dao.observeGameSpaces().collectAsState(emptyList())
    val locations by dao.observeLocations().collectAsState(emptyList())
    val players by dao.observePlayers().collectAsState(emptyList())
    val playerSpaces by dao.observePlayerGameSpaces().collectAsState(emptyList())
    val outcomes by dao.observeMatchOutcomes().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var filters by remember { mutableStateOf(MatchFilters()) }
    var filtersExpanded by remember { mutableStateOf(false) }
    var page by remember { mutableStateOf(1) }
    var creating by remember { mutableStateOf(false) }
    var requestedBoardgameId by remember { mutableStateOf<Long?>(null) }
    var editing by remember { mutableStateOf<MatchWithDetails?>(null) }

    LaunchedEffect(initialBoardgameId) {
        initialBoardgameId?.let { boardgameId ->
            requestedBoardgameId = boardgameId
            creating = true
            onInitialBoardgameHandled()
        }
    }
    var closing by remember { mutableStateOf<MatchWithDetails?>(null) }

    val filtered = matches.filter { match ->
        matchesMatchFilters(
            boardgameId = match.match.boardgameId,
            date = match.match.date,
            gameSpaceId = match.match.gameSpaceId,
            locationId = match.match.locationId,
            filters = filters,
        )
    }
    val pageSize = 10
    val pageCount = maxOf(1, (filtered.size + pageSize - 1) / pageSize)
    val visible = filtered.drop((page - 1) * pageSize).take(pageSize)
    val outcomesByMatch = outcomes.groupBy { it.matchId }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Start,
                ) {
                    TextButton(onClick = { filtersExpanded = !filtersExpanded }) {
                        Icon(Icons.Default.FilterList, contentDescription = null)
                        Text("Filters", modifier = Modifier.padding(start = 8.dp))
                        Icon(
                            if (filtersExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                            contentDescription = if (filtersExpanded) "Collapse filters" else "Expand filters",
                            modifier = Modifier.padding(start = 4.dp),
                        )
                    }
                }
            }
            if (filtersExpanded) {
                item {
                    MatchFiltersPanel(
                        filters = filters,
                        boardgames = boardgames.map { it.id to it.name },
                        gameSpaces = gameSpaces.map { it.id to it.name },
                        locations = locations.map { it.id to it.name },
                        onChange = {
                            filters = it
                            page = 1
                        },
                    )
                }
            }
            item {
                Text(
                    "${filtered.size} matches",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (matches.isEmpty()) {
                item {
                    Text(
                        "No matches found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (filtered.isEmpty()) {
                item {
                    Text(
                        "No matches found.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                items(visible, key = { it.match.id }) { match ->
                    MatchCard(
                        match = match,
                        outcomes = outcomesByMatch[match.match.id].orEmpty(),
                        onEdit = { editing = match },
                        onStart = {
                            scope.launch {
                                dao.updateMatch(
                                    match.match.copy(
                                        status = "IN_PROGRESS",
                                        startedAt = Instant.now().toString(),
                                    ),
                                )
                            }
                        },
                        onSetResult = { closing = match },
                    )
                }
            }
            if (filtered.size > pageSize) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        TextButton(enabled = page > 1, onClick = { page = (page - 1).coerceAtLeast(1) }) {
                            Text("Prev")
                        }
                        Text("Page $page of $pageCount")
                        TextButton(enabled = page < pageCount, onClick = { page++ }) {
                            Text("Next")
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            onClick = {
                requestedBoardgameId = null
                creating = true
            },
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Match")
        }
    }

    if (creating) {
        MatchEditor(
            match = null,
            initialBoardgameId = requestedBoardgameId,
            boardgames = boardgames,
            locations = locations,
            gameSpaces = gameSpaces,
            players = players,
            playerSpaces = playerSpaces,
            onDismiss = {
                creating = false
                requestedBoardgameId = null
            },
            onSave = { boardgameId, locationId, gameSpaceId, date, participantIds, comment ->
                scope.launch {
                    database.withTransaction {
                        val matchId = dao.insertMatch(
                            MatchEntity(
                                boardgameId = boardgameId,
                                locationId = locationId,
                                gameSpaceId = gameSpaceId,
                                date = date,
                                comment = comment,
                            ),
                        )
                        dao.insertMatchPlayers(
                            participantIds.map { MatchPlayerCrossRef(matchId, it) },
                        )
                    }
                    creating = false
                    requestedBoardgameId = null
                }
            },
        )
    }

    editing?.let { match ->
        MatchEditor(
            match = match,
            boardgames = boardgames,
            locations = locations,
            gameSpaces = gameSpaces,
            players = players,
            playerSpaces = playerSpaces,
            onDismiss = { editing = null },
            onSave = { boardgameId, locationId, gameSpaceId, date, participantIds, comment ->
                scope.launch {
                    database.withTransaction {
                        dao.updateMatch(
                            match.match.copy(
                                boardgameId = boardgameId,
                                locationId = locationId,
                                gameSpaceId = gameSpaceId,
                                date = date,
                                comment = comment,
                            ),
                        )
                        dao.clearMatchPlayers(match.match.id)
                        dao.insertMatchPlayers(
                            participantIds.map { MatchPlayerCrossRef(match.match.id, it) },
                        )
                    }
                    editing = null
                }
            },
        )
    }

    closing?.let { match ->
        MatchResultEditor(
            participants = match.players,
            onDismiss = { closing = null },
            onSave = { kind, placeByPlayer ->
                scope.launch {
                    database.withTransaction {
                        dao.insertResult(ResultEntity(matchId = match.match.id, kind = kind))
                        dao.insertResultPlacements(
                            placeByPlayer.map { (playerId, place) ->
                                ResultPlacementEntity(
                                    matchId = match.match.id,
                                    playerId = playerId,
                                    place = place,
                                )
                            },
                        )
                        dao.updateMatch(
                            match.match.copy(
                                status = "CLOSED",
                                endedAt = Instant.now().toString(),
                            ),
                        )
                    }
                    closing = null
                }
            },
        )
    }
}

@Composable
private fun MatchFiltersPanel(
    filters: MatchFilters,
    boardgames: List<Pair<Long, String>>,
    gameSpaces: List<Pair<Long, String>>,
    locations: List<Pair<Long, String>>,
    onChange: (MatchFilters) -> Unit,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Filter matches", style = MaterialTheme.typography.titleSmall)
            MatchFilterDropdown(
                label = "Boardgame",
                selectedId = filters.boardgameId,
                allLabel = "All games",
                options = boardgames,
                onSelected = { onChange(filters.copy(boardgameId = it)) },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DatePickerField(
                    value = filters.fromDate,
                    onValueChange = { onChange(filters.copy(fromDate = it)) },
                    label = "From date",
                    modifier = Modifier.weight(1f),
                )
                DatePickerField(
                    value = filters.toDate,
                    onValueChange = { onChange(filters.copy(toDate = it)) },
                    label = "To date",
                    modifier = Modifier.weight(1f),
                )
            }
            MatchFilterDropdown(
                label = "GameSpace",
                selectedId = filters.gameSpaceId,
                allLabel = "All GameSpaces",
                options = gameSpaces,
                onSelected = { onChange(filters.copy(gameSpaceId = it)) },
            )
            MatchFilterDropdown(
                label = "Location",
                selectedId = filters.locationId,
                allLabel = "All locations",
                options = locations,
                onSelected = { onChange(filters.copy(locationId = it)) },
            )
            if (
                filters.boardgameId != null ||
                filters.fromDate.isNotBlank() ||
                filters.toDate.isNotBlank() ||
                filters.gameSpaceId != null ||
                filters.locationId != null
            ) {
                TextButton(onClick = { onChange(MatchFilters()) }) {
                    Text("Clear filters")
                }
            }
        }
    }
}

@Composable
private fun MatchFilterDropdown(
    label: String,
    selectedId: Long?,
    options: List<Pair<Long, String>>,
    onSelected: (Long?) -> Unit,
    allLabel: String? = null,
) {
    var expanded by remember(label) { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selectedId }?.second
        ?: allLabel
        ?: "Select $label"
    Box {
        OutlinedTextField(
            value = localizedUiText(selectedLabel),
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = {
                IconButton(onClick = { expanded = true }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = "Select $label")
                }
            },
            modifier = Modifier.fillMaxWidth().clickable { expanded = true },
            singleLine = true,
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (allLabel != null) {
                DropdownMenuItem(
                    text = { Text(allLabel) },
                    onClick = {
                        onSelected(null)
                        expanded = false
                    },
                )
            }
            options.forEach { (id, name) ->
                DropdownMenuItem(
                    text = { Text(name) },
                    onClick = {
                        onSelected(id)
                        expanded = false
                    },
                )
            }
        }
    }
}

@Composable
private fun MatchCard(
    match: MatchWithDetails,
    outcomes: List<MatchOutcomeSummary>,
    onEdit: () -> Unit,
    onStart: () -> Unit,
    onSetResult: () -> Unit,
) {
    val (containerColor, contentColor) = when (match.match.status) {
        "SCHEDULED" -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        "IN_PROGRESS" -> Color(0xFFFFF1D6) to Color(0xFF704B00)
        else -> MaterialTheme.colorScheme.surfaceContainerHigh to MaterialTheme.colorScheme.onSurfaceVariant
    }
    val playerNames = match.players.joinToString { player ->
        player.nickname.ifBlank { "${player.name} ${player.surname}".trim() }
    }.ifBlank { "None" }
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Surface(color = containerColor, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("MATCH STATUS", style = MaterialTheme.typography.labelLarge, color = contentColor)
                    Text(
                        match.match.status.replace('_', ' '),
                        style = MaterialTheme.typography.labelLarge,
                        color = contentColor,
                    )
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                GameCover(match.boardgame.coverPath, match.boardgame.name)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        match.match.date,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                    Text(match.boardgame.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "⌖ ${match.location.name}   ▤ ${match.gameSpace.name}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        "Players: $playerNames",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (match.match.comment.isNotBlank()) {
                        Text(
                            match.match.comment,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                if (match.match.status == "CLOSED") {
                    val podium = podiumPlacements(outcomes)
                    val winner = winnerName(outcomes)
                    when {
                        podium.isNotEmpty() -> HomePodium(podium)
                        winner != null -> HomeWinner(winner)
                    }
                }
            }
            if (match.match.status == "SCHEDULED" || match.match.status == "IN_PROGRESS") {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    if (match.match.status == "SCHEDULED") {
                        TextButton(onClick = onEdit) { Text("Edit Match") }
                        Button(onClick = onStart) { Text("Start Match") }
                    } else {
                        Button(onClick = onSetResult) { Text("Set result and close match") }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchEditor(
    match: MatchWithDetails?,
    initialBoardgameId: Long? = null,
    boardgames: List<com.bgm.personal.data.BoardgameEntity>,
    locations: List<LocationEntity>,
    gameSpaces: List<GameSpaceEntity>,
    players: List<PlayerEntity>,
    playerSpaces: List<PlayerGameSpaceCrossRef>,
    onDismiss: () -> Unit,
    onSave: (Long, Long, Long, String, Set<Long>, String) -> Unit,
) {
    val initialSpace = match?.match?.gameSpaceId ?: gameSpaces.firstOrNull { it.isDefault }?.id
    var boardgameId by remember(match?.match?.id, boardgames, initialBoardgameId) {
        mutableStateOf(
            initialMatchBoardgameId(
                existingMatchBoardgameId = match?.match?.boardgameId,
                requestedBoardgameId = initialBoardgameId,
                firstAvailableBoardgameId = boardgames.firstOrNull()?.id,
            ),
        )
    }
    var locationId by remember(match?.match?.id, locations) { mutableStateOf(match?.match?.locationId ?: locations.firstOrNull()?.id) }
    var gameSpaceId by remember(match?.match?.id, initialSpace) { mutableStateOf(initialSpace) }
    var date by remember(match?.match?.id) { mutableStateOf(match?.match?.date ?: LocalDate.now().toString()) }
    var comment by remember(match?.match?.id) { mutableStateOf(match?.match?.comment.orEmpty()) }
    var participantIds by remember(match?.match?.id, players) {
        mutableStateOf(match?.players?.map { it.id }?.toSet().orEmpty())
    }
    val eligiblePlayerIds = playerIdsForGameSpace(gameSpaceId, playerSpaces)
    val eligiblePlayers = players.filter { it.id in eligiblePlayerIds }
    val dateIsValid = runCatching { LocalDate.parse(date) }.isSuccess
    val canSave = boardgameId != null && locationId != null &&
        gameSpaceId != null && dateIsValid && eligiblePlayers.isNotEmpty()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 760.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (match == null) "Create Match" else "Edit Match",
                    style = MaterialTheme.typography.headlineSmall,
                )
                MatchFilterDropdown(
                    label = "Boardgame",
                    selectedId = boardgameId,
                    options = boardgames.map { it.id to it.name },
                    onSelected = { boardgameId = it },
                )
                MatchFilterDropdown(
                    label = "Location",
                    selectedId = locationId,
                    options = locations.map { it.id to it.name },
                    onSelected = { locationId = it },
                )
                MatchFilterDropdown(
                    label = "GameSpace",
                    selectedId = gameSpaceId,
                    options = gameSpaces.map { it.id to it.name },
                    onSelected = {
                        gameSpaceId = it
                        participantIds = participantIds.intersect(playerIdsForGameSpace(it, playerSpaces))
                    },
                )
                DatePickerField(
                    value = date,
                    onValueChange = { date = it },
                    label = "Date",
                )
                Text("Players", style = MaterialTheme.typography.titleSmall)
                if (eligiblePlayers.isEmpty()) {
                    Text(
                        if (gameSpaceId == null) "Choose a GameSpace with players."
                        else "No players belong to this GameSpace yet.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    eligiblePlayers.forEach { player ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Checkbox(
                                checked = player.id in participantIds,
                                onCheckedChange = { checked ->
                                    participantIds = if (checked) participantIds + player.id else participantIds - player.id
                                },
                            )
                            Text(player.nickname.ifBlank { "${player.name} ${player.surname}".trim() })
                        }
                    }
                }
                OutlinedTextField(
                    value = comment,
                    onValueChange = { comment = it },
                    label = { Text("Comment (optional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(
                        enabled = canSave,
                        onClick = {
                            onSave(
                                boardgameId!!,
                                locationId!!,
                                gameSpaceId!!,
                                date,
                                participantIds.intersect(eligiblePlayers.map { it.id }.toSet()),
                                comment.trim(),
                            )
                        },
                    ) { Text("Save Match") }
                }
            }
        }
    }
}

@Composable
private fun MatchResultEditor(
    participants: List<PlayerEntity>,
    onDismiss: () -> Unit,
    onSave: (String, Map<Long, Int>) -> Unit,
) {
    var kind by remember { mutableStateOf("WINNER") }
    var winnerId by remember(participants) { mutableStateOf(participants.firstOrNull()?.id) }
    var firstId by remember(participants) { mutableStateOf(participants.getOrNull(0)?.id) }
    var secondId by remember(participants) { mutableStateOf(participants.getOrNull(1)?.id) }
    var thirdId by remember(participants) { mutableStateOf(participants.getOrNull(2)?.id) }
    val podiumValid = participants.size >= 3 &&
        listOf(firstId, secondId, thirdId).all { it != null } &&
        setOf(firstId, secondId, thirdId).size == 3

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 700.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Set result and close match", style = MaterialTheme.typography.headlineSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kind == "WINNER",
                        onClick = { kind = "WINNER" },
                        label = { Text("Single winner") },
                    )
                    FilterChip(
                        selected = kind == "PODIUM",
                        onClick = { kind = "PODIUM" },
                        enabled = participants.size >= 3,
                        label = { Text("Podium") },
                    )
                }
                if (kind == "WINNER") {
                    MatchFilterDropdown(
                        label = "Winner",
                        selectedId = winnerId,
                        options = participants.map { it.id to it.nickname.ifBlank { it.name } },
                        onSelected = { winnerId = it },
                    )
                } else {
                    listOf(
                        Triple("First place", firstId, { id: Long? -> firstId = id }),
                        Triple("Second place", secondId, { id: Long? -> secondId = id }),
                        Triple("Third place", thirdId, { id: Long? -> thirdId = id }),
                    ).forEach { (label, selected, onSelect) ->
                        val usedIds = listOf(firstId, secondId, thirdId).filterNotNull() - listOfNotNull(selected)
                        MatchFilterDropdown(
                            label = label,
                            selectedId = selected,
                            options = participants.filterNot { it.id in usedIds }
                                .map { it.id to it.nickname.ifBlank { it.name } },
                            onSelected = onSelect,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(
                        enabled = if (kind == "WINNER") winnerId != null else podiumValid,
                        onClick = {
                            val places = if (kind == "WINNER") {
                                mapOf(winnerId!! to 1)
                            } else {
                                mapOf(firstId!! to 1, secondId!! to 2, thirdId!! to 3)
                            }
                            onSave(kind, places)
                        },
                    ) { Text("Save Result & Close") }
                }
            }
        }
    }
}
