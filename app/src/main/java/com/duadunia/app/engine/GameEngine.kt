package com.duadunia.app.engine

import com.duadunia.app.config.BountyTargetType
import com.duadunia.app.config.BusinessIncomeBreakdown
import com.duadunia.app.config.DailyBountyState
import com.duadunia.app.config.DailyIncomeSummary
import com.duadunia.app.config.DungeonRunState
import com.duadunia.app.config.EnemyType
import com.duadunia.app.config.ExpansionCatalog
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.GoalDefinition
import com.duadunia.app.config.GoalType
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuestDifficulty
import com.duadunia.app.config.QuickTaskType
import com.duadunia.app.config.RandomEventDefinition
import com.duadunia.app.config.RecipeIngredient
import com.duadunia.app.config.SkillId
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WeatherType
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class BattleReport(
    val questId: String,
    val questName: String,
    val enemies: String,
    val enemyType: EnemyType,
    val flavorText: String,
    val difficulty: QuestDifficulty,
    val won: Boolean,
    val heroPower: Int,
    val questTarget: Int,
    val winChancePercent: Int,
    val damageTaken: Int,
    val xpGained: Int,
    val leveledUp: Boolean,
    val newLevel: Int,
    val lootDropped: ItemEntity?,
    val bonusLoot: ItemEntity?,
    val rareLootDropped: ItemEntity?,
    val shieldTriggered: Boolean,
    val lootSummary: String,
    val fantasyEventText: String?
)

data class ExploreOutcome(
    val type: String, // "MATERIAL", "ENEMY", "EVENT", "HIDDEN_PATH", "NOTHING"
    val title: String,
    val description: String,
    val progressGain: Int,
    val regionCompletedNow: Boolean
)

data class MarketDeal(
    val item: ItemEntity,
    val discountPct: Int,
    val discountedPrice: Int
)

enum class PriceTrend { UP, DOWN, NORMAL }

data class OnlinePriceInfo(
    val unitPrice: Int,
    val multiplier: Double,
    val trend: PriceTrend,
    val negotiationBonusPct: Int
)

data class GearUpgradeSpec(
    val slot: String, // "weapon" or "armor"
    val currentTier: Int,
    val nextTier: Int,
    val moneyCost: Int,
    val energyCost: Int,
    val ingredients: List<RecipeIngredient>,
    val powerGain: Int
)

data class BestiaryBonuses(
    val attackBonus: Int,
    val defenseBonus: Int,
    val maxHpBonus: Int,
    val winPctBonus: Int
)

data class GoalProgress(
    val current: Int,
    val target: Int,
    val completed: Boolean
)

data class EngineMutation(
    val ok: Boolean,
    val message: String,
    val player: PlayerEntity,
    val updatedInventory: Map<String, Int>,
    val logs: List<Pair<String, String>>, // Pair(world, text)
    val battleReport: BattleReport? = null,
    val battleRecord: BattleHistoryEntity? = null,
    val exploreOutcome: ExploreOutcome? = null,
    val unlockToasts: List<String> = emptyList(),
    val completedGoalTitles: List<String> = emptyList(),
    val endingTriggered: Boolean = false
)

class GameEngine(internal val random: Random = Random.Default) {

    fun formatRupiah(amount: Int): String {
        val nf = NumberFormat.getIntegerInstance(Locale("id", "ID"))
        return "Rp ${nf.format(max(0, amount))}"
    }

    fun formatCompactRupiah(amount: Int): String {
        val safe = max(0, amount)
        return when {
            safe >= 1_000_000 -> {
                val whole = safe / 1_000_000
                val tenth = (safe % 1_000_000) / 100_000
                if (tenth == 0) "Rp ${whole}jt" else "Rp ${whole},${tenth}jt"
            }
            safe >= 1_000 -> "Rp ${safe / 1_000}rb"
            else -> "Rp $safe"
        }
    }

    // ---- Skill & JSON State Parsers ----

    fun getSkillXpToNextLevel(level: Int): Int {
        return GameConfig.SKILL_BASE_XP + max(0, level - 1) * GameConfig.SKILL_XP_STEP
    }

    fun getSkillLevel(player: PlayerEntity, skillId: SkillId): Int = when (skillId) {
        SkillId.FITNESS -> player.fitnessLevel.coerceAtLeast(1)
        SkillId.COOKING -> player.cookingLevel.coerceAtLeast(1)
        SkillId.CRAFTING -> player.craftingLevel.coerceAtLeast(1)
        SkillId.NEGOTIATION -> player.negotiationLevel.coerceAtLeast(1)
    }

    fun getSkillXp(player: PlayerEntity, skillId: SkillId): Int = when (skillId) {
        SkillId.FITNESS -> player.fitnessXp.coerceAtLeast(0)
        SkillId.COOKING -> player.cookingXp.coerceAtLeast(0)
        SkillId.CRAFTING -> player.craftingXp.coerceAtLeast(0)
        SkillId.NEGOTIATION -> player.negotiationXp.coerceAtLeast(0)
    }

    fun getRegionProgressMap(player: PlayerEntity): Map<String, Int> {
        val out = GameCatalog.regions.associate { it.id to 0 }.toMutableMap()
        runCatching {
            val obj = JSONObject(player.regionProgressJson.ifBlank { "{}" })
            obj.keys().forEach { key ->
                out[key] = obj.optInt(key, 0).coerceIn(0, 100)
            }
        }
        return out
    }

    internal fun encodeIntMap(map: Map<String, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun getRegionBossClearedMap(player: PlayerEntity): Map<String, Boolean> {
        val out = GameCatalog.regions.associate { it.id to false }.toMutableMap()
        runCatching {
            val obj = JSONObject(player.regionBossClearedJson.ifBlank { "{}" })
            obj.keys().forEach { key ->
                out[key] = obj.optBoolean(key, false)
            }
        }
        return out
    }

    internal fun encodeBoolMap(map: Map<String, Boolean>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k, v) }
        return obj.toString()
    }

    fun getBestiaryMap(player: PlayerEntity): Map<EnemyType, Int> {
        val out = EnemyType.entries.associateWith { 0 }.toMutableMap()
        runCatching {
            val obj = JSONObject(player.bestiaryJson.ifBlank { "{}" })
            EnemyType.entries.forEach { et ->
                if (obj.has(et.name)) {
                    out[et] = obj.optInt(et.name, 0).coerceAtLeast(0)
                }
            }
        }
        return out
    }

    private fun encodeBestiaryMap(map: Map<EnemyType, Int>): String {
        val obj = JSONObject()
        map.forEach { (k, v) -> obj.put(k.name, v) }
        return obj.toString()
    }

    fun getBestiaryMilestonesMap(player: PlayerEntity): Map<String, Boolean> {
        val out = mutableMapOf<String, Boolean>()
        runCatching {
            val obj = JSONObject(player.bestiaryMilestonesJson.ifBlank { "{}" })
            obj.keys().forEach { key ->
                out[key] = obj.optBoolean(key, false)
            }
        }
        return out
    }

    fun getBestiaryBonuses(player: PlayerEntity): BestiaryBonuses {
        val unlocked = getBestiaryMilestonesMap(player)
        var atk = 0
        var def = 0
        var hp = 0
        var winPct = 0
        GameCatalog.bestiaryMilestones.forEach { m ->
            if (unlocked[m.id] == true) {
                atk += m.attackBonus
                def += m.defenseBonus
                hp += m.maxHpBonus
                winPct += m.winPctBonus
            }
        }
        return BestiaryBonuses(atk, def, hp, winPct)
    }

    fun generateDailyBounties(day: Int): List<DailyBountyState> {
        val enemies = listOf(EnemyType.GOBLIN, EnemyType.BEAST, EnemyType.UNDEAD, EnemyType.GOLEM, EnemyType.DRAGON)
        val poolIndex = (day - 1).coerceAtLeast(0) % 3
        val primaryEnemy = enemies[(day - 1).coerceAtLeast(0) % enemies.size]
        val secondaryEnemy = enemies[(day + 1).coerceAtLeast(0) % enemies.size]
        val enemyTarget = if (poolIndex == 2) secondaryEnemy else primaryEnemy
        val enemyLabel = GameCatalog.enemyLabels[enemyTarget] ?: enemyTarget.name

        return listOf(
            DailyBountyState(
                id = "bounty_${day}_slay",
                title = "Buruan Guild: $enemyLabel",
                description = "Kalahkan 2 $enemyLabel di misi, jelajah, atau dungeon hari ini.",
                targetType = BountyTargetType.DEFEAT_ENEMY,
                enemyType = enemyTarget,
                targetCount = 2,
                currentCount = 0,
                rewardMoney = 38_000,
                rewardXp = 30,
                rewardItemId = "mat_ancient_ore",
                claimed = false
            ),
            DailyBountyState(
                id = "bounty_${day}_explore",
                title = "Pemetaan Wilayah",
                description = "Lakukan aksi Jelajahi sebanyak 2 kali di peta Fantasi.",
                targetType = BountyTargetType.EXPLORE_REGION,
                enemyType = null,
                targetCount = 2,
                currentCount = 0,
                rewardMoney = 30_000,
                rewardXp = 25,
                rewardItemId = "mat_forest_herb",
                claimed = false
            ),
            DailyBountyState(
                id = "bounty_${day}_quest",
                title = "Penjaga Perdamaian",
                description = "Menangkan 2 misi apa saja di Dunia Pedang & Sihir.",
                targetType = BountyTargetType.WIN_QUEST,
                enemyType = null,
                targetCount = 2,
                currentCount = 0,
                rewardMoney = 45_000,
                rewardXp = 40,
                rewardItemId = "pot_healing",
                claimed = false
            )
        )
    }

    fun getBounties(player: PlayerEntity): List<DailyBountyState> {
        if (player.bountyDay != player.day) {
            return generateDailyBounties(player.day)
        }
        val parsed = mutableListOf<DailyBountyState>()
        runCatching {
            val arr = JSONArray(player.bountiesJson.ifBlank { "[]" })
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                val targetType = BountyTargetType.valueOf(obj.getString("targetType"))
                val enemyStr = obj.optString("enemyType", "")
                val enemyType = if (enemyStr.isNotBlank()) EnemyType.valueOf(enemyStr) else null
                parsed.add(
                    DailyBountyState(
                        id = obj.getString("id"),
                        title = obj.getString("title"),
                        description = obj.getString("description"),
                        targetType = targetType,
                        enemyType = enemyType,
                        targetCount = obj.getInt("targetCount"),
                        currentCount = obj.getInt("currentCount"),
                        rewardMoney = obj.getInt("rewardMoney"),
                        rewardXp = obj.getInt("rewardXp"),
                        rewardItemId = obj.optString("rewardItemId", "").ifBlank { null },
                        claimed = obj.optBoolean("claimed", false)
                    )
                )
            }
        }
        return if (parsed.isNotEmpty()) parsed else generateDailyBounties(player.day)
    }

    private fun encodeBounties(bounties: List<DailyBountyState>): String {
        val arr = JSONArray()
        bounties.forEach { b ->
            val obj = JSONObject()
            obj.put("id", b.id)
            obj.put("title", b.title)
            obj.put("description", b.description)
            obj.put("targetType", b.targetType.name)
            obj.put("enemyType", b.enemyType?.name ?: "")
            obj.put("targetCount", b.targetCount)
            obj.put("currentCount", b.currentCount)
            obj.put("rewardMoney", b.rewardMoney)
            obj.put("rewardXp", b.rewardXp)
            obj.put("rewardItemId", b.rewardItemId ?: "")
            obj.put("claimed", b.claimed)
            arr.put(obj)
        }
        return arr.toString()
    }

    fun getDungeonState(player: PlayerEntity): DungeonRunState {
        var result = DungeonRunState()
        runCatching {
            val obj = JSONObject(player.dungeonJson.ifBlank { "{}" })
            if (obj.has("active")) {
                val lootArr = obj.optJSONArray("accumulatedLootIds") ?: JSONArray()
                val lootIds = buildList {
                    for (i in 0 until lootArr.length()) {
                        add(lootArr.getString(i))
                    }
                }
                result = DungeonRunState(
                    active = obj.optBoolean("active", false),
                    floor = obj.optInt("floor", 0),
                    maxFloors = obj.optInt("maxFloors", 3),
                    awaitingChoice = obj.optBoolean("awaitingChoice", false),
                    accumulatedMoney = obj.optInt("accumulatedMoney", 0),
                    accumulatedXp = obj.optInt("accumulatedXp", 0),
                    accumulatedLootIds = lootIds,
                    lastFloorText = obj.optString("lastFloorText", "")
                )
            }
        }
        return result
    }

    private fun encodeDungeonState(d: DungeonRunState): String {
        val obj = JSONObject()
        obj.put("active", d.active)
        obj.put("floor", d.floor)
        obj.put("maxFloors", d.maxFloors)
        obj.put("awaitingChoice", d.awaitingChoice)
        obj.put("accumulatedMoney", d.accumulatedMoney)
        obj.put("accumulatedXp", d.accumulatedXp)
        val arr = JSONArray()
        d.accumulatedLootIds.forEach { arr.put(it) }
        obj.put("accumulatedLootIds", arr)
        obj.put("lastFloorText", d.lastFloorText)
        return obj.toString()
    }

    // ---- Stat & Helper Formulas ----

    fun getEquippedAccessory(player: PlayerEntity, itemsById: Map<String, ItemEntity>): ItemEntity? {
        return player.accessoryId?.let { itemsById[it] }
    }

    fun getAccessoryLuckBonus(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val acc = getEquippedAccessory(player, itemsById) ?: return 0
        return if (acc.effectType == "ACC_LUCK") {
            if (acc.effectValue > 0) acc.effectValue else acc.power
        } else 0
    }

    fun getAccessoryMaxHpBonus(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val acc = getEquippedAccessory(player, itemsById) ?: return 0
        return if (acc.effectType == "ACC_MAX_HP") {
            if (acc.effectValue > 0) acc.effectValue else acc.power
        } else 0
    }

    fun getAccessoryLootBonus(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val acc = getEquippedAccessory(player, itemsById) ?: return 0
        return if (acc.effectType == "ACC_LOOT") {
            if (acc.effectValue > 0) acc.effectValue else acc.power
        } else 0
    }

    fun getGearUpgradePowerPerTier(craftingLevel: Int): Int {
        val extraLv15 = if (craftingLevel >= 15) 4 else 0
        return GameConfig.GEAR_UPGRADE_BASE_POWER + max(0, craftingLevel - 1) / 3 + extraLv15
    }

    fun getMealFocusWinBonusPct(cookingLevel: Int): Int {
        return min(15, 5 + ((max(1, cookingLevel) - 1) * 10) / 14)
    }

    fun getMealVitalityHpBuff(cookingLevel: Int): Int {
        return 15 + max(0, cookingLevel - 1) * 3
    }

    fun getNegotiationBonusPct(player: PlayerEntity): Int {
        val level = getSkillLevel(player, SkillId.NEGOTIATION)
        val extraLv15 = getSkillMilestoneBonuses(player).negotiationExtraSellPct
        return ((level - 1) * GameConfig.NEGOTIATION_BONUS_PER_LEVEL * 100).roundToInt() + extraLv15
    }

    fun getMaxHp(heroLevel: Int, accessoryHpBonus: Int = 0): Int {
        return GameConfig.BASE_MAX_HP + (heroLevel - 1) * GameConfig.HP_PER_LEVEL + accessoryHpBonus
    }

    fun getPlayerMaxHp(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val fitnessBonus = max(0, getSkillLevel(player, SkillId.FITNESS) - 1) * GameConfig.FITNESS_HP_PER_LEVEL
        val skillPerkHp = getSkillMilestoneBonuses(player).fitnessHpBonus
        val bestiaryBonus = getBestiaryBonuses(player).maxHpBonus
        val setHpBonus = getEquippedSetBonuses(player).maxHp
        return getMaxHp(player.heroLevel, getAccessoryMaxHpBonus(player, itemsById)) + fitnessBonus + skillPerkHp + bestiaryBonus + setHpBonus
    }

    fun getXpToNextLevel(heroLevel: Int): Int {
        return heroLevel * GameConfig.XP_PER_LEVEL_MULTIPLIER
    }

    fun getHeroPower(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val powerPerTier = getGearUpgradePowerPerTier(getSkillLevel(player, SkillId.CRAFTING))
        val weaponPower = (player.weaponId?.let { itemsById[it]?.power } ?: 0) +
            (if (player.weaponId != null) player.weaponUpgrade * powerPerTier else 0)
        val armorPower = (player.armorId?.let { itemsById[it]?.power } ?: 0) +
            (if (player.armorId != null) player.armorUpgrade * powerPerTier else 0)
        val bestiary = getBestiaryBonuses(player)
        val setBonuses = getEquippedSetBonuses(player)
        val companion = getActiveCompanion(player)
        val skillDef = getSkillMilestoneBonuses(player).fitnessDefBonus
        return player.attack + player.defense + weaponPower + armorPower +
            bestiary.attackBonus + bestiary.defenseBonus +
            setBonuses.attack + setBonuses.defense +
            (companion?.attackBonus ?: 0) + skillDef + player.strengthTonicBonus
    }

    fun getAvailableBossTier(player: PlayerEntity): Int {
        val tier = player.heroLevel / 5
        return if (tier > player.lastBossClearedTier) tier else 0
    }

    fun getQuestTargetDifficulty(quest: QuestDefinition, player: PlayerEntity): Int {
        val nightDelta = if (TimeOfDay.fromKey(player.timeOfDay) == TimeOfDay.NIGHT) 6 else 0
        if (quest.difficulty != QuestDifficulty.BOSS) return quest.baseDifficulty + nightDelta
        val tier = quest.bossTier ?: max(1, max(getAvailableBossTier(player), player.heroLevel / 5))
        return quest.baseDifficulty + tier * GameConfig.BOSS_DIFFICULTY_PER_TIER + nightDelta
    }

    fun getQuestSuggestedMinPower(quest: QuestDefinition, player: PlayerEntity): Int {
        val target = getQuestTargetDifficulty(quest, player)
        val baseHeroPower = GameConfig.INITIAL_ATTACK + GameConfig.INITIAL_DEFENSE
        return max(baseHeroPower, target - GameConfig.SUGGESTED_MIN_POWER_OFFSET)
    }

    fun calculateWinChance(
        heroPower: Int,
        questDifficulty: Int,
        hasPotionBonus: Boolean = false,
        accessoryLuckPct: Int = 0,
        extraWinBonusPct: Int = 0
    ): Double {
        val potionBonus = if (hasPotionBonus) GameConfig.POTION_WIN_CHANCE_BONUS else 0.0
        val luckBonus = (accessoryLuckPct + extraWinBonusPct) / 100.0
        val raw = GameConfig.BASE_WIN_CHANCE +
            (heroPower - questDifficulty) * GameConfig.POWER_DIFF_WEIGHT +
            potionBonus +
            luckBonus
        return raw.coerceIn(GameConfig.MIN_WIN_CHANCE, GameConfig.MAX_WIN_CHANCE)
    }

    fun getItemEquipSlot(item: ItemEntity): String? {
        if (!item.equipSlot.isNullOrBlank()) return item.equipSlot
        return when (item.type) {
            "weapon", "armor", "accessory" -> item.type
            else -> null
        }
    }

    fun isUsableItem(item: ItemEntity): Boolean {
        return item.type == "potion" || item.type == "scroll" || item.type == "food"
    }

    fun getItemEffectPreview(item: ItemEntity): String {
        val valNum = if (item.effectValue > 0) item.effectValue else item.power
        return when (item.effectType) {
            "ATTACK" -> "+$valNum Serangan"
            "DEFENSE" -> "+$valNum Pertahanan"
            "ACC_LUCK" -> "+$valNum% Keberuntungan (Peluang Menang)"
            "ACC_MAX_HP" -> "+$valNum Max HP"
            "ACC_LOOT" -> "+$valNum% Peluang Jarahan"
            "HEAL_HP" -> "Pulihkan +$valNum HP"
            "ANTIDOTE_CURE" -> "Pulihkan +$valNum HP & hilangkan status istirahat"
            "RESTORE_ENERGY" -> "Pulihkan +$valNum Energi"
            "FOOD_ENERGY" -> when (item.id) {
                "food_bento" -> "+$valNum Energi & +10 HP"
                "food_artisan_pie" -> "+$valNum Energi & +15 HP"
                else -> "+$valNum Energi"
            }
            "FOCUS_WIN" -> "+$valNum% Peluang Menang (1 misi)"
            "STRENGTH_TONIC" -> "+$valNum Power sementara (1 misi)"
            "LUCKY_CHARM" -> "+$valNum% Menang & Jarahan (1 misi)"
            "REPAIR_KIT" -> "+$valNum HP & +20 Energi"
            "TELEPORT_SCROLL" -> "-$valNum% Biaya Energi misi berikutnya"
            "MAP_FRAGMENT" -> "Singkap lokasi & misi rahasia (+$valNum% peta)"
            "SHIELD_SURVIVE" -> "Tahan 1 kekalahan tanpa luka"
            "TREASURE_LOOT" -> "+$valNum% Jarahan misi berikutnya"
            else -> when (item.type) {
                "weapon" -> "+${item.power} Serangan"
                "armor" -> "+${item.power} Pertahanan"
                else -> item.description
            }
        }
    }

    fun getGearUpgradeSpec(player: PlayerEntity, slot: String): GearUpgradeSpec? {
        val currentTier = if (slot == "weapon") player.weaponUpgrade else player.armorUpgrade
        if (currentTier >= GameConfig.MAX_GEAR_UPGRADE) return null
        val nextTier = currentTier + 1
        val craftingLv = getSkillLevel(player, SkillId.CRAFTING)
        val ingredients = mutableListOf(
            if (slot == "weapon") {
                RecipeIngredient("mat_ancient_ore", if (nextTier >= 3) 2 else 1)
            } else {
                RecipeIngredient("mat_beast_hide", if (nextTier >= 3) 2 else 1)
            }
        )
        if (nextTier >= 3) {
            ingredients.add(RecipeIngredient("mat_rune_shard", 1))
        }
        if (nextTier >= 4) {
            ingredients.add(RecipeIngredient("mat_shadow_dust", 1))
        }
        val baseMoneyCost = nextTier * 20_000
        val craftDiscount = getSkillMilestoneBonuses(player).craftingCostDiscountPct
        val smithDiscount = if ((getFriendsMap(player)[FriendId.SMITH] ?: 0) >= GameConfig.FRIEND_PERK_LEVEL) 15 else 0
        val bizDiscount = getOwnedBusinessPerks(player).gearUpgradeDiscountPct
        val totalDiscountPct = min(50, craftDiscount + smithDiscount + bizDiscount)
        val finalMoneyCost = max(4_000, (((baseMoneyCost * (100 - totalDiscountPct)) / 100.0) / 500.0).roundToInt() * 500)
        return GearUpgradeSpec(
            slot = slot,
            currentTier = currentTier,
            nextTier = nextTier,
            moneyCost = finalMoneyCost,
            energyCost = 12 + nextTier * 2,
            ingredients = ingredients,
            powerGain = getGearUpgradePowerPerTier(craftingLv)
        )
    }

    private fun deterministicHash(input: String): Int {
        var h = 2166136261L.toInt()
        for (ch in input) {
            h = h xor ch.code
            h *= 16777619
        }
        return abs(h)
    }

    fun getDailyMarketDeals(day: Int, itemsById: Map<String, ItemEntity>): List<MarketDeal> {
        val catalog = itemsById.values.filter { it.price > 0 }.sortedBy { it.id }
        if (catalog.isEmpty()) return emptyList()
        val discounts = listOf(20, 25, 30)
        val chosen = mutableListOf<MarketDeal>()
        val usedIds = mutableSetOf<String>()
        var offset = 0
        while (chosen.size < 3 && offset < catalog.size * 2) {
            val idx = deterministicHash("market_${day}_$offset") % catalog.size
            val item = catalog[idx]
            offset += 1
            if (usedIds.contains(item.id)) continue
            usedIds.add(item.id)
            val discountPct = discounts[chosen.size % discounts.size]
            val discountedPrice = max(1_000, (((item.price * (100 - discountPct)) / 100.0) / 500.0).roundToInt() * 500)
            chosen.add(MarketDeal(item, discountPct, discountedPrice))
        }
        return chosen
    }

    fun getEffectiveMarketDealPrice(deal: MarketDeal, player: PlayerEntity): Int {
        val negExtra = getSkillMilestoneBonuses(player).negotiationMarketExtraDiscountPct
        val merchantExtra = if ((getFriendsMap(player)[FriendId.MERCHANT] ?: 0) >= GameConfig.FRIEND_PERK_LEVEL) 10 else 0
        val extraPct = min(25, negExtra + merchantExtra)
        if (extraPct <= 0) return deal.discountedPrice
        return max(1_000, (((deal.discountedPrice * (100 - extraPct)) / 100.0) / 500.0).roundToInt() * 500)
    }

    fun getOnlinePriceInfo(item: ItemEntity, player: PlayerEntity): OnlinePriceInfo {
        val hash = deterministicHash("online_${player.day}_${item.id}")
        val step = hash % 14 // 0..13 -> 0.80..1.45
        val multiplier = 0.80 + step * 0.05
        val negotiationBonusPct = getNegotiationBonusPct(player)
        val caravanBonusPct = getOwnedBusinessPerks(player).lootSellBonusPct
        val negotiationMult = 1.0 + (negotiationBonusPct + caravanBonusPct) / 100.0
        val rawPrice = item.sellValue * multiplier * negotiationMult
        val unitPrice = max(500, (rawPrice / 500.0).roundToInt() * 500)
        val trend = when {
            multiplier >= 1.15 -> PriceTrend.UP
            multiplier <= 0.90 -> PriceTrend.DOWN
            else -> PriceTrend.NORMAL
        }
        return OnlinePriceInfo(unitPrice, multiplier, trend, negotiationBonusPct)
    }

    fun getEffectiveLootSellValue(item: ItemEntity, player: PlayerEntity): Int {
        return if (item.type == "loot" || item.type == "material") {
            val caravanBonusPct = getOwnedBusinessPerks(player).lootSellBonusPct
            val negotiationMult = 1.0 + (getNegotiationBonusPct(player) + caravanBonusPct) / 100.0
            max(500, ((item.sellValue * negotiationMult) / 500.0).roundToInt() * 500)
        } else {
            item.sellValue
        }
    }

    fun getGoalProgress(
        goal: GoalDefinition,
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): GoalProgress {
        val current = when (goal.type) {
            GoalType.FIRST_WEAPON -> {
                val hasWeapon = player.weaponId != null || inventory.any { (id, qty) ->
                    if (qty <= 0) false else {
                        val item = itemsById[id]
                        item != null && getItemEquipSlot(item) == "weapon"
                    }
                }
                if (hasWeapon) 1 else 0
            }
            GoalType.WIN_QUESTS -> min(goal.target, player.questsWon)
            GoalType.SAVE_MONEY -> min(goal.target, player.money)
            GoalType.HERO_LEVEL -> min(goal.target, player.heroLevel)
            GoalType.SURVIVE_DAYS -> min(goal.target, player.day)
            GoalType.DEFEAT_BOSS -> if (player.lastBossClearedTier >= 1) 1 else 0
        }
        return GoalProgress(current = current, target = goal.target, completed = current >= goal.target)
    }

    internal data class SkillXpResult(
        val player: PlayerEntity,
        val leveledUp: Boolean,
        val newLevel: Int
    )

    internal fun applySkillXp(
        player: PlayerEntity,
        skillId: SkillId,
        xpGain: Int,
        itemsById: Map<String, ItemEntity>
    ): SkillXpResult {
        var level = getSkillLevel(player, skillId)
        var xp = getSkillXp(player, skillId) + xpGain
        var leveledUp = false

        while (level < GameConfig.MAX_SKILL_LEVEL && xp >= getSkillXpToNextLevel(level)) {
            xp -= getSkillXpToNextLevel(level)
            level += 1
            leveledUp = true
        }
        if (level >= GameConfig.MAX_SKILL_LEVEL) {
            level = GameConfig.MAX_SKILL_LEVEL
            xp = 0
        }

        var nextPlayer = when (skillId) {
            SkillId.FITNESS -> player.copy(fitnessLevel = level, fitnessXp = xp)
            SkillId.COOKING -> player.copy(cookingLevel = level, cookingXp = xp)
            SkillId.CRAFTING -> player.copy(craftingLevel = level, craftingXp = xp)
            SkillId.NEGOTIATION -> player.copy(negotiationLevel = level, negotiationXp = xp)
        }
        if (skillId == SkillId.FITNESS && leveledUp) {
            val newMax = getPlayerMaxHp(nextPlayer, itemsById)
            nextPlayer = nextPlayer.copy(hp = min(newMax, nextPlayer.hp + GameConfig.FITNESS_HP_PER_LEVEL))
        }
        return SkillXpResult(nextPlayer, leveledUp, level)
    }

    internal data class BestiaryUpdateResult(
        val player: PlayerEntity,
        val logs: List<Pair<String, String>>,
        val unlockToasts: List<String>
    )

    internal fun recordEnemyDefeatAndBounties(
        player: PlayerEntity,
        enemyType: EnemyType?,
        wonQuest: Boolean = false,
        explored: Boolean = false
    ): BestiaryUpdateResult {
        var nextPlayer = player
        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()

        if (enemyType != null) {
            val bestiary = getBestiaryMap(nextPlayer).toMutableMap()
            val nextCount = (bestiary[enemyType] ?: 0) + 1
            bestiary[enemyType] = nextCount

            val unlocked = getBestiaryMilestonesMap(nextPlayer).toMutableMap()
            GameCatalog.bestiaryMilestones.forEach { m ->
                if (m.enemyType == enemyType && nextCount >= m.targetKills && unlocked[m.id] != true) {
                    unlocked[m.id] = true
                    val msg = "Bestiary Terbuka: ${m.label} (${m.bonusText})!"
                    toasts.add(msg)
                    logs.add("FANTASY" to msg)
                }
            }
            nextPlayer = nextPlayer.copy(
                bestiaryJson = encodeBestiaryMap(bestiary),
                bestiaryMilestonesJson = encodeBoolMap(unlocked)
            )
        }

        val currentBounties = getBounties(nextPlayer)
        val updatedBounties = currentBounties.map { b ->
            if (b.claimed || b.currentCount >= b.targetCount) {
                b
            } else {
                val inc = when {
                    b.targetType == BountyTargetType.DEFEAT_ENEMY && enemyType != null && b.enemyType == enemyType -> 1
                    b.targetType == BountyTargetType.EXPLORE_REGION && explored -> 1
                    b.targetType == BountyTargetType.WIN_QUEST && wonQuest -> 1
                    else -> 0
                }
                if (inc > 0) b.copy(currentCount = min(b.targetCount, b.currentCount + inc)) else b
            }
        }
        nextPlayer = nextPlayer.copy(
            bountyDay = nextPlayer.day,
            bountiesJson = encodeBounties(updatedBounties)
        )

        return BestiaryUpdateResult(nextPlayer, logs, toasts)
    }

    internal data class StreakResult(
        val player: PlayerEntity,
        val logs: List<Pair<String, String>>,
        val unlockToasts: List<String>
    )

    internal fun applyDailyActionStreak(player: PlayerEntity): StreakResult {
        if (player.lastActionDay == player.day) {
            return StreakResult(player, emptyList(), emptyList())
        }
        val isConsecutive =
            player.lastActionDay == player.day - 1 || (player.lastActionDay == 0 && player.day == 1)
        val nextStreak = if (isConsecutive) player.dailyStreak + 1 else 1
        var nextEnergy = player.energy
        var nextCosmetic = player.streakCosmeticUnlocked
        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()

        if (nextStreak >= GameConfig.STREAK_THRESHOLD_DAYS) {
            nextEnergy = min(GameConfig.MAX_ENERGY, nextEnergy + GameConfig.STREAK_ENERGY_BONUS)
            if (!nextCosmetic) {
                nextCosmetic = true
                val msg = "Runtun ${GameConfig.STREAK_THRESHOLD_DAYS} Hari tercapai! Gelar kosmetik \"${GameConfig.STREAK_COSMETIC_TITLE}\" terbuka & bonus +${GameConfig.STREAK_ENERGY_BONUS} Energi harian aktif."
                logs.add("REAL" to msg)
                toasts.add("Gelar kosmetik \"${GameConfig.STREAK_COSMETIC_TITLE}\" terbuka!")
            } else {
                logs.add("REAL" to "Bonus Runtun Harian ($nextStreak hari): +${GameConfig.STREAK_ENERGY_BONUS} Energi.")
            }
        }

        return StreakResult(
            player = player.copy(
                dailyStreak = nextStreak,
                lastActionDay = player.day,
                energy = nextEnergy,
                streakCosmeticUnlocked = nextCosmetic
            ),
            logs = logs,
            unlockToasts = toasts
        )
    }

    internal data class GoalsEvalResult(
        val player: PlayerEntity,
        val inventory: Map<String, Int>,
        val logs: List<Pair<String, String>>,
        val completedTitles: List<String>,
        val endingTriggered: Boolean
    )

    internal fun evaluateGoalsAndEnding(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): GoalsEvalResult {
        var nextPlayer = player
        val nextInv = inventory.toMutableMap()
        val extraLogs = mutableListOf<Pair<String, String>>()
        val completedTitles = mutableListOf<String>()
        var endingTriggered = false

        while (nextPlayer.activeGoalIndex < GameCatalog.goals.size) {
            val goal = GameCatalog.goals[nextPlayer.activeGoalIndex]
            val prog = getGoalProgress(goal, nextPlayer, nextInv, itemsById)
            if (!prog.completed) break

            var updatedMoney = nextPlayer.money
            var updatedEarned = nextPlayer.totalMoneyEarned
            var updatedWeapon = nextPlayer.weaponId
            var updatedArmor = nextPlayer.armorId
            var updatedAccessory = nextPlayer.accessoryId

            if (goal.reward.money > 0) {
                updatedMoney += goal.reward.money
                updatedEarned += goal.reward.money
            }
            goal.reward.itemId?.let { itemId ->
                nextInv[itemId] = (nextInv[itemId] ?: 0) + goal.reward.itemQty
                val item = itemsById[itemId]
                val slot = item?.let { getItemEquipSlot(it) }
                if (slot == "weapon" && updatedWeapon == null) {
                    updatedWeapon = item.id
                } else if (slot == "armor" && updatedArmor == null) {
                    updatedArmor = item.id
                } else if (slot == "accessory" && updatedAccessory == null) {
                    updatedAccessory = item.id
                }
            }

            val nextEndingShown = if (goal.isFinal && !nextPlayer.endingShown) {
                endingTriggered = true
                true
            } else {
                nextPlayer.endingShown
            }

            nextPlayer = nextPlayer.copy(
                money = updatedMoney,
                totalMoneyEarned = updatedEarned,
                weaponId = updatedWeapon,
                armorId = updatedArmor,
                accessoryId = updatedAccessory,
                activeGoalIndex = nextPlayer.activeGoalIndex + 1,
                endingShown = nextEndingShown
            )

            completedTitles.add(goal.title)
            val world = when (goal.type) {
                GoalType.FIRST_WEAPON, GoalType.SAVE_MONEY, GoalType.SURVIVE_DAYS -> "REAL"
                else -> "FANTASY"
            }
            extraLogs.add(world to "Tujuan tercapai: ${goal.title}! Hadiah: ${goal.reward.label}.")
        }

        return GoalsEvalResult(
            player = nextPlayer,
            inventory = nextInv,
            logs = extraLogs,
            completedTitles = completedTitles,
            endingTriggered = endingTriggered
        )
    }

    internal fun pickRandomEvent(world: String, lastEventId: String?): RandomEventDefinition? {
        val candidates = GameCatalog.randomEvents.filter { it.world == world }
        if (candidates.isEmpty()) return null
        val filtered = if (candidates.size > 1) candidates.filter { it.id != lastEventId } else candidates
        return filtered[random.nextInt(filtered.size)]
    }

    private fun pickBusinessEvent(lastEventId: String?): RandomEventDefinition? {
        val candidates = ExpansionCatalog.businessEvents
        if (candidates.isEmpty()) return null
        val filtered = if (candidates.size > 1) candidates.filter { it.id != lastEventId } else candidates
        return filtered[random.nextInt(filtered.size)]
    }

    private fun rollWeather(): String {
        val r = random.nextDouble()
        return when {
            r < 0.55 -> WeatherType.CLEAR.key
            r < 0.80 -> WeatherType.RAIN.key
            else -> WeatherType.FOG.key
        }
    }

    internal data class LevelUpResult(
        val level: Int,
        val xp: Int,
        val attack: Int,
        val defense: Int,
        val hp: Int,
        val leveledUp: Boolean,
        val unlockToasts: List<String>
    )

    internal fun applyXp(
        player: PlayerEntity,
        xpGained: Int,
        currentHp: Int,
        itemsById: Map<String, ItemEntity>
    ): LevelUpResult {
        var nextLevel = player.heroLevel
        var nextXp = player.xp + xpGained
        var nextAttack = player.attack
        var nextDefense = player.defense
        var nextHp = currentHp
        var leveledUp = false
        val toasts = mutableListOf<String>()

        while (nextXp >= getXpToNextLevel(nextLevel)) {
            nextXp -= getXpToNextLevel(nextLevel)
            val prevLevel = nextLevel
            nextLevel += 1
            nextAttack += GameConfig.ATTACK_PER_LEVEL
            nextDefense += GameConfig.DEFENSE_PER_LEVEL
            nextHp = getPlayerMaxHp(player.copy(heroLevel = nextLevel), itemsById)
            leveledUp = true

            if (prevLevel < 2 && nextLevel >= 2) {
                toasts.add("Terbuka: Misi baru \"Perkemahan Perampok Goblin\" (Level 2)!")
            }
            if (prevLevel < 3 && nextLevel >= 3) {
                toasts.add("Terbuka: Wilayah \"Reruntuhan Tua\" & Misi \"Katakomba Abadi\" (Level 3)!")
            }
            if (prevLevel < 4 && nextLevel >= 4) {
                toasts.add("Terbuka: Misi baru \"Rawa Miasma & Ular Raksasa\" (Level 4)!")
            }
            if (prevLevel < 5 && nextLevel >= 5) {
                toasts.add("Terbuka: Wilayah \"Rawa Berkabut\" & Bos \"Takhta Raja Bayangan\" (Level 5)!")
            }
            if (prevLevel < 7 && nextLevel >= 7) {
                toasts.add("Terbuka: Misi baru \"Benteng Naga Kuno\" (Level 7) di tab Fantasi!")
            }
            if (prevLevel < 8 && nextLevel >= 8) {
                toasts.add("Terbuka: Wilayah \"Pegunungan Beku\" & Misi Elit \"Kawah Golem Obsidian\" (Level 8)!")
            }
            if (prevLevel < 10 && nextLevel >= 10) {
                toasts.add("Terbuka: Bos \"Kubah Titan Golem\" & Wilayah \"Kuil Bawah Laut\" (Level 10)!")
            }
            if (prevLevel < 11 && nextLevel >= 11) {
                toasts.add("Terbuka: Wilayah \"Kastil Bayangan\" & Misi Elit \"Sarang Wyrm Purba\" (Level 11)!")
            }
            if (prevLevel < 13 && nextLevel >= 13) {
                toasts.add("Terbuka: Wilayah \"Gurun Bara Abadi\" (Level 13)!")
            }
            if (prevLevel < 15 && nextLevel >= 15) {
                toasts.add("Terbuka: Bos Tertinggi \"Puncak Kaisar Naga\" (Level 15)!")
            }
            if (prevLevel < 16 && nextLevel >= 16) {
                toasts.add("Terbuka: Wilayah Puncak \"Kepulauan Langit\" (Level 16)!")
            }
        }
        val cappedMax = getPlayerMaxHp(player.copy(heroLevel = nextLevel), itemsById)
        return LevelUpResult(
            level = nextLevel,
            xp = nextXp,
            attack = nextAttack,
            defense = nextDefense,
            hp = min(cappedMax, nextHp),
            leveledUp = leveledUp,
            unlockToasts = toasts
        )
    }

    // ---- Real World Actions ----

    fun performJob(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        jobId: String
    ): EngineMutation {
        val job = GameCatalog.jobs.find { it.id == jobId }
            ?: return EngineMutation(false, "Pekerjaan tidak ditemukan.", player, inventory, emptyList())

        if (player.day < job.unlockDay) {
            return EngineMutation(
                false,
                "Pekerjaan ${job.name} baru terbuka di Hari ke-${job.unlockDay}.",
                player,
                inventory,
                emptyList()
            )
        }
        if (job.requiredSkillId != null && job.requiredSkillLevel != null) {
            val curLv = getSkillLevel(player, job.requiredSkillId)
            if (curLv < job.requiredSkillLevel) {
                val sName = GameCatalog.skills.find { it.id == job.requiredSkillId }?.name ?: job.requiredSkillId.name
                return EngineMutation(
                    false,
                    "Butuh Keahlian $sName Level ${job.requiredSkillLevel} untuk bekerja sebagai ${job.name}.",
                    player,
                    inventory,
                    emptyList()
                )
            }
        }
        if (player.energy < job.energyCost) {
            return EngineMutation(
                false,
                "Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.",
                player,
                inventory,
                emptyList()
            )
        }

        var baseNext = player.copy(
            energy = max(0, player.energy - job.energyCost),
            money = player.money + job.pay,
            totalMoneyEarned = player.totalMoneyEarned + job.pay
        )
        baseNext = incrementQuickTask(baseNext, QuickTaskType.WORK_JOB)
        val msg = "Menyelesaikan ${job.name}: +${formatRupiah(job.pay)} (-${job.energyCost} Energi)."
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("REAL" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun performRecovery(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        actionId: String
    ): EngineMutation {
        val action = GameCatalog.recoveryActions.find { it.id == actionId }
            ?: return EngineMutation(false, "Aksi pemulihan tidak ditemukan.", player, inventory, emptyList())

        if (player.money < action.moneyCost) {
            return EngineMutation(
                false,
                "Uang tidak cukup untuk ${action.name} (${formatRupiah(action.moneyCost)}).",
                player,
                inventory,
                emptyList()
            )
        }

        val homeBonus = getHomeBonuses(player)
        val bizPerks = getOwnedBusinessPerks(player)
        val extraEnergy = if (actionId == "REST") homeBonus.bedroomEnergyBonus + bizPerks.restExtraEnergy else 0
        val extraHp = if (actionId == "REST") homeBonus.bedroomHpBonus + bizPerks.restExtraHp else 0

        val maxHp = getPlayerMaxHp(player, itemsById)
        val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + action.energyRestore + extraEnergy)
        val nextHp = min(maxHp, player.hp + action.hpRestore + extraHp)
        val energyGain = nextEnergy - player.energy
        val hpGain = nextHp - player.hp
        val clearedRest = if (actionId == "REST" || nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest

        val baseNext = player.copy(
            money = player.money - action.moneyCost,
            energy = nextEnergy,
            hp = nextHp,
            mustRest = clearedRest
        )

        val msg = if (action.moneyCost > 0) {
            "${action.name}: +$energyGain Energi, +$hpGain HP (-${formatRupiah(action.moneyCost)})."
        } else {
            "${action.name}: +$energyGain Energi, +$hpGain HP. Pahlawan siap bertualang lagi!"
        }
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("REAL" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun performRealActivity(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        activityId: String
    ): EngineMutation {
        val act = GameCatalog.realActivities.find { it.id == activityId }
            ?: return EngineMutation(false, "Aktivitas tidak ditemukan.", player, inventory, emptyList())
        val cookFriendDiscount = if (act.category == com.duadunia.app.config.RealActivityCategory.COOKING &&
            (getFriendsMap(player)[FriendId.COOK] ?: 0) >= GameConfig.FRIEND_PERK_LEVEL) 0.30 else 0.0
        val actualCost = (((act.moneyCost * (1.0 - cookFriendDiscount)) / 500.0).roundToInt() * 500)

        if (player.energy < act.energyCost) {
            return EngineMutation(false, "Energi tidak cukup! Butuh ${act.energyCost} energi.", player, inventory, emptyList())
        }
        if (player.money < actualCost) {
            return EngineMutation(false, "Uang tidak cukup (${formatRupiah(actualCost)}).", player, inventory, emptyList())
        }

        val afterCost = player.copy(
            energy = max(0, player.energy - act.energyCost),
            money = player.money - actualCost
        )
        val skillRes = applySkillXp(afterCost, act.skillId, act.skillXpReward, itemsById)
        var nextPlayer = skillRes.player
        val homeBonuses = getHomeBonuses(nextPlayer)
        val skillPerks = getSkillMilestoneBonuses(nextPlayer)
        val cookFriendWinBonus = if ((getFriendsMap(nextPlayer)[FriendId.COOK] ?: 0) >= GameConfig.FRIEND_PERK_LEVEL) 2 else 0

        val effectDesc: String
        when (act.id) {
            "act_gym" -> {
                val maxHp = getPlayerMaxHp(nextPlayer, itemsById)
                nextPlayer = nextPlayer.copy(hp = min(maxHp, nextPlayer.hp + 6))
                effectDesc = "+6 HP pulih"
            }
            "act_cook_focus" -> {
                val bonus = getMealFocusWinBonusPct(getSkillLevel(nextPlayer, SkillId.COOKING)) +
                    homeBonuses.kitchenWinBonus + skillPerks.cookingExtraWinPct + cookFriendWinBonus
                nextPlayer = nextPlayer.copy(
                    mealWinBonusPct = bonus,
                    mealBuffQuestsRemaining = skillPerks.cookingDurationQuests
                )
                nextPlayer = incrementQuickTask(nextPlayer, QuickTaskType.COOK_MEAL)
                effectDesc = "Buff +$bonus% Peluang Menang (${skillPerks.cookingDurationQuests} misi)"
            }
            "act_cook_hearty" -> {
                val hpBuff = getMealVitalityHpBuff(getSkillLevel(nextPlayer, SkillId.COOKING)) +
                    homeBonuses.kitchenHpBuffBonus + skillPerks.cookingExtraHpBuff
                nextPlayer = nextPlayer.copy(
                    mealHpBuff = hpBuff,
                    mealBuffQuestsRemaining = skillPerks.cookingDurationQuests
                )
                nextPlayer = incrementQuickTask(nextPlayer, QuickTaskType.COOK_MEAL)
                effectDesc = "Buff Serap $hpBuff luka (${skillPerks.cookingDurationQuests} misi)"
            }
            "act_study_library" -> {
                nextPlayer = nextPlayer.copy(libraryXpBonusPct = 35)
                effectDesc = "Buff +35% XP pada misi berikutnya"
            }
            else -> {
                effectDesc = "Max HP kini ${getPlayerMaxHp(nextPlayer, itemsById)}"
            }
        }

        val skillDef = GameCatalog.skills.find { it.id == act.skillId }
        val msg = "${act.name}: $effectDesc (+${act.skillXpReward} XP ${skillDef?.name.orEmpty()})."
        val logs = mutableListOf("REAL" to msg)
        val toasts = mutableListOf<String>()
        if (skillRes.leveledUp && skillDef != null) {
            val sMsg = "Keahlian ${skillDef.name} naik ke Level ${skillRes.newLevel}!"
            toasts.add(sMsg)
            logs.add("REAL" to sMsg)
        }

        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun craftRecipe(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        recipeId: String
    ): EngineMutation {
        val recipe = GameCatalog.workshopRecipes.find { it.id == recipeId }
            ?: return EngineMutation(false, "Resep bengkel tidak ditemukan.", player, inventory, emptyList())
        val craftingLv = getSkillLevel(player, SkillId.CRAFTING)
        if (craftingLv < recipe.minCraftingLevel) {
            return EngineMutation(
                false,
                "Butuh Keahlian Kerajinan Level ${recipe.minCraftingLevel} untuk meracik ${recipe.name}.",
                player,
                inventory,
                emptyList()
            )
        }
        val craftDiscount = getSkillMilestoneBonuses(player).craftingCostDiscountPct
        val smithDiscount = if ((getFriendsMap(player)[FriendId.SMITH] ?: 0) >= GameConfig.FRIEND_PERK_LEVEL) 15 else 0
        val finalMoneyCost = max(
            1_000,
            (((recipe.moneyCost * (100 - min(40, craftDiscount + smithDiscount))) / 100.0) / 500.0).roundToInt() * 500
        )

        if (player.energy < recipe.energyCost) {
            return EngineMutation(false, "Energi tidak cukup! Butuh ${recipe.energyCost} energi.", player, inventory, emptyList())
        }
        if (player.money < finalMoneyCost) {
            return EngineMutation(false, "Biaya bengkel tidak cukup (${formatRupiah(finalMoneyCost)}).", player, inventory, emptyList())
        }
        for (ing in recipe.ingredients) {
            if ((inventory[ing.itemId] ?: 0) < ing.quantity) {
                val ingName = itemsById[ing.itemId]?.name ?: ing.itemId
                return EngineMutation(
                    false,
                    "Bahan kurang: butuh ${ing.quantity}x $ingName. Kumpulkan lewat Jelajahi di tab Fantasi.",
                    player,
                    inventory,
                    emptyList()
                )
            }
        }

        val nextInv = inventory.toMutableMap()
        for (ing in recipe.ingredients) {
            val rem = (nextInv[ing.itemId] ?: 0) - ing.quantity
            if (rem <= 0) nextInv.remove(ing.itemId) else nextInv[ing.itemId] = rem
        }
        val bonusYield = if (craftingLv >= 5) 1 else 0
        val totalYield = recipe.resultQty + bonusYield
        nextInv[recipe.resultItemId] = (nextInv[recipe.resultItemId] ?: 0) + totalYield

        val afterCost = player.copy(
            energy = max(0, player.energy - recipe.energyCost),
            money = player.money - finalMoneyCost
        )
        val skillRes = applySkillXp(afterCost, SkillId.CRAFTING, recipe.skillXpReward, itemsById)

        val craftedName = itemsById[recipe.resultItemId]?.name ?: recipe.resultItemId
        val msg = if (bonusYield > 0) {
            "Bengkel: Berhasil meracik ${totalYield}x $craftedName (termasuk +1 bonus Kerajinan Lv $craftingLv)!"
        } else {
            "Bengkel: Berhasil meracik ${totalYield}x $craftedName."
        }
        val logs = mutableListOf("REAL" to msg)
        val toasts = mutableListOf<String>()
        if (skillRes.leveledUp) {
            val sMsg = "Keahlian Kerajinan naik ke Level ${skillRes.newLevel}!"
            toasts.add(sMsg)
            logs.add("REAL" to sMsg)
        }

        val streakRes = applyDailyActionStreak(skillRes.player)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun upgradeGear(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        slot: String
    ): EngineMutation {
        val equippedId = if (slot == "weapon") player.weaponId else player.armorId
        if (equippedId == null) {
            return EngineMutation(
                false,
                "Pasang ${if (slot == "weapon") "senjata" else "zirah"} terlebih dahulu sebelum menempa.",
                player,
                inventory,
                emptyList()
            )
        }
        val spec = getGearUpgradeSpec(player, slot)
            ?: return EngineMutation(false, "Perlengkapan ini sudah mencapai tingkat tempa maksimal (+5).", player, inventory, emptyList())
        if (player.energy < spec.energyCost) {
            return EngineMutation(false, "Energi tidak cukup! Butuh ${spec.energyCost} energi.", player, inventory, emptyList())
        }
        if (player.money < spec.moneyCost) {
            return EngineMutation(false, "Uang tidak cukup (${formatRupiah(spec.moneyCost)}).", player, inventory, emptyList())
        }
        for (ing in spec.ingredients) {
            if ((inventory[ing.itemId] ?: 0) < ing.quantity) {
                val ingName = itemsById[ing.itemId]?.name ?: ing.itemId
                return EngineMutation(false, "Bahan tempa kurang: butuh ${ing.quantity}x $ingName.", player, inventory, emptyList())
            }
        }

        val nextInv = inventory.toMutableMap()
        for (ing in spec.ingredients) {
            val rem = (nextInv[ing.itemId] ?: 0) - ing.quantity
            if (rem <= 0) nextInv.remove(ing.itemId) else nextInv[ing.itemId] = rem
        }

        val afterUpgrade = player.copy(
            energy = max(0, player.energy - spec.energyCost),
            money = player.money - spec.moneyCost,
            weaponUpgrade = if (slot == "weapon") spec.nextTier else player.weaponUpgrade,
            armorUpgrade = if (slot == "armor") spec.nextTier else player.armorUpgrade
        )
        val skillRes = applySkillXp(afterUpgrade, SkillId.CRAFTING, 22, itemsById)

        val itemName = itemsById[equippedId]?.name ?: equippedId
        val msg = "Tempa berhasil! $itemName kini +${spec.nextTier} (+${spec.powerGain} kekuatan tambahan)."
        val logs = mutableListOf("REAL" to msg)
        val toasts = mutableListOf<String>()
        if (skillRes.leveledUp) {
            val sMsg = "Keahlian Kerajinan naik ke Level ${skillRes.newLevel}!"
            toasts.add(sMsg)
            logs.add("REAL" to sMsg)
        }

        val streakRes = applyDailyActionStreak(skillRes.player)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun advanceDay(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): EngineMutation {
        val prevDay = player.day
        val nextDay = prevDay + 1
        val homeBonus = getHomeBonuses(player)
        val maxHp = getPlayerMaxHp(player, itemsById)
        val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + GameConfig.NEXT_DAY_ENERGY_RESTORE + homeBonus.bedroomEnergyBonus)
        val nextHp = min(maxHp, player.hp + GameConfig.NEXT_DAY_HP_RESTORE + homeBonus.bedroomHpBonus)
        val nextStreak = if (player.lastActionDay < prevDay) 0 else player.dailyStreak

        val logs = mutableListOf<Pair<String, String>>()
        val unlockToasts = mutableListOf<String>()
        val nextInv = inventory.toMutableMap()
        var nextMoney = player.money
        var totalEarned = player.totalMoneyEarned
        var nextBankBalance = player.bankBalance
        var nextHome = getHomeState(player)

        // 1. Businesses passive income
        var grossBusinessIncome = 0
        var businessUpkeep = 0
        val breakdown = mutableListOf<BusinessIncomeBreakdown>()
        val ownedBusinesses = getOwnedBusinesses(player)
        ownedBusinesses.forEach { biz ->
            val def = getBusinessDef(biz.id)
            val finance = getBusinessDailyFinance(biz)
            grossBusinessIncome += finance.gross
            businessUpkeep += finance.upkeep
            breakdown.add(
                BusinessIncomeBreakdown(
                    id = biz.id,
                    name = biz.customName.ifBlank { def?.name ?: biz.id.key },
                    gross = finance.gross,
                    upkeep = finance.upkeep,
                    net = finance.net
                )
            )
        }
        val netBusinessIncome = grossBusinessIncome - businessUpkeep
        nextMoney = max(0, nextMoney + netBusinessIncome)
        if (netBusinessIncome > 0) totalEarned += netBusinessIncome

        // 2. Bank interest
        val bankCap = getEffectiveBankInterestCap(player)
        val bankInterest = if (nextBankBalance > 0) {
            min(bankCap, floor(nextBankBalance * GameConfig.BANK_DAILY_INTEREST_RATE).toInt())
        } else 0
        nextBankBalance += bankInterest
        if (bankInterest > 0) totalEarned += bankInterest

        // 3. Home 7-day upkeep & Garden + Farm herbs
        var homeUpkeepCharged = 0
        val tierDef = getHomeTierDef(nextHome.tier)
        if (tierDef != null && nextDay % GameConfig.HOME_UPKEEP_INTERVAL_DAYS == 0) {
            if (nextMoney >= tierDef.weeklyUpkeep) {
                nextMoney -= tierDef.weeklyUpkeep
                homeUpkeepCharged = tierDef.weeklyUpkeep
                nextHome = nextHome.copy(upkeepPaidDay = nextDay, upkeepUnpaid = false)
            } else {
                nextHome = nextHome.copy(upkeepUnpaid = true)
                unlockToasts.add("Biaya perawatan rumah (${formatRupiah(tierDef.weeklyUpkeep)}) tertunggak! Bonus rumah nonaktif sementara.")
            }
        }

        val activeGardenHerbs = if (!nextHome.upkeepUnpaid && nextHome.tier != null) {
            nextHome.rooms[com.duadunia.app.config.RoomId.GARDEN] ?: 0
        } else 0
        val farmHerbs = getOwnedBusinessPerks(player).farmHerbsDaily
        val gardenHerbsGained = activeGardenHerbs + farmHerbs
        if (gardenHerbsGained > 0) {
            nextInv["mat_forest_herb"] = (nextInv["mat_forest_herb"] ?: 0) + gardenHerbsGained
        }

        val summary = if (breakdown.isNotEmpty() || bankInterest > 0 || homeUpkeepCharged > 0 || gardenHerbsGained > 0) {
            DailyIncomeSummary(
                day = nextDay,
                grossBusinessIncome = grossBusinessIncome,
                businessUpkeep = businessUpkeep,
                netBusinessIncome = netBusinessIncome,
                bankInterest = bankInterest,
                homeUpkeepCharged = homeUpkeepCharged,
                gardenHerbsGained = gardenHerbsGained,
                businessBreakdown = breakdown
            )
        } else null

        val baseMsg = "Memasuki Hari ke-$nextDay. Energi pulih menjadi $nextEnergy/100."
        logs.add("REAL" to baseMsg)

        if (summary != null) {
            val parts = buildList {
                if (breakdown.isNotEmpty()) add("Usaha ${formatRupiah(netBusinessIncome)} bersih")
                if (bankInterest > 0) add("Bunga Bank +${formatRupiah(bankInterest)}")
                if (gardenHerbsGained > 0) add("+$gardenHerbsGained Herba")
                if (homeUpkeepCharged > 0) add("Perawatan Rumah -${formatRupiah(homeUpkeepCharged)}")
            }
            if (parts.isNotEmpty()) {
                logs.add("REAL" to "Ringkasan Hari ke-$nextDay: ${parts.joinToString(" • ")}.")
            }
        }

        if (prevDay < 5 && nextDay >= 5) {
            val unlockMsg = "Terbuka: Pekerjaan baru \"Kurir Ekspres\" di Dunia Nyata!"
            unlockToasts.add(unlockMsg)
            logs.add("REAL" to unlockMsg)
        }
        if (prevDay < 10 && nextDay >= 10) {
            val unlockMsg = "Terbuka: Pekerjaan baru \"Mentor & Tutor Privat\" di Dunia Nyata!"
            unlockToasts.add(unlockMsg)
            logs.add("REAL" to unlockMsg)
        }

        var pendingEvent: RandomEventDefinition? = null
        if (random.nextDouble() < GameConfig.REAL_EVENT_CHANCE) {
            pendingEvent = pickRandomEvent("REAL", player.lastRealEventId)
        } else if (ownedBusinesses.isNotEmpty() && random.nextDouble() < GameConfig.BUSINESS_EVENT_CHANCE) {
            pendingEvent = pickBusinessEvent(player.lastRealEventId)
        }

        val nextWeather = rollWeather()

        val baseNext = player.copy(
            day = nextDay,
            energy = nextEnergy,
            hp = nextHp,
            money = nextMoney,
            totalMoneyEarned = totalEarned,
            bankBalance = nextBankBalance,
            homeJson = encodeHomeState(nextHome),
            lastDailyIncomeJson = encodeDailyIncomeSummary(summary),
            mustRest = false,
            dailyStreak = nextStreak,
            pendingEventId = pendingEvent?.id ?: player.pendingEventId,
            lastRealEventId = pendingEvent?.id ?: player.lastRealEventId,
            bountyDay = nextDay,
            bountiesJson = encodeBounties(generateDailyBounties(nextDay)),
            quickTaskDay = nextDay,
            quickTasksJson = encodeQuickTasks(generateQuickTasks(nextDay)),
            dailyQuestsCompletedDay = nextDay,
            dailyQuestsCompletedIdsJson = "[]",
            weather = nextWeather
        )
        val goalRes = evaluateGoalsAndEnding(baseNext, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = baseMsg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + goalRes.logs,
            unlockToasts = unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun buyItem(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String,
        customPrice: Int? = null
    ): EngineMutation {
        val item = itemsById[itemId]
        if (item == null || item.type == "loot" || item.type == "material" || item.price <= 0) {
            return EngineMutation(false, "Barang tidak tersedia di toko.", player, inventory, emptyList())
        }
        if (player.heroLevel < item.requiredLevel) {
            return EngineMutation(
                false,
                "Butuh Pahlawan Level ${item.requiredLevel} untuk membeli ${item.name}.",
                player,
                inventory,
                emptyList()
            )
        }
        if (!hasInventoryRoomForNewStack(inventory, player, item.id)) {
            return EngineMutation(
                false,
                "Gudang inventori penuh (${getInventoryCapacity(player)} slot)! Jual barang atau perluas Ruang Gudang di Rumah.",
                player,
                inventory,
                emptyList()
            )
        }
        var computedPrice = item.price
        if (customPrice == null && (item.type == "potion" || item.type == "scroll")) {
            val herbDiscount = getOwnedBusinessPerks(player).potionScrollDiscountPct
            if (herbDiscount > 0) {
                computedPrice = max(1_000, ((item.price * (100 - herbDiscount) / 100.0) / 500.0).roundToInt() * 500)
            }
        }
        val finalPrice = customPrice ?: computedPrice
        if (player.money < finalPrice) {
            return EngineMutation(
                false,
                "Uang tidak cukup untuk membeli ${item.name} (${formatRupiah(finalPrice)}).",
                player,
                inventory,
                emptyList()
            )
        }

        val nextInv = inventory.toMutableMap()
        nextInv[item.id] = (nextInv[item.id] ?: 0) + 1

        val slot = getItemEquipSlot(item)
        val nextWeapon = if (slot == "weapon" && player.weaponId == null) item.id else player.weaponId
        val nextArmor = if (slot == "armor" && player.armorId == null) item.id else player.armorId
        val nextAccessory = if (slot == "accessory" && player.accessoryId == null) item.id else player.accessoryId
        val autoEquipped =
            (slot == "weapon" && nextWeapon == item.id && player.weaponId != item.id) ||
                (slot == "armor" && nextArmor == item.id && player.armorId != item.id) ||
                (slot == "accessory" && nextAccessory == item.id && player.accessoryId != item.id)

        val baseNext = player.copy(
            money = player.money - finalPrice,
            weaponId = nextWeapon,
            armorId = nextArmor,
            accessoryId = nextAccessory
        )

        val msg = if (autoEquipped) {
            "Membeli ${item.name} (${formatRupiah(finalPrice)}) dan langsung dipakai."
        } else {
            "Membeli ${item.name} seharga ${formatRupiah(finalPrice)}."
        }
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("REAL" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun buyMarketDeal(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String
    ): EngineMutation {
        val deal = getDailyMarketDeals(player.day, itemsById).find { it.item.id == itemId }
            ?: return EngineMutation(false, "Promo pasar hari ini tidak tersedia untuk item tersebut.", player, inventory, emptyList())
        val effectivePrice = getEffectiveMarketDealPrice(deal, player)
        val baseRes = buyItem(player, inventory, itemsById, itemId, effectivePrice)
        if (!baseRes.ok) return baseRes

        val skillRes = applySkillXp(baseRes.player, SkillId.NEGOTIATION, 8, itemsById)
        val extraLogs = mutableListOf<Pair<String, String>>()
        val extraToasts = mutableListOf<String>()
        if (skillRes.leveledUp) {
            val sMsg = "Keahlian Negosiasi naik ke Level ${skillRes.newLevel}!"
            extraToasts.add(sMsg)
            extraLogs.add("REAL" to sMsg)
        }
        return baseRes.copy(
            message = "${baseRes.message} (Diskon Pasar ${deal.discountPct}%)",
            player = skillRes.player,
            logs = baseRes.logs + extraLogs,
            unlockToasts = baseRes.unlockToasts + extraToasts
        )
    }

    fun equipItem(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String
    ): EngineMutation {
        val item = itemsById[itemId]
        val slot = item?.let { getItemEquipSlot(it) }
        if (item == null || slot == null) {
            return EngineMutation(false, "Item ini tidak dapat dipakai sebagai perlengkapan.", player, inventory, emptyList())
        }
        if (player.heroLevel < item.requiredLevel) {
            return EngineMutation(
                false,
                "Butuh Pahlawan Level ${item.requiredLevel} untuk memakai ${item.name}.",
                player,
                inventory,
                emptyList()
            )
        }
        if ((inventory[itemId] ?: 0) <= 0) {
            return EngineMutation(false, "Item tidak ada di inventori.", player, inventory, emptyList())
        }

        val updated = player.copy(
            weaponId = if (slot == "weapon") item.id else player.weaponId,
            armorId = if (slot == "armor") item.id else player.armorId,
            accessoryId = if (slot == "accessory") item.id else player.accessoryId
        )
        val nextMaxHp = getPlayerMaxHp(updated, itemsById)
        val baseNext = if (updated.hp > nextMaxHp) updated.copy(hp = nextMaxHp) else updated

        val msg = "Memasang perlengkapan: ${item.name} (${getItemEffectPreview(item)})."
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)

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

    fun useItem(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String,
        targetRegionId: String? = null
    ): EngineMutation {
        val item = itemsById[itemId]
        val qty = inventory[itemId] ?: 0
        if (item == null || !isUsableItem(item)) {
            return EngineMutation(false, "Item ini tidak dapat digunakan.", player, inventory, emptyList())
        }
        if (qty <= 0) {
            return EngineMutation(false, "Stok ${item.name} habis.", player, inventory, emptyList())
        }
        if (item.effectType == "MAP_FRAGMENT") {
            val revealedMap = getStringBoolMap(player.revealedHiddenRegionsJson)
            val regionId = targetRegionId
                ?: GameCatalog.regions.find { player.heroLevel >= it.unlockLevel && revealedMap[it.id] != true }?.id
                ?: "reg_foggy_forest"
            return useMapFragment(player, inventory, itemsById, regionId)
        }

        val nextInv = inventory.toMutableMap()
        if (qty <= 1) nextInv.remove(itemId) else nextInv[itemId] = qty - 1

        val maxHp = getPlayerMaxHp(player, itemsById)
        val effType = if (item.effectType != "NONE") item.effectType else if (item.id == "pot_healing") "HEAL_HP" else "FOCUS_WIN"
        val effVal = if (item.effectValue > 0) item.effectValue else item.power

        val baseNext: PlayerEntity
        val msg: String

        when (effType) {
            "HEAL_HP" -> {
                val nextHp = min(maxHp, player.hp + effVal)
                val healed = nextHp - player.hp
                baseNext = player.copy(
                    hp = nextHp,
                    mustRest = if (nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest
                )
                msg = "Menggunakan ${item.name}: memulihkan +$healed HP (HP $nextHp/$maxHp)."
            }
            "ANTIDOTE_CURE" -> {
                val nextHp = min(maxHp, player.hp + effVal)
                val healed = nextHp - player.hp
                baseNext = player.copy(
                    hp = nextHp,
                    mustRest = false
                )
                msg = "Menggunakan ${item.name}: memulihkan +$healed HP & menyembuhkan kelelahan tempur!"
            }
            "RESTORE_ENERGY" -> {
                val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + effVal)
                val gained = nextEnergy - player.energy
                baseNext = player.copy(energy = nextEnergy)
                msg = "Menggunakan ${item.name}: memulihkan +$gained Energi ($nextEnergy/${GameConfig.MAX_ENERGY})."
            }
            "FOOD_ENERGY" -> {
                val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + effVal)
                val energyGain = nextEnergy - player.energy
                val hpBonus = when (item.id) {
                    "food_bento" -> 10
                    "food_artisan_pie" -> 15
                    else -> 0
                }
                val nextHp = min(maxHp, player.hp + hpBonus)
                val hpGain = nextHp - player.hp
                baseNext = player.copy(
                    energy = nextEnergy,
                    hp = nextHp,
                    mustRest = if (nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest
                )
                msg = if (hpBonus > 0) {
                    "Menyantap ${item.name}: +$energyGain Energi, +$hpGain HP."
                } else {
                    "Menyantap ${item.name}: +$energyGain Energi ($nextEnergy/${GameConfig.MAX_ENERGY})."
                }
            }
            "FOCUS_WIN" -> {
                val bonusPct = (GameConfig.POTION_WIN_CHANCE_BONUS * 100).roundToInt()
                baseNext = player.copy(activePotionAttackBonus = bonusPct)
                msg = "Menggunakan ${item.name}: +$bonusPct% Peluang menang untuk 1 misi berikutnya!"
            }
            "STRENGTH_TONIC" -> {
                baseNext = player.copy(strengthTonicBonus = effVal)
                msg = "Menggunakan ${item.name}: +$effVal Kekuatan Serangan untuk 1 misi berikutnya!"
            }
            "LUCKY_CHARM" -> {
                baseNext = player.copy(luckyCharmActive = true)
                msg = "Menggunakan ${item.name}: +15% Peluang Menang & +15% Jarahan pada misi berikutnya!"
            }
            "REPAIR_KIT" -> {
                val nextHp = min(maxHp, player.hp + effVal)
                val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + 20)
                baseNext = player.copy(
                    hp = nextHp,
                    energy = nextEnergy,
                    mustRest = if (nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest
                )
                msg = "Menggunakan ${item.name}: +${nextHp - player.hp} HP & +${nextEnergy - player.energy} Energi!"
            }
            "TELEPORT_SCROLL" -> {
                baseNext = player.copy(teleportScrollActive = true)
                msg = "Menggunakan ${item.name}: Biaya energi misi berikutnya dipotong 50%!"
            }
            "SHIELD_SURVIVE" -> {
                baseNext = player.copy(shieldScrollActive = true)
                msg = "Menggunakan ${item.name}: Perlindungan aktif untuk menahan 1 kekalahan tanpa luka!"
            }
            "TREASURE_LOOT" -> {
                baseNext = player.copy(treasureScrollActive = true)
                msg = "Menggunakan ${item.name}: +50% Peluang jarahan aktif untuk misi berikutnya!"
            }
            else -> return EngineMutation(false, "Efek item belum tersedia.", player, inventory, emptyList())
        }

        val logWorld = if (item.type == "food") "REAL" else "FANTASY"
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf(logWorld to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun usePotion(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String
    ): EngineMutation = useItem(player, inventory, itemsById, itemId)

    fun sellItem(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String,
        sellAll: Boolean
    ): EngineMutation {
        val item = itemsById[itemId]
        val qty = inventory[itemId] ?: 0
        if (item == null || qty <= 0 || item.sellValue <= 0) {
            return EngineMutation(false, "Item tidak dapat dijual.", player, inventory, emptyList())
        }

        val sellCount = if (sellAll) qty else 1
        val remaining = qty - sellCount
        val nextInv = inventory.toMutableMap()
        if (remaining <= 0) nextInv.remove(itemId) else nextInv[itemId] = remaining

        val unitPrice = getEffectiveLootSellValue(item, player)
        val earned = unitPrice * sellCount
        val updated = player.copy(
            money = player.money + earned,
            totalMoneyEarned = player.totalMoneyEarned + earned,
            weaponId = if (player.weaponId == itemId && remaining <= 0) null else player.weaponId,
            armorId = if (player.armorId == itemId && remaining <= 0) null else player.armorId,
            accessoryId = if (player.accessoryId == itemId && remaining <= 0) null else player.accessoryId
        )
        val nextMaxHp = getPlayerMaxHp(updated, itemsById)
        val baseNext = if (updated.hp > nextMaxHp) updated.copy(hp = nextMaxHp) else updated

        val msg = "Menjual ${sellCount}x ${item.name} seharga ${formatRupiah(earned)}."
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("REAL" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun sellLootOnline(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String,
        sellAll: Boolean
    ): EngineMutation {
        val item = itemsById[itemId]
        val qty = inventory[itemId] ?: 0
        if (item == null || qty <= 0 || (item.type != "loot" && item.type != "material")) {
            return EngineMutation(false, "Hanya jarahan atau bahan yang dapat dijual di pasar online.", player, inventory, emptyList())
        }

        val sellCount = if (sellAll) qty else 1
        val remaining = qty - sellCount
        val nextInv = inventory.toMutableMap()
        if (remaining <= 0) nextInv.remove(itemId) else nextInv[itemId] = remaining

        val priceInfo = getOnlinePriceInfo(item, player)
        val earned = priceInfo.unitPrice * sellCount
        val xpGain = min(24, sellCount * 8)

        val afterMoney = player.copy(
            money = player.money + earned,
            totalMoneyEarned = player.totalMoneyEarned + earned
        )
        val skillRes = applySkillXp(afterMoney, SkillId.NEGOTIATION, xpGain, itemsById)

        val trendLabel = when (priceInfo.trend) {
            PriceTrend.UP -> "Harga Tinggi"
            PriceTrend.DOWN -> "Harga Turun"
            PriceTrend.NORMAL -> "Harga Normal"
        }
        val msg = "Jual Online ${sellCount}x ${item.name} ($trendLabel): +${formatRupiah(earned)} (+$xpGain XP Negosiasi)."
        val logs = mutableListOf("REAL" to msg)
        val toasts = mutableListOf<String>()
        if (skillRes.leveledUp) {
            val sMsg = "Keahlian Negosiasi naik ke Level ${skillRes.newLevel}!"
            toasts.add(sMsg)
            logs.add("REAL" to sMsg)
        }

        val streakRes = applyDailyActionStreak(skillRes.player)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    // ---- Fantasy Quests & Exploration ----

    fun runQuest(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        questId: String
    ): EngineMutation {
        val quest = GameCatalog.quests.find { it.id == questId }
            ?: return EngineMutation(false, "Misi tidak ditemukan.", player, inventory, emptyList())

        if (player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST) {
            return EngineMutation(
                false,
                "Pahlawan terluka! Istirahat di Dunia Nyata atau gunakan Ramuan Penyembuh terlebih dahulu.",
                player,
                inventory,
                emptyList()
            )
        }
        val access = getQuestAccessStatus(quest, player)
        if (!access.unlocked) {
            return EngineMutation(
                false,
                access.reason ?: "Misi ${quest.name} belum terbuka.",
                player,
                inventory,
                emptyList()
            )
        }
        val energyCost = if (player.teleportScrollActive) max(5, ceil(quest.energyCost * 0.5).toInt()) else quest.energyCost
        if (player.energy < energyCost) {
            return EngineMutation(
                false,
                "Energi tidak cukup! Butuh $energyCost energi untuk ${quest.name}.",
                player,
                inventory,
                emptyList()
            )
        }

        val heroPower = getHeroPower(player, itemsById)
        val questTarget = getQuestTargetDifficulty(quest, player)
        val hasPotionBonus = player.activePotionAttackBonus > 0
        val accLuckPct = getAccessoryLuckBonus(player, itemsById)
        val extraWinPct = getPlayerQuestExtraWinBonusPct(player)
        val winChance = calculateWinChance(
            heroPower,
            questTarget,
            hasPotionBonus,
            accLuckPct,
            extraWinPct
        )
        val won = random.nextDouble() <= winChance

        val shieldWasActive = player.shieldScrollActive
        val treasureWasActive = player.treasureScrollActive
        val luckyCharmWasActive = player.luckyCharmActive
        val mealHpBuff = player.mealHpBuff
        val libraryXpBonusPct = player.libraryXpBonusPct
        val shieldTriggered = !won && shieldWasActive

        val prevMealRem = if (player.mealBuffQuestsRemaining > 0) {
            player.mealBuffQuestsRemaining
        } else if (player.mealWinBonusPct > 0 || player.mealHpBuff > 0) {
            1
        } else {
            0
        }
        val nextMealRem = max(0, prevMealRem - 1)

        val nextInv = inventory.toMutableMap()
        val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
        val armorReduction = floor(armorPower * 0.2).toInt()
        val companionDr = getActiveCompanion(player)?.damageReduction ?: 0
        val rawDamage = if (won) {
            random.nextInt(quest.minWinDamage, quest.maxWinDamage + 1)
        } else {
            random.nextInt(quest.minLossDamage, quest.maxLossDamage + 1)
        }
        val afterArmorDamage = max(2, rawDamage - armorReduction - companionDr)
        val damageTaken = if (shieldTriggered) 0 else max(0, afterArmorDamage - mealHpBuff)

        val bossTier = if (quest.difficulty == QuestDifficulty.BOSS) (quest.bossTier ?: 1) else 0
        val baseXp = if (won) quest.xpReward else floor(quest.xpReward * 0.25).toInt()
        val companionXpPct = getActiveCompanion(player)?.xpPctBonus ?: 0
        val studyXpPct = getHomeBonuses(player).studyXpPct
        val nightXpPct = if (player.timeOfDay == TimeOfDay.NIGHT.name) 25 else 0
        val homeComfortXp = getHomeBonuses(player).comfortBonusPct
        val totalXpMult = 1.0 + (libraryXpBonusPct + companionXpPct + studyXpPct + nightXpPct + homeComfortXp) / 100.0
        val xpGained = (baseXp * totalXpMult).roundToInt()

        var lootDropped: ItemEntity? = null
        var bonusLoot: ItemEntity? = null
        var rareLootDropped: ItemEntity? = null
        val gainedNames = mutableListOf<String>()
        var nextBossCleared = player.lastBossClearedTier
        var nextMoney = player.money
        var nextTotalMoneyEarned = player.totalMoneyEarned
        val updatedCompletedQuests = getStringBoolMap(player.completedQuestsJson).toMutableMap()
        val updatedRegionRep = getStringIntMap(player.regionReputationJson).toMutableMap()
        var nextDailyDay = player.dailyQuestsCompletedDay
        val updatedDailyIds = if (player.dailyQuestsCompletedDay == player.day) {
            getDailyQuestsCompletedIds(player).toMutableList()
        } else {
            mutableListOf()
        }
        val questBonusToasts = mutableListOf<String>()

        if (won) {
            updatedCompletedQuests[quest.id] = true
            quest.regionId?.let { rId ->
                updatedRegionRep[rId] = (updatedRegionRep[rId] ?: 0) + 12
            }
            if (quest.isDaily && !updatedDailyIds.contains(quest.id)) {
                nextDailyDay = player.day
                updatedDailyIds.add(quest.id)
                if ((quest.dailyBonusMoney ?: 0) > 0) {
                    val bonusRp = quest.dailyBonusMoney ?: 0
                    nextMoney += bonusRp
                    nextTotalMoneyEarned += bonusRp
                    questBonusToasts.add("Bonus Misi Harian: +${formatRupiah(bonusRp)}!")
                }
            }
            if ((quest.chainFinalRewardMoney ?: 0) > 0 || quest.chainFinalRewardItemId != null) {
                quest.chainFinalRewardMoney?.let { cm ->
                    nextMoney += cm
                    nextTotalMoneyEarned += cm
                }
                quest.chainFinalRewardItemId?.let { cid ->
                    nextInv[cid] = (nextInv[cid] ?: 0) + 1
                    itemsById[cid]?.let { cItem -> gainedNames.add("${cItem.name} [RANTAI]") }
                }
                questBonusToasts.add("Rantai Misi Selesai! Hadiah akhir diterima.")
            }

            if (quest.lootPool.isNotEmpty()) {
                val lootId = quest.lootPool[random.nextInt(quest.lootPool.size)]
                lootDropped = itemsById[lootId]
                if (lootDropped != null) {
                    nextInv[lootDropped.id] = (nextInv[lootDropped.id] ?: 0) + 1
                    gainedNames.add(lootDropped.name)
                }

                val accLootChance = getAccessoryLootBonus(player, itemsById) / 100.0
                val scrollLootChance = if (treasureWasActive) GameConfig.TREASURE_SCROLL_LOOT_BONUS else 0.0
                val setLootChance = getEquippedSetBonuses(player, itemsById).lootPct / 100.0
                val compLootChance = (getActiveCompanion(player)?.lootPctBonus ?: 0) / 100.0
                val charmLootChance = if (luckyCharmWasActive) 0.15 else 0.0
                val extraDropChance = accLootChance + scrollLootChance + setLootChance + compLootChance + charmLootChance

                if (extraDropChance > 0.0 && random.nextDouble() < extraDropChance) {
                    val extraId = quest.lootPool[random.nextInt(quest.lootPool.size)]
                    val extraItem = itemsById[extraId]
                    if (extraItem != null) {
                        nextInv[extraItem.id] = (nextInv[extraItem.id] ?: 0) + 1
                        bonusLoot = extraItem
                        gainedNames.add(extraItem.name)
                    }
                }

                quest.rareDropId?.let { rareId ->
                    val nightRareMult = if (player.timeOfDay == TimeOfDay.NIGHT.name) 1.5 else 1.0
                    val fogRareBonus = getWeatherMeta(player.weather).rareBonusPct / 100.0
                    val effectiveRareChance = quest.rareDropChance * (1.0 + extraDropChance + fogRareBonus) * nightRareMult
                    if (random.nextDouble() < effectiveRareChance) {
                        val rareItem = itemsById[rareId]
                        if (rareItem != null) {
                            nextInv[rareItem.id] = (nextInv[rareItem.id] ?: 0) + 1
                            rareLootDropped = rareItem
                            gainedNames.add("${rareItem.name} [LANGKA]")
                        }
                    }
                }
            }

            if (quest.difficulty == QuestDifficulty.BOSS) {
                nextInv["pot_healing"] = (nextInv["pot_healing"] ?: 0) + 1
                itemsById["pot_healing"]?.let { bossPot ->
                    if (bonusLoot == null) bonusLoot = bossPot
                    gainedNames.add(bossPot.name)
                }
                nextBossCleared = max(nextBossCleared, bossTier)
            }
        }

        val hpAfterBattle = max(0, player.hp - damageTaken)
        var mustRestAfter = if (shieldTriggered) false else (!won || hpAfterBattle < GameConfig.MIN_HP_TO_QUEST)
        val leveled = applyXp(player, xpGained, hpAfterBattle, itemsById)
        if (leveled.leveledUp && won) {
            mustRestAfter = false
        }

        var pendingEvent: RandomEventDefinition? = null
        if (random.nextDouble() < GameConfig.FANTASY_EVENT_CHANCE) {
            pendingEvent = pickRandomEvent("FANTASY", player.lastFantasyEventId)
        }

        val lootSummary = if (gainedNames.isEmpty()) "Tidak ada" else gainedNames.joinToString(", ")
        val enemiesText = quest.enemies
        val flavor = GameCatalog.enemyFlavorText[quest.enemyType]
        val baseFlavor = if (won) flavor?.win.orEmpty() else flavor?.lose.orEmpty()
        val flavorText = if (shieldTriggered) {
            "$baseFlavor Namun Gulungan Perisai Ajaib menyelamatkanmu tanpa goresan sedikit pun!"
        } else {
            baseFlavor
        }

        var baseNext = player.copy(
            money = nextMoney,
            totalMoneyEarned = nextTotalMoneyEarned,
            energy = max(0, player.energy - energyCost),
            heroLevel = leveled.level,
            xp = leveled.xp,
            hp = leveled.hp,
            attack = leveled.attack,
            defense = leveled.defense,
            mustRest = mustRestAfter,
            activePotionAttackBonus = 0,
            strengthTonicBonus = 0,
            luckyCharmActive = false,
            teleportScrollActive = false,
            shieldScrollActive = if (shieldTriggered) false else player.shieldScrollActive,
            treasureScrollActive = false,
            mealBuffQuestsRemaining = nextMealRem,
            mealWinBonusPct = if (nextMealRem > 0) player.mealWinBonusPct else 0,
            mealHpBuff = if (nextMealRem > 0) player.mealHpBuff else 0,
            libraryXpBonusPct = 0,
            lastBossClearedTier = nextBossCleared,
            lastCompletedQuestId = quest.id,
            questsWon = player.questsWon + if (won) 1 else 0,
            pendingEventId = pendingEvent?.id ?: player.pendingEventId,
            lastFantasyEventId = pendingEvent?.id ?: player.lastFantasyEventId,
            completedQuestsJson = encodeBoolMap(updatedCompletedQuests),
            regionReputationJson = encodeIntMap(updatedRegionRep),
            dailyQuestsCompletedDay = nextDailyDay,
            dailyQuestsCompletedIdsJson = encodeStringList(updatedDailyIds)
        )

        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()
        toasts.addAll(questBonusToasts)
        toasts.addAll(leveled.unlockToasts)

        val summary = when {
            won -> "Menang di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP${if (gainedNames.isNotEmpty()) ", dapat ${gainedNames.joinToString(", ")}" else ""}."
            shieldTriggered -> "Tertahan di ${quest.name}, tetapi Gulungan Perisai melindungimu (0 kerusakan, +$xpGained XP)."
            else -> "Kalah di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP. Pahlawan perlu istirahat."
        }
        logs.add("FANTASY" to summary)
        if (leveled.leveledUp) {
            logs.add("FANTASY" to "Naik Level! Pahlawan kini Level ${leveled.level} (Serangan ${leveled.attack}, Pertahanan ${leveled.defense}).")
        }
        leveled.unlockToasts.forEach { logs.add("FANTASY" to it) }

        if (won) {
            val bestiaryRes = recordEnemyDefeatAndBounties(baseNext, quest.enemyType, wonQuest = true)
            baseNext = bestiaryRes.player
            logs.addAll(bestiaryRes.logs)
            toasts.addAll(bestiaryRes.unlockToasts)
        }

        val report = BattleReport(
            questId = quest.id,
            questName = quest.name,
            enemies = enemiesText,
            enemyType = quest.enemyType,
            flavorText = flavorText,
            difficulty = quest.difficulty,
            won = won,
            heroPower = heroPower,
            questTarget = questTarget,
            winChancePercent = (winChance * 100).roundToInt(),
            damageTaken = damageTaken,
            xpGained = xpGained,
            leveledUp = leveled.leveledUp,
            newLevel = leveled.level,
            lootDropped = lootDropped,
            bonusLoot = bonusLoot,
            rareLootDropped = rareLootDropped,
            shieldTriggered = shieldTriggered,
            lootSummary = lootSummary,
            fantasyEventText = pendingEvent?.let { "Kejadian di jalan: ${it.title}" }
        )

        val battleRecord = BattleHistoryEntity(
            day = baseNext.day,
            questName = quest.name,
            enemies = enemiesText,
            won = won,
            damageTaken = damageTaken,
            xpGained = xpGained,
            lootSummary = lootSummary,
            timestamp = System.currentTimeMillis()
        )

        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = summary,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            battleReport = report,
            battleRecord = battleRecord,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun exploreRegion(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        regionId: String
    ): EngineMutation {
        val region = GameCatalog.regionsById[regionId]
            ?: return EngineMutation(false, "Wilayah tidak ditemukan.", player, inventory, emptyList())
        if (player.heroLevel < region.unlockLevel) {
            return EngineMutation(false, "Wilayah ${region.name} terbuka pada Level Pahlawan ${region.unlockLevel}.", player, inventory, emptyList())
        }
        if (player.energy < region.exploreEnergyCost) {
            return EngineMutation(false, "Energi tidak cukup! Butuh ${region.exploreEnergyCost} energi untuk menjelajahi ${region.name}.", player, inventory, emptyList())
        }

        var nextPlayer = player.copy(energy = max(0, player.energy - region.exploreEnergyCost))
        val nextInv = inventory.toMutableMap()
        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()

        val weatherMeta = getWeatherMeta(nextPlayer.weather)
        val roll = random.nextDouble()
        val outcomeType: String
        val progressGain: Int
        val title: String
        val description: String
        var defeatedEnemy: EnemyType? = null

        when {
            roll < 0.35 -> {
                outcomeType = "MATERIAL"
                progressGain = 20
                val matId = region.materialIds[random.nextInt(region.materialIds.size)]
                val qty = if (random.nextDouble() < 0.35 + weatherMeta.materialBonusChance) 2 else 1
                nextInv[matId] = (nextInv[matId] ?: 0) + qty
                val matName = itemsById[matId]?.name ?: matId
                title = "Menemukan Bahan Alkimia & Tempa"
                description = "Kamu mengumpulkan ${qty}x $matName di ${region.name}."
            }
            roll < 0.63 -> {
                outcomeType = "ENEMY"
                progressGain = 25
                val enemy = region.enemyTypes[random.nextInt(region.enemyTypes.size)]
                defeatedEnemy = enemy
                val xpGain = 18 + region.unlockLevel * 4
                val matId = region.materialIds.first()
                nextInv[matId] = (nextInv[matId] ?: 0) + 1
                val leveled = applyXp(nextPlayer, xpGain, nextPlayer.hp, itemsById)
                nextPlayer = nextPlayer.copy(
                    heroLevel = leveled.level,
                    xp = leveled.xp,
                    hp = leveled.hp,
                    attack = leveled.attack,
                    defense = leveled.defense
                )
                toasts.addAll(leveled.unlockToasts)
                val enemyLabel = GameCatalog.enemyLabels[enemy] ?: enemy.name
                val matName = itemsById[matId]?.name ?: "Bahan"
                title = "Penghadangan $enemyLabel"
                description = "Kamu mengalahkan $enemyLabel liar di ${region.name} (+$xpGain XP, +1 $matName)."
            }
            roll < 0.78 -> {
                outcomeType = "EVENT"
                progressGain = 20
                val pending = pickRandomEvent("FANTASY", nextPlayer.lastFantasyEventId)
                if (pending != null) {
                    nextPlayer = nextPlayer.copy(pendingEventId = pending.id, lastFantasyEventId = pending.id)
                }
                title = "Peristiwa Tak Terduga"
                description = if (pending != null) "Bertemu kejadian: ${pending.title}." else "Suasana kabut berubah misterius di sepanjang jalur."
            }
            roll < 0.90 -> {
                outcomeType = "HIDDEN_PATH"
                progressGain = 35
                val foundMoney = 15_000 + region.unlockLevel * 3_000
                val xpGain = 22 + region.unlockLevel * 3
                val revealedMap = getStringBoolMap(nextPlayer.revealedHiddenRegionsJson).toMutableMap()
                revealedMap[regionId] = true
                nextPlayer = nextPlayer.copy(
                    money = nextPlayer.money + foundMoney,
                    totalMoneyEarned = nextPlayer.totalMoneyEarned + foundMoney,
                    revealedHiddenRegionsJson = encodeBoolMap(revealedMap)
                )
                val leveled = applyXp(nextPlayer, xpGain, nextPlayer.hp, itemsById)
                nextPlayer = nextPlayer.copy(
                    heroLevel = leveled.level,
                    xp = leveled.xp,
                    hp = leveled.hp,
                    attack = leveled.attack,
                    defense = leveled.defense
                )
                toasts.addAll(leveled.unlockToasts)
                title = "Jalur Rahasia Terbuka!"
                description = "Menemukan jalan pintas kuno & lokasi tersembunyi (+${formatRupiah(foundMoney)}, +$xpGain XP, +35% peta)."
            }
            else -> {
                outcomeType = "NOTHING"
                progressGain = 15
                title = "Patroli Tenang"
                description = "Area ${region.name} tampak sepi, namun pemetaan wilayah tetap bertambah +15%."
            }
        }

        val progMap = getRegionProgressMap(nextPlayer).toMutableMap()
        val prevProg = progMap[regionId] ?: 0
        val totalProgressGain = progressGain + weatherMeta.exploreProgressBonus
        val nextProg = min(100, prevProg + totalProgressGain)
        progMap[regionId] = nextProg
        val repMap = getStringIntMap(nextPlayer.regionReputationJson).toMutableMap()
        repMap[regionId] = (repMap[regionId] ?: 0) + 8
        nextPlayer = nextPlayer.copy(
            regionProgressJson = encodeIntMap(progMap),
            regionReputationJson = encodeIntMap(repMap)
        )

        val regionCompletedNow = prevProg < 100 && nextProg >= 100
        if (regionCompletedNow) {
            nextPlayer = nextPlayer.copy(
                money = nextPlayer.money + region.exploreBonusMoney,
                totalMoneyEarned = nextPlayer.totalMoneyEarned + region.exploreBonusMoney
            )
            nextInv[region.exploreBonusItemId] = (nextInv[region.exploreBonusItemId] ?: 0) + 1
            val bonusItemName = itemsById[region.exploreBonusItemId]?.name ?: region.exploreBonusItemId
            val completeMsg = "Peta ${region.name} 100%! Bos Wilayah \"${region.bossName}\" terbuka + hadiah ${formatRupiah(region.exploreBonusMoney)} & 1x $bonusItemName!"
            toasts.add(completeMsg)
            logs.add("FANTASY" to completeMsg)
        }

        val bestiaryRes = recordEnemyDefeatAndBounties(nextPlayer, defeatedEnemy, explored = true)
        nextPlayer = bestiaryRes.player
        logs.addAll(bestiaryRes.logs)
        toasts.addAll(bestiaryRes.unlockToasts)

        logs.add("FANTASY" to "Jelajah ${region.name} ($title): $description")

        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = description,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            exploreOutcome = ExploreOutcome(
                type = outcomeType,
                title = title,
                description = description,
                progressGain = progressGain,
                regionCompletedNow = regionCompletedNow
            ),
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun challengeRegionalBoss(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        regionId: String
    ): EngineMutation {
        val region = GameCatalog.regionsById[regionId]
            ?: return EngineMutation(false, "Wilayah tidak ditemukan.", player, inventory, emptyList())
        val progress = getRegionProgressMap(player)[regionId] ?: 0
        if (progress < 100) {
            return EngineMutation(false, "Selesaikan eksplorasi ${region.name} hingga 100% terlebih dahulu.", player, inventory, emptyList())
        }
        if (player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST) {
            return EngineMutation(false, "Pahlawan terluka! Istirahat atau gunakan Ramuan Penyembuh terlebih dahulu.", player, inventory, emptyList())
        }
        val energyCost = 25
        if (player.energy < energyCost) {
            return EngineMutation(false, "Energi tidak cukup! Butuh $energyCost energi melawan ${region.bossName}.", player, inventory, emptyList())
        }

        val heroPower = getHeroPower(player, itemsById)
        val hasPotionBonus = player.activePotionAttackBonus > 0
        val accLuckPct = getAccessoryLuckBonus(player, itemsById)
        val extraWinPct = getPlayerQuestExtraWinBonusPct(player)
        val winChance = calculateWinChance(
            heroPower,
            region.bossDifficulty,
            hasPotionBonus,
            accLuckPct,
            extraWinPct
        )
        val won = random.nextDouble() <= winChance
        val shieldTriggered = !won && player.shieldScrollActive

        val prevMealRem = if (player.mealBuffQuestsRemaining > 0) {
            player.mealBuffQuestsRemaining
        } else if (player.mealWinBonusPct > 0 || player.mealHpBuff > 0) {
            1
        } else {
            0
        }
        val nextMealRem = max(0, prevMealRem - 1)

        val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
        val armorReduction = floor(armorPower * 0.2).toInt()
        val afterArmor = max(4, (if (won) 18 else 48) - armorReduction)
        val damageTaken = if (shieldTriggered) 0 else max(0, afterArmor - player.mealHpBuff)
        val baseXp = if (won) region.bossXpReward else floor(region.bossXpReward * 0.25).toInt()
        val xpGained = if (player.libraryXpBonusPct > 0) {
            (baseXp * (1.0 + player.libraryXpBonusPct / 100.0)).roundToInt()
        } else baseXp

        val nextInv = inventory.toMutableMap()
        var lootDropped: ItemEntity? = null
        val bossClearedMap = getRegionBossClearedMap(player).toMutableMap()
        val repMap = getStringIntMap(player.regionReputationJson).toMutableMap()
        if (won) {
            nextInv[region.bossLootId] = (nextInv[region.bossLootId] ?: 0) + 1
            lootDropped = itemsById[region.bossLootId]
            bossClearedMap[regionId] = true
            repMap[regionId] = (repMap[regionId] ?: 0) + 40
        }

        val hpAfter = max(0, player.hp - damageTaken)
        val leveled = applyXp(player, xpGained, hpAfter, itemsById)
        var nextPlayer = player.copy(
            energy = max(0, player.energy - energyCost),
            heroLevel = leveled.level,
            xp = leveled.xp,
            hp = leveled.hp,
            attack = leveled.attack,
            defense = leveled.defense,
            mustRest = if (shieldTriggered || (leveled.leveledUp && won)) false else (!won || hpAfter < GameConfig.MIN_HP_TO_QUEST),
            activePotionAttackBonus = 0,
            strengthTonicBonus = 0,
            luckyCharmActive = false,
            teleportScrollActive = false,
            shieldScrollActive = if (shieldTriggered) false else player.shieldScrollActive,
            treasureScrollActive = false,
            mealBuffQuestsRemaining = nextMealRem,
            mealWinBonusPct = if (nextMealRem > 0) player.mealWinBonusPct else 0,
            mealHpBuff = if (nextMealRem > 0) player.mealHpBuff else 0,
            libraryXpBonusPct = 0,
            questsWon = player.questsWon + if (won) 1 else 0,
            regionBossClearedJson = encodeBoolMap(bossClearedMap),
            regionReputationJson = encodeIntMap(repMap)
        )

        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()
        toasts.addAll(leveled.unlockToasts)

        val lootName = lootDropped?.name ?: "Tidak ada"
        val msg = when {
            won -> "Bos Wilayah Tumbang! Mengalahkan ${region.bossName} di ${region.name} (+$xpGained XP, dapat $lootName)."
            shieldTriggered -> "Tertahan melawan ${region.bossName}, Gulungan Perisai menyelamatkanmu (0 luka, +$xpGained XP)."
            else -> "Kalah melawan Bos Wilayah ${region.bossName} (-$damageTaken HP, +$xpGained XP)."
        }
        logs.add("FANTASY" to msg)

        if (won) {
            val bestiaryRes = recordEnemyDefeatAndBounties(nextPlayer, region.bossEnemyType, wonQuest = true)
            nextPlayer = bestiaryRes.player
            logs.addAll(bestiaryRes.logs)
            toasts.addAll(bestiaryRes.unlockToasts)
        }

        val flavor = GameCatalog.enemyFlavorText[region.bossEnemyType]
        val report = BattleReport(
            questId = "regboss_$regionId",
            questName = "Bos Wilayah: ${region.bossName}",
            enemies = region.bossName,
            enemyType = region.bossEnemyType,
            flavorText = if (won) flavor?.win.orEmpty() else flavor?.lose.orEmpty(),
            difficulty = QuestDifficulty.ELITE,
            won = won,
            heroPower = heroPower,
            questTarget = region.bossDifficulty,
            winChancePercent = (winChance * 100).roundToInt(),
            damageTaken = damageTaken,
            xpGained = xpGained,
            leveledUp = leveled.leveledUp,
            newLevel = leveled.level,
            lootDropped = lootDropped,
            bonusLoot = null,
            rareLootDropped = null,
            shieldTriggered = shieldTriggered,
            lootSummary = if (won) lootName else "Tidak ada",
            fantasyEventText = null
        )

        val battleRecord = BattleHistoryEntity(
            day = nextPlayer.day,
            questName = report.questName,
            enemies = region.bossName,
            won = won,
            damageTaken = damageTaken,
            xpGained = xpGained,
            lootSummary = report.lootSummary,
            timestamp = System.currentTimeMillis()
        )

        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            battleReport = report,
            battleRecord = battleRecord,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun claimBounty(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        bountyId: String
    ): EngineMutation {
        val bounties = getBounties(player)
        val target = bounties.find { it.id == bountyId }
            ?: return EngineMutation(false, "Tugas Guild tidak ditemukan.", player, inventory, emptyList())
        if (target.claimed) {
            return EngineMutation(false, "Hadiah tugas sudah diklaim.", player, inventory, emptyList())
        }
        if (target.currentCount < target.targetCount) {
            return EngineMutation(false, "Syarat tugas belum selesai.", player, inventory, emptyList())
        }

        val nextInv = inventory.toMutableMap()
        target.rewardItemId?.let { id ->
            nextInv[id] = (nextInv[id] ?: 0) + 1
        }

        val updatedBounties = bounties.map { if (it.id == bountyId) it.copy(claimed = true) else it }
        val afterMoney = player.copy(
            money = player.money + target.rewardMoney,
            totalMoneyEarned = player.totalMoneyEarned + target.rewardMoney,
            bountyDay = player.day,
            bountiesJson = encodeBounties(updatedBounties)
        )
        val leveled = applyXp(afterMoney, target.rewardXp, afterMoney.hp, itemsById)
        val nextPlayer = afterMoney.copy(
            heroLevel = leveled.level,
            xp = leveled.xp,
            hp = leveled.hp,
            attack = leveled.attack,
            defense = leveled.defense
        )

        val itemName = target.rewardItemId?.let { itemsById[it]?.name }
        val msg = "Klaim Papan Guild (${target.title}): +${formatRupiah(target.rewardMoney)}, +${target.rewardXp} XP${if (itemName != null) ", +1 $itemName" else ""}."

        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("FANTASY" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = leveled.unlockToasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun startDungeon(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): EngineMutation {
        val currentDungeon = getDungeonState(player)
        if (currentDungeon.active) {
            return EngineMutation(false, "Ekspedisi Dungeon sedang berjalan.", player, inventory, emptyList())
        }
        if (player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST) {
            return EngineMutation(false, "Pahlawan terluka! Istirahat atau pulihkan HP dahulu.", player, inventory, emptyList())
        }
        if (player.energy < GameConfig.DUNGEON_START_ENERGY) {
            return EngineMutation(false, "Butuh ${GameConfig.DUNGEON_START_ENERGY} energi untuk masuk Lantai 1 Dungeon.", player, inventory, emptyList())
        }

        val prepPlayer = player.copy(
            energy = player.energy - GameConfig.DUNGEON_START_ENERGY,
            dungeonJson = encodeDungeonState(DungeonRunState(active = true, floor = 0, maxFloors = 3, awaitingChoice = false))
        )
        return resolveDungeonFloor(prepPlayer, inventory, itemsById, 1)
    }

    fun continueDungeon(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): EngineMutation {
        val dungeon = getDungeonState(player)
        if (!dungeon.active || !dungeon.awaitingChoice || dungeon.floor >= dungeon.maxFloors) {
            return EngineMutation(false, "Tidak dapat melanjutkan lantai dungeon.", player, inventory, emptyList())
        }
        if (player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST) {
            return EngineMutation(false, "HP terlalu rendah untuk turun ke lantai berikutnya! Pilih Mundur.", player, inventory, emptyList())
        }
        if (player.energy < GameConfig.DUNGEON_STEP_ENERGY) {
            return EngineMutation(false, "Butuh ${GameConfig.DUNGEON_STEP_ENERGY} energi untuk lanjut, atau pilih Mundur & Simpan Jarahan.", player, inventory, emptyList())
        }

        val prepPlayer = player.copy(energy = player.energy - GameConfig.DUNGEON_STEP_ENERGY)
        return resolveDungeonFloor(prepPlayer, inventory, itemsById, dungeon.floor + 1)
    }

    fun retreatDungeon(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): EngineMutation {
        val dungeon = getDungeonState(player)
        if (!dungeon.active) {
            return EngineMutation(false, "Tidak ada ekspedisi dungeon yang aktif.", player, inventory, emptyList())
        }

        val nextInv = inventory.toMutableMap()
        dungeon.accumulatedLootIds.forEach { id ->
            nextInv[id] = (nextInv[id] ?: 0) + 1
        }

        val resetDungeon = DungeonRunState(
            active = false,
            floor = 0,
            maxFloors = 3,
            awaitingChoice = false,
            lastFloorText = "Berhasil mundur dari Lantai ${dungeon.floor} sambil menyelamatkan seluruh jarahan."
        )
        val afterMoney = player.copy(
            money = player.money + dungeon.accumulatedMoney,
            totalMoneyEarned = player.totalMoneyEarned + dungeon.accumulatedMoney,
            dungeonJson = encodeDungeonState(resetDungeon)
        )
        val leveled = applyXp(afterMoney, dungeon.accumulatedXp, afterMoney.hp, itemsById)
        val nextPlayer = afterMoney.copy(
            heroLevel = leveled.level,
            xp = leveled.xp,
            hp = leveled.hp,
            attack = leveled.attack,
            defense = leveled.defense
        )

        val msg = "Mundur aman dari Dungeon (Lantai ${dungeon.floor}): mengamankan ${formatRupiah(dungeon.accumulatedMoney)}, +${dungeon.accumulatedXp} XP, dan ${dungeon.accumulatedLootIds.size} jarahan!"
        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf("FANTASY" to msg) + streakRes.logs + goalRes.logs,
            unlockToasts = leveled.unlockToasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    private fun resolveDungeonFloor(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        floor: Int
    ): EngineMutation {
        val floorEnemyTypes = listOf(EnemyType.GOBLIN, EnemyType.UNDEAD, EnemyType.DRAGON)
        val floorLootPools = listOf(
            listOf("loot_goblin_fang", "mat_forest_herb"),
            listOf("loot_mana_shard", "mat_ancient_ore", "mat_rune_shard"),
            listOf("loot_soul_stone", "loot_wyvern_scale", "mat_shadow_dust")
        )

        val enemyType = floorEnemyTypes[(floor - 1).coerceIn(0, floorEnemyTypes.lastIndex)]
        val heroPower = getHeroPower(player, itemsById)
        val floorDifficulty = 16 + floor * 11 + max(0, player.heroLevel - 1) * 3
        val extraWinPct = getPlayerQuestExtraWinBonusPct(player)
        val winChance = calculateWinChance(
            heroPower,
            floorDifficulty,
            player.activePotionAttackBonus > 0,
            getAccessoryLuckBonus(player, itemsById),
            extraWinPct
        )

        val won = random.nextDouble() <= winChance
        val shieldTriggered = !won && player.shieldScrollActive
        val currentDungeon = getDungeonState(player)
        val nextInv = inventory.toMutableMap()
        val logs = mutableListOf<Pair<String, String>>()
        val toasts = mutableListOf<String>()

        var nextPlayer = player.copy(
            shieldScrollActive = if (shieldTriggered) false else player.shieldScrollActive
        )

        val enemyLabel = GameCatalog.enemyLabels[enemyType] ?: enemyType.name

        if (won) {
            val pool = floorLootPools[(floor - 1).coerceIn(0, floorLootPools.lastIndex)]
            val droppedId = pool[random.nextInt(pool.size)]
            val floorMoney = 20_000 * floor
            val floorXp = 30 * floor
            val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
            val damage = max(3, 8 + floor * 4 - floor(armorPower * 0.2).toInt())

            nextPlayer = nextPlayer.copy(hp = max(1, nextPlayer.hp - damage))
            val totalMoney = currentDungeon.accumulatedMoney + floorMoney
            val totalXp = currentDungeon.accumulatedXp + floorXp
            val totalLoot = currentDungeon.accumulatedLootIds + droppedId

            val bestiaryRes = recordEnemyDefeatAndBounties(nextPlayer, enemyType)
            nextPlayer = bestiaryRes.player
            logs.addAll(bestiaryRes.logs)
            toasts.addAll(bestiaryRes.unlockToasts)

            val dropName = itemsById[droppedId]?.name ?: droppedId

            if (floor >= 3) {
                val grandBonusMoney = 40_000
                val finalMoney = totalMoney + grandBonusMoney
                totalLoot.forEach { id -> nextInv[id] = (nextInv[id] ?: 0) + 1 }
                nextInv["pot_greater_healing"] = (nextInv["pot_greater_healing"] ?: 0) + 1

                val summary = "Lantai 3 Dungeon ditaklukkan! Membawa pulang ${formatRupiah(finalMoney)}, +$totalXp XP, ${totalLoot.size} jarahan, dan 1x Ramuan Pemulih Agung!"
                val clearedState = DungeonRunState(active = false, floor = 0, maxFloors = 3, awaitingChoice = false, lastFloorText = summary)

                val afterMoney = nextPlayer.copy(
                    money = nextPlayer.money + finalMoney,
                    totalMoneyEarned = nextPlayer.totalMoneyEarned + finalMoney,
                    dungeonJson = encodeDungeonState(clearedState)
                )
                val leveled = applyXp(afterMoney, totalXp, afterMoney.hp, itemsById)
                nextPlayer = afterMoney.copy(
                    heroLevel = leveled.level,
                    xp = leveled.xp,
                    hp = leveled.hp,
                    attack = leveled.attack,
                    defense = leveled.defense
                )
                toasts.addAll(leveled.unlockToasts)
                logs.add("FANTASY" to summary)

                val streakRes = applyDailyActionStreak(nextPlayer)
                val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)
                return EngineMutation(
                    ok = true,
                    message = summary,
                    player = goalRes.player,
                    updatedInventory = goalRes.inventory,
                    logs = logs + streakRes.logs + goalRes.logs,
                    unlockToasts = toasts + streakRes.unlockToasts,
                    completedGoalTitles = goalRes.completedTitles,
                    endingTriggered = goalRes.endingTriggered
                )
            }

            val floorMsg = "Menang di Lantai $floor ($enemyLabel): Simpan sementara +${formatRupiah(floorMoney)}, +$floorXp XP, $dropName. Pilih Lanjut atau Mundur!"
            val nextDungeon = DungeonRunState(
                active = true,
                floor = floor,
                maxFloors = 3,
                awaitingChoice = true,
                accumulatedMoney = totalMoney,
                accumulatedXp = totalXp,
                accumulatedLootIds = totalLoot,
                lastFloorText = floorMsg
            )
            nextPlayer = nextPlayer.copy(dungeonJson = encodeDungeonState(nextDungeon))
            logs.add("FANTASY" to floorMsg)

            val streakRes = applyDailyActionStreak(nextPlayer)
            val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)
            return EngineMutation(
                ok = true,
                message = floorMsg,
                player = goalRes.player,
                updatedInventory = goalRes.inventory,
                logs = logs + streakRes.logs + goalRes.logs,
                unlockToasts = toasts + streakRes.unlockToasts,
                completedGoalTitles = goalRes.completedTitles,
                endingTriggered = goalRes.endingTriggered
            )
        }

        // Lost in dungeon
        val lossDamage = if (shieldTriggered) 0 else 25 + floor * 10
        val hpAfter = max(0, nextPlayer.hp - lossDamage)
        val failMsg = if (shieldTriggered) {
            "Kalah di Lantai $floor Dungeon, tapi Gulungan Perisai menyelamatkanmu (0 luka). Jarahan lantai ini gagal diamankan."
        } else {
            "Kalah di Lantai $floor Dungeon melawan $enemyLabel (-$lossDamage HP)! Jarahan sementara hangus."
        }
        val failedDungeon = DungeonRunState(active = false, floor = 0, maxFloors = 3, awaitingChoice = false, lastFloorText = failMsg)
        nextPlayer = nextPlayer.copy(
            hp = hpAfter,
            mustRest = if (shieldTriggered) false else hpAfter < GameConfig.MIN_HP_TO_QUEST,
            dungeonJson = encodeDungeonState(failedDungeon)
        )
        logs.add("FANTASY" to failMsg)

        val streakRes = applyDailyActionStreak(nextPlayer)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)
        return EngineMutation(
            ok = true,
            message = failMsg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = logs + streakRes.logs + goalRes.logs,
            unlockToasts = toasts + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun resolveRandomEvent(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        choiceId: String
    ): EngineMutation {
        val eventId = player.pendingEventId
        val event = eventId?.let { GameCatalog.randomEventsById[it] }
            ?: return EngineMutation(false, "Tidak ada kejadian aktif.", player.copy(pendingEventId = null), inventory, emptyList())

        val choice = event.choices.find { it.id == choiceId }
            ?: return EngineMutation(false, "Pilihan kejadian tidak valid.", player, inventory, emptyList())

        if (choice.minMoneyCost != null && player.money < choice.minMoneyCost) {
            return EngineMutation(
                false,
                "Uang tidak cukup (${formatRupiah(choice.minMoneyCost)}). Pilih opsi lain.",
                player,
                inventory,
                emptyList()
            )
        }

        val succeeded = if (choice.chance == null || choice.chance >= 1.0) true else random.nextDouble() < choice.chance
        val effect = if (succeeded || choice.failureEffect == null) choice.successEffect else choice.failureEffect
        val outcomeText = if (succeeded || choice.failureText == null) choice.successText else choice.failureText

        val nextInv = inventory.toMutableMap()
        effect.itemId?.let { id ->
            nextInv[id] = (nextInv[id] ?: 0) + effect.itemQty
        }

        val nextMoney = max(0, player.money + effect.money)
        val nextEarned = player.totalMoneyEarned + if (effect.money > 0) effect.money else 0
        val nextEnergy = (player.energy + effect.energy).coerceIn(0, GameConfig.MAX_ENERGY)
        val maxHpBefore = getPlayerMaxHp(player, itemsById)
        val nextHpRaw = (player.hp + effect.hp).coerceIn(0, maxHpBefore)
        val nextMustRest = if (nextHpRaw < GameConfig.MIN_HP_TO_QUEST) true else player.mustRest

        val leveled = if (effect.xp > 0) applyXp(player, effect.xp, nextHpRaw, itemsById) else null

        val baseNext = player.copy(
            money = nextMoney,
            totalMoneyEarned = nextEarned,
            energy = nextEnergy,
            hp = leveled?.hp ?: nextHpRaw,
            heroLevel = leveled?.level ?: player.heroLevel,
            xp = leveled?.xp ?: player.xp,
            attack = leveled?.attack ?: player.attack,
            defense = leveled?.defense ?: player.defense,
            mustRest = nextMustRest,
            pendingEventId = null
        )

        val logMsg = "${event.title} (${choice.label}): $outcomeText"
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, nextInv, itemsById)

        return EngineMutation(
            ok = true,
            message = outcomeText,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = listOf(event.world to logMsg) + streakRes.logs + goalRes.logs,
            unlockToasts = (leveled?.unlockToasts ?: emptyList()) + streakRes.unlockToasts,
            completedGoalTitles = goalRes.completedTitles,
            endingTriggered = goalRes.endingTriggered
        )
    }

    fun toInventoryEntities(map: Map<String, Int>): List<InventoryEntity> {
        return map.entries.filter { it.value > 0 }.map { InventoryEntity(it.key, it.value) }
    }
}
