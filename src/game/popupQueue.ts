import type {
  AutoRunSummary,
  BattleReport,
  ExploreOutcome,
  RandomEventDefinition,
  RelationshipConflictState,
  RelationshipSceneCard,
} from './types';

export const POPUP_IDLE_WAIT_MS = 2000;
export const TOAST_AUTO_DISMISS_MS = 2500;
export const TOAST_MAX_VISIBLE = 2;

export enum PopupPriority {
  MINOR = 1,
  NORMAL = 2,
  CRITICAL = 3,
}

export type PopupKind =
  | 'BOSS_RESULT'
  | 'LEVEL_UP'
  | 'ENDING'
  | 'AUTO_RUN_SUMMARY'
  | 'RANDOM_EVENT'
  | 'REL_CONFLICT'
  | 'REL_SCENE'
  | 'GOAL_COMPLETE'
  | 'EXPLORE_OUTCOME'
  | 'QUICK_RECOVERY'
  | 'CONFIRM_NEW_GAME'
  | 'DEBUG_MENU';

export type PopupPayload =
  | { kind: 'BOSS_RESULT'; report: BattleReport }
  | { kind: 'LEVEL_UP'; newLevel: number; questName: string; oldLevel?: number }
  | { kind: 'ENDING'; totalDays: number; questsWon: number; totalMoneyEarned: number; canRebirth: boolean }
  | {
      kind: 'AUTO_RUN_SUMMARY';
      questName: string;
      summary: AutoRunSummary;
      finalLevel: number;
      completedGoalTitles: string[];
      unlockToasts: string[];
    }
  | { kind: 'RANDOM_EVENT'; event: RandomEventDefinition }
  | { kind: 'REL_CONFLICT'; conflict: RelationshipConflictState }
  | { kind: 'REL_SCENE'; scene: RelationshipSceneCard }
  | { kind: 'GOAL_COMPLETE'; titles: string[] }
  | { kind: 'EXPLORE_OUTCOME'; outcome: ExploreOutcome }
  | { kind: 'QUICK_RECOVERY' }
  | { kind: 'CONFIRM_NEW_GAME' }
  | { kind: 'DEBUG_MENU' };

export interface QueuedPopup {
  id: string;
  key: string;
  priority: PopupPriority;
  bypassCooldown: boolean;
  dismissibleOutside: boolean;
  enqueuedAt: number;
  payload: PopupPayload;
}

export interface ToastItem {
  id: string;
  text: string;
  isError: boolean;
  createdAt: number;
}

export interface PopupQueueState {
  active: QueuedPopup | null;
  queue: QueuedPopup[];
  lastTapAt: number;
  toasts: ToastItem[];
}

export function getPopupPriority(kind: PopupKind): PopupPriority {
  switch (kind) {
    case 'BOSS_RESULT':
    case 'LEVEL_UP':
    case 'ENDING':
      return PopupPriority.CRITICAL;
    default:
      return PopupPriority.NORMAL;
  }
}

export function isModalDismissibleOutside(kind: PopupKind): boolean {
  switch (kind) {
    case 'RANDOM_EVENT':
    case 'REL_CONFLICT':
    case 'CONFIRM_NEW_GAME':
      return false;
    default:
      return true;
  }
}

export function createInitialPopupQueueState(now: number = 0): PopupQueueState {
  return {
    active: null,
    queue: [],
    lastTapAt: now,
    toasts: [],
  };
}

let seqCounter = 0;

export function enqueuePopup(
  state: PopupQueueState,
  payload: PopupPayload,
  options?: { key?: string; bypassCooldown?: boolean; now?: number }
): PopupQueueState {
  const now = options?.now ?? Date.now();
  const kind = payload.kind;
  const key = options?.key ?? kind;
  const bypassCooldown =
    options?.bypassCooldown ??
    (kind === 'QUICK_RECOVERY' || kind === 'CONFIRM_NEW_GAME' || kind === 'DEBUG_MENU');

  // Avoid duplicate active or queued popup with the exact same dedup key
  if (state.active?.key === key || state.queue.some((item) => item.key === key)) {
    return state;
  }

  const entry: QueuedPopup = {
    id: `popup_${++seqCounter}_${now}`,
    key,
    priority: getPopupPriority(kind),
    bypassCooldown,
    dismissibleOutside: isModalDismissibleOutside(kind),
    enqueuedAt: now,
    payload,
  };

  // User-initiated dialogs open immediately unless a non-dismissible choice event is blocking (Quick Recovery may pause any popup)
  if (bypassCooldown && (!state.active || state.active.dismissibleOutside || kind === 'QUICK_RECOVERY')) {
    const pushedBack = state.active
      ? [{ ...state.active, bypassCooldown: true }, ...state.queue]
      : state.queue;
    return {
      ...state,
      active: entry,
      queue: sortPopupQueue(pushedBack),
    };
  }

  const nextQueue = sortPopupQueue([...state.queue, entry]);
  return {
    ...state,
    queue: nextQueue,
  };
}

function sortPopupQueue(queue: QueuedPopup[]): QueuedPopup[] {
  return [...queue].sort((a, b) => {
    if (b.priority !== a.priority) return b.priority - a.priority;
    return a.enqueuedAt - b.enqueuedAt;
  });
}

export function recordUserTap(state: PopupQueueState, now: number = Date.now()): PopupQueueState {
  return {
    ...state,
    lastTapAt: now,
  };
}

export function getNextPopupWaitMs(state: PopupQueueState, now: number = Date.now()): number | null {
  if (state.active || state.queue.length === 0) return null;
  const next = state.queue[0];
  if (next.bypassCooldown) return 0;
  const elapsed = Math.max(0, now - state.lastTapAt);
  return Math.max(0, POPUP_IDLE_WAIT_MS - elapsed);
}

export function promoteNextPopupIfReady(
  state: PopupQueueState,
  now: number = Date.now()
): PopupQueueState {
  if (state.active || state.queue.length === 0) return state;
  const waitMs = getNextPopupWaitMs(state, now);
  if (waitMs === null || waitMs > 0) return state;
  const [next, ...rest] = state.queue;
  return {
    ...state,
    active: next,
    queue: rest,
  };
}

export function dismissActivePopup(state: PopupQueueState, force: boolean = false): PopupQueueState {
  if (!state.active) return state;
  if (!force && !state.active.dismissibleOutside) return state;
  return {
    ...state,
    active: null,
  };
}

export function dismissPopupsByKind(state: PopupQueueState, kind: PopupKind): PopupQueueState {
  const nextActive = state.active?.payload.kind === kind ? null : state.active;
  const nextQueue = state.queue.filter((item) => item.payload.kind !== kind);
  if (nextActive === state.active && nextQueue.length === state.queue.length) return state;
  return {
    ...state,
    active: nextActive,
    queue: nextQueue,
  };
}

export function pushToast(
  state: PopupQueueState,
  text: string,
  isError: boolean = false,
  now: number = Date.now()
): PopupQueueState {
  const trimmed = text.trim();
  if (!trimmed) return state;
  const nextToast: ToastItem = {
    id: `toast_${++seqCounter}_${now}`,
    text: trimmed,
    isError,
    createdAt: now,
  };
  const updated = [...state.toasts, nextToast];
  const capped =
    updated.length > TOAST_MAX_VISIBLE
      ? updated.slice(updated.length - TOAST_MAX_VISIBLE)
      : updated;
  return {
    ...state,
    toasts: capped,
  };
}

export function pruneExpiredToasts(state: PopupQueueState, now: number = Date.now()): PopupQueueState {
  const remaining = state.toasts.filter((t) => now - t.createdAt < TOAST_AUTO_DISMISS_MS);
  if (remaining.length === state.toasts.length) return state;
  return {
    ...state,
    toasts: remaining,
  };
}

export function dismissToastById(state: PopupQueueState, id: string): PopupQueueState {
  return {
    ...state,
    toasts: state.toasts.filter((t) => t.id !== id),
  };
}
