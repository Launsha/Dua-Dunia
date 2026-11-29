package com.duadunia.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.duadunia.app.config.GameConfig

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val day: Int = GameConfig.INITIAL_DAY,
    val energy: Int = GameConfig.INITIAL_ENERGY,
    val money: Int = GameConfig.INITIAL_MONEY,
    val heroLevel: Int = GameConfig.INITIAL_HERO_LEVEL,
    val xp: Int = GameConfig.INITIAL_XP,
    val hp: Int = GameConfig.BASE_MAX_HP,
    val attack: Int = GameConfig.INITIAL_ATTACK,
    val defense: Int = GameConfig.INITIAL_DEFENSE,
    val weaponId: String? = null,
    val armorId: String? = null,
    val mustRest: Boolean = false,
    val activePotionAttackBonus: Int = 0,
    val lastBossClearedTier: Int = 0,
    val dailyStreak: Int = 0,
    val lastActionDay: Int = 0,
    val streakCosmeticUnlocked: Boolean = false,
    val questsWon: Int = 0,
    val totalMoneyEarned: Int = 0,
    val activeGoalIndex: Int = 0,
    val lastRealEventId: String? = null,
    val lastFantasyEventId: String? = null,
    val pendingEventId: String? = null,
    val endingShown: Boolean = false
)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "weapon", "armor", "potion", "loot"
    val price: Int,
    val power: Int,
    val sellValue: Int
)

@Entity(tableName = "inventory")
data class InventoryEntity(
    @PrimaryKey val itemId: String,
    val quantity: Int
)

@Entity(tableName = "game_logs")
data class GameLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val world: String, // "REAL" or "FANTASY"
    val text: String,
    val timestamp: Long
)

@Entity(tableName = "battle_history")
data class BattleHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val day: Int,
    val questName: String,
    val enemies: String,
    val won: Boolean,
    val damageTaken: Int,
    val xpGained: Int,
    val lootSummary: String,
    val timestamp: Long
)

object SeedItems {
    val all = listOf(
        ItemEntity("wpn_wooden_dagger", "Belati Kayu", "weapon", 35_000, 6, 17_500),
        ItemEntity("wpn_iron_sword", "Pedang Besi", "weapon", 85_000, 15, 42_500),
        ItemEntity("wpn_eclipse_blade", "Pedang Gerhana Langka", "weapon", 0, 22, 110_000),
        ItemEntity("wpn_runic_blade", "Pedang Baja Runik", "weapon", 190_000, 30, 95_000),
        ItemEntity("wpn_astral_sword", "Pedang Cahaya Astral", "weapon", 380_000, 52, 190_000),
        ItemEntity("arm_leather_vest", "Rompi Kulit", "armor", 30_000, 5, 15_000),
        ItemEntity("arm_chainmail", "Zirah Rantai", "armor", 75_000, 13, 37_500),
        ItemEntity("arm_knight_plate", "Zirah Ksatria", "armor", 170_000, 26, 85_000),
        ItemEntity("arm_aether_cloak", "Jubah Penjaga Aether", "armor", 340_000, 45, 170_000),
        ItemEntity("pot_healing", "Ramuan Penyembuh", "potion", 20_000, 45, 10_000),
        ItemEntity("pot_fury", "Eliksir Kekuatan", "potion", 35_000, 10, 17_500),
        ItemEntity("loot_goblin_fang", "Taring Goblin", "loot", 0, 0, 22_000),
        ItemEntity("loot_glowing_shroom", "Jamur Bercahaya", "loot", 0, 0, 28_000),
        ItemEntity("loot_mana_shard", "Kristal Mana Retak", "loot", 0, 0, 50_000),
        ItemEntity("loot_ancient_tome", "Kitab Kuno Katakomba", "loot", 0, 0, 78_000),
        ItemEntity("loot_bronze_relic", "Relik Perunggu", "loot", 0, 0, 62_000),
        ItemEntity("loot_wyvern_scale", "Sisik Wyvern", "loot", 0, 0, 105_000),
        ItemEntity("loot_soul_stone", "Batu Jiwa Murni", "loot", 0, 0, 130_000),
        ItemEntity("loot_dragon_heart", "Jantung Naga Purba", "loot", 0, 0, 175_000),
        ItemEntity("loot_shadow_crown", "Mahkota Raja Bayangan", "loot", 0, 0, 250_000)
    )
}
