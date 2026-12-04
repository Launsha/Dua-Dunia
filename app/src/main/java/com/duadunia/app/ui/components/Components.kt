package com.duadunia.app.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.TimeOfDay
import com.duadunia.app.config.WeatherType
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.data.backup.SaveImportPreview
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.engine.getQuickBarSlots
import com.duadunia.app.engine.resolveItemById
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.AppSubScreen
import com.duadunia.app.ui.viewmodel.MainTab
import com.duadunia.app.ui.viewmodel.TabAttentionBadges
import com.duadunia.app.ui.viewmodel.ToastEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

private data class BuffBadge(
    val icon: ImageVector,
    val label: String,
    val color: Color
)

data class SubTabOption(
    val key: String,
    val label: String,
    val hasBadge: Boolean = false
)

@Composable
fun PressScaleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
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
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
    ) {
        content()
    }
}

@Composable
fun ScreenTitleHeader(
    title: String,
    subtitle: String? = null,
    accentColor: Color,
    trailingBadge: String? = null,
    onBackClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (onBackClick != null) {
            Surface(
                onClick = onBackClick,
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Kembali",
                        tint = DuaDuniaColors.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = DuaDuniaColors.TextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (!trailingBadge.isNullOrBlank()) {
            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle)
            ) {
                Text(
                    text = trailingBadge,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = accentColor,
                    maxLines = 1,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                )
            }
        }
    }
}

@Composable
fun SubTabChipRow(
    options: List<SubTabOption>,
    selectedKey: String,
    accentColor: Color,
    selectedTextColor: Color = DuaDuniaColors.Background,
    onSelect: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(options, key = { it.key }) { option ->
            val active = option.key == selectedKey
            Surface(
                onClick = { onSelect(option.key) },
                color = if (active) accentColor else DuaDuniaColors.Surface,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (active) accentColor else DuaDuniaColors.BorderSubtle
                ),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = option.label,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                        color = if (active) selectedTextColor else DuaDuniaColors.TextSecondary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (option.hasBadge) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (active) selectedTextColor else accentColor)
                        )
                    }
                }
            }
        }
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
    subScreen: AppSubScreen = AppSubScreen.NONE,
    badges: TabAttentionBadges = TabAttentionBadges(),
    onLogClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onNewGameClick: () -> Unit
) {
    val safeMaxEnergy = max(1, maxEnergy)
    val isLowEnergy = energy <= min(20, max(1, safeMaxEnergy / 5))
    val barColor = if (isLowEnergy) DuaDuniaColors.Error else accentColor
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val twoRowMode = config.screenWidthDp < 440 || fontScale > 1.15f
    val horizontalPadding = if (config.screenWidthDp < 360) 10.dp else 14.dp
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
            if (twoRowMode) {
                // Row 1: Day/Tier + Money Chip + Log + Settings + New Game (all >= 48dp)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = horizontalPadding, end = horizontalPadding, top = 6.dp, bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Hari",
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Hr $day",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "T$heroTier·Lv${player.heroLevel}${if (player.rebirthCount > 0) "·R${player.rebirthCount}" else ""}",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.FantasyAccent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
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
                                text = moneyCompactFormatted,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    TopBarIconAction(
                        icon = Icons.Default.MenuBook,
                        contentDescription = "Catatan dan Tujuan",
                        active = subScreen == AppSubScreen.LOG,
                        accent = DuaDuniaColors.FantasyAccent,
                        hasBadge = badges.log,
                        badgeColor = DuaDuniaColors.FantasyAccent,
                        onClick = onLogClick
                    )
                    TopBarIconAction(
                        icon = Icons.Default.Settings,
                        contentDescription = "Pengaturan dan Cadangan",
                        active = subScreen == AppSubScreen.SETTINGS,
                        accent = DuaDuniaColors.RealWorldAccent,
                        hasBadge = badges.settings,
                        badgeColor = DuaDuniaColors.RealWorldAccent,
                        onClick = onSettingsClick
                    )
                    TopBarIconAction(
                        icon = Icons.Default.RestartAlt,
                        contentDescription = "Permainan Baru",
                        active = false,
                        accent = DuaDuniaColors.Error,
                        hasBadge = false,
                        badgeColor = DuaDuniaColors.Error,
                        onClick = onNewGameClick
                    )
                }

                // Row 2: Full-width Energy readout (never clipped) + Progress bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = horizontalPadding, end = horizontalPadding, bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Energi",
                            tint = barColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = "Energi $energy/$safeMaxEnergy",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isLowEnergy) DuaDuniaColors.Error else DuaDuniaColors.TextPrimary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    LinearProgressIndicator(
                        progress = { (energy.toFloat() / safeMaxEnergy).coerceIn(0f, 1f) },
                        color = barColor,
                        trackColor = DuaDuniaColors.Surface,
                        modifier = Modifier
                            .weight(1f)
                            .height(7.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            } else {
                // Single-row desktop/wide phone layout
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPadding, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.CalendarToday,
                                contentDescription = "Hari",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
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

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Energi",
                                    tint = barColor,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Energi $energy/$safeMaxEnergy",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isLowEnergy) DuaDuniaColors.Error else DuaDuniaColors.TextPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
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

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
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
                                text = moneyFormatted,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    TopBarIconAction(
                        icon = Icons.Default.MenuBook,
                        contentDescription = "Catatan dan Tujuan",
                        active = subScreen == AppSubScreen.LOG,
                        accent = DuaDuniaColors.FantasyAccent,
                        hasBadge = badges.log,
                        badgeColor = DuaDuniaColors.FantasyAccent,
                        onClick = onLogClick
                    )
                    TopBarIconAction(
                        icon = Icons.Default.Settings,
                        contentDescription = "Pengaturan dan Cadangan",
                        active = subScreen == AppSubScreen.SETTINGS,
                        accent = DuaDuniaColors.RealWorldAccent,
                        hasBadge = badges.settings,
                        badgeColor = DuaDuniaColors.RealWorldAccent,
                        onClick = onSettingsClick
                    )
                    TopBarIconAction(
                        icon = Icons.Default.RestartAlt,
                        contentDescription = "Permainan Baru",
                        active = false,
                        accent = DuaDuniaColors.Error,
                        hasBadge = false,
                        badgeColor = DuaDuniaColors.Error,
                        onClick = onNewGameClick
                    )
                }
            }

            if (buffs.isNotEmpty()) {
                LazyRow(
                    contentPadding = PaddingValues(start = horizontalPadding, end = horizontalPadding, bottom = 6.dp),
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
            HorizontalDivider(color = DuaDuniaColors.BorderSubtle)
        }
    }
}

@Composable
private fun TopBarIconAction(
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    accent: Color,
    hasBadge: Boolean,
    badgeColor: Color,
    onClick: () -> Unit
) {
    Box(modifier = Modifier.size(48.dp)) {
        IconButton(
            onClick = onClick,
            modifier = Modifier
                .size(48.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(if (active) accent.copy(alpha = 0.18f) else DuaDuniaColors.Surface)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = if (active || hasBadge) accent else DuaDuniaColors.TextSecondary,
                modifier = Modifier.size(21.dp)
            )
        }
        if (hasBadge) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
            )
        }
    }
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
    onOpenQuickRecovery: (() -> Unit)? = null,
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
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = null,
                        tint = DuaDuniaColors.RealWorldAccent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Bilah Cepat",
                        style = MaterialTheme.typography.labelLarge,
                        color = DuaDuniaColors.TextPrimary,
                        maxLines = 1
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (onOpenQuickRecovery != null) {
                        Surface(
                            onClick = onOpenQuickRecovery,
                            color = Color(0xFF4ADE80).copy(alpha = 0.16f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF4ADE80).copy(alpha = 0.45f)),
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = "Pemulihan HP",
                                    tint = Color(0xFF4ADE80),
                                    modifier = Modifier.size(15.dp)
                                )
                                Icon(
                                    imageVector = Icons.Default.Bolt,
                                    contentDescription = "Pemulihan Energi",
                                    tint = DuaDuniaColors.RealWorldAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Pulihkan",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF4ADE80),
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    Surface(
                        onClick = {
                            if (!collapsed) editingSlot = null
                            onToggleCollapse()
                        },
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = if (collapsed) "Buka" else "Tutup",
                                style = MaterialTheme.typography.labelMedium,
                                color = DuaDuniaColors.TextSecondary,
                                maxLines = 1
                            )
                            Icon(
                                imageVector = if (collapsed) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                                contentDescription = null,
                                tint = DuaDuniaColors.TextSecondary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            if (!collapsed) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    for (rowIdx in 0..1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            for (colIdx in 0..1) {
                                val slotIdx = rowIdx * 2 + colIdx
                                val itemId = slots.getOrNull(slotIdx)
                                val item = itemId?.let { engine.resolveItemById(it, itemsById) }
                                val qty = itemId?.let { invMap[it] ?: 0 } ?: 0
                                val isPicking = editingSlot == slotIdx

                                Surface(
                                    color = DuaDuniaColors.Surface,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isPicking) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.BorderSubtle
                                    ),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 6.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        if (item != null) {
                                            TextButton(
                                                onClick = { onUseItem(item.id) },
                                                enabled = qty > 0,
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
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
                                                        text = "×${formatCompactNumber(qty)}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (qty > 0) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.Error,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        } else {
                                            TextButton(
                                                onClick = { editingSlot = if (isPicking) null else slotIdx },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .defaultMinSize(minHeight = 48.dp)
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
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { editingSlot = if (isPicking) null else slotIdx },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isPicking) Icons.Default.Close else Icons.Default.Settings,
                                                contentDescription = "Atur Slot ${slotIdx + 1}",
                                                tint = DuaDuniaColors.TextSecondary,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    val activePick = editingSlot
                    if (activePick != null) {
                        Surface(
                            color = DuaDuniaColors.Surface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = "Pilih item Slot #${activePick + 1}",
                                        style = MaterialTheme.typography.labelMedium,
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
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Text("Kosongkan", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.Error)
                                            }
                                        }
                                        TextButton(
                                            onClick = { editingSlot = null },
                                            modifier = Modifier.defaultMinSize(minHeight = 48.dp)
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
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        usableInventory.forEach { (entry, item) ->
                                            OutlinedButton(
                                                onClick = {
                                                    onSetSlot(activePick, item.id)
                                                    editingSlot = null
                                                },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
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

@Composable
fun UnifiedBottomDock(
    player: PlayerEntity,
    inventory: List<InventoryEntity>,
    itemsById: Map<String, ItemEntity>,
    engine: GameEngine,
    activeTab: MainTab,
    badges: TabAttentionBadges,
    activeAccent: Color,
    onUseQuickItem: (String) -> Unit,
    onSetQuickSlot: (Int, String?) -> Unit,
    onToggleQuickCollapse: () -> Unit,
    onOpenQuickRecovery: () -> Unit,
    onSelectTab: (MainTab) -> Unit,
    onMeasuredHeightDp: (Dp) -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    Surface(
        color = DuaDuniaColors.Surface,
        tonalElevation = 4.dp,
        shadowElevation = 8.dp,
        modifier = modifier
            .fillMaxWidth()
            .onSizeChanged { size ->
                val heightDp = with(density) { size.height.toDp() }
                onMeasuredHeightDp(heightDp)
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            HorizontalDivider(color = DuaDuniaColors.BorderSubtle)
            QuickBar(
                player = player,
                inventory = inventory,
                itemsById = itemsById,
                engine = engine,
                onUseItem = onUseQuickItem,
                onSetSlot = onSetQuickSlot,
                onToggleCollapse = onToggleQuickCollapse,
                onOpenQuickRecovery = onOpenQuickRecovery,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
            NavigationBar(
                containerColor = DuaDuniaColors.Surface,
                tonalElevation = 0.dp
            ) {
                val items = listOf(
                    Triple(MainTab.REAL, "Nyata", Icons.Default.Work),
                    Triple(MainTab.FANTASY, "Fantasi", Icons.Default.Shield),
                    Triple(MainTab.RELATIONSHIPS, "Hubungan", Icons.Default.Favorite),
                    Triple(MainTab.INVENTORY, "Inventori", Icons.Default.Backpack)
                )
                items.forEach { (tab, label, icon) ->
                    val selected = activeTab == tab
                    val tabAccent = when (tab) {
                        MainTab.FANTASY -> DuaDuniaColors.FantasyAccent
                        MainTab.RELATIONSHIPS -> Color(0xFFFB7185)
                        else -> activeAccent
                    }
                    val hasAlert = when (tab) {
                        MainTab.REAL -> badges.real
                        MainTab.FANTASY -> badges.fantasy
                        MainTab.RELATIONSHIPS -> badges.relationships
                        MainTab.INVENTORY -> badges.inventory
                    }
                    NavigationBarItem(
                        selected = selected,
                        onClick = { onSelectTab(tab) },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        icon = {
                            Box {
                                Icon(imageVector = icon, contentDescription = label)
                                if (hasAlert) {
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(tabAccent)
                                    )
                                }
                            }
                        },
                        label = {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = tabAccent,
                            selectedTextColor = tabAccent,
                            unselectedIconColor = DuaDuniaColors.TextSecondary,
                            unselectedTextColor = DuaDuniaColors.TextSecondary,
                            indicatorColor = tabAccent.copy(alpha = 0.14f)
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun ToastStackOverlay(
    toasts: List<ToastEntry>,
    accentColor: Color,
    bottomOffsetDp: Dp,
    onDismissToast: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    if (toasts.isEmpty()) return
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = bottomOffsetDp + 8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        toasts.forEach { toast ->
            val borderCol = if (toast.isError) DuaDuniaColors.Error else accentColor
            Surface(
                color = DuaDuniaColors.Surface.copy(alpha = 0.96f),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, borderCol.copy(alpha = 0.6f)),
                shadowElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = toast.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = if (toast.isError) Color(0xFFFECACA) else DuaDuniaColors.TextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    IconButton(
                        onClick = { onDismissToast(toast.id) },
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Tutup notifikasi",
                            tint = DuaDuniaColors.TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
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
fun LoadingStateCard(
    message: String = "Memuat data permainan...",
    modifier: Modifier = Modifier
) {
    Surface(
        color = DuaDuniaColors.Surface,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = DuaDuniaColors.RealWorldAccent
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = DuaDuniaColors.TextSecondary
            )
        }
    }
}

@Composable
fun ErrorStateCard(
    title: String = "Terjadi Kesalahan",
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DuaDuniaColors.Error.copy(alpha = 0.14f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.Error.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.ErrorOutline,
                contentDescription = null,
                tint = DuaDuniaColors.Error,
                modifier = Modifier.size(20.dp)
            )
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFFECACA)
                )
                Text(
                    text = message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFFFECACA)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BackupReminderBanner(
    daysSinceExport: Int,
    onExportNow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DuaDuniaColors.RealWorldAccent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Warning,
                    contentDescription = null,
                    tint = DuaDuniaColors.RealWorldAccent,
                    modifier = Modifier.size(20.dp)
                )
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Pengingat Cadangan Data",
                        style = MaterialTheme.typography.labelLarge,
                        color = DuaDuniaColors.TextPrimary
                    )
                    Text(
                        text = "Belum ekspor selama $daysSinceExport hari. Ekspor ke Downloads / Drive.",
                        style = MaterialTheme.typography.labelSmall,
                        color = DuaDuniaColors.TextSecondary
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Tutup pengingat",
                        tint = DuaDuniaColors.TextSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            PressScaleButton(
                onClick = onExportNow,
                colors = ButtonDefaults.buttonColors(
                    containerColor = DuaDuniaColors.RealWorldAccent,
                    contentColor = DuaDuniaColors.Background
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ekspor Sekarang", maxLines = 1)
            }
        }
    }
}

@Composable
fun DuaDuniaTitleScreen(
    engine: GameEngine,
    pendingImportPreview: SaveImportPreview?,
    pendingImportError: String?,
    onStartAdventure: () -> Unit,
    onPickImportFile: () -> Unit,
    onOpenSettings: () -> Unit,
    onConfirmImport: () -> Unit,
    onCancelImportPreview: () -> Unit
) {
    val dateFormatter = remember { SimpleDateFormat("dd MMM HH:mm", Locale.US) }
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val stackButtons = config.screenWidthDp < 400 || fontScale > 1.15f

    Surface(
        color = DuaDuniaColors.Background,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            // Top-right Settings Gear reachable even on Title Screen
            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(12.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(DuaDuniaColors.Surface)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Pengaturan dan Cadangan",
                    tint = DuaDuniaColors.TextSecondary
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 68.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Surface(
                    color = DuaDuniaColors.Surface,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, DuaDuniaColors.RealWorldAccent.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = null,
                            tint = DuaDuniaColors.RealWorldAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "CATATAN HIDUP & PEDANG SIHIR",
                            style = MaterialTheme.typography.labelSmall,
                            color = DuaDuniaColors.RealWorldAccent
                        )
                    }
                }

                Text(
                    text = "Dua Dunia",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = DuaDuniaColors.TextPrimary
                )

                Text(
                    text = "Cari nafkah di Dunia Nyata untuk membekali pahlawanmu, lalu taklukkan 20 alam Pedang & Sihir hingga Level 1000. Satu kolam energi untuk setiap pilihan.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = DuaDuniaColors.TextSecondary
                )

                if (stackButtons) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PressScaleButton(
                            onClick = onStartAdventure,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.RealWorldAccent,
                                contentColor = DuaDuniaColors.Background
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mulai Petualangan", maxLines = 1)
                        }
                        PressScaleButton(
                            onClick = onPickImportFile,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.Surface,
                                contentColor = DuaDuniaColors.TextPrimary
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Default.Upload,
                                contentDescription = null,
                                tint = DuaDuniaColors.FantasyAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Impor Simpanan", maxLines = 1)
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        PressScaleButton(
                            onClick = onStartAdventure,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.RealWorldAccent,
                                contentColor = DuaDuniaColors.Background
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(imageVector = Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Mulai Petualangan", maxLines = 1)
                        }

                        PressScaleButton(
                            onClick = onPickImportFile,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = DuaDuniaColors.Surface,
                                contentColor = DuaDuniaColors.TextPrimary
                            ),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Upload,
                                contentDescription = null,
                                tint = DuaDuniaColors.FantasyAccent,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Impor Simpanan", maxLines = 1)
                        }
                    }
                }

                if (pendingImportError != null) {
                    ErrorStateCard(title = "Impor Gagal", message = pendingImportError)
                }

                if (pendingImportPreview != null) {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, DuaDuniaColors.FantasyAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Pratinjau Simpanan yang Akan Dimuat",
                                style = MaterialTheme.typography.titleSmall,
                                color = DuaDuniaColors.FantasyAccent
                            )
                            Text(
                                text = "Level ${pendingImportPreview.heroLevel} (Tier ${pendingImportPreview.tier}: ${pendingImportPreview.tierName})",
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextPrimary
                            )
                            Text(
                                text = "Hari ke-${pendingImportPreview.day} • ${engine.formatCompactRupiah(pendingImportPreview.money)} • ${dateFormatter.format(Date(pendingImportPreview.timestamp))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.RealWorldAccent
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onCancelImportPreview,
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Batal")
                                }
                                Button(
                                    onClick = onConfirmImport,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = DuaDuniaColors.FantasyAccent,
                                        contentColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .defaultMinSize(minHeight = 48.dp)
                                ) {
                                    Text("Muat Simpanan")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
