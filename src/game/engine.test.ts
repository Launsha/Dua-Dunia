import test from 'node:test';
import assert from 'node:assert/strict';
import { GameConfig, GOALS, JOBS, QUESTS, RANDOM_EVENTS } from './config';
import {
  calculateWinChance,
  createInitialSaveData,
  formatCompactRupiah,
  GameEngine,
  getAvailableBossTier,
  getGoalProgress,
  getHeroPower,
  getQuestSuggestedMinPower,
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

test('daily login streak unlocks cosmetic and +5 energy bonus on 5+ consecutive days and resets on skip', () => {
  let state = createInitialSaveData(1000);

  for (let d = 1; d <= 4; d++) {
    state = GameEngine.performJob(state, 'job_parttime', d * 1000).state;
    assert.equal(state.player.dailyStreak, d);
    assert.equal(state.player.streakCosmeticUnlocked, false);
    state = GameEngine.advanceDay(state, () => 0.9, d * 1000 + 500).state;
  }

  // Day 5 action: streak reaches 5 -> cosmetic unlocks and +5 energy bonus applies (100 - 20 + 5 = 85, or energy before + 5)
  const energyBeforeDay5Job = state.player.energy;
  const day5Res = GameEngine.performJob(state, 'job_parttime', 6000);
  state = day5Res.state;
  assert.equal(state.player.dailyStreak, 5);
  assert.equal(state.player.streakCosmeticUnlocked, true);
  assert.equal(state.player.energy, Math.min(GameConfig.MAX_ENERGY, energyBeforeDay5Job - 20 + 5));

  // Skip Day 6 (advance Day 5 -> Day 6 -> Day 7 without acting on Day 6)
  state = GameEngine.advanceDay(state, () => 0.9, 7000).state; // now Day 6, streak still 5
  assert.equal(state.player.dailyStreak, 5);
  state = GameEngine.advanceDay(state, () => 0.9, 8000).state; // skipped Day 6 -> Day 7 resets streak to 0
  assert.equal(state.player.dailyStreak, 0);
});

test('battle history stores last 10 fantasy battles with enemies, outcome, xp, and loot', () => {
  let state = createInitialSaveData(1000);
  for (let i = 0; i < 12; i++) {
    state = {
      ...state,
      player: {
        ...state.player,
        energy: 100,
        hp: 100,
        mustRest: false,
      },
    };
    const res = GameEngine.runQuest(state, 'quest_easy', () => (i === 11 ? 0.99 : 0.1), 2000 + i * 100);
    assert.equal(res.ok, true);
    state = res.state;
  }
  assert.equal(state.battleHistory.length, 10);
  // Newest battle (i=11) rolled 0.99 -> lost
  assert.equal(state.battleHistory[0]?.won, false);
  assert.equal(state.battleHistory[0]?.enemies, 'Gerombolan Goblin');
  assert.ok((state.battleHistory[0]?.xpGained ?? 0) > 0);
  // Previous battle (i=10) rolled 0.1 -> won with loot
  assert.equal(state.battleHistory[1]?.won, true);
  assert.ok(state.battleHistory[1]?.lootSummary && state.battleHistory[1]?.lootSummary !== 'Tidak ada');
});

test('suggested minimum power ensures >=50% win chance for all quests', () => {
  const initial = createInitialSaveData(1000);
  const lv7Player = { ...initial.player, heroLevel: 7, attack: 30, defense: 20 };
  for (const quest of QUESTS) {
    const target = getQuestTargetDifficulty(quest, lv7Player);
    const minPower = getQuestSuggestedMinPower(quest, lv7Player);
    const chance = calculateWinChance(minPower, target);
    assert.ok(chance >= 0.5, `Expected >=50% chance at suggested min power for ${quest.id}, got ${chance}`);
  }
});

test('random events respect 35%/25% trigger rates, never repeat twice in a row, and resolve trade-off choices', () => {
  const realCount = RANDOM_EVENTS.filter((e) => e.world === 'REAL').length;
  const fantasyCount = RANDOM_EVENTS.filter((e) => e.world === 'FANTASY').length;
  assert.ok(realCount >= 8, `Expected >= 8 real events, got ${realCount}`);
  assert.ok(fantasyCount >= 6, `Expected >= 6 fantasy events, got ${fantasyCount}`);

  let state = createInitialSaveData(1000);
  // 0.30 < 0.35 triggers REAL event, pick index 0
  const ev1 = GameEngine.advanceDay(state, () => 0.3, 2000);
  assert.ok(ev1.pendingEvent);
  const firstId = ev1.pendingEvent!.id;

  // Resolve choice 2 (always affordable)
  const resolved = GameEngine.resolveRandomEvent(ev1.state, ev1.pendingEvent!.choices[1].id, () => 0.1, 3000);
  assert.equal(resolved.ok, true);
  assert.equal(resolved.state.player.pendingEventId, null);

  // Trigger second REAL event with same rng=0.0 -> must NOT repeat firstId!
  const ev2 = GameEngine.advanceDay(resolved.state, () => 0.0, 4000);
  assert.ok(ev2.pendingEvent);
  assert.notEqual(ev2.pendingEvent!.id, firstId);
});

test('progression unlocks jobs on day 5/10, quests on level 3/7, and boss goal triggers ending screen', () => {
  let state = createInitialSaveData(1000);
  assert.equal(JOBS.some((j) => j.id === 'job_courier' && j.unlockDay === 5), true);
  assert.equal(JOBS.some((j) => j.id === 'job_tutor' && j.unlockDay === 10), true);
  assert.equal(QUESTS.some((q) => q.id === 'quest_crypt' && q.unlockLevel === 3), true);
  assert.equal(QUESTS.some((q) => q.id === 'quest_citadel' && q.unlockLevel === 7), true);

  // Blocked job before day 5
  assert.equal(GameEngine.performJob(state, 'job_courier', 2000).ok, false);

  // Advance from day 4 -> day 5 emits unlock toast
  state = { ...state, player: { ...state.player, day: 4 } };
  const day5 = GameEngine.advanceDay(state, () => 0.9, 3000);
  assert.ok(day5.unlockToasts?.some((t) => t.includes('Kurir Ekspres')));
  assert.equal(GameEngine.performJob(day5.state, 'job_courier', 4000).ok, true);

  // Goal #1 completion (buy first weapon) awards reward & advances activeGoalIndex
  const buyRes = GameEngine.buyItem(day5.state, 'wpn_wooden_dagger', 5000);
  assert.equal(buyRes.state.player.activeGoalIndex, 1);
  assert.ok(buyRes.completedGoalTitles?.includes(GOALS[0].title));

  // Final goal: defeating Takhta Raja Bayangan when on final goal triggers ending screen
  const preBossState = {
    ...buyRes.state,
    player: {
      ...buyRes.state.player,
      day: 14,
      energy: 100,
      hp: 150,
      heroLevel: 5,
      attack: 40,
      defense: 30,
      money: 350_000,
      questsWon: 5,
      lastBossClearedTier: 0,
      activeGoalIndex: GOALS.length - 1,
      endingShown: false,
    },
  };
  const bossGoalProgressBefore = getGoalProgress(GOALS[GOALS.length - 1], preBossState.player, preBossState.inventory);
  assert.equal(bossGoalProgressBefore.completed, false);

  // Win boss quest (rng returns 0.01 to pass win check and avoid event after winning? wait 0.01 < 0.25 triggers event too, that's fine)
  const bossRes = GameEngine.runQuest(preBossState, 'quest_boss', () => 0.01, 6000);
  assert.equal(bossRes.ok, true);
  assert.equal(bossRes.battleReport?.won, true);
  assert.equal(bossRes.endingTriggered, true);
  assert.equal(bossRes.state.player.endingShown, true);
});
