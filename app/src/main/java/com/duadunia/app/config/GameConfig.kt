package com.duadunia.app.config

object GameConfig {
    // Player starting values
    const val INITIAL_DAY = 1
    const val MAX_ENERGY = 100
    const val INITIAL_ENERGY = 100
    const val INITIAL_MONEY = 50_000
    const val INITIAL_HERO_LEVEL = 1
    const val INITIAL_XP = 0
    const val BASE_MAX_HP = 100
    const val HP_PER_LEVEL = 15
    const val INITIAL_ATTACK = 12
    const val INITIAL_DEFENSE = 8
    const val ATTACK_PER_LEVEL = 3
    const val DEFENSE_PER_LEVEL = 2
    const val XP_PER_LEVEL_MULTIPLIER = 60

    // Next day & recovery balance
    const val NEXT_DAY_ENERGY_RESTORE = 45
    const val NEXT_DAY_HP_RESTORE = 25
    const val REAL_EVENT_CHANCE = 0.45
    const val FANTASY_EVENT_CHANCE = 0.35
    const val MIN_HP_TO_QUEST = 15

    // Battle formula bounds
    const val MIN_WIN_CHANCE = 0.05
    const val MAX_WIN_CHANCE = 0.95
    const val BASE_WIN_CHANCE = 0.75
    const val POWER_DIFF_WEIGHT = 0.025
    const val POTION_WIN_CHANCE_BONUS = 0.10
    const val BOSS_BASE_DIFFICULTY = 37
    const val BOSS_DIFFICULTY_PER_TIER = 25

    // History log cap
    const val MAX_LOG_ENTRIES = 120
}

data class JobDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val energyCost: Int,
    val pay: Int
)

data class RecoveryActionDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val moneyCost: Int,
    val energyRestore: Int,
    val hpRestore: Int
)

enum class QuestDifficulty {
    EASY, NORMAL, HARD, BOSS
}

data class QuestDefinition(
    val id: String,
    val difficulty: QuestDifficulty,
    val name: String,
    val subtitle: String,
    val energyCost: Int,
    val baseDifficulty: Int,
    val xpReward: Int,
    val minWinDamage: Int,
    val maxWinDamage: Int,
    val minLossDamage: Int,
    val maxLossDamage: Int,
    val lootPool: List<String>
)

object GameCatalog {
    val jobs = listOf(
        JobDefinition("job_parttime", "Kerja Paruh Waktu", "Jaga kedai kopi sore hari", 20, 35_000),
        JobDefinition("job_freelance", "Proyek Freelance", "Desain & olah data klien", 35, 70_000),
        JobDefinition("job_overtime", "Lembur Kantor", "Selesaikan target proyek malam", 50, 115_000)
    )

    val recoveryActions = listOf(
        RecoveryActionDefinition("EAT", "Makan Hangat", "Nasi goreng & teh hangat", 15_000, 30, 15),
        RecoveryActionDefinition("REST", "Istirahat", "Rebahan pulihkan tenaga & luka", 0, 25, 45)
    )

    val quests = listOf(
        QuestDefinition(
            id = "quest_easy",
            difficulty = QuestDifficulty.EASY,
            name = "Patroli Hutan Kabut",
            subtitle = "Mudah • Hadapi gerombolan goblin kecil",
            energyCost = 15,
            baseDifficulty = 20,
            xpReward = 25,
            minWinDamage = 5,
            maxWinDamage = 12,
            minLossDamage = 25,
            maxLossDamage = 35,
            lootPool = listOf("loot_goblin_fang", "loot_glowing_shroom")
        ),
        QuestDefinition(
            id = "quest_normal",
            difficulty = QuestDifficulty.NORMAL,
            name = "Reruntuhan Menara Tua",
            subtitle = "Normal • Penjaga golem & roh penunggu",
            energyCost = 25,
            baseDifficulty = 32,
            xpReward = 55,
            minWinDamage = 10,
            maxWinDamage = 20,
            minLossDamage = 35,
            maxLossDamage = 50,
            lootPool = listOf("loot_mana_shard", "loot_bronze_relic")
        ),
        QuestDefinition(
            id = "quest_hard",
            difficulty = QuestDifficulty.HARD,
            name = "Ngarai Naga Bayangan",
            subtitle = "Sulit • Wyvern buas penjaga jurang",
            energyCost = 35,
            baseDifficulty = 40,
            xpReward = 110,
            minWinDamage = 16,
            maxWinDamage = 28,
            minLossDamage = 45,
            maxLossDamage = 65,
            lootPool = listOf("loot_wyvern_scale", "loot_soul_stone")
        ),
        QuestDefinition(
            id = "quest_boss",
            difficulty = QuestDifficulty.BOSS,
            name = "Takhta Raja Bayangan",
            subtitle = "Bos • Terbuka tiap 5 level pahlawan",
            energyCost = 40,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            xpReward = 200,
            minWinDamage = 22,
            maxWinDamage = 36,
            minLossDamage = 55,
            maxLossDamage = 80,
            lootPool = listOf("loot_shadow_crown")
        )
    )
}
