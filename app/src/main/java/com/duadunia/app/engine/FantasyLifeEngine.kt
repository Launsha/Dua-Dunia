package com.duadunia.app.engine

import com.duadunia.app.config.BusinessDefinition
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.BusinessIncomeBreakdown
import com.duadunia.app.config.CompanionDefinition
import com.duadunia.app.config.DailyIncomeSummary
import com.duadunia.app.config.ExpansionCatalog
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.HomeState
import com.duadunia.app.config.HomeTierDefinition
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.ItemSetBonusValues
import com.duadunia.app.config.ItemSetDefinition
import com.duadunia.app.config.LocationEventType
import com.duadunia.app.config.OwnedBusinessState
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuickTaskState
import com.duadunia.app.config.QuickTaskType
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.SkillId
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.config.WeatherType
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getMaxEnergyBreakdown
import com.duadunia.app.config.getTierMeta
import com.duadunia.app.config.resolveDynamicItem
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.roundToLong

data class HomeComfortScore(
    val rawScore: Int,
    val bonusPct: Int
)

data class HomeBonuses(
    val active: Boolean,
    val bedroomHpBonus: Int,
    val bedroomEnergyBonus: Int,
    val kitchenWinBonus: Int,
    val kitchenHpBuffBonus: Int,
    val studyXpPct: Int,
    val storageExtraSlots: Int,
    val gardenHerbsDaily: Int,
    val comfortBonusPct: Int
)

data class BusinessFinance(
    val gross: Long,
    val upkeep: Long,
    val net: Long
)

data class BusinessPerks(
    val hasTavern: Boolean,
    val hasBlacksmith: Boolean,
    val hasHerbShop: Boolean,
    val hasCaravan: Boolean,
    val hasFarm: Boolean,
    val restExtraHp: Int,
    val restExtraEnergy: Int,
    val gearUpgradeDiscountPct: Int,
    val potionScrollDiscountPct: Int,
    val lootSellBonusPct: Int,
    val farmHerbsDaily: Int
)

data class EquippedSetEntry(
    val set: ItemSetDefinition,
    val equippedCount: Int,
    val twoPieceActive: Boolean,
    val threePieceActive: Boolean
)

data class SetBonusesSummary(
    val activeSets: List<EquippedSetEntry>,
    val attack: Int,
    val defense: Int,
    val maxHp: Int,
    val winPct: Int,
    val lootPct: Int
)

data class WeatherMeta(
    val id: WeatherType,
    val label: String,
    val description: String,
    val winPctBonus: Int,
    val exploreProgressBonus: Int,
    val materialBonusChance: Double,
    val rareBonusPct: Int
)

data class SkillMilestoneBonuses(
    val fitnessHpBonus: Int,
    val fitnessDefBonus: Int,
    val cookingDurationQuests: Int,
    val cookingExtraWinPct: Int,
    val cookingExtraHpBuff: Int,
    val craftingCostDiscountPct: Int,
    val craftingExtraUpgradePower: Int,
    val negotiationMarketExtraDiscountPct: Int,
    val negotiationBankCapMultiplier: Double,
    val negotiationExtraSellPct: Int
)

data class VillageMerchantStockEntry(
    val item: ItemEntity,
    val price: Long
)

data class QuestAccessStatus(
    val unlocked: Boolean,
    val reason: String?,
    val completedToday: Boolean
)

// ==================== JSON CODECS ====================

fun GameEngine.getHomeState(player: PlayerEntity): HomeState {
    var result = HomeState()
    runCatching {
        val obj = JSONObject(player.homeJson.ifBlank { "{}" })
        if (obj.length() > 0) {
            val tier = HomeTierId.fromKey(obj.optString("tier", "").ifBlank { null })
            val customName = obj.optString("customName", "Pondok Pengelana").ifBlank { "Pondok Pengelana" }
            val wallTheme = WallThemeId.fromKey(obj.optString("wallTheme", WallThemeId.WARM_WOOD.key))
            val fav = obj.optString("favoriteDecorId", "").ifBlank { null }
            val roomsObj = obj.optJSONObject("rooms") ?: JSONObject()
            val rooms = RoomId.entries.associateWith { r -> roomsObj.optInt(r.key, 0).coerceAtLeast(0) }
            val furnArr = obj.optJSONArray("placedFurnitureIds") ?: JSONArray()
            val furnList = buildList {
                for (i in 0 until furnArr.length()) {
                    val fid = furnArr.optString(i, "")
                    if (fid.isNotBlank()) add(fid)
                }
            }
            result = HomeState(
                tier = tier,
                customName = customName,
                wallTheme = wallTheme,
                favoriteDecorId = fav,
                rooms = rooms,
                placedFurnitureIds = furnList,
                upkeepPaidDay = obj.optInt("upkeepPaidDay", 1).coerceAtLeast(1),
                upkeepUnpaid = obj.optBoolean("upkeepUnpaid", false)
            )
        }
    }
    return result
}

fun GameEngine.encodeHomeState(home: HomeState): String {
    val obj = JSONObject()
    obj.put("tier", home.tier?.key ?: "")
    obj.put("customName", home.customName)
    obj.put("wallTheme", home.wallTheme.key)
    obj.put("favoriteDecorId", home.favoriteDecorId ?: "")
    val roomsObj = JSONObject()
    RoomId.entries.forEach { r -> roomsObj.put(r.key, home.rooms[r] ?: 0) }
    obj.put("rooms", roomsObj)
    val furnArr = JSONArray()
    home.placedFurnitureIds.forEach { furnArr.put(it) }
    obj.put("placedFurnitureIds", furnArr)
    obj.put("upkeepPaidDay", home.upkeepPaidDay)
    obj.put("upkeepUnpaid", home.upkeepUnpaid)
    return obj.toString()
}

fun GameEngine.getOwnedBusinesses(player: PlayerEntity): List<OwnedBusinessState> {
    val list = mutableListOf<OwnedBusinessState>()
    runCatching {
        val arr = JSONArray(player.businessesJson.ifBlank { "[]" })
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val id = BusinessId.fromKey(obj.optString("id", "")) ?: continue
            list.add(
                OwnedBusinessState(
                    id = id,
                    level = obj.optInt("level", 1).coerceIn(1, GameConfig.MAX_BUSINESS_LEVEL),
                    customName = obj.optString("customName", ""),
                    specialtyId = obj.optString("specialtyId", ""),
                    hasManager = obj.optBoolean("hasManager", false)
                )
            )
        }
    }
    return list
}

fun GameEngine.encodeOwnedBusinesses(list: List<OwnedBusinessState>): String {
    val arr = JSONArray()
    list.forEach { b ->
        val obj = JSONObject()
        obj.put("id", b.id.key)
        obj.put("level", b.level)
        obj.put("customName", b.customName)
        obj.put("specialtyId", b.specialtyId)
        obj.put("hasManager", b.hasManager)
        arr.put(obj)
    }
    return arr.toString()
}

fun GameEngine.getLastDailyIncomeSummary(player: PlayerEntity): DailyIncomeSummary? {
    if (player.lastDailyIncomeJson.isBlank()) return null
    var summary: DailyIncomeSummary? = null
    runCatching {
        val obj = JSONObject(player.lastDailyIncomeJson)
        if (obj.has("day")) {
            val bArr = obj.optJSONArray("businessBreakdown") ?: JSONArray()
            val breakdown = buildList {
                for (i in 0 until bArr.length()) {
                    val bObj = bArr.getJSONObject(i)
                    val bid = BusinessId.fromKey(bObj.optString("id", "")) ?: continue
                    add(
                        BusinessIncomeBreakdown(
                            id = bid,
                            name = bObj.optString("name", bid.key),
                            gross = bObj.optLong("gross", 0L),
                            upkeep = bObj.optLong("upkeep", 0L),
                            net = bObj.optLong("net", 0L)
                        )
                    )
                }
            }
            summary = DailyIncomeSummary(
                day = obj.getInt("day"),
                grossBusinessIncome = obj.optLong("grossBusinessIncome", 0L),
                businessUpkeep = obj.optLong("businessUpkeep", 0L),
                netBusinessIncome = obj.optLong("netBusinessIncome", 0L),
                bankInterest = obj.optLong("bankInterest", 0L),
                homeUpkeepCharged = obj.optLong("homeUpkeepCharged", 0L),
                gardenHerbsGained = obj.optInt("gardenHerbsGained", 0),
                businessBreakdown = breakdown
            )
        }
    }
    return summary
}

fun GameEngine.encodeDailyIncomeSummary(summary: DailyIncomeSummary?): String {
    if (summary == null) return ""
    val obj = JSONObject()
    obj.put("day", summary.day)
    obj.put("grossBusinessIncome", summary.grossBusinessIncome)
    obj.put("businessUpkeep", summary.businessUpkeep)
    obj.put("netBusinessIncome", summary.netBusinessIncome)
    obj.put("bankInterest", summary.bankInterest)
    obj.put("homeUpkeepCharged", summary.homeUpkeepCharged)
    obj.put("gardenHerbsGained", summary.gardenHerbsGained)
    val bArr = JSONArray()
    summary.businessBreakdown.forEach { b ->
        val bObj = JSONObject()
        bObj.put("id", b.id.key)
        bObj.put("name", b.name)
        bObj.put("gross", b.gross)
        bObj.put("upkeep", b.upkeep)
        bObj.put("net", b.net)
        bArr.put(bObj)
    }
    obj.put("businessBreakdown", bArr)
    return obj.toString()
}

fun GameEngine.getFriendsMap(player: PlayerEntity): Map<FriendId, Int> {
    val out = FriendId.entries.associateWith { 0 }.toMutableMap()
    runCatching {
        val obj = JSONObject(player.friendsJson.ifBlank { "{}" })
        FriendId.entries.forEach { f ->
            if (obj.has(f.key)) out[f] = obj.optInt(f.key, 0).coerceIn(0, GameConfig.MAX_FRIENDSHIP_LEVEL)
        }
    }
    return out
}

fun GameEngine.encodeFriendsMap(map: Map<FriendId, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k.key, v) }
    return obj.toString()
}

fun GameEngine.getFriendLastChatDayMap(player: PlayerEntity): Map<FriendId, Int> {
    val out = FriendId.entries.associateWith { 0 }.toMutableMap()
    runCatching {
        val obj = JSONObject(player.friendLastChatDayJson.ifBlank { "{}" })
        FriendId.entries.forEach { f ->
            if (obj.has(f.key)) out[f] = obj.optInt(f.key, 0).coerceAtLeast(0)
        }
    }
    return out
}

fun GameEngine.generateQuickTasks(day: Int): List<QuickTaskState> = listOf(
    QuickTaskState(
        id = "qt_${day}_work",
        title = "Kerja Harian",
        description = "Selesaikan 1 pekerjaan apa saja di Dunia Nyata",
        type = QuickTaskType.WORK_JOB,
        targetCount = 1,
        currentCount = 0,
        rewardMoney = 15_000L,
        rewardEnergy = 10,
        rewardSkillXp = 10,
        claimed = false
    ),
    QuickTaskState(
        id = "qt_${day}_cook",
        title = "Bekal Dapur",
        description = "Masak 1 hidangan di tab Keahlian & Bengkel",
        type = QuickTaskType.COOK_MEAL,
        targetCount = 1,
        currentCount = 0,
        rewardMoney = 18_000L,
        rewardEnergy = 8,
        rewardSkillXp = 12,
        claimed = false
    ),
    QuickTaskState(
        id = "qt_${day}_social",
        title = "Sapa Kenalan",
        description = "Ngobrol dengan 1 teman di Dunia Nyata",
        type = QuickTaskType.CHAT_FRIEND,
        targetCount = 1,
        currentCount = 0,
        rewardMoney = 14_000L,
        rewardEnergy = 12,
        rewardSkillXp = 10,
        claimed = false
    )
)

fun GameEngine.getQuickTasks(player: PlayerEntity): List<QuickTaskState> {
    if (player.quickTaskDay != player.day) {
        return generateQuickTasks(player.day)
    }
    val parsed = mutableListOf<QuickTaskState>()
    runCatching {
        val arr = JSONArray(player.quickTasksJson.ifBlank { "[]" })
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            parsed.add(
                QuickTaskState(
                    id = obj.getString("id"),
                    title = obj.getString("title"),
                    description = obj.getString("description"),
                    type = QuickTaskType.valueOf(obj.getString("type")),
                    targetCount = obj.getInt("targetCount"),
                    currentCount = obj.getInt("currentCount"),
                    rewardMoney = obj.optLong("rewardMoney", 15_000L),
                    rewardEnergy = obj.getInt("rewardEnergy"),
                    rewardSkillXp = obj.getInt("rewardSkillXp"),
                    claimed = obj.optBoolean("claimed", false)
                )
            )
        }
    }
    return if (parsed.isNotEmpty()) parsed else generateQuickTasks(player.day)
}

fun GameEngine.encodeQuickTasks(tasks: List<QuickTaskState>): String {
    val arr = JSONArray()
    tasks.forEach { t ->
        val obj = JSONObject()
        obj.put("id", t.id)
        obj.put("title", t.title)
        obj.put("description", t.description)
        obj.put("type", t.type.name)
        obj.put("targetCount", t.targetCount)
        obj.put("currentCount", t.currentCount)
        obj.put("rewardMoney", t.rewardMoney)
        obj.put("rewardEnergy", t.rewardEnergy)
        obj.put("rewardSkillXp", t.rewardSkillXp)
        obj.put("claimed", t.claimed)
        arr.put(obj)
    }
    return arr.toString()
}

internal fun GameEngine.incrementQuickTask(player: PlayerEntity, type: QuickTaskType): PlayerEntity {
    val tasks = getQuickTasks(player)
    val nextTasks = tasks.map { qt ->
        if (qt.type == type && !qt.claimed && qt.currentCount < qt.targetCount) {
            qt.copy(currentCount = min(qt.targetCount, qt.currentCount + 1))
        } else qt
    }
    return player.copy(
        quickTaskDay = player.day,
        quickTasksJson = encodeQuickTasks(nextTasks)
    )
}

fun GameEngine.getStringList(json: String): List<String> {
    val out = mutableListOf<String>()
    runCatching {
        val arr = JSONArray(json.ifBlank { "[]" })
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "")
            if (s.isNotBlank()) out.add(s)
        }
    }
    return out
}

fun GameEngine.encodeStringList(list: List<String>): String {
    val arr = JSONArray()
    list.forEach { arr.put(it) }
    return arr.toString()
}

fun GameEngine.getStringIntMap(json: String): Map<String, Int> {
    val out = mutableMapOf<String, Int>()
    runCatching {
        val obj = JSONObject(json.ifBlank { "{}" })
        obj.keys().forEach { k -> out[k] = obj.optInt(k, 0) }
    }
    return out
}

fun GameEngine.getStringBoolMap(json: String): Map<String, Boolean> {
    val out = mutableMapOf<String, Boolean>()
    runCatching {
        val obj = JSONObject(json.ifBlank { "{}" })
        obj.keys().forEach { k -> out[k] = obj.optBoolean(k, false) }
    }
    return out
}

fun GameEngine.getDailyQuestsCompletedIds(player: PlayerEntity): List<String> {
    if (player.dailyQuestsCompletedDay != player.day) return emptyList()
    return getStringList(player.dailyQuestsCompletedIdsJson)
}

// ==================== PURE FORMULAS & HELPERS ====================

fun GameEngine.getQuickBarSlots(player: PlayerEntity): List<String?> {
    val slots = MutableList<String?>(4) { null }
    runCatching {
        val arr = JSONArray(player.quickBarSlotsJson.ifBlank { "[]" })
        for (i in 0 until min(4, arr.length())) {
            val raw = if (arr.isNull(i)) "" else arr.optString(i, "")
            slots[i] = raw.ifBlank { null }
        }
    }
    return slots
}

fun GameEngine.encodeQuickBarSlots(slots: List<String?>): String {
    val arr = JSONArray()
    for (i in 0 until 4) {
        arr.put(slots.getOrNull(i) ?: "")
    }
    return arr.toString()
}

fun GameEngine.getEnergyCrystalsUsedMap(player: PlayerEntity): Map<Int, Int> {
    val out = mutableMapOf<Int, Int>()
    runCatching {
        val obj = JSONObject(player.energyCrystalsUsedJson.ifBlank { "{}" })
        obj.keys().forEach { k ->
            val keyInt = k.toIntOrNull()
            if (keyInt != null) {
                out[keyInt] = obj.optInt(k, 0).coerceAtLeast(0)
            }
        }
    }
    return out
}

fun GameEngine.encodeEnergyCrystalsUsedMap(map: Map<Int, Int>): String {
    val obj = JSONObject()
    map.forEach { (k, v) -> obj.put(k.toString(), v) }
    return obj.toString()
}

fun GameEngine.resolveItemById(id: String, itemsById: Map<String, ItemEntity>): ItemEntity? {
    return itemsById[id] ?: resolveDynamicItem(id)
}

fun GameEngine.getPlayerMaxEnergy(player: PlayerEntity): Int {
    val home = getHomeState(player)
    val homeBonuses = getHomeBonuses(player)
    val bedroomLv = home.rooms[RoomId.BEDROOM] ?: 0
    return getMaxEnergyBreakdown(player, bedroomLv, homeBonuses.comfortBonusPct, homeBonuses.active).total
}

fun GameEngine.getHomeTierDef(tierId: HomeTierId?): HomeTierDefinition? {
    return tierId?.let { tid -> ExpansionCatalog.homeTiers.find { it.id == tid } }
}

fun GameEngine.getRoomUpgradeCost(roomId: RoomId, currentLevel: Int): Long {
    val def = ExpansionCatalog.homeRooms.find { it.id == roomId } ?: return 50_000L
    return (def.baseCost * (1.0 + currentLevel * 0.65)).roundToLong()
}

fun GameEngine.getHomeLuxuryCost(currentLuxuryLevel: Int): Long {
    return ((500_000.0 * 2.2.pow(max(0, currentLuxuryLevel).toDouble())) / 1000.0).roundToLong() * 1000L
}

fun GameEngine.getBusinessFranchiseCost(currentFranchiseLevel: Int): Long {
    return ((800_000.0 * 2.3.pow(max(0, currentFranchiseLevel).toDouble())) / 1000.0).roundToLong() * 1000L
}

fun GameEngine.getHomeComfortScore(player: PlayerEntity): HomeComfortScore {
    val home = getHomeState(player)
    if (home.tier == null) return HomeComfortScore(0, 0)
    var rawScore = 0
    home.placedFurnitureIds.forEach { fid ->
        val def = ExpansionCatalog.homeFurniture.find { it.id == fid }
        if (def != null) rawScore += def.comfortPoints
    }
    return HomeComfortScore(rawScore, min(GameConfig.MAX_COMFORT_BONUS_PCT, rawScore))
}

fun GameEngine.getHomeBonuses(player: PlayerEntity): HomeBonuses {
    val home = getHomeState(player)
    val active = home.tier != null && !home.upkeepUnpaid
    if (!active) {
        return HomeBonuses(false, 0, 0, 0, 0, 0, 0, 0, 0)
    }
    val rooms = home.rooms
    val luxuryLv = max(0, player.homeLuxuryLevel)
    val comfort = getHomeComfortScore(player)
    return HomeBonuses(
        active = true,
        bedroomHpBonus = (rooms[RoomId.BEDROOM] ?: 0) * 4 + luxuryLv * 3,
        bedroomEnergyBonus = (rooms[RoomId.BEDROOM] ?: 0) * 3 + luxuryLv * 2,
        kitchenWinBonus = (rooms[RoomId.KITCHEN] ?: 0) * 2,
        kitchenHpBuffBonus = (rooms[RoomId.KITCHEN] ?: 0) * 4,
        studyXpPct = (rooms[RoomId.STUDY] ?: 0) * 5 + luxuryLv * 5,
        storageExtraSlots = (rooms[RoomId.STORAGE] ?: 0) * GameConfig.STORAGE_SLOTS_PER_LEVEL + luxuryLv * 4,
        gardenHerbsDaily = rooms[RoomId.GARDEN] ?: 0,
        comfortBonusPct = comfort.bonusPct
    )
}

fun GameEngine.getInventoryCapacity(player: PlayerEntity): Int {
    return GameConfig.BASE_INVENTORY_CAPACITY + getHomeBonuses(player).storageExtraSlots
}

fun GameEngine.hasInventoryRoomForNewStack(inventory: Map<String, Int>, player: PlayerEntity, itemId: String): Boolean {
    if ((inventory[itemId] ?: 0) > 0) return true
    val activeStacks = inventory.count { it.value > 0 }
    return activeStacks < getInventoryCapacity(player)
}

fun GameEngine.getBusinessDef(id: BusinessId): BusinessDefinition? {
    return ExpansionCatalog.businesses.find { it.id == id }
}

fun GameEngine.getBusinessUpgradeCost(biz: OwnedBusinessState): Long {
    val def = getBusinessDef(biz.id) ?: return 100_000L
    return (def.buildCost * (0.65 + biz.level * 0.45)).roundToLong()
}

fun GameEngine.getBusinessDailyFinance(
    biz: OwnedBusinessState,
    franchiseLevel: Int = 0,
    partnerBonusPct: Int = 0
): BusinessFinance {
    val def = getBusinessDef(biz.id) ?: return BusinessFinance(0L, 0L, 0L)
    val scale = 1.0 + max(0, biz.level - 1) * 0.45
    val franchiseIncomeMult = 1.0 + max(0, franchiseLevel) * 0.35
    val franchiseUpkeepMult = 1.0 + max(0, franchiseLevel) * 0.15
    val partnerMult = 1.0 + max(0, partnerBonusPct) / 100.0
    val specialty = def.specialties.find { it.id == biz.specialtyId } ?: def.specialties.first()
    val gross = (def.baseDailyIncome * scale * specialty.incomeMultiplier * franchiseIncomeMult * partnerMult).roundToLong()
    val rawUpkeep = (def.baseDailyUpkeep * scale * franchiseUpkeepMult).roundToLong()
    val upkeep = if (biz.hasManager) {
        (rawUpkeep * (1.0 - GameConfig.BUSINESS_MANAGER_UPKEEP_DISCOUNT)).roundToLong()
    } else rawUpkeep
    return BusinessFinance(gross, upkeep, gross - upkeep)
}

fun GameEngine.getOwnedBusinessPerks(player: PlayerEntity): BusinessPerks {
    val owned = getOwnedBusinesses(player)
    val tavern = owned.find { it.id == BusinessId.TAVERN }
    val blacksmith = owned.find { it.id == BusinessId.BLACKSMITH }
    val herbShop = owned.find { it.id == BusinessId.HERB_SHOP }
    val caravan = owned.find { it.id == BusinessId.CARAVAN }
    val farm = owned.find { it.id == BusinessId.FARM }
    return BusinessPerks(
        hasTavern = tavern != null,
        hasBlacksmith = blacksmith != null,
        hasHerbShop = herbShop != null,
        hasCaravan = caravan != null,
        hasFarm = farm != null,
        restExtraHp = if (tavern != null) 10 + (tavern.level - 1) * 2 else 0,
        restExtraEnergy = if (tavern != null) 8 + (tavern.level - 1) * 2 else 0,
        gearUpgradeDiscountPct = if (blacksmith != null) 20 else 0,
        potionScrollDiscountPct = if (herbShop != null) 15 else 0,
        lootSellBonusPct = if (caravan != null) 10 else 0,
        farmHerbsDaily = if (farm != null) (if (farm.level >= 3) 2 else 1) else 0
    )
}

fun GameEngine.getEquippedSetBonuses(
    player: PlayerEntity,
    itemsById: Map<String, ItemEntity> = emptyMap()
): SetBonusesSummary {
    val equippedIds = listOfNotNull(player.weaponId, player.armorId, player.accessoryId)
    val activeSets = mutableListOf<EquippedSetEntry>()
    var atk = 0
    var def = 0
    var hp = 0
    var win = 0
    var loot = 0

    ExpansionCatalog.itemSets.forEach { set ->
        val count = set.pieceIds.count { pid -> equippedIds.contains(pid) }
        if (count >= 2) {
            val three = count >= 3
            activeSets.add(EquippedSetEntry(set, count, true, three))
            atk += set.twoPieceBonus.attack + (if (three) set.threePieceBonus.attack else 0)
            def += set.twoPieceBonus.defense + (if (three) set.threePieceBonus.defense else 0)
            hp += set.twoPieceBonus.maxHp + (if (three) set.threePieceBonus.maxHp else 0)
            win += set.twoPieceBonus.winPct + (if (three) set.threePieceBonus.winPct else 0)
            loot += set.twoPieceBonus.lootPct + (if (three) set.threePieceBonus.lootPct else 0)
        }
    }

    // Procedural Tier Sets (tier_set_1 .. tier_set_20)
    val tierSetCounts = mutableMapOf<String, MutableList<String>>()
    equippedIds.forEach { id ->
        val item = resolveItemById(id, itemsById)
        val setId = item?.setId
        if (setId != null && setId.startsWith("tier_set_")) {
            tierSetCounts.getOrPut(setId) { mutableListOf() }.add(id)
        }
    }
    tierSetCounts.forEach { (setId, ids) ->
        if (ids.size >= 2) {
            val t = (setId.removePrefix("tier_set_").toIntOrNull() ?: 1).coerceIn(1, ScaleConfig.MAX_TIER)
            val meta = getTierMeta(t)
            val twoPiece = ItemSetBonusValues(attack = 4 * t, defense = 4 * t, maxHp = 15 * t)
            val threePiece = ItemSetBonusValues(winPct = 6, lootPct = 15)
            val threeActive = ids.size >= 3
            val syntheticSet = ItemSetDefinition(
                id = setId,
                name = "Set Tier $t (${meta.materialPrefix})",
                pieceIds = ids,
                twoPieceLabel = "2 Bagian: +${twoPiece.attack} ATK, +${twoPiece.defense} DEF, +${twoPiece.maxHp} Max HP",
                threePieceLabel = "3 Bagian: +${threePiece.winPct}% Menang & +${threePiece.lootPct}% Jarahan",
                twoPieceBonus = twoPiece,
                threePieceBonus = threePiece
            )
            activeSets.add(EquippedSetEntry(syntheticSet, ids.size, true, threeActive))
            atk += twoPiece.attack
            def += twoPiece.defense
            hp += twoPiece.maxHp
            if (threeActive) {
                win += threePiece.winPct
                loot += threePiece.lootPct
            }
        }
    }

    return SetBonusesSummary(activeSets, atk, def, hp, win, loot)
}

fun GameEngine.getActiveCompanion(player: PlayerEntity): CompanionDefinition? {
    val cid = player.activeCompanionId ?: return null
    return ExpansionCatalog.companions.find { it.id == cid }
}

fun GameEngine.getWeatherMeta(weatherKey: String?): WeatherMeta {
    return when (WeatherType.fromKey(weatherKey)) {
        WeatherType.RAIN -> WeatherMeta(
            id = WeatherType.RAIN,
            label = "Hujan Deras",
            description = "-3% Peluang Menang misi, +20% peluang bahan herba saat Jelajah",
            winPctBonus = -3,
            exploreProgressBonus = 0,
            materialBonusChance = 0.20,
            rareBonusPct = 0
        )
        WeatherType.FOG -> WeatherMeta(
            id = WeatherType.FOG,
            label = "Kabut Tebal",
            description = "-2% Peluang Menang misi, +15% peluang drop langka & jalur rahasia",
            winPctBonus = -2,
            exploreProgressBonus = 0,
            materialBonusChance = 0.0,
            rareBonusPct = 15
        )
        WeatherType.CLEAR -> WeatherMeta(
            id = WeatherType.CLEAR,
            label = "Langit Cerah",
            description = "Cuaca cerah tanpa penalti tempur; kondisi ideal untuk menjelajah",
            winPctBonus = 0,
            exploreProgressBonus = 0,
            materialBonusChance = 0.0,
            rareBonusPct = 0
        )
    }
}

fun GameEngine.getSkillMilestoneBonuses(player: PlayerEntity): SkillMilestoneBonuses {
    val fitnessLv = getSkillLevel(player, SkillId.FITNESS)
    val cookingLv = getSkillLevel(player, SkillId.COOKING)
    val craftingLv = getSkillLevel(player, SkillId.CRAFTING)
    val negLv = getSkillLevel(player, SkillId.NEGOTIATION)
    val fitnessHp = (if (fitnessLv >= 5) 15 else 0) + (if (fitnessLv >= 10) 30 else 0) + (if (fitnessLv >= 15) 50 else 0)
    val fitnessDef = if (fitnessLv >= 15) 5 else 0
    return SkillMilestoneBonuses(
        fitnessHpBonus = fitnessHp,
        fitnessDefBonus = fitnessDef,
        cookingDurationQuests = if (cookingLv >= 5) 2 else 1,
        cookingExtraWinPct = if (cookingLv >= 10) 3 else 0,
        cookingExtraHpBuff = if (cookingLv >= 15) 20 else 0,
        craftingCostDiscountPct = if (craftingLv >= 10) 15 else 0,
        craftingExtraUpgradePower = if (craftingLv >= 15) 4 else 0,
        negotiationMarketExtraDiscountPct = if (negLv >= 5) 10 else 0,
        negotiationBankCapMultiplier = if (negLv >= 10) 1.5 else 1.0,
        negotiationExtraSellPct = if (negLv >= 15) 10 else 0
    )
}

fun GameEngine.getEffectiveBankInterestCap(player: PlayerEntity): Long {
    val mult = getSkillMilestoneBonuses(player).negotiationBankCapMultiplier
    return (GameConfig.BANK_DAILY_INTEREST_CAP * mult).roundToLong()
}

fun GameEngine.getVillageMerchantStock(day: Int, itemsById: Map<String, ItemEntity>): List<VillageMerchantStockEntry> {
    val poolIds = listOf(
        "pot_healing",
        "pot_stamina",
        "pot_fury",
        "pot_antidote",
        "pot_strength_tonic",
        "scr_shield",
        "scr_treasure",
        "scr_lucky_charm",
        "tool_repair_kit",
        "scr_teleport",
        "item_map_fragment"
    )
    val pool = poolIds.mapNotNull { resolveItemById(it, itemsById) }
    if (pool.isEmpty()) return emptyList()
    val chosen = mutableListOf<VillageMerchantStockEntry>()
    for (i in 0 until 3) {
        val idx = (day * 3 + i * 2) % pool.size
        val item = pool[idx]
        if (chosen.none { it.item.id == item.id }) {
            val price = max(5_000L, ((item.price * 0.9) / 500.0).roundToLong() * 500L)
            chosen.add(VillageMerchantStockEntry(item, price))
        }
    }
    return chosen
}

fun GameEngine.getTrainerBoostCost(currentCount: Int): Long {
    return 45_000L + currentCount * 25_000L
}

fun GameEngine.getQuestAccessStatus(quest: QuestDefinition, player: PlayerEntity): QuestAccessStatus {
    val completedToday = quest.isDaily && getDailyQuestsCompletedIds(player).contains(quest.id)
    if (player.heroLevel < quest.unlockLevel) {
        return QuestAccessStatus(false, "Terbuka di Level ${quest.unlockLevel}", completedToday)
    }
    if (quest.prereqQuestId != null) {
        val completedMap = getStringBoolMap(player.completedQuestsJson)
        if (completedMap[quest.prereqQuestId] != true) {
            return QuestAccessStatus(false, "Selesaikan langkah Rantai Misi sebelumnya", completedToday)
        }
    }
    if (quest.isHidden && quest.regionId.isNotBlank()) {
        val prog = getRegionProgressMap(player)[quest.regionId] ?: 0
        val revealed = getStringBoolMap(player.revealedHiddenRegionsJson)[quest.regionId] == true
        if (!revealed && prog < quest.hiddenUnlockProgress) {
            return QuestAccessStatus(
                false,
                "Misi Rahasia: capai ${quest.hiddenUnlockProgress}% jelajah wilayah atau gunakan Fragmen Peta",
                completedToday
            )
        }
    }
    return QuestAccessStatus(true, null, completedToday)
}

fun GameEngine.getPlayerQuestExtraWinBonusPct(
    player: PlayerEntity,
    itemsById: Map<String, ItemEntity> = emptyMap()
): Int {
    val mealWinBonus = player.mealWinBonusPct
    val bestiaryWinBonus = getBestiaryBonuses(player).winPctBonus
    val setWinBonus = getEquippedSetBonuses(player, itemsById).winPct
    val companionWinBonus = getActiveCompanion(player)?.winPctBonus ?: 0
    val homeComfortBonus = getHomeBonuses(player).comfortBonusPct
    val weatherWinBonus = getWeatherMeta(player.weather).winPctBonus
    val luckyCharmBonus = if (player.luckyCharmActive) 15 else 0
    return mealWinBonus + bestiaryWinBonus + setWinBonus + companionWinBonus + homeComfortBonus + weatherWinBonus + luckyCharmBonus
}

// ==================== FANTASY LIFE: HOME ACTIONS ====================

fun GameEngine.buyHome(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    tierId: HomeTierId
): EngineMutation {
    val tier = ExpansionCatalog.homeTiers.find { it.id == tierId }
        ?: return EngineMutation(false, "Tipe rumah tidak ditemukan.", player, inventory, emptyList())
    if (player.heroLevel < tier.unlockLevel) {
        return EngineMutation(false, "Butuh Pahlawan Level ${tier.unlockLevel} untuk membeli ${tier.name}.", player, inventory, emptyList())
    }
    val home = getHomeState(player)
    val currentIdx = ExpansionCatalog.homeTiers.indexOfFirst { it.id == home.tier }
    val targetIdx = ExpansionCatalog.homeTiers.indexOfFirst { it.id == tierId }
    if (currentIdx >= targetIdx && currentIdx >= 0) {
        return EngineMutation(false, "Kamu sudah memiliki ${tier.name} atau tingkat yang lebih tinggi.", player, inventory, emptyList())
    }
    if (player.money < tier.price) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(tier.price)}).", player, inventory, emptyList())
    }
    val nextHome = home.copy(tier = tierId, upkeepPaidDay = player.day, upkeepUnpaid = false)
    val nextPlayer = player.copy(money = player.money - tier.price, homeJson = encodeHomeState(nextHome))
    val msg = "Membeli hunian Fantasi: ${tier.name} (-${formatRupiah(tier.price)})!"
    val goalRes = evaluateGoalsAndEnding(nextPlayer, inventory, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("FANTASY" to msg) + goalRes.logs,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.upgradeHomeRoom(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    roomId: RoomId
): EngineMutation {
    val home = getHomeState(player)
    val tierDef = getHomeTierDef(home.tier)
        ?: return EngineMutation(false, "Beli rumah terlebih dahulu sebelum membangun ruangan.", player, inventory, emptyList())
    val roomDef = ExpansionCatalog.homeRooms.find { it.id == roomId }
        ?: return EngineMutation(false, "Ruangan tidak ditemukan.", player, inventory, emptyList())
    val curLv = home.rooms[roomId] ?: 0
    val maxAllowed = min(roomDef.maxLevel, tierDef.maxRoomLevel)
    if (curLv >= maxAllowed) {
        val reason = if (curLv >= roomDef.maxLevel) {
            "${roomDef.name} sudah level maksimal."
        } else {
            "Tingkatkan rumah ke tier lebih tinggi untuk upgrade ${roomDef.name} di atas Lv $maxAllowed."
        }
        return EngineMutation(false, reason, player, inventory, emptyList())
    }
    val cost = getRoomUpgradeCost(roomId, curLv)
    if (player.money < cost) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(cost)}).", player, inventory, emptyList())
    }
    val nextLv = curLv + 1
    val nextRooms = home.rooms.toMutableMap().apply { put(roomId, nextLv) }
    val nextHome = home.copy(rooms = nextRooms)
    val nextPlayer = player.copy(money = player.money - cost, homeJson = encodeHomeState(nextHome))
    val msg = "Membangun ${roomDef.name} ke Level $nextLv (-${formatRupiah(cost)})."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.buyAndPlaceFurniture(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    furnitureId: String
): EngineMutation {
    val home = getHomeState(player)
    val tierDef = getHomeTierDef(home.tier)
        ?: return EngineMutation(false, "Beli rumah terlebih dahulu sebelum membeli perabotan.", player, inventory, emptyList())
    val furn = ExpansionCatalog.homeFurniture.find { it.id == furnitureId }
        ?: return EngineMutation(false, "Perabotan tidak ditemukan.", player, inventory, emptyList())
    if (home.placedFurnitureIds.contains(furnitureId)) {
        return EngineMutation(false, "${furn.name} sudah terpasang di rumah.", player, inventory, emptyList())
    }
    if (home.placedFurnitureIds.size >= tierDef.furnitureSlots) {
        return EngineMutation(false, "Slot dekorasi penuh (${tierDef.furnitureSlots}). Tingkatkan tier rumah untuk slot ekstra.", player, inventory, emptyList())
    }
    if (player.money < furn.price) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(furn.price)}).", player, inventory, emptyList())
    }
    val nextHome = home.copy(
        placedFurnitureIds = home.placedFurnitureIds + furnitureId,
        favoriteDecorId = home.favoriteDecorId ?: furnitureId
    )
    val nextPlayer = player.copy(money = player.money - furn.price, homeJson = encodeHomeState(nextHome))
    val comfort = getHomeComfortScore(nextPlayer)
    val msg = "Memasang ${furn.name} (-${formatRupiah(furn.price)}). Skor Kenyamanan +${comfort.bonusPct}%!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.customizeHome(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    customName: String? = null,
    wallTheme: WallThemeId? = null,
    favoriteDecorId: String? = null,
    updateFavoriteDecor: Boolean = false
): EngineMutation {
    val home = getHomeState(player)
    if (home.tier == null) {
        return EngineMutation(false, "Beli rumah terlebih dahulu.", player, inventory, emptyList())
    }
    val nextName = customName?.trim()?.take(28)?.ifBlank { home.customName } ?: home.customName
    val nextTheme = wallTheme ?: home.wallTheme
    val nextFav = if (updateFavoriteDecor) favoriteDecorId else home.favoriteDecorId
    val nextHome = home.copy(customName = nextName, wallTheme = nextTheme, favoriteDecorId = nextFav)
    val nextPlayer = player.copy(homeJson = encodeHomeState(nextHome))
    val msg = "Rumah diperbarui: \"$nextName\" (Tema ${nextTheme.label})."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.payHomeUpkeep(
    player: PlayerEntity,
    inventory: Map<String, Int>
): EngineMutation {
    val home = getHomeState(player)
    val tierDef = getHomeTierDef(home.tier)
    if (tierDef == null || !home.upkeepUnpaid) {
        return EngineMutation(false, "Tidak ada tunggakan biaya perawatan rumah.", player, inventory, emptyList())
    }
    if (player.money < tierDef.weeklyUpkeep) {
        return EngineMutation(false, "Butuh ${formatRupiah(tierDef.weeklyUpkeep)} untuk melunasi perawatan rumah.", player, inventory, emptyList())
    }
    val nextHome = home.copy(upkeepUnpaid = false, upkeepPaidDay = player.day)
    val nextPlayer = player.copy(money = player.money - tierDef.weeklyUpkeep, homeJson = encodeHomeState(nextHome))
    val msg = "Perawatan rumah dilunasi (-${formatRupiah(tierDef.weeklyUpkeep)}). Semua bonus ruangan kembali aktif!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

// ==================== FANTASY LIFE: BUSINESS ACTIONS ====================

fun GameEngine.buildBusiness(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    businessId: BusinessId
): EngineMutation {
    val def = getBusinessDef(businessId)
        ?: return EngineMutation(false, "Jenis usaha tidak ditemukan.", player, inventory, emptyList())
    val owned = getOwnedBusinesses(player)
    if (owned.any { it.id == businessId }) {
        return EngineMutation(false, "${def.name} sudah dibangun.", player, inventory, emptyList())
    }
    if (owned.size >= GameConfig.MAX_BUSINESSES) {
        return EngineMutation(false, "Maksimal ${GameConfig.MAX_BUSINESSES} usaha sudah tercapai.", player, inventory, emptyList())
    }
    if (player.money < def.buildCost) {
        return EngineMutation(false, "Uang tidak cukup membangun ${def.name} (${formatRupiah(def.buildCost)}).", player, inventory, emptyList())
    }
    val newBiz = OwnedBusinessState(
        id = def.id,
        level = 1,
        customName = def.name,
        specialtyId = def.specialties.first().id,
        hasManager = false
    )
    val nextPlayer = player.copy(
        money = player.money - def.buildCost,
        businessesJson = encodeOwnedBusinesses(owned + newBiz)
    )
    val msg = "Membangun usaha baru: ${def.name} (-${formatRupiah(def.buildCost)})! Pendapatan harian masuk tiap Ganti Hari."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.upgradeBusiness(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    businessId: BusinessId
): EngineMutation {
    val owned = getOwnedBusinesses(player)
    val biz = owned.find { it.id == businessId }
        ?: return EngineMutation(false, "Usaha belum dibangun.", player, inventory, emptyList())
    if (biz.level >= GameConfig.MAX_BUSINESS_LEVEL) {
        return EngineMutation(false, "Usaha sudah mencapai level maksimal (Lv 5).", player, inventory, emptyList())
    }
    val cost = getBusinessUpgradeCost(biz)
    if (player.money < cost) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(cost)}).", player, inventory, emptyList())
    }
    val nextLv = biz.level + 1
    val nextList = owned.map { if (it.id == businessId) it.copy(level = nextLv) else it }
    val nextPlayer = player.copy(money = player.money - cost, businessesJson = encodeOwnedBusinesses(nextList))
    val msg = "Mengembangkan ${biz.customName} ke Level $nextLv (-${formatRupiah(cost)})."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.hireBusinessManager(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    businessId: BusinessId
): EngineMutation {
    val owned = getOwnedBusinesses(player)
    val biz = owned.find { it.id == businessId }
    val def = getBusinessDef(businessId)
    if (biz == null || def == null) {
        return EngineMutation(false, "Usaha tidak ditemukan.", player, inventory, emptyList())
    }
    if (biz.hasManager) {
        return EngineMutation(false, "Manajer sudah bekerja di usaha ini.", player, inventory, emptyList())
    }
    if (player.money < def.managerCost) {
        return EngineMutation(false, "Uang tidak cukup merekrut manajer (${formatRupiah(def.managerCost)}).", player, inventory, emptyList())
    }
    val nextList = owned.map { if (it.id == businessId) it.copy(hasManager = true) else it }
    val nextPlayer = player.copy(money = player.money - def.managerCost, businessesJson = encodeOwnedBusinesses(nextList))
    val msg = "Merekrut Manajer untuk ${biz.customName} (-${formatRupiah(def.managerCost)}). Biaya operasional -25%!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.customizeBusiness(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    businessId: BusinessId,
    customName: String? = null,
    specialtyId: String? = null
): EngineMutation {
    val owned = getOwnedBusinesses(player)
    val biz = owned.find { it.id == businessId }
    val def = getBusinessDef(businessId)
    if (biz == null || def == null) {
        return EngineMutation(false, "Usaha tidak ditemukan.", player, inventory, emptyList())
    }
    val nextName = customName?.trim()?.take(28)?.ifBlank { biz.customName } ?: biz.customName
    val validSpec = def.specialties.find { it.id == specialtyId }?.id ?: biz.specialtyId
    val nextList = owned.map { if (it.id == businessId) it.copy(customName = nextName, specialtyId = validSpec) else it }
    val nextPlayer = player.copy(businessesJson = encodeOwnedBusinesses(nextList))
    val msg = "Memperbarui $nextName."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

// ==================== REAL WORLD: BANK, FRIENDS, WEEKEND, TASKS ====================

fun GameEngine.depositBank(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    amount: Long
): EngineMutation {
    if (amount <= 0L) return EngineMutation(false, "Masukkan nominal setor yang valid.", player, inventory, emptyList())
    if (player.money < amount) {
        return EngineMutation(false, "Saldo dompet tidak cukup (${formatRupiah(amount)}).", player, inventory, emptyList())
    }
    val nextPlayer = player.copy(money = player.money - amount, bankBalance = player.bankBalance + amount)
    val msg = "Setor ke Bank Kota: ${formatRupiah(amount)} (Total Tabungan: ${formatRupiah(nextPlayer.bankBalance)})."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("REAL" to msg))
}

fun GameEngine.withdrawBank(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    amount: Long
): EngineMutation {
    if (amount <= 0L) return EngineMutation(false, "Masukkan nominal tarik yang valid.", player, inventory, emptyList())
    if (player.bankBalance < amount) {
        return EngineMutation(false, "Saldo tabungan bank tidak cukup (${formatRupiah(player.bankBalance)}).", player, inventory, emptyList())
    }
    val nextPlayer = player.copy(money = player.money + amount, bankBalance = player.bankBalance - amount)
    val msg = "Tarik dari Bank Kota: ${formatRupiah(amount)}."
    val goalRes = evaluateGoalsAndEnding(nextPlayer, inventory, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("REAL" to msg) + goalRes.logs,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.chatWithFriend(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    friendId: FriendId
): EngineMutation {
    val friend = ExpansionCatalog.friends.find { it.id == friendId }
        ?: return EngineMutation(false, "Teman tidak ditemukan.", player, inventory, emptyList())
    val lastChats = getFriendLastChatDayMap(player).toMutableMap()
    if (lastChats[friendId] == player.day) {
        return EngineMutation(false, "Kamu sudah mengobrol dengan ${friend.name} hari ini.", player, inventory, emptyList())
    }
    if (player.energy < friend.chatEnergyCost) {
        return EngineMutation(false, "Butuh ${friend.chatEnergyCost} energi untuk mengobrol.", player, inventory, emptyList())
    }
    val friends = getFriendsMap(player).toMutableMap()
    val curLv = friends[friendId] ?: 0
    val nextLv = min(GameConfig.MAX_FRIENDSHIP_LEVEL, curLv + 1)
    friends[friendId] = nextLv
    lastChats[friendId] = player.day

    var nextPlayer = player.copy(
        energy = player.energy - friend.chatEnergyCost,
        friendsJson = encodeFriendsMap(friends),
        friendLastChatDayJson = encodeFriendsMap(lastChats)
    )
    nextPlayer = incrementQuickTask(nextPlayer, QuickTaskType.CHAT_FRIEND)

    val perkNow = curLv < GameConfig.FRIEND_PERK_LEVEL && nextLv >= GameConfig.FRIEND_PERK_LEVEL
    val msg = if (perkNow) {
        "Berbincang dengan ${friend.name} (Persahabatan $nextLv/5)! Perk terbuka: ${friend.perkSummary}."
    } else {
        "Berbincang santai dengan ${friend.name} (Persahabatan $nextLv/5)."
    }
    val streakRes = applyDailyActionStreak(nextPlayer)
    val toasts = if (perkNow) listOf("Perk ${friend.name} terbuka!") + streakRes.unlockToasts else streakRes.unlockToasts
    return EngineMutation(true, msg, streakRes.player, inventory, listOf("REAL" to msg) + streakRes.logs, unlockToasts = toasts)
}

fun GameEngine.claimWeekendActivity(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    mode: String
): EngineMutation {
    if (player.day % 7 != 0) {
        return EngineMutation(false, "Aktivitas Akhir Pekan hanya tersedia setiap Hari ke-7 (7, 14, 21...).", player, inventory, emptyList())
    }
    if (player.weekendActionClaimedDay == player.day) {
        return EngineMutation(false, "Hadiah Akhir Pekan hari ini sudah diambil.", player, inventory, emptyList())
    }
    var nextPlayer = player.copy(weekendActionClaimedDay = player.day)
    val msg: String
    if (mode == "REST_BONUS") {
        val maxHp = getPlayerMaxHp(nextPlayer, itemsById)
        val maxEnergy = getPlayerMaxEnergy(nextPlayer)
        nextPlayer = nextPlayer.copy(
            energy = min(maxEnergy, nextPlayer.energy + 35),
            hp = min(maxHp, nextPlayer.hp + 30),
            mustRest = false
        )
        msg = "Libur Akhir Pekan: Tidur siang nyenyak memulihkan +35 Energi & +30 HP gratis!"
    } else {
        nextPlayer = nextPlayer.copy(
            money = nextPlayer.money + 35_000L,
            totalMoneyEarned = nextPlayer.totalMoneyEarned + 35_000L
        )
        nextPlayer = applySkillXp(nextPlayer, SkillId.NEGOTIATION, 15, itemsById).player
        msg = "Bazar Akhir Pekan: Dapat bonus +Rp 35.000 & +15 XP Negosiasi gratis!"
    }
    val goalRes = evaluateGoalsAndEnding(nextPlayer, inventory, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("REAL" to msg) + goalRes.logs,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.claimQuickTask(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    taskId: String
): EngineMutation {
    val tasks = getQuickTasks(player)
    val target = tasks.find { it.id == taskId }
        ?: return EngineMutation(false, "Tugas cepat tidak ditemukan.", player, inventory, emptyList())
    if (target.claimed) return EngineMutation(false, "Tugas ini sudah diklaim.", player, inventory, emptyList())
    if (target.currentCount < target.targetCount) {
        return EngineMutation(false, "Tugas cepat belum selesai.", player, inventory, emptyList())
    }
    val nextTasks = tasks.map { if (it.id == taskId) it.copy(claimed = true) else it }
    val maxEnergy = getPlayerMaxEnergy(player)
    var nextPlayer = player.copy(
        money = player.money + target.rewardMoney,
        totalMoneyEarned = player.totalMoneyEarned + target.rewardMoney,
        energy = min(maxEnergy, player.energy + target.rewardEnergy),
        quickTaskDay = player.day,
        quickTasksJson = encodeQuickTasks(nextTasks)
    )
    val skillToBoost = when (target.type) {
        QuickTaskType.COOK_MEAL -> SkillId.COOKING
        QuickTaskType.CHAT_FRIEND -> SkillId.NEGOTIATION
        else -> SkillId.FITNESS
    }
    nextPlayer = applySkillXp(nextPlayer, skillToBoost, target.rewardSkillXp, itemsById).player
    val msg = "Tugas Cepat (${target.title}): +${formatRupiah(target.rewardMoney)}, +${target.rewardEnergy} Energi, +${target.rewardSkillXp} XP!"
    val goalRes = evaluateGoalsAndEnding(nextPlayer, inventory, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("REAL" to msg) + goalRes.logs,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

// ==================== FANTASY EXPLORATION, TIME, VILLAGE NPCS, COMPANIONS ====================

fun GameEngine.toggleTimeOfDay(
    player: PlayerEntity,
    inventory: Map<String, Int>
): EngineMutation {
    val nextTime = if (TimeOfDay.fromKey(player.timeOfDay) == TimeOfDay.DAY) TimeOfDay.NIGHT else TimeOfDay.DAY
    val nextPlayer = player.copy(timeOfDay = nextTime.key)
    val msg = if (nextTime == TimeOfDay.NIGHT) {
        "Mode Malam Aktif: Misi +6 lebih sulit, namun +25% XP & +50% peluang drop langka!"
    } else {
        "Mode Siang Aktif: Kondisi bertarung standar tanpa bahaya malam."
    }
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.visitRegionLocation(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    regionId: String,
    locationId: String
): EngineMutation {
    val region = GameCatalog.regionsById[regionId]
    val location = region?.locations?.find { it.id == locationId }
    if (region == null || location == null) {
        return EngineMutation(false, "Lokasi tidak ditemukan.", player, inventory, emptyList())
    }
    if (player.heroLevel < region.unlockLevel) {
        return EngineMutation(false, "Wilayah ${region.name} terbuka pada Level ${region.unlockLevel}.", player, inventory, emptyList())
    }
    val progress = getRegionProgressMap(player)[regionId] ?: 0
    val revealed = getStringBoolMap(player.revealedHiddenRegionsJson)[regionId] == true
    if (location.isHidden && !revealed && progress < 60) {
        return EngineMutation(false, "Lokasi tersembunyi! Capai 60% eksplorasi wilayah atau gunakan Fragmen Peta Rahasia.", player, inventory, emptyList())
    }
    if (player.energy < location.energyCost) {
        return EngineMutation(false, "Butuh ${location.energyCost} energi mengunjungi ${location.name}.", player, inventory, emptyList())
    }

    val visited = getStringBoolMap(player.visitedLocationsJson).toMutableMap().apply { put(location.id, true) }
    val progMap = getRegionProgressMap(player).toMutableMap().apply { put(regionId, min(100, progress + 12)) }
    val repMap = getStringIntMap(player.regionReputationJson).toMutableMap().apply {
        put(regionId, (this[regionId] ?: 0) + 15)
    }

    var nextPlayer = player.copy(
        energy = player.energy - location.energyCost,
        visitedLocationsJson = encodeBoolMap(visited),
        regionProgressJson = encodeIntMap(progMap),
        regionReputationJson = encodeIntMap(repMap)
    )
    val nextInv = inventory.toMutableMap()
    val maxHp = getPlayerMaxHp(nextPlayer, itemsById)
    val toasts = mutableListOf<String>()
    val outcomeDesc: String

    when (location.type) {
        LocationEventType.SHRINE -> {
            val xp = 20L + region.unlockLevel * 4L
            val healedHp = min(maxHp, nextPlayer.hp + 15)
            val leveled = applyXp(nextPlayer, xp, healedHp, itemsById)
            nextPlayer = nextPlayer.copy(
                heroLevel = leveled.level, xp = leveled.xp, hp = leveled.hp,
                attack = leveled.attack, defense = leveled.defense
            )
            toasts.addAll(leveled.unlockToasts)
            outcomeDesc = "Kuil ${location.name}: +15 HP pulih & +$xp XP (+15 Reputasi)!"
        }
        LocationEventType.CAVE -> {
            val matId = region.materialIds[random.nextInt(region.materialIds.size)]
            nextInv[matId] = (nextInv[matId] ?: 0) + 2
            val matName = resolveItemById(matId, itemsById)?.name ?: matId
            outcomeDesc = "Gua ${location.name}: Menemukan 2x $matName (+15 Reputasi)!"
        }
        LocationEventType.VILLAGE -> {
            val money = 22_000L + region.unlockLevel * 3_500L
            nextPlayer = nextPlayer.copy(money = nextPlayer.money + money, totalMoneyEarned = nextPlayer.totalMoneyEarned + money)
            outcomeDesc = "Desa ${location.name}: Jasa bantu warga +${formatRupiah(money)} (+15 Reputasi)!"
        }
        LocationEventType.CAMP -> {
            val xp = 18L + region.unlockLevel * 3L
            val maxEnergy = getPlayerMaxEnergy(nextPlayer)
            val restEnergy = min(maxEnergy, nextPlayer.energy + 6)
            val leveled = applyXp(nextPlayer, xp, nextPlayer.hp, itemsById)
            nextPlayer = nextPlayer.copy(
                energy = restEnergy, heroLevel = leveled.level, xp = leveled.xp, hp = leveled.hp,
                attack = leveled.attack, defense = leveled.defense
            )
            toasts.addAll(leveled.unlockToasts)
            outcomeDesc = "Kemah ${location.name}: Latihan ringan +$xp XP & +6 Energi (+15 Reputasi)!"
        }
        LocationEventType.RUIN -> {
            val matId = region.materialIds.getOrElse(1) { region.materialIds.first() }
            nextInv[matId] = (nextInv[matId] ?: 0) + 1
            val bonusMoney = 16_000L + region.unlockLevel * 2_500L
            nextPlayer = nextPlayer.copy(money = nextPlayer.money + bonusMoney, totalMoneyEarned = nextPlayer.totalMoneyEarned + bonusMoney)
            val matName = resolveItemById(matId, itemsById)?.name ?: matId
            outcomeDesc = "Reruntuhan ${location.name}: +1 $matName & +${formatRupiah(bonusMoney)} (+15 Reputasi)!"
        }
        LocationEventType.HIDDEN -> {
            val revMap = getStringBoolMap(nextPlayer.revealedHiddenRegionsJson).toMutableMap().apply { put(regionId, true) }
            val xp = 35L + region.unlockLevel * 5L
            val money = 35_000L + region.unlockLevel * 5_000L
            nextInv["pot_fury"] = (nextInv["pot_fury"] ?: 0) + 1
            val withMoney = nextPlayer.copy(
                revealedHiddenRegionsJson = encodeBoolMap(revMap),
                money = nextPlayer.money + money,
                totalMoneyEarned = nextPlayer.totalMoneyEarned + money
            )
            val leveled = applyXp(withMoney, xp, withMoney.hp, itemsById)
            nextPlayer = withMoney.copy(
                heroLevel = leveled.level, xp = leveled.xp, hp = leveled.hp,
                attack = leveled.attack, defense = leveled.defense
            )
            toasts.addAll(leveled.unlockToasts)
            outcomeDesc = "Lokasi Rahasia ${location.name}: +${formatRupiah(money)}, +$xp XP & 1x Eliksir Fokus!"
        }
    }

    val streakRes = applyDailyActionStreak(nextPlayer)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)
    return EngineMutation(
        ok = true,
        message = outcomeDesc,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("FANTASY" to outcomeDesc) + streakRes.logs + goalRes.logs,
        unlockToasts = toasts + streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.useMapFragment(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    regionId: String
): EngineMutation {
    val region = GameCatalog.regionsById[regionId]
        ?: return EngineMutation(false, "Wilayah tujuan tidak ditemukan.", player, inventory, emptyList())
    val qty = inventory["item_map_fragment"] ?: 0
    if (qty <= 0) {
        return EngineMutation(false, "Kamu tidak memiliki Fragmen Peta Rahasia.", player, inventory, emptyList())
    }
    if (player.heroLevel < region.unlockLevel) {
        return EngineMutation(false, "Wilayah ${region.name} belum terbuka.", player, inventory, emptyList())
    }
    val nextInv = inventory.toMutableMap()
    if (qty <= 1) nextInv.remove("item_map_fragment") else nextInv["item_map_fragment"] = qty - 1

    val revMap = getStringBoolMap(player.revealedHiddenRegionsJson).toMutableMap().apply { put(regionId, true) }
    val progMap = getRegionProgressMap(player).toMutableMap()
    progMap[regionId] = min(100, (progMap[regionId] ?: 0) + 20)

    val nextPlayer = player.copy(
        revealedHiddenRegionsJson = encodeBoolMap(revMap),
        regionProgressJson = encodeIntMap(progMap)
    )
    val msg = "Fragmen Peta menyingkap lokasi & misi tersembunyi di ${region.name} (+20% progres peta)!"
    val streakRes = applyDailyActionStreak(nextPlayer)
    val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("FANTASY" to msg) + streakRes.logs + goalRes.logs,
        unlockToasts = streakRes.unlockToasts,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.claimReputationMilestone(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    regionId: String
): EngineMutation {
    val region = GameCatalog.regionsById[regionId]
        ?: return EngineMutation(false, "Wilayah tidak ditemukan.", player, inventory, emptyList())
    val claimedMap = getStringBoolMap(player.regionRepMilestonesJson).toMutableMap()
    if (claimedMap[regionId] == true) {
        return EngineMutation(false, "Hadiah reputasi wilayah ini sudah diklaim.", player, inventory, emptyList())
    }
    val rep = getStringIntMap(player.regionReputationJson)[regionId] ?: 0
    if (rep < GameConfig.REGION_REP_MILESTONE) {
        return EngineMutation(false, "Butuh ${GameConfig.REGION_REP_MILESTONE} Reputasi di ${region.name} (saat ini $rep).", player, inventory, emptyList())
    }
    val rewardMoney = 50_000L + region.unlockLevel * 5_000L
    val nextInv = inventory.toMutableMap().apply { put("scr_treasure", (this["scr_treasure"] ?: 0) + 1) }
    claimedMap[regionId] = true
    val nextPlayer = player.copy(
        money = player.money + rewardMoney,
        totalMoneyEarned = player.totalMoneyEarned + rewardMoney,
        regionRepMilestonesJson = encodeBoolMap(claimedMap)
    )
    val msg = "Reputasi ${region.name} dihargai! Menerima ${formatRupiah(rewardMoney)} & 1x Gulungan Pemburu Harta."
    val goalRes = evaluateGoalsAndEnding(nextPlayer, nextInv, itemsById)
    return EngineMutation(
        ok = true,
        message = msg,
        player = goalRes.player,
        updatedInventory = goalRes.inventory,
        logs = listOf("FANTASY" to msg) + goalRes.logs,
        completedGoalTitles = goalRes.completedTitles,
        endingTriggered = goalRes.endingTriggered
    )
}

fun GameEngine.buyCompanion(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    companionId: String
): EngineMutation {
    val comp = ExpansionCatalog.companions.find { it.id == companionId }
        ?: return EngineMutation(false, "Rekan tidak ditemukan.", player, inventory, emptyList())
    val owned = getStringList(player.ownedCompanionsJson)
    if (owned.contains(companionId)) {
        return EngineMutation(false, "${comp.name} sudah bergabung bersamamu.", player, inventory, emptyList())
    }
    if (player.money < comp.price) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(comp.price)}).", player, inventory, emptyList())
    }
    val nextPlayer = player.copy(
        money = player.money - comp.price,
        ownedCompanionsJson = encodeStringList(owned + companionId),
        activeCompanionId = player.activeCompanionId ?: companionId
    )
    val msg = "Rekrut Rekan baru: ${comp.name} (${comp.bonusLabel})!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.setActiveCompanion(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    companionId: String?
): EngineMutation {
    val owned = getStringList(player.ownedCompanionsJson)
    if (companionId != null && !owned.contains(companionId)) {
        return EngineMutation(false, "Kamu belum memiliki rekan tersebut.", player, inventory, emptyList())
    }
    val comp = companionId?.let { cid -> ExpansionCatalog.companions.find { it.id == cid } }
    val nextPlayer = player.copy(activeCompanionId = companionId)
    val msg = comp?.let { "${it.name} kini menemani pertempuran (${it.bonusLabel})." } ?: "Rekan pendamping diistirahatkan."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.useVillageHealer(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>
): EngineMutation {
    val maxHp = getPlayerMaxHp(player, itemsById)
    if (player.hp >= maxHp && !player.mustRest) {
        return EngineMutation(false, "HP pahlawan sudah penuh.", player, inventory, emptyList())
    }
    if (player.money < GameConfig.VILLAGE_HEALER_COST) {
        return EngineMutation(false, "Biaya tabib desa ${formatRupiah(GameConfig.VILLAGE_HEALER_COST)}.", player, inventory, emptyList())
    }
    val nextPlayer = player.copy(
        money = player.money - GameConfig.VILLAGE_HEALER_COST,
        hp = maxHp,
        mustRest = false
    )
    val msg = "Tabib Desa memulihkan HP pahlawan hingga penuh ($maxHp/$maxHp) (-${formatRupiah(GameConfig.VILLAGE_HEALER_COST)})."
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.useVillageTrainer(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    stat: String
): EngineMutation {
    val count = player.trainerBoostCount
    if (count >= GameConfig.MAX_TRAINER_BOOSTS) {
        return EngineMutation(false, "Latihan Pelatih Veteran sudah mencapai batas (${GameConfig.MAX_TRAINER_BOOSTS}x).", player, inventory, emptyList())
    }
    val cost = getTrainerBoostCost(count)
    if (player.money < cost) {
        return EngineMutation(false, "Biaya latihan butuh ${formatRupiah(cost)}.", player, inventory, emptyList())
    }
    val nextPlayer = player.copy(
        money = player.money - cost,
        attack = if (stat == "ATK") player.attack + 2 else player.attack,
        defense = if (stat == "DEF") player.defense + 2 else player.defense,
        trainerBoostCount = count + 1
    )
    val msg = "Latihan Veteran (${count + 1}/${GameConfig.MAX_TRAINER_BOOSTS}): +2 ${if (stat == "ATK") "Serangan" else "Pertahanan"} permanen (-${formatRupiah(cost)})!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.buyVillageMerchantItem(
    player: PlayerEntity,
    inventory: Map<String, Int>,
    itemsById: Map<String, ItemEntity>,
    itemId: String
): EngineMutation {
    val entry = getVillageMerchantStock(player.day, itemsById).find { it.item.id == itemId }
        ?: return EngineMutation(false, "Barang tidak tersedia di stok Pedagang Desa hari ini.", player, inventory, emptyList())
    return buyItem(player, inventory, itemsById, itemId, entry.price)
}

fun GameEngine.upgradeHomeLuxury(
    player: PlayerEntity,
    inventory: Map<String, Int>
): EngineMutation {
    val home = getHomeState(player)
    if (home.tier == null) {
        return EngineMutation(false, "Beli rumah terlebih dahulu sebelum meningkatkan kemewahan.", player, inventory, emptyList())
    }
    val curLv = player.homeLuxuryLevel
    if (curLv >= 10) {
        return EngineMutation(false, "Kemewahan Rumah sudah mencapai tingkat puncak (Lv 10).", player, inventory, emptyList())
    }
    val cost = getHomeLuxuryCost(curLv)
    if (player.money < cost) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(cost)}).", player, inventory, emptyList())
    }
    val nextLv = curLv + 1
    val nextPlayer = player.copy(money = player.money - cost, homeLuxuryLevel = nextLv)
    val msg = "Renovasi Kemewahan Rumah ke Lv $nextLv (-${formatRupiah(cost)}): +8 Max Energi, +5% XP Belajar & +4 Slot Gudang!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}

fun GameEngine.upgradeBusinessFranchise(
    player: PlayerEntity,
    inventory: Map<String, Int>
): EngineMutation {
    if (getOwnedBusinesses(player).isEmpty()) {
        return EngineMutation(false, "Bangun minimal 1 usaha desa sebelum membuka Jaringan Waralaba.", player, inventory, emptyList())
    }
    val curLv = player.businessFranchiseLevel
    if (curLv >= 10) {
        return EngineMutation(false, "Jaringan Waralaba sudah mencapai tingkat puncak (Lv 10).", player, inventory, emptyList())
    }
    val cost = getBusinessFranchiseCost(curLv)
    if (player.money < cost) {
        return EngineMutation(false, "Uang tidak cukup (${formatRupiah(cost)}).", player, inventory, emptyList())
    }
    val nextLv = curLv + 1
    val nextPlayer = player.copy(money = player.money - cost, businessFranchiseLevel = nextLv)
    val msg = "Ekspansi Jaringan Waralaba ke Lv $nextLv (-${formatRupiah(cost)}): Pendapatan seluruh usaha +${nextLv * 35}%!"
    return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
}
