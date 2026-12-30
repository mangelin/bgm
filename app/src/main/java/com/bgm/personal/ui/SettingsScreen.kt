package com.bgm.personal.ui

import android.content.ContentResolver
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bgm.personal.BuildConfig
import com.bgm.personal.data.AppSettingsEntity
import com.bgm.personal.data.BACKUP_FILE_EXTENSION
import com.bgm.personal.data.BACKUP_MIME_TYPE
import com.bgm.personal.data.BackupConflictDiff
import com.bgm.personal.data.BackupSyncManager
import com.bgm.personal.data.BackupSyncStatus
import com.bgm.personal.data.BgmDatabase
import com.bgm.personal.data.EncryptedBackup
import com.bgm.personal.data.buildConflictDiff
import com.bgm.personal.data.createEncryptedDatabaseBackup
import com.bgm.personal.data.inspectEncryptedDatabaseBackup
import com.bgm.personal.data.queryBackupFileMetadata
import com.bgm.personal.data.restoreEncryptedDatabaseBackup
import com.bgm.personal.data.summarizeLocalDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

private const val DEFAULT_BACKUP_FILE_NAME = "bgm-backup.$BACKUP_FILE_EXTENSION"
private const val MAX_CONFLICT_MATCH_PREVIEW = 5

@Composable
internal fun SettingsScreen(
    database: BgmDatabase,
    syncManager: BackupSyncManager,
    modifier: Modifier = Modifier,
) {
    val dao = remember(database) { database.homeDao() }
    val settings by dao.observeAppSettings().collectAsState(null)
    val syncSnapshot by syncManager.snapshot.collectAsStateWithLifecycle()
    val savedCount = settings?.recentMatchesCount ?: DEFAULT_RECENT_MATCHES_COUNT
    val savedDrawDays = settings?.nextGameDrawDays ?: DEFAULT_NEXT_GAME_DRAW_DAYS
    val savedSingleWinnerPoints = settings?.singleWinnerPoints ?: DEFAULT_SINGLE_WINNER_POINTS
    val savedPodiumFirstPoints = settings?.podiumFirstPoints ?: DEFAULT_PODIUM_FIRST_POINTS
    val savedPodiumSecondPoints = settings?.podiumSecondPoints ?: DEFAULT_PODIUM_SECOND_POINTS
    val savedPodiumThirdPoints = settings?.podiumThirdPoints ?: DEFAULT_PODIUM_THIRD_POINTS
    val savedLanguage = settings?.language ?: DEFAULT_APP_LANGUAGE
    val savedTheme = settings?.theme ?: DEFAULT_APP_THEME
    val savedBackupFileUri = settings?.backupFolderUri
    var selectedCount by remember(savedCount) { mutableIntStateOf(savedCount) }
    var selectedDrawDays by remember(savedDrawDays) { mutableIntStateOf(savedDrawDays) }
    var singleWinnerPointsText by remember(savedSingleWinnerPoints) { mutableStateOf(savedSingleWinnerPoints.toString()) }
    var podiumFirstPointsText by remember(savedPodiumFirstPoints) { mutableStateOf(savedPodiumFirstPoints.toString()) }
    var podiumSecondPointsText by remember(savedPodiumSecondPoints) { mutableStateOf(savedPodiumSecondPoints.toString()) }
    var podiumThirdPointsText by remember(savedPodiumThirdPoints) { mutableStateOf(savedPodiumThirdPoints.toString()) }
    var selectedLanguage by remember(savedLanguage) { mutableStateOf(savedLanguage) }
    var selectedTheme by remember(savedTheme) { mutableStateOf(savedTheme) }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val backupFileDisplayName = syncSnapshot.remoteDisplayName
        ?: savedBackupFileUri?.let { Uri.parse(it).lastPathSegment?.takeIf(String::isNotBlank) }

    var passwordPurpose by remember { mutableStateOf<BackupPurpose?>(null) }
    var backupPassword by remember { mutableStateOf("") }
    var backupPasswordConfirmation by remember { mutableStateOf("") }
    var pendingCreatePassword by remember { mutableStateOf<String?>(null) }
    var conflictDiff by remember { mutableStateOf<BackupConflictDiff?>(null) }
    var pendingConflictPassword by remember { mutableStateOf<String?>(null) }
    var pendingConflictRemoteBytes by remember { mutableStateOf<ByteArray?>(null) }
    var safetyCopyStatus by remember { mutableStateOf<String?>(null) }
    var backupBusy by remember { mutableStateOf(false) }
    var backupStatus by remember { mutableStateOf<String?>(null) }

    fun clearConflictState() {
        conflictDiff = null
        pendingConflictPassword = null
        pendingConflictRemoteBytes = null
        safetyCopyStatus = null
    }

    fun updateSettings(transform: (AppSettingsEntity) -> AppSettingsEntity) {
        scope.launch {
            val current = dao.getAppSettings() ?: AppSettingsEntity()
            dao.saveAppSettings(transform(current))
        }
    }

    fun persistBackupFileUri(uri: Uri) {
        val flags = Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
        runCatching { context.contentResolver.takePersistableUriPermission(uri, flags) }
            .onFailure {
                runCatching {
                    context.contentResolver.takePersistableUriPermission(
                        uri,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION,
                    )
                }
            }
        updateSettings { it.copy(backupFolderUri = uri.toString()) }
    }

    fun clearPendingBackupState() {
        passwordPurpose = null
        backupPassword = ""
        backupPasswordConfirmation = ""
    }

    val createBackupLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
    ) { uri ->
        val password = pendingCreatePassword
        pendingCreatePassword = null
        if (uri == null || password == null) {
            return@rememberLauncherForActivityResult
        }
        persistBackupFileUri(uri)
        scope.launch {
            backupBusy = true
            backupStatus = null
            try {
                withContext(Dispatchers.IO) {
                    val encryptedBackup = createEncryptedDatabaseBackup(database, password)
                    openBackupOutputStream(context.contentResolver, uri)
                        ?.use { it.write(encryptedBackup) }
                        ?: error("Could not write the backup file.")
                    val metadata = queryBackupFileMetadata(context.contentResolver, uri)
                    syncManager.markBackupSaved(uri.toString(), metadata)
                }
                backupStatus = "Encrypted backup created."
            } catch (error: Exception) {
                backupStatus = "Backup failed: ${error.message ?: "unknown error"}"
            } finally {
                backupBusy = false
            }
        }
    }

    val selectBackupFileLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            persistBackupFileUri(uri)
            scope.launch {
                val metadata = withContext(Dispatchers.IO) {
                    queryBackupFileMetadata(context.contentResolver, uri)
                }
                syncManager.markFileLinked(uri.toString(), metadata)
                backupStatus = "Backup file selected."
            }
        }
    }

    val exportSafetyCopyLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument(BACKUP_MIME_TYPE),
    ) { uri ->
        val password = pendingConflictPassword
        if (uri == null || password == null) return@rememberLauncherForActivityResult
        scope.launch {
            backupBusy = true
            safetyCopyStatus = null
            try {
                withContext(Dispatchers.IO) {
                    val encryptedBackup = createEncryptedDatabaseBackup(database, password)
                    openBackupOutputStream(context.contentResolver, uri)
                        ?.use { it.write(encryptedBackup) }
                        ?: error("Could not write the safety copy.")
                }
                safetyCopyStatus = "Safety copy saved."
            } catch (error: Exception) {
                safetyCopyStatus = "Backup failed: ${error.message ?: "unknown error"}"
            } finally {
                backupBusy = false
            }
        }
    }

    Column(
        modifier = modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("Language", style = MaterialTheme.typography.titleLarge)
        @OptIn(ExperimentalLayoutApi::class)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedLanguage == ITALIAN_LANGUAGE,
                onClick = {
                    selectedLanguage = ITALIAN_LANGUAGE
                    updateSettings { it.copy(language = ITALIAN_LANGUAGE) }
                },
                label = { Text("Italiano") },
            )
            FilterChip(
                selected = selectedLanguage == ENGLISH_LANGUAGE,
                onClick = {
                    selectedLanguage = ENGLISH_LANGUAGE
                    updateSettings { it.copy(language = ENGLISH_LANGUAGE) }
                },
                label = { Text("English") },
            )
            FilterChip(
                selected = selectedLanguage == GERMAN_LANGUAGE,
                onClick = {
                    selectedLanguage = GERMAN_LANGUAGE
                    updateSettings { it.copy(language = GERMAN_LANGUAGE) }
                },
                label = { Text("Deutsch") },
            )
            FilterChip(
                selected = selectedLanguage == FRENCH_LANGUAGE,
                onClick = {
                    selectedLanguage = FRENCH_LANGUAGE
                    updateSettings { it.copy(language = FRENCH_LANGUAGE) }
                },
                label = { Text("Français") },
            )
        }
        Text("Theme", style = MaterialTheme.typography.titleLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(
                selected = selectedTheme == APP_THEME_LIGHT,
                onClick = {
                    selectedTheme = APP_THEME_LIGHT
                    updateSettings { it.copy(theme = APP_THEME_LIGHT) }
                },
                label = { Text("Light") },
            )
            FilterChip(
                selected = selectedTheme == APP_THEME_DARK,
                onClick = {
                    selectedTheme = APP_THEME_DARK
                    updateSettings { it.copy(theme = APP_THEME_DARK) }
                },
                label = { Text("Dark") },
            )
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text("Encrypted backup", style = MaterialTheme.typography.titleLarge)
        Text(
            "Choose the encrypted backup file on Google Drive, Dropbox, or device storage. The active database stays on this device, and the password is requested each time and never saved.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = when (syncSnapshot.status) {
                    BackupSyncStatus.CONFLICT -> MaterialTheme.colorScheme.errorContainer
                    BackupSyncStatus.REMOTE_NEWER -> MaterialTheme.colorScheme.secondaryContainer
                    BackupSyncStatus.UNAVAILABLE -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.surfaceContainerLow
                },
            ),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("Database backup file", style = MaterialTheme.typography.labelLarge)
                Text(
                    backupFileDisplayName ?: "No file selected",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (backupFileDisplayName == null) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (savedBackupFileUri != null) {
                    Text(
                        syncStatusLabel(syncSnapshot.status),
                        style = MaterialTheme.typography.bodySmall,
                        color = when (syncSnapshot.status) {
                            BackupSyncStatus.CONFLICT -> MaterialTheme.colorScheme.onErrorContainer
                            BackupSyncStatus.REMOTE_NEWER -> MaterialTheme.colorScheme.onSecondaryContainer
                            BackupSyncStatus.UNAVAILABLE -> MaterialTheme.colorScheme.onTertiaryContainer
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                    )
                    syncSnapshot.lastSyncedAtMs?.let { syncedAt ->
                        Text(
                            "Last sync: ${formatEpochTimestamp(syncedAt)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    syncSnapshot.remoteModifiedMs?.let { remoteModified ->
                        Text(
                            "File modified: ${formatEpochTimestamp(remoteModified)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (syncSnapshot.status == BackupSyncStatus.CONFLICT) {
                        Button(
                            onClick = {
                                backupPassword = ""
                                passwordPurpose = BackupPurpose.COMPARE_CONFLICT
                            },
                            enabled = !backupBusy,
                            modifier = Modifier.padding(top = 4.dp),
                        ) { Text("Compare & resolve conflict") }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = { selectBackupFileLauncher.launch(arrayOf("*/*")) },
                enabled = !backupBusy,
            ) { Text("Select existing file") }
            OutlinedButton(
                onClick = {
                    backupPassword = ""
                    backupPasswordConfirmation = ""
                    passwordPurpose = BackupPurpose.CREATE_NEW_FILE
                },
                enabled = !backupBusy,
            ) { Text("Create new file") }
        }
        if (savedBackupFileUri != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                syncManager.refreshRemoteStatus(context.contentResolver, savedBackupFileUri)
                            }
                        }
                    },
                    enabled = !backupBusy && !syncSnapshot.isChecking,
                ) { Text(if (syncSnapshot.isChecking) "Checking…" else "Check now") }
                TextButton(
                    onClick = {
                        updateSettings { it.copy(backupFolderUri = null) }
                        syncManager.markFileRemoved()
                        backupStatus = null
                    },
                    enabled = !backupBusy,
                ) { Text("Remove file location") }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    backupPassword = ""
                    backupPasswordConfirmation = ""
                    passwordPurpose = BackupPurpose.EXPORT_TO_LINKED
                },
                enabled = !backupBusy && savedBackupFileUri != null,
            ) { Text("Save backup") }
            Button(
                onClick = {
                    backupPassword = ""
                    passwordPurpose = BackupPurpose.RESTORE_FROM_LINKED
                },
                enabled = !backupBusy && savedBackupFileUri != null,
            ) { Text("Restore backup") }
        }
        backupStatus?.let { Text(it, color = MaterialTheme.colorScheme.onSurfaceVariant) }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

        Text("Home", style = MaterialTheme.typography.titleLarge)
        Text(
            "Number of latest completed matches shown on the Home screen",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("$selectedCount matches", style = MaterialTheme.typography.headlineSmall)
        Slider(
            value = selectedCount.toFloat(),
            onValueChange = { selectedCount = it.roundToInt() },
            valueRange = MIN_RECENT_MATCHES_COUNT.toFloat()..MAX_RECENT_MATCHES_COUNT.toFloat(),
            steps = MAX_RECENT_MATCHES_COUNT - MIN_RECENT_MATCHES_COUNT - 1,
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Choose from $MIN_RECENT_MATCHES_COUNT to $MAX_RECENT_MATCHES_COUNT matches.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        Text("Next game", style = MaterialTheme.typography.titleLarge)
        Text(
            "Skip games played in the recent period when drawing the next game.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text("$selectedDrawDays days", style = MaterialTheme.typography.headlineSmall)
        Slider(
            value = selectedDrawDays.toFloat(),
            onValueChange = { selectedDrawDays = it.roundToInt() },
            valueRange = MIN_NEXT_GAME_DRAW_DAYS.toFloat()..MAX_NEXT_GAME_DRAW_DAYS.toFloat(),
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "Choose from $MIN_NEXT_GAME_DRAW_DAYS to $MAX_NEXT_GAME_DRAW_DAYS days.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )

        val singleWinnerPoints = singleWinnerPointsText.toIntOrNull()
        val podiumFirstPoints = podiumFirstPointsText.toIntOrNull()
        val podiumSecondPoints = podiumSecondPointsText.toIntOrNull()
        val podiumThirdPoints = podiumThirdPointsText.toIntOrNull()
        val pointsValid = singleWinnerPoints != null && isValidMatchPoints(singleWinnerPoints) &&
            podiumFirstPoints != null && isValidMatchPoints(podiumFirstPoints) &&
            podiumSecondPoints != null && isValidMatchPoints(podiumSecondPoints) &&
            podiumThirdPoints != null && isValidMatchPoints(podiumThirdPoints)
        val hasChanges = selectedCount != savedCount ||
            selectedDrawDays != savedDrawDays ||
            singleWinnerPoints != savedSingleWinnerPoints ||
            podiumFirstPoints != savedPodiumFirstPoints ||
            podiumSecondPoints != savedPodiumSecondPoints ||
            podiumThirdPoints != savedPodiumThirdPoints

        Text("Match points", style = MaterialTheme.typography.titleLarge)
        Text(
            "Configure points awarded for single winner and podium matches.",
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedTextField(
            value = singleWinnerPointsText,
            onValueChange = { singleWinnerPointsText = it.filter(Char::isDigit).take(2) },
            label = { Text("Single winner points") },
            singleLine = true,
            isError = singleWinnerPoints == null || !isValidMatchPoints(singleWinnerPoints),
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = podiumFirstPointsText,
                onValueChange = { podiumFirstPointsText = it.filter(Char::isDigit).take(2) },
                label = { Text("1st place") },
                singleLine = true,
                isError = podiumFirstPoints == null || !isValidMatchPoints(podiumFirstPoints),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = podiumSecondPointsText,
                onValueChange = { podiumSecondPointsText = it.filter(Char::isDigit).take(2) },
                label = { Text("2nd place") },
                singleLine = true,
                isError = podiumSecondPoints == null || !isValidMatchPoints(podiumSecondPoints),
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = podiumThirdPointsText,
                onValueChange = { podiumThirdPointsText = it.filter(Char::isDigit).take(2) },
                label = { Text("3rd place") },
                singleLine = true,
                isError = podiumThirdPoints == null || !isValidMatchPoints(podiumThirdPoints),
                modifier = Modifier.weight(1f),
            )
        }
        Text(
            "Choose from $MIN_MATCH_POINTS to $MAX_MATCH_POINTS points.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Button(
            enabled = hasChanges && pointsValid,
            onClick = {
                updateSettings {
                    it.copy(
                        recentMatchesCount = selectedCount,
                        nextGameDrawDays = selectedDrawDays,
                        singleWinnerPoints = singleWinnerPoints!!,
                        podiumFirstPoints = podiumFirstPoints!!,
                        podiumSecondPoints = podiumSecondPoints!!,
                        podiumThirdPoints = podiumThirdPoints!!,
                    )
                }
            },
        ) {
            Text("Save settings")
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            formatAppVersion(BuildConfig.VERSION_NAME, BuildConfig.VERSION_CODE),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }

    passwordPurpose?.let { purpose ->
        val isExport = purpose == BackupPurpose.CREATE_NEW_FILE || purpose == BackupPurpose.EXPORT_TO_LINKED
        val dialogTitle = when (purpose) {
            BackupPurpose.CREATE_NEW_FILE -> "Create backup file"
            BackupPurpose.EXPORT_TO_LINKED -> "Save encrypted backup"
            BackupPurpose.RESTORE_FROM_LINKED -> "Restore encrypted backup"
            BackupPurpose.COMPARE_CONFLICT -> "Compare local & backup file"
        }
        val dialogMessage = when (purpose) {
            BackupPurpose.CREATE_NEW_FILE ->
                "After confirming, choose where to save the file (Google Drive, Dropbox, or device storage)."
            BackupPurpose.EXPORT_TO_LINKED ->
                "This updates the selected backup file with the current encrypted database."
            BackupPurpose.RESTORE_FROM_LINKED ->
                "Restoring replaces all data currently stored on this device."
            BackupPurpose.COMPARE_CONFLICT ->
                "Enter the backup password to preview differences without changing any data."
        }
        val conflictWarning = when (purpose) {
            BackupPurpose.EXPORT_TO_LINKED -> when (syncSnapshot.status) {
                BackupSyncStatus.REMOTE_NEWER, BackupSyncStatus.CONFLICT ->
                    "The backup file is newer than your last sync. Saving will overwrite those changes."
                else -> null
            }
            BackupPurpose.RESTORE_FROM_LINKED -> when (syncSnapshot.status) {
                BackupSyncStatus.LOCAL_CHANGES, BackupSyncStatus.CONFLICT ->
                    "You have unsaved local changes that will be overwritten."
                else -> null
            }
            BackupPurpose.CREATE_NEW_FILE, BackupPurpose.COMPARE_CONFLICT -> null
        }
        val confirmLabel = when (purpose) {
            BackupPurpose.CREATE_NEW_FILE -> "Choose location"
            BackupPurpose.EXPORT_TO_LINKED -> "Save backup"
            BackupPurpose.RESTORE_FROM_LINKED -> "Restore data"
            BackupPurpose.COMPARE_CONFLICT -> "Compare"
        }

        AlertDialog(
            onDismissRequest = { clearPendingBackupState() },
            title = { Text(dialogTitle) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(dialogMessage)
                    conflictWarning?.let { warning ->
                        Text(
                            warning,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    OutlinedTextField(
                        value = backupPassword,
                        onValueChange = { backupPassword = it },
                        label = { Text("Backup password (at least 8 characters)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                    )
                    if (isExport) {
                        OutlinedTextField(
                            value = backupPasswordConfirmation,
                            onValueChange = { backupPasswordConfirmation = it },
                            label = { Text("Confirm password") },
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true,
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !backupBusy && backupPassword.length >= EncryptedBackup.MIN_PASSWORD_LENGTH &&
                        (!isExport || backupPassword == backupPasswordConfirmation),
                    onClick = {
                        val password = backupPassword
                        val fileUriString = savedBackupFileUri
                        clearPendingBackupState()
                        if (purpose == BackupPurpose.CREATE_NEW_FILE) {
                            pendingCreatePassword = password
                            createBackupLauncher.launch(DEFAULT_BACKUP_FILE_NAME)
                        } else {
                            scope.launch {
                                backupBusy = true
                                backupStatus = null
                                try {
                                    val uri = Uri.parse(requireNotNull(fileUriString))
                                    if (purpose == BackupPurpose.COMPARE_CONFLICT) {
                                        val (diff, encryptedBackup) = withContext(Dispatchers.IO) {
                                            val remoteBytes = context.contentResolver.openInputStream(uri)
                                                ?.use { it.readBytes() }
                                                ?: error("Could not read the selected backup file.")
                                            val remoteSummary = inspectEncryptedDatabaseBackup(remoteBytes, password)
                                            val localSummary = summarizeLocalDatabase(database)
                                            buildConflictDiff(localSummary, remoteSummary) to remoteBytes
                                        }
                                        conflictDiff = diff
                                        pendingConflictPassword = password
                                        pendingConflictRemoteBytes = encryptedBackup
                                        safetyCopyStatus = null
                                    } else {
                                        val resultMessage = withContext(Dispatchers.IO) {
                                            when (purpose) {
                                                BackupPurpose.EXPORT_TO_LINKED -> {
                                                    val encryptedBackup = createEncryptedDatabaseBackup(database, password)
                                                    openBackupOutputStream(context.contentResolver, uri)
                                                        ?.use { it.write(encryptedBackup) }
                                                        ?: error("Could not write to the selected backup file.")
                                                    val metadata = queryBackupFileMetadata(context.contentResolver, uri)
                                                    syncManager.markBackupSaved(uri.toString(), metadata)
                                                    "Encrypted backup saved."
                                                }
                                                BackupPurpose.RESTORE_FROM_LINKED -> {
                                                    val encryptedBackup = context.contentResolver.openInputStream(uri)
                                                        ?.use { it.readBytes() }
                                                        ?: error("Could not read the selected backup file.")
                                                    syncManager.runRestoreOperation {
                                                        restoreEncryptedDatabaseBackup(database, encryptedBackup, password)
                                                    }
                                                    val metadata = queryBackupFileMetadata(context.contentResolver, uri)
                                                    syncManager.markBackupRestored(uri.toString(), metadata)
                                                    "Backup restored."
                                                }
                                                BackupPurpose.CREATE_NEW_FILE, BackupPurpose.COMPARE_CONFLICT -> null
                                            }
                                        }
                                        if (resultMessage != null) {
                                            backupStatus = resultMessage
                                        }
                                    }
                                } catch (_: SecurityException) {
                                    backupStatus = "Access to the backup file expired. Select the file again."
                                } catch (error: Exception) {
                                    backupStatus = when (purpose) {
                                        BackupPurpose.COMPARE_CONFLICT ->
                                            "Could not compare backup: ${error.message ?: "unknown error"}"
                                        BackupPurpose.EXPORT_TO_LINKED, BackupPurpose.CREATE_NEW_FILE ->
                                            "Backup failed: ${error.message ?: "unknown error"}"
                                        BackupPurpose.RESTORE_FROM_LINKED ->
                                            "Restore failed: ${error.message ?: "unknown error"}"
                                    }
                                } finally {
                                    backupBusy = false
                                }
                            }
                        }
                    },
                ) { Text(confirmLabel) }
            },
            dismissButton = {
                TextButton(onClick = { clearPendingBackupState() }) { Text("Cancel") }
            },
        )
    }

    conflictDiff?.let { diff ->
        ConflictResolutionDialog(
            diff = diff,
            busy = backupBusy,
            safetyCopyStatus = safetyCopyStatus,
            onDismiss = { clearConflictState() },
            onExportSafetyCopy = {
                val timestamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(Date())
                exportSafetyCopyLauncher.launch("bgm-local-copy-$timestamp.$BACKUP_FILE_EXTENSION")
            },
            onKeepLocal = {
                val password = pendingConflictPassword
                val fileUriString = savedBackupFileUri
                clearConflictState()
                if (password != null && fileUriString != null) {
                    scope.launch {
                        backupBusy = true
                        backupStatus = null
                        try {
                            val uri = Uri.parse(fileUriString)
                            withContext(Dispatchers.IO) {
                                val encryptedBackup = createEncryptedDatabaseBackup(database, password)
                                openBackupOutputStream(context.contentResolver, uri)
                                    ?.use { it.write(encryptedBackup) }
                                    ?: error("Could not write to the selected backup file.")
                                val metadata = queryBackupFileMetadata(context.contentResolver, uri)
                                syncManager.markBackupSaved(uri.toString(), metadata)
                            }
                            backupStatus = "Encrypted backup saved."
                        } catch (_: SecurityException) {
                            backupStatus = "Access to the backup file expired. Select the file again."
                        } catch (error: Exception) {
                            backupStatus = "Backup failed: ${error.message ?: "unknown error"}"
                        } finally {
                            backupBusy = false
                        }
                    }
                }
            },
            onKeepRemote = {
                val password = pendingConflictPassword
                val remoteBytes = pendingConflictRemoteBytes
                val fileUriString = savedBackupFileUri
                clearConflictState()
                if (password != null && remoteBytes != null && fileUriString != null) {
                    scope.launch {
                        backupBusy = true
                        backupStatus = null
                        try {
                            val uri = Uri.parse(fileUriString)
                            withContext(Dispatchers.IO) {
                                syncManager.runRestoreOperation {
                                    restoreEncryptedDatabaseBackup(database, remoteBytes, password)
                                }
                                val metadata = queryBackupFileMetadata(context.contentResolver, uri)
                                syncManager.markBackupRestored(uri.toString(), metadata)
                            }
                            backupStatus = "Backup restored."
                        } catch (error: Exception) {
                            backupStatus = "Restore failed: ${error.message ?: "unknown error"}"
                        } finally {
                            backupBusy = false
                        }
                    }
                }
            },
        )
    }
}

@Composable
private fun ConflictResolutionDialog(
    diff: BackupConflictDiff,
    busy: Boolean,
    safetyCopyStatus: String?,
    onDismiss: () -> Unit,
    onExportSafetyCopy: () -> Unit,
    onKeepLocal: () -> Unit,
    onKeepRemote: () -> Unit,
) {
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
                Text("Compare local & backup file", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Review both versions before deciding which one to keep. You can also export a safety copy of this device first.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )

                Row(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        "Data",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1.4f),
                    )
                    Text(
                        "This device",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        "Backup file",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f),
                    )
                }
                HorizontalDivider()
                ConflictCountRow("Matches", diff.local.matches.toString(), diff.remote.matches.toString())
                ConflictCountRow("Games", diff.local.boardgames.toString(), diff.remote.boardgames.toString())
                ConflictCountRow("Players", diff.local.players.toString(), diff.remote.players.toString())
                ConflictCountRow("GameSpaces", diff.local.gameSpaces.toString(), diff.remote.gameSpaces.toString())
                ConflictCountRow("Categories", diff.local.categories.toString(), diff.remote.categories.toString())
                ConflictCountRow("Locations", diff.local.locations.toString(), diff.remote.locations.toString())
                ConflictCountRow(
                    "Latest match",
                    diff.local.latestMatchDate ?: "—",
                    diff.remote.latestMatchDate ?: "—",
                )

                if (diff.localOnlyMatches.isNotEmpty()) {
                    ConflictMatchList("Only on this device", diff.localOnlyMatches)
                }
                if (diff.remoteOnlyMatches.isNotEmpty()) {
                    ConflictMatchList("Only in backup file", diff.remoteOnlyMatches)
                }
                if (
                    diff.localOnlyMatches.isEmpty() &&
                    diff.remoteOnlyMatches.isEmpty() &&
                    diff.local.matches == diff.remote.matches &&
                    diff.local.boardgames == diff.remote.boardgames &&
                    diff.local.players == diff.remote.players &&
                    diff.local.gameSpaces == diff.remote.gameSpaces &&
                    diff.local.categories == diff.remote.categories &&
                    diff.local.locations == diff.remote.locations
                ) {
                    Text(
                        "Counts and match list appear identical.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }

                safetyCopyStatus?.let {
                    Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                }

                HorizontalDivider()

                OutlinedButton(
                    onClick = onExportSafetyCopy,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Export safety copy") }
                Button(
                    onClick = onKeepLocal,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Keep this device") }
                Button(
                    onClick = onKeepRemote,
                    enabled = !busy,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Keep backup file") }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss, enabled = !busy) { Text("Cancel") }
                }
            }
        }
    }
}

@Composable
private fun ConflictCountRow(label: String, localValue: String, remoteValue: String) {
    val differs = localValue != remoteValue
    val valueColor = if (differs) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
    val weight = if (differs) FontWeight.SemiBold else FontWeight.Normal
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1.4f))
        Text(
            localValue,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = weight,
            color = valueColor,
            modifier = Modifier.weight(1f),
        )
        Text(
            remoteValue,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = weight,
            color = valueColor,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun ConflictMatchList(title: String, matches: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
        matches.take(MAX_CONFLICT_MATCH_PREVIEW).forEach { entry ->
            Text(
                "• $entry",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        val remaining = matches.size - MAX_CONFLICT_MATCH_PREVIEW
        if (remaining > 0) {
            Text(
                "+$remaining more",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

private enum class BackupPurpose {
    CREATE_NEW_FILE,
    EXPORT_TO_LINKED,
    RESTORE_FROM_LINKED,
    COMPARE_CONFLICT,
}

private fun syncStatusLabel(status: BackupSyncStatus): String = when (status) {
    BackupSyncStatus.NOT_CONFIGURED -> "No file selected"
    BackupSyncStatus.UNSYNCED -> "Not synced yet — restore from this file or save current data."
    BackupSyncStatus.UP_TO_DATE -> "Up to date"
    BackupSyncStatus.LOCAL_CHANGES -> "Local changes not yet saved."
    BackupSyncStatus.REMOTE_NEWER -> "Backup file is newer than your last sync."
    BackupSyncStatus.CONFLICT -> "Conflict: both local data and backup file changed."
    BackupSyncStatus.UNAVAILABLE -> "Backup file cannot be accessed. Check permissions or select it again."
}

private fun openBackupOutputStream(contentResolver: ContentResolver, uri: Uri): OutputStream? =
    runCatching { contentResolver.openOutputStream(uri, "wt") }.getOrNull()
        ?: contentResolver.openOutputStream(uri)

private fun formatEpochTimestamp(epochMillis: Long): String =
    DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM, FormatStyle.SHORT)
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(epochMillis))
