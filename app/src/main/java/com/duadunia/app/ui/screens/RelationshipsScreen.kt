package com.duadunia.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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
import com.duadunia.app.ui.components.PressScaleButton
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
    onClearScene: () -> Unit
) {
    var filter by remember { mutableStateOf(RelFilter.ALL) }
    var giftPickerCharId by remember { mutableStateOf<String?>(null) }
    var datePickerCharId by remember { mutableStateOf<String?>(null) }
    var expandedStoryCharId by remember { mutableStateOf<String?>(null) }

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

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Header & Benefits Summary Card
        item {
            Surface(
                color = DuaDuniaColors.Surface,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Favorite,
                                    contentDescription = null,
                                    tint = RoseAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Hubungan & Romansa",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DuaDuniaColors.TextPrimary
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Semua karakter dewasa (18+) · Tetap melajang selalu pilihan sah",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = if (benefits.partnerCount == 0) {
                                    "Lajang (0/${benefits.maxPartners})"
                                } else {
                                    "Pasangan: ${benefits.partnerCount}/${benefits.maxPartners}"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = DuaDuniaColors.TextPrimary
                            )
                            Text(
                                text = "Kencan: $todayDates/${RelationshipConfig.MAX_DATES_PER_DAY}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DuaDuniaColors.TextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = DuaDuniaColors.BorderSubtle)
                    Spacer(modifier = Modifier.height(10.dp))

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

        // 2. Pending Conflict / Jealousy Card
        if (conflict != null) {
            item {
                Surface(
                    color = Color(0xFF28151D),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onResolveConflict("TALK") },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "Bicara (-${RelationshipConfig.CONFLICT_TALK_ENERGY}E)",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    color = DuaDuniaColors.TextPrimary
                                )
                            }
                            PressScaleButton(
                                onClick = { onResolveConflict("GIFT") },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = RoseAccent.copy(alpha = 0.28f),
                                    contentColor = Color(0xFFFFE4E6)
                                ),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = "Hadiah (${engine.formatCompactRupiah(RelationshipConfig.CONFLICT_GIFT_MONEY)})",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            OutlinedButton(
                                onClick = { onResolveConflict("APOLOGIZE") },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                            ) {
                                Text(
                                    text = "Maaf (-${RelationshipConfig.CONFLICT_APOLOGIZE_ENERGY}E)",
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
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
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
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
                            IconButton(onClick = onClearScene) {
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

        // 4. Filter Tabs
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                RelFilter.entries.forEach { tab ->
                    val selected = filter == tab
                    val label = when (tab) {
                        RelFilter.ALL -> "${tab.shortLabel} (${RelationshipCatalog.CHARACTERS.size})"
                        RelFilter.PARTNERS -> "${tab.shortLabel} (${benefits.partnerCount})"
                        else -> tab.shortLabel
                    }
                    Surface(
                        onClick = { filter = tab },
                        color = if (selected) RoseAccent.copy(alpha = 0.2f) else DuaDuniaColors.Surface,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (selected) RoseAccent.copy(alpha = 0.6f) else DuaDuniaColors.BorderSubtle
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 42.dp)
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                                color = if (selected) Color(0xFFFFE4E6) else DuaDuniaColors.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // 5. Empty Partners Notice
        if (filteredChars.isEmpty()) {
            item {
                Surface(
                    color = DuaDuniaColors.Surface,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Belum ada Pasangan aktif",
                            style = MaterialTheme.typography.titleMedium,
                            color = DuaDuniaColors.TextPrimary
                        )
                        Text(
                            text = "Tetap melajang adalah pilihan sah. Atau jalin kedekatan hingga tahap Dekat (40+ Afeksi) lalu nyatakan perasaanmu!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = DuaDuniaColors.TextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // 6. Character Cards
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
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(
                    1.dp,
                    if (isPartner) RoseAccent.copy(alpha = 0.4f) else DuaDuniaColors.BorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Identity Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = char.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DuaDuniaColors.TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${char.age} thn · ${char.gender} · $worldLabel",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = char.occupation,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DuaDuniaColors.TextPrimary.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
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

                    // 2x2 Main Interaction Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onChat(char.id) },
                            enabled = !metToday,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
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
                                .defaultMinSize(minHeight = 44.dp),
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
                        val dateDisabled = datedToday || todayDates >= RelationshipConfig.MAX_DATES_PER_DAY
                        OutlinedButton(
                            onClick = {
                                giftPickerCharId = null
                                datePickerCharId = if (dateOpen) null else char.id
                            },
                            enabled = !dateDisabled,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 44.dp),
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
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 44.dp),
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
                                    .defaultMinSize(minHeight = 44.dp),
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

                    // Confession CTA (Close+ and not yet Partner)
                    if (!isPartner && affection >= RelationshipConfig.CONFESSION_MIN_AFFECTION) {
                        PressScaleButton(
                            onClick = { onConfess(char.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 44.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RoseAccent.copy(alpha = 0.25f),
                                contentColor = Color(0xFFFFE4E6)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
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
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    val canLiveHome = homeState.tier != null && !homeState.upkeepUnpaid
                                    OutlinedButton(
                                        onClick = { onToggleHomeLiving(char.id) },
                                        enabled = canLiveHome,
                                        modifier = Modifier
                                            .weight(1.2f)
                                            .defaultMinSize(minHeight = 40.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
                                                progress.livesInHome -> "Tinggal (${benefits.homeLivingCount}/$maxHomeSlots)"
                                                else -> "Ajak Tinggal (${benefits.homeLivingCount}/$maxHomeSlots)"
                                            },
                                            fontSize = 11.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            color = if (progress.livesInHome) EmeraldText else DuaDuniaColors.TextPrimary
                                        )
                                    }

                                    OutlinedButton(
                                        onClick = { onBreakUp(char.id) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 40.dp),
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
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
                                            fontSize = 11.sp,
                                            maxLines = 1,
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
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        ownedBusinesses.chunked(2).forEach { pair ->
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                pair.forEach { biz ->
                                                    val assigned = progress.assignedBusinessId == biz.id
                                                    val bizDef = engine.getBusinessDef(biz.id)
                                                    val label = biz.customName.ifBlank { bizDef?.name ?: biz.id.key }
                                                    Surface(
                                                        onClick = {
                                                            onAssignBusiness(char.id, if (assigned) null else biz.id)
                                                        },
                                                        color = if (assigned) AmberText.copy(alpha = 0.2f) else DuaDuniaColors.Surface,
                                                        shape = RoundedCornerShape(8.dp),
                                                        border = BorderStroke(
                                                            1.dp,
                                                            if (assigned) AmberText.copy(alpha = 0.6f) else DuaDuniaColors.BorderSubtle
                                                        ),
                                                        modifier = Modifier.weight(1f)
                                                    ) {
                                                        Text(
                                                            text = if (assigned) "Aktif: $label" else label,
                                                            fontSize = 11.sp,
                                                            color = if (assigned) Color(0xFFFEF3C7) else DuaDuniaColors.TextPrimary,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp)
                                                        )
                                                    }
                                                }
                                                if (pair.size == 1) {
                                                    Spacer(modifier = Modifier.weight(1f))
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
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, AmberText.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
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
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Tutup", fontSize = 11.sp, color = DuaDuniaColors.TextSecondary)
                                    }
                                }
                                if (giftableItems.isEmpty()) {
                                    Text(
                                        text = "Inventori kosong. Beli makanan, ramuan, atau kumpulkan bahan.",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DuaDuniaColors.TextSecondary
                                    )
                                } else {
                                    Column(
                                        modifier = Modifier.heightIn(max = 180.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        giftableItems.take(8).forEach { (item, qty) ->
                                            val liked = char.likedGiftTypes.contains(item.type)
                                            val disliked = char.dislikedGiftTypes.contains(item.type)
                                            Surface(
                                                onClick = {
                                                    onGiveGift(char.id, item.id)
                                                    giftPickerCharId = null
                                                },
                                                color = DuaDuniaColors.Surface,
                                                shape = RoundedCornerShape(8.dp),
                                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Text(
                                                        text = "${item.name} ×$qty",
                                                        fontSize = 12.sp,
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
                                                        fontSize = 11.sp,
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
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, RoseAccent.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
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
                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("Tutup", fontSize = 11.sp, color = DuaDuniaColors.TextSecondary)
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
                                        shape = RoundedCornerShape(8.dp),
                                        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${act.icon} ${act.name}${if (liked) " · Disukai" else ""}",
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = if (liked) EmeraldText else DuaDuniaColors.TextPrimary
                                                )
                                                Text(
                                                    text = act.subtitle,
                                                    fontSize = 11.sp,
                                                    color = DuaDuniaColors.TextSecondary,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(
                                                    text = engine.formatCompactRupiah(act.moneyCost),
                                                    fontSize = 11.sp,
                                                    color = AmberText,
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                                Text(
                                                    text = "-${act.energyCost}E",
                                                    fontSize = 11.sp,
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
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (storyOpen) "Sembunyikan catatan bab" else "Baca catatan kisah ($chapterDone/5 Bab terbuka)",
                                    fontSize = 11.sp,
                                    color = VioletText
                                )
                            }
                        }
                        if (storyOpen) {
                            Surface(
                                color = DuaDuniaColors.Background,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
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
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = DuaDuniaColors.TextPrimary
                                        )
                                        if (unlocked) {
                                            Text(
                                                text = ch.storyText,
                                                fontSize = 12.sp,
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
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, DuaDuniaColors.BorderSubtle),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(
                text = title,
                fontSize = 11.sp,
                color = DuaDuniaColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = valueColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
