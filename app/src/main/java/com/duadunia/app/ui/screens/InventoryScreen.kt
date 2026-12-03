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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.ExpansionCatalog
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.ItemRarity
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getEquippedSetBonuses
import com.duadunia.app.engine.getInventoryCapacity
import com.duadunia.app.engine.getStringBoolMap
import com.duadunia.app.engine.resolveItemById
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
    onUseItem: (String, String?) -> Unit,
    onSellItem: (String, Boolean) -> Unit,
    onBulkSellCommons: () -> Unit
) {
    var activeTab by remember { mutableStateOf(InventoryTab.ALL) }
    var rarityFilter by remember { mutableStateOf<ItemRarity?>(null) }
    var sortByPower by remember { mutableStateOf(false) }
    var showMapRegionDialog by remember { mutableStateOf(false) }

    val allEntries = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = engine.resolveItemById(entry.itemId, uiState.itemsById)
            if (item != null && entry.quantity > 0) item to entry.quantity else null
        }
    }

    val equippedIds = remember(uiState.player.weaponId, uiState.player.armorId, uiState.player.accessoryId) {
        setOfNotNull(uiState.player.weaponId, uiState.player.armorId, uiState.player.accessoryId)
    }

    val commonSellableCount = remember(allEntries, equippedIds) {
        allEntries.sumOf { (item, qty) ->
            val isCommonSellable = item.rarity == ItemRarity.COMMON.name &&
                (item.type == "loot" || item.type == "weapon" || item.type == "armor" || item.type == "accessory") &&
                item.sellValue > 0L
            if (!isCommonSellable) {
                0
            } else if (equippedIds.contains(item.id)) {
                (qty - 1).coerceAtLeast(0)
            } else {
                qty
            }
        }
    }

    val filteredEntries = remember(allEntries, activeTab, rarityFilter, sortByPower) {
        val base = allEntries.filter { (item, _) ->
            val matchesTab = when (activeTab) {
                InventoryTab.ALL -> true
                InventoryTab.EQUIPMENT -> engine.getItemEquipSlot(item) != null
                InventoryTab.USABLE -> engine.isUsableItem(item) || item.effectType == "MAP_FRAGMENT"
                InventoryTab.MATERIAL -> item.type == "material"
                InventoryTab.LOOT -> item.type == "loot"
            }
            val matchesRarity = rarityFilter == null || ItemRarity.fromKey(item.rarity) == rarityFilter
            matchesTab && matchesRarity
        }
        if (sortByPower) {
            base.sortedWith(compareByDescending<Pair<ItemEntity, Int>> { it.first.power }.thenByDescending { it.first.tier })
        } else {
            base
        }
    }

    val invCapacity = remember(uiState.player.homeJson, uiState.player.homeLuxuryLevel) {
        engine.getInventoryCapacity(uiState.player)
    }
    val setSummary = remember(uiState.player.weaponId, uiState.player.armorId, uiState.player.accessoryId, uiState.itemsById) {
        engine.getEquippedSetBonuses(uiState.player, uiState.itemsById)
    }

    if (showMapRegionDialog) {
        val unlockedRegions = GameCatalog.regions.filter { uiState.player.heroLevel >= it.unlockLevel }
        val progMap = engine.getRegionProgressMap(uiState.player)
        val revealedMap = engine.getStringBoolMap(uiState.player.revealedHiddenRegionsJson)
        AlertDialog(
            onDismissRequest = { showMapRegionDialog = false },
            containerColor = DuaDuniaColors.Surface,
            title = { Text("Gunakan Fragmen Peta Rahasia", style = MaterialTheme.typography.titleMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Pilih wilayah yang ingin disingkap (+20% jelajah & buka lokasi/misi tersembunyi):",
                        style = MaterialTheme.typography.bodyMedium,
                        color = DuaDuniaColors.TextSecondary
                    )
                    unlockedRegions.forEach { region ->
                        val prog = progMap[region.id] ?: 0
                        val rev = revealedMap[region.id] == true
                        PressScaleButton(
                            onClick = {
                                onUseItem("item_map_fragment", region.id)
                                showMapRegionDialog = false
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.Background,
                                contentColor = DuaDuniaColors.TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${region.name} ($prog%)${if (rev) " • Tersingkap" else ""}",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showMapRegionDialog = false }) {
                    Text("Batal", color = DuaDuniaColors.TextSecondary)
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tas Pahlawan & Simpanan",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                        Text(text = "Inventori", style = MaterialTheme.typography.titleMedium)
                    }
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle)
                    ) {
                        Text(
                            text = "${allEntries.size} / $invCapacity slot",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (allEntries.size >= invCapacity) DuaDuniaColors.Error else DuaDuniaColors.RealWorldAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                if (setSummary.activeSets.isNotEmpty()) {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Bonus Set Perlengkapan Aktif",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.FantasyAccent
                            )
                            setSummary.activeSets.forEach { entry ->
                                val bonusDesc = buildList {
                                    if (entry.equippedCount >= 2) add("2pc: ${entry.set.twoPieceLabel}")
                                    if (entry.equippedCount >= 3) add("3pc: ${entry.set.threePieceLabel}")
                                }.joinToString(" • ")
                                Text(
                                    text = "${entry.set.name} (${entry.equippedCount}/3) — $bonusDesc",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF4ADE80)
                                )
                            }
                        }
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(InventoryTab.entries) { tab ->
                        val count = when (tab) {
                            InventoryTab.ALL -> allEntries.size
                            InventoryTab.EQUIPMENT -> allEntries.count { (item, _) -> engine.getItemEquipSlot(item) != null }
                            InventoryTab.USABLE -> allEntries.count { (item, _) -> engine.isUsableItem(item) || item.effectType == "MAP_FRAGMENT" }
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

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        val active = rarityFilter == null
                        PressScaleButton(
                            onClick = { rarityFilter = null },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Surface,
                                contentColor = if (active) Color.White else DuaDuniaColors.TextSecondary
                            )
                        ) {
                            Text("Semua Kelangkaan", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                    items(ItemRarity.entries) { rarityOption ->
                        val active = rarityFilter == rarityOption
                        PressScaleButton(
                            onClick = { rarityFilter = if (active) null else rarityOption },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (active) Color(rarityOption.bgHex) else DuaDuniaColors.Surface,
                                contentColor = if (active) Color(rarityOption.colorHex) else DuaDuniaColors.TextSecondary
                            )
                        ) {
                            Text(rarityOption.label, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PressScaleButton(
                        onClick = { sortByPower = !sortByPower },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (sortByPower) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Surface,
                            contentColor = if (sortByPower) Color.White else DuaDuniaColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (sortByPower) "Urut: Kekuatan Tertinggi" else "Urutkan Kekuatan",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
                    }
                    PressScaleButton(
                        onClick = onBulkSellCommons,
                        enabled = commonSellableCount > 0,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.RealWorldAccent,
                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Jual Massal Umum (${formatCompactNumber(commonSellableCount)})",
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1
                        )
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
                    onUseItem = { itemId ->
                        if (item.effectType == "MAP_FRAGMENT") {
                            showMapRegionDialog = true
                        } else {
                            onUseItem(itemId, null)
                        }
                    },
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
    val rarity = ItemRarity.fromKey(item.rarity)
    val setDef = item.setId?.let { sid -> ExpansionCatalog.itemSets.find { it.id == sid } }

    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp,
            if (isEquipped) DuaDuniaColors.FantasyAccent.copy(alpha = 0.55f) else Color(rarity.borderHex)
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
                    Text(
                        text = "${item.name}$upgradeSuffix ×${formatCompactNumber(qty)}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Surface(
                        color = Color(rarity.bgHex),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, Color(rarity.borderHex))
                    ) {
                        Text(
                            text = rarity.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(rarity.colorHex),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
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

            Text(
                text = buildString {
                    append("Tier ${item.tier}")
                    if (item.requiredLevel > 1) append(" • Min. Lv ${item.requiredLevel}")
                    if (item.power > 0) append(" • Kekuatan ${formatCompactNumber(item.power)}")
                },
                style = MaterialTheme.typography.labelSmall,
                color = DuaDuniaColors.TextSecondary
            )

            if (setDef != null) {
                Text(
                    text = "Set: ${setDef.name} (2pc: ${setDef.twoPieceLabel})",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.FantasyAccent
                )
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
                if (usable || item.effectType == "MAP_FRAGMENT") {
                    PressScaleButton(
                        onClick = { onUseItem(item.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.FantasyAccent,
                            contentColor = Color.White
                        )
                    ) {
                        Text(
                            when (item.effectType) {
                                "MAP_FRAGMENT" -> "Buka Rahasia"
                                "ENERGY_CRYSTAL" -> "Serap"
                                else -> "Gunakan"
                            }
                        )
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
