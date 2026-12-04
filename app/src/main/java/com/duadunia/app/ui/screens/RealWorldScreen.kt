package com.duadunia.app.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.ExpansionCatalog
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.ItemRarity
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.SkillId
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.getCareerRankMeta
import com.duadunia.app.config.getEnergyCrystalPrice
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getMaxTotalSkillLevel
import com.duadunia.app.config.getTierShopStock
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.PriceTrend
import com.duadunia.app.engine.getEffectiveBankInterestCap
import com.duadunia.app.engine.getFriendLastChatDayMap
import com.duadunia.app.engine.getFriendsMap
import com.duadunia.app.engine.getOwnedBusinessPerks
import com.duadunia.app.engine.getQuickTasks
import com.duadunia.app.engine.getSkillMilestoneBonuses
import com.duadunia.app.engine.resolveItemById
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.LoadingStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.components.ScreenTitleHeader
import com.duadunia.app.ui.components.SubTabChipRow
import com.duadunia.app.ui.components.SubTabOption
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.roundToLong

private enum class RealWorldSubTab(val label: String) {
    DAILY("Harian & Toko"),
    SOCIAL("Teman & Tugas"),
    SKILLS("Keahlian & Bengkel"),
    MARKET("Pasar & Jual Online")
}

@OptIn(ExperimentalLayoutApi::class)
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
    onSellLootOnline: (String, Boolean) -> Unit,
    onDepositBank: (Long) -> Unit,
    onWithdrawBank: (Long) -> Unit,
    onChatFriend: (FriendId) -> Unit,
    onClaimWeekend: (String) -> Unit,
    onClaimQuickTask: (String) -> Unit,
    onPromoteCareer: () -> Unit,
    onDonateCharity: (Long) -> Unit,
    selectedSubTabKey: String = "DAILY",
    onSelectSubTab: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 16.dp
) {
    val activeSubTab = RealWorldSubTab.entries.find { it.name == selectedSubTabKey } ?: RealWorldSubTab.DAILY
    var shopCategory by remember { mutableStateOf("tier") }
    var jobCategory by remember { mutableStateOf("Semua") }
    var bankInput by remember { mutableStateOf("25000") }
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val narrowLayout = config.screenWidthDp < 360 || fontScale > 1.15f
    val invMap = remember(uiState.inventory) { uiState.inventory.associate { it.itemId to it.quantity } }

    val sellablePairs = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = engine.resolveItemById(entry.itemId, uiState.itemsById)
            if (item != null && (item.type == "loot" || item.type == "material") && entry.quantity > 0) {
                item to entry.quantity
            } else null
        }
    }

    val tierShopItems = remember(uiState.player.heroLevel, uiState.player.day) {
        getTierShopStock(uiState.player.heroLevel, uiState.player.day)
    }

    val shopItems = remember(uiState.itemsById, tierShopItems, shopCategory) {
        if (shopCategory == "tier") {
            tierShopItems
        } else {
            uiState.itemsById.values.filter { item ->
                item.price > 0 && when (shopCategory) {
                    "consumable" -> item.type == "potion" || item.type == "scroll"
                    else -> item.type == shopCategory
                }
            }.sortedBy { it.price }
        }
    }

    val careerMeta = remember(uiState.player.careerRank) {
        getCareerRankMeta(uiState.player.careerRank, getMaxTotalSkillLevel())
    }
    val jobCategories = remember {
        listOf("Semua") + GameCatalog.jobs.map { it.category }.distinct()
    }
    val quickTasks = remember(uiState.player) {
        engine.getQuickTasks(uiState.player)
    }
    val hasClaimableTask = quickTasks.any { it.currentCount >= it.targetCount && !it.claimed }
    val hasWeekendAvailable = uiState.player.day % 7 == 0 && uiState.player.weekendActionClaimedDay != uiState.player.day

    val marketDeals = remember(uiState.player.day, uiState.itemsById) {
        engine.getDailyMarketDeals(uiState.player.day, uiState.itemsById)
    }
    val herbDiscountPct = remember(uiState.player.businessesJson) {
        engine.getOwnedBusinessPerks(uiState.player).potionScrollDiscountPct
    }

    val subTabOptions = remember(hasWeekendAvailable, hasClaimableTask) {
        RealWorldSubTab.entries.map { tab ->
            val hasBadge = when (tab) {
                RealWorldSubTab.DAILY -> hasWeekendAvailable
                RealWorldSubTab.SOCIAL -> hasClaimableTask
                else -> false
            }
            SubTabOption(
                key = tab.name,
                label = tab.label,
                hasBadge = hasBadge
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleHeader(
            title = "Dunia Nyata",
            subtitle = "Kehidupan Sehari-hari",
            accentColor = DuaDuniaColors.RealWorldAccent,
            trailingBadge = "Hari ke-${uiState.player.day}"
        )

        SubTabChipRow(
            options = subTabOptions,
            selectedKey = activeSubTab.name,
            accentColor = DuaDuniaColors.RealWorldAccent,
            selectedTextColor = DuaDuniaColors.Background,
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
                item { LoadingStateCard(message = "Memuat aktivitas Dunia Nyata...") }
                return@LazyColumn
            }

            // Header + Next Day + Streak
            item {
                Surface(
                    color = DuaDuniaColors.Surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(
                            text = "Cari uang, tingkatkan keahlian, dan persiapkan bekal pahlawanmu.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary
                        )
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
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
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

            when (activeSubTab) {
                RealWorldSubTab.DAILY -> {
                    // Weekend Bonus every 7 days
                    if (uiState.player.day % 7 == 0) {
                        item {
                            val claimedWeekend = uiState.player.weekendActionClaimedDay == uiState.player.day
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.5f)),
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
                                            Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(16.dp))
                                            Text("Bonus Akhir Pekan (Hari ke-${uiState.player.day})", style = MaterialTheme.typography.titleMedium)
                                        }
                                        if (claimedWeekend) {
                                            Text("Diambil", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4ADE80))
                                        }
                                    }
                                    Text(
                                        text = "Pilih satu kegiatan spesial akhir pekan gratis (setiap 7 hari)!",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                    if (narrowLayout) {
                                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                            PressScaleButton(
                                                onClick = { onClaimWeekend("REST_BONUS") },
                                                enabled = !claimedWeekend,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.Background,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Tidur Siang (+35 En, +30 HP)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                            }
                                            PressScaleButton(
                                                onClick = { onClaimWeekend("MARKET_FESTIVAL") },
                                                enabled = !claimedWeekend,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.Background,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text("Bazar (+Rp 35rb, +15 XP)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center)
                                            }
                                        }
                                    } else {
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            PressScaleButton(
                                                onClick = { onClaimWeekend("REST_BONUS") },
                                                enabled = !claimedWeekend,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.Background,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Tidur Siang (+35 En, +30 HP)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
                                            }
                                            PressScaleButton(
                                                onClick = { onClaimWeekend("MARKET_FESTIVAL") },
                                                enabled = !claimedWeekend,
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.Background,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Bazar (+Rp 35rb, +15 XP)", style = MaterialTheme.typography.labelSmall, textAlign = TextAlign.Center, maxLines = 2)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Bank Kota
                    item {
                        val bankCap = engine.getEffectiveBankInterestCap(uiState.player)
                        val estInterest = min(bankCap, (uiState.player.bankBalance * GameConfig.BANK_DAILY_INTEREST_RATE).roundToLong())
                        val parsedAmount = max(0L, bankInput.filter { it.isDigit() }.toLongOrNull() ?: 0L)
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(imageVector = Icons.Default.AccountBalance, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                                        Text("Bank Kota", style = MaterialTheme.typography.titleMedium)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = engine.formatCompactRupiah(uiState.player.bankBalance),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = DuaDuniaColors.RealWorldAccent
                                        )
                                        Text(
                                            text = "Bunga besok: +${engine.formatCompactRupiah(estInterest)}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFF4ADE80)
                                        )
                                    }
                                }
                                Text(
                                    text = "Simpan uang dan raih bunga ${(GameConfig.BANK_DAILY_INTEREST_RATE * 100).roundToInt()}%/hari (maks ${engine.formatCompactRupiah(bankCap)}/hari).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                OutlinedTextField(
                                    value = bankInput,
                                    onValueChange = { next -> bankInput = next.filter { it.isDigit() }.take(14) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    label = { Text("Nominal (Rp)") },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedTextColor = DuaDuniaColors.TextPrimary,
                                        unfocusedTextColor = DuaDuniaColors.TextPrimary,
                                        focusedBorderColor = DuaDuniaColors.RealWorldAccent,
                                        unfocusedBorderColor = DuaDuniaColors.BorderSubtle
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listOf(25_000L, 100_000L, 1_000_000L)) { preset ->
                                        PressScaleButton(
                                            onClick = { bankInput = preset.toString() },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.Background,
                                                contentColor = DuaDuniaColors.TextSecondary
                                            )
                                        ) {
                                            Text(engine.formatCompactRupiah(preset), style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                        }
                                    }
                                    if (uiState.player.money > 0L) {
                                        item {
                                            PressScaleButton(
                                                onClick = { bankInput = uiState.player.money.toString() },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.Background,
                                                    contentColor = DuaDuniaColors.RealWorldAccent
                                                )
                                            ) {
                                                Text("Semua", style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                    PressScaleButton(
                                        onClick = { onDepositBank(parsedAmount) },
                                        enabled = parsedAmount > 0 && uiState.player.money >= parsedAmount,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.RealWorldAccent,
                                            contentColor = DuaDuniaColors.Background
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Setor")
                                    }
                                    PressScaleButton(
                                        onClick = { onWithdrawBank(parsedAmount) },
                                        enabled = parsedAmount > 0 && uiState.player.bankBalance >= parsedAmount,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.SurfaceVariant,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Tarik")
                                    }
                                }
                            }
                        }
                    }

                    // Career Rank 1-50
                    item {
                        val rank = uiState.player.careerRank.coerceIn(1, ScaleConfig.MAX_CAREER_RANK)
                        val daysWorked = uiState.player.daysWorkedTotal
                        val skillSum = GameCatalog.skills.sumOf { engine.getSkillLevel(uiState.player, it.id) }
                        val heroTier = getHeroTier(uiState.player.heroLevel)
                        val totalEarned = uiState.player.totalMoneyEarned
                        val isMaxCareer = rank >= ScaleConfig.MAX_CAREER_RANK
                        val hasHighRankReqs = !isMaxCareer && (
                            careerMeta.minHeroTierForNext > 1 ||
                                careerMeta.minTotalMoneyEarnedForNext > 0L ||
                                careerMeta.minDaysPlayedForNext > 0
                            )
                        val canPromote = !isMaxCareer &&
                            daysWorked >= careerMeta.daysNeededForNext &&
                            skillSum >= careerMeta.skillSumNeededForNext &&
                            heroTier >= careerMeta.minHeroTierForNext &&
                            totalEarned >= careerMeta.minTotalMoneyEarnedForNext &&
                            uiState.player.day >= careerMeta.minDaysPlayedForNext
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(
                                    text = "Jenjang Karier Dunia Nyata (Peringkat 1–${ScaleConfig.MAX_CAREER_RANK})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Work, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                                    Text(careerMeta.title, style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "Pengali Gaji Aktif: ×${String.format(java.util.Locale.US, "%.2f", careerMeta.payMultiplier)} • " +
                                        if (isMaxCareer) "Peringkat karier tertinggi tercapai!"
                                        else "Syarat Promosi: Kerja $daysWorked/${careerMeta.daysNeededForNext}× • Total Keahlian $skillSum/${careerMeta.skillSumNeededForNext}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                if (hasHighRankReqs) {
                                    val parts = buildList {
                                        if (careerMeta.minHeroTierForNext > 1) {
                                            add("Tier Pahlawan $heroTier/${careerMeta.minHeroTierForNext}")
                                        }
                                        if (careerMeta.minTotalMoneyEarnedForNext > 0L) {
                                            add("Penghasilan ${engine.formatCompactRupiah(totalEarned)}/${engine.formatCompactRupiah(careerMeta.minTotalMoneyEarnedForNext)}")
                                        }
                                        if (careerMeta.minDaysPlayedForNext > 0) {
                                            add("Hari Bermain ${uiState.player.day}/${careerMeta.minDaysPlayedForNext}")
                                        }
                                    }
                                    Text(
                                        text = parts.joinToString(" • "),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                }
                                PressScaleButton(
                                    onClick = onPromoteCareer,
                                    enabled = canPromote,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                        contentColor = DuaDuniaColors.Background,
                                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isMaxCareer) "Peringkat Puncak" else "Promosi ke Peringkat ${rank + 1}")
                                }
                            }
                        }
                    }

                    // Jobs
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Text(
                                text = "Pekerjaan Harian",
                                style = MaterialTheme.typography.titleMedium
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(jobCategories) { cat ->
                                    val active = jobCategory == cat
                                    PressScaleButton(
                                        onClick = { jobCategory = cat },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (active) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Surface,
                                            contentColor = if (active) DuaDuniaColors.Background else DuaDuniaColors.TextSecondary
                                        )
                                    ) {
                                        Text(cat, style = MaterialTheme.typography.labelSmall, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    val filteredJobs = GameCatalog.jobs.filter { jobCategory == "Semua" || it.category == jobCategory }
                    if (filteredJobs.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Work,
                                title = "Tidak Ada Pekerjaan",
                                message = "Belum ada pekerjaan di kategori $jobCategory."
                            )
                        }
                    } else {
                        items(filteredJobs, key = { it.id }) { job ->
                            val meetsDay = uiState.player.day >= job.unlockDay
                            val meetsCareer = uiState.player.careerRank >= job.minCareerRank
                            val reqSkillId = job.requiredSkillId
                            val reqSkillLv = job.requiredSkillLevel
                            val meetsSkill = reqSkillId == null || reqSkillLv == null || engine.getSkillLevel(uiState.player, reqSkillId) >= reqSkillLv
                            val isUnlocked = meetsDay && meetsSkill && meetsCareer
                            val canAffordEnergy = uiState.player.energy >= job.energyCost
                            val enabled = isUnlocked && canAffordEnergy
                            val reqSkillName = reqSkillId?.let { sid -> GameCatalog.skills.find { it.id == sid }?.name } ?: ""
                            val actualPay = (job.pay * careerMeta.payMultiplier).roundToLong()
                            val ctaText = when {
                                !meetsDay -> "Hari ${job.unlockDay}"
                                !meetsCareer -> "Karier ${job.minCareerRank}"
                                !meetsSkill && reqSkillLv != null -> "$reqSkillName Lv $reqSkillLv"
                                canAffordEnergy -> "Kerjakan"
                                else -> "Kurang"
                            }
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (narrowLayout) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(text = job.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                            if (!isUnlocked) {
                                                Icon(imageVector = Icons.Default.Lock, contentDescription = "Terkunci", tint = DuaDuniaColors.TextSecondary, modifier = Modifier.size(16.dp))
                                            }
                                        }
                                        Text(text = "${job.category} • ${job.subtitle}", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                        Text(
                                            text = "+${engine.formatCompactRupiah(actualPay)} • -${job.energyCost} Energi",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.RealWorldAccent
                                        )
                                        PressScaleButton(
                                            onClick = { onJob(job.id) },
                                            enabled = enabled,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.SurfaceVariant,
                                                contentColor = DuaDuniaColors.TextPrimary
                                            ),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(ctaText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                Text(text = job.name, style = MaterialTheme.typography.titleMedium)
                                                if (!isUnlocked) {
                                                    Icon(imageVector = Icons.Default.Lock, contentDescription = "Terkunci", tint = DuaDuniaColors.TextSecondary, modifier = Modifier.size(16.dp))
                                                }
                                            }
                                            Text(text = "${job.category} • ${job.subtitle}", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                            Text(
                                                text = "+${engine.formatCompactRupiah(actualPay)} • -${job.energyCost} Energi",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DuaDuniaColors.RealWorldAccent
                                            )
                                        }
                                        PressScaleButton(
                                            onClick = { onJob(job.id) },
                                            enabled = enabled,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.SurfaceVariant,
                                                contentColor = DuaDuniaColors.TextPrimary
                                            )
                                        ) {
                                            Text(ctaText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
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
                        val meetsLevel = uiState.player.heroLevel >= action.minLevel
                        val canAfford = uiState.player.money >= action.moneyCost
                        val enabled = meetsLevel && canAfford
                        val costLabel = if (action.moneyCost > 0) engine.formatCompactRupiah(action.moneyCost) else "Gratis"
                        val ctaText = when {
                            !meetsLevel -> "Lv ${action.minLevel}"
                            action.kind == "FOOD" || action.id == "EAT" -> "Makan"
                            else -> "Istirahat"
                        }
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (narrowLayout) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(text = action.name, style = MaterialTheme.typography.titleMedium)
                                        if (action.minLevel > 1) {
                                            Text(
                                                text = "Lv ${action.minLevel}+",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (meetsLevel) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error
                                            )
                                        }
                                    }
                                    Text(text = action.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    Text(text = "+${action.energyRestore} Energi • +${action.hpRestore} HP • $costLabel", style = MaterialTheme.typography.labelSmall)
                                    PressScaleButton(
                                        onClick = { onRecovery(action.id) },
                                        enabled = enabled,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.SurfaceVariant,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(ctaText)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            Text(text = action.name, style = MaterialTheme.typography.titleMedium)
                                            if (action.minLevel > 1) {
                                                Text(
                                                    text = "Lv ${action.minLevel}+",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (meetsLevel) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error
                                                )
                                            }
                                        }
                                        Text(text = action.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                        Text(text = "+${action.energyRestore} Energi • +${action.hpRestore} HP • $costLabel", style = MaterialTheme.typography.labelSmall)
                                    }
                                    PressScaleButton(
                                        onClick = { onRecovery(action.id) },
                                        enabled = enabled,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.SurfaceVariant,
                                            contentColor = DuaDuniaColors.TextPrimary
                                        )
                                    ) {
                                        Text(ctaText)
                                    }
                                }
                            }
                        }
                    }

                    // Sell Loot (Standard)
                    item {
                        val negPct = engine.getNegotiationBonusPct(uiState.player)
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                                if (narrowLayout) {
                                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(text = "${item.name} (×${formatCompactNumber(qty)})", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "Nilai jual: ${engine.formatCompactRupiah(sellUnit)} / buah",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.RealWorldAccent
                                        )
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                            PressScaleButton(
                                                onClick = { onSellItem(item.id, false) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.SurfaceVariant,
                                                    contentColor = DuaDuniaColors.TextPrimary
                                                ),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text("Jual 1")
                                            }
                                            if (qty > 1) {
                                                PressScaleButton(
                                                    onClick = { onSellItem(item.id, true) },
                                                    colors = ButtonDefaults.buttonColors(
                                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                                        contentColor = DuaDuniaColors.Background
                                                    ),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Text("Semua")
                                                }
                                            }
                                        }
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.padding(16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            Text(text = "${item.name} (×${formatCompactNumber(qty)})", style = MaterialTheme.typography.titleMedium)
                                            Text(
                                                text = "Nilai jual: ${engine.formatCompactRupiah(sellUnit)} / buah",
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
                    }

                    // Shop
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = "Toko Dunia Nyata & Bekal", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                Text(
                                    text = "Jual kembali 50%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                            }
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                val tabs = listOf(
                                    "tier" to "Stok Tier ${getHeroTier(uiState.player.heroLevel)}",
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
                                        )
                                    ) {
                                        Text(label, maxLines = 1)
                                    }
                                }
                            }
                        }
                    }

                    if (shopItems.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.ShoppingBag,
                                title = "Stok Toko Kosong",
                                message = "Belum ada barang tersedia di kategori ini untuk Tier saat ini."
                            )
                        }
                    } else {
                        items(shopItems, key = { it.id }) { item ->
                            val crystalTier = item.crystalTier
                            val baseItemPrice = if (item.effectType == "ENERGY_CRYSTAL" && crystalTier != null) {
                                getEnergyCrystalPrice(crystalTier, uiState.player.totalEnergyCrystalsUsed)
                            } else {
                                item.price
                            }
                            val effectivePrice = if (herbDiscountPct > 0 && (item.type == "potion" || item.type == "scroll") && item.effectType != "ENERGY_CRYSTAL") {
                                max(1_000L, ((baseItemPrice * (100 - herbDiscountPct) / 100.0) / 500.0).roundToLong() * 500L)
                            } else baseItemPrice
                            ShopItemRow(
                                item = item,
                                effectivePrice = effectivePrice,
                                heroLevel = uiState.player.heroLevel,
                                ownedQty = invMap[item.id] ?: 0,
                                canAfford = uiState.player.money >= effectivePrice,
                                narrowLayout = narrowLayout,
                                engine = engine,
                                onBuy = { onBuyItem(item.id) }
                            )
                        }
                    }
                }

                RealWorldSubTab.SOCIAL -> {
                    val friendsMap = engine.getFriendsMap(uiState.player)
                    val lastChatMap = engine.getFriendLastChatDayMap(uiState.player)

                    // Charity Donation (+25% XP max)
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Favorite, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                                    Text("Donasi Sosial & Reputasi (+25% XP Maks)", style = MaterialTheme.typography.titleMedium)
                                }
                                Text(
                                    text = "Setiap Rp 50.000 donasi memberi +1% XP Misi permanen (Total: ${engine.formatCompactRupiah(uiState.player.charityDonatedTotal)} • Bonus +${uiState.player.charityRepBonusPct}% XP).",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(50_000L, 250_000L, 1_000_000L).forEach { amt ->
                                        PressScaleButton(
                                            onClick = { onDonateCharity(amt) },
                                            enabled = uiState.player.money >= amt,
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.RealWorldAccent,
                                                contentColor = DuaDuniaColors.Background,
                                                disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                                disabledContentColor = Color.Gray
                                            )
                                        ) {
                                            Text("Donasi ${engine.formatCompactRupiah(amt)}", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Text(
                            text = "3 Tugas Cepat Harian (Hari ke-${uiState.player.day})",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }

                    if (quickTasks.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.CheckCircle,
                                title = "Belum Ada Tugas Harian",
                                message = "Tugas cepat akan diperbarui saat hari berganti."
                            )
                        }
                    } else {
                        items(quickTasks, key = { it.id }) { task ->
                            val done = task.currentCount >= task.targetCount
                            val canClaim = done && !task.claimed
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (task.claimed) Color(0xFF4ADE80).copy(alpha = 0.35f) else DuaDuniaColors.BorderSubtle
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(task.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                        Text("${task.currentCount}/${task.targetCount}", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                                    }
                                    Text(task.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    Text(
                                        text = "+${engine.formatCompactRupiah(task.rewardMoney)} • +${task.rewardEnergy} Energi • +${formatCompactNumber(task.rewardSkillXp)} XP",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                    PressScaleButton(
                                        onClick = { onClaimQuickTask(task.id) },
                                        enabled = canClaim,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.RealWorldAccent,
                                            contentColor = DuaDuniaColors.Background,
                                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                            disabledContentColor = Color.Gray
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (task.claimed) {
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

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Group, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                                Text("Teman Kota & Jejaring", style = MaterialTheme.typography.titleMedium)
                            }
                            Text("Perk Lv ${GameConfig.FRIEND_PERK_LEVEL}+", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                        }
                    }

                    items(ExpansionCatalog.friends, key = { it.id.key }) { friend ->
                        val lv = friendsMap[friend.id] ?: 0
                        val chattedToday = lastChatMap[friend.id] == uiState.player.day
                        val perkUnlocked = lv >= GameConfig.FRIEND_PERK_LEVEL
                        val canChat = !chattedToday && uiState.player.energy >= friend.chatEnergyCost
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (perkUnlocked) DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f) else DuaDuniaColors.BorderSubtle
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(friend.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text(
                                        text = "Lv $lv/${GameConfig.MAX_FRIENDSHIP_LEVEL}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Text(friend.role, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(
                                    text = "Perk Lv ${GameConfig.FRIEND_PERK_LEVEL}+: ${friend.perkSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (perkUnlocked) Color(0xFF4ADE80) else DuaDuniaColors.FantasyAccent
                                )
                                PressScaleButton(
                                    onClick = { onChatFriend(friend.id) },
                                    enabled = canChat,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.SurfaceVariant,
                                        contentColor = DuaDuniaColors.TextPrimary,
                                        disabledContainerColor = DuaDuniaColors.Background,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Default.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (chattedToday) "Sudah Ngobrol Hari Ini" else "Ngobrol (-${friend.chatEnergyCost} Energi)")
                                }
                            }
                        }
                    }
                }

                RealWorldSubTab.SKILLS -> {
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
                                    Text(text = skill.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                                    Text(
                                        text = "Lv $lv/${skill.maxLevel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Text(text = skill.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(text = skill.benefitLabel, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                if (skill.perksLabel.isNotBlank()) {
                                    Text(text = "Perk: ${skill.perksLabel}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4ADE80))
                                }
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
                                    text = if (isMax) "Level Maksimal Tercapai" else "XP Keahlian: ${formatCompactNumber(xp)}/${formatCompactNumber(needed)}",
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
                        val milestones = engine.getSkillMilestoneBonuses(uiState.player)
                        val durText = if (milestones.cookingDurationQuests > 1) "${milestones.cookingDurationQuests} misi" else "1 misi"
                        val dynamicBenefit = when (act.id) {
                            "act_cook_focus" -> {
                                val bonus = engine.getMealFocusWinBonusPct(engine.getSkillLevel(uiState.player, SkillId.COOKING)) + milestones.cookingExtraWinPct
                                "+$bonus% Menang ($durText) • +${act.skillXpReward} XP Memasak"
                            }
                            "act_cook_hearty" -> {
                                val hp = engine.getMealVitalityHpBuff(engine.getSkillLevel(uiState.player, SkillId.COOKING)) + milestones.cookingExtraHpBuff
                                "Serap $hp Luka ($durText) • +${act.skillXpReward} XP Memasak"
                            }
                            else -> act.benefitPreview
                        }
                        val costText = buildList {
                            add("-${act.energyCost} Energi")
                            if (act.moneyCost > 0) add(engine.formatCompactRupiah(act.moneyCost)) else add("Gratis")
                        }.joinToString(" • ")

                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (narrowLayout) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(text = act.name, style = MaterialTheme.typography.titleMedium)
                                    Text(text = act.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                    Text(text = act.supportsText, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                    Text(text = "$costText • $dynamicBenefit", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                                    PressScaleButton(
                                        onClick = { onPerformActivity(act.id) },
                                        enabled = canRun,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.RealWorldAccent,
                                            contentColor = DuaDuniaColors.Background,
                                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                            disabledContentColor = Color.Gray
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Lakukan")
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(text = act.name, style = MaterialTheme.typography.titleMedium)
                                        Text(text = act.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                        Text(text = act.supportsText, style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                        Text(text = "$costText • $dynamicBenefit", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                                    }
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
                    }

                    // Workshop Gear Upgrade (+1 to +15)
                    item {
                        Text(
                            text = "Bengkel Tempa Gear (+1 s/d +${GameConfig.MAX_GEAR_UPGRADE_EXPANDED})",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(listOf("weapon", "armor"), key = { it }) { slot ->
                        val equippedId = if (slot == "weapon") uiState.player.weaponId else uiState.player.armorId
                        val equippedItem = equippedId?.let { engine.resolveItemById(it, uiState.itemsById) }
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
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                        text = "Tingkat tempa maksimal (+${GameConfig.MAX_GEAR_UPGRADE_EXPANDED}) tercapai!",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                } else {
                                    val ingText = spec.ingredients.joinToString(", ") { ing ->
                                        val have = invMap[ing.itemId] ?: 0
                                        val name = engine.resolveItemById(ing.itemId, uiState.itemsById)?.name ?: ing.itemId
                                        "${ing.quantity}x $name (punya $have)"
                                    }
                                    val riskText = if (spec.failureRiskPct > 0) " • Risiko gagal ${spec.failureRiskPct}%" else ""
                                    Text(
                                        text = "Tempa ke +${spec.nextTier} (+${formatCompactNumber(spec.powerGain)} kekuatan$riskText)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                    Text(
                                        text = "Biaya: ${engine.formatCompactRupiah(spec.moneyCost)} • -${spec.energyCost} Energi • $ingText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                    PressScaleButton(
                                        onClick = { onUpgradeGear(slot) },
                                        enabled = canUpgrade,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.FantasyAccent,
                                            contentColor = Color.White,
                                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                            disabledContentColor = Color.Gray
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text("Tempa ke +${spec.nextTier}")
                                    }
                                }
                            }
                        }
                    }

                    // Workshop Crafting Recipes
                    item {
                        val craftingLv = engine.getSkillLevel(uiState.player, SkillId.CRAFTING)
                        FlowRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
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
                            val name = engine.resolveItemById(ing.itemId, uiState.itemsById)?.name ?: ing.itemId
                            "${ing.quantity}x $name (punya $have)"
                        }

                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = recipe.name, style = MaterialTheme.typography.titleMedium)
                                Text(text = recipe.subtitle, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                                Text(
                                    text = "Bahan: $ingText • Biaya ${engine.formatCompactRupiah(recipe.moneyCost)} • -${recipe.energyCost} Energi",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                                PressScaleButton(
                                    onClick = { onCraftRecipe(recipe.id) },
                                    enabled = canCraft,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                        contentColor = DuaDuniaColors.Background,
                                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                        disabledContentColor = Color.Gray
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(if (!meetsLv) "Butuh Kerajinan Lv ${recipe.minCraftingLevel}" else "Racik Ramuan")
                                }
                            }
                        }
                    }
                }

                RealWorldSubTab.MARKET -> {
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

                    if (marketDeals.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.Storefront,
                                title = "Pasar Diskon Belum Tersedia",
                                message = "Nantikan stok promo berikutnya esok hari."
                            )
                        }
                    } else {
                        items(marketDeals, key = { it.item.id }) { deal ->
                            val effectivePrice = engine.getEffectiveMarketDealPrice(deal, uiState.player)
                            val meetsLevel = uiState.player.heroLevel >= deal.item.requiredLevel
                            val canBuy = meetsLevel && uiState.player.money >= effectivePrice
                            val rarity = ItemRarity.fromKey(deal.item.rarity)
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, Color(rarity.borderHex)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(text = deal.item.name, style = MaterialTheme.typography.titleMedium)
                                        Text(text = rarity.label, style = MaterialTheme.typography.labelSmall, color = Color(rarity.colorHex))
                                        Text(text = "-${deal.discountPct}%", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                                    }
                                    Text(text = engine.getItemEffectPreview(deal.item), style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.FantasyAccent)
                                    Text(
                                        text = "Promo: ${engine.formatCompactRupiah(effectivePrice)} (normal ${engine.formatCompactRupiah(deal.item.price)})",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                    PressScaleButton(
                                        onClick = { onBuyMarketDeal(deal.item.id) },
                                        enabled = canBuy,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.RealWorldAccent,
                                            contentColor = DuaDuniaColors.Background,
                                            disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                                            disabledContentColor = Color.Gray
                                        ),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(if (!meetsLevel) "Butuh Lv ${deal.item.requiredLevel}" else "Beli Promo")
                                    }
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
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(text = "${item.name} (×${formatCompactNumber(qty)})", style = MaterialTheme.typography.titleMedium)
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        if (info.trend == PriceTrend.UP) {
                                            Icon(imageVector = Icons.Default.TrendingUp, contentDescription = null, tint = trendColor, modifier = Modifier.size(14.dp))
                                        } else if (info.trend == PriceTrend.DOWN) {
                                            Icon(imageVector = Icons.Default.TrendingDown, contentDescription = null, tint = trendColor, modifier = Modifier.size(14.dp))
                                        }
                                        Text(text = trendText, style = MaterialTheme.typography.labelSmall, color = trendColor)
                                    }
                                    Text(
                                        text = "Harga hari ini: ${engine.formatCompactRupiah(info.unitPrice)} / buah",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                        PressScaleButton(
                                            onClick = { onSellLootOnline(item.id, false) },
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.SurfaceVariant,
                                                contentColor = DuaDuniaColors.TextPrimary
                                            ),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text("Jual 1")
                                        }
                                        if (qty > 1) {
                                            PressScaleButton(
                                                onClick = { onSellLootOnline(item.id, true) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = DuaDuniaColors.RealWorldAccent,
                                                    contentColor = DuaDuniaColors.Background
                                                ),
                                                modifier = Modifier.weight(1f)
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

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShopItemRow(
    item: ItemEntity,
    effectivePrice: Long,
    heroLevel: Int,
    ownedQty: Int,
    canAfford: Boolean,
    narrowLayout: Boolean,
    engine: GameEngine,
    onBuy: () -> Unit
) {
    val meetsLevel = heroLevel >= item.requiredLevel
    val canBuy = canAfford && meetsLevel
    val statText = engine.getItemEffectPreview(item)
    val rarity = ItemRarity.fromKey(item.rarity)
    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(rarity.borderHex)),
        modifier = Modifier.fillMaxWidth()
    ) {
        if (narrowLayout) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = if (ownedQty > 0) "${item.name} (×${formatCompactNumber(ownedQty)})" else item.name,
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
                    text = "$statText • ${engine.formatCompactRupiah(effectivePrice)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.RealWorldAccent
                )
                PressScaleButton(
                    onClick = onBuy,
                    enabled = canBuy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.RealWorldAccent,
                        contentColor = DuaDuniaColors.Background,
                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (!meetsLevel) "Butuh Lv ${item.requiredLevel}" else "Beli (${engine.formatCompactRupiah(effectivePrice)})")
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = if (ownedQty > 0) "${item.name} (×${formatCompactNumber(ownedQty)})" else item.name,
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
                        text = "$statText • ${engine.formatCompactRupiah(effectivePrice)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.RealWorldAccent
                    )
                }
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
}
