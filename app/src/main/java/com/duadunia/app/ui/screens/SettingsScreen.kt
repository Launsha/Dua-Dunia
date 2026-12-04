package com.duadunia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getTierMeta
import com.duadunia.app.data.backup.SAVE_STORAGE_WARNING_ID
import com.duadunia.app.data.model.BackupEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.ErrorStateCard
import com.duadunia.app.ui.components.LoadingStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.components.ScreenTitleHeader
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onBack: () -> Unit,
    onToggleMute: () -> Unit,
    onSetAutoRest: (Boolean, Int) -> Unit,
    onExportSave: () -> Unit,
    onShareSave: () -> Unit,
    onPickImportFile: () -> Unit,
    onConfirmImport: () -> Unit,
    onCancelImportPreview: () -> Unit,
    onRestorePreImport: () -> Unit,
    onRestoreAutosave: (BackupEntity) -> Unit,
    onVersionTap: () -> Unit,
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 16.dp
) {
    val player = uiState.player
    val tier = getHeroTier(player.heroLevel)
    val tierMeta = getTierMeta(tier)
    val dateFormatter = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleHeader(
            title = "Pengaturan & Cadangan",
            subtitle = "Simpanan JSON, Preferensi & Pemulihan",
            accentColor = DuaDuniaColors.RealWorldAccent,
            trailingBadge = "Skema v${ScaleConfig.SAVE_SCHEMA_VERSION}",
            onBackClick = onBack
        )

        if (!uiState.isReady && !uiState.showTitleScreen) {
            LoadingStateCard(modifier = Modifier.padding(16.dp))
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!uiState.showTitleScreen) {
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Hari ${player.day} • Level ${player.heroLevel} (Tier $tier: ${tierMeta.name})",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DuaDuniaColors.TextPrimary
                                )
                                val expText = if (player.lastExportDay > 0) "Hari ke-${player.lastExportDay}" else "Belum pernah"
                                Text(
                                    text = "Ekspor terakhir: $expText • Uang: ${engine.formatCompactRupiah(player.money)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                            }
                        }
                    }

                    // Audio & Auto-Rest Preferences
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Preferensi Permainan",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = if (uiState.muted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                                            contentDescription = null,
                                            tint = DuaDuniaColors.RealWorldAccent,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = if (uiState.muted) "Efek Suara: Dibisukan" else "Efek Suara: Aktif",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                    Switch(
                                        checked = !uiState.muted,
                                        onCheckedChange = { onToggleMute() }
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Istirahat Otomatis (Auto-Run)",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Istirahat gratis otomatis saat HP/Energi < ${player.autoRestThresholdPct}%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.TextSecondary
                                        )
                                    }
                                    Switch(
                                        checked = player.autoRestEnabled,
                                        onCheckedChange = { onSetAutoRest(it, player.autoRestThresholdPct) }
                                    )
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(25, 35, 50).forEach { pct ->
                                        val selected = player.autoRestThresholdPct == pct
                                        OutlinedButton(
                                            onClick = { onSetAutoRest(player.autoRestEnabled, pct) },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                        ) {
                                            Text(
                                                text = "Batas $pct%",
                                                color = if (selected) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.TextSecondary,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Export / Share / Import Section
                item {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Ekspor & Impor Simpanan (.json)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            if (!uiState.showTitleScreen) {
                                PressScaleButton(
                                    onClick = onExportSave,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.RealWorldAccent,
                                        contentColor = DuaDuniaColors.Background
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(imageVector = Icons.Default.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Ekspor Simpanan ke File", maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = onShareSave,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Icon(imageVector = Icons.Default.Share, contentDescription = null, tint = DuaDuniaColors.RealWorldAccent, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Bagikan File Cadangan (.json)", color = DuaDuniaColors.TextPrimary, maxLines = 1)
                                }
                            }
                            PressScaleButton(
                                onClick = onPickImportFile,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = DuaDuniaColors.FantasyAccent,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Impor Simpanan dari File", maxLines = 1)
                            }
                            Surface(
                                color = DuaDuniaColors.RealWorldAccent.copy(alpha = 0.12f),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = DuaDuniaColors.RealWorldAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = SAVE_STORAGE_WARNING_ID,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFDE68A)
                                    )
                                }
                            }
                        }
                    }
                }

                if (uiState.pendingImportError != null) {
                    item {
                        ErrorStateCard(
                            title = "File Simpanan Tidak Valid",
                            message = uiState.pendingImportError
                        )
                    }
                }

                if (uiState.pendingImportPreview != null) {
                    val preview = uiState.pendingImportPreview
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.6f)),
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
                                        text = "Pratinjau File Simpanan",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = DuaDuniaColors.FantasyAccent
                                    )
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF4ADE80), modifier = Modifier.size(14.dp))
                                        Text("SHA-256 Valid", style = MaterialTheme.typography.labelSmall, color = Color(0xFF4ADE80))
                                    }
                                }
                                Text(
                                    text = "Level ${preview.heroLevel} (Tier ${preview.tier}: ${preview.tierName})",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = DuaDuniaColors.TextPrimary
                                )
                                Text(
                                    text = "Hari ke-${preview.day} • ${engine.formatCompactRupiah(preview.money)} • ${dateFormatter.format(Date(preview.timestamp))}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.RealWorldAccent
                                )
                                Text(
                                    text = "Menimpa simpanan aktif saat ini. Cadangan pra-impor akan disimpan otomatis.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFDE68A)
                                )
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = onCancelImportPreview,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Batal")
                                    }
                                    PressScaleButton(
                                        onClick = onConfirmImport,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = DuaDuniaColors.FantasyAccent,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Konfirmasi Timpa")
                                    }
                                }
                            }
                        }
                    }
                }

                if (!uiState.showTitleScreen && uiState.preImportBackup != null) {
                    val pre = uiState.preImportBackup
                    item {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "Cadangan Pra-Impor",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "Hari ${pre.day} • Lv ${pre.heroLevel} • ${engine.formatCompactRupiah(pre.money)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                OutlinedButton(
                                    onClick = onRestorePreImport,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Pulihkan Simpanan Sebelumnya")
                                }
                            }
                        }
                    }
                }

                if (!uiState.showTitleScreen) {
                    item {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(top = 4.dp)
                        ) {
                            Icon(imageVector = Icons.Default.History, contentDescription = null, tint = DuaDuniaColors.FantasyAccent, modifier = Modifier.size(18.dp))
                            Text(
                                text = "Cadangan Otomatis (Tiap ${ScaleConfig.AUTOSAVE_INTERVAL_DAYS} Hari, Maks ${ScaleConfig.MAX_ROLLING_AUTOSAVES})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    if (uiState.autosaves.isEmpty()) {
                        item {
                            EmptyStateCard(
                                icon = Icons.Default.History,
                                title = "Belum Ada Cadangan Otomatis",
                                message = "Cadangan otomatis dibuat di dalam aplikasi setiap kelipatan 5 hari permainan."
                            )
                        }
                    } else {
                        items(uiState.autosaves, key = { "autosave_${it.id}" }) { bk ->
                            Surface(
                                color = DuaDuniaColors.Surface,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Hari ke-${bk.day} • Lv ${bk.heroLevel} (Tier ${bk.tier})",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = "${engine.formatCompactRupiah(bk.money)} • ${dateFormatter.format(Date(bk.createdAt))}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                    OutlinedButton(
                                        onClick = { onRestoreAutosave(bk) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Pulihkan Cadangan Ini")
                                    }
                                }
                            }
                        }
                    }
                }

                // Version tap (7x -> Debug Menu)
                item {
                    val hint = if (uiState.versionTapCount in 3..6) " · (${7 - uiState.versionTapCount}× lagi)" else ""
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clickable { onVersionTap() }
                            .padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Dua Dunia v6.0.0 · Skala Level 1–1000$hint",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.TextSecondary
                        )
                    }
                }
            }
        }
    }
}
