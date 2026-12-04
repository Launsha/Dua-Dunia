package com.duadunia.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuestDifficulty
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.SkillId
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.generateRegionDailyQuests
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getTierMeta
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getActiveCompanion
import com.duadunia.app.engine.getEquippedSetBonuses
import com.duadunia.app.engine.getHomeState
import com.duadunia.app.engine.getOwnedBusinesses
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.engine.getPlayerQuestExtraWinBonusPct
import com.duadunia.app.engine.getQuestAccessStatus
import com.duadunia.app.engine.getSkillMilestoneBonuses
import com.duadunia.app.engine.getStringBoolMap
import com.duadunia.app.engine.getStringIntMap
import com.duadunia.app.engine.getWeatherMeta
import com.duadunia.app.engine.resolveItemById
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.LoadingStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.components.ScreenTitleHeader
import com.duadunia.app.ui.components.SubTabChipRow
import com.duadunia.app.ui.components.SubTabOption
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

private enum class FantasySubTab(val label: String) {
    MAP("Peta & Misi"),
    HOME("Rumah"),
    BUSINESS("Usaha"),
    VILLAGE("Desa & Rekan"),
    GUILD("Papan Guild"),
    BESTIARY_DUNGEON("Bestiary & Dungeon")
}

private fun difficultyLabel(difficulty: QuestDifficulty): String = when (difficulty) {
    QuestDifficulty.EASY -> "Mudah"
    QuestDifficulty.NORMAL -> "Normal"
    QuestDifficulty.HARD -> "Sulit"
    QuestDifficulty.ELITE -> "Elit"
    QuestDifficulty.BOSS -> "Bos"
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FantasyScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onRunQuest: (String) -> Unit,
    onAutoRunQuest: (String, Int) -> Unit,
    onFieldRest: () -> Unit,
    onGoToRest: () -> Unit,
    onQuickHeal: () -> Unit,
    onExploreRegion: (String) -> Unit,
    onChallengeRegionalBoss: (String) -> Unit,
    onClaimBounty: (String) -> Unit,
    onStartDungeon: () -> Unit,
    onContinueDungeon: () -> Unit,
    onRetreatDungeon: () -> Unit,
    onToggleTimeOfDay: () -> Unit,
    onVisitLocation: (String, String) -> Unit,
    onUseMapFragment: (String) -> Unit,
    onClaimRepMilestone: (String) -> Unit,
    onBuyHome: (HomeTierId) -> Unit,
    onUpgradeRoom: (RoomId) -> Unit,
    onBuyFurniture: (String) -> Unit,
    onCustomizeHome: (String?, WallThemeId?, String?, Boolean) -> Unit,
    onPayHomeUpkeep: () -> Unit,
    onUpgradeHomeLuxury: () -> Unit,
    onBuildBusiness: (BusinessId) -> Unit,
    onUpgradeBusiness: (BusinessId) -> Unit,
    onUpgradeBusinessFranchise: () -> Unit,
    onHireManager: (BusinessId) -> Unit,
    onCustomizeBusiness: (BusinessId, String?, String?) -> Unit,
    onBuyCompanion: (String) -> Unit,
    onSetActiveCompanion: (String?) -> Unit,
    onUseHealer: () -> Unit,
    onUseTrainer: (String) -> Unit,
    onBuyMerchantItem: (String) -> Unit,
    onPerformRebirth: () -> Unit,
    onSetAutoRest: (Boolean, Int) -> Unit = { _, _ -> },
    onOpenQuickRecovery: () -> Unit = {},
    selectedSubTabKey: String = "MAP",
    onSelectSubTab: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 16.dp
) {
    val player = uiState.player
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val narrowLayout = config.screenWidthDp < 360 || fontScale > 1.15f

    val maxHp = engine.getPlayerMaxHp(player, uiState.itemsById)
    val maxEnergy = engine.getPlayerMaxEnergy(player)
    val xpNeeded = engine.getXpToNextLevel(player.heroLevel)
    val heroPower = engine.getHeroPower(player, uiState.itemsById)
    val accLuckPct = engine.getAccessoryLuckBonus(player, uiState.itemsById)
    val bestiaryBonuses = engine.getBestiaryBonuses(player)
    val setBonuses = remember(player.weaponId, player.armorId, player.accessoryId, uiState.itemsById) {
        engine.getEquippedSetBonuses(player, uiState.itemsById)
    }
    val activeCompanion = remember(player.activeCompanionId) { engine.getActiveCompanion(player) }
    val skillPerks = remember(player.fitnessLevel, player.cookingLevel, player.craftingLevel, player.negotiationLevel) {
        engine.getSkillMilestoneBonuses(player)
    }
    val craftPowerPerTier = engine.getGearUpgradePowerPerTier(engine.getSkillLevel(player, SkillId.CRAFTING))
    val weather = remember(player.weather) { engine.getWeatherMeta(player.weather) }
    val isNight = TimeOfDay.fromKey(player.timeOfDay) == TimeOfDay.NIGHT
    val extraWinBonus = engine.getPlayerQuestExtraWinBonusPct(player, uiState.itemsById)
    val heroTier = getHeroTier(player.heroLevel)
    val tierMeta = getTierMeta(heroTier)
    val tierLevelProgress = if (player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL) {
        ScaleConfig.LEVELS_PER_TIER
    } else {
        ((player.heroLevel - 1) % ScaleConfig.LEVELS_PER_TIER) + 1
    }
    val freeRestLimit = ScaleConfig.FREE_REST_DAILY_LIMIT
    val fieldRestsLeft: Int? = freeRestLimit?.let { max(0, it - player.dailyFieldRestUsed) }

    val equippedWeapon = player.weaponId?.let { engine.resolveItemById(it, uiState.itemsById) }
    val equippedArmor = player.armorId?.let { engine.resolveItemById(it, uiState.itemsById) }
    val equippedAccessory = player.accessoryId?.let { engine.resolveItemById(it, uiState.itemsById) }
    val weaponSuffix = if (player.weaponUpgrade > 0) " +${player.weaponUpgrade}" else ""
    val armorSuffix = if (player.armorUpgrade > 0) " +${player.armorUpgrade}" else ""

    val totalAttack = player.attack +
        (equippedWeapon?.power ?: 0) +
        (if (player.weaponId != null) player.weaponUpgrade * craftPowerPerTier else 0) +
        bestiaryBonuses.attackBonus +
        setBonuses.attack +
        (activeCompanion?.attackBonus ?: 0) +
        player.strengthTonicBonus
    val totalDefense = player.defense +
        (equippedArmor?.power ?: 0) +
        (if (player.armorId != null) player.armorUpgrade * craftPowerPerTier else 0) +
        bestiaryBonuses.defenseBonus +
        setBonuses.defense +
        skillPerks.fitnessDefBonus

    val isInjured = player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST
    val healCount = remember(uiState.inventory) {
        uiState.inventory.find { it.itemId == "pot_healing" }?.quantity ?: 0
    }
    val mapFragmentCount = remember(uiState.inventory) {
        uiState.inventory.find { it.itemId == "item_map_fragment" }?.quantity ?: 0
    }

    val activeSubTab = FantasySubTab.entries.find { it.name == selectedSubTabKey } ?: FantasySubTab.MAP
    var selectedRegionId by remember { mutableStateOf<String?>(null) }
    var showAllRegions by remember { mutableStateOf(false) }
    var selectedInfoQuest by remember { mutableStateOf<QuestDefinition?>(null) }
    var tierFilter by remember { mutableStateOf<QuestDifficulty?>(null) }
    var editingBizId by remember { mutableStateOf<BusinessId?>(null) }

    val regionProgressMap = remember(player.regionProgressJson) { engine.getRegionProgressMap(player) }
    val regionBossClearedMap = remember(player.regionBossClearedJson) { engine.getRegionBossClearedMap(player) }
    val regionRepMap = remember(player.regionReputationJson) { engine.getStringIntMap(player.regionReputationJson) }
    val regionRepClaimedMap = remember(player.regionRepMilestonesJson) { engine.getStringBoolMap(player.regionRepMilestonesJson) }
    val revealedHiddenMap = remember(player.revealedHiddenRegionsJson) { engine.getStringBoolMap(player.revealedHiddenRegionsJson) }
    val visitedLocationsMap = remember(player.visitedLocationsJson) { engine.getStringBoolMap(player.visitedLocationsJson) }
    val bestiaryMap = remember(player.bestiaryJson) { engine.getBestiaryMap(player) }
    val bestiaryMilestonesMap = remember(player.bestiaryMilestonesJson) { engine.getBestiaryMilestonesMap(player) }
    val bounties = remember(player.day, player.bountyDay, player.bountiesJson) { engine.getBounties(player) }
    val dungeon = remember(player.dungeonJson) { engine.getDungeonState(player) }
    val homeState = remember(player.homeJson) { engine.getHomeState(player) }
    val ownedBusinesses = remember(player.businessesJson) { engine.getOwnedBusinesses(player) }

    val visibleRegions = remember(player.heroLevel, showAllRegions) {
        if (showAllRegions) {
            GameCatalog.regions
        } else {
            GameCatalog.regions.filter { r ->
                player.heroLevel >= r.unlockLevel || r.tier <= min(ScaleConfig.MAX_TIER, heroTier + 1)
            }
        }
    }

    val combinedQuests = remember(player.day, player.rebirthCount, heroTier, selectedRegionId) {
        val map = LinkedHashMap<String, QuestDefinition>()
        GameCatalog.quests.forEach { map[it.id] = it }
        val activeReg = selectedRegionId?.let { GameCatalog.regionsById[it] }
            ?: GameCatalog.regions.find { it.tier == heroTier }
        if (activeReg != null && (activeReg.tier >= 6 || selectedRegionId != null)) {
            generateRegionDailyQuests(activeReg, player.day, player.rebirthCount).forEach { q ->
                map[q.id] = q
            }
        }
        map.values.toList()
    }

    val filteredQuests = remember(combinedQuests, tierFilter, selectedRegionId) {
        combinedQuests.filter { q ->
            val matchTier = tierFilter == null || q.difficulty == tierFilter
            val matchRegion = selectedRegionId == null || q.regionId == selectedRegionId
            matchTier && matchRegion
        }
    }
    val lastQuest = remember(player.lastCompletedQuestId, player.day, player.rebirthCount) {
        player.lastCompletedQuestId?.let { engine.resolveQuestById(it, player) }
    }

    val claimableBountyExists = bounties.any { it.currentCount >= it.targetCount && !it.claimed }
    val subTabOptions = remember(homeState.upkeepUnpaid, ownedBusinesses.size, bounties, claimableBountyExists) {
        FantasySubTab.entries.map { tab ->
            val label = when (tab) {
                FantasySubTab.HOME -> if (homeState.upkeepUnpaid) "Rumah (!)" else "Rumah"
                FantasySubTab.BUSINESS -> "Usaha (${ownedBusinesses.size}/${GameConfig.MAX_BUSINESSES})"
                FantasySubTab.GUILD -> "Papan Guild (${bounties.count { !it.claimed }})"
                else -> tab.label
            }
            val badge = when (tab) {
                FantasySubTab.HOME -> homeState.upkeepUnpaid
                FantasySubTab.GUILD -> claimableBountyExists
                else -> false
            }
            SubTabOption(key = tab.name, label = label, hasBadge = badge)
        }
    }

    selectedInfoQuest?.let { infoQuest ->
        val targetDiff = engine.getQuestTargetDifficulty(infoQuest, player)
        val minSuggested = engine.getQuestSuggestedMinPower(infoQuest, player)
        val deficit = max(0, minSuggested - heroPower)
        val commonDropNames = infoQuest.lootPool.mapNotNull { engine.resolveItemById(it, uiState.itemsById)?.name }.joinToString(", ")
        val rareDropName = infoQuest.rareDropId?.let { engine.resolveItemById(it, uiState.itemsById)?.name }

        AlertDialog(
            onDismissRequest = { selectedInfoQuest = null },
            containerColor = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            title = {
                Text(
                    text = "Info Misi: ${infoQuest.name}",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Musuh: ${infoQuest.enemies} (${GameCatalog.enemyLabels[infoQuest.enemyType] ?: infoQuest.enemyType.name})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuaDuniaColors.TextSecondary
                    )
                    Text(
                        text = "Rekomendasi Level ${infoQuest.recommendedLevel}. Kekuatan minimum disarankan: ${formatCompactNumber(minSuggested)} (peluang menang >= 50%; ideal ${formatCompactNumber(targetDiff)} untuk 75%).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (deficit > 0) {
                            "Kekuatanmu saat ini ${formatCompactNumber(heroPower)} (butuh +${formatCompactNumber(deficit)} lagi untuk batas minimum)."
                        } else {
                            "Kekuatanmu saat ini ${formatCompactNumber(heroPower)} (memenuhi syarat minimum)."
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = if (deficit > 0) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent
                    )
                    if (commonDropNames.isNotBlank()) {
                        Text(
                            text = "Jarahan umum: $commonDropNames",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                    if (rareDropName != null) {
                        val rarePct = (infoQuest.rareDropChance * 100).roundToInt()
                        Text(
                            text = "Jarahan langka ($rarePct%): $rareDropName",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = { selectedInfoQuest = null },
                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                ) {
                    Text("Tutup", color = DuaDuniaColors.FantasyAccent)
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleHeader(
            title = "Dunia Fantasi",
            subtitle = "Tier $heroTier/20 • ${tierMeta.name}",
            accentColor = DuaDuniaColors.FantasyAccent,
            trailingBadge = "Lv ${player.heroLevel}"
        )

        SubTabChipRow(
            options = subTabOptions,
            selectedKey = activeSubTab.name,
            accentColor = DuaDuniaColors.FantasyAccent,
            selectedTextColor = Color.White,
            onSelect = onSelectSubTab
        )

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!uiState.isReady) {
                item { LoadingStateCard(message = "Memuat petualangan Fantasi...") }
                return@LazyColumn
            }

            // Hero Card
            item {
                Surface(
                    color = DuaDuniaColors.Surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        1.dp,
                        if (player.streakCosmeticUnlocked) {
                            DuaDuniaColors.RealWorldAccent.copy(alpha = 0.55f)
                        } else {
                            DuaDuniaColors.FantasyAccent.copy(alpha = 0.3f)
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Column {
                                FlowRow(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Tier $heroTier/20 • ${tierMeta.name} • Lv ${player.heroLevel}/${ScaleConfig.MAX_HERO_LEVEL}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                    if (player.streakCosmeticUnlocked) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Icon(
                                                imageVector = Icons.Default.EmojiEvents,
                                                contentDescription = GameConfig.STREAK_COSMETIC_TITLE,
                                                tint = DuaDuniaColors.RealWorldAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = GameConfig.STREAK_COSMETIC_TITLE,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DuaDuniaColors.RealWorldAccent
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = if (player.rebirthCount > 0) "${player.rebirthTitle} (Reinkarnasi ×${player.rebirthCount})" else "Ekspedisi Pahlawan",
                                    style = MaterialTheme.typography.titleMedium
                                )
                            }
                            Column(horizontalAlignment = if (narrowLayout) Alignment.Start else Alignment.End) {
                                Text(
                                    text = "Kekuatan ${formatCompactNumber(heroPower)}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DuaDuniaColors.FantasyAccent
                                )
                                Text(
                                    text = "ATK ${formatCompactNumber(totalAttack)} • DEF ${formatCompactNumber(totalDefense)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                            }
                        }

                        Text(
                            text = "Senjata: ${equippedWeapon?.let { "${it.name}$weaponSuffix" } ?: "-"} • Zirah: ${equippedArmor?.let { "${it.name}$armorSuffix" } ?: "-"} • Aksesori: ${equippedAccessory?.name ?: "-"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.TextSecondary
                        )
                        if (activeCompanion != null) {
                            Text(
                                text = "Rekan Aktif: ${activeCompanion.name} (${activeCompanion.bonusLabel})",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.FantasyAccent
                            )
                        }
                        if (setBonuses.activeSets.isNotEmpty()) {
                            val setsDesc = setBonuses.activeSets.joinToString(" • ") { entry ->
                                "${entry.set.name} (${entry.equippedCount}/3)"
                            }
                            Text(
                                text = "Set Aktif: $setsDesc",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFC084FC)
                            )
                        }

                        val buffs = buildList {
                            if (player.activePotionAttackBonus > 0) {
                                add("+${(GameConfig.POTION_WIN_CHANCE_BONUS * 100).roundToInt()}% Fokus")
                            }
                            if (player.strengthTonicBonus > 0) add("+${player.strengthTonicBonus} Kekuatan Tonik")
                            if (player.luckyCharmActive) add("+15% Jimat Hoki")
                            if (player.teleportScrollActive) add("-50% Energi Teleport")
                            if (player.shieldScrollActive) add("Perisai Aktif")
                            if (player.treasureScrollActive) add("+50% Jarahan")
                            if (accLuckPct > 0) add("+$accLuckPct% Aksesori")
                            if (player.mealWinBonusPct > 0) {
                                val rem = max(1, player.mealBuffQuestsRemaining)
                                add("+${player.mealWinBonusPct}% Bekal (${rem}x)")
                            }
                            if (player.mealHpBuff > 0) {
                                val rem = max(1, player.mealBuffQuestsRemaining)
                                add("-${player.mealHpBuff} Luka Sup (${rem}x)")
                            }
                            if (player.libraryXpBonusPct > 0) add("+${player.libraryXpBonusPct}% XP Perpus")
                            if (bestiaryBonuses.winPctBonus > 0) add("+${bestiaryBonuses.winPctBonus}% Bestiary")
                            if (weather.winPctBonus != 0) {
                                val sign = if (weather.winPctBonus > 0) "+" else ""
                                add("$sign${weather.winPctBonus}% ${weather.label}")
                            }
                            if (isNight) add("Mode Malam (+25% XP)")
                        }
                        if (buffs.isNotEmpty()) {
                            Text(
                                text = "Efek Aktif: ${buffs.joinToString(" • ")}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("HP Pahlawan", style = MaterialTheme.typography.labelSmall)
                                Text("${formatCompactNumber(player.hp)}/${formatCompactNumber(maxHp)}", style = MaterialTheme.typography.labelSmall)
                            }
                            LinearProgressIndicator(
                                progress = { (player.hp.toFloat() / max(1, maxHp)).coerceIn(0f, 1f) },
                                color = if (isInjured) DuaDuniaColors.Error else DuaDuniaColors.FantasyAccent,
                                trackColor = DuaDuniaColors.Background,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Pengalaman (XP)", style = MaterialTheme.typography.labelSmall)
                                Text("${formatCompactNumber(player.xp)}/${formatCompactNumber(xpNeeded)}", style = MaterialTheme.typography.labelSmall)
                            }
                            LinearProgressIndicator(
                                progress = { (player.xp.toFloat() / max(1L, xpNeeded)).coerceIn(0f, 1f) },
                                color = DuaDuniaColors.FantasyAccent.copy(alpha = 0.8f),
                                trackColor = DuaDuniaColors.Background,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(
                                    text = "Progres Tier $heroTier (Lv ${tierMeta.minLevel}–${tierMeta.maxLevel})",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.weight(1f)
                                )
                                Text("$tierLevelProgress/${ScaleConfig.LEVELS_PER_TIER}", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                            }
                            LinearProgressIndicator(
                                progress = { (tierLevelProgress.toFloat() / ScaleConfig.LEVELS_PER_TIER).coerceIn(0f, 1f) },
                                color = DuaDuniaColors.RealWorldAccent,
                                trackColor = DuaDuniaColors.Background,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }

                        PressScaleButton(
                            onClick = onFieldRest,
                            enabled = (fieldRestsLeft == null || fieldRestsLeft > 0) &&
                                (player.hp < maxHp || player.energy < maxEnergy || player.mustRest),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.SurfaceVariant,
                                contentColor = DuaDuniaColors.TextPrimary,
                                disabledContainerColor = DuaDuniaColors.Background,
                                disabledContentColor = Color.Gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                if (fieldRestsLeft == null || freeRestLimit == null) {
                                    "Istirahat Lapangan (Gratis)"
                                } else {
                                    "Istirahat Lapangan ($fieldRestsLeft/$freeRestLimit tersisa hari ini)"
                                }
                            )
                        }
                    }
                }
            }

            // Rebirth Banner
            if (player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL || player.rebirthCount > 0) {
                item {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Reinkarnasi & Gelar Kosmik (×${player.rebirthCount})",
                                style = MaterialTheme.typography.titleMedium,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                            Text(
                                text = if (player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL) {
                                    "Kamu mencapai puncak Level 1000! Reinkarnasi mereset level ke 1 sambil menyimpan seluruh uang, rumah, usaha, & memberi +${ScaleConfig.REBIRTH_STAT_BONUS_PCT}% stat permanen."
                                } else {
                                    "Bonus stat dasar permanen aktif: +${player.rebirthCount * ScaleConfig.REBIRTH_STAT_BONUS_PCT}% (ATK, DEF, HP)."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextSecondary
                            )
                            if (player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL) {
                                PressScaleButton(
                                    onClick = onPerformRebirth,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Reinkarnasi (+${ScaleConfig.REBIRTH_STAT_BONUS_PCT}% Stat Permanen)")
                                }
                            }
                        }
                    }
                }
            }

            // Injury Warning
            item {
                AnimatedVisibility(visible = isInjured) {
                    Surface(
                        color = DuaDuniaColors.Error.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.Error.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(imageVector = Icons.Default.Warning, contentDescription = null, tint = DuaDuniaColors.Error)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Pahlawan Terluka & Harus Istirahat", style = MaterialTheme.typography.titleMedium)
                            }
                            Text(
                                text = "Beristirahatlah di Dunia Nyata, kunjungi Tabib Desa, atau gunakan Ramuan Penyembuh sebelum misi berikutnya.",
                                style = MaterialTheme.typography.bodyMedium
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PressScaleButton(
                                    onClick = onOpenQuickRecovery,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = Color(0xFF4ADE80),
                                        contentColor = DuaDuniaColors.Background
                                    )
                                ) {
                                    Text("Pemulihan Cepat")
                                }
                                if (healCount > 0) {
                                    PressScaleButton(
                                        onClick = onQuickHeal,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.FantasyAccent,
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Text("Minum Ramuan ($healCount)")
                                    }
                                }
                                PressScaleButton(
                                    onClick = onGoToRest,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.SurfaceVariant,
                                        contentColor = DuaDuniaColors.TextPrimary
                                    )
                                ) {
                                    Text("Ke Dunia Nyata")
                                }
                            }
                        }
                    }
                }
            }

            when (activeSubTab) {
                FantasySubTab.MAP -> {
                    // Battle Report
                    item {
                        val report = uiState.lastBattleReport
                        AnimatedVisibility(visible = report != null) {
                            if (report != null) {
                                Surface(
                                    color = DuaDuniaColors.Surface,
                                    shape = RoundedCornerShape(16.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (report.won || report.shieldTriggered) {
                                            DuaDuniaColors.FantasyAccent.copy(alpha = 0.4f)
                                        } else {
                                            DuaDuniaColors.Error.copy(alpha = 0.4f)
                                        }
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = "Laporan: ${report.questName}",
                                                style = MaterialTheme.typography.titleMedium
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                TextButton(
                                                    onClick = onOpenQuickRecovery,
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Favorite,
                                                        contentDescription = null,
                                                        tint = Color(0xFF4ADE80),
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Icon(
                                                        imageVector = Icons.Default.Bolt,
                                                        contentDescription = null,
                                                        tint = DuaDuniaColors.RealWorldAccent,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(
                                                        text = "Pulihkan",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFF4ADE80)
                                                    )
                                                }
                                                Text(
                                                    text = when {
                                                        report.won -> "MENANG"
                                                        report.shieldTriggered -> "PERISAI"
                                                        else -> "KALAH"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (report.won || report.shieldTriggered) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error
                                                )
                                            }
                                        }
                                        if (report.flavorText.isNotBlank()) {
                                            Text(text = report.flavorText, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Text(
                                            text = "Musuh: ${report.enemies} • Kerusakan -${formatCompactNumber(report.damageTaken)} HP • +${formatCompactNumber(report.xpGained)} XP",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = DuaDuniaColors.TextSecondary
                                        )
                                        Text(
                                            text = "Jarahan: ${report.lootSummary}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (report.rareLootDropped != null) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.TextSecondary
                                        )
                                        if (report.leveledUp) {
                                            Text(
                                                text = "Naik Level! Pahlawan kini Level ${report.newLevel} dan HP pulih penuh.",
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DuaDuniaColors.FantasyAccent
                                            )
                                        }
                                        if (report.fantasyEventText != null) {
                                            Text(text = report.fantasyEventText, style = MaterialTheme.typography.bodyMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Last Explore Outcome
                    uiState.lastExploreOutcome?.let { outcome ->
                        item {
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.4f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "Hasil Jelajah: ${outcome.title}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(text = "+${outcome.progressGain}% Peta", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                    }
                                    Text(text = outcome.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                }
                            }
                        }
                    }

                    // World Map Header
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "Peta Dunia (${visibleRegions.size}/${GameCatalog.regions.size} Wilayah)",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Cuaca: ${weather.label} • ${if (isNight) "Malam (+6 sulit, +25% XP)" else "Siang (Normal)"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                PressScaleButton(
                                    onClick = onToggleTimeOfDay,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.Surface,
                                        contentColor = DuaDuniaColors.TextPrimary
                                    )
                                ) {
                                    Icon(
                                        imageVector = if (isNight) Icons.Default.WbSunny else Icons.Default.NightsStay,
                                        contentDescription = null,
                                        tint = if (isNight) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isNight) "Ubah Siang" else "Mode Malam", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                }
                            }
                            Text(
                                text = "Jelajahi wilayah & kunjungi 6 titik lokasi untuk mencari bahan bengkel, reputasi, misi tersembunyi, dan Bos Wilayah di 100%.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextSecondary
                            )
                            PressScaleButton(
                                onClick = { showAllRegions = !showAllRegions },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.Surface,
                                    contentColor = DuaDuniaColors.TextSecondary
                                )
                            ) {
                                Text(
                                    text = if (showAllRegions) "Tampilkan Sesuai Level" else "Tampilkan Semua ${GameCatalog.regions.size} Wilayah",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        }
                    }

                    if (visibleRegions.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Explore,
                                title = "Belum Ada Wilayah Terbuka",
                                message = "Naikkan level pahlawan untuk membuka wilayah jelajah pertama."
                            )
                        }
                    } else {
                        items(visibleRegions, key = { it.id }) { region ->
                            val unlocked = player.heroLevel >= region.unlockLevel
                            val progress = regionProgressMap[region.id] ?: 0
                            val rep = regionRepMap[region.id] ?: 0
                            val repClaimed = regionRepClaimedMap[region.id] == true
                            val repReady = rep >= GameConfig.REGION_REP_MILESTONE && !repClaimed
                            val hiddenRevealed = (revealedHiddenMap[region.id] == true) || progress >= 60
                            val bossCleared = regionBossClearedMap[region.id] == true
                            val canExplore = unlocked && player.energy >= region.exploreEnergyCost
                            val isSelected = selectedRegionId == region.id
                            val matNames = region.materialIds.mapNotNull { engine.resolveItemById(it, uiState.itemsById)?.name }.joinToString(", ")

                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) DuaDuniaColors.FantasyAccent else DuaDuniaColors.BorderSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (!unlocked) {
                                                Icon(imageVector = Icons.Default.Lock, contentDescription = "Terkunci", tint = DuaDuniaColors.TextSecondary, modifier = Modifier.size(16.dp))
                                            }
                                            Text(text = region.name, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Text(
                                            text = if (!unlocked) "Buka Lv ${region.unlockLevel}" else "$progress% • Rep $rep",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) DuaDuniaColors.FantasyAccent else DuaDuniaColors.TextSecondary
                                        )
                                    }
                                    Text(text = region.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    Text(text = "Bahan: $matNames", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                                    LinearProgressIndicator(
                                        progress = { (progress / 100f).coerceIn(0f, 1f) },
                                        color = DuaDuniaColors.FantasyAccent,
                                        trackColor = DuaDuniaColors.Background,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )

                                    if (unlocked && region.locations.isNotEmpty()) {
                                        Column(verticalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.padding(top = 4.dp)) {
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(imageVector = Icons.Default.Place, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(14.dp))
                                                    Text("Lokasi Jelajah (${region.locations.size} Titik):", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                                }
                                                if (mapFragmentCount > 0 && !hiddenRevealed) {
                                                    TextButton(
                                                        onClick = { onUseMapFragment(region.id) },
                                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                    ) {
                                                        Text(
                                                            text = "Pakai Peta Rahasia ($mapFragmentCount)",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = DuaDuniaColors.RealWorldAccent
                                                        )
                                                    }
                                                }
                                            }

                                            val cols = if (narrowLayout) 1 else 2
                                            region.locations.chunked(cols).forEach { pair ->
                                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                                    pair.forEach { loc ->
                                                        val locLocked = loc.isHidden && !hiddenRevealed
                                                        val visited = visitedLocationsMap[loc.id] == true
                                                        val canVisit = !locLocked && player.energy >= loc.energyCost
                                                        PressScaleButton(
                                                            onClick = { onVisitLocation(region.id, loc.id) },
                                                            enabled = canVisit,
                                                            colors = ButtonDefaults.buttonColors(
                                                                containerColor = if (visited) DuaDuniaColors.Background else DuaDuniaColors.SurfaceVariant,
                                                                contentColor = DuaDuniaColors.TextPrimary,
                                                                disabledContainerColor = DuaDuniaColors.Background.copy(alpha = 0.5f),
                                                                disabledContentColor = DuaDuniaColors.TextSecondary
                                                            ),
                                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                            modifier = Modifier.weight(1f)
                                                        ) {
                                                            Column(modifier = Modifier.fillMaxWidth()) {
                                                                Text(
                                                                    text = if (locLocked) "Rahasia (60%+)" else loc.name,
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    maxLines = 2,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                Text(
                                                                    text = "-${loc.energyCost} En${if (visited) " • Dikunjungi" else ""}",
                                                                    style = MaterialTheme.typography.labelSmall,
                                                                    color = DuaDuniaColors.TextSecondary,
                                                                    maxLines = 1
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (narrowLayout) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = { onExploreRegion(region.id) },
                                                enabled = canExplore,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White,
                                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                                    disabledContentColor = Color.Gray
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(imageVector = Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (!unlocked) "Lv ${region.unlockLevel}" else "Jelajahi (-${region.exploreEnergyCost})")
                                            }
                                            PressScaleButton(
                                                onClick = { selectedRegionId = if (isSelected) null else region.id },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) DuaDuniaColors.FantasyAccent.copy(alpha = 0.2f) else DuaDuniaColors.SurfaceVariant,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(if (isSelected) "Semua Misi" else "Filter Misi")
                                            }
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = { onExploreRegion(region.id) },
                                                enabled = canExplore,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White,
                                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                                    disabledContentColor = Color.Gray
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(imageVector = Icons.Default.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(if (!unlocked) "Lv ${region.unlockLevel}" else "Jelajahi (-${region.exploreEnergyCost})")
                                            }
                                            PressScaleButton(
                                                onClick = { selectedRegionId = if (isSelected) null else region.id },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = if (isSelected) DuaDuniaColors.FantasyAccent.copy(alpha = 0.2f) else DuaDuniaColors.SurfaceVariant,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                )
                                            ) {
                                                Text(if (isSelected) "Semua Misi" else "Filter Misi")
                                            }
                                        }
                                    }

                                    if (repReady) {
                                        PressScaleButton(
                                            onClick = { onClaimRepMilestone(region.id) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFF132A1D),
                                                contentColor = Color(0xFF4ADE80)
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text("Klaim Hadiah Reputasi ${GameConfig.REGION_REP_MILESTONE} ($rep/${GameConfig.REGION_REP_MILESTONE})")
                                        }
                                    }
                                    if (unlocked && progress >= 100) {
                                        val bossChance = (engine.calculateWinChance(
                                            heroPower,
                                            region.bossDifficulty,
                                            player.activePotionAttackBonus > 0,
                                            accLuckPct,
                                            extraWinBonus
                                        ) * 100).roundToInt()
                                        val canBoss = !isInjured && player.energy >= 25
                                        PressScaleButton(
                                            onClick = { onChallengeRegionalBoss(region.id) },
                                            enabled = canBoss,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = if (bossCleared) DuaDuniaColors.SurfaceVariant else DuaDuniaColors.RealWorldAccent,
                                                contentColor = if (bossCleared) DuaDuniaColors.TextPrimary else DuaDuniaColors.Background
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                if (bossCleared) {
                                                    "Tantang Ulang Bos: ${region.bossName} ($bossChance%)"
                                                } else {
                                                    "Lawan Bos Wilayah: ${region.bossName} ($bossChance% • -25 Energi)"
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Quests Header + Repeat Quest + Auto-Rest + Tier Filter
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            val regionTitle = selectedRegionId?.let { GameCatalog.regionsById[it]?.name }
                            Text(
                                text = if (regionTitle != null) {
                                    "Misi di $regionTitle (${filteredQuests.size})"
                                } else {
                                    "Pilih Misi Otomatis (${filteredQuests.size})"
                                },
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (lastQuest != null) {
                                val lastAccess = engine.getQuestAccessStatus(lastQuest, player)
                                val lastCost = if (player.teleportScrollActive) {
                                    max(5, ceil(lastQuest.energyCost * 0.5).toInt())
                                } else {
                                    lastQuest.energyCost
                                }
                                val canRepeat = lastAccess.unlocked &&
                                    player.energy >= lastCost &&
                                    !isInjured
                                PressScaleButton(
                                    onClick = { onRunQuest(lastQuest.id) },
                                    enabled = canRepeat,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.SurfaceVariant,
                                        contentColor = DuaDuniaColors.TextPrimary,
                                        disabledContainerColor = DuaDuniaColors.Surface,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ulangi Misi: ${lastQuest.name} (-$lastCost Energi)")
                                }
                            }

                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "Auto-istirahat saat Misi Otomatis",
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                            Text(
                                                text = if (player.autoRestEnabled) {
                                                    "Istirahat gratis otomatis saat HP/Energi < ${player.autoRestThresholdPct}%"
                                                } else {
                                                    "Nonaktif secara bawaan"
                                                },
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DuaDuniaColors.TextSecondary
                                            )
                                        }
                                        Switch(
                                            checked = player.autoRestEnabled,
                                            onCheckedChange = { checked ->
                                                onSetAutoRest(checked, player.autoRestThresholdPct)
                                            }
                                        )
                                    }
                                    if (player.autoRestEnabled) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            listOf(25, 35, 50).forEach { pct ->
                                                val active = player.autoRestThresholdPct == pct
                                                OutlinedButton(
                                                    onClick = { onSetAutoRest(true, pct) },
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                    colors = ButtonDefaults.outlinedButtonColors(
                                                        containerColor = if (active) DuaDuniaColors.FantasyAccent.copy(alpha = 0.2f) else Color.Transparent,
                                                        contentColor = if (active) DuaDuniaColors.FantasyAccent else DuaDuniaColors.TextSecondary
                                                    ),
                                                    modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                ) {
                                                    Text("Batas <$pct%", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                item {
                                    val active = tierFilter == null
                                    PressScaleButton(
                                        onClick = { tierFilter = null },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (active) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Surface,
                                            contentColor = if (active) Color.White else DuaDuniaColors.TextSecondary
                                        )
                                    ) {
                                        Text("Semua", maxLines = 1)
                                    }
                                }
                                items(QuestDifficulty.entries) { diff ->
                                    val active = tierFilter == diff
                                    PressScaleButton(
                                        onClick = { tierFilter = diff },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (active) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Surface,
                                            contentColor = if (active) Color.White else DuaDuniaColors.TextSecondary
                                        )
                                    ) {
                                        Text(difficultyLabel(diff), maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (filteredQuests.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Shield,
                                title = "Tidak Ada Misi Cocok",
                                message = "Ubah filter kesulitan atau wilayah untuk melihat daftar misi tersedia."
                            )
                        }
                    } else {
                        items(filteredQuests, key = { it.id }) { quest ->
                            val access = engine.getQuestAccessStatus(quest, player)
                            val levelUnlocked = access.unlocked
                            val targetDiff = engine.getQuestTargetDifficulty(quest, player)
                            val hasPotionBonus = player.activePotionAttackBonus > 0
                            val winChance = (engine.calculateWinChance(heroPower, targetDiff, hasPotionBonus, accLuckPct, extraWinBonus) * 100).roundToInt()
                            val effectiveEnergyCost = if (player.teleportScrollActive) {
                                max(5, ceil(quest.energyCost * 0.5).toInt())
                            } else {
                                quest.energyCost
                            }
                            val hasEnergy = player.energy >= effectiveEnergyCost
                            val enabled = levelUnlocked && hasEnergy && !isInjured

                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (quest.difficulty == QuestDifficulty.BOSS && levelUnlocked) {
                                        DuaDuniaColors.FantasyAccent.copy(alpha = 0.5f)
                                    } else {
                                        DuaDuniaColors.BorderSubtle
                                    }
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (quest.difficulty == QuestDifficulty.BOSS) {
                                                Icon(
                                                    imageVector = Icons.Default.EmojiEvents,
                                                    contentDescription = "Bos",
                                                    tint = DuaDuniaColors.RealWorldAccent,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            } else if (!levelUnlocked) {
                                                Icon(
                                                    imageVector = Icons.Default.Lock,
                                                    contentDescription = "Terkunci",
                                                    tint = DuaDuniaColors.TextSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Text(text = quest.name, style = MaterialTheme.typography.titleMedium)
                                        }
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = "Peluang $winChance%",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DuaDuniaColors.FantasyAccent
                                            )
                                            IconButton(
                                                onClick = { selectedInfoQuest = quest },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Info,
                                                    contentDescription = "Info kekuatan minimum ${quest.name}",
                                                    tint = DuaDuniaColors.TextSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                    if (quest.chainId != null || quest.isDaily || quest.isHidden) {
                                        val tags = buildList {
                                            if (quest.chainId != null) add("Rantai ${quest.chainStep ?: 1}/3")
                                            if (quest.isDaily) add(if (access.completedToday) "Harian (Selesai)" else "Harian (+Bonus)")
                                            if (quest.isHidden) add("Misi Rahasia")
                                        }
                                        Text(
                                            text = tags.joinToString(" • "),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (quest.isDaily) DuaDuniaColors.RealWorldAccent else Color(0xFF38BDF8)
                                        )
                                    }
                                    Text(text = quest.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    Text(
                                        text = "${difficultyLabel(quest.difficulty)} • Rekomendasi Lv ${quest.recommendedLevel} • -$effectiveEnergyCost Energi • +${formatCompactNumber(quest.xpReward)} XP",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                    if (narrowLayout) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = { onRunQuest(quest.id) },
                                                enabled = enabled,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White,
                                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                                    disabledContentColor = Color.Gray
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Icon(imageVector = Icons.Default.Shield, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    when {
                                                        !levelUnlocked -> access.reason ?: "Buka Lv ${quest.unlockLevel}"
                                                        isInjured -> "Butuh Istirahat"
                                                        !hasEnergy -> "Energi Kurang"
                                                        else -> "Mulai Misi"
                                                    }
                                                )
                                            }
                                            if (quest.difficulty != QuestDifficulty.BOSS && levelUnlocked) {
                                                PressScaleButton(
                                                    onClick = { onAutoRunQuest(quest.id, 5) },
                                                    enabled = enabled || player.autoRestEnabled,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = DuaDuniaColors.SurfaceVariant,
                                                        contentColor = DuaDuniaColors.RealWorldAccent,
                                                        disabledContainerColor = DuaDuniaColors.Background,
                                                        disabledContentColor = Color.Gray
                                                    ),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) {
                                                    Text("Otomatis 5×", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            PressScaleButton(
                                                onClick = { onRunQuest(quest.id) },
                                                enabled = enabled,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White,
                                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                                    disabledContentColor = Color.Gray
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(imageVector = Icons.Default.Shield, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    when {
                                                        !levelUnlocked -> access.reason ?: "Buka Lv ${quest.unlockLevel}"
                                                        isInjured -> "Butuh Istirahat"
                                                        !hasEnergy -> "Energi Kurang"
                                                        else -> "Mulai Misi"
                                                    }
                                                )
                                            }
                                            if (quest.difficulty != QuestDifficulty.BOSS && levelUnlocked) {
                                                PressScaleButton(
                                                    onClick = { onAutoRunQuest(quest.id, 5) },
                                                    enabled = enabled || player.autoRestEnabled,
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = DuaDuniaColors.SurfaceVariant,
                                                        contentColor = DuaDuniaColors.RealWorldAccent,
                                                        disabledContainerColor = DuaDuniaColors.Background,
                                                        disabledContentColor = Color.Gray
                                                    ),
                                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp)
                                                ) {
                                                    Text("Otomatis 5×", style = MaterialTheme.typography.labelSmall)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FantasySubTab.HOME -> {
                    fantasyHomeItems(
                        uiState = uiState,
                        engine = engine,
                        narrowLayout = narrowLayout,
                        onBuyHome = onBuyHome,
                        onUpgradeRoom = onUpgradeRoom,
                        onBuyFurniture = onBuyFurniture,
                        onCustomizeHome = onCustomizeHome,
                        onPayHomeUpkeep = onPayHomeUpkeep,
                        onUpgradeHomeLuxury = onUpgradeHomeLuxury
                    )
                }

                FantasySubTab.BUSINESS -> {
                    fantasyBusinessItems(
                        uiState = uiState,
                        engine = engine,
                        narrowLayout = narrowLayout,
                        editingBizId = editingBizId,
                        onSetEditingBizId = { editingBizId = it },
                        onBuildBusiness = onBuildBusiness,
                        onUpgradeBusiness = onUpgradeBusiness,
                        onUpgradeBusinessFranchise = onUpgradeBusinessFranchise,
                        onHireManager = onHireManager,
                        onCustomizeBusiness = onCustomizeBusiness
                    )
                }

                FantasySubTab.VILLAGE -> {
                    fantasyVillageItems(
                        uiState = uiState,
                        engine = engine,
                        narrowLayout = narrowLayout,
                        onToggleTimeOfDay = onToggleTimeOfDay,
                        onBuyCompanion = onBuyCompanion,
                        onSetActiveCompanion = onSetActiveCompanion,
                        onUseHealer = onUseHealer,
                        onUseTrainer = onUseTrainer,
                        onBuyMerchantItem = onBuyMerchantItem
                    )
                }

                FantasySubTab.GUILD -> {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(text = "Papan Guild Harian (Hari ${player.day})", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Selesaikan 3 kontrak buruan harian untuk hadiah uang, XP, dan bahan langka.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                    }

                    if (bounties.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.EmojiEvents,
                                title = "Belum Ada Kontrak Guild",
                                message = "Kontrak buruan harian akan diperbarui pada pergantian hari."
                            )
                        }
                    } else {
                        items(bounties, key = { it.id }) { bounty ->
                            val done = bounty.currentCount >= bounty.targetCount
                            val canClaim = done && !bounty.claimed
                            val rewardItemName = bounty.rewardItemId?.let { engine.resolveItemById(it, uiState.itemsById)?.name }

                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (bounty.claimed) DuaDuniaColors.BorderSubtle else if (done) DuaDuniaColors.RealWorldAccent.copy(alpha = 0.5f) else DuaDuniaColors.BorderSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = bounty.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            text = "${bounty.currentCount}/${bounty.targetCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (done) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent
                                        )
                                    }
                                    Text(text = bounty.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    LinearProgressIndicator(
                                        progress = { (bounty.currentCount.toFloat() / bounty.targetCount).coerceIn(0f, 1f) },
                                        color = if (done) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent,
                                        trackColor = DuaDuniaColors.Background,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                    Text(
                                        text = "Hadiah: ${engine.formatCompactRupiah(bounty.rewardMoney)} • +${formatCompactNumber(bounty.rewardXp)} XP${if (rewardItemName != null) " • +1 $rewardItemName" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                    PressScaleButton(
                                        onClick = { onClaimBounty(bounty.id) },
                                        enabled = canClaim,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (canClaim) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.SurfaceVariant,
                                            contentColor = if (canClaim) DuaDuniaColors.Background else DuaDuniaColors.TextSecondary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (bounty.claimed) {
                                            Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Sudah Diklaim")
                                        } else {
                                            Text(if (canClaim) "Klaim Hadiah" else "Belum Selesai")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FantasySubTab.BESTIARY_DUNGEON -> {
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(text = "Ekspedisi Dungeon (3 Lantai)", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Tantang musuh berlantai-lantai. Pilih Lanjut atau Mundur & Simpan Jarahan sebelum kalah!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                if (dungeon.lastFloorText.isNotBlank()) {
                                    Surface(
                                        color = DuaDuniaColors.Background,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(
                                            text = dungeon.lastFloorText,
                                            style = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier.padding(12.dp)
                                        )
                                    }
                                }
                                if (dungeon.active) {
                                    val lootNames = dungeon.accumulatedLootIds.mapNotNull { engine.resolveItemById(it, uiState.itemsById)?.name }.joinToString(", ")
                                    Text(
                                        text = "Lantai ${dungeon.floor}/${dungeon.maxFloors} • Jarahan Sementara: ${engine.formatCompactRupiah(dungeon.accumulatedMoney)}, +${formatCompactNumber(dungeon.accumulatedXp)} XP${if (lootNames.isNotBlank()) " ($lootNames)" else ""}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                    if (narrowLayout) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = onContinueDungeon,
                                                enabled = !isInjured && player.energy >= GameConfig.DUNGEON_STEP_ENERGY,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Lanjut Lt ${dungeon.floor + 1} (-${GameConfig.DUNGEON_STEP_ENERGY})")
                                            }
                                            PressScaleButton(
                                                onClick = onRetreatDungeon,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                                    contentColor = DuaDuniaColors.Background
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Mundur & Simpan")
                                            }
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = onContinueDungeon,
                                                enabled = !isInjured && player.energy >= GameConfig.DUNGEON_STEP_ENERGY,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.FantasyAccent,
                                                    contentColor = Color.White
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Lanjut Lt ${dungeon.floor + 1} (-${GameConfig.DUNGEON_STEP_ENERGY})")
                                            }
                                            PressScaleButton(
                                                onClick = onRetreatDungeon,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                                    contentColor = DuaDuniaColors.Background
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Mundur & Simpan")
                                            }
                                        }
                                    }
                                } else {
                                    PressScaleButton(
                                        onClick = onStartDungeon,
                                        enabled = !isInjured && player.energy >= GameConfig.DUNGEON_START_ENERGY,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.FantasyAccent,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Masuk Dungeon Lantai 1 (-${GameConfig.DUNGEON_START_ENERGY} Energi)")
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Text(text = "Bestiary Monster & Bonus Permanen", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Kalahkan 5 musuh tiap jenis untuk membuka bonus stat permanen bagi pahlawan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                    }

                    if (GameCatalog.bestiaryMilestones.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Shield,
                                title = "Bestiary Kosong",
                                message = "Data monster belum tersedia."
                            )
                        }
                    } else {
                        items(GameCatalog.bestiaryMilestones, key = { it.id }) { milestone ->
                            val kills = bestiaryMap[milestone.enemyType] ?: 0
                            val unlocked = bestiaryMilestonesMap[milestone.id] == true
                            val enemyLabel = GameCatalog.enemyLabels[milestone.enemyType] ?: milestone.enemyType.name

                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (unlocked) DuaDuniaColors.FantasyAccent.copy(alpha = 0.5f) else DuaDuniaColors.BorderSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(text = "$enemyLabel • ${milestone.label}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text(
                                            text = if (unlocked) "Aktif ($kills)" else "$kills/${milestone.targetKills}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (unlocked) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent
                                        )
                                    }
                                    Text(text = milestone.bonusText, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                    LinearProgressIndicator(
                                        progress = { (kills.toFloat() / milestone.targetKills).coerceIn(0f, 1f) },
                                        color = if (unlocked) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent,
                                        trackColor = DuaDuniaColors.Background,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(4.dp))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
