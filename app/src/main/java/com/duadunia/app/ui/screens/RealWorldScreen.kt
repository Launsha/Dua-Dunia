package com.duadunia.app.ui.screens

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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import com.duadunia.app.config.SkillId
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.PriceTrend
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState

private enum class RealWorldSubTab(val label: String) {
    DAILY("Harian & Toko"),
    SKILLS("Keahlian & Bengkel"),
    MARKET("Pasar & Jual Online")
}

@Composable
fun RealWorldScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onJob: (String) -> Unit,
    onRecovery: (String) -> Unit,
    onAdvanceDay: () -> Unit,
    onBuyItem: (String) -> Unit,
    onSellItem: (String, Boolean) -> Unit,
    onPerformActivity: (String) -> Unit,
    onCraftRecipe: (String) -> Unit,
    onUpgradeGear: (String) -> Unit,
    onBuyMarketDeal: (String) -> Unit,
    onSellLootOnline: (String, Boolean) -> Unit
) {
    var activeSubTab by remember { mutableStateOf(RealWorldSubTab.DAILY) }
    var shopCategory by remember { mutableStateOf("weapon") }
    val invMap = remember(uiState.inventory) { uiState.inventory.associate { it.itemId to it.quantity } }

    val sellablePairs = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = uiState.itemsById[entry.itemId]
            if (item != null && (item.type == "loot" || item.type == "material") && entry.quantity > 0) {
                item to entry.quantity
            } else null
        }
    }

    val shopItems = remember(uiState.itemsById, shopCategory) {
        uiState.itemsById.values.filter { item ->
            item.price > 0 && when (shopCategory) {
                "consumable" -> item.type == "potion" || item.type == "scroll"
                else -> item.type == shopCategory
            }
        }.sortedBy { it.price }
    }

    val marketDeals = remember(uiState.player.day, uiState.itemsById) {
        engine.getDailyMarketDeals(uiState.player.day, uiState.itemsById)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Next Day + Streak
        item {
            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Dunia Nyata • Hari ke-${uiState.player.day}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                        Text(
                            text = "Kehidupan Sehari-hari",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Cari uang, tingkatkan keahlian, dan persiapkan bekal pahlawanmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                    PressScaleButton(
                        onClick = onAdvanceDay,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.RealWorldAccent,
                            contentColor = DuaDuniaColors.Background
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.WbSunny, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Hari Berikutnya", style = MaterialTheme.typography.titleMedium, color = DuaDuniaColors.Background)
                    }

                    // Daily Login Streak
                    val streak = uiState.player.dailyStreak
                    val actedToday = uiState.player.lastActionDay == uiState.player.day
                    Surface(
                        color = DuaDuniaColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = DuaDuniaColors.RealWorldAccent,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = "Runtun: $streak/${GameConfig.STREAK_THRESHOLD_DAYS} Hari",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextPrimary
                                    )
                                }
                                Text(
                                    text = when {
                                        uiState.player.streakCosmeticUnlocked ->
                                            "${GameConfig.STREAK_COSMETIC_TITLE} • +${GameConfig.STREAK_ENERGY_BONUS} Energi/hari"
                                        actedToday -> "Aksi hari ini tercatat"
                                        else -> "Min. 1 aksi hari ini"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (uiState.player.streakCosmeticUnlocked) {
                                        DuaDuniaColors.RealWorldAccent
                                    } else {
                                        DuaDuniaColors.TextSecondary
                                    }
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (streak.toFloat() / GameConfig.STREAK_THRESHOLD_DAYS).coerceIn(0f, 1f) },
                                color = DuaDuniaColors.RealWorldAccent,
                                trackColor = DuaDuniaColors.Surface,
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

        // Sub-tabs inside Real World
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(RealWorldSubTab.entries) { tab ->
                    val active = activeSubTab == tab
                    PressScaleButton(
                        onClick = { activeSubTab = tab },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (active) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Surface,
                            contentColor = if (active) DuaDuniaColors.Background else DuaDuniaColors.TextSecondary
                        ),
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text(tab.label, maxLines = 1)
                    }
                }
            }
        }

        when (activeSubTab) {
            RealWorldSubTab.DAILY -> {
                // Jobs
                item {
                    Text(
                        text = "Pekerjaan Harian",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(GameCatalog.jobs, key = { it.id }) { job ->
                    val isUnlocked = uiState.player.day >= job.unlockDay
                    val canAffordEnergy = uiState.player.energy >= job.energyCost
                    val enabled = isUnlocked && canAffordEnergy
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(text = job.name, style = MaterialTheme.typography.titleMedium)
                                    if (!isUnlocked) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = "Terkunci",
                                            tint = DuaDuniaColors.TextSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(text = job.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(
                                    text = "+${engine.formatRupiah(job.pay)} • -${job.energyCost} Energi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            PressScaleButton(
                                onClick = { onJob(job.id) },
                                enabled = enabled,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.SurfaceVariant,
                                    contentColor = DuaDuniaColors.TextPrimary
                                )
                            ) {
                                Text(
                                    when {
                                        !isUnlocked -> "Hari ${job.unlockDay}"
                                        canAffordEnergy -> "Kerjakan"
                                        else -> "Kurang"
                                    }
                                )
                            }
                        }
                    }
                }

                // Recovery
                item {
                    Text(
                        text = "Pemulihan Tenaga & Luka",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(GameCatalog.recoveryActions, key = { it.id }) { action ->
                    val canAfford = uiState.player.money >= action.moneyCost
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = action.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = action.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                val costLabel = if (action.moneyCost > 0) engine.formatRupiah(action.moneyCost) else "Gratis"
                                Text(
                                    text = "+${action.energyRestore} Energi • +${action.hpRestore} HP • $costLabel",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            PressScaleButton(
                                onClick = { onRecovery(action.id) },
                                enabled = canAfford,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.SurfaceVariant,
                                    contentColor = DuaDuniaColors.TextPrimary
                                )
                            ) {
                                Text(if (action.id == "EAT") "Makan" else "Istirahat")
                            }
                        }
                    }
                }

                // Sell Loot (Standard)
                item {
                    val negPct = engine.getNegotiationBonusPct(uiState.player)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Jual Jarahan & Bahan", style = MaterialTheme.typography.titleMedium)
                        if (negPct > 0) {
                            Text(
                                text = "Bonus Negosiasi +$negPct%",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                        }
                    }
                }

                if (sellablePairs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.AutoAwesome,
                            title = "Belum Ada Jarahan",
                            message = "Selesaikan misi atau jelajahi wilayah di tab Fantasi lalu jual hasilnya di sini."
                        )
                    }
                } else {
                    items(sellablePairs, key = { it.first.id }) { (item, qty) ->
                        val sellUnit = engine.getEffectiveLootSellValue(item, uiState.player)
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "${item.name} (x$qty)", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "Nilai jual: ${engine.formatRupiah(sellUnit)} / buah",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PressScaleButton(
                                        onClick = { onSellItem(item.id, false) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.SurfaceVariant,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        )
                                    ) {
                                        Text("Jual 1")
                                    }
                                    if (qty > 1) {
                                        PressScaleButton(
                                            onClick = { onSellItem(item.id, true) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.RealWorldAccent,
                                                contentColor = DuaDuniaColors.Background
                                            )
                                        ) {
                                            Text("Semua")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Shop
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Toko Dunia Nyata & Bekal", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "Jual kembali 50%",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val tabs = listOf(
                                "weapon" to "Senjata",
                                "armor" to "Zirah",
                                "accessory" to "Aksesori",
                                "consumable" to "Ramuan & Gulungan",
                                "food" to "Makanan"
                            )
                            items(tabs, key = { it.first }) { (type, label) ->
                                val active = shopCategory == type
                                PressScaleButton(
                                    onClick = { shopCategory = type },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (active) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Surface,
                                        contentColor = if (active) DuaDuniaColors.Background else DuaDuniaColors.TextSecondary
                                    ),
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text(label, maxLines = 1)
                                }
                            }
                        }
                    }
                }

                items(shopItems, key = { it.id }) { item ->
                    ShopItemRow(
                        item = item,
                        heroLevel = uiState.player.heroLevel,
                        ownedQty = invMap[item.id] ?: 0,
                        canAfford = uiState.player.money >= item.price,
                        engine = engine,
                        onBuy = { onBuyItem(item.id) }
                    )
                }
            }

            RealWorldSubTab.SKILLS -> {
                // 4 Real World Skills (1-10)
                item {
                    Text(
                        text = "Keahlian Dunia Nyata (Lv 1–${GameConfig.MAX_SKILL_LEVEL})",
                        style = MaterialTheme.typography.titleMedium
                    )
                }

                items(GameCatalog.skills, key = { it.id }) { skill ->
                    val lv = engine.getSkillLevel(uiState.player, skill.id)
                    val xp = engine.getSkillXp(uiState.player, skill.id)
                    val needed = engine.getSkillXpToNextLevel(lv)
                    val isMax = lv >= skill.maxLevel
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = skill.name, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "Lv $lv/${skill.maxLevel}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                            Text(text = skill.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text(text = skill.benefitLabel, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                            LinearProgressIndicator(
                                progress = { if (isMax) 1f else (xp.toFloat() / needed).coerceIn(0f, 1f) },
                                color = DuaDuniaColors.RealWorldAccent,
                                trackColor = DuaDuniaColors.Background,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = if (isMax) "Level Maksimal Tercapai" else "XP Keahlian: $xp/$needed",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                    }
                }

                // Activities supporting Fantasy (Gym, Cook, Library)
                item {
                    Text(
                        text = "Aktivitas Pendukung Fantasi",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(GameCatalog.realActivities, key = { it.id }) { act ->
                    val canRun = uiState.player.energy >= act.energyCost && uiState.player.money >= act.moneyCost
                    val dynamicBenefit = when (act.id) {
                        "act_cook_focus" -> {
                            val bonus = engine.getMealFocusWinBonusPct(engine.getSkillLevel(uiState.player, SkillId.COOKING))
                            "+$bonus% Menang (1 misi) • +${act.skillXpReward} XP Memasak"
                        }
                        "act_cook_hearty" -> {
                            val hp = engine.getMealVitalityHpBuff(engine.getSkillLevel(uiState.player, SkillId.COOKING))
                            "Serap $hp Luka (1 misi) • +${act.skillXpReward} XP Memasak"
                        }
                        else -> act.benefitPreview
                    }
                    val costText = buildList {
                        add("-${act.energyCost} Energi")
                        if (act.moneyCost > 0) add(engine.formatRupiah(act.moneyCost)) else add("Gratis")
                    }.joinToString(" • ")

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = act.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = act.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(text = act.supportsText, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                Text(text = "$costText • $dynamicBenefit", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            PressScaleButton(
                                onClick = { onPerformActivity(act.id) },
                                enabled = canRun,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                    contentColor = DuaDuniaColors.Background,
                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                    disabledContentColor = Color.Gray
                                )
                            ) {
                                Text("Lakukan")
                            }
                        }
                    }
                }

                // Workshop Gear Upgrade (+1 to +5)
                item {
                    Text(
                        text = "Bengkel Tempa Gear (+1 s/d +5)",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(listOf("weapon", "armor"), key = { it }) { slot ->
                    val equippedId = if (slot == "weapon") uiState.player.weaponId else uiState.player.armorId
                    val equippedItem = equippedId?.let { uiState.itemsById[it] }
                    val spec = engine.getGearUpgradeSpec(uiState.player, slot)
                    val tier = if (slot == "weapon") uiState.player.weaponUpgrade else uiState.player.armorUpgrade
                    val canUpgrade = equippedItem != null && spec != null &&
                        uiState.player.energy >= spec.energyCost &&
                        uiState.player.money >= spec.moneyCost &&
                        spec.ingredients.all { (invMap[it.itemId] ?: 0) >= it.quantity }

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = if (equippedItem != null) {
                                            "${equippedItem.name}${if (tier > 0) " +$tier" else ""}"
                                        } else {
                                            if (slot == "weapon") "Slot Senjata Kosong" else "Slot Zirah Kosong"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                }
                                if (equippedItem == null) {
                                    Text(
                                        text = "Pasang ${if (slot == "weapon") "senjata" else "zirah"} di Inventori untuk ditempa.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                } else if (spec == null) {
                                    Text(
                                        text = "Tingkat tempa maksimal (+5) tercapai!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                } else {
                                    val ingText = spec.ingredients.joinToString(", ") { ing ->
                                        val have = invMap[ing.itemId] ?: 0
                                        val name = uiState.itemsById[ing.itemId]?.name ?: ing.itemId
                                        "${ing.quantity}x $name (punya $have)"
                                    }
                                    Text(
                                        text = "Tempa ke +${spec.nextTier} (+${spec.powerGain} kekuatan • Mendukung Fantasi)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                    Text(
                                        text = "Biaya: ${engine.formatRupiah(spec.moneyCost)} • -${spec.energyCost} Energi • $ingText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                            }
                            if (equippedItem != null && spec != null) {
                                Spacer(modifier = Modifier.width(12.dp))
                                PressScaleButton(
                                    onClick = { onUpgradeGear(slot) },
                                    enabled = canUpgrade,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White,
                                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                        disabledContentColor = Color.Gray
                                    )
                                ) {
                                    Text("Tempa +${spec.nextTier}")
                                }
                            }
                        }
                    }
                }

                // Workshop Crafting Recipes
                item {
                    val craftingLv = engine.getSkillLevel(uiState.player, SkillId.CRAFTING)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Bengkel Racik Ramuan", style = MaterialTheme.typography.titleMedium)
                        if (craftingLv >= 5) {
                            Text(
                                text = "Bonus Lv 5+: +1 hasil",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                        }
                    }
                }

                items(GameCatalog.workshopRecipes, key = { it.id }) { recipe ->
                    val craftingLv = engine.getSkillLevel(uiState.player, SkillId.CRAFTING)
                    val meetsLv = craftingLv >= recipe.minCraftingLevel
                    val hasIngredients = recipe.ingredients.all { (invMap[it.itemId] ?: 0) >= it.quantity }
                    val canCraft = meetsLv && hasIngredients &&
                        uiState.player.energy >= recipe.energyCost &&
                        uiState.player.money >= recipe.moneyCost
                    val ingText = recipe.ingredients.joinToString(", ") { ing ->
                        val have = invMap[ing.itemId] ?: 0
                        val name = uiState.itemsById[ing.itemId]?.name ?: ing.itemId
                        "${ing.quantity}x $name (punya $have)"
                    }

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(text = recipe.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = recipe.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(
                                    text = "Bahan: $ingText • Biaya ${engine.formatRupiah(recipe.moneyCost)} • -${recipe.energyCost} Energi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            PressScaleButton(
                                onClick = { onCraftRecipe(recipe.id) },
                                enabled = canCraft,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                    contentColor = DuaDuniaColors.Background,
                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                    disabledContentColor = Color.Gray
                                )
                            ) {
                                Text(if (!meetsLv) "Kerajinan Lv ${recipe.minCraftingLevel}" else "Racik")
                            }
                        }
                    }
                }
            }

            RealWorldSubTab.MARKET -> {
                // Daily Market rotating stock with discounts
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(imageVector = Icons.Default.Storefront, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                            Text(text = "Pasar Diskon Harian (Hari ${uiState.player.day})", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "Stok berganti tiap hari dengan potongan harga 20–30% + XP Negosiasi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                }

                items(marketDeals, key = { it.item.id }) { deal ->
                    val meetsLevel = uiState.player.heroLevel >= deal.item.requiredLevel
                    val canBuy = meetsLevel && uiState.player.money >= deal.discountedPrice
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(text = deal.item.name, style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = "-${deal.discountPct}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Text(text = engine.getItemEffectPreview(deal.item), style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                Text(
                                    text = "Promo: ${engine.formatRupiah(deal.discountedPrice)} (normal ${engine.formatRupiah(deal.item.price)})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            PressScaleButton(
                                onClick = { onBuyMarketDeal(deal.item.id) },
                                enabled = canBuy,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                    contentColor = DuaDuniaColors.Background,
                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                    disabledContentColor = Color.Gray
                                )
                            ) {
                                Text(if (!meetsLevel) "Lv ${deal.item.requiredLevel}" else "Beli Promo")
                            }
                        }
                    }
                }

                // Online Selling with daily price fluctuation
                item {
                    val negPct = engine.getNegotiationBonusPct(uiState.player)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.padding(top = 6.dp)) {
                        Text(text = "Jual Online (Fluktuasi Harian)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Harga berubah tiap hari (0.8x–1.45x) + bonus Negosiasi (+$negPct%). Memberi XP Negosiasi.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                }

                if (sellablePairs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.AutoAwesome,
                            title = "Belum Ada Barang Dijual",
                            message = "Bawa jarahan atau bahan dari wilayah Fantasi untuk dijual online."
                        )
                    }
                } else {
                    items(sellablePairs, key = { "online_${it.first.id}" }) { (item, qty) ->
                        val info = engine.getOnlinePriceInfo(item, uiState.player)
                        val trendColor = when (info.trend) {
                            PriceTrend.UP -> Color(0xFF34D399)
                            PriceTrend.DOWN -> DuaDuniaColors.Error
                            PriceTrend.NORMAL -> DuaDuniaColors.TextSecondary
                        }
                        val trendText = when (info.trend) {
                            PriceTrend.UP -> "Naik (${String.format("%.2f", info.multiplier)}x)"
                            PriceTrend.DOWN -> "Turun (${String.format("%.2f", info.multiplier)}x)"
                            PriceTrend.NORMAL -> "Normal (${String.format("%.2f", info.multiplier)}x)"
                        }

                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(text = "${item.name} (x$qty)", style = MaterialTheme.typography.titleMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (info.trend == PriceTrend.UP) {
                                            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = trendColor, modifier = Modifier.size(14.dp))
                                        } else if (info.trend == PriceTrend.DOWN) {
                                            Icon(imageVector = Icons.Default.TrendingDown, contentDescription = null, tint = trendColor, modifier = Modifier.size(14.dp))
                                        }
                                        Text(text = trendText, style = MaterialTheme.typography.labelSmall, color = trendColor)
                                    }
                                    Text(
                                        text = "Harga hari ini: ${engine.formatRupiah(info.unitPrice)} / buah",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    PressScaleButton(
                                        onClick = { onSellLootOnline(item.id, false) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.SurfaceVariant,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        )
                                    ) {
                                        Text("Jual 1")
                                    }
                                    if (qty > 1) {
                                        PressScaleButton(
                                            onClick = { onSellLootOnline(item.id, true) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.RealWorldAccent,
                                                contentColor = DuaDuniaColors.Background
                                            )
                                        ) {
                                            Text("Semua")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun ShopItemRow(
    item: ItemEntity,
    heroLevel: Int,
    ownedQty: Int,
    canAfford: Boolean,
    engine: GameEngine,
    onBuy: () -> Unit
) {
    val meetsLevel = heroLevel >= item.requiredLevel
    val canBuy = canAfford && meetsLevel
    val statText = engine.getItemEffectPreview(item)
    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (ownedQty > 0) "${item.name} (x$ownedQty)" else item.name,
                        style = MaterialTheme.typography.titleMedium
                    )
                    if (item.requiredLevel > 1) {
                        Text(
                            text = "Lv ${item.requiredLevel}+",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (meetsLevel) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error
                        )
                    }
                }
                if (item.description.isNotBlank()) {
                    Text(
                        text = item.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuaDuniaColors.TextSecondary
                    )
                }
                Text(
                    text = "$statText • ${engine.formatRupiah(item.price)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            PressScaleButton(
                onClick = onBuy,
                enabled = canBuy,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.RealWorldAccent,
                    contentColor = DuaDuniaColors.Background,
                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                    disabledContentColor = Color.Gray
                )
            ) {
                Text(if (!meetsLevel) "Lv ${item.requiredLevel}" else "Beli")
            }
        }
    }
}
