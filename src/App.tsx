import { useCallback, useEffect, useRef, useState } from 'react';
import { AnimatePresence, motion } from 'motion/react';
import { BackupReminderCard } from './components/BackupReminderCard';
import { FantasyView, type FantasySubTab } from './components/FantasyView';
import { HeroSidebar } from './components/HeroSidebar';
import { InventoryView, type InventoryTab } from './components/InventoryView';
import { LogView, type LogSubTab } from './components/LogView';
import { PopupHost } from './components/PopupHost';
import { RealWorldView, type RealSubTab } from './components/RealWorldView';
import { RelationshipsView, type RelFilter } from './components/RelationshipsView';
import { SettingsView } from './components/SettingsView';
import { TitleScreen } from './components/TitleScreen';
import { ToastStack } from './components/ToastStack';
import { TopStatusBar } from './components/TopStatusBar';
import { UnifiedBottomDock } from './components/UnifiedBottomDock';
import { soundFx } from './game/audio';
import { GOALS, RANDOM_EVENT_MAP } from './game/config';
import {
  createInitialSaveData,
  GameEngine,
  getGoalProgress,
  hydrateSaveData,
  ScaleConfig,
} from './game/engine';
import {
  createInitialPopupQueueState,
  dismissActivePopup,
  dismissPopupsByKind,
  dismissToastById,
  enqueuePopup,
  getNextPopupWaitMs,
  type PopupQueueState,
  promoteNextPopupIfReady,
  pruneExpiredToasts,
  pushToast,
  recordUserTap,
} from './game/popupQueue';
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

type PrimaryTab = Exclude<GameTab, 'LOG'>;
type SubScreen = 'NONE' | 'LOG' | 'SETTINGS';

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

  const [activeTab, setActiveTab] = useState<PrimaryTab>('REAL');
  const [subScreen, setSubScreen] = useState<SubScreen>('NONE');
  const [realSubTab, setRealSubTab] = useState<RealSubTab>('DAILY');
  const [fantasySubTab, setFantasySubTab] = useState<FantasySubTab>('MAP');
  const [relSubTab, setRelSubTab] = useState<RelFilter>('ALL');
  const [invSubTab, setInvSubTab] = useState<InventoryTab>('ALL');
  const [logSubTab, setLogSubTab] = useState<LogSubTab>('LOG');

  const scrollPositionsRef = useRef<Record<string, number>>({});
  const lastRootBackTapRef = useRef<number>(0);

  const [muted, setMuted] = useState(false);
  const [dismissedBackupDay, setDismissedBackupDay] = useState<number>(-1);
  const [autosaves, setAutosaves] = useState<InternalBackupRecord[]>(() => loadRollingAutosaves());
  const [preImportBackup, setPreImportBackup] = useState<InternalBackupRecord | null>(() => loadPreImportBackup());
  const [versionTapCount, setVersionTapCount] = useState(0);
  const [lastExploreOutcome, setLastExploreOutcome] = useState<ExploreOutcome | null>(null);
  const [dockHeight, setDockHeight] = useState<number>(156);
  const [popupState, setPopupState] = useState<PopupQueueState>(() =>
    createInitialPopupQueueState(Date.now())
  );

  const pendingEvent = save.player.pendingEventId
    ? RANDOM_EVENT_MAP[save.player.pendingEventId] ?? null
    : null;
  const pendingRelConflict = save.player.pendingRelationshipConflict ?? null;

  const currentNavKey = subScreen !== 'NONE' ? `SUB_${subScreen}` : `TAB_${activeTab}`;

  const navigateTo = useCallback(
    (nextTab: PrimaryTab, nextSub: SubScreen) => {
      const nextKey = nextSub !== 'NONE' ? `SUB_${nextSub}` : `TAB_${nextTab}`;
      if (nextKey === currentNavKey) return;
      if (typeof window !== 'undefined') {
        scrollPositionsRef.current[currentNavKey] = window.scrollY;
      }
      soundFx.playClick();
      setActiveTab(nextTab);
      setSubScreen(nextSub);
      if (typeof window !== 'undefined') {
        const restoreY = scrollPositionsRef.current[nextKey] ?? 0;
        window.requestAnimationFrame(() => {
          window.scrollTo({ top: restoreY, behavior: 'auto' });
        });
      }
    },
    [currentNavKey]
  );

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

  // Global tap tracking so auto-popups always respect the >=2s post-tap cooldown
  useEffect(() => {
    const onPointerDown = () => {
      setPopupState((prev) => recordUserTap(prev, Date.now()));
    };
    window.addEventListener('pointerdown', onPointerDown, { passive: true });
    return () => window.removeEventListener('pointerdown', onPointerDown);
  }, []);

  // Schedule promotion of queued popups once >= 2000ms idle after last tap
  useEffect(() => {
    if (screen !== 'playing' && popupState.queue.length === 0) return;
    const waitMs = getNextPopupWaitMs(popupState, Date.now());
    if (waitMs === null) return;
    const timer = window.setTimeout(() => {
      setPopupState((prev) => promoteNextPopupIfReady(prev, Date.now()));
    }, waitMs);
    return () => window.clearTimeout(timer);
  }, [screen, popupState.active, popupState.queue, popupState.lastTapAt]);

  // Auto-dismiss minor toasts after 2.5s
  useEffect(() => {
    if (popupState.toasts.length === 0) return;
    const interval = window.setInterval(() => {
      setPopupState((prev) => pruneExpiredToasts(prev, Date.now()));
    }, 350);
    return () => window.clearInterval(interval);
  }, [popupState.toasts.length]);

  // Sync persistent RandomEvent into popup queue
  useEffect(() => {
    if (screen !== 'playing') return;
    if (pendingEvent) {
      setPopupState((prev) =>
        enqueuePopup(
          prev,
          { kind: 'RANDOM_EVENT', event: pendingEvent },
          { key: `event_${pendingEvent.id}_${save.player.day}` }
        )
      );
    } else {
      setPopupState((prev) => dismissPopupsByKind(prev, 'RANDOM_EVENT'));
    }
  }, [screen, pendingEvent, save.player.day]);

  // Sync persistent RelationshipConflict into popup queue
  useEffect(() => {
    if (screen !== 'playing') return;
    if (pendingRelConflict) {
      setPopupState((prev) =>
        enqueuePopup(
          prev,
          { kind: 'REL_CONFLICT', conflict: pendingRelConflict },
          {
            key: `rel_conflict_${pendingRelConflict.createdDay}_${pendingRelConflict.primaryCharId}`,
          }
        )
      );
    } else {
      setPopupState((prev) => dismissPopupsByKind(prev, 'REL_CONFLICT'));
    }
  }, [screen, pendingRelConflict]);

  const showToast = useCallback((text: string, isError = false) => {
    setPopupState((prev) => pushToast(prev, text, isError, Date.now()));
  }, []);

  const handleDismissPopup = useCallback((force = false) => {
    setPopupState((prev) => {
      const closingScene =
        prev.active?.payload.kind === 'REL_SCENE' && (force || prev.active.dismissibleOutside);
      const nextQueue = dismissActivePopup(prev, force);
      if (closingScene && nextQueue !== prev) {
        window.setTimeout(() => {
          setSave((s) => GameEngine.clearRelationshipScene(s).state);
        }, 0);
      }
      return nextQueue;
    });
  }, []);

  const applyAction = useCallback(
    (result: ActionResult, soundType: 'coin' | 'rest' | 'day' | 'battle' | 'click') => {
      if (result.ok) {
        const prevHeroLevel = save.player.heroLevel;
        const prevScene = save.player.lastRelationshipScene;
        const nextScene = result.state.player.lastRelationshipScene;

        setSave(result.state);
        if (result.exploreOutcome) {
          setLastExploreOutcome(result.exploreOutcome);
        }

        const now = Date.now();
        setPopupState((prev) => {
          let q = pushToast(prev, result.message, false, now);

          if (result.autoRunSummary) {
            // Suppress intermediate popups during Auto Run; show ONE summary popup at the end
            q = enqueuePopup(
              q,
              {
                kind: 'AUTO_RUN_SUMMARY',
                questName: result.battleReport?.questName ?? 'Misi Otomatis',
                summary: result.autoRunSummary,
                finalLevel: result.state.player.heroLevel,
                completedGoalTitles: result.completedGoalTitles ?? [],
                unlockToasts: result.unlockToasts ?? [],
              },
              { key: `autorun_${now}`, now }
            );
            if (result.endingTriggered) {
              const p = result.state.player;
              const canRebirth =
                p.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
                (p.lastBossClearedTier >= 20 || Boolean(p.regionBossCleared?.reg_tier_20));
              q = enqueuePopup(
                q,
                {
                  kind: 'ENDING',
                  totalDays: p.day,
                  questsWon: p.questsWon,
                  totalMoneyEarned: p.totalMoneyEarned,
                  canRebirth,
                },
                { key: `ending_${p.rebirthCount}_${now}`, now }
              );
            }
            return q;
          }

          if (result.battleReport?.difficulty === 'BOSS') {
            q = enqueuePopup(
              q,
              { kind: 'BOSS_RESULT', report: result.battleReport },
              { key: `boss_${result.battleReport.id ?? now}`, now }
            );
          }

          if (result.battleReport?.leveledUp) {
            q = enqueuePopup(
              q,
              {
                kind: 'LEVEL_UP',
                newLevel: result.battleReport.newLevel,
                questName: result.battleReport.questName,
                oldLevel: prevHeroLevel,
              },
              { key: `lvl_${result.battleReport.newLevel}_${now}`, now }
            );
          }

          if (result.exploreOutcome) {
            q = enqueuePopup(
              q,
              { kind: 'EXPLORE_OUTCOME', outcome: result.exploreOutcome },
              { key: `explore_${now}`, now }
            );
          }

          if (result.completedGoalTitles && result.completedGoalTitles.length > 0) {
            q = enqueuePopup(
              q,
              { kind: 'GOAL_COMPLETE', titles: result.completedGoalTitles },
              { key: `goal_${result.state.player.activeGoalIndex}_${now}`, now }
            );
          }

          const sceneChanged =
            nextScene &&
            (!prevScene ||
              nextScene.day !== prevScene.day ||
              nextScene.characterId !== prevScene.characterId ||
              nextScene.title !== prevScene.title);
          if (sceneChanged && nextScene) {
            q = enqueuePopup(
              q,
              { kind: 'REL_SCENE', scene: nextScene },
              { key: `rel_scene_${nextScene.day}_${nextScene.characterId}_${now}`, now }
            );
          }

          if (result.endingTriggered) {
            const p = result.state.player;
            const canRebirth =
              p.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
              (p.lastBossClearedTier >= 20 || Boolean(p.regionBossCleared?.reg_tier_20));
            q = enqueuePopup(
              q,
              {
                kind: 'ENDING',
                totalDays: p.day,
                questsWon: p.questsWon,
                totalMoneyEarned: p.totalMoneyEarned,
                canRebirth,
              },
              { key: `ending_${p.rebirthCount}_${now}`, now }
            );
          }

          if (result.unlockToasts && result.unlockToasts.length > 0) {
            q = pushToast(q, result.unlockToasts.join(' • '), false, now);
          }

          return q;
        });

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
        showToast(result.message, true);
        soundFx.playBattleLose();
      }
    },
    [save.player.heroLevel, save.player.lastRelationshipScene, showToast]
  );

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
    setPopupState(createInitialPopupQueueState(Date.now()));
    setSubScreen('NONE');
    soundFx.playClick();
    setScreen('playing');
  }, []);

  const handleToggleMute = useCallback(() => {
    setMuted((prev) => {
      const next = !prev;
      soundFx.setMuted(next);
      showToast(next ? 'Efek suara dibisukan.' : 'Efek suara diaktifkan.');
      return next;
    });
  }, [showToast]);

  const currentSettingsSnapshot = useCallback(
    () => ({
      muted,
      activeTab: subScreen === 'LOG' ? ('LOG' as GameTab) : activeTab,
      autoRestEnabled: Boolean(save.player.autoRestEnabled),
      autoRestThresholdPct: save.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
      quickBarSlots: save.player.quickBarSlots,
      quickBarCollapsed: Boolean(save.player.quickBarCollapsed),
    }),
    [
      activeTab,
      muted,
      save.player.autoRestEnabled,
      save.player.autoRestThresholdPct,
      save.player.quickBarCollapsed,
      save.player.quickBarSlots,
      subScreen,
    ]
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
      showToast(`Simpanan berhasil diekspor: ${filename}`);
      soundFx.playCoin();
    } catch {
      showToast('Gagal mengunduh file ekspor simpanan.', true);
    }
  }, [currentSettingsSnapshot, save, showToast]);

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
      if (tab === 'LOG') {
        setActiveTab('REAL');
        setSubScreen('LOG');
      } else {
        setSubScreen('NONE');
        setActiveTab(
          tab === 'FANTASY' || tab === 'RELATIONSHIPS' || tab === 'INVENTORY' ? tab : 'REAL'
        );
      }
      setLastExploreOutcome(null);
      setPopupState(() => pushToast(createInitialPopupQueueState(Date.now()), label, false, Date.now()));
      setScreen('playing');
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
      showToast('Cadangan pra-impor rusak atau tidak dapat dibaca.', true);
      return;
    }
    applyImportedPayload(
      payload,
      `Simpanan sebelumnya dipulihkan (Hari ${preImportBackup.day}, Level ${preImportBackup.heroLevel}).`,
      false
    );
  }, [applyImportedPayload, preImportBackup, showToast]);

  const handleRestoreAutosave = useCallback(
    (record: InternalBackupRecord) => {
      const payload = parseBackupRecordPayload(record);
      if (!payload) {
        showToast('Cadangan otomatis rusak atau tidak dapat dibaca.', true);
        return;
      }
      applyImportedPayload(
        payload,
        `Cadangan otomatis Hari ${record.day} (Lv ${record.heroLevel}) dipulihkan.`,
        true
      );
    },
    [applyImportedPayload, showToast]
  );

  const handleVersionTap = useCallback(() => {
    setVersionTapCount((prev) => {
      const next = prev + 1;
      if (next >= 7) {
        setPopupState((q) =>
          enqueuePopup(q, { kind: 'DEBUG_MENU' }, { key: 'debug_menu', bypassCooldown: true })
        );
        return 0;
      }
      return next;
    });
  }, []);

  const handleOpenQuickRecovery = useCallback(() => {
    setPopupState((q) =>
      enqueuePopup(q, { kind: 'QUICK_RECOVERY' }, { key: 'quick_recovery', bypassCooldown: true })
    );
  }, []);

  const handleRequestNewGame = useCallback(() => {
    setPopupState((q) =>
      enqueuePopup(
        q,
        { kind: 'CONFIRM_NEW_GAME' },
        { key: 'confirm_new_game', bypassCooldown: true }
      )
    );
  }, []);

  const handleConfirmNewGame = useCallback(() => {
    const fresh = createInitialSaveData();
    setSave(fresh);
    setLastExploreOutcome(null);
    window.localStorage.setItem(STORAGE_KEY, JSON.stringify(fresh));
    setSubScreen('NONE');
    setActiveTab('REAL');
    setPopupState(() =>
      pushToast(createInitialPopupQueueState(Date.now()), 'Permainan baru dimulai dari Hari ke-1.', false, Date.now())
    );
    soundFx.playDayAdvance();
  }, []);

  // Deterministic Back / Escape hierarchy + keyboard shortcuts
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (
        e.target instanceof HTMLInputElement ||
        e.target instanceof HTMLTextAreaElement ||
        e.target instanceof HTMLSelectElement
      ) {
        return;
      }

      if (e.key === 'Escape') {
        if (popupState.active) {
          if (popupState.active.dismissibleOutside) {
            e.preventDefault();
            handleDismissPopup(false);
          }
          return;
        }
        if (subScreen !== 'NONE') {
          e.preventDefault();
          navigateTo(activeTab, 'NONE');
          return;
        }
        if (screen === 'playing') {
          if (activeTab !== 'REAL') {
            e.preventDefault();
            navigateTo('REAL', 'NONE');
            return;
          }
          const now = Date.now();
          if (now - lastRootBackTapRef.current < 2000) {
            lastRootBackTapRef.current = 0;
            setScreen('title');
          } else {
            lastRootBackTapRef.current = now;
            showToast('Tekan Esc sekali lagi untuk kembali ke Layar Judul.');
          }
        }
        return;
      }

      if (screen !== 'playing' || popupState.active) return;
      if (e.key === '1') navigateTo('REAL', 'NONE');
      else if (e.key === '2') navigateTo('FANTASY', 'NONE');
      else if (e.key === '3') navigateTo('RELATIONSHIPS', 'NONE');
      else if (e.key === '4') navigateTo('INVENTORY', 'NONE');
      else if (e.key === '5') navigateTo(activeTab, subScreen === 'LOG' ? 'NONE' : 'LOG');
      else if (e.key === 'n' || e.key === 'N') handleAdvanceDay();
      else if (e.key === 'm' || e.key === 'M') handleToggleMute();
    };

    window.addEventListener('keydown', onKeyDown);
    return () => window.removeEventListener('keydown', onKeyDown);
  }, [
    activeTab,
    handleAdvanceDay,
    handleDismissPopup,
    handleToggleMute,
    navigateTo,
    popupState.active,
    screen,
    showToast,
    subScreen,
  ]);

  const sharedPopupHost = (
    <PopupHost
      activePopup={popupState.active}
      player={save.player}
      onDismiss={handleDismissPopup}
      onOpenQuickRecovery={handleOpenQuickRecovery}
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
      onSelectEventChoice={(choiceId) =>
        applyAction(GameEngine.resolveRandomEvent(save, choiceId), 'click')
      }
      onResolveRelConflict={(choice) =>
        applyAction(GameEngine.resolveRelationshipConflict(save, choice), 'rest')
      }
      onClearRelScene={() => setSave(GameEngine.clearRelationshipScene(save).state)}
      onConfirmNewGame={handleConfirmNewGame}
      onPerformRebirth={() => {
        handleDismissPopup(true);
        applyAction(GameEngine.performRebirth(save), 'day');
      }}
      onApplyDebug={(overrides) =>
        applyAction(GameEngine.applyDebugOverride(save, overrides), 'click')
      }
      onRunSelfTest={() => runExportImportSelfTest(save, currentSettingsSnapshot())}
    />
  );

  // Title Screen & Title-mode Settings Sub-screen
  if (screen === 'title') {
    if (subScreen === 'SETTINGS') {
      return (
        <div className="min-h-screen bg-[#0f0f14] text-[#f3f1ec] safe-pt safe-pb">
          <main className="max-w-3xl mx-auto px-3 sm:px-6 pt-5 pb-16">
            <SettingsView
              isTitleMode={true}
              player={save.player}
              muted={muted}
              preImportBackup={preImportBackup}
              autosaves={autosaves}
              versionTapCount={versionTapCount}
              onBack={() => setSubScreen('NONE')}
              onToggleMute={handleToggleMute}
              onSetAutoRest={(enabled, thresholdPct) =>
                applyAction(GameEngine.setAutoRestConfig(save, enabled, thresholdPct), 'click')
              }
              onExportSave={handleExportSave}
              onConfirmImport={handleImportFromTitle}
              onRestorePreImport={handleRestorePreImport}
              onRestoreAutosave={handleRestoreAutosave}
              onVersionTap={handleVersionTap}
            />
          </main>
          <ToastStack
            toasts={popupState.toasts}
            dockHeight={16}
            onDismissToast={(id) => setPopupState((prev) => dismissToastById(prev, id))}
          />
          {sharedPopupHost}
        </div>
      );
    }

    return (
      <>
        <TitleScreen
          hasSavedProgress={hasSavedProgress}
          savedDay={save.player.day}
          savedLevel={save.player.heroLevel}
          onStart={handleStart}
          onImportSave={handleImportFromTitle}
          onOpenSettings={() => setSubScreen('SETTINGS')}
        />
        <ToastStack
          toasts={popupState.toasts}
          dockHeight={16}
          onDismissToast={(id) => setPopupState((prev) => dismissToastById(prev, id))}
        />
        {sharedPopupHost}
      </>
    );
  }

  const totalInventoryItems = save.inventory.reduce((sum, entry) => sum + entry.quantity, 0);
  const backupDue = isBackupReminderDue(save.player);
  const showBackupBanner = backupDue && dismissedBackupDay !== save.player.day && subScreen === 'NONE';

  // Attention badge calculations across tabs and top bar
  const claimableQuickTask = (save.player.quickTasks ?? []).some(
    (t) => !t.claimed && t.currentCount >= t.targetCount
  );
  const weekendReady =
    save.player.day % 7 === 0 && save.player.weekendActionClaimedDay !== save.player.day;
  const claimableBounty = (save.player.bounties ?? []).some(
    (b) => !b.claimed && b.currentCount >= b.targetCount
  );
  const activeGoal = GOALS[save.player.activeGoalIndex] ?? null;
  const activeGoalReady = activeGoal
    ? (() => {
        const p = getGoalProgress(activeGoal, save.player, save.inventory);
        return p.current >= p.target;
      })()
    : false;

  const dockBadges = {
    real: claimableQuickTask || weekendReady,
    fantasy: Boolean(save.player.home?.upkeepUnpaid) || claimableBounty,
    relationships: Boolean(save.player.pendingRelationshipConflict),
    inventory: false,
  };

  return (
    <div className="min-h-screen bg-[#0f0f14] text-[#f3f1ec] flex flex-col">
      <TopStatusBar
        player={save.player}
        activeTab={activeTab}
        inLog={subScreen === 'LOG'}
        inSettings={subScreen === 'SETTINGS'}
        backupDue={backupDue}
        logAttention={activeGoalReady}
        onOpenLog={() => navigateTo(activeTab, subScreen === 'LOG' ? 'NONE' : 'LOG')}
        onOpenSettings={() => navigateTo(activeTab, subScreen === 'SETTINGS' ? 'NONE' : 'SETTINGS')}
        onRequestNewGame={handleRequestNewGame}
      />

      <main
        className="flex-1 max-w-6xl w-full mx-auto px-3 sm:px-6 pt-4"
        style={{ paddingBottom: `${dockHeight + 16}px` }}
      >
        <div className="grid grid-cols-1 lg:grid-cols-[minmax(0,1fr)_320px] gap-6">
          <div className="min-w-0 space-y-4">
            {showBackupBanner && (
              <BackupReminderCard
                daysSinceExport={save.player.day - Math.max(0, save.player.lastExportDay ?? 0)}
                onExportNow={handleExportSave}
                onDismiss={() => setDismissedBackupDay(save.player.day)}
              />
            )}

            <AnimatePresence mode="wait">
              <motion.div
                key={currentNavKey}
                initial={{ opacity: 0, y: 6 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -4 }}
                transition={{ duration: 0.14 }}
              >
                {subScreen === 'SETTINGS' ? (
                  <SettingsView
                    isTitleMode={false}
                    player={save.player}
                    muted={muted}
                    preImportBackup={preImportBackup}
                    autosaves={autosaves}
                    versionTapCount={versionTapCount}
                    onBack={() => navigateTo(activeTab, 'NONE')}
                    onToggleMute={handleToggleMute}
                    onSetAutoRest={(enabled, thresholdPct) =>
                      applyAction(GameEngine.setAutoRestConfig(save, enabled, thresholdPct), 'click')
                    }
                    onExportSave={handleExportSave}
                    onConfirmImport={handleConfirmImport}
                    onRestorePreImport={handleRestorePreImport}
                    onRestoreAutosave={handleRestoreAutosave}
                    onVersionTap={handleVersionTap}
                  />
                ) : subScreen === 'LOG' ? (
                  <LogView
                    save={save}
                    selectedSubTab={logSubTab}
                    onSelectSubTab={setLogSubTab}
                    onBack={() => navigateTo(activeTab, 'NONE')}
                    onRequestNewGame={handleRequestNewGame}
                    onVersionTap={handleVersionTap}
                    versionTapCount={versionTapCount}
                  />
                ) : activeTab === 'REAL' ? (
                  <RealWorldView
                    save={save}
                    selectedSubTab={realSubTab}
                    onSelectSubTab={setRealSubTab}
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
                ) : activeTab === 'FANTASY' ? (
                  <FantasyView
                    save={save}
                    selectedSubTab={fantasySubTab}
                    onSelectSubTab={setFantasySubTab}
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
                    onOpenQuickRecovery={handleOpenQuickRecovery}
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
                    onGoToRest={() => navigateTo('REAL', 'NONE')}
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
                ) : activeTab === 'RELATIONSHIPS' ? (
                  <RelationshipsView
                    save={save}
                    selectedSubTab={relSubTab}
                    onSelectSubTab={setRelSubTab}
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
                ) : (
                  <InventoryView
                    save={save}
                    selectedSubTab={invSubTab}
                    onSelectSubTab={setInvSubTab}
                    onEquipItem={(itemId) => applyAction(GameEngine.equipItem(save, itemId), 'click')}
                    onUseItem={(itemId, targetRegionId) =>
                      applyAction(GameEngine.useItem(save, itemId, Date.now(), targetRegionId), 'rest')
                    }
                    onSellItem={(itemId, sellAll) => applyAction(GameEngine.sellItem(save, itemId, sellAll), 'coin')}
                    onBulkSellCommons={() => applyAction(GameEngine.bulkSellCommons(save), 'coin')}
                  />
                )}
              </motion.div>
            </AnimatePresence>
          </div>

          <HeroSidebar save={save} onVersionTap={handleVersionTap} />
        </div>
      </main>

      <ToastStack
        toasts={popupState.toasts}
        dockHeight={dockHeight}
        onDismissToast={(id) => setPopupState((prev) => dismissToastById(prev, id))}
      />

      <UnifiedBottomDock
        save={save}
        activeTab={activeTab}
        inSubScreen={subScreen !== 'NONE'}
        inventoryCount={totalInventoryItems}
        badges={dockBadges}
        onSelectTab={(tab) => navigateTo(tab, 'NONE')}
        onUseItem={(itemId) => applyAction(GameEngine.useItem(save, itemId), 'rest')}
        onSetSlot={(slotIdx, itemId) =>
          applyAction(GameEngine.setQuickBarSlot(save, slotIdx, itemId), 'click')
        }
        onToggleCollapse={() => applyAction(GameEngine.toggleQuickBarCollapsed(save), 'click')}
        onOpenQuickRecovery={handleOpenQuickRecovery}
        onHeightChange={setDockHeight}
      />

      {sharedPopupHost}
    </div>
  );
}
