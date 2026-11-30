package com.duadunia.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.DialogProperties
import com.duadunia.app.config.RandomEventDefinition
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WeatherType
import com.duadunia.app.data.model.PlayerEntity
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.duadunia.app.config.GameConfig
import com.duadunia.app.ui.theme.DuaDuniaColors

private data class BuffBadge(
    val icon: ImageVector,
    val label: String,
    val color: Color
)

@Composable
fun PressScaleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        label = "pressScale"
    )

    Button(
        onClick = onClick,
        enabled = enabled,
        colors = colors,
        shape = RoundedCornerShape(12.dp),
        interactionSource = interactionSource,
        contentPadding = contentPadding,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        content()
    }
}

@Composable
fun TopStatusBar(
    day: Int,
    energy: Int,
    moneyFormatted: String,
    moneyCompactFormatted: String,
    accentColor: Color,
    player: PlayerEntity = PlayerEntity(),
    onNewGameClick: () -> Unit
) {
    val isLowEnergy = energy <= 20
    val barColor = if (isLowEnergy) DuaDuniaColors.Error else accentColor
    val isCompact = LocalConfiguration.current.screenWidthDp < 400
    val horizontalPadding = if (isCompact) 10.dp else 14.dp
    val displayMoney = if (isCompact) moneyCompactFormatted else moneyFormatted
    val iconButtonSize = if (isCompact) 36.dp else 48.dp

    val buffs = remember(player) {
        buildList {
            val mealRem = if (player.mealBuffQuestsRemaining > 1) " (${player.mealBuffQuestsRemaining}x)" else ""
            if (player.mealWinBonusPct > 0) add(BuffBadge(Icons.Default.Restaurant, "Bekal +${player.mealWinBonusPct}%$mealRem", DuaDuniaColors.RealWorldAccent))
            if (player.mealHpBuff > 0) add(BuffBadge(Icons.Default.Favorite, "Sup -${player.mealHpBuff} Luka$mealRem", DuaDuniaColors.RealWorldAccent))
            if (player.libraryXpBonusPct > 0) add(BuffBadge(Icons.Default.MenuBook, "Perpus +${player.libraryXpBonusPct}% XP", Color(0xFF38BDF8)))
            if (player.activePotionAttackBonus > 0) add(BuffBadge(Icons.Default.AutoAwesome, "Fokus +${player.activePotionAttackBonus}%", DuaDuniaColors.FantasyAccent))
            if (player.strengthTonicBonus > 0) add(BuffBadge(Icons.Default.FlashOn, "Tonik +${player.strengthTonicBonus} ATK", DuaDuniaColors.RealWorldAccent))
            if (player.luckyCharmActive) add(BuffBadge(Icons.Default.Star, "Jimat +15%", DuaDuniaColors.RealWorldAccent))
            if (player.teleportScrollActive) add(BuffBadge(Icons.Default.Bolt, "Energi -50%", Color(0xFF38BDF8)))
            if (player.shieldScrollActive) add(BuffBadge(Icons.Default.Shield, "Perisai", DuaDuniaColors.FantasyAccent))
            if (player.treasureScrollActive) add(BuffBadge(Icons.Default.Diamond, "+50% Jarahan", DuaDuniaColors.RealWorldAccent))
            when (WeatherType.fromKey(player.weather)) {
                WeatherType.RAIN -> add(BuffBadge(Icons.Default.WaterDrop, "Hujan", Color(0xFF38BDF8)))
                WeatherType.FOG -> add(BuffBadge(Icons.Default.Cloud, "Kabut +Langka", DuaDuniaColors.TextSecondary))
                WeatherType.CLEAR -> Unit
            }
            if (TimeOfDay.fromKey(player.timeOfDay) == TimeOfDay.NIGHT) {
                add(BuffBadge(Icons.Default.NightsStay, "Malam +25% XP", DuaDuniaColors.FantasyAccent))
            }
        }
    }

    Surface(
        color = DuaDuniaColors.Background,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = horizontalPadding, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Day
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.CalendarToday,
                        contentDescription = "Hari",
                        tint = accentColor,
                        modifier = Modifier.size(if (isCompact) 14.dp else 16.dp)
                    )
                    Spacer(modifier = Modifier.width(if (isCompact) 4.dp else 6.dp))
                    Text(
                        text = "Hari $day",
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Energy Bar (takes remaining width, always shows full 100/100)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = if (isCompact) 8.dp else 14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isCompact) Arrangement.Start else Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Bolt,
                                contentDescription = "Energi",
                                tint = barColor,
                                modifier = Modifier.size(14.dp)
                            )
                            if (!isCompact) {
                                Spacer(modifier = Modifier.width(2.dp))
                                Text(
                                    text = "Energi",
                                    style = MaterialTheme.typography.labelSmall,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            } else {
                                Spacer(modifier = Modifier.width(3.dp))
                            }
                        }
                        Text(
                            text = "$energy/${GameConfig.MAX_ENERGY}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLowEnergy) DuaDuniaColors.Error else DuaDuniaColors.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (energy.toFloat() / GameConfig.MAX_ENERGY).coerceIn(0f, 1f) },
                        color = barColor,
                        trackColor = DuaDuniaColors.Surface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                // Money + Reset
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(if (isCompact) 4.dp else 6.dp)
                ) {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isCompact) 8.dp else 10.dp,
                                vertical = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Payments,
                                contentDescription = "Uang",
                                tint = DuaDuniaColors.RealWorldAccent,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = displayMoney,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                    IconButton(
                        onClick = onNewGameClick,
                        modifier = Modifier.size(iconButtonSize)
                    ) {
                        Icon(
                            imageVector = Icons.Default.RestartAlt,
                            contentDescription = "Permainan Baru",
                            tint = DuaDuniaColors.TextSecondary,
                            modifier = Modifier.size(if (isCompact) 20.dp else 24.dp)
                        )
                    }
                }
            }

            if (buffs.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(buffs, key = { it.label }) { buff ->
                        Surface(
                            color = buff.color.copy(alpha = 0.14f),
                            shape = RoundedCornerShape(8.dp),
                            border = BorderStroke(1.dp, buff.color.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = buff.icon,
                                    contentDescription = buff.label,
                                    tint = buff.color,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = buff.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = buff.color,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    icon: ImageVector,
    title: String,
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = DuaDuniaColors.TextSecondary,
                modifier = Modifier.size(32.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextSecondary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun NewGameConfirmationDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DuaDuniaColors.Surface,
        title = {
            Text(
                text = "Mulai Permainan Baru?",
                style = MaterialTheme.typography.titleMedium
            )
        },
        text = {
            Text(
                text = "Semua progres hari, uang, level pahlawan, inventori, dan catatan akan dihapus dan diulang dari Hari ke-1.",
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextSecondary
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.Error,
                    contentColor = Color.White
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Ya, Mulai Baru")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Batal", color = DuaDuniaColors.TextPrimary)
            }
        }
    )
}

@Composable
fun RandomEventDialog(
    event: RandomEventDefinition,
    playerMoney: Int,
    formatRupiah: (Int) -> String,
    onSelectChoice: (String) -> Unit
) {
    val isFantasy = event.world == "FANTASY"
    val accent = if (isFantasy) DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent

    AlertDialog(
        onDismissRequest = {},
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        containerColor = DuaDuniaColors.Surface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isFantasy) Icons.Default.AutoAwesome else Icons.Default.WbSunny,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isFantasy) "Kejadian Acak • Fantasi" else "Kejadian Acak • Dunia Nyata",
                        style = MaterialTheme.typography.labelSmall,
                        color = accent
                    )
                }
                Text(
                    text = event.title,
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = event.text,
                    style = MaterialTheme.typography.bodyMedium,
                    color = DuaDuniaColors.TextSecondary
                )
                event.choices.forEach { choice ->
                    val lacksMoney = choice.minMoneyCost != null && playerMoney < choice.minMoneyCost
                    val chancePct = choice.chance?.takeIf { it < 1.0 }?.let { (it * 100).roundToInt() }

                    Surface(
                        color = DuaDuniaColors.Background,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (lacksMoney) DuaDuniaColors.BorderSubtle else accent.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(
                            onClick = { onSelectChoice(choice.id) },
                            enabled = !lacksMoney,
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 48.dp)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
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
                                        Text(
                                            text = "Peluang $chancePct%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent
                                        )
                                    }
                                }
                                Text(
                                    text = if (lacksMoney && choice.minMoneyCost != null) {
                                        "Butuh ${formatRupiah(choice.minMoneyCost)} (uang tidak cukup)"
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
            }
        },
        confirmButton = {}
    )
}

@Composable
fun EndingDialog(
    totalDays: Int,
    questsWon: Int,
    totalMoneyEarnedFormatted: String,
    onPlayAgain: () -> Unit,
    onContinueExploring: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onContinueExploring,
        containerColor = DuaDuniaColors.Surface,
        title = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = null,
                    tint = DuaDuniaColors.RealWorldAccent,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "Tujuan Akhir Tercapai",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.FantasyAccent
                )
                Text(
                    text = "Penjaga Dua Dunia",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Raja Bayangan telah tumbang! Keseimbangan antara kehidupan sehari-hari dan alam pedang & sihir kini terjaga.",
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
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Hari", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text("$totalDays Hari", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Misi Dimenangkan", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text("$questsWon Misi", style = MaterialTheme.typography.titleMedium)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Penghasilan", style = MaterialTheme.typography.bodyMedium, color = DuaDuniaColors.TextSecondary)
                            Text(totalMoneyEarnedFormatted, style = MaterialTheme.typography.titleMedium, color = DuaDuniaColors.RealWorldAccent)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onPlayAgain,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.RealWorldAccent,
                    contentColor = DuaDuniaColors.Background
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Main Lagi")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onContinueExploring,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Lanjut Jelajahi", color = DuaDuniaColors.TextPrimary)
            }
        }
    )
}
