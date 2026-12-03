package com.duadunia.app.data.repository

import androidx.room.withTransaction
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.data.backup.SaveBackupManager
import com.duadunia.app.data.backup.SaveDataPayload
import com.duadunia.app.data.backup.SaveSettingsSnapshot
import com.duadunia.app.data.local.DuaDuniaDatabase
import com.duadunia.app.data.model.BackupEntity
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.data.model.SeedItems
import com.duadunia.app.engine.EngineMutation
import kotlinx.coroutines.flow.Flow

class GameRepository(private val db: DuaDuniaDatabase) {
    private val dao = db.dao()

    val playerFlow: Flow<PlayerEntity?> = dao.observePlayer()
    val itemsFlow: Flow<List<ItemEntity>> = dao.observeItems()
    val inventoryFlow: Flow<List<InventoryEntity>> = dao.observeInventory()
    val logsFlow: Flow<List<GameLogEntity>> = dao.observeLogs()
    val battleHistoryFlow: Flow<List<BattleHistoryEntity>> = dao.observeRecentBattles()
    val backupsFlow: Flow<List<BackupEntity>> = dao.observeBackups()

    suspend fun ensureInitialized(): Boolean {
        var hadExisting = true
        db.withTransaction {
            dao.upsertItems(SeedItems.all)
            if (dao.getPlayer() == null) {
                hadExisting = false
                dao.upsertPlayer(PlayerEntity())
                dao.upsertInventory(InventoryEntity("pot_healing", 1))
                dao.insertLog(
                    GameLogEntity(
                        world = "REAL",
                        text = "Hari pertama dimulai. Bekerjalah untuk mencari uang dan bekali pahlawanmu di dunia sebelah.",
                        timestamp = System.currentTimeMillis()
                    )
                )
            }
        }
        return hadExisting
    }

    suspend fun applyMutation(mutation: EngineMutation, previousInventoryKeys: Set<String>) {
        if (!mutation.ok) return
        db.withTransaction {
            dao.upsertPlayer(mutation.player)

            for (key in previousInventoryKeys) {
                if (!mutation.updatedInventory.containsKey(key)) {
                    dao.deleteInventoryItem(key)
                }
            }
            for ((itemId, qty) in mutation.updatedInventory) {
                if (qty > 0) {
                    dao.upsertInventory(InventoryEntity(itemId, qty))
                } else {
                    dao.deleteInventoryItem(itemId)
                }
            }

            val baseTime = System.currentTimeMillis()
            mutation.logs.forEachIndexed { index, (world, text) ->
                dao.insertLog(
                    GameLogEntity(
                        world = world,
                        text = text,
                        timestamp = baseTime + index
                    )
                )
            }

            if (mutation.battleRecords.isNotEmpty()) {
                mutation.battleRecords.forEach { record ->
                    dao.insertBattle(record)
                }
            } else {
                mutation.battleRecord?.let { record ->
                    dao.insertBattle(record)
                }
            }
        }
    }

    suspend fun saveRollingAutosave(settings: SaveSettingsSnapshot) {
        db.withTransaction {
            val player = dao.getPlayer() ?: return@withTransaction
            val payload = SaveBackupManager.buildPayload(
                player = player,
                inventory = dao.getInventory(),
                logs = dao.getAllLogs(),
                battleHistory = dao.getAllBattles(),
                settings = settings
            )
            val existingSameDay = dao.getBackupsByKind("AUTOSAVE").filter { it.day == player.day }
            existingSameDay.forEach { dao.deleteBackupById(it.id) }
            dao.insertBackup(SaveBackupManager.toBackupEntity("AUTOSAVE", payload))

            val allAutosaves = dao.getBackupsByKind("AUTOSAVE")
            if (allAutosaves.size > ScaleConfig.MAX_ROLLING_AUTOSAVES) {
                allAutosaves.drop(ScaleConfig.MAX_ROLLING_AUTOSAVES).forEach { stale ->
                    dao.deleteBackupById(stale.id)
                }
            }
        }
    }

    suspend fun buildExportJsonAndMarkExported(settings: SaveSettingsSnapshot): Pair<String, String>? {
        var result: Pair<String, String>? = null
        db.withTransaction {
            val player = dao.getPlayer() ?: return@withTransaction
            val markedPlayer = player.copy(lastExportDay = player.day)
            dao.upsertPlayer(markedPlayer)
            val payload = SaveBackupManager.buildPayload(
                player = markedPlayer,
                inventory = dao.getInventory(),
                logs = dao.getAllLogs(),
                battleHistory = dao.getAllBattles(),
                settings = settings
            )
            result = SaveBackupManager.exportToJson(payload)
        }
        return result
    }

    suspend fun getFullSnapshotForSelfTest(settings: SaveSettingsSnapshot): SaveDataPayload? {
        val player = dao.getPlayer() ?: return null
        return SaveBackupManager.buildPayload(
            player = player,
            inventory = dao.getInventory(),
            logs = dao.getAllLogs(),
            battleHistory = dao.getAllBattles(),
            settings = settings
        )
    }

    suspend fun restoreFromPayload(
        payload: SaveDataPayload,
        backupBeforeOverwrite: Boolean,
        currentSettings: SaveSettingsSnapshot
    ) {
        db.withTransaction {
            if (backupBeforeOverwrite) {
                val curPlayer = dao.getPlayer()
                if (curPlayer != null) {
                    val prePayload = SaveBackupManager.buildPayload(
                        player = curPlayer,
                        inventory = dao.getInventory(),
                        logs = dao.getAllLogs(),
                        battleHistory = dao.getAllBattles(),
                        settings = currentSettings
                    )
                    dao.clearBackupsByKind("PRE_IMPORT")
                    dao.insertBackup(SaveBackupManager.toBackupEntity("PRE_IMPORT", prePayload))
                }
            }

            dao.upsertItems(SeedItems.all)
            dao.upsertPlayer(payload.player)
            dao.clearInventory()
            if (payload.inventory.isNotEmpty()) {
                dao.insertInventoryAll(payload.inventory)
            }
            dao.clearLogs()
            if (payload.logs.isNotEmpty()) {
                dao.insertLogs(payload.logs)
            }
            dao.clearBattles()
            if (payload.battleHistory.isNotEmpty()) {
                dao.insertBattles(payload.battleHistory)
            }
        }
    }

    suspend fun resetNewGame() {
        db.withTransaction {
            dao.clearInventory()
            dao.clearLogs()
            dao.clearBattles()
            dao.upsertItems(SeedItems.all)
            dao.upsertPlayer(PlayerEntity())
            dao.upsertInventory(InventoryEntity("pot_healing", 1))
            dao.insertLog(
                GameLogEntity(
                    world = "REAL",
                    text = "Permainan baru dimulai dari Hari ke-1.",
                    timestamp = System.currentTimeMillis()
                )
            )
        }
    }
}
