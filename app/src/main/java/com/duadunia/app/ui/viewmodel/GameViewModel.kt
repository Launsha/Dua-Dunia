package com.duadunia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.config.validateProgressionRequirements
import com.duadunia.app.data.backup.ParseImportResult
import com.duadunia.app.data.backup.SaveBackupManager
import com.duadunia.app.data.backup.SaveImportPreview
import com.duadunia.app.data.backup.SaveSettingsSnapshot
import com.duadunia.app.data.backup.SelfTestReport
import com.duadunia.app.data.local.DuaDuniaDatabase
import com.duadunia.app.data.model.BackupEntity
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
import com.duadunia.app.engine.assignPartnerBusiness
import com.duadunia.app.engine.breakUpRelationship
import com.duadunia.app.engine.buildBusiness
import com.duadunia.app.engine.buyAndPlaceFurniture
import com.duadunia.app.engine.buyCompanion
import com.duadunia.app.engine.buyHome
import com.duadunia.app.engine.buyVillageMerchantItem
import com.duadunia.app.engine.chatWithFriend
import com.duadunia.app.engine.claimQuickTask
import com.duadunia.app.engine.claimReputationMilestone
import com.duadunia.app.engine.claimWeekendActivity
import com.duadunia.app.engine.clearRelationshipScene
import com.duadunia.app.engine.customizeBusiness
import com.duadunia.app.engine.customizeHome
import com.duadunia.app.engine.depositBank
import com.duadunia.app.engine.giveRelationshipGift
import com.duadunia.app.engine.goOnRelationshipDate
import com.duadunia.app.engine.helpRelationshipQuest
import com.duadunia.app.engine.hireBusinessManager
import com.duadunia.app.engine.interactRelationshipChat
import com.duadunia.app.engine.payHomeUpkeep
import com.duadunia.app.engine.proposeRelationshipConfession
import com.duadunia.app.engine.resolveRelationshipConflict
import com.duadunia.app.engine.setActiveCompanion
import com.duadunia.app.engine.togglePartnerHomeLiving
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
    REAL, FANTASY, RELATIONSHIPS, INVENTORY, LOG
}

data class GameUiState(
    val isReady: Boolean = false,
    val showTitleScreen: Boolean = false,
    val activeTab: MainTab = MainTab.REAL,
    val muted: Boolean = false,
    val player: PlayerEntity = PlayerEntity(),
    val itemsById: Map<String, ItemEntity> = emptyMap(),
    val inventory: List<InventoryEntity> = emptyList(),
    val logs: List<GameLogEntity> = emptyList(),
    val battleHistory: List<BattleHistoryEntity> = emptyList(),
    val autosaves: List<BackupEntity> = emptyList(),
    val preImportBackup: BackupEntity? = null,
    val lastBattleReport: BattleReport? = null,
    val lastExploreOutcome: ExploreOutcome? = null,
    val feedbackMessage: String? = null,
    val feedbackIsError: Boolean = false,
    val showNewGameDialog: Boolean = false,
    val showEndingDialog: Boolean = false,
    val showQuickRecoverySheet: Boolean = false,
    val showSettingsDialog: Boolean = false,
    val dismissedBackupReminderDay: Int = -1,
    val pendingImportPreview: SaveImportPreview? = null,
    val pendingImportError: String? = null,
    val lastSelfTestReport: SelfTestReport? = null
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(DuaDuniaDatabase.getInstance(application))
    val engine = GameEngine()

    private val activeTab = MutableStateFlow(MainTab.REAL)
    private val muted = MutableStateFlow(false)
    private val showTitleScreen = MutableStateFlow(false)
    private val lastBattleReport = MutableStateFlow<BattleReport?>(null)
    private val lastExploreOutcome = MutableStateFlow<ExploreOutcome?>(null)
    private val feedback = MutableStateFlow<Pair<String, Boolean>?>(null)
    private val showNewGameDialog = MutableStateFlow(false)
    private val showEndingDialog = MutableStateFlow(false)
    private val showQuickRecoverySheet = MutableStateFlow(false)
    private val showSettingsDialog = MutableStateFlow(false)
    private val dismissedBackupReminderDay = MutableStateFlow(-1)
    private val pendingImportPreview = MutableStateFlow<SaveImportPreview?>(null)
    private val pendingImportError = MutableStateFlow<String?>(null)
    private val lastSelfTestReport = MutableStateFlow<SelfTestReport?>(null)

    private val baseDataFlow = combine(
        repository.playerFlow,
        repository.itemsFlow,
        repository.inventoryFlow,
        repository.logsFlow,
        repository.battleHistoryFlow
    ) { player, items, inventory, logs, battles ->
        DataSnapshot(player, items, inventory, logs, battles)
    }

    private val extraDataFlow = combine(
        baseDataFlow,
        repository.backupsFlow,
        muted,
        showTitleScreen,
        dismissedBackupReminderDay
    ) { data, backups, isMuted, titleScreen, dismissedDay ->
        ExtraSnapshot(data, backups, isMuted, titleScreen, dismissedDay)
    }

    private val reportStateFlow = combine(
        lastBattleReport,
        lastExploreOutcome,
        lastSelfTestReport
    ) { battle, explore, selfTest ->
        Triple(battle, explore, selfTest)
    }

    private val modalStateFlow = combine(
        showNewGameDialog,
        showEndingDialog,
        showQuickRecoverySheet,
        showSettingsDialog
    ) { newGameDlg, endingDlg, quickRec, settingsDlg ->
        ModalSnapshot(newGameDlg, endingDlg, quickRec, settingsDlg)
    }

    private val importUiFlow = combine(
        pendingImportPreview,
        pendingImportError
    ) { preview, err ->
        preview to err
    }

    val uiState: StateFlow<GameUiState> = combine(
        extraDataFlow,
        activeTab,
        reportStateFlow,
        feedback,
        combine(modalStateFlow, importUiFlow) { m, imp -> m to imp }
    ) { extra, tab, reports, fb, modalPair ->
        val data = extra.data
        val modals = modalPair.first
        val imp = modalPair.second
        val autosaves = extra.backups.filter { it.kind == "AUTOSAVE" }
        val preImport = extra.backups.firstOrNull { it.kind == "PRE_IMPORT" }
        GameUiState(
            isReady = data.player != null,
            showTitleScreen = extra.showTitleScreen,
            activeTab = tab,
            muted = extra.muted,
            player = data.player ?: PlayerEntity(),
            itemsById = data.items.associateBy { it.id },
            inventory = data.inventory,
            logs = data.logs,
            battleHistory = data.battleHistory,
            autosaves = autosaves,
            preImportBackup = preImport,
            lastBattleReport = reports.first,
            lastExploreOutcome = reports.second,
            feedbackMessage = fb?.first,
            feedbackIsError = fb?.second ?: false,
            showNewGameDialog = modals.showNewGameDialog,
            showEndingDialog = modals.showEndingDialog,
            showQuickRecoverySheet = modals.showQuickRecoverySheet,
            showSettingsDialog = modals.showSettingsDialog,
            dismissedBackupReminderDay = extra.dismissedBackupReminderDay,
            pendingImportPreview = imp.first,
            pendingImportError = imp.second,
            lastSelfTestReport = reports.third
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = GameUiState()
    )

    init {
        validateProgressionRequirements()
        viewModelScope.launch {
            val hadExistingSave = repository.ensureInitialized()
            showTitleScreen.value = !hadExistingSave
        }
    }

    fun startNewAdventure() {
        showTitleScreen.value = false
    }

    fun selectTab(tab: MainTab) {
        activeTab.value = tab
    }

    fun toggleMute() {
        muted.value = !muted.value
    }

    fun openQuickRecovery() {
        showQuickRecoverySheet.value = true
    }

    fun closeQuickRecovery() {
        showQuickRecoverySheet.value = false
    }

    fun openSettings() {
        pendingImportError.value = null
        showSettingsDialog.value = true
    }

    fun closeSettings() {
        showSettingsDialog.value = false
    }

    fun dismissBackupReminder() {
        dismissedBackupReminderDay.value = uiState.value.player.day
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
            showTitleScreen.value = false
            activeTab.value = MainTab.REAL
            feedback.value = "Permainan baru dimulai dari Hari ke-1." to false
        }
    }

    fun performJob(jobId: String) = executeMutation { state ->
        engine.performJob(state.player, state.inventoryMap(), state.itemsById, jobId)
    }

    fun performRecovery(actionId: String) = executeMutation { state ->
        val world = if (state.activeTab == MainTab.FANTASY) "FANTASY" else "REAL"
        engine.performRecovery(state.player, state.inventoryMap(), state.itemsById, actionId, logWorld = world)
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
        engine.autoRunQuest(
            state.player,
            state.inventoryMap(),
            state.itemsById,
            questId,
            maxRuns,
            state.player.autoRestEnabled,
            state.player.autoRestThresholdPct
        )
    }

    fun setAutoRestConfig(enabled: Boolean, thresholdPct: Int) = executeMutation { state ->
        engine.setAutoRestConfig(state.player, state.inventoryMap(), enabled, thresholdPct)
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

    fun applyDebugOverride(heroLevel: Int?, money: Long?, energy: Int?, careerRank: Int? = null) = executeMutation { state ->
        engine.applyDebugOverride(state.player, state.inventoryMap(), state.itemsById, heroLevel, money, energy, careerRank)
    }

    // ---- Romance & Relationships (18+ Wholesome, Up to 5 Partners) ----

    fun interactRelationshipChat(characterId: String) = executeMutation { state ->
        engine.interactRelationshipChat(state.player, state.inventoryMap(), state.itemsById, characterId)
    }

    fun giveRelationshipGift(characterId: String, itemId: String) = executeMutation { state ->
        engine.giveRelationshipGift(state.player, state.inventoryMap(), state.itemsById, characterId, itemId)
    }

    fun goOnRelationshipDate(characterId: String, dateId: String) = executeMutation { state ->
        engine.goOnRelationshipDate(state.player, state.inventoryMap(), state.itemsById, characterId, dateId)
    }

    fun helpRelationshipQuest(characterId: String) = executeMutation { state ->
        engine.helpRelationshipQuest(state.player, state.inventoryMap(), state.itemsById, characterId)
    }

    fun proposeRelationshipConfession(characterId: String) = executeMutation { state ->
        engine.proposeRelationshipConfession(state.player, state.inventoryMap(), characterId)
    }

    fun breakUpRelationship(characterId: String) = executeMutation { state ->
        engine.breakUpRelationship(state.player, state.inventoryMap(), characterId)
    }

    fun togglePartnerHomeLiving(characterId: String) = executeMutation { state ->
        engine.togglePartnerHomeLiving(state.player, state.inventoryMap(), characterId)
    }

    fun assignPartnerBusiness(characterId: String, businessId: BusinessId?) = executeMutation { state ->
        engine.assignPartnerBusiness(state.player, state.inventoryMap(), characterId, businessId)
    }

    fun resolveRelationshipConflict(choice: String) = executeMutation { state ->
        engine.resolveRelationshipConflict(state.player, state.inventoryMap(), choice)
    }

    fun clearRelationshipScene() = executeMutation { state ->
        engine.clearRelationshipScene(state.player, state.inventoryMap())
    }

    fun currentSettingsSnapshot(state: GameUiState = uiState.value): SaveSettingsSnapshot {
        return SaveSettingsSnapshot(
            muted = state.muted,
            activeTab = state.activeTab.name,
            autoRestEnabled = state.player.autoRestEnabled,
            autoRestThresholdPct = state.player.autoRestThresholdPct,
            quickBarSlotsJson = state.player.quickBarSlotsJson,
            quickBarCollapsed = state.player.quickBarCollapsed
        )
    }

    fun prepareExportSave(onReady: (filename: String, json: String) -> Unit) {
        viewModelScope.launch {
            val res = repository.buildExportJsonAndMarkExported(currentSettingsSnapshot())
            if (res == null) {
                feedback.value = "Gagal mengekspor data simpanan." to true
                return@launch
            }
            dismissedBackupReminderDay.value = uiState.value.player.day
            onReady(res.first, res.second)
        }
    }

    fun notifyExportSuccess(message: String) {
        feedback.value = message to false
    }

    fun notifyFeedbackError(message: String) {
        feedback.value = message to true
    }

    fun inspectImportJson(rawText: String) {
        when (val res = SaveBackupManager.validateAndParseImportJson(rawText)) {
            is ParseImportResult.Success -> {
                pendingImportError.value = null
                pendingImportPreview.value = res.preview
            }
            is ParseImportResult.Failure -> {
                pendingImportPreview.value = null
                pendingImportError.value = res.error
                if (uiState.value.showTitleScreen) {
                    feedback.value = res.error to true
                }
            }
        }
    }

    fun clearImportPreview() {
        pendingImportPreview.value = null
        pendingImportError.value = null
    }

    fun confirmImportSave() {
        val preview = pendingImportPreview.value ?: return
        val wasTitle = uiState.value.showTitleScreen
        viewModelScope.launch {
            repository.restoreFromPayload(
                payload = preview.payload,
                backupBeforeOverwrite = !wasTitle,
                currentSettings = currentSettingsSnapshot()
            )
            muted.value = preview.payload.settings.muted
            activeTab.value = when (preview.payload.settings.activeTab) {
                "FANTASY" -> MainTab.FANTASY
                "RELATIONSHIPS" -> MainTab.RELATIONSHIPS
                "INVENTORY" -> MainTab.INVENTORY
                "LOG" -> MainTab.LOG
                else -> MainTab.REAL
            }
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            pendingImportPreview.value = null
            pendingImportError.value = null
            showSettingsDialog.value = false
            showTitleScreen.value = false
            feedback.value = "Simpanan berhasil diimpor: Hari ${preview.day}, Level ${preview.heroLevel}." to false
        }
    }

    fun restorePreImportBackup() {
        val backup = uiState.value.preImportBackup ?: return
        val payload = SaveBackupManager.parsePayloadJsonString(backup.payloadJson)
        if (payload == null) {
            feedback.value = "Cadangan pra-impor rusak atau tidak dapat dibaca." to true
            return
        }
        viewModelScope.launch {
            repository.restoreFromPayload(
                payload = payload,
                backupBeforeOverwrite = false,
                currentSettings = currentSettingsSnapshot()
            )
            muted.value = payload.settings.muted
            activeTab.value = when (payload.settings.activeTab) {
                "FANTASY" -> MainTab.FANTASY
                "RELATIONSHIPS" -> MainTab.RELATIONSHIPS
                "INVENTORY" -> MainTab.INVENTORY
                "LOG" -> MainTab.LOG
                else -> MainTab.REAL
            }
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            showSettingsDialog.value = false
            feedback.value = "Simpanan sebelumnya dipulihkan (Hari ${backup.day}, Lv ${backup.heroLevel})." to false
        }
    }

    fun restoreAutosave(backup: BackupEntity) {
        val payload = SaveBackupManager.parsePayloadJsonString(backup.payloadJson)
        if (payload == null) {
            feedback.value = "Cadangan otomatis rusak atau tidak dapat dibaca." to true
            return
        }
        viewModelScope.launch {
            repository.restoreFromPayload(
                payload = payload,
                backupBeforeOverwrite = true,
                currentSettings = currentSettingsSnapshot()
            )
            muted.value = payload.settings.muted
            activeTab.value = when (payload.settings.activeTab) {
                "FANTASY" -> MainTab.FANTASY
                "RELATIONSHIPS" -> MainTab.RELATIONSHIPS
                "INVENTORY" -> MainTab.INVENTORY
                "LOG" -> MainTab.LOG
                else -> MainTab.REAL
            }
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            showSettingsDialog.value = false
            feedback.value = "Cadangan otomatis Hari ${backup.day} (Lv ${backup.heroLevel}) dipulihkan." to false
        }
    }

    fun runBackupSelfTest() {
        viewModelScope.launch {
            val state = uiState.value
            val snap = currentSettingsSnapshot(state)
            val full = repository.getFullSnapshotForSelfTest(snap)
            val report = if (full != null) {
                SaveBackupManager.runExportImportSelfTest(
                    full.player,
                    full.inventory,
                    full.logs,
                    full.battleHistory,
                    full.settings
                )
            } else {
                SaveBackupManager.runExportImportSelfTest(
                    state.player,
                    state.inventory,
                    state.logs,
                    state.battleHistory,
                    snap
                )
            }
            lastSelfTestReport.value = report
        }
    }

    private fun executeMutation(block: (GameUiState) -> EngineMutation) {
        val current = uiState.value
        if (!current.isReady) return
        val previousDay = current.player.day
        val previousKeys = current.inventory.map { it.itemId }.toSet()
        val mutation = block(current)
        if (!mutation.ok) {
            feedback.value = mutation.message to true
            return
        }
        viewModelScope.launch {
            repository.applyMutation(mutation, previousKeys)
            if (mutation.player.day > previousDay &&
                mutation.player.day % ScaleConfig.AUTOSAVE_INTERVAL_DAYS == 0
            ) {
                repository.saveRollingAutosave(
                    currentSettingsSnapshot(current.copy(player = mutation.player))
                )
            }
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

    private data class ExtraSnapshot(
        val data: DataSnapshot,
        val backups: List<BackupEntity>,
        val muted: Boolean,
        val showTitleScreen: Boolean,
        val dismissedBackupReminderDay: Int
    )

    private data class ModalSnapshot(
        val showNewGameDialog: Boolean,
        val showEndingDialog: Boolean,
        val showQuickRecoverySheet: Boolean,
        val showSettingsDialog: Boolean
    )
}
