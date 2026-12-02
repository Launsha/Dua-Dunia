package com.duadunia.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.window.DialogProperties
import com.duadunia.app.config.RandomEventDefinition
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WeatherType
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getQuickBarSlots
import com.duadunia.app.engine.resolveItemById
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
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
    maxEnergy: Int = ScaleConfig.BASE_MAX_ENERGY,
    moneyFormatted: String,
    moneyCompactFormatted: String,
    accentColor: Color,
    player: PlayerEntity = PlayerEntity(),
    onNewGameClick: () -> Unit
) {
    val safeMaxEnergy = max(1, maxEnergy)
    val isLowEnergy = energy <= min(20, max(1, safeMaxEnergy / 5))
    val barColor = if (isLowEnergy) DuaDuniaColors.Error else accentColor
    val isCompact = LocalConfiguration.current.screenWidthDp < 400
    val horizontalPadding = if (isCompact) 10.dp else 14.dp
    val displayMoney = if (isCompact) moneyCompactFormatted else moneyFormatted
    val iconButtonSize = if (isCompact) 36.dp else 48.dp
    val heroTier = getHeroTier(player.heroLevel)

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
                // Day + Tier/Level
                Column {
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
                    Text(
                        text = "T$heroTier · Lv ${player.heroLevel}${if (player.rebirthCount > 0) " · R${player.rebirthCount}" else ""}",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.FantasyAccent,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                // Energy Bar (scaled up to maxEnergy <= 500)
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
                            text = "$energy/$safeMaxEnergy",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (isLowEnergy) DuaDuniaColors.Error else DuaDuniaColors.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { (energy.toFloat() / safeMaxEnergy).coerceIn(0f, 1f) },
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
    playerMoney: Long,
    formatRupiah: (Long) -> String,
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
    canRebirth: Boolean = false,
    onPlayAgain: () -> Unit,
    onPerformRebirth: (() -> Unit)? = null,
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
                    text = "Puncak Level 1000 • Takhta Keabadian",
                    style = MaterialTheme.typography.labelSmall,
                    color = DuaDuniaColors.FantasyAccent
                )
                Text(
                    text = "Penguasa Abadi Dua Dunia",
                    style = MaterialTheme.typography.titleMedium,
                    textAlign = TextAlign.Center
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                if (canRebirth && onPerformRebirth != null) {
                    Button(
                        onClick = onPerformRebirth,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = DuaDuniaColors.FantasyAccent,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Reinkarnasi (+${ScaleConfig.REBIRTH_STAT_BONUS_PCT}% Stat Permanen)")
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun QuickBar(
    player: PlayerEntity,
    inventory: List<InventoryEntity>,
    itemsById: Map<String, ItemEntity>,
    engine: GameEngine,
    onUseItem: (String) -> Unit,
    onSetSlot: (Int, String?) -> Unit,
    onToggleCollapse: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingSlot by remember { mutableStateOf<Int?>(null) }
    val slots = engine.getQuickBarSlots(player)
    val collapsed = player.quickBarCollapsed
    val invMap = remember(inventory) { inventory.associate { it.itemId to it.quantity } }
    val usableInventory = remember(inventory, itemsById) {
        inventory.mapNotNull { entry ->
            if (entry.quantity <= 0) return@mapNotNull null
            val item = engine.resolveItemById(entry.itemId, itemsById) ?: return@mapNotNull null
            if (!engine.isUsableItem(item)) return@mapNotNull null
            entry to item
        }
    }

    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = DuaDuniaColors.RealWorldAccent,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Bilah Cepat (4 Slot)",
                        style = MaterialTheme.typography.labelLarge,
                        color = DuaDuniaColors.TextPrimary
                    )
                }
                TextButton(
                    onClick = {
                        if (!collapsed) editingSlot = null
                        onToggleCollapse()
                    },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                ) {
                    Text(
                        text = if (collapsed) "Buka" else "Tutup",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.TextSecondary
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = if (collapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                        contentDescription = null,
                        tint = DuaDuniaColors.TextSecondary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            if (!collapsed) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    for (rowIdx in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            for (colIdx in 0..1) {
                                val slotIdx = rowIdx * 2 + colIdx
                                val itemId = slots.getOrNull(slotIdx)
                                val item = itemId?.let { engine.resolveItemById(it, itemsById) }
                                val qty = itemId?.let { invMap[it] ?: 0 } ?: 0
                                val isPicking = editingSlot == slotIdx

                                Surface(
                                    color = DuaDuniaColors.Background,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPicking) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.BorderSubtle
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (item != null) {
                                            TextButton(
                                                onClick = { onUseItem(item.id) },
                                                enabled = qty > 0,
                                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 36.dp)
                                            ) {
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Text(
                                                        text = item.name,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = if (qty > 0) DuaDuniaColors.TextPrimary else DuaDuniaColors.TextSecondary,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "Stok: ${formatCompactNumber(qty)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (qty > 0) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Error,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { editingSlot = if (isPicking) null else slotIdx },
                                                contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 36.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = null,
                                                    tint = DuaDuniaColors.TextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Slot ${slotIdx + 1}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DuaDuniaColors.TextSecondary,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        TextButton(
                                            onClick = { editingSlot = if (isPicking) null else slotIdx },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                                        ) {
                                            if (isPicking) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = "Tutup pilihan",
                                                    tint = DuaDuniaColors.TextSecondary,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                            } else {
                                                Text(
                                                    text = "Atur",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DuaDuniaColors.TextSecondary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val activePick = editingSlot
                    if (activePick != null) {
                        Surface(
                            color = DuaDuniaColors.Background,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Pilih item untuk Slot #${activePick + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.RealWorldAccent,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (slots.getOrNull(activePick) != null) {
                                            TextButton(
                                                onClick = {
                                                    onSetSlot(activePick, null)
                                                    editingSlot = null
                                                },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                                modifier = Modifier.defaultMinSize(minHeight = 28.dp)
                                            ) {
                                                Text("Kosongkan", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.Error)
                                            }
                                        }
                                        TextButton(
                                            onClick = { editingSlot = null },
                                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp),
                                            modifier = Modifier.defaultMinSize(minHeight = 28.dp)
                                        ) {
                                            Text("Tutup", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                        }
                                    }
                                }

                                if (usableInventory.isEmpty()) {
                                    Text(
                                        text = "Tidak ada ramuan, gulungan, makanan, atau kristal habis pakai di tas.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                } else {
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        usableInventory.forEach { (entry, item) ->
                                            OutlinedButton(
                                                onClick = {
                                                    onSetSlot(activePick, item.id)
                                                    editingSlot = null
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                                            ) {
                                                Text(
                                                    text = "${item.name} (×${formatCompactNumber(entry.quantity)})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DuaDuniaColors.TextPrimary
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
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DebugMenuDialog(
    currentLevel: Int,
    currentMoney: Long,
    currentEnergy: Int,
    maxEnergy: Int,
    onApply: (Int, Long, Int) -> Unit,
    onDismiss: () -> Unit
) {
    var levelText by remember(currentLevel) { mutableStateOf(currentLevel.toString()) }
    var moneyText by remember(currentMoney) { mutableStateOf(currentMoney.toString()) }
    var energyText by remember(currentEnergy) { mutableStateOf(currentEnergy.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DuaDuniaColors.Surface,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Build,
                    contentDescription = null,
                    tint = DuaDuniaColors.RealWorldAccent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Menu Pengembang (Pengujian)",
                    style = MaterialTheme.typography.titleMedium
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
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
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            levelText = "100"
                            moneyText = "50000000"
                            energyText = maxEnergy.toString()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Text("Lv 100", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            levelText = "500"
                            moneyText = "5000000000"
                            energyText = maxEnergy.toString()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Text("Lv 500", style = MaterialTheme.typography.labelSmall)
                    }
                    OutlinedButton(
                        onClick = {
                            levelText = "1000"
                            moneyText = "500000000000"
                            energyText = maxEnergy.toString()
                        },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Text("Lv 1000", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.RealWorldAccent)
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lv = (levelText.toIntOrNull() ?: currentLevel).coerceIn(1, ScaleConfig.MAX_HERO_LEVEL)
                    val mon = (moneyText.toLongOrNull() ?: currentMoney).coerceAtLeast(0L)
                    val eng = (energyText.toIntOrNull() ?: currentEnergy).coerceIn(0, ScaleConfig.HARD_MAX_ENERGY_CAP)
                    onApply(lv, mon, eng)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.RealWorldAccent,
                    contentColor = DuaDuniaColors.Background
                ),
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Terapkan")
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

