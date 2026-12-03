package com.duadunia.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.duadunia.app.config.GameConfig

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val day: Int = GameConfig.INITIAL_DAY,
    val energy: Int = GameConfig.INITIAL_ENERGY,
    val money: Long = GameConfig.INITIAL_MONEY,
    val heroLevel: Int = GameConfig.INITIAL_HERO_LEVEL,
    val xp: Long = GameConfig.INITIAL_XP,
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
    val totalMoneyEarned: Long = 0L,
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
    val dungeonJson: String = "{}",
    val homeJson: String = "{}",
    val businessesJson: String = "[]",
    val lastDailyIncomeJson: String = "",
    val bankBalance: Long = 0L,
    val weekendActionClaimedDay: Int = 0,
    val friendsJson: String = "{}",
    val friendLastChatDayJson: String = "{}",
    val quickTaskDay: Int = 0,
    val quickTasksJson: String = "[]",
    val weather: String = "CLEAR",
    val timeOfDay: String = "DAY",
    val ownedCompanionsJson: String = "[]",
    val activeCompanionId: String? = null,
    val trainerBoostCount: Int = 0,
    val regionReputationJson: String = "{}",
    val regionRepMilestonesJson: String = "{}",
    val revealedHiddenRegionsJson: String = "{}",
    val visitedLocationsJson: String = "{}",
    val completedQuestsJson: String = "{}",
    val dailyQuestsCompletedDay: Int = 0,
    val dailyQuestsCompletedIdsJson: String = "[]",
    val mealBuffQuestsRemaining: Int = 0,
    val strengthTonicBonus: Int = 0,
    val luckyCharmActive: Boolean = false,
    val teleportScrollActive: Boolean = false,
    // v6: Level 1-1000 scaling, career, charity, rebirth, luxury, crystals, quick bar
    val careerRank: Int = 1,
    val daysWorkedTotal: Int = 0,
    val charityDonatedTotal: Long = 0L,
    val charityRepBonusPct: Int = 0,
    val rebirthCount: Int = 0,
    val rebirthTitle: String? = null,
    val homeLuxuryLevel: Int = 0,
    val businessFranchiseLevel: Int = 0,
    val energyCrystalsUsedJson: String = "{}",
    val totalEnergyCrystalsUsed: Int = 0,
    val permanentCrystalMaxEnergy: Int = 0,
    val dailyEnergyConsumablesUsed: Int = 0,
    val dailyFieldRestUsed: Int = 0,
    val quickBarSlotsJson: String = "[]",
    val quickBarCollapsed: Boolean = false,
    // v7: Quick recovery auto-rest & export/import backup tracking
    val lastExportDay: Int = 0,
    val autoRestEnabled: Boolean = false,
    val autoRestThresholdPct: Int = 35,
    // v8: Romance & Relationships (18+ wholesome, up to 5 partners)
    val relationshipsJson: String = "{}",
    val dateDay: Int = 1,
    val datesTodayCount: Int = 0,
    val pendingRelConflictJson: String = "",
    val lastRelSceneJson: String = ""
)

@Entity(tableName = "items")
data class ItemEntity(
    @PrimaryKey val id: String,
    val name: String,
    val type: String, // "weapon", "armor", "accessory", "potion", "scroll", "food", "material", "loot"
    val price: Long,
    val power: Int,
    val sellValue: Long,
    val requiredLevel: Int = 1,
    val effectType: String = "NONE",
    val effectValue: Int = 0,
    val equipSlot: String? = null,
    val description: String = "",
    val rarity: String = "COMMON",
    val setId: String? = null,
    val tier: Int = 1,
    val crystalTier: Int? = null,
    val affix: String? = null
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
    val xpGained: Long,
    val lootSummary: String,
    val timestamp: Long
)

@Entity(tableName = "internal_backups")
data class BackupEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val kind: String, // "AUTOSAVE" or "PRE_IMPORT"
    val day: Int,
    val heroLevel: Int,
    val tier: Int,
    val money: Long,
    val createdAt: Long,
    val payloadJson: String
)

object SeedItems {
    val all = listOf(
        // Weapons (5 base + 1 goal reward + 5 new)
        ItemEntity("wpn_wooden_dagger", "Belati Kayu", "weapon", 35_000L, 6, 17_500L, 1, "ATTACK", 6, "weapon", "+6 Serangan untuk ekspedisi awal", "COMMON"),
        ItemEntity("wpn_iron_sword", "Pedang Besi", "weapon", 85_000L, 15, 42_500L, 2, "ATTACK", 15, "weapon", "+15 Serangan baja tempa (Min. Lv 2)", "UNCOMMON"),
        ItemEntity("wpn_silver_spear", "Tombak Perak", "weapon", 130_000L, 22, 65_000L, 3, "ATTACK", 22, "weapon", "+22 Serangan tombak ramping penembus zirah (Min. Lv 3)", "UNCOMMON"),
        ItemEntity("wpn_eclipse_blade", "Pedang Gerhana Langka", "weapon", 0L, 22, 110_000L, 1, "ATTACK", 22, "weapon", "+22 Serangan pusaka langka hadiah pencapaian", "EPIC"),
        ItemEntity("wpn_runic_blade", "Pedang Baja Runik", "weapon", 190_000L, 30, 95_000L, 4, "ATTACK", 30, "weapon", "+30 Serangan berukir mantra kuno (Min. Lv 4)", "RARE"),
        ItemEntity("wpn_astral_sword", "Pedang Cahaya Astral", "weapon", 380_000L, 52, 190_000L, 7, "ATTACK", 52, "weapon", "+52 Serangan penakluk raja iblis (Min. Lv 7)", "EPIC"),

        // 5 New Weapons
        ItemEntity("wpn_copper_axe", "Kapak Tembaga", "weapon", 50_000L, 10, 25_000L, 1, "ATTACK", 10, "weapon", "Kapak tebas ringan untuk penjelajah awal (+10 ATK)", "COMMON"),
        ItemEntity("wpn_wolf_fang_blade", "Pedang Taring Serigala", "weapon", 150_000L, 27, 75_000L, 4, "ATTACK", 27, "weapon", "Pedang ringan bertatah taring serigala perak (Min. Lv 4)", "UNCOMMON", "set_forest_stalker"),
        ItemEntity("wpn_frost_halberd", "Tombak Embun Beku", "weapon", 460_000L, 64, 230_000L, 9, "ATTACK", 64, "weapon", "Halberd kristal es penembus zirah berat (Min. Lv 9)", "RARE", "set_frost_warden"),
        ItemEntity("wpn_solar_glaive", "Glaive Bara Surya", "weapon", 640_000L, 80, 320_000L, 12, "ATTACK", 80, "weapon", "Tombak bermata bara dari gurun abadi (Min. Lv 12)", "RARE"),
        ItemEntity("wpn_celestial_greatsword", "Pedang Agung Langit Astral", "weapon", 960_000L, 105, 480_000L, 15, "ATTACK", 105, "weapon", "Pedang legendaris tempaan Kepulauan Langit (Min. Lv 15)", "EPIC", "set_astral_sovereign"),

        // Armors (5 base + 5 new)
        ItemEntity("arm_leather_vest", "Rompi Kulit", "armor", 30_000L, 5, 15_000L, 1, "DEFENSE", 5, "armor", "+5 Pertahanan ringan & lincah", "COMMON"),
        ItemEntity("arm_chainmail", "Zirah Rantai", "armor", 75_000L, 13, 37_500L, 2, "DEFENSE", 13, "armor", "+13 Pertahanan rantai besi (Min. Lv 2)", "UNCOMMON"),
        ItemEntity("arm_shadow_mail", "Zirah Bayangan", "armor", 115_000L, 19, 57_500L, 3, "DEFENSE", 19, "armor", "+19 Pertahanan tenunan gelap fleksibel (Min. Lv 3)", "UNCOMMON"),
        ItemEntity("arm_knight_plate", "Zirah Ksatria", "armor", 170_000L, 26, 85_000L, 4, "DEFENSE", 26, "armor", "+26 Pertahanan pelat baja penuh (Min. Lv 4)", "RARE"),
        ItemEntity("arm_aether_cloak", "Jubah Penjaga Aether", "armor", 340_000L, 45, 170_000L, 7, "DEFENSE", 45, "armor", "+45 Pertahanan magis tingkat tinggi (Min. Lv 7)", "EPIC"),

        // 5 New Armors
        ItemEntity("arm_scout_cloak", "Jubah Pengintai Kabut", "armor", 65_000L, 11, 32_500L, 2, "DEFENSE", 11, "armor", "Jubah penyamar lincah di hutan berkabut (Min. Lv 2)", "UNCOMMON", "set_forest_stalker"),
        ItemEntity("arm_scale_hauberk", "Zirah Sisik Wyvern", "armor", 220_000L, 32, 110_000L, 5, "DEFENSE", 32, "armor", "Lapisan sisik keras tahan cakaran dan api (Min. Lv 5)", "UNCOMMON"),
        ItemEntity("arm_frost_bulwark", "Zirah Pelindung Embun", "armor", 420_000L, 56, 210_000L, 9, "DEFENSE", 56, "armor", "Pelat baja berlapis es abadi (Min. Lv 9)", "RARE", "set_frost_warden"),
        ItemEntity("arm_ember_cuirass", "Pelat Bara Obsidian", "armor", 580_000L, 72, 290_000L, 12, "DEFENSE", 72, "armor", "Zirah gunung berapi penahan serangan mematikan (Min. Lv 12)", "RARE"),
        ItemEntity("arm_celestial_aegis", "Aegis Kaisar Langit", "armor", 880_000L, 94, 440_000L, 15, "DEFENSE", 94, "armor", "Zirah suci berukir cahaya bintang (Min. Lv 15)", "EPIC", "set_astral_sovereign"),

        // Accessories (4 base + 5 new)
        ItemEntity("acc_lucky_clover_ring", "Cincin Semanggi", "accessory", 45_000L, 6, 22_500L, 1, "ACC_LUCK", 6, "accessory", "+6% Keberuntungan peluang menang setiap misi", "UNCOMMON"),
        ItemEntity("acc_vitality_amulet", "Jimat Vitalitas", "accessory", 90_000L, 30, 45_000L, 3, "ACC_MAX_HP", 30, "accessory", "+30 Max HP pahlawan (Min. Lv 3)", "UNCOMMON"),
        ItemEntity("acc_treasure_compass", "Liontin Pencari Harta", "accessory", 150_000L, 20, 75_000L, 5, "ACC_LOOT", 20, "accessory", "+20% peluang jarahan ekstra & langka (Min. Lv 5)", "RARE"),
        ItemEntity("acc_eclipse_sigil", "Cincin Bintang Gerhana", "accessory", 260_000L, 12, 130_000L, 8, "ACC_LUCK", 12, "accessory", "+12% peluang menang misi (Min. Lv 8)", "EPIC"),

        // 5 New Accessories
        ItemEntity("acc_stalker_charm", "Azimat Pemburu Kabut", "accessory", 60_000L, 12, 30_000L, 2, "ACC_LOOT", 12, "accessory", "Gantungan bulu serigala penarik jarahan (Min. Lv 2)", "UNCOMMON", "set_forest_stalker"),
        ItemEntity("acc_ember_ruby", "Batu Delima Bara", "accessory", 180_000L, 55, 90_000L, 6, "ACC_MAX_HP", 55, "accessory", "Permata hangat penambah daya tahan +55 Max HP (Min. Lv 6)", "RARE"),
        ItemEntity("acc_frost_sigil", "Segel Penjaga Embun", "accessory", 320_000L, 10, 160_000L, 9, "ACC_LUCK", 10, "accessory", "Medali dingin penajam akurasi serangan (Min. Lv 9)", "RARE", "set_frost_warden"),
        ItemEntity("acc_sky_pendant", "Liontin Angin Kepulauan", "accessory", 440_000L, 30, 220_000L, 12, "ACC_LOOT", 30, "accessory", "Relik pelaut langit +30% jarahan ekstra & langka (Min. Lv 12)", "RARE"),
        ItemEntity("acc_astral_crown_ring", "Cincin Mahkota Astral", "accessory", 620_000L, 16, 310_000L, 15, "ACC_LUCK", 16, "accessory", "Cincin agung penakluk takdir (Min. Lv 15)", "EPIC", "set_astral_sovereign"),

        // Potions & New Usables
        ItemEntity("pot_healing", "Ramuan Penyembuh", "potion", 20_000L, 45, 10_000L, 1, "HEAL_HP", 45, null, "Pulihkan +45 HP pahlawan seketika", "COMMON"),
        ItemEntity("pot_stamina", "Ramuan Stamina", "potion", 24_000L, 35, 12_000L, 1, "RESTORE_ENERGY", 35, null, "Segarkan tubuh dengan +35 Energi secara instan", "COMMON"),
        ItemEntity("pot_fury", "Eliksir Fokus", "potion", 35_000L, 10, 17_500L, 1, "FOCUS_WIN", 10, null, "+10% Peluang menang untuk 1 misi berikutnya", "COMMON"),
        ItemEntity("pot_greater_healing", "Ramuan Pemulih Agung", "potion", 38_000L, 90, 19_000L, 3, "HEAL_HP", 90, null, "Pulihkan +90 HP pahlawan seketika (Min. Lv 3)", "UNCOMMON"),
        ItemEntity("pot_antidote", "Penawar Racun Herbal", "potion", 18_000L, 25, 9_000L, 1, "ANTIDOTE_CURE", 25, null, "Hilangkan efek racun/lelah agar bisa langsung lanjut bertarung", "COMMON"),
        ItemEntity("pot_strength_tonic", "Tonik Kekuatan Besi", "potion", 42_000L, 12, 21_000L, 2, "STRENGTH_TONIC", 12, null, "Menambah +12 Power sementara selama 1 misi berikutnya", "UNCOMMON"),

        // Scrolls & New Scrolls
        ItemEntity("scr_shield", "Gulungan Perisai", "scroll", 40_000L, 1, 20_000L, 1, "SHIELD_SURVIVE", 1, null, "Melindungi pahlawan agar selamat dari 1 kekalahan tanpa cedera", "RARE"),
        ItemEntity("scr_treasure", "Gulungan Pemburu Harta", "scroll", 42_000L, 50, 21_000L, 1, "TREASURE_LOOT", 50, null, "+50% peluang jarahan ekstra & langka pada misi berikutnya", "RARE"),
        ItemEntity("scr_lucky_charm", "Azimat Keberuntungan", "scroll", 48_000L, 15, 24_000L, 1, "LUCKY_CHARM", 15, null, "Jimat keberuntungan satu kali pakai (+15% menang & jarahan)", "UNCOMMON"),
        ItemEntity("tool_repair_kit", "Alat Perawatan Tempur", "scroll", 36_000L, 30, 18_000L, 1, "REPAIR_KIT", 30, null, "Perlengkapan lapangan untuk memulihkan +30 HP & +20 Energi", "UNCOMMON"),
        ItemEntity("scr_teleport", "Gulungan Teleportasi", "scroll", 52_000L, 50, 26_000L, 1, "TELEPORT_SCROLL", 50, null, "Memindahkan pahlawan langsung ke lokasi misi (-50% energi)", "RARE"),
        ItemEntity("item_map_fragment", "Fragmen Peta Rahasia", "scroll", 45_000L, 20, 22_500L, 1, "MAP_FRAGMENT", 20, null, "Gunakan untuk menyingkap jalur & misi tersembunyi (+20% peta)", "RARE"),

        // Foods
        ItemEntity("food_onigiri", "Roti Panggang Hangat", "food", 8_000L, 15, 4_000L, 1, "FOOD_ENERGY", 15, null, "Bekal murah pengisi +15 Energi kapan saja", "COMMON"),
        ItemEntity("food_herbal_tea", "Teh Herbal Segar", "food", 10_000L, 20, 5_000L, 1, "FOOD_ENERGY", 20, null, "Minuman hangat pemulih +20 Energi secara praktis", "COMMON"),
        ItemEntity("food_bento", "Nasi Rames Komplit", "food", 14_000L, 28, 7_000L, 1, "FOOD_ENERGY", 28, null, "Makanan hemat +28 Energi dan +10 HP dari inventori", "COMMON"),
        ItemEntity("food_artisan_pie", "Pai Daging Hangat", "food", 22_000L, 42, 11_000L, 1, "FOOD_ENERGY", 42, null, "Bekal panggang lezat pemulih +42 Energi & +15 HP", "UNCOMMON"),

        // Gathering Materials
        ItemEntity("mat_forest_herb", "Herba Hutan Kabut", "material", 0L, 0, 9_000L, 1, "NONE", 0, null, "Daun penyembuh liar dari Hutan Kabut untuk racikan ramuan", "COMMON"),
        ItemEntity("mat_beast_hide", "Kulit Binatang Liar", "material", 0L, 0, 11_000L, 1, "NONE", 0, null, "Kulit tebal serigala & beruang hutan untuk penguat zirah", "COMMON"),
        ItemEntity("mat_ancient_ore", "Bijih Besi Kuno", "material", 0L, 0, 16_000L, 1, "NONE", 0, null, "Logam murni dari reruntuhan & pegunungan untuk menempa gear", "COMMON"),
        ItemEntity("mat_rune_shard", "Serpihan Rune Sihir", "material", 0L, 0, 18_000L, 1, "NONE", 0, null, "Batu ukir bermuatan mana untuk ramuan fokus dan tempa lanjutan", "COMMON"),
        ItemEntity("mat_swamp_resin", "Getah Rawa Bercahaya", "material", 0L, 0, 20_000L, 1, "NONE", 0, null, "Resin berenergi tinggi dari rawa berkabut", "COMMON"),
        ItemEntity("mat_frost_crystal", "Kristal Embun Beku", "material", 0L, 0, 26_000L, 1, "NONE", 0, null, "Kristal dingin pemurni energi dari Pegunungan Beku", "COMMON"),
        ItemEntity("mat_shadow_dust", "Debu Kristal Bayangan", "material", 0L, 0, 32_000L, 1, "NONE", 0, null, "Partikel sihir pekat dari Kastil Bayangan", "COMMON"),
        ItemEntity("mat_sunken_pearl", "Mutiara Kuil Tenggelam", "material", 0L, 0, 36_000L, 1, "NONE", 0, null, "Mutiara bercahaya biru dari dasar kuil laut", "UNCOMMON"),
        ItemEntity("mat_ember_core", "Bara Inti Gurun", "material", 0L, 0, 42_000L, 1, "NONE", 0, null, "Batu panas abadi dari bukit pasir vulkanik", "RARE"),
        ItemEntity("mat_sky_feather", "Bulu Angin Langit", "material", 0L, 0, 50_000L, 1, "NONE", 0, null, "Bulu ringan berkilau keemasan dari awan tertinggi", "RARE"),

        // Common & Regional Loots
        ItemEntity("loot_goblin_fang", "Taring Goblin", "loot", 0L, 0, 22_000L, 1, "NONE", 0, null, "Jarahan gua, dicari kolektor barang antik", "COMMON"),
        ItemEntity("loot_glowing_shroom", "Jamur Bercahaya", "loot", 0L, 0, 28_000L, 1, "NONE", 0, null, "Bahan alkimia langka bernilai tinggi", "COMMON"),
        ItemEntity("loot_wolf_pelt", "Kulit Serigala Perak", "loot", 0L, 0, 32_000L, 1, "NONE", 0, null, "Bulu tebal serigala lembah bernilai jual baik", "COMMON"),
        ItemEntity("loot_goblin_horn", "Tanduk Komandan Goblin", "loot", 0L, 0, 38_000L, 1, "NONE", 0, null, "Trofi pemimpin kamp goblin", "UNCOMMON"),
        ItemEntity("loot_mana_shard", "Kristal Mana Retak", "loot", 0L, 0, 50_000L, 1, "NONE", 0, null, "Pecahan energi murni dari menara tua", "UNCOMMON"),
        ItemEntity("loot_bronze_relic", "Relik Perunggu", "loot", 0L, 0, 62_000L, 1, "NONE", 0, null, "Artefak kerajaan kuno yang masih utuh", "UNCOMMON"),
        ItemEntity("loot_ancient_tome", "Kitab Kuno Katakomba", "loot", 0L, 0, 78_000L, 1, "NONE", 0, null, "Manuskrip sihir langka dari ruang bawah tanah", "UNCOMMON"),
        ItemEntity("loot_venom_gland", "Kelenjar Bisa Rawa", "loot", 0L, 0, 82_000L, 1, "NONE", 0, null, "Bahan penawar racun langka bagi tabib kota", "UNCOMMON"),
        ItemEntity("loot_wyvern_scale", "Sisik Wyvern", "loot", 0L, 0, 105_000L, 1, "NONE", 0, null, "Sisik keras berkilau dari ngarai bayangan", "UNCOMMON"),
        ItemEntity("loot_soul_stone", "Batu Jiwa Murni", "loot", 0L, 0, 130_000L, 1, "NONE", 0, null, "Permata berdenyut penuh sihir purba", "RARE"),
        ItemEntity("loot_dragon_heart", "Jantung Naga Purba", "loot", 0L, 0, 175_000L, 1, "NONE", 0, null, "Relik panas membara dari benteng naga kuno", "RARE"),
        ItemEntity("loot_obsidian_plate", "Lempeng Obsidian", "loot", 0L, 0, 195_000L, 1, "NONE", 0, null, "Pecahan tubuh golem kawah vulkanik", "RARE"),
        ItemEntity("loot_shadow_crown", "Mahkota Raja Bayangan", "loot", 0L, 0, 250_000L, 1, "NONE", 0, null, "Trofi kemenangan bos jurang hitam", "RARE"),
        ItemEntity("loot_titan_core", "Inti Titan Purba", "loot", 0L, 0, 320_000L, 1, "NONE", 0, null, "Jantung mekanis bercahaya dari Titan Golem", "EPIC"),
        ItemEntity("loot_emperor_scale", "Sisik Kaisar Naga", "loot", 0L, 0, 420_000L, 1, "NONE", 0, null, "Sisik keemasan tak tertembus milik Kaisar Naga", "EPIC"),
        ItemEntity("loot_coral_trident", "Trisula Karang Kuno", "loot", 0L, 0, 115_000L, 1, "NONE", 0, null, "Senjata seremonial penjaga kuil bawah laut", "UNCOMMON"),
        ItemEntity("loot_sun_scarab", "Skarab Emas Gurun", "loot", 0L, 0, 145_000L, 1, "NONE", 0, null, "Relik kuno bermata batu matahari bernilai tinggi", "RARE"),
        ItemEntity("loot_zephyr_crest", "Lambang Angin Zefir", "loot", 0L, 0, 210_000L, 1, "NONE", 0, null, "Lencana kesatria langit pemburu awan", "EPIC"),
        ItemEntity("loot_leviathan_scale", "Sisik Leviathan Laut", "loot", 0L, 0, 280_000L, 1, "NONE", 0, null, "Sisik keras berkilau dari penguasa Kuil Bawah Laut", "RARE"),
        ItemEntity("loot_sky_sovereign_crown", "Mahkota Penguasa Langit", "loot", 0L, 0, 460_000L, 1, "NONE", 0, null, "Mahkota tertinggi dari Kepulauan Langit", "EPIC"),

        // Rare Equippable Loots (5-10% drops)
        ItemEntity("loot_rare_goblin_charm", "Jimat Goblin Emas", "loot", 0L, 15, 95_000L, 1, "ACC_LOOT", 15, "accessory", "Jarahan langka! Pakai (+15% jarahan) atau jual mahal", "RARE"),
        ItemEntity("loot_rare_undead_ring", "Cincin Raja Terkutuk", "loot", 0L, 9, 135_000L, 3, "ACC_LUCK", 9, "accessory", "Jarahan langka! Pakai (+9% peluang menang, Min. Lv 3) atau jual mahal", "RARE"),
        ItemEntity("loot_rare_golem_core", "Inti Kristal Golem", "loot", 0L, 40, 160_000L, 4, "ACC_MAX_HP", 40, "accessory", "Jarahan langka! Pakai (+40 Max HP, Min. Lv 4) atau jual mahal", "RARE"),
        ItemEntity("loot_rare_dragon_fang_blade", "Pedang Taring Naga", "loot", 0L, 38, 220_000L, 5, "ATTACK", 38, "weapon", "Jarahan langka! Pakai (+38 ATK, Min. Lv 5) atau jual sangat mahal", "RARE")
    )
}
