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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState

private enum class InventoryTab(val label: String) {
    ALL("Semua"),
    EQUIPMENT("Perlengkapan"),
    USABLE("Habis Pakai"),
    MATERIAL("Bahan"),
    LOOT("Jarahan")
}

@Composable
fun InventoryScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onEquipItem: (String) -> Unit,
    onUseItem: (String) -> Unit,
    onSellItem: (String, Boolean) -> Unit
) {
    var activeTab by remember { mutableStateOf(InventoryTab.ALL) }

    val allEntries = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = uiState.itemsById[entry.itemId]
            if (item != null && entry.quantity > 0) item to entry.quantity else null
        }
    }

    val filteredEntries = remember(allEntries, activeTab) {
        allEntries.filter { (item, _) ->
            when (activeTab) {
                InventoryTab.ALL -> true
                InventoryTab.EQUIPMENT -> engine.getItemEquipSlot(item) != null
                InventoryTab.USABLE -> engine.isUsableItem(item)
                InventoryTab.MATERIAL -> item.type == "material"
                InventoryTab.LOOT -> item.type == "loot"
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Tas Pahlawan & Simpanan",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.RealWorldAccent
                    )
                    Text(text = "Inventori", style = MaterialTheme.typography.titleMedium)
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(InventoryTab.entries) { tab ->
                        val count = when (tab) {
                            InventoryTab.ALL -> allEntries.size
                            InventoryTab.EQUIPMENT -> allEntries.count { (item, _) -> engine.getItemEquipSlot(item) != null }
                            InventoryTab.USABLE -> allEntries.count { (item, _) -> engine.isUsableItem(item) }
                            InventoryTab.MATERIAL -> allEntries.count { (item, _) -> item.type == "material" }
                            InventoryTab.LOOT -> allEntries.count { (item, _) -> item.type == "loot" }
                        }
                        val active = activeTab == tab
                        PressScaleButton(
                            onClick = { activeTab = tab },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Surface,
                                contentColor = if (active) DuaDuniaColors.Background else DuaDuniaColors.TextSecondary
                            ),
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                        ) {
                            Text("${tab.label} ($count)", maxLines = 1)
                        }
                    }
                }
            }
        }

        if (filteredEntries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Inventory2,
                    title = if (allEntries.isEmpty()) "Tas Masih Kosong" else "Kategori Kosong",
                    message = if (allEntries.isEmpty()) {
                        "Beli perlengkapan di toko Dunia Nyata atau bawa jarahan dari misi Fantasi."
                    } else {
                        "Belum ada item di kategori ${activeTab.label}."
                    }
                )
            }
        } else {
            items(filteredEntries, key = { it.first.id }) { (item, qty) ->
                InventoryItemCard(
                    item = item,
                    qty = qty,
                    uiState = uiState,
                    engine = engine,
                    onEquipItem = onEquipItem,
                    onUseItem = onUseItem,
                    onSellItem = onSellItem
                )
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun InventoryItemCard(
    item: ItemEntity,
    qty: Int,
    uiState: GameUiState,
    engine: GameEngine,
    onEquipItem: (String) -> Unit,
    onUseItem: (String) -> Unit,
    onSellItem: (String, Boolean) -> Unit
) {
    val equipSlot = engine.getItemEquipSlot(item)
    val isEquipped = uiState.player.weaponId == item.id ||
        uiState.player.armorId == item.id ||
        uiState.player.accessoryId == item.id
    val upgradeTier = when {
        uiState.player.weaponId == item.id -> uiState.player.weaponUpgrade
        uiState.player.armorId == item.id -> uiState.player.armorUpgrade
        else -> 0
    }
    val upgradeSuffix = if (upgradeTier > 0) " +$upgradeTier" else ""
    val meetsLevel = uiState.player.heroLevel >= item.requiredLevel
    val effectText = engine.getItemEffectPreview(item)
    val usable = engine.isUsableItem(item)
    val effectiveSellValue = engine.getEffectiveLootSellValue(item, uiState.player)

    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isEquipped) DuaDuniaColors.FantasyAccent.copy(alpha = 0.45f) else DuaDuniaColors.BorderSubtle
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
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "${item.name}$upgradeSuffix x$qty", style = MaterialTheme.typography.titleMedium)
                    if (item.type == "loot" && equipSlot != null) {
                        Text(
                            text = "Langka",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                    }
                }
                if (isEquipped) {
                    Text(
                        text = "Sedang Dipakai",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.FantasyAccent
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

            if (effectText.isNotBlank()) {
                Text(
                    text = "Efek: $effectText",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.FantasyAccent
                )
            }

            Text(
                text = "Nilai jual: ${engine.formatRupiah(effectiveSellValue)}",
                style = MaterialTheme.typography.labelSmall,
                color = DuaDuniaColors.RealWorldAccent
            )

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (equipSlot != null) {
                    PressScaleButton(
                        onClick = { onEquipItem(item.id) },
                        enabled = !isEquipped && meetsLevel,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.FantasyAccent,
                            contentColor = Color.White,
                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                            disabledContentColor = Color.Gray
                        )
                    ) {
                        Text(
                            when {
                                isEquipped -> "Terpasang"
                                !meetsLevel -> "Butuh Lv ${item.requiredLevel}"
                                else -> "Pakai"
                            }
                        )
                    }
                }
                if (usable) {
                    PressScaleButton(
                        onClick = { onUseItem(item.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.FantasyAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Gunakan")
                    }
                }
                if (item.sellValue > 0) {
                    PressScaleButton(
                        onClick = { onSellItem(item.id, false) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.TextPrimary
                        )
                    ) {
                        Text("Jual")
                    }
                }
            }
        }
    }
}
