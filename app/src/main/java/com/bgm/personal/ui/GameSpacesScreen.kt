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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Card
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.GameSpaceEntity
import kotlinx.coroutines.launch

@Composable
fun GameSpacesScreen(database: BgmDatabase, modifier: Modifier = Modifier) {
    val dao = remember(database) { database.homeDao() }
    val spaces by dao.observeGameSpaces().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var creating by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<GameSpaceEntity?>(null) }
    var confirmation by remember { mutableStateOf<GameSpaceConfirmation?>(null) }
    var pendingSpace by remember { mutableStateOf<GameSpaceEntity?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }

    Box(modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (spaces.isEmpty()) {
                item { Text("No GameSpaces found.", color = MaterialTheme.colorScheme.onSurfaceVariant) }
            }
            items(spaces, key = { it.id }) { space ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { editing = space },
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = CircleShape,
                            color = parseGameSpaceColor(space.color),
                        ) {}
                        Column(Modifier.weight(1f).padding(start = 12.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(space.name, style = MaterialTheme.typography.titleMedium)
                                if (space.isDefault) {
                                    Text(
                                        "Default",
                                        modifier = Modifier.padding(start = 8.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        style = MaterialTheme.typography.labelMedium,
                                    )
                                }
                            }
                            if (space.description.isNotBlank()) {
                                Text(
                                    space.description,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            onClick = { creating = true },
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add GameSpace")
        }
    }

    if (creating) {
        GameSpaceDialog(
            title = "Add GameSpace",
            onDismiss = { creating = false },
            onSave = { name, description, color ->
                creating = false
                scope.launch {
                    dao.insertGameSpace(GameSpaceEntity(name = name, description = description, color = color))
                }
            },
        )
    }

    editing?.let { space ->
        GameSpaceDialog(
            initialSpace = space,
            title = "Edit GameSpace",
            onDismiss = { editing = null },
            onDelete = if (space.isDefault) null else ({
                pendingSpace = space
                confirmation = GameSpaceConfirmation.DELETE
                editing = null
            }),
            onSave = { name, description, color ->
                pendingSpace = space.copy(name = name, description = description, color = color)
                confirmation = GameSpaceConfirmation.UPDATE
                editing = null
            },
        )
    }

    confirmation?.let { action ->
        val space = pendingSpace
        val title = when (action) {
            GameSpaceConfirmation.UPDATE -> "Save changes?"
            GameSpaceConfirmation.DELETE -> "Delete GameSpace?"
        }
        val message = when (action) {
            GameSpaceConfirmation.UPDATE -> "Save the changes to \"${space?.name.orEmpty()}\"?"
            GameSpaceConfirmation.DELETE -> "Delete \"${space?.name.orEmpty()}\"? This cannot be undone."
        }
        AlertDialog(
            onDismissRequest = {
                confirmation = null
                pendingSpace = null
            },
            title = { Text(title) },
            text = { Text(message) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmation = null
                        val target = pendingSpace
                        pendingSpace = null
                        if (target != null) {
                            scope.launch {
                                try {
                                    when (action) {
                                        GameSpaceConfirmation.UPDATE -> dao.updateGameSpace(target)
                                        GameSpaceConfirmation.DELETE -> dao.deleteGameSpace(target)
                                    }
                                } catch (_: Exception) {
                                    operationError = when (action) {
                                        GameSpaceConfirmation.DELETE ->
                                            "This GameSpace cannot be deleted while it is used by a match."
                                        else -> "The GameSpace could not be saved. Please try again."
                                    }
                                }
                            }
                        }
                    },
                ) {
                    Text(if (action == GameSpaceConfirmation.DELETE) "Delete" else "Confirm")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        confirmation = null
                        pendingSpace = null
                    },
                ) { Text("Cancel") }
            },
        )
    }

    operationError?.let { message ->
        AlertDialog(
            onDismissRequest = { operationError = null },
            title = { Text("Unable to delete GameSpace") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { operationError = null }) { Text("OK") }
            },
        )
    }
}

private enum class GameSpaceConfirmation { UPDATE, DELETE }

@Composable
private fun GameSpaceDialog(
    title: String,
    initialSpace: GameSpaceEntity? = null,
    onDismiss: () -> Unit,
    onDelete: (() -> Unit)? = null,
    onSave: (name: String, description: String, color: String) -> Unit,
) {
    var name by remember(initialSpace?.id) { mutableStateOf(initialSpace?.name.orEmpty()) }
    var description by remember(initialSpace?.id) { mutableStateOf(initialSpace?.description.orEmpty()) }
    var selectedColor by remember(initialSpace?.id) {
        mutableStateOf(initialSpace?.color ?: CATEGORY_COLORS.first().first)
    }
    val valid = GameSpaceFormRules.isValid(name, description)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f).heightIn(max = 680.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Organize your games and players in this space.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(GameSpaceFormRules.MAX_NAME_LENGTH) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    isError = name.isNotEmpty() && name.trim().isEmpty(),
                )
                Text("Color", style = MaterialTheme.typography.titleSmall)
                CATEGORY_COLORS.chunked(8).forEach { colorRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        colorRow.forEach { (hex, _) ->
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .selectable(
                                        selected = selectedColor == hex,
                                        onClick = { selectedColor = hex },
                                        role = Role.RadioButton,
                                    ),
                                shape = CircleShape,
                                color = parseGameSpaceColor(hex),
                                border = if (selectedColor == hex) {
                                    androidx.compose.foundation.BorderStroke(
                                        2.dp,
                                        MaterialTheme.colorScheme.onSurface,
                                    )
                                } else null,
                            ) {}
                        }
                    }
                }
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(GameSpaceFormRules.MAX_DESCRIPTION_LENGTH) },
                    label = { Text("Description (optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    supportingText = { Text("${description.length}/512") },
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (onDelete != null) {
                        TextButton(onClick = onDelete) { Text("Delete", color = MaterialTheme.colorScheme.error) }
                    } else {
                        androidx.compose.foundation.layout.Spacer(Modifier.weight(1f))
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = onDismiss) { Text("Cancel") }
                        TextButton(
                            enabled = valid,
                            onClick = { onSave(name.trim(), description.trim(), selectedColor) },
                        ) { Text("Save") }
                    }
                }
            }
        }
    }
}

@Composable
private fun parseGameSpaceColor(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }
        .getOrDefault(MaterialTheme.colorScheme.primary)
