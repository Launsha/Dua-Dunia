import test from 'node:test';
import assert from 'node:assert/strict';
import { GameConfig } from './config';
import {
  calculateWinChance,
  createInitialSaveData,
  GameEngine,
  getAvailableBossTier,
  getHeroPower,
} from './engine';

test('shared energy pool decreases on real-world job and increases money', () => {
  const initial = createInitialSaveData(1000);
  const res = GameEngine.performJob(initial, 'job_parttime', 2000);
  assert.equal(res.ok, true);
  assert.equal(res.state.player.energy, 80);
  assert.equal(res.state.player.money, 85_000);
  assert.equal(res.state.logs[0]?.world, 'REAL');
});

test('advanceDay restores partial energy and advances day counter', () => {
  const initial = createInitialSaveData(1000);
  const tired = GameEngine.performJob(initial, 'job_overtime', 2000).state; // 100 -> 50
  // rng returning 0.9 skips random event
  const next = GameEngine.advanceDay(tired, () => 0.9, 3000);
  assert.equal(next.ok, true);
  assert.equal(next.state.player.day, 2);
  assert.equal(next.state.player.energy, Math.min(GameConfig.MAX_ENERGY, 50 + GameConfig.NEXT_DAY_ENERGY_RESTORE));
});

test('buying gear and selling fantasy loot links both worlds', () => {
  let state = createInitialSaveData(1000);
  const buyRes = GameEngine.buyItem(state, 'wpn_wooden_dagger', 2000);
  assert.equal(buyRes.ok, true);
  state = buyRes.state;
  assert.equal(state.player.weaponId, 'wpn_wooden_dagger');
  assert.ok(getHeroPower(state.player) > GameConfig.INITIAL_ATTACK + GameConfig.INITIAL_DEFENSE);

  // Force guaranteed win + loot drop + skip fantasy event
  const seq = [0.01, 0.99, 0.0, 0.0];
  let idx = 0;
  const questRes = GameEngine.runQuest(state, 'quest_easy', () => seq[idx++] ?? 0.5, 3000);
  assert.equal(questRes.ok, true);
  assert.equal(questRes.battleReport?.won, true);
  assert.ok(questRes.battleReport?.lootDropped);

  const lootId = questRes.battleReport!.lootDropped!.id;
  const beforeMoney = questRes.state.player.money;
  const sellRes = GameEngine.sellItem(questRes.state, lootId, true, 4000);
  assert.equal(sellRes.ok, true);
  assert.ok(sellRes.state.player.money > beforeMoney);
});

test('losing a quest deducts HP and blocks next quest until hero rests', () => {
  const initial = createInitialSaveData(1000);
  // 0.99 loses battle, 0.99 skips fantasy event, 0.5 rolls mid damage
  const seq = [0.99, 0.99, 0.5];
  let idx = 0;
  const lossRes = GameEngine.runQuest(initial, 'quest_hard', () => seq[idx++] ?? 0.5, 2000);
  assert.equal(lossRes.ok, true);
  assert.equal(lossRes.battleReport?.won, false);
  assert.equal(lossRes.state.player.mustRest, true);
  assert.ok(lossRes.state.player.hp < GameConfig.BASE_MAX_HP);

  const blocked = GameEngine.runQuest(lossRes.state, 'quest_easy', () => 0.01, 3000);
  assert.equal(blocked.ok, false);

  const rested = GameEngine.performRecovery(lossRes.state, 'REST', 4000);
  assert.equal(rested.ok, true);
  assert.equal(rested.state.player.mustRest, false);

  const allowed = GameEngine.runQuest(rested.state, 'quest_easy', () => 0.01, 5000);
  assert.equal(allowed.ok, true);
});

test('boss quest unlocks every 5 hero levels and winChance stays bounded', () => {
  const base = createInitialSaveData(1000);
  assert.equal(getAvailableBossTier(base.player), 0);
  const lv5Player = { ...base.player, heroLevel: 5, lastBossClearedTier: 0 };
  assert.equal(getAvailableBossTier(lv5Player), 1);

  assert.equal(calculateWinChance(999, 10), GameConfig.MAX_WIN_CHANCE);
  assert.equal(calculateWinChance(1, 999), GameConfig.MIN_WIN_CHANCE);
});
