package com.bgm.personal.data

import org.junit.Assert.assertEquals
import org.junit.Test

class DatabaseBackupHelpersTest {
    @Test
    fun applyLocalBackupFolderUriOverridesExistingValue() {
        val (columns, values) = applyLocalBackupFolderUri(
            columnNames = listOf("id", "language", "backupFolderUri"),
            values = listOf(1L, "it", "content://other-device/tree"),
            localBackupFolderUri = "content://this-device/tree",
        )
        assertEquals(listOf("id", "language", "backupFolderUri"), columns)
        assertEquals(listOf(1L, "it", "content://this-device/tree"), values)
    }

    @Test
    fun applyLocalBackupFolderUriAppendsColumnWhenMissingAndPreservesNull() {
        val (columns, values) = applyLocalBackupFolderUri(
            columnNames = listOf("id", "language"),
            values = listOf(1L, "en"),
            localBackupFolderUri = null,
        )
        assertEquals(listOf("id", "language", "backupFolderUri"), columns)
        assertEquals(listOf(1L, "en", null), values)
    }

    @Test
    fun formatMatchSignatureJoinsFieldsAndReplacesStatusUnderscore() {
        assertEquals(
            "2026-12-23 · Catan · Home · IN PROGRESS",
            formatMatchSignature("2026-12-23", "Catan", "Home", "IN_PROGRESS"),
        )
    }

    @Test
    fun buildConflictDiffHandlesMultisetDuplicatesAndSortsDescending() {
        val local = BackupTableSummary(
            matches = 3,
            latestMatchDate = "2026-12-23",
            matchSignatures = listOf(
                "2026-12-20 · Catan · Home · CLOSED",
                "2026-12-20 · Catan · Home · CLOSED",
                "2026-12-23 · Carcassonne · Home · CLOSED",
            ),
        )
        val remote = BackupTableSummary(
            matches = 2,
            latestMatchDate = "2026-12-22",
            matchSignatures = listOf(
                "2026-12-20 · Catan · Home · CLOSED",
                "2026-12-22 · Azul · Club · CLOSED",
            ),
        )

        val diff = buildConflictDiff(local, remote)

        assertEquals(
            listOf(
                "2026-12-23 · Carcassonne · Home · CLOSED",
                "2026-12-20 · Catan · Home · CLOSED",
            ),
            diff.localOnlyMatches,
        )
        assertEquals(
            listOf("2026-12-22 · Azul · Club · CLOSED"),
            diff.remoteOnlyMatches,
        )
    }
}
