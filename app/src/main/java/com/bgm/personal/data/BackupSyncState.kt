package com.bgm.personal.data

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import androidx.room.InvalidationTracker
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

internal const val REMOTE_NEWER_TOLERANCE_MS = 2_000L

internal val SYNCED_DATABASE_TABLES = arrayOf(
    "categories",
    "boardgames",
    "BoardgameCategoryCrossRef",
    "game_spaces",
    "players",
    "PlayerGameSpaceCrossRef",
    "locations",
    "matches",
    "MatchPlayerCrossRef",
    "results",
    "result_placements",
)

internal enum class BackupSyncStatus {
    NOT_CONFIGURED,
    UNSYNCED,
    UP_TO_DATE,
    LOCAL_CHANGES,
    REMOTE_NEWER,
    CONFLICT,
    UNAVAILABLE,
}

internal data class RemoteBackupMetadata(
    val displayName: String? = null,
    val lastModifiedMs: Long? = null,
    val accessible: Boolean = false,
)

internal data class BackupSyncSnapshot(
    val status: BackupSyncStatus = BackupSyncStatus.NOT_CONFIGURED,
    val hasLocalChanges: Boolean = false,
    val lastSyncedAtMs: Long? = null,
    val lastSyncedRemoteModifiedMs: Long? = null,
    val remoteDisplayName: String? = null,
    val remoteModifiedMs: Long? = null,
    val isChecking: Boolean = false,
)

internal fun evaluateBackupSyncStatus(
    hasBackupFile: Boolean,
    hasLocalChanges: Boolean,
    lastSyncedAtMs: Long?,
    lastSyncedRemoteModifiedMs: Long?,
    remoteModifiedMs: Long?,
    remoteAccessible: Boolean,
): BackupSyncStatus {
    if (!hasBackupFile) return BackupSyncStatus.NOT_CONFIGURED
    if (!remoteAccessible) return BackupSyncStatus.UNAVAILABLE
    if (lastSyncedAtMs == null) return BackupSyncStatus.UNSYNCED

    val remoteIsNewer = when {
        remoteModifiedMs == null -> false
        lastSyncedRemoteModifiedMs != null -> remoteModifiedMs > lastSyncedRemoteModifiedMs
        else -> remoteModifiedMs > lastSyncedAtMs + REMOTE_NEWER_TOLERANCE_MS
    }

    return when {
        remoteIsNewer && hasLocalChanges -> BackupSyncStatus.CONFLICT
        remoteIsNewer -> BackupSyncStatus.REMOTE_NEWER
        hasLocalChanges -> BackupSyncStatus.LOCAL_CHANGES
        else -> BackupSyncStatus.UP_TO_DATE
    }
}

internal fun queryBackupFileMetadata(contentResolver: ContentResolver, uri: Uri): RemoteBackupMetadata =
    try {
        val projection = arrayOf(
            OpenableColumns.DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )
        contentResolver.query(uri, projection, null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val modifiedIndex = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                val displayName = if (nameIndex >= 0 && !cursor.isNull(nameIndex)) {
                    cursor.getString(nameIndex)?.takeIf { it.isNotBlank() }
                } else {
                    null
                }
                val lastModified = if (modifiedIndex >= 0 && !cursor.isNull(modifiedIndex)) {
                    cursor.getLong(modifiedIndex).takeIf { it > 0L }
                } else {
                    null
                }
                RemoteBackupMetadata(
                    displayName = displayName,
                    lastModifiedMs = lastModified,
                    accessible = true,
                )
            } else {
                RemoteBackupMetadata(accessible = false)
            }
        } ?: RemoteBackupMetadata(accessible = false)
    } catch (_: SecurityException) {
        RemoteBackupMetadata(accessible = false)
    } catch (_: Exception) {
        RemoteBackupMetadata(accessible = false)
    }

internal class BackupSyncManager(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val suppressInvalidation = AtomicBoolean(false)
    private val lastRestoredAtMs = AtomicLong(0L)

    private var currentBackupFileUri: String? = null
    private var lastRemoteMetadata: RemoteBackupMetadata? = null

    private val _snapshot = MutableStateFlow(BackupSyncSnapshot())
    val snapshot: StateFlow<BackupSyncSnapshot> = _snapshot.asStateFlow()

    val tableObserver = object : InvalidationTracker.Observer(SYNCED_DATABASE_TABLES) {
        override fun onInvalidated(tables: Set<String>) {
            if (suppressInvalidation.get()) return
            val restoredAt = lastRestoredAtMs.get()
            if (restoredAt > 0L && System.currentTimeMillis() - restoredAt < RESTORE_GRACE_PERIOD_MS) {
                return
            }
            if (currentBackupFileUri == null) return
            if (!hasLocalChanges()) {
                prefs.edit().putBoolean(KEY_HAS_LOCAL_CHANGES, true).apply()
                emitSnapshot()
            }
        }
    }

    fun setBackupFileUri(uri: String?) {
        if (currentBackupFileUri != uri) {
            currentBackupFileUri = uri
            lastRemoteMetadata = null
            emitSnapshot()
        }
    }

    fun markFileLinked(uri: String, metadata: RemoteBackupMetadata) {
        currentBackupFileUri = uri
        lastRemoteMetadata = metadata
        prefs.edit()
            .putBoolean(KEY_HAS_LOCAL_CHANGES, false)
            .remove(KEY_LAST_SYNCED_AT_MS)
            .remove(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS)
            .apply()
        emitSnapshot()
    }

    fun markFileRemoved() {
        currentBackupFileUri = null
        lastRemoteMetadata = null
        prefs.edit()
            .putBoolean(KEY_HAS_LOCAL_CHANGES, false)
            .remove(KEY_LAST_SYNCED_AT_MS)
            .remove(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS)
            .apply()
        emitSnapshot()
    }

    fun markBackupSaved(uri: String, metadata: RemoteBackupMetadata, nowMs: Long = System.currentTimeMillis()) {
        currentBackupFileUri = uri
        lastRemoteMetadata = metadata
        prefs.edit()
            .putBoolean(KEY_HAS_LOCAL_CHANGES, false)
            .putLong(KEY_LAST_SYNCED_AT_MS, nowMs)
            .apply {
                if (metadata.lastModifiedMs != null) {
                    putLong(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS, metadata.lastModifiedMs)
                } else {
                    remove(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS)
                }
            }
            .apply()
        emitSnapshot()
    }

    fun runRestoreOperation(block: () -> Unit) {
        suppressInvalidation.set(true)
        try {
            block()
            lastRestoredAtMs.set(System.currentTimeMillis())
        } finally {
            suppressInvalidation.set(false)
        }
    }

    fun markBackupRestored(uri: String, metadata: RemoteBackupMetadata, nowMs: Long = System.currentTimeMillis()) {
        currentBackupFileUri = uri
        lastRemoteMetadata = metadata
        prefs.edit()
            .putBoolean(KEY_HAS_LOCAL_CHANGES, false)
            .putLong(KEY_LAST_SYNCED_AT_MS, nowMs)
            .apply {
                if (metadata.lastModifiedMs != null) {
                    putLong(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS, metadata.lastModifiedMs)
                } else {
                    remove(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS)
                }
            }
            .apply()
        emitSnapshot()
    }

    fun refreshRemoteStatus(contentResolver: ContentResolver, uriString: String?) {
        currentBackupFileUri = uriString
        if (uriString == null) {
            lastRemoteMetadata = null
            emitSnapshot(isChecking = false)
            return
        }
        emitSnapshot(isChecking = true)
        val metadata = queryBackupFileMetadata(contentResolver, Uri.parse(uriString))
        if (currentBackupFileUri == uriString) {
            lastRemoteMetadata = metadata
            emitSnapshot(isChecking = false)
        }
    }

    private fun hasLocalChanges(): Boolean = prefs.getBoolean(KEY_HAS_LOCAL_CHANGES, false)

    private fun lastSyncedAtMs(): Long? =
        if (prefs.contains(KEY_LAST_SYNCED_AT_MS)) prefs.getLong(KEY_LAST_SYNCED_AT_MS, 0L) else null

    private fun lastSyncedRemoteModifiedMs(): Long? =
        if (prefs.contains(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS)) {
            prefs.getLong(KEY_LAST_SYNCED_REMOTE_MODIFIED_MS, 0L)
        } else {
            null
        }

    private fun emitSnapshot(isChecking: Boolean = false) {
        val hasFile = currentBackupFileUri != null
        val localChanges = hasLocalChanges()
        val syncedAt = lastSyncedAtMs()
        val syncedRemoteMod = lastSyncedRemoteModifiedMs()
        val remote = lastRemoteMetadata
        val status = evaluateBackupSyncStatus(
            hasBackupFile = hasFile,
            hasLocalChanges = localChanges,
            lastSyncedAtMs = syncedAt,
            lastSyncedRemoteModifiedMs = syncedRemoteMod,
            remoteModifiedMs = remote?.lastModifiedMs,
            remoteAccessible = remote?.accessible ?: true,
        )
        _snapshot.value = BackupSyncSnapshot(
            status = status,
            hasLocalChanges = localChanges,
            lastSyncedAtMs = syncedAt,
            lastSyncedRemoteModifiedMs = syncedRemoteMod,
            remoteDisplayName = remote?.displayName,
            remoteModifiedMs = remote?.lastModifiedMs,
            isChecking = isChecking,
        )
    }

    companion object {
        private const val PREFS_NAME = "bgm_backup_sync"
        private const val KEY_HAS_LOCAL_CHANGES = "has_local_changes"
        private const val KEY_LAST_SYNCED_AT_MS = "last_synced_at_ms"
        private const val KEY_LAST_SYNCED_REMOTE_MODIFIED_MS = "last_synced_remote_modified_ms"
        private const val RESTORE_GRACE_PERIOD_MS = 2_000L
    }
}
