package com.duadunia.app.config

enum class ItemRarity(
    val label: String,
    val colorHex: Long,
    val bgHex: Long,
    val borderHex: Long,
    val mult: Double
) {
    COMMON("Umum", 0xFFCBC6BC, 0xFF252329, 0xFF3E3B45, 1.0),
    UNCOMMON("Tak Umum", 0xFF4ADE80, 0xFF132A1D, 0xFF245C3C, 1.35),
    RARE("Langka", 0xFF38BDF8, 0xFF122738, 0xFF1E5078, 1.85),
    EPIC("Epik", 0xFFC084FC, 0xFF28183B, 0xFF592E88, 2.6),
    LEGENDARY("Legendaris", 0xFFF59E0B, 0xFF2B2010, 0xFF92400E, 3.6),
    MYTHIC("Mitologis", 0xFFF43F5E, 0xFF2D1219, 0xFF9F1239, 5.0);

    companion object {
        fun fromKey(key: String?): ItemRarity = entries.find { it.name == key } ?: COMMON
    }
}

enum class HomeTierId(val key: String) {
    TENT("tent"),
    COTTAGE("cottage"),
    HOUSE("house"),
    MANOR("manor");

    companion object {
        fun fromKey(key: String?): HomeTierId? = entries.find { it.key == key }
    }
}

enum class RoomId(val key: String) {
    BEDROOM("bedroom"),
    KITCHEN("kitchen"),
    STUDY("study"),
    STORAGE("storage"),
    GARDEN("garden");

    companion object {
        fun fromKey(key: String?): RoomId? = entries.find { it.key == key }
    }
}

enum class WallThemeId(
    val key: String,
    val label: String,
    val accentHex: Long,
    val surfaceTintHex: Long
) {
    WARM_WOOD("warm_wood", "Kayu Hangat", 0xFFF59E0B, 0xFF231C15),
    TWILIGHT_STONE("twilight_stone", "Batu Senja", 0xFF94A3B8, 0xFF181A24),
    AETHER_VIOLET("aether_violet", "Ungu Aether", 0xFF8B5CF6, 0xFF1F182D),
    ROYAL_GOLD("royal_gold", "Emas Bangsawan", 0xFFEAB308, 0xFF242014);

    companion object {
        fun fromKey(key: String?): WallThemeId = entries.find { it.key == key } ?: WARM_WOOD
    }
}

enum class BusinessId(val key: String) {
    TAVERN("tavern"),
    BLACKSMITH("blacksmith"),
    HERB_SHOP("herb_shop"),
    CARAVAN("caravan"),
    FARM("farm");

    companion object {
        fun fromKey(key: String?): BusinessId? = entries.find { it.key == key }
    }
}

enum class WeatherType(val key: String) {
    CLEAR("CLEAR"),
    RAIN("RAIN"),
    FOG("FOG");

    companion object {
        fun fromKey(key: String?): WeatherType = entries.find { it.key == key } ?: CLEAR
    }
}

enum class TimeOfDay(val key: String) {
    DAY("DAY"),
    NIGHT("NIGHT");

    companion object {
        fun fromKey(key: String?): TimeOfDay = entries.find { it.key == key } ?: DAY
    }
}

enum class LocationEventType {
    SHRINE, CAVE, VILLAGE, CAMP, RUIN, HIDDEN
}

enum class FriendId(val key: String) {
    COOK("cook"),
    SMITH("smith"),
    MERCHANT("merchant");

    companion object {
        fun fromKey(key: String?): FriendId? = entries.find { it.key == key }
    }
}

enum class QuickTaskType {
    COOK_MEAL, WORK_JOB, TRAIN_SKILL, CHAT_FRIEND
}

data class HomeTierDefinition(
    val id: HomeTierId,
    val name: String,
    val subtitle: String,
    val price: Long,
    val weeklyUpkeep: Long,
    val unlockLevel: Int,
    val maxRoomLevel: Int,
    val furnitureSlots: Int
)

data class RoomDefinition(
    val id: RoomId,
    val name: String,
    val subtitle: String,
    val bonusPerLevelLabel: String,
    val baseCost: Long,
    val maxLevel: Int
)

data class FurnitureDefinition(
    val id: String,
    val name: String,
    val roomId: RoomId,
    val price: Long,
    val comfortPoints: Int,
    val description: String
)

data class BusinessSpecialtyDefinition(
    val id: String,
    val name: String,
    val description: String,
    val incomeMultiplier: Double,
    val bonusText: String
)

data class BusinessDefinition(
    val id: BusinessId,
    val name: String,
    val subtitle: String,
    val buildCost: Long,
    val baseDailyIncome: Long,
    val baseDailyUpkeep: Long,
    val managerCost: Long,
    val perkLabel: String,
    val specialties: List<BusinessSpecialtyDefinition>
)

data class ItemSetBonusValues(
    val attack: Int = 0,
    val defense: Int = 0,
    val maxHp: Int = 0,
    val winPct: Int = 0,
    val lootPct: Int = 0
)

data class ItemSetDefinition(
    val id: String,
    val name: String,
    val pieceIds: List<String>,
    val twoPieceLabel: String,
    val threePieceLabel: String,
    val twoPieceBonus: ItemSetBonusValues,
    val threePieceBonus: ItemSetBonusValues
)

data class FriendDefinition(
    val id: FriendId,
    val name: String,
    val role: String,
    val chatEnergyCost: Int,
    val perkSummary: String
)

data class RegionLocationDefinition(
    val id: String,
    val name: String,
    val type: LocationEventType,
    val description: String,
    val energyCost: Int,
    val isHidden: Boolean = false
)

data class CompanionDefinition(
    val id: String,
    val name: String,
    val subtitle: String,
    val price: Long,
    val bonusLabel: String,
    val attackBonus: Int,
    val winPctBonus: Int,
    val xpPctBonus: Int,
    val lootPctBonus: Int,
    val damageReduction: Int
)

data class HomeState(
    val tier: HomeTierId? = null,
    val customName: String = "Pondok Pengelana",
    val wallTheme: WallThemeId = WallThemeId.WARM_WOOD,
    val favoriteDecorId: String? = null,
    val rooms: Map<RoomId, Int> = RoomId.entries.associateWith { 0 },
    val placedFurnitureIds: List<String> = emptyList(),
    val upkeepPaidDay: Int = 1,
    val upkeepUnpaid: Boolean = false
)

data class OwnedBusinessState(
    val id: BusinessId,
    val level: Int,
    val customName: String,
    val specialtyId: String,
    val hasManager: Boolean
)

data class BusinessIncomeBreakdown(
    val id: BusinessId,
    val name: String,
    val gross: Long,
    val upkeep: Long,
    val net: Long
)

data class DailyIncomeSummary(
    val day: Int,
    val grossBusinessIncome: Long,
    val businessUpkeep: Long,
    val netBusinessIncome: Long,
    val bankInterest: Long,
    val homeUpkeepCharged: Long,
    val gardenHerbsGained: Int,
    val businessBreakdown: List<BusinessIncomeBreakdown>
)

data class QuickTaskState(
    val id: String,
    val title: String,
    val description: String,
    val type: QuickTaskType,
    val targetCount: Int,
    val currentCount: Int,
    val rewardMoney: Long,
    val rewardEnergy: Int,
    val rewardSkillXp: Int,
    val claimed: Boolean
)

object ExpansionCatalog {
    val itemSets = listOf(
        ItemSetDefinition(
            id = "set_forest_stalker",
            name = "Set Pemburu Kabut",
            pieceIds = listOf("wpn_wolf_fang_blade", "arm_scout_cloak", "acc_stalker_charm"),
            twoPieceLabel = "2 Bagian: +6 Serangan & +15 Max HP",
            threePieceLabel = "3 Bagian: +8% Peluang Menang & +20% Jarahan",
            twoPieceBonus = ItemSetBonusValues(attack = 6, maxHp = 15),
            threePieceBonus = ItemSetBonusValues(winPct = 8, lootPct = 20)
        ),
        ItemSetDefinition(
            id = "set_frost_warden",
            name = "Set Penjaga Embun",
            pieceIds = listOf("wpn_frost_halberd", "arm_frost_bulwark", "acc_frost_sigil"),
            twoPieceLabel = "2 Bagian: +12 Pertahanan & +35 Max HP",
            threePieceLabel = "3 Bagian: +12 Serangan & +10% Peluang Menang",
            twoPieceBonus = ItemSetBonusValues(defense = 12, maxHp = 35),
            threePieceBonus = ItemSetBonusValues(attack = 12, winPct = 10)
        ),
        ItemSetDefinition(
            id = "set_astral_sovereign",
            name = "Set Penguasa Astral",
            pieceIds = listOf("wpn_celestial_greatsword", "arm_celestial_aegis", "acc_astral_crown_ring"),
            twoPieceLabel = "2 Bagian: +20 Serangan & +50 Max HP",
            threePieceLabel = "3 Bagian: +15% Peluang Menang & +30% Jarahan",
            twoPieceBonus = ItemSetBonusValues(attack = 20, maxHp = 50),
            threePieceBonus = ItemSetBonusValues(winPct = 15, lootPct = 30)
        )
    )

    val homeTiers = listOf(
        HomeTierDefinition(
            id = HomeTierId.TENT,
            name = "Tenda Pengembara",
            subtitle = "Tempat singgah sederhana di pinggir desa fantasi",
            price = 120_000L,
            weeklyUpkeep = 15_000L,
            unlockLevel = 1,
            maxRoomLevel = 1,
            furnitureSlots = 2
        ),
        HomeTierDefinition(
            id = HomeTierId.COTTAGE,
            name = "Pondok Desa",
            subtitle = "Pondok kayu hangat dengan perapian dan pekarangan",
            price = 320_000L,
            weeklyUpkeep = 35_000L,
            unlockLevel = 3,
            maxRoomLevel = 3,
            furnitureSlots = 4
        ),
        HomeTierDefinition(
            id = HomeTierId.HOUSE,
            name = "Rumah Kayu Bertingkat",
            subtitle = "Rumah lapang dengan ruang belajar dan gudang pribadi",
            price = 680_000L,
            weeklyUpkeep = 65_000L,
            unlockLevel = 6,
            maxRoomLevel = 4,
            furnitureSlots = 6
        ),
        HomeTierDefinition(
            id = HomeTierId.MANOR,
            name = "Kediaman Bangsawan",
            subtitle = "Vila megah dengan taman herba dan fasilitas lengkap",
            price = 1_350_000L,
            weeklyUpkeep = 110_000L,
            unlockLevel = 10,
            maxRoomLevel = 5,
            furnitureSlots = 8
        )
    )

    val homeRooms = listOf(
        RoomDefinition(
            id = RoomId.BEDROOM,
            name = "Kamar Tidur",
            subtitle = "Pemulihan HP & Energi lebih cepat saat Istirahat dan Ganti Hari",
            bonusPerLevelLabel = "+4 HP & +3 Energi pemulihan / level",
            baseCost = 45_000L,
            maxLevel = 5
        ),
        RoomDefinition(
            id = RoomId.KITCHEN,
            name = "Dapur Hangat",
            subtitle = "Memperkuat efek masakan untuk petualangan Fantasi",
            bonusPerLevelLabel = "+2% Menang & +4 Serap Luka masakan / level",
            baseCost = 50_000L,
            maxLevel = 5
        ),
        RoomDefinition(
            id = RoomId.STUDY,
            name = "Ruang Belajar",
            subtitle = "Menambah perolehan XP setiap menyelesaikan misi",
            bonusPerLevelLabel = "+5% XP Misi permanen / level",
            baseCost = 55_000L,
            maxLevel = 5
        ),
        RoomDefinition(
            id = RoomId.STORAGE,
            name = "Gudang Barang",
            subtitle = "Memperluas kapasitas jenis barang di Inventori",
            bonusPerLevelLabel = "+8 slot kapasitas tumpukan / level",
            baseCost = 40_000L,
            maxLevel = 5
        ),
        RoomDefinition(
            id = RoomId.GARDEN,
            name = "Taman Herba",
            subtitle = "Menumbuhkan Herba Hutan Kabut otomatis setiap Ganti Hari",
            bonusPerLevelLabel = "+1 Herba Hutan Kabut per hari / level",
            baseCost = 60_000L,
            maxLevel = 5
        )
    )

    val homeFurniture = listOf(
        FurnitureDefinition("furn_wool_rug", "Karpet Rajut Hangat", RoomId.BEDROOM, 35_000L, 2, "Menambah kenyamanan kamar (+2 Kenyamanan)"),
        FurnitureDefinition("furn_oak_bed", "Ranjang Kayu Ek", RoomId.BEDROOM, 75_000L, 3, "Tidur nyenyak pemulih tenaga (+3 Kenyamanan)"),
        FurnitureDefinition("furn_copper_kettle", "Ketel Tembaga Klasik", RoomId.KITCHEN, 40_000L, 2, "Menyeduh teh lebih nikmat (+2 Kenyamanan)"),
        FurnitureDefinition("furn_herb_rack", "Rak Bumbu Alkimia", RoomId.KITCHEN, 68_000L, 2, "Penyimpanan rempah rapi (+2 Kenyamanan)"),
        FurnitureDefinition("furn_arcane_lamp", "Lampu Kristal Violet", RoomId.STUDY, 55_000L, 2, "Penerangan lembut untuk membaca gulungan (+2 Kenyamanan)"),
        FurnitureDefinition("furn_world_globe", "Bola Dunia Dua Alam", RoomId.STUDY, 95_000L, 3, "Dekorasi peta antik (+3 Kenyamanan)"),
        FurnitureDefinition("furn_iron_chest", "Peti Besi Berukir", RoomId.STORAGE, 50_000L, 2, "Menyimpan relik dengan aman (+2 Kenyamanan)"),
        FurnitureDefinition("furn_stone_lantern", "Lentera Taman Lumut", RoomId.GARDEN, 60_000L, 2, "Memperindah taman herba malam hari (+2 Kenyamanan)")
    )

    val businesses = listOf(
        BusinessDefinition(
            id = BusinessId.TAVERN,
            name = "Kedai Minum Desa",
            subtitle = "Singgahan para petualang setelah pulang misi",
            buildCost = 180_000L,
            baseDailyIncome = 24_000L,
            baseDailyUpkeep = 6_000L,
            managerCost = 65_000L,
            perkLabel = "Bonus Istirahat (+10 HP & +8 Energi tambahan)",
            specialties = listOf(
                BusinessSpecialtyDefinition("tav_ale", "Racikan Madu Hangat", "Fokus margin stabil (+10% pendapatan kedai)", 1.1, "+10% Pemasukan Kedai"),
                BusinessSpecialtyDefinition("tav_inn", "Penginapan Petualang", "Layanan tamu malam (+5% pendapatan & suasana hangat)", 1.05, "+5% Pemasukan & tamu ramai")
            )
        ),
        BusinessDefinition(
            id = BusinessId.BLACKSMITH,
            name = "Pandai Besi Desa",
            subtitle = "Menempa peralatan baja untuk warga & penjaga gerbang",
            buildCost = 250_000L,
            baseDailyIncome = 33_000L,
            baseDailyUpkeep = 9_000L,
            managerCost = 85_000L,
            perkLabel = "Diskon -20% biaya uang tempa/upgrade gear",
            specialties = listOf(
                BusinessSpecialtyDefinition("bs_blades", "Tempa Senjata Halus", "Pesanan pedang prajurit (+10% pendapatan)", 1.1, "+10% Pemasukan Pandai Besi"),
                BusinessSpecialtyDefinition("bs_tools", "Perkakas Warga", "Permintaan harian konsisten (+5% pendapatan)", 1.05, "+5% Pemasukan stabil")
            )
        ),
        BusinessDefinition(
            id = BusinessId.HERB_SHOP,
            name = "Toko Herbal & Alkimia",
            subtitle = "Menjual teh penyembuh & salep luka ringan",
            buildCost = 220_000L,
            baseDailyIncome = 29_000L,
            baseDailyUpkeep = 7_000L,
            managerCost = 75_000L,
            perkLabel = "Diskon -15% beli Ramuan & Gulungan di toko",
            specialties = listOf(
                BusinessSpecialtyDefinition("herb_potions", "Ekstrak Alkimia", "Ramuan konsentrasi tinggi (+10% pendapatan)", 1.1, "+10% Pemasukan Toko Herbal"),
                BusinessSpecialtyDefinition("herb_tea", "Seduhan Herbal Segar", "Pelanggan rutin desa (+5% pendapatan)", 1.05, "+5% Pemasukan rutin")
            )
        ),
        BusinessDefinition(
            id = BusinessId.CARAVAN,
            name = "Karavan Dagang",
            subtitle = "Jalur pengiriman barang antar desa dan kota",
            buildCost = 320_000L,
            baseDailyIncome = 42_000L,
            baseDailyUpkeep = 12_000L,
            managerCost = 110_000L,
            perkLabel = "Bonus +10% harga jual jarahan Fantasi",
            specialties = listOf(
                BusinessSpecialtyDefinition("car_silk", "Rute Sutra & Relik", "Barang mewah antarwilayah (+10% pendapatan)", 1.1, "+10% Pemasukan Karavan"),
                BusinessSpecialtyDefinition("car_escort", "Konvoi Aman", "Pengiriman tepat waktu (+5% pendapatan)", 1.05, "+5% Pemasukan konvoi")
            )
        ),
        BusinessDefinition(
            id = BusinessId.FARM,
            name = "Pertanian Desa",
            subtitle = "Lahan subur penghasil gandum dan herba segar",
            buildCost = 200_000L,
            baseDailyIncome = 26_000L,
            baseDailyUpkeep = 6_000L,
            managerCost = 70_000L,
            perkLabel = "Panen +1 Herba Hutan Kabut tiap Ganti Hari (+2 di Lv 3+)",
            specialties = listOf(
                BusinessSpecialtyDefinition("farm_herbs", "Budidaya Herba Obat", "Pasokan tanaman alkimia (+10% pendapatan)", 1.1, "+10% Pemasukan Pertanian"),
                BusinessSpecialtyDefinition("farm_grain", "Lumbung Gandum", "Hasil panen stabil (+5% pendapatan)", 1.05, "+5% Pemasukan stabil")
            )
        )
    )

    val businessEvents = listOf(
        RandomEventDefinition(
            id = "biz_rush",
            world = "REAL",
            title = "Lonjakan Pelanggan di Usaha Desa",
            text = "Rombongan pengembara baru saja tiba di desa dan menyerbu tempat usahamu!",
            choices = listOf(
                RandomEventChoice(
                    id = "biz_overwork",
                    label = "Turun Langsung Layani Ramai",
                    tradeoffHint = "-14 Energi • Dapat +Rp 42.000 ekstra",
                    successText = "Pelayanan cepat membuat tamu puas dan omzet melonjak (+Rp 42.000, -14 Energi).",
                    successEffect = RandomEventEffect(energy = -14, money = 42_000L)
                ),
                RandomEventChoice(
                    id = "biz_hire_temp",
                    label = "Bayar Asisten Harian",
                    tradeoffHint = "Modal Rp 12.000 • Peluang 75% laba +Rp 36.000",
                    minMoneyCost = 12_000L,
                    chance = 0.75,
                    successText = "Asisten bekerja sigap melayani antrean tamu! (+Rp 24.000 bersih).",
                    successEffect = RandomEventEffect(money = 24_000L),
                    failureText = "Pesanan agak lambat, hanya balik modal kecil (-Rp 5.000).",
                    failureEffect = RandomEventEffect(money = -5_000L)
                )
            )
        ),
        RandomEventDefinition(
            id = "biz_thief",
            world = "REAL",
            title = "Pencuri Mengintai Gudang Usaha",
            text = "Penjaga malam melihat bayangan mencurigakan mencoba membobol peti kas usahamu.",
            choices = listOf(
                RandomEventChoice(
                    id = "biz_confront",
                    label = "Kejar & Hadang Pencuri",
                    tradeoffHint = "-12 HP • Peluang 70% selamatkan +Rp 25.000 & +20 XP",
                    chance = 0.70,
                    successText = "Pencuri kabur ketakutan dan menjatuhkan kantong koinnya! (+Rp 25.000, +20 XP, -12 HP).",
                    successEffect = RandomEventEffect(hp = -12, money = 25_000L, xp = 20L),
                    failureText = "Pencuri berhasil lolos membawa sedikit uang laci (-Rp 18.000, -12 HP).",
                    failureEffect = RandomEventEffect(hp = -12, money = -18_000L)
                ),
                RandomEventChoice(
                    id = "biz_reinforce",
                    label = "Perkuat Kunci & Relakan Kerugian Kecil",
                    tradeoffHint = "Bayar Rp 15.000 • Aman tanpa luka",
                    minMoneyCost = 15_000L,
                    successText = "Kunci baja baru langsung dipasang dan usahamu kembali aman (-Rp 15.000).",
                    successEffect = RandomEventEffect(money = -15_000L)
                )
            )
        ),
        RandomEventDefinition(
            id = "biz_festival",
            world = "REAL",
            title = "Festival Panen Desa Fantasi",
            text = "Warga desa mengadakan bazar tahunan di depan deretan toko usahamu.",
            choices = listOf(
                RandomEventChoice(
                    id = "biz_sponsor",
                    label = "Buka Stan Spesial Festival",
                    tradeoffHint = "Modal Rp 20.000 • Dapat +Rp 55.000 & -10 Energi",
                    minMoneyCost = 20_000L,
                    successText = "Stan spesial laris manis hingga malam! (+Rp 35.000 bersih, -10 Energi).",
                    successEffect = RandomEventEffect(money = 35_000L, energy = -10)
                ),
                RandomEventChoice(
                    id = "biz_free_samples",
                    label = "Bagikan Sampel Gratis",
                    tradeoffHint = "Gratis • +15 Energi semangat & +15 XP",
                    successText = "Suasana meriah memulihkan semangatmu sepanjang hari (+15 Energi, +15 XP).",
                    successEffect = RandomEventEffect(energy = 15, xp = 15L)
                )
            )
        )
    )

    val friends = listOf(
        FriendDefinition(
            id = FriendId.COOK,
            name = "Chef Raka",
            role = "Koki Kedai Malam",
            chatEnergyCost = 8,
            perkSummary = "Persahabatan 3+: Masak -30% biaya & +2% menang buff masakan"
        ),
        FriendDefinition(
            id = FriendId.SMITH,
            name = "Bang Bima",
            role = "Mekanik & Pengrajin Logam",
            chatEnergyCost = 8,
            perkSummary = "Persahabatan 3+: Diskon -15% biaya uang tempa & kerajinan"
        ),
        FriendDefinition(
            id = FriendId.MERCHANT,
            name = "Tante Maya",
            role = "Pedagang Grosir Pasar",
            chatEnergyCost = 8,
            perkSummary = "Persahabatan 3+: Ekstra diskon -10% di Promo Pasar Harian"
        )
    )

    val newJobs = listOf(
        JobDefinition(
            id = "job_barista",
            name = "Barista Kafe Spesialti",
            subtitle = "Racik kopi & camilan (Butuh Memasak Lv 2)",
            energyCost = 28,
            pay = 62_000L,
            unlockDay = 2,
            requiredSkillId = SkillId.COOKING,
            requiredSkillLevel = 2,
            category = "Kafe",
            minCareerRank = 1
        ),
        JobDefinition(
            id = "job_designer",
            name = "Desainer Produk Lepas",
            subtitle = "Rancang prototipe & grafis klien (Butuh Kerajinan Lv 4)",
            energyCost = 45,
            pay = 165_000L,
            unlockDay = 6,
            requiredSkillId = SkillId.CRAFTING,
            requiredSkillLevel = 4,
            category = "Desain",
            minCareerRank = 3
        )
    )

    val companions = listOf(
        CompanionDefinition(
            id = "comp_wolf_pup",
            name = "Anak Serigala Kabut",
            subtitle = "Pendamping lincah penjelajah hutan & rawa",
            price = 140_000L,
            bonusLabel = "+5 Serangan & +3% Peluang Menang",
            attackBonus = 5,
            winPctBonus = 3,
            xpPctBonus = 0,
            lootPctBonus = 0,
            damageReduction = 0
        ),
        CompanionDefinition(
            id = "comp_rune_owl",
            name = "Burung Hantu Rune",
            subtitle = "Pengintai udara pencari relik dan jalur tersembunyi",
            price = 260_000L,
            bonusLabel = "+15% XP Misi & +15% Peluang Jarahan",
            attackBonus = 0,
            winPctBonus = 0,
            xpPctBonus = 15,
            lootPctBonus = 15,
            damageReduction = 0
        ),
        CompanionDefinition(
            id = "comp_sky_drake",
            name = "Naga Mini Langit",
            subtitle = "Teman bertarung elit penjaga serangan fatal",
            price = 480_000L,
            bonusLabel = "+10 Serangan, +5% Menang & -4 Luka tempur",
            attackBonus = 10,
            winPctBonus = 5,
            xpPctBonus = 0,
            lootPctBonus = 0,
            damageReduction = 4
        )
    )

    val existingRegionLocations: Map<String, List<RegionLocationDefinition>> = mapOf(
        "reg_foggy_forest" to listOf(
            RegionLocationDefinition("loc_ff_shrine", "Kuil Kayu Tua", LocationEventType.SHRINE, "Berkah penyembuhan ringan & sedikit XP", 8),
            RegionLocationDefinition("loc_ff_cave", "Gua Lumut Goblin", LocationEventType.CAVE, "Tambang bahan herba & bijih awal", 10),
            RegionLocationDefinition("loc_ff_village", "Pos Penjaga Desa", LocationEventType.VILLAGE, "Tukar kabar & terima imbalan kecil", 8),
            RegionLocationDefinition("loc_ff_camp", "Perkemahan Pengintai", LocationEventType.CAMP, "Latih kewaspadaan (+XP & energi)", 9),
            RegionLocationDefinition("loc_ff_ruin", "Gerbang Batu Berlumut", LocationEventType.RUIN, "Cari kepingan koin & relik tua", 10),
            RegionLocationDefinition("loc_ff_hidden", "Lubang Pohon Suci", LocationEventType.HIDDEN, "Lokasi rahasia berisi peti jarahan & misi tersembunyi", 12, isHidden = true)
        ),
        "reg_old_ruins" to listOf(
            RegionLocationDefinition("loc_or_shrine", "Altar Bintang Retak", LocationEventType.SHRINE, "Serap sisa mana kuno (+XP)", 10),
            RegionLocationDefinition("loc_or_cave", "Lorong Tambang Tua", LocationEventType.CAVE, "Kumpulkan Bijih Besi Kuno", 12),
            RegionLocationDefinition("loc_or_village", "Kemah Arkeolog", LocationEventType.VILLAGE, "Barter catatan sejarah untuk uang", 10),
            RegionLocationDefinition("loc_or_camp", "Menara Pengawas Runtuh", LocationEventType.CAMP, "Pulihkan nafas & intai medan", 10),
            RegionLocationDefinition("loc_or_ruin", "Perpustakaan Bawah Tanah", LocationEventType.RUIN, "Temukan Serpihan Rune Sihir", 12),
            RegionLocationDefinition("loc_or_hidden", "Ruang Segel Penjaga", LocationEventType.HIDDEN, "Ruang tersembunyi kaya Kristal Mana", 14, isHidden = true)
        ),
        "reg_misty_swamp" to listOf(
            RegionLocationDefinition("loc_ms_shrine", "Kuil Akar Bakau", LocationEventType.SHRINE, "Tenangkan pikiran & pulihkan HP", 12),
            RegionLocationDefinition("loc_ms_cave", "Gua Getah Bercahaya", LocationEventType.CAVE, "Panen Getah Rawa Bercahaya", 13),
            RegionLocationDefinition("loc_ms_village", "Dermaga Perahu Kabut", LocationEventType.VILLAGE, "Berdagang cepat dengan pendayung", 11),
            RegionLocationDefinition("loc_ms_camp", "Pos Pemburu Rawa", LocationEventType.CAMP, "Pelajari jejak binatang buas (+XP)", 12),
            RegionLocationDefinition("loc_ms_ruin", "Monumen Batu Tenggelam", LocationEventType.RUIN, "Cari relik & penawar racun", 13),
            RegionLocationDefinition("loc_ms_hidden", "Sarang Kabut Abadi", LocationEventType.HIDDEN, "Tempat rahasia penuh jarahan langka", 15, isHidden = true)
        ),
        "reg_frost_mountain" to listOf(
            RegionLocationDefinition("loc_fm_shrine", "Kuil Salju Sunyi", LocationEventType.SHRINE, "Meditasi dingin (+XP besar)", 14),
            RegionLocationDefinition("loc_fm_cave", "Gua Kristal Beku", LocationEventType.CAVE, "Tambang Kristal Embun Beku", 15),
            RegionLocationDefinition("loc_fm_village", "Pondok Pendaki Puncak", LocationEventType.VILLAGE, "Hangatkan diri (+HP & koin)", 12),
            RegionLocationDefinition("loc_fm_camp", "Tenda Pengamat Badai", LocationEventType.CAMP, "Uji ketahanan tubuh", 14),
            RegionLocationDefinition("loc_fm_ruin", "Jembatan Es Kuno", LocationEventType.RUIN, "Kumpulkan Bijih Besi Kuno & koin", 15),
            RegionLocationDefinition("loc_fm_hidden", "Kawah Gletser Bintang", LocationEventType.HIDDEN, "Celah rahasia bernilai tinggi", 18, isHidden = true)
        ),
        "reg_shadow_castle" to listOf(
            RegionLocationDefinition("loc_sc_shrine", "Altar Gerhana Hitam", LocationEventType.SHRINE, "Tukar energi untuk +XP besar", 16),
            RegionLocationDefinition("loc_sc_cave", "Rubanah Debu Bayangan", LocationEventType.CAVE, "Kumpulkan Debu Kristal Bayangan", 18),
            RegionLocationDefinition("loc_sc_village", "Kamp Pemberontak", LocationEventType.VILLAGE, "Dukungan logistik & koin bayaran", 15),
            RegionLocationDefinition("loc_sc_camp", "Balkon Pengintai Menara", LocationEventType.CAMP, "Pantau gerak-gerik naga (+XP)", 16),
            RegionLocationDefinition("loc_sc_ruin", "Gudang Senjata Kuno", LocationEventType.RUIN, "Temukan batu jiwa & ramuan", 18),
            RegionLocationDefinition("loc_sc_hidden", "Ruang Singgasana Rahasia", LocationEventType.HIDDEN, "Brankas rahasia kastil gelap", 20, isHidden = true)
        )
    )

    val newRegions = listOf(
        RegionDefinition(
            id = "reg_sunken_temple",
            name = "Kuil Bawah Laut",
            subtitle = "Istana karang tenggelam dengan mutiara sihir & penjaga laut dalam",
            unlockLevel = 10,
            exploreEnergyCost = 22,
            enemyTypes = listOf(EnemyType.GOLEM, EnemyType.BEAST),
            materialIds = listOf("mat_sunken_pearl", "mat_rune_shard"),
            questIds = listOf("q_sunken_patrol", "q_sunken_depths", "q_daily_sunken", "q_hidden_sunken_vault", "q_chain2_step1"),
            locations = listOf(
                RegionLocationDefinition("loc_st_shrine", "Kuil Karang Bercahaya", LocationEventType.SHRINE, "Air jernih memulihkan +HP & +XP", 14),
                RegionLocationDefinition("loc_st_cave", "Palung Mutiara Biru", LocationEventType.CAVE, "Panen Mutiara Kuil Tenggelam", 16),
                RegionLocationDefinition("loc_st_village", "Permukiman Penyelam", LocationEventType.VILLAGE, "Tukar hasil laut untuk koin", 14),
                RegionLocationDefinition("loc_st_camp", "Pos Kubah Udara", LocationEventType.CAMP, "Istirahat sejenak di kubah kaca", 14),
                RegionLocationDefinition("loc_st_ruin", "Aula Patung Trisula", LocationEventType.RUIN, "Cari Trisula Karang Kuno", 16),
                RegionLocationDefinition("loc_st_hidden", "Kamar Harta Leviathan", LocationEventType.HIDDEN, "Membuka misi rahasia kuil laut", 18, isHidden = true)
            ),
            bossName = "Leviathan Penjaga Kuil",
            bossEnemyType = EnemyType.BEAST,
            bossDifficulty = 80,
            bossXpReward = 460L,
            bossLootId = "loot_leviathan_scale",
            exploreBonusMoney = 195_000L,
            exploreBonusItemId = "scr_treasure"
        ),
        RegionDefinition(
            id = "reg_ember_desert",
            name = "Gurun Bara Abadi",
            subtitle = "Hamparan pasir panas berkilau dengan piramida golem & bara api",
            unlockLevel = 13,
            exploreEnergyCost = 25,
            enemyTypes = listOf(EnemyType.GOLEM, EnemyType.DRAGON),
            materialIds = listOf("mat_ember_core", "mat_ancient_ore"),
            questIds = listOf("q_ember_dunes", "q_ember_forge", "q_chain2_step2"),
            locations = listOf(
                RegionLocationDefinition("loc_ed_shrine", "Oasis Matahari Terbit", LocationEventType.SHRINE, "Segarkan diri & raih berkah (+XP)", 16),
                RegionLocationDefinition("loc_ed_cave", "Kawah Tambang Bara", LocationEventType.CAVE, "Ambil Bara Inti Gurun", 18),
                RegionLocationDefinition("loc_ed_village", "Bazar Pengembara Pasir", LocationEventType.VILLAGE, "Jual temuan ke kafilah gurun", 16),
                RegionLocationDefinition("loc_ed_camp", "Tenda Kafilah Malam", LocationEventType.CAMP, "Atur ulang logistik tempur", 15),
                RegionLocationDefinition("loc_ed_ruin", "Piramida Jam Pasir", LocationEventType.RUIN, "Cari Skarab Emas Gurun", 18),
                RegionLocationDefinition("loc_ed_hidden", "Makam Kaisar Pasir", LocationEventType.HIDDEN, "Ruang tersembunyi penuh relik bara", 20, isHidden = true)
            ),
            bossName = "Ifrit Bara Purba",
            bossEnemyType = EnemyType.GOLEM,
            bossDifficulty = 94,
            bossXpReward = 580L,
            bossLootId = "loot_sun_scarab",
            exploreBonusMoney = 250_000L,
            exploreBonusItemId = "scr_shield"
        ),
        RegionDefinition(
            id = "reg_sky_isles",
            name = "Kepulauan Langit",
            subtitle = "Pulau melayang di atas awan tempat naga langit & angin zefir berhembus",
            unlockLevel = 16,
            exploreEnergyCost = 28,
            enemyTypes = listOf(EnemyType.DRAGON, EnemyType.UNDEAD),
            materialIds = listOf("mat_sky_feather", "mat_shadow_dust"),
            questIds = listOf("q_sky_archipelago", "q_sky_citadel", "q_hidden_sky_sanctum", "q_chain2_step3"),
            locations = listOf(
                RegionLocationDefinition("loc_si_shrine", "Kuil Angin Timur", LocationEventType.SHRINE, "Berkah kecepatan & +XP tinggi", 18),
                RegionLocationDefinition("loc_si_cave", "Sarang Awan Putih", LocationEventType.CAVE, "Kumpulkan Bulu Angin Langit", 20),
                RegionLocationDefinition("loc_si_village", "Pelabuhan Kapal Udara", LocationEventType.VILLAGE, "Pasar pelaut awan (+uang)", 18),
                RegionLocationDefinition("loc_si_camp", "Mercusuar Langit", LocationEventType.CAMP, "Pantau seluruh pulau melayang", 18),
                RegionLocationDefinition("loc_si_ruin", "Benteng Sayap Emas", LocationEventType.RUIN, "Cari Lambang Angin Zefir", 20),
                RegionLocationDefinition("loc_si_hidden", "Taman Bintang Abadi", LocationEventType.HIDDEN, "Membuka misi rahasia puncak awan", 22, isHidden = true)
            ),
            bossName = "Penguasa Awan Astral",
            bossEnemyType = EnemyType.DRAGON,
            bossDifficulty = 108,
            bossXpReward = 720L,
            bossLootId = "loot_sky_sovereign_crown",
            exploreBonusMoney = 320_000L,
            exploreBonusItemId = "pot_greater_healing"
        )
    )

    val newQuests = listOf(
        // Chain 1: Misteri Relik Hutan (3 linked quests)
        QuestDefinition(
            id = "q_chain1_step1",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Rantai 1/3: Jejak Peta Robek",
            subtitle = "Rantai Misi • Rebut potongan peta kuno dari pengintai goblin",
            enemies = "Goblin Pembawa Peta",
            energyCost = 16,
            baseDifficulty = 22,
            recommendedLevel = 1,
            xpReward = 34L,
            unlockLevel = 1,
            minWinDamage = 6,
            maxWinDamage = 12,
            minLossDamage = 24,
            maxLossDamage = 34,
            lootPool = listOf("loot_goblin_fang", "mat_forest_herb"),
            chainId = "chain_foggy_relic",
            chainStep = 1
        ),
        QuestDefinition(
            id = "q_chain1_step2",
            regionId = "reg_old_ruins",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.UNDEAD,
            name = "Rantai 2/3: Kunci Altar Hutan",
            subtitle = "Rantai Misi • Buka segel penjaga altar menggunakan petunjuk peta",
            enemies = "Pendeta Kerangka",
            energyCost = 26,
            baseDifficulty = 34,
            recommendedLevel = 3,
            xpReward = 75L,
            unlockLevel = 3,
            minWinDamage = 11,
            maxWinDamage = 21,
            minLossDamage = 36,
            maxLossDamage = 50,
            lootPool = listOf("loot_bronze_relic", "loot_mana_shard"),
            chainId = "chain_foggy_relic",
            chainStep = 2,
            prereqQuestId = "q_chain1_step1"
        ),
        QuestDefinition(
            id = "q_chain1_step3",
            regionId = "reg_misty_swamp",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.BEAST,
            name = "Rantai 3/3: Penjaga Serigala Kuno",
            subtitle = "Akhir Rantai • Kalahkan pemimpin serigala & raih hadiah besar",
            enemies = "Alfa Serigala Kabut",
            energyCost = 34,
            baseDifficulty = 45,
            recommendedLevel = 5,
            xpReward = 135L,
            unlockLevel = 5,
            minWinDamage = 15,
            maxWinDamage = 27,
            minLossDamage = 44,
            maxLossDamage = 64,
            lootPool = listOf("loot_wolf_pelt", "loot_venom_gland"),
            rareDropId = "loot_rare_goblin_charm",
            rareDropChance = 0.10,
            chainId = "chain_foggy_relic",
            chainStep = 3,
            prereqQuestId = "q_chain1_step2",
            chainFinalRewardMoney = 120_000L,
            chainFinalRewardItemId = "wpn_wolf_fang_blade"
        ),

        // Chain 2: Ekspedisi Langit Astral (3 linked quests)
        QuestDefinition(
            id = "q_chain2_step1",
            regionId = "reg_sunken_temple",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.GOLEM,
            name = "Rantai 1/3: Kompas Penyelam Langit",
            subtitle = "Rantai Misi • Temukan kompas tua di dasar Kuil Bawah Laut",
            enemies = "Golem Karang Penjaga",
            energyCost = 42,
            baseDifficulty = 68,
            recommendedLevel = 10,
            xpReward = 260L,
            unlockLevel = 10,
            minWinDamage = 18,
            maxWinDamage = 32,
            minLossDamage = 52,
            maxLossDamage = 74,
            lootPool = listOf("loot_coral_trident", "mat_sunken_pearl"),
            chainId = "chain_sky_expedition",
            chainStep = 1
        ),
        QuestDefinition(
            id = "q_chain2_step2",
            regionId = "reg_ember_desert",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Rantai 2/3: Sayap Bara Gurun",
            subtitle = "Rantai Misi • Rebut inti tenaga angin dari wyvern gurun",
            enemies = "Wyvern Bara Surya",
            energyCost = 50,
            baseDifficulty = 84,
            recommendedLevel = 13,
            xpReward = 380L,
            unlockLevel = 13,
            minWinDamage = 22,
            maxWinDamage = 36,
            minLossDamage = 60,
            maxLossDamage = 84,
            lootPool = listOf("loot_sun_scarab", "mat_ember_core"),
            chainId = "chain_sky_expedition",
            chainStep = 2,
            prereqQuestId = "q_chain2_step1"
        ),
        QuestDefinition(
            id = "q_chain2_step3",
            regionId = "reg_sky_isles",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Rantai 3/3: Mahkota Kepulauan Awan",
            subtitle = "Akhir Rantai • Taklukkan penjaga puncak awan untuk pusaka langka",
            enemies = "Naga Penjaga Zefir",
            energyCost = 56,
            baseDifficulty = 98,
            recommendedLevel = 16,
            xpReward = 520L,
            unlockLevel = 16,
            minWinDamage = 26,
            maxWinDamage = 42,
            minLossDamage = 68,
            maxLossDamage = 92,
            lootPool = listOf("loot_zephyr_crest", "loot_sky_sovereign_crown"),
            rareDropId = "loot_rare_dragon_fang_blade",
            rareDropChance = 0.12,
            chainId = "chain_sky_expedition",
            chainStep = 3,
            prereqQuestId = "q_chain2_step2",
            chainFinalRewardMoney = 250_000L,
            chainFinalRewardItemId = "acc_sky_pendant"
        ),

        // 3 Daily Quests (reset on Next Day)
        QuestDefinition(
            id = "q_daily_forest",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.EASY,
            enemyType = EnemyType.GOBLIN,
            name = "Harian: Patroli Pagar Desa",
            subtitle = "Misi Harian • Bersihkan jalur desa (+Rp 30rb bonus pertama)",
            enemies = "Penyamun Goblin",
            energyCost = 14,
            baseDifficulty = 21,
            recommendedLevel = 1,
            xpReward = 32L,
            unlockLevel = 1,
            minWinDamage = 5,
            maxWinDamage = 11,
            minLossDamage = 22,
            maxLossDamage = 32,
            lootPool = listOf("loot_goblin_fang", "mat_forest_herb"),
            isDaily = true,
            dailyBonusMoney = 30_000L
        ),
        QuestDefinition(
            id = "q_daily_ruins",
            regionId = "reg_old_ruins",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.GOLEM,
            name = "Harian: Pengamanan Reruntuhan",
            subtitle = "Misi Harian • Hentikan golem liar (+Rp 55rb bonus pertama)",
            enemies = "Golem Batu Muda",
            energyCost = 26,
            baseDifficulty = 35,
            recommendedLevel = 4,
            xpReward = 82L,
            unlockLevel = 4,
            minWinDamage = 11,
            maxWinDamage = 20,
            minLossDamage = 36,
            maxLossDamage = 50,
            lootPool = listOf("loot_mana_shard", "mat_ancient_ore"),
            isDaily = true,
            dailyBonusMoney = 55_000L
        ),
        QuestDefinition(
            id = "q_daily_sunken",
            regionId = "reg_sunken_temple",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.BEAST,
            name = "Harian: Penjaga Arus Kuil",
            subtitle = "Misi Harian • Amankan penyelam mutiara (+Rp 95rb bonus pertama)",
            enemies = "Hiu Lapis Zirah",
            energyCost = 40,
            baseDifficulty = 64,
            recommendedLevel = 10,
            xpReward = 245L,
            unlockLevel = 10,
            minWinDamage = 18,
            maxWinDamage = 30,
            minLossDamage = 50,
            maxLossDamage = 72,
            lootPool = listOf("loot_coral_trident", "mat_sunken_pearl"),
            isDaily = true,
            dailyBonusMoney = 95_000L
        ),

        // 3 Hidden Quests
        QuestDefinition(
            id = "q_hidden_forest_hollow",
            regionId = "reg_foggy_forest",
            difficulty = QuestDifficulty.NORMAL,
            enemyType = EnemyType.BEAST,
            name = "Rahasia: Sarang Pohon Suci",
            subtitle = "Misi Tersembunyi • Terbuka saat Jelajah Hutan Kabut ≥ 60% / Fragmen Peta",
            enemies = "Beruang Penjaga Akar",
            energyCost = 24,
            baseDifficulty = 29,
            recommendedLevel = 2,
            xpReward = 78L,
            unlockLevel = 2,
            minWinDamage = 9,
            maxWinDamage = 18,
            minLossDamage = 32,
            maxLossDamage = 44,
            lootPool = listOf("loot_wolf_pelt", "loot_glowing_shroom"),
            rareDropId = "item_map_fragment",
            rareDropChance = 0.12,
            isHidden = true,
            hiddenUnlockProgress = 60
        ),
        QuestDefinition(
            id = "q_hidden_sunken_vault",
            regionId = "reg_sunken_temple",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.GOLEM,
            name = "Rahasia: Brankas Mutiara Purba",
            subtitle = "Misi Tersembunyi • Terbuka saat Jelajah Kuil Bawah Laut ≥ 60% / Fragmen Peta",
            enemies = "Penjaga Mutiara Emas",
            energyCost = 46,
            baseDifficulty = 75,
            recommendedLevel = 11,
            xpReward = 340L,
            unlockLevel = 11,
            minWinDamage = 20,
            maxWinDamage = 34,
            minLossDamage = 56,
            maxLossDamage = 78,
            lootPool = listOf("loot_leviathan_scale", "loot_coral_trident"),
            rareDropId = "loot_rare_golem_core",
            rareDropChance = 0.10,
            isHidden = true,
            hiddenUnlockProgress = 60
        ),
        QuestDefinition(
            id = "q_hidden_sky_sanctum",
            regionId = "reg_sky_isles",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.UNDEAD,
            name = "Rahasia: Kuil Bintang Terapung",
            subtitle = "Misi Tersembunyi • Terbuka saat Jelajah Kepulauan Langit ≥ 60% / Fragmen Peta",
            enemies = "Ksatria Awan Abadi",
            energyCost = 56,
            baseDifficulty = 102,
            recommendedLevel = 16,
            xpReward = 560L,
            unlockLevel = 16,
            minWinDamage = 26,
            maxWinDamage = 42,
            minLossDamage = 68,
            maxLossDamage = 94,
            lootPool = listOf("loot_sky_sovereign_crown", "loot_zephyr_crest"),
            rareDropId = "loot_rare_undead_ring",
            rareDropChance = 0.12,
            isHidden = true,
            hiddenUnlockProgress = 60
        ),

        // 6 Regional Quests
        QuestDefinition(
            id = "q_sunken_patrol",
            regionId = "reg_sunken_temple",
            difficulty = QuestDifficulty.HARD,
            enemyType = EnemyType.BEAST,
            name = "Terumbu Karang Berbahaya",
            subtitle = "Sulit • Jelajahi gerbang karang tempat monster laut bersembunyi",
            enemies = "Belut Listrik Raksasa",
            energyCost = 42,
            baseDifficulty = 67,
            recommendedLevel = 10,
            xpReward = 255L,
            unlockLevel = 10,
            minWinDamage = 18,
            maxWinDamage = 31,
            minLossDamage = 52,
            maxLossDamage = 74,
            lootPool = listOf("loot_coral_trident", "mat_sunken_pearl")
        ),
        QuestDefinition(
            id = "q_sunken_depths",
            regionId = "reg_sunken_temple",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.GOLEM,
            name = "Palung Penjaga Kuil Laut",
            subtitle = "Elit • Penjaga batu kuno di kedalaman biru gelap",
            enemies = "Sentinel Kuil Karang",
            energyCost = 48,
            baseDifficulty = 76,
            recommendedLevel = 12,
            xpReward = 330L,
            unlockLevel = 12,
            minWinDamage = 21,
            maxWinDamage = 35,
            minLossDamage = 56,
            maxLossDamage = 80,
            lootPool = listOf("loot_leviathan_scale", "loot_soul_stone")
        ),
        QuestDefinition(
            id = "q_ember_dunes",
            regionId = "reg_ember_desert",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.GOLEM,
            name = "Bukit Pasir Membara",
            subtitle = "Elit • Golem pasir panas menjaga jalur menuju inti gurun",
            enemies = "Golem Pasir Bara",
            energyCost = 50,
            baseDifficulty = 82,
            recommendedLevel = 13,
            xpReward = 390L,
            unlockLevel = 13,
            minWinDamage = 22,
            maxWinDamage = 36,
            minLossDamage = 58,
            maxLossDamage = 84,
            lootPool = listOf("loot_sun_scarab", "mat_ember_core")
        ),
        QuestDefinition(
            id = "q_ember_forge",
            regionId = "reg_ember_desert",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Kawah Penempaan Matahari",
            subtitle = "Elit • Naga api muda bersarang di reruntuhan tungku purba",
            enemies = "Drake Bara Abadi",
            energyCost = 54,
            baseDifficulty = 88,
            recommendedLevel = 14,
            xpReward = 440L,
            unlockLevel = 14,
            minWinDamage = 24,
            maxWinDamage = 39,
            minLossDamage = 62,
            maxLossDamage = 88,
            lootPool = listOf("loot_dragon_heart", "loot_sun_scarab")
        ),
        QuestDefinition(
            id = "q_sky_archipelago",
            regionId = "reg_sky_isles",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.UNDEAD,
            name = "Jembatan Awan Terputus",
            subtitle = "Elit • Arwah penjaga kuno menghalangi kapal udara",
            enemies = "Legiun Bayangan Awan",
            energyCost = 56,
            baseDifficulty = 94,
            recommendedLevel = 16,
            xpReward = 510L,
            unlockLevel = 16,
            minWinDamage = 25,
            maxWinDamage = 40,
            minLossDamage = 64,
            maxLossDamage = 90,
            lootPool = listOf("loot_zephyr_crest", "mat_sky_feather")
        ),
        QuestDefinition(
            id = "q_sky_citadel",
            regionId = "reg_sky_isles",
            difficulty = QuestDifficulty.ELITE,
            enemyType = EnemyType.DRAGON,
            name = "Benteng Badai Astral",
            subtitle = "Elit • Pertarungan sengit di puncak badai Kepulauan Langit",
            enemies = "Naga Badai Zefir",
            energyCost = 60,
            baseDifficulty = 100,
            recommendedLevel = 17,
            xpReward = 580L,
            unlockLevel = 17,
            minWinDamage = 28,
            maxWinDamage = 44,
            minLossDamage = 70,
            maxLossDamage = 96,
            lootPool = listOf("loot_sky_sovereign_crown", "loot_zephyr_crest")
        )
    )
}
