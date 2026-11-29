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
    val accessoryId: String? = null,
    val weaponUpgrade: Int = 0,
    val armorUpgrade: Int = 0,
    val mustRest: Boolean = false,
    val activePotionAttackBonus: Int = 0,
    val shieldScrollActive: Boolean = false,
    val treasureScrollActive: Boolean = false,
    val mealWinBonusPct: Int = 0,
    val mealHpBuff: Int = 0,
    val libraryXpBonusPct: Int = 0,
    val lastBossClearedTier: Int = 0,
    val lastCompletedQuestId: String? = null,
    val dailyStreak: Int = 0,
    val lastActionDay: Int = 0,
    val streakCosmeticUnlocked: Boolean = false,
    val questsWon: Int = 0,
    val totalMoneyEarned: Int = 0,
    val activeGoalIndex: Int = 0,
    val lastRealEventId: String? = null,
    val lastFantasyEventId: String? = null,
    val pendingEventId: String? = null,
    val endingShown: Boolean = false,
    val fitnessLevel: Int = 1,
    val fitnessXp: Int = 0,
    val cookingLevel: Int = 1,
    val cookingXp: Int = 0,
    val craftingLevel: Int = 1,
    val craftingXp: Int = 0,
    val negotiationLevel: Int = 1,
    val negotiationXp: Int = 0,
    val regionProgressJson: String = "{}",
    val regionBossClearedJson: String = "{}",
    val bestiaryJson: String = "{}",
    val bestiaryMilestonesJson: String = "{}",
    val bountyDay: Int = 0,
    val bountiesJson: String = "[]",
    val dungeonJson: String = "{}"
)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "weapon", "armor", "accessory", "potion", "scroll", "food", "material", "loot"
    val price: Int,
    val power: Int,
    val sellValue: Int,
    val requiredLevel: Int = 1,
    val effectType: String = "NONE",
    val effectValue: Int = 0,
    val equipSlot: String? = null,
    val description: String = ""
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
        // Weapons (5 purchasable + 1 goal reward)
        ItemEntity("wpn_wooden_dagger", "Belati Kayu", "weapon", 35_000, 6, 17_500, 1, "ATTACK", 6, "weapon", "+6 Serangan untuk ekspedisi awal"),
        ItemEntity("wpn_iron_sword", "Pedang Besi", "weapon", 85_000, 15, 42_500, 2, "ATTACK", 15, "weapon", "+15 Serangan baja tempa (Min. Lv 2)"),
        ItemEntity("wpn_silver_spear", "Tombak Perak", "weapon", 130_000, 22, 65_000, 3, "ATTACK", 22, "weapon", "+22 Serangan tombak ramping penembus zirah (Min. Lv 3)"),
        ItemEntity("wpn_eclipse_blade", "Pedang Gerhana Langka", "weapon", 0, 22, 110_000, 1, "ATTACK", 22, "weapon", "+22 Serangan pusaka langka hadiah pencapaian"),
        ItemEntity("wpn_runic_blade", "Pedang Baja Runik", "weapon", 190_000, 30, 95_000, 4, "ATTACK", 30, "weapon", "+30 Serangan berukir mantra kuno (Min. Lv 4)"),
        ItemEntity("wpn_astral_sword", "Pedang Cahaya Astral", "weapon", 380_000, 52, 190_000, 7, "ATTACK", 52, "weapon", "+52 Serangan penakluk raja iblis (Min. Lv 7)"),

        // Armors (5 purchasable)
        ItemEntity("arm_leather_vest", "Rompi Kulit", "armor", 30_000, 5, 15_000, 1, "DEFENSE", 5, "armor", "+5 Pertahanan ringan & lincah"),
        ItemEntity("arm_chainmail", "Zirah Rantai", "armor", 75_000, 13, 37_500, 2, "DEFENSE", 13, "armor", "+13 Pertahanan rantai besi (Min. Lv 2)"),
        ItemEntity("arm_shadow_mail", "Zirah Bayangan", "armor", 115_000, 19, 57_500, 3, "DEFENSE", 19, "armor", "+19 Pertahanan tenunan gelap fleksibel (Min. Lv 3)"),
        ItemEntity("arm_knight_plate", "Zirah Ksatria", "armor", 170_000, 26, 85_000, 4, "DEFENSE", 26, "armor", "+26 Pertahanan pelat baja penuh (Min. Lv 4)"),
        ItemEntity("arm_aether_cloak", "Jubah Penjaga Aether", "armor", 340_000, 45, 170_000, 7, "DEFENSE", 45, "armor", "+45 Pertahanan magis tingkat tinggi (Min. Lv 7)"),

        // Accessories (4 purchasable)
        ItemEntity("acc_lucky_clover_ring", "Cincin Semanggi", "accessory", 45_000, 6, 22_500, 1, "ACC_LUCK", 6, "accessory", "+6% Keberuntungan peluang menang setiap misi"),
        ItemEntity("acc_vitality_amulet", "Jimat Vitalitas", "accessory", 90_000, 30, 45_000, 3, "ACC_MAX_HP", 30, "accessory", "+30 Max HP pahlawan (Min. Lv 3)"),
        ItemEntity("acc_treasure_compass", "Liontin Pencari Harta", "accessory", 150_000, 20, 75_000, 5, "ACC_LOOT", 20, "accessory", "+20% peluang jarahan ekstra & langka (Min. Lv 5)"),
        ItemEntity("acc_eclipse_sigil", "Cincin Bintang Gerhana", "accessory", 260_000, 12, 130_000, 8, "ACC_LUCK", 12, "accessory", "+12% peluang menang misi (Min. Lv 8)"),

        // Potions
        ItemEntity("pot_healing", "Ramuan Penyembuh", "potion", 20_000, 45, 10_000, 1, "HEAL_HP", 45, null, "Pulihkan +45 HP pahlawan seketika"),
        ItemEntity("pot_stamina", "Ramuan Stamina", "potion", 24_000, 35, 12_000, 1, "RESTORE_ENERGY", 35, null, "Segarkan tubuh dengan +35 Energi secara instan"),
        ItemEntity("pot_fury", "Eliksir Fokus", "potion", 35_000, 10, 17_500, 1, "FOCUS_WIN", 10, null, "+10% Peluang menang untuk 1 misi berikutnya"),
        ItemEntity("pot_greater_healing", "Ramuan Pemulih Agung", "potion", 38_000, 90, 19_000, 3, "HEAL_HP", 90, null, "Pulihkan +90 HP pahlawan seketika (Min. Lv 3)"),

        // Scrolls
        ItemEntity("scr_shield", "Gulungan Perisai", "scroll", 40_000, 1, 20_000, 1, "SHIELD_SURVIVE", 1, null, "Melindungi pahlawan agar selamat dari 1 kekalahan tanpa cedera"),
        ItemEntity("scr_treasure", "Gulungan Pemburu Harta", "scroll", 42_000, 50, 21_000, 1, "TREASURE_LOOT", 50, null, "+50% peluang jarahan ekstra & langka pada misi berikutnya"),

        // Cheap Foods
        ItemEntity("food_onigiri", "Roti Panggang Hangat", "food", 8_000, 15, 4_000, 1, "FOOD_ENERGY", 15, null, "Bekal murah pengisi +15 Energi kapan saja"),
        ItemEntity("food_herbal_tea", "Teh Herbal Segar", "food", 10_000, 20, 5_000, 1, "FOOD_ENERGY", 20, null, "Minuman hangat pemulih +20 Energi secara praktis"),
        ItemEntity("food_bento", "Nasi Rames Komplit", "food", 14_000, 28, 7_000, 1, "FOOD_ENERGY", 28, null, "Makanan hemat +28 Energi dan +10 HP dari inventori"),

        // Gathering Materials (Found by exploring regions -> used in Workshop)
        ItemEntity("mat_forest_herb", "Herba Hutan Kabut", "material", 0, 0, 9_000, 1, "NONE", 0, null, "Daun penyembuh liar dari Hutan Kabut untuk racikan ramuan"),
        ItemEntity("mat_beast_hide", "Kulit Binatang Liar", "material", 0, 0, 11_000, 1, "NONE", 0, null, "Kulit tebal serigala & beruang hutan untuk penguat zirah"),
        ItemEntity("mat_ancient_ore", "Bijih Besi Kuno", "material", 0, 0, 16_000, 1, "NONE", 0, null, "Logam murni dari reruntuhan & pegunungan untuk menempa gear"),
        ItemEntity("mat_rune_shard", "Serpihan Rune Sihir", "material", 0, 0, 18_000, 1, "NONE", 0, null, "Batu ukir bermuatan mana untuk ramuan fokus dan tempa lanjutan"),
        ItemEntity("mat_swamp_resin", "Getah Rawa Bercahaya", "material", 0, 0, 20_000, 1, "NONE", 0, null, "Resin berenergi tinggi dari rawa berkabut"),
        ItemEntity("mat_frost_crystal", "Kristal Embun Beku", "material", 0, 0, 26_000, 1, "NONE", 0, null, "Kristal dingin pemurni energi dari Pegunungan Beku"),
        ItemEntity("mat_shadow_dust", "Debu Kristal Bayangan", "material", 0, 0, 32_000, 1, "NONE", 0, null, "Partikel sihir pekat dari Kastil Bayangan"),

        // Common Loots
        ItemEntity("loot_goblin_fang", "Taring Goblin", "loot", 0, 0, 22_000, 1, "NONE", 0, null, "Jarahan gua, dicari kolektor barang antik"),
        ItemEntity("loot_glowing_shroom", "Jamur Bercahaya", "loot", 0, 0, 28_000, 1, "NONE", 0, null, "Bahan alkimia langka bernilai tinggi"),
        ItemEntity("loot_wolf_pelt", "Kulit Serigala Perak", "loot", 0, 0, 32_000, 1, "NONE", 0, null, "Bulu tebal serigala lembah bernilai jual baik"),
        ItemEntity("loot_goblin_horn", "Tanduk Komandan Goblin", "loot", 0, 0, 38_000, 1, "NONE", 0, null, "Trofi pemimpin kamp goblin"),
        ItemEntity("loot_mana_shard", "Kristal Mana Retak", "loot", 0, 0, 50_000, 1, "NONE", 0, null, "Pecahan energi murni dari menara tua"),
        ItemEntity("loot_bronze_relic", "Relik Perunggu", "loot", 0, 0, 62_000, 1, "NONE", 0, null, "Artefak kerajaan kuno yang masih utuh"),
        ItemEntity("loot_ancient_tome", "Kitab Kuno Katakomba", "loot", 0, 0, 78_000, 1, "NONE", 0, null, "Manuskrip sihir langka dari ruang bawah tanah"),
        ItemEntity("loot_venom_gland", "Kelenjar Bisa Rawa", "loot", 0, 0, 82_000, 1, "NONE", 0, null, "Bahan penawar racun langka bagi tabib kota"),
        ItemEntity("loot_wyvern_scale", "Sisik Wyvern", "loot", 0, 0, 105_000, 1, "NONE", 0, null, "Sisik keras berkilau dari ngarai bayangan"),
        ItemEntity("loot_soul_stone", "Batu Jiwa Murni", "loot", 0, 0, 130_000, 1, "NONE", 0, null, "Permata berdenyut penuh sihir purba"),
        ItemEntity("loot_dragon_heart", "Jantung Naga Purba", "loot", 0, 0, 175_000, 1, "NONE", 0, null, "Relik panas membara dari benteng naga kuno"),
        ItemEntity("loot_obsidian_plate", "Lempeng Obsidian", "loot", 0, 0, 195_000, 1, "NONE", 0, null, "Pecahan tubuh golem kawah vulkanik"),
        ItemEntity("loot_shadow_crown", "Mahkota Raja Bayangan", "loot", 0, 0, 250_000, 1, "NONE", 0, null, "Trofi kemenangan bos jurang hitam"),
        ItemEntity("loot_titan_core", "Inti Titan Purba", "loot", 0, 0, 320_000, 1, "NONE", 0, null, "Jantung mekanis bercahaya dari Titan Golem"),
        ItemEntity("loot_emperor_scale", "Sisik Kaisar Naga", "loot", 0, 0, 420_000, 1, "NONE", 0, null, "Sisik keemasan tak tertembus milik Kaisar Naga"),

        // Rare Equippable Loots (5-10% drops)
        ItemEntity("loot_rare_goblin_charm", "Jimat Goblin Emas", "loot", 0, 15, 95_000, 1, "ACC_LOOT", 15, "accessory", "Jarahan langka! Pakai (+15% jarahan) atau jual mahal"),
        ItemEntity("loot_rare_undead_ring", "Cincin Raja Terkutuk", "loot", 0, 9, 135_000, 3, "ACC_LUCK", 9, "accessory", "Jarahan langka! Pakai (+9% peluang menang, Min. Lv 3) atau jual mahal"),
        ItemEntity("loot_rare_golem_core", "Inti Kristal Golem", "loot", 0, 40, 160_000, 4, "ACC_MAX_HP", 40, "accessory", "Jarahan langka! Pakai (+40 Max HP, Min. Lv 4) atau jual mahal"),
        ItemEntity("loot_rare_dragon_fang_blade", "Pedang Taring Naga", "loot", 0, 38, 220_000, 5, "ATTACK", 38, "weapon", "Jarahan langka! Pakai (+38 ATK, Min. Lv 5) atau jual sangat mahal")
    )
}
