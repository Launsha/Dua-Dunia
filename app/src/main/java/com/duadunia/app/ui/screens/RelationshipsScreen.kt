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
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PersonRemove
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.PartnerMood
import com.duadunia.app.config.RelationshipCatalog
import com.duadunia.app.config.RelationshipConfig
import com.duadunia.app.config.RelationshipStage
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.RelationshipProgressState
import com.duadunia.app.engine.getBusinessDef
import com.duadunia.app.engine.getHomeState
import com.duadunia.app.engine.getOwnedBusinesses
import com.duadunia.app.engine.getRelationshipBenefits
import com.duadunia.app.engine.parseRelConflict
import com.duadunia.app.engine.parseRelScene
import com.duadunia.app.engine.parseRelationshipsMap
import com.duadunia.app.engine.resolveItemById
import com.duadunia.app.ui.components.EmptyStateCard
import com.duadunia.app.ui.components.LoadingStateCard
import com.duadunia.app.ui.components.PressScaleButton
import com.duadunia.app.ui.components.ScreenTitleHeader
import com.duadunia.app.ui.components.SubTabChipRow
import com.duadunia.app.ui.components.SubTabOption
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.viewmodel.GameUiState

private enum class RelFilter(val shortLabel: String) {
    ALL("Semua"),
    REAL("Nyata"),
    FANTASY("Fantasi"),
    PARTNERS("Pasangan")
}

private val RoseAccent = Color(0xFFFB7185)
private val EmeraldText = Color(0xFF10B981)
private val SkyText = Color(0xFF60A5FA)
private val VioletText = Color(0xFFA78BFA)
private val AmberText = Color(0xFFF59E0B)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RelationshipsScreen(
    uiState: GameUiState,
    engine: GameEngine,
    onChat: (String) -> Unit,
    onGiveGift: (String, String) -> Unit,
    onGoOnDate: (String, String) -> Unit,
    onHelpQuest: (String) -> Unit,
    onConfess: (String) -> Unit,
    onBreakUp: (String) -> Unit,
    onToggleHomeLiving: (String) -> Unit,
    onAssignBusiness: (String, BusinessId?) -> Unit,
    onResolveConflict: (String) -> Unit,
    onClearScene: () -> Unit,
    selectedSubTabKey: String = "ALL",
    onSelectSubTab: (String) -> Unit = {},
    listState: LazyListState = rememberLazyListState(),
    bottomPadding: Dp = 16.dp
) {
    val filter = RelFilter.entries.find { it.name == selectedSubTabKey } ?: RelFilter.ALL
    var giftPickerCharId by remember { mutableStateOf<String?>(null) }
    var datePickerCharId by remember { mutableStateOf<String?>(null) }
    var expandedStoryCharId by remember { mutableStateOf<String?>(null) }
    val config = LocalConfiguration.current
    val fontScale = LocalDensity.current.fontScale
    val narrowLayout = config.screenWidthDp < 360 || fontScale > 1.15f

    val player = uiState.player
    val rels = remember(player.relationshipsJson) {
        parseRelationshipsMap(player.relationshipsJson)
    }
    val benefits = remember(player.relationshipsJson, player.heroLevel, player.homeJson, player.businessesJson) {
        engine.getRelationshipBenefits(player)
    }
    val conflict = remember(player.pendingRelConflictJson) {
        parseRelConflict(player.pendingRelConflictJson)
    }
    val scene = remember(player.lastRelSceneJson) {
        parseRelScene(player.lastRelSceneJson)
    }
    val homeState = remember(player.homeJson) {
        engine.getHomeState(player)
    }
    val ownedBusinesses = remember(player.businessesJson) {
        engine.getOwnedBusinesses(player)
    }
    val todayDates = if (player.dateDay == player.day) player.datesTodayCount else 0
    val maxHomeSlots = RelationshipCatalog.homeMaxPartnerSlots(homeState.tier?.key)

    val giftableItems: List<Pair<ItemEntity, Int>> = remember(uiState.inventory, uiState.itemsById) {
        uiState.inventory.mapNotNull { entry ->
            val item = engine.resolveItemById(entry.itemId, uiState.itemsById)
            if (item != null && entry.quantity > 0) item to entry.quantity else null
        }
    }

    val filteredChars = remember(filter, rels) {
        RelationshipCatalog.CHARACTERS.filter { char ->
            when (filter) {
                RelFilter.ALL -> true
                RelFilter.REAL -> char.world == "REAL"
                RelFilter.FANTASY -> char.world == "FANTASY"
                RelFilter.PARTNERS -> rels[char.id]?.isPartner == true
            }
        }
    }

    val subTabOptions = remember(benefits.partnerCount, conflict) {
        RelFilter.entries.map { tab ->
            val label = when (tab) {
                RelFilter.ALL -> "${tab.shortLabel} (${RelationshipCatalog.CHARACTERS.size})"
                RelFilter.PARTNERS -> "${tab.shortLabel} (${benefits.partnerCount})"
                else -> tab.shortLabel
            }
            SubTabOption(
                key = tab.name,
                label = label,
                hasBadge = tab == RelFilter.PARTNERS && conflict != null
            )
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        ScreenTitleHeader(
            title = "Hubungan & Romansa",
            subtitle = "Dewasa (18+) · Tetap melajang selalu sah",
            accentColor = RoseAccent,
            trailingBadge = if (benefits.partnerCount == 0) {
                "Lajang (0/${benefits.maxPartners})"
            } else {
                "Pasangan ${benefits.partnerCount}/${benefits.maxPartners}"
            }
        )

        SubTabChipRow(
            options = subTabOptions,
            selectedKey = filter.name,
            accentColor = RoseAccent,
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
                item { LoadingStateCard(message = "Memuat daftar karakter...") }
                return@LazyColumn
            }

            // 1. Benefits Summary Card
            item {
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
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Manfaat & Harmoni Pasangan",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = RoseAccent
                            )
                            Text(
                                text = "Kencan: $todayDates/${RelationshipConfig.MAX_DATES_PER_DAY}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }

                        HorizontalDivider(color = DuaDuniaColors.BorderSubtle)

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BenefitTile(
                                    title = "Pulih HP (Tabib)",
                                    value = "+${benefits.hpRecoveryBonusPct}% (Maks ${RelationshipConfig.HEALER_HP_RECOVERY_PCT_CAP}%)",
                                    valueColor = EmeraldText,
                                    modifier = Modifier.weight(1f)
                                )
                                BenefitTile(
                                    title = "Harga Jual (Pedagang)",
                                    value = "+${benefits.sellPriceBonusPct}% (Maks ${RelationshipConfig.MERCHANT_SELL_PCT_CAP}%)",
                                    valueColor = AmberText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BenefitTile(
                                    title = "Pertahanan (Ksatria)",
                                    value = "+${benefits.defenseBonus} DEF",
                                    valueColor = SkyText,
                                    modifier = Modifier.weight(1f)
                                )
                                BenefitTile(
                                    title = "Bonus XP (Penyihir)",
                                    value = "+${benefits.xpBonusPct}% (Maks ${RelationshipConfig.MAGE_XP_PCT_CAP}%)",
                                    valueColor = VioletText,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                BenefitTile(
                                    title = "Masakan (Koki)",
                                    value = "+${benefits.mealWinBonusPct}% Menang · +${benefits.mealHpBuffBonus} Serap",
                                    valueColor = AmberText,
                                    modifier = Modifier.weight(1f)
                                )
                                BenefitTile(
                                    title = "Harmoni & Rumah",
                                    value = "${benefits.synergyPairCount} Cocok · ${benefits.homeLivingCount} di Rumah",
                                    valueColor = RoseAccent,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }

            // 2. Pending Conflict / Jealousy Card (also handled as non-dismissible modal via PopupHost)
            if (conflict != null) {
                item {
                    Surface(
                        color = Color(0xFF28151D),
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${if (conflict.type == "JEALOUSY") "Peristiwa Kecemburuan" else "Perbedaan Kepribadian"} · Hari ke-${conflict.createdDay}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFFDA4AF),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = conflict.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color(0xFFFFF1F2)
                            )
                            Text(
                                text = conflict.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFFECDD3)
                            )
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onResolveConflict("TALK") },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = "Bicara (-${RelationshipConfig.CONFLICT_TALK_ENERGY}E)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextPrimary
                                    )
                                }
                                PressScaleButton(
                                    onClick = { onResolveConflict("GIFT") },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoseAccent.copy(alpha = 0.28f),
                                        contentColor = Color(0xFFFFE4E6)
                                    )
                                ) {
                                    Text(
                                        text = "Hadiah (${engine.formatCompactRupiah(RelationshipConfig.CONFLICT_GIFT_MONEY)})",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onResolveConflict("APOLOGIZE") },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                                ) {
                                    Text(
                                        text = "Minta Maaf (-${RelationshipConfig.CONFLICT_APOLOGIZE_ENERGY}E)",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Last Wholesome Scene Card
            if (scene != null) {
                item {
                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(text = scene.avatarEmoji, fontSize = 24.sp)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = scene.title,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DuaDuniaColors.TextPrimary
                                        )
                                        Text(
                                            text = "Hari ke-${scene.day}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.TextSecondary
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = onClearScene,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = "Tutup kartu adegan",
                                        tint = DuaDuniaColors.TextSecondary
                                    )
                                }
                            }
                            Text(
                                text = scene.text,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextPrimary
                            )
                        }
                    }
                }
            }

            // 4. Empty Partners Notice
            if (filteredChars.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.FavoriteBorder,
                        title = "Belum ada Pasangan aktif",
                        message = "Tetap melajang adalah pilihan sah. Atau jalin kedekatan hingga tahap Dekat (40+ Afeksi) lalu nyatakan perasaanmu!"
                    )
                }
            } else {
                // 5. Character Cards
                items(filteredChars, key = { it.id }) { char ->
                    val progress = rels[char.id] ?: RelationshipProgressState(char.id)
                    val affection = progress.affection
                    val isPartner = progress.isPartner
                    val mood = progress.mood
                    val stage = RelationshipCatalog.stageFor(affection, isPartner)
                    val metToday = progress.lastMetDay >= player.day
                    val datedToday = progress.lastDateDay >= player.day
                    val chapterDone = progress.chapterUnlocked
                    val nextChapter = char.chapters.getOrNull(chapterDone)

                    val nextChapterMinAff = nextChapter?.let {
                        RelationshipCatalog.minAffectionForStage(it.requiredStage)
                    } ?: 100
                    val canDoChapter = nextChapter != null &&
                        !metToday &&
                        if (nextChapter.requiredStage == RelationshipStage.PARTNER) {
                            isPartner || affection >= nextChapterMinAff
                        } else {
                            affection >= nextChapterMinAff
                        }

                    val nextEventText = when {
                        isPartner && nextChapter != null -> "Bab ${nextChapter.chapter}/5: ${nextChapter.questTitle}"
                        isPartner -> "Seluruh 5 bab selesai · Jaga kebahagiaan pasangan"
                        affection >= RelationshipConfig.CONFESSION_MIN_AFFECTION ->
                            "Siap Nyatakan Perasaan (${RelationshipConfig.CONFESSION_ACCEPT_AFFECTION}+ untuk peluang diterima)"
                        nextChapter != null -> "Bab ${nextChapter.chapter}/5: ${nextChapter.questTitle} (Min $nextChapterMinAff Afeksi)"
                        else -> "Tingkatkan Afeksi dengan obrolan, hadiah & kencan"
                    }

                    val giftOpen = giftPickerCharId == char.id
                    val dateOpen = datePickerCharId == char.id
                    val storyOpen = expandedStoryCharId == char.id
                    val worldLabel = if (char.world == "REAL") "Dunia Nyata" else "Fantasi"
                    val progressBarColor = when {
                        isPartner -> RoseAccent
                        char.world == "FANTASY" -> DuaDuniaColors.FantasyAccent
                        else -> DuaDuniaColors.RealWorldAccent
                    }

                    Surface(
                        color = DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isPartner) RoseAccent.copy(alpha = 0.4f) else DuaDuniaColors.BorderSubtle
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Identity Header
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DuaDuniaColors.Background)
                                    ) {
                                        Text(text = char.avatarEmoji, fontSize = 24.sp)
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = char.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = DuaDuniaColors.TextPrimary,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${char.age} thn · ${char.gender} · $worldLabel",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.TextSecondary
                                        )
                                        Text(
                                            text = char.occupation,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = DuaDuniaColors.TextPrimary.copy(alpha = 0.85f)
                                        )
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = stage.labelId,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = when {
                                            isPartner -> RoseAccent
                                            stage == RelationshipStage.CLOSE || stage == RelationshipStage.SWEETHEART -> AmberText
                                            else -> DuaDuniaColors.TextPrimary
                                        }
                                    )
                                    Text(
                                        text = "Hati: ${mood.labelId}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Medium,
                                        color = when (mood) {
                                            PartnerMood.HAPPY -> EmeraldText
                                            PartnerMood.UPSET -> DuaDuniaColors.Error
                                            PartnerMood.NEUTRAL -> DuaDuniaColors.TextSecondary
                                        }
                                    )
                                }
                            }

                            // Affection Progress
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Afeksi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                    Text(
                                        text = "$affection/100 · Bab $chapterDone/5",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = DuaDuniaColors.TextPrimary
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { (affection / 100f).coerceIn(0f, 1f) },
                                    color = progressBarColor,
                                    trackColor = DuaDuniaColors.Background,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }

                            // Personality, Likes/Dislikes, Benefit & Next Event
                            Text(
                                text = char.personality,
                                style = MaterialTheme.typography.bodyMedium,
                                color = DuaDuniaColors.TextPrimary.copy(alpha = 0.9f)
                            )
                            HorizontalDivider(color = DuaDuniaColors.BorderSubtle)
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Peran (${char.role.labelId}): ${char.role.benefitSummary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                Text(
                                    text = "Suka: ${char.likedGiftTypes.joinToString(", ") { RelationshipCatalog.itemTypeLabel(it) }} · Kurang suka: ${char.dislikedGiftTypes.joinToString(", ") { RelationshipCatalog.itemTypeLabel(it) }}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary
                                )
                                Text(
                                    text = "Berikutnya: $nextEventText",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFFBBF24)
                                )
                                if (char.synergizesWith.isNotEmpty()) {
                                    val synNames = char.synergizesWith.joinToString(", ") { sid ->
                                        RelationshipCatalog.CHARACTER_MAP[sid]?.name ?: sid
                                    }
                                    Text(
                                        text = "Cocok dengan: $synNames",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                }
                            }

                            // Interaction Grid (>= 48dp buttons; stacks cleanly on narrow/scaled screens)
                            val dateDisabled = datedToday || todayDates >= RelationshipConfig.MAX_DATES_PER_DAY
                            if (narrowLayout) {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onChat(char.id) },
                                        enabled = !metToday,
                                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                        border = BorderStroke(1.dp, if (metToday) DuaDuniaColors.BorderSubtle else Color.White.copy(alpha = 0.18f))
                                    ) {
                                        Icon(imageVector = Icons.Default.ChatBubbleOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (metToday) "Sudah Bertemu" else "Ngobrol (-${RelationshipConfig.CHAT_ENERGY_COST}E)", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            datePickerCharId = null
                                            giftPickerCharId = if (giftOpen) null else char.id
                                        },
                                        enabled = !metToday,
                                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                        border = BorderStroke(1.dp, when {
                                            metToday -> DuaDuniaColors.BorderSubtle
                                            giftOpen -> AmberText.copy(alpha = 0.6f)
                                            else -> Color.White.copy(alpha = 0.18f)
                                        })
                                    ) {
                                        Icon(imageVector = Icons.Default.CardGiftcard, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Hadiah (-${RelationshipConfig.GIFT_ENERGY_COST}E)", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            giftPickerCharId = null
                                            datePickerCharId = if (dateOpen) null else char.id
                                        },
                                        enabled = !dateDisabled,
                                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                        border = BorderStroke(1.dp, when {
                                            dateDisabled -> DuaDuniaColors.BorderSubtle
                                            dateOpen -> RoseAccent.copy(alpha = 0.6f)
                                            else -> Color.White.copy(alpha = 0.18f)
                                        })
                                    ) {
                                        Icon(imageVector = Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (datedToday) "Sudah Kencan" else "Ajak Kencan", style = MaterialTheme.typography.labelSmall)
                                    }
                                    if (nextChapter != null) {
                                        PressScaleButton(
                                            onClick = { onHelpQuest(char.id) },
                                            enabled = canDoChapter,
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.FantasyAccent.copy(alpha = 0.24f),
                                                contentColor = Color(0xFFEDE9FE),
                                                disabledContainerColor = DuaDuniaColors.Background,
                                                disabledContentColor = DuaDuniaColors.TextSecondary.copy(alpha = 0.5f)
                                            )
                                        ) {
                                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Misi Bab ${nextChapter.chapter} (-${nextChapter.questEnergyCost}E)", style = MaterialTheme.typography.labelSmall)
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { expandedStoryCharId = if (storyOpen) null else char.id },
                                            modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                        ) {
                                            Text(if (storyOpen) "Tutup Kisah" else "Lihat 5 Bab Kisah", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onChat(char.id) },
                                        enabled = !metToday,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            if (metToday) DuaDuniaColors.BorderSubtle else Color.White.copy(alpha = 0.18f)
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.ChatBubbleOutline,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (metToday) "Sudah Bertemu" else "Ngobrol (-${RelationshipConfig.CHAT_ENERGY_COST}E)",
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = {
                                            datePickerCharId = null
                                            giftPickerCharId = if (giftOpen) null else char.id
                                        },
                                        enabled = !metToday,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                metToday -> DuaDuniaColors.BorderSubtle
                                                giftOpen -> AmberText.copy(alpha = 0.6f)
                                                else -> Color.White.copy(alpha = 0.18f)
                                            }
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CardGiftcard,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = "Hadiah (-${RelationshipConfig.GIFT_ENERGY_COST}E)",
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            giftPickerCharId = null
                                            datePickerCharId = if (dateOpen) null else char.id
                                        },
                                        enabled = !dateDisabled,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                dateDisabled -> DuaDuniaColors.BorderSubtle
                                                dateOpen -> RoseAccent.copy(alpha = 0.6f)
                                                else -> Color.White.copy(alpha = 0.18f)
                                            }
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CalendarMonth,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = if (datedToday) "Sudah Kencan" else "Ajak Kencan",
                                            fontSize = 12.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (nextChapter != null) {
                                        PressScaleButton(
                                            onClick = { onHelpQuest(char.id) },
                                            enabled = canDoChapter,
                                            modifier = Modifier.weight(1f),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = DuaDuniaColors.FantasyAccent.copy(alpha = 0.24f),
                                                contentColor = Color(0xFFEDE9FE),
                                                disabledContainerColor = DuaDuniaColors.Background,
                                                disabledContentColor = DuaDuniaColors.TextSecondary.copy(alpha = 0.5f)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.AutoAwesome,
                                                contentDescription = null,
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = "Misi Bab ${nextChapter.chapter} (-${nextChapter.questEnergyCost}E)",
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    } else {
                                        OutlinedButton(
                                            onClick = { expandedStoryCharId = if (storyOpen) null else char.id },
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp),
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                                        ) {
                                            Text(
                                                text = if (storyOpen) "Tutup Kisah" else "Lihat 5 Bab Kisah",
                                                fontSize = 12.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            // Confession CTA (Close+ and not yet Partner)
                            if (!isPartner && affection >= RelationshipConfig.CONFESSION_MIN_AFFECTION) {
                                PressScaleButton(
                                    onClick = { onConfess(char.id) },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = RoseAccent.copy(alpha = 0.25f),
                                        contentColor = Color(0xFFFFE4E6)
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FavoriteBorder,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "Nyatakan Perasaan (Jadi Pasangan)",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            // Partner Controls: Home Living, Business Helper, Amicable Breakup
                            if (isPartner) {
                                Surface(
                                    color = DuaDuniaColors.Background,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        val canLiveHome = homeState.tier != null && !homeState.upkeepUnpaid
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { onToggleHomeLiving(char.id) },
                                                enabled = canLiveHome,
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                                                border = BorderStroke(
                                                    1.dp,
                                                    when {
                                                        !canLiveHome -> DuaDuniaColors.BorderSubtle
                                                        progress.livesInHome -> EmeraldText.copy(alpha = 0.6f)
                                                        else -> Color.White.copy(alpha = 0.2f)
                                                    }
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Home,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = if (progress.livesInHome) EmeraldText else DuaDuniaColors.TextPrimary
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = when {
                                                        homeState.tier == null -> "Belum Ada Rumah"
                                                        homeState.upkeepUnpaid -> "Bayar Perawatan"
                                                        progress.livesInHome -> "Tinggal (${benefits.homeLivingCount}/$maxHomeSlots)"
                                                        else -> "Ajak Tinggal (${benefits.homeLivingCount}/$maxHomeSlots)"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = if (progress.livesInHome) EmeraldText else DuaDuniaColors.TextPrimary
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = { onBreakUp(char.id) },
                                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                                border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.35f))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PersonRemove,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(14.dp),
                                                    tint = Color(0xFFFDA4AF)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = "Akhiri",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFFDA4AF)
                                                )
                                            }
                                        }

                                        if (ownedBusinesses.isNotEmpty()) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(
                                                    imageVector = Icons.Default.Storefront,
                                                    contentDescription = null,
                                                    tint = AmberText,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = "Bantu Usaha (+${RelationshipConfig.BUSINESS_HELPER_INCOME_PCT}%):",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = DuaDuniaColors.TextSecondary
                                                )
                                            }
                                            FlowRow(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                ownedBusinesses.forEach { biz ->
                                                    val assigned = progress.assignedBusinessId == biz.id
                                                    val bizDef = engine.getBusinessDef(biz.id)
                                                    val label = biz.customName.ifBlank { bizDef?.name ?: biz.id.key }
                                                    Surface(
                                                        onClick = {
                                                            onAssignBusiness(char.id, if (assigned) null else biz.id)
                                                        },
                                                        color = if (assigned) AmberText.copy(alpha = 0.2f) else DuaDuniaColors.Surface,
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (assigned) AmberText.copy(alpha = 0.6f) else DuaDuniaColors.BorderSubtle
                                                        ),
                                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                                    ) {
                                                        Box(
                                                            contentAlignment = Alignment.Center,
                                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                                        ) {
                                                            Text(
                                                                text = if (assigned) "Aktif: $label" else label,
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = if (assigned) Color(0xFFFEF3C7) else DuaDuniaColors.TextPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Inline Gift Picker
                            if (giftOpen) {
                                Surface(
                                    color = DuaDuniaColors.Background,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, AmberText.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Pilih Hadiah dari Tas:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFFEF3C7)
                                            )
                                            TextButton(
                                                onClick = { giftPickerCharId = null },
                                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Text("Tutup", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                            }
                                        }
                                        if (giftableItems.isEmpty()) {
                                            EmptyStateCard(
                                                icon = Icons.Default.CardGiftcard,
                                                title = "Inventori Kosong",
                                                message = "Beli makanan, ramuan, atau kumpulkan bahan terlebih dahulu."
                                            )
                                        } else {
                                            Column(
                                                modifier = Modifier
                                                    .heightIn(max = 220.dp)
                                                    .verticalScroll(rememberScrollState()),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                giftableItems.take(12).forEach { (item, qty) ->
                                                    val liked = char.likedGiftTypes.contains(item.type)
                                                    val disliked = char.dislikedGiftTypes.contains(item.type)
                                                    Surface(
                                                        onClick = {
                                                            onGiveGift(char.id, item.id)
                                                            giftPickerCharId = null
                                                        },
                                                        color = DuaDuniaColors.Surface,
                                                        shape = RoundedCornerShape(10.dp),
                                                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .defaultMinSize(minHeight = 48.dp)
                                                    ) {
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                                            horizontalArrangement = Arrangement.SpaceBetween,
                                                            verticalAlignment = Alignment.CenterVertically
                                                        ) {
                                                            Text(
                                                                text = "${item.name} ×$qty",
                                                                style = MaterialTheme.typography.labelMedium,
                                                                color = DuaDuniaColors.TextPrimary,
                                                                maxLines = 1,
                                                                overflow = TextOverflow.Ellipsis,
                                                                modifier = Modifier.weight(1f)
                                                            )
                                                            Spacer(modifier = Modifier.width(8.dp))
                                                            Text(
                                                                text = when {
                                                                    liked -> "Favorit"
                                                                    disliked -> "Kurang suka"
                                                                    else -> RelationshipCatalog.itemTypeLabel(item.type)
                                                                },
                                                                style = MaterialTheme.typography.labelSmall,
                                                                color = when {
                                                                    liked -> EmeraldText
                                                                    disliked -> DuaDuniaColors.Error
                                                                    else -> DuaDuniaColors.TextSecondary
                                                                }
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Inline Date Picker
                            if (dateOpen) {
                                Surface(
                                    color = DuaDuniaColors.Background,
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.4f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Pilih Aktivitas Kencan:",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFFFFE4E6)
                                            )
                                            TextButton(
                                                onClick = { datePickerCharId = null },
                                                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                            ) {
                                                Text("Tutup", style = MaterialTheme.typography.labelSmall, color = DuaDuniaColors.TextSecondary)
                                            }
                                        }
                                        RelationshipCatalog.DATE_ACTIVITIES.forEach { act ->
                                            val liked = char.likedDateIds.contains(act.id)
                                            Surface(
                                                onClick = {
                                                    onGoOnDate(char.id, act.id)
                                                    datePickerCharId = null
                                                },
                                                color = DuaDuniaColors.Surface,
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .defaultMinSize(minHeight = 48.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = "${act.icon} ${act.name}${if (liked) " · Disukai" else ""}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = if (liked) EmeraldText else DuaDuniaColors.TextPrimary
                                                        )
                                                        Text(
                                                            text = act.subtitle,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = DuaDuniaColors.TextSecondary,
                                                            maxLines = 2,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column(horizontalAlignment = Alignment.End) {
                                                        Text(
                                                            text = engine.formatCompactRupiah(act.moneyCost),
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = AmberText,
                                                            fontWeight = FontWeight.SemiBold
                                                        )
                                                        Text(
                                                            text = "-${act.energyCost}E",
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

                            // Expandable 5-Chapter Story Log
                            if (storyOpen || chapterDone > 0) {
                                if (nextChapter != null) {
                                    TextButton(
                                        onClick = { expandedStoryCharId = if (storyOpen) null else char.id },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text(
                                            text = if (storyOpen) "Sembunyikan catatan bab" else "Baca catatan kisah ($chapterDone/5 Bab terbuka)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = VioletText
                                        )
                                    }
                                }
                                if (storyOpen) {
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
                                            Text(
                                                text = "Tujuan Pribadi: ${char.personalGoal}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DuaDuniaColors.TextSecondary
                                            )
                                            char.chapters.forEach { ch ->
                                                val unlocked = ch.chapter <= chapterDone
                                                HorizontalDivider(color = DuaDuniaColors.BorderSubtle)
                                                Text(
                                                    text = "Bab ${ch.chapter}: ${ch.title} (${if (unlocked) "Selesai" else "Butuh ${ch.requiredStage.labelId}"})",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = DuaDuniaColors.TextPrimary
                                                )
                                                if (unlocked) {
                                                    Text(
                                                        text = ch.storyText,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = DuaDuniaColors.TextSecondary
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

            item { Spacer(modifier = Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun BenefitTile(
    title: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = DuaDuniaColors.Background,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = DuaDuniaColors.TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
