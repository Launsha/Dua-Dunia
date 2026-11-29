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
    const val REAL_EVENT_CHANCE = 0.35
    const val FANTASY_EVENT_CHANCE = 0.25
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

    // History caps
    const val MAX_LOG_ENTRIES = 120
    const val MAX_BATTLE_HISTORY = 10
}

data class JobDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val energyCost: Int,
    val pay: Int,
    val unlockDay: Int = 1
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
    val difficulty: QuestDifficulty,
    val enemyType: EnemyType,
    val name: String,
    val subtitle: String,
    val enemies: String,
    val energyCost: Int,
    val baseDifficulty: Int,
    val recommendedLevel: Int,
    val xpReward: Int,
    val unlockLevel: Int = 1,
    val bossTier: Int? = null,
    val minWinDamage: Int,
    val maxWinDamage: Int,
    val minLossDamage: Int,
    val maxLossDamage: Int,
    val lootPool: List<String>,
    val rareDropId: String? = null,
    val rareDropChance: Double = GameConfig.DEFAULT_RARE_DROP_CHANCE
)

data class RandomEventEffect(
    val money: Int = 0,
    val energy: Int = 0,
    val hp: Int = 0,
    val xp: Int = 0,
    val itemId: String? = null,
    val itemQty: Int = 1
)

data class RandomEventChoice(
    val id: String,
    val label: String,
    val tradeoffHint: String,
    val chance: Double? = null,
    val minMoneyCost: Int? = null,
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
    FIRST_WEAPON, WIN_QUESTS, SAVE_MONEY, SURVIVE_DAYS, HERO_LEVEL, DEFEAT_BOSS
}

data class GoalReward(
    val label: String,
    val money: Int = 0,
    val itemId: String? = null,
    val itemQty: Int = 1
)

data class GoalDefinition(
    val id: String,
    val title: String,
    val description: String,
    val type: GoalType,
    val target: Int,
    val reward: GoalReward,
    val isFinal: Boolean = false
)

object GameCatalog {
    val jobs = listOf(
        JobDefinition("job_parttime", "Kerja Paruh Waktu", "Jaga kedai kopi sore hari", 20, 35_000, unlockDay = 1),
        JobDefinition("job_freelance", "Proyek Freelance", "Desain & olah data klien", 35, 70_000, unlockDay = 1),
        JobDefinition("job_overtime", "Lembur Kantor", "Selesaikan target proyek malam", 50, 115_000, unlockDay = 1),
        JobDefinition("job_courier", "Kurir Ekspres", "Antar paket cepat keliling kota", 55, 145_000, unlockDay = 5),
        JobDefinition("job_tutor", "Mentor & Tutor Privat", "Bimbing siswa persiapan ujian", 65, 210_000, unlockDay = 10)
    )

    val recoveryActions = listOf(
        RecoveryActionDefinition("EAT", "Makan Hangat", "Nasi goreng & teh hangat", 15_000, 30, 15),
        RecoveryActionDefinition("REST", "Istirahat", "Rebahan pulihkan tenaga & luka", 0, 25, 45)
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
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Patroli Hutan Kabut",
            subtitle = "Mudah • Hadapi gerombolan goblin pengintai di batas desa",
            enemies = "Gerombolan Goblin",
            energyCost = 15,
            baseDifficulty = 20,
            recommendedLevel = 1,
            xpReward = 25,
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
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.BEAST,
            name = "Perburuan Serigala Lembah",
            subtitle = "Mudah • Kawanan serigala perak meresahkan jalur dagang",
            enemies = "Serigala Lembah",
            energyCost = 18,
            baseDifficulty = 23,
            recommendedLevel = 2,
            xpReward = 35,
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
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Perkemahan Perampok Goblin",
            subtitle = "Mudah • Serbu tenda komandan goblin penjarah karavan",
            enemies = "Komandan Goblin & Pengawal",
            energyCost = 20,
            baseDifficulty = 26,
            recommendedLevel = 2,
            xpReward = 42,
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
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.GOLEM,
            name = "Reruntuhan Menara Tua",
            subtitle = "Normal • Penjaga golem batu & roh penunggu menara",
            enemies = "Golem Penjaga & Roh Penunggu",
            energyCost = 25,
            baseDifficulty = 32,
            recommendedLevel = 3,
            xpReward = 55,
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
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.UNDEAD,
            name = "Katakomba Abadi",
            subtitle = "Normal • Ksatria kerangka penjaga ruang bawah tanah",
            enemies = "Ksatria Kerangka & Liche",
            energyCost = 30,
            baseDifficulty = 36,
            recommendedLevel = 3,
            xpReward = 85,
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
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.BEAST,
            name = "Rawa Miasma & Ular Raksasa",
            subtitle = "Normal • Telusuri kabut beracun sarang ular purba",
            enemies = "Basilisk Rawa",
            energyCost = 30,
            baseDifficulty = 38,
            recommendedLevel = 4,
            xpReward = 95,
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
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.DRAGON,
            name = "Ngarai Naga Bayangan",
            subtitle = "Sulit • Wyvern buas penjaga jurang berangin",
            enemies = "Wyvern Bayangan",
            energyCost = 35,
            baseDifficulty = 40,
            recommendedLevel = 5,
            xpReward = 110,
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
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.UNDEAD,
            name = "Benteng Ksatria Mati",
            subtitle = "Sulit • Rebut kembali gerbang utara dari panglima arwah",
            enemies = "Panglima Arwah & Pengawal",
            energyCost = 38,
            baseDifficulty = 48,
            recommendedLevel = 6,
            xpReward = 145,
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
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.DRAGON,
            name = "Benteng Naga Kuno",
            subtitle = "Sulit • Naga kuno & penjaga astral di puncak kabut",
            enemies = "Naga Kuno & Penjaga Astral",
            energyCost = 45,
            baseDifficulty = 54,
            recommendedLevel = 7,
            xpReward = 170,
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
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.GOLEM,
            name = "Kawah Golem Obsidian",
            subtitle = "Elit • Penjaga kawah magma dengan perisai kristal purba",
            enemies = "Golem Obsidian Agung",
            energyCost = 48,
            baseDifficulty = 64,
            recommendedLevel = 8,
            xpReward = 230,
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
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Sarang Wyrm Purba",
            subtitle = "Elit • Tantang naga purba penimbun harta karun kuno",
            enemies = "Wyrm Purba Jurang",
            energyCost = 52,
            baseDifficulty = 78,
            recommendedLevel = 11,
            xpReward = 310,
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
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.UNDEAD,
            name = "Takhta Raja Bayangan",
            subtitle = "Bos Lv 5 • Penguasa pertama alam bayangan",
            enemies = "Raja Bayangan",
            energyCost = 40,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 5,
            xpReward = 200,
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
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.GOLEM,
            name = "Kubah Titan Golem",
            subtitle = "Bos Lv 10 • Raksasa penjaga gerbang inti bumi",
            enemies = "Titan Golem Purba",
            energyCost = 50,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 10,
            xpReward = 380,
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
            difficulty = QuestDifficulty.BOSS,
            enemyType = EnemyType.DRAGON,
            name = "Puncak Kaisar Naga",
            subtitle = "Bos Lv 15 • Ujian tertinggi di puncak dunia sihir",
            enemies = "Kaisar Naga Astral",
            energyCost = 60,
            baseDifficulty = GameConfig.BOSS_BASE_DIFFICULTY,
            recommendedLevel = 15,
            xpReward = 550,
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
    )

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
                    minMoneyCost = 25_000,
                    successText = "Montir sigap memperbaiki busi motormu. Perjalanan lancar (-Rp 25.000).",
                    successEffect = RandomEventEffect(money = -25_000)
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
                    successEffect = RandomEventEffect(energy = -15, money = 30_000)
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
                    minMoneyCost = 22_000,
                    successText = "Berhasil membeli 1 Ramuan Penyembuh diskon plus kopi hangat (+1 Ramuan, +5 Energi, -Rp 22.000).",
                    successEffect = RandomEventEffect(money = -22_000, energy = 5, itemId = "pot_healing", itemQty = 1)
                ),
                RandomEventChoice(
                    id = "skip_sale",
                    label = "Tahan Diri & Hemat",
                    tradeoffHint = "Dompet aman • +Rp 5.000",
                    successText = "Kamu memilih berhemat dan menemukan uang receh di laci (+Rp 5.000).",
                    successEffect = RandomEventEffect(money = 5_000)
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
                    successEffect = RandomEventEffect(energy = -15, money = 60_000),
                    failureText = "Deadline meleset tipis, hanya dapat uang transport kecil (+Rp 10.000, -15 Energi).",
                    failureEffect = RandomEventEffect(energy = -15, money = 10_000)
                ),
                RandomEventChoice(
                    id = "safe_bonus",
                    label = "Pilih Apresiasi Standar",
                    tradeoffHint = "Pasti aman • +Rp 20.000",
                    successText = "Kamu menerima bonus standar tanpa kelelahan (+Rp 20.000).",
                    successEffect = RandomEventEffect(money = 20_000)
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
                    minMoneyCost = 18_000,
                    successText = "Tiba dengan kering dan nyaman berkat mobil hangat (-Rp 18.000, +5 Energi).",
                    successEffect = RandomEventEffect(money = -18_000, energy = 5)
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
                    minMoneyCost = 20_000,
                    successText = "Diskusi membuahkan kontrak kilat! Dapat uang muka (+Rp 45.000 bersih).",
                    successEffect = RandomEventEffect(money = 45_000),
                    failureText = "Obrolan seru tapi proyeknya batal (-Rp 20.000, +5 Energi).",
                    failureEffect = RandomEventEffect(money = -20_000, energy = 5)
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
                    minMoneyCost = 25_000,
                    successText = "Semua urusan administrasi beres tanpa antre (-Rp 25.000).",
                    successEffect = RandomEventEffect(money = -25_000)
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
                    successEffect = RandomEventEffect(energy = -12, money = 55_000),
                    failureText = "Ternyata barang tiruan, laku murah di pasar loak (+Rp 10.000, -12 Energi).",
                    failureEffect = RandomEventEffect(energy = -12, money = 10_000)
                ),
                RandomEventChoice(
                    id = "sell_as_is",
                    label = "Jual Cepat Apa Adanya",
                    tradeoffHint = "Tanpa repot • Pasti +Rp 18.000",
                    successText = "Laku cepat di lapak barang bekas terdekat (+Rp 18.000).",
                    successEffect = RandomEventEffect(money = 18_000)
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
                    minMoneyCost = 25_000,
                    successText = "Pedagang menyerahkan 1 Eliksir Fokus serta peta kuno (-Rp 25.000, +15 XP).",
                    successEffect = RandomEventEffect(money = -25_000, xp = 15, itemId = "pot_fury", itemQty = 1)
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
                    successEffect = RandomEventEffect(hp = -12, xp = 30, itemId = "loot_goblin_fang", itemQty = 1),
                    failureText = "Pertarungan sengit membuatmu terluka sebelum mereka kabur (-22 HP, +10 XP).",
                    failureEffect = RandomEventEffect(hp = -22, xp = 10)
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
                    successEffect = RandomEventEffect(energy = -10, xp = 25, itemId = "loot_bronze_relic", itemQty = 1),
                    failureText = "Jarum perangkap meletus dari lubang kunci (-15 HP, -10 Energi).",
                    failureEffect = RandomEventEffect(energy = -10, hp = -15)
                ),
                RandomEventChoice(
                    id = "take_outer_coins",
                    label = "Ambil Koin di Sekitar Peti",
                    tradeoffHint = "Aman tanpa risiko • +Rp 18.000",
                    successText = "Kamu mengumpulkan kepingan perak di luar peti (+Rp 18.000).",
                    successEffect = RandomEventEffect(money = 18_000)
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
                    successEffect = RandomEventEffect(energy = -12, xp = 25, itemId = "pot_healing", itemQty = 1)
                ),
                RandomEventChoice(
                    id = "share_supplies",
                    label = "Berikan Sedikit Bekal Uang",
                    tradeoffHint = "Bayar Rp 15.000 • +30 XP kehormatan",
                    minMoneyCost = 15_000,
                    successText = "Ksatria itu memberkati perjalananmu dengan wawasan bertarung (+30 XP, -Rp 15.000).",
                    successEffect = RandomEventEffect(money = -15_000, xp = 30)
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
                    successEffect = RandomEventEffect(hp = -18, xp = 45, itemId = "loot_mana_shard", itemQty = 1),
                    failureText = "Kutukan berbalik menyengat tubuhmu (-22 HP).",
                    failureEffect = RandomEventEffect(hp = -22)
                ),
                RandomEventChoice(
                    id = "purify_altar",
                    label = "Bersihkan Altar dari Jauh",
                    tradeoffHint = "-10 Energi • Pasti +18 XP",
                    successText = "Kabut hitam mereda dengan tenang (+18 XP, -10 Energi).",
                    successEffect = RandomEventEffect(energy = -10, xp = 18)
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
                    successEffect = RandomEventEffect(energy = -15, xp = 40, money = 35_000),
                    failureText = "Serangannya cepat, kamu tergores namun dapat pengalaman (-15 Energi, -10 HP, +15 XP).",
                    failureEffect = RandomEventEffect(energy = -15, hp = -10, xp = 15)
                ),
                RandomEventChoice(
                    id = "trade_intel",
                    label = "Tukar Informasi Jalur Monster",
                    tradeoffHint = "Tanpa risiko • +15 XP & +10 HP pulih",
                    successText = "Kalian bertukar peta persembunyian dan beristirahat sejenak (+15 XP, +10 HP).",
                    successEffect = RandomEventEffect(xp = 15, hp = 10)
                )
            )
        )
    )

    val randomEventsById = randomEvents.associateBy { it.id }

    val goals = listOf(
        GoalDefinition(
            id = "goal_first_weapon",
            title = "Bekal Senjata Pertama",
            description = "Beli dan miliki senjata pertamamu di toko Dunia Nyata.",
            type = GoalType.FIRST_WEAPON,
            target = 1,
            reward = GoalReward(label = "+Rp 20.000", money = 20_000)
        ),
        GoalDefinition(
            id = "goal_win_5_quests",
            title = "Penjelajah Pemula",
            description = "Menangkan total 5 misi di Dunia Pedang & Sihir.",
            type = GoalType.WIN_QUESTS,
            target = 5,
            reward = GoalReward(label = "1x Ramuan Penyembuh", itemId = "pot_healing", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_save_300k",
            title = "Tabungan Mantap",
            description = "Kumpulkan saldo tabungan hingga Rp 300.000.",
            type = GoalType.SAVE_MONEY,
            target = 300_000,
            reward = GoalReward(label = "1x Eliksir Fokus", itemId = "pot_fury", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_hero_level_5",
            title = "Pahlawan Level 5",
            description = "Latih pahlawan hingga mencapai Level 5 untuk membuka misi Bos.",
            type = GoalType.HERO_LEVEL,
            target = 5,
            reward = GoalReward(label = "Pedang Gerhana Langka (+22 ATK)", itemId = "wpn_eclipse_blade", itemQty = 1)
        ),
        GoalDefinition(
            id = "goal_survive_14_days",
            title = "Bertahan 14 Hari",
            description = "Jalani kehidupan Dua Dunia hingga mencapai Hari ke-14.",
            type = GoalType.SURVIVE_DAYS,
            target = 14,
            reward = GoalReward(label = "+Rp 75.000", money = 75_000)
        ),
        GoalDefinition(
            id = "goal_defeat_boss",
            title = "Taklukkan Takhta Raja Bayangan",
            description = "Kalahkan Bos pertama \"Takhta Raja Bayangan\" di tab Fantasi.",
            type = GoalType.DEFEAT_BOSS,
            target = 1,
            reward = GoalReward(label = "+Rp 250.000 & Tamat", money = 250_000),
            isFinal = true
        )
    )
}
