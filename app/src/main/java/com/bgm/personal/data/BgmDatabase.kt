package com.bgm.personal.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface HomeDao {
    @Query("SELECT COUNT(*) FROM boardgames") fun observeBoardgameCount(): Flow<Int>
    @Query("SELECT COUNT(*) FROM matches") fun observeMatchCount(): Flow<Int>
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeAppSettings(): Flow<AppSettingsEntity?>
    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getAppSettings(): AppSettingsEntity?
    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE)
    suspend fun saveAppSettings(settings: AppSettingsEntity)
    @Transaction
    @Query("SELECT * FROM matches ORDER BY CASE status WHEN 'SCHEDULED' THEN 0 WHEN 'IN_PROGRESS' THEN 1 ELSE 2 END, date DESC, id DESC")
    fun observeMatches(): Flow<List<MatchWithDetails>>
    @Query("SELECT * FROM locations ORDER BY name COLLATE NOCASE")
    fun observeLocations(): Flow<List<LocationEntity>>
    @androidx.room.Insert
    suspend fun insertLocation(location: LocationEntity): Long
    @Query("SELECT * FROM PlayerGameSpaceCrossRef")
    fun observePlayerGameSpaces(): Flow<List<PlayerGameSpaceCrossRef>>
    @Query("""
        SELECT rp.matchId, r.kind, rp.playerId, rp.place,
               p.name AS playerName, p.nickname AS playerNickname
        FROM result_placements AS rp
        JOIN results AS r ON r.matchId = rp.matchId
        JOIN players AS p ON p.id = rp.playerId
        ORDER BY rp.matchId, rp.place
    """)
    fun observeMatchOutcomes(): Flow<List<MatchOutcomeSummary>>
    @androidx.room.Insert
    suspend fun insertMatch(match: MatchEntity): Long
    @androidx.room.Update
    suspend fun updateMatch(match: MatchEntity)
    @androidx.room.Insert
    suspend fun insertMatchPlayers(items: List<MatchPlayerCrossRef>)
    @Query("DELETE FROM MatchPlayerCrossRef WHERE matchId = :matchId")
    suspend fun clearMatchPlayers(matchId: Long)
    @Transaction
    @Query("SELECT * FROM match_teams ORDER BY id ASC")
    fun observeMatchTeams(): Flow<List<MatchTeamWithPlayers>>
    @androidx.room.Insert
    suspend fun insertMatchTeam(team: MatchTeamEntity): Long
    @androidx.room.Insert
    suspend fun insertMatchTeamPlayers(items: List<MatchTeamPlayerCrossRef>)
    @Query("DELETE FROM match_teams WHERE matchId = :matchId")
    suspend fun clearMatchTeams(matchId: Long)
    @androidx.room.Insert
    suspend fun insertResult(result: ResultEntity)
    @androidx.room.Insert
    suspend fun insertResultPlacements(items: List<ResultPlacementEntity>)
    @Query("SELECT * FROM boardgames ORDER BY name COLLATE NOCASE") fun observeBoardgames(): Flow<List<BoardgameEntity>>
    @Query("SELECT * FROM categories ORDER BY name COLLATE NOCASE") fun observeCategories(): Flow<List<CategoryEntity>>
    @Query("SELECT * FROM players ORDER BY nickname COLLATE NOCASE, name COLLATE NOCASE")
    fun observePlayers(): Flow<List<PlayerEntity>>
    @androidx.room.Insert
    suspend fun insertPlayer(player: PlayerEntity): Long
    @androidx.room.Update
    suspend fun updatePlayer(player: PlayerEntity)
    @androidx.room.Delete
    suspend fun deletePlayer(player: PlayerEntity)
    @Query("DELETE FROM PlayerGameSpaceCrossRef WHERE playerId = :playerId")
    suspend fun clearPlayerGameSpaces(playerId: Long)
    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.IGNORE)
    suspend fun insertPlayerGameSpaces(items: List<PlayerGameSpaceCrossRef>)

    @Transaction
    suspend fun updatePlayerAndGameSpaces(player: PlayerEntity, gameSpaceIds: Set<Long>) {
        updatePlayer(player)
        clearPlayerGameSpaces(player.id)
        insertPlayerGameSpaces(gameSpaceIds.map { PlayerGameSpaceCrossRef(player.id, it) })
    }

    @Transaction
    suspend fun deletePlayerAndGameSpaces(player: PlayerEntity) {
        clearPlayerGameSpaces(player.id)
        deletePlayer(player)
    }
    @Query("SELECT categoryId FROM BoardgameCategoryCrossRef WHERE boardgameId = :boardgameId") suspend fun categoryIds(boardgameId: Long): List<Long>
    @Query("SELECT categoryId FROM BoardgameCategoryCrossRef WHERE boardgameId = :boardgameId") fun observeCategoryIds(boardgameId: Long): Flow<List<Long>>
    @androidx.room.Insert suspend fun insertCategory(category: CategoryEntity): Long
    @androidx.room.Update suspend fun updateCategory(category: CategoryEntity)
    @androidx.room.Delete suspend fun deleteCategory(category: CategoryEntity)
    @androidx.room.Insert suspend fun insertBoardgame(boardgame: BoardgameEntity): Long
    @androidx.room.Update suspend fun updateBoardgame(boardgame: BoardgameEntity)
    @androidx.room.Delete suspend fun deleteBoardgame(boardgame: BoardgameEntity)
    @androidx.room.Insert(onConflict = androidx.room.OnConflictStrategy.REPLACE) suspend fun setBoardgameCategories(items: List<BoardgameCategoryCrossRef>)
    @Query("DELETE FROM BoardgameCategoryCrossRef WHERE boardgameId = :boardgameId") suspend fun clearBoardgameCategories(boardgameId: Long)

    @Transaction
    suspend fun deleteBoardgameAndCategories(boardgame: BoardgameEntity) {
        clearBoardgameCategories(boardgame.id)
        deleteBoardgame(boardgame)
    }
    @Query("SELECT * FROM game_spaces ORDER BY isDefault DESC, name COLLATE NOCASE")
    fun observeGameSpaces(): Flow<List<GameSpaceEntity>>
    @Query("SELECT * FROM game_spaces WHERE isDefault = 1 LIMIT 1")
    suspend fun getDefaultGameSpace(): GameSpaceEntity?
    @Query("SELECT COUNT(*) FROM game_spaces") suspend fun gameSpaceCount(): Int
    @androidx.room.Insert suspend fun insertGameSpace(space: GameSpaceEntity): Long
    @androidx.room.Update suspend fun updateGameSpace(space: GameSpaceEntity)
    @androidx.room.Delete suspend fun deleteGameSpace(space: GameSpaceEntity)
}

@Database(
    entities = [
        CategoryEntity::class, BoardgameEntity::class, BoardgameCategoryCrossRef::class,
        GameSpaceEntity::class, PlayerEntity::class, PlayerGameSpaceCrossRef::class,
        LocationEntity::class, MatchEntity::class, MatchPlayerCrossRef::class,
        MatchTeamEntity::class, MatchTeamPlayerCrossRef::class,
        ResultEntity::class, ResultPlacementEntity::class, AppSettingsEntity::class,
    ],
    version = BgmDatabase.DATABASE_VERSION,
    exportSchema = true,
)
abstract class BgmDatabase : RoomDatabase() {
    abstract fun homeDao(): HomeDao

    companion object {
        const val DATABASE_VERSION = 7

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE players ADD COLUMN mail TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE players ADD COLUMN gender TEXT NOT NULL DEFAULT 'N'")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN recentMatchesCount INTEGER NOT NULL DEFAULT 5")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN theme TEXT NOT NULL DEFAULT 'light'")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN backupFolderUri TEXT")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE app_settings ADD COLUMN singleWinnerPoints INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN podiumFirstPoints INTEGER NOT NULL DEFAULT 3")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN podiumSecondPoints INTEGER NOT NULL DEFAULT 2")
                db.execSQL("ALTER TABLE app_settings ADD COLUMN podiumThirdPoints INTEGER NOT NULL DEFAULT 1")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE matches ADD COLUMN isTeamMatch INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `match_teams` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `matchId` INTEGER NOT NULL,
                        `name` TEXT NOT NULL,
                        FOREIGN KEY(`matchId`) REFERENCES `matches`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_match_teams_matchId` ON `match_teams` (`matchId`)")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `MatchTeamPlayerCrossRef` (
                        `teamId` INTEGER NOT NULL,
                        `playerId` INTEGER NOT NULL,
                        PRIMARY KEY(`teamId`, `playerId`),
                        FOREIGN KEY(`teamId`) REFERENCES `match_teams`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT
                    )
                    """.trimIndent(),
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_MatchTeamPlayerCrossRef_playerId` ON `MatchTeamPlayerCrossRef` (`playerId`)")
                db.execSQL("DROP INDEX IF EXISTS `index_result_placements_matchId_place`")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_result_placements_matchId_place` ON `result_placements` (`matchId`, `place`)")
            }
        }

        @Volatile private var instance: BgmDatabase? = null
        fun getInstance(context: Context): BgmDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context, BgmDatabase::class.java, "bgm.db")
                .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7)
                .build().also { instance = it }
        }
    }
}
