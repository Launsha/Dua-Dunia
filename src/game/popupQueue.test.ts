import assert from 'node:assert/strict';
import test from 'node:test';
import {
  createInitialPopupQueueState,
  dismissActivePopup,
  enqueuePopup,
  getNextPopupWaitMs,
  POPUP_IDLE_WAIT_MS,
  PopupPriority,
  promoteNextPopupIfReady,
  pushToast,
  pruneExpiredToasts,
  recordUserTap,
  TOAST_AUTO_DISMISS_MS,
  TOAST_MAX_VISIBLE,
} from './popupQueue';

test('popup queue orders CRITICAL popups ahead of NORMAL popups and waits 2s after last tap', () => {
  let state = createInitialPopupQueueState(1000);
  state = recordUserTap(state, 1000);

  state = enqueuePopup(
    state,
    { kind: 'GOAL_COMPLETE', titles: ['Pedang Pertama'] },
    { key: 'goal_1', now: 1050 }
  );
  state = enqueuePopup(
    state,
    { kind: 'LEVEL_UP', newLevel: 5, questName: 'Hutan Goblin', oldLevel: 4 },
    { key: 'lvl_5', now: 1100 }
  );

  // Too soon after tap at 1000
  assert.equal(getNextPopupWaitMs(state, 2000), POPUP_IDLE_WAIT_MS - 1000);
  state = promoteNextPopupIfReady(state, 2000);
  assert.equal(state.active, null);

  // After >= 2000ms idle, CRITICAL level-up comes first
  state = promoteNextPopupIfReady(state, 3000);
  assert.equal(state.active?.payload.kind, 'LEVEL_UP');
  assert.equal(state.active?.priority, PopupPriority.CRITICAL);
  assert.equal(state.queue.length, 1);

  // Dismiss first modal -> GOAL_COMPLETE waits cleanly if user tapped at 3100
  state = recordUserTap(state, 3100);
  state = dismissActivePopup(state);
  assert.equal(state.active, null);
  state = promoteNextPopupIfReady(state, 4000);
  assert.equal(state.active, null);
  state = promoteNextPopupIfReady(state, 5100);
  assert.equal(state.active?.payload.kind, 'GOAL_COMPLETE');
});

test('choice modals cannot be dismissed outside unless forced', () => {
  let state = createInitialPopupQueueState(0);
  state = enqueuePopup(
    state,
    { kind: 'CONFIRM_NEW_GAME' },
    { key: 'confirm_new_game', bypassCooldown: true, now: 100 }
  );
  assert.equal(state.active?.payload.kind, 'CONFIRM_NEW_GAME');
  assert.equal(state.active?.dismissibleOutside, false);

  state = dismissActivePopup(state, false);
  assert.equal(state.active?.payload.kind, 'CONFIRM_NEW_GAME');

  state = dismissActivePopup(state, true);
  assert.equal(state.active, null);
});

test('toasts cap at max 2 and auto-dismiss after 2.5s', () => {
  let state = createInitialPopupQueueState(0);
  state = pushToast(state, 'Satu', false, 1000);
  state = pushToast(state, 'Dua', false, 1500);
  state = pushToast(state, 'Tiga', true, 2000);

  assert.equal(state.toasts.length, TOAST_MAX_VISIBLE);
  assert.deepEqual(
    state.toasts.map((t) => t.text),
    ['Dua', 'Tiga']
  );

  state = pruneExpiredToasts(state, 1500 + TOAST_AUTO_DISMISS_MS);
  assert.deepEqual(
    state.toasts.map((t) => t.text),
    ['Tiga']
  );

  state = pruneExpiredToasts(state, 2000 + TOAST_AUTO_DISMISS_MS);
  assert.equal(state.toasts.length, 0);
});

test('Quick Recovery opens immediately over non-dismissible event and restores it upon closing', () => {
  let state = createInitialPopupQueueState(0);
  state = enqueuePopup(
    state,
    {
      kind: 'RANDOM_EVENT',
      event: {
        id: 'ev_1',
        world: 'FANTASY',
        title: 'Uji Kejadian',
        text: 'Pilih cepat.',
        choices: [
          {
            id: 'c1',
            label: 'A',
            tradeoffHint: '+1',
            successText: 'Berhasil A',
            successEffect: { energy: 1 },
          },
          {
            id: 'c2',
            label: 'B',
            tradeoffHint: '+2',
            successText: 'Berhasil B',
            successEffect: { xp: 2 },
          },
        ],
      },
    },
    { key: 'ev_1', bypassCooldown: true, now: 100 }
  );
  assert.equal(state.active?.payload.kind, 'RANDOM_EVENT');

  state = enqueuePopup(state, { kind: 'QUICK_RECOVERY' }, { key: 'quick_rec', bypassCooldown: true, now: 200 });
  assert.equal(state.active?.payload.kind, 'QUICK_RECOVERY');
  assert.equal(state.queue.length, 1);

  state = recordUserTap(state, 250);
  state = dismissActivePopup(state, false);
  assert.equal(state.active, null);
  assert.equal(getNextPopupWaitMs(state, 260), 0);

  state = promoteNextPopupIfReady(state, 260);
  assert.equal(state.active?.payload.kind, 'RANDOM_EVENT');
});
