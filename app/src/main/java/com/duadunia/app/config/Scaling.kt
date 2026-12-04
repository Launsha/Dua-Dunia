package com.duadunia.app.config

import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

object ScaleConfig {
    const val MAX_HERO_LEVEL = 1000
    const val LEVELS_PER_TIER = 50
    const val MAX_TIER = 20
    const val HARD_MAX_ENERGY_CAP = 500
    const val BASE_MAX_ENERGY = 100
    const val FITNESS_ENERGY_PER_LEVEL = 6
    const val BEDROOM_ENERGY_PER_LEVEL = 14
    const val COMFORT_ENERGY_PER_PCT = 4
    const val MAX_CRYSTALS_PER_TIER = 3
    const val MAX_GEAR_UPGRADE_EXPANDED = 15
    val FREE_REST_DAILY_LIMIT: Int? = null
    val DAILY_FIELD_REST_LIMIT: Int? get() = FREE_REST_DAILY_LIMIT
    const val DAILY_PASSIVE_INCOME_CAP = 25_000_000L
    const val MAX_CAREER_RANK = 50
    const val MAX_TOTAL_SKILL_LEVEL = 60
    const val REBIRTH_STAT_BONUS_PCT = 10
    const val ENERGY_CONSUMABLE_SURCHARGE_PCT = 35
    const val SAVE_SCHEMA_VERSION = 3
    const val APP_VERSION = "7.0.0"
    const val AUTOSAVE_INTERVAL_DAYS = 5
    const val MAX_ROLLING_AUTOSAVES = 3
    const val BACKUP_REMINDER_DAYS = 7
    const val DEFAULT_AUTO_REST_THRESHOLD_PCT = 35
    const val REGION_REP_MILESTONE_STEP = 50
}

object RelationshipConfig {
    const val MIN_CHARACTER_AGE = 18
    const val MAX_AFFECTION = 100
    const val STAGE_FRIEND_MIN = 20
    const val STAGE_CLOSE_MIN = 40
    const val STAGE_SWEETHEART_MIN = 60
    const val STAGE_PARTNER_AFFECTION_MIN = 80
    const val CONFESSION_MIN_AFFECTION = 40
    const val CONFESSION_ACCEPT_AFFECTION = 55
    const val CONFESSION_ACCEPT_MIN = CONFESSION_ACCEPT_AFFECTION
    const val CONFESSION_ACCEPT_BONUS = 12
    const val MAX_PARTNERS = 5
    const val MAX_DATES_PER_DAY = 2
    const val CHAT_ENERGY_COST = 8
    const val CHAT_AFFECTION_GAIN = 7
    const val GIFT_ENERGY_COST = 4
    const val GIFT_LIKED_AFFECTION = 14
    const val GIFT_NEUTRAL_AFFECTION = 6
    const val GIFT_DISLIKED_AFFECTION = -2
    const val QUEST_CHAPTER_AFFECTION_GAIN = 12
    const val DECAY_IGNORE_DAYS = 7
    const val DECAY_PER_DAY = 2
    const val LEAVE_LOW_AFFECTION_THRESHOLD = 15
    const val LEAVE_CONSECUTIVE_DAYS = 14
    const val JEALOUSY_ATTENTION_GAP_DAYS = 3
    const val CONFLICT_TALK_ENERGY = 10
    const val CONFLICT_GIFT_MONEY = 35_000L
    const val CONFLICT_APOLOGIZE_ENERGY = 5
    const val HEALER_HP_RECOVERY_PCT_CAP = 35
    const val MERCHANT_SELL_PCT_CAP = 20
    const val KNIGHT_DEFENSE_CAP = 400
    const val MAGE_XP_PCT_CAP = 25
    const val COOK_MEAL_WIN_PCT_CAP = 10
    const val COOK_MEAL_HP_BUFF_CAP = 30
    const val HOME_LIVING_HP_PER_PARTNER = 3
    const val HOME_LIVING_ENERGY_PER_PARTNER = 3
    const val HOME_LIVING_BONUS_CAP = 15
    const val BUSINESS_HELPER_INCOME_PCT = 12
    const val BUSINESS_HELPER_PCT_CAP = 25
}

data class TierMeta(
    val tier: Int,
    val name: String,
    val materialPrefix: String,
    val regionTheme: String,
    val minLevel: Int,
    val maxLevel: Int
)

val TIER_METAS: List<TierMeta> = listOf(
    TierMeta(1, "Perintis Kayu & Besi", "Besi", "Hutan Kabut", 1, 50),
    TierMeta(2, "Penjelajah Perunggu", "Perunggu", "Reruntuhan Tua", 51, 100),
    TierMeta(3, "Ksatria Baja", "Baja", "Rawa Berkabut", 101, 150),
    TierMeta(4, "Penjaga Perak", "Perak", "Pegunungan Beku", 151, 200),
    TierMeta(5, "Tempaan Mithril", "Mithril", "Kastil Bayangan", 201, 250),
    TierMeta(6, "Kristal Samudra", "Kristal", "Kuil Tenggelam", 251, 300),
    TierMeta(7, "Bara Obsidian", "Obsidian", "Gurun Bara", 301, 350),
    TierMeta(8, "Rune Aether", "Rune", "Kepulauan Langit", 351, 400),
    TierMeta(9, "Sisik Wyvern", "Sisik Wyvern", "Lembah Wyvern", 401, 450),
    TierMeta(10, "Tulang Naga", "Tulang Naga", "Sarang Tulang Naga", 451, 500),
    TierMeta(11, "Badai Perak", "Badai Perak", "Puncak Halberd Badai", 501, 550),
    TierMeta(12, "Surya Abadi", "Bara Surya", "Kawah Matahari", 551, 600),
    TierMeta(13, "Jurang Abyss", "Abyssal", "Palung Kegelapan", 601, 650),
    TierMeta(14, "Adamantin Murni", "Adamantin", "Benteng Adamantin", 651, 700),
    TierMeta(15, "Bintang Jatuh", "Bintang Jatuh", "Dataran Meteor", 701, 750),
    TierMeta(16, "Kaca Kehampaan", "Voidglass", "Cermin Kehampaan", 751, 800),
    TierMeta(17, "Orichalcum Kuno", "Orichalcum", "Kota Emas Hilang", 801, 850),
    TierMeta(18, "Baja Kronos", "Chronosteel", "Menara Waktu", 851, 900),
    TierMeta(19, "Cahaya Serafim", "Serafim", "Gerbang Fajar Suci", 901, 950),
    TierMeta(20, "Penguasa Selestial", "Selestial", "Takhta Keabadian", 951, 1000)
)

private data class AffixSpec(
    val id: String,
    val label: String,
    val bonusType: String,
    val powerMult: Double
)

private val AFFIX_LIST = listOf(
    AffixSpec("0", "", "NONE", 1.0),
    AffixSpec("1", "Kebesaran Vitalitas", "ACC_MAX_HP", 1.06),
    AffixSpec("2", "Keberuntungan", "ACC_LUCK", 1.08),
    AffixSpec("3", "Ketangkasan", "ACC_LOOT", 1.08)
)

private val ROMAN_TIERS = listOf("I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X")

fun getHeroTier(level: Int): Int {
    val safe = level.coerceIn(1, ScaleConfig.MAX_HERO_LEVEL)
    return min(ScaleConfig.MAX_TIER, ((safe - 1) / ScaleConfig.LEVELS_PER_TIER) + 1)
}

fun getTierMeta(tier: Int): TierMeta {
    val idx = (tier - 1).coerceIn(0, TIER_METAS.lastIndex)
    return TIER_METAS[idx]
}

/**
 * Smooth XP curve ~ level^1.8. Lv 1 => 60, Lv 1000 => ~12.56M.
 */
fun getScaledXpToNextLevel(level: Int): Long {
    val safe = max(1, level)
    return (50.0 * safe.toDouble().pow(1.8) + 10.0).roundToLong()
}

/**
 * Single economy multiplier curve used across Tiers 1-20.
 */
fun getEconomyScaleMultiplier(tier: Int): Double {
    val t = tier.coerceIn(1, ScaleConfig.MAX_TIER)
    return ((1.42.pow(t - 1) * 10000.0).roundToLong()) / 10000.0
}

fun getHeroBaseAttackAtLevel(level: Int, rebirthCount: Int = 0): Int {
    val base = 12 + max(0, level - 1) * 3
    val mult = 1.0 + max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100.0)
    return (base * mult).roundToInt()
}

fun getHeroBaseDefenseAtLevel(level: Int, rebirthCount: Int = 0): Int {
    val base = 8 + max(0, level - 1) * 2
    val mult = 1.0 + max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100.0)
    return (base * mult).roundToInt()
}

fun getHeroBaseMaxHpAtLevel(level: Int, rebirthCount: Int = 0): Int {
    val base = 100 + max(0, level - 1) * 15
    val mult = 1.0 + max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100.0)
    return (base * mult).roundToInt()
}

fun formatCompactNumber(value: Long): String {
    val safe = max(0L, value)
    return when {
        safe >= 1_000_000_000_000L -> "${formatOneDecimal(safe / 1_000_000_000_000.0)}T"
        safe >= 1_000_000_000L -> "${formatOneDecimal(safe / 1_000_000_000.0)}B"
        safe >= 1_000_000L -> "${formatOneDecimal(safe / 1_000_000.0)}M"
        safe >= 1_000L -> "${formatOneDecimal(safe / 1_000.0)}K"
        else -> safe.toString()
    }
}

fun formatCompactNumber(value: Int): String = formatCompactNumber(value.toLong())

private fun formatOneDecimal(num: Double): String {
    val rounded = ((num * 10.0).roundToLong()) / 10.0
    val str = String.format(java.util.Locale.US, "%.1f", rounded)
    return if (str.endsWith(".0")) str.dropLast(2) else str
}

fun formatRupiahScaled(amount: Long): String {
    val safe = max(0L, amount)
    if (safe >= 1_000_000_000L) {
        return "Rp ${formatCompactNumber(safe)}"
    }
    val nf = java.text.NumberFormat.getIntegerInstance(java.util.Locale("in", "ID"))
    return "Rp ${nf.format(safe)}"
}

fun formatCompactRupiahScaled(amount: Long): String {
    val safe = max(0L, amount)
    if (safe >= 1_000_000_000L) {
        return "Rp ${formatCompactNumber(safe)}"
    }
    if (safe >= 1_000_000L) {
        val whole = safe / 1_000_000L
        val tenth = (safe % 1_000_000L) / 100_000L
        return if (tenth == 0L) "Rp ${whole}jt" else "Rp ${whole},${tenth}jt"
    }
    if (safe >= 1_000L) {
        return "Rp ${safe / 1_000L}rb"
    }
    return "Rp $safe"
}

fun deterministicScaleHash(input: String): Int {
    var h: UInt = 2166136261u
    for (ch in input) {
        h = h xor ch.code.toUInt()
        h *= 16777619u
    }
    val signed = h.toInt()
    return if (signed == Int.MIN_VALUE) Int.MAX_VALUE else abs(signed)
}

// ==================== ENERGY CRYSTALS & MAX ENERGY 500 ====================

fun getCrystalMaxEnergyGain(crystalTier: Int): Int {
    val t = crystalTier.coerceIn(1, 10)
    return (2.0 + ((t - 1) * 13.0) / 9.0).roundToInt()
}

fun getEnergyCrystalPrice(crystalTier: Int, totalUsed: Int = 0): Long {
    val t = crystalTier.coerceIn(1, 10)
    val base = (65_000.0 * 1.48.pow(t - 1)).roundToLong()
    val scalingMult = 1.0 + max(0, totalUsed) * 0.25
    return ((base * scalingMult) / 500.0).roundToLong() * 500L
}

fun getCrystalActivationCost(crystalTier: Int, totalUsed: Int): Long {
    val base = (5_000.0 * 1.4.pow(max(0, crystalTier - 1))).roundToLong()
    val mult = 1.0 + max(0, totalUsed) * 0.25
    return ((base * mult) / 500.0).roundToLong() * 500L
}

fun getEnergyCrystalItem(crystalTier: Int): ItemEntity {
    val t = crystalTier.coerceIn(1, 10)
    val roman = ROMAN_TIERS[t - 1]
    val gain = getCrystalMaxEnergyGain(t)
    val price = getEnergyCrystalPrice(t, 0)
    val rarity = when {
        t >= 9 -> ItemRarity.MYTHIC.name
        t >= 7 -> ItemRarity.LEGENDARY.name
        t >= 5 -> ItemRarity.EPIC.name
        t >= 3 -> ItemRarity.RARE.name
        else -> ItemRarity.UNCOMMON.name
    }
    return ItemEntity(
        id = "crys_energy_$t",
        name = "Kristal Energi $roman",
        type = "potion",
        price = price,
        power = gain,
        sellValue = (price * 0.5).roundToLong(),
        requiredLevel = max(1, (t - 1) * 100 + 1),
        effectType = "ENERGY_CRYSTAL",
        effectValue = gain,
        equipSlot = null,
        description = "Kristal energi murni tingkat $roman. Menambah kapasitas maksimal energi secara permanen (+$gain Max Energi, Maks 3/Tier).",
        rarity = rarity,
        setId = null,
        tier = t * 2,
        crystalTier = t
    )
}

val ENERGY_CRYSTAL_ITEMS: List<ItemEntity> = (1..10).map { getEnergyCrystalItem(it) }

fun getEnergyConsumableDailySurchargeFactor(usesToday: Int): Double {
    return 1.0 + max(0, usesToday) * (ScaleConfig.ENERGY_CONSUMABLE_SURCHARGE_PCT / 100.0)
}

data class MaxEnergyBreakdown(
    val base: Int,
    val fitness: Int,
    val bedroom: Int,
    val comfort: Int,
    val crystals: Int,
    val uncappedTotal: Int,
    val total: Int,
    val isMaxCapped: Boolean
)

fun getMaxEnergyBreakdown(
    player: PlayerEntity,
    bedroomLevel: Int,
    homeComfortBonusPct: Int,
    homeActive: Boolean
): MaxEnergyBreakdown {
    val fitness = max(0, player.fitnessLevel - 1) * ScaleConfig.FITNESS_ENERGY_PER_LEVEL
    val activeBedroomLv = if (homeActive) bedroomLevel else 0
    val luxuryBonus = if (homeActive) max(0, player.homeLuxuryLevel) * 8 else 0
    val bedroom = activeBedroomLv * ScaleConfig.BEDROOM_ENERGY_PER_LEVEL + luxuryBonus
    val comfort = if (homeActive) min(10, homeComfortBonusPct) * ScaleConfig.COMFORT_ENERGY_PER_PCT else 0
    val crystals = max(0, player.permanentCrystalMaxEnergy)
    val tierBonus = max(0, getHeroTier(player.heroLevel) - 1) * 3
    val uncappedTotal = ScaleConfig.BASE_MAX_ENERGY + fitness + bedroom + comfort + crystals + tierBonus
    val total = min(ScaleConfig.HARD_MAX_ENERGY_CAP, uncappedTotal)
    return MaxEnergyBreakdown(
        base = ScaleConfig.BASE_MAX_ENERGY,
        fitness = fitness + tierBonus,
        bedroom = bedroom,
        comfort = comfort,
        crystals = crystals,
        uncappedTotal = uncappedTotal,
        total = total,
        isMaxCapped = uncappedTotal >= ScaleConfig.HARD_MAX_ENERGY_CAP
    )
}

// ==================== PROCEDURAL ITEMS (TIER 1-20) ====================

private val BASE_WEAPON_WORDS = listOf("Pedang", "Tombak", "Kapak")
private val BASE_ARMOR_WORDS = listOf("Zirah", "Jubah", "Pelat")
private val BASE_ACC_WORDS = listOf("Cincin", "Jimat", "Kalung")

fun createProceduralGearId(
    slot: String,
    tier: Int,
    rarity: ItemRarity,
    affixIdx: Int = 0
): String = "proc_${slot}_t${tier}_${rarity.name}_$affixIdx"

private val PROC_GEAR_REGEX = Regex("^proc_(weapon|armor|accessory)_t(\\d+)_(COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC)_(\\d+)$")

fun resolveDynamicItem(id: String): ItemEntity? {
    if (id.startsWith("crys_energy_")) {
        val t = id.removePrefix("crys_energy_").toIntOrNull()
        if (t != null && t in 1..10) return getEnergyCrystalItem(t)
        return null
    }

    if (id.startsWith("pot_tier_heal_")) {
        val ct = (id.removePrefix("pot_tier_heal_").toIntOrNull() ?: 1).coerceIn(1, 10)
        val roman = ROMAN_TIERS[ct - 1]
        val pct = min(85, 25 + (ct - 1) * 6)
        val tierMult = getEconomyScaleMultiplier(ct * 2 - 1)
        val price = ((15_000.0 * tierMult) / 500.0).roundToLong() * 500L
        val rarity = when {
            ct >= 8 -> ItemRarity.LEGENDARY.name
            ct >= 5 -> ItemRarity.EPIC.name
            ct >= 3 -> ItemRarity.RARE.name
            else -> ItemRarity.UNCOMMON.name
        }
        return ItemEntity(
            id = id,
            name = "Ramuan Pulih $roman",
            type = "potion",
            price = price,
            power = pct,
            sellValue = (price * 0.5).roundToLong(),
            requiredLevel = max(1, (ct - 1) * 100 + 1),
            effectType = "HEAL_PCT_HP",
            effectValue = pct,
            equipSlot = null,
            description = "Ramuan alkimia kelas $roman yang memulihkan $pct% HP maksimal pahlawan seketika.",
            rarity = rarity,
            tier = ct * 2 - 1
        )
    }

    if (id.startsWith("pot_tier_stam_")) {
        val ct = (id.removePrefix("pot_tier_stam_").toIntOrNull() ?: 1).coerceIn(1, 10)
        val roman = ROMAN_TIERS[ct - 1]
        val gain = 30 + (ct - 1) * 12
        val tierMult = getEconomyScaleMultiplier(ct * 2 - 1)
        val price = ((18_000.0 * tierMult) / 500.0).roundToLong() * 500L
        val rarity = when {
            ct >= 8 -> ItemRarity.LEGENDARY.name
            ct >= 5 -> ItemRarity.EPIC.name
            ct >= 3 -> ItemRarity.RARE.name
            else -> ItemRarity.UNCOMMON.name
        }
        return ItemEntity(
            id = id,
            name = "Tonik Stamina $roman",
            type = "potion",
            price = price,
            power = gain,
            sellValue = (price * 0.5).roundToLong(),
            requiredLevel = max(1, (ct - 1) * 100 + 1),
            effectType = "RESTORE_ENERGY",
            effectValue = gain,
            equipSlot = null,
            description = "Ramuan penyegar tubuh kelas $roman untuk mengisi ulang +$gain energi petualangan.",
            rarity = rarity,
            tier = ct * 2 - 1
        )
    }

    if (id.startsWith("food_tier_meal_")) {
        val ct = (id.removePrefix("food_tier_meal_").toIntOrNull() ?: 1).coerceIn(1, 10)
        val roman = ROMAN_TIERS[ct - 1]
        val gain = 20 + (ct - 1) * 10
        val tierMult = getEconomyScaleMultiplier(ct * 2 - 1)
        val price = ((12_000.0 * tierMult) / 500.0).roundToLong() * 500L
        val rarity = when {
            ct >= 7 -> ItemRarity.RARE.name
            ct >= 4 -> ItemRarity.UNCOMMON.name
            else -> ItemRarity.COMMON.name
        }
        return ItemEntity(
            id = id,
            name = "Bekal Santapan $roman",
            type = "food",
            price = price,
            power = gain,
            sellValue = (price * 0.5).roundToLong(),
            requiredLevel = 1,
            effectType = "FOOD_ENERGY",
            effectValue = gain,
            equipSlot = null,
            description = "Bekal makanan padat gizi kelas $roman (+$gain Energi & +$gain HP) kapan saja.",
            rarity = rarity,
            tier = ct * 2 - 1
        )
    }

    if (id == "food_cooked_meal") {
        return ItemEntity(
            id = "food_cooked_meal",
            name = "Ransum Masakan Rumah",
            type = "food",
            price = 18_000L,
            power = 25,
            sellValue = 9_000L,
            requiredLevel = 1,
            effectType = "FOOD_ENERGY",
            effectValue = 25,
            equipSlot = null,
            description = "Masakan bergizi hasil olahan dapur Dunia Nyata (+25 Energi & +20 HP).",
            rarity = ItemRarity.UNCOMMON.name,
            tier = 1
        )
    }

    if (id.startsWith("mat_tier_")) {
        val t = (id.removePrefix("mat_tier_").toIntOrNull() ?: 9).coerceIn(1, 20)
        val meta = getTierMeta(t)
        val price = ((8_000.0 * getEconomyScaleMultiplier(t)) / 500.0).roundToLong() * 500L
        val rarity = when {
            t >= 17 -> ItemRarity.MYTHIC.name
            t >= 13 -> ItemRarity.EPIC.name
            else -> ItemRarity.RARE.name
        }
        return ItemEntity(
            id = id,
            name = "Esensi ${meta.materialPrefix}",
            type = "material",
            price = 0L,
            power = t * 5,
            sellValue = (price * 0.6).roundToLong(),
            requiredLevel = 1,
            effectType = "NONE",
            effectValue = 0,
            equipSlot = null,
            description = "Bahan tempa tingkat tinggi dari ${meta.regionTheme} (Tier $t).",
            rarity = rarity,
            tier = t
        )
    }

    if (id.startsWith("loot_tier_")) {
        val t = (id.removePrefix("loot_tier_").toIntOrNull() ?: 9).coerceIn(1, 20)
        val meta = getTierMeta(t)
        val value = ((28_000.0 * getEconomyScaleMultiplier(t)) / 500.0).roundToLong() * 500L
        val rarity = when {
            t >= 17 -> ItemRarity.MYTHIC.name
            t >= 13 -> ItemRarity.LEGENDARY.name
            else -> ItemRarity.RARE.name
        }
        return ItemEntity(
            id = id,
            name = "Relik ${meta.materialPrefix}",
            type = "loot",
            price = 0L,
            power = t * 8,
            sellValue = value,
            requiredLevel = 1,
            effectType = "NONE",
            effectValue = 0,
            equipSlot = null,
            description = "Relik langka berharga tinggi dari wilayah Tier $t.",
            rarity = rarity,
            tier = t
        )
    }

    val match = PROC_GEAR_REGEX.matchEntire(id) ?: return null
    val slot = match.groupValues[1]
    val tier = (match.groupValues[2].toIntOrNull() ?: 1).coerceIn(1, ScaleConfig.MAX_TIER)
    val rarity = ItemRarity.fromKey(match.groupValues[3])
    val affixIdx = (match.groupValues[4].toIntOrNull() ?: 0).coerceIn(0, AFFIX_LIST.lastIndex)
    val meta = getTierMeta(tier)
    val affix = AFFIX_LIST[affixIdx]
    val reqLevel = meta.minLevel

    val nounChoices = when (slot) {
        "weapon" -> BASE_WEAPON_WORDS
        "armor" -> BASE_ARMOR_WORDS
        else -> BASE_ACC_WORDS
    }
    val noun = nounChoices[(tier + affixIdx) % nounChoices.size]
    val name = if (affix.label.isNotBlank()) "$noun ${meta.materialPrefix} (${affix.label})" else "$noun ${meta.materialPrefix}"

    val baseGearPower = ((8 + (tier - 1) * 14) * rarity.mult * affix.powerMult).roundToInt()
    val econ = getEconomyScaleMultiplier(tier)
    val basePrice = when (slot) {
        "weapon" -> 42_000.0
        "armor" -> 38_000.0
        else -> 48_000.0
    }
    val price = ((basePrice * econ * rarity.mult * (if (affixIdx > 0) 1.12 else 1.0)) / 500.0).roundToLong() * 500L
    val sellValue = (price * 0.5).roundToLong()

    val effectType: String
    val effectValue: Int
    val descBonus: String
    when (slot) {
        "weapon" -> {
            effectType = "ATTACK"
            effectValue = baseGearPower
            descBonus = "+$effectValue Serangan • Set Tier $tier"
        }
        "armor" -> {
            effectType = "DEFENSE"
            effectValue = baseGearPower
            descBonus = "+$effectValue Pertahanan • Set Tier $tier"
        }
        else -> {
            val accMode = if (affix.bonusType != "NONE") affix.bonusType else listOf("ACC_LUCK", "ACC_MAX_HP", "ACC_LOOT")[tier % 3]
            effectType = accMode
            when (accMode) {
                "ACC_LUCK" -> {
                    effectValue = min(28, (4.0 + tier * 0.9 * rarity.mult * 0.65).roundToInt())
                    descBonus = "+$effectValue% Peluang Menang • Set Tier $tier"
                }
                "ACC_MAX_HP" -> {
                    effectValue = ((25 + tier * 35) * rarity.mult).roundToInt()
                    descBonus = "+$effectValue Max HP • Set Tier $tier"
                }
                else -> {
                    effectValue = min(45, (8.0 + tier * 1.4 * rarity.mult * 0.6).roundToInt())
                    descBonus = "+$effectValue% Peluang Jarahan • Set Tier $tier"
                }
            }
        }
    }

    return ItemEntity(
        id = id,
        name = name,
        type = slot,
        price = price,
        power = if (slot == "accessory") effectValue else baseGearPower,
        sellValue = sellValue,
        requiredLevel = reqLevel,
        effectType = effectType,
        effectValue = effectValue,
        equipSlot = slot,
        description = "$descBonus • Perlengkapan ${rarity.label} Tier $tier (Min. Lv $reqLevel).",
        rarity = rarity.name,
        setId = "tier_set_$tier",
        tier = tier,
        affix = affix.label.ifBlank { null }
    )
}

fun getTierShopStock(heroLevel: Int, day: Int): List<ItemEntity> {
    val tier = getHeroTier(heroLevel)
    val consumableTier = ceil(tier / 2.0).toInt().coerceIn(1, 10)
    val poolRarities = listOf(ItemRarity.COMMON, ItemRarity.UNCOMMON, ItemRarity.RARE, ItemRarity.EPIC)
    val items = mutableListOf<ItemEntity>()
    val slots = listOf("weapon", "armor", "accessory")

    slots.forEachIndexed { idx, slot ->
        val h = deterministicScaleHash("shop_${day}_${tier}_${slot}_$idx")
        val rarity = poolRarities[h % (if (tier >= 5) 4 else 3)]
        val affix = h % AFFIX_LIST.size
        resolveDynamicItem(createProceduralGearId(slot, tier, rarity, affix))?.let { items.add(it) }
    }

    val extraH = deterministicScaleHash("shop_extra_${day}_$tier")
    val extraRarity = if (extraH % 10 == 0) ItemRarity.LEGENDARY else ItemRarity.RARE
    val extraSlot = slots[extraH % slots.size]
    val extraGear = resolveDynamicItem(createProceduralGearId(extraSlot, tier, extraRarity, (extraH shr 2) % AFFIX_LIST.size))
    if (extraGear != null && items.none { it.id == extraGear.id }) {
        items.add(extraGear)
    }

    resolveDynamicItem("pot_tier_heal_$consumableTier")?.let { items.add(it) }
    resolveDynamicItem("pot_tier_stam_$consumableTier")?.let { items.add(it) }
    resolveDynamicItem("food_tier_meal_$consumableTier")?.let { items.add(it) }
    items.add(getEnergyCrystalItem(consumableTier))

    return items
}

// ==================== 20 REGIONS & DAILY SEEDED QUESTS ====================

fun createScaledRegions(baseRegions: List<RegionDefinition>): List<RegionDefinition> {
    val out = baseRegions.mapIndexed { idx, reg ->
        val tier = idx + 1
        val minLevel = (tier - 1) * ScaleConfig.LEVELS_PER_TIER + 1
        val maxLevel = tier * ScaleConfig.LEVELS_PER_TIER
        reg.copy(
            tier = tier,
            unlockLevel = minLevel,
            maxLevel = maxLevel,
            prevRegionId = if (idx > 0) baseRegions[idx - 1].id else null
        )
    }.toMutableList()

    val enemyCycle = listOf(EnemyType.BEAST, EnemyType.DRAGON, EnemyType.UNDEAD, EnemyType.GOLEM, EnemyType.GOBLIN)
    for (t in (baseRegions.size + 1)..ScaleConfig.MAX_TIER) {
        val meta = getTierMeta(t)
        val prevId = out.last().id
        val minLevel = meta.minLevel
        val maxLevel = meta.maxLevel
        val recMidLv = minLevel + 25
        val midPower = 20 + (recMidLv - 1) * 5
        val econ = getEconomyScaleMultiplier(t)
        val id = "reg_tier_$t"
        val matId = "mat_tier_$t"
        val lootId = "loot_tier_$t"
        val mainEnemy = enemyCycle[t % enemyCycle.size]
        val locs = listOf(
            RegionLocationDefinition("loc_t${t}_shrine", "Kuil ${meta.materialPrefix}", LocationEventType.SHRINE, "Altar kuno yang memancarkan energi ${meta.materialPrefix}.", 10),
            RegionLocationDefinition("loc_t${t}_cave", "Gua ${meta.regionTheme}", LocationEventType.CAVE, "Tambang tersembunyi kaya ${meta.materialPrefix}.", 12),
            RegionLocationDefinition("loc_t${t}_camp", "Pos Penjelajah T$t", LocationEventType.CAMP, "Kamp perintis untuk memulihkan tenaga.", 8),
            RegionLocationDefinition("loc_t${t}_ruin", "Gerbang ${meta.materialPrefix}", LocationEventType.RUIN, "Reruntuhan penjaga kuno Tier $t.", 14),
            RegionLocationDefinition("loc_t${t}_village", "Pos Pengawal $t", LocationEventType.VILLAGE, "Tempat penukaran kabar & reputasi Tier $t.", 8),
            RegionLocationDefinition("loc_t${t}_hidden", "Relung Rahasia ${meta.materialPrefix}", LocationEventType.HIDDEN, "Ruang terlarang berharta Tier $t.", 16, isHidden = true)
        )

        out.add(
            RegionDefinition(
                id = id,
                tier = t,
                name = meta.regionTheme,
                subtitle = "Wilayah Tier $t (Lv $minLevel–$maxLevel) bernuansa ${meta.materialPrefix}",
                unlockLevel = minLevel,
                maxLevel = maxLevel,
                prevRegionId = prevId,
                exploreEnergyCost = 12 + min(12, t / 2),
                enemyTypes = listOf(mainEnemy, enemyCycle[(t + 1) % enemyCycle.size]),
                materialIds = listOf(matId, if (t >= 10) "mat_shadow_dust" else "mat_rune_shard"),
                questIds = emptyList(),
                locations = locs,
                bossName = if (t == 20) "Takhta Keabadian: Kaisar Kosmos" else "Penguasa ${meta.regionTheme}",
                bossEnemyType = if (t == 20) EnemyType.DRAGON else mainEnemy,
                bossDifficulty = midPower + 45 + t * 6,
                bossXpReward = max(200L, (getScaledXpToNextLevel(maxLevel) * 0.25).roundToLong()),
                bossLootId = lootId,
                exploreBonusMoney = (60_000.0 * econ).roundToLong(),
                exploreBonusItemId = "crys_energy_${ceil(t / 2.0).toInt().coerceIn(1, 10)}"
            )
        )
    }

    return out
}

private data class ProcDiffTemplate(
    val diff: QuestDifficulty,
    val label: String,
    val levelOffset: Int,
    val powerOffset: Int,
    val energy: Int,
    val xpFrac: Double,
    val rareChance: Double
)

private val PROC_DIFFICULTIES = listOf(
    ProcDiffTemplate(QuestDifficulty.EASY, "Patroli", 3, 0, 14, 0.22, 0.06),
    ProcDiffTemplate(QuestDifficulty.EASY, "Pembersihan", 8, 2, 16, 0.28, 0.08),
    ProcDiffTemplate(QuestDifficulty.NORMAL, "Ekspedisi", 16, 10, 20, 0.36, 0.10),
    ProcDiffTemplate(QuestDifficulty.NORMAL, "Pengawalan", 24, 14, 22, 0.44, 0.12),
    ProcDiffTemplate(QuestDifficulty.HARD, "Penyerbuan", 34, 20, 26, 0.56, 0.15),
    ProcDiffTemplate(QuestDifficulty.ELITE, "Ujian Elit", 44, 26, 30, 0.72, 0.20)
)

fun generateRegionDailyQuests(
    region: RegionDefinition,
    day: Int,
    rebirthCount: Int = 0
): List<QuestDefinition> {
    val tier = region.tier
    val meta = getTierMeta(tier)
    val quests = mutableListOf<QuestDefinition>()
    val prefix = "proc_q_${region.id}_d${day}_r$rebirthCount"
    val slots = listOf("weapon", "armor", "accessory")

    PROC_DIFFICULTIES.forEachIndexed { i, template ->
        val h = deterministicScaleHash("${prefix}_$i")
        val recLevel = min(ScaleConfig.MAX_HERO_LEVEL, region.unlockLevel + template.levelOffset)
        val enemyType = region.enemyTypes.getOrElse(h % max(1, region.enemyTypes.size)) { EnemyType.BEAST }
        val expPower = 20 + (recLevel - 1) * 5
        val rarityPick = when (template.diff) {
            QuestDifficulty.ELITE -> ItemRarity.EPIC
            QuestDifficulty.HARD -> ItemRarity.RARE
            else -> ItemRarity.UNCOMMON
        }
        val rareGearId = createProceduralGearId(
            slots[h % slots.size],
            tier,
            rarityPick,
            (h shr 3) % AFFIX_LIST.size
        )

        quests.add(
            QuestDefinition(
                id = "${prefix}_$i",
                regionId = region.id,
                tier = tier,
                difficulty = template.diff,
                enemyType = enemyType,
                name = "${template.label} ${meta.materialPrefix} #${i + 1}",
                subtitle = "Misi harian Tier $tier di ${region.name} melawan ancaman ${enemyType.name.lowercase()}.",
                enemies = "Kawanan ${meta.materialPrefix} (${enemyType.name})",
                energyCost = template.energy,
                baseDifficulty = expPower + template.powerOffset,
                recommendedLevel = recLevel,
                xpReward = max(20L, (getScaledXpToNextLevel(recLevel) * template.xpFrac).roundToLong()),
                unlockLevel = region.unlockLevel,
                minWinDamage = 6 + tier * 4,
                maxWinDamage = 14 + tier * 7,
                minLossDamage = 20 + tier * 10,
                maxLossDamage = 32 + tier * 16,
                lootPool = region.materialIds + region.bossLootId,
                rareDropId = rareGearId,
                rareDropChance = template.rareChance,
                isDaily = (i == 2),
                dailyBonusMoney = (25_000.0 * getEconomyScaleMultiplier(tier)).roundToLong()
            )
        )
    }

    // Persistent Regional Boss
    val bossLevel = region.maxLevel
    val expBossPower = 20 + (bossLevel - 1) * 5
    quests.add(
        QuestDefinition(
            id = "quest_boss_t$tier",
            regionId = region.id,
            tier = tier,
            difficulty = QuestDifficulty.BOSS,
            enemyType = region.bossEnemyType,
            name = region.bossName,
            subtitle = if (tier == 20) {
                "Pertarungan pamungkas Level 1000 melawan Kaisar Kosmos di Takhta Keabadian!"
            } else {
                "Bos Wilayah Tier $tier yang menjaga gerbang menuju wilayah berikutnya."
            },
            enemies = region.bossName,
            energyCost = 30,
            baseDifficulty = expBossPower + 38,
            recommendedLevel = bossLevel,
            xpReward = max(250L, (getScaledXpToNextLevel(bossLevel) * 1.1).roundToLong()),
            unlockLevel = max(1, region.unlockLevel),
            bossTier = tier,
            minWinDamage = 14 + tier * 8,
            maxWinDamage = 26 + tier * 14,
            minLossDamage = 35 + tier * 16,
            maxLossDamage = 55 + tier * 24,
            lootPool = listOf(region.bossLootId) + region.materialIds,
            rareDropId = createProceduralGearId("weapon", tier, if (tier == 20) ItemRarity.MYTHIC else ItemRarity.LEGENDARY, 1),
            rareDropChance = 0.45
        )
    )

    return quests
}

fun resolveDynamicQuest(
    questId: String,
    regions: List<RegionDefinition>,
    day: Int,
    rebirthCount: Int = 0
): QuestDefinition? {
    if (questId.startsWith("quest_boss_t")) {
        val tier = questId.removePrefix("quest_boss_t").toIntOrNull() ?: return null
        val reg = regions.find { it.tier == tier } ?: return null
        return generateRegionDailyQuests(reg, day, rebirthCount).find { it.id == questId }
    }
    if (questId.startsWith("proc_q_")) {
        for (reg in regions) {
            if (questId.contains(reg.id)) {
                val found = generateRegionDailyQuests(reg, day, rebirthCount).find { it.id == questId }
                if (found != null) return found
            }
        }
    }
    return null
}

// ==================== CAREER RANK 1-50 & LATE-GAME JOBS & RECOVERY ====================

private val CAREER_TITLE_BRACKETS = listOf(
    "Magang",
    "Asisten Muda",
    "Staf Operasional",
    "Spesialis Senior",
    "Kepala Divisi",
    "Manajer Wilayah",
    "Direktur Muda",
    "Wakil Presiden",
    "Eksekutif Senior",
    "CEO Konglomerat"
)

data class CareerRankMeta(
    val rank: Int,
    val title: String,
    val daysNeededForNext: Int,
    val skillSumNeededForNext: Int,
    val minHeroTierForNext: Int,
    val minTotalMoneyEarnedForNext: Long,
    val minDaysPlayedForNext: Int,
    val payMultiplier: Double
)

fun getCareerRankMeta(rank: Int, maxTotalSkillLevel: Int = ScaleConfig.MAX_TOTAL_SKILL_LEVEL): CareerRankMeta {
    val safe = rank.coerceIn(1, ScaleConfig.MAX_CAREER_RANK)
    val bracketIdx = ((safe - 1) / 5).coerceIn(0, CAREER_TITLE_BRACKETS.lastIndex)
    val mult = ((1.0 + (safe - 1) * 0.14) * 100.0).roundToInt() / 100.0
    val maxSkillCap = max(4, maxTotalSkillLevel)
    val skillSumNeededForNext = when {
        safe >= ScaleConfig.MAX_CAREER_RANK -> maxSkillCap
        safe == ScaleConfig.MAX_CAREER_RANK - 1 -> maxSkillCap
        else -> min(
            maxSkillCap - 1,
            6 + (((safe - 1).toDouble() / (ScaleConfig.MAX_CAREER_RANK - 2).toDouble()) * (maxSkillCap - 6)).roundToInt()
        )
    }
    val cappedRank = min(49, safe)
    val minHeroTierForNext = if (safe < 25) {
        1
    } else {
        min(
            ScaleConfig.MAX_TIER,
            2 + (((cappedRank - 25).toDouble() / 24.0) * 13.0).roundToInt()
        )
    }
    val minDaysPlayedForNext = if (safe < 20) 0 else 20 + (safe - 20) * 2
    val minTotalMoneyEarnedForNext = if (safe < 20) {
        0L
    } else {
        ((500_000.0 * 100.0.pow((cappedRank - 20).toDouble() / 29.0)) / 100_000.0).roundToLong() * 100_000L
    }
    return CareerRankMeta(
        rank = safe,
        title = "${CAREER_TITLE_BRACKETS[bracketIdx]} (Peringkat $safe)",
        daysNeededForNext = safe * 2,
        skillSumNeededForNext = skillSumNeededForNext,
        minHeroTierForNext = minHeroTierForNext,
        minTotalMoneyEarnedForNext = minTotalMoneyEarnedForNext,
        minDaysPlayedForNext = minDaysPlayedForNext,
        payMultiplier = mult
    )
}

val EXPANDED_JOBS = listOf(
    JobDefinition("job_deliv_bike", "Kurir Sepeda Kota", "Kirim dokumen kilat antar distrik", 24, 90_000L, unlockDay = 2, category = "Pengiriman", minCareerRank = 2),
    JobDefinition("job_deliv_van", "Supir Kargo Logistik", "Distribusi barang niaga antar kota", 38, 240_000L, unlockDay = 5, category = "Pengiriman", minCareerRank = 8),
    JobDefinition("job_deliv_fleet", "Manajer Armada Ekspedisi", "Atur rute logistik lintas provinsi", 48, 620_000L, unlockDay = 8, category = "Pengiriman", minCareerRank = 20),

    JobDefinition("job_cafe_pastry", "Pembuat Roti Artisan", "Panggang croissant & roti pagi", 26, 110_000L, unlockDay = 3, requiredSkillId = SkillId.COOKING, requiredSkillLevel = 2, category = "Kafe", minCareerRank = 4),
    JobDefinition("job_cafe_roaster", "Roaster Biji Kopi", "Sertifikasi sangrai kopi premium", 34, 290_000L, unlockDay = 6, requiredSkillId = SkillId.COOKING, requiredSkillLevel = 4, category = "Kafe", minCareerRank = 12),
    JobDefinition("job_cafe_owner", "Konsultan Menu Resto", "Rancang menu bintang lima untuk jaringan kafe", 44, 740_000L, unlockDay = 10, requiredSkillId = SkillId.COOKING, requiredSkillLevel = 8, category = "Kafe", minCareerRank = 25),

    JobDefinition("job_design_ui", "Desainer Antarmuka Web", "Rancang tampilan aplikasi modern", 30, 185_000L, unlockDay = 4, requiredSkillId = SkillId.CRAFTING, requiredSkillLevel = 3, category = "Desain", minCareerRank = 6),
    JobDefinition("job_design_brand", "Direktur Seni Kreatif", "Pimpin proyek identitas merek besar", 42, 490_000L, unlockDay = 7, requiredSkillId = SkillId.CRAFTING, requiredSkillLevel = 6, category = "Desain", minCareerRank = 16),
    JobDefinition("job_design_studio", "Arsitek Konsep Studio", "Karya visual flagship bernilai tinggi", 52, 1_150_000L, unlockDay = 12, requiredSkillId = SkillId.CRAFTING, requiredSkillLevel = 10, category = "Desain", minCareerRank = 30),

    JobDefinition("job_teach_bootcamp", "Instruktur Kelas Keahlian", "Ajarkan kelas karier intensif", 32, 220_000L, unlockDay = 4, category = "Pendidikan", minCareerRank = 7),
    JobDefinition("job_teach_lecturer", "Dosen Tamu Industri", "Kuliah umum manajemen dan teknologi", 40, 560_000L, unlockDay = 8, requiredSkillId = SkillId.NEGOTIATION, requiredSkillLevel = 5, category = "Pendidikan", minCareerRank = 18),
    JobDefinition("job_teach_dean", "Kurator Akademi Nasional", "Penyusun kurikulum sertifikasi eksekutif", 50, 1_350_000L, unlockDay = 14, category = "Pendidikan", minCareerRank = 34),

    JobDefinition("job_trade_broker", "Pialang Komoditas", "Pantau bursa barang dan mata uang", 36, 380_000L, unlockDay = 6, requiredSkillId = SkillId.NEGOTIATION, requiredSkillLevel = 4, category = "Perdagangan", minCareerRank = 14),
    JobDefinition("job_trade_fund", "Manajer Portofolio Aset", "Kelola investasi lintas sektor besar", 54, 1_750_000L, unlockDay = 12, requiredSkillId = SkillId.NEGOTIATION, requiredSkillLevel = 9, category = "Perdagangan", minCareerRank = 38),

    JobDefinition("job_mgmt_director", "Direktur Operasional", "Optimalkan rantai pasok dan tim skala besar", 50, 1_450_000L, unlockDay = 10, category = "Manajemen", minCareerRank = 32),
    JobDefinition("job_mgmt_exec", "Eksekutif Puncak Korporat", "Ambil keputusan strategis tingkat konglomerat", 60, 2_800_000L, unlockDay = 16, category = "Manajemen", minCareerRank = 45)
)

val EXPANDED_RECOVERY_ACTIONS = listOf(
    RecoveryActionDefinition("SNACK", "Jajan Ringan", "Kopi susu & roti cepat saji", 12_000L, 22, 10, kind = "FOOD"),
    RecoveryActionDefinition("HOME_MEAL", "Masakan Rumahan", "Makan hangat bergizi seimbang", 28_000L, 45, 25, kind = "FOOD"),
    RecoveryActionDefinition("RESTAURANT", "Restoran Bintang", "Hidangan spesial pemulih stamina penuh", 75_000L, 85, 55, kind = "FOOD", minLevel = 25),
    RecoveryActionDefinition("HOTEL", "Menginap di Hotel", "Kamar nyaman tanpa gangguan", 140_000L, 140, 9999, kind = "REST", minLevel = 50),
    RecoveryActionDefinition("SPA", "Spa & Terapi Mewah", "Pemulihan total energi & kebugaran", 260_000L, 240, 9999, kind = "REST", minLevel = 100),
    RecoveryActionDefinition("NAP", "Tidur Siang Singkat", "Istirahat gratis pulihkan sebagian tenaga", 0L, 28, 45, kind = "REST"),
    RecoveryActionDefinition("SLEEP", "Tidur Nyenyak Malam", "Pulihkan lebih banyak tenaga & luka", 0L, 55, 120, kind = "REST"),
    RecoveryActionDefinition("WEEKEND_RETREAT", "Retret Pegunungan", "Liburan relaksasi pemulih besar", 110_000L, 180, 9999, kind = "REST", minLevel = 50)
)
