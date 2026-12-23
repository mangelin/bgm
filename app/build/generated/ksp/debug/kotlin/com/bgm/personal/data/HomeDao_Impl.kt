package com.bgm.personal.`data`

import androidx.collection.LongSparseArray
import androidx.room.EntityDeleteOrUpdateAdapter
import androidx.room.EntityInsertAdapter
import androidx.room.RoomDatabase
import androidx.room.coroutines.createFlow
import androidx.room.util.appendPlaceholders
import androidx.room.util.getColumnIndex
import androidx.room.util.getColumnIndexOrThrow
import androidx.room.util.performInTransactionSuspending
import androidx.room.util.performSuspending
import androidx.room.util.recursiveFetchLongSparseArray
import androidx.sqlite.SQLiteConnection
import androidx.sqlite.SQLiteStatement
import javax.`annotation`.processing.Generated
import kotlin.Boolean
import kotlin.Int
import kotlin.Long
import kotlin.String
import kotlin.Suppress
import kotlin.Unit
import kotlin.collections.List
import kotlin.collections.MutableList
import kotlin.collections.Set
import kotlin.collections.mutableListOf
import kotlin.reflect.KClass
import kotlin.text.StringBuilder
import kotlinx.coroutines.flow.Flow

@Generated(value = ["androidx.room.RoomProcessor"])
@Suppress(names = ["UNCHECKED_CAST", "DEPRECATION", "REDUNDANT_PROJECTION", "REMOVAL"])
public class HomeDao_Impl(
  __db: RoomDatabase,
) : HomeDao {
  private val __db: RoomDatabase

  private val __insertAdapterOfAppSettingsEntity: EntityInsertAdapter<AppSettingsEntity>

  private val __insertAdapterOfLocationEntity: EntityInsertAdapter<LocationEntity>

  private val __insertAdapterOfMatchEntity: EntityInsertAdapter<MatchEntity>

  private val __insertAdapterOfMatchPlayerCrossRef: EntityInsertAdapter<MatchPlayerCrossRef>

  private val __insertAdapterOfResultEntity: EntityInsertAdapter<ResultEntity>

  private val __insertAdapterOfResultPlacementEntity: EntityInsertAdapter<ResultPlacementEntity>

  private val __insertAdapterOfPlayerEntity: EntityInsertAdapter<PlayerEntity>

  private val __insertAdapterOfPlayerGameSpaceCrossRef: EntityInsertAdapter<PlayerGameSpaceCrossRef>

  private val __insertAdapterOfCategoryEntity: EntityInsertAdapter<CategoryEntity>

  private val __insertAdapterOfBoardgameEntity: EntityInsertAdapter<BoardgameEntity>

  private val __insertAdapterOfBoardgameCategoryCrossRef:
      EntityInsertAdapter<BoardgameCategoryCrossRef>

  private val __insertAdapterOfGameSpaceEntity: EntityInsertAdapter<GameSpaceEntity>

  private val __deleteAdapterOfPlayerEntity: EntityDeleteOrUpdateAdapter<PlayerEntity>

  private val __deleteAdapterOfCategoryEntity: EntityDeleteOrUpdateAdapter<CategoryEntity>

  private val __deleteAdapterOfBoardgameEntity: EntityDeleteOrUpdateAdapter<BoardgameEntity>

  private val __deleteAdapterOfGameSpaceEntity: EntityDeleteOrUpdateAdapter<GameSpaceEntity>

  private val __updateAdapterOfMatchEntity: EntityDeleteOrUpdateAdapter<MatchEntity>

  private val __updateAdapterOfPlayerEntity: EntityDeleteOrUpdateAdapter<PlayerEntity>

  private val __updateAdapterOfCategoryEntity: EntityDeleteOrUpdateAdapter<CategoryEntity>

  private val __updateAdapterOfBoardgameEntity: EntityDeleteOrUpdateAdapter<BoardgameEntity>

  private val __updateAdapterOfGameSpaceEntity: EntityDeleteOrUpdateAdapter<GameSpaceEntity>
  init {
    this.__db = __db
    this.__insertAdapterOfAppSettingsEntity = object : EntityInsertAdapter<AppSettingsEntity>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `app_settings` (`id`,`language`,`nextGameDrawDays`,`recentMatchesCount`,`theme`,`backupFolderUri`) VALUES (?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: AppSettingsEntity) {
        statement.bindLong(1, entity.id.toLong())
        statement.bindText(2, entity.language)
        statement.bindLong(3, entity.nextGameDrawDays.toLong())
        statement.bindLong(4, entity.recentMatchesCount.toLong())
        statement.bindText(5, entity.theme)
        val _tmpBackupFolderUri: String? = entity.backupFolderUri
        if (_tmpBackupFolderUri == null) {
          statement.bindNull(6)
        } else {
          statement.bindText(6, _tmpBackupFolderUri)
        }
      }
    }
    this.__insertAdapterOfLocationEntity = object : EntityInsertAdapter<LocationEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `locations` (`id`,`name`,`color`,`note`) VALUES (nullif(?, 0),?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: LocationEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.color)
        statement.bindText(4, entity.note)
      }
    }
    this.__insertAdapterOfMatchEntity = object : EntityInsertAdapter<MatchEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `matches` (`id`,`boardgameId`,`gameSpaceId`,`locationId`,`date`,`comment`,`status`,`startedAt`,`endedAt`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MatchEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.boardgameId)
        statement.bindLong(3, entity.gameSpaceId)
        statement.bindLong(4, entity.locationId)
        statement.bindText(5, entity.date)
        statement.bindText(6, entity.comment)
        statement.bindText(7, entity.status)
        val _tmpStartedAt: String? = entity.startedAt
        if (_tmpStartedAt == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpStartedAt)
        }
        val _tmpEndedAt: String? = entity.endedAt
        if (_tmpEndedAt == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpEndedAt)
        }
      }
    }
    this.__insertAdapterOfMatchPlayerCrossRef = object : EntityInsertAdapter<MatchPlayerCrossRef>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `MatchPlayerCrossRef` (`matchId`,`playerId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: MatchPlayerCrossRef) {
        statement.bindLong(1, entity.matchId)
        statement.bindLong(2, entity.playerId)
      }
    }
    this.__insertAdapterOfResultEntity = object : EntityInsertAdapter<ResultEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `results` (`matchId`,`kind`,`resultSheetPath`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ResultEntity) {
        statement.bindLong(1, entity.matchId)
        statement.bindText(2, entity.kind)
        val _tmpResultSheetPath: String? = entity.resultSheetPath
        if (_tmpResultSheetPath == null) {
          statement.bindNull(3)
        } else {
          statement.bindText(3, _tmpResultSheetPath)
        }
      }
    }
    this.__insertAdapterOfResultPlacementEntity = object : EntityInsertAdapter<ResultPlacementEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `result_placements` (`matchId`,`playerId`,`place`) VALUES (?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: ResultPlacementEntity) {
        statement.bindLong(1, entity.matchId)
        statement.bindLong(2, entity.playerId)
        statement.bindLong(3, entity.place.toLong())
      }
    }
    this.__insertAdapterOfPlayerEntity = object : EntityInsertAdapter<PlayerEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `players` (`id`,`name`,`surname`,`nickname`,`birthdate`,`color`,`mail`,`gender`) VALUES (nullif(?, 0),?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlayerEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.surname)
        statement.bindText(4, entity.nickname)
        statement.bindText(5, entity.birthdate)
        statement.bindText(6, entity.color)
        statement.bindText(7, entity.mail)
        statement.bindText(8, entity.gender)
      }
    }
    this.__insertAdapterOfPlayerGameSpaceCrossRef = object : EntityInsertAdapter<PlayerGameSpaceCrossRef>() {
      protected override fun createQuery(): String = "INSERT OR IGNORE INTO `PlayerGameSpaceCrossRef` (`playerId`,`gameSpaceId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: PlayerGameSpaceCrossRef) {
        statement.bindLong(1, entity.playerId)
        statement.bindLong(2, entity.gameSpaceId)
      }
    }
    this.__insertAdapterOfCategoryEntity = object : EntityInsertAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `categories` (`id`,`name`,`slug`,`color`,`description`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.slug)
        statement.bindText(4, entity.color)
        statement.bindText(5, entity.description)
      }
    }
    this.__insertAdapterOfBoardgameEntity = object : EntityInsertAdapter<BoardgameEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `boardgames` (`id`,`code`,`name`,`description`,`minPlayers`,`maxPlayers`,`minAge`,`eligibleForDraw`,`coverPath`) VALUES (nullif(?, 0),?,?,?,?,?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BoardgameEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.code)
        statement.bindText(3, entity.name)
        statement.bindText(4, entity.description)
        statement.bindLong(5, entity.minPlayers.toLong())
        statement.bindLong(6, entity.maxPlayers.toLong())
        statement.bindLong(7, entity.minAge.toLong())
        val _tmp: Int = if (entity.eligibleForDraw) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        val _tmpCoverPath: String? = entity.coverPath
        if (_tmpCoverPath == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpCoverPath)
        }
      }
    }
    this.__insertAdapterOfBoardgameCategoryCrossRef = object : EntityInsertAdapter<BoardgameCategoryCrossRef>() {
      protected override fun createQuery(): String = "INSERT OR REPLACE INTO `BoardgameCategoryCrossRef` (`boardgameId`,`categoryId`) VALUES (?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: BoardgameCategoryCrossRef) {
        statement.bindLong(1, entity.boardgameId)
        statement.bindLong(2, entity.categoryId)
      }
    }
    this.__insertAdapterOfGameSpaceEntity = object : EntityInsertAdapter<GameSpaceEntity>() {
      protected override fun createQuery(): String = "INSERT OR ABORT INTO `game_spaces` (`id`,`name`,`description`,`color`,`isDefault`) VALUES (nullif(?, 0),?,?,?,?)"

      protected override fun bind(statement: SQLiteStatement, entity: GameSpaceEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.color)
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(5, _tmp.toLong())
      }
    }
    this.__deleteAdapterOfPlayerEntity = object : EntityDeleteOrUpdateAdapter<PlayerEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `players` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PlayerEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfCategoryEntity = object : EntityDeleteOrUpdateAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `categories` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfBoardgameEntity = object : EntityDeleteOrUpdateAdapter<BoardgameEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `boardgames` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BoardgameEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__deleteAdapterOfGameSpaceEntity = object : EntityDeleteOrUpdateAdapter<GameSpaceEntity>() {
      protected override fun createQuery(): String = "DELETE FROM `game_spaces` WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GameSpaceEntity) {
        statement.bindLong(1, entity.id)
      }
    }
    this.__updateAdapterOfMatchEntity = object : EntityDeleteOrUpdateAdapter<MatchEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `matches` SET `id` = ?,`boardgameId` = ?,`gameSpaceId` = ?,`locationId` = ?,`date` = ?,`comment` = ?,`status` = ?,`startedAt` = ?,`endedAt` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: MatchEntity) {
        statement.bindLong(1, entity.id)
        statement.bindLong(2, entity.boardgameId)
        statement.bindLong(3, entity.gameSpaceId)
        statement.bindLong(4, entity.locationId)
        statement.bindText(5, entity.date)
        statement.bindText(6, entity.comment)
        statement.bindText(7, entity.status)
        val _tmpStartedAt: String? = entity.startedAt
        if (_tmpStartedAt == null) {
          statement.bindNull(8)
        } else {
          statement.bindText(8, _tmpStartedAt)
        }
        val _tmpEndedAt: String? = entity.endedAt
        if (_tmpEndedAt == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpEndedAt)
        }
        statement.bindLong(10, entity.id)
      }
    }
    this.__updateAdapterOfPlayerEntity = object : EntityDeleteOrUpdateAdapter<PlayerEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `players` SET `id` = ?,`name` = ?,`surname` = ?,`nickname` = ?,`birthdate` = ?,`color` = ?,`mail` = ?,`gender` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: PlayerEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.surname)
        statement.bindText(4, entity.nickname)
        statement.bindText(5, entity.birthdate)
        statement.bindText(6, entity.color)
        statement.bindText(7, entity.mail)
        statement.bindText(8, entity.gender)
        statement.bindLong(9, entity.id)
      }
    }
    this.__updateAdapterOfCategoryEntity = object : EntityDeleteOrUpdateAdapter<CategoryEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `categories` SET `id` = ?,`name` = ?,`slug` = ?,`color` = ?,`description` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: CategoryEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.slug)
        statement.bindText(4, entity.color)
        statement.bindText(5, entity.description)
        statement.bindLong(6, entity.id)
      }
    }
    this.__updateAdapterOfBoardgameEntity = object : EntityDeleteOrUpdateAdapter<BoardgameEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `boardgames` SET `id` = ?,`code` = ?,`name` = ?,`description` = ?,`minPlayers` = ?,`maxPlayers` = ?,`minAge` = ?,`eligibleForDraw` = ?,`coverPath` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: BoardgameEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.code)
        statement.bindText(3, entity.name)
        statement.bindText(4, entity.description)
        statement.bindLong(5, entity.minPlayers.toLong())
        statement.bindLong(6, entity.maxPlayers.toLong())
        statement.bindLong(7, entity.minAge.toLong())
        val _tmp: Int = if (entity.eligibleForDraw) 1 else 0
        statement.bindLong(8, _tmp.toLong())
        val _tmpCoverPath: String? = entity.coverPath
        if (_tmpCoverPath == null) {
          statement.bindNull(9)
        } else {
          statement.bindText(9, _tmpCoverPath)
        }
        statement.bindLong(10, entity.id)
      }
    }
    this.__updateAdapterOfGameSpaceEntity = object : EntityDeleteOrUpdateAdapter<GameSpaceEntity>() {
      protected override fun createQuery(): String = "UPDATE OR ABORT `game_spaces` SET `id` = ?,`name` = ?,`description` = ?,`color` = ?,`isDefault` = ? WHERE `id` = ?"

      protected override fun bind(statement: SQLiteStatement, entity: GameSpaceEntity) {
        statement.bindLong(1, entity.id)
        statement.bindText(2, entity.name)
        statement.bindText(3, entity.description)
        statement.bindText(4, entity.color)
        val _tmp: Int = if (entity.isDefault) 1 else 0
        statement.bindLong(5, _tmp.toLong())
        statement.bindLong(6, entity.id)
      }
    }
  }

  public override suspend fun saveAppSettings(settings: AppSettingsEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfAppSettingsEntity.insert(_connection, settings)
  }

  public override suspend fun insertLocation(location: LocationEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfLocationEntity.insertAndReturnId(_connection, location)
    _result
  }

  public override suspend fun insertMatch(match: MatchEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfMatchEntity.insertAndReturnId(_connection, match)
    _result
  }

  public override suspend fun insertMatchPlayers(items: List<MatchPlayerCrossRef>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfMatchPlayerCrossRef.insert(_connection, items)
  }

  public override suspend fun insertResult(result: ResultEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfResultEntity.insert(_connection, result)
  }

  public override suspend fun insertResultPlacements(items: List<ResultPlacementEntity>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfResultPlacementEntity.insert(_connection, items)
  }

  public override suspend fun insertPlayer(player: PlayerEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfPlayerEntity.insertAndReturnId(_connection, player)
    _result
  }

  public override suspend fun insertPlayerGameSpaces(items: List<PlayerGameSpaceCrossRef>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfPlayerGameSpaceCrossRef.insert(_connection, items)
  }

  public override suspend fun insertCategory(category: CategoryEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfCategoryEntity.insertAndReturnId(_connection, category)
    _result
  }

  public override suspend fun insertBoardgame(boardgame: BoardgameEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfBoardgameEntity.insertAndReturnId(_connection, boardgame)
    _result
  }

  public override suspend fun setBoardgameCategories(items: List<BoardgameCategoryCrossRef>): Unit = performSuspending(__db, false, true) { _connection ->
    __insertAdapterOfBoardgameCategoryCrossRef.insert(_connection, items)
  }

  public override suspend fun insertGameSpace(space: GameSpaceEntity): Long = performSuspending(__db, false, true) { _connection ->
    val _result: Long = __insertAdapterOfGameSpaceEntity.insertAndReturnId(_connection, space)
    _result
  }

  public override suspend fun deletePlayer(player: PlayerEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfPlayerEntity.handle(_connection, player)
  }

  public override suspend fun deleteCategory(category: CategoryEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfCategoryEntity.handle(_connection, category)
  }

  public override suspend fun deleteBoardgame(boardgame: BoardgameEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfBoardgameEntity.handle(_connection, boardgame)
  }

  public override suspend fun deleteGameSpace(space: GameSpaceEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __deleteAdapterOfGameSpaceEntity.handle(_connection, space)
  }

  public override suspend fun updateMatch(match: MatchEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfMatchEntity.handle(_connection, match)
  }

  public override suspend fun updatePlayer(player: PlayerEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfPlayerEntity.handle(_connection, player)
  }

  public override suspend fun updateCategory(category: CategoryEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfCategoryEntity.handle(_connection, category)
  }

  public override suspend fun updateBoardgame(boardgame: BoardgameEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfBoardgameEntity.handle(_connection, boardgame)
  }

  public override suspend fun updateGameSpace(space: GameSpaceEntity): Unit = performSuspending(__db, false, true) { _connection ->
    __updateAdapterOfGameSpaceEntity.handle(_connection, space)
  }

  public override suspend fun updatePlayerAndGameSpaces(player: PlayerEntity, gameSpaceIds: Set<Long>): Unit = performInTransactionSuspending(__db) {
    super@HomeDao_Impl.updatePlayerAndGameSpaces(player, gameSpaceIds)
  }

  public override suspend fun deletePlayerAndGameSpaces(player: PlayerEntity): Unit = performInTransactionSuspending(__db) {
    super@HomeDao_Impl.deletePlayerAndGameSpaces(player)
  }

  public override suspend fun deleteBoardgameAndCategories(boardgame: BoardgameEntity): Unit = performInTransactionSuspending(__db) {
    super@HomeDao_Impl.deleteBoardgameAndCategories(boardgame)
  }

  public override fun observeBoardgameCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM boardgames"
    return createFlow(__db, false, arrayOf("boardgames")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeMatchCount(): Flow<Int> {
    val _sql: String = "SELECT COUNT(*) FROM matches"
    return createFlow(__db, false, arrayOf("matches")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeAppSettings(): Flow<AppSettingsEntity?> {
    val _sql: String = "SELECT * FROM app_settings WHERE id = 1 LIMIT 1"
    return createFlow(__db, false, arrayOf("app_settings")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLanguage: Int = getColumnIndexOrThrow(_stmt, "language")
        val _columnIndexOfNextGameDrawDays: Int = getColumnIndexOrThrow(_stmt, "nextGameDrawDays")
        val _columnIndexOfRecentMatchesCount: Int = getColumnIndexOrThrow(_stmt, "recentMatchesCount")
        val _columnIndexOfTheme: Int = getColumnIndexOrThrow(_stmt, "theme")
        val _columnIndexOfBackupFolderUri: Int = getColumnIndexOrThrow(_stmt, "backupFolderUri")
        val _result: AppSettingsEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpLanguage: String
          _tmpLanguage = _stmt.getText(_columnIndexOfLanguage)
          val _tmpNextGameDrawDays: Int
          _tmpNextGameDrawDays = _stmt.getLong(_columnIndexOfNextGameDrawDays).toInt()
          val _tmpRecentMatchesCount: Int
          _tmpRecentMatchesCount = _stmt.getLong(_columnIndexOfRecentMatchesCount).toInt()
          val _tmpTheme: String
          _tmpTheme = _stmt.getText(_columnIndexOfTheme)
          val _tmpBackupFolderUri: String?
          if (_stmt.isNull(_columnIndexOfBackupFolderUri)) {
            _tmpBackupFolderUri = null
          } else {
            _tmpBackupFolderUri = _stmt.getText(_columnIndexOfBackupFolderUri)
          }
          _result = AppSettingsEntity(_tmpId,_tmpLanguage,_tmpNextGameDrawDays,_tmpRecentMatchesCount,_tmpTheme,_tmpBackupFolderUri)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getAppSettings(): AppSettingsEntity? {
    val _sql: String = "SELECT * FROM app_settings WHERE id = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfLanguage: Int = getColumnIndexOrThrow(_stmt, "language")
        val _columnIndexOfNextGameDrawDays: Int = getColumnIndexOrThrow(_stmt, "nextGameDrawDays")
        val _columnIndexOfRecentMatchesCount: Int = getColumnIndexOrThrow(_stmt, "recentMatchesCount")
        val _columnIndexOfTheme: Int = getColumnIndexOrThrow(_stmt, "theme")
        val _columnIndexOfBackupFolderUri: Int = getColumnIndexOrThrow(_stmt, "backupFolderUri")
        val _result: AppSettingsEntity?
        if (_stmt.step()) {
          val _tmpId: Int
          _tmpId = _stmt.getLong(_columnIndexOfId).toInt()
          val _tmpLanguage: String
          _tmpLanguage = _stmt.getText(_columnIndexOfLanguage)
          val _tmpNextGameDrawDays: Int
          _tmpNextGameDrawDays = _stmt.getLong(_columnIndexOfNextGameDrawDays).toInt()
          val _tmpRecentMatchesCount: Int
          _tmpRecentMatchesCount = _stmt.getLong(_columnIndexOfRecentMatchesCount).toInt()
          val _tmpTheme: String
          _tmpTheme = _stmt.getText(_columnIndexOfTheme)
          val _tmpBackupFolderUri: String?
          if (_stmt.isNull(_columnIndexOfBackupFolderUri)) {
            _tmpBackupFolderUri = null
          } else {
            _tmpBackupFolderUri = _stmt.getText(_columnIndexOfBackupFolderUri)
          }
          _result = AppSettingsEntity(_tmpId,_tmpLanguage,_tmpNextGameDrawDays,_tmpRecentMatchesCount,_tmpTheme,_tmpBackupFolderUri)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeMatches(): Flow<List<MatchWithDetails>> {
    val _sql: String = "SELECT * FROM matches ORDER BY CASE status WHEN 'SCHEDULED' THEN 0 WHEN 'IN_PROGRESS' THEN 1 ELSE 2 END, date DESC, id DESC"
    return createFlow(__db, true, arrayOf("boardgames", "locations", "game_spaces", "MatchPlayerCrossRef", "players", "matches")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfBoardgameId: Int = getColumnIndexOrThrow(_stmt, "boardgameId")
        val _columnIndexOfGameSpaceId: Int = getColumnIndexOrThrow(_stmt, "gameSpaceId")
        val _columnIndexOfLocationId: Int = getColumnIndexOrThrow(_stmt, "locationId")
        val _columnIndexOfDate: Int = getColumnIndexOrThrow(_stmt, "date")
        val _columnIndexOfComment: Int = getColumnIndexOrThrow(_stmt, "comment")
        val _columnIndexOfStatus: Int = getColumnIndexOrThrow(_stmt, "status")
        val _columnIndexOfStartedAt: Int = getColumnIndexOrThrow(_stmt, "startedAt")
        val _columnIndexOfEndedAt: Int = getColumnIndexOrThrow(_stmt, "endedAt")
        val _collectionBoardgame: LongSparseArray<BoardgameEntity?> = LongSparseArray<BoardgameEntity?>()
        val _collectionLocation: LongSparseArray<LocationEntity?> = LongSparseArray<LocationEntity?>()
        val _collectionGameSpace: LongSparseArray<GameSpaceEntity?> = LongSparseArray<GameSpaceEntity?>()
        val _collectionPlayers: LongSparseArray<MutableList<PlayerEntity>> = LongSparseArray<MutableList<PlayerEntity>>()
        while (_stmt.step()) {
          val _tmpKey: Long
          _tmpKey = _stmt.getLong(_columnIndexOfBoardgameId)
          _collectionBoardgame.put(_tmpKey, null)
          val _tmpKey_1: Long
          _tmpKey_1 = _stmt.getLong(_columnIndexOfLocationId)
          _collectionLocation.put(_tmpKey_1, null)
          val _tmpKey_2: Long
          _tmpKey_2 = _stmt.getLong(_columnIndexOfGameSpaceId)
          _collectionGameSpace.put(_tmpKey_2, null)
          val _tmpKey_3: Long
          _tmpKey_3 = _stmt.getLong(_columnIndexOfId)
          if (!_collectionPlayers.containsKey(_tmpKey_3)) {
            _collectionPlayers.put(_tmpKey_3, mutableListOf())
          }
        }
        _stmt.reset()
        __fetchRelationshipboardgamesAscomBgmPersonalDataBoardgameEntity(_connection, _collectionBoardgame)
        __fetchRelationshiplocationsAscomBgmPersonalDataLocationEntity(_connection, _collectionLocation)
        __fetchRelationshipgameSpacesAscomBgmPersonalDataGameSpaceEntity(_connection, _collectionGameSpace)
        __fetchRelationshipplayersAscomBgmPersonalDataPlayerEntity(_connection, _collectionPlayers)
        val _result: MutableList<MatchWithDetails> = mutableListOf()
        while (_stmt.step()) {
          val _item: MatchWithDetails
          val _tmpMatch: MatchEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpBoardgameId: Long
          _tmpBoardgameId = _stmt.getLong(_columnIndexOfBoardgameId)
          val _tmpGameSpaceId: Long
          _tmpGameSpaceId = _stmt.getLong(_columnIndexOfGameSpaceId)
          val _tmpLocationId: Long
          _tmpLocationId = _stmt.getLong(_columnIndexOfLocationId)
          val _tmpDate: String
          _tmpDate = _stmt.getText(_columnIndexOfDate)
          val _tmpComment: String
          _tmpComment = _stmt.getText(_columnIndexOfComment)
          val _tmpStatus: String
          _tmpStatus = _stmt.getText(_columnIndexOfStatus)
          val _tmpStartedAt: String?
          if (_stmt.isNull(_columnIndexOfStartedAt)) {
            _tmpStartedAt = null
          } else {
            _tmpStartedAt = _stmt.getText(_columnIndexOfStartedAt)
          }
          val _tmpEndedAt: String?
          if (_stmt.isNull(_columnIndexOfEndedAt)) {
            _tmpEndedAt = null
          } else {
            _tmpEndedAt = _stmt.getText(_columnIndexOfEndedAt)
          }
          _tmpMatch = MatchEntity(_tmpId,_tmpBoardgameId,_tmpGameSpaceId,_tmpLocationId,_tmpDate,_tmpComment,_tmpStatus,_tmpStartedAt,_tmpEndedAt)
          val _tmpBoardgame: BoardgameEntity?
          val _tmpKey_4: Long
          _tmpKey_4 = _stmt.getLong(_columnIndexOfBoardgameId)
          _tmpBoardgame = _collectionBoardgame.get(_tmpKey_4)
          if (_tmpBoardgame == null) {
            error("Relationship item 'boardgame' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'boardgameId' and entityColumn named 'id'.")
          }
          val _tmpLocation: LocationEntity?
          val _tmpKey_5: Long
          _tmpKey_5 = _stmt.getLong(_columnIndexOfLocationId)
          _tmpLocation = _collectionLocation.get(_tmpKey_5)
          if (_tmpLocation == null) {
            error("Relationship item 'location' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'locationId' and entityColumn named 'id'.")
          }
          val _tmpGameSpace: GameSpaceEntity?
          val _tmpKey_6: Long
          _tmpKey_6 = _stmt.getLong(_columnIndexOfGameSpaceId)
          _tmpGameSpace = _collectionGameSpace.get(_tmpKey_6)
          if (_tmpGameSpace == null) {
            error("Relationship item 'gameSpace' was expected to be NON-NULL but is NULL in @Relation involving a parent column named 'gameSpaceId' and entityColumn named 'id'.")
          }
          val _tmpPlayersCollection: MutableList<PlayerEntity>
          val _tmpKey_7: Long
          _tmpKey_7 = _stmt.getLong(_columnIndexOfId)
          _tmpPlayersCollection = checkNotNull(_collectionPlayers.get(_tmpKey_7))
          _item = MatchWithDetails(_tmpMatch,_tmpBoardgame,_tmpLocation,_tmpGameSpace,_tmpPlayersCollection)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeLocations(): Flow<List<LocationEntity>> {
    val _sql: String = "SELECT * FROM locations ORDER BY name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("locations")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfNote: Int = getColumnIndexOrThrow(_stmt, "note")
        val _result: MutableList<LocationEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: LocationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _item = LocationEntity(_tmpId,_tmpName,_tmpColor,_tmpNote)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePlayerGameSpaces(): Flow<List<PlayerGameSpaceCrossRef>> {
    val _sql: String = "SELECT * FROM PlayerGameSpaceCrossRef"
    return createFlow(__db, false, arrayOf("PlayerGameSpaceCrossRef")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfPlayerId: Int = getColumnIndexOrThrow(_stmt, "playerId")
        val _columnIndexOfGameSpaceId: Int = getColumnIndexOrThrow(_stmt, "gameSpaceId")
        val _result: MutableList<PlayerGameSpaceCrossRef> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlayerGameSpaceCrossRef
          val _tmpPlayerId: Long
          _tmpPlayerId = _stmt.getLong(_columnIndexOfPlayerId)
          val _tmpGameSpaceId: Long
          _tmpGameSpaceId = _stmt.getLong(_columnIndexOfGameSpaceId)
          _item = PlayerGameSpaceCrossRef(_tmpPlayerId,_tmpGameSpaceId)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeMatchOutcomes(): Flow<List<MatchOutcomeSummary>> {
    val _sql: String = """
        |
        |        SELECT rp.matchId, r.kind, rp.playerId, rp.place,
        |               p.name AS playerName, p.nickname AS playerNickname
        |        FROM result_placements AS rp
        |        JOIN results AS r ON r.matchId = rp.matchId
        |        JOIN players AS p ON p.id = rp.playerId
        |        ORDER BY rp.matchId, rp.place
        |    
        """.trimMargin()
    return createFlow(__db, false, arrayOf("result_placements", "results", "players")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfMatchId: Int = 0
        val _columnIndexOfKind: Int = 1
        val _columnIndexOfPlayerId: Int = 2
        val _columnIndexOfPlace: Int = 3
        val _columnIndexOfName: Int = 4
        val _columnIndexOfNickname: Int = 5
        val _result: MutableList<MatchOutcomeSummary> = mutableListOf()
        while (_stmt.step()) {
          val _item: MatchOutcomeSummary
          val _tmpMatchId: Long
          _tmpMatchId = _stmt.getLong(_columnIndexOfMatchId)
          val _tmpKind: String
          _tmpKind = _stmt.getText(_columnIndexOfKind)
          val _tmpPlayerId: Long
          _tmpPlayerId = _stmt.getLong(_columnIndexOfPlayerId)
          val _tmpPlace: Int
          _tmpPlace = _stmt.getLong(_columnIndexOfPlace).toInt()
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpNickname: String
          _tmpNickname = _stmt.getText(_columnIndexOfNickname)
          _item = MatchOutcomeSummary(_tmpMatchId,_tmpKind,_tmpPlayerId,_tmpPlace,_tmpName,_tmpNickname)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeBoardgames(): Flow<List<BoardgameEntity>> {
    val _sql: String = "SELECT * FROM boardgames ORDER BY name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("boardgames")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfCode: Int = getColumnIndexOrThrow(_stmt, "code")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfMinPlayers: Int = getColumnIndexOrThrow(_stmt, "minPlayers")
        val _columnIndexOfMaxPlayers: Int = getColumnIndexOrThrow(_stmt, "maxPlayers")
        val _columnIndexOfMinAge: Int = getColumnIndexOrThrow(_stmt, "minAge")
        val _columnIndexOfEligibleForDraw: Int = getColumnIndexOrThrow(_stmt, "eligibleForDraw")
        val _columnIndexOfCoverPath: Int = getColumnIndexOrThrow(_stmt, "coverPath")
        val _result: MutableList<BoardgameEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: BoardgameEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCode: String
          _tmpCode = _stmt.getText(_columnIndexOfCode)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpMinPlayers: Int
          _tmpMinPlayers = _stmt.getLong(_columnIndexOfMinPlayers).toInt()
          val _tmpMaxPlayers: Int
          _tmpMaxPlayers = _stmt.getLong(_columnIndexOfMaxPlayers).toInt()
          val _tmpMinAge: Int
          _tmpMinAge = _stmt.getLong(_columnIndexOfMinAge).toInt()
          val _tmpEligibleForDraw: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEligibleForDraw).toInt()
          _tmpEligibleForDraw = _tmp != 0
          val _tmpCoverPath: String?
          if (_stmt.isNull(_columnIndexOfCoverPath)) {
            _tmpCoverPath = null
          } else {
            _tmpCoverPath = _stmt.getText(_columnIndexOfCoverPath)
          }
          _item = BoardgameEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpMinPlayers,_tmpMaxPlayers,_tmpMinAge,_tmpEligibleForDraw,_tmpCoverPath)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCategories(): Flow<List<CategoryEntity>> {
    val _sql: String = "SELECT * FROM categories ORDER BY name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("categories")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSlug: Int = getColumnIndexOrThrow(_stmt, "slug")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _result: MutableList<CategoryEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: CategoryEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpSlug: String
          _tmpSlug = _stmt.getText(_columnIndexOfSlug)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          _item = CategoryEntity(_tmpId,_tmpName,_tmpSlug,_tmpColor,_tmpDescription)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observePlayers(): Flow<List<PlayerEntity>> {
    val _sql: String = "SELECT * FROM players ORDER BY nickname COLLATE NOCASE, name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("players")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfSurname: Int = getColumnIndexOrThrow(_stmt, "surname")
        val _columnIndexOfNickname: Int = getColumnIndexOrThrow(_stmt, "nickname")
        val _columnIndexOfBirthdate: Int = getColumnIndexOrThrow(_stmt, "birthdate")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfMail: Int = getColumnIndexOrThrow(_stmt, "mail")
        val _columnIndexOfGender: Int = getColumnIndexOrThrow(_stmt, "gender")
        val _result: MutableList<PlayerEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: PlayerEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpSurname: String
          _tmpSurname = _stmt.getText(_columnIndexOfSurname)
          val _tmpNickname: String
          _tmpNickname = _stmt.getText(_columnIndexOfNickname)
          val _tmpBirthdate: String
          _tmpBirthdate = _stmt.getText(_columnIndexOfBirthdate)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpGender: String
          _tmpGender = _stmt.getText(_columnIndexOfGender)
          _item = PlayerEntity(_tmpId,_tmpName,_tmpSurname,_tmpNickname,_tmpBirthdate,_tmpColor,_tmpMail,_tmpGender)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun categoryIds(boardgameId: Long): List<Long> {
    val _sql: String = "SELECT categoryId FROM BoardgameCategoryCrossRef WHERE boardgameId = ?"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, boardgameId)
        val _result: MutableList<Long> = mutableListOf()
        while (_stmt.step()) {
          val _item: Long
          _item = _stmt.getLong(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeCategoryIds(boardgameId: Long): Flow<List<Long>> {
    val _sql: String = "SELECT categoryId FROM BoardgameCategoryCrossRef WHERE boardgameId = ?"
    return createFlow(__db, false, arrayOf("BoardgameCategoryCrossRef")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, boardgameId)
        val _result: MutableList<Long> = mutableListOf()
        while (_stmt.step()) {
          val _item: Long
          _item = _stmt.getLong(0)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override fun observeGameSpaces(): Flow<List<GameSpaceEntity>> {
    val _sql: String = "SELECT * FROM game_spaces ORDER BY isDefault DESC, name COLLATE NOCASE"
    return createFlow(__db, false, arrayOf("game_spaces")) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _result: MutableList<GameSpaceEntity> = mutableListOf()
        while (_stmt.step()) {
          val _item: GameSpaceEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          _item = GameSpaceEntity(_tmpId,_tmpName,_tmpDescription,_tmpColor,_tmpIsDefault)
          _result.add(_item)
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun getDefaultGameSpace(): GameSpaceEntity? {
    val _sql: String = "SELECT * FROM game_spaces WHERE isDefault = 1 LIMIT 1"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _columnIndexOfId: Int = getColumnIndexOrThrow(_stmt, "id")
        val _columnIndexOfName: Int = getColumnIndexOrThrow(_stmt, "name")
        val _columnIndexOfDescription: Int = getColumnIndexOrThrow(_stmt, "description")
        val _columnIndexOfColor: Int = getColumnIndexOrThrow(_stmt, "color")
        val _columnIndexOfIsDefault: Int = getColumnIndexOrThrow(_stmt, "isDefault")
        val _result: GameSpaceEntity?
        if (_stmt.step()) {
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          _result = GameSpaceEntity(_tmpId,_tmpName,_tmpDescription,_tmpColor,_tmpIsDefault)
        } else {
          _result = null
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun gameSpaceCount(): Int {
    val _sql: String = "SELECT COUNT(*) FROM game_spaces"
    return performSuspending(__db, true, false) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        val _result: Int
        if (_stmt.step()) {
          val _tmp: Int
          _tmp = _stmt.getLong(0).toInt()
          _result = _tmp
        } else {
          _result = 0
        }
        _result
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearMatchPlayers(matchId: Long) {
    val _sql: String = "DELETE FROM MatchPlayerCrossRef WHERE matchId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, matchId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearPlayerGameSpaces(playerId: Long) {
    val _sql: String = "DELETE FROM PlayerGameSpaceCrossRef WHERE playerId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, playerId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  public override suspend fun clearBoardgameCategories(boardgameId: Long) {
    val _sql: String = "DELETE FROM BoardgameCategoryCrossRef WHERE boardgameId = ?"
    return performSuspending(__db, false, true) { _connection ->
      val _stmt: SQLiteStatement = _connection.prepare(_sql)
      try {
        var _argIndex: Int = 1
        _stmt.bindLong(_argIndex, boardgameId)
        _stmt.step()
      } finally {
        _stmt.close()
      }
    }
  }

  private fun __fetchRelationshipboardgamesAscomBgmPersonalDataBoardgameEntity(_connection: SQLiteConnection, _map: LongSparseArray<BoardgameEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipboardgamesAscomBgmPersonalDataBoardgameEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`code`,`name`,`description`,`minPlayers`,`maxPlayers`,`minAge`,`eligibleForDraw`,`coverPath` FROM `boardgames` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfCode: Int = 1
      val _columnIndexOfName: Int = 2
      val _columnIndexOfDescription: Int = 3
      val _columnIndexOfMinPlayers: Int = 4
      val _columnIndexOfMaxPlayers: Int = 5
      val _columnIndexOfMinAge: Int = 6
      val _columnIndexOfEligibleForDraw: Int = 7
      val _columnIndexOfCoverPath: Int = 8
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: BoardgameEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpCode: String
          _tmpCode = _stmt.getText(_columnIndexOfCode)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpMinPlayers: Int
          _tmpMinPlayers = _stmt.getLong(_columnIndexOfMinPlayers).toInt()
          val _tmpMaxPlayers: Int
          _tmpMaxPlayers = _stmt.getLong(_columnIndexOfMaxPlayers).toInt()
          val _tmpMinAge: Int
          _tmpMinAge = _stmt.getLong(_columnIndexOfMinAge).toInt()
          val _tmpEligibleForDraw: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfEligibleForDraw).toInt()
          _tmpEligibleForDraw = _tmp != 0
          val _tmpCoverPath: String?
          if (_stmt.isNull(_columnIndexOfCoverPath)) {
            _tmpCoverPath = null
          } else {
            _tmpCoverPath = _stmt.getText(_columnIndexOfCoverPath)
          }
          _item_1 = BoardgameEntity(_tmpId,_tmpCode,_tmpName,_tmpDescription,_tmpMinPlayers,_tmpMaxPlayers,_tmpMinAge,_tmpEligibleForDraw,_tmpCoverPath)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshiplocationsAscomBgmPersonalDataLocationEntity(_connection: SQLiteConnection, _map: LongSparseArray<LocationEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshiplocationsAscomBgmPersonalDataLocationEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`color`,`note` FROM `locations` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfColor: Int = 2
      val _columnIndexOfNote: Int = 3
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: LocationEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpNote: String
          _tmpNote = _stmt.getText(_columnIndexOfNote)
          _item_1 = LocationEntity(_tmpId,_tmpName,_tmpColor,_tmpNote)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshipgameSpacesAscomBgmPersonalDataGameSpaceEntity(_connection: SQLiteConnection, _map: LongSparseArray<GameSpaceEntity?>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, false) { _tmpMap ->
        __fetchRelationshipgameSpacesAscomBgmPersonalDataGameSpaceEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `id`,`name`,`description`,`color`,`isDefault` FROM `game_spaces` WHERE `id` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      val _itemKeyIndex: Int = getColumnIndex(_stmt, "id")
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfDescription: Int = 2
      val _columnIndexOfColor: Int = 3
      val _columnIndexOfIsDefault: Int = 4
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        if (_map.containsKey(_tmpKey)) {
          val _item_1: GameSpaceEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpDescription: String
          _tmpDescription = _stmt.getText(_columnIndexOfDescription)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpIsDefault: Boolean
          val _tmp: Int
          _tmp = _stmt.getLong(_columnIndexOfIsDefault).toInt()
          _tmpIsDefault = _tmp != 0
          _item_1 = GameSpaceEntity(_tmpId,_tmpName,_tmpDescription,_tmpColor,_tmpIsDefault)
          _map.put(_tmpKey, _item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  private fun __fetchRelationshipplayersAscomBgmPersonalDataPlayerEntity(_connection: SQLiteConnection, _map: LongSparseArray<MutableList<PlayerEntity>>) {
    if (_map.isEmpty()) {
      return
    }
    if (_map.size() > 999) {
      recursiveFetchLongSparseArray(_map, true) { _tmpMap ->
        __fetchRelationshipplayersAscomBgmPersonalDataPlayerEntity(_connection, _tmpMap)
      }
      return
    }
    val _stringBuilder: StringBuilder = StringBuilder()
    _stringBuilder.append("SELECT `players`.`id` AS `id`,`players`.`name` AS `name`,`players`.`surname` AS `surname`,`players`.`nickname` AS `nickname`,`players`.`birthdate` AS `birthdate`,`players`.`color` AS `color`,`players`.`mail` AS `mail`,`players`.`gender` AS `gender`,_junction.`matchId` FROM `MatchPlayerCrossRef` AS _junction INNER JOIN `players` ON (_junction.`playerId` = `players`.`id`) WHERE _junction.`matchId` IN (")
    val _inputSize: Int = _map.size()
    appendPlaceholders(_stringBuilder, _inputSize)
    _stringBuilder.append(")")
    val _sql: String = _stringBuilder.toString()
    val _stmt: SQLiteStatement = _connection.prepare(_sql)
    var _argIndex: Int = 1
    for (i in 0 until _map.size()) {
      val _item: Long = _map.keyAt(i)
      _stmt.bindLong(_argIndex, _item)
      _argIndex++
    }
    try {
      // _junction.matchId
      val _itemKeyIndex: Int = 8
      if (_itemKeyIndex == -1) {
        return
      }
      val _columnIndexOfId: Int = 0
      val _columnIndexOfName: Int = 1
      val _columnIndexOfSurname: Int = 2
      val _columnIndexOfNickname: Int = 3
      val _columnIndexOfBirthdate: Int = 4
      val _columnIndexOfColor: Int = 5
      val _columnIndexOfMail: Int = 6
      val _columnIndexOfGender: Int = 7
      while (_stmt.step()) {
        val _tmpKey: Long
        _tmpKey = _stmt.getLong(_itemKeyIndex)
        val _tmpRelation: MutableList<PlayerEntity>? = _map.get(_tmpKey)
        if (_tmpRelation != null) {
          val _item_1: PlayerEntity
          val _tmpId: Long
          _tmpId = _stmt.getLong(_columnIndexOfId)
          val _tmpName: String
          _tmpName = _stmt.getText(_columnIndexOfName)
          val _tmpSurname: String
          _tmpSurname = _stmt.getText(_columnIndexOfSurname)
          val _tmpNickname: String
          _tmpNickname = _stmt.getText(_columnIndexOfNickname)
          val _tmpBirthdate: String
          _tmpBirthdate = _stmt.getText(_columnIndexOfBirthdate)
          val _tmpColor: String
          _tmpColor = _stmt.getText(_columnIndexOfColor)
          val _tmpMail: String
          _tmpMail = _stmt.getText(_columnIndexOfMail)
          val _tmpGender: String
          _tmpGender = _stmt.getText(_columnIndexOfGender)
          _item_1 = PlayerEntity(_tmpId,_tmpName,_tmpSurname,_tmpNickname,_tmpBirthdate,_tmpColor,_tmpMail,_tmpGender)
          _tmpRelation.add(_item_1)
        }
      }
    } finally {
      _stmt.close()
    }
  }

  public companion object {
    public fun getRequiredConverters(): List<KClass<*>> = emptyList()
  }
}
