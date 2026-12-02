package com.duadunia.app.data.repository

import androidx.room.withTransaction
import com.duadunia.app.data.local.DuaDuniaDatabase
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

    suspend fun ensureInitialized() {
        db.withTransaction {
            dao.upsertItems(SeedItems.all)
            if (dao.getPlayer() == null) {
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
