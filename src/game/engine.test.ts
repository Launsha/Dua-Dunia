import test from 'node:test';
import assert from 'node:assert/strict';
import type { GameSaveData } from './types';
import {
  BUSINESS_CATALOG,
  COMPANIONS,
  FRIENDS,
  GameConfig,
  GOALS,
  HOME_FURNITURE,
  HOME_TIERS,
  ITEM_MAP,
  ITEM_RARITY_META,
  ITEM_SETS,
  ITEMS,
  JOBS,
  QUESTS,
  RANDOM_EVENTS,
  REGIONS,
  SKILLS,
} from './config';
import {
  appendRollingAutosave,
  canonicalJsonString,
  exportSaveToJson,
  formatSaveFilename,
  isBackupReminderDue,
  payloadToGameSaveData,
  runExportImportSelfTest,
  sha256Hex,
  validateAndParseImportJson,
} from './saveExport';
import {
  calculateWinChance,
  createInitialSaveData,
  createProceduralGearId,
  formatCompactNumber,
  formatCompactRupiah,
  GameEngine,
  generateRegionDailyQuests,
  getAvailableBossTier,
  getBusinessDailyFinance,
  getCareerRankMeta,
  getDailyMarketDeals,
  getEquippedSetBonuses,
  getGearUpgradeSpec,
  getGoalProgress,
  getHeroPower,
  getHeroTier,
  getHomeBonuses,
  getHomeComfortScore,
  getInventoryCapacity,
  getMaxTotalSkillLevel,
  getOnlinePriceInfo,
  getPlayerMaxEnergy,
  getPlayerMaxHp,
  getQuestAccessStatus,
  getQuestSuggestedMinPower,
  getQuestTargetDifficulty,
  getRelationshipBenefits,
  getRelationshipStage,
  getTierMeta,
  getTierShopStock,
  getXpToNextLevel,
  hydrateSaveData,
  RELATIONSHIP_CHARACTERS,
  RelationshipConfig,
  ScaleConfig,
  validateProgressionRequirements,
  resolveItemById,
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

  const tier1BossGoalIdx = GOALS.findIndex((g) => g.id === 'goal_defeat_boss');
  assert.ok(tier1BossGoalIdx >= 0);

  const preTier1BossState = {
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
      activeGoalIndex: tier1BossGoalIdx,
      endingShown: false,
    },
  };
  const tier1BossRes = GameEngine.runQuest(preTier1BossState, 'quest_boss', () => 0.01, 6000);
  assert.equal(tier1BossRes.ok, true);
  assert.equal(tier1BossRes.battleReport?.won, true);
  assert.equal(tier1BossRes.endingTriggered, false);

  const preFinalBossState = {
    ...tier1BossRes.state,
    player: {
      ...tier1BossRes.state.player,
      heroLevel: 1000,
      attack: 3600,
      defense: 2400,
      hp: 8000,
      energy: 500,
      mustRest: false,
      activeGoalIndex: GOALS.length - 1,
      endingShown: false,
    },
  };
  const bossGoalProgressBefore = getGoalProgress(
    GOALS[GOALS.length - 1],
    preFinalBossState.player,
    preFinalBossState.inventory
  );
  assert.equal(bossGoalProgressBefore.completed, false);

  const finalBossRes = GameEngine.runQuest(preFinalBossState, 'quest_boss_t20', () => 0.01, 7000);
  assert.equal(finalBossRes.ok, true);
  assert.equal(finalBossRes.battleReport?.won, true);
  assert.equal(finalBossRes.endingTriggered, true);
  assert.equal(finalBossRes.state.player.endingShown, true);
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

  // Stamina potion & cheap food restore energy (2nd daily energy consumable applies fatigue factor 1.35)
  const foodBuy = GameEngine.buyItem(vitEquip.state, 'food_onigiri', 4000);
  const foodUse = GameEngine.useItem(foodBuy.state, 'food_onigiri', 4500);
  assert.equal(foodUse.ok, true);
  assert.equal(foodUse.state.player.energy, 55);
  assert.equal(foodUse.state.player.dailyEnergyConsumablesUsed, 1);

  const stamBuy = GameEngine.buyItem(foodUse.state, 'pot_stamina', 5000);
  const stamUse = GameEngine.useItem(stamBuy.state, 'pot_stamina', 5500);
  assert.equal(stamUse.ok, true);
  assert.equal(stamUse.state.player.energy, 55 + Math.round(35 / 1.35));
  assert.equal(stamUse.state.player.dailyEnergyConsumablesUsed, 2);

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
  const firstWeaponReward = dealBuy.completedGoalTitles?.includes(GOALS[0].title) ? (GOALS[0].reward.money ?? 0) : 0;
  assert.equal(dealBuy.state.player.money, 500_000 - deals[0]!.discountedPrice + firstWeaponReward);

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

test('20 Fantasy Regions explore progress 0-100%, material gathering, and regional boss unlock', () => {
  assert.equal(REGIONS.length, 20);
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

test('Fantasy Life Pt 1: Home tiers, rooms, furniture comfort <=10%, customization, Garden herbs, and 7-day upkeep work', () => {
  assert.equal(HOME_TIERS.length, 4);
  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: { ...state.player, heroLevel: 6, money: 2_500_000, day: 6 },
  };

  // Buy House tier
  const bought = GameEngine.buyHome(state, 'house', 2000);
  assert.equal(bought.ok, true);
  assert.equal(bought.state.player.home.tier, 'house');

  // Upgrade Garden & Storage
  const gardenUp = GameEngine.upgradeHomeRoom(bought.state, 'garden', 3000);
  assert.equal(gardenUp.ok, true);
  assert.equal(gardenUp.state.player.home.rooms.garden, 1);

  const storageUp = GameEngine.upgradeHomeRoom(gardenUp.state, 'storage', 4000);
  assert.equal(storageUp.ok, true);
  assert.equal(getInventoryCapacity(storageUp.state.player), GameConfig.BASE_INVENTORY_CAPACITY + GameConfig.STORAGE_SLOTS_PER_LEVEL);

  // Place furniture up to cap 10%
  let furnState = storageUp.state;
  for (const furn of HOME_FURNITURE.slice(0, 5)) {
    const res = GameEngine.buyAndPlaceFurniture(furnState, furn.id, 4500);
    if (res.ok) furnState = res.state;
  }
  const comfort = getHomeComfortScore(furnState.player);
  assert.ok(comfort.bonusPct <= GameConfig.MAX_COMFORT_BONUS_PCT);
  assert.ok(comfort.bonusPct > 0);

  // Customize name & theme
  const custom = GameEngine.customizeHome(furnState, { customName: 'Vila Senja', wallTheme: 'aether_violet' }, 5000);
  assert.equal(custom.state.player.home.customName, 'Vila Senja');
  assert.equal(custom.state.player.home.wallTheme, 'aether_violet');

  // Day 6 -> Day 7 charges upkeep (65k) & grows +1 herb; if broke, upkeepUnpaid disables bonuses
  const nextPaid = GameEngine.advanceDay(custom.state, () => 0.9, 6000);
  assert.equal(nextPaid.state.player.home.upkeepUnpaid, false);
  assert.equal(nextPaid.state.player.lastDailyIncomeSummary?.homeUpkeepCharged, 65_000);
  assert.ok((nextPaid.state.inventory.find((i) => i.itemId === 'mat_forest_herb')?.quantity ?? 0) >= 1);

  const brokeDay6 = { ...custom.state, player: { ...custom.state.player, day: 6, money: 0 } };
  const unpaidDay7 = GameEngine.advanceDay(brokeDay6, () => 0.9, 7000);
  assert.equal(unpaidDay7.state.player.home.upkeepUnpaid, true);
  assert.equal(getHomeBonuses(unpaidDay7.state.player).active, false);
  assert.equal(getHomeBonuses(unpaidDay7.state.player).storageExtraSlots, 0);
});

test('Fantasy Life Pt 2: Businesses have >=8-10 day payback, max 5, manager -25% upkeep, and Daily Income Summary', () => {
  assert.equal(BUSINESS_CATALOG.length, 5);
  for (const def of BUSINESS_CATALOG) {
    const fin = getBusinessDailyFinance({
      id: def.id,
      level: 1,
      customName: def.name,
      specialtyId: def.specialties[0].id,
      hasManager: false,
    });
    const paybackDays = def.buildCost / fin.net;
    assert.ok(paybackDays >= 8, `Expected >= 8d payback for ${def.id}, got ${paybackDays.toFixed(2)}`);
  }

  let state = createInitialSaveData(1000);
  state = { ...state, player: { ...state.player, money: 2_000_000 } };

  const built = GameEngine.buildBusiness(state, 'herb_shop', 2000);
  assert.equal(built.ok, true);
  assert.equal(built.state.player.businesses.length, 1);

  // Herb shop perk gives -15% discount on potions
  const basePotPrice = ITEM_MAP['pot_healing']!.price;
  const beforeMoney = built.state.player.money;
  const potBuy = GameEngine.buyItem(built.state, 'pot_healing', 2500);
  assert.equal(beforeMoney - potBuy.state.player.money, Math.round((basePotPrice * 0.85) / 500) * 500);

  // Hire manager cuts upkeep 25%
  const biz = potBuy.state.player.businesses[0]!;
  const finNoMgr = getBusinessDailyFinance(biz);
  const mgrRes = GameEngine.hireBusinessManager(potBuy.state, 'herb_shop', 3000);
  assert.equal(mgrRes.ok, true);
  const finWithMgr = getBusinessDailyFinance(mgrRes.state.player.businesses[0]!);
  assert.ok(finWithMgr.upkeep < finNoMgr.upkeep);

  // Next day pays net income & generates DailyIncomeSummary
  const day2 = GameEngine.advanceDay(mgrRes.state, () => 0.9, 4000);
  assert.ok(day2.state.player.lastDailyIncomeSummary);
  assert.equal(day2.state.player.lastDailyIncomeSummary?.netBusinessIncome, finWithMgr.net);
});

test('More Content: 25+ new items with rarities, 3 item sets, 6 new usables, and 15+ new quests (chains/daily/hidden)', () => {
  assert.ok(ITEMS.length >= 60, `Expected >=60 total items (35 base + 25+ new), got ${ITEMS.length}`);
  assert.ok(ITEM_SETS.length >= 3);
  assert.ok(QUESTS.length >= 29, `Expected >=29 total quests (14 base + 15+ new), got ${QUESTS.length}`);
  assert.equal(ITEM_RARITY_META.EPIC.colorHex, '#c084fc');

  // Verify 50% sellback still holds across ALL purchasable items including 25+ new ones
  for (const item of ITEMS.filter((i) => i.price > 0)) {
    assert.equal(item.sellValue, Math.round(item.price * 0.5), `Sellback mismatch on ${item.id}`);
  }

  // Test 3-piece Set Bonus (Set Pemburu Kabut)
  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: { ...state.player, heroLevel: 6, money: 1_500_000, attack: 30, defense: 20, energy: 100 },
  };
  state = GameEngine.buyItem(state, 'wpn_wolf_fang_blade', 2000).state;
  state = GameEngine.buyItem(state, 'arm_scout_cloak', 2100).state;
  state = GameEngine.buyItem(state, 'acc_stalker_charm', 2200).state;
  const setBonus = getEquippedSetBonuses(state.player);
  assert.equal(setBonus.activeSets.length, 1);
  assert.equal(setBonus.activeSets[0]?.threePieceActive, true);
  assert.equal(setBonus.attack, 6);
  assert.equal(setBonus.winPct, 8);

  // Test Teleport Scroll (-50% energy), Antidote (clears mustRest), Map Fragment (reveals hidden quest)
  state = GameEngine.buyItem(state, 'scr_teleport', 2300).state;
  state = GameEngine.useItem(state, 'scr_teleport', 2400).state;
  assert.equal(state.player.teleportScrollActive, true);

  // Hidden quest locked initially, unlocked after Map Fragment
  const hiddenQ = QUESTS.find((q) => q.id === 'q_hidden_forest_hollow')!;
  assert.equal(getQuestAccessStatus(hiddenQ, state.player).unlocked, false);
  state = GameEngine.buyItem(state, 'item_map_fragment', 2500).state;
  state = GameEngine.useItem(state, 'item_map_fragment', 2600, 'reg_foggy_forest').state;
  assert.equal(getQuestAccessStatus(hiddenQ, state.player).unlocked, true);

  const preEnergy = state.player.energy;
  const runHidden = GameEngine.runQuest(state, hiddenQ.id, () => 0.05, 2700);
  assert.equal(runHidden.ok, true);
  assert.equal(preEnergy - runHidden.state.player.energy, Math.ceil(hiddenQ.energyCost * 0.5));
  assert.equal(runHidden.state.player.teleportScrollActive, false);

  // Chain Quest prereq gating
  const chainStep2 = QUESTS.find((q) => q.id === 'q_chain1_step2')!;
  assert.equal(getQuestAccessStatus(chainStep2, runHidden.state.player).unlocked, false);
});

test('Real World Support: Skill Lv 15 perks (Cooking 2 quests), Bank interest, Friends, Weekend card, Quick Tasks', () => {
  assert.equal(GameConfig.MAX_SKILL_LEVEL, 15);
  assert.equal(FRIENDS.length, 3);

  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: {
      ...state.player,
      day: 7,
      money: 300_000,
      energy: 100,
      skills: {
        ...state.player.skills,
        cooking: { level: 5, xp: 0 },
      },
    },
  };

  // Cooking Lv 5 meal buff lasts 2 quests
  const cookRes = GameEngine.performRealActivity(state, 'act_cook_focus', 2000);
  assert.equal(cookRes.ok, true);
  assert.equal(cookRes.state.player.mealBuffQuestsRemaining, 2);
  const q1 = GameEngine.runQuest(cookRes.state, 'quest_easy', () => 0.01, 2100);
  assert.equal(q1.state.player.mealBuffQuestsRemaining, 1);
  assert.ok(q1.state.player.mealWinBonusPct > 0);
  const q2 = GameEngine.runQuest({ ...q1.state, player: { ...q1.state.player, hp: 100, mustRest: false } }, 'quest_easy', () => 0.01, 2200);
  assert.equal(q2.state.player.mealBuffQuestsRemaining, 0);
  assert.equal(q2.state.player.mealWinBonusPct, 0);

  // Weekend card on day 7
  const weekendRes = GameEngine.claimWeekendActivity(q2.state, 'MARKET_FESTIVAL', 2300);
  assert.equal(weekendRes.ok, true);

  // Bank deposit + capped interest on Next Day
  const dep = GameEngine.depositBank(weekendRes.state, 200_000, 2400);
  assert.equal(dep.ok, true);
  assert.equal(dep.state.player.bankBalance, 200_000);
  const day8 = GameEngine.advanceDay(dep.state, () => 0.9, 2500);
  assert.equal(day8.state.player.bankBalance, 204_000);

  // Chat with friend & claim quick task
  const chatRes = GameEngine.chatWithFriend(day8.state, 'cook', 2600);
  assert.equal(chatRes.ok, true);
  assert.equal(chatRes.state.player.friends.cook, 1);
  const chatTask = chatRes.state.player.quickTasks.find((t) => t.type === 'CHAT_FRIEND')!;
  assert.equal(chatTask.currentCount, 1);
  const claimedTask = GameEngine.claimQuickTask(chatRes.state, chatTask.id, 2700);
  assert.equal(claimedTask.ok, true);
});

test('Fantasy Exploration: 20 regions, 5+ locations + hidden, Day/Night, Companions, Village NPCs, and legacy save hydration', () => {
  assert.equal(COMPANIONS.length, 3);
  for (const reg of REGIONS) {
    assert.ok(reg.locations.length >= 6, `Expected >=6 locations in ${reg.id}`);
  }

  let state = createInitialSaveData(1000);
  state = { ...state, player: { ...state.player, heroLevel: 360, attack: 1100, defense: 750, hp: 500, money: 900_000, energy: 100 } };

  // Day/Night toggle increases target difficulty
  const qEasy = QUESTS.find((q) => q.id === 'quest_easy')!;
  const dayDiff = getQuestTargetDifficulty(qEasy, state.player);
  const nightState = GameEngine.toggleTimeOfDay(state, 2000).state;
  assert.equal(nightState.player.timeOfDay, 'NIGHT');
  assert.equal(getQuestTargetDifficulty(qEasy, nightState.player), dayDiff + 6);

  // Visit region location grants reputation & progress
  const locVisit = GameEngine.visitRegionLocation(nightState, 'reg_sky_isles', 'loc_si_shrine', () => 0.1, 2100);
  assert.equal(locVisit.ok, true);
  assert.equal(locVisit.state.player.regionReputation.reg_sky_isles, 15);
  assert.equal(locVisit.state.player.visitedLocations.loc_si_shrine, true);

  // Buy companion & equip
  const compBuy = GameEngine.buyCompanion(locVisit.state, 'comp_wolf_pup', 2200);
  assert.equal(compBuy.ok, true);
  assert.equal(compBuy.state.player.activeCompanionId, 'comp_wolf_pup');
  assert.equal(getHeroPower(compBuy.state.player), getHeroPower(locVisit.state.player) + 5);

  // Village Healer & Trainer
  const healed = GameEngine.useVillageHealer(compBuy.state, 2300);
  assert.equal(healed.ok, true);
  const trained = GameEngine.useVillageTrainer(healed.state, 'ATK', 2400);
  assert.equal(trained.ok, true);
  assert.equal(trained.state.player.attack, healed.state.player.attack + 2);

  // Legacy save hydration preserves progress without crashing & initializes v6 fields
  const legacyHydrated = hydrateSaveData({
    player: { day: 12, money: 99_000, heroLevel: 4 } as unknown as GameSaveData['player'],
  });
  assert.equal(legacyHydrated.player.day, 12);
  assert.equal(legacyHydrated.player.home.tier, null);
  assert.equal(legacyHydrated.player.businesses.length, 0);
  assert.equal(legacyHydrated.player.quickTasks.length, 3);
  assert.equal(legacyHydrated.player.careerRank, 1);
  assert.equal(legacyHydrated.player.quickBarSlots.length, 4);
  assert.equal(legacyHydrated.player.regionProgress.reg_tier_20, 0);
});

test('Level 1-1000 Scaling: 20 Tiers, XP curve, compact formatter, procedural gear/shop/set bonuses, and +6..+15 upgrades', () => {
  assert.equal(getXpToNextLevel(1), 60);
  assert.ok(getXpToNextLevel(1000) > 12_000_000);
  assert.equal(getHeroTier(1), 1);
  assert.equal(getHeroTier(51), 2);
  assert.equal(getHeroTier(1000), 20);
  assert.equal(getTierMeta(20).materialPrefix, 'Selestial');
  assert.equal(formatCompactNumber(1_250_000_000), '1.3B');

  // Procedural gear + tier set bonus + tier shop
  const wpnId = createProceduralGearId('weapon', 5, 'EPIC', 1);
  const armId = createProceduralGearId('armor', 5, 'RARE', 2);
  const accId = createProceduralGearId('accessory', 5, 'LEGENDARY', 3);
  const wpn = resolveItemById(wpnId);
  assert.ok(wpn);
  assert.equal(wpn!.tier, 5);
  assert.equal(wpn!.setId, 'tier_set_5');
  assert.equal(wpn!.sellValue, Math.round(wpn!.price * 0.5));

  const shopStock = getTierShopStock(210, 4);
  assert.ok(shopStock.some((i) => i.tier === 5));
  assert.ok(shopStock.some((i) => i.effectType === 'ENERGY_CRYSTAL'));

  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: {
      ...state.player,
      heroLevel: 210,
      money: 5_000_000_000,
      weaponId: wpnId,
      armorId: armId,
      accessoryId: accId,
      weaponUpgrade: 5,
    },
    inventory: [
      ...state.inventory,
      { itemId: wpnId, quantity: 1 },
      { itemId: armId, quantity: 1 },
      { itemId: accId, quantity: 1 },
      { itemId: 'mat_ancient_ore', quantity: 10 },
      { itemId: 'mat_rune_shard', quantity: 10 },
      { itemId: 'mat_shadow_dust', quantity: 10 },
    ],
  };

  const setBonus = getEquippedSetBonuses(state.player);
  assert.equal(setBonus.activeSets.length, 1);
  assert.equal(setBonus.activeSets[0]?.threePieceActive, true);
  assert.ok(setBonus.attack > 6);

  // +6..+15 upgrades have risk and succeed when rng * 100 >= failureRiskPct
  const spec5 = getGearUpgradeSpec(state.player, 'weapon');
  assert.equal(spec5?.failureRiskPct, 6);
  const upSuccess = GameEngine.upgradeGear(state, 'weapon', 2000, () => 0.99);
  assert.equal(upSuccess.ok, true);
  assert.equal(upSuccess.state.player.weaponUpgrade, 6);

  const upFail = GameEngine.upgradeGear(upSuccess.state, 'weapon', 3000, () => 0.01);
  assert.equal(upFail.ok, true);
  assert.equal(upFail.state.player.weaponUpgrade, 6);
});

test('Max Energy 500 Cap, Energy Crystals, Field Rest, Auto-Run Quest, Quick Bar, and Bulk Sell Commons', () => {
  let state = createInitialSaveData(1000);
  state = {
    ...state,
    player: {
      ...state.player,
      heroLevel: 500,
      attack: 1800,
      defense: 1200,
      hp: 3000,
      energy: 150,
      money: 50_000_000,
      mustRest: true,
    },
    inventory: [
      { itemId: 'crys_energy_1', quantity: 4 },
      { itemId: 'pot_tier_heal_5', quantity: 1 },
      { itemId: createProceduralGearId('weapon', 3, 'COMMON', 0), quantity: 2 },
      { itemId: 'mat_forest_herb', quantity: 3 },
    ],
  };

  const baseMax = getPlayerMaxEnergy(state.player);
  const absorb1 = GameEngine.useItem(state, 'crys_energy_1', 2000);
  assert.equal(absorb1.ok, true);
  assert.equal(getPlayerMaxEnergy(absorb1.state.player), baseMax + 2);

  // Field Rest clears mustRest up to 2x/day
  const rest1 = GameEngine.fieldRest(absorb1.state, 2500);
  assert.equal(rest1.ok, true);
  assert.equal(rest1.state.player.mustRest, false);
  assert.equal(rest1.state.player.dailyFieldRestUsed, 1);

  // Bulk sell commons sells COMMON gear but leaves materials/crystals/potions
  const moneyBeforeBulk = rest1.state.player.money;
  const bulk = GameEngine.bulkSellCommons(rest1.state, 3000);
  assert.equal(bulk.ok, true);
  assert.ok(bulk.state.player.money > moneyBeforeBulk);
  assert.equal(bulk.state.inventory.some((e) => e.itemId.startsWith('proc_weapon_t3_COMMON')), false);
  assert.equal(bulk.state.inventory.some((e) => e.itemId === 'mat_forest_herb'), true);

  // Auto-run daily quest & QuickBar slots
  const dailyQ = generateRegionDailyQuests(REGIONS[0]!, bulk.state.player.day, 0)[0]!;
  const autoRes = GameEngine.autoRunQuest(
    { ...bulk.state, player: { ...bulk.state.player, energy: 120 } },
    dailyQ.id,
    3,
    () => 0.4,
    4000
  );
  assert.equal(autoRes.ok, true);
  assert.equal(autoRes.autoRunSummary?.runs, 3);
  assert.equal(autoRes.autoRunSummary?.wins, 3);

  const qb = GameEngine.setQuickBarSlot(autoRes.state, 0, 'pot_tier_heal_5');
  assert.equal(qb.ok, true);
  assert.equal(qb.state.player.quickBarSlots[0], 'pot_tier_heal_5');
});

test('Career Rank, Charity, Home Luxury, Business Franchise 25M Cap, Debug Override, and Lv 1000 Rebirth', () => {
  let state = createInitialSaveData(1000);
  const debugged = GameEngine.applyDebugOverride(state, { heroLevel: 1000, money: 5_000_000_000, energy: 450 }, 2000);
  assert.equal(debugged.ok, true);
  assert.equal(debugged.state.player.heroLevel, 1000);
  assert.equal(debugged.state.player.money, 5_000_000_000);

  // Promote Career & Donate Charity
  const promoReady = {
    ...debugged.state,
    player: {
      ...debugged.state.player,
      day: 10,
      daysWorkedTotal: 4,
      skills: {
        fitness: { level: 3, xp: 0 },
        cooking: { level: 3, xp: 0 },
        crafting: { level: 3, xp: 0 },
        negotiation: { level: 3, xp: 0 },
      },
    },
  };
  const promo = GameEngine.promoteCareer(promoReady, 2500);
  assert.equal(promo.ok, true);
  assert.equal(promo.state.player.careerRank, 2);

  const charity = GameEngine.donateCharity(promo.state, 1_000_000, 3000);
  assert.equal(charity.ok, true);
  assert.equal(charity.state.player.charityDonatedTotal, 1_000_000);

  // Home Luxury & Business Franchise cap 25M/day
  const withHomeAndBiz = {
    ...charity.state,
    player: {
      ...charity.state.player,
      home: { ...charity.state.player.home, tier: 'manor' as const },
      businesses: [
        { id: 'caravan' as const, level: 5, customName: 'Karavan Kosmos', specialtyId: 'car_silk', hasManager: true },
      ],
    },
  };
  const lux = GameEngine.upgradeHomeLuxury(withHomeAndBiz, 3500);
  assert.equal(lux.ok, true);
  assert.equal(lux.state.player.homeLuxuryLevel, 1);

  const fran = GameEngine.upgradeBusinessFranchise(lux.state, 4000);
  assert.equal(fran.ok, true);
  assert.equal(fran.state.player.businessFranchiseLevel, 1);
  const cappedDay = GameEngine.advanceDay(
    { ...fran.state, player: { ...fran.state.player, businessFranchiseLevel: 40 } },
    () => 0.9,
    4500
  );
  assert.ok((cappedDay.state.player.lastDailyIncomeSummary?.netBusinessIncome ?? 0) <= 25_000_000);

  // Rebirth at Lv 1000 after Tier 20 boss cleared
  const readyForRebirth = {
    ...cappedDay.state,
    player: { ...cappedDay.state.player, lastBossClearedTier: 20 },
  };
  const rebirthed = GameEngine.performRebirth(readyForRebirth, 5000);
  assert.equal(rebirthed.ok, true);
  assert.equal(rebirthed.state.player.heroLevel, 1);
  assert.equal(rebirthed.state.player.rebirthCount, 1);
  assert.ok((rebirthed.state.player.rebirthTitle ?? '').length > 0);
});

test('Quick Recovery: free rest unlimited by default, full stats rejected, Auto-Rest works in Auto Run', () => {
  let state = createInitialSaveData(1000);
  const maxHp = getPlayerMaxHp(state.player);
  const maxEn = getPlayerMaxEnergy(state.player);

  // When both HP and Energy are full, recovery returns ok=false
  const alreadyFull = GameEngine.performRecovery(
    { ...state, player: { ...state.player, hp: maxHp, energy: maxEn, mustRest: false } },
    'REST',
    2000
  );
  assert.equal(alreadyFull.ok, false);

  // Field Rest can be used > 2 times when FREE_REST_DAILY_LIMIT is null (unlimited)
  let lowState = {
    ...state,
    player: { ...state.player, hp: 5, energy: 5, mustRest: true, dailyFieldRestUsed: 0 },
  };
  for (let i = 0; i < 4; i++) {
    const res = GameEngine.fieldRest(lowState, 3000 + i * 100);
    assert.equal(res.ok, true);
    assert.equal(res.state.player.mustRest, false);
    lowState = {
      ...res.state,
      player: { ...res.state.player, hp: Math.max(1, res.state.player.hp - 15), energy: Math.max(0, res.state.player.energy - 25) },
    };
  }
  assert.equal(lowState.player.dailyFieldRestUsed, 4);

  // Auto-Rest in Auto Run keeps runs going cleanly when HP/energy start low
  const toggled = GameEngine.setAutoRestConfig(state, true, 50);
  assert.equal(toggled.ok, true);
  assert.equal(toggled.state.player.autoRestEnabled, true);
  assert.equal(toggled.state.player.autoRestThresholdPct, 50);

  const lowForAutoRun = {
    ...toggled.state,
    player: { ...toggled.state.player, hp: 10, energy: 5, mustRest: true },
  };
  const autoRes = GameEngine.autoRunQuest(lowForAutoRun, 'quest_easy', 3, () => 0.4, 5000);
  assert.equal(autoRes.ok, true);
  assert.ok((autoRes.autoRunSummary?.restsUsed ?? 0) >= 1);
  assert.equal(autoRes.autoRunSummary?.runs, 3);
});

test('Export/Import Save: filename format, SHA-256 integrity, v1 migration, rolling 3 autosaves, reminder & self-test', () => {
  const ts = new Date(2026, 3, 5, 9, 7).getTime();
  assert.equal(formatSaveFilename(ts), 'dua-dunia-save-20260405-0907.json');

  const base = createInitialSaveData(1000);
  const rich: GameSaveData = {
    ...base,
    player: {
      ...base.player,
      day: 10,
      heroLevel: 250,
      money: 9_876_543_210,
      xp: 456_789_012,
      autoRestEnabled: true,
      autoRestThresholdPct: 35,
      quickBarSlots: ['pot_healing', 'pot_stamina', 'pot_fury', 'food_onigiri'],
      quickBarCollapsed: false,
    },
  };

  // Export & verify valid SHA-256 import + preview
  const exp = exportSaveToJson(rich, { muted: true, activeTab: 'FANTASY' }, ts);
  assert.equal(exp.filename, 'dua-dunia-save-20260405-0907.json');
  const parsed = validateAndParseImportJson(exp.json);
  assert.equal(parsed.ok, true);
  if (parsed.ok) {
    assert.equal(parsed.preview.heroLevel, 250);
    assert.equal(parsed.preview.tier, 5);
    assert.equal(parsed.preview.day, 10);
    assert.equal(parsed.preview.money, 9_876_543_210);
    const restored = payloadToGameSaveData(parsed.preview.payload);
    assert.equal(restored.player.money, 9_876_543_210);
    assert.equal(restored.player.autoRestEnabled, true);
    assert.equal(parsed.preview.payload.settings.muted, true);
  }

  // Tampered payload fails checksum
  const tampered = exp.json.replace('9876543210', '9876543211');
  assert.equal(validateAndParseImportJson(tampered).ok, false);

  // Newer schema rejected
  const futureEnv = { ...exp.envelope, schemaVersion: 999 };
  const futureRes = validateAndParseImportJson(JSON.stringify(futureEnv));
  assert.equal(futureRes.ok, false);

  // Older schema (v1) migrated smoothly to v2
  const v1Data = {
    player: { day: 3, heroLevel: 5, money: 50000 },
    inventory: [],
    logs: [],
    battleHistory: [],
    lastBattleReport: null,
  };
  const v1Env = {
    schemaVersion: 1,
    appVersion: '5.0.0',
    timestamp: ts,
    checksum: sha256Hex(canonicalJsonString(v1Data)),
    data: v1Data,
  };
  const v1Res = validateAndParseImportJson(JSON.stringify(v1Env));
  assert.equal(v1Res.ok, true);
  if (v1Res.ok) {
    assert.equal(v1Res.preview.migratedFromOldSchema, true);
    assert.equal(v1Res.preview.payload.player.autoRestThresholdPct, 35);
    assert.equal(v1Res.preview.payload.player.lastExportDay, 0);
  }

  // Rolling autosave keeps max 3
  let backups: ReturnType<typeof appendRollingAutosave> = [];
  for (const d of [5, 10, 15, 20]) {
    backups = appendRollingAutosave(backups, { ...rich, player: { ...rich.player, day: d } });
  }
  assert.equal(backups.length, 3);
  assert.deepEqual(
    backups.map((b) => b.day),
    [20, 15, 10]
  );

  // Backup reminder after 7 days since export
  assert.equal(isBackupReminderDue({ ...rich.player, day: 6, lastExportDay: 0 }), false);
  assert.equal(isBackupReminderDue({ ...rich.player, day: 7, lastExportDay: 0 }), true);
  assert.equal(isBackupReminderDue({ ...rich.player, day: 10, lastExportDay: 10 }), false);

  // Round-trip self-test
  const report = runExportImportSelfTest(rich, { muted: false, activeTab: 'REAL' });
  assert.equal(report.ok, true, report.details.join('\n'));
});

test('Romance & Relationship system: 12 adult characters, daily limits, gifts, dates, 5 chapters, confession, 5 partners max, mood, jealousy, decay, leave, & benefits', () => {
  // 1. Catalog verification: 12 adults (6 REAL, 6 FANTASY), mixed genders, 5 chapters each
  assert.equal(RELATIONSHIP_CHARACTERS.length, 12);
  assert.equal(RELATIONSHIP_CHARACTERS.filter((c) => c.world === 'REAL').length, 6);
  assert.equal(RELATIONSHIP_CHARACTERS.filter((c) => c.world === 'FANTASY').length, 6);
  for (const c of RELATIONSHIP_CHARACTERS) {
    assert.ok(c.age >= 18, `${c.id} must be adult 18+`);
    assert.equal(c.chapters.length, 5, `${c.id} must have 5 story chapters`);
  }

  let save = createInitialSaveData(5000);
  save = {
    ...save,
    player: { ...save.player, money: 5_000_000, energy: 100 },
    inventory: [
      { itemId: 'food_onigiri', quantity: 5 },
      { itemId: 'wpn_iron_sword', quantity: 2 },
      { itemId: 'pot_healing', quantity: 5 },
    ],
  };

  // 2. Chat once per day enforcement
  const chat1 = GameEngine.interactRelationshipChat(save, 'real_neighbor');
  assert.equal(chat1.ok, true);
  save = chat1.state;
  assert.ok(save.player.relationships.real_neighbor.affection > 0);
  const chatAgainSameDay = GameEngine.interactRelationshipChat(save, 'real_neighbor');
  assert.equal(chatAgainSameDay.ok, false);

  // 3. Disliked gift politely refused without consuming item
  save = GameEngine.advanceDay(save).state;
  const qtySwordBefore = save.inventory.find((i) => i.itemId === 'wpn_iron_sword')?.quantity ?? 0;
  const dislikedGift = GameEngine.giveRelationshipGift(save, 'real_neighbor', 'wpn_iron_sword');
  assert.equal(dislikedGift.ok, true);
  save = dislikedGift.state;
  assert.equal(save.inventory.find((i) => i.itemId === 'wpn_iron_sword')?.quantity ?? 0, qtySwordBefore);

  // 4. Liked gift raises affection & mood cleanly
  save = GameEngine.advanceDay(save).state;
  const affBeforeGift = save.player.relationships.real_neighbor.affection;
  const likedGift = GameEngine.giveRelationshipGift(save, 'real_neighbor', 'food_onigiri');
  assert.equal(likedGift.ok, true);
  save = likedGift.state;
  assert.ok(save.player.relationships.real_neighbor.affection > affBeforeGift);
  assert.equal(save.player.relationships.real_neighbor.mood, 'HAPPY');

  // 5. Date activities + daily limit (max 2/day)
  const d1 = GameEngine.goOnRelationshipDate(save, 'real_neighbor', 'picnic');
  assert.equal(d1.ok, true);
  save = d1.state;
  const dSameChar = GameEngine.goOnRelationshipDate(save, 'real_neighbor', 'shopping');
  assert.equal(dSameChar.ok, false);
  const d2 = GameEngine.goOnRelationshipDate(save, 'fan_healer', 'festival');
  assert.equal(d2.ok, true);
  save = d2.state;
  const d3Limit = GameEngine.goOnRelationshipDate(save, 'fan_knight', 'training');
  assert.equal(d3Limit.ok, false);

  // 6. Confession decline at low Close (40..54), then accept at >= 55
  save.player.relationships.real_barista.affection = 45;
  save.player.relationships.real_barista.mood = 'NEUTRAL';
  const confDecline = GameEngine.proposeConfession(save, 'real_barista');
  assert.equal(confDecline.ok, true);
  save = confDecline.state;
  assert.equal(save.player.relationships.real_barista.isPartner, false);
  assert.equal(save.player.lastRelationshipScene?.kind, 'CONFESSION_DECLINE');

  save.player.relationships.real_barista.affection = 60;
  save.player.relationships.real_barista.mood = 'HAPPY';
  const confAccept = GameEngine.proposeConfession(save, 'real_barista');
  assert.equal(confAccept.ok, true);
  save = confAccept.state;
  assert.equal(save.player.relationships.real_barista.isPartner, true);
  assert.equal(getRelationshipStage(save.player.relationships.real_barista.affection, true), 'PARTNER');

  // 7. Max 5 partners enforcement
  const partnerCandidates = ['real_neighbor', 'real_coworker', 'real_librarian', 'fan_knight', 'fan_mage'];
  for (const cid of partnerCandidates.slice(0, 4)) {
    save.player.relationships[cid].affection = 70;
    save.player.relationships[cid].mood = 'HAPPY';
    const res = GameEngine.proposeConfession(save, cid);
    assert.equal(res.ok, true);
    save = res.state;
  }
  assert.equal(getRelationshipBenefits(save.player).partnerCount, RelationshipConfig.MAX_PARTNERS);
  // 6th partner attempt fails politely
  save.player.relationships.fan_mage.affection = 80;
  save.player.relationships.fan_mage.mood = 'HAPPY';
  const sixthConfess = GameEngine.proposeConfession(save, 'fan_mage');
  assert.equal(sixthConfess.ok, false);

  // 8. Capped tier-scaled benefits & Knight defense + Healer HP + Merchant sell
  save = GameEngine.applyDebugOverride(save, { heroLevel: 500, money: 50_000_000 }).state;
  const relBen = getRelationshipBenefits(save.player);
  assert.ok(relBen.hpRecoveryBonusPct > 0 && relBen.hpRecoveryBonusPct <= RelationshipConfig.HEALER_HP_RECOVERY_PCT_CAP);
  assert.ok(relBen.sellPriceBonusPct > 0 && relBen.sellPriceBonusPct <= RelationshipConfig.MERCHANT_SELL_PCT_CAP);
  assert.ok(relBen.defenseBonus > 0 && relBen.defenseBonus <= RelationshipConfig.KNIGHT_DEFENSE_CAP);
  assert.ok(relBen.xpBonusPct > 0 && relBen.xpBonusPct <= RelationshipConfig.MAGE_XP_PCT_CAP);

  // 9. Home living & Business help integration
  save = GameEngine.buyHome(save, 'cottage').state;
  const homeToggle = GameEngine.togglePartnerHomeLiving(save, 'real_neighbor');
  assert.equal(homeToggle.ok, true);
  save = homeToggle.state;
  assert.equal(getRelationshipBenefits(save.player).homeLivingCount, 1);

  save = GameEngine.buildBusiness(save, 'tavern').state;
  const bizAssign = GameEngine.assignPartnerBusiness(save, 'real_coworker', 'tavern');
  assert.equal(bizAssign.ok, true);
  save = bizAssign.state;
  const tavernObj = save.player.businesses.find((b) => b.id === 'tavern')!;
  const noBonusFin = getBusinessDailyFinance(tavernObj, 0, 0);
  const withBonusFin = getBusinessDailyFinance(tavernObj, 0, getRelationshipBenefits(save.player).businessBonusByBizId.tavern ?? 0);
  assert.ok(withBonusFin.gross > noBonusFin.gross);

  // 10. 5-chapter personal quest progression
  save = GameEngine.advanceDay(save).state;
  const q1 = GameEngine.helpRelationshipQuest(save, 'real_neighbor');
  assert.equal(q1.ok, true);
  save = q1.state;
  assert.equal(save.player.relationships.real_neighbor.chapterUnlocked, 1);

  // 11. Jealousy conflict trigger on attention gap & resolution
  save.player.pendingRelationshipConflict = null;
  save.player.relationships.real_barista.lastAttentionDay = 1;
  save.player.relationships.real_neighbor.lastAttentionDay = save.player.day;
  save = GameEngine.advanceDay(save, () => 0.99).state;
  assert.ok(save.player.pendingRelationshipConflict !== null);
  const resolvedConflict = GameEngine.resolveRelationshipConflict(save, 'TALK');
  assert.equal(resolvedConflict.ok, true);
  save = resolvedConflict.state;
  assert.equal(save.player.pendingRelationshipConflict, null);

  // 12. 7-day neglect decay & 14-day low affection departure + staying single valid
  const affTrackChar = 'fan_tavern';
  save.player.day = 15;
  save.player.relationships[affTrackChar].affection = 30;
  save.player.relationships[affTrackChar].lastAttentionDay = 5;
  const afterDecay = GameEngine.advanceDay(save, () => 0.99).state;
  assert.equal(
    afterDecay.player.relationships[affTrackChar].affection,
    30 - RelationshipConfig.DECAY_PER_DAY
  );

  save.player.relationships.fan_knight.affection = 10;
  save.player.relationships.fan_knight.lowAffectionDays = RelationshipConfig.LEAVE_CONSECUTIVE_DAYS - 1;
  save = GameEngine.advanceDay(save, () => 0.99).state;
  assert.equal(save.player.relationships.fan_knight.isPartner, false);

  // Breakup remaining partners leaves player safely Single
  for (const p of Object.values(save.player.relationships).filter((r) => r.isPartner)) {
    save = GameEngine.breakUpRelationship(save, p.characterId).state;
  }
  assert.equal(getRelationshipBenefits(save.player).partnerCount, 0);
});

test('Career Rank 1-50 Fix: skill cap <= real max (60), Rank 29->30 unblocked, high-rank requirements, validation, and debug override', () => {
  const realMaxSkillSum = getMaxTotalSkillLevel();
  assert.equal(realMaxSkillSum, SKILLS.reduce((s, sk) => s + sk.maxLevel, 0));
  assert.equal(realMaxSkillSum, 60);

  // All ranks 1..50 must never require more than reachable max skills, reaching cap only at Rank 49->50
  for (let r = 1; r <= ScaleConfig.MAX_CAREER_RANK; r++) {
    const meta = getCareerRankMeta(r, realMaxSkillSum);
    assert.ok(
      meta.skillSumNeededForNext <= realMaxSkillSum,
      `Rank ${r} skillSumNeededForNext=${meta.skillSumNeededForNext} must <= ${realMaxSkillSum}`
    );
    if (r < ScaleConfig.MAX_CAREER_RANK - 1) {
      assert.ok(
        meta.skillSumNeededForNext < realMaxSkillSum,
        `Rank ${r} must not hit cap ${realMaxSkillSum} before Rank 50 promotion`
      );
    }
    assert.ok(meta.minHeroTierForNext <= ScaleConfig.MAX_TIER);
  }
  assert.equal(getCareerRankMeta(ScaleConfig.MAX_CAREER_RANK - 1, realMaxSkillSum).skillSumNeededForNext, realMaxSkillSum);

  // Progression validation passes on real config and catches impossible thresholds
  const cleanReport = validateProgressionRequirements();
  assert.equal(cleanReport.valid, true);
  assert.equal(cleanReport.warnings.length, 0);

  const origWarn = console.warn;
  const capturedWarns: string[] = [];
  console.warn = (...args: unknown[]) => {
    capturedWarns.push(args.map(String).join(' '));
  };
  try {
    const badReport = validateProgressionRequirements({
      maxTotalSkillLevel: 60,
      careerRanks: [
        {
          rank: 29,
          daysNeededForNext: 58,
          skillSumNeededForNext: 62,
          minHeroTierForNext: 25,
          minTotalMoneyEarnedForNext: 0,
          minDaysPlayedForNext: 0,
        },
      ],
      goals: [
        {
          id: 'goal_impossible',
          title: 'Impossible Goal',
          description: 'Lv 9999',
          type: 'HERO_LEVEL',
          target: 9999,
          reward: { label: 'None' },
        },
      ],
    });
    assert.equal(badReport.valid, false);
    assert.ok(badReport.warnings.length >= 3);
    assert.ok(capturedWarns.length >= 3);
  } finally {
    console.warn = origWarn;
  }

  // Existing save stuck at Rank 29 can immediately promote to Rank 30 when meeting corrected requirements
  let stuckSave = hydrateSaveData({
    player: {
      careerRank: 29,
      heroLevel: 200, // Tier 4
      daysWorkedTotal: 60,
      totalMoneyEarned: 3_000_000,
      day: 40,
      skills: {
        fitness: { level: 15, xp: 0 },
        cooking: { level: 15, xp: 0 },
        crafting: { level: 15, xp: 0 },
        negotiation: { level: 15, xp: 0 },
      },
    } as unknown as GameSaveData['player'],
  });

  // Check high-rank non-skill requirement blocks if totalMoneyEarned is too low
  const blockedByMoney = GameEngine.promoteCareer(
    { ...stuckSave, player: { ...stuckSave.player, totalMoneyEarned: 100_000 } },
    3000
  );
  assert.equal(blockedByMoney.ok, false);

  // Check high-rank hero Tier blocks if Tier too low
  const blockedByTier = GameEngine.promoteCareer(
    { ...stuckSave, player: { ...stuckSave.player, heroLevel: 1 } },
    3100
  );
  assert.equal(blockedByTier.ok, false);

  // Check Rank 29 -> 30 promotion succeeds when met
  const promoted30 = GameEngine.promoteCareer(stuckSave, 3200);
  assert.equal(promoted30.ok, true);
  assert.equal(promoted30.state.player.careerRank, 30);

  // Debug override sets careerRank properly
  const dbgRank = GameEngine.applyDebugOverride(promoted30.state, { careerRank: 49, heroLevel: 750, money: 50_000_000 }, 3500);
  assert.equal(dbgRank.ok, true);
  assert.equal(dbgRank.state.player.careerRank, 49);

  // Rank 49 -> 50 promotion works with max skills (60/60) and high-rank metrics
  const rank50Res = GameEngine.promoteCareer(
    {
      ...dbgRank.state,
      player: {
        ...dbgRank.state.player,
        daysWorkedTotal: 100,
        day: 80,
        totalMoneyEarned: 60_000_000,
      },
    },
    3600
  );
  assert.equal(rank50Res.ok, true);
  assert.equal(rank50Res.state.player.careerRank, 50);
});





