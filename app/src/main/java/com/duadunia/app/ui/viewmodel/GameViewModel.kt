package com.duadunia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duadunia.app.data.local.DuaDuniaDatabase
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity
import com.duadunia.app.data.repository.GameRepository
import com.duadunia.app.engine.BattleReport
import com.duadunia.app.engine.EngineMutation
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
    val lastBattleReport: BattleReport? = null,
    val feedbackMessage: String? = null,
    val feedbackIsError: Boolean = false,
    val showNewGameDialog: Boolean = false
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(DuaDuniaDatabase.getInstance(application))
    val engine = GameEngine()

    private val activeTab = MutableStateFlow(MainTab.REAL)
    private val lastBattleReport = MutableStateFlow<BattleReport?>(null)
    private val feedback = MutableStateFlow<Pair<String, Boolean>?>(null)
    private val showNewGameDialog = MutableStateFlow(false)

    private val baseDataFlow = combine(
        repository.playerFlow,
        repository.itemsFlow,
        repository.inventoryFlow,
        repository.logsFlow
    ) { player, items, inventory, logs ->
        DataSnapshot(player, items, inventory, logs)
    }

    val uiState: StateFlow<GameUiState> = combine(
        baseDataFlow,
        activeTab,
        lastBattleReport,
        feedback,
        showNewGameDialog
    ) { data, tab, report, fb, dialog ->
        GameUiState(
            isReady = data.player != null,
            activeTab = tab,
            player = data.player ?: PlayerEntity(),
            itemsById = data.items.associateBy { it.id },
            inventory = data.inventory,
            logs = data.logs,
            lastBattleReport = report,
            feedbackMessage = fb?.first,
            feedbackIsError = fb?.second ?: false,
            showNewGameDialog = dialog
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

    fun confirmNewGame() {
        viewModelScope.launch {
            repository.resetNewGame()
            lastBattleReport.value = null
            showNewGameDialog.value = false
            activeTab.value = MainTab.REAL
            feedback.value = "Permainan baru dimulai dari Hari ke-1." to false
        }
    }

    fun performJob(jobId: String) = executeMutation { state ->
        engine.performJob(state.player, state.inventoryMap(), jobId)
    }

    fun performRecovery(actionId: String) = executeMutation { state ->
        engine.performRecovery(state.player, state.inventoryMap(), actionId)
    }

    fun advanceDay() = executeMutation { state ->
        engine.advanceDay(state.player, state.inventoryMap())
    }

    fun buyItem(itemId: String) = executeMutation { state ->
        engine.buyItem(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun equipItem(itemId: String) = executeMutation { state ->
        engine.equipItem(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun usePotion(itemId: String) = executeMutation { state ->
        engine.usePotion(state.player, state.inventoryMap(), state.itemsById, itemId)
    }

    fun sellItem(itemId: String, sellAll: Boolean) = executeMutation { state ->
        engine.sellItem(state.player, state.inventoryMap(), state.itemsById, itemId, sellAll)
    }

    fun runQuest(questId: String) = executeMutation { state ->
        engine.runQuest(state.player, state.inventoryMap(), state.itemsById, questId)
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
            feedback.value = mutation.message to false
        }
    }

    private fun GameUiState.inventoryMap(): Map<String, Int> {
        return inventory.associate { it.itemId to it.quantity }
    }

    private data class DataSnapshot(
        val player: PlayerEntity?,
        val items: List<ItemEntity>,
        val inventory: List<InventoryEntity>,
        val logs: List<GameLogEntity>
    )
}
