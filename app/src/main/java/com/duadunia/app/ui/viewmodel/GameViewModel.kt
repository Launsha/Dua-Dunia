package com.duadunia.app.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duadunia.app.config.BusinessId
import com.duadunia.app.config.EnemyType
import com.duadunia.app.config.FriendId
import com.duadunia.app.config.GameCatalog
import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.HomeTierId
import com.duadunia.app.config.PartnerMood
import com.duadunia.app.config.QuestDifficulty
import com.duadunia.app.config.RelationshipCatalog
import com.duadunia.app.config.RelationshipConfig
import com.duadunia.app.config.RelationshipStage
import com.duadunia.app.config.RoomId
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.SkillId
import com.duadunia.app.config.WallThemeId
import com.duadunia.app.config.formatCompactNumber
import com.duadunia.app.config.getCareerRankMeta
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getMaxTotalSkillLevel
import com.duadunia.app.config.getTierMeta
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
import com.duadunia.app.engine.getHomeState
import com.duadunia.app.engine.getQuickTasks
import com.duadunia.app.engine.getStringBoolMap
import com.duadunia.app.engine.getStringIntMap
import com.duadunia.app.engine.giveRelationshipGift
import com.duadunia.app.engine.goOnRelationshipDate
import com.duadunia.app.engine.helpRelationshipQuest
import com.duadunia.app.engine.hireBusinessManager
import com.duadunia.app.engine.interactRelationshipChat
import com.duadunia.app.engine.parseRelConflict
import com.duadunia.app.engine.parseRelScene
import com.duadunia.app.engine.parseRelationshipsMap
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MainTab {
    REAL, FANTASY, RELATIONSHIPS, INVENTORY
}

enum class AppSubScreen {
    NONE, LOG, SETTINGS
}

data class TabAttentionBadges(
    val real: Boolean = false,
    val fantasy: Boolean = false,
    val relationships: Boolean = false,
    val inventory: Boolean = false,
    val log: Boolean = false,
    val settings: Boolean = false
)

data class GameUiState(
    val isReady: Boolean = false,
    val showTitleScreen: Boolean = false,
    val activeTab: MainTab = MainTab.REAL,
    val subScreen: AppSubScreen = AppSubScreen.NONE,
    val selectedSubTabByTab: Map<String, String> = mapOf(
        "REAL" to "DAILY",
        "FANTASY" to "MAP",
        "RELATIONSHIPS" to "ALL",
        "INVENTORY" to "ALL",
        "LOG" to "LOG"
    ),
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
    val popupState: PopupManagerState = PopupManagerState(),
    val badges: TabAttentionBadges = TabAttentionBadges(),
    val dismissedBackupReminderDay: Int = -1,
    val pendingImportPreview: SaveImportPreview? = null,
    val pendingImportError: String? = null,
    val lastSelfTestReport: SelfTestReport? = null,
    val versionTapCount: Int = 0
)

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(DuaDuniaDatabase.getInstance(application))
    val engine = GameEngine()
    private val popupReducer = PopupQueueReducer()

    private val activeTab = MutableStateFlow(MainTab.REAL)
    private val subScreen = MutableStateFlow(AppSubScreen.NONE)
    private val selectedSubTabByTab = MutableStateFlow(
        mapOf(
            "REAL" to "DAILY",
            "FANTASY" to "MAP",
            "RELATIONSHIPS" to "ALL",
            "INVENTORY" to "ALL",
            "LOG" to "LOG"
        )
    )
    private val muted = MutableStateFlow(false)
    private val showTitleScreen = MutableStateFlow(false)
    private val lastBattleReport = MutableStateFlow<BattleReport?>(null)
    private val lastExploreOutcome = MutableStateFlow<ExploreOutcome?>(null)
    private val popupState = MutableStateFlow(PopupManagerState())
    private val hasUnseenInventory = MutableStateFlow(false)
    private val hasUnreadLog = MutableStateFlow(false)
    private val dismissedBackupReminderDay = MutableStateFlow(-1)
    private val pendingImportPreview = MutableStateFlow<SaveImportPreview?>(null)
    private val pendingImportError = MutableStateFlow<String?>(null)
    private val lastSelfTestReport = MutableStateFlow<SelfTestReport?>(null)
    private val versionTapCount = MutableStateFlow(0)

    private var popupSchedulerJob: Job? = null
    private var toastPrunerJob: Job? = null
    private var lastHandledPendingEventId: String? = null
    private var lastHandledRelConflictId: String? = null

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

    private val navStateFlow = combine(
        activeTab,
        subScreen,
        selectedSubTabByTab,
        hasUnseenInventory,
        hasUnreadLog
    ) { tab, sub, subTabs, unseenInv, unreadLog ->
        NavSnapshot(tab, sub, subTabs, unseenInv, unreadLog)
    }

    private val reportStateFlow = combine(
        lastBattleReport,
        lastExploreOutcome,
        lastSelfTestReport,
        versionTapCount
    ) { battle, explore, selfTest, vCount ->
        ReportSnapshot(battle, explore, selfTest, vCount)
    }

    private val importUiFlow = combine(
        pendingImportPreview,
        pendingImportError
    ) { preview, err ->
        preview to err
    }

    val uiState: StateFlow<GameUiState> = combine(
        extraDataFlow,
        navStateFlow,
        reportStateFlow,
        popupState,
        importUiFlow
    ) { extra, nav, reports, popups, imp ->
        val data = extra.data
        val player = data.player ?: PlayerEntity()
        val itemsById = data.items.associateBy { it.id }
        val autosaves = extra.backups.filter { it.kind == "AUTOSAVE" }
        val preImport = extra.backups.firstOrNull { it.kind == "PRE_IMPORT" }
        val badges = computeBadges(
            player = player,
            inventory = data.inventory,
            hasUnseenInventory = nav.hasUnseenInventory,
            hasUnreadLog = nav.hasUnreadLog
        )
        GameUiState(
            isReady = data.player != null,
            showTitleScreen = extra.showTitleScreen,
            activeTab = nav.activeTab,
            subScreen = nav.subScreen,
            selectedSubTabByTab = nav.selectedSubTabByTab,
            muted = extra.muted,
            player = player,
            itemsById = itemsById,
            inventory = data.inventory,
            logs = data.logs,
            battleHistory = data.battleHistory,
            autosaves = autosaves,
            preImportBackup = preImport,
            lastBattleReport = reports.battle,
            lastExploreOutcome = reports.explore,
            popupState = popups,
            badges = badges,
            dismissedBackupReminderDay = extra.dismissedBackupReminderDay,
            pendingImportPreview = imp.first,
            pendingImportError = imp.second,
            lastSelfTestReport = reports.selfTest,
            versionTapCount = reports.versionTapCount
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
        viewModelScope.launch {
            repository.playerFlow.collect { player ->
                if (player == null || showTitleScreen.value) return@collect
                val pendingId = player.pendingEventId
                if (pendingId != null && pendingId != lastHandledPendingEventId) {
                    val event = GameCatalog.randomEventsById[pendingId]
                    if (event != null) {
                        lastHandledPendingEventId = pendingId
                        enqueuePopup(
                            payload = PopupPayload.RandomEventPopup(event),
                            dedupKey = "event_${event.id}_${player.day}"
                        )
                    }
                } else if (pendingId == null) {
                    lastHandledPendingEventId = null
                    popupState.update { popupReducer.dismissByKind(it, "RANDOM_EVENT") }
                }

                val conflict = if (player.pendingRelConflictJson.isNotBlank()) {
                    parseRelConflict(player.pendingRelConflictJson)
                } else null
                if (conflict != null && conflict.id != lastHandledRelConflictId) {
                    lastHandledRelConflictId = conflict.id
                    enqueuePopup(
                        payload = PopupPayload.RelConflictPopup(conflict),
                        dedupKey = "conflict_${conflict.id}"
                    )
                } else if (conflict == null) {
                    lastHandledRelConflictId = null
                    popupState.update { popupReducer.dismissByKind(it, "REL_CONFLICT") }
                }
            }
        }
    }

    private fun computeBadges(
        player: PlayerEntity,
        inventory: List<InventoryEntity>,
        hasUnseenInventory: Boolean,
        hasUnreadLog: Boolean
    ): TabAttentionBadges {
        val quickTasksReady = engine.getQuickTasks(player).any { it.currentCount >= it.targetCount && !it.claimed }
        val weekendReady = player.day % 7 == 0 && player.weekendActionClaimedDay != player.day
        val rank = player.careerRank.coerceIn(1, ScaleConfig.MAX_CAREER_RANK)
        val careerMeta = getCareerRankMeta(rank, getMaxTotalSkillLevel())
        val skillSum = GameCatalog.skills.sumOf { engine.getSkillLevel(player, it.id) }
        val heroTier = getHeroTier(player.heroLevel)
        val canPromote = rank < ScaleConfig.MAX_CAREER_RANK &&
            player.daysWorkedTotal >= careerMeta.daysNeededForNext &&
            skillSum >= careerMeta.skillSumNeededForNext &&
            heroTier >= careerMeta.minHeroTierForNext &&
            player.totalMoneyEarned >= careerMeta.minTotalMoneyEarnedForNext &&
            player.day >= careerMeta.minDaysPlayedForNext

        val home = engine.getHomeState(player)
        val bountiesReady = engine.getBounties(player).any { it.currentCount >= it.targetCount && !it.claimed }
        val repMap: Map<String, Int> = engine.getStringIntMap(player.regionReputationJson)
        val repClaimed: Map<String, Boolean> = engine.getStringBoolMap(player.regionRepMilestonesJson)
        val repReady = GameCatalog.regions.any { reg ->
            (repMap[reg.id] ?: 0) >= ScaleConfig.REGION_REP_MILESTONE_STEP && repClaimed[reg.id] != true
        }
        val bestiaryMap: Map<EnemyType, Int> = engine.getBestiaryMap(player)
        val bestiaryClaimed: Map<String, Boolean> = engine.getBestiaryMilestonesMap(player)
        val bestiaryReady = GameCatalog.bestiaryMilestones.any { m ->
            val count: Int = bestiaryMap[m.enemyType] ?: 0
            count >= m.targetKills && bestiaryClaimed[m.id] != true
        }

        val rels = parseRelationshipsMap(player.relationshipsJson)
        val relConflict = player.pendingRelConflictJson.isNotBlank()
        val partnerCount = rels.values.count { it.isPartner }
        val canConfess = partnerCount < RelationshipConfig.MAX_PARTNERS && rels.values.any { entry ->
            !entry.isPartner &&
                RelationshipCatalog.stageFor(entry.affection, false) == RelationshipStage.CLOSE &&
                entry.affection >= RelationshipConfig.CONFESSION_ACCEPT_MIN
        }
        val upsetPartner = rels.values.any { it.isPartner && it.mood == PartnerMood.UPSET }

        val mapFragQty = inventory.find { it.itemId == "item_map_fragment" }?.quantity ?: 0

        return TabAttentionBadges(
            real = quickTasksReady || weekendReady || canPromote,
            fantasy = home.upkeepUnpaid || bountiesReady || repReady || bestiaryReady,
            relationships = relConflict || canConfess || upsetPartner,
            inventory = mapFragQty > 0 || hasUnseenInventory,
            log = hasUnreadLog,
            settings = SaveBackupManager.isBackupReminderDue(player)
        )
    }

    fun recordUserTap() {
        val now = System.currentTimeMillis()
        popupState.update { popupReducer.recordTap(it, now) }
        schedulePopupPromotion()
    }

    private fun enqueuePopup(
        payload: PopupPayload,
        dedupKey: String = payload.kindKey,
        bypassCooldown: Boolean = payload.defaultBypassCooldown
    ) {
        val now = System.currentTimeMillis()
        popupState.update { popupReducer.enqueue(it, payload, dedupKey, bypassCooldown, now) }
        schedulePopupPromotion()
    }

    private fun schedulePopupPromotion() {
        popupSchedulerJob?.cancel()
        popupSchedulerJob = viewModelScope.launch {
            val now = System.currentTimeMillis()
            val wait = popupReducer.nextWaitMs(popupState.value, now) ?: return@launch
            if (wait > 0L) {
                delay(wait)
            }
            popupState.update { popupReducer.promoteIfReady(it, System.currentTimeMillis()) }
        }
    }

    fun showToast(text: String, isError: Boolean = false) {
        val now = System.currentTimeMillis()
        popupState.update { popupReducer.pushToast(it, text, isError, now) }
        scheduleToastPruner()
    }

    private fun scheduleToastPruner() {
        toastPrunerJob?.cancel()
        toastPrunerJob = viewModelScope.launch {
            while (popupState.value.toasts.isNotEmpty()) {
                val now = System.currentTimeMillis()
                val earliest = popupState.value.toasts.minOfOrNull { it.createdAtMs } ?: break
                val wait = ((earliest + PopupConfig.TOAST_AUTO_DISMISS_MS) - now).coerceAtLeast(100L)
                delay(wait)
                popupState.update { popupReducer.pruneToasts(it, System.currentTimeMillis()) }
            }
        }
    }

    fun dismissToast(id: Long) {
        popupState.update { popupReducer.dismissToast(it, id) }
    }

    fun dismissActivePopup(force: Boolean = false) {
        popupState.update { state ->
            val updated = popupReducer.dismissActive(state, force)
            popupReducer.recordTap(updated, System.currentTimeMillis())
        }
        schedulePopupPromotion()
    }

    fun startNewAdventure() {
        showTitleScreen.value = false
    }

    fun selectTab(tab: MainTab) {
        activeTab.value = tab
        subScreen.value = AppSubScreen.NONE
        if (tab == MainTab.INVENTORY) {
            hasUnseenInventory.value = false
        }
    }

    fun selectSubTab(sectionKey: String, subTabKey: String) {
        selectedSubTabByTab.update { it + (sectionKey to subTabKey) }
    }

    fun openLogSubScreen() {
        subScreen.value = AppSubScreen.LOG
        hasUnreadLog.value = false
    }

    fun openSettings() {
        pendingImportError.value = null
        subScreen.value = AppSubScreen.SETTINGS
    }

    fun closeSubScreen() {
        subScreen.value = AppSubScreen.NONE
    }

    fun handleVersionTap() {
        val next = versionTapCount.value + 1
        if (next >= 7) {
            versionTapCount.value = 0
            openDebugMenu()
        } else {
            versionTapCount.value = next
        }
    }

    fun toggleMute() {
        muted.value = !muted.value
    }

    fun openQuickRecovery() {
        enqueuePopup(PopupPayload.QuickRecovery, dedupKey = "quick_recovery", bypassCooldown = true)
    }

    fun openNewGameDialog() {
        enqueuePopup(PopupPayload.ConfirmNewGame, dedupKey = "confirm_new_game", bypassCooldown = true)
    }

    fun openDebugMenu() {
        enqueuePopup(PopupPayload.DebugMenu, dedupKey = "debug_menu", bypassCooldown = true)
    }

    fun dismissBackupReminder() {
        dismissedBackupReminderDay.value = uiState.value.player.day
    }

    fun confirmNewGame() {
        viewModelScope.launch {
            repository.resetNewGame()
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            lastHandledPendingEventId = null
            lastHandledRelConflictId = null
            hasUnseenInventory.value = false
            hasUnreadLog.value = false
            popupState.value = PopupManagerState()
            subScreen.value = AppSubScreen.NONE
            showTitleScreen.value = false
            activeTab.value = MainTab.REAL
            showToast("Permainan baru dimulai dari Hari ke-1.")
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

    fun resolveRandomEvent(choiceId: String) {
        popupState.update { popupReducer.dismissByKind(it, "RANDOM_EVENT") }
        executeMutation { state ->
            engine.resolveRandomEvent(state.player, state.inventoryMap(), state.itemsById, choiceId)
        }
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
            if (res.ok) popupState.update { popupReducer.dismissByKind(it, "ENDING") }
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

    fun resolveRelationshipConflict(choice: String) {
        popupState.update { popupReducer.dismissByKind(it, "REL_CONFLICT") }
        executeMutation { state ->
            engine.resolveRelationshipConflict(state.player, state.inventoryMap(), choice)
        }
    }

    fun clearRelationshipScene() {
        popupState.update { popupReducer.dismissByKind(it, "REL_SCENE") }
        executeMutation { state ->
            engine.clearRelationshipScene(state.player, state.inventoryMap())
        }
    }

    fun currentSettingsSnapshot(state: GameUiState = uiState.value): SaveSettingsSnapshot {
        val serializedTab = if (state.subScreen == AppSubScreen.LOG) "LOG" else state.activeTab.name
        return SaveSettingsSnapshot(
            muted = state.muted,
            activeTab = serializedTab,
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
                showToast("Gagal mengekspor data simpanan.", isError = true)
                return@launch
            }
            dismissedBackupReminderDay.value = uiState.value.player.day
            onReady(res.first, res.second)
        }
    }

    fun notifyExportSuccess(message: String) {
        showToast(message)
    }

    fun notifyFeedbackError(message: String) {
        showToast(message, isError = true)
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
                showToast(res.error, isError = true)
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
            applyImportedTab(preview.payload.settings.activeTab)
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            pendingImportPreview.value = null
            pendingImportError.value = null
            popupState.value = PopupManagerState()
            showTitleScreen.value = false
            showToast("Simpanan berhasil diimpor: Hari ${preview.day}, Level ${preview.heroLevel}.")
        }
    }

    fun restorePreImportBackup() {
        val backup = uiState.value.preImportBackup ?: return
        val payload = SaveBackupManager.parsePayloadJsonString(backup.payloadJson)
        if (payload == null) {
            showToast("Cadangan pra-impor rusak atau tidak dapat dibaca.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.restoreFromPayload(
                payload = payload,
                backupBeforeOverwrite = false,
                currentSettings = currentSettingsSnapshot()
            )
            muted.value = payload.settings.muted
            applyImportedTab(payload.settings.activeTab)
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            popupState.value = PopupManagerState()
            showToast("Simpanan sebelumnya dipulihkan (Hari ${backup.day}, Lv ${backup.heroLevel}).")
        }
    }

    fun restoreAutosave(backup: BackupEntity) {
        val payload = SaveBackupManager.parsePayloadJsonString(backup.payloadJson)
        if (payload == null) {
            showToast("Cadangan otomatis rusak atau tidak dapat dibaca.", isError = true)
            return
        }
        viewModelScope.launch {
            repository.restoreFromPayload(
                payload = payload,
                backupBeforeOverwrite = true,
                currentSettings = currentSettingsSnapshot()
            )
            muted.value = payload.settings.muted
            applyImportedTab(payload.settings.activeTab)
            lastBattleReport.value = null
            lastExploreOutcome.value = null
            popupState.value = PopupManagerState()
            showToast("Cadangan otomatis Hari ${backup.day} (Lv ${backup.heroLevel}) dipulihkan.")
        }
    }

    private fun applyImportedTab(savedTab: String) {
        when (savedTab) {
            "FANTASY" -> {
                activeTab.value = MainTab.FANTASY
                subScreen.value = AppSubScreen.NONE
            }
            "RELATIONSHIPS" -> {
                activeTab.value = MainTab.RELATIONSHIPS
                subScreen.value = AppSubScreen.NONE
            }
            "INVENTORY" -> {
                activeTab.value = MainTab.INVENTORY
                subScreen.value = AppSubScreen.NONE
            }
            "LOG" -> {
                activeTab.value = MainTab.REAL
                subScreen.value = AppSubScreen.LOG
            }
            else -> {
                activeTab.value = MainTab.REAL
                subScreen.value = AppSubScreen.NONE
            }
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
        val previousLevel = current.player.heroLevel
        val previousInv = current.inventoryMap()
        val previousKeys = previousInv.keys
        val previousSceneJson = current.player.lastRelSceneJson
        val mutation = block(current)
        if (!mutation.ok) {
            showToast(mutation.message, isError = true)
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

            // Track tab attention dots
            if (activeTab.value != MainTab.INVENTORY) {
                val gainedItem = mutation.updatedInventory.any { (id, qty) -> qty > (previousInv[id] ?: 0) }
                if (gainedItem) hasUnseenInventory.value = true
            }
            if (subScreen.value != AppSubScreen.LOG && mutation.logs.isNotEmpty()) {
                hasUnreadLog.value = true
            }

            val autoSummary = mutation.autoRunSummary
            if (autoSummary != null) {
                // Consolidated Auto-Run Summary popup (no intermediate level-up/boss/goal popups during Auto Run)
                val qName = mutation.battleReport?.questName ?: "Misi Otomatis"
                enqueuePopup(
                    payload = PopupPayload.AutoRunSummaryPopup(
                        questName = qName,
                        summary = autoSummary,
                        finalLevel = mutation.player.heroLevel,
                        completedGoalTitles = mutation.completedGoalTitles,
                        unlockToasts = mutation.unlockToasts
                    ),
                    dedupKey = "autorun_${System.currentTimeMillis()}"
                )
            } else {
                mutation.battleReport?.let { rep ->
                    val isBossFight = rep.difficulty == QuestDifficulty.BOSS || rep.questId.startsWith("boss_")
                    if (isBossFight) {
                        enqueuePopup(
                            payload = PopupPayload.BossResult(rep),
                            dedupKey = "boss_${rep.questId}_${mutation.player.day}_${rep.won}"
                        )
                    }
                    if (rep.leveledUp) {
                        enqueuePopup(
                            payload = PopupPayload.LevelUp(
                                newLevel = rep.newLevel,
                                questName = rep.questName,
                                oldLevel = previousLevel
                            ),
                            dedupKey = "levelup_${rep.newLevel}"
                        )
                    }
                }
                if (mutation.completedGoalTitles.isNotEmpty()) {
                    enqueuePopup(
                        payload = PopupPayload.GoalCompletePopup(mutation.completedGoalTitles),
                        dedupKey = "goal_${mutation.completedGoalTitles.joinToString("_")}"
                    )
                }
                mutation.exploreOutcome?.let { outcome ->
                    if (outcome.type == "HIDDEN_PATH" || outcome.regionCompletedNow) {
                        enqueuePopup(
                            payload = PopupPayload.ExploreOutcomePopup(outcome),
                            dedupKey = "explore_${outcome.title}_${mutation.player.day}"
                        )
                    }
                }
            }

            if (mutation.endingTriggered) {
                enqueuePopup(
                    payload = PopupPayload.Ending(
                        totalDays = mutation.player.day,
                        questsWon = mutation.player.questsWon,
                        totalMoneyEarnedFormatted = engine.formatCompactRupiah(mutation.player.totalMoneyEarned),
                        canRebirth = mutation.player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
                            (mutation.player.lastBossClearedTier >= 20 ||
                                engine.getRegionBossClearedMap(mutation.player)["reg_tier_20"] == true)
                    ),
                    dedupKey = "ending_${mutation.player.rebirthCount}"
                )
            }

            if (mutation.player.lastRelSceneJson.isNotBlank() &&
                mutation.player.lastRelSceneJson != previousSceneJson
            ) {
                parseRelScene(mutation.player.lastRelSceneJson)?.let { scene ->
                    enqueuePopup(
                        payload = PopupPayload.RelScenePopup(scene),
                        dedupKey = "rel_scene_${scene.id}"
                    )
                }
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
            showToast(finalMsg)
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

    private data class NavSnapshot(
        val activeTab: MainTab,
        val subScreen: AppSubScreen,
        val selectedSubTabByTab: Map<String, String>,
        val hasUnseenInventory: Boolean,
        val hasUnreadLog: Boolean
    )

    private data class ReportSnapshot(
        val battle: BattleReport?,
        val explore: ExploreOutcome?,
        val selfTest: SelfTestReport?,
        val versionTapCount: Int
    )
}
