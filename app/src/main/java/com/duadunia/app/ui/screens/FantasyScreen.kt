package com.duadunia.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.QuestDefinition
import com.duadunia.app.config.QuestDifficulty
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import kotlin.math.max
import kotlin.math.roundToInt

private enum class FantasySubTab(val label: String) {
    MAP("Peta Wilayah & Misi"),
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

@Composable
fun FantasyScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onRunQuest: (String) -> Unit,
    onGoToRest: () -> Unit,
    onQuickHeal: () -> Unit,
    onExploreRegion: (String) -> Unit,
    onChallengeRegionalBoss: (String) -> Unit,
    onClaimBounty: (String) -> Unit,
    onStartDungeon: () -> Unit,
    onContinueDungeon: () -> Unit,
    onRetreatDungeon: () -> Unit
) {
    val player = uiState.player
    val maxHp = engine.getPlayerMaxHp(player, uiState.itemsById)
    val xpNeeded = engine.getXpToNextLevel(player.heroLevel)
    val heroPower = engine.getHeroPower(player, uiState.itemsById)
    val accLuckPct = engine.getAccessoryLuckBonus(player, uiState.itemsById)
    val bestiaryBonuses = engine.getBestiaryBonuses(player)
    val extraWinBonus = player.mealWinBonusPct + bestiaryBonuses.winPctBonus

    val equippedWeapon = player.weaponId?.let { uiState.itemsById[it] }
    val equippedArmor = player.armorId?.let { uiState.itemsById[it] }
    val equippedAccessory = player.accessoryId?.let { uiState.itemsById[it] }
    val weaponSuffix = if (player.weaponUpgrade > 0) " +${player.weaponUpgrade}" else ""
    val armorSuffix = if (player.armorUpgrade > 0) " +${player.armorUpgrade}" else ""

    val isInjured = player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST
    val healCount = remember(uiState.inventory) {
        uiState.inventory.find { it.itemId == "pot_healing" }?.quantity ?: 0
    }

    var activeSubTab by remember { mutableStateOf(FantasySubTab.MAP) }
    var selectedRegionId by remember { mutableStateOf<String?>(null) }
    var selectedInfoQuest by remember { mutableStateOf<QuestDefinition?>(null) }
    var tierFilter by remember { mutableStateOf<QuestDifficulty?>(null) }

    val regionProgressMap = remember(player.regionProgressJson) { engine.getRegionProgressMap(player) }
    val regionBossClearedMap = remember(player.regionBossClearedJson) { engine.getRegionBossClearedMap(player) }
    val bestiaryMap = remember(player.bestiaryJson) { engine.getBestiaryMap(player) }
    val bestiaryMilestonesMap = remember(player.bestiaryMilestonesJson) { engine.getBestiaryMilestonesMap(player) }
    val bounties = remember(player.day, player.bountyDay, player.bountiesJson) { engine.getBounties(player) }
    val dungeon = remember(player.dungeonJson) { engine.getDungeonState(player) }

    val filteredQuests = remember(tierFilter, selectedRegionId) {
        GameCatalog.quests.filter { q ->
            val matchTier = tierFilter == null || q.difficulty == tierFilter
            val matchRegion = selectedRegionId == null || q.regionId == selectedRegionId
            matchTier && matchRegion
        }
    }
    val lastQuest = player.lastCompletedQuestId?.let { GameCatalog.questsById[it] }

    selectedInfoQuest?.let { infoQuest ->
        val targetDiff = engine.getQuestTargetDifficulty(infoQuest, player)
        val minSuggested = engine.getQuestSuggestedMinPower(infoQuest, player)
        val deficit = max(0, minSuggested - heroPower)
        val commonDropNames = infoQuest.lootPool.mapNotNull { uiState.itemsById[it]?.name }.joinToString(", ")
        val rareDropName = infoQuest.rareDropId?.let { uiState.itemsById[it]?.name }

        AlertDialog(
            onDismissRequest = { selectedInfoQuest = null },
            containerColor = DuaDuniaColors.Surface,
            title = {
                Text(
                    text = "Info Misi: ${infoQuest.name}",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Musuh: ${infoQuest.enemies} (${infoQuest.enemyType.name})",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuaDuniaColors.TextSecondary
                    )
                    Text(
                        text = "Rekomendasi Level ${infoQuest.recommendedLevel}. Kekuatan minimum disarankan: $minSuggested (peluang menang >= 50%; ideal $targetDiff untuk 75%).",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = if (deficit > 0) {
                            "Kekuatanmu saat ini $heroPower (butuh +$deficit lagi untuk batas minimum)."
                        } else {
                            "Kekuatanmu saat ini $heroPower (memenuhi syarat minimum)."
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
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Text("Tutup", color = DuaDuniaColors.FantasyAccent)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Dunia Pedang & Sihir • Level ${player.heroLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.FantasyAccent
                                )
                                if (player.streakCosmeticUnlocked) {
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
                            Text(text = "Ekspedisi Pahlawan", style = MaterialTheme.typography.titleMedium)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Kekuatan $heroPower",
                                style = MaterialTheme.typography.titleMedium,
                                color = DuaDuniaColors.FantasyAccent
                            )
                            if (player.activePotionAttackBonus > 0) {
                                Text(
                                    text = "+${(GameConfig.POTION_WIN_CHANCE_BONUS * 100).roundToInt()}% Fokus",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.FantasyAccent
                                )
                            }
                        }
                    }

                    Text(
                        text = "Senjata: ${equippedWeapon?.let { "${it.name}$weaponSuffix" } ?: "-"} • Zirah: ${equippedArmor?.let { "${it.name}$armorSuffix" } ?: "-"} • Aksesori: ${equippedAccessory?.name ?: "-"}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.TextSecondary
                    )
                    if (player.shieldScrollActive || player.treasureScrollActive || accLuckPct > 0 || player.mealWinBonusPct > 0 || player.mealHpBuff > 0 || player.libraryXpBonusPct > 0 || bestiaryBonuses.winPctBonus > 0) {
                        val buffs = buildList {
                            if (player.shieldScrollActive) add("Perisai Aktif")
                            if (player.treasureScrollActive) add("+50% Jarahan")
                            if (accLuckPct > 0) add("+$accLuckPct% Hoki")
                            if (player.mealWinBonusPct > 0) add("+${player.mealWinBonusPct}% Bekal")
                            if (player.mealHpBuff > 0) add("-${player.mealHpBuff} Luka Sup")
                            if (player.libraryXpBonusPct > 0) add("+${player.libraryXpBonusPct}% XP Perpus")
                            if (bestiaryBonuses.winPctBonus > 0) add("+${bestiaryBonuses.winPctBonus}% Bestiary")
                        }
                        Text(
                            text = "Efek Aktif: ${buffs.joinToString(" • ")}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("HP Pahlawan", style = MaterialTheme.typography.labelSmall)
                            Text("${player.hp}/$maxHp", style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(
                            progress = { (player.hp.toFloat() / maxHp).coerceIn(0f, 1f) },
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
                            Text("${player.xp}/$xpNeeded", style = MaterialTheme.typography.labelSmall)
                        }
                        LinearProgressIndicator(
                            progress = { (player.xp.toFloat() / xpNeeded).coerceIn(0f, 1f) },
                            color = DuaDuniaColors.FantasyAccent.copy(alpha = 0.8f),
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
                            text = "Beristirahatlah di Dunia Nyata atau gunakan Ramuan Penyembuh sebelum misi berikutnya.",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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

        // Sub-tabs inside Fantasy
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(FantasySubTab.entries) { tab ->
                    val active = activeSubTab == tab
                    PressScaleButton(
                        onClick = { activeSubTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Surface,
                            contentColor = if (active) Color.White else DuaDuniaColors.TextSecondary
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tab.label, maxLines = 1)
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
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = "Laporan: ${report.questName}",
                                            style = MaterialTheme.typography.titleMedium,
                                            modifier = Modifier.weight(1f)
                                        )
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
                                    if (report.flavorText.isNotBlank()) {
                                        Text(text = report.flavorText, style = MaterialTheme.typography.bodyMedium)
                                    }
                                    Text(
                                        text = "Musuh: ${report.enemies} • Kerusakan -${report.damageTaken} HP • +${report.xpGained} XP",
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
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = "Hasil Jelajah: ${outcome.title}", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text(text = "+${outcome.progressGain}% Peta", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                }
                                Text(text = outcome.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            }
                        }
                    }
                }

                // 5 Regions World Map
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(text = "Peta Dunia Fantasi (5 Wilayah)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Jelajahi wilayah untuk mencari bahan bengkel dan membuka Bos Wilayah di 100%.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                }

                items(GameCatalog.regions, key = { it.id }) { region ->
                    val unlocked = player.heroLevel >= region.unlockLevel
                    val progress = regionProgressMap[region.id] ?: 0
                    val bossCleared = regionBossClearedMap[region.id] == true
                    val canExplore = unlocked && player.energy >= region.exploreEnergyCost
                    val isSelected = selectedRegionId == region.id
                    val matNames = region.materialIds.mapNotNull { uiState.itemsById[it]?.name }.joinToString(", ")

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
                                    text = if (!unlocked) "Buka Lv ${region.unlockLevel}" else "$progress%",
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
                            if (progress >= 100) {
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

                // Quests Header + Repeat Quest + Tier Filter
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
                            val canRepeat = player.heroLevel >= lastQuest.unlockLevel &&
                                player.energy >= lastQuest.energyCost &&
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
                                Text("Ulangi Misi: ${lastQuest.name} (-${lastQuest.energyCost} Energi)")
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
                                    ),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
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
                                    ),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(difficultyLabel(diff), maxLines = 1)
                                }
                            }
                        }
                    }
                }

                items(filteredQuests, key = { it.id }) { quest ->
                    val levelUnlocked = player.heroLevel >= quest.unlockLevel
                    val targetDiff = engine.getQuestTargetDifficulty(quest, player)
                    val hasPotionBonus = player.activePotionAttackBonus > 0
                    val winChance = (engine.calculateWinChance(heroPower, targetDiff, hasPotionBonus, accLuckPct, extraWinBonus) * 100).roundToInt()
                    val hasEnergy = player.energy >= quest.energyCost
                    val enabled = levelUnlocked && hasEnergy && !isInjured

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                                    if (!levelUnlocked) {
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
                                        modifier = Modifier.size(36.dp)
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
                            Text(text = quest.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text(
                                text = "${difficultyLabel(quest.difficulty)} • Rekomendasi Lv ${quest.recommendedLevel} • -${quest.energyCost} Energi • +${quest.xpReward} XP",
                                style = MaterialTheme.typography.labelSmall
                            )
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
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    when {
                                        !levelUnlocked -> "Buka di Level ${quest.unlockLevel}"
                                        isInjured -> "Butuh Istirahat"
                                        !hasEnergy -> "Energi Kurang"
                                        else -> "Mulai Misi"
                                    }
                                )
                            }
                        }
                    }
                }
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

                items(bounties, key = { it.id }) { bounty ->
                    val done = bounty.currentCount >= bounty.targetCount
                    val canClaim = done && !bounty.claimed
                    val rewardItemName = bounty.rewardItemId?.let { uiState.itemsById[it]?.name }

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
                                text = "Hadiah: ${engine.formatRupiah(bounty.rewardMoney)} • +${bounty.rewardXp} XP${if (rewardItemName != null) " • +1 $rewardItemName" else ""}",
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

            FantasySubTab.BESTIARY_DUNGEON -> {
                // Dungeon Run (3 Floors)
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
                                val lootNames = dungeon.accumulatedLootIds.mapNotNull { uiState.itemsById[it]?.name }.joinToString(", ")
                                Text(
                                    text = "Lantai ${dungeon.floor}/${dungeon.maxFloors} • Jarahan Sementara: ${engine.formatRupiah(dungeon.accumulatedMoney)}, +${dungeon.accumulatedXp} XP${if (lootNames.isNotBlank()) " ($lootNames)" else ""}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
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

                // Bestiary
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
                                Text(text = "$enemyLabel • ${milestone.label}", style = MaterialTheme.typography.titleMedium)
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

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
