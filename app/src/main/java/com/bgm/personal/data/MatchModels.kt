package com.bgm.personal.data

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Junction
import androidx.room.Relation

data class MatchWithDetails(
    @Embedded val match: MatchEntity,
    @Relation(parentColumn = "boardgameId", entityColumn = "id")
    val boardgame: BoardgameEntity,
    @Relation(parentColumn = "locationId", entityColumn = "id")
    val location: LocationEntity,
    @Relation(parentColumn = "gameSpaceId", entityColumn = "id")
    val gameSpace: GameSpaceEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = MatchPlayerCrossRef::class,
            parentColumn = "matchId",
            entityColumn = "playerId",
        ),
    )
    val players: List<PlayerEntity>,
)

data class MatchOutcomeSummary(
    val matchId: Long,
    val kind: String,
    val playerId: Long,
    val place: Int,
    @ColumnInfo(name = "playerName") val name: String,
    @ColumnInfo(name = "playerNickname") val nickname: String,
)

data class MatchTeamWithPlayers(
    @Embedded val team: MatchTeamEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = MatchTeamPlayerCrossRef::class,
            parentColumn = "teamId",
            entityColumn = "playerId",
        ),
    )
    val players: List<PlayerEntity>,
)
