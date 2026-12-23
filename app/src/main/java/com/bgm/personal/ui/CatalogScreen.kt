package com.bgm.personal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.semantics.Role
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.BoardgameCategoryCrossRef
import com.bgm.personal.data.BoardgameEntity
import com.bgm.personal.data.CategoryEntity
import kotlinx.coroutines.launch
import java.util.UUID

@Composable
fun CatalogScreen(database: BgmDatabase, modifier: Modifier = Modifier, startInCategories: Boolean = false) {
    val dao = remember(database) { database.homeDao() }
    val games by dao.observeBoardgames().collectAsState(emptyList())
    val categories by dao.observeCategories().collectAsState(emptyList())
    val scope = rememberCoroutineScope()
    var section by remember(startInCategories) { mutableStateOf(startInCategories) }
    var editing by remember { mutableStateOf<BoardgameEntity?>(null) }
    var creating by remember { mutableStateOf(false) }
    var viewing by remember { mutableStateOf<BoardgameEntity?>(null) }
    var pendingDelete by remember { mutableStateOf<BoardgameEntity?>(null) }
    var operationError by remember { mutableStateOf<String?>(null) }
    var editingCategoryIds by remember { mutableStateOf(emptySet<Long>()) }
    var viewingCategoryIds by remember { mutableStateOf(emptySet<Long>()) }
    var editingCategory by remember { mutableStateOf<CategoryEntity?>(null) }
    var creatingCategory by remember { mutableStateOf(false) }

    Box(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            if (section) {
            LazyColumn(
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = 16.dp,
                    top = 16.dp,
                    end = 16.dp,
                    bottom = 96.dp,
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                if (categories.isEmpty()) {
                    item {
                        Text(
                            "No categories found.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(categories, key = { it.id }) { category ->
                    Card(Modifier.fillMaxWidth().clickable { editingCategory = category }) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "●",
                                color = runCatching { Color(android.graphics.Color.parseColor(category.color)) }
                                    .getOrDefault(MaterialTheme.colorScheme.primary),
                            )
                            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                                Text(category.name, style = MaterialTheme.typography.titleMedium)
                                if (category.description.isNotBlank()) {
                                    Text(category.description, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            TextButton(onClick = { scope.launch { dao.deleteCategory(category) } }) { Text("Delete") }
                        }
                    }
                }
            }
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
                if (games.isEmpty()) {
                    item {
                        Text(
                            "No games yet. Add a boardgame to start your collection.",
                            modifier = Modifier.padding(12.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                items(games, key = { it.id }) { game ->
                    Card(Modifier.fillMaxWidth().clickable { viewing = game; scope.launch { viewingCategoryIds = dao.categoryIds(game.id).toSet() } }) {
                        Column(Modifier.padding(16.dp)) {
                            Text(game.name, style = MaterialTheme.typography.titleMedium)
                            Text("${game.minPlayers}–${game.maxPlayers} players · ${game.minAge}+", color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(if (game.eligibleForDraw) "Eligible for draw" else "Excluded from draw", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
            }
        }
        FloatingActionButton(
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp),
            onClick = { if (section) creatingCategory = true else creating = true },
        ) {
            Icon(
                Icons.Default.Add,
                contentDescription = if (section) "Add Category" else "Add Game",
            )
        }
    }

    if (creating) BoardgameEditor(null, categories, emptySet(), onDismiss = { creating = false }) { game, categoryIds ->
        scope.launch {
            val id = dao.insertBoardgame(game.copy(code = UUID.randomUUID().toString()))
            dao.setBoardgameCategories(categoryIds.map { BoardgameCategoryCrossRef(id, it) })
            creating = false
        }
    }
    editing?.let { game -> BoardgameEditor(game, categories, editingCategoryIds, onDismiss = { editing = null }) { updated, categoryIds ->
        scope.launch { dao.updateBoardgame(updated); dao.clearBoardgameCategories(updated.id); dao.setBoardgameCategories(categoryIds.map { BoardgameCategoryCrossRef(updated.id, it) }); editing = null }
    } }
    viewing?.let { game ->
        AlertDialog(onDismissRequest = { viewing = null }, title = { Text(game.name) },
            text = { Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(game.description.ifBlank { "No description" })
                Text("Players: ${game.minPlayers}–${game.maxPlayers}")
                Text("Minimum age: ${game.minAge}+")
                Text(if (game.eligibleForDraw) "Included in next game draw" else "Excluded from next game draw")
                Text("Categories: ${categories.filter { it.id in viewingCategoryIds }.joinToString { it.name }.ifBlank { "None" }}")
            } },
            confirmButton = {
                Row {
                    TextButton(onClick = { pendingDelete = game; viewing = null }) {
                        Text("Delete", color = MaterialTheme.colorScheme.error)
                    }
                    TextButton(onClick = {
                        editingCategoryIds = viewingCategoryIds
                        editing = game
                        viewing = null
                    }) { Text("Edit") }
                }
            },
            dismissButton = { TextButton(onClick = { viewing = null }) { Text("Close") } },
        )
    }
    pendingDelete?.let { game ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("Delete game?") },
            text = { Text("Delete \\\"${game.name}\\\"? This cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingDelete = null
                        scope.launch {
                            try {
                                dao.deleteBoardgameAndCategories(game)
                            } catch (_: Exception) {
                                operationError = "This game cannot be deleted because it is linked to a match."
                            }
                        }
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text("Cancel") } },
        )
    }
    operationError?.let { message ->
        AlertDialog(
            onDismissRequest = { operationError = null },
            title = { Text("Unable to delete game") },
            text = { Text(message) },
            confirmButton = { TextButton(onClick = { operationError = null }) { Text("OK") } },
        )
    }
    if (creatingCategory) CategoryEditor(
        category = null,
        onDismiss = { creatingCategory = false },
        onSave = { name, description, color ->
            scope.launch {
                dao.insertCategory(
                    CategoryEntity(
                        name = name.trim(),
                        slug = categorySlug(name),
                        description = description.trim(),
                        color = color,
                    ),
                )
                creatingCategory = false
            }
        },
    )
    editingCategory?.let { category ->
        CategoryEditor(
            category = category,
            onDismiss = { editingCategory = null },
            onSave = { name, description, color ->
                scope.launch {
                    dao.updateCategory(
                        category.copy(
                            name = name.trim(),
                            slug = categorySlug(name),
                            description = description.trim(),
                            color = color,
                        ),
                    )
                    editingCategory = null
                }
            },
        )
    }
}

@Composable
private fun CategoryEditor(
    category: CategoryEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit,
) {
    var name by remember(category) { mutableStateOf(category?.name.orEmpty()) }
    var description by remember(category) { mutableStateOf(category?.description.orEmpty()) }
    var color by remember(category) { mutableStateOf(category?.color ?: "#6366F1") }
    val valid = isValidCategory(name, description)

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(16.dp).heightIn(max = 720.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    if (category == null) "Add Category" else "Edit Category",
                    style = MaterialTheme.typography.headlineSmall,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(32) },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("${name.length}/32") },
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(512) },
                    label = { Text("Description") },
                    minLines = 4,
                    modifier = Modifier.fillMaxWidth(),
                    supportingText = { Text("${description.length}/512") },
                )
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
                                    .border(
                                        if (hex == color) 3.dp else 1.dp,
                                        if (hex == color) MaterialTheme.colorScheme.onSurface
                                        else MaterialTheme.colorScheme.outlineVariant,
                                        CircleShape,
                                    )
                                    .selectable(
                                        selected = hex == color,
                                        role = Role.RadioButton,
                                        onClick = { color = hex },
                                    ),
                                color = swatch,
                                shape = CircleShape,
                            ) {
                                androidx.compose.foundation.layout.Box(contentAlignment = Alignment.Center) {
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
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(enabled = valid, onClick = { onSave(name, description, color) }) {
                        Text("Save Changes")
                    }
                }
            }
        }
    }
}

internal val CATEGORY_COLORS = listOf(
    "#EF4444" to "Red", "#DC2626" to "Dark red", "#F97316" to "Orange", "#EA580C" to "Dark orange",
    "#F59E0B" to "Amber", "#D97706" to "Dark amber", "#EAB308" to "Yellow", "#CA8A04" to "Dark yellow",
    "#84CC16" to "Lime", "#65A30D" to "Dark lime", "#22C55E" to "Green", "#16A34A" to "Dark green",
    "#10B981" to "Emerald", "#059669" to "Dark emerald", "#14B8A6" to "Teal", "#0D9488" to "Dark teal",
    "#06B6D4" to "Cyan", "#0891B2" to "Dark cyan", "#0EA5E9" to "Sky", "#0284C7" to "Dark sky",
    "#3B82F6" to "Blue", "#2563EB" to "Dark blue", "#6366F1" to "Indigo", "#4F46E5" to "Dark indigo",
    "#8B5CF6" to "Violet", "#7C3AED" to "Dark violet", "#A855F7" to "Purple", "#9333EA" to "Dark purple",
    "#D946EF" to "Fuchsia", "#C026D3" to "Dark fuchsia", "#EC4899" to "Pink", "#DB2777" to "Dark pink",
)

@Composable
private fun BoardgameEditor(
    game: BoardgameEntity?,
    categories: List<CategoryEntity>,
    initialCategoryIds: Set<Long>,
    onDismiss: () -> Unit,
    onSave: (BoardgameEntity, Set<Long>) -> Unit,
) {
    var name by remember(game) { mutableStateOf(game?.name.orEmpty()) }
    var description by remember(game) { mutableStateOf(game?.description.orEmpty()) }
    var minPlayers by remember(game) { mutableStateOf((game?.minPlayers ?: 1).toString()) }
    var maxPlayers by remember(game) { mutableStateOf((game?.maxPlayers ?: 4).toString()) }
    var minAge by remember(game) { mutableStateOf((game?.minAge ?: 6).toString()) }
    var eligible by remember(game) { mutableStateOf(game?.eligibleForDraw ?: true) }
    var selectedCategories by remember(game, initialCategoryIds) { mutableStateOf(initialCategoryIds) }
    val valid = name.isNotBlank() &&
        (maxPlayers.toIntOrNull() ?: 0) >= (minPlayers.toIntOrNull() ?: 1)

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
                    if (game == null) "Add Game" else "Edit Game",
                    style = MaterialTheme.typography.headlineSmall,
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = minPlayers,
                        onValueChange = { minPlayers = it.filter(Char::isDigit) },
                        label = { Text("Min players") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                    OutlinedTextField(
                        value = maxPlayers,
                        onValueChange = { maxPlayers = it.filter(Char::isDigit) },
                        label = { Text("Max players") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                    )
                }
                OutlinedTextField(
                    value = minAge,
                    onValueChange = { minAge = it.filter(Char::isDigit) },
                    label = { Text("Minimum age") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(eligible, { eligible = it })
                    Text("Include in next game draw")
                }
                Text("Categories", style = MaterialTheme.typography.titleSmall)
                categories.forEach { category ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(
                            checked = category.id in selectedCategories,
                            onCheckedChange = { checked ->
                                selectedCategories = if (checked) {
                                    selectedCategories + category.id
                                } else {
                                    selectedCategories - category.id
                                }
                            },
                        )
                        Text(category.name)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(
                        enabled = valid,
                        onClick = {
                            val entity = (game ?: BoardgameEntity(code = "", name = name.trim())).copy(
                                name = name.trim(),
                                description = description.trim(),
                                minPlayers = minPlayers.toIntOrNull() ?: 1,
                                maxPlayers = maxPlayers.toIntOrNull() ?: 4,
                                minAge = minAge.toIntOrNull() ?: 6,
                                eligibleForDraw = eligible,
                            )
                            onSave(entity, selectedCategories)
                        },
                    ) { Text("Save") }
                }
            }
        }
    }
}
