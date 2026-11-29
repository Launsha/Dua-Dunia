package com.duadunia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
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

    fun useItem(itemId: String) = executeMutation { state ->
        engine.useItem(state.player, state.inventoryMap(), state.itemsById, itemId)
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
