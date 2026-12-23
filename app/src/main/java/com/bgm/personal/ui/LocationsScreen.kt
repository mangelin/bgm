package com.bgm.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.LocationEntity
import kotlinx.coroutines.launch

@Composable
fun LocationsScreen(database: BgmDatabase, modifier: Modifier = Modifier) {
    val dao = remember(database) { database.homeDao() }
    val locations by dao.observeLocations().collectAsState(emptyList())
    val matches by dao.observeMatches().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var selectedLocation by remember { mutableStateOf<LocationEntity?>(null) }
    var creating by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Button(onClick = { creating = true }) {
                    androidx.compose.material3.Icon(Icons.Default.Add, contentDescription = null)
                    Text("Add Location", modifier = Modifier.padding(start = 8.dp))
                }
            }
        }
        if (locations.isEmpty()) {
            item {
                Text("No locations found.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        items(locations, key = { it.id }) { location ->
            val matchCount = matches.count { it.location.id == location.id }
            Card(Modifier.fillMaxWidth().clickable { selectedLocation = location }) {
                Row(
                    Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = parseLocationColor(location.color),
                    ) {}
                    Column(
                        modifier = Modifier.weight(1f).padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Text(location.name, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "$matchCount matches",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Text("Details", color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }

    if (creating) {
        LocationEditor(
            onDismiss = { creating = false },
            onSave = { name, color, note ->
                scope.launch {
                    dao.insertLocation(LocationEntity(name = name, color = color, note = note))
                    creating = false
                }
            },
        )
    }

    selectedLocation?.let { location ->
        val locationMatches = matches.filter { it.location.id == location.id }
        AlertDialog(
            onDismissRequest = { selectedLocation = null },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(28.dp),
                        shape = CircleShape,
                        color = parseLocationColor(location.color),
                    ) {}
                    Text(location.name, modifier = Modifier.padding(start = 10.dp))
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(location.note.ifBlank { "No notes" })
                    Text("Matches (${locationMatches.size})", style = MaterialTheme.typography.titleSmall)
                    if (locationMatches.isEmpty()) {
                        Text(
                            "No matches at this location.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        locationMatches.forEach { match ->
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(match.boardgame.name, style = MaterialTheme.typography.bodyMedium)
                                Text(
                                    "${match.match.date} · ${match.match.status.replace('_', ' ')}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedLocation = null }) { Text("Close") }
            },
        )
    }
}

@Composable
private fun LocationEditor(
    onDismiss: () -> Unit,
    onSave: (name: String, color: String, note: String) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var selectedColor by remember { mutableStateOf(CATEGORY_COLORS.first().first) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(0.94f),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Add Location", style = MaterialTheme.typography.headlineSmall)
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text("Color", style = MaterialTheme.typography.titleSmall)
                CATEGORY_COLORS.chunked(8).forEach { rowColors ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        rowColors.forEach { (hex, _) ->
                            Surface(
                                modifier = Modifier
                                    .size(32.dp)
                                    .selectable(
                                        selected = selectedColor == hex,
                                        onClick = { selectedColor = hex },
                                        role = Role.RadioButton,
                                    ),
                                shape = CircleShape,
                                color = parseLocationColor(hex),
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
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (optional)") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(
                        enabled = isValidLocationName(name),
                        onClick = { onSave(name.trim(), selectedColor, note.trim()) },
                    ) { Text("Save") }
                }
            }
        }
    }
}

@Composable
private fun parseLocationColor(value: String): Color =
    runCatching { Color(android.graphics.Color.parseColor(value)) }
        .getOrDefault(MaterialTheme.colorScheme.primary)
