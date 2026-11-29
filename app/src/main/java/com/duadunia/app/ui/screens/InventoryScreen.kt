package com.duadunia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState

@Composable
fun InventoryScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onEquipItem: (String) -> Unit,
    onUsePotion: (String) -> Unit,
    onSellItem: (String, Boolean) -> Unit
) {
    val entries = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = uiState.itemsById[entry.itemId]
            if (item != null && entry.quantity > 0) item to entry.quantity else null
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Tas Pahlawan & Simpanan",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
                Text(text = "Inventori", style = MaterialTheme.typography.titleMedium)
            }
        }

        if (entries.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Default.Inventory2,
                    title = "Tas Masih Kosong",
                    message = "Beli perlengkapan di toko Dunia Nyata atau bawa jarahan dari misi Fantasi."
                )
            }
        } else {
            items(entries, key = { it.first.id }) { (item, qty) ->
                val isEquipped = uiState.player.weaponId == item.id || uiState.player.armorId == item.id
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
                            Text(text = "${item.name} x$qty", style = MaterialTheme.typography.titleMedium)
                            if (isEquipped) {
                                Text(
                                    text = "Sedang Dipakai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.FantasyAccent
                                )
                            }
                        }
                        Text(
                            text = "Nilai jual: ${engine.formatRupiah(item.sellValue)}",
                            style = MaterialTheme.typography.labelSmall
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (item.type == "weapon" || item.type == "armor") {
                                PressScaleButton(
                                    onClick = { onEquipItem(item.id) },
                                    enabled = !isEquipped,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(if (isEquipped) "Terpasang" else "Pakai")
                                }
                            } else if (item.type == "potion") {
                                PressScaleButton(
                                    onClick = { onUsePotion(item.id) },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Minum")
                                }
                            }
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

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
