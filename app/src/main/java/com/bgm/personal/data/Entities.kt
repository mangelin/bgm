package com.bgm.personal.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories", indices = [Index(value = ["slug"], unique = true)])
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val slug: String,
    val color: String = "#6366F1",
    val description: String = "",
)

@Entity(tableName = "boardgames", indices = [Index(value = ["name"])])
data class BoardgameEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val code: String,
    val name: String,
    val description: String = "",
    val minPlayers: Int = 1,
    val maxPlayers: Int = 4,
    val minAge: Int = 6,
    val eligibleForDraw: Boolean = true,
    val coverPath: String? = null,
)

@Entity(primaryKeys = ["boardgameId", "categoryId"])
data class BoardgameCategoryCrossRef(val boardgameId: Long, val categoryId: Long)

@Entity(tableName = "game_spaces")
data class GameSpaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val color: String = "#6366F1",
    val isDefault: Boolean = false,
)

@Entity(tableName = "players", indices = [Index(value = ["nickname"])])
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val surname: String = "",
    val nickname: String = "",
    val birthdate: String = "",
    val color: String = "#6366F1",
    @ColumnInfo(defaultValue = "''") val mail: String = "",
    @ColumnInfo(defaultValue = "'N'") val gender: String = "N",
)

@Entity(primaryKeys = ["playerId", "gameSpaceId"])
data class PlayerGameSpaceCrossRef(val playerId: Long, val gameSpaceId: Long)

@Entity(tableName = "locations")
data class LocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: String = "#6366F1",
    val note: String = "",
)

@Entity(tableName = "matches", indices = [Index("date"), Index("gameSpaceId")], foreignKeys = [
    ForeignKey(entity = BoardgameEntity::class, parentColumns = ["id"], childColumns = ["boardgameId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = GameSpaceEntity::class, parentColumns = ["id"], childColumns = ["gameSpaceId"], onDelete = ForeignKey.RESTRICT),
    ForeignKey(entity = LocationEntity::class, parentColumns = ["id"], childColumns = ["locationId"], onDelete = ForeignKey.RESTRICT),
])
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val boardgameId: Long,
    val gameSpaceId: Long,
    val locationId: Long,
    val date: String,
    val comment: String = "",
    val status: String = "SCHEDULED",
    val startedAt: String? = null,
    val endedAt: String? = null,
    @ColumnInfo(defaultValue = "0") val isTeamMatch: Boolean = false,
)

@Entity(primaryKeys = ["matchId", "playerId"], foreignKeys = [
    ForeignKey(entity = MatchEntity::class, parentColumns = ["id"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"], onDelete = ForeignKey.RESTRICT),
])
data class MatchPlayerCrossRef(val matchId: Long, val playerId: Long)

@Entity(
    tableName = "match_teams",
    indices = [Index("matchId")],
    foreignKeys = [
        ForeignKey(entity = MatchEntity::class, parentColumns = ["id"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE),
    ],
)
data class MatchTeamEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val name: String,
)

@Entity(
    primaryKeys = ["teamId", "playerId"],
    indices = [Index("playerId")],
    foreignKeys = [
        ForeignKey(entity = MatchTeamEntity::class, parentColumns = ["id"], childColumns = ["teamId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"], onDelete = ForeignKey.RESTRICT),
    ],
)
data class MatchTeamPlayerCrossRef(val teamId: Long, val playerId: Long)

@Entity(tableName = "results", foreignKeys = [ForeignKey(entity = MatchEntity::class, parentColumns = ["id"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE)])
data class ResultEntity(
    @PrimaryKey val matchId: Long,
    val kind: String,
    val resultSheetPath: String? = null,
)

@Entity(tableName = "result_placements", primaryKeys = ["matchId", "playerId"], foreignKeys = [
    ForeignKey(entity = ResultEntity::class, parentColumns = ["matchId"], childColumns = ["matchId"], onDelete = ForeignKey.CASCADE),
    ForeignKey(entity = PlayerEntity::class, parentColumns = ["id"], childColumns = ["playerId"], onDelete = ForeignKey.RESTRICT),
], indices = [Index("playerId"), Index(value = ["matchId", "place"])])
data class ResultPlacementEntity(val matchId: Long, val playerId: Long, val place: Int)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val language: String = "en",
    val nextGameDrawDays: Int = 30,
    val recentMatchesCount: Int = 5,
    val theme: String = "light",
    val backupFolderUri: String? = null,
    @ColumnInfo(defaultValue = "3") val singleWinnerPoints: Int = 3,
    @ColumnInfo(defaultValue = "3") val podiumFirstPoints: Int = 3,
    @ColumnInfo(defaultValue = "2") val podiumSecondPoints: Int = 2,
    @ColumnInfo(defaultValue = "1") val podiumThirdPoints: Int = 1,
)
