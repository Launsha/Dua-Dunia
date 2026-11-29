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
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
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
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState

@Composable
fun RealWorldScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onJob: (String) -> Unit,
    onRecovery: (String) -> Unit,
    onAdvanceDay: () -> Unit,
    onBuyItem: (String) -> Unit,
    onSellItem: (String, Boolean) -> Unit
) {
    var shopCategory by remember { mutableStateOf("weapon") }
    val invMap = remember(uiState.inventory) { uiState.inventory.associate { it.itemId to it.quantity } }

    val lootPairs = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = uiState.itemsById[entry.itemId]
            if (item != null && item.type == "loot" && entry.quantity > 0) item to entry.quantity else null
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

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Next Day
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
                            text = "Cari uang untuk membeli perlengkapan pahlawan dan jaga energimu.",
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

        // Sell Loot
        item {
            Text(
                text = "Jual Jarahan Fantasi",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (lootPairs.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.AutoAwesome,
                    title = "Belum Ada Jarahan",
                    message = "Selesaikan misi di tab Fantasi lalu jual hasil jarahannya di sini."
                )
            }
        } else {
            items(lootPairs, key = { it.first.id }) { (item, qty) ->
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
                                text = "Nilai jual: ${engine.formatRupiah(item.sellValue)} / buah",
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
