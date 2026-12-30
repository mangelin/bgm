package com.bgm.personal.data

import android.database.Cursor
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.util.concurrent.Callable

private val backupTables = listOf(
    "categories",
    "boardgames",
    "BoardgameCategoryCrossRef",
    "game_spaces",
    "players",
    "PlayerGameSpaceCrossRef",
    "locations",
    "matches",
    "MatchPlayerCrossRef",
    "match_teams",
    "MatchTeamPlayerCrossRef",
    "results",
    "result_placements",
    "app_settings",
)

private val deleteOrder = listOf(
    "result_placements",
    "results",
    "MatchTeamPlayerCrossRef",
    "match_teams",
    "MatchPlayerCrossRef",
    "matches",
    "PlayerGameSpaceCrossRef",
    "BoardgameCategoryCrossRef",
    "players",
    "boardgames",
    "locations",
    "game_spaces",
    "categories",
    "app_settings",
)

private val insertOrder = listOf(
    "categories",
    "boardgames",
    "BoardgameCategoryCrossRef",
    "game_spaces",
    "players",
    "PlayerGameSpaceCrossRef",
    "locations",
    "matches",
    "MatchPlayerCrossRef",
    "match_teams",
    "MatchTeamPlayerCrossRef",
    "results",
    "result_placements",
    "app_settings",
)

private val autoIncrementTables = listOf(
    "categories",
    "boardgames",
    "game_spaces",
    "players",
    "locations",
    "matches",
    "match_teams",
)

internal const val BACKUP_FILE_EXTENSION = "bgmbak"
internal const val BACKUP_MIME_TYPE = "application/octet-stream"

internal data class BackupTableSummary(
    val boardgames: Int = 0,
    val players: Int = 0,
    val gameSpaces: Int = 0,
    val categories: Int = 0,
    val locations: Int = 0,
    val matches: Int = 0,
    val latestMatchDate: String? = null,
    val matchSignatures: List<String> = emptyList(),
)

internal data class BackupConflictDiff(
    val local: BackupTableSummary,
    val remote: BackupTableSummary,
    val localOnlyMatches: List<String>,
    val remoteOnlyMatches: List<String>,
)

internal fun formatMatchSignature(
    date: String,
    boardgameName: String,
    locationName: String,
    status: String,
): String = listOf(date, boardgameName, locationName, status.replace('_', ' '))
    .filter { it.isNotBlank() }
    .joinToString(" · ")

internal fun buildConflictDiff(
    local: BackupTableSummary,
    remote: BackupTableSummary,
): BackupConflictDiff = BackupConflictDiff(
    local = local,
    remote = remote,
    localOnlyMatches = multisetDifference(local.matchSignatures, remote.matchSignatures).sortedDescending(),
    remoteOnlyMatches = multisetDifference(remote.matchSignatures, local.matchSignatures).sortedDescending(),
)

private fun multisetDifference(source: List<String>, other: List<String>): List<String> {
    val remaining = other.groupingBy { it }.eachCount().toMutableMap()
    return buildList {
        source.forEach { item ->
            val count = remaining[item] ?: 0
            if (count > 0) {
                remaining[item] = count - 1
            } else {
                add(item)
            }
        }
    }
}

internal fun summarizeLocalDatabase(database: BgmDatabase): BackupTableSummary =
    database.runInTransaction(Callable {
        val sqlite = database.openHelper.readableDatabase
        fun countTable(tableName: String): Int =
            sqlite.query("SELECT COUNT(*) FROM `$tableName`").use { cursor ->
                if (cursor.moveToFirst()) cursor.getInt(0) else 0
            }

        val matchSignatures = buildList {
            sqlite.query(
                """
                SELECT m.date, b.name, l.name, m.status
                FROM matches AS m
                LEFT JOIN boardgames AS b ON b.id = m.boardgameId
                LEFT JOIN locations AS l ON l.id = m.locationId
                ORDER BY m.date DESC, m.id DESC
                """.trimIndent(),
            ).use { cursor ->
                while (cursor.moveToNext()) {
                    add(
                        formatMatchSignature(
                            date = cursor.getString(0).orEmpty(),
                            boardgameName = cursor.getString(1).orEmpty(),
                            locationName = cursor.getString(2).orEmpty(),
                            status = cursor.getString(3).orEmpty(),
                        ),
                    )
                }
            }
        }
        val latestMatchDate = sqlite.query("SELECT MAX(date) FROM matches").use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getString(0)?.takeIf { it.isNotBlank() } else null
        }

        BackupTableSummary(
            boardgames = countTable("boardgames"),
            players = countTable("players"),
            gameSpaces = countTable("game_spaces"),
            categories = countTable("categories"),
            locations = countTable("locations"),
            matches = countTable("matches"),
            latestMatchDate = latestMatchDate,
            matchSignatures = matchSignatures,
        )
    })

internal fun inspectEncryptedDatabaseBackup(encrypted: ByteArray, password: String): BackupTableSummary {
    val tables = decodeAndValidateBackupTables(encrypted, password)
    val boardgames = tables.getJSONArray("boardgames")
    val locations = tables.getJSONArray("locations")
    val matches = tables.getJSONArray("matches")

    val boardgameNames = buildMap {
        for (i in 0 until boardgames.length()) {
            val row = boardgames.getJSONObject(i)
            put(row.optLong("id"), row.optString("name"))
        }
    }
    val locationNames = buildMap {
        for (i in 0 until locations.length()) {
            val row = locations.getJSONObject(i)
            put(row.optLong("id"), row.optString("name"))
        }
    }

    var latestMatchDate: String? = null
    val matchSignatures = buildList(matches.length()) {
        for (i in 0 until matches.length()) {
            val row = matches.getJSONObject(i)
            val date = row.optString("date")
            if (date.isNotBlank() && (latestMatchDate == null || date > latestMatchDate)) {
                latestMatchDate = date
            }
            add(
                formatMatchSignature(
                    date = date,
                    boardgameName = boardgameNames[row.optLong("boardgameId")].orEmpty(),
                    locationName = locationNames[row.optLong("locationId")].orEmpty(),
                    status = row.optString("status"),
                ),
            )
        }
    }

    return BackupTableSummary(
        boardgames = boardgames.length(),
        players = tables.getJSONArray("players").length(),
        gameSpaces = tables.getJSONArray("game_spaces").length(),
        categories = tables.getJSONArray("categories").length(),
        locations = locations.length(),
        matches = matches.length(),
        latestMatchDate = latestMatchDate,
        matchSignatures = matchSignatures,
    )
}

private fun decodeAndValidateBackupTables(encrypted: ByteArray, password: String): JSONObject {
    val json = JSONObject(String(EncryptedBackup.decrypt(encrypted, password), StandardCharsets.UTF_8))
    require(json.getInt("schemaVersion") == BgmDatabase.DATABASE_VERSION) {
        "This backup was created by an incompatible version of the app."
    }
    val tables = json.getJSONObject("tables")
    require(tables.names()?.let { names -> (0 until names.length()).map(names::getString).toSet() } == backupTables.toSet()) {
        "The backup does not contain all required BGM data."
    }
    return tables
}

internal fun createEncryptedDatabaseBackup(database: BgmDatabase, password: String): ByteArray {
    val json = database.runInTransaction(Callable {
        val sqlite = database.openHelper.readableDatabase
        val tables = JSONObject()
        backupTables.forEach { tableName ->
            val rows = JSONArray()
            sqlite.query("SELECT * FROM `$tableName`").use { cursor ->
                while (cursor.moveToNext()) {
                    val row = JSONObject()
                    for (columnIndex in 0 until cursor.columnCount) {
                        row.put(cursor.getColumnName(columnIndex), cursor.valueAt(columnIndex))
                    }
                    rows.put(row)
                }
            }
            tables.put(tableName, rows)
        }
        JSONObject()
            .put("schemaVersion", BgmDatabase.DATABASE_VERSION)
            .put("tables", tables)
            .toString()
    })
    return EncryptedBackup.encrypt(json.toByteArray(StandardCharsets.UTF_8), password)
}

internal fun restoreEncryptedDatabaseBackup(database: BgmDatabase, encrypted: ByteArray, password: String) {
    val tables = decodeAndValidateBackupTables(encrypted, password)
    val rowsByTable = backupTables.associateWith { tables.getJSONArray(it) }

    // Validate all rows and column names before opening the write transaction.
    val preparedRowsByTable = backupTables.associateWith { tableName ->
        val rows = rowsByTable.getValue(tableName)
        buildList(rows.length()) {
            for (rowIndex in 0 until rows.length()) {
                val row = rows.getJSONObject(rowIndex)
                val columnNames = row.keys().asSequence().toList()
                require(columnNames.isNotEmpty() && columnNames.all { it.matches(Regex("[A-Za-z_][A-Za-z0-9_]*")) }) {
                    "Invalid database row in backup."
                }
                val values = columnNames.map { columnName -> row.opt(columnName).toSqlValue() }
                add(columnNames to values)
            }
        }
    }

    database.runInTransaction {
        val sqlite = database.openHelper.writableDatabase
        // Preserve the device-local SAF backup folder URI across restores (especially across devices).
        val localSettings = readLocalAppSettings(sqlite)

        deleteOrder.forEach { tableName -> sqlite.execSQL("DELETE FROM `$tableName`") }
        insertOrder.forEach { tableName ->
            val rows = preparedRowsByTable.getValue(tableName)
            rows.forEach { (rawColumns, rawValues) ->
                val (columnNames, values) = if (tableName == "app_settings") {
                    applyLocalBackupFolderUri(rawColumns, rawValues, localSettings?.backupFolderUri)
                } else {
                    rawColumns to rawValues
                }
                val placeholders = columnNames.joinToString(",") { "?" }
                val columns = columnNames.joinToString(",") { "`$it`" }
                sqlite.execSQL("INSERT INTO `$tableName` ($columns) VALUES ($placeholders)", values.toTypedArray())
            }
        }

        if (preparedRowsByTable.getValue("app_settings").isEmpty() && localSettings != null) {
            sqlite.execSQL(
                "INSERT INTO `app_settings` (`id`, `language`, `nextGameDrawDays`, `recentMatchesCount`, `theme`, `backupFolderUri`, `singleWinnerPoints`, `podiumFirstPoints`, `podiumSecondPoints`, `podiumThirdPoints`) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)",
                arrayOf<Any?>(
                    localSettings.id,
                    localSettings.language,
                    localSettings.nextGameDrawDays,
                    localSettings.recentMatchesCount,
                    localSettings.theme,
                    localSettings.backupFolderUri,
                    localSettings.singleWinnerPoints,
                    localSettings.podiumFirstPoints,
                    localSettings.podiumSecondPoints,
                    localSettings.podiumThirdPoints,
                ),
            )
        }

        resetAutoIncrementSequences(sqlite)
    }
}

internal fun applyLocalBackupFolderUri(
    columnNames: List<String>,
    values: List<Any?>,
    localBackupFolderUri: String?,
): Pair<List<String>, List<Any?>> {
    val index = columnNames.indexOf("backupFolderUri")
    return if (index >= 0) {
        columnNames to values.toMutableList().apply { this[index] = localBackupFolderUri }
    } else {
        (columnNames + "backupFolderUri") to (values + localBackupFolderUri)
    }
}

private fun readLocalAppSettings(sqlite: androidx.sqlite.db.SupportSQLiteDatabase): AppSettingsEntity? {
    sqlite.query(
        "SELECT `id`, `language`, `nextGameDrawDays`, `recentMatchesCount`, `theme`, `backupFolderUri`, `singleWinnerPoints`, `podiumFirstPoints`, `podiumSecondPoints`, `podiumThirdPoints` FROM `app_settings` WHERE `id` = 1 LIMIT 1",
    ).use { cursor ->
        if (!cursor.moveToFirst()) return null
        return AppSettingsEntity(
            id = cursor.getInt(0),
            language = cursor.getString(1),
            nextGameDrawDays = cursor.getInt(2),
            recentMatchesCount = cursor.getInt(3),
            theme = cursor.getString(4),
            backupFolderUri = if (cursor.isNull(5)) null else cursor.getString(5),
            singleWinnerPoints = cursor.getInt(6),
            podiumFirstPoints = cursor.getInt(7),
            podiumSecondPoints = cursor.getInt(8),
            podiumThirdPoints = cursor.getInt(9),
        )
    }
}

private fun resetAutoIncrementSequences(sqlite: androidx.sqlite.db.SupportSQLiteDatabase) {
    val hasSequenceTable = sqlite.query(
        "SELECT 1 FROM sqlite_master WHERE type = 'table' AND name = 'sqlite_sequence' LIMIT 1",
    ).use { it.moveToFirst() }
    if (!hasSequenceTable) return

    autoIncrementTables.forEach { tableName ->
        sqlite.execSQL("DELETE FROM sqlite_sequence WHERE name = ?", arrayOf(tableName))
        val maxId = sqlite.query("SELECT MAX(id) FROM `$tableName`").use { cursor ->
            if (cursor.moveToFirst() && !cursor.isNull(0)) cursor.getLong(0) else null
        }
        if (maxId != null) {
            sqlite.execSQL(
                "INSERT INTO sqlite_sequence (name, seq) VALUES (?, ?)",
                arrayOf<Any?>(tableName, maxId),
            )
        }
    }
}

private fun Cursor.valueAt(index: Int): Any? = when (getType(index)) {
    Cursor.FIELD_TYPE_NULL -> JSONObject.NULL
    Cursor.FIELD_TYPE_INTEGER -> getLong(index)
    Cursor.FIELD_TYPE_FLOAT -> getDouble(index)
    Cursor.FIELD_TYPE_STRING -> getString(index)
    Cursor.FIELD_TYPE_BLOB -> JSONObject().put("__bgm_blob", Base64.encodeToString(getBlob(index), Base64.NO_WRAP))
    else -> JSONObject.NULL
}

private fun Any?.toSqlValue(): Any? = when {
    this == null || this === JSONObject.NULL -> null
    this is JSONObject && has("__bgm_blob") -> Base64.decode(getString("__bgm_blob"), Base64.NO_WRAP)
    this is Number || this is String || this is ByteArray -> this
    this is Boolean -> if (this) 1 else 0
    else -> throw IllegalArgumentException("Invalid database value in backup.")
}
