import { useCallback, useEffect, useState } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { BackupReminderCard } from './components/BackupReminderCard';
import { BottomNav } from './components/BottomNav';
import { ConfirmNewGameModal } from './components/ConfirmNewGameModal';
import { DebugMenuModal } from './components/DebugMenuModal';
import { EndingModal } from './components/EndingModal';
import { FantasyView } from './components/FantasyView';
import { HeroSidebar } from './components/HeroSidebar';
import { InventoryView } from './components/InventoryView';
import { LogView } from './components/LogView';
import { QuickBar } from './components/QuickBar';
import { QuickRecoverySheet } from './components/QuickRecoverySheet';
import { RandomEventModal } from './components/RandomEventModal';
import { RealWorldView } from './components/RealWorldView';
import { RelationshipsView } from './components/RelationshipsView';
import { SettingsModal } from './components/SettingsModal';
import { TitleScreen } from './components/TitleScreen';
import { TopStatusBar } from './components/TopStatusBar';
import { soundFx } from './game/audio';
import { RANDOM_EVENT_MAP } from './game/config';
import {
  createInitialSaveData,
  GameEngine,
  getPlayerMaxEnergy,
  hydrateSaveData,
  ScaleConfig,
} from './game/engine';
import {
  appendRollingAutosave,
  exportSaveToJson,
  isBackupReminderDue,
  loadPreImportBackup,
  loadRollingAutosaves,
  parseBackupRecordPayload,
  payloadToGameSaveData,
  runExportImportSelfTest,
  savePreImportBackup,
  saveRollingAutosaves,
} from './game/saveExport';
import type {
  ActionResult,
  ExploreOutcome,
  GameSaveData,
  GameTab,
  InternalBackupRecord,
  SaveImportPreview,
} from './game/types';

const STORAGE_KEY = 'duadunia_save_v1';

function loadSavedGame(): { save: GameSaveData; hasExisting: boolean } {
  if (typeof window === 'undefined') {
    return { save: createInitialSaveData(), hasExisting: false };
  }
  try {
    const raw = window.localStorage.getItem(STORAGE_KEY);
    if (!raw) {
      return { save: createInitialSaveData(), hasExisting: false };
    }
    const parsed = JSON.parse(raw) as Partial<GameSaveData>;
    if (parsed && parsed.player && Array.isArray(parsed.inventory) && Array.isArray(parsed.logs)) {
      return { save: hydrateSaveData(parsed), hasExisting: true };
    }
  } catch {
    // Ignore corrupted storage
  }
  return { save: createInitialSaveData(), hasExisting: false };
}

export default function App() {
  const [initial] = useState(() => loadSavedGame());
  const [save, setSave] = useState<GameSaveData>(initial.save);
  const [hasSavedProgress, setHasSavedProgress] = useState<boolean>(initial.hasExisting);
  const [screen, setScreen] = useState<'title' | 'playing'>(() => {
    if (typeof window !== 'undefined') {
      const params = new URLSearchParams(window.location.search);
      if (params.get('autostart') === '1') {
        return 'playing';
      }
    }
    return 'title';
  });
  const [activeTab, setActiveTab] = useState<GameTab>('REAL');
  const [muted, setMuted] = useState(false);
  const [confirmNewGameOpen, setConfirmNewGameOpen] = useState(false);
  const [endingOpen, setEndingOpen] = useState(false);
  const [debugOpen, setDebugOpen] = useState(false);
  const [quickRecoveryOpen, setQuickRecoveryOpen] = useState(false);
  const [settingsOpen, setSettingsOpen] = useState(false);
  const [dismissedBackupDay, setDismissedBackupDay] = useState<number>(-1);
  const [autosaves, setAutosaves] = useState<InternalBackupRecord[]>(() => loadRollingAutosaves());
  const [preImportBackup, setPreImportBackup] = useState<InternalBackupRecord | null>(() => loadPreImportBackup());
  const [versionTapCount, setVersionTapCount] = useState(0);
  const [lastExploreOutcome, setLastExploreOutcome] = useState<ExploreOutcome | null>(null);
  const [feedback, setFeedback] = useState<{ text: string; isError: boolean } | null>(null);

  const pendingEvent = save.player.pendingEventId
    ? RANDOM_EVENT_MAP[save.player.pendingEventId] ?? null
    : null;

  // Sync body state attribute
  useEffect(() => {
    document.body.dataset.state = screen;
  }, [screen]);

  // Auto-save whenever state updates in playing mode
  useEffect(() => {
    if (screen !== 'playing') return;
    try {
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(save));
      setHasSavedProgress(true);
    } catch {
      // Ignore storage quota issues
    }
  }, [save, screen]);

  // Clear feedback toast after 4.2s
  useEffect(() => {
    if (!feedback) return;
    const timer = window.setTimeout(() => setFeedback(null), 4200);
    return () => window.clearTimeout(timer);
  }, [feedback]);

  const applyAction = useCallback((result: ActionResult, soundType: 'coin' | 'rest' | 'day' | 'battle' | 'click') => {
    if (result.ok) {
      setSave(result.state);
      if (result.exploreOutcome) {
        setLastExploreOutcome(result.exploreOutcome);
      }
      const extras: string[] = [];
      if (result.unlockToasts && result.unlockToasts.length > 0) {
        extras.push(...result.unlockToasts);
      }
      if (result.completedGoalTitles && result.completedGoalTitles.length > 0) {
        extras.push(`Tujuan tercapai: ${result.completedGoalTitles.join(', ')}!`);
      }
      const combinedMessage = extras.length > 0 ? `${result.message} • ${extras.join(' • ')}` : result.message;
      setFeedback({ text: combinedMessage, isError: false });

      if (result.endingTriggered) {
        setEndingOpen(true);
      }

      if (soundType === 'coin') soundFx.playCoin();
      else if (soundType === 'rest') soundFx.playRest();
      else if (soundType === 'day') soundFx.playDayAdvance();
      else if (soundType === 'battle') {
        if (result.battleReport?.won) soundFx.playBattleWin();
        else soundFx.playBattleLose();
      } else {
        soundFx.playClick();
      }
    } else {
      setFeedback({ text: result.message, isError: true });
      soundFx.playBattleLose();
    }
  }, []);

  const handleStart = useCallback((reset: boolean) => {
    if (document.activeElement instanceof HTMLElement) {
      document.activeElement.blur();
    }
    if (reset) {
      const fresh = createInitialSaveData();
      setSave(fresh);
      setLastExploreOutcome(null);
      window.localStorage.setItem(STORAGE_KEY, JSON.stringify(fresh));
      setHasSavedProgress(true);
    }
    soundFx.playClick();
    setScreen('playing');
  }, []);

  const handleToggleMute = useCallback(() => {
    setMuted((prev) => {
      const next = !prev;
      soundFx.setMuted(next);
      return next;
    });
  }, []);

  const currentSettingsSnapshot = useCallback(
    () => ({
      muted,
      activeTab,
      autoRestEnabled: Boolean(save.player.autoRestEnabled),
      autoRestThresholdPct: save.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
      quickBarSlots: save.player.quickBarSlots,
      quickBarCollapsed: Boolean(save.player.quickBarCollapsed),
    }),
    [activeTab, muted, save.player.autoRestEnabled, save.player.autoRestThresholdPct, save.player.quickBarCollapsed, save.player.quickBarSlots]
  );

  const handleAdvanceDay = useCallback(() => {
    const result = GameEngine.advanceDay(save);
    applyAction(result, 'day');
    if (result.ok && result.state.player.day % ScaleConfig.AUTOSAVE_INTERVAL_DAYS === 0) {
      setAutosaves((prev) => {
        const next = appendRollingAutosave(prev, result.state, {
          ...currentSettingsSnapshot(),
          autoRestEnabled: Boolean(result.state.player.autoRestEnabled),
          autoRestThresholdPct:
            result.state.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
          quickBarSlots: result.state.player.quickBarSlots,
          quickBarCollapsed: Boolean(result.state.player.quickBarCollapsed),
        });
        saveRollingAutosaves(next);
        return next;
      });
    }
  }, [applyAction, currentSettingsSnapshot, save]);

  const handleExportSave = useCallback(() => {
    const updatedSave = GameEngine.markExportCompleted(save);
    const { filename, json } = exportSaveToJson(updatedSave, currentSettingsSnapshot());
    setSave(updatedSave);
    setDismissedBackupDay(updatedSave.player.day);
    try {
      const blob = new Blob([json], { type: 'application/json;charset=utf-8' });
      const url = URL.createObjectURL(blob);
      const a = document.createElement('a');
      a.href = url;
      a.download = filename;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      URL.revokeObjectURL(url);
      setFeedback({ text: `Simpanan berhasil diekspor: ${filename}`, isError: false });
      soundFx.playCoin();
    } catch {
      setFeedback({ text: 'Gagal mengunduh file ekspor simpanan.', isError: true });
    }
  }, [currentSettingsSnapshot, save]);

  const applyImportedPayload = useCallback(
    (payload: SaveImportPreview['payload'], label: string, backupBefore: boolean) => {
      if (backupBefore && hasSavedProgress) {
        const bk = savePreImportBackup(save, currentSettingsSnapshot());
        setPreImportBackup(bk);
      }
      const nextSave = payloadToGameSaveData(payload);
      setSave(nextSave);
      setHasSavedProgress(true);
      try {
        window.localStorage.setItem(STORAGE_KEY, JSON.stringify(nextSave));
      } catch {
        // Ignore quota errors
      }
      const importedMuted = Boolean(payload.settings?.muted);
      setMuted(importedMuted);
      soundFx.setMuted(importedMuted);
      const tab = payload.settings?.activeTab;
      setActiveTab(
        tab === 'FANTASY' || tab === 'RELATIONSHIPS' || tab === 'INVENTORY' || tab === 'LOG' ? tab : 'REAL'
      );
      setLastExploreOutcome(null);
      setEndingOpen(false);
      setSettingsOpen(false);
      setScreen('playing');
      setFeedback({ text: label, isError: false });
      soundFx.playDayAdvance();
    },
    [currentSettingsSnapshot, hasSavedProgress, save]
  );

  const handleConfirmImport = useCallback(
    (preview: SaveImportPreview) => {
      applyImportedPayload(
        preview.payload,
        `Simpanan berhasil diimpor: Hari ${preview.day}, Level ${preview.heroLevel}.`,
        true
      );
    },
    [applyImportedPayload]
  );

  const handleImportFromTitle = useCallback(
    (preview: SaveImportPreview) => {
      applyImportedPayload(
        preview.payload,
        `Simpanan dimuat: Hari ${preview.day}, Level ${preview.heroLevel}.`,
        false
      );
    },
    [applyImportedPayload]
  );

  const handleRestorePreImport = useCallback(() => {
    if (!preImportBackup) return;
    const payload = parseBackupRecordPayload(preImportBackup);
    if (!payload) {
      setFeedback({ text: 'Cadangan pra-impor rusak atau tidak dapat dibaca.', isError: true });
      return;
    }
    applyImportedPayload(
      payload,
      `Simpanan sebelumnya dipulihkan (Hari ${preImportBackup.day}, Level ${preImportBackup.heroLevel}).`,
      false
    );
  }, [applyImportedPayload, preImportBackup]);

  const handleRestoreAutosave = useCallback(
    (record: InternalBackupRecord) => {
      const payload = parseBackupRecordPayload(record);
      if (!payload) {
        setFeedback({ text: 'Cadangan otomatis rusak atau tidak dapat dibaca.', isError: true });
        return;
      }
      applyImportedPayload(
        payload,
        `Cadangan otomatis Hari ${record.day} (Lv ${record.heroLevel}) dipulihkan.`,
        true
      );
    },
    [applyImportedPayload]
  );

  const handleVersionTap = useCallback(() => {
    setVersionTapCount((prev) => {
      const next = prev + 1;
      if (next >= 7) {
        setDebugOpen(true);
        return 0;
      }
      return next;
    });
  }, []);

  // Keyboard shortcuts during gameplay
  useEffect(() => {
    if (screen !== 'playing') return;
    const onEscape = (e: KeyboardEvent) => {
      if (e.key === 'Escape') {
        if (quickRecoveryOpen) setQuickRecoveryOpen(false);
        else if (settingsOpen) setSettingsOpen(false);
      }
    };
    window.addEventListener('keydown', onEscape);
    return () => window.removeEventListener('keydown', onEscape);
  }, [screen, quickRecoveryOpen, settingsOpen]);

  useEffect(() => {
    if (
      screen !== 'playing' ||
      confirmNewGameOpen ||
      endingOpen ||
      debugOpen ||
      quickRecoveryOpen ||
      settingsOpen ||
      Boolean(pendingEvent)
    ) {
      return;
    }
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      if (e.key === '1') setActiveTab('REAL');
      else if (e.key === '2') setActiveTab('FANTASY');
      else if (e.key === '3') setActiveTab('RELATIONSHIPS');
      else if (e.key === '4') setActiveTab('INVENTORY');
      else if (e.key === '5') setActiveTab('LOG');
      else if (e.key === 'n' || e.key === 'N') handleAdvanceDay();
      else if (e.key === 'm' || e.key === 'M') handleToggleMute();
    };
    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    screen,
    confirmNewGameOpen,
    endingOpen,
    debugOpen,
    quickRecoveryOpen,
    settingsOpen,
    pendingEvent,
    handleAdvanceDay,
    handleToggleMute,
  ]);

  const handleConfirmNewGame = () => {
    const fresh = createInitialSaveData();
    setSave(fresh);
    setLastExploreOutcome(null);
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(fresh));
    setConfirmNewGameOpen(false);
    setEndingOpen(false);
    setActiveTab('REAL');
    setFeedback({ text: 'Permainan baru dimulai dari Hari ke-1.', isError: false });
    soundFx.playDayAdvance();
  };

  if (screen === 'title') {
    return (
      <TitleScreen
        hasSavedProgress={hasSavedProgress}
        savedDay={save.player.day}
        savedLevel={save.player.heroLevel}
        onStart={handleStart}
        onImportSave={handleImportFromTitle}
      />
    );
  }

  const totalInventoryItems = save.inventory.reduce((sum, entry) => sum + entry.quantity, 0);
  const canRebirthInEnding =
    save.player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
    (save.player.lastBossClearedTier >= 20 || Boolean(save.player.regionBossCleared?.reg_tier_20));

  const backupDue = isBackupReminderDue(save.player);
  const showBackupBanner = backupDue && dismissedBackupDay !== save.player.day;

  return (
    <div className="min-h-screen bg-[#0f0f14] text-[#f3f1ec] flex flex-col">
      <TopStatusBar
        player={save.player}
        activeTab={activeTab}
        muted={muted}
        backupDue={backupDue}
        onToggleMute={handleToggleMute}
        onOpenSettings={() => setSettingsOpen(true)}
        onRequestNewGame={() => setConfirmNewGameOpen(true)}
      />

      <main className="flex-1 max-w-6xl w-full mx-auto px-3 sm:px-6 pt-5 pb-24">
        <div className="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_320px] gap-6">
          <div className="min-w-0 space-y-4">
            {/* Inline Action Feedback Banner */}
            <AnimatePresence mode="wait">
              {feedback && (
                <motion.div
                  key={feedback.text}
                  initial={{ opacity: 0, y: -6 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -6 }}
                  transition={{ duration: 0.16 }}
                  role="status"
                  aria-live="polite"
                  className={`rounded-xl px-4 py-2.5 text-sm border ${
                    feedback.isError
                      ? 'bg-[#ef4444]/12 border-[#ef4444]/40 text-[#fecaca]'
                      : activeTab === 'FANTASY'
                        ? 'bg-[#8b5cf6]/12 border-[#8b5cf6]/35 text-[#e9d5ff]'
                        : 'bg-[#f59e0b]/12 border-[#f59e0b]/35 text-[#fef3c7]'
                  }`}
                >
                  {feedback.text}
                </motion.div>
              )}
            </AnimatePresence>

            {showBackupBanner && (
              <BackupReminderCard
                daysSinceExport={save.player.day - Math.max(0, save.player.lastExportDay ?? 0)}
                onExportNow={handleExportSave}
                onDismiss={() => setDismissedBackupDay(save.player.day)}
              />
            )}

            {/* Quick Bar (4 Consumable Slots) + Quick Recovery Button */}
            <QuickBar
              save={save}
              onUseItem={(itemId) => applyAction(GameEngine.useItem(save, itemId), 'rest')}
              onSetSlot={(slotIdx, itemId) => applyAction(GameEngine.setQuickBarSlot(save, slotIdx, itemId), 'click')}
              onToggleCollapse={() => applyAction(GameEngine.toggleQuickBarCollapsed(save), 'click')}
              onOpenQuickRecovery={() => setQuickRecoveryOpen(true)}
            />

            {/* Tab Views */}
            <AnimatePresence mode="wait">
              <motion.div
                key={activeTab}
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -4 }}
                transition={{ duration: 0.15 }}
              >
                {activeTab === 'REAL' && (
                  <RealWorldView
                    save={save}
                    onJob={(jobId) => applyAction(GameEngine.performJob(save, jobId), 'coin')}
                    onRecovery={(actionId) => applyAction(GameEngine.performRecovery(save, actionId), 'rest')}
                    onAdvanceDay={handleAdvanceDay}
                    onBuyItem={(itemId) => applyAction(GameEngine.buyItem(save, itemId), 'coin')}
                    onSellItem={(itemId, sellAll) => applyAction(GameEngine.sellItem(save, itemId, sellAll), 'coin')}
                    onPerformActivity={(activityId) => applyAction(GameEngine.performRealActivity(save, activityId), 'rest')}
                    onCraftRecipe={(recipeId) => applyAction(GameEngine.craftRecipe(save, recipeId), 'click')}
                    onUpgradeGear={(slot) => applyAction(GameEngine.upgradeGear(save, slot), 'click')}
                    onBuyMarketDeal={(itemId) => applyAction(GameEngine.buyMarketDeal(save, itemId), 'coin')}
                    onSellOnline={(itemId, sellAll) => applyAction(GameEngine.sellLootOnline(save, itemId, sellAll), 'coin')}
                    onDepositBank={(amount) => applyAction(GameEngine.depositBank(save, amount), 'coin')}
                    onWithdrawBank={(amount) => applyAction(GameEngine.withdrawBank(save, amount), 'coin')}
                    onChatFriend={(friendId) => applyAction(GameEngine.chatWithFriend(save, friendId), 'click')}
                    onClaimWeekend={(mode) => applyAction(GameEngine.claimWeekendActivity(save, mode), 'rest')}
                    onClaimQuickTask={(taskId) => applyAction(GameEngine.claimQuickTask(save, taskId), 'coin')}
                    onPromoteCareer={() => applyAction(GameEngine.promoteCareer(save), 'coin')}
                    onDonateCharity={(amount) => applyAction(GameEngine.donateCharity(save, amount), 'coin')}
                  />
                )}

                {activeTab === 'FANTASY' && (
                  <FantasyView
                    save={save}
                    lastExploreOutcome={lastExploreOutcome}
                    onRunQuest={(questId) => applyAction(GameEngine.runQuest(save, questId), 'battle')}
                    onAutoRunQuest={(questId, maxRuns) =>
                      applyAction(
                        GameEngine.autoRunQuest(save, questId, maxRuns, Math.random, Date.now(), {
                          autoRestEnabled: Boolean(save.player.autoRestEnabled),
                          autoRestThresholdPct:
                            save.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
                        }),
                        'battle'
                      )
                    }
                    onSetAutoRest={(enabled, thresholdPct) =>
                      applyAction(GameEngine.setAutoRestConfig(save, enabled, thresholdPct), 'click')
                    }
                    onOpenQuickRecovery={() => setQuickRecoveryOpen(true)}
                    onFieldRest={() => applyAction(GameEngine.fieldRest(save), 'rest')}
                    onPerformRebirth={() => applyAction(GameEngine.performRebirth(save), 'day')}
                    onExploreRegion={(regionId) => applyAction(GameEngine.exploreRegion(save, regionId), 'click')}
                    onVisitLocation={(regionId, locationId) =>
                      applyAction(GameEngine.visitRegionLocation(save, regionId, locationId), 'click')
                    }
                    onUseMapFragment={(regionId) => applyAction(GameEngine.useMapFragment(save, regionId), 'click')}
                    onClaimRepMilestone={(regionId) =>
                      applyAction(GameEngine.claimReputationMilestone(save, regionId), 'coin')
                    }
                    onChallengeRegionalBoss={(regionId) =>
                      applyAction(GameEngine.challengeRegionalBoss(save, regionId), 'battle')
                    }
                    onClaimBounty={(bountyId) => applyAction(GameEngine.claimBounty(save, bountyId), 'coin')}
                    onStartDungeon={() => applyAction(GameEngine.startDungeon(save), 'battle')}
                    onContinueDungeon={() => applyAction(GameEngine.continueDungeon(save), 'battle')}
                    onRetreatDungeon={() => applyAction(GameEngine.retreatDungeon(save), 'coin')}
                    onGoToRest={() => {
                      soundFx.playClick();
                      setActiveTab('REAL');
                    }}
                    onQuickHeal={() => applyAction(GameEngine.usePotion(save, 'pot_healing'), 'rest')}
                    onBuyHome={(tierId) => applyAction(GameEngine.buyHome(save, tierId), 'coin')}
                    onUpgradeRoom={(roomId) => applyAction(GameEngine.upgradeHomeRoom(save, roomId), 'coin')}
                    onBuyFurniture={(furnId) => applyAction(GameEngine.buyAndPlaceFurniture(save, furnId), 'coin')}
                    onCustomizeHome={(updates) => applyAction(GameEngine.customizeHome(save, updates), 'click')}
                    onPayHomeUpkeep={() => applyAction(GameEngine.payHomeUpkeep(save), 'coin')}
                    onUpgradeHomeLuxury={() => applyAction(GameEngine.upgradeHomeLuxury(save), 'coin')}
                    onBuildBusiness={(bizId) => applyAction(GameEngine.buildBusiness(save, bizId), 'coin')}
                    onUpgradeBusiness={(bizId) => applyAction(GameEngine.upgradeBusiness(save, bizId), 'coin')}
                    onHireManager={(bizId) => applyAction(GameEngine.hireBusinessManager(save, bizId), 'coin')}
                    onCustomizeBusiness={(bizId, updates) =>
                      applyAction(GameEngine.customizeBusiness(save, bizId, updates), 'click')
                    }
                    onUpgradeBusinessFranchise={() => applyAction(GameEngine.upgradeBusinessFranchise(save), 'coin')}
                    onToggleTimeOfDay={() => applyAction(GameEngine.toggleTimeOfDay(save), 'click')}
                    onBuyCompanion={(compId) => applyAction(GameEngine.buyCompanion(save, compId), 'coin')}
                    onSetActiveCompanion={(compId) => applyAction(GameEngine.setActiveCompanion(save, compId), 'click')}
                    onUseHealer={() => applyAction(GameEngine.useVillageHealer(save), 'rest')}
                    onUseTrainer={(stat) => applyAction(GameEngine.useVillageTrainer(save, stat), 'click')}
                    onBuyMerchantItem={(itemId) =>
                      applyAction(GameEngine.buyVillageMerchantItem(save, itemId), 'coin')
                    }
                  />
                )}

                {activeTab === 'RELATIONSHIPS' && (
                  <RelationshipsView
                    save={save}
                    onChat={(charId) => applyAction(GameEngine.interactRelationshipChat(save, charId), 'click')}
                    onGiveGift={(charId, itemId) =>
                      applyAction(GameEngine.giveRelationshipGift(save, charId, itemId), 'rest')
                    }
                    onGoOnDate={(charId, dateId) =>
                      applyAction(GameEngine.goOnRelationshipDate(save, charId, dateId), 'rest')
                    }
                    onHelpQuest={(charId) =>
                      applyAction(GameEngine.helpRelationshipQuest(save, charId), 'coin')
                    }
                    onConfess={(charId) =>
                      applyAction(GameEngine.proposeConfession(save, charId), 'day')
                    }
                    onBreakUp={(charId) =>
                      applyAction(GameEngine.breakUpRelationship(save, charId), 'click')
                    }
                    onToggleHomeLiving={(charId) =>
                      applyAction(GameEngine.togglePartnerHomeLiving(save, charId), 'rest')
                    }
                    onAssignBusiness={(charId, bizId) =>
                      applyAction(GameEngine.assignPartnerBusiness(save, charId, bizId), 'click')
                    }
                    onResolveConflict={(choice) =>
                      applyAction(GameEngine.resolveRelationshipConflict(save, choice), 'rest')
                    }
                    onClearScene={() => setSave(GameEngine.clearRelationshipScene(save).state)}
                  />
                )}

                {activeTab === 'INVENTORY' && (
                  <InventoryView
                    save={save}
                    onEquipItem={(itemId) => applyAction(GameEngine.equipItem(save, itemId), 'click')}
                    onUseItem={(itemId, targetRegionId) =>
                      applyAction(GameEngine.useItem(save, itemId, Date.now(), targetRegionId), 'rest')
                    }
                    onSellItem={(itemId, sellAll) => applyAction(GameEngine.sellItem(save, itemId, sellAll), 'coin')}
                    onBulkSellCommons={() => applyAction(GameEngine.bulkSellCommons(save), 'coin')}
                  />
                )}

                {activeTab === 'LOG' && (
                  <LogView
                    save={save}
                    onRequestNewGame={() => setConfirmNewGameOpen(true)}
                    onVersionTap={handleVersionTap}
                    versionTapCount={versionTapCount}
                  />
                )}
              </motion.div>
            </AnimatePresence>
          </div>

          <HeroSidebar save={save} onVersionTap={handleVersionTap} />
        </div>
      </main>

      <BottomNav
        activeTab={activeTab}
        onSelectTab={(tab) => {
          soundFx.playClick();
          setActiveTab(tab);
        }}
        inventoryCount={totalInventoryItems}
        hasRelationshipAlert={Boolean(save.player.pendingRelationshipConflict)}
      />

      <RandomEventModal
        event={pendingEvent}
        playerMoney={save.player.money}
        onSelectChoice={(choiceId) => applyAction(GameEngine.resolveRandomEvent(save, choiceId), 'click')}
        onOpenQuickRecovery={() => setQuickRecoveryOpen(true)}
      />

      <QuickRecoverySheet
        open={quickRecoveryOpen}
        player={save.player}
        onRecovery={(actionId) =>
          applyAction(
            GameEngine.performRecovery(
              save,
              actionId,
              Date.now(),
              activeTab === 'FANTASY' ? 'FANTASY' : 'REAL'
            ),
            'rest'
          )
        }
        onClose={() => setQuickRecoveryOpen(false)}
      />

      <SettingsModal
        open={settingsOpen}
        player={save.player}
        preImportBackup={preImportBackup}
        autosaves={autosaves}
        onExportSave={handleExportSave}
        onConfirmImport={handleConfirmImport}
        onRestorePreImport={handleRestorePreImport}
        onRestoreAutosave={handleRestoreAutosave}
        onClose={() => setSettingsOpen(false)}
      />

      <EndingModal
        open={endingOpen && !pendingEvent}
        totalDays={save.player.day}
        questsWon={save.player.questsWon}
        totalMoneyEarned={save.player.totalMoneyEarned}
        canRebirth={canRebirthInEnding}
        onPerformRebirth={() => {
          setEndingOpen(false);
          applyAction(GameEngine.performRebirth(save), 'day');
        }}
        onPlayAgain={handleConfirmNewGame}
        onContinueExploring={() => setEndingOpen(false)}
      />

      <ConfirmNewGameModal
        open={confirmNewGameOpen}
        onConfirm={handleConfirmNewGame}
        onCancel={() => setConfirmNewGameOpen(false)}
      />

      <DebugMenuModal
        open={debugOpen}
        currentLevel={save.player.heroLevel}
        currentMoney={save.player.money}
        currentEnergy={save.player.energy}
        currentCareerRank={save.player.careerRank ?? 1}
        maxEnergy={getPlayerMaxEnergy(save.player)}
        onApply={(overrides) => applyAction(GameEngine.applyDebugOverride(save, overrides), 'click')}
        onRunSelfTest={() => runExportImportSelfTest(save, currentSettingsSnapshot())}
        onClose={() => setDebugOpen(false)}
      />
    </div>
  );
}
