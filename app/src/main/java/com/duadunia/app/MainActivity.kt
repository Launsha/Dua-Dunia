package com.duadunia.app

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.data.backup.SaveBackupManager
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.ui.components.BackupReminderBanner
import com.duadunia.app.ui.components.DuaDuniaTitleScreen
import com.duadunia.app.ui.components.PopupHost
import com.duadunia.app.ui.components.ToastStackOverlay
import com.duadunia.app.ui.components.TopStatusBar
import com.duadunia.app.ui.components.UnifiedBottomDock
import com.duadunia.app.ui.screens.FantasyScreen
import com.duadunia.app.ui.screens.InventoryScreen
import com.duadunia.app.ui.screens.LogScreen
import com.duadunia.app.ui.screens.RealWorldScreen
import com.duadunia.app.ui.screens.RelationshipsScreen
import com.duadunia.app.ui.screens.SettingsScreen
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.theme.DuaDuniaTheme
import com.duadunia.app.ui.viewmodel.AppSubScreen
import com.duadunia.app.ui.viewmodel.GameViewModel
import com.duadunia.app.ui.viewmodel.MainTab
import com.duadunia.app.ui.viewmodel.PopupPayload
import java.io.File
import java.nio.charset.StandardCharsets
import kotlinx.coroutines.Dispatchers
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
            val isFantasy = uiState.activeTab == MainTab.FANTASY && uiState.subScreen == AppSubScreen.NONE
            val activeAccent = when {
                uiState.subScreen == AppSubScreen.LOG -> DuaDuniaColors.FantasyAccent
                isFantasy -> DuaDuniaColors.FantasyAccent
                uiState.activeTab == MainTab.RELATIONSHIPS && uiState.subScreen == AppSubScreen.NONE ->
                    androidx.compose.ui.graphics.Color(0xFFFB7185)
                else -> DuaDuniaColors.RealWorldAccent
            }
            val maxEnergy = viewModel.engine.getPlayerMaxEnergy(uiState.player)

            var pendingExportJson by remember { mutableStateOf<String?>(null) }
            var pendingExportFilename by remember { mutableStateOf<String?>(null) }
            var bottomDockHeightDp by remember { mutableStateOf(156.dp) }
            var lastBackPressMs by remember { mutableLongStateOf(0L) }

            // Remembered LazyListState per tab & sub-screen
            val realListState: LazyListState = rememberLazyListState()
            val fantasyListState: LazyListState = rememberLazyListState()
            val relListState: LazyListState = rememberLazyListState()
            val invListState: LazyListState = rememberLazyListState()
            val logListState: LazyListState = rememberLazyListState()
            val settingsListState: LazyListState = rememberLazyListState()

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

            // Back navigation hierarchy: Popup -> Sub-screen -> Root tab (REAL) -> Press twice to exit
            BackHandler {
                val activePopup = uiState.popupState.active
                if (activePopup != null) {
                    if (activePopup.payload.dismissibleOutside) {
                        viewModel.dismissActivePopup(false)
                    } else if (activePopup.payload is PopupPayload.ConfirmNewGame) {
                        viewModel.dismissActivePopup(true)
                    }
                    return@BackHandler
                }
                if (uiState.subScreen != AppSubScreen.NONE) {
                    viewModel.closeSubScreen()
                    return@BackHandler
                }
                if (!uiState.showTitleScreen && uiState.activeTab != MainTab.REAL) {
                    viewModel.selectTab(MainTab.REAL)
                    return@BackHandler
                }
                val now = System.currentTimeMillis()
                if (now - lastBackPressMs <= 2_000L) {
                    finish()
                } else {
                    lastBackPressMs = now
                    viewModel.showToast("Tekan sekali lagi untuk keluar")
                }
            }

            DuaDuniaTheme(isFantasyTab = isFantasy) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(DuaDuniaColors.Background)
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.changes.any { it.pressed && !it.previousPressed }) {
                                        viewModel.recordUserTap()
                                    }
                                }
                            }
                        }
                ) {
                    if (uiState.showTitleScreen) {
                        if (uiState.subScreen == AppSubScreen.SETTINGS) {
                            Column(modifier = Modifier.fillMaxSize()) {
                                SettingsScreen(
                                    uiState = uiState,
                                    engine = viewModel.engine,
                                    onBack = viewModel::closeSubScreen,
                                    onToggleMute = viewModel::toggleMute,
                                    onSetAutoRest = viewModel::setAutoRestConfig,
                                    onExportSave = triggerExportSave,
                                    onShareSave = triggerShareSave,
                                    onPickImportFile = triggerPickImport,
                                    onConfirmImport = viewModel::confirmImportSave,
                                    onCancelImportPreview = viewModel::clearImportPreview,
                                    onRestorePreImport = viewModel::restorePreImportBackup,
                                    onRestoreAutosave = viewModel::restoreAutosave,
                                    onVersionTap = viewModel::handleVersionTap,
                                    listState = settingsListState,
                                    bottomPadding = 24.dp
                                )
                            }
                        } else {
                            DuaDuniaTitleScreen(
                                engine = viewModel.engine,
                                pendingImportPreview = uiState.pendingImportPreview,
                                pendingImportError = uiState.pendingImportError,
                                onStartAdventure = viewModel::startNewAdventure,
                                onPickImportFile = triggerPickImport,
                                onOpenSettings = viewModel::openSettings,
                                onConfirmImport = viewModel::confirmImportSave,
                                onCancelImportPreview = viewModel::clearImportPreview
                            )
                        }
                    } else {
                        val contentBottomPadding = bottomDockHeightDp + 16.dp

                        Column(modifier = Modifier.fillMaxSize()) {
                            TopStatusBar(
                                day = uiState.player.day,
                                energy = uiState.player.energy,
                                maxEnergy = maxEnergy,
                                moneyFormatted = viewModel.engine.formatRupiah(uiState.player.money),
                                moneyCompactFormatted = viewModel.engine.formatCompactRupiah(uiState.player.money),
                                accentColor = activeAccent,
                                player = uiState.player,
                                subScreen = uiState.subScreen,
                                badges = uiState.badges,
                                onLogClick = {
                                    if (uiState.subScreen == AppSubScreen.LOG) {
                                        viewModel.closeSubScreen()
                                    } else {
                                        viewModel.openLogSubScreen()
                                    }
                                },
                                onSettingsClick = {
                                    if (uiState.subScreen == AppSubScreen.SETTINGS) {
                                        viewModel.closeSubScreen()
                                    } else {
                                        viewModel.openSettings()
                                    }
                                },
                                onNewGameClick = viewModel::openNewGameDialog
                            )

                            AnimatedVisibility(
                                visible = backupDue &&
                                    uiState.dismissedBackupReminderDay != uiState.player.day &&
                                    uiState.subScreen != AppSubScreen.SETTINGS
                            ) {
                                val daysSinceExport = maxOf(
                                    ScaleConfig.BACKUP_REMINDER_DAYS,
                                    uiState.player.day - uiState.player.lastExportDay
                                )
                                BackupReminderBanner(
                                    daysSinceExport = daysSinceExport,
                                    onExportNow = triggerExportSave,
                                    onDismiss = viewModel::dismissBackupReminder,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth()
                            ) {
                                when (uiState.subScreen) {
                                    AppSubScreen.SETTINGS -> SettingsScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        onBack = viewModel::closeSubScreen,
                                        onToggleMute = viewModel::toggleMute,
                                        onSetAutoRest = viewModel::setAutoRestConfig,
                                        onExportSave = triggerExportSave,
                                        onShareSave = triggerShareSave,
                                        onPickImportFile = triggerPickImport,
                                        onConfirmImport = viewModel::confirmImportSave,
                                        onCancelImportPreview = viewModel::clearImportPreview,
                                        onRestorePreImport = viewModel::restorePreImportBackup,
                                        onRestoreAutosave = viewModel::restoreAutosave,
                                        onVersionTap = viewModel::handleVersionTap,
                                        listState = settingsListState,
                                        bottomPadding = contentBottomPadding
                                    )

                                    AppSubScreen.LOG -> LogScreen(
                                        uiState = uiState,
                                        engine = viewModel.engine,
                                        versionTapCount = uiState.versionTapCount,
                                        onVersionTap = viewModel::handleVersionTap,
                                        onRequestNewGame = viewModel::openNewGameDialog,
                                        onBack = viewModel::closeSubScreen,
                                        selectedSubTabKey = uiState.selectedSubTabByTab["LOG"] ?: "LOG",
                                        onSelectSubTab = { viewModel.selectSubTab("LOG", it) },
                                        listState = logListState,
                                        bottomPadding = contentBottomPadding
                                    )

                                    AppSubScreen.NONE -> when (uiState.activeTab) {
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
                                            onDonateCharity = viewModel::donateCharity,
                                            selectedSubTabKey = uiState.selectedSubTabByTab["REAL"] ?: "DAILY",
                                            onSelectSubTab = { viewModel.selectSubTab("REAL", it) },
                                            listState = realListState,
                                            bottomPadding = contentBottomPadding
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
                                            onOpenQuickRecovery = viewModel::openQuickRecovery,
                                            selectedSubTabKey = uiState.selectedSubTabByTab["FANTASY"] ?: "MAP",
                                            onSelectSubTab = { viewModel.selectSubTab("FANTASY", it) },
                                            listState = fantasyListState,
                                            bottomPadding = contentBottomPadding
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
                                            onClearScene = viewModel::clearRelationshipScene,
                                            selectedSubTabKey = uiState.selectedSubTabByTab["RELATIONSHIPS"] ?: "ALL",
                                            onSelectSubTab = { viewModel.selectSubTab("RELATIONSHIPS", it) },
                                            listState = relListState,
                                            bottomPadding = contentBottomPadding
                                        )

                                        MainTab.INVENTORY -> InventoryScreen(
                                            uiState = uiState,
                                            engine = viewModel.engine,
                                            onEquipItem = viewModel::equipItem,
                                            onUseItem = viewModel::useItem,
                                            onSellItem = viewModel::sellItem,
                                            onBulkSellCommons = viewModel::bulkSellCommons,
                                            selectedSubTabKey = uiState.selectedSubTabByTab["INVENTORY"] ?: "ALL",
                                            onSelectSubTab = { viewModel.selectSubTab("INVENTORY", it) },
                                            listState = invListState,
                                            bottomPadding = contentBottomPadding
                                        )
                                    }
                                }

                                ToastStackOverlay(
                                    toasts = uiState.popupState.toasts,
                                    accentColor = activeAccent,
                                    bottomOffsetDp = bottomDockHeightDp,
                                    onDismissToast = viewModel::dismissToast,
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )

                                UnifiedBottomDock(
                                    player = uiState.player,
                                    inventory = uiState.inventory,
                                    itemsById = uiState.itemsById,
                                    engine = viewModel.engine,
                                    activeTab = uiState.activeTab,
                                    badges = uiState.badges,
                                    activeAccent = activeAccent,
                                    onUseQuickItem = { itemId -> viewModel.useItem(itemId) },
                                    onSetQuickSlot = viewModel::setQuickBarSlot,
                                    onToggleQuickCollapse = viewModel::toggleQuickBarCollapsed,
                                    onOpenQuickRecovery = viewModel::openQuickRecovery,
                                    onSelectTab = viewModel::selectTab,
                                    onMeasuredHeightDp = { bottomDockHeightDp = it },
                                    modifier = Modifier.align(Alignment.BottomCenter)
                                )
                            }
                        }
                    }

                    PopupHost(
                        activePopup = uiState.popupState.active,
                        player = uiState.player,
                        itemsById = uiState.itemsById,
                        engine = viewModel.engine,
                        lastSelfTestReport = uiState.lastSelfTestReport,
                        onDismissPopup = viewModel::dismissActivePopup,
                        onOpenQuickRecovery = viewModel::openQuickRecovery,
                        onRecovery = viewModel::performRecovery,
                        onSelectEventChoice = viewModel::resolveRandomEvent,
                        onResolveRelConflict = viewModel::resolveRelationshipConflict,
                        onClearRelScene = viewModel::clearRelationshipScene,
                        onConfirmNewGame = viewModel::confirmNewGame,
                        onPerformRebirth = viewModel::performRebirth,
                        onRunSelfTest = viewModel::runBackupSelfTest,
                        onApplyDebug = { lv, mon, eng, cr ->
                            viewModel.applyDebugOverride(lv, mon, eng, cr)
                        }
                    )
                }
            }
        }
    }
}
