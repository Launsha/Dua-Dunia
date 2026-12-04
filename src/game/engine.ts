import {
  BESTIARY_MILESTONES,
  BUSINESS_CATALOG,
  BUSINESS_EVENTS,
  COMPANIONS,
  ENEMY_FLAVOR_TEXT,
  ENEMY_LABELS,
  FRIENDS,
  GameConfig,
  GOALS,
  HOME_FURNITURE,
  HOME_ROOMS,
  HOME_TIERS,
  INITIAL_BESTIARY,
  INITIAL_PLAYER,
  INITIAL_REGION_BOSS_CLEARED,
  INITIAL_REGION_PROGRESS,
  INITIAL_REGION_REPUTATION,
  INITIAL_SKILLS,
  ITEM_MAP,
  ITEMS,
  JOBS,
  QUESTS,
  QUEST_MAP,
  RANDOM_EVENT_MAP,
  RANDOM_EVENTS,
  REAL_ACTIVITIES,
  RECOVERY_ACTIONS,
  REGION_MAP,
  REGIONS,
  SKILLS,
  WALL_THEMES,
  WORKSHOP_RECIPES,
  getMaxTotalSkillLevel,
  validateProgressionRequirements,
} from './config';
import {
  generateQuickTasks,
  getActiveCompanion,
  getBusinessDailyFinance,
  getBusinessDef,
  getBusinessFranchiseCost,
  getBusinessUpgradeCost,
  getEffectiveBankInterestCap,
  getEquippedSetBonuses,
  getHomeBonuses,
  getHomeComfortScore,
  getHomeLuxuryCost,
  getHomeTierDef,
  getInventoryCapacity,
  getOwnedBusinessPerks,
  getQuestAccessStatus,
  getRoomUpgradeCost,
  getSkillMilestoneBonuses,
  getTrainerBoostCost,
  getVillageMerchantStock,
  getWeatherMeta,
  resolveItemById,
} from './fantasyLife';
import {
  ENERGY_CRYSTAL_ITEMS,
  ScaleConfig,
  TIER_METAS,
  createProceduralGearId,
  formatCompactNumber,
  formatCompactRupiahScaled,
  formatRupiahScaled,
  generateRegionDailyQuests,
  getCareerRankMeta,
  getCrystalActivationCost,
  getCrystalMaxEnergyGain,
  getEconomyScaleMultiplier,
  getEnergyConsumableDailySurchargeFactor,
  getEnergyCrystalItem,
  getEnergyCrystalPrice,
  getHeroBaseAttackAtLevel,
  getHeroBaseDefenseAtLevel,
  getHeroBaseMaxHpAtLevel,
  getHeroTier,
  getMaxEnergyBreakdown,
  getScaledXpToNextLevel,
  getTierMeta,
  getTierShopStock,
  resolveDynamicItem,
  resolveDynamicQuest,
  RelationshipConfig,
} from './scaling';
import {
  DATE_ACTIVITIES,
  DATE_ACTIVITY_MAP,
  RELATIONSHIP_CHARACTERS,
  RELATIONSHIP_CHARACTER_MAP,
  createDefaultRelationshipProgress,
  getActivePartnerProgressList,
  getHomeMaxPartnerSlots,
  getMoodLabel,
  getRelationshipBenefits,
  getRelationshipStage,
  getRelationshipStageLabel,
  hydrateRelationshipsMap,
} from './relationshipData';
import type {
  ActionResult,
  AutoRunOptions,
  BattleReport,
  BusinessId,
  DailyBountyState,
  DailyIncomeSummary,
  DateActivityDefinition,
  EnemyType,
  EquipSlot,
  ExploreOutcome,
  GameLog,
  GameSaveData,
  GoalDefinition,
  HomeTierId,
  InventoryEntry,
  Item,
  PlayerState,
  QuestDefinition,
  RandomEventDefinition,
  RandomEventEffect,
  RelationshipChapterDefinition,
  RelationshipConflictChoice,
  RelationshipConflictState,
  RelationshipProgressState,
  RelationshipSceneCard,
  RoomId,
  SkillId,
  WallThemeId,
  WeatherType,
  WorldType,
} from './types';

export {
  ENERGY_CRYSTAL_ITEMS,
  ScaleConfig,
  TIER_METAS,
  createProceduralGearId,
  formatCompactNumber,
  generateQuickTasks,
  generateRegionDailyQuests,
  getActiveCompanion,
  getBusinessDailyFinance,
  getBusinessDef,
  getBusinessFranchiseCost,
  getBusinessUpgradeCost,
  getCareerRankMeta,
  getCrystalActivationCost,
  getCrystalMaxEnergyGain,
  getEconomyScaleMultiplier,
  getEffectiveBankInterestCap,
  getEnergyConsumableDailySurchargeFactor,
  getEnergyCrystalItem,
  getEnergyCrystalPrice,
  getEquippedSetBonuses,
  getHeroBaseAttackAtLevel,
  getHeroBaseDefenseAtLevel,
  getHeroBaseMaxHpAtLevel,
  getHeroTier,
  getHomeBonuses,
  getHomeComfortScore,
  getHomeLuxuryCost,
  getHomeTierDef,
  getInventoryCapacity,
  getMaxEnergyBreakdown,
  getOwnedBusinessPerks,
  getQuestAccessStatus,
  getRoomUpgradeCost,
  getScaledXpToNextLevel,
  getSkillMilestoneBonuses,
  getTierMeta,
  getTierShopStock,
  getTrainerBoostCost,
  getVillageMerchantStock,
  getWeatherMeta,
  resolveDynamicItem,
  resolveDynamicQuest,
  resolveItemById,
  DATE_ACTIVITIES,
  DATE_ACTIVITY_MAP,
  RELATIONSHIP_CHARACTERS,
  RELATIONSHIP_CHARACTER_MAP,
  RelationshipConfig,
  getHomeMaxPartnerSlots,
  getMoodLabel,
  getRelationshipBenefits,
  getRelationshipStage,
  getRelationshipStageLabel,
  getMaxTotalSkillLevel,
  validateProgressionRequirements,
};

export type RandomFn = () => number;

export interface MarketDeal {
  item: Item;
  discountPct: number;
  discountedPrice: number;
}

export interface OnlinePriceInfo {
  unitPrice: number;
  multiplier: number;
  trend: 'UP' | 'DOWN' | 'NORMAL';
  negotiationBonusPct: number;
}

export interface GearUpgradeSpec {
  slot: 'weapon' | 'armor';
  currentTier: number;
  nextTier: number;
  maxTier: number;
  moneyCost: number;
  energyCost: number;
  failureRiskPct: number;
  ingredients: Array<{ itemId: string; quantity: number }>;
  powerGain: number;
}

export function formatRupiah(amount: number): string {
  return formatRupiahScaled(amount);
}

export function formatCompactRupiah(amount: number): string {
  return formatCompactRupiahScaled(amount);
}

export function resolveQuestById(questId: string, player: PlayerState): QuestDefinition | null {
  return QUEST_MAP[questId] ?? resolveDynamicQuest(questId, REGIONS, player.day, player.rebirthCount ?? 0);
}

export function getPlayerMaxEnergy(player: PlayerState): number {
  const home = getHomeBonuses(player);
  const bedroomLv = player.home?.rooms?.bedroom ?? 0;
  return getMaxEnergyBreakdown(player, bedroomLv, home.comfortBonusPct, home.active).total;
}

export function getSkillXpToNextLevel(level: number): number {
  return GameConfig.SKILL_BASE_XP + Math.max(0, level - 1) * GameConfig.SKILL_XP_STEP;
}

export function getSkillLevel(player: PlayerState, skillId: SkillId): number {
  return player.skills?.[skillId]?.level ?? 1;
}

export function getBestiaryBonuses(player: PlayerState): {
  attackBonus: number;
  defenseBonus: number;
  maxHpBonus: number;
  winPctBonus: number;
} {
  const unlocked = player.bestiaryMilestones ?? {};
  let attackBonus = 0;
  let defenseBonus = 0;
  let maxHpBonus = 0;
  let winPctBonus = 0;
  for (const milestone of BESTIARY_MILESTONES) {
    if (unlocked[milestone.id]) {
      attackBonus += milestone.attackBonus;
      defenseBonus += milestone.defenseBonus;
      maxHpBonus += milestone.maxHpBonus;
      winPctBonus += milestone.winPctBonus;
    }
  }
  return { attackBonus, defenseBonus, maxHpBonus, winPctBonus };
}

export function getEquippedWeapon(player: PlayerState): Item | null {
  return player.weaponId ? resolveItemById(player.weaponId) : null;
}

export function getEquippedArmor(player: PlayerState): Item | null {
  return player.armorId ? resolveItemById(player.armorId) : null;
}

export function getEquippedAccessory(player: PlayerState): Item | null {
  return player.accessoryId ? resolveItemById(player.accessoryId) : null;
}

export function getAccessoryLuckBonus(player: PlayerState): number {
  const acc = getEquippedAccessory(player);
  return acc?.effectType === 'ACC_LUCK' ? acc.effectValue ?? acc.power : 0;
}

export function getAccessoryMaxHpBonus(player: PlayerState): number {
  const acc = getEquippedAccessory(player);
  return acc?.effectType === 'ACC_MAX_HP' ? acc.effectValue ?? acc.power : 0;
}

export function getAccessoryLootBonus(player: PlayerState): number {
  const acc = getEquippedAccessory(player);
  return acc?.effectType === 'ACC_LOOT' ? acc.effectValue ?? acc.power : 0;
}

export function getGearUpgradePowerPerTier(craftingLevel: number): number {
  const extraLv15 = craftingLevel >= 15 ? 4 : 0;
  return GameConfig.GEAR_UPGRADE_BASE_POWER + Math.floor(Math.max(0, craftingLevel - 1) / 3) + extraLv15;
}

export function getMealFocusWinBonusPct(cookingLevel: number): number {
  return Math.min(15, 5 + Math.floor(((Math.max(1, cookingLevel) - 1) * 10) / 14));
}

export function getMealVitalityHpBuff(cookingLevel: number): number {
  return 15 + Math.max(0, cookingLevel - 1) * 3;
}

export function getNegotiationBonusPct(player: PlayerState): number {
  const level = getSkillLevel(player, 'negotiation');
  const extraLv15 = getSkillMilestoneBonuses(player).negotiationExtraSellPct;
  return Math.round((level - 1) * GameConfig.NEGOTIATION_BONUS_PER_LEVEL * 100) + extraLv15;
}

export function getMaxHp(heroLevel: number, accessoryHpBonus: number = 0, rebirthCount: number = 0): number {
  return getHeroBaseMaxHpAtLevel(heroLevel, rebirthCount) + accessoryHpBonus;
}

export function getPlayerMaxHp(player: PlayerState): number {
  const fitnessBonus = Math.max(0, getSkillLevel(player, 'fitness') - 1) * GameConfig.FITNESS_HP_PER_LEVEL;
  const skillPerkHp = getSkillMilestoneBonuses(player).fitnessHpBonus;
  const bestiaryBonus = getBestiaryBonuses(player).maxHpBonus;
  const setHpBonus = getEquippedSetBonuses(player).maxHp;
  return (
    getMaxHp(player.heroLevel, getAccessoryMaxHpBonus(player), player.rebirthCount ?? 0) +
    fitnessBonus +
    skillPerkHp +
    bestiaryBonus +
    setHpBonus
  );
}

export function getXpToNextLevel(heroLevel: number): number {
  return getScaledXpToNextLevel(heroLevel);
}

export function getHeroPower(player: PlayerState): number {
  const craftingLv = getSkillLevel(player, 'crafting');
  const powerPerTier = getGearUpgradePowerPerTier(craftingLv);
  const weaponPower =
    (getEquippedWeapon(player)?.power ?? 0) +
    (player.weaponId ? (player.weaponUpgrade ?? 0) * powerPerTier : 0);
  const armorPower =
    (getEquippedArmor(player)?.power ?? 0) +
    (player.armorId ? (player.armorUpgrade ?? 0) * powerPerTier : 0);
  const bestiary = getBestiaryBonuses(player);
  const setBonuses = getEquippedSetBonuses(player);
  const companion = getActiveCompanion(player);
  const skillDef = getSkillMilestoneBonuses(player).fitnessDefBonus;
  const tonicBonus = player.strengthTonicBonus ?? 0;
  const partnerDef = getRelationshipBenefits(player).defenseBonus;
  return (
    player.attack +
    player.defense +
    weaponPower +
    armorPower +
    bestiary.attackBonus +
    bestiary.defenseBonus +
    setBonuses.attack +
    setBonuses.defense +
    (companion?.attackBonus ?? 0) +
    skillDef +
    tonicBonus +
    partnerDef
  );
}

export function getAvailableBossTier(player: PlayerState): number {
  const tier = Math.floor(player.heroLevel / 5);
  return tier > player.lastBossClearedTier ? tier : 0;
}

export function getQuestTargetDifficulty(quest: QuestDefinition, player: PlayerState): number {
  const nightDelta = player.timeOfDay === 'NIGHT' ? 6 : 0;
  if (quest.difficulty !== 'BOSS') {
    return quest.baseDifficulty + nightDelta;
  }
  const tier = quest.bossTier ?? Math.max(1, getAvailableBossTier(player) || Math.floor(player.heroLevel / 5) || 1);
  return quest.baseDifficulty + tier * GameConfig.BOSS_DIFFICULTY_PER_TIER + nightDelta;
}

export function getQuestSuggestedMinPower(quest: QuestDefinition, player: PlayerState): number {
  const target = getQuestTargetDifficulty(quest, player);
  const baseHeroPower = GameConfig.INITIAL_ATTACK + GameConfig.INITIAL_DEFENSE;
  return Math.max(baseHeroPower, target - GameConfig.SUGGESTED_MIN_POWER_OFFSET);
}

export function calculateWinChance(
  heroPower: number,
  questDifficulty: number,
  hasPotionBonus: boolean = false,
  accessoryLuckPct: number = 0,
  extraWinBonusPct: number = 0
): number {
  const potionBonus = hasPotionBonus ? GameConfig.POTION_WIN_CHANCE_BONUS : 0;
  const luckBonus = (accessoryLuckPct + extraWinBonusPct) / 100;
  const raw =
    GameConfig.BASE_WIN_CHANCE +
    (heroPower - questDifficulty) * GameConfig.POWER_DIFF_WEIGHT +
    potionBonus +
    luckBonus;
  return Math.max(GameConfig.MIN_WIN_CHANCE, Math.min(GameConfig.MAX_WIN_CHANCE, raw));
}

export function getPlayerQuestExtraWinBonusPct(player: PlayerState): number {
  const mealWinBonus = player.mealWinBonusPct ?? 0;
  const bestiaryWinBonus = getBestiaryBonuses(player).winPctBonus;
  const setWinBonus = getEquippedSetBonuses(player).winPct;
  const companionWinBonus = getActiveCompanion(player)?.winPctBonus ?? 0;
  const homeComfortBonus = getHomeBonuses(player).comfortBonusPct;
  const weatherWinBonus = getWeatherMeta(player.weather ?? 'CLEAR').winPctBonus;
  const luckyCharmBonus = player.luckyCharmActive ? 15 : 0;
  return (
    mealWinBonus +
    bestiaryWinBonus +
    setWinBonus +
    companionWinBonus +
    homeComfortBonus +
    weatherWinBonus +
    luckyCharmBonus
  );
}

export function getItemEquipSlot(item: Item): EquipSlot | null {
  if (item.equipSlot) return item.equipSlot;
  if (item.type === 'weapon' || item.type === 'armor' || item.type === 'accessory') {
    return item.type;
  }
  return null;
}

export function isUsableItem(item: Item): boolean {
  return (
    item.type === 'potion' ||
    item.type === 'scroll' ||
    item.type === 'food' ||
    item.effectType === 'ENERGY_CRYSTAL'
  );
}

export function getGearUpgradeSpec(player: PlayerState, slot: 'weapon' | 'armor'): GearUpgradeSpec | null {
  const currentTier = slot === 'weapon' ? (player.weaponUpgrade ?? 0) : (player.armorUpgrade ?? 0);
  const maxTier = GameConfig.MAX_GEAR_UPGRADE_EXPANDED;
  if (currentTier >= maxTier) return null;
  const nextTier = currentTier + 1;
  const craftingLv = getSkillLevel(player, 'crafting');
  const heroTier = getHeroTier(player.heroLevel);

  const ingredients: Array<{ itemId: string; quantity: number }> =
    slot === 'weapon'
      ? [{ itemId: 'mat_ancient_ore', quantity: nextTier >= 3 ? Math.min(5, Math.ceil(nextTier / 2)) : 1 }]
      : [{ itemId: 'mat_beast_hide', quantity: nextTier >= 3 ? Math.min(5, Math.ceil(nextTier / 2)) : 1 }];

  if (nextTier >= 3) {
    ingredients.push({ itemId: 'mat_rune_shard', quantity: nextTier >= 8 ? 2 : 1 });
  }
  if (nextTier >= 4) {
    ingredients.push({ itemId: 'mat_shadow_dust', quantity: nextTier >= 10 ? 2 : 1 });
  }
  if (nextTier >= 11 && heroTier >= 9) {
    ingredients.push({ itemId: `mat_tier_${Math.min(20, heroTier)}`, quantity: 1 });
  }

  const baseMoneyCost =
    nextTier <= 5
      ? nextTier * 20_000
      : Math.round((20_000 * nextTier * Math.pow(1.45, nextTier - 5)) / 500) * 500;
  const craftDiscount = getSkillMilestoneBonuses(player).craftingCostDiscountPct;
  const smithDiscount = (player.friends?.smith ?? 0) >= GameConfig.FRIEND_PERK_LEVEL ? 15 : 0;
  const bizDiscount = getOwnedBusinessPerks(player).gearUpgradeDiscountPct;
  const totalDiscountPct = Math.min(50, craftDiscount + smithDiscount + bizDiscount);
  const finalMoneyCost = Math.max(4_000, Math.round((baseMoneyCost * (100 - totalDiscountPct)) / 100 / 500) * 500);
  const failureRiskPct = nextTier <= 5 ? 0 : Math.min(60, (nextTier - 5) * 6);
  const tierPowerBoost = nextTier >= 6 ? (nextTier - 5) * Math.max(2, heroTier) : 0;

  return {
    slot,
    currentTier,
    nextTier,
    maxTier,
    moneyCost: finalMoneyCost,
    energyCost: 12 + nextTier * 2,
    failureRiskPct,
    ingredients,
    powerGain: getGearUpgradePowerPerTier(craftingLv) + tierPowerBoost,
  };
}

function deterministicHash(input: string): number {
  let h = 2166136261;
  for (let i = 0; i < input.length; i++) {
    h ^= input.charCodeAt(i);
    h = Math.imul(h, 16777619);
  }
  return Math.abs(h);
}

export function getDailyMarketDeals(day: number): MarketDeal[] {
  const catalog = ITEMS.filter((item) => item.price > 0);
  if (catalog.length === 0) return [];
  const discounts = [20, 25, 30];
  const chosen: MarketDeal[] = [];
  const usedIds = new Set<string>();
  let offset = 0;
  while (chosen.length < 3 && offset < catalog.length * 2) {
    const idx = deterministicHash(`market_${day}_${offset}`) % catalog.length;
    const item = catalog[idx];
    offset += 1;
    if (!item || usedIds.has(item.id)) continue;
    usedIds.add(item.id);
    const discountPct = discounts[chosen.length % discounts.length] ?? 20;
    const discountedPrice = Math.max(1_000, Math.round((item.price * (100 - discountPct)) / 100 / 500) * 500);
    chosen.push({ item, discountPct, discountedPrice });
  }
  return chosen;
}

export function getEffectiveMarketDealPrice(deal: MarketDeal, player: PlayerState): number {
  const negExtra = getSkillMilestoneBonuses(player).negotiationMarketExtraDiscountPct;
  const merchantFriendExtra = (player.friends?.merchant ?? 0) >= GameConfig.FRIEND_PERK_LEVEL ? 10 : 0;
  const extraPct = Math.min(25, negExtra + merchantFriendExtra);
  if (extraPct <= 0) return deal.discountedPrice;
  return Math.max(1_000, Math.round((deal.discountedPrice * (100 - extraPct)) / 100 / 500) * 500);
}

export function getOnlinePriceInfo(item: Item, player: PlayerState): OnlinePriceInfo {
  const hash = deterministicHash(`online_${player.day}_${item.id}`);
  const step = hash % 14;
  const multiplier = Number((0.8 + step * 0.05).toFixed(2));
  const negotiationBonusPct = getNegotiationBonusPct(player);
  const caravanBonusPct = getOwnedBusinessPerks(player).lootSellBonusPct;
  const partnerMerchantPct = getRelationshipBenefits(player).sellPriceBonusPct;
  const negotiationMult = 1 + (negotiationBonusPct + caravanBonusPct + partnerMerchantPct) / 100;
  const rawPrice = item.sellValue * multiplier * negotiationMult;
  const unitPrice = Math.max(500, Math.round(rawPrice / 500) * 500);
  const trend: 'UP' | 'DOWN' | 'NORMAL' =
    multiplier >= 1.15 ? 'UP' : multiplier <= 0.9 ? 'DOWN' : 'NORMAL';
  return { unitPrice, multiplier, trend, negotiationBonusPct };
}

export function getEffectiveLootSellValue(item: Item, player: PlayerState): number {
  const partnerMerchantPct = getRelationshipBenefits(player).sellPriceBonusPct;
  if (item.type === 'loot' || item.type === 'material') {
    const caravanBonusPct = getOwnedBusinessPerks(player).lootSellBonusPct;
    const negotiationMult = 1 + (getNegotiationBonusPct(player) + caravanBonusPct + partnerMerchantPct) / 100;
    return Math.max(500, Math.round((item.sellValue * negotiationMult) / 500) * 500);
  }
  if (partnerMerchantPct > 0 && item.sellValue > 0) {
    return Math.max(500, Math.round((item.sellValue * (1 + partnerMerchantPct / 100)) / 500) * 500);
  }
  return item.sellValue;
}

export function generateDailyBounties(day: number): DailyBountyState[] {
  const enemies: EnemyType[] = ['GOBLIN', 'BEAST', 'UNDEAD', 'GOLEM', 'DRAGON'];
  const poolIndex = (day - 1) % 3;
  const primaryEnemy = enemies[(day - 1) % enemies.length] ?? 'GOBLIN';
  const secondaryEnemy = enemies[(day + 1) % enemies.length] ?? 'BEAST';
  const enemyTarget = poolIndex === 2 ? secondaryEnemy : primaryEnemy;

  return [
    {
      id: `bounty_${day}_slay`,
      title: `Buruan Guild: ${ENEMY_LABELS[enemyTarget]}`,
      description: `Kalahkan 2 ${ENEMY_LABELS[enemyTarget]} di misi, jelajah, atau dungeon hari ini.`,
      targetType: 'DEFEAT_ENEMY',
      enemyType: enemyTarget,
      targetCount: 2,
      currentCount: 0,
      rewardMoney: 38_000,
      rewardXp: 30,
      rewardItemId: 'mat_ancient_ore',
      claimed: false,
    },
    {
      id: `bounty_${day}_explore`,
      title: 'Pemetaan Wilayah',
      description: 'Lakukan aksi Jelajahi sebanyak 2 kali di peta Fantasi.',
      targetType: 'EXPLORE_REGION',
      targetCount: 2,
      currentCount: 0,
      rewardMoney: 30_000,
      rewardXp: 25,
      rewardItemId: 'mat_forest_herb',
      claimed: false,
    },
    {
      id: `bounty_${day}_quest`,
      title: 'Penjaga Perdamaian',
      description: 'Menangkan 2 misi apa saja di Dunia Pedang & Sihir.',
      targetType: 'WIN_QUEST',
      targetCount: 2,
      currentCount: 0,
      rewardMoney: 45_000,
      rewardXp: 40,
      rewardItemId: 'pot_healing',
      claimed: false,
    },
  ];
}

export function getGoalProgress(
  goal: GoalDefinition,
  player: PlayerState,
  inventory: InventoryEntry[]
): { current: number; target: number; completed: boolean } {
  let current = 0;
  switch (goal.type) {
    case 'FIRST_WEAPON': {
      const hasWeapon =
        Boolean(player.weaponId) ||
        inventory.some((entry) => {
          if (entry.quantity <= 0) return false;
          const item = resolveItemById(entry.itemId);
          return item ? getItemEquipSlot(item) === 'weapon' : false;
        });
      current = hasWeapon ? 1 : 0;
      break;
    }
    case 'WIN_QUESTS':
      current = Math.min(goal.target, player.questsWon);
      break;
    case 'SAVE_MONEY':
      current = Math.min(goal.target, player.money);
      break;
    case 'HERO_LEVEL':
      current = Math.min(goal.target, player.heroLevel);
      break;
    case 'SURVIVE_DAYS':
      current = Math.min(goal.target, player.day);
      break;
    case 'DEFEAT_BOSS':
      current = player.lastBossClearedTier >= 1 ? 1 : 0;
      break;
    case 'DEFEAT_FINAL_BOSS':
      current = player.regionBossCleared?.['reg_tier_20'] || player.lastBossClearedTier >= 20 ? 1 : 0;
      break;
  }
  return {
    current,
    target: goal.target,
    completed: current >= goal.target,
  };
}

export function createInitialSaveData(now: number = Date.now()): GameSaveData {
  return {
    player: {
      ...INITIAL_PLAYER,
      skills: {
        fitness: { ...INITIAL_SKILLS.fitness },
        cooking: { ...INITIAL_SKILLS.cooking },
        crafting: { ...INITIAL_SKILLS.crafting },
        negotiation: { ...INITIAL_SKILLS.negotiation },
      },
      regionProgress: { ...INITIAL_REGION_PROGRESS },
      regionBossCleared: { ...INITIAL_REGION_BOSS_CLEARED },
      regionReputation: { ...INITIAL_REGION_REPUTATION },
      regionRepMilestonesClaimed: {},
      revealedHiddenRegions: {},
      visitedLocations: {},
      bestiary: { ...INITIAL_BESTIARY },
      bestiaryMilestones: {},
      bountyDay: 1,
      bounties: generateDailyBounties(1),
      dungeon: { ...INITIAL_PLAYER.dungeon, accumulatedLootIds: [] },
      home: {
        ...INITIAL_PLAYER.home,
        rooms: { ...INITIAL_PLAYER.home.rooms },
        placedFurnitureIds: [],
      },
      businesses: [],
      lastDailyIncomeSummary: null,
      friends: { ...INITIAL_PLAYER.friends },
      friendLastChatDay: { ...INITIAL_PLAYER.friendLastChatDay },
      quickTaskDay: 1,
      quickTasks: generateQuickTasks(1),
      ownedCompanionIds: [],
      completedQuestIds: {},
      dailyQuestsCompletedIds: [],
      energyCrystalsUsed: {},
      quickBarSlots: [...INITIAL_PLAYER.quickBarSlots],
      relationships: hydrateRelationshipsMap(undefined),
      dateDay: 1,
      datesTodayCount: 0,
      pendingRelationshipConflict: null,
      lastRelationshipScene: null,
    },
    inventory: [{ itemId: 'pot_healing', quantity: 1 }],
    logs: [
      {
        id: `log_init_${now}`,
        world: 'REAL',
        text: 'Hari pertama dimulai. Bekerjalah untuk mencari uang dan bekali pahlawanmu di dunia sebelah.',
        timestamp: now,
        day: 1,
      },
    ],
    lastBattleReport: null,
    battleHistory: [],
  };
}

export function hydrateSaveData(parsed: Partial<GameSaveData>): GameSaveData {
  const base = createInitialSaveData();
  const parsedPlayer = parsed.player ?? ({} as Partial<PlayerState>);
  const day = parsedPlayer.day ?? base.player.day;
  const parsedBounties =
    Array.isArray(parsedPlayer.bounties) && parsedPlayer.bounties.length > 0 && parsedPlayer.bountyDay === day
      ? parsedPlayer.bounties
      : generateDailyBounties(day);
  const parsedQuickTasks =
    Array.isArray(parsedPlayer.quickTasks) && parsedPlayer.quickTasks.length > 0 && parsedPlayer.quickTaskDay === day
      ? parsedPlayer.quickTasks
      : generateQuickTasks(day);

  return {
    player: {
      ...base.player,
      ...parsedPlayer,
      money: Number(parsedPlayer.money ?? base.player.money) || 0,
      xp: Number(parsedPlayer.xp ?? base.player.xp) || 0,
      totalMoneyEarned: Number(parsedPlayer.totalMoneyEarned ?? base.player.totalMoneyEarned) || 0,
      bankBalance: Number(parsedPlayer.bankBalance ?? base.player.bankBalance) || 0,
      skills: {
        fitness: { ...INITIAL_SKILLS.fitness, ...(parsedPlayer.skills?.fitness ?? {}) },
        cooking: { ...INITIAL_SKILLS.cooking, ...(parsedPlayer.skills?.cooking ?? {}) },
        crafting: { ...INITIAL_SKILLS.crafting, ...(parsedPlayer.skills?.crafting ?? {}) },
        negotiation: { ...INITIAL_SKILLS.negotiation, ...(parsedPlayer.skills?.negotiation ?? {}) },
      },
      regionProgress: { ...INITIAL_REGION_PROGRESS, ...(parsedPlayer.regionProgress ?? {}) },
      regionBossCleared: { ...INITIAL_REGION_BOSS_CLEARED, ...(parsedPlayer.regionBossCleared ?? {}) },
      regionReputation: { ...INITIAL_REGION_REPUTATION, ...(parsedPlayer.regionReputation ?? {}) },
      regionRepMilestonesClaimed: { ...(parsedPlayer.regionRepMilestonesClaimed ?? {}) },
      revealedHiddenRegions: { ...(parsedPlayer.revealedHiddenRegions ?? {}) },
      visitedLocations: { ...(parsedPlayer.visitedLocations ?? {}) },
      bestiary: { ...INITIAL_BESTIARY, ...(parsedPlayer.bestiary ?? {}) },
      bestiaryMilestones: { ...(parsedPlayer.bestiaryMilestones ?? {}) },
      bountyDay: day,
      bounties: parsedBounties,
      dungeon: {
        ...base.player.dungeon,
        ...(parsedPlayer.dungeon ?? {}),
        accumulatedLootIds: Array.isArray(parsedPlayer.dungeon?.accumulatedLootIds)
          ? parsedPlayer.dungeon.accumulatedLootIds
          : [],
      },
      home: {
        ...base.player.home,
        ...(parsedPlayer.home ?? {}),
        rooms: { ...base.player.home.rooms, ...(parsedPlayer.home?.rooms ?? {}) },
        placedFurnitureIds: Array.isArray(parsedPlayer.home?.placedFurnitureIds)
          ? parsedPlayer.home.placedFurnitureIds
          : [],
      },
      businesses: Array.isArray(parsedPlayer.businesses) ? parsedPlayer.businesses : [],
      lastDailyIncomeSummary: parsedPlayer.lastDailyIncomeSummary ?? null,
      friends: { ...base.player.friends, ...(parsedPlayer.friends ?? {}) },
      friendLastChatDay: { ...base.player.friendLastChatDay, ...(parsedPlayer.friendLastChatDay ?? {}) },
      quickTaskDay: day,
      quickTasks: parsedQuickTasks,
      ownedCompanionIds: Array.isArray(parsedPlayer.ownedCompanionIds) ? parsedPlayer.ownedCompanionIds : [],
      completedQuestIds: { ...(parsedPlayer.completedQuestIds ?? {}) },
      dailyQuestsCompletedDay: parsedPlayer.dailyQuestsCompletedDay ?? day,
      dailyQuestsCompletedIds:
        parsedPlayer.dailyQuestsCompletedDay === day && Array.isArray(parsedPlayer.dailyQuestsCompletedIds)
          ? parsedPlayer.dailyQuestsCompletedIds
          : [],
      careerRank: parsedPlayer.careerRank ?? 1,
      daysWorkedTotal: parsedPlayer.daysWorkedTotal ?? 0,
      charityDonatedTotal: Number(parsedPlayer.charityDonatedTotal ?? 0) || 0,
      charityRepBonusPct: parsedPlayer.charityRepBonusPct ?? 0,
      rebirthCount: parsedPlayer.rebirthCount ?? 0,
      rebirthTitle: parsedPlayer.rebirthTitle ?? null,
      homeLuxuryLevel: parsedPlayer.homeLuxuryLevel ?? 0,
      businessFranchiseLevel: parsedPlayer.businessFranchiseLevel ?? 0,
      energyCrystalsUsed: { ...(parsedPlayer.energyCrystalsUsed ?? {}) },
      totalEnergyCrystalsUsed: parsedPlayer.totalEnergyCrystalsUsed ?? 0,
      permanentCrystalMaxEnergy: parsedPlayer.permanentCrystalMaxEnergy ?? 0,
      dailyEnergyConsumablesUsed: parsedPlayer.dailyEnergyConsumablesUsed ?? 0,
      dailyFieldRestUsed: parsedPlayer.dailyFieldRestUsed ?? 0,
      quickBarSlots:
        Array.isArray(parsedPlayer.quickBarSlots) && parsedPlayer.quickBarSlots.length === 4
          ? parsedPlayer.quickBarSlots
          : [...base.player.quickBarSlots],
      quickBarCollapsed: Boolean(parsedPlayer.quickBarCollapsed),
      lastExportDay: Math.max(0, Number(parsedPlayer.lastExportDay ?? 0) || 0),
      autoRestEnabled: Boolean(parsedPlayer.autoRestEnabled),
      autoRestThresholdPct: Math.max(
        10,
        Math.min(90, Number(parsedPlayer.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT) || ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT)
      ),
      relationships: hydrateRelationshipsMap(parsedPlayer.relationships),
      dateDay: Math.max(1, Number(parsedPlayer.dateDay ?? day) || day),
      datesTodayCount:
        (parsedPlayer.dateDay ?? day) === day
          ? Math.max(0, Number(parsedPlayer.datesTodayCount ?? 0) || 0)
          : 0,
      pendingRelationshipConflict: parsedPlayer.pendingRelationshipConflict ?? null,
      lastRelationshipScene: parsedPlayer.lastRelationshipScene ?? null,
    },
    inventory: Array.isArray(parsed.inventory) ? parsed.inventory : base.inventory,
    logs: Array.isArray(parsed.logs) ? parsed.logs : base.logs,
    lastBattleReport: parsed.lastBattleReport ?? null,
    battleHistory: Array.isArray(parsed.battleHistory) ? parsed.battleHistory.slice(0, GameConfig.MAX_BATTLE_HISTORY) : [],
  };
}

function appendLog(logs: GameLog[], world: WorldType, text: string, day: number, now: number): GameLog[] {
  const entry: GameLog = {
    id: `log_${now}_${Math.floor(Math.random() * 100_000)}`,
    world,
    text,
    timestamp: now,
    day,
  };
  return [entry, ...logs].slice(0, GameConfig.MAX_LOG_ENTRIES);
}

function addInventoryItem(inventory: InventoryEntry[], itemId: string, delta: number): InventoryEntry[] {
  const next = inventory.map((entry) => ({ ...entry }));
  const existing = next.find((entry) => entry.itemId === itemId);
  if (existing) {
    existing.quantity += delta;
    return next.filter((entry) => entry.quantity > 0);
  }
  if (delta > 0) {
    next.push({ itemId, quantity: delta });
  }
  return next;
}

function getItemQuantity(inventory: InventoryEntry[], itemId: string): number {
  return inventory.find((entry) => entry.itemId === itemId)?.quantity ?? 0;
}

function hasInventoryRoomForNewStack(inventory: InventoryEntry[], player: PlayerState, itemId: string): boolean {
  if (getItemQuantity(inventory, itemId) > 0) return true;
  const activeStacks = inventory.filter((e) => e.quantity > 0).length;
  return activeStacks < getInventoryCapacity(player);
}

function applySkillXp(
  player: PlayerState,
  skillId: SkillId,
  xpGain: number
): { player: PlayerState; leveledUp: boolean; newLevel: number } {
  const current = player.skills?.[skillId] ?? { level: 1, xp: 0 };
  let level = current.level;
  let xp = current.xp + xpGain;
  let leveledUp = false;

  while (level < GameConfig.MAX_SKILL_LEVEL && xp >= getSkillXpToNextLevel(level)) {
    xp -= getSkillXpToNextLevel(level);
    level += 1;
    leveledUp = true;
  }
  if (level >= GameConfig.MAX_SKILL_LEVEL) {
    level = GameConfig.MAX_SKILL_LEVEL;
    xp = 0;
  }

  const nextSkills = {
    ...player.skills,
    [skillId]: { level, xp },
  };
  let nextPlayer: PlayerState = {
    ...player,
    skills: nextSkills,
  };
  if (skillId === 'fitness' && leveledUp) {
    const newMax = getPlayerMaxHp(nextPlayer);
    nextPlayer = {
      ...nextPlayer,
      hp: Math.min(newMax, nextPlayer.hp + GameConfig.FITNESS_HP_PER_LEVEL),
    };
  }
  return { player: nextPlayer, leveledUp, newLevel: level };
}

function incrementQuickTask(
  player: PlayerState,
  type: 'COOK_MEAL' | 'WORK_JOB' | 'TRAIN_SKILL' | 'CHAT_FRIEND'
): PlayerState {
  const activeTasks =
    player.quickTaskDay === player.day && player.quickTasks?.length
      ? player.quickTasks
      : generateQuickTasks(player.day);
  const nextTasks = activeTasks.map((qt) =>
    qt.type === type && !qt.claimed && qt.currentCount < qt.targetCount
      ? { ...qt, currentCount: Math.min(qt.targetCount, qt.currentCount + 1) }
      : qt
  );
  return {
    ...player,
    quickTaskDay: player.day,
    quickTasks: nextTasks,
  };
}

function recordEnemyDefeatAndBounties(
  player: PlayerState,
  enemyType: EnemyType | null,
  flags: { wonQuest?: boolean; explored?: boolean },
  logs: GameLog[],
  now: number
): { player: PlayerState; logs: GameLog[]; unlockToasts: string[] } {
  let nextPlayer = { ...player };
  let nextLogs = logs;
  const unlockToasts: string[] = [];

  if (enemyType) {
    const nextCount = (nextPlayer.bestiary?.[enemyType] ?? 0) + 1;
    nextPlayer.bestiary = {
      ...nextPlayer.bestiary,
      [enemyType]: nextCount,
    };

    const nextMilestones = { ...(nextPlayer.bestiaryMilestones ?? {}) };
    for (const milestone of BESTIARY_MILESTONES) {
      if (milestone.enemyType === enemyType && nextCount >= milestone.targetKills && !nextMilestones[milestone.id]) {
        nextMilestones[milestone.id] = true;
        const msg = `Bestiary Terbuka: ${milestone.label} (${milestone.bonusText})!`;
        unlockToasts.push(msg);
        nextLogs = appendLog(nextLogs, 'FANTASY', msg, nextPlayer.day, now + 4);
      }
    }
    nextPlayer.bestiaryMilestones = nextMilestones;
  }

  const activeBounties =
    nextPlayer.bountyDay === nextPlayer.day && nextPlayer.bounties?.length
      ? nextPlayer.bounties
      : generateDailyBounties(nextPlayer.day);

  const updatedBounties = activeBounties.map((bounty) => {
    if (bounty.claimed || bounty.currentCount >= bounty.targetCount) return bounty;
    let inc = 0;
    if (bounty.targetType === 'DEFEAT_ENEMY' && enemyType && bounty.enemyType === enemyType) {
      inc = 1;
    } else if (bounty.targetType === 'EXPLORE_REGION' && flags.explored) {
      inc = 1;
    } else if (bounty.targetType === 'WIN_QUEST' && flags.wonQuest) {
      inc = 1;
    }
    return inc > 0
      ? { ...bounty, currentCount: Math.min(bounty.targetCount, bounty.currentCount + inc) }
      : bounty;
  });

  nextPlayer.bountyDay = nextPlayer.day;
  nextPlayer.bounties = updatedBounties;

  return { player: nextPlayer, logs: nextLogs, unlockToasts };
}

function applyXpAndLevelUp(
  player: PlayerState,
  xpGained: number
): { player: PlayerState; leveledUp: boolean; unlockToasts: string[] } {
  let nextLevel = Math.min(ScaleConfig.MAX_HERO_LEVEL, player.heroLevel);
  let nextXp = player.xp + xpGained;
  let nextAttack = player.attack;
  let nextDefense = player.defense;
  let nextHp = player.hp;
  let leveledUp = false;
  const unlockToasts: string[] = [];
  const rebirthMult = 1 + (player.rebirthCount ?? 0) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100);

  while (nextLevel < ScaleConfig.MAX_HERO_LEVEL && nextXp >= getXpToNextLevel(nextLevel)) {
    nextXp -= getXpToNextLevel(nextLevel);
    const prevLevel = nextLevel;
    nextLevel += 1;
    nextAttack += Math.round(GameConfig.ATTACK_PER_LEVEL * rebirthMult);
    nextDefense += Math.round(GameConfig.DEFENSE_PER_LEVEL * rebirthMult);
    const tempPlayer = { ...player, heroLevel: nextLevel };
    nextHp = getPlayerMaxHp(tempPlayer);
    leveledUp = true;

    const prevTier = getHeroTier(prevLevel);
    const newTier = getHeroTier(nextLevel);
    if (newTier > prevTier) {
      const meta = getTierMeta(newTier);
      unlockToasts.push(`Tier ${newTier} Terbuka: ${meta.name} (Wilayah ${meta.regionTheme})!`);
    }

    if (prevLevel < 2 && nextLevel >= 2) {
      unlockToasts.push('Terbuka: Misi baru "Perkemahan Perampok Goblin" (Level 2)!');
    }
    if (prevLevel < 3 && nextLevel >= 3) {
      unlockToasts.push('Terbuka: Wilayah "Reruntuhan Tua" & Misi "Katakomba Abadi" (Level 3)!');
    }
    if (prevLevel < 4 && nextLevel >= 4) {
      unlockToasts.push('Terbuka: Misi baru "Rawa Miasma & Ular Raksasa" (Level 4)!');
    }
    if (prevLevel < 5 && nextLevel >= 5) {
      unlockToasts.push('Terbuka: Wilayah "Rawa Berkabut" & Bos "Takhta Raja Bayangan" (Level 5)!');
    }
    if (prevLevel < 7 && nextLevel >= 7) {
      unlockToasts.push('Terbuka: Misi baru "Benteng Naga Kuno" (Level 7) di tab Fantasi!');
    }
    if (prevLevel < 8 && nextLevel >= 8) {
      unlockToasts.push('Terbuka: Wilayah "Pegunungan Beku" & Misi Elit "Kawah Golem Obsidian" (Level 8)!');
    }
    if (prevLevel < 10 && nextLevel >= 10) {
      unlockToasts.push('Terbuka: Bos "Kubah Titan Golem" & Wilayah "Kuil Bawah Laut" (Level 10)!');
    }
    if (prevLevel < 11 && nextLevel >= 11) {
      unlockToasts.push('Terbuka: Wilayah "Kastil Bayangan" & Misi Elit "Sarang Wyrm Purba" (Level 11)!');
    }
    if (prevLevel < 13 && nextLevel >= 13) {
      unlockToasts.push('Terbuka: Wilayah "Gurun Bara Abadi" (Level 13)!');
    }
    if (prevLevel < 15 && nextLevel >= 15) {
      unlockToasts.push('Terbuka: Bos Tertinggi "Puncak Kaisar Naga" (Level 15)!');
    }
    if (prevLevel < 16 && nextLevel >= 16) {
      unlockToasts.push('Terbuka: Wilayah Puncak "Kepulauan Langit" (Level 16)!');
    }
    if (prevLevel < ScaleConfig.MAX_HERO_LEVEL && nextLevel >= ScaleConfig.MAX_HERO_LEVEL) {
      unlockToasts.push('Level Maksimal 1000 Tercapai! Tantang "Kaisar Kosmos" untuk Reinkarnasi!');
    }
  }
  if (nextLevel >= ScaleConfig.MAX_HERO_LEVEL) {
    nextXp = Math.min(nextXp, getXpToNextLevel(ScaleConfig.MAX_HERO_LEVEL));
  }

  const finalPlayer: PlayerState = {
    ...player,
    heroLevel: nextLevel,
    xp: nextXp,
    attack: nextAttack,
    defense: nextDefense,
    hp: nextHp,
  };
  finalPlayer.hp = Math.min(getPlayerMaxHp(finalPlayer), nextHp);

  return {
    player: finalPlayer,
    leveledUp,
    unlockToasts,
  };
}

function applyDailyActionStreak(
  player: PlayerState,
  logs: GameLog[],
  now: number
): { player: PlayerState; logs: GameLog[]; unlockToasts: string[] } {
  if (player.lastActionDay === player.day) {
    return { player, logs, unlockToasts: [] };
  }

  const isConsecutive =
    player.lastActionDay === player.day - 1 || (player.lastActionDay === 0 && player.day === 1);
  const nextStreak = isConsecutive ? player.dailyStreak + 1 : 1;

  let nextEnergy = player.energy;
  let nextCosmetic = player.streakCosmeticUnlocked;
  let nextLogs = logs;
  const unlockToasts: string[] = [];
  const maxEnergy = getPlayerMaxEnergy(player);

  if (nextStreak >= GameConfig.STREAK_THRESHOLD_DAYS) {
    nextEnergy = Math.min(maxEnergy, nextEnergy + GameConfig.STREAK_ENERGY_BONUS);
    if (!nextCosmetic) {
      nextCosmetic = true;
      const msg = `Runtun ${GameConfig.STREAK_THRESHOLD_DAYS} Hari tercapai! Gelar kosmetik "${GameConfig.STREAK_COSMETIC_TITLE}" terbuka & bonus +${GameConfig.STREAK_ENERGY_BONUS} Energi harian aktif.`;
      nextLogs = appendLog(nextLogs, 'REAL', msg, player.day, now + 3);
      unlockToasts.push(`Gelar kosmetik "${GameConfig.STREAK_COSMETIC_TITLE}" terbuka!`);
    } else {
      const msg = `Bonus Runtun Harian (${nextStreak} hari): +${GameConfig.STREAK_ENERGY_BONUS} Energi.`;
      nextLogs = appendLog(nextLogs, 'REAL', msg, player.day, now + 3);
    }
  }

  return {
    player: {
      ...player,
      dailyStreak: nextStreak,
      lastActionDay: player.day,
      energy: nextEnergy,
      streakCosmeticUnlocked: nextCosmetic,
    },
    logs: nextLogs,
    unlockToasts,
  };
}

function evaluateGoalsAndEnding(
  player: PlayerState,
  inventory: InventoryEntry[],
  logs: GameLog[],
  now: number
): {
  player: PlayerState;
  inventory: InventoryEntry[];
  logs: GameLog[];
  completedGoalTitles: string[];
  endingTriggered: boolean;
} {
  let nextPlayer = { ...player };
  let nextInventory = inventory.map((e) => ({ ...e }));
  let nextLogs = logs;
  const completedGoalTitles: string[] = [];
  let endingTriggered = false;
  let logOffset = 10;

  while (nextPlayer.activeGoalIndex < GOALS.length) {
    const goal = GOALS[nextPlayer.activeGoalIndex];
    const progress = getGoalProgress(goal, nextPlayer, nextInventory);
    if (!progress.completed) {
      break;
    }

    if (goal.reward.money && goal.reward.money > 0) {
      nextPlayer.money += goal.reward.money;
      nextPlayer.totalMoneyEarned += goal.reward.money;
    }
    if (goal.reward.itemId) {
      const qty = goal.reward.itemQty ?? 1;
      nextInventory = addInventoryItem(nextInventory, goal.reward.itemId, qty);
      const rewardItem = resolveItemById(goal.reward.itemId);
      if (rewardItem) {
        const slot = getItemEquipSlot(rewardItem);
        if (slot === 'weapon' && !nextPlayer.weaponId) {
          nextPlayer.weaponId = rewardItem.id;
        } else if (slot === 'armor' && !nextPlayer.armorId) {
          nextPlayer.armorId = rewardItem.id;
        } else if (slot === 'accessory' && !nextPlayer.accessoryId) {
          nextPlayer.accessoryId = rewardItem.id;
        }
      }
    }

    nextPlayer.activeGoalIndex += 1;
    completedGoalTitles.push(goal.title);
    const logWorld: WorldType =
      goal.type === 'FIRST_WEAPON' || goal.type === 'SAVE_MONEY' || goal.type === 'SURVIVE_DAYS'
        ? 'REAL'
        : 'FANTASY';
    nextLogs = appendLog(
      nextLogs,
      logWorld,
      `Tujuan tercapai: ${goal.title}! Hadiah: ${goal.reward.label}.`,
      nextPlayer.day,
      now + logOffset++
    );

    if (goal.isFinal && !nextPlayer.endingShown) {
      nextPlayer.endingShown = true;
      endingTriggered = true;
    }
  }

  return {
    player: nextPlayer,
    inventory: nextInventory,
    logs: nextLogs,
    completedGoalTitles,
    endingTriggered,
  };
}

function pickRandomEvent(
  world: WorldType,
  lastEventId: string | null,
  rng: RandomFn
): RandomEventDefinition | null {
  const worldEvents = RANDOM_EVENTS.filter((ev) => ev.world === world);
  if (worldEvents.length === 0) return null;
  const filtered = worldEvents.length > 1 ? worldEvents.filter((ev) => ev.id !== lastEventId) : worldEvents;
  const index = Math.min(filtered.length - 1, Math.floor(rng() * filtered.length));
  return filtered[index] ?? null;
}

function pickBusinessEvent(lastEventId: string | null, rng: RandomFn): RandomEventDefinition | null {
  if (BUSINESS_EVENTS.length === 0) return null;
  const filtered = BUSINESS_EVENTS.length > 1 ? BUSINESS_EVENTS.filter((ev) => ev.id !== lastEventId) : BUSINESS_EVENTS;
  const index = Math.min(filtered.length - 1, Math.floor(rng() * filtered.length));
  return filtered[index] ?? null;
}

function rollWeather(day: number, rng: RandomFn): WeatherType {
  const r = rng();
  if (r < 0.55) return 'CLEAR';
  if (r < 0.8) return 'RAIN';
  return day % 2 === 0 ? 'FOG' : 'FOG';
}

export const GameEngine = {
  performJob(state: GameSaveData, jobId: string, now: number = Date.now()): ActionResult {
    const job = JOBS.find((item) => item.id === jobId);
    if (!job) {
      return { state, ok: false, message: 'Pekerjaan tidak ditemukan.' };
    }
    if (state.player.day < job.unlockDay) {
      return {
        state,
        ok: false,
        message: `Pekerjaan ${job.name} baru terbuka di Hari ke-${job.unlockDay}.`,
      };
    }
    if (job.minCareerRank && (state.player.careerRank ?? 1) < job.minCareerRank) {
      return {
        state,
        ok: false,
        message: `Butuh Peringkat Karier ${job.minCareerRank} untuk bekerja sebagai ${job.name}.`,
      };
    }
    if (job.requiredSkillId && job.requiredSkillLevel) {
      const curLv = getSkillLevel(state.player, job.requiredSkillId);
      if (curLv < job.requiredSkillLevel) {
        const sName = SKILLS.find((s) => s.id === job.requiredSkillId)?.name ?? job.requiredSkillId;
        return {
          state,
          ok: false,
          message: `Butuh Keahlian ${sName} Level ${job.requiredSkillLevel} untuk bekerja sebagai ${job.name}.`,
        };
      }
    }
    if (state.player.energy < job.energyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.`,
      };
    }

    const careerMeta = getCareerRankMeta(state.player.careerRank ?? 1);
    const actualPay = Math.round(job.pay * careerMeta.payMultiplier);

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - job.energyCost),
      money: state.player.money + actualPay,
      totalMoneyEarned: state.player.totalMoneyEarned + actualPay,
      daysWorkedTotal: (state.player.daysWorkedTotal ?? 0) + 1,
    };
    nextPlayer = incrementQuickTask(nextPlayer, 'WORK_JOB');

    const msg = `Menyelesaikan ${job.name}: +${formatRupiah(actualPay)} (-${job.energyCost} Energi).`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  performRecovery(
    state: GameSaveData,
    actionId: string,
    now: number = Date.now(),
    logWorld: WorldType = 'REAL'
  ): ActionResult {
    const action = RECOVERY_ACTIONS.find((item) => item.id === actionId);
    if (!action) {
      return { state, ok: false, message: 'Aksi pemulihan tidak ditemukan.' };
    }
    if (action.minLevel && state.player.heroLevel < action.minLevel) {
      return {
        state,
        ok: false,
        message: `Butuh Pahlawan Level ${action.minLevel} untuk ${action.name}.`,
      };
    }
    const isFree = action.moneyCost <= 0;
    const freeLimit = ScaleConfig.FREE_REST_DAILY_LIMIT;
    if (isFree && freeLimit !== null && (state.player.dailyFieldRestUsed ?? 0) >= freeLimit) {
      return {
        state,
        ok: false,
        message: `Batas istirahat gratis (${freeLimit}×/hari) sudah habis.`,
      };
    }
    if (state.player.money < action.moneyCost) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup untuk ${action.name} (${formatRupiah(action.moneyCost)}).`,
      };
    }

    const homeBonus = getHomeBonuses(state.player);
    const bizPerks = getOwnedBusinessPerks(state.player);
    const relBenefits = getRelationshipBenefits(state.player);
    const isRest = action.id === 'REST' || action.kind === 'REST';
    const extraEnergy = isRest
      ? homeBonus.bedroomEnergyBonus + bizPerks.restExtraEnergy + relBenefits.homeLivingEnergyBonus
      : 0;
    const rawExtraHp = isRest
      ? homeBonus.bedroomHpBonus + bizPerks.restExtraHp + relBenefits.homeLivingHpBonus
      : 0;
    const baseHpGain = action.hpRestore + rawExtraHp;
    const effectiveHpGain =
      baseHpGain > 0 && relBenefits.hpRecoveryBonusPct > 0
        ? Math.round(baseHpGain * (1 + relBenefits.hpRecoveryBonusPct / 100))
        : baseHpGain;

    const maxHp = getPlayerMaxHp(state.player);
    const maxEnergy = getPlayerMaxEnergy(state.player);
    const needsHp = state.player.hp < maxHp || state.player.mustRest;
    const needsEnergy = state.player.energy < maxEnergy;
    const canHelp = (needsHp && (effectiveHpGain > 0 || isRest)) || (needsEnergy && action.energyRestore + extraEnergy > 0);
    if (!canHelp) {
      return {
        state,
        ok: false,
        message: 'HP dan Energi sudah penuh.',
      };
    }

    const nextEnergy = Math.min(maxEnergy, state.player.energy + action.energyRestore + extraEnergy);
    const nextHp = Math.min(maxHp, state.player.hp + effectiveHpGain);
    const energyGain = nextEnergy - state.player.energy;
    const hpGain = nextHp - state.player.hp;
    const clearedRest = isRest || nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : state.player.mustRest;

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - action.moneyCost,
      energy: nextEnergy,
      hp: nextHp,
      mustRest: clearedRest,
      dailyFieldRestUsed: isFree ? (state.player.dailyFieldRestUsed ?? 0) + 1 : state.player.dailyFieldRestUsed,
    };

    const msg =
      action.moneyCost > 0
        ? `${action.name}: +${energyGain} Energi, +${hpGain} HP (-${formatRupiah(action.moneyCost)}).`
        : `${action.name}: +${energyGain} Energi, +${hpGain} HP.`;

    let nextLogs = appendLog(state.logs, logWorld, msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  performRealActivity(state: GameSaveData, activityId: string, now: number = Date.now()): ActionResult {
    const act = REAL_ACTIVITIES.find((a) => a.id === activityId);
    if (!act) {
      return { state, ok: false, message: 'Aktivitas tidak ditemukan.' };
    }
    const cookFriendDiscount =
      act.category === 'COOKING' && (state.player.friends?.cook ?? 0) >= GameConfig.FRIEND_PERK_LEVEL ? 0.3 : 0;
    const actualCost = Math.round((act.moneyCost * (1 - cookFriendDiscount)) / 500) * 500;

    if (state.player.energy < act.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${act.energyCost} energi.` };
    }
    if (state.player.money < actualCost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(actualCost)}).` };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - act.energyCost),
      money: state.player.money - actualCost,
    };

    const skillRes = applySkillXp(nextPlayer, act.skillId, act.skillXpReward);
    nextPlayer = skillRes.player;

    const homeBonuses = getHomeBonuses(nextPlayer);
    const skillPerks = getSkillMilestoneBonuses(nextPlayer);
    const relBenefits = getRelationshipBenefits(nextPlayer);
    const cookFriendWinBonus = (nextPlayer.friends?.cook ?? 0) >= GameConfig.FRIEND_PERK_LEVEL ? 2 : 0;

    let effectDesc = '';
    if (act.id === 'act_gym') {
      const maxHp = getPlayerMaxHp(nextPlayer);
      const nextHp = Math.min(maxHp, nextPlayer.hp + 6);
      nextPlayer.hp = nextHp;
      effectDesc = '+6 HP pulih';
    } else if (act.id === 'act_cook_focus') {
      const cookingLv = getSkillLevel(nextPlayer, 'cooking');
      const bonus =
        getMealFocusWinBonusPct(cookingLv) +
        homeBonuses.kitchenWinBonus +
        skillPerks.cookingExtraWinPct +
        cookFriendWinBonus +
        relBenefits.mealWinBonusPct;
      nextPlayer.mealWinBonusPct = bonus;
      nextPlayer.mealBuffQuestsRemaining = skillPerks.cookingDurationQuests;
      nextPlayer = incrementQuickTask(nextPlayer, 'COOK_MEAL');
      effectDesc = `Buff +${bonus}% Peluang Menang (${skillPerks.cookingDurationQuests} misi)`;
    } else if (act.id === 'act_cook_hearty') {
      const cookingLv = getSkillLevel(nextPlayer, 'cooking');
      const hpBuff =
        getMealVitalityHpBuff(cookingLv) +
        homeBonuses.kitchenHpBuffBonus +
        skillPerks.cookingExtraHpBuff +
        relBenefits.mealHpBuffBonus;
      nextPlayer.mealHpBuff = hpBuff;
      nextPlayer.mealBuffQuestsRemaining = skillPerks.cookingDurationQuests;
      nextPlayer = incrementQuickTask(nextPlayer, 'COOK_MEAL');
      effectDesc = `Buff Serap ${hpBuff} luka (${skillPerks.cookingDurationQuests} misi)`;
    } else if (act.id === 'act_study_library') {
      nextPlayer.libraryXpBonusPct = 35;
      effectDesc = 'Buff +35% XP pada misi berikutnya';
    } else {
      effectDesc = `Max HP kini ${getPlayerMaxHp(nextPlayer)}`;
    }

    const skillDef = SKILLS.find((s) => s.id === act.skillId);
    const skillToast =
      skillRes.leveledUp && skillDef ? `Keahlian ${skillDef.name} naik ke Level ${skillRes.newLevel}!` : null;

    const msg = `${act.name}: ${effectDesc} (+${act.skillXpReward} XP ${skillDef?.name ?? ''}).`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const unlockToasts: string[] = [];
    if (skillToast) {
      unlockToasts.push(skillToast);
      nextLogs = appendLog(nextLogs, 'REAL', skillToast, nextPlayer.day, now + 1);
    }

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  craftRecipe(state: GameSaveData, recipeId: string, now: number = Date.now()): ActionResult {
    const recipe = WORKSHOP_RECIPES.find((r) => r.id === recipeId);
    if (!recipe) {
      return { state, ok: false, message: 'Resep bengkel tidak ditemukan.' };
    }
    const craftingLv = getSkillLevel(state.player, 'crafting');
    if (craftingLv < recipe.minCraftingLevel) {
      return {
        state,
        ok: false,
        message: `Butuh Keahlian Kerajinan Level ${recipe.minCraftingLevel} untuk meracik ${recipe.name}.`,
      };
    }
    const craftDiscount = getSkillMilestoneBonuses(state.player).craftingCostDiscountPct;
    const smithDiscount = (state.player.friends?.smith ?? 0) >= GameConfig.FRIEND_PERK_LEVEL ? 15 : 0;
    const finalMoneyCost = Math.max(
      1_000,
      Math.round((recipe.moneyCost * (100 - Math.min(40, craftDiscount + smithDiscount))) / 100 / 500) * 500
    );

    if (state.player.energy < recipe.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${recipe.energyCost} energi.` };
    }
    if (state.player.money < finalMoneyCost) {
      return { state, ok: false, message: `Biaya bengkel tidak cukup (${formatRupiah(finalMoneyCost)}).` };
    }
    for (const ing of recipe.ingredients) {
      if (getItemQuantity(state.inventory, ing.itemId) < ing.quantity) {
        const ingName = resolveItemById(ing.itemId)?.name ?? ing.itemId;
        return {
          state,
          ok: false,
          message: `Bahan kurang: butuh ${ing.quantity}x ${ingName}. Kumpulkan lewat Jelajahi di tab Fantasi.`,
        };
      }
    }

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    for (const ing of recipe.ingredients) {
      nextInventory = addInventoryItem(nextInventory, ing.itemId, -ing.quantity);
    }

    const bonusYield = craftingLv >= 5 ? 1 : 0;
    const totalYield = recipe.resultQty + bonusYield;
    nextInventory = addInventoryItem(nextInventory, recipe.resultItemId, totalYield);

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - recipe.energyCost),
      money: state.player.money - finalMoneyCost,
    };

    const skillRes = applySkillXp(nextPlayer, 'crafting', recipe.skillXpReward);
    nextPlayer = skillRes.player;

    const craftedName = resolveItemById(recipe.resultItemId)?.name ?? recipe.resultItemId;
    const msg =
      bonusYield > 0
        ? `Bengkel: Berhasil meracik ${totalYield}× ${craftedName} (termasuk +1 bonus Kerajinan Lv ${craftingLv})!`
        : `Bengkel: Berhasil meracik ${totalYield}× ${craftedName}.`;

    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const unlockToasts: string[] = [];
    if (skillRes.leveledUp) {
      const sMsg = `Keahlian Kerajinan naik ke Level ${skillRes.newLevel}!`;
      unlockToasts.push(sMsg);
      nextLogs = appendLog(nextLogs, 'REAL', sMsg, nextPlayer.day, now + 1);
    }

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  upgradeGear(
    state: GameSaveData,
    slot: 'weapon' | 'armor',
    now: number = Date.now(),
    rng: RandomFn = Math.random
  ): ActionResult {
    const equippedId = slot === 'weapon' ? state.player.weaponId : state.player.armorId;
    if (!equippedId) {
      return {
        state,
        ok: false,
        message: `Pasang ${slot === 'weapon' ? 'senjata' : 'zirah'} terlebih dahulu sebelum menempa.`,
      };
    }
    const spec = getGearUpgradeSpec(state.player, slot);
    if (!spec) {
      return {
        state,
        ok: false,
        message: `Perlengkapan ini sudah mencapai tingkat tempa maksimal (+${GameConfig.MAX_GEAR_UPGRADE_EXPANDED}).`,
      };
    }
    if (state.player.energy < spec.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${spec.energyCost} energi.` };
    }
    if (state.player.money < spec.moneyCost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(spec.moneyCost)}).` };
    }
    for (const ing of spec.ingredients) {
      if (getItemQuantity(state.inventory, ing.itemId) < ing.quantity) {
        const ingName = resolveItemById(ing.itemId)?.name ?? ing.itemId;
        return {
          state,
          ok: false,
          message: `Bahan tempa kurang: butuh ${ing.quantity}x ${ingName}.`,
        };
      }
    }

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    for (const ing of spec.ingredients) {
      nextInventory = addInventoryItem(nextInventory, ing.itemId, -ing.quantity);
    }

    const failedRoll = spec.failureRiskPct > 0 && rng() * 100 < spec.failureRiskPct;
    const resultTier = failedRoll ? spec.currentTier : spec.nextTier;

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - spec.energyCost),
      money: state.player.money - spec.moneyCost,
      weaponUpgrade: slot === 'weapon' ? resultTier : state.player.weaponUpgrade,
      armorUpgrade: slot === 'armor' ? resultTier : state.player.armorUpgrade,
    };

    const skillRes = applySkillXp(nextPlayer, 'crafting', failedRoll ? 12 : 22);
    nextPlayer = skillRes.player;

    const itemName = resolveItemById(equippedId)?.name ?? equippedId;
    const msg = failedRoll
      ? `Tempa gagal pada +${spec.nextTier} (risiko ${spec.failureRiskPct}%): ${itemName} tetap di +${spec.currentTier}.`
      : `Tempa berhasil! ${itemName} kini +${spec.nextTier} (+${spec.powerGain} kekuatan tambahan).`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const unlockToasts: string[] = [];
    if (skillRes.leveledUp) {
      const sMsg = `Keahlian Kerajinan naik ke Level ${skillRes.newLevel}!`;
      unlockToasts.push(sMsg);
      nextLogs = appendLog(nextLogs, 'REAL', sMsg, nextPlayer.day, now + 1);
    }

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  advanceDay(state: GameSaveData, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const prevDay = state.player.day;
    const nextDay = prevDay + 1;
    const homeBonus = getHomeBonuses(state.player);
    const relBenefits = getRelationshipBenefits(state.player);
    const maxHp = getPlayerMaxHp(state.player);
    const maxEnergy = getPlayerMaxEnergy(state.player);
    const nextEnergy = Math.min(
      maxEnergy,
      state.player.energy +
        GameConfig.NEXT_DAY_ENERGY_RESTORE +
        homeBonus.bedroomEnergyBonus +
        relBenefits.homeLivingEnergyBonus
    );
    const nextHp = Math.min(
      maxHp,
      state.player.hp + GameConfig.NEXT_DAY_HP_RESTORE + homeBonus.bedroomHpBonus + relBenefits.homeLivingHpBonus
    );

    const missedYesterday = state.player.lastActionDay < prevDay;
    const nextStreak = missedYesterday ? 0 : state.player.dailyStreak;

    const unlockToasts: string[] = [];
    let nextLogs = state.logs;
    let nextInventory = state.inventory.map((e) => ({ ...e }));
    let nextMoney = state.player.money;
    let totalEarned = state.player.totalMoneyEarned;
    let nextBankBalance = state.player.bankBalance ?? 0;
    let nextHome = {
      ...state.player.home,
      rooms: { ...(state.player.home?.rooms ?? { bedroom: 0, kitchen: 0, study: 0, storage: 0, garden: 0 }) },
      placedFurnitureIds: [...(state.player.home?.placedFurnitureIds ?? [])],
    };

    // 1. Process Businesses Passive Income & Upkeep (Franchise-scaled + Partner Help & capped at 25M/day)
    let grossBusinessIncome = 0;
    let businessUpkeep = 0;
    const franchiseLv = state.player.businessFranchiseLevel ?? 0;
    const businessBreakdown: DailyIncomeSummary['businessBreakdown'] = [];
    for (const biz of state.player.businesses ?? []) {
      const def = getBusinessDef(biz.id);
      const partnerBonusPct = relBenefits.businessBonusByBizId[biz.id] ?? 0;
      const finance = getBusinessDailyFinance(biz, franchiseLv, partnerBonusPct);
      grossBusinessIncome += finance.gross;
      businessUpkeep += finance.upkeep;
      businessBreakdown.push({
        id: biz.id,
        name: biz.customName || def?.name || biz.id,
        gross: finance.gross,
        upkeep: finance.upkeep,
        net: finance.net,
      });
    }
    const rawNetBusiness = grossBusinessIncome - businessUpkeep;
    const netBusinessIncome = Math.min(GameConfig.DAILY_PASSIVE_INCOME_CAP, rawNetBusiness);
    nextMoney = Math.max(0, nextMoney + netBusinessIncome);
    if (netBusinessIncome > 0) {
      totalEarned += netBusinessIncome;
    }

    // 2. Bank Daily Interest (capped)
    const bankCap = getEffectiveBankInterestCap(state.player);
    const bankInterest =
      nextBankBalance > 0
        ? Math.min(bankCap, Math.floor(nextBankBalance * GameConfig.BANK_DAILY_INTEREST_RATE))
        : 0;
    nextBankBalance += bankInterest;
    if (bankInterest > 0) {
      totalEarned += bankInterest;
    }

    // 3. Home 7-day Upkeep & Garden Herbs + Farm Herbs
    let homeUpkeepCharged = 0;
    const tierDef = getHomeTierDef(nextHome.tier);
    if (tierDef && nextDay % GameConfig.HOME_UPKEEP_INTERVAL_DAYS === 0) {
      if (nextMoney >= tierDef.weeklyUpkeep) {
        nextMoney -= tierDef.weeklyUpkeep;
        homeUpkeepCharged = tierDef.weeklyUpkeep;
        nextHome.upkeepPaidDay = nextDay;
        nextHome.upkeepUnpaid = false;
      } else {
        nextHome.upkeepUnpaid = true;
        unlockToasts.push(`Biaya perawatan rumah (${formatRupiah(tierDef.weeklyUpkeep)}) tertunggak! Bonus rumah nonaktif sementara.`);
      }
    }

    const activeGardenHerbs = !nextHome.upkeepUnpaid && nextHome.tier ? nextHome.rooms.garden : 0;
    const farmHerbs = getOwnedBusinessPerks(state.player).farmHerbsDaily;
    const gardenHerbsGained = activeGardenHerbs + farmHerbs;
    if (gardenHerbsGained > 0) {
      nextInventory = addInventoryItem(nextInventory, 'mat_forest_herb', gardenHerbsGained);
    }

    const summary: DailyIncomeSummary | null =
      businessBreakdown.length > 0 || bankInterest > 0 || homeUpkeepCharged > 0 || gardenHerbsGained > 0
        ? {
            day: nextDay,
            grossBusinessIncome,
            businessUpkeep,
            netBusinessIncome,
            bankInterest,
            homeUpkeepCharged,
            gardenHerbsGained,
            businessBreakdown,
          }
        : null;

    const baseMsg = `Memasuki Hari ke-${nextDay}. Energi pulih menjadi ${nextEnergy}/${maxEnergy}.`;
    nextLogs = appendLog(nextLogs, 'REAL', baseMsg, nextDay, now);

    if (summary) {
      const parts: string[] = [];
      if (businessBreakdown.length > 0) parts.push(`Usaha ${formatRupiah(netBusinessIncome)} bersih`);
      if (bankInterest > 0) parts.push(`Bunga Bank +${formatRupiah(bankInterest)}`);
      if (gardenHerbsGained > 0) parts.push(`+${gardenHerbsGained} Herba`);
      if (homeUpkeepCharged > 0) parts.push(`Perawatan Rumah -${formatRupiah(homeUpkeepCharged)}`);
      if (parts.length > 0) {
        nextLogs = appendLog(nextLogs, 'REAL', `Ringkasan Hari ke-${nextDay}: ${parts.join(' · ')}.`, nextDay, now + 1);
      }
    }

    if (prevDay < 5 && nextDay >= 5) {
      const unlockMsg = 'Terbuka: Pekerjaan baru "Kurir Ekspres" di Dunia Nyata!';
      unlockToasts.push(unlockMsg);
      nextLogs = appendLog(nextLogs, 'REAL', unlockMsg, nextDay, now + 2);
    }
    if (prevDay < 10 && nextDay >= 10) {
      const unlockMsg = 'Terbuka: Pekerjaan baru "Mentor & Tutor Privat" di Dunia Nyata!';
      unlockToasts.push(unlockMsg);
      nextLogs = appendLog(nextLogs, 'REAL', unlockMsg, nextDay, now + 3);
    }

    let pendingEvent: RandomEventDefinition | null = null;
    if (rng() < GameConfig.REAL_EVENT_CHANCE) {
      pendingEvent = pickRandomEvent('REAL', state.player.lastRealEventId, rng);
    } else if ((state.player.businesses?.length ?? 0) > 0 && rng() < GameConfig.BUSINESS_EVENT_CHANCE) {
      pendingEvent = pickBusinessEvent(state.player.lastRealEventId, rng);
    }

    const nextWeather = rollWeather(nextDay, rng);

    // 4. Daily Relationship Maintenance (decay after 7 ignored days, 14-day low affection departure, jealousy/clash conflicts)
    const relTick = processDailyRelationshipsAdvance(
      { ...state.player, home: nextHome },
      nextDay,
      nextLogs,
      unlockToasts,
      rng,
      now
    );
    nextLogs = relTick.logs;

    const nextPlayer: PlayerState = {
      ...state.player,
      day: nextDay,
      energy: nextEnergy,
      hp: nextHp,
      money: nextMoney,
      totalMoneyEarned: totalEarned,
      bankBalance: nextBankBalance,
      home: nextHome,
      lastDailyIncomeSummary: summary,
      mustRest: false,
      dailyStreak: nextStreak,
      pendingEventId: pendingEvent ? pendingEvent.id : state.player.pendingEventId,
      lastRealEventId: pendingEvent ? pendingEvent.id : state.player.lastRealEventId,
      bountyDay: nextDay,
      bounties: generateDailyBounties(nextDay),
      quickTaskDay: nextDay,
      quickTasks: generateQuickTasks(nextDay),
      dailyQuestsCompletedDay: nextDay,
      dailyQuestsCompletedIds: [],
      dailyEnergyConsumablesUsed: 0,
      dailyFieldRestUsed: 0,
      weather: nextWeather,
      relationships: relTick.relationships,
      dateDay: nextDay,
      datesTodayCount: 0,
      pendingRelationshipConflict: relTick.pendingConflict,
    };

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: baseMsg,
      pendingEvent,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  buyItem(state: GameSaveData, itemId: string, now: number = Date.now(), customPrice?: number): ActionResult {
    const item = resolveItemById(itemId);
    if (!item || item.type === 'loot' || item.type === 'material' || item.price <= 0) {
      return { state, ok: false, message: 'Barang tidak tersedia di toko.' };
    }
    const reqLv = item.requiredLevel ?? 1;
    if (state.player.heroLevel < reqLv) {
      return {
        state,
        ok: false,
        message: `Butuh Pahlawan Level ${reqLv} untuk membeli ${item.name}.`,
      };
    }
    if (!hasInventoryRoomForNewStack(state.inventory, state.player, item.id)) {
      return {
        state,
        ok: false,
        message: `Gudang inventori penuh (${getInventoryCapacity(state.player)} slot)! Jual barang atau perluas Ruang Gudang di Rumah.`,
      };
    }

    let computedPrice = item.price;
    if (item.effectType === 'ENERGY_CRYSTAL' && item.crystalTier) {
      computedPrice = getEnergyCrystalPrice(item.crystalTier, state.player.totalEnergyCrystalsUsed ?? 0);
    } else if (customPrice == null && (item.type === 'potion' || item.type === 'scroll')) {
      const herbDiscount = getOwnedBusinessPerks(state.player).potionScrollDiscountPct;
      if (herbDiscount > 0) {
        computedPrice = Math.max(1_000, Math.round((item.price * (100 - herbDiscount)) / 100 / 500) * 500);
      }
    }
    const finalPrice = customPrice ?? computedPrice;

    if (state.player.money < finalPrice) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup untuk membeli ${item.name} (${formatRupiah(finalPrice)}).`,
      };
    }

    const nextInventory = addInventoryItem(state.inventory, item.id, 1);
    const slot = getItemEquipSlot(item);
    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - finalPrice,
      weaponId: slot === 'weapon' && !state.player.weaponId ? item.id : state.player.weaponId,
      armorId: slot === 'armor' && !state.player.armorId ? item.id : state.player.armorId,
      accessoryId: slot === 'accessory' && !state.player.accessoryId ? item.id : state.player.accessoryId,
    };

    const autoEquipped =
      (slot === 'weapon' && nextPlayer.weaponId === item.id && state.player.weaponId !== item.id) ||
      (slot === 'armor' && nextPlayer.armorId === item.id && state.player.armorId !== item.id) ||
      (slot === 'accessory' && nextPlayer.accessoryId === item.id && state.player.accessoryId !== item.id);

    const msg = autoEquipped
      ? `Membeli ${item.name} (${formatRupiah(finalPrice)}) dan langsung dipakai.`
      : `Membeli ${item.name} seharga ${formatRupiah(finalPrice)}.`;

    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  buyMarketDeal(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const deals = getDailyMarketDeals(state.player.day);
    const deal = deals.find((d) => d.item.id === itemId);
    if (!deal) {
      return { state, ok: false, message: 'Promo pasar hari ini tidak tersedia untuk item tersebut.' };
    }
    const effectivePrice = getEffectiveMarketDealPrice(deal, state.player);
    const res = GameEngine.buyItem(state, itemId, now, effectivePrice);
    if (!res.ok) return res;

    const skillRes = applySkillXp(res.state.player, 'negotiation', 8);
    let nextLogs = res.state.logs;
    const unlockToasts = [...(res.unlockToasts ?? [])];
    if (skillRes.leveledUp) {
      const sMsg = `Keahlian Negosiasi naik ke Level ${skillRes.newLevel}!`;
      unlockToasts.push(sMsg);
      nextLogs = appendLog(nextLogs, 'REAL', sMsg, skillRes.player.day, now + 5);
    }
    return {
      ...res,
      message: `${res.message} (Diskon Pasar ${deal.discountPct}%)`,
      unlockToasts,
      state: {
        ...res.state,
        player: skillRes.player,
        logs: nextLogs,
      },
    };
  },

  equipItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = resolveItemById(itemId);
    const slot = item ? getItemEquipSlot(item) : null;
    if (!item || !slot) {
      return { state, ok: false, message: 'Item ini tidak dapat dipakai sebagai perlengkapan.' };
    }
    const reqLv = item.requiredLevel ?? 1;
    if (state.player.heroLevel < reqLv) {
      return {
        state,
        ok: false,
        message: `Butuh Pahlawan Level ${reqLv} untuk memakai ${item.name}.`,
      };
    }
    if (getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: 'Item tidak ada di inventori.' };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      weaponId: slot === 'weapon' ? item.id : state.player.weaponId,
      armorId: slot === 'armor' ? item.id : state.player.armorId,
      accessoryId: slot === 'accessory' ? item.id : state.player.accessoryId,
    };
    const nextMaxHp = getPlayerMaxHp(nextPlayer);
    if (nextPlayer.hp > nextMaxHp) {
      nextPlayer.hp = nextMaxHp;
    }

    const effectSummary =
      item.effectPreview ??
      (slot === 'weapon' ? `+${item.power} Serangan` : slot === 'armor' ? `+${item.power} Pertahanan` : item.description);
    const msg = `Memasang perlengkapan: ${item.name} (${effectSummary}).`;

    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  useItem(state: GameSaveData, itemId: string, now: number = Date.now(), targetRegionId?: string): ActionResult {
    const item = resolveItemById(itemId);
    if (!item || !isUsableItem(item)) {
      return { state, ok: false, message: 'Item ini tidak dapat digunakan.' };
    }
    if (getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: `Stok ${item.name} habis.` };
    }
    if (item.effectType === 'MAP_FRAGMENT') {
      const regionId =
        targetRegionId ??
        REGIONS.find((r) => state.player.heroLevel >= r.unlockLevel && !state.player.revealedHiddenRegions?.[r.id])?.id ??
        'reg_foggy_forest';
      return GameEngine.useMapFragment(state, regionId, now);
    }

    const maxHp = getPlayerMaxHp(state.player);
    const maxEnergy = getPlayerMaxEnergy(state.player);
    let nextPlayer: PlayerState = { ...state.player };
    let msg = '';
    const effType = item.effectType ?? (item.id === 'pot_healing' ? 'HEAL_HP' : 'FOCUS_WIN');
    const effVal = item.effectValue ?? item.power;

    if (effType === 'ENERGY_CRYSTAL') {
      const crystalTier = item.crystalTier ?? Math.max(1, Math.min(10, Number(item.id.replace('crys_energy_', '')) || 1));
      const usedForTier = nextPlayer.energyCrystalsUsed?.[crystalTier] ?? 0;
      if (usedForTier >= ScaleConfig.MAX_CRYSTALS_PER_TIER) {
        return {
          state,
          ok: false,
          message: `Batas maksimal ${ScaleConfig.MAX_CRYSTALS_PER_TIER} Kristal Energi Tier ${crystalTier} sudah tercapai.`,
        };
      }
      if (maxEnergy >= ScaleConfig.HARD_MAX_ENERGY_CAP) {
        return {
          state,
          ok: false,
          message: `Kapasitas Max Energi sudah mencapai batas maksimal (${ScaleConfig.HARD_MAX_ENERGY_CAP}).`,
        };
      }
      const totalUsed = nextPlayer.totalEnergyCrystalsUsed ?? 0;
      const activationCost = getCrystalActivationCost(crystalTier, totalUsed);
      if (nextPlayer.money < activationCost) {
        return {
          state,
          ok: false,
          message: `Butuh biaya aktivasi ${formatRupiah(activationCost)} untuk menyerap ${item.name}.`,
        };
      }
      const nextInventory = addInventoryItem(state.inventory, itemId, -1);
      const nextCrystalsMap = { ...(nextPlayer.energyCrystalsUsed ?? {}), [crystalTier]: usedForTier + 1 };
      nextPlayer = {
        ...nextPlayer,
        money: nextPlayer.money - activationCost,
        energyCrystalsUsed: nextCrystalsMap,
        totalEnergyCrystalsUsed: totalUsed + 1,
        permanentCrystalMaxEnergy: (nextPlayer.permanentCrystalMaxEnergy ?? 0) + effVal,
      };
      const updatedMaxEnergy = getPlayerMaxEnergy(nextPlayer);
      nextPlayer.energy = Math.min(updatedMaxEnergy, nextPlayer.energy + effVal);
      msg = `Menyerap ${item.name} (-${formatRupiah(activationCost)}): Max Energi permanen naik ke ${updatedMaxEnergy}/${ScaleConfig.HARD_MAX_ENERGY_CAP}!`;
      let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
      const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
      nextPlayer = streakRes.player;
      nextLogs = streakRes.logs;
      const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);
      return {
        ok: true,
        message: msg,
        unlockToasts: streakRes.unlockToasts,
        completedGoalTitles: goalRes.completedGoalTitles,
        endingTriggered: goalRes.endingTriggered,
        state: {
          ...state,
          player: goalRes.player,
          inventory: goalRes.inventory,
          logs: goalRes.logs,
        },
      };
    }

    const nextInventory = addInventoryItem(state.inventory, itemId, -1);

    const healBonusMult = 1 + getRelationshipBenefits(state.player).hpRecoveryBonusPct / 100;
    switch (effType) {
      case 'HEAL_HP': {
        const boostVal = Math.round(effVal * healBonusMult);
        const nextHp = Math.min(maxHp, nextPlayer.hp + boostVal);
        const healed = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          hp: nextHp,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg = `Menggunakan ${item.name}: memulihkan +${healed} HP (HP ${nextHp}/${maxHp}).`;
        break;
      }
      case 'HEAL_PCT_HP': {
        const baseAmount = Math.max(1, Math.round((maxHp * effVal) / 100));
        const amount = Math.round(baseAmount * healBonusMult);
        const nextHp = Math.min(maxHp, nextPlayer.hp + amount);
        const healed = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          hp: nextHp,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg = `Menggunakan ${item.name}: memulihkan +${healed} HP (${effVal}% Max HP).`;
        break;
      }
      case 'ANTIDOTE_CURE': {
        const boostVal = Math.round(effVal * healBonusMult);
        const nextHp = Math.min(maxHp, nextPlayer.hp + boostVal);
        const healed = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          hp: nextHp,
          mustRest: false,
        };
        msg = `Menggunakan ${item.name}: memulihkan +${healed} HP & menyembuhkan kelelahan tempur!`;
        break;
      }
      case 'RESTORE_ENERGY': {
        const usesToday = nextPlayer.dailyEnergyConsumablesUsed ?? 0;
        const factor = getEnergyConsumableDailySurchargeFactor(usesToday);
        const adjustedVal = usesToday > 0 ? Math.max(5, Math.round(effVal / factor)) : effVal;
        const nextEnergy = Math.min(maxEnergy, nextPlayer.energy + adjustedVal);
        const gained = nextEnergy - nextPlayer.energy;
        nextPlayer = {
          ...nextPlayer,
          energy: nextEnergy,
          dailyEnergyConsumablesUsed: usesToday + 1,
        };
        msg =
          usesToday > 0
            ? `Menggunakan ${item.name}: memulihkan +${gained} Energi (${nextEnergy}/${maxEnergy}, penalti pemakaian berulang harian).`
            : `Menggunakan ${item.name}: memulihkan +${gained} Energi (${nextEnergy}/${maxEnergy}).`;
        break;
      }
      case 'FOOD_ENERGY': {
        const usesToday = nextPlayer.dailyEnergyConsumablesUsed ?? 0;
        const factor = getEnergyConsumableDailySurchargeFactor(usesToday);
        const adjustedVal = usesToday > 0 ? Math.max(5, Math.round(effVal / factor)) : effVal;
        const nextEnergy = Math.min(maxEnergy, nextPlayer.energy + adjustedVal);
        const energyGain = nextEnergy - nextPlayer.energy;
        const hpBonus =
          item.id === 'food_bento'
            ? 10
            : item.id === 'food_artisan_pie'
              ? 15
              : item.id === 'food_cooked_meal'
                ? 20
                : item.id.startsWith('food_tier_meal_')
                  ? effVal
                  : 0;
        const nextHp = Math.min(maxHp, nextPlayer.hp + hpBonus);
        const hpGain = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          energy: nextEnergy,
          hp: nextHp,
          dailyEnergyConsumablesUsed: usesToday + 1,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg =
          hpBonus > 0
            ? `Menyantap ${item.name}: +${energyGain} Energi, +${hpGain} HP.`
            : `Menyantap ${item.name}: +${energyGain} Energi (${nextEnergy}/${maxEnergy}).`;
        break;
      }
      case 'FOCUS_WIN': {
        const bonusPct = Math.round(GameConfig.POTION_WIN_CHANCE_BONUS * 100);
        nextPlayer = { ...nextPlayer, activePotionAttackBonus: bonusPct };
        msg = `Menggunakan ${item.name}: +${bonusPct}% Peluang menang untuk 1 misi berikutnya!`;
        break;
      }
      case 'STRENGTH_TONIC': {
        nextPlayer = { ...nextPlayer, strengthTonicBonus: effVal };
        msg = `Menggunakan ${item.name}: +${effVal} Kekuatan Serangan untuk 1 misi berikutnya!`;
        break;
      }
      case 'LUCKY_CHARM': {
        nextPlayer = { ...nextPlayer, luckyCharmActive: true };
        msg = `Menggunakan ${item.name}: +15% Peluang Menang & +15% Jarahan pada misi berikutnya!`;
        break;
      }
      case 'REPAIR_KIT': {
        const nextHp = Math.min(maxHp, nextPlayer.hp + effVal);
        const nextEnergy = Math.min(maxEnergy, nextPlayer.energy + 20);
        nextPlayer = {
          ...nextPlayer,
          hp: nextHp,
          energy: nextEnergy,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg = `Menggunakan ${item.name}: +${nextHp - state.player.hp} HP & +${nextEnergy - state.player.energy} Energi!`;
        break;
      }
      case 'TELEPORT_SCROLL': {
        nextPlayer = { ...nextPlayer, teleportScrollActive: true };
        msg = `Menggunakan ${item.name}: Biaya energi misi berikutnya dipotong 50%!`;
        break;
      }
      case 'SHIELD_SURVIVE': {
        nextPlayer = { ...nextPlayer, shieldScrollActive: true };
        msg = `Menggunakan ${item.name}: Perlindungan aktif untuk menahan 1 kekalahan tanpa luka!`;
        break;
      }
      case 'TREASURE_LOOT': {
        nextPlayer = { ...nextPlayer, treasureScrollActive: true };
        msg = `Menggunakan ${item.name}: +50% Peluang jarahan aktif untuk misi berikutnya!`;
        break;
      }
      default:
        return { state, ok: false, message: 'Efek item belum tersedia.' };
    }

    const logWorld: WorldType = item.type === 'food' ? 'REAL' : 'FANTASY';
    let nextLogs = appendLog(state.logs, logWorld, msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  usePotion(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    return GameEngine.useItem(state, itemId, now);
  },

  sellItem(state: GameSaveData, itemId: string, sellAll: boolean = false, now: number = Date.now()): ActionResult {
    const item = resolveItemById(itemId);
    const qty = getItemQuantity(state.inventory, itemId);
    if (!item || qty <= 0) {
      return { state, ok: false, message: 'Item tidak ditemukan di inventori.' };
    }
    if (item.sellValue <= 0) {
      return { state, ok: false, message: 'Item ini tidak memiliki nilai jual.' };
    }

    const sellCount = sellAll ? qty : 1;
    const nextInventory = addInventoryItem(state.inventory, itemId, -sellCount);
    const remainingQty = qty - sellCount;
    const unitPrice = getEffectiveLootSellValue(item, state.player);
    const earned = unitPrice * sellCount;

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + earned,
      totalMoneyEarned: state.player.totalMoneyEarned + earned,
      weaponId: state.player.weaponId === itemId && remainingQty <= 0 ? null : state.player.weaponId,
      armorId: state.player.armorId === itemId && remainingQty <= 0 ? null : state.player.armorId,
      accessoryId: state.player.accessoryId === itemId && remainingQty <= 0 ? null : state.player.accessoryId,
    };
    const nextMaxHp = getPlayerMaxHp(nextPlayer);
    if (nextPlayer.hp > nextMaxHp) {
      nextPlayer.hp = nextMaxHp;
    }

    const msg = `Menjual ${sellCount}× ${item.name} seharga ${formatRupiah(earned)}.`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  sellLootOnline(state: GameSaveData, itemId: string, sellAll: boolean = false, now: number = Date.now()): ActionResult {
    const item = resolveItemById(itemId);
    const qty = getItemQuantity(state.inventory, itemId);
    if (!item || qty <= 0 || (item.type !== 'loot' && item.type !== 'material')) {
      return { state, ok: false, message: 'Hanya jarahan atau bahan yang dapat dijual di pasar online.' };
    }

    const sellCount = sellAll ? qty : 1;
    const nextInventory = addInventoryItem(state.inventory, itemId, -sellCount);
    const priceInfo = getOnlinePriceInfo(item, state.player);
    const earned = priceInfo.unitPrice * sellCount;
    const xpGain = Math.min(24, sellCount * 8);

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + earned,
      totalMoneyEarned: state.player.totalMoneyEarned + earned,
    };
    const skillRes = applySkillXp(nextPlayer, 'negotiation', xpGain);
    nextPlayer = skillRes.player;

    const trendLabel = priceInfo.trend === 'UP' ? 'Harga Tinggi' : priceInfo.trend === 'DOWN' ? 'Harga Turun' : 'Harga Normal';
    const msg = `Jual Online ${sellCount}× ${item.name} (${trendLabel}): +${formatRupiah(earned)} (+${xpGain} XP Negosiasi).`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const unlockToasts: string[] = [];
    if (skillRes.leveledUp) {
      const sMsg = `Keahlian Negosiasi naik ke Level ${skillRes.newLevel}!`;
      unlockToasts.push(sMsg);
      nextLogs = appendLog(nextLogs, 'REAL', sMsg, nextPlayer.day, now + 1);
    }

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  runQuest(state: GameSaveData, questId: string, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const quest = resolveQuestById(questId, state.player);
    if (!quest) {
      return { state, ok: false, message: 'Misi tidak ditemukan.' };
    }
    if (state.player.mustRest || state.player.hp < GameConfig.MIN_HP_TO_QUEST) {
      return {
        state,
        ok: false,
        message: 'Pahlawan terluka! Istirahat di Dunia Nyata atau gunakan Ramuan Penyembuh terlebih dahulu.',
      };
    }
    const access = getQuestAccessStatus(quest, state.player);
    if (!access.unlocked) {
      return {
        state,
        ok: false,
        message: access.reason ?? `Misi ${quest.name} belum terbuka.`,
      };
    }
    const energyCost = state.player.teleportScrollActive ? Math.max(5, Math.ceil(quest.energyCost * 0.5)) : quest.energyCost;
    if (state.player.energy < energyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${energyCost} energi untuk ${quest.name}.`,
      };
    }

    const heroPower = getHeroPower(state.player);
    const questTarget = getQuestTargetDifficulty(quest, state.player);
    const hasPotionBonus = state.player.activePotionAttackBonus > 0;
    const accLuckPct = getAccessoryLuckBonus(state.player);
    const extraWinPct = getPlayerQuestExtraWinBonusPct(state.player);
    const winChance = calculateWinChance(
      heroPower,
      questTarget,
      hasPotionBonus,
      accLuckPct,
      extraWinPct
    );
    const won = rng() <= winChance;

    const shieldWasActive = state.player.shieldScrollActive;
    const treasureWasActive = state.player.treasureScrollActive;
    const luckyCharmWasActive = state.player.luckyCharmActive;
    const mealHpBuff = state.player.mealHpBuff ?? 0;
    const libraryXpBonusPct = state.player.libraryXpBonusPct ?? 0;
    const charityBonusPct = state.player.charityRepBonusPct ?? 0;
    const shieldTriggered = !won && shieldWasActive;

    const prevMealRem = state.player.mealBuffQuestsRemaining ?? (state.player.mealWinBonusPct > 0 || state.player.mealHpBuff > 0 ? 1 : 0);
    const nextMealRem = Math.max(0, prevMealRem - 1);

    let nextInventory = [...state.inventory.map((e) => ({ ...e }))];
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - energyCost),
      activePotionAttackBonus: 0,
      strengthTonicBonus: 0,
      luckyCharmActive: false,
      teleportScrollActive: false,
      shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
      treasureScrollActive: false,
      mealBuffQuestsRemaining: nextMealRem,
      mealWinBonusPct: nextMealRem > 0 ? state.player.mealWinBonusPct : 0,
      mealHpBuff: nextMealRem > 0 ? state.player.mealHpBuff : 0,
      libraryXpBonusPct: 0,
      questsWon: state.player.questsWon + (won ? 1 : 0),
      lastCompletedQuestId: quest.id,
    };

    const relBenefits = getRelationshipBenefits(state.player);
    const armorReduction =
      Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2) +
      Math.floor(relBenefits.defenseBonus * 0.15);
    const companionDr = getActiveCompanion(state.player)?.damageReduction ?? 0;
    const rawDamage = won
      ? quest.minWinDamage + Math.floor(rng() * (quest.maxWinDamage - quest.minWinDamage + 1))
      : quest.minLossDamage + Math.floor(rng() * (quest.maxLossDamage - quest.minLossDamage + 1));
    const afterArmorDamage = Math.max(2, rawDamage - armorReduction - companionDr);
    const damageTaken = shieldTriggered ? 0 : Math.max(0, afterArmorDamage - mealHpBuff);

    const bossTier = quest.difficulty === 'BOSS' ? (quest.bossTier ?? 1) : 0;
    const baseXp = won ? quest.xpReward : Math.floor(quest.xpReward * 0.25);
    const companionXpPct = getActiveCompanion(state.player)?.xpPctBonus ?? 0;
    const studyXpPct = getHomeBonuses(state.player).studyXpPct;
    const nightXpPct = state.player.timeOfDay === 'NIGHT' ? 25 : 0;
    const homeComfortXp = getHomeBonuses(state.player).comfortBonusPct;
    const partnerMageXpPct = relBenefits.xpBonusPct;
    const totalXpMult =
      1 +
      (libraryXpBonusPct +
        companionXpPct +
        studyXpPct +
        nightXpPct +
        homeComfortXp +
        charityBonusPct +
        partnerMageXpPct) /
        100;
    const xpGained = Math.round(baseXp * totalXpMult);

    let lootDropped: Item | null = null;
    let bonusLoot: Item | null = null;
    let rareLootDropped: Item | null = null;
    const gainedNames: string[] = [];
    const unlockToasts: string[] = [];

    if (won) {
      nextPlayer.completedQuestIds = { ...(nextPlayer.completedQuestIds ?? {}), [quest.id]: true };

      if (quest.regionId) {
        nextPlayer.regionReputation = {
          ...(nextPlayer.regionReputation ?? {}),
          [quest.regionId]: (nextPlayer.regionReputation?.[quest.regionId] ?? 0) + 12,
        };
      }

      if (quest.isDaily && !(nextPlayer.dailyQuestsCompletedIds ?? []).includes(quest.id)) {
        nextPlayer.dailyQuestsCompletedDay = nextPlayer.day;
        nextPlayer.dailyQuestsCompletedIds = [...(nextPlayer.dailyQuestsCompletedIds ?? []), quest.id];
        if (quest.dailyBonusMoney) {
          nextPlayer.money += quest.dailyBonusMoney;
          nextPlayer.totalMoneyEarned += quest.dailyBonusMoney;
          unlockToasts.push(`Bonus Misi Harian: +${formatRupiah(quest.dailyBonusMoney)}!`);
        }
      }

      if (quest.chainFinalRewardMoney || quest.chainFinalRewardItemId) {
        if (quest.chainFinalRewardMoney) {
          nextPlayer.money += quest.chainFinalRewardMoney;
          nextPlayer.totalMoneyEarned += quest.chainFinalRewardMoney;
        }
        if (quest.chainFinalRewardItemId) {
          nextInventory = addInventoryItem(nextInventory, quest.chainFinalRewardItemId, 1);
          const cItem = resolveItemById(quest.chainFinalRewardItemId);
          if (cItem) gainedNames.push(`${cItem.name} [RANTAI]`);
        }
        unlockToasts.push(`Rantai Misi Selesai! Hadiah akhir diterima.`);
      }

      if (quest.lootPool.length > 0) {
        const lootId = quest.lootPool[Math.floor(rng() * quest.lootPool.length)] ?? quest.lootPool[0];
        lootDropped = resolveItemById(lootId);
        if (lootDropped) {
          nextInventory = addInventoryItem(nextInventory, lootDropped.id, 1);
          gainedNames.push(lootDropped.name);
        }

        const accLootChance = getAccessoryLootBonus(state.player) / 100;
        const scrollLootChance = treasureWasActive ? GameConfig.TREASURE_SCROLL_LOOT_BONUS : 0;
        const setLootChance = getEquippedSetBonuses(state.player).lootPct / 100;
        const compLootChance = (getActiveCompanion(state.player)?.lootPctBonus ?? 0) / 100;
        const charmLootChance = luckyCharmWasActive ? 0.15 : 0;
        const extraDropChance = accLootChance + scrollLootChance + setLootChance + compLootChance + charmLootChance;

        if (extraDropChance > 0 && rng() < extraDropChance) {
          const extraId = quest.lootPool[Math.floor(rng() * quest.lootPool.length)] ?? quest.lootPool[0];
          const extraItem = resolveItemById(extraId);
          if (extraItem) {
            nextInventory = addInventoryItem(nextInventory, extraItem.id, 1);
            bonusLoot = extraItem;
            gainedNames.push(extraItem.name);
          }
        }

        if (quest.rareDropId) {
          const baseRareChance = quest.rareDropChance ?? GameConfig.DEFAULT_RARE_DROP_CHANCE;
          const nightRareMult = state.player.timeOfDay === 'NIGHT' ? 1.5 : 1;
          const fogRareBonus = getWeatherMeta(state.player.weather ?? 'CLEAR').rareBonusPct / 100;
          const effectiveRareChance = baseRareChance * (1 + extraDropChance + fogRareBonus) * nightRareMult;
          if (rng() < effectiveRareChance) {
            const rareItem = resolveItemById(quest.rareDropId);
            if (rareItem) {
              nextInventory = addInventoryItem(nextInventory, rareItem.id, 1);
              rareLootDropped = rareItem;
              gainedNames.push(`${rareItem.name} [LANGKA]`);
            }
          }
        }
      }

      if (quest.difficulty === 'BOSS') {
        nextInventory = addInventoryItem(nextInventory, 'pot_healing', 1);
        const bossPot = resolveItemById('pot_healing');
        if (bossPot) {
          if (!bonusLoot) bonusLoot = bossPot;
          gainedNames.push(bossPot.name);
        }
        nextPlayer.lastBossClearedTier = Math.max(nextPlayer.lastBossClearedTier, bossTier);
        if (quest.regionId) {
          nextPlayer.regionBossCleared = {
            ...(nextPlayer.regionBossCleared ?? {}),
            [quest.regionId]: true,
          };
        }
      }
    }

    const hpAfterBattle = Math.max(0, nextPlayer.hp - damageTaken);
    const mustRestAfterBattle = shieldTriggered ? false : !won || hpAfterBattle < GameConfig.MIN_HP_TO_QUEST;
    nextPlayer = {
      ...nextPlayer,
      hp: hpAfterBattle,
      mustRest: mustRestAfterBattle,
    };

    const leveled = applyXpAndLevelUp(nextPlayer, xpGained);
    nextPlayer = leveled.player;
    if (leveled.leveledUp && won) {
      nextPlayer.mustRest = false;
    }

    let pendingEvent: RandomEventDefinition | null = null;
    if (rng() < GameConfig.FANTASY_EVENT_CHANCE) {
      pendingEvent = pickRandomEvent('FANTASY', nextPlayer.lastFantasyEventId, rng);
      if (pendingEvent) {
        nextPlayer.pendingEventId = pendingEvent.id;
        nextPlayer.lastFantasyEventId = pendingEvent.id;
      }
    }

    const lootSummary = gainedNames.length > 0 ? gainedNames.join(', ') : 'Tidak ada';
    const baseFlavor = ENEMY_FLAVOR_TEXT[quest.enemyType][won ? 'win' : 'lose'];
    const flavorText = shieldTriggered
      ? `${baseFlavor} Namun Gulungan Perisai Ajaib menyelamatkanmu tanpa goresan sedikit pun!`
      : baseFlavor;

    const report: BattleReport = {
      id: `battle_${now}_${Math.floor(Math.random() * 100_000)}`,
      day: nextPlayer.day,
      questId: quest.id,
      questName: quest.name,
      enemies: quest.enemies,
      enemyType: quest.enemyType,
      flavorText,
      difficulty: quest.difficulty,
      won,
      heroPower,
      questTarget,
      winChancePercent: Math.round(winChance * 100),
      damageTaken,
      xpGained,
      leveledUp: leveled.leveledUp,
      newLevel: nextPlayer.heroLevel,
      lootDropped,
      bonusLoot,
      rareLootDropped,
      shieldTriggered,
      lootSummary,
      fantasyEventText: pendingEvent ? `Kejadian di jalan: ${pendingEvent.title}` : null,
      timestamp: now,
    };

    const resultSummary = won
      ? `Menang di ${quest.name}! Terima ${damageTaken} kerusakan, +${xpGained} XP${gainedNames.length > 0 ? `, dapat ${gainedNames.join(', ')}` : ''}.`
      : shieldTriggered
        ? `Tertahan di ${quest.name}, tetapi Gulungan Perisai melindungimu (0 kerusakan, +${xpGained} XP).`
        : `Kalah di ${quest.name}! Terima ${damageTaken} kerusakan, +${xpGained} XP. Pahlawan perlu istirahat.`;

    let nextLogs = appendLog(state.logs, 'FANTASY', resultSummary, nextPlayer.day, now);
    unlockToasts.push(...leveled.unlockToasts);

    if (leveled.leveledUp) {
      nextLogs = appendLog(
        nextLogs,
        'FANTASY',
        `Naik Level! Pahlawan kini Level ${nextPlayer.heroLevel} (Serangan ${nextPlayer.attack}, Pertahanan ${nextPlayer.defense}).`,
        nextPlayer.day,
        now + 1
      );
    }
    for (const toast of leveled.unlockToasts) {
      nextLogs = appendLog(nextLogs, 'FANTASY', toast, nextPlayer.day, now + 2);
    }

    if (won) {
      const bestiaryRes = recordEnemyDefeatAndBounties(
        nextPlayer,
        quest.enemyType,
        { wonQuest: true },
        nextLogs,
        now
      );
      nextPlayer = bestiaryRes.player;
      nextLogs = bestiaryRes.logs;
      unlockToasts.push(...bestiaryRes.unlockToasts);
    }

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);
    const nextBattleHistory = [report, ...(state.battleHistory ?? [])].slice(0, GameConfig.MAX_BATTLE_HISTORY);

    return {
      ok: true,
      message: resultSummary,
      battleReport: report,
      pendingEvent,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
        lastBattleReport: report,
        battleHistory: nextBattleHistory,
      },
    };
  },

  exploreRegion(state: GameSaveData, regionId: string, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const region = REGION_MAP[regionId];
    if (!region) {
      return { state, ok: false, message: 'Wilayah tidak ditemukan.' };
    }
    if (state.player.heroLevel < region.unlockLevel) {
      return {
        state,
        ok: false,
        message: `Wilayah ${region.name} terbuka pada Level Pahlawan ${region.unlockLevel}.`,
      };
    }
    if (state.player.energy < region.exploreEnergyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${region.exploreEnergyCost} energi untuk menjelajahi ${region.name}.`,
      };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - region.exploreEnergyCost),
    };
    let nextInventory = state.inventory.map((e) => ({ ...e }));
    let nextLogs = state.logs;
    const unlockToasts: string[] = [];

    const weatherMeta = getWeatherMeta(state.player.weather ?? 'CLEAR');
    const roll = rng();
    let outcomeType: ExploreOutcome['type'];
    let progressGain = 15;
    let title = '';
    let description = '';
    let defeatedEnemy: EnemyType | null = null;
    let pendingEvent: RandomEventDefinition | null = null;

    if (roll < 0.35) {
      outcomeType = 'MATERIAL';
      progressGain = 20;
      const matId = region.materialIds[Math.floor(rng() * region.materialIds.length)] ?? region.materialIds[0];
      const bonusRoll = rng() < 0.35 + weatherMeta.materialBonusChance ? 2 : 1;
      nextInventory = addInventoryItem(nextInventory, matId, bonusRoll);
      const matName = resolveItemById(matId)?.name ?? matId;
      title = 'Menemukan Bahan Alkimia & Tempa';
      description = `Kamu mengumpulkan ${bonusRoll}× ${matName} di ${region.name}.`;
    } else if (roll < 0.63) {
      outcomeType = 'ENEMY';
      progressGain = 25;
      const enemy = region.enemyTypes[Math.floor(rng() * region.enemyTypes.length)] ?? region.enemyTypes[0];
      defeatedEnemy = enemy;
      const xpGain = 18 + region.unlockLevel * 4;
      const matId = region.materialIds[0];
      if (matId) {
        nextInventory = addInventoryItem(nextInventory, matId, 1);
      }
      const leveled = applyXpAndLevelUp(nextPlayer, xpGain);
      nextPlayer = leveled.player;
      unlockToasts.push(...leveled.unlockToasts);
      const matName = resolveItemById(matId)?.name ?? 'Bahan';
      title = `Penghadangan ${ENEMY_LABELS[enemy]}`;
      description = `Kamu mengalahkan ${ENEMY_LABELS[enemy]} liar di ${region.name} (+${xpGain} XP, +1 ${matName}).`;
    } else if (roll < 0.78) {
      outcomeType = 'EVENT';
      progressGain = 20;
      pendingEvent = pickRandomEvent('FANTASY', nextPlayer.lastFantasyEventId, rng);
      if (pendingEvent) {
        nextPlayer.pendingEventId = pendingEvent.id;
        nextPlayer.lastFantasyEventId = pendingEvent.id;
      }
      title = 'Peristiwa Tak Terduga';
      description = pendingEvent
        ? `Bertemu kejadian: ${pendingEvent.title}.`
        : 'Suasana kabut berubah misterius di sepanjang jalur.';
    } else if (roll < 0.9) {
      outcomeType = 'HIDDEN_PATH';
      progressGain = 35;
      const foundMoney = 15_000 + region.unlockLevel * 3_000;
      const xpGain = 22 + region.unlockLevel * 3;
      nextPlayer.money += foundMoney;
      nextPlayer.totalMoneyEarned += foundMoney;
      nextPlayer.revealedHiddenRegions = { ...(nextPlayer.revealedHiddenRegions ?? {}), [regionId]: true };
      const leveled = applyXpAndLevelUp(nextPlayer, xpGain);
      nextPlayer = leveled.player;
      unlockToasts.push(...leveled.unlockToasts);
      title = 'Jalur Rahasia Terbuka!';
      description = `Menemukan jalan pintas kuno & lokasi tersembunyi (+${formatRupiah(foundMoney)}, +${xpGain} XP, +35% peta).`;
    } else {
      outcomeType = 'NOTHING';
      progressGain = 15;
      title = 'Patroli Tenang';
      description = `Area ${region.name} tampak sepi, namun pemetaan wilayah tetap bertambah +15%.`;
    }

    const prevProg = nextPlayer.regionProgress?.[regionId] ?? 0;
    const totalProgressGain = progressGain + weatherMeta.exploreProgressBonus;
    const nextProg = Math.min(100, prevProg + totalProgressGain);
    nextPlayer.regionProgress = {
      ...nextPlayer.regionProgress,
      [regionId]: nextProg,
    };
    nextPlayer.regionReputation = {
      ...(nextPlayer.regionReputation ?? {}),
      [regionId]: (nextPlayer.regionReputation?.[regionId] ?? 0) + 8,
    };

    const regionCompletedNow = prevProg < 100 && nextProg >= 100;
    if (regionCompletedNow) {
      nextPlayer.money += region.exploreBonusMoney;
      nextPlayer.totalMoneyEarned += region.exploreBonusMoney;
      nextInventory = addInventoryItem(nextInventory, region.exploreBonusItemId, 1);
      const bonusItemName = resolveItemById(region.exploreBonusItemId)?.name ?? region.exploreBonusItemId;
      const completeMsg = `Peta ${region.name} 100%! Bos Wilayah "${region.bossName}" terbuka + hadiah ${formatRupiah(region.exploreBonusMoney)} & 1× ${bonusItemName}!`;
      unlockToasts.push(completeMsg);
      nextLogs = appendLog(nextLogs, 'FANTASY', completeMsg, nextPlayer.day, now + 2);
    }

    const bestiaryRes = recordEnemyDefeatAndBounties(
      nextPlayer,
      defeatedEnemy,
      { explored: true },
      nextLogs,
      now
    );
    nextPlayer = bestiaryRes.player;
    nextLogs = bestiaryRes.logs;
    unlockToasts.push(...bestiaryRes.unlockToasts);

    const logMsg = `Jelajah ${region.name} (${title}): ${description}`;
    nextLogs = appendLog(nextLogs, 'FANTASY', logMsg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: description,
      pendingEvent,
      exploreOutcome: {
        type: outcomeType,
        title,
        description,
        progressGain,
        regionCompletedNow,
      },
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  visitRegionLocation(
    state: GameSaveData,
    regionId: string,
    locationId: string,
    rng: RandomFn = Math.random,
    now: number = Date.now()
  ): ActionResult {
    const region = REGION_MAP[regionId];
    const location = region?.locations?.find((l) => l.id === locationId);
    if (!region || !location) {
      return { state, ok: false, message: 'Lokasi tidak ditemukan.' };
    }
    if (state.player.heroLevel < region.unlockLevel) {
      return { state, ok: false, message: `Wilayah ${region.name} terbuka pada Level ${region.unlockLevel}.` };
    }
    const progress = state.player.regionProgress?.[regionId] ?? 0;
    const revealed = Boolean(state.player.revealedHiddenRegions?.[regionId]);
    if (location.isHidden && !revealed && progress < 60) {
      return {
        state,
        ok: false,
        message: 'Lokasi tersembunyi! Capai 60% eksplorasi wilayah atau gunakan Fragmen Peta Rahasia.',
      };
    }
    if (state.player.energy < location.energyCost) {
      return { state, ok: false, message: `Butuh ${location.energyCost} energi mengunjungi ${location.name}.` };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: state.player.energy - location.energyCost,
      visitedLocations: { ...(state.player.visitedLocations ?? {}), [location.id]: true },
      regionProgress: {
        ...state.player.regionProgress,
        [regionId]: Math.min(100, progress + 12),
      },
      regionReputation: {
        ...(state.player.regionReputation ?? {}),
        [regionId]: (state.player.regionReputation?.[regionId] ?? 0) + 15,
      },
    };
    let nextInventory = state.inventory.map((e) => ({ ...e }));
    const maxHp = getPlayerMaxHp(nextPlayer);
    const unlockToasts: string[] = [];
    let outcomeDesc = '';

    switch (location.type) {
      case 'SHRINE': {
        const xp = 20 + region.unlockLevel * 4;
        nextPlayer.hp = Math.min(maxHp, nextPlayer.hp + 15);
        const leveled = applyXpAndLevelUp(nextPlayer, xp);
        nextPlayer = leveled.player;
        unlockToasts.push(...leveled.unlockToasts);
        outcomeDesc = `Kuil ${location.name}: +15 HP pulih & +${xp} XP (+15 Reputasi)!`;
        break;
      }
      case 'CAVE': {
        const matId = region.materialIds[Math.floor(rng() * region.materialIds.length)] ?? region.materialIds[0];
        nextInventory = addInventoryItem(nextInventory, matId, 2);
        const matName = resolveItemById(matId)?.name ?? matId;
        outcomeDesc = `Gua ${location.name}: Menemukan 2× ${matName} (+15 Reputasi)!`;
        break;
      }
      case 'VILLAGE': {
        const money = 22_000 + region.unlockLevel * 3_500;
        nextPlayer.money += money;
        nextPlayer.totalMoneyEarned += money;
        outcomeDesc = `Desa ${location.name}: Jasa bantu warga +${formatRupiah(money)} (+15 Reputasi)!`;
        break;
      }
      case 'CAMP': {
        const xp = 18 + region.unlockLevel * 3;
        nextPlayer.energy = Math.min(getPlayerMaxEnergy(nextPlayer), nextPlayer.energy + 6);
        const leveled = applyXpAndLevelUp(nextPlayer, xp);
        nextPlayer = leveled.player;
        unlockToasts.push(...leveled.unlockToasts);
        outcomeDesc = `Kemah ${location.name}: Latihan ringan +${xp} XP & +6 Energi (+15 Reputasi)!`;
        break;
      }
      case 'RUIN': {
        const matId = region.materialIds[1] ?? region.materialIds[0];
        nextInventory = addInventoryItem(nextInventory, matId, 1);
        const bonusMoney = 16_000 + region.unlockLevel * 2_500;
        nextPlayer.money += bonusMoney;
        nextPlayer.totalMoneyEarned += bonusMoney;
        const matName = resolveItemById(matId)?.name ?? matId;
        outcomeDesc = `Reruntuhan ${location.name}: +1 ${matName} & +${formatRupiah(bonusMoney)} (+15 Reputasi)!`;
        break;
      }
      case 'HIDDEN': {
        nextPlayer.revealedHiddenRegions = { ...(nextPlayer.revealedHiddenRegions ?? {}), [regionId]: true };
        const xp = 35 + region.unlockLevel * 5;
        const money = 35_000 + region.unlockLevel * 5_000;
        nextPlayer.money += money;
        nextPlayer.totalMoneyEarned += money;
        nextInventory = addInventoryItem(nextInventory, 'pot_fury', 1);
        const leveled = applyXpAndLevelUp(nextPlayer, xp);
        nextPlayer = leveled.player;
        unlockToasts.push(...leveled.unlockToasts);
        outcomeDesc = `Lokasi Rahasia ${location.name}: +${formatRupiah(money)}, +${xp} XP & 1× Eliksir Fokus!`;
        break;
      }
    }

    let nextLogs = appendLog(state.logs, 'FANTASY', outcomeDesc, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: outcomeDesc,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  useMapFragment(state: GameSaveData, regionId: string, now: number = Date.now()): ActionResult {
    const region = REGION_MAP[regionId];
    if (!region) {
      return { state, ok: false, message: 'Wilayah tujuan tidak ditemukan.' };
    }
    if (getItemQuantity(state.inventory, 'item_map_fragment') <= 0) {
      return { state, ok: false, message: 'Kamu tidak memiliki Fragmen Peta Rahasia.' };
    }
    if (state.player.heroLevel < region.unlockLevel) {
      return { state, ok: false, message: `Wilayah ${region.name} belum terbuka.` };
    }

    const nextInventory = addInventoryItem(state.inventory, 'item_map_fragment', -1);
    const prevProg = state.player.regionProgress?.[regionId] ?? 0;
    const nextProg = Math.min(100, prevProg + 20);
    let nextPlayer: PlayerState = {
      ...state.player,
      revealedHiddenRegions: { ...(state.player.revealedHiddenRegions ?? {}), [regionId]: true },
      regionProgress: { ...state.player.regionProgress, [regionId]: nextProg },
    };

    const msg = `Fragmen Peta menyingkap lokasi & misi tersembunyi di ${region.name} (+20% progres peta)!`;
    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  claimReputationMilestone(state: GameSaveData, regionId: string, now: number = Date.now()): ActionResult {
    const region = REGION_MAP[regionId];
    if (!region) return { state, ok: false, message: 'Wilayah tidak ditemukan.' };
    if (state.player.regionRepMilestonesClaimed?.[regionId]) {
      return { state, ok: false, message: 'Hadiah reputasi wilayah ini sudah diklaim.' };
    }
    const rep = state.player.regionReputation?.[regionId] ?? 0;
    if (rep < GameConfig.REGION_REP_MILESTONE) {
      return {
        state,
        ok: false,
        message: `Butuh ${GameConfig.REGION_REP_MILESTONE} Reputasi di ${region.name} (saat ini ${rep}).`,
      };
    }

    const rewardMoney = 50_000 + region.unlockLevel * 5_000;
    const nextInventory = addInventoryItem(state.inventory, 'scr_treasure', 1);
    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + rewardMoney,
      totalMoneyEarned: state.player.totalMoneyEarned + rewardMoney,
      regionRepMilestonesClaimed: { ...(state.player.regionRepMilestonesClaimed ?? {}), [regionId]: true },
    };
    const msg = `Reputasi ${region.name} dihargai! Menerima ${formatRupiah(rewardMoney)} & 1× Gulungan Pemburu Harta.`;
    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  challengeRegionalBoss(state: GameSaveData, regionId: string, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const region = REGION_MAP[regionId];
    if (!region) {
      return { state, ok: false, message: 'Wilayah tidak ditemukan.' };
    }
    const progress = state.player.regionProgress?.[regionId] ?? 0;
    if (progress < 100) {
      return { state, ok: false, message: `Selesaikan eksplorasi ${region.name} hingga 100% terlebih dahulu.` };
    }
    if (state.player.mustRest || state.player.hp < GameConfig.MIN_HP_TO_QUEST) {
      return { state, ok: false, message: 'Pahlawan terluka! Istirahat atau gunakan Ramuan Penyembuh terlebih dahulu.' };
    }
    const energyCost = 25;
    if (state.player.energy < energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${energyCost} energi melawan ${region.bossName}.` };
    }

    const heroPower = getHeroPower(state.player);
    const hasPotionBonus = state.player.activePotionAttackBonus > 0;
    const accLuckPct = getAccessoryLuckBonus(state.player);
    const extraWinPct = getPlayerQuestExtraWinBonusPct(state.player);
    const winChance = calculateWinChance(
      heroPower,
      region.bossDifficulty,
      hasPotionBonus,
      accLuckPct,
      extraWinPct
    );
    const won = rng() <= winChance;

    const shieldWasActive = state.player.shieldScrollActive;
    const shieldTriggered = !won && shieldWasActive;
    const mealHpBuff = state.player.mealHpBuff ?? 0;
    const libraryXpBonusPct = state.player.libraryXpBonusPct ?? 0;

    const prevMealRem = state.player.mealBuffQuestsRemaining ?? (state.player.mealWinBonusPct > 0 || state.player.mealHpBuff > 0 ? 1 : 0);
    const nextMealRem = Math.max(0, prevMealRem - 1);

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - energyCost),
      activePotionAttackBonus: 0,
      strengthTonicBonus: 0,
      luckyCharmActive: false,
      teleportScrollActive: false,
      shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
      treasureScrollActive: false,
      mealBuffQuestsRemaining: nextMealRem,
      mealWinBonusPct: nextMealRem > 0 ? state.player.mealWinBonusPct : 0,
      mealHpBuff: nextMealRem > 0 ? state.player.mealHpBuff : 0,
      libraryXpBonusPct: 0,
      questsWon: state.player.questsWon + (won ? 1 : 0),
    };

    const rawDamage = won ? 18 : 48;
    const armorReduction = Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2);
    const afterArmor = Math.max(4, rawDamage - armorReduction);
    const damageTaken = shieldTriggered ? 0 : Math.max(0, afterArmor - mealHpBuff);
    const baseXp = won ? region.bossXpReward : Math.floor(region.bossXpReward * 0.25);
    const xpGained = libraryXpBonusPct > 0 ? Math.round(baseXp * (1 + libraryXpBonusPct / 100)) : baseXp;

    let lootDropped: Item | null = null;
    if (won) {
      nextInventory = addInventoryItem(nextInventory, region.bossLootId, 1);
      lootDropped = resolveItemById(region.bossLootId);
      nextPlayer.regionBossCleared = {
        ...nextPlayer.regionBossCleared,
        [regionId]: true,
      };
      nextPlayer.regionReputation = {
        ...(nextPlayer.regionReputation ?? {}),
        [regionId]: (nextPlayer.regionReputation?.[regionId] ?? 0) + 40,
      };
    }

    const hpAfter = Math.max(0, nextPlayer.hp - damageTaken);
    nextPlayer.hp = hpAfter;
    nextPlayer.mustRest = shieldTriggered ? false : !won || hpAfter < GameConfig.MIN_HP_TO_QUEST;

    const leveled = applyXpAndLevelUp(nextPlayer, xpGained);
    nextPlayer = leveled.player;
    if (leveled.leveledUp && won) nextPlayer.mustRest = false;

    const unlockToasts = [...leveled.unlockToasts];
    const lootName = lootDropped?.name ?? 'Tidak ada';
    const msg = won
      ? `Bos Wilayah Tumbang! Mengalahkan ${region.bossName} di ${region.name} (+${xpGained} XP, dapat ${lootName}).`
      : shieldTriggered
        ? `Tertahan melawan ${region.bossName}, Gulungan Perisai menyelamatkanmu (0 luka, +${xpGained} XP).`
        : `Kalah melawan Bos Wilayah ${region.bossName} (-${damageTaken} HP, +${xpGained} XP).`;

    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    if (won) {
      const bestiaryRes = recordEnemyDefeatAndBounties(
        nextPlayer,
        region.bossEnemyType,
        { wonQuest: true },
        nextLogs,
        now
      );
      nextPlayer = bestiaryRes.player;
      nextLogs = bestiaryRes.logs;
      unlockToasts.push(...bestiaryRes.unlockToasts);
    }

    const report: BattleReport = {
      id: `regboss_${now}`,
      day: nextPlayer.day,
      questName: `Bos Wilayah: ${region.bossName}`,
      enemies: region.bossName,
      enemyType: region.bossEnemyType,
      flavorText: ENEMY_FLAVOR_TEXT[region.bossEnemyType][won ? 'win' : 'lose'],
      difficulty: 'ELITE',
      won,
      heroPower,
      questTarget: region.bossDifficulty,
      winChancePercent: Math.round(winChance * 100),
      damageTaken,
      xpGained,
      leveledUp: leveled.leveledUp,
      newLevel: nextPlayer.heroLevel,
      lootDropped,
      bonusLoot: null,
      rareLootDropped: null,
      shieldTriggered,
      lootSummary: won ? lootName : 'Tidak ada',
      fantasyEventText: null,
      timestamp: now,
    };

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);
    const nextBattleHistory = [report, ...(state.battleHistory ?? [])].slice(0, GameConfig.MAX_BATTLE_HISTORY);

    return {
      ok: true,
      message: msg,
      battleReport: report,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
        lastBattleReport: report,
        battleHistory: nextBattleHistory,
      },
    };
  },

  claimBounty(state: GameSaveData, bountyId: string, now: number = Date.now()): ActionResult {
    const bounties = state.player.bounties ?? [];
    const target = bounties.find((b) => b.id === bountyId);
    if (!target) {
      return { state, ok: false, message: 'Tugas Guild tidak ditemukan.' };
    }
    if (target.claimed) {
      return { state, ok: false, message: 'Hadiah tugas sudah diklaim.' };
    }
    if (target.currentCount < target.targetCount) {
      return { state, ok: false, message: 'Syarat tugas belum selesai.' };
    }

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    if (target.rewardItemId) {
      nextInventory = addInventoryItem(nextInventory, target.rewardItemId, 1);
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + target.rewardMoney,
      totalMoneyEarned: state.player.totalMoneyEarned + target.rewardMoney,
      bounties: bounties.map((b) => (b.id === bountyId ? { ...b, claimed: true } : b)),
    };

    const leveled = applyXpAndLevelUp(nextPlayer, target.rewardXp);
    nextPlayer = leveled.player;

    const itemName = target.rewardItemId ? resolveItemById(target.rewardItemId)?.name : null;
    const msg = `Klaim Papan Guild (${target.title}): +${formatRupiah(target.rewardMoney)}, +${target.rewardXp} XP${itemName ? `, +1 ${itemName}` : ''}.`;
    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: [...leveled.unlockToasts, ...streakRes.unlockToasts],
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  startDungeon(state: GameSaveData, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    if (state.player.dungeon?.active) {
      return { state, ok: false, message: 'Ekspedisi Dungeon sedang berjalan.' };
    }
    if (state.player.mustRest || state.player.hp < GameConfig.MIN_HP_TO_QUEST) {
      return { state, ok: false, message: 'Pahlawan terluka! Istirahat atau pulihkan HP dahulu.' };
    }
    if (state.player.energy < GameConfig.DUNGEON_START_ENERGY) {
      return {
        state,
        ok: false,
        message: `Butuh ${GameConfig.DUNGEON_START_ENERGY} energi untuk masuk Lantai 1 Dungeon.`,
      };
    }

    const prepState: GameSaveData = {
      ...state,
      player: {
        ...state.player,
        energy: state.player.energy - GameConfig.DUNGEON_START_ENERGY,
        dungeon: {
          active: true,
          floor: 0,
          maxFloors: 3,
          awaitingChoice: false,
          accumulatedMoney: 0,
          accumulatedXp: 0,
          accumulatedLootIds: [],
          lastFloorText: '',
        },
      },
    };
    return resolveDungeonFloor(prepState, 1, rng, now);
  },

  continueDungeon(state: GameSaveData, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const dungeon = state.player.dungeon;
    if (!dungeon?.active || !dungeon.awaitingChoice || dungeon.floor >= dungeon.maxFloors) {
      return { state, ok: false, message: 'Tidak dapat melanjutkan lantai dungeon.' };
    }
    if (state.player.mustRest || state.player.hp < GameConfig.MIN_HP_TO_QUEST) {
      return { state, ok: false, message: 'HP terlalu rendah untuk turun ke lantai berikutnya! Pilih Mundur.' };
    }
    if (state.player.energy < GameConfig.DUNGEON_STEP_ENERGY) {
      return {
        state,
        ok: false,
        message: `Butuh ${GameConfig.DUNGEON_STEP_ENERGY} energi untuk lanjut, atau pilih Mundur & Simpan Jarahan.`,
      };
    }

    const prepState: GameSaveData = {
      ...state,
      player: {
        ...state.player,
        energy: state.player.energy - GameConfig.DUNGEON_STEP_ENERGY,
      },
    };
    return resolveDungeonFloor(prepState, dungeon.floor + 1, rng, now);
  },

  retreatDungeon(state: GameSaveData, now: number = Date.now()): ActionResult {
    const dungeon = state.player.dungeon;
    if (!dungeon?.active) {
      return { state, ok: false, message: 'Tidak ada ekspedisi dungeon yang aktif.' };
    }

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    for (const itemId of dungeon.accumulatedLootIds) {
      nextInventory = addInventoryItem(nextInventory, itemId, 1);
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + dungeon.accumulatedMoney,
      totalMoneyEarned: state.player.totalMoneyEarned + dungeon.accumulatedMoney,
      dungeon: {
        active: false,
        floor: 0,
        maxFloors: 3,
        awaitingChoice: false,
        accumulatedMoney: 0,
        accumulatedXp: 0,
        accumulatedLootIds: [],
        lastFloorText: `Berhasil mundur dari Lantai ${dungeon.floor} sambil menyelamatkan seluruh jarahan.`,
      },
    };

    const leveled = applyXpAndLevelUp(nextPlayer, dungeon.accumulatedXp);
    nextPlayer = leveled.player;

    const msg = `Mundur aman dari Dungeon (Lantai ${dungeon.floor}): mengamankan ${formatRupiah(dungeon.accumulatedMoney)}, +${dungeon.accumulatedXp} XP, dan ${dungeon.accumulatedLootIds.length} jarahan!`;
    let nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: [...leveled.unlockToasts, ...streakRes.unlockToasts],
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  resolveRandomEvent(
    state: GameSaveData,
    choiceId: string,
    rng: RandomFn = Math.random,
    now: number = Date.now()
  ): ActionResult {
    const eventId = state.player.pendingEventId;
    const event = eventId ? RANDOM_EVENT_MAP[eventId] : null;
    if (!event) {
      return {
        state: { ...state, player: { ...state.player, pendingEventId: null } },
        ok: false,
        message: 'Tidak ada kejadian aktif.',
      };
    }

    const choice = event.choices.find((c) => c.id === choiceId);
    if (!choice) {
      return { state, ok: false, message: 'Pilihan kejadian tidak valid.' };
    }

    if (choice.minMoneyCost && state.player.money < choice.minMoneyCost) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup (${formatRupiah(choice.minMoneyCost)}). Pilih opsi lain.`,
      };
    }

    const succeeded = choice.chance == null || choice.chance >= 1 ? true : rng() < choice.chance;
    const effect: RandomEventEffect =
      succeeded || !choice.failureEffect ? choice.successEffect : choice.failureEffect;
    const outcomeText =
      succeeded || !choice.failureText ? choice.successText : choice.failureText;

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    let nextPlayer: PlayerState = {
      ...state.player,
      pendingEventId: null,
    };

    if (effect.money) {
      nextPlayer.money = Math.max(0, nextPlayer.money + effect.money);
      if (effect.money > 0) {
        nextPlayer.totalMoneyEarned += effect.money;
      }
    }
    if (effect.energy) {
      nextPlayer.energy = Math.max(0, Math.min(getPlayerMaxEnergy(nextPlayer), nextPlayer.energy + effect.energy));
    }
    if (effect.hp) {
      const maxHp = getPlayerMaxHp(nextPlayer);
      nextPlayer.hp = Math.max(0, Math.min(maxHp, nextPlayer.hp + effect.hp));
      if (nextPlayer.hp < GameConfig.MIN_HP_TO_QUEST) {
        nextPlayer.mustRest = true;
      }
    }
    if (effect.itemId) {
      nextInventory = addInventoryItem(nextInventory, effect.itemId, effect.itemQty ?? 1);
    }

    const unlockToasts: string[] = [];
    if (effect.xp && effect.xp > 0) {
      const leveled = applyXpAndLevelUp(nextPlayer, effect.xp);
      nextPlayer = leveled.player;
      unlockToasts.push(...leveled.unlockToasts);
    }

    const logMsg = `${event.title} (${choice.label}): ${outcomeText}`;
    let nextLogs = appendLog(state.logs, event.world, logMsg, nextPlayer.day, now);

    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);

    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: outcomeText,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  // ==================== FANTASY LIFE: HOME ====================
  buyHome(state: GameSaveData, tierId: HomeTierId, now: number = Date.now()): ActionResult {
    const tier = HOME_TIERS.find((t) => t.id === tierId);
    if (!tier) return { state, ok: false, message: 'Tipe rumah tidak ditemukan.' };
    if (state.player.heroLevel < tier.unlockLevel) {
      return { state, ok: false, message: `Butuh Pahlawan Level ${tier.unlockLevel} untuk membeli ${tier.name}.` };
    }
    const currentIdx = HOME_TIERS.findIndex((t) => t.id === state.player.home?.tier);
    const targetIdx = HOME_TIERS.findIndex((t) => t.id === tierId);
    if (currentIdx >= targetIdx && currentIdx >= 0) {
      return { state, ok: false, message: `Kamu sudah memiliki ${tier.name} atau tingkat yang lebih tinggi.` };
    }
    if (state.player.money < tier.price) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(tier.price)}).` };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - tier.price,
      home: {
        ...state.player.home,
        tier: tierId,
        upkeepPaidDay: state.player.day,
        upkeepUnpaid: false,
      },
    };
    const msg = `Membeli hunian Fantasi: ${tier.name} (-${formatRupiah(tier.price)})!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);
    return {
      ok: true,
      message: msg,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  upgradeHomeRoom(state: GameSaveData, roomId: RoomId, now: number = Date.now()): ActionResult {
    const home = state.player.home;
    const tierDef = getHomeTierDef(home?.tier);
    if (!tierDef) {
      return { state, ok: false, message: 'Beli rumah terlebih dahulu sebelum membangun ruangan.' };
    }
    const roomDef = HOME_ROOMS.find((r) => r.id === roomId);
    if (!roomDef) return { state, ok: false, message: 'Ruangan tidak ditemukan.' };

    const curLv = home.rooms?.[roomId] ?? 0;
    const maxAllowed = Math.min(roomDef.maxLevel, tierDef.maxRoomLevel);
    if (curLv >= maxAllowed) {
      return {
        state,
        ok: false,
        message: curLv >= roomDef.maxLevel
          ? `${roomDef.name} sudah level maksimal.`
          : `Tingkatkan rumah ke tier lebih tinggi untuk upgrade ${roomDef.name} di atas Lv ${maxAllowed}.`,
      };
    }

    const cost = getRoomUpgradeCost(roomId, curLv);
    if (state.player.money < cost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(cost)}).` };
    }

    const nextLv = curLv + 1;
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - cost,
      home: {
        ...home,
        rooms: { ...home.rooms, [roomId]: nextLv },
      },
    };
    const msg = `Membangun ${roomDef.name} ke Level ${nextLv} (-${formatRupiah(cost)}).`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return {
      ok: true,
      message: msg,
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  buyAndPlaceFurniture(state: GameSaveData, furnitureId: string, now: number = Date.now()): ActionResult {
    const home = state.player.home;
    const tierDef = getHomeTierDef(home?.tier);
    if (!tierDef) return { state, ok: false, message: 'Beli rumah terlebih dahulu sebelum membeli perabotan.' };

    const furn = HOME_FURNITURE.find((f) => f.id === furnitureId);
    if (!furn) return { state, ok: false, message: 'Perabotan tidak ditemukan.' };
    if (home.placedFurnitureIds.includes(furnitureId)) {
      return { state, ok: false, message: `${furn.name} sudah terpasang di rumah.` };
    }
    if (home.placedFurnitureIds.length >= tierDef.furnitureSlots) {
      return {
        state,
        ok: false,
        message: `Slot dekorasi penuh (${tierDef.furnitureSlots}). Tingkatkan tier rumah untuk slot ekstra.`,
      };
    }
    if (state.player.money < furn.price) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(furn.price)}).` };
    }

    const nextPlaced = [...home.placedFurnitureIds, furnitureId];
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - furn.price,
      home: {
        ...home,
        placedFurnitureIds: nextPlaced,
        favoriteDecorId: home.favoriteDecorId ?? furnitureId,
      },
    };
    const comfort = getHomeComfortScore(nextPlayer);
    const msg = `Memasang ${furn.name} (-${formatRupiah(furn.price)}). Skor Kenyamanan +${comfort.bonusPct}%!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  customizeHome(
    state: GameSaveData,
    updates: { customName?: string; wallTheme?: WallThemeId; favoriteDecorId?: string | null },
    now: number = Date.now()
  ): ActionResult {
    const home = state.player.home;
    if (!home?.tier) return { state, ok: false, message: 'Beli rumah terlebih dahulu.' };
    const nextName = updates.customName !== undefined ? updates.customName.trim().slice(0, 28) || home.customName : home.customName;
    const nextTheme = updates.wallTheme ?? home.wallTheme;
    const nextFav = updates.favoriteDecorId !== undefined ? updates.favoriteDecorId : home.favoriteDecorId;
    const nextPlayer: PlayerState = {
      ...state.player,
      home: {
        ...home,
        customName: nextName,
        wallTheme: nextTheme,
        favoriteDecorId: nextFav,
      },
    };
    const themeName = WALL_THEMES.find((w) => w.id === nextTheme)?.name ?? nextTheme;
    const msg = `Rumah diperbarui: "${nextName}" (Tema ${themeName}).`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  payHomeUpkeep(state: GameSaveData, now: number = Date.now()): ActionResult {
    const home = state.player.home;
    const tierDef = getHomeTierDef(home?.tier);
    if (!tierDef || !home.upkeepUnpaid) {
      return { state, ok: false, message: 'Tidak ada tunggakan biaya perawatan rumah.' };
    }
    if (state.player.money < tierDef.weeklyUpkeep) {
      return { state, ok: false, message: `Butuh ${formatRupiah(tierDef.weeklyUpkeep)} untuk melunasi perawatan rumah.` };
    }
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - tierDef.weeklyUpkeep,
      home: { ...home, upkeepUnpaid: false, upkeepPaidDay: state.player.day },
    };
    const msg = `Perawatan rumah dilunasi (-${formatRupiah(tierDef.weeklyUpkeep)}). Semua bonus ruangan kembali aktif!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  // ==================== FANTASY LIFE: BUSINESSES ====================
  buildBusiness(state: GameSaveData, businessId: BusinessId, now: number = Date.now()): ActionResult {
    const def = getBusinessDef(businessId);
    if (!def) return { state, ok: false, message: 'Jenis usaha tidak ditemukan.' };
    const owned = state.player.businesses ?? [];
    if (owned.some((b) => b.id === businessId)) {
      return { state, ok: false, message: `${def.name} sudah dibangun.` };
    }
    if (owned.length >= GameConfig.MAX_BUSINESSES) {
      return { state, ok: false, message: `Maksimal ${GameConfig.MAX_BUSINESSES} usaha sudah tercapai.` };
    }
    if (state.player.money < def.buildCost) {
      return { state, ok: false, message: `Uang tidak cukup membangun ${def.name} (${formatRupiah(def.buildCost)}).` };
    }

    const newBiz = {
      id: def.id,
      level: 1,
      customName: def.name,
      specialtyId: def.specialties[0].id,
      hasManager: false,
    };
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - def.buildCost,
      businesses: [...owned, newBiz],
    };
    const msg = `Membangun usaha baru: ${def.name} (-${formatRupiah(def.buildCost)})! Pendapatan harian masuk tiap Ganti Hari.`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  upgradeBusiness(state: GameSaveData, businessId: BusinessId, now: number = Date.now()): ActionResult {
    const owned = state.player.businesses ?? [];
    const biz = owned.find((b) => b.id === businessId);
    if (!biz) return { state, ok: false, message: 'Usaha belum dibangun.' };
    if (biz.level >= GameConfig.MAX_BUSINESS_LEVEL) {
      return { state, ok: false, message: 'Usaha sudah mencapai level maksimal (Lv 5).' };
    }
    const cost = getBusinessUpgradeCost(biz);
    if (state.player.money < cost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(cost)}).` };
    }

    const nextLevel = biz.level + 1;
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - cost,
      businesses: owned.map((b) => (b.id === businessId ? { ...b, level: nextLevel } : b)),
    };
    const msg = `Mengembangkan ${biz.customName} ke Level ${nextLevel} (-${formatRupiah(cost)}).`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  hireBusinessManager(state: GameSaveData, businessId: BusinessId, now: number = Date.now()): ActionResult {
    const owned = state.player.businesses ?? [];
    const biz = owned.find((b) => b.id === businessId);
    const def = getBusinessDef(businessId);
    if (!biz || !def) return { state, ok: false, message: 'Usaha tidak ditemukan.' };
    if (biz.hasManager) return { state, ok: false, message: 'Manajer sudah bekerja di usaha ini.' };
    if (state.player.money < def.managerCost) {
      return { state, ok: false, message: `Uang tidak cukup merekrut manajer (${formatRupiah(def.managerCost)}).` };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - def.managerCost,
      businesses: owned.map((b) => (b.id === businessId ? { ...b, hasManager: true } : b)),
    };
    const msg = `Merekrut Manajer untuk ${biz.customName} (-${formatRupiah(def.managerCost)}). Biaya operasional -25%!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  customizeBusiness(
    state: GameSaveData,
    businessId: BusinessId,
    updates: { customName?: string; specialtyId?: string },
    now: number = Date.now()
  ): ActionResult {
    const owned = state.player.businesses ?? [];
    const biz = owned.find((b) => b.id === businessId);
    const def = getBusinessDef(businessId);
    if (!biz || !def) return { state, ok: false, message: 'Usaha tidak ditemukan.' };

    const nextName = updates.customName !== undefined ? updates.customName.trim().slice(0, 28) || biz.customName : biz.customName;
    const validSpec = def.specialties.find((s) => s.id === updates.specialtyId)?.id ?? biz.specialtyId;
    const nextPlayer: PlayerState = {
      ...state.player,
      businesses: owned.map((b) =>
        b.id === businessId ? { ...b, customName: nextName, specialtyId: validSpec } : b
      ),
    };
    const msg = `Memperbarui ${nextName}.`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  // ==================== REAL WORLD SUPPORT: BANK, FRIENDS, WEEKEND, TASKS ====================
  depositBank(state: GameSaveData, amount: number, now: number = Date.now()): ActionResult {
    const safeAmount = Math.floor(amount);
    if (safeAmount <= 0) return { state, ok: false, message: 'Masukkan nominal setor yang valid.' };
    if (state.player.money < safeAmount) {
      return { state, ok: false, message: `Saldo dompet tidak cukup (${formatRupiah(safeAmount)}).` };
    }
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - safeAmount,
      bankBalance: (state.player.bankBalance ?? 0) + safeAmount,
    };
    const msg = `Setor ke Bank Kota: ${formatRupiah(safeAmount)} (Total Tabungan: ${formatRupiah(nextPlayer.bankBalance)}).`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  withdrawBank(state: GameSaveData, amount: number, now: number = Date.now()): ActionResult {
    const safeAmount = Math.floor(amount);
    const currentBank = state.player.bankBalance ?? 0;
    if (safeAmount <= 0) return { state, ok: false, message: 'Masukkan nominal tarik yang valid.' };
    if (currentBank < safeAmount) {
      return { state, ok: false, message: `Saldo tabungan bank tidak cukup (${formatRupiah(currentBank)}).` };
    }
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + safeAmount,
      bankBalance: currentBank - safeAmount,
    };
    const msg = `Tarik dari Bank Kota: ${formatRupiah(safeAmount)}.`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);
    return {
      ok: true,
      message: msg,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  chatWithFriend(state: GameSaveData, friendId: 'cook' | 'smith' | 'merchant', now: number = Date.now()): ActionResult {
    const friend = FRIENDS.find((f) => f.id === friendId);
    if (!friend) return { state, ok: false, message: 'Teman tidak ditemukan.' };
    if ((state.player.friendLastChatDay?.[friendId] ?? 0) === state.player.day) {
      return { state, ok: false, message: `Kamu sudah mengobrol dengan ${friend.name} hari ini.` };
    }
    if (state.player.energy < friend.chatEnergyCost) {
      return { state, ok: false, message: `Butuh ${friend.chatEnergyCost} energi untuk mengobrol.` };
    }

    const curLevel = state.player.friends?.[friendId] ?? 0;
    const nextLevel = Math.min(GameConfig.MAX_FRIENDSHIP_LEVEL, curLevel + 1);
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: state.player.energy - friend.chatEnergyCost,
      friends: { ...state.player.friends, [friendId]: nextLevel },
      friendLastChatDay: { ...state.player.friendLastChatDay, [friendId]: state.player.day },
    };
    nextPlayer = incrementQuickTask(nextPlayer, 'CHAT_FRIEND');

    const perkActiveNow = curLevel < GameConfig.FRIEND_PERK_LEVEL && nextLevel >= GameConfig.FRIEND_PERK_LEVEL;
    const msg = perkActiveNow
      ? `Berbincang dengan ${friend.name} (Persahabatan ${nextLevel}/5)! Perk terbuka: ${friend.perkSummary}.`
      : `Berbincang santai dengan ${friend.name} (Persahabatan ${nextLevel}/5).`;

    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    return {
      ok: true,
      message: msg,
      unlockToasts: perkActiveNow ? [`Perk ${friend.name} terbuka!`] : streakRes.unlockToasts,
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  claimWeekendActivity(
    state: GameSaveData,
    mode: 'REST_BONUS' | 'MARKET_FESTIVAL',
    now: number = Date.now()
  ): ActionResult {
    if (state.player.day % 7 !== 0) {
      return { state, ok: false, message: 'Aktivitas Akhir Pekan hanya tersedia setiap Hari ke-7 (7, 14, 21...).' };
    }
    if (state.player.weekendActionClaimedDay === state.player.day) {
      return { state, ok: false, message: 'Hadiah Akhir Pekan hari ini sudah diambil.' };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      weekendActionClaimedDay: state.player.day,
    };
    let msg = '';
    if (mode === 'REST_BONUS') {
      const maxHp = getPlayerMaxHp(nextPlayer);
      nextPlayer.energy = Math.min(getPlayerMaxEnergy(nextPlayer), nextPlayer.energy + 35);
      nextPlayer.hp = Math.min(maxHp, nextPlayer.hp + 30);
      nextPlayer.mustRest = false;
      msg = 'Libur Akhir Pekan: Tidur siang nyenyak memulihkan +35 Energi & +30 HP gratis!';
    } else {
      nextPlayer.money += 35_000;
      nextPlayer.totalMoneyEarned += 35_000;
      nextPlayer = applySkillXp(nextPlayer, 'negotiation', 15).player;
      msg = 'Bazar Akhir Pekan: Dapat bonus +Rp 35.000 & +15 XP Negosiasi gratis!';
    }

    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);
    return {
      ok: true,
      message: msg,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  claimQuickTask(state: GameSaveData, taskId: string, now: number = Date.now()): ActionResult {
    const tasks = state.player.quickTasks ?? [];
    const target = tasks.find((t) => t.id === taskId);
    if (!target) return { state, ok: false, message: 'Tugas cepat tidak ditemukan.' };
    if (target.claimed) return { state, ok: false, message: 'Tugas ini sudah diklaim.' };
    if (target.currentCount < target.targetCount) {
      return { state, ok: false, message: 'Tugas cepat belum selesai.' };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + target.rewardMoney,
      totalMoneyEarned: state.player.totalMoneyEarned + target.rewardMoney,
      energy: Math.min(getPlayerMaxEnergy(state.player), state.player.energy + target.rewardEnergy),
      quickTasks: tasks.map((t) => (t.id === taskId ? { ...t, claimed: true } : t)),
    };
    const skillToBoost: SkillId =
      target.type === 'COOK_MEAL' ? 'cooking' : target.type === 'CHAT_FRIEND' ? 'negotiation' : 'fitness';
    nextPlayer = applySkillXp(nextPlayer, skillToBoost, target.rewardSkillXp).player;

    const msg = `Tugas Cepat (${target.title}): +${formatRupiah(target.rewardMoney)}, +${target.rewardEnergy} Energi, +${target.rewardSkillXp} XP!`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);
    return {
      ok: true,
      message: msg,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  // ==================== FANTASY EXPLORATION, TIME, VILLAGE NPCS, COMPANIONS ====================
  toggleTimeOfDay(state: GameSaveData, now: number = Date.now()): ActionResult {
    const nextTime = state.player.timeOfDay === 'DAY' ? 'NIGHT' : 'DAY';
    const nextPlayer: PlayerState = { ...state.player, timeOfDay: nextTime };
    const msg =
      nextTime === 'NIGHT'
        ? 'Mode Malam Aktif: Misi +6 lebih sulit, namun +25% XP & +50% peluang drop langka!'
        : 'Mode Siang Aktif: Kondisi bertarung standar tanpa bahaya malam.';
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  buyCompanion(state: GameSaveData, companionId: string, now: number = Date.now()): ActionResult {
    const comp = COMPANIONS.find((c) => c.id === companionId);
    if (!comp) return { state, ok: false, message: 'Rekan tidak ditemukan.' };
    if (state.player.ownedCompanionIds?.includes(companionId)) {
      return { state, ok: false, message: `${comp.name} sudah bergabung bersamamu.` };
    }
    if (state.player.money < comp.price) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(comp.price)}).` };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - comp.price,
      ownedCompanionIds: [...(state.player.ownedCompanionIds ?? []), companionId],
      activeCompanionId: state.player.activeCompanionId ?? companionId,
    };
    const msg = `Rekrut Rekan baru: ${comp.name} (${comp.bonusLabel})!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  setActiveCompanion(state: GameSaveData, companionId: string | null, now: number = Date.now()): ActionResult {
    if (companionId && !(state.player.ownedCompanionIds ?? []).includes(companionId)) {
      return { state, ok: false, message: 'Kamu belum memiliki rekan tersebut.' };
    }
    const comp = companionId ? COMPANIONS.find((c) => c.id === companionId) : null;
    const nextPlayer: PlayerState = { ...state.player, activeCompanionId: companionId };
    const msg = comp ? `${comp.name} kini menemani pertempuran (${comp.bonusLabel}).` : 'Rekan pendamping diistirahatkan.';
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  useVillageHealer(state: GameSaveData, now: number = Date.now()): ActionResult {
    const maxHp = getPlayerMaxHp(state.player);
    if (state.player.hp >= maxHp && !state.player.mustRest) {
      return { state, ok: false, message: 'HP pahlawan sudah penuh.' };
    }
    if (state.player.money < GameConfig.VILLAGE_HEALER_COST) {
      return { state, ok: false, message: `Biaya tabib desa ${formatRupiah(GameConfig.VILLAGE_HEALER_COST)}.` };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - GameConfig.VILLAGE_HEALER_COST,
      hp: maxHp,
      mustRest: false,
    };
    const msg = `Tabib Desa memulihkan HP pahlawan hingga penuh (${maxHp}/${maxHp}) (-${formatRupiah(GameConfig.VILLAGE_HEALER_COST)}).`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  useVillageTrainer(state: GameSaveData, stat: 'ATK' | 'DEF', now: number = Date.now()): ActionResult {
    const count = state.player.trainerBoostCount ?? 0;
    if (count >= GameConfig.MAX_TRAINER_BOOSTS) {
      return { state, ok: false, message: `Latihan Pelatih Veteran sudah mencapai batas (${GameConfig.MAX_TRAINER_BOOSTS}×).` };
    }
    const cost = getTrainerBoostCost(count);
    if (state.player.money < cost) {
      return { state, ok: false, message: `Biaya latihan butuh ${formatRupiah(cost)}.` };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - cost,
      attack: stat === 'ATK' ? state.player.attack + 2 : state.player.attack,
      defense: stat === 'DEF' ? state.player.defense + 2 : state.player.defense,
      trainerBoostCount: count + 1,
    };
    const msg = `Latihan Veteran (${count + 1}/${GameConfig.MAX_TRAINER_BOOSTS}): +2 ${stat === 'ATK' ? 'Serangan' : 'Pertahanan'} permanen (-${formatRupiah(cost)})!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  buyVillageMerchantItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const stock = getVillageMerchantStock(state.player.day);
    const entry = stock.find((s) => s.item.id === itemId);
    if (!entry) {
      return { state, ok: false, message: 'Barang tidak tersedia di stok Pedagang Desa hari ini.' };
    }
    return GameEngine.buyItem(state, itemId, now, entry.price);
  },

  // ==================== LEVEL 1-1000 & LATE-GAME EXPANSIONS ====================

  autoRunQuest(
    state: GameSaveData,
    questId: string,
    maxRuns: number = 10,
    rng: RandomFn = Math.random,
    now: number = Date.now(),
    options?: AutoRunOptions
  ): ActionResult {
    const safeRuns = Math.max(1, Math.min(25, Math.floor(maxRuns)));
    const autoRestEnabled = options?.autoRestEnabled ?? state.player.autoRestEnabled ?? false;
    const autoRestThresholdPct = Math.max(
      10,
      Math.min(90, options?.autoRestThresholdPct ?? state.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT)
    );
    const minEnergyStop = options?.minEnergyStop ?? 0;

    let currentState = state;
    let runs = 0;
    let wins = 0;
    let losses = 0;
    let totalXp = 0;
    let shieldUsed = 0;
    let restsUsed = 0;
    let lastReport: BattleReport | undefined;
    let pendingEvent: RandomEventDefinition | null = null;
    let endingTriggered = false;
    const allToasts: string[] = [];
    const allGoalTitles: string[] = [];
    let stopReason = '';

    for (let i = 0; i < safeRuns; i++) {
      if (minEnergyStop > 0 && currentState.player.energy < minEnergyStop && !autoRestEnabled) {
        stopReason = `Energi di bawah batas ${minEnergyStop}.`;
        break;
      }

      if (autoRestEnabled) {
        const curMaxHp = getPlayerMaxHp(currentState.player);
        const curMaxEnergy = getPlayerMaxEnergy(currentState.player);
        const hpPct = curMaxHp > 0 ? (currentState.player.hp * 100) / curMaxHp : 100;
        const energyPct = curMaxEnergy > 0 ? (currentState.player.energy * 100) / curMaxEnergy : 100;
        if (currentState.player.mustRest || hpPct < autoRestThresholdPct || energyPct < autoRestThresholdPct) {
          const restRes = GameEngine.performRecovery(currentState, 'REST', now + i * 10, 'FANTASY');
          if (restRes.ok) {
            currentState = restRes.state;
            restsUsed += 1;
          }
        }
      }

      const res = GameEngine.runQuest(currentState, questId, rng, now + i * 10);
      if (!res.ok) {
        stopReason = res.message;
        break;
      }
      currentState = res.state;
      runs += 1;
      if (res.battleReport) {
        lastReport = res.battleReport;
        if (res.battleReport.won) wins += 1;
        else losses += 1;
        if (res.battleReport.shieldTriggered) shieldUsed += 1;
        totalXp += res.battleReport.xpGained;
      }
      if (res.unlockToasts) allToasts.push(...res.unlockToasts);
      if (res.completedGoalTitles) allGoalTitles.push(...res.completedGoalTitles);
      if (res.endingTriggered) endingTriggered = true;
      if (res.pendingEvent) pendingEvent = res.pendingEvent;
      if (endingTriggered || pendingEvent) {
        break;
      }
      if (currentState.player.mustRest && !autoRestEnabled) {
        break;
      }
    }

    if (runs === 0) {
      return {
        state,
        ok: false,
        message: stopReason || 'Tidak dapat menjalankan misi otomatis saat ini.',
      };
    }

    const restText = restsUsed > 0 ? `, ${restsUsed}× istirahat otomatis` : '';
    const summaryMsg = `Misi Otomatis (${runs}×): ${wins} menang, ${losses} kalah, +${formatCompactNumber(totalXp)} XP total${restText}.`;
    return {
      ok: true,
      message: summaryMsg,
      battleReport: lastReport,
      autoRunSummary: { runs, wins, losses, totalXp, shieldUsed, restsUsed },
      pendingEvent,
      unlockToasts: Array.from(new Set(allToasts)),
      completedGoalTitles: Array.from(new Set(allGoalTitles)),
      endingTriggered,
      state: currentState,
    };
  },

  fieldRest(state: GameSaveData, now: number = Date.now()): ActionResult {
    return GameEngine.performRecovery(state, 'REST', now, 'FANTASY');
  },

  setAutoRestConfig(
    state: GameSaveData,
    enabled: boolean,
    thresholdPct: number = ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT
  ): ActionResult {
    const clampedPct = Math.max(10, Math.min(90, Math.round(thresholdPct)));
    const nextPlayer: PlayerState = {
      ...state.player,
      autoRestEnabled: enabled,
      autoRestThresholdPct: clampedPct,
    };
    return {
      ok: true,
      message: enabled
        ? `Auto-istirahat diaktifkan (bila HP/Energi < ${clampedPct}%).`
        : 'Auto-istirahat dimatikan.',
      state: { ...state, player: nextPlayer },
    };
  },

  markExportCompleted(state: GameSaveData): GameSaveData {
    return {
      ...state,
      player: {
        ...state.player,
        lastExportDay: state.player.day,
      },
    };
  },

  bulkSellCommons(state: GameSaveData, now: number = Date.now()): ActionResult {
    const equippedSet = new Set(
      [state.player.weaponId, state.player.armorId, state.player.accessoryId].filter((x): x is string => Boolean(x))
    );
    let soldCount = 0;
    let totalEarned = 0;
    const keptInventory: InventoryEntry[] = [];

    for (const entry of state.inventory) {
      if (entry.quantity <= 0) continue;
      const item = resolveItemById(entry.itemId);
      const isCommonSellable =
        item &&
        (item.rarity ?? 'COMMON') === 'COMMON' &&
        (item.type === 'loot' || item.type === 'weapon' || item.type === 'armor' || item.type === 'accessory') &&
        item.sellValue > 0;

      if (!isCommonSellable) {
        keptInventory.push({ ...entry });
        continue;
      }
      const isEquipped = equippedSet.has(entry.itemId);
      const qtyToSell = isEquipped ? Math.max(0, entry.quantity - 1) : entry.quantity;
      if (qtyToSell <= 0) {
        keptInventory.push({ ...entry });
        continue;
      }
      const unitPrice = getEffectiveLootSellValue(item, state.player);
      soldCount += qtyToSell;
      totalEarned += unitPrice * qtyToSell;
      if (isEquipped) {
        keptInventory.push({ itemId: entry.itemId, quantity: 1 });
      }
    }

    if (soldCount === 0) {
      return { state, ok: false, message: 'Tidak ada jarahan atau gear Umum menganggur untuk dijual massal.' };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + totalEarned,
      totalMoneyEarned: state.player.totalMoneyEarned + totalEarned,
    };
    const msg = `Jual Massal Umum: ${soldCount} barang terjual seharga ${formatRupiah(totalEarned)}!`;
    let nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    const goalRes = evaluateGoalsAndEnding(nextPlayer, keptInventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: {
        ...state,
        player: goalRes.player,
        inventory: goalRes.inventory,
        logs: goalRes.logs,
      },
    };
  },

  setQuickBarSlot(state: GameSaveData, slotIndex: number, itemId: string | null): ActionResult {
    if (slotIndex < 0 || slotIndex > 3) {
      return { state, ok: false, message: 'Slot Bilah Cepat tidak valid.' };
    }
    const nextSlots = [...(state.player.quickBarSlots ?? [null, null, null, null])];
    while (nextSlots.length < 4) nextSlots.push(null);
    nextSlots[slotIndex] = itemId;
    return {
      ok: true,
      message: itemId ? `Slot #${slotIndex + 1} diperbarui.` : `Slot #${slotIndex + 1} dikosongkan.`,
      state: {
        ...state,
        player: { ...state.player, quickBarSlots: nextSlots },
      },
    };
  },

  toggleQuickBarCollapsed(state: GameSaveData): ActionResult {
    return {
      ok: true,
      message: '',
      state: {
        ...state,
        player: { ...state.player, quickBarCollapsed: !state.player.quickBarCollapsed },
      },
    };
  },

  promoteCareer(state: GameSaveData, now: number = Date.now()): ActionResult {
    const curRank = state.player.careerRank ?? 1;
    if (curRank >= ScaleConfig.MAX_CAREER_RANK) {
      return { state, ok: false, message: `Sudah mencapai Peringkat Karier puncak (${ScaleConfig.MAX_CAREER_RANK})!` };
    }
    const meta = getCareerRankMeta(curRank, getMaxTotalSkillLevel());
    const daysWorked = state.player.daysWorkedTotal ?? 0;
    const skillSum =
      getSkillLevel(state.player, 'fitness') +
      getSkillLevel(state.player, 'cooking') +
      getSkillLevel(state.player, 'crafting') +
      getSkillLevel(state.player, 'negotiation');
    const heroTier = getHeroTier(state.player.heroLevel);
    const totalEarned = state.player.totalMoneyEarned ?? 0;
    const daysPlayed = state.player.day;

    if (
      daysWorked < meta.daysNeededForNext ||
      skillSum < meta.skillSumNeededForNext ||
      heroTier < meta.minHeroTierForNext ||
      totalEarned < meta.minTotalMoneyEarnedForNext ||
      daysPlayed < meta.minDaysPlayedForNext
    ) {
      const unmet: string[] = [];
      if (daysWorked < meta.daysNeededForNext) {
        unmet.push(`Kerja ${daysWorked}/${meta.daysNeededForNext}×`);
      }
      if (skillSum < meta.skillSumNeededForNext) {
        unmet.push(`Total Keahlian ${skillSum}/${meta.skillSumNeededForNext}`);
      }
      if (heroTier < meta.minHeroTierForNext) {
        unmet.push(`Tier Pahlawan ${heroTier}/${meta.minHeroTierForNext}`);
      }
      if (totalEarned < meta.minTotalMoneyEarnedForNext) {
        unmet.push(`Penghasilan ${formatCompactRupiah(totalEarned)}/${formatCompactRupiah(meta.minTotalMoneyEarnedForNext)}`);
      }
      if (daysPlayed < meta.minDaysPlayedForNext) {
        unmet.push(`Hari ${daysPlayed}/${meta.minDaysPlayedForNext}`);
      }
      return {
        state,
        ok: false,
        message: `Syarat promosi belum terpenuhi: ${unmet.join(' · ')}.`,
      };
    }

    const nextRank = curRank + 1;
    const nextMeta = getCareerRankMeta(nextRank);
    const bonusMoney = Math.round((25_000 * Math.pow(1.2, curRank)) / 500) * 500;
    const nextPlayer: PlayerState = {
      ...state.player,
      careerRank: nextRank,
      money: state.player.money + bonusMoney,
      totalMoneyEarned: state.player.totalMoneyEarned + bonusMoney,
    };
    const msg = `Promosi Karier! Naik menjadi ${nextMeta.title} (Gaji ×${nextMeta.payMultiplier.toFixed(2)}) + bonus ${formatRupiah(bonusMoney)}!`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: [msg],
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  donateCharity(state: GameSaveData, amount: number, now: number = Date.now()): ActionResult {
    const safeAmount = Math.floor(amount);
    if (safeAmount < 10_000) {
      return { state, ok: false, message: 'Minimal donasi sosial adalah Rp 10.000.' };
    }
    if (state.player.money < safeAmount) {
      return { state, ok: false, message: `Saldo tidak cukup untuk berdonasi ${formatRupiah(safeAmount)}.` };
    }
    const nextDonated = (state.player.charityDonatedTotal ?? 0) + safeAmount;
    const nextBonusPct = Math.min(25, Math.floor(nextDonated / 50_000));
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - safeAmount,
      charityDonatedTotal: nextDonated,
      charityRepBonusPct: nextBonusPct,
    };
    const msg = `Donasi Sosial ${formatRupiah(safeAmount)} terkirim! Reputasi sosial kini memberi +${nextBonusPct}% XP Misi permanen.`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  upgradeHomeLuxury(state: GameSaveData, now: number = Date.now()): ActionResult {
    if (!state.player.home?.tier) {
      return { state, ok: false, message: 'Beli rumah terlebih dahulu sebelum meningkatkan kemewahan.' };
    }
    const curLv = state.player.homeLuxuryLevel ?? 0;
    if (curLv >= 10) {
      return { state, ok: false, message: 'Kemewahan Rumah sudah mencapai tingkat puncak (Lv 10).' };
    }
    const cost = getHomeLuxuryCost(curLv);
    if (state.player.money < cost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(cost)}).` };
    }
    const nextLv = curLv + 1;
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - cost,
      homeLuxuryLevel: nextLv,
    };
    const msg = `Renovasi Kemewahan Rumah ke Lv ${nextLv} (-${formatRupiah(cost)}): +8 Max Energi, +5% XP Belajar & +4 Slot Gudang!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  upgradeBusinessFranchise(state: GameSaveData, now: number = Date.now()): ActionResult {
    if ((state.player.businesses ?? []).length === 0) {
      return { state, ok: false, message: 'Bangun minimal 1 usaha desa sebelum membuka Jaringan Waralaba.' };
    }
    const curLv = state.player.businessFranchiseLevel ?? 0;
    if (curLv >= 10) {
      return { state, ok: false, message: 'Jaringan Waralaba sudah mencapai tingkat puncak (Lv 10).' };
    }
    const cost = getBusinessFranchiseCost(curLv);
    if (state.player.money < cost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(cost)}).` };
    }
    const nextLv = curLv + 1;
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - cost,
      businessFranchiseLevel: nextLv,
    };
    const msg = `Ekspansi Jaringan Waralaba ke Lv ${nextLv} (-${formatRupiah(cost)}): Pendapatan seluruh usaha +${nextLv * 35}%!`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return { ok: true, message: msg, state: { ...state, player: nextPlayer, logs: nextLogs } };
  },

  performRebirth(state: GameSaveData, now: number = Date.now()): ActionResult {
    const canRebirth =
      state.player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
      (state.player.lastBossClearedTier >= 20 || Boolean(state.player.regionBossCleared?.['reg_tier_20']));
    if (!canRebirth) {
      return {
        state,
        ok: false,
        message: 'Capai Level 1000 dan kalahkan Kaisar Kosmos (Bos Tier 20) untuk melakukan Reinkarnasi.',
      };
    }

    const nextRebirth = (state.player.rebirthCount ?? 0) + 1;
    const nextTitle = `Pahlawan Reinkarnasi #${nextRebirth}`;
    const keepWeapon =
      state.player.weaponId && (resolveItemById(state.player.weaponId)?.requiredLevel ?? 1) <= 1
        ? state.player.weaponId
        : null;
    const keepArmor =
      state.player.armorId && (resolveItemById(state.player.armorId)?.requiredLevel ?? 1) <= 1
        ? state.player.armorId
        : null;
    const keepAcc =
      state.player.accessoryId && (resolveItemById(state.player.accessoryId)?.requiredLevel ?? 1) <= 1
        ? state.player.accessoryId
        : null;

    const trainerBonus = (state.player.trainerBoostCount ?? 0) * 2;
    const nextPlayer: PlayerState = {
      ...state.player,
      heroLevel: 1,
      xp: 0,
      rebirthCount: nextRebirth,
      rebirthTitle: nextTitle,
      attack: getHeroBaseAttackAtLevel(1, nextRebirth) + trainerBonus,
      defense: getHeroBaseDefenseAtLevel(1, nextRebirth) + trainerBonus,
      hp: getHeroBaseMaxHpAtLevel(1, nextRebirth),
      weaponId: keepWeapon,
      armorId: keepArmor,
      accessoryId: keepAcc,
      mustRest: false,
      lastBossClearedTier: 0,
      endingShown: false,
      regionProgress: { ...INITIAL_REGION_PROGRESS },
      regionBossCleared: { ...INITIAL_REGION_BOSS_CLEARED },
    };
    nextPlayer.hp = getPlayerMaxHp(nextPlayer);

    const msg = `Reinkarnasi #${nextRebirth} berhasil! Gelar "${nextTitle}" aktif (+${nextRebirth * ScaleConfig.REBIRTH_STAT_BONUS_PCT}% stat permanen).`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now);
    return {
      ok: true,
      message: msg,
      unlockToasts: [msg],
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  applyDebugOverride(
    state: GameSaveData,
    overrides: { heroLevel?: number; money?: number; energy?: number; careerRank?: number },
    now: number = Date.now()
  ): ActionResult {
    const nextLevel =
      overrides.heroLevel !== undefined
        ? Math.max(1, Math.min(ScaleConfig.MAX_HERO_LEVEL, Math.floor(overrides.heroLevel)))
        : state.player.heroLevel;
    const nextMoney =
      overrides.money !== undefined ? Math.max(0, Math.floor(overrides.money)) : state.player.money;
    const nextCareerRank =
      overrides.careerRank !== undefined
        ? Math.max(1, Math.min(ScaleConfig.MAX_CAREER_RANK, Math.floor(overrides.careerRank)))
        : (state.player.careerRank ?? 1);
    const rebirthCount = state.player.rebirthCount ?? 0;
    const trainerBonus = (state.player.trainerBoostCount ?? 0) * 2;

    const draftPlayer: PlayerState = {
      ...state.player,
      heroLevel: nextLevel,
      xp: overrides.heroLevel !== undefined ? 0 : state.player.xp,
      money: nextMoney,
      careerRank: nextCareerRank,
      attack: getHeroBaseAttackAtLevel(nextLevel, rebirthCount) + trainerBonus,
      defense: getHeroBaseDefenseAtLevel(nextLevel, rebirthCount) + trainerBonus,
    };
    const nextMaxHp = getPlayerMaxHp(draftPlayer);
    const nextMaxEnergy = getPlayerMaxEnergy(draftPlayer);
    const nextEnergy =
      overrides.energy !== undefined
        ? Math.max(0, Math.min(nextMaxEnergy, Math.floor(overrides.energy)))
        : Math.min(nextMaxEnergy, draftPlayer.energy);

    const nextPlayer: PlayerState = {
      ...draftPlayer,
      hp: nextMaxHp,
      energy: nextEnergy,
      mustRest: false,
    };
    const tierMeta = getTierMeta(getHeroTier(nextLevel));
    const msg = `Debug Diterapkan: Lv ${nextLevel} (Tier ${tierMeta.tier}: ${tierMeta.name}), Karier Peringkat ${nextCareerRank}, Uang ${formatRupiah(nextMoney)}, Energi ${nextEnergy}/${nextMaxEnergy}.`;
    const nextLogs = appendLog(state.logs, 'REAL', msg, nextPlayer.day, now);
    return {
      ok: true,
      message: msg,
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  // ==================== ROMANCE & RELATIONSHIPS ====================

  interactRelationshipChat(state: GameSaveData, characterId: string, now: number = Date.now()): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) {
      return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId] ?? createDefaultRelationshipProgress(characterId);
    if (entry.lastMetDay >= state.player.day) {
      return { state, ok: false, message: `Kamu sudah bertemu ${char.name} hari ini. Kembali lagi besok!` };
    }
    if (state.player.energy < RelationshipConfig.CHAT_ENERGY_COST) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${RelationshipConfig.CHAT_ENERGY_COST} energi untuk mengobrol.`,
      };
    }

    const moodMod = entry.mood === 'HAPPY' ? 1 : entry.mood === 'UPSET' ? -2 : 0;
    const gain = Math.max(3, RelationshipConfig.CHAT_AFFECTION_GAIN + moodMod);
    const nextAffection = Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain);
    const nextMood =
      entry.mood === 'UPSET' ? 'NEUTRAL' : nextAffection >= 40 || entry.mood === 'HAPPY' ? 'HAPPY' : 'NEUTRAL';

    const nextEntry: RelationshipProgressState = {
      ...entry,
      affection: nextAffection,
      mood: nextMood,
      lastMetDay: state.player.day,
      lastAttentionDay: state.player.day,
      lowAffectionDays: nextAffection > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD ? 0 : entry.lowAffectionDays,
    };

    const stage = getRelationshipStage(nextAffection, nextEntry.isPartner);
    const greeting = char.greetings[stage];
    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'CHAT',
      title: `Obrolan dengan ${char.name} (${getRelationshipStageLabel(stage)})`,
      text: `"${greeting}" (+${gain} Afeksi)`,
      day: state.player.day,
    };

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - RelationshipConfig.CHAT_ENERGY_COST),
      relationships: { ...rels, [char.id]: nextEntry },
      lastRelationshipScene: scene,
    };
    const msg = `Mengobrol dengan ${char.name}: +${gain} Afeksi (${nextAffection}/100, ${getMoodLabel(nextMood)}).`;
    let nextLogs = appendLog(state.logs, char.world, msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  giveRelationshipGift(
    state: GameSaveData,
    characterId: string,
    itemId: string,
    now: number = Date.now()
  ): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) {
      return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    }
    const item = resolveItemById(itemId);
    if (!item || getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: 'Hadiah tidak ada di inventori.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId] ?? createDefaultRelationshipProgress(characterId);
    if (entry.lastMetDay >= state.player.day) {
      return { state, ok: false, message: `Kamu sudah bertemu ${char.name} hari ini.` };
    }
    if (state.player.energy < RelationshipConfig.GIFT_ENERGY_COST) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${RelationshipConfig.GIFT_ENERGY_COST} energi.`,
      };
    }

    const isLiked = char.likedGiftTypes.includes(item.type);
    const isDisliked = char.dislikedGiftTypes.includes(item.type);

    if (isDisliked) {
      const nextAff = Math.max(0, entry.affection + RelationshipConfig.GIFT_DISLIKED_AFFECTION);
      const nextEntry: RelationshipProgressState = {
        ...entry,
        affection: nextAff,
        mood: entry.isPartner ? 'UPSET' : 'NEUTRAL',
        lastMetDay: state.player.day,
        lastAttentionDay: state.player.day,
      };
      const scene: RelationshipSceneCard = {
        id: `rel_scene_${now}`,
        characterId: char.id,
        characterName: char.name,
        avatarEmoji: char.avatarEmoji,
        kind: 'GIFT',
        title: `${char.name} Menolak dengan Sopan`,
        text: `"Maaf ya, ${item.name} kurang sesuai dengan seleraku. Simpan saja untuk kebutuhanmu sendiri!" (Barang dikembalikan ke tasmu)`,
        day: state.player.day,
      };
      const msg = `${char.name} menolak sopan ${item.name} karena kurang menyukainya (${RelationshipConfig.GIFT_DISLIKED_AFFECTION} Afeksi).`;
      const nextLogs = appendLog(state.logs, char.world, msg, state.player.day, now);
      return {
        ok: true,
        message: msg,
        state: {
          ...state,
          player: {
            ...state.player,
            energy: Math.max(0, state.player.energy - RelationshipConfig.GIFT_ENERGY_COST),
            relationships: { ...rels, [char.id]: nextEntry },
            lastRelationshipScene: scene,
          },
          logs: nextLogs,
        },
      };
    }

    const gain = isLiked ? RelationshipConfig.GIFT_LIKED_AFFECTION : RelationshipConfig.GIFT_NEUTRAL_AFFECTION;
    const nextAff = Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain);
    const nextMood = isLiked ? 'HAPPY' : entry.mood === 'UPSET' ? 'NEUTRAL' : 'HAPPY';
    const nextInventory = addInventoryItem(state.inventory, itemId, -1);
    const nextEntry: RelationshipProgressState = {
      ...entry,
      affection: nextAff,
      mood: nextMood,
      giftsGiven: entry.giftsGiven + 1,
      lastMetDay: state.player.day,
      lastAttentionDay: state.player.day,
      lowAffectionDays: nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD ? 0 : entry.lowAffectionDays,
    };

    const reaction = isLiked
      ? `"Wah, aku suka sekali ${item.name}! Kamu benar-benar perhatian!" (+${gain} Afeksi)`
      : `"Terima kasih untuk ${item.name}! Ini sangat berguna." (+${gain} Afeksi)`;

    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'GIFT',
      title: `Hadiah untuk ${char.name}`,
      text: reaction,
      day: state.player.day,
    };

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - RelationshipConfig.GIFT_ENERGY_COST),
      weaponId: state.player.weaponId === itemId && getItemQuantity(nextInventory, itemId) <= 0 ? null : state.player.weaponId,
      armorId: state.player.armorId === itemId && getItemQuantity(nextInventory, itemId) <= 0 ? null : state.player.armorId,
      accessoryId: state.player.accessoryId === itemId && getItemQuantity(nextInventory, itemId) <= 0 ? null : state.player.accessoryId,
      relationships: { ...rels, [char.id]: nextEntry },
      lastRelationshipScene: scene,
    };
    const msg = isLiked
      ? `${char.name} sangat menyukai hadiah ${item.name}! (+${gain} Afeksi)`
      : `Memberi ${item.name} kepada ${char.name} (+${gain} Afeksi).`;
    let nextLogs = appendLog(state.logs, char.world, msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      state: { ...state, player: nextPlayer, inventory: nextInventory, logs: nextLogs },
    };
  },

  goOnRelationshipDate(
    state: GameSaveData,
    characterId: string,
    dateId: DateActivityDefinition['id'],
    now: number = Date.now()
  ): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    const dateDef = DATE_ACTIVITY_MAP[dateId];
    if (!char || !dateDef) {
      return { state, ok: false, message: 'Aktivitas kencan atau karakter tidak ditemukan.' };
    }
    const todayDates = state.player.dateDay === state.player.day ? state.player.datesTodayCount : 0;
    if (todayDates >= RelationshipConfig.MAX_DATES_PER_DAY) {
      return {
        state,
        ok: false,
        message: `Batas kencan harian (${RelationshipConfig.MAX_DATES_PER_DAY}×/hari) sudah tercapai.`,
      };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId] ?? createDefaultRelationshipProgress(characterId);
    if (entry.lastDateDay >= state.player.day) {
      return { state, ok: false, message: `Kamu sudah berkencan dengan ${char.name} hari ini.` };
    }
    if (state.player.energy < dateDef.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${dateDef.energyCost} energi.` };
    }
    if (state.player.money < dateDef.moneyCost) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup! Butuh ${formatRupiah(dateDef.moneyCost)} untuk ${dateDef.name}.`,
      };
    }

    const isDislikedDate = char.dislikedDateIds.includes(dateId);
    if (isDislikedDate && entry.affection < 30) {
      const scene: RelationshipSceneCard = {
        id: `rel_scene_${now}`,
        characterId: char.id,
        characterName: char.name,
        avatarEmoji: char.avatarEmoji,
        kind: 'DATE',
        title: `${char.name} Menolak Ajakan ${dateDef.name}`,
        text: `"Maaf ya, aku kurang nyaman dengan aktivitas ${dateDef.name.toLowerCase()} saat ini. Bagaimana kalau pilih kegiatan lain?"`,
        day: state.player.day,
      };
      return {
        ok: false,
        message: `${char.name} kurang cocok dengan ${dateDef.name} (coba aktivitas kesukaannya).`,
        state: {
          ...state,
          player: {
            ...state.player,
            lastRelationshipScene: scene,
          },
        },
      };
    }

    const isLikedDate = char.likedDateIds.includes(dateId);
    const gain = isLikedDate
      ? dateDef.baseAffection + dateDef.likedBonusAffection
      : isDislikedDate
        ? Math.max(4, dateDef.baseAffection - 4)
        : dateDef.baseAffection;
    const nextAff = Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain);
    const nextEntry: RelationshipProgressState = {
      ...entry,
      affection: nextAff,
      mood: isDislikedDate && entry.mood === 'UPSET' ? 'NEUTRAL' : 'HAPPY',
      datesCompleted: entry.datesCompleted + 1,
      lastDateDay: state.player.day,
      lastAttentionDay: state.player.day,
      lowAffectionDays: nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD ? 0 : entry.lowAffectionDays,
    };

    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'DATE',
      title: `${dateDef.icon} Kencan ${dateDef.name} bersama ${char.name}`,
      text: `${dateDef.sceneTemplate} ${
        isLikedDate ? `${char.name} terlihat sangat menikmati momen ini!` : 'Kalian menikmati waktu santai yang berkesan.'
      } (+${gain} Afeksi)`,
      day: state.player.day,
    };

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - dateDef.energyCost),
      money: state.player.money - dateDef.moneyCost,
      dateDay: state.player.day,
      datesTodayCount: todayDates + 1,
      relationships: { ...rels, [char.id]: nextEntry },
      lastRelationshipScene: scene,
    };

    const msg = `Kencan ${dateDef.name} dengan ${char.name}: +${gain} Afeksi (-${formatRupiah(dateDef.moneyCost)}, -${dateDef.energyCost} Energi).`;
    let nextLogs = appendLog(state.logs, char.world, msg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;

    return {
      ok: true,
      message: msg,
      unlockToasts: streakRes.unlockToasts,
      state: { ...state, player: nextPlayer, logs: nextLogs },
    };
  },

  helpRelationshipQuest(state: GameSaveData, characterId: string, now: number = Date.now()): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) {
      return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId] ?? createDefaultRelationshipProgress(characterId);
    if (entry.chapterUnlocked >= char.chapters.length) {
      return { state, ok: false, message: `Semua 5 bab kisah pribadi ${char.name} telah selesai!` };
    }
    if (entry.lastMetDay >= state.player.day) {
      return { state, ok: false, message: `Kamu sudah berinteraksi dengan ${char.name} hari ini.` };
    }

    const nextChapter = char.chapters[entry.chapterUnlocked];
    const reqMinAff: Record<RelationshipChapterDefinition['requiredStage'], number> = {
      STRANGER: 0,
      FRIEND: RelationshipConfig.STAGE_FRIEND_MIN,
      CLOSE: RelationshipConfig.STAGE_CLOSE_MIN,
      SWEETHEART: RelationshipConfig.STAGE_SWEETHEART_MIN,
      PARTNER: RelationshipConfig.STAGE_PARTNER_AFFECTION_MIN,
    };
    const needAff = reqMinAff[nextChapter.requiredStage];
    const meetsStage =
      nextChapter.requiredStage === 'PARTNER'
        ? entry.isPartner || entry.affection >= needAff
        : entry.affection >= needAff;

    if (!meetsStage) {
      return {
        state,
        ok: false,
        message: `Bab ${nextChapter.chapter} (${nextChapter.title}) butuh tahap ${getRelationshipStageLabel(nextChapter.requiredStage)} (${needAff} Afeksi).`,
      };
    }
    if (state.player.energy < nextChapter.questEnergyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${nextChapter.questEnergyCost} energi untuk membantu ${nextChapter.questTitle}.`,
      };
    }

    const gain = RelationshipConfig.QUEST_CHAPTER_AFFECTION_GAIN;
    const nextAff = Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + gain);
    const nextChapterNum = entry.chapterUnlocked + 1;
    const nextEntry: RelationshipProgressState = {
      ...entry,
      affection: nextAff,
      mood: 'HAPPY',
      chapterUnlocked: nextChapterNum,
      lastMetDay: state.player.day,
      lastAttentionDay: state.player.day,
      lowAffectionDays: nextAff > RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD ? 0 : entry.lowAffectionDays,
    };

    const tierBonusXp = 20 * getHeroTier(state.player.heroLevel);
    const leveled = applyXpAndLevelUp(
      {
        ...state.player,
        energy: Math.max(0, state.player.energy - nextChapter.questEnergyCost),
      },
      tierBonusXp
    );

    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'CHAPTER',
      title: `Bab ${nextChapter.chapter}: ${nextChapter.title}`,
      text: `${nextChapter.storyText} (+${gain} Afeksi, +${tierBonusXp} XP Pahlawan)`,
      day: state.player.day,
    };

    let nextPlayer: PlayerState = {
      ...leveled.player,
      relationships: { ...rels, [char.id]: nextEntry },
      lastRelationshipScene: scene,
    };

    const msg = `Misi Pribadi ${char.name} (Bab ${nextChapterNum}/5): ${nextChapter.title} selesai! (+${gain} Afeksi, +${tierBonusXp} XP)`;
    let nextLogs = appendLog(state.logs, char.world, msg, nextPlayer.day, now);
    const unlockToasts = [...leveled.unlockToasts];
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

    return {
      ok: true,
      message: msg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  },

  proposeConfession(state: GameSaveData, characterId: string, now: number = Date.now()): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) {
      return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId] ?? createDefaultRelationshipProgress(characterId);
    if (entry.isPartner) {
      return { state, ok: false, message: `${char.name} sudah menjadi pasanganmu.` };
    }
    if (entry.affection < RelationshipConfig.CONFESSION_MIN_AFFECTION) {
      return {
        state,
        ok: false,
        message: `Capai tahap Dekat (${RelationshipConfig.CONFESSION_MIN_AFFECTION}+ Afeksi) terlebih dahulu untuk menyatakan perasaan.`,
      };
    }

    const activePartners = getActivePartnerProgressList(state.player);
    if (activePartners.length >= RelationshipConfig.MAX_PARTNERS) {
      const scene: RelationshipSceneCard = {
        id: `rel_scene_${now}`,
        characterId: char.id,
        characterName: char.name,
        avatarEmoji: char.avatarEmoji,
        kind: 'CONFESSION_DECLINE',
        title: `Batas Pasangan Tercapai (${RelationshipConfig.MAX_PARTNERS}/${RelationshipConfig.MAX_PARTNERS})`,
        text: `"Aku menghargai ketulusanmu, tetapi kamu sudah memiliki ${RelationshipConfig.MAX_PARTNERS} pasangan. Jaga komitmen yang sudah ada terlebih dahulu ya."`,
        day: state.player.day,
      };
      return {
        ok: false,
        message: `Maksimal ${RelationshipConfig.MAX_PARTNERS} pasangan tercapai.`,
        state: {
          ...state,
          player: { ...state.player, lastRelationshipScene: scene },
        },
      };
    }

    const willAccept =
      entry.affection >= RelationshipConfig.CONFESSION_ACCEPT_AFFECTION && entry.mood !== 'UPSET';

    if (!willAccept) {
      const nextEntry: RelationshipProgressState = {
        ...entry,
        lastMetDay: state.player.day,
        lastAttentionDay: state.player.day,
      };
      const reasonHint =
        entry.mood === 'UPSET'
          ? '(Perbaiki suasana hatinya terlebih dahulu)'
          : `(Naikkan Afeksi minimal ${RelationshipConfig.CONFESSION_ACCEPT_AFFECTION} agar lebih siap)`;
      const scene: RelationshipSceneCard = {
        id: `rel_scene_${now}`,
        characterId: char.id,
        characterName: char.name,
        avatarEmoji: char.avatarEmoji,
        kind: 'CONFESSION_DECLINE',
        title: `${char.name} Menjawab dengan Tulus`,
        text: `"${char.confessionDeclineLine}" ${reasonHint}`,
        day: state.player.day,
      };
      const msg = `${char.name} menunda penerimaan pernyataan perasaanmu. ${reasonHint}`;
      const nextLogs = appendLog(state.logs, char.world, msg, state.player.day, now);
      return {
        ok: true,
        message: msg,
        state: {
          ...state,
          player: {
            ...state.player,
            relationships: { ...rels, [char.id]: nextEntry },
            lastRelationshipScene: scene,
          },
          logs: nextLogs,
        },
      };
    }

    const nextAff = Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + RelationshipConfig.CONFESSION_ACCEPT_BONUS);
    const nextEntry: RelationshipProgressState = {
      ...entry,
      affection: nextAff,
      isPartner: true,
      mood: 'HAPPY',
      lastMetDay: state.player.day,
      lastAttentionDay: state.player.day,
      lowAffectionDays: 0,
    };
    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'CONFESSION_ACCEPT',
      title: `Resmi Menjadi Pasangan: ${char.name}!`,
      text: `"${char.confessionAcceptLine}" (Bonus peran ${char.roleBenefitLabel} kini aktif!)`,
      day: state.player.day,
    };

    const msg = `${char.name} menerima pernyataanmu dan resmi menjadi Pasangan!`;
    const nextLogs = appendLog(state.logs, char.world, msg, state.player.day, now);

    return {
      ok: true,
      message: msg,
      unlockToasts: [msg],
      state: {
        ...state,
        player: {
          ...state.player,
          relationships: { ...rels, [char.id]: nextEntry },
          lastRelationshipScene: scene,
        },
        logs: nextLogs,
      },
    };
  },

  breakUpRelationship(state: GameSaveData, characterId: string, now: number = Date.now()): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) {
      return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId];
    if (!entry?.isPartner) {
      return { state, ok: false, message: `${char.name} bukan pasanganmu saat ini.` };
    }

    const nextEntry: RelationshipProgressState = {
      ...entry,
      isPartner: false,
      livesInHome: false,
      assignedBusinessId: null,
      mood: 'NEUTRAL',
      lowAffectionDays: 0,
      affection: Math.max(10, entry.affection - 15),
    };
    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: char.id,
      characterName: char.name,
      avatarEmoji: char.avatarEmoji,
      kind: 'BREAKUP',
      title: `Mengakhiri Komitmen dengan ${char.name}`,
      text: `"${char.breakupLine}"`,
      day: state.player.day,
    };
    const msg = `Mengakhiri hubungan pasangan dengan ${char.name} secara baik-baik.`;
    const nextLogs = appendLog(state.logs, char.world, msg, state.player.day, now);
    const nextConflict =
      state.player.pendingRelationshipConflict?.primaryCharId === char.id ||
      state.player.pendingRelationshipConflict?.secondaryCharId === char.id
        ? null
        : state.player.pendingRelationshipConflict;

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: {
          ...state.player,
          relationships: { ...rels, [char.id]: nextEntry },
          pendingRelationshipConflict: nextConflict,
          lastRelationshipScene: scene,
        },
        logs: nextLogs,
      },
    };
  },

  togglePartnerHomeLiving(state: GameSaveData, characterId: string, now: number = Date.now()): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId];
    if (!entry?.isPartner) {
      return { state, ok: false, message: 'Hanya pasangan yang dapat tinggal bersama di Rumah.' };
    }
    if (!state.player.home?.tier) {
      return { state, ok: false, message: 'Beli Rumah di tab Fantasi terlebih dahulu.' };
    }
    if (state.player.home.upkeepUnpaid) {
      return { state, ok: false, message: 'Lunasi tunggakan perawatan Rumah terlebih dahulu.' };
    }

    const maxSlots = getHomeMaxPartnerSlots(state.player.home.tier);
    const turningOn = !entry.livesInHome;
    if (turningOn) {
      const currentLiving = Object.values(rels).filter((r) => r.isPartner && r.livesInHome).length;
      if (currentLiving >= maxSlots) {
        return {
          state,
          ok: false,
          message: `Kapasitas Rumah (${maxSlots} pasangan) penuh! Tingkatkan tipe Rumah untuk menampung lebih banyak pasangan.`,
        };
      }
    }

    const nextEntry: RelationshipProgressState = {
      ...entry,
      livesInHome: turningOn,
    };
    const msg = turningOn
      ? `${char.name} kini tinggal di Rumah (+${RelationshipConfig.HOME_LIVING_HP_PER_PARTNER} HP & +${RelationshipConfig.HOME_LIVING_ENERGY_PER_PARTNER} Energi saat istirahat).`
      : `${char.name} kembali ke tempat tinggalnya masing-masing.`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, state.player.day, now);
    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: {
          ...state.player,
          relationships: { ...rels, [char.id]: nextEntry },
        },
        logs: nextLogs,
      },
    };
  },

  assignPartnerBusiness(
    state: GameSaveData,
    characterId: string,
    businessId: BusinessId | null,
    now: number = Date.now()
  ): ActionResult {
    const char = RELATIONSHIP_CHARACTER_MAP[characterId];
    if (!char) return { state, ok: false, message: 'Karakter tidak ditemukan.' };
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const entry = rels[characterId];
    if (!entry?.isPartner) {
      return { state, ok: false, message: 'Hanya pasangan yang dapat membantu mengelola Usaha.' };
    }

    if (businessId !== null) {
      const owned = (state.player.businesses ?? []).find((b) => b.id === businessId);
      if (!owned) {
        return { state, ok: false, message: 'Usaha tersebut belum kamu miliki di tab Fantasi.' };
      }
    }

    const updatedRels: Record<string, RelationshipProgressState> = { ...rels };
    if (businessId !== null) {
      for (const [id, r] of Object.entries(updatedRels)) {
        if (id !== characterId && r.assignedBusinessId === businessId) {
          updatedRels[id] = { ...r, assignedBusinessId: null };
        }
      }
    }
    updatedRels[characterId] = { ...entry, assignedBusinessId: businessId };

    const bizName =
      businessId !== null
        ? state.player.businesses.find((b) => b.id === businessId)?.customName ||
          getBusinessDef(businessId)?.name ||
          businessId
        : null;
    const msg = bizName
      ? `${char.name} kini membantu mengelola ${bizName} (+${RelationshipConfig.BUSINESS_HELPER_INCOME_PCT}% pendapatan usaha).`
      : `${char.name} dilepas dari tugas pengelolaan usaha.`;
    const nextLogs = appendLog(state.logs, 'FANTASY', msg, state.player.day, now);

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: {
          ...state.player,
          relationships: updatedRels,
        },
        logs: nextLogs,
      },
    };
  },

  resolveRelationshipConflict(
    state: GameSaveData,
    choice: RelationshipConflictChoice,
    now: number = Date.now()
  ): ActionResult {
    const conflict = state.player.pendingRelationshipConflict;
    if (!conflict) {
      return { state, ok: false, message: 'Tidak ada konflik hubungan yang perlu diselesaikan.' };
    }
    const rels = hydrateRelationshipsMap(state.player.relationships);
    const primaryChar = RELATIONSHIP_CHARACTER_MAP[conflict.primaryCharId];
    const entry = rels[conflict.primaryCharId];
    if (!primaryChar || !entry) {
      return {
        ok: true,
        message: 'Konflik diselesaikan.',
        state: {
          ...state,
          player: { ...state.player, pendingRelationshipConflict: null },
        },
      };
    }

    let energyCost = 0;
    let moneyCost = 0;
    let affGain = 0;
    let nextMood: RelationshipProgressState['mood'] = 'NEUTRAL';
    let label = '';

    if (choice === 'TALK') {
      energyCost = RelationshipConfig.CONFLICT_TALK_ENERGY;
      affGain = 6;
      nextMood = entry.mood === 'UPSET' ? 'NEUTRAL' : 'HAPPY';
      label = 'Bicara Baik-Baik';
    } else if (choice === 'GIFT') {
      moneyCost = RelationshipConfig.CONFLICT_GIFT_MONEY;
      affGain = 12;
      nextMood = 'HAPPY';
      label = 'Beri Tanda Perhatian';
    } else {
      energyCost = RelationshipConfig.CONFLICT_APOLOGIZE_ENERGY;
      affGain = 5;
      nextMood = 'NEUTRAL';
      label = 'Minta Maaf Tulus';
    }

    if (state.player.energy < energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${energyCost} energi.` };
    }
    if (state.player.money < moneyCost) {
      return { state, ok: false, message: `Uang tidak cukup! Butuh ${formatRupiah(moneyCost)}.` };
    }

    const updatedRels: Record<string, RelationshipProgressState> = {
      ...rels,
      [primaryChar.id]: {
        ...entry,
        affection: Math.min(RelationshipConfig.MAX_AFFECTION, entry.affection + affGain),
        mood: nextMood,
        lastAttentionDay: state.player.day,
        lowAffectionDays: 0,
      },
    };

    if (conflict.secondaryCharId && updatedRels[conflict.secondaryCharId]) {
      const sec = updatedRels[conflict.secondaryCharId];
      updatedRels[conflict.secondaryCharId] = {
        ...sec,
        affection: Math.min(RelationshipConfig.MAX_AFFECTION, sec.affection + Math.floor(affGain / 2)),
        mood: sec.mood === 'UPSET' ? 'NEUTRAL' : 'HAPPY',
        lastAttentionDay: state.player.day,
      };
    }

    const scene: RelationshipSceneCard = {
      id: `rel_scene_${now}`,
      characterId: primaryChar.id,
      characterName: primaryChar.name,
      avatarEmoji: primaryChar.avatarEmoji,
      kind: 'CONFLICT',
      title: `Damai Kembali: ${label}`,
      text: `Kamu memilih ${label}. ${primaryChar.name} mengangguk lega dan suasana kembali hangat (+${affGain} Afeksi).`,
      day: state.player.day,
    };

    const msg = `Masalah dengan ${primaryChar.name} selesai (${label}): +${affGain} Afeksi, suasana hati ${getMoodLabel(nextMood)}.`;
    const nextLogs = appendLog(state.logs, primaryChar.world, msg, state.player.day, now);

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: {
          ...state.player,
          energy: Math.max(0, state.player.energy - energyCost),
          money: state.player.money - moneyCost,
          relationships: updatedRels,
          pendingRelationshipConflict: null,
          lastRelationshipScene: scene,
        },
        logs: nextLogs,
      },
    };
  },

  clearRelationshipScene(state: GameSaveData): ActionResult {
    return {
      ok: true,
      message: '',
      state: {
        ...state,
        player: {
          ...state.player,
          lastRelationshipScene: null,
        },
      },
    };
  },
};

function processDailyRelationshipsAdvance(
  player: PlayerState,
  nextDay: number,
  logs: GameLog[],
  unlockToasts: string[],
  rng: RandomFn,
  now: number
): {
  relationships: Record<string, RelationshipProgressState>;
  pendingConflict: RelationshipConflictState | null;
  logs: GameLog[];
} {
  const nextRels = hydrateRelationshipsMap(player.relationships);
  let nextLogs = logs;

  // Clean up invalid home/business references
  const homeActive = Boolean(player.home?.tier) && !player.home?.upkeepUnpaid;
  const ownedBizIds = new Set((player.businesses ?? []).map((b) => b.id));

  for (const char of RELATIONSHIP_CHARACTERS) {
    const r = { ...nextRels[char.id] };
    if (r.assignedBusinessId && !ownedBizIds.has(r.assignedBusinessId)) {
      r.assignedBusinessId = null;
    }
    if (!player.home?.tier) {
      r.livesInHome = false;
    }

    const lastAtt = Math.max(1, r.lastAttentionDay || r.lastMetDay || 1);
    const daysIgnored = nextDay - lastAtt;

    if (r.affection > 0 && daysIgnored >= RelationshipConfig.DECAY_IGNORE_DAYS) {
      r.affection = Math.max(0, r.affection - RelationshipConfig.DECAY_PER_DAY);
      if (r.isPartner) {
        r.mood = r.mood === 'HAPPY' ? 'NEUTRAL' : 'UPSET';
      }
    }

    if (r.isPartner) {
      if (r.affection <= RelationshipConfig.LEAVE_LOW_AFFECTION_THRESHOLD) {
        r.lowAffectionDays = (r.lowAffectionDays ?? 0) + 1;
        if (r.lowAffectionDays >= RelationshipConfig.LEAVE_CONSECUTIVE_DAYS) {
          r.isPartner = false;
          r.livesInHome = false;
          r.assignedBusinessId = null;
          r.mood = 'NEUTRAL';
          r.lowAffectionDays = 0;
          const leaveMsg = `${char.name} memilih mengakhiri hubungan karena afeksi terlalu rendah selama ${RelationshipConfig.LEAVE_CONSECUTIVE_DAYS} hari.`;
          unlockToasts.push(leaveMsg);
          nextLogs = appendLog(nextLogs, char.world, leaveMsg, nextDay, now + 8);
        }
      } else {
        r.lowAffectionDays = 0;
      }
    } else {
      r.lowAffectionDays = 0;
    }

    nextRels[char.id] = r;
  }

  let pendingConflict: RelationshipConflictState | null = player.pendingRelationshipConflict ?? null;
  if (!pendingConflict) {
    const partners = Object.values(nextRels).filter((r) => r.isPartner);
    if (partners.length >= 2) {
      const sortedByAtt = [...partners].sort(
        (a, b) => (a.lastAttentionDay || 1) - (b.lastAttentionDay || 1)
      );
      const leastAtt = sortedByAtt[0];
      const mostAtt = sortedByAtt[sortedByAtt.length - 1];
      const gap = (mostAtt.lastAttentionDay || 1) - (leastAtt.lastAttentionDay || 1);

      if (gap >= RelationshipConfig.JEALOUSY_ATTENTION_GAP_DAYS) {
        const cLeast = RELATIONSHIP_CHARACTER_MAP[leastAtt.characterId];
        const cMost = RELATIONSHIP_CHARACTER_MAP[mostAtt.characterId];
        if (cLeast && cMost) {
          nextRels[leastAtt.characterId] = { ...nextRels[leastAtt.characterId], mood: 'UPSET' };
          pendingConflict = {
            id: `rel_conf_${nextDay}_${cLeast.id}`,
            type: 'JEALOUSY',
            primaryCharId: cLeast.id,
            secondaryCharId: cMost.id,
            title: `Kecemburuan Kecil: ${cLeast.name}`,
            description: `${cLeast.name} merasa agak tersisih karena beberapa hari terakhir perhatianmu lebih banyak tertuju ke ${cMost.name}.`,
            createdDay: nextDay,
          };
          const cMsg = `${cLeast.name} merasa kurang diperhatikan. Selesaikan di tab Hubungan!`;
          unlockToasts.push(cMsg);
          nextLogs = appendLog(nextLogs, cLeast.world, cMsg, nextDay, now + 9);
        }
      } else {
        // Check personality clash between active partners
        outer: for (let i = 0; i < partners.length; i++) {
          const defA = RELATIONSHIP_CHARACTER_MAP[partners[i].characterId];
          if (!defA) continue;
          for (let j = i + 1; j < partners.length; j++) {
            const defB = RELATIONSHIP_CHARACTER_MAP[partners[j].characterId];
            if (defB && defA.clashesWith.includes(defB.id) && rng() < 0.35) {
              nextRels[defA.id] = { ...nextRels[defA.id], mood: 'UPSET' };
              pendingConflict = {
                id: `rel_clash_${nextDay}_${defA.id}_${defB.id}`,
                type: 'CLASH',
                primaryCharId: defA.id,
                secondaryCharId: defB.id,
                title: `Perbedaan Sifat: ${defA.name} & ${defB.name}`,
                description: `${defA.name} dan ${defB.name} berselisih paham soal jadwal dan kebiasaan. Bantu tenangkan keadaan agar keduanya kembali nyaman!`,
                createdDay: nextDay,
              };
              const cMsg = `Terjadi perselisihan kecil antara ${defA.name} & ${defB.name}. Cek tab Hubungan!`;
              unlockToasts.push(cMsg);
              nextLogs = appendLog(nextLogs, defA.world, cMsg, nextDay, now + 9);
              break outer;
            }
          }
        }
      }
    }
  }

  void homeActive;
  return { relationships: nextRels, pendingConflict, logs: nextLogs };
}

function resolveDungeonFloor(
  state: GameSaveData,
  floor: number,
  rng: RandomFn,
  now: number
): ActionResult {
  const floorEnemyTypes: EnemyType[] = ['GOBLIN', 'UNDEAD', 'DRAGON'];
  const floorLootPools: string[][] = [
    ['loot_goblin_fang', 'mat_forest_herb'],
    ['loot_mana_shard', 'mat_ancient_ore', 'mat_rune_shard'],
    ['loot_soul_stone', 'loot_wyvern_scale', 'mat_shadow_dust'],
  ];

  const enemyType = floorEnemyTypes[floor - 1] ?? 'GOBLIN';
  const heroPower = getHeroPower(state.player);
  const floorDifficulty = 16 + floor * 11 + Math.max(0, state.player.heroLevel - 1) * 3;
  const extraWinPct = getPlayerQuestExtraWinBonusPct(state.player);
  const winChance = calculateWinChance(
    heroPower,
    floorDifficulty,
    state.player.activePotionAttackBonus > 0,
    getAccessoryLuckBonus(state.player),
    extraWinPct
  );

  const won = rng() <= winChance;
  const shieldTriggered = !won && state.player.shieldScrollActive;

  const currentDungeon = state.player.dungeon;
  let nextPlayer: PlayerState = {
    ...state.player,
    shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
  };
  let nextInventory = state.inventory.map((e) => ({ ...e }));
  let nextLogs = state.logs;
  const unlockToasts: string[] = [];

  if (won) {
    const pool = floorLootPools[floor - 1] ?? floorLootPools[0];
    const droppedId = pool[Math.floor(rng() * pool.length)] ?? pool[0];
    const floorMoney = 20_000 * floor;
    const floorXp = 30 * floor;
    const damage = Math.max(3, 8 + floor * 4 - Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2));

    nextPlayer.hp = Math.max(1, nextPlayer.hp - damage);
    const totalMoney = currentDungeon.accumulatedMoney + floorMoney;
    const totalXp = currentDungeon.accumulatedXp + floorXp;
    const totalLoot = [...currentDungeon.accumulatedLootIds, droppedId];

    const bestiaryRes = recordEnemyDefeatAndBounties(nextPlayer, enemyType, {}, nextLogs, now);
    nextPlayer = bestiaryRes.player;
    nextLogs = bestiaryRes.logs;
    unlockToasts.push(...bestiaryRes.unlockToasts);

    const dropName = resolveItemById(droppedId)?.name ?? droppedId;

    if (floor >= 3) {
      const grandBonusMoney = 40_000;
      const finalMoney = totalMoney + grandBonusMoney;
      for (const id of totalLoot) {
        nextInventory = addInventoryItem(nextInventory, id, 1);
      }
      nextInventory = addInventoryItem(nextInventory, 'pot_greater_healing', 1);
      nextPlayer.money += finalMoney;
      nextPlayer.totalMoneyEarned += finalMoney;

      const leveled = applyXpAndLevelUp(nextPlayer, totalXp);
      nextPlayer = leveled.player;
      unlockToasts.push(...leveled.unlockToasts);

      const summary = `Lantai 3 Dungeon ditaklukkan! Membawa pulang ${formatRupiah(finalMoney)}, +${totalXp} XP, ${totalLoot.length} jarahan, dan 1× Ramuan Pemulih Agung!`;
      nextPlayer.dungeon = {
        active: false,
        floor: 0,
        maxFloors: 3,
        awaitingChoice: false,
        accumulatedMoney: 0,
        accumulatedXp: 0,
        accumulatedLootIds: [],
        lastFloorText: summary,
      };

      nextLogs = appendLog(nextLogs, 'FANTASY', summary, nextPlayer.day, now);
      const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
      nextPlayer = streakRes.player;
      nextLogs = streakRes.logs;
      unlockToasts.push(...streakRes.unlockToasts);
      const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

      return {
        ok: true,
        message: summary,
        unlockToasts,
        completedGoalTitles: goalRes.completedGoalTitles,
        endingTriggered: goalRes.endingTriggered,
        state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
      };
    }

    const floorMsg = `Menang di Lantai ${floor} (${ENEMY_LABELS[enemyType]}): Simpan sementara +${formatRupiah(floorMoney)}, +${floorXp} XP, ${dropName}. Pilih Lanjut atau Mundur!`;
    nextPlayer.dungeon = {
      active: true,
      floor,
      maxFloors: 3,
      awaitingChoice: true,
      accumulatedMoney: totalMoney,
      accumulatedXp: totalXp,
      accumulatedLootIds: totalLoot,
      lastFloorText: floorMsg,
    };

    nextLogs = appendLog(nextLogs, 'FANTASY', floorMsg, nextPlayer.day, now);
    const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
    nextPlayer = streakRes.player;
    nextLogs = streakRes.logs;
    unlockToasts.push(...streakRes.unlockToasts);
    const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

    return {
      ok: true,
      message: floorMsg,
      unlockToasts,
      completedGoalTitles: goalRes.completedGoalTitles,
      endingTriggered: goalRes.endingTriggered,
      state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
    };
  }

  const lossDamage = shieldTriggered ? 0 : 25 + floor * 10;
  nextPlayer.hp = Math.max(0, nextPlayer.hp - lossDamage);
  nextPlayer.mustRest = shieldTriggered ? false : nextPlayer.hp < GameConfig.MIN_HP_TO_QUEST;
  const failMsg = shieldTriggered
    ? `Kalah di Lantai ${floor} Dungeon, tapi Gulungan Perisai menyelamatkanmu (0 luka). Jarahan lantai ini gagal diamankan.`
    : `Kalah di Lantai ${floor} Dungeon melawan ${ENEMY_LABELS[enemyType]} (-${lossDamage} HP)! Jarahan sementara hangus.`;

  nextPlayer.dungeon = {
    active: false,
    floor: 0,
    maxFloors: 3,
    awaitingChoice: false,
    accumulatedMoney: 0,
    accumulatedXp: 0,
    accumulatedLootIds: [],
    lastFloorText: failMsg,
  };

  nextLogs = appendLog(nextLogs, 'FANTASY', failMsg, nextPlayer.day, now);
  const streakRes = applyDailyActionStreak(nextPlayer, nextLogs, now);
  nextPlayer = streakRes.player;
  nextLogs = streakRes.logs;
  unlockToasts.push(...streakRes.unlockToasts);
  const goalRes = evaluateGoalsAndEnding(nextPlayer, nextInventory, nextLogs, now);

  return {
    ok: true,
    message: failMsg,
    unlockToasts,
    completedGoalTitles: goalRes.completedGoalTitles,
    endingTriggered: goalRes.endingTriggered,
    state: { ...state, player: goalRes.player, inventory: goalRes.inventory, logs: goalRes.logs },
  };
}
