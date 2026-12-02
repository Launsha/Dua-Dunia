package com.duadunia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.data.local.DuaDuniaDatabase
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.data.repository.GameRepository
import com.duadunia.app.engine.BattleReport
import com.duadunia.app.engine.EngineMutation
import com.duadunia.app.engine.ExploreOutcome
import com.duadunia.app.engine.GameEngine
import com.duadunia.app.engine.buildBusiness
import com.duadunia.app.engine.buyAndPlaceFurniture
import com.duadunia.app.engine.buyCompanion
import com.duadunia.app.engine.buyHome
import com.duadunia.app.engine.buyVillageMerchantItem
import com.duadunia.app.engine.chatWithFriend
import com.duadunia.app.engine.claimQuickTask
import com.duadunia.app.engine.claimReputationMilestone
import com.duadunia.app.engine.claimWeekendActivity
import com.duadunia.app.engine.customizeBusiness
import com.duadunia.app.engine.customizeHome
import com.duadunia.app.engine.depositBank
import com.duadunia.app.engine.hireBusinessManager
import com.duadunia.app.engine.payHomeUpkeep
import com.duadunia.app.engine.setActiveCompanion
import com.duadunia.app.engine.toggleTimeOfDay
import com.duadunia.app.engine.upgradeBusiness
import com.duadunia.app.engine.upgradeBusinessFranchise
import com.duadunia.app.engine.upgradeHomeLuxury
import com.duadunia.app.engine.upgradeHomeRoom
import com.duadunia.app.engine.useMapFragment
import com.duadunia.app.engine.useVillageHealer
import com.duadunia.app.engine.useVillageTrainer
import com.duadunia.app.engine.visitRegionLocation
import com.duadunia.app.engine.withdrawBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainTab {
    REAL, FANTASY, INVENTORY, LOG
}

data class GameUiState(
    val isReady: Boolean = false,
    val activeTab: MainTab = MainTab.REAL,
    val player: PlayerEntity = PlayerEntity(),
    val itemsById: Map<String, ItemEntity> = emptyMap(),
    val inventory: List<InventoryEntity> = emptyList(),
    val logs: List<GameLogEntity> = emptyList(),
    val battleHistory: List<BattleHistoryEntity> = emptyList(),
    val lastBattleReport: BattleReport? = null,
    val lastExploreOutcome: ExploreOutcome? = null,
    val feedbackMessage: String? = null,
    val feedbackIsError: Boolean = false,
    val showNewGameDialog: Boolean = false,
    val showEndingDialog: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(DuaDuniaDatabase.getInstance(application))
    val engine = GameEngine()

    private val activeTab = MutableStateFlow(MainTab.REAL)
    private val lastBattleReport = MutableStateFlow<BattleReport?>(null)
    private val lastExploreOutcome = MutableStateFlow<ExploreOutcome?>(null)
    private val feedback = MutableStateFlow<Pair<String, Boolean>?>(null)
    private val showNewGameDialog = MutableStateFlow(false)
    private val showEndingDialog = MutableStateFlow(false)

    private val baseDataFlow = combine(
        repository.playerFlow,
        repository.itemsFlow,
        repository.inventoryFlow,
        repository.logsFlow,
        repository.battleHistoryFlow
    ) { player, items, inventory, logs, battles ->
        DataSnapshot(player, items, inventory, logs, battles)
    }

    private val reportStateFlow = combine(
        lastBattleReport,
        lastExploreOutcome
    ) { battle, explore ->
        battle to explore
    }

    private val modalStateFlow = combine(
        showNewGameDialog,
        showEndingDialog
    ) { newGameDlg, endingDlg ->
        newGameDlg to endingDlg
    }

    val uiState: StateFlow<GameUiState> = combine(
        baseDataFlow,
        activeTab,
        reportStateFlow,
        feedback,
        modalStateFlow
    ) { data, tab, reports, fb, modals ->
        GameUiState(
            isReady = data.player != null,
            activeTab = tab,
            player = data.player ?: PlayerEntity(),
            itemsById = data.items.associateBy { it.id },
            inventory = data.inventory,
            logs = data.logs,
            battleHistory = data.battleHistory,
            lastBattleReport = reports.first,
            lastExploreOutcome = reports.second,
            feedbackMessage = fb?.first,
            feedbackIsError = fb?.second ?: false,
            showNewGameDialog = modals.first,
            showEndingDialog = modals.second
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureInitialized()
        }
    }

    fun selectTab(tab: MainTab) {
        activeTab.value = tab
    }

    fun dismissFeedback() {
        feedback.value = null
    }

    fun openNewGameDialog() {
        showNewGameDialog.value = true
    }

    fun closeNewGameDialog() {
        showNewGameDialog.value = false
    }

    fun dismissEndingDialog() {
        showEndingDialog.value = false
    }

    fun confirmNewGame() {
        viewModelScope.launch {
            repository.resetNewGame()
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            showNewGameDialog.value = false
            showEndingDialog.value = false
            activeTab.value = MainTab.REAL
            feedback.value = "Permainan baru dimulai dari Hari ke-1." to false
        }
    }

    fun performJob(jobId: String) = executeMutation { state ->
        engine.performJob(state.player, state.inventoryMap(), state.itemsById, jobId)
    }

    fun performRecovery(actionId: String) = executeMutation { state ->
        engine.performRecovery(state.player, state.inventoryMap(), state.itemsById, actionId)
    }

    fun performRealActivity(activityId: String) = executeMutation { state ->
        engine.performRealActivity(state.player, state.inventoryMap(), state.itemsById, activityId)
    }

    fun craftRecipe(recipeId: String) = executeMutation { state ->
        engine.craftRecipe(state.player, state.inventoryMap(), state.itemsById, recipeId)
    }

    fun upgradeGear(slot: String) = executeMutation { state ->
        engine.upgradeGear(state.player, state.inventoryMap(), state.itemsById, slot)
    }

    fun advanceDay() = executeMutation { state ->
        engine.advanceDay(state.player, state.inventoryMap(), state.itemsById)
    }

    fun buyItem(itemId: String) = executeMutation { state ->
        engine.buyItem(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun buyMarketDeal(itemId: String) = executeMutation { state ->
        engine.buyMarketDeal(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun equipItem(itemId: String) = executeMutation { state ->
        engine.equipItem(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun useItem(itemId: String, targetRegionId: String? = null) = executeMutation { state ->
        engine.useItem(state.player, state.inventoryMap(), state.itemsById, itemId, targetRegionId)
    }

    fun usePotion(itemId: String) = useItem(itemId)

    fun sellItem(itemId: String, sellAll: Boolean) = executeMutation { state ->
        engine.sellItem(state.player, state.inventoryMap(), state.itemsById, itemId, sellAll)
    }

    fun sellLootOnline(itemId: String, sellAll: Boolean) = executeMutation { state ->
        engine.sellLootOnline(state.player, state.inventoryMap(), state.itemsById, itemId, sellAll)
    }

    fun runQuest(questId: String) = executeMutation { state ->
        engine.runQuest(state.player, state.inventoryMap(), state.itemsById, questId)
    }

    fun autoRunQuest(questId: String, maxRuns: Int = 5) = executeMutation { state ->
        engine.autoRunQuest(state.player, state.inventoryMap(), state.itemsById, questId, maxRuns)
    }

    fun fieldRest() = executeMutation { state ->
        engine.fieldRest(state.player, state.inventoryMap(), state.itemsById)
    }

    fun bulkSellCommons() = executeMutation { state ->
        engine.bulkSellCommons(state.player, state.inventoryMap(), state.itemsById)
    }

    fun setQuickBarSlot(slotIndex: Int, itemId: String?) = executeMutation { state ->
        engine.setQuickBarSlot(state.player, state.inventoryMap(), slotIndex, itemId)
    }

    fun toggleQuickBarCollapsed() = executeMutation { state ->
        engine.toggleQuickBarCollapsed(state.player, state.inventoryMap())
    }

    fun exploreRegion(regionId: String) = executeMutation { state ->
        engine.exploreRegion(state.player, state.inventoryMap(), state.itemsById, regionId)
    }

    fun challengeRegionalBoss(regionId: String) = executeMutation { state ->
        engine.challengeRegionalBoss(state.player, state.inventoryMap(), state.itemsById, regionId)
    }

    fun claimBounty(bountyId: String) = executeMutation { state ->
        engine.claimBounty(state.player, state.inventoryMap(), state.itemsById, bountyId)
    }

    fun startDungeon() = executeMutation { state ->
        engine.startDungeon(state.player, state.inventoryMap(), state.itemsById)
    }

    fun continueDungeon() = executeMutation { state ->
        engine.continueDungeon(state.player, state.inventoryMap(), state.itemsById)
    }

    fun retreatDungeon() = executeMutation { state ->
        engine.retreatDungeon(state.player, state.inventoryMap(), state.itemsById)
    }

    fun resolveRandomEvent(choiceId: String) = executeMutation { state ->
        engine.resolveRandomEvent(state.player, state.inventoryMap(), state.itemsById, choiceId)
    }

    // ---- Fantasy Life: Home & Businesses ----

    fun buyHome(tierId: HomeTierId) = executeMutation { state ->
        engine.buyHome(state.player, state.inventoryMap(), state.itemsById, tierId)
    }

    fun upgradeHomeRoom(roomId: RoomId) = executeMutation { state ->
        engine.upgradeHomeRoom(state.player, state.inventoryMap(), roomId)
    }

    fun buyAndPlaceFurniture(furnitureId: String) = executeMutation { state ->
        engine.buyAndPlaceFurniture(state.player, state.inventoryMap(), furnitureId)
    }

    fun customizeHome(
        customName: String? = null,
        wallTheme: WallThemeId? = null,
        favoriteDecorId: String? = null,
        updateFavoriteDecor: Boolean = false
    ) = executeMutation { state ->
        engine.customizeHome(state.player, state.inventoryMap(), customName, wallTheme, favoriteDecorId, updateFavoriteDecor)
    }

    fun payHomeUpkeep() = executeMutation { state ->
        engine.payHomeUpkeep(state.player, state.inventoryMap())
    }

    fun upgradeHomeLuxury() = executeMutation { state ->
        engine.upgradeHomeLuxury(state.player, state.inventoryMap())
    }

    fun buildBusiness(businessId: BusinessId) = executeMutation { state ->
        engine.buildBusiness(state.player, state.inventoryMap(), businessId)
    }

    fun upgradeBusiness(businessId: BusinessId) = executeMutation { state ->
        engine.upgradeBusiness(state.player, state.inventoryMap(), businessId)
    }

    fun upgradeBusinessFranchise() = executeMutation { state ->
        engine.upgradeBusinessFranchise(state.player, state.inventoryMap())
    }

    fun hireBusinessManager(businessId: BusinessId) = executeMutation { state ->
        engine.hireBusinessManager(state.player, state.inventoryMap(), businessId)
    }

    fun customizeBusiness(
        businessId: BusinessId,
        customName: String? = null,
        specialtyId: String? = null
    ) = executeMutation { state ->
        engine.customizeBusiness(state.player, state.inventoryMap(), businessId, customName, specialtyId)
    }

    // ---- Real World: Bank, Friends, Weekend, Quick Tasks, Career & Charity ----

    fun depositBank(amount: Long) = executeMutation { state ->
        engine.depositBank(state.player, state.inventoryMap(), amount)
    }

    fun withdrawBank(amount: Long) = executeMutation { state ->
        engine.withdrawBank(state.player, state.inventoryMap(), state.itemsById, amount)
    }

    fun promoteCareer() = executeMutation { state ->
        engine.promoteCareer(state.player, state.inventoryMap(), state.itemsById)
    }

    fun donateCharity(amount: Long) = executeMutation { state ->
        engine.donateCharity(state.player, state.inventoryMap(), amount)
    }

    fun chatWithFriend(friendId: FriendId) = executeMutation { state ->
        engine.chatWithFriend(state.player, state.inventoryMap(), friendId)
    }

    fun claimWeekendActivity(mode: String) = executeMutation { state ->
        engine.claimWeekendActivity(state.player, state.inventoryMap(), state.itemsById, mode)
    }

    fun claimQuickTask(taskId: String) = executeMutation { state ->
        engine.claimQuickTask(state.player, state.inventoryMap(), state.itemsById, taskId)
    }

    // ---- Fantasy: Time of Day, Region Locations, Map Fragment, Reputation, Village NPCs & Companions ----

    fun toggleTimeOfDay() = executeMutation { state ->
        engine.toggleTimeOfDay(state.player, state.inventoryMap())
    }

    fun visitRegionLocation(regionId: String, locationId: String) = executeMutation { state ->
        engine.visitRegionLocation(state.player, state.inventoryMap(), state.itemsById, regionId, locationId)
    }

    fun useMapFragment(regionId: String) = executeMutation { state ->
        engine.useMapFragment(state.player, state.inventoryMap(), state.itemsById, regionId)
    }

    fun claimReputationMilestone(regionId: String) = executeMutation { state ->
        engine.claimReputationMilestone(state.player, state.inventoryMap(), state.itemsById, regionId)
    }

    fun buyCompanion(companionId: String) = executeMutation { state ->
        engine.buyCompanion(state.player, state.inventoryMap(), companionId)
    }

    fun setActiveCompanion(companionId: String?) = executeMutation { state ->
        engine.setActiveCompanion(state.player, state.inventoryMap(), companionId)
    }

    fun useVillageHealer() = executeMutation { state ->
        engine.useVillageHealer(state.player, state.inventoryMap(), state.itemsById)
    }

    fun useVillageTrainer(stat: String) = executeMutation { state ->
        engine.useVillageTrainer(state.player, state.inventoryMap(), stat)
    }

    fun buyVillageMerchantItem(itemId: String) = executeMutation { state ->
        engine.buyVillageMerchantItem(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun performRebirth() = executeMutation { state ->
        engine.performRebirth(state.player, state.inventoryMap(), state.itemsById).also { res ->
            if (res.ok) showEndingDialog.value = false
        }
    }

    fun applyDebugOverride(heroLevel: Int?, money: Long?, energy: Int?) = executeMutation { state ->
        engine.applyDebugOverride(state.player, state.inventoryMap(), state.itemsById, heroLevel, money, energy)
    }

    private fun executeMutation(block: (GameUiState) -> EngineMutation) {
        val current = uiState.value
        if (!current.isReady) return
        val previousKeys = current.inventory.map { it.itemId }.toSet()
        val mutation = block(current)
        if (!mutation.ok) {
            feedback.value = mutation.message to true
            return
        }
        viewModelScope.launch {
            repository.applyMutation(mutation, previousKeys)
            if (mutation.battleReport != null) {
                lastBattleReport.value = mutation.battleReport
            }
            if (mutation.exploreOutcome != null) {
                lastExploreOutcome.value = mutation.exploreOutcome
            }
            if (mutation.endingTriggered) {
                showEndingDialog.value = true
            }
            val extras = buildList {
                addAll(mutation.unlockToasts)
                if (mutation.completedGoalTitles.isNotEmpty()) {
                    add("Tujuan tercapai: ${mutation.completedGoalTitles.joinToString(", ")}!")
                }
            }
            val finalMsg = if (extras.isNotEmpty()) {
                "${mutation.message} • ${extras.joinToString(" • ")}"
            } else {
                mutation.message
            }
            feedback.value = finalMsg to false
        }
    }

    private fun GameUiState.inventoryMap(): Map<String, Int> {
        return inventory.associate { it.itemId to it.quantity }
    }

    private data class DataSnapshot(
        val player: PlayerEntity?,
        val items: List<ItemEntity>,
        val inventory: List<InventoryEntity>,
        val logs: List<GameLogEntity>,
        val battleHistory: List<BattleHistoryEntity>
    )
}
