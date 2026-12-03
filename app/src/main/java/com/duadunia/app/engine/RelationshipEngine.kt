package com.duadunia.app.engine

import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.PartnerMood
import com.duadunia.app.config.RelationshipCatalog
import com.duadunia.app.config.RelationshipConfig
import com.duadunia.app.config.RelationshipRole
import com.duadunia.app.config.RelationshipStage
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class RelationshipProgressState(
    val characterId: String,
    val affection: Int = 0,
    val isPartner: Boolean = false,
    val mood: PartnerMood = PartnerMood.NEUTRAL,
    val chapterUnlocked: Int = 0,
    val lastMetDay: Int = 0,
    val lastDateDay: Int = 0,
    val lastAttentionDay: Int = 0,
    val lowAffectionDays: Int = 0,
    val giftsGiven: Int = 0,
    val datesCompleted: Int = 0,
    val livesInHome: Boolean = false,
    val assignedBusinessId: BusinessId? = null
)

data class RelationshipConflictState(
    val id: String,
    val type: String, // "JEALOUSY" or "CLASH"
    val primaryCharId: String,
    val secondaryCharId: String? = null,
    val title: String,
    val description: String,
    val createdDay: Int
)

data class RelationshipSceneCard(
    val id: String,
    val characterId: String,
    val characterName: String,
    val avatarEmoji: String,
    val kind: String,
    val title: String,
    val text: String,
    val day: Int
)

data class RelationshipBenefitsSummary(
    val partnerCount: Int,
    val maxPartners: Int,
    val synergyPairCount: Int,
    val clashPairCount: Int,
    val hpRecoveryBonusPct: Int,
    val sellPriceBonusPct: Int,
    val defenseBonus: Int,
    val xpBonusPct: Int,
    val mealWinBonusPct: Int,
    val mealHpBuffBonus: Int,
    val homeLivingCount: Int,
    val homeLivingHpBonus: Int,
    val homeLivingEnergyBonus: Int,
    val businessBonusByBizId: Map<BusinessId, Int>
)

data class DailyRelationshipTick(
    val relationshipsJson: String,
    val pendingRelConflictJson: String,
    val logs: List<Pair<String, String>>,
    val unlockToasts: List<String>
)

// ==================== JSON CODECS ====================

fun parseRelationshipsMap(rawJson: String): Map<String, RelationshipProgressState> {
    val parsed = mutableMapOf<String, RelationshipProgressState>()
    runCatching {
        val root = JSONObject(rawJson.ifBlank { "{}" })
        for (char in RelationshipCatalog.CHARACTERS) {
            val obj = root.optJSONObject(char.id)
            if (obj != null) {
                val moodStr = obj.optString("mood", PartnerMood.NEUTRAL.name)
                val mood = PartnerMood.entries.find { it.name == moodStr } ?: PartnerMood.NEUTRAL
                val bizStr = obj.optString("assignedBusinessId", "").ifBlank { null }
                val bizId = bizStr?.let { BusinessId.fromKey(it) ?: BusinessId.entries.find { b -> b.name == it } }
                parsed[char.id] = RelationshipProgressState(
                    characterId = char.id,
                    affection = obj.optInt("affection", 0).coerceIn(0, RelationshipConfig.MAX_AFFECTION),
                    isPartner = obj.optBoolean("isPartner", false),
                    mood = mood,
                    chapterUnlocked = obj.optInt("chapterUnlocked", 0).coerceIn(0, 5),
                    lastMetDay = obj.optInt("lastMetDay", 0).coerceAtLeast(0),
                    lastDateDay = obj.optInt("lastDateDay", 0).coerceAtLeast(0),
                    lastAttentionDay = obj.optInt("lastAttentionDay", 0).coerceAtLeast(0),
                    lowAffectionDays = obj.optInt("lowAffectionDays", 0).coerceAtLeast(0),
                    giftsGiven = obj.optInt("giftsGiven", 0).coerceAtLeast(0),
                    datesCompleted = obj.optInt("datesCompleted", 0).coerceAtLeast(0),
                    livesInHome = obj.optBoolean("livesInHome", false),
                    assignedBusinessId = bizId
                )
            } else {
                parsed[char.id] = RelationshipProgressState(characterId = char.id)
            }
        }
    }
    if (parsed.isEmpty()) {
        RelationshipCatalog.CHARACTERS.forEach { char ->
            parsed[char.id] = RelationshipProgressState(characterId = char.id)
        }
    }
    return parsed
}

fun encodeRelationshipsMap(map: Map<String, RelationshipProgressState>): String {
    val root = JSONObject()
    map.forEach { (id, r) ->
        val obj = JSONObject()
            .put("characterId", id)
            .put("affection", r.affection.coerceIn(0, RelationshipConfig.MAX_AFFECTION))
            .put("isPartner", r.isPartner)
            .put("mood", r.mood.name)
            .put("chapterUnlocked", r.chapterUnlocked.coerceIn(0, 5))
            .put("lastMetDay", r.lastMetDay)
            .put("lastDateDay", r.lastDateDay)
            .put("lastAttentionDay", r.lastAttentionDay)
            .put("lowAffectionDays", r.lowAffectionDays)
            .put("giftsGiven", r.giftsGiven)
            .put("datesCompleted", r.datesCompleted)
            .put("livesInHome", r.livesInHome)
            .put("assignedBusinessId", r.assignedBusinessId?.key ?: JSONObject.NULL)
        root.put(id, obj)
    }
    return root.toString()
}

fun parseRelConflict(rawJson: String): RelationshipConflictState? {
    if (rawJson.isBlank()) return null
    return runCatching {
        val obj = JSONObject(rawJson)
        val id = obj.optString("id", "")
        val primary = obj.optString("primaryCharId", "")
        if (id.isBlank() || primary.isBlank()) return null
        val sec = obj.optString("secondaryCharId", "").ifBlank { null }
        RelationshipConflictState(
            id = id,
            type = obj.optString("type", "JEALOUSY"),
            primaryCharId = primary,
            secondaryCharId = sec,
            title = obj.optString("title", ""),
            description = obj.optString("description", ""),
            createdDay = obj.optInt("createdDay", 1).coerceAtLeast(1)
        )
    }.getOrNull()
}

fun encodeRelConflict(conflict: RelationshipConflictState?): String {
    if (conflict == null) return ""
    return JSONObject()
        .put("id", conflict.id)
        .put("type", conflict.type)
        .put("primaryCharId", conflict.primaryCharId)
        .put("secondaryCharId", conflict.secondaryCharId ?: JSONObject.NULL)
        .put("title", conflict.title)
        .put("description", conflict.description)
        .put("createdDay", conflict.createdDay)
        .toString()
}

fun parseRelScene(rawJson: String): RelationshipSceneCard? {
    if (rawJson.isBlank()) return null
    return runCatching {
        val obj = JSONObject(rawJson)
        val id = obj.optString("id", "")
        val charId = obj.optString("characterId", "")
        if (id.isBlank() || charId.isBlank()) return null
        RelationshipSceneCard(
            id = id,
            characterId = charId,
            characterName = obj.optString("characterName", ""),
            avatarEmoji = obj.optString("avatarEmoji", "💬"),
            kind = obj.optString("kind", "CHAT"),
            title = obj.optString("title", ""),
            text = obj.optString("text", ""),
            day = obj.optInt("day", 1).coerceAtLeast(1)
        )
    }.getOrNull()
}

fun encodeRelScene(scene: RelationshipSceneCard?): String {
    if (scene == null) return ""
    return JSONObject()
        .put("id", scene.id)
        .put("characterId", scene.characterId)
        .put("characterName", scene.characterName)
        .put("avatarEmoji", scene.avatarEmoji)
        .put("kind", scene.kind)
        .put("title", scene.title)
        .put("text", scene.text)
        .put("day", scene.day)
        .toString()
}

// ==================== HARMONY & TIER-SCALED BENEFITS ====================

private data class PartnerHarmonyStats(
    val synergyPairCount: Int,
    val clashPairCount: Int,
    val synergyMultiplier: Double
)

private fun computePartnerHarmonyStats(partners: List<RelationshipProgressState>): PartnerHarmonyStats {
    var synergyPairs = 0
    var clashPairs = 0
    val ids = partners.map { it.characterId }
    for (i in ids.indices) {
        val charA = RelationshipCatalog.CHARACTER_MAP[ids[i]] ?: continue
        for (j in (i + 1) until ids.size) {
            val idB = ids[j]
            if (charA.synergizesWith.contains(idB)) synergyPairs += 1
            if (charA.clashesWith.contains(idB)) clashPairs += 1
        }
    }
    val mult = 1.0 + min(0.30, synergyPairs * 0.12)
    return PartnerHarmonyStats(synergyPairs, clashPairs, mult)
}

fun GameEngine.getRelationshipBenefits(player: PlayerEntity): RelationshipBenefitsSummary {
    val rels = parseRelationshipsMap(player.relationshipsJson)
    val partners = rels.values.filter { it.isPartner && RelationshipCatalog.CHARACTER_MAP.containsKey(it.characterId) }
    val tier = getHeroTier(player.heroLevel)
    val harmony = computePartnerHarmonyStats(partners)

    var healerScore = 0.0
    var merchantScore = 0.0
    var knightScore = 0.0
    var mageScore = 0.0
    var cookScore = 0.0
    var homeLivingCount = 0
    val bizBonuses = mutableMapOf<BusinessId, Int>()

    val home = getHomeState(player)
    val homeActive = home.tier != null && !home.upkeepUnpaid
    val ownedBizIds = getOwnedBusinesses(player).map { it.id }.toSet()

    for (p in partners) {
        val def = RelationshipCatalog.CHARACTER_MAP[p.characterId] ?: continue
        val moodFactor = when (p.mood) {
            PartnerMood.HAPPY -> 1.0
            PartnerMood.NEUTRAL -> 0.85
            PartnerMood.UPSET -> 0.25
        }
        val affectionFactor = 0.65 + (p.affection.coerceIn(0, 100) / 100.0) * 0.35
        val effWeight = moodFactor * affectionFactor * harmony.synergyMultiplier

        when (def.role) {
            RelationshipRole.HEALER -> healerScore += effWeight
            RelationshipRole.MERCHANT -> merchantScore += effWeight
            RelationshipRole.KNIGHT -> knightScore += effWeight
            RelationshipRole.MAGE -> mageScore += effWeight
            RelationshipRole.COOK -> cookScore += effWeight
        }

        if (homeActive && p.livesInHome) {
            homeLivingCount += 1
        }
        val bizId = p.assignedBusinessId
        if (bizId != null && ownedBizIds.contains(bizId)) {
            val existing = bizBonuses[bizId] ?: 0
            val addPct = (RelationshipConfig.BUSINESS_HELPER_INCOME_PCT * moodFactor).roundToInt()
            bizBonuses[bizId] = min(RelationshipConfig.BUSINESS_HELPER_PCT_CAP, existing + addPct)
        }
    }

    val tierFactor = 1.0 + (tier - 1) * 0.12

    val hpRecoveryBonusPct = min(
        RelationshipConfig.HEALER_HP_RECOVERY_PCT_CAP,
        (healerScore * 12.0 * (1.0 + (tier - 1) * 0.06)).roundToInt()
    )
    val sellPriceBonusPct = min(
        RelationshipConfig.MERCHANT_SELL_PCT_CAP,
        (merchantScore * 7.0 * (1.0 + (tier - 1) * 0.05)).roundToInt()
    )
    val defenseBonus = min(
        RelationshipConfig.KNIGHT_DEFENSE_CAP,
        (knightScore * (8.0 + tier * 9.0) * tierFactor * 0.45).roundToInt()
    )
    val xpBonusPct = min(
        RelationshipConfig.MAGE_XP_PCT_CAP,
        (mageScore * 8.0 * (1.0 + (tier - 1) * 0.05)).roundToInt()
    )
    val mealWinBonusPct = min(
        RelationshipConfig.COOK_MEAL_WIN_PCT_CAP,
        (cookScore * 4.0 * (1.0 + (tier - 1) * 0.04)).roundToInt()
    )
    val mealHpBuffBonus = min(
        RelationshipConfig.COOK_MEAL_HP_BUFF_CAP,
        (cookScore * (6.0 + tier * 1.1)).roundToInt()
    )

    val homeLivingHpBonus = min(
        RelationshipConfig.HOME_LIVING_BONUS_CAP,
        homeLivingCount * RelationshipConfig.HOME_LIVING_HP_PER_PARTNER
    )
    val homeLivingEnergyBonus = min(
        RelationshipConfig.HOME_LIVING_BONUS_CAP,
        homeLivingCount * RelationshipConfig.HOME_LIVING_ENERGY_PER_PARTNER
    )

    return RelationshipBenefitsSummary(
        partnerCount = partners.size,
        maxPartners = RelationshipConfig.MAX_PARTNERS,
        synergyPairCount = harmony.synergyPairCount,
        clashPairCount = harmony.clashPairCount,
        hpRecoveryBonusPct = hpRecoveryBonusPct,
        sellPriceBonusPct = sellPriceBonusPct,
        defenseBonus = defenseBonus,
        xpBonusPct = xpBonusPct,
        mealWinBonusPct = mealWinBonusPct,
        mealHpBuffBonus = mealHpBuffBonus,
        homeLivingCount = homeLivingCount,
        homeLivingHpBonus = homeLivingHpBonus,
        homeLivingEnergyBonus = homeLivingEnergyBonus,
        businessBonusByBizId = bizBonuses
    )
}

// ==================== RELATIONSHIP ACTIONS ====================

fun GameEngine.interactRelationshipChat(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    characterId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId] ?: RelationshipProgressState(characterId)
    if (entry.lastMetDay >= player.day) {
        return EngineMutation(
            false,
            "Kamu sudah bertemu ${char.name} hari ini. Kembali lagi besok!",
            player,
            inventory,
            emptyList()
        )
    }
    if (player.energy < RelationshipConfig.CHAT_ENERGY_COST) {
        return EngineMutation(
            false,
            "Energi tidak cukup! Butuh ${RelationshipConfig.CHAT_ENERGY_COST} energi untuk mengobrol.",
            player,
            inventory,
            emptyList()
        )
    }

    val moodMod = when (entry.mood) {
        PartnerMood.HAPPY -> 1
        PartnerMood.UPSET -> -2
        PartnerMood.NEUTRAL -> 0
    }
    val gain = max(3, RelationshipConfig.CHAT_AFFECTION_GAIN + moodMod)
    val nextAff = min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain)
    val nextMood = when {
        entry.mood == PartnerMood.UPSET -> PartnerMood.NEUTRAL
        nextAff >= 40 || entry.mood == PartnerMood.HAPPY -> PartnerMood.HAPPY
        else -> PartnerMood.NEUTRAL
    }

    val nextEntry = entry.copy(
        affection = nextAff,
        mood = nextMood,
        lastMetDay = player.day,
        lastAttentionDay = player.day,
        lowAffectionDays = if (nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) 0 else entry.lowAffectionDays
    )
    rels[char.id] = nextEntry

    val stage = RelationshipCatalog.stageFor(nextAff, nextEntry.isPartner)
    val greeting = char.greetings[stage] ?: char.greetings[RelationshipStage.STRANGER].orEmpty()
    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "CHAT",
        title = "Obrolan dengan ${char.name} (${stage.labelId})",
        text = "\"$greeting\" (+$gain Afeksi)",
        day = player.day
    )

    val baseNext = player.copy(
        energy = max(0, player.energy - RelationshipConfig.CHAT_ENERGY_COST),
        relationshipsJson = encodeRelationshipsMap(rels),
        lastRelSceneJson = encodeRelScene(scene)
    )
    val msg = "Mengobrol dengan ${char.name}: +$gain Afeksi ($nextAff/100, ${nextMood.labelId})."
    val streakRes = applyDailyActionStreak(baseNext)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf(char.world to msg) + streakRes.logs + goalRes.logs,
        unlockToasts = streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.giveRelationshipGift(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    characterId: String,
    itemId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val item = resolveItemById(itemId, itemsById)
    val qty = inventory[itemId] ?: 0
    if (item == null || qty <= 0) {
        return EngineMutation(false, "Hadiah tidak ada di inventori.", player, inventory, emptyList())
    }
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId] ?: RelationshipProgressState(characterId)
    if (entry.lastMetDay >= player.day) {
        return EngineMutation(false, "Kamu sudah bertemu ${char.name} hari ini.", player, inventory, emptyList())
    }
    if (player.energy < RelationshipConfig.GIFT_ENERGY_COST) {
        return EngineMutation(
            false,
            "Energi tidak cukup! Butuh ${RelationshipConfig.GIFT_ENERGY_COST} energi.",
            player,
            inventory,
            emptyList()
        )
    }

    val isLiked = char.likedGiftTypes.contains(item.type)
    val isDisliked = char.dislikedGiftTypes.contains(item.type)

    if (isDisliked) {
        val nextAff = max(0, entry.affection + RelationshipConfig.GIFT_DISLIKED_AFFECTION)
        val nextEntry = entry.copy(
            affection = nextAff,
            mood = if (entry.isPartner) PartnerMood.UPSET else PartnerMood.NEUTRAL,
            lastMetDay = player.day,
            lastAttentionDay = player.day
        )
        rels[char.id] = nextEntry
        val scene = RelationshipSceneCard(
            id = "rel_scene_${System.currentTimeMillis()}",
            characterId = char.id,
            characterName = char.name,
            avatarEmoji = char.avatarEmoji,
            kind = "GIFT",
            title = "${char.name} Menolak dengan Sopan",
            text = "\"Maaf ya, ${item.name} kurang sesuai dengan seleraku. Simpan saja untuk kebutuhanmu sendiri!\" (Barang dikembalikan ke tasmu)",
            day = player.day
        )
        val msg = "${char.name} menolak sopan ${item.name} karena kurang menyukainya (${RelationshipConfig.GIFT_DISLIKED_AFFECTION} Afeksi)."
        val nextPlayer = player.copy(
            energy = max(0, player.energy - RelationshipConfig.GIFT_ENERGY_COST),
            relationshipsJson = encodeRelationshipsMap(rels),
            lastRelSceneJson = encodeRelScene(scene)
        )
        return EngineMutation(
            ok = true,
            message = msg,
            player = nextPlayer,
            updatedInventory = inventory,
            logs = listOf(char.world to msg)
        )
    }

    val gain = if (isLiked) RelationshipConfig.GIFT_LIKED_AFFECTION else RelationshipConfig.GIFT_NEUTRAL_AFFECTION
    val nextAff = min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain)
    val nextMood = when {
        isLiked -> PartnerMood.HAPPY
        entry.mood == PartnerMood.UPSET -> PartnerMood.NEUTRAL
        else -> PartnerMood.HAPPY
    }
    val nextInv = inventory.toMutableMap()
    if (qty <= 1) nextInv.remove(itemId) else nextInv[itemId] = qty - 1
    val remainingQty = nextInv[itemId] ?: 0

    val nextEntry = entry.copy(
        affection = nextAff,
        mood = nextMood,
        giftsGiven = entry.giftsGiven + 1,
        lastMetDay = player.day,
        lastAttentionDay = player.day,
        lowAffectionDays = if (nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) 0 else entry.lowAffectionDays
    )
    rels[char.id] = nextEntry

    val reaction = if (isLiked) {
        "\"Wah, aku suka sekali ${item.name}! Kamu benar-benar perhatian!\" (+$gain Afeksi)"
    } else {
        "\"Terima kasih untuk ${item.name}! Ini sangat berguna.\" (+$gain Afeksi)"
    }
    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "GIFT",
        title = "Hadiah untuk ${char.name}",
        text = reaction,
        day = player.day
    )

    val baseNext = player.copy(
        energy = max(0, player.energy - RelationshipConfig.GIFT_ENERGY_COST),
        weaponId = if (player.weaponId == itemId && remainingQty <= 0) null else player.weaponId,
        armorId = if (player.armorId == itemId && remainingQty <= 0) null else player.armorId,
        accessoryId = if (player.accessoryId == itemId && remainingQty <= 0) null else player.accessoryId,
        relationshipsJson = encodeRelationshipsMap(rels),
        lastRelSceneJson = encodeRelScene(scene)
    )
    val msg = if (isLiked) {
        "${char.name} sangat menyukai hadiah ${item.name}! (+$gain Afeksi)"
    } else {
        "Memberi ${item.name} kepada ${char.name} (+$gain Afeksi)."
    }
    val streakRes = applyDailyActionStreak(baseNext)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf(char.world to msg) + streakRes.logs + goalRes.logs,
        unlockToasts = streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.goOnRelationshipDate(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    characterId: String,
    dateId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
    val dateDef = RelationshipCatalog.DATE_MAP[dateId]
    if (char == null || dateDef == null) {
        return EngineMutation(false, "Aktivitas kencan atau karakter tidak ditemukan.", player, inventory, emptyList())
    }
    val todayDates = if (player.dateDay == player.day) player.datesTodayCount else 0
    if (todayDates >= RelationshipConfig.MAX_DATES_PER_DAY) {
        return EngineMutation(
            false,
            "Batas kencan harian (${RelationshipConfig.MAX_DATES_PER_DAY}x/hari) sudah tercapai.",
            player,
            inventory,
            emptyList()
        )
    }
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId] ?: RelationshipProgressState(characterId)
    if (entry.lastDateDay >= player.day) {
        return EngineMutation(false, "Kamu sudah berkencan dengan ${char.name} hari ini.", player, inventory, emptyList())
    }
    if (player.energy < dateDef.energyCost) {
        return EngineMutation(false, "Energi tidak cukup! Butuh ${dateDef.energyCost} energi.", player, inventory, emptyList())
    }
    if (player.money < dateDef.moneyCost) {
        return EngineMutation(
            false,
            "Uang tidak cukup! Butuh ${formatRupiah(dateDef.moneyCost)} untuk ${dateDef.name}.",
            player,
            inventory,
            emptyList()
        )
    }

    val isDislikedDate = char.dislikedDateIds.contains(dateId)
    if (isDislikedDate && entry.affection < 30) {
        return EngineMutation(
            false,
            "${char.name} kurang nyaman dengan ajakan ${dateDef.name} saat ini (coba aktivitas kesukaannya).",
            player,
            inventory,
            emptyList()
        )
    }

    val isLikedDate = char.likedDateIds.contains(dateId)
    val gain = when {
        isLikedDate -> dateDef.baseAffection + dateDef.likedBonusAffection
        isDislikedDate -> max(4, dateDef.baseAffection - 4)
        else -> dateDef.baseAffection
    }
    val nextAff = min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain)
    val nextMood = if (isDislikedDate && entry.mood == PartnerMood.UPSET) PartnerMood.NEUTRAL else PartnerMood.HAPPY
    val nextEntry = entry.copy(
        affection = nextAff,
        mood = nextMood,
        datesCompleted = entry.datesCompleted + 1,
        lastDateDay = player.day,
        lastAttentionDay = player.day,
        lowAffectionDays = if (nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) 0 else entry.lowAffectionDays
    )
    rels[char.id] = nextEntry

    val closingNote = if (isLikedDate) {
        "${char.name} terlihat sangat menikmati momen ini!"
    } else {
        "Kalian menikmati waktu santai yang berkesan."
    }
    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "DATE",
        title = "${dateDef.icon} Kencan ${dateDef.name} bersama ${char.name}",
        text = "${dateDef.sceneTemplate} $closingNote (+$gain Afeksi)",
        day = player.day
    )

    val baseNext = player.copy(
        energy = max(0, player.energy - dateDef.energyCost),
        money = player.money - dateDef.moneyCost,
        dateDay = player.day,
        datesTodayCount = todayDates + 1,
        relationshipsJson = encodeRelationshipsMap(rels),
        lastRelSceneJson = encodeRelScene(scene)
    )
    val msg = "Kencan ${dateDef.name} dengan ${char.name}: +$gain Afeksi (-${formatRupiah(dateDef.moneyCost)}, -${dateDef.energyCost} Energi)."
    val streakRes = applyDailyActionStreak(baseNext)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf(char.world to msg) + streakRes.logs + goalRes.logs,
        unlockToasts = streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.helpRelationshipQuest(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    characterId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId] ?: RelationshipProgressState(characterId)
    if (entry.chapterUnlocked >= char.chapters.size) {
        return EngineMutation(false, "Semua 5 bab kisah pribadi ${char.name} telah selesai!", player, inventory, emptyList())
    }
    if (entry.lastMetDay >= player.day) {
        return EngineMutation(false, "Kamu sudah berinteraksi dengan ${char.name} hari ini.", player, inventory, emptyList())
    }

    val nextChapter = char.chapters[entry.chapterUnlocked]
    val needAff = RelationshipCatalog.minAffectionForStage(nextChapter.requiredStage)
    val meetsStage = if (nextChapter.requiredStage == RelationshipStage.PARTNER) {
        entry.isPartner || entry.affection >= needAff
    } else {
        entry.affection >= needAff
    }
    if (!meetsStage) {
        return EngineMutation(
            false,
            "Bab ${nextChapter.chapter} (${nextChapter.title}) butuh tahap ${nextChapter.requiredStage.labelId} ($needAff Afeksi).",
            player,
            inventory,
            emptyList()
        )
    }
    if (player.energy < nextChapter.questEnergyCost) {
        return EngineMutation(
            false,
            "Energi tidak cukup! Butuh ${nextChapter.questEnergyCost} energi untuk membantu ${nextChapter.questTitle}.",
            player,
            inventory,
            emptyList()
        )
    }

    val gain = RelationshipConfig.QUEST_CHAPTER_AFFECTION_GAIN
    val nextAff = min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain)
    val nextChapterNum = entry.chapterUnlocked + 1
    val nextEntry = entry.copy(
        affection = nextAff,
        mood = PartnerMood.HAPPY,
        chapterUnlocked = nextChapterNum,
        lastMetDay = player.day,
        lastAttentionDay = player.day,
        lowAffectionDays = if (nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) 0 else entry.lowAffectionDays
    )
    rels[char.id] = nextEntry

    val tierBonusXp = 20L * getHeroTier(player.heroLevel).toLong()
    val afterCost = player.copy(energy = max(0, player.energy - nextChapter.questEnergyCost))
    val leveled = applyXp(afterCost, tierBonusXp, afterCost.hp, itemsById)

    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "CHAPTER",
        title = "Bab ${nextChapter.chapter}: ${nextChapter.title}",
        text = "${nextChapter.storyText} (+$gain Afeksi, +$tierBonusXp XP Pahlawan)",
        day = player.day
    )

    val baseNext = afterCost.copy(
        heroLevel = leveled.level,
        xp = leveled.xp,
        attack = leveled.attack,
        defense = leveled.defense,
        hp = leveled.hp,
        relationshipsJson = encodeRelationshipsMap(rels),
        lastRelSceneJson = encodeRelScene(scene)
    )
    val msg = "Misi Pribadi ${char.name} (Bab $nextChapterNum/5): ${nextChapter.title} selesai! (+$gain Afeksi, +$tierBonusXp XP)"
    val streakRes = applyDailyActionStreak(baseNext)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf(char.world to msg) + streakRes.logs + goalRes.logs,
        unlockToasts = leveled.unlockToasts + streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.proposeRelationshipConfession(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    characterId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId] ?: RelationshipProgressState(characterId)
    if (entry.isPartner) {
        return EngineMutation(false, "${char.name} sudah menjadi pasanganmu.", player, inventory, emptyList())
    }
    if (entry.affection < RelationshipConfig.CONFESSION_MIN_AFFECTION) {
        return EngineMutation(
            false,
            "Capai tahap Dekat (${RelationshipConfig.CONFESSION_MIN_AFFECTION}+ Afeksi) terlebih dahulu untuk menyatakan perasaan.",
            player,
            inventory,
            emptyList()
        )
    }

    val partnerCount = rels.values.count { it.isPartner }
    if (partnerCount >= RelationshipConfig.MAX_PARTNERS) {
        return EngineMutation(
            false,
            "Maksimal ${RelationshipConfig.MAX_PARTNERS} pasangan telah tercapai. Jaga komitmen yang ada terlebih dahulu.",
            player,
            inventory,
            emptyList()
        )
    }

    val willAccept = entry.affection >= RelationshipConfig.CONFESSION_ACCEPT_AFFECTION &&
        entry.mood != PartnerMood.UPSET

    if (!willAccept) {
        val nextEntry = entry.copy(lastMetDay = player.day, lastAttentionDay = player.day)
        rels[char.id] = nextEntry
        val reasonHint = if (entry.mood == PartnerMood.UPSET) {
            "(Perbaiki suasana hatinya terlebih dahulu)"
        } else {
            "(Naikkan Afeksi minimal ${RelationshipConfig.CONFESSION_ACCEPT_AFFECTION} agar lebih siap)"
        }
        val scene = RelationshipSceneCard(
            id = "rel_scene_${System.currentTimeMillis()}",
            characterId = char.id,
            characterName = char.name,
            avatarEmoji = char.avatarEmoji,
            kind = "CONFESSION_DECLINE",
            title = "${char.name} Menjawab dengan Tulus",
            text = "\"${char.confessionDeclineLine}\" $reasonHint",
            day = player.day
        )
        val msg = "${char.name} menunda penerimaan pernyataan perasaanmu. $reasonHint"
        return EngineMutation(
            ok = true,
            message = msg,
            player = player.copy(
                relationshipsJson = encodeRelationshipsMap(rels),
                lastRelSceneJson = encodeRelScene(scene)
            ),
            updatedInventory = inventory,
            logs = listOf(char.world to msg)
        )
    }

    val nextAff = min(RelationshipConfig.MAX_AFFECTION, entry.affection + RelationshipConfig.CONFESSION_ACCEPT_BONUS)
    val nextEntry = entry.copy(
        affection = nextAff,
        isPartner = true,
        mood = PartnerMood.HAPPY,
        lastMetDay = player.day,
        lastAttentionDay = player.day,
        lowAffectionDays = 0
    )
    rels[char.id] = nextEntry
    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "CONFESSION_ACCEPT",
        title = "Resmi Menjadi Pasangan: ${char.name}!",
        text = "\"${char.confessionAcceptLine}\" (Bonus peran ${char.role.labelId} kini aktif!)",
        day = player.day
    )
    val msg = "${char.name} menerima pernyataanmu dan resmi menjadi Pasangan!"
    return EngineMutation(
        ok = true,
        message = msg,
        player = player.copy(
            relationshipsJson = encodeRelationshipsMap(rels),
            lastRelSceneJson = encodeRelScene(scene)
        ),
        updatedInventory = inventory,
        logs = listOf(char.world to msg),
        unlockToasts = listOf(msg)
    )
}

fun GameEngine.breakUpRelationship(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    characterId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId]
    if (entry == null || !entry.isPartner) {
        return EngineMutation(false, "${char.name} bukan pasanganmu saat ini.", player, inventory, emptyList())
    }

    rels[char.id] = entry.copy(
        isPartner = false,
        livesInHome = false,
        assignedBusinessId = null,
        mood = PartnerMood.NEUTRAL,
        lowAffectionDays = 0,
        affection = max(10, entry.affection - 15)
    )
    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = char.id,
        characterName = char.name,
        avatarEmoji = char.avatarEmoji,
        kind = "BREAKUP",
        title = "Mengakhiri Komitmen dengan ${char.name}",
        text = "\"${char.breakupLine}\"",
        day = player.day
    )
    val existingConflict = parseRelConflict(player.pendingRelConflictJson)
    val nextConflict = if (existingConflict?.primaryCharId == char.id || existingConflict?.secondaryCharId == char.id) {
        null
    } else {
        existingConflict
    }
    val msg = "Mengakhiri hubungan pasangan dengan ${char.name} secara baik-baik."
    return EngineMutation(
        ok = true,
        message = msg,
        player = player.copy(
            relationshipsJson = encodeRelationshipsMap(rels),
            pendingRelConflictJson = encodeRelConflict(nextConflict),
            lastRelSceneJson = encodeRelScene(scene)
        ),
        updatedInventory = inventory,
        logs = listOf(char.world to msg)
    )
}

fun GameEngine.togglePartnerHomeLiving(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    characterId: String
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId]
    if (entry == null || !entry.isPartner) {
        return EngineMutation(false, "Hanya pasangan yang dapat tinggal bersama di Rumah.", player, inventory, emptyList())
    }
    val home = getHomeState(player)
    if (home.tier == null) {
        return EngineMutation(false, "Beli Rumah di tab Fantasi terlebih dahulu.", player, inventory, emptyList())
    }
    if (home.upkeepUnpaid) {
        return EngineMutation(false, "Lunasi tunggakan perawatan Rumah terlebih dahulu.", player, inventory, emptyList())
    }

    val maxSlots = RelationshipCatalog.homeMaxPartnerSlots(home.tier.key)
    val turningOn = !entry.livesInHome
    if (turningOn) {
        val currentLiving = rels.values.count { it.isPartner && it.livesInHome }
        if (currentLiving >= maxSlots) {
            return EngineMutation(
                false,
                "Kapasitas Rumah ($maxSlots pasangan) penuh! Tingkatkan tipe Rumah untuk menampung lebih banyak pasangan.",
                player,
                inventory,
                emptyList()
            )
        }
    }

    rels[char.id] = entry.copy(livesInHome = turningOn)
    val msg = if (turningOn) {
        "${char.name} kini tinggal di Rumah (+${RelationshipConfig.HOME_LIVING_HP_PER_PARTNER} HP & +${RelationshipConfig.HOME_LIVING_ENERGY_PER_PARTNER} Energi saat istirahat)."
    } else {
        "${char.name} kembali ke tempat tinggalnya masing-masing."
    }
    return EngineMutation(
        ok = true,
        message = msg,
        player = player.copy(relationshipsJson = encodeRelationshipsMap(rels)),
        updatedInventory = inventory,
        logs = listOf("FANTASY" to msg)
    )
}

fun GameEngine.assignPartnerBusiness(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    characterId: String,
    businessId: BusinessId?
): EngineMutation {
    val char = RelationshipCatalog.CHARACTER_MAP[characterId]
        ?: return EngineMutation(false, "Karakter tidak ditemukan.", player, inventory, emptyList())
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val entry = rels[characterId]
    if (entry == null || !entry.isPartner) {
        return EngineMutation(false, "Hanya pasangan yang dapat membantu mengelola Usaha.", player, inventory, emptyList())
    }

    val owned = getOwnedBusinesses(player)
    if (businessId != null && owned.none { it.id == businessId }) {
        return EngineMutation(false, "Usaha tersebut belum kamu miliki di tab Fantasi.", player, inventory, emptyList())
    }

    if (businessId != null) {
        rels.entries.forEach { (id, r) ->
            if (id != characterId && r.assignedBusinessId == businessId) {
                rels[id] = r.copy(assignedBusinessId = null)
            }
        }
    }
    rels[char.id] = entry.copy(assignedBusinessId = businessId)

    val bizName = if (businessId != null) {
        val ownedBiz = owned.find { it.id == businessId }
        val custom = ownedBiz?.customName.orEmpty().ifBlank { null }
        custom ?: getBusinessDef(businessId)?.name ?: businessId.key
    } else null

    val msg = if (bizName != null) {
        "${char.name} kini membantu mengelola $bizName (+${RelationshipConfig.BUSINESS_HELPER_INCOME_PCT}% pendapatan usaha)."
    } else {
        "${char.name} dilepas dari tugas pengelolaan usaha."
    }
    return EngineMutation(
        ok = true,
        message = msg,
        player = player.copy(relationshipsJson = encodeRelationshipsMap(rels)),
        updatedInventory = inventory,
        logs = listOf("FANTASY" to msg)
    )
}

fun GameEngine.resolveRelationshipConflict(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    choice: String
): EngineMutation {
    val conflict = parseRelConflict(player.pendingRelConflictJson)
        ?: return EngineMutation(false, "Tidak ada konflik hubungan yang perlu diselesaikan.", player, inventory, emptyList())

    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val primaryChar = RelationshipCatalog.CHARACTER_MAP[conflict.primaryCharId]
    val entry = rels[conflict.primaryCharId]
    if (primaryChar == null || entry == null) {
        return EngineMutation(
            ok = true,
            message = "Konflik diselesaikan.",
            player = player.copy(pendingRelConflictJson = ""),
            updatedInventory = inventory,
            logs = emptyList()
        )
    }

    val energyCost: Int
    val moneyCost: Long
    val affGain: Int
    val nextMood: PartnerMood
    val label: String

    when (choice) {
        "TALK" -> {
            energyCost = RelationshipConfig.CONFLICT_TALK_ENERGY
            moneyCost = 0L
            affGain = 6
            nextMood = if (entry.mood == PartnerMood.UPSET) PartnerMood.NEUTRAL else PartnerMood.HAPPY
            label = "Bicara Baik-Baik"
        }
        "GIFT" -> {
            energyCost = 0
            moneyCost = RelationshipConfig.CONFLICT_GIFT_MONEY
            affGain = 12
            nextMood = PartnerMood.HAPPY
            label = "Beri Tanda Perhatian"
        }
        else -> {
            energyCost = RelationshipConfig.CONFLICT_APOLOGIZE_ENERGY
            moneyCost = 0L
            affGain = 5
            nextMood = PartnerMood.NEUTRAL
            label = "Minta Maaf Tulus"
        }
    }

    if (player.energy < energyCost) {
        return EngineMutation(false, "Energi tidak cukup! Butuh $energyCost energi.", player, inventory, emptyList())
    }
    if (player.money < moneyCost) {
        return EngineMutation(false, "Uang tidak cukup! Butuh ${formatRupiah(moneyCost)}.", player, inventory, emptyList())
    }

    rels[primaryChar.id] = entry.copy(
        affection = min(RelationshipConfig.MAX_AFFECTION, entry.affection + affGain),
        mood = nextMood,
        lastAttentionDay = player.day,
        lowAffectionDays = 0
    )

    val secId = conflict.secondaryCharId
    if (secId != null && rels.containsKey(secId)) {
        val sec = rels[secId]!!
        rels[secId] = sec.copy(
            affection = min(RelationshipConfig.MAX_AFFECTION, sec.affection + (affGain / 2)),
            mood = if (sec.mood == PartnerMood.UPSET) PartnerMood.NEUTRAL else PartnerMood.HAPPY,
            lastAttentionDay = player.day
        )
    }

    val scene = RelationshipSceneCard(
        id = "rel_scene_${System.currentTimeMillis()}",
        characterId = primaryChar.id,
        characterName = primaryChar.name,
        avatarEmoji = primaryChar.avatarEmoji,
        kind = "CONFLICT",
        title = "Damai Kembali: $label",
        text = "Kamu memilih $label. ${primaryChar.name} mengangguk lega dan suasana kembali hangat (+$affGain Afeksi).",
        day = player.day
    )
    val msg = "Masalah dengan ${primaryChar.name} selesai ($label): +$affGain Afeksi, suasana hati ${nextMood.labelId}."
    return EngineMutation(
        ok = true,
        message = msg,
        player = player.copy(
            energy = max(0, player.energy - energyCost),
            money = player.money - moneyCost,
            relationshipsJson = encodeRelationshipsMap(rels),
            pendingRelConflictJson = "",
            lastRelSceneJson = encodeRelScene(scene)
        ),
        updatedInventory = inventory,
        logs = listOf(primaryChar.world to msg)
    )
}

fun GameEngine.clearRelationshipScene(
    player: PlayerEntity,
    inventory: Map<String, Int>
): EngineMutation {
    return EngineMutation(
        ok = true,
        message = "Kartu adegan ditutup.",
        player = player.copy(lastRelSceneJson = ""),
        updatedInventory = inventory,
        logs = emptyList()
    )
}

// ==================== DAILY TICK (DECAY, DEPARTURE, JEALOUSY, CLASHES) ====================

fun GameEngine.processDailyRelationshipsAdvance(
    player: PlayerEntity,
    nextDay: Int,
    rng: Random
): DailyRelationshipTick {
    val rels = parseRelationshipsMap(player.relationshipsJson).toMutableMap()
    val extraLogs = mutableListOf<Pair<String, String>>()
    val extraToasts = mutableListOf<String>()

    val home = getHomeState(player)
    val ownedBizIds = getOwnedBusinesses(player).map { it.id }.toSet()

    for (char in RelationshipCatalog.CHARACTERS) {
        var r = rels[char.id] ?: RelationshipProgressState(char.id)
        if (r.assignedBusinessId != null && !ownedBizIds.contains(r.assignedBusinessId)) {
            r = r.copy(assignedBusinessId = null)
        }
        if (home.tier == null) {
            r = r.copy(livesInHome = false)
        }

        val lastAtt = max(1, max(r.lastAttentionDay, r.lastMetDay))
        val daysIgnored = nextDay - lastAtt
        if (r.affection > 0 && daysIgnored >= RelationshipConfig.DECAY_IGNORE_DAYS) {
            val decayedAff = max(0, r.affection - RelationshipConfig.DECAY_PER_DAY)
            val decayedMood = if (r.isPartner) {
                if (r.mood == PartnerMood.HAPPY) PartnerMood.NEUTRAL else PartnerMood.UPSET
            } else r.mood
            r = r.copy(affection = decayedAff, mood = decayedMood)
        }

        if (r.isPartner) {
            if (r.affection <= RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) {
                val nextLowDays = r.lowAffectionDays + 1
                if (nextLowDays >= RelationshipConfig.LEAVE_CONSECUTIVE_DAYS) {
                    r = r.copy(
                        isPartner = false,
                        livesInHome = false,
                        assignedBusinessId = null,
                        mood = PartnerMood.NEUTRAL,
                        lowAffectionDays = 0
                    )
                    val leaveMsg = "${char.name} memilih mengakhiri hubungan karena afeksi terlalu rendah selama ${RelationshipConfig.LEAVE_CONSECUTIVE_DAYS} hari."
                    extraToasts.add(leaveMsg)
                    extraLogs.add(char.world to leaveMsg)
                } else {
                    r = r.copy(lowAffectionDays = nextLowDays)
                }
            } else {
                r = r.copy(lowAffectionDays = 0)
            }
        } else {
            r = r.copy(lowAffectionDays = 0)
        }

        rels[char.id] = r
    }

    var pendingConflict = parseRelConflict(player.pendingRelConflictJson)
    if (pendingConflict == null) {
        val partners = rels.values.filter { it.isPartner }
        if (partners.size >= 2) {
            val sortedByAtt = partners.sortedBy { max(1, it.lastAttentionDay) }
            val leastAtt = sortedByAtt.first()
            val mostAtt = sortedByAtt.last()
            val gap = max(1, mostAtt.lastAttentionDay) - max(1, leastAtt.lastAttentionDay)
            if (gap >= RelationshipConfig.JEALOUSY_ATTENTION_GAP_DAYS) {
                val cLeast = RelationshipCatalog.CHARACTER_MAP[leastAtt.characterId]
                val cMost = RelationshipCatalog.CHARACTER_MAP[mostAtt.characterId]
                if (cLeast != null && cMost != null) {
                    rels[leastAtt.characterId] = rels[leastAtt.characterId]!!.copy(mood = PartnerMood.UPSET)
                    pendingConflict = RelationshipConflictState(
                        id = "rel_conf_${nextDay}_${cLeast.id}",
                        type = "JEALOUSY",
                        primaryCharId = cLeast.id,
                        secondaryCharId = cMost.id,
                        title = "Kecemburuan Kecil: ${cLeast.name}",
                        description = "${cLeast.name} merasa agak tersisih karena beberapa hari terakhir perhatianmu lebih banyak tertuju ke ${cMost.name}.",
                        createdDay = nextDay
                    )
                    val cMsg = "${cLeast.name} merasa kurang diperhatikan. Selesaikan di tab Hubungan!"
                    extraToasts.add(cMsg)
                    extraLogs.add(cLeast.world to cMsg)
                }
            } else {
                outer@ for (i in partners.indices) {
                    val defA = RelationshipCatalog.CHARACTER_MAP[partners[i].characterId] ?: continue
                    for (j in (i + 1) until partners.size) {
                        val defB = RelationshipCatalog.CHARACTER_MAP[partners[j].characterId] ?: continue
                        if (defA.clashesWith.contains(defB.id) && rng.nextDouble() < 0.35) {
                            rels[defA.id] = rels[defA.id]!!.copy(mood = PartnerMood.UPSET)
                            pendingConflict = RelationshipConflictState(
                                id = "rel_clash_${nextDay}_${defA.id}_${defB.id}",
                                type = "CLASH",
                                primaryCharId = defA.id,
                                secondaryCharId = defB.id,
                                title = "Perbedaan Sifat: ${defA.name} & ${defB.name}",
                                description = "${defA.name} dan ${defB.name} berselisih paham soal jadwal dan kebiasaan. Bantu tenangkan keadaan agar keduanya kembali nyaman!",
                                createdDay = nextDay
                            )
                            val cMsg = "Terjadi perselisihan kecil antara ${defA.name} & ${defB.name}. Cek tab Hubungan!"
                            extraToasts.add(cMsg)
                            extraLogs.add(defA.world to cMsg)
                            break@outer
                        }
                    }
                }
            }
        }
    }

    return DailyRelationshipTick(
        relationshipsJson = encodeRelationshipsMap(rels),
        pendingRelConflictJson = encodeRelConflict(pendingConflict),
        logs = extraLogs,
        unlockToasts = extraToasts
    )
}
