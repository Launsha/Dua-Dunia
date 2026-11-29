package com.duadunia.app.engine

import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.GoalDefinition
import com.duadunia.app.config.GoalType
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuestDifficulty
import com.duadunia.app.config.RandomEventDefinition
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.random.Random

data class BattleReport(
    val questName: String,
    val enemies: String,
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
    val lootSummary: String,
    val fantasyEventText: String?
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
    val unlockToasts: List<String> = emptyList(),
    val completedGoalTitles: List<String> = emptyList(),
    val endingTriggered: Boolean = false
)

class GameEngine(private val random: Random = Random.Default) {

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

    fun getMaxHp(heroLevel: Int): Int {
        return GameConfig.BASE_MAX_HP + (heroLevel - 1) * GameConfig.HP_PER_LEVEL
    }

    fun getXpToNextLevel(heroLevel: Int): Int {
        return heroLevel * GameConfig.XP_PER_LEVEL_MULTIPLIER
    }

    fun getHeroPower(player: PlayerEntity, itemsById: Map<String, ItemEntity>): Int {
        val weaponPower = player.weaponId?.let { itemsById[it]?.power } ?: 0
        val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
        return player.attack + player.defense + weaponPower + armorPower
    }

    fun getAvailableBossTier(player: PlayerEntity): Int {
        val tier = player.heroLevel / 5
        return if (tier > player.lastBossClearedTier) tier else 0
    }

    fun getQuestTargetDifficulty(quest: QuestDefinition, player: PlayerEntity): Int {
        if (quest.difficulty != QuestDifficulty.BOSS) return quest.baseDifficulty
        val tier = max(1, max(getAvailableBossTier(player), player.heroLevel / 5))
        return quest.baseDifficulty + tier * GameConfig.BOSS_DIFFICULTY_PER_TIER
    }

    fun getQuestSuggestedMinPower(quest: QuestDefinition, player: PlayerEntity): Int {
        val target = getQuestTargetDifficulty(quest, player)
        val baseHeroPower = GameConfig.INITIAL_ATTACK + GameConfig.INITIAL_DEFENSE
        return max(baseHeroPower, target - GameConfig.SUGGESTED_MIN_POWER_OFFSET)
    }

    fun calculateWinChance(
        heroPower: Int,
        questDifficulty: Int,
        hasPotionBonus: Boolean = false
    ): Double {
        val potionBonus = if (hasPotionBonus) GameConfig.POTION_WIN_CHANCE_BONUS else 0.0
        val raw = GameConfig.BASE_WIN_CHANCE + (heroPower - questDifficulty) * GameConfig.POWER_DIFF_WEIGHT + potionBonus
        return raw.coerceIn(GameConfig.MIN_WIN_CHANCE, GameConfig.MAX_WIN_CHANCE)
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
                    qty > 0 && itemsById[id]?.type == "weapon"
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

    private data class StreakResult(
        val player: PlayerEntity,
        val logs: List<Pair<String, String>>,
        val unlockToasts: List<String>
    )

    private fun applyDailyActionStreak(player: PlayerEntity): StreakResult {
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

    private data class GoalsEvalResult(
        val player: PlayerEntity,
        val inventory: Map<String, Int>,
        val logs: List<Pair<String, String>>,
        val completedTitles: List<String>,
        val endingTriggered: Boolean
    )

    private fun evaluateGoalsAndEnding(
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

            if (goal.reward.money > 0) {
                updatedMoney += goal.reward.money
                updatedEarned += goal.reward.money
            }
            goal.reward.itemId?.let { itemId ->
                nextInv[itemId] = (nextInv[itemId] ?: 0) + goal.reward.itemQty
                val item = itemsById[itemId]
                if (item?.type == "weapon" && updatedWeapon == null) {
                    updatedWeapon = item.id
                } else if (item?.type == "armor" && updatedArmor == null) {
                    updatedArmor = item.id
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

    private fun pickRandomEvent(world: String, lastEventId: String?): RandomEventDefinition? {
        val candidates = GameCatalog.randomEvents.filter { it.world == world }
        if (candidates.isEmpty()) return null
        val filtered = if (candidates.size > 1) candidates.filter { it.id != lastEventId } else candidates
        return filtered[random.nextInt(filtered.size)]
    }

    private data class LevelUpResult(
        val level: Int,
        val xp: Int,
        val attack: Int,
        val defense: Int,
        val hp: Int,
        val leveledUp: Boolean,
        val unlockToasts: List<String>
    )

    private fun applyXp(player: PlayerEntity, xpGained: Int, currentHp: Int): LevelUpResult {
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
            nextHp = getMaxHp(nextLevel)
            leveledUp = true

            if (prevLevel < 3 && nextLevel >= 3) {
                toasts.add("Terbuka: Misi baru \"Katakomba Abadi\" (Level 3) di tab Fantasi!")
            }
            if (prevLevel < 5 && nextLevel >= 5) {
                toasts.add("Terbuka: Misi Bos \"Takhta Raja Bayangan\" (Level 5)!")
            }
            if (prevLevel < 7 && nextLevel >= 7) {
                toasts.add("Terbuka: Misi baru \"Benteng Naga Kuno\" (Level 7) di tab Fantasi!")
            }
        }
        return LevelUpResult(
            level = nextLevel,
            xp = nextXp,
            attack = nextAttack,
            defense = nextDefense,
            hp = min(getMaxHp(nextLevel), nextHp),
            leveledUp = leveledUp,
            unlockToasts = toasts
        )
    }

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
        if (player.energy < job.energyCost) {
            return EngineMutation(
                false,
                "Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.",
                player,
                inventory,
                emptyList()
            )
        }

        val baseNext = player.copy(
            energy = max(0, player.energy - job.energyCost),
            money = player.money + job.pay,
            totalMoneyEarned = player.totalMoneyEarned + job.pay
        )
        val msg = "Menyelesaikan ${job.name}: +${formatRupiah(job.pay)} (-${job.energyCost} Energi)."
        val streakRes = applyDailyActionStreak(baseNext)
        val goalRes = evaluateGoalsAndEnding(streakRes.player, inventory, itemsById)
        val allLogs = listOf("REAL" to msg) + streakRes.logs + goalRes.logs

        return EngineMutation(
            ok = true,
            message = msg,
            player = goalRes.player,
            updatedInventory = goalRes.inventory,
            logs = allLogs,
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

        val maxHp = getMaxHp(player.heroLevel)
        val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + action.energyRestore)
        val nextHp = min(maxHp, player.hp + action.hpRestore)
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

    fun advanceDay(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>
    ): EngineMutation {
        val prevDay = player.day
        val nextDay = prevDay + 1
        val maxHp = getMaxHp(player.heroLevel)
        val nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + GameConfig.NEXT_DAY_ENERGY_RESTORE)
        val nextHp = min(maxHp, player.hp + GameConfig.NEXT_DAY_HP_RESTORE)
        val nextStreak = if (player.lastActionDay < prevDay) 0 else player.dailyStreak

        val logs = mutableListOf<Pair<String, String>>()
        val unlockToasts = mutableListOf<String>()
        val baseMsg = "Memasuki Hari ke-$nextDay. Energi pulih menjadi $nextEnergy/100."
        logs.add("REAL" to baseMsg)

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
        }

        val baseNext = player.copy(
            day = nextDay,
            energy = nextEnergy,
            hp = nextHp,
            mustRest = false,
            dailyStreak = nextStreak,
            pendingEventId = pendingEvent?.id ?: player.pendingEventId,
            lastRealEventId = pendingEvent?.id ?: player.lastRealEventId
        )
        val goalRes = evaluateGoalsAndEnding(baseNext, inventory, itemsById)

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
        itemId: String
    ): EngineMutation {
        val item = itemsById[itemId]
        if (item == null || item.type == "loot" || item.price <= 0) {
            return EngineMutation(false, "Barang tidak tersedia di toko.", player, inventory, emptyList())
        }
        if (player.money < item.price) {
            return EngineMutation(
                false,
                "Uang tidak cukup untuk membeli ${item.name} (${formatRupiah(item.price)}).",
                player,
                inventory,
                emptyList()
            )
        }

        val nextInv = inventory.toMutableMap()
        nextInv[item.id] = (nextInv[item.id] ?: 0) + 1

        val nextWeapon = if (item.type == "weapon" && player.weaponId == null) item.id else player.weaponId
        val nextArmor = if (item.type == "armor" && player.armorId == null) item.id else player.armorId
        val baseNext = player.copy(
            money = player.money - item.price,
            weaponId = nextWeapon,
            armorId = nextArmor
        )

        val msg = "Membeli ${item.name} seharga ${formatRupiah(item.price)}."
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

    fun equipItem(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String
    ): EngineMutation {
        val item = itemsById[itemId]
        if (item == null || (item.type != "weapon" && item.type != "armor")) {
            return EngineMutation(false, "Item tidak dapat dipasang.", player, inventory, emptyList())
        }
        if ((inventory[itemId] ?: 0) <= 0) {
            return EngineMutation(false, "Item tidak ada di inventori.", player, inventory, emptyList())
        }

        val baseNext = player.copy(
            weaponId = if (item.type == "weapon") item.id else player.weaponId,
            armorId = if (item.type == "armor") item.id else player.armorId
        )
        val statLabel = if (item.type == "weapon") "Serangan" else "Pertahanan"
        val msg = "Memasang perlengkapan: ${item.name} (+${item.power} $statLabel)."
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

    fun usePotion(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        itemsById: Map<String, ItemEntity>,
        itemId: String
    ): EngineMutation {
        val item = itemsById[itemId]
        val qty = inventory[itemId] ?: 0
        if (item == null || item.type != "potion" || qty <= 0) {
            return EngineMutation(false, "Ramuan tidak tersedia.", player, inventory, emptyList())
        }

        val nextInv = inventory.toMutableMap()
        if (qty <= 1) nextInv.remove(itemId) else nextInv[itemId] = qty - 1

        val maxHp = getMaxHp(player.heroLevel)
        val baseNext: PlayerEntity
        val msg: String

        if (item.id == "pot_healing") {
            val nextHp = min(maxHp, player.hp + item.power)
            val healed = nextHp - player.hp
            baseNext = player.copy(
                hp = nextHp,
                mustRest = if (nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest
            )
            msg = "Meminum ${item.name}: memulihkan +$healed HP (HP $nextHp/$maxHp)."
        } else {
            val bonusPct = (GameConfig.POTION_WIN_CHANCE_BONUS * 100).roundToInt()
            baseNext = player.copy(
                activePotionAttackBonus = bonusPct
            )
            msg = "Meminum ${item.name}: +$bonusPct% Peluang menang untuk 1 misi berikutnya!"
        }

        val streakRes = applyDailyActionStreak(baseNext)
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

        val earned = item.sellValue * sellCount
        val baseNext = player.copy(
            money = player.money + earned,
            totalMoneyEarned = player.totalMoneyEarned + earned,
            weaponId = if (player.weaponId == itemId && remaining <= 0) null else player.weaponId,
            armorId = if (player.armorId == itemId && remaining <= 0) null else player.armorId
        )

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
                "Pahlawan terluka! Istirahat di Dunia Nyata atau minum Ramuan Penyembuh terlebih dahulu.",
                player,
                inventory,
                emptyList()
            )
        }

        val bossTier = if (quest.difficulty == QuestDifficulty.BOSS) getAvailableBossTier(player) else 0
        if (quest.difficulty == QuestDifficulty.BOSS && bossTier == 0) {
            return EngineMutation(
                false,
                "Misi Bos terbuka setiap mencapai kelipatan 5 level pahlawan.",
                player,
                inventory,
                emptyList()
            )
        }
        if (quest.difficulty != QuestDifficulty.BOSS && player.heroLevel < quest.unlockLevel) {
            return EngineMutation(
                false,
                "Misi ${quest.name} terbuka pada Level Pahlawan ${quest.unlockLevel}.",
                player,
                inventory,
                emptyList()
            )
        }

        if (player.energy < quest.energyCost) {
            return EngineMutation(
                false,
                "Energi tidak cukup! Butuh ${quest.energyCost} energi untuk ${quest.name}.",
                player,
                inventory,
                emptyList()
            )
        }

        val heroPower = getHeroPower(player, itemsById)
        val questTarget = getQuestTargetDifficulty(quest, player)
        val hasPotionBonus = player.activePotionAttackBonus > 0
        val winChance = calculateWinChance(heroPower, questTarget, hasPotionBonus)
        val won = random.nextDouble() <= winChance

        val nextInv = inventory.toMutableMap()
        val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
        val armorReduction = floor(armorPower * 0.2).toInt()
        val rawDamage = if (won) {
            random.nextInt(quest.minWinDamage, quest.maxWinDamage + 1)
        } else {
            random.nextInt(quest.minLossDamage, quest.maxLossDamage + 1)
        }
        val damageTaken = max(2, rawDamage - armorReduction)

        val xpGained = if (won) {
            if (quest.difficulty == QuestDifficulty.BOSS) quest.xpReward * max(1, bossTier) else quest.xpReward
        } else {
            floor(quest.xpReward * 0.25).toInt()
        }

        var lootDropped: ItemEntity? = null
        val gainedNames = mutableListOf<String>()
        var nextBossCleared = player.lastBossClearedTier

        if (won && quest.lootPool.isNotEmpty()) {
            val lootId = quest.lootPool[random.nextInt(quest.lootPool.size)]
            lootDropped = itemsById[lootId]
            if (lootDropped != null) {
                nextInv[lootDropped.id] = (nextInv[lootDropped.id] ?: 0) + 1
                gainedNames.add(lootDropped.name)
            }
            if (quest.difficulty == QuestDifficulty.BOSS) {
                nextInv["pot_healing"] = (nextInv["pot_healing"] ?: 0) + 1
                itemsById["pot_healing"]?.let { gainedNames.add(it.name) }
                nextBossCleared = bossTier
            }
        }

        val hpAfterBattle = max(0, player.hp - damageTaken)
        var mustRestAfter = !won || hpAfterBattle < GameConfig.MIN_HP_TO_QUEST
        val leveled = applyXp(player, xpGained, hpAfterBattle)
        if (leveled.leveledUp && won) {
            mustRestAfter = false
        }

        var pendingEvent: RandomEventDefinition? = null
        if (random.nextDouble() < GameConfig.FANTASY_EVENT_CHANCE) {
            pendingEvent = pickRandomEvent("FANTASY", player.lastFantasyEventId)
        }

        val lootSummary = if (gainedNames.isEmpty()) "Tidak ada" else gainedNames.joinToString(", ")
        val enemiesText =
            if (quest.difficulty == QuestDifficulty.BOSS && bossTier > 1) "${quest.enemies} (Tier $bossTier)" else quest.enemies

        val baseNext = player.copy(
            energy = max(0, player.energy - quest.energyCost),
            heroLevel = leveled.level,
            xp = leveled.xp,
            hp = leveled.hp,
            attack = leveled.attack,
            defense = leveled.defense,
            mustRest = mustRestAfter,
            activePotionAttackBonus = 0,
            lastBossClearedTier = nextBossCleared,
            questsWon = player.questsWon + if (won) 1 else 0,
            pendingEventId = pendingEvent?.id ?: player.pendingEventId,
            lastFantasyEventId = pendingEvent?.id ?: player.lastFantasyEventId
        )

        val report = BattleReport(
            questName = quest.name,
            enemies = enemiesText,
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
            lootSummary = lootSummary,
            fantasyEventText = pendingEvent?.let { "Kejadian di jalan: ${it.title}" }
        )

        val now = System.currentTimeMillis()
        val battleRecord = BattleHistoryEntity(
            day = baseNext.day,
            questName = quest.name,
            enemies = enemiesText,
            won = won,
            damageTaken = damageTaken,
            xpGained = xpGained,
            lootSummary = lootSummary,
            timestamp = now
        )

        val logs = mutableListOf<Pair<String, String>>()
        val summary = if (won) {
            "Menang di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP${if (lootDropped != null) ", dapat ${lootDropped.name}" else ""}."
        } else {
            "Kalah di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP. Pahlawan perlu istirahat."
        }
        logs.add("FANTASY" to summary)
        if (leveled.leveledUp) {
            logs.add("FANTASY" to "Naik Level! Pahlawan kini Level ${leveled.level} (Serangan ${leveled.attack}, Pertahanan ${leveled.defense}).")
        }
        leveled.unlockToasts.forEach { toast ->
            logs.add("FANTASY" to toast)
        }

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
            unlockToasts = leveled.unlockToasts + streakRes.unlockToasts,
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
        val maxHpBefore = getMaxHp(player.heroLevel)
        val nextHpRaw = (player.hp + effect.hp).coerceIn(0, maxHpBefore)
        val nextMustRest = if (nextHpRaw < GameConfig.MIN_HP_TO_QUEST) true else player.mustRest

        val leveled = if (effect.xp > 0) applyXp(player, effect.xp, nextHpRaw) else null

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
