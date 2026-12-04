package com.duadunia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GoalType
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getLastDailyIncomeSummary
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.LoadingStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.components.ScreenTitleHeader
import com.duadunia.app.ui.components.SubTabChipRow
import com.duadunia.app.ui.components.SubTabOption
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.min
import kotlin.math.roundToInt

private enum class LogSectionTab {
    LOG, GOALS
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LogScreen(
    uiState: GameUiState,
    engine: GameEngine,
    versionTapCount: Int,
    onVersionTap: () -> Unit,
    onRequestNewGame: () -> Unit,
    onBack: () -> Unit = {},
    selectedSubTabKey: String = "LOG",
    onSelectSubTab: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 16.dp
) {
    val timeFormat = remember { SimpleDateFormat("HH:mm", Locale("id", "ID")) }
    val activeSection = LogSectionTab.entries.find { it.name == selectedSubTabKey } ?: LogSectionTab.LOG
    val invMap = remember(uiState.inventory) { uiState.inventory.associate { it.itemId to it.quantity } }
    val activeGoal = GameCatalog.goals.getOrNull(uiState.player.activeGoalIndex)
    val dailyIncome = remember(uiState.player.lastDailyIncomeJson) {
        engine.getLastDailyIncomeSummary(uiState.player)
    }
    val completedGoalsCount = min(uiState.player.activeGoalIndex, GameCatalog.goals.size)
    val subTabOptions = remember(completedGoalsCount, uiState.badges.log) {
        listOf(
            SubTabOption(key = LogSectionTab.LOG.name, label = "Catatan"),
            SubTabOption(
                key = LogSectionTab.GOALS.name,
                label = "Tujuan ($completedGoalsCount/${GameCatalog.goals.size})",
                hasBadge = uiState.badges.log
            )
        )
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleHeader(
            title = "Catatan & Tujuan",
            subtitle = "Jurnal Perjalanan & Pencapaian",
            accentColor = DuaDuniaColors.FantasyAccent,
            trailingBadge = "$completedGoalsCount/${GameCatalog.goals.size}",
            onBackClick = onBack
        )

        SubTabChipRow(
            options = subTabOptions,
            selectedKey = activeSection.name,
            accentColor = if (activeSection == LogSectionTab.GOALS) {
                DuaDuniaColors.RealWorldAccent
            } else {
                DuaDuniaColors.FantasyAccent
            },
            selectedTextColor = if (activeSection == LogSectionTab.GOALS) {
                DuaDuniaColors.Background
            } else {
                Color.White
            },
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
                item { LoadingStateCard(message = "Memuat jurnal & tujuan...") }
                return@LazyColumn
            }

            item {
                PressScaleButton(
                    onClick = onRequestNewGame,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = DuaDuniaColors.SurfaceVariant,
                        contentColor = DuaDuniaColors.TextPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Mulai Permainan Baru")
                }
            }

            if (activeSection == LogSectionTab.GOALS) {
                item {
                    if (activeGoal != null) {
                        val progress = engine.getGoalProgress(activeGoal, uiState.player, invMap, uiState.itemsById)
                        val pct = ((progress.current.toFloat() / progress.target) * 100).roundToInt().coerceIn(0, 100)
                        val progressLabel = if (activeGoal.type == GoalType.SAVE_MONEY) {
                            "${engine.formatCompactRupiah(progress.current)} / ${engine.formatCompactRupiah(progress.target)}"
                        } else {
                            "${formatCompactNumber(progress.current)} / ${formatCompactNumber(progress.target)}"
                        }

                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Tujuan Aktif #${uiState.player.activeGoalIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$pct%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                Text(text = activeGoal.title, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = activeGoal.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                LinearProgressIndicator(
                                    progress = { (progress.current.toFloat() / progress.target).coerceIn(0f, 1f) },
                                    color = DuaDuniaColors.RealWorldAccent,
                                    trackColor = DuaDuniaColors.Background,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = progressLabel, style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = "Hadiah: ${activeGoal.reward.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                            }
                        }
                    } else {
                        EmptyStateCard(
                            icon = Icons.Default.EmojiEvents,
                            title = "Semua Tujuan Utama Selesai!",
                            message = "Kamu telah menaklukkan seluruh rantai tujuan Dua Dunia hingga Kaisar Kosmos di Level 1000."
                        )
                    }
                }

                item {
                    Text(text = "Rantai Tujuan", style = MaterialTheme.typography.titleMedium)
                }

                itemsIndexed(GameCatalog.goals, key = { _, goal -> goal.id }) { idx, goal ->
                    val isDone = idx < uiState.player.activeGoalIndex
                    val isActive = idx == uiState.player.activeGoalIndex
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isActive -> DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)
                                isDone -> DuaDuniaColors.FantasyAccent.copy(alpha = 0.35f)
                                else -> DuaDuniaColors.BorderSubtle
                            }
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = when {
                                    isDone -> Icons.Default.CheckCircle
                                    isActive -> Icons.Default.Flag
                                    else -> Icons.Default.Lock
                                },
                                contentDescription = null,
                                tint = when {
                                    isDone -> DuaDuniaColors.FantasyAccent
                                    isActive -> DuaDuniaColors.RealWorldAccent
                                    else -> DuaDuniaColors.TextSecondary
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(text = "${idx + 1}. ${goal.title}", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = goal.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                Text(
                                    text = "Hadiah: ${goal.reward.label}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                            Text(
                                text = when {
                                    isDone -> "Selesai"
                                    isActive -> "Aktif"
                                    else -> "Terkunci"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = when {
                                    isDone -> DuaDuniaColors.FantasyAccent
                                    isActive -> DuaDuniaColors.RealWorldAccent
                                    else -> DuaDuniaColors.TextSecondary
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            } else {
                if (dailyIncome != null) {
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Ringkasan Pendapatan Hari ke-${dailyIncome.day}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = DuaDuniaColors.RealWorldAccent,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "+${engine.formatCompactRupiah(dailyIncome.netBusinessIncome + dailyIncome.bankInterest)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF4ADE80),
                                        maxLines = 1
                                    )
                                }
                                if (dailyIncome.businessBreakdown.isNotEmpty()) {
                                    dailyIncome.businessBreakdown.forEach { b ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = b.name,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = DuaDuniaColors.TextSecondary,
                                                modifier = Modifier.weight(1f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${if (b.net >= 0) "+" else ""}${engine.formatCompactRupiah(b.net)}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (b.net >= 0) Color(0xFF4ADE80) else DuaDuniaColors.Error,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                if (dailyIncome.bankInterest > 0) {
                                    Text(
                                        text = "Bunga Bank Kota: +${engine.formatCompactRupiah(dailyIncome.bankInterest)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent
                                    )
                                }
                                if (dailyIncome.gardenHerbsGained > 0) {
                                    Text(
                                        text = "Panen Kebun & Peternakan: +${dailyIncome.gardenHerbsGained} Herba",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFF4ADE80)
                                    )
                                }
                                if (dailyIncome.homeUpkeepCharged > 0) {
                                    Text(
                                        text = "Perawatan Rumah Mingguan: -${engine.formatCompactRupiah(dailyIncome.homeUpkeepCharged)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.Error
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Riwayat Misi Fantasi (10 Terakhir)",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${uiState.battleHistory.size}/10",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.FantasyAccent
                        )
                    }
                }

                if (uiState.battleHistory.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.Shield,
                            title = "Belum Ada Riwayat Misi",
                            message = "Selesaikan misi di tab Fantasi untuk melihat 10 pertempuran terakhir."
                        )
                    }
                } else {
                    items(uiState.battleHistory, key = { "battle_${it.id}" }) { battle ->
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(
                                1.dp,
                                if (battle.won) {
                                    DuaDuniaColors.FantasyAccent.copy(alpha = 0.35f)
                                } else {
                                    DuaDuniaColors.Error.copy(alpha = 0.35f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${battle.questName} • Hari ${battle.day}",
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (battle.won) "MENANG" else "KALAH",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (battle.won) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error,
                                        maxLines = 1
                                    )
                                }
                                Text(
                                    text = "Musuh: ${battle.enemies}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                Text(
                                    text = "+${formatCompactNumber(battle.xpGained)} XP • -${formatCompactNumber(battle.damageTaken)} HP • Jarahan: ${battle.lootSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = "Jurnal Aktivitas",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }

                if (uiState.logs.isEmpty()) {
                    item {
                        EmptyStateCard(
                            icon = Icons.Default.MenuBook,
                            title = "Belum Ada Catatan",
                            message = "Catatan harian akan muncul saat kamu bekerja, berbelanja, atau berpetualang."
                        )
                    }
                } else {
                    items(uiState.logs, key = { it.id }) { log ->
                        val isFantasy = log.world == "FANTASY"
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
                                    Text(
                                        text = if (isFantasy) "Dunia Pedang & Sihir" else "Dunia Nyata",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isFantasy) DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent,
                                        modifier = Modifier.weight(1f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = timeFormat.format(Date(log.timestamp)),
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                Text(text = log.text, style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
            }

            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .clickable { onVersionTap() }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val hint = if (versionTapCount in 3..6) " · (${7 - versionTapCount}× lagi)" else ""
                    Text(
                        text = "Versi 6.0.0 · Dua Dunia (Level 1–1000)$hint",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.TextSecondary
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}
