package com.duadunia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachMoney
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Weekend
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.ExpansionCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.config.WeatherType
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getActiveCompanion
import com.duadunia.app.engine.getBusinessDailyFinance
import com.duadunia.app.engine.getBusinessFranchiseCost
import com.duadunia.app.engine.getBusinessUpgradeCost
import com.duadunia.app.engine.getHomeBonuses
import com.duadunia.app.engine.getHomeComfortScore
import com.duadunia.app.engine.getHomeLuxuryCost
import com.duadunia.app.engine.getHomeState
import com.duadunia.app.engine.getHomeTierDef
import com.duadunia.app.engine.getInventoryCapacity
import com.duadunia.app.engine.getOwnedBusinesses
import com.duadunia.app.engine.getRoomUpgradeCost
import com.duadunia.app.engine.getStringList
import com.duadunia.app.engine.getTrainerBoostCost
import com.duadunia.app.engine.getVillageMerchantStock
import com.duadunia.app.engine.getWeatherMeta
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.fantasyHomeItems(
    uiState: GameUiState,
    engine: GameEngine,
    narrowLayout: Boolean,
    onBuyHome: (HomeTierId) -> Unit,
    onUpgradeRoom: (RoomId) -> Unit,
    onBuyFurniture: (String) -> Unit,
    onCustomizeHome: (String?, WallThemeId?, String?, Boolean) -> Unit,
    onPayHomeUpkeep: () -> Unit,
    onUpgradeHomeLuxury: () -> Unit
) {
    val player = uiState.player
    val home = engine.getHomeState(player)
    val currentTier = engine.getHomeTierDef(home.tier)
    val currentTierIdx = ExpansionCatalog.homeTiers.indexOfFirst { it.id == home.tier }
    val comfort = engine.getHomeComfortScore(player)
    val homeBonuses = engine.getHomeBonuses(player)
    val invCap = engine.getInventoryCapacity(player)
    val luxuryLv = player.homeLuxuryLevel.coerceIn(0, 10)
    val luxuryCost = engine.getHomeLuxuryCost(luxuryLv)
    val canUpgradeLuxury = currentTier != null && luxuryLv < 10 && player.money >= luxuryCost
    val activeTheme = home.wallTheme
    val activeAccent = Color(activeTheme.accentHex)
    val surfaceTint = Color(activeTheme.surfaceTintHex)
    val favDecor = home.favoriteDecorId?.let { fid -> ExpansionCatalog.homeFurniture.find { it.id == fid } }

    item(key = "home_summary") {
        var editingCustom by remember { mutableStateOf(false) }
        var nameDraft by remember(home.customName) { mutableStateOf(home.customName) }

        Surface(
            color = surfaceTint,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (home.upkeepUnpaid) DuaDuniaColors.Error.copy(alpha = 0.55f) else activeAccent.copy(alpha = 0.45f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Desa Fantasi • ${currentTier?.let { "${it.name} (${activeTheme.label})" } ?: "Belum Memiliki Rumah"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = activeAccent
                )
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = Icons.Default.Home, contentDescription = null, tint = activeAccent, modifier = Modifier.size(20.dp))
                    Text(
                        text = if (currentTier != null) home.customName else "Hunian Pengelana",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(
                    text = if (currentTier != null) {
                        "Skor Kenyamanan: ${comfort.rawScore} (+${comfort.bonusPct}% Bonus Permanen • Maks +${GameConfig.MAX_COMFORT_BONUS_PCT}%) • Kapasitas Tas: $invCap slot"
                    } else {
                        "Beli tempat tinggal di desa fantasi untuk membangun kamar pemulihan, kebun herba, dan gudang barang."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = DuaDuniaColors.TextSecondary
                )
                if (favDecor != null) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(14.dp))
                        Text(
                            text = "Dekorasi Favorit: ${favDecor.name}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.TextPrimary
                        )
                    }
                }
                if (currentTier != null) {
                    PressScaleButton(
                        onClick = {
                            nameDraft = home.customName
                            editingCustom = !editingCustom
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.Background,
                            contentColor = DuaDuniaColors.TextPrimary
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(imageVector = Icons.Default.Palette, contentDescription = null, tint = activeAccent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (editingCustom) "Tutup Ubah Tampilan" else "Ubah Nama & Tema Dinding")
                    }

                    Surface(
                        color = if (home.upkeepUnpaid) DuaDuniaColors.Error.copy(alpha = 0.14f) else DuaDuniaColors.Background.copy(alpha = 0.85f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (home.upkeepUnpaid) DuaDuniaColors.Error.copy(alpha = 0.45f) else DuaDuniaColors.BorderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(
                                    imageVector = if (home.upkeepUnpaid) Icons.Default.Warning else Icons.Default.Check,
                                    contentDescription = null,
                                    tint = if (home.upkeepUnpaid) DuaDuniaColors.Error else Color(0xFF4ADE80),
                                    modifier = Modifier.size(16.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = if (home.upkeepUnpaid) {
                                            "Tunggakan Perawatan Mingguan! Semua bonus ruangan & kenyamanan dinonaktifkan."
                                        } else {
                                            "Perawatan 7 Hari sekali: ${engine.formatCompactRupiah(currentTier.weeklyUpkeep)} (Hari ke-${home.upkeepPaidDay + GameConfig.HOME_UPKEEP_INTERVAL_DAYS})"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextPrimary
                                    )
                                    if (homeBonuses.active) {
                                        Text(
                                            text = "Bonus Aktif: +${homeBonuses.bedroomHpBonus} HP/+${homeBonuses.bedroomEnergyBonus} En Istirahat • +${homeBonuses.studyXpPct}% XP • +${homeBonuses.gardenHerbsDaily} Herba/hr • +${homeBonuses.comfortBonusPct}% Nyaman",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.TextSecondary
                                        )
                                    }
                                }
                            }
                            if (home.upkeepUnpaid) {
                                PressScaleButton(
                                    onClick = onPayHomeUpkeep,
                                    enabled = player.money >= currentTier.weeklyUpkeep,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                        contentColor = DuaDuniaColors.Background
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Lunasi Perawatan (${engine.formatCompactRupiah(currentTier.weeklyUpkeep)})")
                                }
                            }
                        }
                    }

                    Surface(
                        color = DuaDuniaColors.Background.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Tingkat Kemewahan Rumah: Lv $luxuryLv/10",
                                style = MaterialTheme.typography.labelLarge,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                            Text(
                                text = "Tiap tingkat menambah +8 Max Energi, +5% XP Belajar, +3 HP/+2 En istirahat, dan +4 Slot Gudang.",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                            PressScaleButton(
                                onClick = onUpgradeHomeLuxury,
                                enabled = canUpgradeLuxury,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                    contentColor = DuaDuniaColors.Background,
                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                    disabledContentColor = Color.Gray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (luxuryLv >= 10) "Kemewahan Maksimal" else "Tingkatkan (${engine.formatCompactRupiah(luxuryCost)})"
                                )
                            }
                        }
                    }

                    if (editingCustom) {
                        Surface(
                            color = DuaDuniaColors.Background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Nama Rumah", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = { if (it.length <= 28) nameDraft = it },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = DuaDuniaColors.TextPrimary,
                                        unfocusedTextColor = DuaDuniaColors.TextPrimary,
                                        focusedBorderColor = DuaDuniaColors.FantasyAccent,
                                        unfocusedBorderColor = DuaDuniaColors.BorderSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                PressScaleButton(
                                    onClick = {
                                        onCustomizeHome(nameDraft, null, null, false)
                                        editingCustom = false
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Nama Rumah")
                                }

                                Text("Tema Dinding", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                val chunkSize = if (narrowLayout) 1 else 2
                                WallThemeId.entries.chunked(chunkSize).forEach { pair ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        pair.forEach { theme ->
                                            val selected = home.wallTheme == theme
                                            PressScaleButton(
                                                onClick = { onCustomizeHome(null, theme, null, false) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(theme.surfaceTintHex),
                                                    contentColor = if (selected) Color.White else DuaDuniaColors.TextSecondary
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(10.dp)
                                                        .background(Color(theme.accentHex), RoundedCornerShape(2.dp))
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(theme.label, maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    item(key = "home_tiers_header") {
        Text("Tingkatan Hunian (Tenda hingga Puri)", style = MaterialTheme.typography.titleMedium)
    }

    itemsIndexed(ExpansionCatalog.homeTiers, key = { _, tier -> "home_tier_${tier.id.key}" }) { idx, tier ->
        val ownedOrHigher = currentTierIdx >= idx
        val isCurrent = home.tier == tier.id
        val meetsLevel = player.heroLevel >= tier.unlockLevel
        val canBuy = !ownedOrHigher && meetsLevel && player.money >= tier.price

        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (isCurrent) DuaDuniaColors.FantasyAccent.copy(alpha = 0.6f) else DuaDuniaColors.BorderSubtle
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (!meetsLevel) {
                            Icon(imageVector = Icons.Default.Lock, contentDescription = null, tint = DuaDuniaColors.TextSecondary, modifier = Modifier.size(16.dp))
                        }
                        Text(tier.name, style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = if (isCurrent) "Aktif" else "Lv ${tier.unlockLevel}+",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.FantasyAccent
                    )
                }
                Text(tier.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text(
                    text = "Maks Kamar Lv ${tier.maxRoomLevel} • ${tier.furnitureSlots} Slot Dekorasi • Perawatan ${engine.formatCompactRupiah(tier.weeklyUpkeep)}/7hr",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.TextPrimary
                )
                PressScaleButton(
                    onClick = { onBuyHome(tier.id) },
                    enabled = canBuy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.FantasyAccent,
                        contentColor = Color.White,
                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        when {
                            isCurrent -> "Hunian Saat Ini"
                            ownedOrHigher -> "Sudah Ditingkatkan"
                            !meetsLevel -> "Buka di Level ${tier.unlockLevel}"
                            else -> "Beli (${engine.formatCompactRupiah(tier.price)})"
                        }
                    )
                }
            }
        }
    }

    if (currentTier != null) {
        item(key = "home_rooms_header") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.Build, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                Text("Ruangan Rumah", style = MaterialTheme.typography.titleMedium)
            }
        }

        items(ExpansionCatalog.homeRooms, key = { "home_room_${it.id.key}" }) { room ->
            val curLv = home.rooms[room.id] ?: 0
            val maxAllowed = min(room.maxLevel, currentTier.maxRoomLevel)
            val isMaxed = curLv >= maxAllowed
            val cost = engine.getRoomUpgradeCost(room.id, curLv)
            val canUpgrade = !isMaxed && player.money >= cost

            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(room.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("Lv $curLv/${room.maxLevel}", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                    }
                    Text(room.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    Text(room.bonusPerLevelLabel, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                    PressScaleButton(
                        onClick = { onUpgradeRoom(room.id) },
                        enabled = canUpgrade,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.TextPrimary,
                            disabledContainerColor = DuaDuniaColors.Background,
                            disabledContentColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            when {
                                curLv >= room.maxLevel -> "Level Maksimal"
                                isMaxed -> "Tingkatkan Hunian (Batas Lv $maxAllowed)"
                                else -> "Bangun ke Lv ${curLv + 1} (${engine.formatCompactRupiah(cost)})"
                            }
                        )
                    }
                }
            }
        }

        item(key = "home_furniture_header") {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(imageVector = Icons.Default.Weekend, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(18.dp))
                    Text("Perabotan & Kenyamanan", style = MaterialTheme.typography.titleMedium)
                }
                Text(
                    text = "${home.placedFurnitureIds.size}/${currentTier.furnitureSlots} • +${comfort.bonusPct}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
            }
        }

        items(ExpansionCatalog.homeFurniture, key = { "home_furn_${it.id}" }) { furn ->
            val placed = home.placedFurnitureIds.contains(furn.id)
            val isFavorite = home.favoriteDecorId == furn.id
            val slotsFull = home.placedFurnitureIds.size >= currentTier.furnitureSlots
            val canBuy = !placed && !slotsFull && player.money >= furn.price

            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(
                    1.dp,
                    if (placed) DuaDuniaColors.FantasyAccent.copy(alpha = 0.45f) else DuaDuniaColors.BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(furn.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("+${furn.comfortPoints} Nyaman", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                    }
                    Text(furn.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    if (placed) {
                        PressScaleButton(
                            onClick = { onCustomizeHome(null, null, furn.id, true) },
                            enabled = !isFavorite,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.Background,
                                contentColor = DuaDuniaColors.TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (isFavorite) "Favorit Aktif" else "Jadikan Dekorasi Favorit")
                        }
                    } else {
                        PressScaleButton(
                            onClick = { onBuyFurniture(furn.id) },
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.SurfaceVariant,
                                contentColor = DuaDuniaColors.TextPrimary,
                                disabledContainerColor = DuaDuniaColors.Background,
                                disabledContentColor = Color.Gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (slotsFull) "Slot Dekorasi Penuh" else "Pasang (${engine.formatCompactRupiah(furn.price)})")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.fantasyBusinessItems(
    uiState: GameUiState,
    engine: GameEngine,
    narrowLayout: Boolean,
    editingBizId: BusinessId?,
    onSetEditingBizId: (BusinessId?) -> Unit,
    onBuildBusiness: (BusinessId) -> Unit,
    onUpgradeBusiness: (BusinessId) -> Unit,
    onUpgradeBusinessFranchise: () -> Unit,
    onHireManager: (BusinessId) -> Unit,
    onCustomizeBusiness: (BusinessId, String?, String?) -> Unit
) {
    val player = uiState.player
    val owned = engine.getOwnedBusinesses(player)
    val franchiseLv = player.businessFranchiseLevel.coerceIn(0, 10)
    val franchiseCost = engine.getBusinessFranchiseCost(franchiseLv)
    val canUpgradeFranchise = owned.isNotEmpty() && franchiseLv < 10 && player.money >= franchiseCost
    val rawNetDaily = owned.sumOf { engine.getBusinessDailyFinance(it, franchiseLv).net }
    val totalNetDaily = min(ScaleConfig.DAILY_PASSIVE_INCOME_CAP, rawNetDaily)

    item(key = "biz_summary") {
        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ekonomi Desa Fantasi • Maksimal ${GameConfig.MAX_BUSINESSES} Usaha • Batas ${engine.formatCompactRupiah(ScaleConfig.DAILY_PASSIVE_INCOME_CAP)}/hr",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(imageVector = Icons.Default.Business, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(20.dp))
                        Text("Usaha & Pendapatan Pasif", style = MaterialTheme.typography.titleMedium)
                    }
                    Text(
                        text = "+${engine.formatCompactRupiah(totalNetDaily)}/hr",
                        style = MaterialTheme.typography.titleMedium,
                        color = DuaDuniaColors.RealWorldAccent
                    )
                }
                Text(
                    text = "Bangun usaha di desa untuk pendapatan pasif tiap pergantian hari serta diskon tempa, ramuan, atau jual jarahan (${owned.size}/${GameConfig.MAX_BUSINESSES} aktif).",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DuaDuniaColors.TextSecondary
                )

                if (owned.isNotEmpty()) {
                    Surface(
                        color = DuaDuniaColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Jaringan Waralaba Desa: Lv $franchiseLv/10 (+${franchiseLv * 35}% Omzet)",
                                style = MaterialTheme.typography.labelLarge,
                                color = DuaDuniaColors.FantasyAccent
                            )
                            Text(
                                text = "Perluas cabang usaha untuk mendongkrak laba harian hingga batas maksimal ${engine.formatCompactRupiah(ScaleConfig.DAILY_PASSIVE_INCOME_CAP)}/hari.",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                            PressScaleButton(
                                onClick = onUpgradeBusinessFranchise,
                                enabled = canUpgradeFranchise,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.FantasyAccent,
                                    contentColor = Color.White,
                                    disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                    disabledContentColor = Color.Gray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    if (franchiseLv >= 10) "Waralaba Maksimal" else "Ekspansi (${engine.formatCompactRupiah(franchiseCost)})"
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    items(ExpansionCatalog.businesses, key = { "biz_${it.id.key}" }) { def ->
        val ownedBiz = owned.find { it.id == def.id }
        val canBuild = ownedBiz == null && owned.size < GameConfig.MAX_BUSINESSES && player.money >= def.buildCost
        val finance = ownedBiz?.let { engine.getBusinessDailyFinance(it, franchiseLv) }
        val upgradeCost = ownedBiz?.let { engine.getBusinessUpgradeCost(it) } ?: 0L
        val canUpgrade = ownedBiz != null && ownedBiz.level < GameConfig.MAX_BUSINESS_LEVEL && player.money >= upgradeCost
        val canHire = ownedBiz != null && !ownedBiz.hasManager && player.money >= def.managerCost
        val baseNet = def.baseDailyIncome - def.baseDailyUpkeep
        val paybackDays = ceil(def.buildCost.toDouble() / max(1L, baseNet)).toInt()
        val isEditing = editingBizId == def.id
        var nameDraft by remember(ownedBiz?.customName, isEditing) {
            mutableStateOf(ownedBiz?.customName ?: def.name)
        }

        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(
                1.dp,
                if (ownedBiz != null) DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f) else DuaDuniaColors.BorderSubtle
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(text = ownedBiz?.customName ?: def.name, style = MaterialTheme.typography.titleMedium)
                        if (ownedBiz != null) {
                            Text(
                                text = "Lv ${ownedBiz.level}/${GameConfig.MAX_BUSINESS_LEVEL}${if (ownedBiz.hasManager) " • Manajer Aktif (-25% biaya)" else ""}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (ownedBiz.hasManager) Color(0xFF4ADE80) else DuaDuniaColors.RealWorldAccent
                            )
                        }
                    }
                    if (ownedBiz != null) {
                        PressScaleButton(
                            onClick = {
                                nameDraft = ownedBiz.customName
                                onSetEditingBizId(if (isEditing) null else def.id)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.Background,
                                contentColor = DuaDuniaColors.TextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isEditing) "Tutup" else "Ubah", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }

                Text(def.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text(def.perkLabel, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)

                HorizontalDivider(color = DuaDuniaColors.BorderSubtle)

                if (ownedBiz == null) {
                    Text(
                        text = "Modal ${engine.formatCompactRupiah(def.buildCost)} • Bersih +${engine.formatCompactRupiah(baseNet)}/hr (Balik modal ±$paybackDays hari)",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF4ADE80)
                    )
                    PressScaleButton(
                        onClick = { onBuildBusiness(def.id) },
                        enabled = canBuild,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.RealWorldAccent,
                            contentColor = DuaDuniaColors.Background,
                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                            disabledContentColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (owned.size >= GameConfig.MAX_BUSINESSES) "Kuota Usaha Penuh" else "Bangun (${engine.formatCompactRupiah(def.buildCost)})"
                        )
                    }
                } else {
                    if (finance != null) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            Surface(color = DuaDuniaColors.Background, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Kotor", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary, maxLines = 1)
                                    Text(
                                        "+${engine.formatCompactRupiah(finance.gross)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(color = DuaDuniaColors.Background, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Biaya", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary, maxLines = 1)
                                    Text(
                                        "-${engine.formatCompactRupiah(finance.upkeep)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.Error,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(color = DuaDuniaColors.Background, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text("Bersih/hr", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary, maxLines = 1)
                                    Text(
                                        "+${engine.formatCompactRupiah(finance.net)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF4ADE80),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    if (isEditing) {
                        Surface(
                            color = DuaDuniaColors.Background,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Nama Usaha Kustom", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                OutlinedTextField(
                                    value = nameDraft,
                                    onValueChange = { if (it.length <= 28) nameDraft = it },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = DuaDuniaColors.TextPrimary,
                                        unfocusedTextColor = DuaDuniaColors.TextPrimary,
                                        focusedBorderColor = DuaDuniaColors.RealWorldAccent,
                                        unfocusedBorderColor = DuaDuniaColors.BorderSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                PressScaleButton(
                                    onClick = {
                                        onCustomizeBusiness(def.id, nameDraft, null)
                                        onSetEditingBizId(null)
                                    },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                        contentColor = DuaDuniaColors.Background
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Simpan Nama")
                                }

                                Text("Pilih Spesialisasi", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                def.specialties.forEach { spec ->
                                    val active = ownedBiz.specialtyId == spec.id
                                    PressScaleButton(
                                        onClick = { onCustomizeBusiness(def.id, null, spec.id) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (active) DuaDuniaColors.RealWorldAccent.copy(alpha = 0.18f) else DuaDuniaColors.Surface,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth()) {
                                            Text(
                                                text = if (active) "${spec.name} (Aktif)" else spec.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.TextPrimary
                                            )
                                            Text(spec.bonusText, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (narrowLayout) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            PressScaleButton(
                                onClick = { onUpgradeBusiness(def.id) },
                                enabled = canUpgrade,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.SurfaceVariant,
                                    contentColor = DuaDuniaColors.TextPrimary,
                                    disabledContainerColor = DuaDuniaColors.Background,
                                    disabledContentColor = Color.Gray
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (ownedBiz.level >= GameConfig.MAX_BUSINESS_LEVEL) {
                                        "Lv Maks"
                                    } else {
                                        "Lv ${ownedBiz.level + 1} (${engine.formatCompactRupiah(upgradeCost)})"
                                    },
                                    maxLines = 1,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (!ownedBiz.hasManager) {
                                PressScaleButton(
                                    onClick = { onHireManager(def.id) },
                                    enabled = canHire,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent.copy(alpha = 0.25f),
                                        contentColor = Color.White,
                                        disabledContainerColor = DuaDuniaColors.Background,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Manajer (${engine.formatCompactRupiah(def.managerCost)})", maxLines = 1, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    } else {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                            PressScaleButton(
                                onClick = { onUpgradeBusiness(def.id) },
                                enabled = canUpgrade,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.SurfaceVariant,
                                    contentColor = DuaDuniaColors.TextPrimary,
                                    disabledContainerColor = DuaDuniaColors.Background,
                                    disabledContentColor = Color.Gray
                                ),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (ownedBiz.level >= GameConfig.MAX_BUSINESS_LEVEL) {
                                        "Lv Maks"
                                    } else {
                                        "Lv ${ownedBiz.level + 1} (${engine.formatCompactRupiah(upgradeCost)})"
                                    },
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                            if (!ownedBiz.hasManager) {
                                PressScaleButton(
                                    onClick = { onHireManager(def.id) },
                                    enabled = canHire,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent.copy(alpha = 0.25f),
                                        contentColor = Color.White,
                                        disabledContainerColor = DuaDuniaColors.Background,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(imageVector = Icons.Default.AttachMoney, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        "Manajer (${engine.formatCompactRupiah(def.managerCost)})",
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
fun LazyListScope.fantasyVillageItems(
    uiState: GameUiState,
    engine: GameEngine,
    narrowLayout: Boolean,
    onToggleTimeOfDay: () -> Unit,
    onBuyCompanion: (String) -> Unit,
    onSetActiveCompanion: (String?) -> Unit,
    onUseHealer: () -> Unit,
    onUseTrainer: (String) -> Unit,
    onBuyMerchantItem: (String) -> Unit
) {
    val player = uiState.player
    val weather = engine.getWeatherMeta(player.weather)
    val activeCompanion = engine.getActiveCompanion(player)
    val ownedCompanions = engine.getStringList(player.ownedCompanionsJson)
    val maxHp = engine.getPlayerMaxHp(player, uiState.itemsById)
    val trainerCost = engine.getTrainerBoostCost(player.trainerBoostCount)
    val trainerMaxed = player.trainerBoostCount >= GameConfig.MAX_TRAINER_BOOSTS
    val merchantStock = engine.getVillageMerchantStock(player.day, uiState.itemsById)
    val isNight = TimeOfDay.fromKey(player.timeOfDay) == TimeOfDay.NIGHT

    val weatherIcon = when (weather.id) {
        WeatherType.RAIN -> Icons.Default.WaterDrop
        WeatherType.FOG -> Icons.Default.Cloud
        WeatherType.CLEAR -> Icons.Default.WbSunny
    }

    item(key = "village_weather") {
        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Kondisi Alam & Waktu Berburu", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(imageVector = weatherIcon, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(20.dp))
                    Text(
                        text = "${weather.label} • ${if (isNight) "Malam Hari" else "Siang Hari"}",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Text(weather.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text(
                    text = if (isNight) {
                        "Mode Malam aktif: Misi +6 lebih sulit, namun +25% XP & 1.5x peluang jarahan langka!"
                    } else {
                        "Mode Siang aktif: Tingkat bahaya normal tanpa penalti malam."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.TextPrimary
                )
                PressScaleButton(
                    onClick = onToggleTimeOfDay,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.SurfaceVariant,
                        contentColor = Color.White
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = if (isNight) Icons.Default.WbSunny else Icons.Default.NightsStay,
                        contentDescription = null,
                        tint = if (isNight) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isNight) "Ubah ke Siang Hari" else "Masuk Mode Malam (+25% XP)")
                }
            }
        }
    }

    item(key = "village_npc_header") {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Icon(imageVector = Icons.Default.Person, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(18.dp))
            Text("Layanan Warga Desa Fantasi", style = MaterialTheme.typography.titleMedium)
        }
    }

    item(key = "village_healer") {
        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = DuaDuniaColors.Error, modifier = Modifier.size(16.dp))
                        Text("Tabib Desa", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("HP ${player.hp}/$maxHp", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                }
                Text("Memulihkan seluruh HP pahlawan sekaligus menghapus status cedera tanpa menghabiskan energi.", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text("Biaya: ${engine.formatCompactRupiah(GameConfig.VILLAGE_HEALER_COST)}", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                PressScaleButton(
                    onClick = onUseHealer,
                    enabled = (player.hp < maxHp || player.mustRest) && player.money >= GameConfig.VILLAGE_HEALER_COST,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.FantasyAccent,
                        contentColor = Color.White,
                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (player.hp >= maxHp && !player.mustRest) "HP Sudah Penuh" else "Pulihkan Penuh (${engine.formatCompactRupiah(GameConfig.VILLAGE_HEALER_COST)})")
                }
            }
        }
    }

    item(key = "village_trainer") {
        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(imageVector = Icons.Default.FitnessCenter, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(16.dp))
                        Text("Pelatih Veteran", style = MaterialTheme.typography.titleMedium)
                    }
                    Text("${player.trainerBoostCount}/${GameConfig.MAX_TRAINER_BOOSTS} Latihan", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                }
                Text("Latihan tempur intensif untuk tambahan permanen +2 Serangan atau +2 Pertahanan.", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text(
                    text = if (trainerMaxed) "Batas latihan tercapai" else "Biaya berikut: ${engine.formatCompactRupiah(trainerCost)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    PressScaleButton(
                        onClick = { onUseTrainer("ATK") },
                        enabled = !trainerMaxed && player.money >= trainerCost,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+2 ATK")
                    }
                    PressScaleButton(
                        onClick = { onUseTrainer("DEF") },
                        enabled = !trainerMaxed && player.money >= trainerCost,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.TextPrimary
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("+2 DEF")
                    }
                }
            }
        }
    }

    item(key = "village_merchant_header") {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.ShoppingBag, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                Text("Pedagang Keliling Desa", style = MaterialTheme.typography.titleMedium)
            }
            Text("Diskon 10%", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
        }
    }

    if (merchantStock.isEmpty()) {
        item(key = "village_merchant_empty") {
            EmptyStateCard(
                icon = Icons.Default.ShoppingBag,
                title = "Pedagang Belum Datang",
                message = "Stok pedagang keliling akan tersedia di hari berikutnya."
            )
        }
    } else {
        items(merchantStock, key = { "vmerch_${it.item.id}" }) { entry ->
            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (narrowLayout) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(entry.item.name, style = MaterialTheme.typography.titleMedium)
                        Text(entry.item.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                        Text(engine.formatCompactRupiah(entry.price), style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                        PressScaleButton(
                            onClick = { onBuyMerchantItem(entry.item.id) },
                            enabled = player.money >= entry.price,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.RealWorldAccent,
                                contentColor = DuaDuniaColors.Background,
                                disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                disabledContentColor = Color.Gray
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Beli (${engine.formatCompactRupiah(entry.price)})")
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(entry.item.name, style = MaterialTheme.typography.titleMedium)
                            Text(entry.item.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text(engine.formatCompactRupiah(entry.price), style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                        }
                        PressScaleButton(
                            onClick = { onBuyMerchantItem(entry.item.id) },
                            enabled = player.money >= entry.price,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.RealWorldAccent,
                                contentColor = DuaDuniaColors.Background,
                                disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                disabledContentColor = Color.Gray
                            )
                        ) {
                            Text("Beli")
                        }
                    }
                }
            }
        }
    }

    item(key = "village_companions_header") {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.Pets, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(18.dp))
                Text("Rekan Pendamping (1 Aktif)", style = MaterialTheme.typography.titleMedium)
            }
            if (activeCompanion != null) {
                PressScaleButton(
                    onClick = { onSetActiveCompanion(null) },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.SurfaceVariant,
                        contentColor = DuaDuniaColors.TextSecondary
                    )
                ) {
                    Text("Istirahatkan", style = MaterialTheme.typography.labelSmall)
                }
            }
        }
    }

    items(ExpansionCatalog.companions, key = { "comp_${it.id}" }) { comp ->
        val owned = ownedCompanions.contains(comp.id)
        val active = player.activeCompanionId == comp.id
        val canBuy = !owned && player.money >= comp.price

        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, if (active) DuaDuniaColors.FantasyAccent.copy(alpha = 0.65f) else DuaDuniaColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(comp.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    if (active) {
                        Text("Aktif", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                    }
                }
                Text(comp.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text(comp.bonusLabel, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                if (owned) {
                    PressScaleButton(
                        onClick = { onSetActiveCompanion(comp.id) },
                        enabled = !active,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.FantasyAccent,
                            contentColor = Color.White,
                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                            disabledContentColor = DuaDuniaColors.FantasyAccent
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(if (active) "Menemani Saat Ini" else "Ajak Bertualang")
                    }
                } else {
                    PressScaleButton(
                        onClick = { onBuyCompanion(comp.id) },
                        enabled = canBuy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.SurfaceVariant,
                            contentColor = DuaDuniaColors.TextPrimary,
                            disabledContainerColor = DuaDuniaColors.Background,
                            disabledContentColor = Color.Gray
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Rekrut (${engine.formatCompactRupiah(comp.price)})")
                    }
                }
            }
        }
    }
}
