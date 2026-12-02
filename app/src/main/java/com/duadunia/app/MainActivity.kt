package com.duadunia.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Backpack
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Work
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.engine.getPlayerMaxEnergy
import com.duadunia.app.ui.components.DebugMenuDialog
import com.duadunia.app.ui.components.EndingDialog
import com.duadunia.app.ui.components.NewGameConfirmationDialog
import com.duadunia.app.ui.components.QuickBar
import com.duadunia.app.ui.components.RandomEventDialog
import com.duadunia.app.ui.components.TopStatusBar
import com.duadunia.app.ui.screens.FantasyScreen
import com.duadunia.app.ui.screens.InventoryScreen
import com.duadunia.app.ui.screens.LogScreen
import com.duadunia.app.ui.screens.RealWorldScreen
import com.duadunia.app.ui.theme.DuaDuniaColors
import com.duadunia.app.ui.theme.DuaDuniaTheme
import com.duadunia.app.ui.viewmodel.GameViewModel
import com.duadunia.app.ui.viewmodel.MainTab
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val viewModel: GameViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsState()
            val isFantasy = uiState.activeTab == MainTab.FANTASY
            val activeAccent = if (isFantasy) DuaDuniaColors.FantasyAccent else DuaDuniaColors.RealWorldAccent
            val maxEnergy = viewModel.engine.getPlayerMaxEnergy(uiState.player)
            var versionTapCount by remember { mutableIntStateOf(0) }
            var showDebugDialog by remember { mutableStateOf(false) }

            LaunchedEffect(uiState.feedbackMessage) {
                if (uiState.feedbackMessage != null) {
                    delay(3_200)
                    viewModel.dismissFeedback()
                }
            }

            DuaDuniaTheme(isFantasyTab = isFantasy) {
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
                            onNewGameClick = { viewModel.openNewGameDialog() }
                        )
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = DuaDuniaColors.Surface,
                            modifier = Modifier.navigationBarsPadding()
                        ) {
                            val items = listOf(
                                Triple(MainTab.REAL, "Dunia Nyata", Icons.Default.Work),
                                Triple(MainTab.FANTASY, "Fantasi", Icons.Default.Shield),
                                Triple(MainTab.INVENTORY, "Inventori", Icons.Default.Backpack),
                                Triple(MainTab.LOG, "Catatan", Icons.Default.MenuBook)
                            )
                            items.forEach { (tab, label, icon) ->
                                val selected = uiState.activeTab == tab
                                val tabAccent = if (tab == MainTab.FANTASY) {
                                    DuaDuniaColors.FantasyAccent
                                } else {
                                    activeAccent
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(tab) },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                    icon = { Icon(imageVector = icon, contentDescription = label) },
                                    label = {
                                        Text(
                                            text = label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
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
                                    onPerformRebirth = viewModel::performRebirth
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

                if (showDebugDialog) {
                    DebugMenuDialog(
                        currentLevel = uiState.player.heroLevel,
                        currentMoney = uiState.player.money,
                        currentEnergy = uiState.player.energy,
                        maxEnergy = maxEnergy,
                        onApply = { lv, mon, eng ->
                            viewModel.applyDebugOverride(lv, mon, eng)
                        },
                        onDismiss = { showDebugDialog = false }
                    )
                }
            }
        }
    }
}
