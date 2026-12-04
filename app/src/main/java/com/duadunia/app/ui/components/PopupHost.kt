package com.duadunia.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.RelationshipCatalog
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getTierMeta
import com.duadunia.app.data.backup.SelfTestReport
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getHomeBonuses
import com.duadunia.app.engine.getOwnedBusinessPerks
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.PopupPayload
import com.duadunia.app.ui.viewmodel.QueuedPopup
import kotlin.math.roundToInt

@Composable
fun PopupHost(
    activePopup: QueuedPopup?,
    player: PlayerEntity,
    itemsById: Map<String, ItemEntity>,
    engine: GameEngine,
    lastSelfTestReport: SelfTestReport?,
    onDismissPopup: (force: Boolean) -> Unit,
    onOpenQuickRecovery: () -> Unit,
    onRecovery: (String) -> Unit,
    onSelectEventChoice: (String) -> Unit,
    onResolveRelConflict: (String) -> Unit,
    onClearRelScene: () -> Unit,
    onConfirmNewGame: () -> Unit,
    onPerformRebirth: () -> Unit,
    onRunSelfTest: () -> Unit,
    onApplyDebug: (Int, Long, Int, Int) -> Unit
) {
    if (activePopup == null) return
    val payload = activePopup.payload
    val canDismissOutside = payload.dismissibleOutside

    Dialog(
        onDismissRequest = {
            if (canDismissOutside) onDismissPopup(false)
        },
        properties = DialogProperties(
            dismissOnBackPress = canDismissOutside,
            dismissOnClickOutside = canDismissOutside,
            usePlatformDefaultWidth = false
        )
    ) {
        Surface(
            color = DuaDuniaColors.Surface,
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, borderColorForPopup(payload)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .imePadding()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 580.dp)
            ) {
                PopupHeaderBar(
                    title = titleForPopup(payload),
                    subtitle = subtitleForPopup(payload),
                    accent = borderColorForPopup(payload),
                    showCloseButton = canDismissOutside,
                    onClose = { onDismissPopup(false) }
                )
                HorizontalDivider(color = DuaDuniaColors.BorderSubtle)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    when (payload) {
                        is PopupPayload.BossResult -> BossResultPopupBody(
                            payload = payload,
                            onClose = { onDismissPopup(true) }
                        )
                        is PopupPayload.LevelUp -> LevelUpPopupBody(
                            payload = payload,
                            onClose = { onDismissPopup(true) }
                        )
                        is PopupPayload.Ending -> EndingPopupBody(
                            payload = payload,
                            onPlayAgain = onConfirmNewGame,
                            onPerformRebirth = onPerformRebirth,
                            onContinueExploring = { onDismissPopup(true) }
                        )
                        is PopupPayload.AutoRunSummaryPopup -> AutoRunSummaryPopupBody(
                            payload = payload,
                            onClose = { onDismissPopup(true) }
                        )
                        is PopupPayload.RandomEventPopup -> RandomEventPopupBody(
                            payload = payload,
                            playerMoney = player.money,
                            engine = engine,
                            onOpenQuickRecovery = onOpenQuickRecovery,
                            onSelectChoice = onSelectEventChoice
                        )
                        is PopupPayload.RelConflictPopup -> RelConflictPopupBody(
                            payload = payload,
                            onResolve = onResolveRelConflict
                        )
                        is PopupPayload.RelScenePopup -> RelScenePopupBody(
                            payload = payload,
                            onClose = {
                                onClearRelScene()
                                onDismissPopup(true)
                            }
                        )
                        is PopupPayload.GoalCompletePopup -> GoalCompletePopupBody(
                            payload = payload,
                            onClose = { onDismissPopup(true) }
                        )
                        is PopupPayload.ExploreOutcomePopup -> ExploreOutcomePopupBody(
                            payload = payload,
                            onClose = { onDismissPopup(true) }
                        )
                        PopupPayload.QuickRecovery -> QuickRecoveryPopupBody(
                            player = player,
                            itemsById = itemsById,
                            engine = engine,
                            onRecovery = onRecovery
                        )
                        PopupPayload.ConfirmNewGame -> ConfirmNewGamePopupBody(
                            onConfirm = onConfirmNewGame,
                            onCancel = { onDismissPopup(true) }
                        )
                        PopupPayload.DebugMenu -> DebugMenuPopupBody(
                            currentLevel = player.heroLevel,
                            currentMoney = player.money,
                            currentEnergy = player.energy,
                            currentCareerRank = player.careerRank,
                            maxEnergy = engine.getPlayerMaxEnergy(player),
                            lastSelfTestReport = lastSelfTestReport,
                            onRunSelfTest = onRunSelfTest,
                            onApply = { lv, mon, eng, cr ->
                                onApplyDebug(lv, mon, eng, cr)
                                onDismissPopup(true)
                            },
                            onCancel = { onDismissPopup(true) }
                        )
                    }
                }
            }
        }
    }
}

private fun borderColorForPopup(payload: PopupPayload): Color = when (payload) {
    is PopupPayload.BossResult -> if (payload.report.won) DuaDuniaColors.FantasyAccent else DuaDuniaColors.Error
    is PopupPayload.LevelUp, is PopupPayload.Ending, is PopupPayload.GoalCompletePopup -> DuaDuniaColors.RealWorldAccent
    is PopupPayload.AutoRunSummaryPopup, is PopupPayload.ExploreOutcomePopup -> DuaDuniaColors.FantasyAccent
    is PopupPayload.RandomEventPopup -> if (payload.event.world == "FANTASY") DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent
    is PopupPayload.RelConflictPopup, is PopupPayload.RelScenePopup -> Color(0xFFFB7185)
    PopupPayload.QuickRecovery -> Color(0xFF4ADE80)
    PopupPayload.ConfirmNewGame -> DuaDuniaColors.Error
    PopupPayload.DebugMenu -> DuaDuniaColors.RealWorldAccent
}

private fun titleForPopup(payload: PopupPayload): String = when (payload) {
    is PopupPayload.BossResult -> if (payload.report.won) "Bos Ditaklukkan!" else "Mundur dari Bos"
    is PopupPayload.LevelUp -> "Naik ke Level ${payload.newLevel}!"
    is PopupPayload.Ending -> "Penguasa Abadi Dua Dunia"
    is PopupPayload.AutoRunSummaryPopup -> "Ringkasan Misi Otomatis"
    is PopupPayload.RandomEventPopup -> payload.event.title
    is PopupPayload.RelConflictPopup -> payload.conflict.title
    is PopupPayload.RelScenePopup -> payload.scene.title
    is PopupPayload.GoalCompletePopup -> "Tujuan Tercapai!"
    is PopupPayload.ExploreOutcomePopup -> payload.outcome.title
    PopupPayload.QuickRecovery -> "Pemulihan Cepat"
    PopupPayload.ConfirmNewGame -> "Mulai Permainan Baru?"
    PopupPayload.DebugMenu -> "Menu Pengembang"
}

private fun subtitleForPopup(payload: PopupPayload): String = when (payload) {
    is PopupPayload.BossResult -> payload.report.questName
    is PopupPayload.LevelUp -> payload.questName
    is PopupPayload.Ending -> "Puncak Level 1000 • Takhta Keabadian"
    is PopupPayload.AutoRunSummaryPopup -> "${payload.questName} (${payload.summary.runs}× Jalan)"
    is PopupPayload.RandomEventPopup -> if (payload.event.world == "FANTASY") "Kejadian Acak • Fantasi" else "Kejadian Acak • Dunia Nyata"
    is PopupPayload.RelConflictPopup -> "Peristiwa Hubungan • Pilih Tanggapan"
    is PopupPayload.RelScenePopup -> "${payload.scene.characterName} • Hari ke-${payload.scene.day}"
    is PopupPayload.GoalCompletePopup -> "Pencapaian Progres"
    is PopupPayload.ExploreOutcomePopup -> "Eksplorasi Wilayah"
    PopupPayload.QuickRecovery -> "Aksi satu ketuk untuk HP & Energi"
    PopupPayload.ConfirmNewGame -> "Konfirmasi Tindakan"
    PopupPayload.DebugMenu -> "Pengujian Nilai & Cadangan"
}

@Composable
private fun PopupHeaderBar(
    title: String,
    subtitle: String,
    accent: Color,
    showCloseButton: Boolean,
    onClose: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DuaDuniaColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (showCloseButton) {
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Tutup",
                    tint = DuaDuniaColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun BossResultPopupBody(payload: PopupPayload.BossResult, onClose: () -> Unit) {
    val rep = payload.report
    val statusColor = if (rep.won) Color(0xFF4ADE80) else DuaDuniaColors.Error
    Surface(
        color = statusColor.copy(alpha = 0.14f),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, statusColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = if (rep.won) "Kemenangan Gemilang!" else "Kalah dalam Pertarungan Bos",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = statusColor
            )
            Text(
                text = "Lawan: ${rep.enemies} (Peluang ${rep.winChancePercent}%)",
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextPrimary
            )
            Text(
                text = "+${formatCompactNumber(rep.xpGained)} XP • -${formatCompactNumber(rep.damageTaken)} HP",
                style = MaterialTheme.typography.labelLarge,
                color = DuaDuniaColors.RealWorldAccent
            )
            Text(
                text = "Jarahan: ${rep.lootSummary}",
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextSecondary
            )
        }
    }
    PressScaleButton(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(
            containerColor = if (rep.won) DuaDuniaColors.FantasyAccent else DuaDuniaColors.SurfaceVariant,
            contentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Tutup")
    }
}

@Composable
private fun LevelUpPopupBody(payload: PopupPayload.LevelUp, onClose: () -> Unit) {
    val tier = getHeroTier(payload.newLevel)
    val meta = getTierMeta(tier)
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome,
            contentDescription = null,
            tint = DuaDuniaColors.RealWorldAccent,
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = if (payload.oldLevel != null) {
                "Level ${payload.oldLevel} → Level ${payload.newLevel}"
            } else {
                "Mencapai Level ${payload.newLevel}"
            },
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = DuaDuniaColors.RealWorldAccent
        )
        Text(
            text = "Tier $tier: ${meta.name}. Serangan, Pertahanan, dan Max HP meningkat permanen!",
            style = MaterialTheme.typography.bodyMedium,
            color = DuaDuniaColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        PressScaleButton(
            onClick = onClose,
            colors = ButtonDefaults.buttonColors(
                containerColor = DuaDuniaColors.RealWorldAccent,
                contentColor = DuaDuniaColors.Background
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Mantap!")
        }
    }
}

@Composable
private fun EndingPopupBody(
    payload: PopupPayload.Ending,
    onPlayAgain: () -> Unit,
    onPerformRebirth: () -> Unit,
    onContinueExploring: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = DuaDuniaColors.RealWorldAccent,
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.CenterHorizontally)
        )
        Text(
            text = "Kaisar Kosmos telah ditumbangkan di Level 1000! Keseimbangan antara kehidupan sehari-hari dan seluruh 20 alam Pedang & Sihir kini abadi.",
            style = MaterialTheme.typography.bodyMedium,
            color = DuaDuniaColors.TextSecondary,
            textAlign = TextAlign.Center
        )
        Surface(
            color = DuaDuniaColors.Background,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Hari", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    Text("${payload.totalDays} Hari", style = MaterialTheme.typography.titleMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Misi Menang", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    Text("${payload.questsWon} Misi", style = MaterialTheme.typography.titleMedium)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Total Penghasilan", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    Text(payload.totalMoneyEarnedFormatted, style = MaterialTheme.typography.titleMedium, color = DuaDuniaColors.RealWorldAccent)
                }
            }
        }
        if (payload.canRebirth) {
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
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onContinueExploring,
                modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Lanjut Jelajahi", maxLines = 1)
            }
            PressScaleButton(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.RealWorldAccent,
                    contentColor = DuaDuniaColors.Background
                ),
                modifier = Modifier.weight(1f)
            ) {
                Text("Main Lagi", maxLines = 1)
            }
        }
    }
}

@Composable
private fun AutoRunSummaryPopupBody(payload: PopupPayload.AutoRunSummaryPopup, onClose: () -> Unit) {
    val s = payload.summary
    Surface(
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Menang / Kalah", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text("${s.wins} Menang • ${s.losses} Kalah", style = MaterialTheme.typography.labelLarge, color = Color(0xFF4ADE80))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Total XP Diperoleh", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text("+${formatCompactNumber(s.totalXp)} XP", style = MaterialTheme.typography.labelLarge, color = DuaDuniaColors.RealWorldAccent)
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Level Pahlawan", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                Text("Lv ${payload.finalLevel}", style = MaterialTheme.typography.labelLarge, color = DuaDuniaColors.FantasyAccent)
            }
            if (s.restsUsed > 0 || s.shieldUsed > 0) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Pemulihan / Perisai", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                    Text("${s.restsUsed}× Istirahat • ${s.shieldUsed}× Perisai", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextPrimary)
                }
            }
        }
    }
    if (payload.completedGoalTitles.isNotEmpty()) {
        Surface(
            color = DuaDuniaColors.RealWorldAccent.copy(alpha = 0.14f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "Tujuan Selesai: ${payload.completedGoalTitles.joinToString(", ")}",
                style = MaterialTheme.typography.labelLarge,
                color = DuaDuniaColors.RealWorldAccent,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
    if (payload.unlockToasts.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            payload.unlockToasts.forEach { msg ->
                Text("• $msg", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
            }
        }
    }
    PressScaleButton(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(
            containerColor = DuaDuniaColors.FantasyAccent,
            contentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Tutup Ringkasan")
    }
}

@Composable
private fun RandomEventPopupBody(
    payload: PopupPayload.RandomEventPopup,
    playerMoney: Long,
    engine: GameEngine,
    onOpenQuickRecovery: () -> Unit,
    onSelectChoice: (String) -> Unit
) {
    val event = payload.event
    val accent = if (event.world == "FANTASY") DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent

    PressScaleButton(
        onClick = onOpenQuickRecovery,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFF4ADE80).copy(alpha = 0.16f),
            contentColor = Color(0xFF4ADE80)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(imageVector = Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Pemulihan Cepat Sebelum Memilih")
    }

    Text(
        text = event.text,
        style = MaterialTheme.typography.bodyMedium,
        color = DuaDuniaColors.TextSecondary
    )

    event.choices.forEach { choice ->
        val lacksMoney = choice.minMoneyCost != null && playerMoney < choice.minMoneyCost
        val chancePct = choice.chance?.takeIf { it < 1.0 }?.let { (it * 100).roundToInt() }

        Surface(
            onClick = { if (!lacksMoney) onSelectChoice(choice.id) },
            enabled = !lacksMoney,
            color = DuaDuniaColors.Background,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (lacksMoney) DuaDuniaColors.BorderSubtle else accent.copy(alpha = 0.5f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = choice.label,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = if (lacksMoney) DuaDuniaColors.TextSecondary else DuaDuniaColors.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    if (chancePct != null) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Peluang $chancePct%",
                            style = MaterialTheme.typography.labelSmall,
                            color = accent
                        )
                    }
                }
                Text(
                    text = if (lacksMoney && choice.minMoneyCost != null) {
                        "Butuh ${engine.formatCompactRupiah(choice.minMoneyCost)} (uang tidak cukup)"
                    } else {
                        choice.tradeoffHint
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.TextSecondary
                )
            }
        }
    }
}

@Composable
private fun RelConflictPopupBody(
    payload: PopupPayload.RelConflictPopup,
    onResolve: (String) -> Unit
) {
    val conflict = payload.conflict
    val primaryChar = RelationshipCatalog.CHARACTER_MAP[conflict.primaryCharId]
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(text = primaryChar?.avatarEmoji ?: "💬", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = conflict.description,
            style = MaterialTheme.typography.bodyMedium,
            color = DuaDuniaColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }

    PressScaleButton(
        onClick = { onResolve("TALK") },
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFB7185),
            contentColor = DuaDuniaColors.Background
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Bicarakan Baik-baik (12 Energi)")
    }
    PressScaleButton(
        onClick = { onResolve("GIFT") },
        colors = ButtonDefaults.buttonColors(
            containerColor = DuaDuniaColors.RealWorldAccent,
            contentColor = DuaDuniaColors.Background
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Beri Hadiah Penenang (Rp 35rb)")
    }
    OutlinedButton(
        onClick = { onResolve("APOLOGIZE") },
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
    ) {
        Text("Minta Maaf Tulus (Gratis)")
    }
}

@Composable
private fun RelScenePopupBody(payload: PopupPayload.RelScenePopup, onClose: () -> Unit) {
    val scene = payload.scene
    Surface(
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, Color(0xFFFB7185).copy(alpha = 0.4f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Text(text = scene.avatarEmoji, style = MaterialTheme.typography.headlineMedium)
            Text(
                text = scene.text,
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextPrimary,
                modifier = Modifier.weight(1f)
            )
        }
    }
    PressScaleButton(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color(0xFFFB7185),
            contentColor = DuaDuniaColors.Background
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Simpan Kenangan")
    }
}

@Composable
private fun GoalCompletePopupBody(payload: PopupPayload.GoalCompletePopup, onClose: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        payload.titles.forEach { title ->
            Surface(
                color = DuaDuniaColors.Background,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
    PressScaleButton(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(
            containerColor = DuaDuniaColors.RealWorldAccent,
            contentColor = DuaDuniaColors.Background
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Lanjutkan")
    }
}

@Composable
private fun ExploreOutcomePopupBody(payload: PopupPayload.ExploreOutcomePopup, onClose: () -> Unit) {
    val outcome = payload.outcome
    Surface(
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(imageVector = Icons.Default.Explore, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(18.dp))
                Text(
                    text = "+${outcome.progressGain}% Jelajah Wilayah",
                    style = MaterialTheme.typography.labelLarge,
                    color = DuaDuniaColors.FantasyAccent
                )
            }
            Text(outcome.description, style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
        }
    }
    PressScaleButton(
        onClick = onClose,
        colors = ButtonDefaults.buttonColors(
            containerColor = DuaDuniaColors.FantasyAccent,
            contentColor = Color.White
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text("Mengerti")
    }
}

@Composable
private fun QuickRecoveryPopupBody(
    player: PlayerEntity,
    itemsById: Map<String, ItemEntity>,
    engine: GameEngine,
    onRecovery: (String) -> Unit
) {
    val maxHp = engine.getPlayerMaxHp(player, itemsById)
    val maxEnergy = engine.getPlayerMaxEnergy(player)
    val homeBonus = remember(player.homeJson, player.homeLuxuryLevel) { engine.getHomeBonuses(player) }
    val bizPerks = remember(player.businessesJson, player.businessFranchiseLevel) { engine.getOwnedBusinessPerks(player) }
    val needsHp = player.hp < maxHp || player.mustRest
    val needsEnergy = player.energy < maxEnergy
    val freeLimit = ScaleConfig.FREE_REST_DAILY_LIMIT
    val freeExhausted = freeLimit != null && player.dailyFieldRestUsed >= freeLimit

    val sortedActions = remember {
        GameCatalog.recoveryActions.sortedWith(
            compareBy<com.duadunia.app.config.RecoveryActionDefinition> { if (it.moneyCost <= 0L) 0 else 1 }
                .thenBy { it.moneyCost }
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "HP ${formatCompactNumber(player.hp)}/${formatCompactNumber(maxHp)} • En ${player.energy}/$maxEnergy",
            style = MaterialTheme.typography.labelSmall,
            color = DuaDuniaColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = engine.formatCompactRupiah(player.money),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = DuaDuniaColors.RealWorldAccent
        )
    }

    if (!needsHp && !needsEnergy) {
        Surface(
            color = Color(0xFF4ADE80).copy(alpha = 0.12f),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                text = "HP dan Energi pahlawan saat ini sudah penuh.",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFFBBF7D0),
                modifier = Modifier.padding(12.dp)
            )
        }
    }

    sortedActions.forEach { action ->
        val isRest = action.id == "REST" || action.kind == "REST"
        val isFree = action.moneyCost <= 0L
        val meetsLv = player.heroLevel >= action.minLevel
        val canAfford = player.money >= action.moneyCost
        val extraEnergy = if (isRest) homeBonus.bedroomEnergyBonus + bizPerks.restExtraEnergy else 0
        val extraHp = if (isRest) homeBonus.bedroomHpBonus + bizPerks.restExtraHp else 0
        val totalEnergyGain = action.energyRestore + extraEnergy
        val totalHpGain = action.hpRestore + extraHp
        val helps = (needsHp && (totalHpGain > 0 || isRest)) || (needsEnergy && totalEnergyGain > 0)
        val blockedByLimit = isFree && freeExhausted
        val enabled = meetsLv && canAfford && helps && !blockedByLimit

        val costText = if (isFree) "Gratis" else engine.formatCompactRupiah(action.moneyCost)
        val buttonLabel = when {
            !meetsLv -> "Lv ${action.minLevel}+"
            !helps -> "Penuh"
            blockedByLimit -> "Habis"
            else -> costText
        }

        Surface(
            color = DuaDuniaColors.Background,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(
                1.dp,
                if (enabled) DuaDuniaColors.BorderSubtle else DuaDuniaColors.BorderSubtle.copy(alpha = 0.4f)
            ),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (isRest) Icons.Default.NightsStay else Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = if (!enabled) Color.Gray else if (isFree) Color(0xFF4ADE80) else DuaDuniaColors.RealWorldAccent,
                        modifier = Modifier.size(18.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = action.name,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (enabled) DuaDuniaColors.TextPrimary else DuaDuniaColors.TextSecondary
                        )
                        val hpLabel = if (totalHpGain >= 9000) "Penuh" else "$totalHpGain"
                        Text(
                            text = "+$totalEnergyGain Energi • +$hpLabel HP",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                }
                PressScaleButton(
                    onClick = { onRecovery(action.id) },
                    enabled = enabled,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isFree) Color(0xFF4ADE80) else DuaDuniaColors.RealWorldAccent,
                        contentColor = DuaDuniaColors.Background,
                        disabledContainerColor = DuaDuniaColors.SurfaceVariant,
                        disabledContentColor = Color.Gray
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(buttonLabel, maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun ConfirmNewGamePopupBody(
    onConfirm: () -> Unit,
    onCancel: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = DuaDuniaColors.Error,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = "Semua progres hari, uang, level pahlawan, inventori, dan catatan akan dihapus dan diulang dari Hari ke-1.",
            style = MaterialTheme.typography.bodyMedium,
            color = DuaDuniaColors.TextSecondary,
            modifier = Modifier.weight(1f)
        )
    }
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Batal", color = DuaDuniaColors.TextPrimary)
        }
        PressScaleButton(
            onClick = onConfirm,
            colors = ButtonDefaults.buttonColors(
                containerColor = DuaDuniaColors.Error,
                contentColor = Color.White
            ),
            modifier = Modifier.weight(1f)
        ) {
            Text("Ya, Mulai Baru")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DebugMenuPopupBody(
    currentLevel: Int,
    currentMoney: Long,
    currentEnergy: Int,
    currentCareerRank: Int,
    maxEnergy: Int,
    lastSelfTestReport: SelfTestReport?,
    onRunSelfTest: () -> Unit,
    onApply: (Int, Long, Int, Int) -> Unit,
    onCancel: () -> Unit
) {
    var levelText by remember(currentLevel) { mutableStateOf(currentLevel.toString()) }
    var moneyText by remember(currentMoney) { mutableStateOf(currentMoney.toString()) }
    var energyText by remember(currentEnergy) { mutableStateOf(currentEnergy.toString()) }
    var careerRankText by remember(currentCareerRank) { mutableStateOf(currentCareerRank.toString()) }

    OutlinedTextField(
        value = levelText,
        onValueChange = { levelText = it.filter { ch -> ch.isDigit() }.take(4) },
        label = { Text("Level Pahlawan (1–${ScaleConfig.MAX_HERO_LEVEL})") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = moneyText,
        onValueChange = { moneyText = it.filter { ch -> ch.isDigit() }.take(15) },
        label = { Text("Uang (Rp)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = energyText,
        onValueChange = { energyText = it.filter { ch -> ch.isDigit() }.take(3) },
        label = { Text("Energi (Saat ini maks $maxEnergy)") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = careerRankText,
        onValueChange = { careerRankText = it.filter { ch -> ch.isDigit() }.take(2) },
        label = { Text("Peringkat Karier (1–${ScaleConfig.MAX_CAREER_RANK})") },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
        modifier = Modifier.fillMaxWidth()
    )

    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        OutlinedButton(
            onClick = {
                levelText = "100"
                moneyText = "50000000"
                energyText = maxEnergy.toString()
            },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Lv 100")
        }
        OutlinedButton(
            onClick = {
                levelText = "500"
                moneyText = "5000000000"
                energyText = maxEnergy.toString()
            },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Lv 500")
        }
        OutlinedButton(
            onClick = {
                levelText = "1000"
                moneyText = "500000000000"
                energyText = maxEnergy.toString()
            },
            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Lv 1000", color = DuaDuniaColors.RealWorldAccent)
        }
    }

    Surface(
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
                onClick = onRunSelfTest,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
            ) {
                Icon(imageVector = Icons.Default.Science, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Uji Mandiri Ekspor / Hapus / Impor", color = DuaDuniaColors.TextPrimary)
            }
            if (lastSelfTestReport != null) {
                Text(
                    text = lastSelfTestReport.summary,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (lastSelfTestReport.ok) Color(0xFF4ADE80) else DuaDuniaColors.Error
                )
                lastSelfTestReport.details.forEach { line ->
                    Text(text = "• $line", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                }
            }
        }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedButton(
            onClick = onCancel,
            modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
        ) {
            Text("Batal", color = DuaDuniaColors.TextPrimary)
        }
        PressScaleButton(
            onClick = {
                val lv = (levelText.toIntOrNull() ?: currentLevel).coerceIn(1, ScaleConfig.MAX_HERO_LEVEL)
                val mon = (moneyText.toLongOrNull() ?: currentMoney).coerceAtLeast(0L)
                val eng = (energyText.toIntOrNull() ?: currentEnergy).coerceIn(0, ScaleConfig.HARD_MAX_ENERGY_CAP)
                val cr = (careerRankText.toIntOrNull() ?: currentCareerRank).coerceIn(1, ScaleConfig.MAX_CAREER_RANK)
                onApply(lv, mon, eng, cr)
            },
            colors = ButtonDefaults.buttonColors(
                containerColor = DuaDuniaColors.RealWorldAccent,
                contentColor = DuaDuniaColors.Background
            ),
            modifier = Modifier.weight(1f)
        ) {
            Text("Terapkan")
        }
    }
}
