package com.bgm.personal.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BackupSyncStateTest {
    @Test
    fun returnsNotConfiguredWhenNoFileIsSelected() {
        assertEquals(
            BackupSyncStatus.NOT_CONFIGURED,
            evaluateBackupSyncStatus(
                hasBackupFile = false,
                hasLocalChanges = true,
                lastSyncedAtMs = null,
                lastSyncedRemoteModifiedMs = null,
                remoteModifiedMs = null,
                remoteAccessible = false,
            ),
        )
    }

    @Test
    fun returnsUnavailableWhenRemoteCannotBeRead() {
        assertEquals(
            BackupSyncStatus.UNAVAILABLE,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = 5_000L,
                remoteModifiedMs = null,
                remoteAccessible = false,
            ),
        )
    }

    @Test
    fun returnsUnsyncedWhenNeverSyncedYet() {
        assertEquals(
            BackupSyncStatus.UNSYNCED,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = null,
                lastSyncedRemoteModifiedMs = null,
                remoteModifiedMs = 5_000L,
                remoteAccessible = true,
            ),
        )
    }

    @Test
    fun returnsUpToDateWhenCleanAndRemoteUnchanged() {
        assertEquals(
            BackupSyncStatus.UP_TO_DATE,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = 5_000L,
                remoteModifiedMs = 5_000L,
                remoteAccessible = true,
            ),
        )
    }

    @Test
    fun returnsLocalChangesWhenDirtyAndRemoteUnchanged() {
        assertEquals(
            BackupSyncStatus.LOCAL_CHANGES,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = true,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = 5_000L,
                remoteModifiedMs = 5_000L,
                remoteAccessible = true,
            ),
        )
    }

    @Test
    fun returnsRemoteNewerWhenCleanAndRemoteModifiedAdvanced() {
        assertEquals(
            BackupSyncStatus.REMOTE_NEWER,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = 5_000L,
                remoteModifiedMs = 5_001L,
                remoteAccessible = true,
            ),
        )
    }

    @Test
    fun returnsConflictWhenDirtyAndRemoteModifiedAdvanced() {
        assertEquals(
            BackupSyncStatus.CONFLICT,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = true,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = 5_000L,
                remoteModifiedMs = 6_000L,
                remoteAccessible = true,
            ),
        )
    }

    @Test
    fun fallsBackToLocalSyncTimestampWithToleranceWhenPreviousRemoteTimestampMissing() {
        assertEquals(
            BackupSyncStatus.UP_TO_DATE,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = null,
                remoteModifiedMs = 10_000L + REMOTE_NEWER_TOLERANCE_MS,
                remoteAccessible = true,
            ),
        )
        assertEquals(
            BackupSyncStatus.REMOTE_NEWER,
            evaluateBackupSyncStatus(
                hasBackupFile = true,
                hasLocalChanges = false,
                lastSyncedAtMs = 10_000L,
                lastSyncedRemoteModifiedMs = null,
                remoteModifiedMs = 10_000L + REMOTE_NEWER_TOLERANCE_MS + 1L,
                remoteAccessible = true,
            ),
        )
    }
}
