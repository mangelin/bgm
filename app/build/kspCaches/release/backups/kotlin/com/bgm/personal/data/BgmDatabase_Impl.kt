package com.bgm.personal.`data`

import androidx.room.InvalidationTracker
import androidx.room.RoomOpenDelegate
import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration
import androidx.room.util.TableInfo
import androidx.room.util.TableInfo.Companion.read
import androidx.room.util.dropFtsSyncTriggers
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.execSQL
import javax.`annotation`.processing.Generated
import kotlin.Lazy
import kotlin.String
import kotlin.Suppress
import kotlin.collections.List
import kotlin.collections.Map
import kotlin.collections.MutableList
import kotlin.collections.MutableMap
import kotlin.collections.MutableSet
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.collections.mutableMapOf
import kotlin.collections.mutableSetOf
import kotlin.reflect.KClass

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class BgmDatabase_Impl : BgmDatabase() {
  private val _homeDao: Lazy<HomeDao> = lazy {
    HomeDao_Impl(this)
  }

  protected override fun createOpenDelegate(): RoomOpenDelegate {
    val _openDelegate: RoomOpenDelegate = object : RoomOpenDelegate(5, "81ac9c18e6e43f4f75b013e40e987e29", "3780316d12a06e315719a4a295277fc5") {
      public override fun createAllTables(connection: SQLiteConnection) {
        connection.execSQL("CREATE TABLE IF NOT EXISTS `categories` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `slug` TEXT NOT NULL, `color` TEXT NOT NULL, `description` TEXT NOT NULL)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_categories_slug` ON `categories` (`slug`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `boardgames` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `code` TEXT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `minPlayers` INTEGER NOT NULL, `maxPlayers` INTEGER NOT NULL, `minAge` INTEGER NOT NULL, `eligibleForDraw` INTEGER NOT NULL, `coverPath` TEXT)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_boardgames_name` ON `boardgames` (`name`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `BoardgameCategoryCrossRef` (`boardgameId` INTEGER NOT NULL, `categoryId` INTEGER NOT NULL, PRIMARY KEY(`boardgameId`, `categoryId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `game_spaces` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `description` TEXT NOT NULL, `color` TEXT NOT NULL, `isDefault` INTEGER NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `players` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `surname` TEXT NOT NULL, `nickname` TEXT NOT NULL, `birthdate` TEXT NOT NULL, `color` TEXT NOT NULL, `mail` TEXT NOT NULL DEFAULT '', `gender` TEXT NOT NULL DEFAULT 'N')")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_players_nickname` ON `players` (`nickname`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `PlayerGameSpaceCrossRef` (`playerId` INTEGER NOT NULL, `gameSpaceId` INTEGER NOT NULL, PRIMARY KEY(`playerId`, `gameSpaceId`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `locations` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `name` TEXT NOT NULL, `color` TEXT NOT NULL, `note` TEXT NOT NULL)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `matches` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `boardgameId` INTEGER NOT NULL, `gameSpaceId` INTEGER NOT NULL, `locationId` INTEGER NOT NULL, `date` TEXT NOT NULL, `comment` TEXT NOT NULL, `status` TEXT NOT NULL, `startedAt` TEXT, `endedAt` TEXT, FOREIGN KEY(`boardgameId`) REFERENCES `boardgames`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , FOREIGN KEY(`gameSpaceId`) REFERENCES `game_spaces`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT , FOREIGN KEY(`locationId`) REFERENCES `locations`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_matches_date` ON `matches` (`date`)")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_matches_gameSpaceId` ON `matches` (`gameSpaceId`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `MatchPlayerCrossRef` (`matchId` INTEGER NOT NULL, `playerId` INTEGER NOT NULL, PRIMARY KEY(`matchId`, `playerId`), FOREIGN KEY(`matchId`) REFERENCES `matches`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `results` (`matchId` INTEGER NOT NULL, `kind` TEXT NOT NULL, `resultSheetPath` TEXT, PRIMARY KEY(`matchId`), FOREIGN KEY(`matchId`) REFERENCES `matches`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE )")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `result_placements` (`matchId` INTEGER NOT NULL, `playerId` INTEGER NOT NULL, `place` INTEGER NOT NULL, PRIMARY KEY(`matchId`, `playerId`), FOREIGN KEY(`matchId`) REFERENCES `results`(`matchId`) ON UPDATE NO ACTION ON DELETE CASCADE , FOREIGN KEY(`playerId`) REFERENCES `players`(`id`) ON UPDATE NO ACTION ON DELETE RESTRICT )")
        connection.execSQL("CREATE INDEX IF NOT EXISTS `index_result_placements_playerId` ON `result_placements` (`playerId`)")
        connection.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_result_placements_matchId_place` ON `result_placements` (`matchId`, `place`)")
        connection.execSQL("CREATE TABLE IF NOT EXISTS `app_settings` (`id` INTEGER NOT NULL, `language` TEXT NOT NULL, `nextGameDrawDays` INTEGER NOT NULL, `recentMatchesCount` INTEGER NOT NULL, `theme` TEXT NOT NULL, `backupFolderUri` TEXT, PRIMARY KEY(`id`))")
        connection.execSQL("CREATE TABLE IF NOT EXISTS room_master_table (id INTEGER PRIMARY KEY,identity_hash TEXT)")
        connection.execSQL("INSERT OR REPLACE INTO room_master_table (id,identity_hash) VALUES(42, '81ac9c18e6e43f4f75b013e40e987e29')")
      }

      public override fun dropAllTables(connection: SQLiteConnection) {
        connection.execSQL("DROP TABLE IF EXISTS `categories`")
        connection.execSQL("DROP TABLE IF EXISTS `boardgames`")
        connection.execSQL("DROP TABLE IF EXISTS `BoardgameCategoryCrossRef`")
        connection.execSQL("DROP TABLE IF EXISTS `game_spaces`")
        connection.execSQL("DROP TABLE IF EXISTS `players`")
        connection.execSQL("DROP TABLE IF EXISTS `PlayerGameSpaceCrossRef`")
        connection.execSQL("DROP TABLE IF EXISTS `locations`")
        connection.execSQL("DROP TABLE IF EXISTS `matches`")
        connection.execSQL("DROP TABLE IF EXISTS `MatchPlayerCrossRef`")
        connection.execSQL("DROP TABLE IF EXISTS `results`")
        connection.execSQL("DROP TABLE IF EXISTS `result_placements`")
        connection.execSQL("DROP TABLE IF EXISTS `app_settings`")
      }

      public override fun onCreate(connection: SQLiteConnection) {
      }

      public override fun onOpen(connection: SQLiteConnection) {
        connection.execSQL("PRAGMA foreign_keys = ON")
        internalInitInvalidationTracker(connection)
      }

      public override fun onPreMigrate(connection: SQLiteConnection) {
        dropFtsSyncTriggers(connection)
      }

      public override fun onPostMigrate(connection: SQLiteConnection) {
      }

      public override fun onValidateSchema(connection: SQLiteConnection): RoomOpenDelegate.ValidationResult {
        val _columnsCategories: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsCategories.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("slug", TableInfo.Column("slug", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("color", TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsCategories.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysCategories: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesCategories: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesCategories.add(TableInfo.Index("index_categories_slug", true, listOf("slug"), listOf("ASC")))
        val _infoCategories: TableInfo = TableInfo("categories", _columnsCategories, _foreignKeysCategories, _indicesCategories)
        val _existingCategories: TableInfo = read(connection, "categories")
        if (!_infoCategories.equals(_existingCategories)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |categories(com.bgm.personal.data.CategoryEntity).
              | Expected:
              |""".trimMargin() + _infoCategories + """
              |
              | Found:
              |""".trimMargin() + _existingCategories)
        }
        val _columnsBoardgames: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBoardgames.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("code", TableInfo.Column("code", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("minPlayers", TableInfo.Column("minPlayers", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("maxPlayers", TableInfo.Column("maxPlayers", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("minAge", TableInfo.Column("minAge", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("eligibleForDraw", TableInfo.Column("eligibleForDraw", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgames.put("coverPath", TableInfo.Column("coverPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBoardgames: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBoardgames: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesBoardgames.add(TableInfo.Index("index_boardgames_name", false, listOf("name"), listOf("ASC")))
        val _infoBoardgames: TableInfo = TableInfo("boardgames", _columnsBoardgames, _foreignKeysBoardgames, _indicesBoardgames)
        val _existingBoardgames: TableInfo = read(connection, "boardgames")
        if (!_infoBoardgames.equals(_existingBoardgames)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |boardgames(com.bgm.personal.data.BoardgameEntity).
              | Expected:
              |""".trimMargin() + _infoBoardgames + """
              |
              | Found:
              |""".trimMargin() + _existingBoardgames)
        }
        val _columnsBoardgameCategoryCrossRef: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsBoardgameCategoryCrossRef.put("boardgameId", TableInfo.Column("boardgameId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsBoardgameCategoryCrossRef.put("categoryId", TableInfo.Column("categoryId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysBoardgameCategoryCrossRef: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesBoardgameCategoryCrossRef: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoBoardgameCategoryCrossRef: TableInfo = TableInfo("BoardgameCategoryCrossRef", _columnsBoardgameCategoryCrossRef, _foreignKeysBoardgameCategoryCrossRef, _indicesBoardgameCategoryCrossRef)
        val _existingBoardgameCategoryCrossRef: TableInfo = read(connection, "BoardgameCategoryCrossRef")
        if (!_infoBoardgameCategoryCrossRef.equals(_existingBoardgameCategoryCrossRef)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |BoardgameCategoryCrossRef(com.bgm.personal.data.BoardgameCategoryCrossRef).
              | Expected:
              |""".trimMargin() + _infoBoardgameCategoryCrossRef + """
              |
              | Found:
              |""".trimMargin() + _existingBoardgameCategoryCrossRef)
        }
        val _columnsGameSpaces: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsGameSpaces.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGameSpaces.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGameSpaces.put("description", TableInfo.Column("description", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGameSpaces.put("color", TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsGameSpaces.put("isDefault", TableInfo.Column("isDefault", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysGameSpaces: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesGameSpaces: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoGameSpaces: TableInfo = TableInfo("game_spaces", _columnsGameSpaces, _foreignKeysGameSpaces, _indicesGameSpaces)
        val _existingGameSpaces: TableInfo = read(connection, "game_spaces")
        if (!_infoGameSpaces.equals(_existingGameSpaces)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |game_spaces(com.bgm.personal.data.GameSpaceEntity).
              | Expected:
              |""".trimMargin() + _infoGameSpaces + """
              |
              | Found:
              |""".trimMargin() + _existingGameSpaces)
        }
        val _columnsPlayers: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlayers.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("surname", TableInfo.Column("surname", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("nickname", TableInfo.Column("nickname", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("birthdate", TableInfo.Column("birthdate", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("color", TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("mail", TableInfo.Column("mail", "TEXT", true, 0, "''", TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayers.put("gender", TableInfo.Column("gender", "TEXT", true, 0, "'N'", TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlayers: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlayers: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesPlayers.add(TableInfo.Index("index_players_nickname", false, listOf("nickname"), listOf("ASC")))
        val _infoPlayers: TableInfo = TableInfo("players", _columnsPlayers, _foreignKeysPlayers, _indicesPlayers)
        val _existingPlayers: TableInfo = read(connection, "players")
        if (!_infoPlayers.equals(_existingPlayers)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |players(com.bgm.personal.data.PlayerEntity).
              | Expected:
              |""".trimMargin() + _infoPlayers + """
              |
              | Found:
              |""".trimMargin() + _existingPlayers)
        }
        val _columnsPlayerGameSpaceCrossRef: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsPlayerGameSpaceCrossRef.put("playerId", TableInfo.Column("playerId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsPlayerGameSpaceCrossRef.put("gameSpaceId", TableInfo.Column("gameSpaceId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysPlayerGameSpaceCrossRef: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesPlayerGameSpaceCrossRef: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoPlayerGameSpaceCrossRef: TableInfo = TableInfo("PlayerGameSpaceCrossRef", _columnsPlayerGameSpaceCrossRef, _foreignKeysPlayerGameSpaceCrossRef, _indicesPlayerGameSpaceCrossRef)
        val _existingPlayerGameSpaceCrossRef: TableInfo = read(connection, "PlayerGameSpaceCrossRef")
        if (!_infoPlayerGameSpaceCrossRef.equals(_existingPlayerGameSpaceCrossRef)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |PlayerGameSpaceCrossRef(com.bgm.personal.data.PlayerGameSpaceCrossRef).
              | Expected:
              |""".trimMargin() + _infoPlayerGameSpaceCrossRef + """
              |
              | Found:
              |""".trimMargin() + _existingPlayerGameSpaceCrossRef)
        }
        val _columnsLocations: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsLocations.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLocations.put("name", TableInfo.Column("name", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLocations.put("color", TableInfo.Column("color", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsLocations.put("note", TableInfo.Column("note", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysLocations: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesLocations: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoLocations: TableInfo = TableInfo("locations", _columnsLocations, _foreignKeysLocations, _indicesLocations)
        val _existingLocations: TableInfo = read(connection, "locations")
        if (!_infoLocations.equals(_existingLocations)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |locations(com.bgm.personal.data.LocationEntity).
              | Expected:
              |""".trimMargin() + _infoLocations + """
              |
              | Found:
              |""".trimMargin() + _existingLocations)
        }
        val _columnsMatches: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMatches.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("boardgameId", TableInfo.Column("boardgameId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("gameSpaceId", TableInfo.Column("gameSpaceId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("locationId", TableInfo.Column("locationId", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("date", TableInfo.Column("date", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("comment", TableInfo.Column("comment", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("status", TableInfo.Column("status", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("startedAt", TableInfo.Column("startedAt", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatches.put("endedAt", TableInfo.Column("endedAt", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMatches: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysMatches.add(TableInfo.ForeignKey("boardgames", "RESTRICT", "NO ACTION", listOf("boardgameId"), listOf("id")))
        _foreignKeysMatches.add(TableInfo.ForeignKey("game_spaces", "RESTRICT", "NO ACTION", listOf("gameSpaceId"), listOf("id")))
        _foreignKeysMatches.add(TableInfo.ForeignKey("locations", "RESTRICT", "NO ACTION", listOf("locationId"), listOf("id")))
        val _indicesMatches: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesMatches.add(TableInfo.Index("index_matches_date", false, listOf("date"), listOf("ASC")))
        _indicesMatches.add(TableInfo.Index("index_matches_gameSpaceId", false, listOf("gameSpaceId"), listOf("ASC")))
        val _infoMatches: TableInfo = TableInfo("matches", _columnsMatches, _foreignKeysMatches, _indicesMatches)
        val _existingMatches: TableInfo = read(connection, "matches")
        if (!_infoMatches.equals(_existingMatches)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |matches(com.bgm.personal.data.MatchEntity).
              | Expected:
              |""".trimMargin() + _infoMatches + """
              |
              | Found:
              |""".trimMargin() + _existingMatches)
        }
        val _columnsMatchPlayerCrossRef: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsMatchPlayerCrossRef.put("matchId", TableInfo.Column("matchId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsMatchPlayerCrossRef.put("playerId", TableInfo.Column("playerId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysMatchPlayerCrossRef: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysMatchPlayerCrossRef.add(TableInfo.ForeignKey("matches", "CASCADE", "NO ACTION", listOf("matchId"), listOf("id")))
        _foreignKeysMatchPlayerCrossRef.add(TableInfo.ForeignKey("players", "RESTRICT", "NO ACTION", listOf("playerId"), listOf("id")))
        val _indicesMatchPlayerCrossRef: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoMatchPlayerCrossRef: TableInfo = TableInfo("MatchPlayerCrossRef", _columnsMatchPlayerCrossRef, _foreignKeysMatchPlayerCrossRef, _indicesMatchPlayerCrossRef)
        val _existingMatchPlayerCrossRef: TableInfo = read(connection, "MatchPlayerCrossRef")
        if (!_infoMatchPlayerCrossRef.equals(_existingMatchPlayerCrossRef)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |MatchPlayerCrossRef(com.bgm.personal.data.MatchPlayerCrossRef).
              | Expected:
              |""".trimMargin() + _infoMatchPlayerCrossRef + """
              |
              | Found:
              |""".trimMargin() + _existingMatchPlayerCrossRef)
        }
        val _columnsResults: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsResults.put("matchId", TableInfo.Column("matchId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsResults.put("kind", TableInfo.Column("kind", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsResults.put("resultSheetPath", TableInfo.Column("resultSheetPath", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysResults: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysResults.add(TableInfo.ForeignKey("matches", "CASCADE", "NO ACTION", listOf("matchId"), listOf("id")))
        val _indicesResults: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoResults: TableInfo = TableInfo("results", _columnsResults, _foreignKeysResults, _indicesResults)
        val _existingResults: TableInfo = read(connection, "results")
        if (!_infoResults.equals(_existingResults)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |results(com.bgm.personal.data.ResultEntity).
              | Expected:
              |""".trimMargin() + _infoResults + """
              |
              | Found:
              |""".trimMargin() + _existingResults)
        }
        val _columnsResultPlacements: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsResultPlacements.put("matchId", TableInfo.Column("matchId", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsResultPlacements.put("playerId", TableInfo.Column("playerId", "INTEGER", true, 2, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsResultPlacements.put("place", TableInfo.Column("place", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysResultPlacements: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        _foreignKeysResultPlacements.add(TableInfo.ForeignKey("results", "CASCADE", "NO ACTION", listOf("matchId"), listOf("matchId")))
        _foreignKeysResultPlacements.add(TableInfo.ForeignKey("players", "RESTRICT", "NO ACTION", listOf("playerId"), listOf("id")))
        val _indicesResultPlacements: MutableSet<TableInfo.Index> = mutableSetOf()
        _indicesResultPlacements.add(TableInfo.Index("index_result_placements_playerId", false, listOf("playerId"), listOf("ASC")))
        _indicesResultPlacements.add(TableInfo.Index("index_result_placements_matchId_place", true, listOf("matchId", "place"), listOf("ASC", "ASC")))
        val _infoResultPlacements: TableInfo = TableInfo("result_placements", _columnsResultPlacements, _foreignKeysResultPlacements, _indicesResultPlacements)
        val _existingResultPlacements: TableInfo = read(connection, "result_placements")
        if (!_infoResultPlacements.equals(_existingResultPlacements)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |result_placements(com.bgm.personal.data.ResultPlacementEntity).
              | Expected:
              |""".trimMargin() + _infoResultPlacements + """
              |
              | Found:
              |""".trimMargin() + _existingResultPlacements)
        }
        val _columnsAppSettings: MutableMap<String, TableInfo.Column> = mutableMapOf()
        _columnsAppSettings.put("id", TableInfo.Column("id", "INTEGER", true, 1, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppSettings.put("language", TableInfo.Column("language", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppSettings.put("nextGameDrawDays", TableInfo.Column("nextGameDrawDays", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppSettings.put("recentMatchesCount", TableInfo.Column("recentMatchesCount", "INTEGER", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppSettings.put("theme", TableInfo.Column("theme", "TEXT", true, 0, null, TableInfo.CREATED_FROM_ENTITY))
        _columnsAppSettings.put("backupFolderUri", TableInfo.Column("backupFolderUri", "TEXT", false, 0, null, TableInfo.CREATED_FROM_ENTITY))
        val _foreignKeysAppSettings: MutableSet<TableInfo.ForeignKey> = mutableSetOf()
        val _indicesAppSettings: MutableSet<TableInfo.Index> = mutableSetOf()
        val _infoAppSettings: TableInfo = TableInfo("app_settings", _columnsAppSettings, _foreignKeysAppSettings, _indicesAppSettings)
        val _existingAppSettings: TableInfo = read(connection, "app_settings")
        if (!_infoAppSettings.equals(_existingAppSettings)) {
          return RoomOpenDelegate.ValidationResult(false, """
              |app_settings(com.bgm.personal.data.AppSettingsEntity).
              | Expected:
              |""".trimMargin() + _infoAppSettings + """
              |
              | Found:
              |""".trimMargin() + _existingAppSettings)
        }
        return RoomOpenDelegate.ValidationResult(true, null)
      }
    }
    return _openDelegate
  }

  protected override fun createInvalidationTracker(): InvalidationTracker {
    val _shadowTablesMap: MutableMap<String, String> = mutableMapOf()
    val _viewTables: MutableMap<String, Set<String>> = mutableMapOf()
    return InvalidationTracker(this, _shadowTablesMap, _viewTables, "categories", "boardgames", "BoardgameCategoryCrossRef", "game_spaces", "players", "PlayerGameSpaceCrossRef", "locations", "matches", "MatchPlayerCrossRef", "results", "result_placements", "app_settings")
  }

  public override fun clearAllTables() {
    super.performClear(true, "categories", "matches", "boardgames", "BoardgameCategoryCrossRef", "game_spaces", "result_placements", "players", "PlayerGameSpaceCrossRef", "locations", "MatchPlayerCrossRef", "results", "app_settings")
  }

  protected override fun getRequiredTypeConverterClasses(): Map<KClass<*>, List<KClass<*>>> {
    val _typeConvertersMap: MutableMap<KClass<*>, List<KClass<*>>> = mutableMapOf()
    _typeConvertersMap.put(HomeDao::class, HomeDao_Impl.getRequiredConverters())
    return _typeConvertersMap
  }

  public override fun getRequiredAutoMigrationSpecClasses(): Set<KClass<out AutoMigrationSpec>> {
    val _autoMigrationSpecsSet: MutableSet<KClass<out AutoMigrationSpec>> = mutableSetOf()
    return _autoMigrationSpecsSet
  }

  public override fun createAutoMigrations(autoMigrationSpecs: Map<KClass<out AutoMigrationSpec>, AutoMigrationSpec>): List<Migration> {
    val _autoMigrations: MutableList<Migration> = mutableListOf()
    return _autoMigrations
  }

  public override fun homeDao(): HomeDao = _homeDao.value
}
