package com.duadunia.app.engine

import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuestDifficulty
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
    val fantasyEventText: String?
)

data class EngineMutation(
    val ok: Boolean,
    val message: String,
    val player: PlayerEntity,
    val updatedInventory: Map<String, Int>,
    val logs: List<Pair<String, String>>, // Pair(world, text)
    val battleReport: BattleReport? = null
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

    fun calculateWinChance(
        heroPower: Int,
        questDifficulty: Int,
        hasPotionBonus: Boolean = false
    ): Double {
        val potionBonus = if (hasPotionBonus) GameConfig.POTION_WIN_CHANCE_BONUS else 0.0
        val raw = GameConfig.BASE_WIN_CHANCE + (heroPower - questDifficulty) * GameConfig.POWER_DIFF_WEIGHT + potionBonus
        return raw.coerceIn(GameConfig.MIN_WIN_CHANCE, GameConfig.MAX_WIN_CHANCE)
    }

    fun performJob(
        player: PlayerEntity,
        inventory: Map<String, Int>,
        jobId: String
    ): EngineMutation {
        val job = GameCatalog.jobs.find { it.id == jobId }
            ?: return EngineMutation(false, "Pekerjaan tidak ditemukan.", player, inventory, emptyList())

        if (player.energy < job.energyCost) {
            return EngineMutation(
                false,
                "Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.",
                player,
                inventory,
                emptyList()
            )
        }

        val nextPlayer = player.copy(
            energy = max(0, player.energy - job.energyCost),
            money = player.money + job.pay
        )
        val msg = "Menyelesaikan ${job.name}: +${formatRupiah(job.pay)} (-${job.energyCost} Energi)."
        return EngineMutation(true, msg, nextPlayer, inventory, listOf("REAL" to msg))
    }

    fun performRecovery(
        player: PlayerEntity,
        inventory: Map<String, Int>,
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

        val nextPlayer = player.copy(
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
        return EngineMutation(true, msg, nextPlayer, inventory, listOf("REAL" to msg))
    }

    fun advanceDay(player: PlayerEntity, inventory: Map<String, Int>): EngineMutation {
        val nextDay = player.day + 1
        val maxHp = getMaxHp(player.heroLevel)
        var nextEnergy = min(GameConfig.MAX_ENERGY, player.energy + GameConfig.NEXT_DAY_ENERGY_RESTORE)
        var nextMoney = player.money
        val nextHp = min(maxHp, player.hp + GameConfig.NEXT_DAY_HP_RESTORE)

        val logs = mutableListOf<Pair<String, String>>()
        val baseMsg = "Memasuki Hari ke-$nextDay. Energi pulih menjadi $nextEnergy/100."
        logs.add("REAL" to baseMsg)

        var eventMsg: String? = null
        if (random.nextDouble() < GameConfig.REAL_EVENT_CHANCE) {
            val roll = random.nextDouble()
            when {
                roll < 0.25 -> {
                    val cost = min(nextMoney, 25_000)
                    nextMoney -= cost
                    eventMsg = "Perbaikan Motor: Ban bocor di jalan, biaya servis ${formatRupiah(cost)}."
                }
                roll < 0.50 -> {
                    nextMoney += 40_000
                    eventMsg = "Bonus Kinerja: Pekerjaanmu dipuji! Dapat bonus Rp 40.000."
                }
                roll < 0.72 -> {
                    val tax = min(nextMoney, 20_000)
                    nextMoney -= tax
                    eventMsg = "Pajak Tak Terduga: Tagihan mendadak sebesar ${formatRupiah(tax)}."
                }
                roll < 0.88 -> {
                    nextEnergy = min(GameConfig.MAX_ENERGY, nextEnergy + 15)
                    eventMsg = "Traktiran Teman: Dibayari kopi & sarapan pagi, +15 Energi!"
                }
                else -> {
                    nextMoney += 15_000
                    eventMsg = "Rezeki Pagi: Menemukan uang Rp 15.000 di saku jaket lama."
                }
            }
            logs.add("REAL" to eventMsg)
        }

        val nextPlayer = player.copy(
            day = nextDay,
            energy = nextEnergy,
            money = nextMoney,
            hp = nextHp,
            mustRest = false
        )
        return EngineMutation(
            ok = true,
            message = if (eventMsg != null) "$baseMsg $eventMsg" else baseMsg,
            player = nextPlayer,
            updatedInventory = inventory,
            logs = logs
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
        val nextPlayer = player.copy(
            money = player.money - item.price,
            weaponId = nextWeapon,
            armorId = nextArmor
        )

        val msg = "Membeli ${item.name} seharga ${formatRupiah(item.price)}."
        return EngineMutation(true, msg, nextPlayer, nextInv, listOf("REAL" to msg))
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

        val nextPlayer = player.copy(
            weaponId = if (item.type == "weapon") item.id else player.weaponId,
            armorId = if (item.type == "armor") item.id else player.armorId
        )
        val statLabel = if (item.type == "weapon") "Serangan" else "Pertahanan"
        val msg = "Memasang perlengkapan: ${item.name} (+${item.power} $statLabel)."
        return EngineMutation(true, msg, nextPlayer, inventory, listOf("FANTASY" to msg))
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
        val nextPlayer: PlayerEntity
        val msg: String

        if (item.id == "pot_healing") {
            val nextHp = min(maxHp, player.hp + item.power)
            val healed = nextHp - player.hp
            nextPlayer = player.copy(
                hp = nextHp,
                mustRest = if (nextHp >= GameConfig.MIN_HP_TO_QUEST) false else player.mustRest
            )
            msg = "Meminum ${item.name}: memulihkan +$healed HP (HP $nextHp/$maxHp)."
        } else {
            val bonusPct = (GameConfig.POTION_WIN_CHANCE_BONUS * 100).roundToInt()
            nextPlayer = player.copy(
                activePotionAttackBonus = bonusPct
            )
            msg = "Meminum ${item.name}: +$bonusPct% Peluang menang untuk 1 misi berikutnya!"
        }
        return EngineMutation(true, msg, nextPlayer, nextInv, listOf("FANTASY" to msg))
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
        val nextPlayer = player.copy(
            money = player.money + earned,
            weaponId = if (player.weaponId == itemId && remaining <= 0) null else player.weaponId,
            armorId = if (player.armorId == itemId && remaining <= 0) null else player.armorId
        )

        val msg = "Menjual ${sellCount}x ${item.name} seharga ${formatRupiah(earned)}."
        return EngineMutation(true, msg, nextPlayer, nextInv, listOf("REAL" to msg))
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
        var fantasyEventText: String? = null
        var bonusDamage = 0
        var bonusXp = 0

        if (random.nextDouble() < GameConfig.FANTASY_EVENT_CHANCE) {
            val evRoll = random.nextDouble()
            when {
                evRoll < 0.34 -> {
                    nextInv["pot_healing"] = (nextInv["pot_healing"] ?: 0) + 1
                    fantasyEventText = "Pedagang Langka: Pedagang misterius menghadiahkan 1 Ramuan Penyembuh."
                }
                evRoll < 0.67 -> {
                    bonusDamage = 10
                    fantasyEventText = "Penyergapan: Musuh menyerang tiba-tiba dari bayangan (-10 HP tambahan)."
                }
                else -> {
                    nextInv["loot_bronze_relic"] = (nextInv["loot_bronze_relic"] ?: 0) + 1
                    bonusXp = 15
                    fantasyEventText = "Peti Harta: Menemukan peti kuno berisi Relik Perunggu & +15 XP!"
                }
            }
        }

        val armorPower = player.armorId?.let { itemsById[it]?.power } ?: 0
        val armorReduction = floor(armorPower * 0.2).toInt()
        val rawDamage = if (won) {
            random.nextInt(quest.minWinDamage, quest.maxWinDamage + 1)
        } else {
            random.nextInt(quest.minLossDamage, quest.maxLossDamage + 1)
        }
        val damageTaken = max(2, rawDamage - armorReduction) + bonusDamage

        val xpGained = (if (won) {
            if (quest.difficulty == QuestDifficulty.BOSS) quest.xpReward * max(1, bossTier) else quest.xpReward
        } else {
            floor(quest.xpReward * 0.25).toInt()
        }) + bonusXp

        var lootDropped: ItemEntity? = null
        var nextBossCleared = player.lastBossClearedTier
        if (won && quest.lootPool.isNotEmpty()) {
            val lootId = quest.lootPool[random.nextInt(quest.lootPool.size)]
            lootDropped = itemsById[lootId]
            if (lootDropped != null) {
                nextInv[lootDropped.id] = (nextInv[lootDropped.id] ?: 0) + 1
            }
            if (quest.difficulty == QuestDifficulty.BOSS) {
                nextInv["pot_healing"] = (nextInv["pot_healing"] ?: 0) + 1
                nextBossCleared = bossTier
            }
        }

        val hpAfterBattle = max(0, player.hp - damageTaken)
        var mustRestAfter = !won || hpAfterBattle < GameConfig.MIN_HP_TO_QUEST

        var nextLevel = player.heroLevel
        var nextXp = player.xp + xpGained
        var nextAttack = player.attack
        var nextDefense = player.defense
        var nextHp = hpAfterBattle
        var leveledUp = false

        while (nextXp >= getXpToNextLevel(nextLevel)) {
            nextXp -= getXpToNextLevel(nextLevel)
            nextLevel += 1
            nextAttack += GameConfig.ATTACK_PER_LEVEL
            nextDefense += GameConfig.DEFENSE_PER_LEVEL
            nextHp = getMaxHp(nextLevel)
            leveledUp = true
        }
        if (leveledUp && won) {
            mustRestAfter = false
        }

        val nextPlayer = player.copy(
            energy = max(0, player.energy - quest.energyCost),
            heroLevel = nextLevel,
            xp = nextXp,
            hp = min(getMaxHp(nextLevel), nextHp),
            attack = nextAttack,
            defense = nextDefense,
            mustRest = mustRestAfter,
            activePotionAttackBonus = 0,
            lastBossClearedTier = nextBossCleared
        )

        val report = BattleReport(
            questName = quest.name,
            difficulty = quest.difficulty,
            won = won,
            heroPower = heroPower,
            questTarget = questTarget,
            winChancePercent = (winChance * 100).roundToInt(),
            damageTaken = damageTaken,
            xpGained = xpGained,
            leveledUp = leveledUp,
            newLevel = nextLevel,
            lootDropped = lootDropped,
            fantasyEventText = fantasyEventText
        )

        val logs = mutableListOf<Pair<String, String>>()
        val summary = if (won) {
            "Menang di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP${if (lootDropped != null) ", dapat ${lootDropped.name}" else ""}."
        } else {
            "Kalah di ${quest.name}! Terima $damageTaken kerusakan, +$xpGained XP. Pahlawan perlu istirahat."
        }
        logs.add("FANTASY" to summary)
        if (leveledUp) {
            logs.add("FANTASY" to "Naik Level! Pahlawan kini Level $nextLevel (Serangan $nextAttack, Pertahanan $nextDefense).")
        }
        if (fantasyEventText != null) {
            logs.add("FANTASY" to fantasyEventText)
        }

        return EngineMutation(true, summary, nextPlayer, nextInv, logs, report)
    }

    fun toInventoryEntities(map: Map<String, Int>): List<InventoryEntity> {
        return map.entries.filter { it.value > 0 }.map { InventoryEntity(it.key, it.value) }
    }
}
