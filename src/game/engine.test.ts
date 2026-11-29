import test from 'node:test';
import assert from 'node:assert/strict';
import { GameConfig, QUESTS } from './config';
import {
  calculateWinChance,
  createInitialSaveData,
  formatCompactRupiah,
  GameEngine,
  getAvailableBossTier,
  getHeroPower,
  getQuestTargetDifficulty,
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
  const next = GameEngine.advanceDay(tired, () => 0.9, 3000);
  assert.equal(next.ok, true);
  assert.equal(next.state.player.day, 2);
  assert.equal(next.state.player.energy, Math.min(GameConfig.MAX_ENERGY, 50 + GameConfig.NEXT_DAY_ENERGY_RESTORE));
});

test('rebalanced win chances match targets and clamp to 5%-95%', () => {
  const initial = createInitialSaveData(1000);
  const heroPowerLv1 = getHeroPower(initial.player); // 12 + 8 = 20

  const easy = QUESTS.find((q) => q.id === 'quest_easy')!;
  const normal = QUESTS.find((q) => q.id === 'quest_normal')!;
  const hard = QUESTS.find((q) => q.id === 'quest_hard')!;
  const boss = QUESTS.find((q) => q.id === 'quest_boss')!;

  assert.equal(Math.round(calculateWinChance(heroPowerLv1, getQuestTargetDifficulty(easy, initial.player)) * 100), 75);
  assert.equal(Math.round(calculateWinChance(heroPowerLv1, getQuestTargetDifficulty(normal, initial.player)) * 100), 45);
  assert.equal(Math.round(calculateWinChance(heroPowerLv1, getQuestTargetDifficulty(hard, initial.player)) * 100), 25);

  // Level 5 hero, no gear: attack 12 + 4*3 = 24, defense 8 + 4*2 = 16 -> power 40
  const lv5Player = {
    ...initial.player,
    heroLevel: 5,
    attack: 24,
    defense: 16,
    lastBossClearedTier: 0,
  };
  assert.equal(getAvailableBossTier(lv5Player), 1);
  assert.equal(
    Math.round(calculateWinChance(getHeroPower(lv5Player), getQuestTargetDifficulty(boss, lv5Player)) * 100),
    20
  );

  // Clamping 5% - 95%
  assert.equal(calculateWinChance(999, 10), GameConfig.MAX_WIN_CHANCE);
  assert.equal(calculateWinChance(1, 999), GameConfig.MIN_WIN_CHANCE);
});

test('Belati Kayu raises Easy win chance by at least 8 points and potion adds +10% for one quest', () => {
  let state = createInitialSaveData(1000);
  const easy = QUESTS.find((q) => q.id === 'quest_easy')!;
  const hard = QUESTS.find((q) => q.id === 'quest_hard')!;
  const beforeEasy = Math.round(calculateWinChance(getHeroPower(state.player), easy.baseDifficulty) * 100);

  state = GameEngine.buyItem(state, 'wpn_wooden_dagger', 2000).state;
  const afterBelatiEasy = Math.round(calculateWinChance(getHeroPower(state.player), easy.baseDifficulty) * 100);
  assert.ok(afterBelatiEasy - beforeEasy >= 8, `Expected >= 8 points increase, got ${afterBelatiEasy - beforeEasy}`);

  // Potion adds +10% for one quest then resets
  state = {
    ...state,
    player: { ...state.player, money: 100_000 },
  };
  state = GameEngine.buyItem(state, 'pot_fury', 3000).state;
  state = GameEngine.usePotion(state, 'pot_fury', 4000).state;
  assert.ok(state.player.activePotionAttackBonus > 0);

  const chanceNoBuff = Math.round(calculateWinChance(getHeroPower(state.player), hard.baseDifficulty, false) * 100);
  const chanceWithBuff = Math.round(calculateWinChance(getHeroPower(state.player), hard.baseDifficulty, true) * 100);
  assert.equal(chanceWithBuff - chanceNoBuff, 10);

  const questRes = GameEngine.runQuest(state, 'quest_hard', () => 0.99, 5000);
  assert.equal(questRes.ok, true);
  assert.equal(questRes.battleReport?.winChancePercent, chanceWithBuff);
  assert.equal(questRes.state.player.activePotionAttackBonus, 0);
});

test('losing a quest deducts HP and blocks next quest until hero rests', () => {
  const initial = createInitialSaveData(1000);
  const seq = [0.99, 0.99, 0.5];
  let idx = 0;
  const lossRes = GameEngine.runQuest(initial, 'quest_hard', () => seq[idx++] ?? 0.5, 2000);
  assert.equal(lossRes.ok, true);
  assert.equal(lossRes.battleReport?.won, false);
  assert.equal(lossRes.state.player.mustRest, true);

  const blocked = GameEngine.runQuest(lossRes.state, 'quest_easy', () => 0.01, 3000);
  assert.equal(blocked.ok, false);

  const rested = GameEngine.performRecovery(lossRes.state, 'REST', 4000);
  assert.equal(rested.ok, true);
  assert.equal(rested.state.player.mustRest, false);
});

test('compact Rupiah formatter produces compact strings under 400dp', () => {
  assert.equal(formatCompactRupiah(50_000), 'Rp 50rb');
  assert.equal(formatCompactRupiah(1_500_000), 'Rp 1,5jt');
  assert.equal(formatCompactRupiah(500), 'Rp 500');
});
