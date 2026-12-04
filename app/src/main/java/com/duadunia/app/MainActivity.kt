package com.duadunia.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.data.backup.SaveBackupManager
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.ui.components.BackupReminderBanner
import com.duadunia.app.ui.components.DebugMenuDialog
import com.duadunia.app.ui.components.DuaDuniaTitleScreen
import com.duadunia.app.ui.components.EndingDialog
import com.duadunia.app.ui.components.NewGameConfirmationDialog
import com.duadunia.app.ui.components.QuickBar
import com.duadunia.app.ui.components.QuickRecoveryDialog
import com.duadunia.app.ui.components.RandomEventDialog
import com.duadunia.app.ui.components.SettingsBackupDialog
import com.duadunia.app.ui.components.TopStatusBar
import com.duadunia.app.ui.screens.FantasyScreen
import com.duadunia.app.ui.screens.InventoryScreen
import com.duadunia.app.ui.screens.LogScreen
import com.duadunia.app.ui.screens.RealWorldScreen
import com.duadunia.app.ui.screens.RelationshipsScreen
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.theme.DuaDuniaTheme
import com.duadunia.app.ui.viewmodel.GameViewModel
import com.duadunia.app.ui.viewmodel.MainTab
import java.io.File
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: GameViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()
            val isFantasy = uiState.activeTab == MainTab.FANTASY
            val activeAccent = if (isFantasy) DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent
            val maxEnergy = viewModel.engine.getPlayerMaxEnergy(uiState.player)
            var versionTapCount by remember { mutableIntStateOf(0) }
            var showDebugDialog by remember { mutableStateOf(false) }

            var pendingExportJson by remember { mutableStateOf<String?>(null) }
            var pendingExportFilename by remember { mutableStateOf<String?>(null) }

            val createSaveLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
            ) { uri ->
                val jsonToWrite = pendingExportJson
                val filenameUsed = pendingExportFilename ?: SaveBackupManager.formatSaveFilename()
                pendingExportJson = null
                pendingExportFilename = null
                if (uri == null || jsonToWrite == null) return@rememberLauncherForActivityResult

                coroutineScope.launch {
                    val writeOk = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openOutputStream(uri)?.use { out ->
                                out.write(jsonToWrite.toByteArray(StandardCharsets.UTF_8))
                            } ?: error("OutputStream null")
                        }.isSuccess
                    }
                    if (writeOk) {
                        viewModel.notifyExportSuccess("Simpanan berhasil diekspor: $filenameUsed")
                    } else {
                        viewModel.notifyFeedbackError("Gagal menulis file ekspor simpanan.")
                    }
                }
            }

            val openSaveLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.OpenDocument()
            ) { uri ->
                if (uri == null) return@rememberLauncherForActivityResult
                coroutineScope.launch {
                    val readResult = withContext(Dispatchers.IO) {
                        runCatching {
                            context.contentResolver.openInputStream(uri)?.bufferedReader(StandardCharsets.UTF_8)?.use {
                                it.readText()
                            } ?: error("InputStream null")
                        }
                    }
                    readResult.onSuccess { text ->
                        viewModel.inspectImportJson(text)
                    }.onFailure {
                        viewModel.notifyFeedbackError("Gagal membaca file simpanan yang dipilih.")
                    }
                }
            }

            val triggerExportSave: () -> Unit = {
                viewModel.prepareExportSave { filename, json ->
                    pendingExportJson = json
                    pendingExportFilename = filename
                    createSaveLauncher.launch(filename)
                }
            }

            val triggerShareSave: () -> Unit = {
                viewModel.prepareExportSave { filename, json ->
                    coroutineScope.launch {
                        val shareResult = withContext(Dispatchers.IO) {
                            runCatching {
                                val dir = File(context.cacheDir, "exports").apply { mkdirs() }
                                val file = File(dir, filename)
                                file.writeText(json, StandardCharsets.UTF_8)
                                FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    file
                                )
                            }
                        }
                        shareResult.onSuccess { shareUri ->
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "application/json"
                                putExtra(Intent.EXTRA_STREAM, shareUri)
                                putExtra(Intent.EXTRA_SUBJECT, filename)
                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                            }
                            context.startActivity(
                                Intent.createChooser(shareIntent, "Bagikan File Simpanan Dua Dunia")
                            )
                            viewModel.notifyExportSuccess("Membuka bagikan file: $filename")
                        }.onFailure {
                            viewModel.notifyFeedbackError("Gagal menyiapkan file untuk dibagikan.")
                        }
                    }
                }
            }

            val triggerPickImport: () -> Unit = {
                openSaveLauncher.launch(arrayOf("application/json", "*/*"))
            }

            val backupDue = remember(uiState.player.day, uiState.player.lastExportDay) {
                SaveBackupManager.isBackupReminderDue(uiState.player)
            }

            LaunchedEffect(uiState.feedbackMessage) {
                if (uiState.feedbackMessage != null) {
                    delay(3_200)
                    viewModel.dismissFeedback()
                }
            }

            DuaDuniaTheme(isFantasyTab = isFantasy) {
                if (uiState.showTitleScreen) {
                    DuaDuniaTitleScreen(
                        engine = viewModel.engine,
                        pendingImportPreview = uiState.pendingImportPreview,
                        pendingImportError = uiState.pendingImportError,
                        onStartAdventure = viewModel::startNewAdventure,
                        onPickImportFile = triggerPickImport,
                        onConfirmImport = viewModel::confirmImportSave,
                        onCancelImportPreview = viewModel::clearImportPreview
                    )
                } else {
                    Scaffold(
                        containerColor = DuaDuniaColors.Background,
                        contentWindowInsets = WindowInsets.safeDrawing,
                        topBar = {
                            TopStatusBar(
                                day = uiState.player.day,
                                energy = uiState.player.energy,
                                maxEnergy = maxEnergy,
                                moneyFormatted = viewModel.engine.formatRupiah(uiState.player.money),
                                moneyCompactFormatted = viewModel.engine.formatCompactRupiah(uiState.player.money),
                                accentColor = activeAccent,
                                player = uiState.player,
                                backupDue = backupDue,
                                onSettingsClick = viewModel::openSettings,
                                onNewGameClick = { viewModel.openNewGameDialog() }
                            )
                        },
                        bottomBar = {
                            NavigationBar(
                                containerColor = DuaDuniaColors.Surface,
                                modifier = Modifier.navigationBarsPadding()
                            ) {
                                val items = listOf(
                                    Triple(MainTab.REAL, "Nyata", Icons.Default.Work),
                                    Triple(MainTab.FANTASY, "Fantasi", Icons.Default.Shield),
                                    Triple(MainTab.RELATIONSHIPS, "Hubungan", Icons.Default.Favorite),
                                    Triple(MainTab.INVENTORY, "Inventori", Icons.Default.Backpack),
                                    Triple(MainTab.LOG, "Catatan", Icons.Default.MenuBook)
                                )
                                items.forEach { (tab, label, icon) ->
                                    val selected = uiState.activeTab == tab
                                    val tabAccent = when (tab) {
                                        MainTab.FANTASY -> DuaDuniaColors.FantasyAccent
                                        MainTab.RELATIONSHIPS -> Color(0xFFFB7185)
                                        else -> activeAccent
                                    }
                                    val hasRelAlert = tab == MainTab.RELATIONSHIPS &&
                                        uiState.player.pendingRelConflictJson.isNotBlank()
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTab(tab) },
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                        icon = {
                                            Box {
                                                Icon(imageVector = icon, contentDescription = label)
                                                if (hasRelAlert) {
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFFB7185))
                                                    )
                                                }
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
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
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            AnimatedVisibility(visible = uiState.feedbackMessage != null) {
                                uiState.feedbackMessage?.let { msg ->
                                    val borderCol = if (uiState.feedbackIsError) DuaDuniaColors.Error else activeAccent
                                    Surface(
                                        color = borderCol.copy(alpha = 0.15f),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, borderCol.copy(alpha = 0.4f)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 16.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = msg,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                        )
                                    }
                                }
                            }

                            AnimatedVisibility(
                                visible = backupDue && uiState.dismissedBackupReminderDay != uiState.player.day
                            ) {
                                val daysSinceExport = maxOf(
                                    ScaleConfig.BACKUP_REMINDER_DAYS,
                                    uiState.player.day - uiState.player.lastExportDay
                                )
                                BackupReminderBanner(
                                    daysSinceExport = daysSinceExport,
                                    onExportNow = triggerExportSave,
                                    onDismiss = viewModel::dismissBackupReminder,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                                )
                            }

                            Box(modifier = Modifier.weight(1f)) {
                                when (uiState.activeTab) {
                                    MainTab.REAL -> RealWorldScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        onJob = viewModel::performJob,
                                        onRecovery = viewModel::performRecovery,
                                        onAdvanceDay = viewModel::advanceDay,
                                        onBuyItem = viewModel::buyItem,
                                        onSellItem = viewModel::sellItem,
                                        onPerformActivity = viewModel::performRealActivity,
                                        onCraftRecipe = viewModel::craftRecipe,
                                        onUpgradeGear = viewModel::upgradeGear,
                                        onBuyMarketDeal = viewModel::buyMarketDeal,
                                        onSellLootOnline = viewModel::sellLootOnline,
                                        onDepositBank = viewModel::depositBank,
                                        onWithdrawBank = viewModel::withdrawBank,
                                        onChatFriend = viewModel::chatWithFriend,
                                        onClaimWeekend = viewModel::claimWeekendActivity,
                                        onClaimQuickTask = viewModel::claimQuickTask,
                                        onPromoteCareer = viewModel::promoteCareer,
                                        onDonateCharity = viewModel::donateCharity
                                    )
                                    MainTab.FANTASY -> FantasyScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        onRunQuest = viewModel::runQuest,
                                        onAutoRunQuest = viewModel::autoRunQuest,
                                        onFieldRest = viewModel::fieldRest,
                                        onGoToRest = { viewModel.selectTab(MainTab.REAL) },
                                        onQuickHeal = { viewModel.usePotion("pot_healing") },
                                        onExploreRegion = viewModel::exploreRegion,
                                        onChallengeRegionalBoss = viewModel::challengeRegionalBoss,
                                        onClaimBounty = viewModel::claimBounty,
                                        onStartDungeon = viewModel::startDungeon,
                                        onContinueDungeon = viewModel::continueDungeon,
                                        onRetreatDungeon = viewModel::retreatDungeon,
                                        onToggleTimeOfDay = viewModel::toggleTimeOfDay,
                                        onVisitLocation = viewModel::visitRegionLocation,
                                        onUseMapFragment = viewModel::useMapFragment,
                                        onClaimRepMilestone = viewModel::claimReputationMilestone,
                                        onBuyHome = viewModel::buyHome,
                                        onUpgradeRoom = viewModel::upgradeHomeRoom,
                                        onBuyFurniture = viewModel::buyAndPlaceFurniture,
                                        onCustomizeHome = { name, theme, fav, updateFav ->
                                            viewModel.customizeHome(name, theme, fav, updateFav)
                                        },
                                        onPayHomeUpkeep = viewModel::payHomeUpkeep,
                                        onUpgradeHomeLuxury = viewModel::upgradeHomeLuxury,
                                        onBuildBusiness = viewModel::buildBusiness,
                                        onUpgradeBusiness = viewModel::upgradeBusiness,
                                        onUpgradeBusinessFranchise = viewModel::upgradeBusinessFranchise,
                                        onHireManager = viewModel::hireBusinessManager,
                                        onCustomizeBusiness = { bizId, name, spec ->
                                            viewModel.customizeBusiness(bizId, name, spec)
                                        },
                                        onBuyCompanion = viewModel::buyCompanion,
                                        onSetActiveCompanion = viewModel::setActiveCompanion,
                                        onUseHealer = viewModel::useVillageHealer,
                                        onUseTrainer = viewModel::useVillageTrainer,
                                        onBuyMerchantItem = viewModel::buyVillageMerchantItem,
                                        onPerformRebirth = viewModel::performRebirth,
                                        onSetAutoRest = viewModel::setAutoRestConfig,
                                        onOpenQuickRecovery = viewModel::openQuickRecovery
                                    )
                                    MainTab.RELATIONSHIPS -> RelationshipsScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        onChat = viewModel::interactRelationshipChat,
                                        onGiveGift = viewModel::giveRelationshipGift,
                                        onGoOnDate = viewModel::goOnRelationshipDate,
                                        onHelpQuest = viewModel::helpRelationshipQuest,
                                        onConfess = viewModel::proposeRelationshipConfession,
                                        onBreakUp = viewModel::breakUpRelationship,
                                        onToggleHomeLiving = viewModel::togglePartnerHomeLiving,
                                        onAssignBusiness = viewModel::assignPartnerBusiness,
                                        onResolveConflict = viewModel::resolveRelationshipConflict,
                                        onClearScene = viewModel::clearRelationshipScene
                                    )
                                    MainTab.INVENTORY -> InventoryScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        onEquipItem = viewModel::equipItem,
                                        onUseItem = viewModel::useItem,
                                        onSellItem = viewModel::sellItem,
                                        onBulkSellCommons = viewModel::bulkSellCommons
                                    )
                                    MainTab.LOG -> LogScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        versionTapCount = versionTapCount,
                                        onVersionTap = {
                                            val next = versionTapCount + 1
                                            if (next >= 7) {
                                                versionTapCount = 0
                                                showDebugDialog = true
                                            } else {
                                                versionTapCount = next
                                            }
                                        },
                                        onRequestNewGame = viewModel::openNewGameDialog
                                    )
                                }
                            }

                            QuickBar(
                                player = uiState.player,
                                inventory = uiState.inventory,
                                itemsById = uiState.itemsById,
                                engine = viewModel.engine,
                                onUseItem = { itemId -> viewModel.useItem(itemId) },
                                onSetSlot = viewModel::setQuickBarSlot,
                                onToggleCollapse = viewModel::toggleQuickBarCollapsed,
                                onOpenQuickRecovery = viewModel::openQuickRecovery,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }

                    val pendingEvent = uiState.player.pendingEventId?.let { GameCatalog.randomEventsById[it] }
                    if (pendingEvent != null) {
                        RandomEventDialog(
                            event = pendingEvent,
                            playerMoney = uiState.player.money,
                            formatRupiah = viewModel.engine::formatRupiah,
                            onOpenQuickRecovery = viewModel::openQuickRecovery,
                            onSelectChoice = viewModel::resolveRandomEvent
                        )
                    } else if (uiState.showEndingDialog) {
                        EndingDialog(
                            totalDays = uiState.player.day,
                            questsWon = uiState.player.questsWon,
                            totalMoneyEarnedFormatted = viewModel.engine.formatRupiah(uiState.player.totalMoneyEarned),
                            canRebirth = uiState.player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL,
                            onPlayAgain = viewModel::confirmNewGame,
                            onPerformRebirth = viewModel::performRebirth,
                            onContinueExploring = viewModel::dismissEndingDialog
                        )
                    }

                    if (uiState.showNewGameDialog) {
                        NewGameConfirmationDialog(
                            onConfirm = viewModel::confirmNewGame,
                            onDismiss = viewModel::closeNewGameDialog
                        )
                    }

                    if (uiState.showQuickRecoverySheet) {
                        QuickRecoveryDialog(
                            player = uiState.player,
                            itemsById = uiState.itemsById,
                            engine = viewModel.engine,
                            onRecovery = viewModel::performRecovery,
                            onDismiss = viewModel::closeQuickRecovery
                        )
                    }

                    if (uiState.showSettingsDialog) {
                        SettingsBackupDialog(
                            player = uiState.player,
                            engine = viewModel.engine,
                            autosaves = uiState.autosaves,
                            preImportBackup = uiState.preImportBackup,
                            pendingImportPreview = uiState.pendingImportPreview,
                            pendingImportError = uiState.pendingImportError,
                            onExportSave = triggerExportSave,
                            onShareSave = triggerShareSave,
                            onPickImportFile = triggerPickImport,
                            onConfirmImport = viewModel::confirmImportSave,
                            onCancelImportPreview = viewModel::clearImportPreview,
                            onRestorePreImport = viewModel::restorePreImportBackup,
                            onRestoreAutosave = viewModel::restoreAutosave,
                            onDismiss = viewModel::closeSettings
                        )
                    }

                    if (showDebugDialog) {
                        DebugMenuDialog(
                            currentLevel = uiState.player.heroLevel,
                            currentMoney = uiState.player.money,
                            currentEnergy = uiState.player.energy,
                            currentCareerRank = uiState.player.careerRank,
                            maxEnergy = maxEnergy,
                            lastSelfTestReport = uiState.lastSelfTestReport,
                            onRunSelfTest = viewModel::runBackupSelfTest,
                            onApply = { lv, mon, eng, cr ->
                                viewModel.applyDebugOverride(lv, mon, eng, cr)
                            },
                            onDismiss = { showDebugDialog = false }
                        )
                    }
                }
            }
        }
    }
}

