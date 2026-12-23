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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.IconButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.PlayerEntity
import com.bgm.personal.data.PlayerGameSpaceCrossRef
import com.bgm.personal.data.GameSpaceEntity
import kotlinx.coroutines.launch

@Composable
fun PlayersScreen(database: BgmDatabase, modifier: Modifier = Modifier) {
    val dao = remember(database) { database.homeDao() }
    val players by dao.observePlayers().collectAsState(emptyList())
    val gameSpaces by dao.observeGameSpaces().collectAsState(emptyList())
    val playerGameSpaces by dao.observePlayerGameSpaces().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<PlayerEntity?>(null) }
    var pendingPlayer by remember { mutableStateOf<PlayerEntity?>(null) }
    var pendingGameSpaceIds by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var confirmation by remember { mutableStateOf<PlayerConfirmation?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (players.isEmpty()) {
            Text(
                "No players found.",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        } else {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(players, key = { it.id }) { player ->
                    PlayerCard(player, onClick = { editing = player })
                }
            }
            }
        }
        FloatingActionButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            onClick = { creating = true },
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add Player")
        }
    }

    if (creating) {
        PlayerEditor(
            gameSpaces = gameSpaces,
            onDismiss = { creating = false },
            onSave = { player, selectedGameSpaceIds ->
                scope.launch {
                    val playerId = dao.insertPlayer(player)
                    dao.insertPlayerGameSpaces(
                        selectedGameSpaceIds.map { gameSpaceId ->
                            PlayerGameSpaceCrossRef(playerId = playerId, gameSpaceId = gameSpaceId)
                        },
                    )
                    creating = false
                }
            },
        )
    }

    editing?.let { player ->
        PlayerEditor(
            player = player,
            gameSpaces = gameSpaces,
            initialGameSpaceIds = playerGameSpaces.filter { it.playerId == player.id }
                .map { it.gameSpaceId }.toSet(),
            onDismiss = { editing = null },
            onDelete = {
                pendingPlayer = player
                confirmation = PlayerConfirmation.DELETE
                editing = null
            },
            onSave = { updatedPlayer, selectedIds ->
                pendingPlayer = updatedPlayer
                pendingGameSpaceIds = selectedIds
                confirmation = PlayerConfirmation.UPDATE
                editing = null
            },
        )
    }

    confirmation?.let { action ->
        val player = pendingPlayer
        AlertDialog(
            onDismissRequest = {
                confirmation = null
                pendingPlayer = null
            },
            title = {
                Text(if (action == PlayerConfirmation.DELETE) "Delete player?" else "Save player changes?")
            },
            text = {
                Text(
                    if (action == PlayerConfirmation.DELETE) {
                        "Delete \"${player?.nickname.orEmpty()}\"? This cannot be undone."
                    } else {
                        "Save the changes to \"${player?.nickname.orEmpty()}\"?"
                    },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmation = null
                        val target = pendingPlayer
                        pendingPlayer = null
                        if (target != null) {
                            scope.launch {
                                try {
                                    if (action == PlayerConfirmation.DELETE) {
                                        dao.deletePlayerAndGameSpaces(target)
                                    } else {
                                        dao.updatePlayerAndGameSpaces(target, pendingGameSpaceIds)
                                    }
                                } catch (_: Exception) {
                                    operationError =
                                        "This player cannot be deleted because they are part of a match."
                                }
                            }
                        }
                    },
                ) { Text(if (action == PlayerConfirmation.DELETE) "Delete" else "Confirm") }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmation = null
                        pendingPlayer = null
                    },
                ) { Text("Cancel") }
            },
        )
    }

    operationError?.let { message ->
        AlertDialog(
            onDismissRequest = { operationError = null },
            title = { Text("Unable to delete player") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { operationError = null }) { Text("OK") }
            },
        )
    }
}

private enum class PlayerConfirmation { UPDATE, DELETE }

@Composable
private fun PlayerCard(player: PlayerEntity, onClick: () -> Unit) {
    val playerColor = runCatching { Color(android.graphics.Color.parseColor(player.color)) }
        .getOrDefault(MaterialTheme.colorScheme.primary)
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Surface(
                modifier = Modifier.size(42.dp),
                color = playerColor,
                shape = CircleShape,
            ) {}
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    player.nickname.ifBlank { "${player.name} ${player.surname}".trim() },
                    style = MaterialTheme.typography.titleMedium,
                )
                Text(
                    "${player.name} ${player.surname}".trim(),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    "${player.mail} · Born ${player.birthdate}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun PlayerEditor(
    gameSpaces: List<GameSpaceEntity>,
    onDismiss: () -> Unit,
    onSave: (PlayerEntity, Set<Long>) -> Unit,
    player: PlayerEntity? = null,
    initialGameSpaceIds: Set<Long> = emptySet(),
    onDelete: (() -> Unit)? = null,
) {
    var name by remember(player?.id) { mutableStateOf(player?.name.orEmpty()) }
    var surname by remember(player?.id) { mutableStateOf(player?.surname.orEmpty()) }
    var nickname by remember(player?.id) { mutableStateOf(player?.nickname.orEmpty()) }
    var mail by remember(player?.id) { mutableStateOf(player?.mail.orEmpty()) }
    var birthdate by remember(player?.id) { mutableStateOf(player?.birthdate.orEmpty()) }
    var gender by remember(player?.id) { mutableStateOf(player?.gender ?: "N") }
    var color by remember(player?.id) { mutableStateOf(player?.color ?: "#6366F1") }
    var genderExpanded by remember { mutableStateOf(false) }
    var selectedGameSpaceIds by remember(player?.id, gameSpaces, initialGameSpaceIds) {
        mutableStateOf(
            if (player != null) initialGameSpaceIds else {
                gameSpaces.filter { it.isDefault }.map { it.id }.ifEmpty {
                    gameSpaces.firstOrNull()?.let { listOf(it.id) }.orEmpty()
                }.toSet()
            },
        )
    }
    val valid = isValidPlayer(name, surname, nickname, mail, birthdate, gender) &&
        isValidPlayerGameSpaceSelection(selectedGameSpaceIds)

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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(if (player == null) "Add Player" else "Edit Player", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = surname,
                    onValueChange = { surname = it },
                    label = { Text("Surname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = nickname,
                    onValueChange = { nickname = it },
                    label = { Text("Nickname") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = mail,
                    onValueChange = { mail = it },
                    label = { Text("Email") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                DatePickerField(
                    value = birthdate,
                    onValueChange = { birthdate = it },
                    label = "Birthdate",
                )
                Text(
                    "Select a birthdate using the calendar.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box {
                    OutlinedTextField(
                        value = localizedUiText(playerGenderLabel(gender)),
                        onValueChange = {},
                        label = { Text("Gender") },
                        readOnly = true,
                        trailingIcon = {
                            IconButton(onClick = { genderExpanded = true }) {
                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Select gender")
                            }
                        },
                        modifier = Modifier.fillMaxWidth().clickable { genderExpanded = true },
                    )
                    DropdownMenu(
                        expanded = genderExpanded,
                        onDismissRequest = { genderExpanded = false },
                    ) {
                        PLAYER_GENDERS.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(playerGenderLabel(option)) },
                                onClick = {
                                    gender = option
                                    genderExpanded = false
                                },
                            )
                        }
                    }
                }
                Text("GameSpaces", style = MaterialTheme.typography.titleSmall)
                if (gameSpaces.isEmpty()) {
                    Text(
                        "Create a GameSpace before adding a player.",
                        color = MaterialTheme.colorScheme.error,
                    )
                } else {
                    gameSpaces.forEach { space ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = space.id in selectedGameSpaceIds,
                                onCheckedChange = { checked ->
                                    selectedGameSpaceIds = if (checked) {
                                        selectedGameSpaceIds + space.id
                                    } else {
                                        selectedGameSpaceIds - space.id
                                    }
                                },
                            )
                            Text(
                                space.name,
                                modifier = Modifier.clickable {
                                    selectedGameSpaceIds = if (space.id in selectedGameSpaceIds) {
                                        selectedGameSpaceIds - space.id
                                    } else {
                                        selectedGameSpaceIds + space.id
                                    }
                                },
                            )
                            if (space.isDefault) {
                                Text(
                                    "Default",
                                    modifier = Modifier.padding(start = 8.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
                Text("Color", style = MaterialTheme.typography.titleSmall)
                CATEGORY_COLORS.chunked(8).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        rowColors.forEach { (hex, _) ->
                            val swatch = Color(android.graphics.Color.parseColor(hex))
                            Surface(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .selectable(
                                        selected = hex == color,
                                        role = androidx.compose.ui.semantics.Role.RadioButton,
                                        onClick = { color = hex },
                                    ),
                                color = swatch,
                                shape = CircleShape,
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    if (hex == color) {
                                        Text("✓", color = Color.White, style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    }
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(
                        enabled = valid,
                        onClick = {
                            onSave(
                                PlayerEntity(
                                    id = player?.id ?: 0,
                                    name = name.trim(),
                                    surname = surname.trim(),
                                    nickname = nickname.trim(),
                                    mail = mail.trim(),
                                    birthdate = birthdate.trim(),
                                    gender = gender,
                                    color = color,
                                ),
                                selectedGameSpaceIds,
                            )
                        },
                    ) {
                        Text("Save")
                    }
                }
            }
        }
    }
}
