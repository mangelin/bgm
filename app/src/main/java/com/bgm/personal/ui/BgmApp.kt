package com.bgm.personal.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.TableBar
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.EmojiPeople
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Surface
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.Image
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.withContext
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bgm.personal.BuildConfig
import com.bgm.personal.data.BackupSyncManager
import com.bgm.personal.data.BackupSyncStatus
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.GameSpaceEntity
import com.bgm.personal.data.MatchWithDetails
import com.bgm.personal.data.MatchOutcomeSummary
import kotlinx.coroutines.launch
import java.util.Locale

private data class Destination(val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val destinations = listOf(
    Destination("Home", Icons.Default.Home),
    Destination("Games", Icons.Default.SportsEsports),
    Destination("Players", Icons.Default.EmojiPeople),
    Destination("Draw next game", Icons.Default.Casino),
    Destination("Matches", Icons.Default.Groups),
    Destination("Statistics", Icons.Default.BarChart),
    Destination("GameSpace", Icons.Default.TableBar),
    Destination("Categories", Icons.Default.Category),
    Destination("Locations", Icons.Default.LocationOn),
    Destination("Options", Icons.Default.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BgmApp(database: BgmDatabase) {
    val dao = remember(database) { database.homeDao() }
    val boardgameCount by dao.observeBoardgameCount().collectAsStateWithLifecycle(0)
    val matchCount by dao.observeMatchCount().collectAsStateWithLifecycle(0)
    val matches by dao.observeMatches().collectAsStateWithLifecycle(emptyList())
    val matchOutcomes by dao.observeMatchOutcomes().collectAsStateWithLifecycle(emptyList())
    val appSettings by dao.observeAppSettings().collectAsStateWithLifecycle(null)
    val outcomesByMatch = matchOutcomes.groupBy { it.matchId }
    var selected by remember { mutableIntStateOf(0) }
    var matchBoardgamePrefill by remember { mutableStateOf<Long?>(null) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val context = LocalContext.current
    val syncManager = remember(context) { BackupSyncManager(context) }
    val syncSnapshot by syncManager.snapshot.collectAsStateWithLifecycle()
    val savedBackupFileUri = appSettings?.backupFolderUri
    var dismissedSyncBannerStatus by remember { mutableStateOf<BackupSyncStatus?>(null) }
    val currentConfiguration = LocalConfiguration.current
    val appLanguage = appSettings?.language ?: DEFAULT_APP_LANGUAGE
    val uiTranslations = remember(context, appLanguage) {
        loadUiTranslations(context, appLanguage)
    }
    val localizedConfiguration = remember(currentConfiguration, appLanguage) {
        Configuration(currentConfiguration).apply {
            setLocale(Locale.forLanguageTag(appLanguage))
        }
    }

    LaunchedEffect(Unit) {
        if (dao.gameSpaceCount() == 0) {
            dao.insertGameSpace(GameSpaceEntity(name = "My GameSpace", isDefault = true))
        }
    }

    LaunchedEffect(database, syncManager) {
        withContext(Dispatchers.IO) {
            database.invalidationTracker.addObserver(syncManager.tableObserver)
        }
        try {
            awaitCancellation()
        } finally {
            withContext(NonCancellable + Dispatchers.IO) {
                database.invalidationTracker.removeObserver(syncManager.tableObserver)
            }
        }
    }

    LaunchedEffect(savedBackupFileUri) {
        withContext(Dispatchers.IO) {
            syncManager.refreshRemoteStatus(context.contentResolver, savedBackupFileUri)
        }
    }

    LaunchedEffect(syncSnapshot.status) {
        if (dismissedSyncBannerStatus != null && dismissedSyncBannerStatus != syncSnapshot.status) {
            dismissedSyncBannerStatus = null
        }
    }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        scope.launch {
            withContext(Dispatchers.IO) {
                syncManager.refreshRemoteStatus(context.contentResolver, savedBackupFileUri)
            }
        }
    }

    MaterialTheme(
        colorScheme = if (isDarkTheme(appSettings?.theme ?: DEFAULT_APP_THEME)) {
            darkColorScheme()
        } else {
            lightColorScheme()
        },
    ) {
        Surface(Modifier.fillMaxSize()) {
            CompositionLocalProvider(
                LocalUiLanguage provides appLanguage,
        LocalUiTranslations provides uiTranslations,
                LocalConfiguration provides localizedConfiguration,
            ) {
                ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Column(modifier = Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                    Text(
                        "Board Game Manager",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        formatAppVersion(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                destinations.forEachIndexed { index, destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.label) },
                        selected = selected == index,
                        onClick = {
                            selected = index
                            scope.launch { drawerState.close() }
                        },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        modifier = Modifier.padding(horizontal = 12.dp),
                    )
                }
            }
        },
    ) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    listOf(4, 2, 5).forEach { destinationIndex ->
                        val destination = destinations[destinationIndex]
                        NavigationBarItem(
                            selected = selected == destinationIndex,
                            onClick = { selected = destinationIndex },
                            icon = { Icon(destination.icon, contentDescription = null) },
                            label = { Text(destination.label) },
                        )
                    }
                }
            },
            topBar = {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(destinations[selected].icon, contentDescription = null)
                            Text(destinations[selected].label)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Open navigation menu")
                        }
                    },
                )
            },
        ) { padding ->
            Column(Modifier.fillMaxSize().padding(padding)) {
                val showSyncBanner = selected != 9 &&
                    dismissedSyncBannerStatus != syncSnapshot.status &&
                    (syncSnapshot.status == BackupSyncStatus.REMOTE_NEWER ||
                        syncSnapshot.status == BackupSyncStatus.CONFLICT ||
                        syncSnapshot.status == BackupSyncStatus.UNAVAILABLE)
                if (showSyncBanner) {
                    BackupSyncBanner(
                        status = syncSnapshot.status,
                        onOpenOptions = { selected = 9 },
                        onDismiss = { dismissedSyncBannerStatus = syncSnapshot.status },
                    )
                }
                val screenModifier = Modifier.weight(1f).fillMaxWidth()
            if (selected == 1 || selected == 7) {
                CatalogScreen(
                    database = database,
                    modifier = screenModifier,
                    startInCategories = selected == 7,
                )
            } else if (selected == 6) {
                GameSpacesScreen(database, screenModifier)
            } else if (selected == 2) {
                PlayersScreen(database, screenModifier)
            } else if (selected == 3) {
                DrawNextGameScreen(
                    database = database,
                    modifier = screenModifier,
                    onCreateMatch = { boardgameId ->
                        matchBoardgamePrefill = boardgameId
                        selected = 4
                    },
                )
            } else if (selected == 4) {
                MatchesScreen(
                    database = database,
                    modifier = screenModifier,
                    initialBoardgameId = matchBoardgamePrefill,
                    onInitialBoardgameHandled = { matchBoardgamePrefill = null },
                )
            } else if (selected == 5) {
                StatisticsScreen(database, screenModifier)
            } else if (selected == 8) {
                LocationsScreen(database, screenModifier)
            } else if (selected == 9) {
                SettingsScreen(database, syncManager, screenModifier)
            } else {
                LazyColumn(
                    modifier = screenModifier,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    item {
                        Column(Modifier.fillMaxWidth()) {
                            Text(
                                if (selected == 0) "Your game night, organized" else destinations[selected].label,
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "A personal collection and match history, stored on this device.",
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            SummaryCard("Games", boardgameCount.toString(), Modifier.weight(1f))
                            SummaryCard("Matches", matchCount.toString(), Modifier.weight(1f))
                        }
                    }
                    if (selected == 0) {
                        val recentMatches = matches
                            .filter { it.match.status == "CLOSED" }
                            .sortedByDescending { it.match.endedAt ?: it.match.date }
                            .take(appSettings?.recentMatchesCount ?: DEFAULT_RECENT_MATCHES_COUNT)
                        item { Text("Recent matches", style = MaterialTheme.typography.titleLarge) }
                        if (recentMatches.isEmpty()) {
                            item {
                                Text(
                                    "No completed matches yet.",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        } else {
                            items(recentMatches, key = { "match-${it.match.id}" }) { match ->
                                HomeRecentMatchCard(match, outcomesByMatch[match.match.id].orEmpty())
                            }
                        }
                    }
                }
            }
            }
                }
            }
        }
    }
}
}

@Composable
private fun BackupSyncBanner(
    status: BackupSyncStatus,
    onOpenOptions: () -> Unit,
    onDismiss: () -> Unit,
) {
    val (containerColor, contentColor, icon, message) = when (status) {
        BackupSyncStatus.CONFLICT -> Quad(
            MaterialTheme.colorScheme.errorContainer,
            MaterialTheme.colorScheme.onErrorContainer,
            Icons.Default.Warning,
            "Sync conflict: both local data and the backup file changed.",
        )
        BackupSyncStatus.REMOTE_NEWER -> Quad(
            MaterialTheme.colorScheme.secondaryContainer,
            MaterialTheme.colorScheme.onSecondaryContainer,
            Icons.Default.CloudSync,
            "A newer backup file is available.",
        )
        else -> Quad(
            MaterialTheme.colorScheme.tertiaryContainer,
            MaterialTheme.colorScheme.onTertiaryContainer,
            Icons.Default.CloudOff,
            "Backup file cannot be accessed. Check it in Options.",
        )
    }
    Surface(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(icon, contentDescription = null)
                Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
            ) {
                TextButton(onClick = onDismiss) { Text("Dismiss") }
                TextButton(onClick = onOpenOptions) { Text("Open Options") }
            }
        }
    }
}

private data class Quad<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
private fun HomeRecentMatchCard(
    match: MatchWithDetails,
    outcomes: List<MatchOutcomeSummary>,
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    ) {
        Column {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = MaterialTheme.colorScheme.surfaceVariant,
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("MATCH STATUS", style = MaterialTheme.typography.labelLarge)
                    Text("CLOSED", style = MaterialTheme.typography.labelLarge)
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
                    Text(match.match.date, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(match.boardgame.name, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "⌖ ${match.location.name}   ▤ ${match.gameSpace.name}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    val players = match.players.joinToString { it.nickname.ifBlank { it.name } }
                    Text(
                        "Players: $players",
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                val podium = podiumPlacements(outcomes)
                val winner = winnerName(outcomes)
                when {
                    podium.isNotEmpty() -> HomePodium(podium)
                    winner != null -> HomeWinner(winner)
                }
            }
        }
    }
}

@Composable
internal fun GameCover(path: String?, gameName: String) {
    val bitmap = produceState<Bitmap?>(initialValue = null, key1 = path) {
        value = withContext(Dispatchers.IO) {
            path?.let {
                runCatching {
                    BitmapFactory.decodeFile(
                        it,
                        BitmapFactory.Options().apply { inSampleSize = 4 },
                    )
                }.getOrNull()
            }
        }
    }.value
    Surface(
        modifier = Modifier.size(width = 58.dp, height = 76.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHighest,
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap.asImageBitmap(),
                contentDescription = "Cover for $gameName",
                contentScale = ContentScale.Crop,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)),
            )
        } else {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    Icons.Default.SportsEsports,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun HomeWinner(name: String) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color(0xFFFFF8E1),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp).widthIn(max = 112.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFF9A4D0A))
            Text(
                name,
                color = Color(0xFF8A3F08),
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
internal fun HomePodium(placements: List<MatchOutcomeSummary>) {
    val displayOrder = listOf(2, 1, 3).mapNotNull { place -> placements.firstOrNull { it.place == place } }
    val colors = mapOf(
        1 to Color(0xFFFFC323),
        2 to Color(0xFFCBD5E1),
        3 to Color(0xFFFB923C),
    )
    Surface(
        modifier = Modifier.width(132.dp),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Row(
            modifier = Modifier.padding(7.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            displayOrder.forEach { placement ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        placement.nickname.ifBlank { placement.name },
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        modifier = Modifier.fillMaxWidth().height(
                            when (placement.place) {
                                1 -> 46.dp
                                2 -> 34.dp
                                else -> 27.dp
                            },
                        ),
                        color = colors[placement.place] ?: MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(topStart = 7.dp, topEnd = 7.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                placement.place.toString(),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(value, style = MaterialTheme.typography.headlineMedium)
            Text(title, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

