package com.duadunia.app.config

object GameConfig {
    // Player starting values
    const val INITIAL_DAY = 1
    const val MAX_ENERGY = 100
    const val INITIAL_ENERGY = 100
    const val INITIAL_MONEY = 50_000L
    const val INITIAL_HERO_LEVEL = 1
    const val INITIAL_XP = 0L
    const val BASE_MAX_HP = 100
    const val HP_PER_LEVEL = 15
    const val INITIAL_ATTACK = 12
    const val INITIAL_DEFENSE = 8
    const val ATTACK_PER_LEVEL = 3
    const val DEFENSE_PER_LEVEL = 2
    const val XP_PER_LEVEL_MULTIPLIER = 60

    // Level 1-1000 Scaling constants
    const val MAX_HERO_LEVEL = ScaleConfig.MAX_HERO_LEVEL
    const val LEVELS_PER_TIER = ScaleConfig.LEVELS_PER_TIER
    const val MAX_TIER = ScaleConfig.MAX_TIER
    const val HARD_MAX_ENERGY_CAP = ScaleConfig.HARD_MAX_ENERGY_CAP
    const val BASE_MAX_ENERGY = ScaleConfig.BASE_MAX_ENERGY
    const val MAX_GEAR_UPGRADE_EXPANDED = ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED
    val FREE_REST_DAILY_LIMIT: Int? get() = ScaleConfig.FREE_REST_DAILY_LIMIT
    val DAILY_FIELD_REST_LIMIT: Int? get() = ScaleConfig.FREE_REST_DAILY_LIMIT
    const val DAILY_PASSIVE_INCOME_CAP = ScaleConfig.DAILY_PASSIVE_INCOME_CAP
    const val MAX_CAREER_RANK = ScaleConfig.MAX_CAREER_RANK
    const val REBIRTH_STAT_BONUS_PCT = ScaleConfig.REBIRTH_STAT_BONUS_PCT
    const val ENERGY_CONSUMABLE_SURCHARGE_PCT = ScaleConfig.ENERGY_CONSUMABLE_SURCHARGE_PCT
    const val SAVE_SCHEMA_VERSION = ScaleConfig.SAVE_SCHEMA_VERSION
    const val APP_VERSION = ScaleConfig.APP_VERSION
    const val AUTOSAVE_INTERVAL_DAYS = ScaleConfig.AUTOSAVE_INTERVAL_DAYS
    const val MAX_ROLLING_AUTOSAVES = ScaleConfig.MAX_ROLLING_AUTOSAVES
    const val BACKUP_REMINDER_DAYS = ScaleConfig.BACKUP_REMINDER_DAYS
    const val DEFAULT_AUTO_REST_THRESHOLD_PCT = ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT

    // Next day & recovery balance
    const val NEXT_DAY_ENERGY_RESTORE = 45
    const val NEXT_DAY_HP_RESTORE = 25
    const val REAL_EVENT_CHANCE = 0.35
    const val FANTASY_EVENT_CHANCE = 0.25
    const val BUSINESS_EVENT_CHANCE = 0.20
    const val MIN_HP_TO_QUEST = 15

    // Daily login streak balance
    const val STREAK_THRESHOLD_DAYS = 5
    const val STREAK_ENERGY_BONUS = 5
    const val STREAK_COSMETIC_TITLE = "Pengelana Setia"

    // Battle & loot formula bounds
    const val MIN_WIN_CHANCE = 0.05
    const val MAX_WIN_CHANCE = 0.95
    const val BASE_WIN_CHANCE = 0.75
    const val POWER_DIFF_WEIGHT = 0.025
    const val POTION_WIN_CHANCE_BONUS = 0.10
    const val TREASURE_SCROLL_LOOT_BONUS = 0.50
    const val DEFAULT_RARE_DROP_CHANCE = 0.07
    const val BOSS_BASE_DIFFICULTY = 37
    const val BOSS_DIFFICULTY_PER_TIER = 25
    const val SUGGESTED_MIN_POWER_OFFSET = 10

    // Real World skills & upgrades
    const val MAX_SKILL_LEVEL = 15
    const val SKILL_BASE_XP = 20
    const val SKILL_XP_STEP = 15
    const val FITNESS_HP_PER_LEVEL = 8
    const val NEGOTIATION_BONUS_PER_LEVEL = 0.04
    const val MAX_GEAR_UPGRADE = 15
    const val GEAR_UPGRADE_BASE_POWER = 3
    const val DUNGEON_START_ENERGY = 20
    const val DUNGEON_STEP_ENERGY = 10

    // Fantasy Life & Bank & Village constants
    const val HOME_UPKEEP_INTERVAL_DAYS = 7
    const val MAX_COMFORT_BONUS_PCT = 10
    const val BASE_INVENTORY_CAPACITY = 30
    const val STORAGE_SLOTS_PER_LEVEL = 8
    const val MAX_BUSINESSES = 5
    const val MAX_BUSINESS_LEVEL = 5
    const val BUSINESS_MANAGER_UPKEEP_DISCOUNT = 0.25
    const val BANK_DAILY_INTEREST_RATE = 0.02
    const val BANK_DAILY_INTEREST_CAP = 15_000L
    const val MAX_FRIENDSHIP_LEVEL = 5
    const val FRIEND_PERK_LEVEL = 3
    const val MAX_TRAINER_BOOSTS = 5
    const val VILLAGE_HEALER_COST = 18_000L
    const val REGION_REP_MILESTONE = 50

    // History caps
    const val MAX_LOG_ENTRIES = 120
    const val MAX_BATTLE_HISTORY = 10
}

enum class SkillId(val key: String) {
    FITNESS("fitness"),
    COOKING("cooking"),
    CRAFTING("crafting"),
    NEGOTIATION("negotiation")
}

data class SkillDefinition(
    val id: SkillId,
    val name: String,
    val subtitle: String,
    val benefitLabel: String,
    val perksLabel: String = "",
    val maxLevel: Int = GameConfig.MAX_SKILL_LEVEL
)

enum class RealActivityCategory {
    FITNESS, COOKING, LIBRARY
}

data class RealActivityDefinition(
    val id: String,
    val category: RealActivityCategory,
    val skillId: SkillId,
    val name: String,
    val subtitle: String,
    val supportsText: String,
    val benefitPreview: String,
    val energyCost: Int,
    val moneyCost: Int,
    val skillXpReward: Int
)

data class RecipeIngredient(
    val itemId: String,
    val quantity: Int
)

data class WorkshopRecipeDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val resultItemId: String,
    val resultQty: Int,
    val energyCost: Int,
    val moneyCost: Long,
    val ingredients: List<RecipeIngredient>,
    val minCraftingLevel: Int,
    val skillXpReward: Int
)

data class RegionDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val unlockLevel: Int,
    val exploreEnergyCost: Int,
    val enemyTypes: List<EnemyType>,
    val materialIds: List<String>,
    val questIds: List<String>,
    val locations: List<RegionLocationDefinition> = emptyList(),
    val bossName: String,
    val bossEnemyType: EnemyType,
    val bossDifficulty: Int,
    val bossXpReward: Long,
    val bossLootId: String,
    val exploreBonusMoney: Long,
    val exploreBonusItemId: String,
    val tier: Int = 1,
    val maxLevel: Int = 50,
    val prevRegionId: String? = null
)

enum class BountyTargetType {
    WIN_QUEST, EXPLORE_REGION, DEFEAT_ENEMY
}

data class DailyBountyState(
    val id: String,
    val title: String,
    val description: String,
    val targetType: BountyTargetType,
    val enemyType: EnemyType? = null,
    val targetCount: Int,
    val currentCount: Int,
    val rewardMoney: Long,
    val rewardXp: Long,
    val rewardItemId: String? = null,
    val claimed: Boolean = false
)

data class DungeonRunState(
    val active: Boolean = false,
    val floor: Int = 0,
    val maxFloors: Int = 3,
    val awaitingChoice: Boolean = false,
    val accumulatedMoney: Long = 0L,
    val accumulatedXp: Long = 0L,
    val accumulatedLootIds: List<String> = emptyList(),
    val lastFloorText: String = ""
)

data class BestiaryMilestone(
    val id: String,
    val enemyType: EnemyType,
    val label: String,
    val targetKills: Int,
    val bonusText: String,
    val attackBonus: Int = 0,
    val defenseBonus: Int = 0,
    val maxHpBonus: Int = 0,
    val winPctBonus: Int = 0
)

data class JobDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val energyCost: Int,
    val pay: Long,
    val unlockDay: Int = 1,
    val requiredSkillId: SkillId? = null,
    val requiredSkillLevel: Int? = null,
    val category: String = "Umum",
    val minCareerRank: Int = 1
)

data class RecoveryActionDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val moneyCost: Long,
    val energyRestore: Int,
    val hpRestore: Int,
    val kind: String = "REST",
    val minLevel: Int = 1
)

enum class QuestDifficulty {
    EASY, NORMAL, HARD, ELITE, BOSS
}

enum class EnemyType {
    GOBLIN, BEAST, UNDEAD, GOLEM, DRAGON
}

data class EnemyFlavor(
    val win: String,
    val lose: String
)

data class QuestDefinition(
    val id: String,
    val regionId: String,
    val difficulty: QuestDifficulty,
    val enemyType: EnemyType,
    val name: String,
    val subtitle: String,
    val enemies: String,
    val energyCost: Int,
    val baseDifficulty: Int,
    val recommendedLevel: Int,
    val xpReward: Long,
    val unlockLevel: Int = 1,
    val bossTier: Int? = null,
    val minWinDamage: Int,
    val maxWinDamage: Int,
    val minLossDamage: Int,
    val maxLossDamage: Int,
    val lootPool: List<String>,
    val rareDropId: String? = null,
    val rareDropChance: Double = GameConfig.DEFAULT_RARE_DROP_CHANCE,
    val chainId: String? = null,
    val chainStep: Int? = null,
    val prereqQuestId: String? = null,
    val chainFinalRewardMoney: Long = 0L,
    val chainFinalRewardItemId: String? = null,
    val isDaily: Boolean = false,
    val dailyBonusMoney: Long = 0L,
    val isHidden: Boolean = false,
    val hiddenUnlockProgress: Int = 60,
    val tier: Int = 1
)

data class RandomEventEffect(
    val money: Long = 0L,
    val energy: Int = 0,
    val hp: Int = 0,
    val xp: Long = 0L,
    val itemId: String? = null,
    val itemQty: Int = 1
)

data class RandomEventChoice(
    val id: String,
    val label: String,
    val tradeoffHint: String,
    val chance: Double? = null,
    val minMoneyCost: Long? = null,
    val successText: String,
    val successEffect: RandomEventEffect,
    val failureText: String? = null,
    val failureEffect: RandomEventEffect? = null
)

data class RandomEventDefinition(
    val id: String,
    val world: String, // "REAL" or "FANTASY"
    val title: String,
    val text: String,
    val choices: List<RandomEventChoice>
)

enum class GoalType {
    FIRST_WEAPON, WIN_QUESTS, SAVE_MONEY, SURVIVE_DAYS, HERO_LEVEL, DEFEAT_BOSS, DEFEAT_FINAL_BOSS
}

data class GoalReward(
    val label: String,
    val money: Long = 0L,
    val itemId: String? = null,
    val itemQty: Int = 1
)

data class GoalDefinition(
    val id: String,
    val title: String,
    val description: String,
    val type: GoalType,
    val target: Long,
    val reward: GoalReward,
    val isFinal: Boolean = false
)

object GameCatalog {
    val jobs = listOf(
        JobDefinition("job_parttime", "Kerja Paruh Waktu", "Jaga kedai kopi sore hari", 20, 35_000L, unlockDay = 1, category = "Kafe"),
        JobDefinition("job_freelance", "Proyek Freelance", "Desain & olah data klien", 35, 70_000L, unlockDay = 1, category = "Desain"),
        JobDefinition("job_overtime", "Lembur Kantor", "Selesaikan target proyek malam", 50, 115_000L, unlockDay = 1, category = "Manajemen"),
        JobDefinition("job_courier", "Kurir Ekspres", "Antar paket cepat keliling kota", 55, 145_000L, unlockDay = 5, category = "Pengiriman"),
        JobDefinition("job_tutor", "Mentor & Tutor Privat", "Bimbing siswa persiapan ujian", 65, 210_000L, unlockDay = 10, category = "Pendidikan")
    ) + ExpansionCatalog.newJobs + EXPANDED_JOBS

    val recoveryActions = listOf(
        RecoveryActionDefinition("EAT", "Makan Hangat", "Nasi goreng & teh hangat", 15_000L, 30, 15, kind = "FOOD"),
        RecoveryActionDefinition("REST", "Istirahat", "Rebahan pulihkan tenaga & luka", 0L, 25, 45, kind = "REST")
    ) + EXPANDED_RECOVERY_ACTIONS

    val skills = listOf(
        SkillDefinition(
            SkillId.FITNESS,
            "Kebugaran",
            "Olahraga rutin memperkuat fisik pahlawan",
            "+8 Max HP per level di atas Lv 1",
            "Lv 5: +15 HP • Lv 10: +30 HP • Lv 15: +50 HP & +5 DEF"
        ),
        SkillDefinition(
            SkillId.COOKING,
            "Memasak",
            "Bekal masakan memberi buff tempur lebih kuat",
            "Buff misi +5% s/d +15% menang atau +HP serap luka",
            "Lv 5: Buff bertahan 2 misi • Lv 10: +3% Menang • Lv 15: +20 Serap Luka"
        ),
        SkillDefinition(
            SkillId.CRAFTING,
            "Kerajinan",
            "Meracik ramuan & menempa gear +1 s/d +5",
            "Bonus tempa lebih tinggi & bonus hasil racikan",
            "Lv 5: +1 Bonus Ramuan • Lv 10: -15% Biaya Bengkel • Lv 15: +4 Power Tempa"
        ),
        SkillDefinition(
            SkillId.NEGOTIATION,
            "Negosiasi",
            "Tawar-menawar cerdas di jual beli online & bank",
            "+4% harga jual jarahan per level di atas Lv 1",
            "Lv 5: -10% Harga Pasar • Lv 10: +50% Batas Bunga Bank • Lv 15: +10% Harga Jual"
        )
    )

    val realActivities = listOf(
        RealActivityDefinition(
            id = "act_jogging",
            category = RealActivityCategory.FITNESS,
            skillId = SkillId.FITNESS,
            name = "Jogging Taman Kota",
            subtitle = "Lari pagi ringan untuk kebugaran jangka panjang",
            supportsText = "Mendukung Fantasi: +Max HP Pahlawan & +Kebugaran",
            benefitPreview = "+12 XP Kebugaran • Gratis",
            energyCost = 15,
            moneyCost = 0,
            skillXpReward = 12
        ),
        RealActivityDefinition(
            id = "act_gym",
            category = RealActivityCategory.FITNESS,
            skillId = SkillId.FITNESS,
            name = "Latihan Beban di Gym",
            subtitle = "Sesi angkat beban intensif bersama pelatih",
            supportsText = "Mendukung Fantasi: +Max HP Pahlawan & +6 HP pulih",
            benefitPreview = "+22 XP Kebugaran • +6 HP",
            energyCost = 22,
            moneyCost = 12_000,
            skillXpReward = 22
        ),
        RealActivityDefinition(
            id = "act_cook_focus",
            category = RealActivityCategory.COOKING,
            skillId = SkillId.COOKING,
            name = "Masak Bekal Fokus",
            subtitle = "Hidangan berenergi untuk mempertajam insting tempur",
            supportsText = "Mendukung Fantasi: +5%–15% Peluang Menang (1 misi)",
            benefitPreview = "Buff Menang 1 Misi • +16 XP Memasak",
            energyCost = 12,
            moneyCost = 12_000,
            skillXpReward = 16
        ),
        RealActivityDefinition(
            id = "act_cook_hearty",
            category = RealActivityCategory.COOKING,
            skillId = SkillId.COOKING,
            name = "Masak Sup Vitalitas",
            subtitle = "Kaldu bergizi tinggi peredam luka pertarungan",
            supportsText = "Mendukung Fantasi: Serap 15–42 luka di misi berikutnya",
            benefitPreview = "Buff Perisai HP 1 Misi • +16 XP Memasak",
            energyCost = 12,
            moneyCost = 15_000,
            skillXpReward = 16
        ),
        RealActivityDefinition(
            id = "act_study_library",
            category = RealActivityCategory.LIBRARY,
            skillId = SkillId.NEGOTIATION,
            name = "Belajar di Perpustakaan",
            subtitle = "Pelajari taktik monster & catatan perdagangan kuno",
            supportsText = "Mendukung Fantasi: +35% Bonus XP (1 misi) & +Negosiasi",
            benefitPreview = "+35% XP Misi Berikutnya • +14 XP Negosiasi",
            energyCost = 15,
            moneyCost = 5_000,
            skillXpReward = 14
        )
    )

    val workshopRecipes = listOf(
        WorkshopRecipeDefinition(
            id = "craft_pot_healing",
            name = "Racik Ramuan Penyembuh",
            subtitle = "Olah Herba Hutan Kabut menjadi ramuan pemulih +45 HP",
            resultItemId = "pot_healing",
            resultQty = 1,
            energyCost = 10,
            moneyCost = 6_000L,
            ingredients = listOf(RecipeIngredient("mat_forest_herb", 2)),
            minCraftingLevel = 1,
            skillXpReward = 15
        ),
        WorkshopRecipeDefinition(
            id = "craft_pot_stamina",
            name = "Racik Ramuan Stamina",
            subtitle = "Suling herba & getah rawa menjadi pengisi +35 Energi",
            resultItemId = "pot_stamina",
            resultQty = 1,
            energyCost = 12,
            moneyCost = 8_000L,
            ingredients = listOf(RecipeIngredient("mat_forest_herb", 1), RecipeIngredient("mat_swamp_resin", 1)),
            minCraftingLevel = 2,
            skillXpReward = 18
        ),
        WorkshopRecipeDefinition(
            id = "craft_pot_fury",
            name = "Racik Eliksir Fokus",
            subtitle = "Ekstrak Serpihan Rune untuk +10% peluang menang misi",
            resultItemId = "pot_fury",
            resultQty = 1,
            energyCost = 14,
            moneyCost = 12_000L,
            ingredients = listOf(RecipeIngredient("mat_rune_shard", 1), RecipeIngredient("mat_forest_herb", 1)),
            minCraftingLevel = 2,
            skillXpReward = 20
        ),
        WorkshopRecipeDefinition(
            id = "craft_pot_greater_healing",
            name = "Racik Pemulih Agung",
            subtitle = "Ramuan tingkat lanjut pemulih +90 HP dari kristal beku",
            resultItemId = "pot_greater_healing",
            resultQty = 1,
            energyCost = 15,
            moneyCost = 14_000L,
            ingredients = listOf(RecipeIngredient("mat_frost_crystal", 1), RecipeIngredient("mat_swamp_resin", 1)),
            minCraftingLevel = 3,
            skillXpReward = 25
        )
    )

    private val baseRegions = listOf(
        RegionDefinition(
            id = "reg_foggy_forest",
            name = "Hutan Kabut",
            subtitle = "Hutan rimbun gerbang awal tempat goblin & serigala berkeliaran",
            unlockLevel = 1,
            exploreEnergyCost = 10,
            enemyTypes = listOf(EnemyType.GOBLIN, EnemyType.BEAST),
            materialIds = listOf("mat_forest_herb", "mat_beast_hide"),
            questIds = listOf("quest_easy", "quest_beast_meadow", "quest_goblin_camp", "q_chain1_step1", "q_daily_forest", "q_hidden_forest_hollow"),
            locations = ExpansionCatalog.existingRegionLocations["reg_foggy_forest"].orEmpty(),
            bossName = "Raja Goblin Kabut",
            bossEnemyType = EnemyType.GOBLIN,
            bossDifficulty = 30,
            bossXpReward = 120L,
            bossLootId = "loot_goblin_horn",
            exploreBonusMoney = 40_000L,
            exploreBonusItemId = "pot_healing"
        ),
        RegionDefinition(
            id = "reg_old_ruins",
            name = "Reruntuhan Tua",
            subtitle = "Menara & katakomba kuno yang dijaga golem serta ksatria mayat hidup",
            unlockLevel = 3,
            exploreEnergyCost = 14,
            enemyTypes = listOf(EnemyType.GOLEM, EnemyType.UNDEAD),
            materialIds = listOf("mat_ancient_ore", "mat_rune_shard"),
            questIds = listOf("quest_normal", "quest_crypt", "q_chain1_step2", "q_daily_ruins"),
            locations = ExpansionCatalog.existingRegionLocations["reg_old_ruins"].orEmpty(),
            bossName = "Penjaga Kuil Runtuh",
            bossEnemyType = EnemyType.UNDEAD,
            bossDifficulty = 42,
            bossXpReward = 185L,
            bossLootId = "loot_ancient_tome",
            exploreBonusMoney = 65_000L,
            exploreBonusItemId = "pot_fury"
        ),
        RegionDefinition(
            id = "reg_misty_swamp",
            name = "Rawa Berkabut",
            subtitle = "Lembah beracun penghasil getah energi dan sarang monster buas",
            unlockLevel = 5,
            exploreEnergyCost = 16,
            enemyTypes = listOf(EnemyType.BEAST, EnemyType.UNDEAD),
            materialIds = listOf("mat_swamp_resin", "mat_forest_herb"),
            questIds = listOf("quest_swamp_beasts", "quest_hard", "quest_undead_fort", "quest_boss", "q_chain1_step3"),
            locations = ExpansionCatalog.existingRegionLocations["reg_misty_swamp"].orEmpty(),
            bossName = "Hydra Rawa Beracun",
            bossEnemyType = EnemyType.BEAST,
            bossDifficulty = 54,
            bossXpReward = 260L,
            bossLootId = "loot_venom_gland",
            exploreBonusMoney = 95_000L,
            exploreBonusItemId = "scr_treasure"
        ),
        RegionDefinition(
            id = "reg_frost_mountain",
            name = "Pegunungan Beku",
            subtitle = "Puncak salju tempat bijih kuno & kristal dingin terbentuk",
            unlockLevel = 8,
            exploreEnergyCost = 20,
            enemyTypes = listOf(EnemyType.GOLEM, EnemyType.DRAGON),
            materialIds = listOf("mat_frost_crystal", "mat_ancient_ore"),
            questIds = listOf("quest_citadel", "quest_obsidian_golems", "quest_boss_colossus"),
            locations = ExpansionCatalog.existingRegionLocations["reg_frost_mountain"].orEmpty(),
            bossName = "Titan Es Purba",
            bossEnemyType = EnemyType.GOLEM,
            bossDifficulty = 68,
            bossXpReward = 360L,
            bossLootId = "loot_obsidian_plate",
            exploreBonusMoney = 140_000L,
            exploreBonusItemId = "scr_shield"
        ),
        RegionDefinition(
            id = "reg_shadow_castle",
            name = "Kastil Bayangan",
            subtitle = "Benteng akhir tempat naga bayangan & debu sihir gelap berkumpul",
            unlockLevel = 11,
            exploreEnergyCost = 24,
            enemyTypes = listOf(EnemyType.DRAGON, EnemyType.UNDEAD),
            materialIds = listOf("mat_shadow_dust", "mat_rune_shard"),
            questIds = listOf("quest_abyssal_wyrm", "quest_boss_emperor"),
            locations = ExpansionCatalog.existingRegionLocations["reg_shadow_castle"].orEmpty(),
            bossName = "Adipati Naga Bayangan",
            bossEnemyType = EnemyType.DRAGON,
            bossDifficulty = 84,
            bossXpReward = 500L,
            bossLootId = "loot_dragon_heart",
            exploreBonusMoney = 220_000L,
            exploreBonusItemId = "pot_greater_healing"
        )
    )

    val regions = createScaledRegions(baseRegions + ExpansionCatalog.newRegions)
    val regionsById = regions.associateBy { it.id }

    val bestiaryMilestones = listOf(
        BestiaryMilestone("best_goblin_5", EnemyType.GOBLIN, "Pemburu Goblin", 5, "+2 Serangan permanen", attackBonus = 2),
        BestiaryMilestone("best_beast_5", EnemyType.BEAST, "Penjinak Rimba", 5, "+10 Max HP permanen", maxHpBonus = 10),
        BestiaryMilestone("best_undead_5", EnemyType.UNDEAD, "Penjaga Makam Suci", 5, "+2% Peluang Menang permanen", winPctBonus = 2),
        BestiaryMilestone("best_golem_5", EnemyType.GOLEM, "Penghancur Batu", 5, "+3 Pertahanan permanen", defenseBonus = 3),
        BestiaryMilestone("best_dragon_5", EnemyType.DRAGON, "Pembasmi Naga", 5, "+4 Serangan & +3% Menang permanen", attackBonus = 4, winPctBonus = 3)
    )

    val enemyLabels: Map<EnemyType, String> = mapOf(
        EnemyType.GOBLIN to "Goblin",
        EnemyType.BEAST to "Binatang Buas",
        EnemyType.UNDEAD to "Mayat Hidup",
        EnemyType.GOLEM to "Golem",
        EnemyType.DRAGON to "Naga"
    )

    val enemyFlavorText: Map<EnemyType, EnemyFlavor> = mapOf(
        EnemyType.GOBLIN to EnemyFlavor(
            win = "Gerombolan goblin kocar-kacir meninggalkan belati karatan mereka di balik semak!",
            lose = "Goblin licik menyergap dari dua arah dengan teriakan riuh hingga kamu terpaksa mundur."
        ),
        EnemyType.BEAST to EnemyFlavor(
            win = "Auman buas mereda setelah serangan pamungkasmu membuat kawanan pemburu itu kabur ke hutan.",
            lose = "Cakaran cepat dan taring tajam binatang buas menguras tenagamu sebelum sempat membalas."
        ),
        EnemyType.UNDEAD to EnemyFlavor(
            win = "Kabut biru dingin memudar saat tulang-belulang ksatria terkutuk runtuh menjadi debu.",
            lose = "Aura dingin makam kuno memperlambat gerakmu di hadapan pasukan mayat hidup."
        ),
        EnemyType.GOLEM to EnemyFlavor(
            win = "Rune penyangga tubuh batu raksasa retak dan berhenti berdenyut dengan dentuman keras!",
            lose = "Hantaman lengan batu sekeras baja membuat perisaimu bergetar hebat."
        ),
        EnemyType.DRAGON to EnemyFlavor(
            win = "Sayap raksasa mengempas udara terakhir kali sebelum sang penguasa langit tumbang!",
            lose = "Semburan api bayangan menyapu medan laga dan memaksamu menyelamatkan diri."
        )
    )

    val quests = listOf(
        // Tier 1: EASY (3 quests)
        QuestDefinition(
            id = "quest_easy",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Patroli Hutan Kabut",
            subtitle = "Mudah • Hadapi gerombolan goblin pengintai di batas desa",
            enemies = "Gerombolan Goblin",
            energyCost = 15,
            baseDifficulty = 20,
            recommendedLevel = 1,
            xpReward = 25L,
            unlockLevel = 1,
            minWinDamage = 5,
            maxWinDamage = 12,
            minLossDamage = 25,
            maxLossDamage = 35,
            lootPool = listOf("loot_goblin_fang", "loot_glowing_shroom"),
            rareDropId = "loot_rare_goblin_charm",
            rareDropChance = 0.07
        ),
        QuestDefinition(
            id = "quest_beast_meadow",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.BEAST,
            name = "Perburuan Serigala Lembah",
            subtitle = "Mudah • Kawanan serigala perak meresahkan jalur dagang",
            enemies = "Serigala Lembah",
            energyCost = 18,
            baseDifficulty = 23,
            recommendedLevel = 2,
            xpReward = 35L,
            unlockLevel = 1,
            minWinDamage = 6,
            maxWinDamage = 14,
            minLossDamage = 26,
            maxLossDamage = 38,
            lootPool = listOf("loot_wolf_pelt", "loot_glowing_shroom"),
            rareDropId = "loot_rare_goblin_charm",
            rareDropChance = 0.07
        ),
        QuestDefinition(
            id = "quest_goblin_camp",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Perkemahan Perampok Goblin",
            subtitle = "Mudah • Serbu tenda komandan goblin penjarah karavan",
            enemies = "Komandan Goblin & Pengawal",
            energyCost = 20,
            baseDifficulty = 26,
            recommendedLevel = 2,
            xpReward = 42L,
            unlockLevel = 2,
            minWinDamage = 8,
            maxWinDamage = 16,
            minLossDamage = 28,
            maxLossDamage = 40,
            lootPool = listOf("loot_goblin_fang", "loot_goblin_horn"),
            rareDropId = "loot_rare_goblin_charm",
            rareDropChance = 0.08
        ),

        // Tier 2: NORMAL (3 quests)
        QuestDefinition(
            id = "quest_normal",
            regionId = "reg_old_ruins",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.GOLEM,
            name = "Reruntuhan Menara Tua",
            subtitle = "Normal • Penjaga golem batu & roh penunggu menara",
            enemies = "Golem Penjaga & Roh Penunggu",
            energyCost = 25,
            baseDifficulty = 32,
            recommendedLevel = 3,
            xpReward = 55L,
            unlockLevel = 1,
            minWinDamage = 10,
            maxWinDamage = 20,
            minLossDamage = 35,
            maxLossDamage = 50,
            lootPool = listOf("loot_mana_shard", "loot_bronze_relic"),
            rareDropId = "loot_rare_golem_core",
            rareDropChance = 0.07
        ),
        QuestDefinition(
            id = "quest_crypt",
            regionId = "reg_old_ruins",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.UNDEAD,
            name = "Katakomba Abadi",
            subtitle = "Normal • Ksatria kerangka penjaga ruang bawah tanah",
            enemies = "Ksatria Kerangka & Liche",
            energyCost = 30,
            baseDifficulty = 36,
            recommendedLevel = 3,
            xpReward = 85L,
            unlockLevel = 3,
            minWinDamage = 12,
            maxWinDamage = 24,
            minLossDamage = 40,
            maxLossDamage = 55,
            lootPool = listOf("loot_mana_shard", "loot_ancient_tome"),
            rareDropId = "loot_rare_undead_ring",
            rareDropChance = 0.08
        ),
        QuestDefinition(
            id = "quest_swamp_beasts",
            regionId = "reg_misty_swamp",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.BEAST,
            name = "Rawa Miasma & Ular Raksasa",
            subtitle = "Normal • Telusuri kabut beracun sarang ular purba",
            enemies = "Basilisk Rawa",
            energyCost = 30,
            baseDifficulty = 38,
            recommendedLevel = 4,
            xpReward = 95L,
            unlockLevel = 4,
            minWinDamage = 14,
            maxWinDamage = 25,
            minLossDamage = 42,
            maxLossDamage = 58,
            lootPool = listOf("loot_wolf_pelt", "loot_venom_gland"),
            rareDropId = "loot_rare_undead_ring",
            rareDropChance = 0.08
        ),

        // Tier 3: HARD (3 quests)
        QuestDefinition(
            id = "quest_hard",
            regionId = "reg_misty_swamp",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.DRAGON,
            name = "Ngarai Naga Bayangan",
            subtitle = "Sulit • Wyvern buas penjaga jurang berangin",
            enemies = "Wyvern Bayangan",
            energyCost = 35,
            baseDifficulty = 40,
            recommendedLevel = 5,
            xpReward = 110L,
            unlockLevel = 1,
            minWinDamage = 16,
            maxWinDamage = 28,
            minLossDamage = 45,
            maxLossDamage = 65,
            lootPool = listOf("loot_wyvern_scale", "loot_soul_stone"),
            rareDropId = "loot_rare_dragon_fang_blade",
            rareDropChance = 0.06
        ),
        QuestDefinition(
            id = "quest_undead_fort",
            regionId = "reg_misty_swamp",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.UNDEAD,
            name = "Benteng Ksatria Mati",
            subtitle = "Sulit • Rebut kembali gerbang utara dari panglima arwah",
            enemies = "Panglima Arwah & Pengawal",
            energyCost = 38,
            baseDifficulty = 48,
            recommendedLevel = 6,
            xpReward = 145L,
            unlockLevel = 5,
            minWinDamage = 17,
            maxWinDamage = 30,
            minLossDamage = 48,
            maxLossDamage = 68,
            lootPool = listOf("loot_ancient_tome", "loot_soul_stone"),
            rareDropId = "loot_rare_undead_ring",
            rareDropChance = 0.09
        ),
        QuestDefinition(
            id = "quest_citadel",
            regionId = "reg_frost_mountain",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.DRAGON,
            name = "Benteng Naga Kuno",
            subtitle = "Sulit • Naga kuno & penjaga astral di puncak kabut",
            enemies = "Naga Kuno & Penjaga Astral",
            energyCost = 45,
            baseDifficulty = 54,
            recommendedLevel = 7,
            xpReward = 170L,
            unlockLevel = 7,
            minWinDamage = 18,
            maxWinDamage = 32,
            minLossDamage = 50,
            maxLossDamage = 72,
            lootPool = listOf("loot_soul_stone", "loot_dragon_heart"),
            rareDropId = "loot_rare_dragon_fang_blade",
            rareDropChance = 0.08
        ),

        // Tier 4: ELITE (2 quests)
        QuestDefinition(
            id = "quest_obsidian_golems",
            regionId = "reg_frost_mountain",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.GOLEM,
            name = "Kawah Golem Obsidian",
            subtitle = "Elit • Penjaga kawah magma dengan perisai kristal purba",
            enemies = "Golem Obsidian Agung",
            energyCost = 48,
            baseDifficulty = 64,
            recommendedLevel = 8,
            xpReward = 230L,
            unlockLevel = 8,
            minWinDamage = 20,
            maxWinDamage = 34,
            minLossDamage = 54,
            maxLossDamage = 76,
            lootPool = listOf("loot_obsidian_plate", "loot_mana_shard"),
            rareDropId = "loot_rare_golem_core",
            rareDropChance = 0.10
        ),
        QuestDefinition(
            id = "quest_abyssal_wyrm",
            regionId = "reg_shadow_castle",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Sarang Wyrm Purba",
            subtitle = "Elit • Tantang naga purba penimbun harta karun kuno",
            enemies = "Wyrm Purba Jurang",
            energyCost = 52,
            baseDifficulty = 78,
            recommendedLevel = 11,
            xpReward = 310L,
            unlockLevel = 11,
            minWinDamage = 22,
            maxWinDamage = 38,
            minLossDamage = 58,
            maxLossDamage = 84,
            lootPool = listOf("loot_dragon_heart", "loot_wyvern_scale"),
            rareDropId = "loot_rare_dragon_fang_blade",
            rareDropChance = 0.10
        ),

        // Tier 5: BOSS (3 different bosses, unlocking every 5 hero levels: 5, 10, 15)
        QuestDefinition(
            id = "quest_boss",
            regionId = "reg_misty_swamp",
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.UNDEAD,
            name = "Takhta Raja Bayangan",
            subtitle = "Bos Lv 5 • Penguasa pertama alam bayangan",
            enemies = "Raja Bayangan",
            energyCost = 40,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 5,
            xpReward = 200L,
            unlockLevel = 5,
            bossTier = 1,
            minWinDamage = 22,
            maxWinDamage = 36,
            minLossDamage = 55,
            maxLossDamage = 80,
            lootPool = listOf("loot_shadow_crown", "loot_soul_stone"),
            rareDropId = "loot_rare_undead_ring",
            rareDropChance = 0.10
        ),
        QuestDefinition(
            id = "quest_boss_colossus",
            regionId = "reg_frost_mountain",
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.GOLEM,
            name = "Kubah Titan Golem",
            subtitle = "Bos Lv 10 • Raksasa penjaga gerbang inti bumi",
            enemies = "Titan Golem Purba",
            energyCost = 50,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 10,
            xpReward = 380L,
            unlockLevel = 10,
            bossTier = 2,
            minWinDamage = 26,
            maxWinDamage = 42,
            minLossDamage = 62,
            maxLossDamage = 90,
            lootPool = listOf("loot_titan_core", "loot_obsidian_plate"),
            rareDropId = "loot_rare_golem_core",
            rareDropChance = 0.10
        ),
        QuestDefinition(
            id = "quest_boss_emperor",
            regionId = "reg_shadow_castle",
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.DRAGON,
            name = "Puncak Kaisar Naga",
            subtitle = "Bos Lv 15 • Ujian tertinggi di puncak dunia sihir",
            enemies = "Kaisar Naga Astral",
            energyCost = 60,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 15,
            xpReward = 550L,
            unlockLevel = 15,
            bossTier = 3,
            minWinDamage = 30,
            maxWinDamage = 48,
            minLossDamage = 70,
            maxLossDamage = 100,
            lootPool = listOf("loot_emperor_scale", "loot_dragon_heart"),
            rareDropId = "loot_rare_dragon_fang_blade",
            rareDropChance = 0.10
        )
    ) + ExpansionCatalog.newQuests

    val questsById = quests.associateBy { it.id }

    val randomEvents = listOf(
        // 8 Real World Events
        RandomEventDefinition(
            id = "rw_motorbike",
            world = "REAL",
            title = "Motor Mogok di Persimpangan",
            text = "Sepeda motormu tiba-tiba batuk dan mati di tengah jalan berangkat kerja.",
            choices = listOf(
                RandomEventChoice(
                    id = "pay_mechanic",
                    label = "Masuk Bengkel Kilat",
                    tradeoffHint = "Bayar Rp 25.000 • Hemat tenaga",
                    minMoneyCost = 25_000L,
                    successText = "Montir sigap memperbaiki busi motormu. Perjalanan lancar (-Rp 25.000).",
                    successEffect = RandomEventEffect(money = -25_000L)
                ),
                RandomEventChoice(
                    id = "push_self",
                    label = "Dorong & Perbaiki Sendiri",
                    tradeoffHint = "Gratis • -20 Energi",
                    successText = "Motormu kembali menyala setelah didorong jauh, namun badan pegal (-20 Energi).",
                    successEffect = RandomEventEffect(energy = -20)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_neighbor",
            world = "REAL",
            title = "Tetangga Minta Tolong",
            text = "Pak Budi sebelah rumah kewalahan mengangkat lemari kayu ke lantai atas.",
            choices = listOf(
                RandomEventChoice(
                    id = "help_neighbor",
                    label = "Bantu Angkat Barang",
                    tradeoffHint = "-15 Energi • Dapat +Rp 30.000",
                    successText = "Pak Budi berterima kasih dan memberimu uang lelah (+Rp 30.000, -15 Energi).",
                    successEffect = RandomEventEffect(energy = -15, money = 30_000L)
                ),
                RandomEventChoice(
                    id = "decline_politely",
                    label = "Maafkan, Lagi Sibuk",
                    tradeoffHint = "Aman • +5 Energi istirahat",
                    successText = "Kamu beristirahat di rumah agar siap bekerja penuh hari ini (+5 Energi).",
                    successEffect = RandomEventEffect(energy = 5)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_flash_sale",
            world = "REAL",
            title = "Flash Sale Toko Sebelah",
            text = "Toko perlengkapan mengadakan obral kilat persediaan kesehatan pagi ini!",
            choices = listOf(
                RandomEventChoice(
                    id = "buy_bundle",
                    label = "Borong Paket Promo",
                    tradeoffHint = "Bayar Rp 22.000 • +1 Ramuan & +5 Energi",
                    minMoneyCost = 22_000L,
                    successText = "Berhasil membeli 1 Ramuan Penyembuh diskon plus kopi hangat (+1 Ramuan, +5 Energi, -Rp 22.000).",
                    successEffect = RandomEventEffect(money = -22_000L, energy = 5, itemId = "pot_healing", itemQty = 1)
                ),
                RandomEventChoice(
                    id = "skip_sale",
                    label = "Tahan Diri & Hemat",
                    tradeoffHint = "Dompet aman • +Rp 5.000",
                    successText = "Kamu memilih berhemat dan menemukan uang receh di laci (+Rp 5.000).",
                    successEffect = RandomEventEffect(money = 5_000L)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_surprise_bonus",
            world = "REAL",
            title = "Peluang Bonus Kejutan",
            text = "Atasan menawarkan tugas kilat berhadiah bonus besar, tapi butuh fokus ekstra.",
            choices = listOf(
                RandomEventChoice(
                    id = "risk_bonus",
                    label = "Ambil Target Berisiko",
                    tradeoffHint = "-15 Energi • Peluang 70% dapat +Rp 60.000",
                    chance = 0.70,
                    successText = "Target tercapai sempurna! Bonus besar langsung cair (+Rp 60.000, -15 Energi).",
                    successEffect = RandomEventEffect(energy = -15, money = 60_000L),
                    failureText = "Deadline meleset tipis, hanya dapat uang transport kecil (+Rp 10.000, -15 Energi).",
                    failureEffect = RandomEventEffect(energy = -15, money = 10_000L)
                ),
                RandomEventChoice(
                    id = "safe_bonus",
                    label = "Pilih Apresiasi Standar",
                    tradeoffHint = "Pasti aman • +Rp 20.000",
                    successText = "Kamu menerima bonus standar tanpa kelelahan (+Rp 20.000).",
                    successEffect = RandomEventEffect(money = 20_000L)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_bad_weather",
            world = "REAL",
            title = "Hujan Badai Pagi Hari",
            text = "Awan gelap menumpahkan hujan deras tepat saat kamu hendak beraktivitas.",
            choices = listOf(
                RandomEventChoice(
                    id = "order_ride",
                    label = "Pesan Transportasi Online",
                    tradeoffHint = "Bayar Rp 18.000 • Tetap bugar (+5 Energi)",
                    minMoneyCost = 18_000L,
                    successText = "Tiba dengan kering dan nyaman berkat mobil hangat (-Rp 18.000, +5 Energi).",
                    successEffect = RandomEventEffect(money = -18_000L, energy = 5)
                ),
                RandomEventChoice(
                    id = "brave_rain",
                    label = "Terobos Hujan Sendiri",
                    tradeoffHint = "Gratis • -15 Energi & -8 HP",
                    successText = "Basah kuyup diterjang angin dingin (-15 Energi, -8 HP).",
                    successEffect = RandomEventEffect(energy = -15, hp = -8)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_old_friend",
            world = "REAL",
            title = "Teman Lama Mengajak Proyek",
            text = "Rekan kuliah lamamu menghubungi dan mengajak bertemu membahas peluang usaha.",
            choices = listOf(
                RandomEventChoice(
                    id = "treat_friend",
                    label = "Traktir Kopi & Pitching",
                    tradeoffHint = "Bayar Rp 20.000 • Peluang 65% +Rp 65.000",
                    chance = 0.65,
                    minMoneyCost = 20_000L,
                    successText = "Diskusi membuahkan kontrak kilat! Dapat uang muka (+Rp 45.000 bersih).",
                    successEffect = RandomEventEffect(money = 45_000L),
                    failureText = "Obrolan seru tapi proyeknya batal (-Rp 20.000, +5 Energi).",
                    failureEffect = RandomEventEffect(money = -20_000L, energy = 5)
                ),
                RandomEventChoice(
                    id = "chat_briefly",
                    label = "Sapa Singkat Lewat Pesan",
                    tradeoffHint = "Hemat biaya • +10 Energi semangat",
                    successText = "Bertukar kabar singkat membuat harimu lebih bersemangat (+10 Energi).",
                    successEffect = RandomEventEffect(energy = 10)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_sudden_tax",
            world = "REAL",
            title = "Tagihan Administrasi Mendadak",
            text = "Surat pemberitahuan iuran lingkungan & pajak kendaraan baru saja tiba.",
            choices = listOf(
                RandomEventChoice(
                    id = "pay_tax_now",
                    label = "Bayar Lunas Hari Ini",
                    tradeoffHint = "Bayar Rp 25.000 • Bebas repot",
                    minMoneyCost = 25_000L,
                    successText = "Semua urusan administrasi beres tanpa antre (-Rp 25.000).",
                    successEffect = RandomEventEffect(money = -25_000L)
                ),
                RandomEventChoice(
                    id = "queue_waiver",
                    label = "Urus Keringanan di Loket",
                    tradeoffHint = "Tanpa biaya • -22 Energi antre",
                    successText = "Setelah mengantre berjam-jam, kamu mendapat pembebasan biaya (-22 Energi).",
                    successEffect = RandomEventEffect(energy = -22)
                )
            )
        ),
        RandomEventDefinition(
            id = "rw_attic_find",
            world = "REAL",
            title = "Peti Tua di Gudang",
            text = "Saat merapikan kamar, kamu menemukan jam saku tua berdebu peninggalan keluarga.",
            choices = listOf(
                RandomEventChoice(
                    id = "polish_appraise",
                    label = "Bersihkan & Taksir Kolektor",
                    tradeoffHint = "-12 Energi • Peluang 70% laku +Rp 55.000",
                    chance = 0.70,
                    successText = "Kolektor terpikat kemilaunya dan membayar mahal! (+Rp 55.000, -12 Energi).",
                    successEffect = RandomEventEffect(energy = -12, money = 55_000L),
                    failureText = "Ternyata barang tiruan, laku murah di pasar loak (+Rp 10.000, -12 Energi).",
                    failureEffect = RandomEventEffect(energy = -12, money = 10_000L)
                ),
                RandomEventChoice(
                    id = "sell_as_is",
                    label = "Jual Cepat Apa Adanya",
                    tradeoffHint = "Tanpa repot • Pasti +Rp 18.000",
                    successText = "Laku cepat di lapak barang bekas terdekat (+Rp 18.000).",
                    successEffect = RandomEventEffect(money = 18_000L)
                )
            )
        ),

        // 6 Fantasy World Events
        RandomEventDefinition(
            id = "fw_wandering_merchant",
            world = "FANTASY",
            title = "Pedagang Keliling Misterius",
            text = "Kereta kayu bercahaya ungu melintas di jalur hutan sambil menawarkan ramuan langka.",
            choices = listOf(
                RandomEventChoice(
                    id = "buy_elixir",
                    label = "Beli Eliksir Rahasia",
                    tradeoffHint = "Bayar Rp 25.000 • Eliksir Fokus + 15 XP",
                    minMoneyCost = 25_000L,
                    successText = "Pedagang menyerahkan 1 Eliksir Fokus serta peta kuno (-Rp 25.000, +15 XP).",
                    successEffect = RandomEventEffect(money = -25_000L, xp = 15L, itemId = "pot_fury", itemQty = 1)
                ),
                RandomEventChoice(
                    id = "share_campfire",
                    label = "Berbagi Cerita di Api Unggun",
                    tradeoffHint = "Gratis • +15 HP & +10 Energi",
                    successText = "Sup hangat memulihkan staminamu sebelum perjalanan (+15 HP, +10 Energi).",
                    successEffect = RandomEventEffect(hp = 15, energy = 10)
                )
            )
        ),
        RandomEventDefinition(
            id = "fw_ambush",
            world = "FANTASY",
            title = "Penyergapan di Balik Kabut",
            text = "Sekelompok perampok bayangan mengepungmu saat kamu keluar dari area misi!",
            choices = listOf(
                RandomEventChoice(
                    id = "counter_attack",
                    label = "Balas Serang Mereka",
                    tradeoffHint = "-12 HP • Peluang 65% +30 XP & Taring Goblin",
                    chance = 0.65,
                    successText = "Serangan balikmu berhasil memukul mundur penyergap! (+30 XP, 1x Taring Goblin, -12 HP).",
                    successEffect = RandomEventEffect(hp = -12, xp = 30L, itemId = "loot_goblin_fang", itemQty = 1),
                    failureText = "Pertarungan sengit membuatmu terluka sebelum mereka kabur (-22 HP, +10 XP).",
                    failureEffect = RandomEventEffect(hp = -22, xp = 10L)
                ),
                RandomEventChoice(
                    id = "smoke_escape",
                    label = "Lari Menuju Terang",
                    tradeoffHint = "Hindari luka • -15 Energi",
                    successText = "Kamu berhasil lolos dari sergapan tanpa luka berarti (-15 Energi).",
                    successEffect = RandomEventEffect(energy = -15)
                )
            )
        ),
        RandomEventDefinition(
            id = "fw_treasure_chest",
            world = "FANTASY",
            title = "Peti Harta Terkunci Sihir",
            text = "Sebuah peti berukir rune berkilau di antara puing batu, disegel perangkap kuno.",
            choices = listOf(
                RandomEventChoice(
                    id = "force_lock",
                    label = "Bongkar Segel Paksa",
                    tradeoffHint = "-10 Energi • Peluang 65% Relik Perunggu & +25 XP",
                    chance = 0.65,
                    successText = "Segel terbuka! Dapat Relik Perunggu dan catatan petualang (+25 XP, 1x Relik Perunggu, -10 Energi).",
                    successEffect = RandomEventEffect(energy = -10, xp = 25L, itemId = "loot_bronze_relic", itemQty = 1),
                    failureText = "Jarum perangkap meletus dari lubang kunci (-15 HP, -10 Energi).",
                    failureEffect = RandomEventEffect(energy = -10, hp = -15)
                ),
                RandomEventChoice(
                    id = "take_outer_coins",
                    label = "Ambil Koin di Sekitar Peti",
                    tradeoffHint = "Aman tanpa risiko • +Rp 18.000",
                    successText = "Kamu mengumpulkan kepingan perak di luar peti (+Rp 18.000).",
                    successEffect = RandomEventEffect(money = 18_000L)
                )
            )
        ),
        RandomEventDefinition(
            id = "fw_wounded_traveler",
            world = "FANTASY",
            title = "Pengelana yang Terluka",
            text = "Seorang ksatria pengembara terduduk lemah bersandar di akar pohon tua.",
            choices = listOf(
                RandomEventChoice(
                    id = "tend_wounds",
                    label = "Rawat Lukanya dengan Telaten",
                    tradeoffHint = "-12 Energi • +25 XP & 1 Ramuan Penyembuh",
                    successText = "Ia berterima kasih dan memberimu ramuan cadangan (+25 XP, 1x Ramuan Penyembuh, -12 Energi).",
                    successEffect = RandomEventEffect(energy = -12, xp = 25L, itemId = "pot_healing", itemQty = 1)
                ),
                RandomEventChoice(
                    id = "share_supplies",
                    label = "Berikan Sedikit Bekal Uang",
                    tradeoffHint = "Bayar Rp 15.000 • +30 XP kehormatan",
                    minMoneyCost = 15_000L,
                    successText = "Ksatria itu memberkati perjalananmu dengan wawasan bertarung (+30 XP, -Rp 15.000).",
                    successEffect = RandomEventEffect(money = -15_000L, xp = 30L)
                )
            )
        ),
        RandomEventDefinition(
            id = "fw_cursed_shrine",
            world = "FANTASY",
            title = "Kuil Terkutuk di Persimpangan",
            text = "Altar batu memancarkan energi gelap yang menggoda, menjanjikan kekuatan instan.",
            choices = listOf(
                RandomEventChoice(
                    id = "offer_blood",
                    label = "Terima Berkah Gelap",
                    tradeoffHint = "-18 HP • Peluang 60% +45 XP & Kristal Mana",
                    chance = 0.60,
                    successText = "Energi kuil mengkristal di tanganmu (+45 XP, 1x Kristal Mana Retak, -18 HP).",
                    successEffect = RandomEventEffect(hp = -18, xp = 45L, itemId = "loot_mana_shard", itemQty = 1),
                    failureText = "Kutukan berbalik menyengat tubuhmu (-22 HP).",
                    failureEffect = RandomEventEffect(hp = -22)
                ),
                RandomEventChoice(
                    id = "purify_altar",
                    label = "Bersihkan Altar dari Jauh",
                    tradeoffHint = "-10 Energi • Pasti +18 XP",
                    successText = "Kabut hitam mereda dengan tenang (+18 XP, -10 Energi).",
                    successEffect = RandomEventEffect(energy = -10, xp = 18L)
                )
            )
        ),
        RandomEventDefinition(
            id = "fw_rival_adventurer",
            world = "FANTASY",
            title = "Tantangan Petualang Saingan",
            text = "Seorang pemburu bayaran menantangmu beradu ketangkasan demi taruhan kehormatan.",
            choices = listOf(
                RandomEventChoice(
                    id = "accept_duel",
                    label = "Terima Duel Latihan",
                    tradeoffHint = "-15 Energi • Peluang 55% +40 XP & +Rp 35.000",
                    chance = 0.55,
                    successText = "Kamu memenangkan duel! Sainganmu membayar taruhan (+40 XP, +Rp 35.000, -15 Energi).",
                    successEffect = RandomEventEffect(energy = -15, xp = 40L, money = 35_000L),
                    failureText = "Serangannya cepat, kamu tergores namun dapat pengalaman (-15 Energi, -10 HP, +15 XP).",
                    failureEffect = RandomEventEffect(energy = -15, hp = -10, xp = 15L)
                ),
                RandomEventChoice(
                    id = "trade_intel",
                    label = "Tukar Informasi Jalur Monster",
                    tradeoffHint = "Tanpa risiko • +15 XP & +10 HP pulih",
                    successText = "Kalian bertukar peta persembunyian dan beristirahat sejenak (+15 XP, +10 HP).",
                    successEffect = RandomEventEffect(xp = 15L, hp = 10)
                )
            )
        )
    )

    val randomEventsById = (randomEvents + ExpansionCatalog.businessEvents).associateBy { it.id }

    val goals = listOf(
        GoalDefinition(
            id = "goal_first_weapon",
            title = "Bekal Senjata Pertama",
            description = "Beli dan miliki senjata pertamamu di toko Dunia Nyata.",
            type = GoalType.FIRST_WEAPON,
            target = 1L,
            reward = GoalReward(label = "+Rp 20.000", money = 20_000L)
        ),
        GoalDefinition(
            id = "goal_win_5_quests",
            title = "Penjelajah Pemula",
            description = "Menangkan total 5 misi di Dunia Pedang & Sihir.",
            type = GoalType.WIN_QUESTS,
            target = 5L,
            reward = GoalReward(label = "1x Ramuan Penyembuh", itemId = "pot_healing", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_save_300k",
            title = "Tabungan Mantap",
            description = "Kumpulkan saldo tabungan hingga Rp 300.000.",
            type = GoalType.SAVE_MONEY,
            target = 300_000L,
            reward = GoalReward(label = "1x Eliksir Fokus", itemId = "pot_fury", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_hero_level_5",
            title = "Pahlawan Level 5",
            description = "Latih pahlawan hingga mencapai Level 5 untuk membuka misi Bos.",
            type = GoalType.HERO_LEVEL,
            target = 5L,
            reward = GoalReward(label = "Pedang Gerhana Langka (+22 ATK)", itemId = "wpn_eclipse_blade", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_survive_14_days",
            title = "Bertahan 14 Hari",
            description = "Jalani kehidupan Dua Dunia hingga mencapai Hari ke-14.",
            type = GoalType.SURVIVE_DAYS,
            target = 14L,
            reward = GoalReward(label = "+Rp 75.000", money = 75_000L)
        ),
        GoalDefinition(
            id = "goal_defeat_boss",
            title = "Taklukkan Takhta Raja Bayangan",
            description = "Kalahkan Bos Tier 1 \"Takhta Raja Bayangan\" di tab Fantasi.",
            type = GoalType.DEFEAT_BOSS,
            target = 1L,
            reward = GoalReward(label = "+Rp 250.000 & Kristal Energi I", money = 250_000L, itemId = "crys_energy_1", itemQty = 1),
            isFinal = false
        ),
        GoalDefinition(
            id = "goal_tier5_hero",
            title = "Penempa Mithril (Lv 201)",
            description = "Capai Level 201 untuk membuka Tier 5 Tempaan Mithril.",
            type = GoalType.HERO_LEVEL,
            target = 201L,
            reward = GoalReward(label = "+Rp 1.500.000", money = 1_500_000L),
            isFinal = false
        ),
        GoalDefinition(
            id = "goal_tier10_hero",
            title = "Penakluk Tulang Naga (Lv 451)",
            description = "Capai Level 451 untuk menapaki Tier 10 Sarang Tulang Naga.",
            type = GoalType.HERO_LEVEL,
            target = 451L,
            reward = GoalReward(label = "+Rp 15.000.000", money = 15_000_000L),
            isFinal = false
        ),
        GoalDefinition(
            id = "goal_defeat_final_boss",
            title = "Taklukkan Kaisar Kosmos (Lv 1000)",
            description = "Tantang dan kalahkan Bos Akhir \"Takhta Keabadian: Kaisar Kosmos\" di Tier 20.",
            type = GoalType.DEFEAT_FINAL_BOSS,
            target = 1L,
            reward = GoalReward(label = "+Rp 500jt & Tamat", money = 500_000_000L),
            isFinal = true
        )
    )
}

data class ProgressionValidationReport(
    val valid: Boolean,
    val warnings: List<String>
)

fun getMaxTotalSkillLevel(): Int = GameCatalog.skills.sumOf { it.maxLevel }

fun validateProgressionRequirements(
    maxTotalSkillLevel: Int = getMaxTotalSkillLevel()
): ProgressionValidationReport {
    val warnings = mutableListOf<String>()

    // 1. Career rank requirements (1..50)
    var prevSkillNeeded = 0
    for (rank in 1..ScaleConfig.MAX_CAREER_RANK) {
        val meta = getCareerRankMeta(rank, maxTotalSkillLevel)
        if (meta.skillSumNeededForNext > maxTotalSkillLevel || meta.skillSumNeededForNext < 0) {
            warnings += "Career Rank ${meta.rank}: skillSumNeededForNext (${meta.skillSumNeededForNext}) exceeds max reachable total skill level ($maxTotalSkillLevel)."
        }
        if (meta.rank < ScaleConfig.MAX_CAREER_RANK - 1 && meta.skillSumNeededForNext >= maxTotalSkillLevel) {
            warnings += "Career Rank ${meta.rank}: reaches max skill cap (${meta.skillSumNeededForNext}/$maxTotalSkillLevel) before final Rank ${ScaleConfig.MAX_CAREER_RANK} promotion."
        }
        if (meta.skillSumNeededForNext < prevSkillNeeded) {
            warnings += "Career Rank ${meta.rank}: skill requirement decreased (${meta.skillSumNeededForNext} < $prevSkillNeeded)."
        }
        prevSkillNeeded = meta.skillSumNeededForNext

        if (meta.minHeroTierForNext > ScaleConfig.MAX_TIER || meta.minHeroTierForNext < 1) {
            warnings += "Career Rank ${meta.rank}: minHeroTierForNext (${meta.minHeroTierForNext}) outside 1..${ScaleConfig.MAX_TIER}."
        }
        if (meta.daysNeededForNext < 0 || meta.minDaysPlayedForNext < 0 || meta.minTotalMoneyEarnedForNext < 0L) {
            warnings += "Career Rank ${meta.rank}: negative progression requirement detected."
        }
    }

    for (job in GameCatalog.jobs) {
        if ((job.requiredSkillLevel ?: 0) > GameConfig.MAX_SKILL_LEVEL) {
            warnings += "Job ${job.id}: requiredSkillLevel (${job.requiredSkillLevel}) exceeds MAX_SKILL_LEVEL (${GameConfig.MAX_SKILL_LEVEL})."
        }
        if (job.minCareerRank > ScaleConfig.MAX_CAREER_RANK) {
            warnings += "Job ${job.id}: minCareerRank (${job.minCareerRank}) exceeds MAX_CAREER_RANK (${ScaleConfig.MAX_CAREER_RANK})."
        }
    }

    // 2. Goals against reachable targets
    for (goal in GameCatalog.goals) {
        if (goal.target <= 0L) {
            warnings += "Goal ${goal.id}: invalid non-positive target (${goal.target})."
        }
        if (goal.type == GoalType.HERO_LEVEL && goal.target > ScaleConfig.MAX_HERO_LEVEL.toLong()) {
            warnings += "Goal ${goal.id}: HERO_LEVEL target (${goal.target}) exceeds MAX_HERO_LEVEL (${ScaleConfig.MAX_HERO_LEVEL})."
        }
        if ((goal.type == GoalType.FIRST_WEAPON || goal.type == GoalType.DEFEAT_BOSS || goal.type == GoalType.DEFEAT_FINAL_BOSS) && goal.target > 1L) {
            warnings += "Goal ${goal.id}: boolean milestone target (${goal.target}) exceeds 1."
        }
    }

    // 3. Upgrade limits
    for (skill in GameCatalog.skills) {
        if (skill.maxLevel < 1 || skill.maxLevel > GameConfig.MAX_SKILL_LEVEL) {
            warnings += "Skill ${skill.id}: maxLevel (${skill.maxLevel}) outside 1..${GameConfig.MAX_SKILL_LEVEL}."
        }
    }
    if (GameConfig.MAX_GEAR_UPGRADE > ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED || ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED < 1) {
        warnings += "Gear upgrade cap mismatch: MAX_GEAR_UPGRADE=${GameConfig.MAX_GEAR_UPGRADE}, EXPANDED=${ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED}."
    }
    val maxRoomDefLevel = ExpansionCatalog.homeRooms.maxOfOrNull { it.maxLevel } ?: 0
    for (room in ExpansionCatalog.homeRooms) {
        if (room.maxLevel < 1) {
            warnings += "Home room ${room.id}: maxLevel (${room.maxLevel}) < 1."
        }
    }
    for (tier in ExpansionCatalog.homeTiers) {
        if (tier.unlockLevel > ScaleConfig.MAX_HERO_LEVEL) {
            warnings += "Home tier ${tier.id}: unlockLevel (${tier.unlockLevel}) exceeds MAX_HERO_LEVEL."
        }
        if (tier.maxRoomLevel > maxRoomDefLevel) {
            warnings += "Home tier ${tier.id}: maxRoomLevel (${tier.maxRoomLevel}) exceeds homeRooms max ($maxRoomDefLevel)."
        }
    }
    if (GameConfig.MAX_BUSINESS_LEVEL < 1 || ExpansionCatalog.businesses.isEmpty()) {
        warnings += "Business upgrade limits invalid."
    }
    if (ScaleConfig.MAX_CRYSTALS_PER_TIER * ScaleConfig.MAX_TIER * 2 > ScaleConfig.HARD_MAX_ENERGY_CAP) {
        warnings += "Energy crystal total cap exceeds HARD_MAX_ENERGY_CAP."
    }
    if (GameConfig.MAX_FRIENDSHIP_LEVEL < GameConfig.FRIEND_PERK_LEVEL) {
        warnings += "MAX_FRIENDSHIP_LEVEL is lower than FRIEND_PERK_LEVEL."
    }

    if (warnings.isNotEmpty()) {
        for (w in warnings) {
            runCatching { android.util.Log.w("DuaDuniaValidation", w) }
        }
    }

    return ProgressionValidationReport(valid = warnings.isEmpty(), warnings = warnings)
}
