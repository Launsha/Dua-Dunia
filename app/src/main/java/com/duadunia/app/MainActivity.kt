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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.ui.components.EndingDialog
import com.duadunia.app.ui.components.NewGameConfirmationDialog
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
                                    onClaimQuickTask = viewModel::claimQuickTask
                                )
                                MainTab.FANTASY -> FantasyScreen(
                                    uiState = uiState,
                                    engine = viewModel.engine,
                                    onRunQuest = viewModel::runQuest,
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
                                    onBuildBusiness = viewModel::buildBusiness,
                                    onUpgradeBusiness = viewModel::upgradeBusiness,
                                    onHireManager = viewModel::hireBusinessManager,
                                    onCustomizeBusiness = { bizId, name, spec ->
                                        viewModel.customizeBusiness(bizId, name, spec)
                                    },
                                    onBuyCompanion = viewModel::buyCompanion,
                                    onSetActiveCompanion = viewModel::setActiveCompanion,
                                    onUseHealer = viewModel::useVillageHealer,
                                    onUseTrainer = viewModel::useVillageTrainer,
                                    onBuyMerchantItem = viewModel::buyVillageMerchantItem
                                )
                                MainTab.INVENTORY -> InventoryScreen(
                                    uiState = uiState,
                                    engine = viewModel.engine,
                                    onEquipItem = viewModel::equipItem,
                                    onUseItem = viewModel::useItem,
                                    onSellItem = viewModel::sellItem
                                )
                                MainTab.LOG -> LogScreen(
                                    uiState = uiState,
                                    engine = viewModel.engine,
                                    onRequestNewGame = viewModel::openNewGameDialog
                                )
                            }
                        }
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
                        onPlayAgain = viewModel::confirmNewGame,
                        onContinueExploring = viewModel::dismissEndingDialog
                    )
                }

                if (uiState.showNewGameDialog) {
                    NewGameConfirmationDialog(
                        onConfirm = viewModel::confirmNewGame,
                        onDismiss = viewModel::closeNewGameDialog
                    )
                }
            }
        }
    }
}
