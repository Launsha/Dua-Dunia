package com.duadunia.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.duadunia.app.data.model.BackupEntity
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DuaDuniaDao {
    @Query("SELECT * FROM player WHERE id = 1")
    fun observePlayer(): Flow<PlayerEntity?>

    @Query("SELECT * FROM player WHERE id = 1")
    suspend fun getPlayer(): PlayerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPlayer(player: PlayerEntity)

    @Query("SELECT * FROM items")
    fun observeItems(): Flow<List<ItemEntity>>

    @Query("SELECT * FROM items")
    suspend fun getAllItems(): List<ItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItems(items: List<ItemEntity>)

    @Query("SELECT * FROM inventory WHERE quantity > 0")
    fun observeInventory(): Flow<List<InventoryEntity>>

    @Query("SELECT * FROM inventory WHERE quantity > 0")
    suspend fun getInventory(): List<InventoryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertInventory(entry: InventoryEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryAll(entries: List<InventoryEntity>)

    @Query("DELETE FROM inventory WHERE itemId = :itemId")
    suspend fun deleteInventoryItem(itemId: String)

    @Query("DELETE FROM inventory")
    suspend fun clearInventory()

    @Query("SELECT * FROM game_logs ORDER BY timestamp DESC, id DESC LIMIT 120")
    fun observeLogs(): Flow<List<GameLogEntity>>

    @Query("SELECT * FROM game_logs ORDER BY timestamp ASC, id ASC")
    suspend fun getAllLogs(): List<GameLogEntity>

    @Insert
    suspend fun insertLog(log: GameLogEntity)

    @Insert
    suspend fun insertLogs(logs: List<GameLogEntity>)

    @Query("DELETE FROM game_logs")
    suspend fun clearLogs()

    @Query("SELECT * FROM battle_history ORDER BY timestamp DESC, id DESC LIMIT 10")
    fun observeRecentBattles(): Flow<List<BattleHistoryEntity>>

    @Query("SELECT * FROM battle_history ORDER BY timestamp ASC, id ASC")
    suspend fun getAllBattles(): List<BattleHistoryEntity>

    @Insert
    suspend fun insertBattle(battle: BattleHistoryEntity)

    @Insert
    suspend fun insertBattles(battles: List<BattleHistoryEntity>)

    @Query("DELETE FROM battle_history")
    suspend fun clearBattles()

    @Query("SELECT * FROM internal_backups ORDER BY createdAt DESC, id DESC")
    fun observeBackups(): Flow<List<BackupEntity>>

    @Query("SELECT * FROM internal_backups WHERE kind = :kind ORDER BY createdAt DESC, id DESC")
    suspend fun getBackupsByKind(kind: String): List<BackupEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBackup(backup: BackupEntity)

    @Query("DELETE FROM internal_backups WHERE id = :id")
    suspend fun deleteBackupById(id: Long)

    @Query("DELETE FROM internal_backups WHERE kind = :kind")
    suspend fun clearBackupsByKind(kind: String)
}
