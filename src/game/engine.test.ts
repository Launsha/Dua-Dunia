import test from 'node:test';
import assert from 'node:assert/strict';
import {
  GameConfig,
  GOALS,
  ITEM_MAP,
  ITEMS,
  JOBS,
  QUESTS,
  RANDOM_EVENTS,
  REGIONS,
  SKILLS,
} from './config';
import {
  calculateWinChance,
  createInitialSaveData,
  formatCompactRupiah,
  GameEngine,
  getAvailableBossTier,
  getDailyMarketDeals,
  getGoalProgress,
  getHeroPower,
  getOnlinePriceInfo,
  getPlayerMaxHp,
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

  const energyBeforeDay5Job = state.player.energy;
  const day5Res = GameEngine.performJob(state, 'job_parttime', 6000);
  state = day5Res.state;
  assert.equal(state.player.dailyStreak, 5);
  assert.equal(state.player.streakCosmeticUnlocked, true);
  assert.equal(state.player.energy, Math.min(GameConfig.MAX_ENERGY, energyBeforeDay5Job - 20 + 5));

  state = GameEngine.advanceDay(state, () => 0.9, 7000).state;
  assert.equal(state.player.dailyStreak, 5);
  state = GameEngine.advanceDay(state, () => 0.9, 8000).state;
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
  assert.equal(state.battleHistory[0]?.won, false);
  assert.equal(state.battleHistory[0]?.enemies, 'Gerombolan Goblin');
  assert.ok((state.battleHistory[0]?.xpGained ?? 0) > 0);
  assert.equal(state.battleHistory[1]?.won, true);
  assert.ok(state.battleHistory[1]?.lootSummary && state.battleHistory[1]?.lootSummary !== 'Tidak ada');
});

test('suggested minimum power ensures >=50% win chance for all quests', () => {
  const initial = createInitialSaveData(1000);
  const lv15Player = { ...initial.player, heroLevel: 15, attack: 54, defense: 36 };
  for (const quest of QUESTS) {
    const target = getQuestTargetDifficulty(quest, lv15Player);
    const minPower = getQuestSuggestedMinPower(quest, lv15Player);
    const chance = calculateWinChance(minPower, target);
    assert.ok(chance >= 0.5, `Expected >=50% chance at suggested min power for ${quest.id}, got ${chance}`);
  }
});

test('random events respect 35%/25% trigger rates, never repeat twice in a row, and resolve trade-off choices', () => {
  const realCount = RANDOM_EVENTS.filter((e) => e.world === 'REAL').length;
  const fantasyCount = RANDOM_EVENTS.filter((e) => e.world === 'FANTASY').length;
  assert.ok(realCount >= 8, `Expected >= 8 real events, got ${realCount}`);
  assert.ok(fantasyCount >= 6, `Expected >= 6 fantasy events, got ${fantasyCount}`);

  const initial = createInitialSaveData(1000);
  const ev1 = GameEngine.advanceDay(initial, () => 0.3, 2000);
  assert.ok(ev1.pendingEvent);
  const firstId = ev1.pendingEvent!.id;

  const resolved = GameEngine.resolveRandomEvent(ev1.state, ev1.pendingEvent!.choices[1].id, () => 0.1, 3000);
  assert.equal(resolved.ok, true);
  assert.equal(resolved.state.player.pendingEventId, null);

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

  assert.equal(GameEngine.performJob(state, 'job_courier', 2000).ok, false);

  state = { ...state, player: { ...state.player, day: 4 } };
  const day5 = GameEngine.advanceDay(state, () => 0.9, 3000);
  assert.ok(day5.unlockToasts?.some((t) => t.includes('Kurir Ekspres')));
  assert.equal(GameEngine.performJob(day5.state, 'job_courier', 4000).ok, true);

  const buyRes = GameEngine.buyItem(day5.state, 'wpn_wooden_dagger', 5000);
  assert.equal(buyRes.state.player.activeGoalIndex, 1);
  assert.ok(buyRes.completedGoalTitles?.includes(GOALS[0].title));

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

  const bossRes = GameEngine.runQuest(preBossState, 'quest_boss', () => 0.01, 6000);
  assert.equal(bossRes.ok, true);
  assert.equal(bossRes.battleReport?.won, true);
  assert.equal(bossRes.endingTriggered, true);
  assert.equal(bossRes.state.player.endingShown, true);
});

test('expanded items include >=3 tiered equipment per slot, 50% sellback, accessories, scrolls, food, and equippable rare loot', () => {
  const weapons = ITEMS.filter((i) => i.type === 'weapon' && i.price > 0);
  const armors = ITEMS.filter((i) => i.type === 'armor' && i.price > 0);
  const accessories = ITEMS.filter((i) => i.type === 'accessory' && i.price > 0);
  assert.ok(weapons.length >= 3);
  assert.ok(armors.length >= 3);
  assert.ok(accessories.length >= 3);

  const purchasable = ITEMS.filter((i) => i.price > 0);
  assert.ok(purchasable.length >= 20, `Expected >=20 purchasable items, got ${purchasable.length}`);
  for (const item of purchasable) {
    assert.equal(item.sellValue, Math.round(item.price * 0.5), `Expected 50% sellback for ${item.id}`);
  }

  let state = createInitialSaveData(1000);
  state = { ...state, player: { ...state.player, money: 500_000, heroLevel: 5, attack: 24, defense: 16, energy: 40 } };

  // Accessory luck ring increases win chance
  const luckBuy = GameEngine.buyItem(state, 'acc_lucky_clover_ring', 2000);
  assert.equal(luckBuy.ok, true);
  assert.equal(luckBuy.state.player.accessoryId, 'acc_lucky_clover_ring');

  // Accessory max HP raises max HP
  const vitBuy = GameEngine.buyItem(luckBuy.state, 'acc_vitality_amulet', 3000);
  const vitEquip = GameEngine.equipItem(vitBuy.state, 'acc_vitality_amulet', 3500);
  assert.equal(vitEquip.ok, true);
  assert.equal(getPlayerMaxHp(vitEquip.state.player), getPlayerMaxHp(state.player) + 30);

  // Stamina potion & cheap food restore energy
  const foodBuy = GameEngine.buyItem(vitEquip.state, 'food_onigiri', 4000);
  const foodUse = GameEngine.useItem(foodBuy.state, 'food_onigiri', 4500);
  assert.equal(foodUse.ok, true);
  assert.equal(foodUse.state.player.energy, 55);

  const stamBuy = GameEngine.buyItem(foodUse.state, 'pot_stamina', 5000);
  const stamUse = GameEngine.useItem(stamBuy.state, 'pot_stamina', 5500);
  assert.equal(stamUse.ok, true);
  assert.equal(stamUse.state.player.energy, 90);

  // Shield scroll survives defeat with 0 damage & no mustRest
  const shieldBuy = GameEngine.buyItem(stamUse.state, 'scr_shield', 6000);
  const shieldUse = GameEngine.useItem(shieldBuy.state, 'scr_shield', 6500);
  assert.equal(shieldUse.state.player.shieldScrollActive, true);
  const hpBeforeLoss = shieldUse.state.player.hp;
  const lossWithShield = GameEngine.runQuest(shieldUse.state, 'quest_hard', () => 0.99, 7000);
  assert.equal(lossWithShield.battleReport?.won, false);
  assert.equal(lossWithShield.battleReport?.shieldTriggered, true);
  assert.equal(lossWithShield.battleReport?.damageTaken, 0);
  assert.equal(lossWithShield.state.player.hp, hpBeforeLoss);
  assert.equal(lossWithShield.state.player.mustRest, false);
  assert.equal(lossWithShield.state.player.shieldScrollActive, false);

  // Rare loot drop can be equipped OR sold high
  const rareState = {
    ...lossWithShield.state,
    inventory: [...lossWithShield.state.inventory, { itemId: 'loot_rare_dragon_fang_blade', quantity: 1 }],
  };
  const equipRare = GameEngine.equipItem(rareState, 'loot_rare_dragon_fang_blade', 8000);
  assert.equal(equipRare.ok, true);
  assert.equal(equipRare.state.player.weaponId, 'loot_rare_dragon_fang_blade');
  assert.ok(ITEM_MAP['loot_rare_dragon_fang_blade'].sellValue >= 200_000);
});

test('expanded quests cover 12+ quests across 5 tiers, 3 bosses, enemy flavor text, ~10pt/lv win growth, and repeat quest tracking', () => {
  assert.ok(QUESTS.length >= 12, `Expected >=12 quests, got ${QUESTS.length}`);
  const tiers = new Set(QUESTS.map((q) => q.difficulty));
  assert.deepEqual(tiers, new Set(['EASY', 'NORMAL', 'HARD', 'ELITE', 'BOSS']));

  const bosses = QUESTS.filter((q) => q.difficulty === 'BOSS');
  assert.equal(bosses.length, 3);
  assert.deepEqual(
    bosses.map((b) => b.unlockLevel),
    [5, 10, 15]
  );

  // Win chance rises ~10 points per hero level above recommendedLevel
  const normalQuest = QUESTS.find((q) => q.id === 'quest_normal')!; // recLv 3, diff 32
  const powerAtRec = 12 + (normalQuest.recommendedLevel - 1) * 3 + (8 + (normalQuest.recommendedLevel - 1) * 2); // 30
  const powerOneLvAbove = powerAtRec + 5; // 35
  const chanceRec = Math.round(calculateWinChance(powerAtRec, normalQuest.baseDifficulty) * 100);
  const chanceAbove = Math.round(calculateWinChance(powerOneLvAbove, normalQuest.baseDifficulty) * 100);
  const gain = chanceAbove - chanceRec;
  assert.ok(gain >= 10 && gain <= 14, `Expected ~10-13 pt gain per level above recLv, got ${gain}`);

  // Battle report carries enemy flavor text, rare drop on low roll, and lastCompletedQuestId
  let state = createInitialSaveData(1000);
  state = { ...state, player: { ...state.player, heroLevel: 5, attack: 35, defense: 25, energy: 100 } };
  const questRes = GameEngine.runQuest(state, 'quest_easy', () => 0.01, 2000);
  assert.equal(questRes.ok, true);
  assert.ok(questRes.battleReport?.flavorText && questRes.battleReport.flavorText.length > 10);
  assert.equal(questRes.battleReport?.rareLootDropped?.id, 'loot_rare_goblin_charm');
  assert.equal(questRes.state.player.lastCompletedQuestId, 'quest_easy');
});

test('Real World skills 1-10, Gym/Cooking/Library buffs, and Workshop crafting + gear upgrades work and buffs expire after 1 quest', () => {
  assert.equal(SKILLS.length, 4);
  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: { ...state.player, money: 200_000, energy: 100 },
    inventory: [
      ...state.inventory,
      { itemId: 'mat_forest_herb', quantity: 4 },
      { itemId: 'mat_ancient_ore', quantity: 3 },
    ],
  };

  // Fitness increases max HP once leveled up (need 20 XP -> 1x gym +22 XP)
  const baseMaxHp = getPlayerMaxHp(state.player);
  const gymRes = GameEngine.performRealActivity(state, 'act_gym', 2000);
  assert.equal(gymRes.ok, true);
  assert.equal(gymRes.state.player.skills.fitness.level, 2);
  assert.equal(getPlayerMaxHp(gymRes.state.player), baseMaxHp + GameConfig.FITNESS_HP_PER_LEVEL);

  // Cooking sets 1-quest mealWinBonusPct, Library sets 1-quest libraryXpBonusPct
  const cookRes = GameEngine.performRealActivity(gymRes.state, 'act_cook_focus', 3000);
  assert.equal(cookRes.ok, true);
  assert.ok(cookRes.state.player.mealWinBonusPct >= 5);

  const libRes = GameEngine.performRealActivity(cookRes.state, 'act_study_library', 4000);
  assert.equal(libRes.ok, true);
  assert.equal(libRes.state.player.libraryXpBonusPct, 35);

  // Workshop crafting potion & gear upgrade +1
  const craftRes = GameEngine.craftRecipe(libRes.state, 'craft_pot_healing', 5000);
  assert.equal(craftRes.ok, true);
  const healPotQty = craftRes.state.inventory.find((e) => e.itemId === 'pot_healing')?.quantity ?? 0;
  assert.equal(healPotQty, 2);

  const boughtWpn = GameEngine.buyItem(craftRes.state, 'wpn_wooden_dagger', 6000).state;
  const powerBeforeUpgrade = getHeroPower(boughtWpn.player);
  const upgraded = GameEngine.upgradeGear(boughtWpn, 'weapon', 7000);
  assert.equal(upgraded.ok, true);
  assert.equal(upgraded.state.player.weaponUpgrade, 1);
  assert.ok(getHeroPower(upgraded.state.player) > powerBeforeUpgrade);

  // Buffs apply and reset after 1 quest
  const questRes = GameEngine.runQuest(upgraded.state, 'quest_easy', () => 0.01, 8000);
  assert.equal(questRes.ok, true);
  assert.equal(questRes.state.player.mealWinBonusPct, 0);
  assert.equal(questRes.state.player.libraryXpBonusPct, 0);
  assert.ok((questRes.battleReport?.xpGained ?? 0) > 25);
});

test('Market daily discounts and Online Selling fluctuation + Negotiation bonus work', () => {
  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: { ...state.player, money: 500_000, heroLevel: 10 },
    inventory: [...state.inventory, { itemId: 'loot_wolf_pelt', quantity: 2 }],
  };

  const deals = getDailyMarketDeals(state.player.day);
  assert.equal(deals.length, 3);
  assert.ok(deals[0]!.discountedPrice < deals[0]!.item.price);

  const dealBuy = GameEngine.buyMarketDeal(state, deals[0]!.item.id, 2000);
  assert.equal(dealBuy.ok, true);
  assert.equal(dealBuy.state.player.money, 500_000 - deals[0]!.discountedPrice);

  const lv1Price = getOnlinePriceInfo(ITEM_MAP['loot_wolf_pelt']!, dealBuy.state.player).unitPrice;
  const lv5NegState = {
    ...dealBuy.state,
    player: {
      ...dealBuy.state.player,
      skills: { ...dealBuy.state.player.skills, negotiation: { level: 5, xp: 0 } },
    },
  };
  const lv5Price = getOnlinePriceInfo(ITEM_MAP['loot_wolf_pelt']!, lv5NegState.player).unitPrice;
  assert.ok(lv5Price > lv1Price, `Expected Negotiation Lv5 price (${lv5Price}) > Lv1 (${lv1Price})`);

  const sold = GameEngine.sellLootOnline(lv5NegState, 'loot_wolf_pelt', false, 3000);
  assert.equal(sold.ok, true);
  assert.equal(sold.state.player.money, lv5NegState.player.money + lv5Price);
});

test('5 Fantasy Regions explore progress 0-100%, material gathering, and regional boss unlock', () => {
  assert.equal(REGIONS.length, 5);
  let state = createInitialSaveData(1000);
  state = { ...state, player: { ...state.player, energy: 100, heroLevel: 3, attack: 20, defense: 14 } };

  // Locked region blocked
  const lockedRes = GameEngine.exploreRegion(state, 'reg_misty_swamp', () => 0.1, 2000);
  assert.equal(lockedRes.ok, false);

  // Material roll (<0.35)
  const matExplore = GameEngine.exploreRegion(state, 'reg_foggy_forest', () => 0.1, 3000);
  assert.equal(matExplore.ok, true);
  assert.equal(matExplore.exploreOutcome?.type, 'MATERIAL');
  assert.equal(matExplore.state.player.regionProgress.reg_foggy_forest, 20);

  // Reach 100% progress and challenge regional boss
  const nearDone = {
    ...matExplore.state,
    player: {
      ...matExplore.state.player,
      energy: 100,
      regionProgress: { ...matExplore.state.player.regionProgress, reg_foggy_forest: 85 },
    },
  };
  const completeExplore = GameEngine.exploreRegion(nearDone, 'reg_foggy_forest', () => 0.85, 4000);
  assert.equal(completeExplore.state.player.regionProgress.reg_foggy_forest, 100);
  assert.equal(completeExplore.exploreOutcome?.regionCompletedNow, true);

  const regBoss = GameEngine.challengeRegionalBoss(completeExplore.state, 'reg_foggy_forest', () => 0.05, 5000);
  assert.equal(regBoss.ok, true);
  assert.equal(regBoss.battleReport?.won, true);
  assert.equal(regBoss.state.player.regionBossCleared.reg_foggy_forest, true);
});

test('Guild 3 daily bounties, Bestiary milestones, and 3-floor Dungeon Continue vs Retreat work', () => {
  let state = createInitialSaveData(1000);
  assert.equal(state.player.bounties.length, 3);

  state = {
    ...state,
    player: {
      ...state.player,
      heroLevel: 4,
      attack: 25,
      defense: 20,
      energy: 100,
      bestiary: { ...state.player.bestiary, GOBLIN: 4 },
    },
  };

  // Defeating 5th goblin triggers Bestiary milestone (+2 ATK)
  const goblinWin = GameEngine.runQuest(state, 'quest_easy', () => 0.05, 2000);
  assert.equal(goblinWin.ok, true);
  assert.equal(goblinWin.state.player.bestiary.GOBLIN, 5);
  assert.equal(goblinWin.state.player.bestiaryMilestones.best_goblin_5, true);

  // Explore twice to complete explore bounty and claim it
  let s2 = GameEngine.exploreRegion(goblinWin.state, 'reg_foggy_forest', () => 0.1, 3000).state;
  s2 = GameEngine.exploreRegion(s2, 'reg_foggy_forest', () => 0.1, 4000).state;
  const exploreBounty = s2.player.bounties.find((b) => b.targetType === 'EXPLORE_REGION')!;
  assert.equal(exploreBounty.currentCount, 2);

  const moneyBeforeClaim = s2.player.money;
  const claimed = GameEngine.claimBounty(s2, exploreBounty.id, 5000);
  assert.equal(claimed.ok, true);
  assert.equal(claimed.state.player.money, moneyBeforeClaim + exploreBounty.rewardMoney);

  // Dungeon Run: Floor 1 -> Continue Floor 2 -> Retreat keeps accumulated loot & money
  const d1 = GameEngine.startDungeon(claimed.state, () => 0.05, 6000);
  assert.equal(d1.ok, true);
  assert.equal(d1.state.player.dungeon.active, true);
  assert.equal(d1.state.player.dungeon.floor, 1);
  assert.equal(d1.state.player.dungeon.awaitingChoice, true);

  const d2 = GameEngine.continueDungeon(d1.state, () => 0.05, 7000);
  assert.equal(d2.ok, true);
  assert.equal(d2.state.player.dungeon.floor, 2);
  const stashedMoney = d2.state.player.dungeon.accumulatedMoney;
  const stashedLootLen = d2.state.player.dungeon.accumulatedLootIds.length;
  assert.ok(stashedMoney > 0 && stashedLootLen === 2);

  const moneyPreRetreat = d2.state.player.money;
  const retreat = GameEngine.retreatDungeon(d2.state, 8000);
  assert.equal(retreat.ok, true);
  assert.equal(retreat.state.player.dungeon.active, false);
  assert.equal(retreat.state.player.money, moneyPreRetreat + stashedMoney);
});
