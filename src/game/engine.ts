import {
  BESTIARY_MILESTONES,
  ENEMY_FLAVOR_TEXT,
  ENEMY_LABELS,
  GameConfig,
  GOALS,
  INITIAL_BESTIARY,
  INITIAL_PLAYER,
  INITIAL_REGION_BOSS_CLEARED,
  INITIAL_REGION_PROGRESS,
  INITIAL_SKILLS,
  ITEM_MAP,
  ITEMS,
  JOBS,
  QUESTS,
  RANDOM_EVENT_MAP,
  RANDOM_EVENTS,
  REAL_ACTIVITIES,
  RECOVERY_ACTIONS,
  REGION_MAP,
  REGIONS,
  SKILLS,
  WORKSHOP_RECIPES,
} from './config';
import type {
  ActionResult,
  BattleReport,
  DailyBountyState,
  DungeonRunState,
  EnemyType,
  EquipSlot,
  ExploreOutcome,
  GameLog,
  GameSaveData,
  GoalDefinition,
  InventoryEntry,
  Item,
  PlayerState,
  QuestDefinition,
  RandomEventDefinition,
  RandomEventEffect,
  SkillId,
  WorldType,
} from './types';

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
  moneyCost: number;
  energyCost: number;
  ingredients: Array<{ itemId: string; quantity: number }>;
  powerGain: number;
}

export function formatRupiah(amount: number): string {
  return `Rp ${Math.max(0, Math.round(amount)).toLocaleString('id-ID')}`;
}

export function formatCompactRupiah(amount: number): string {
  const safe = Math.max(0, Math.round(amount));
  if (safe >= 1_000_000) {
    const whole = Math.floor(safe / 1_000_000);
    const tenth = Math.floor((safe % 1_000_000) / 100_000);
    return tenth === 0 ? `Rp ${whole}jt` : `Rp ${whole},${tenth}jt`;
  }
  if (safe >= 1_000) {
    return `Rp ${Math.floor(safe / 1_000)}rb`;
  }
  return `Rp ${safe}`;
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
  return player.weaponId ? ITEM_MAP[player.weaponId] ?? null : null;
}

export function getEquippedArmor(player: PlayerState): Item | null {
  return player.armorId ? ITEM_MAP[player.armorId] ?? null : null;
}

export function getEquippedAccessory(player: PlayerState): Item | null {
  return player.accessoryId ? ITEM_MAP[player.accessoryId] ?? null : null;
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
  return GameConfig.GEAR_UPGRADE_BASE_POWER + Math.floor(Math.max(0, craftingLevel - 1) / 3);
}

export function getMealFocusWinBonusPct(cookingLevel: number): number {
  return Math.min(15, 5 + Math.floor(((Math.max(1, cookingLevel) - 1) * 10) / 9));
}

export function getMealVitalityHpBuff(cookingLevel: number): number {
  return 15 + Math.max(0, cookingLevel - 1) * 3;
}

export function getNegotiationBonusPct(player: PlayerState): number {
  const level = getSkillLevel(player, 'negotiation');
  return Math.round((level - 1) * GameConfig.NEGOTIATION_BONUS_PER_LEVEL * 100);
}

export function getMaxHp(heroLevel: number, accessoryHpBonus: number = 0): number {
  return GameConfig.BASE_MAX_HP + (heroLevel - 1) * GameConfig.HP_PER_LEVEL + accessoryHpBonus;
}

export function getPlayerMaxHp(player: PlayerState): number {
  const fitnessBonus = Math.max(0, getSkillLevel(player, 'fitness') - 1) * GameConfig.FITNESS_HP_PER_LEVEL;
  const bestiaryBonus = getBestiaryBonuses(player).maxHpBonus;
  return getMaxHp(player.heroLevel, getAccessoryMaxHpBonus(player)) + fitnessBonus + bestiaryBonus;
}

export function getXpToNextLevel(heroLevel: number): number {
  return heroLevel * GameConfig.XP_PER_LEVEL_MULTIPLIER;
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
  return player.attack + player.defense + weaponPower + armorPower + bestiary.attackBonus + bestiary.defenseBonus;
}

export function getAvailableBossTier(player: PlayerState): number {
  const tier = Math.floor(player.heroLevel / 5);
  return tier > player.lastBossClearedTier ? tier : 0;
}

export function getQuestTargetDifficulty(quest: QuestDefinition, player: PlayerState): number {
  if (quest.difficulty !== 'BOSS') {
    return quest.baseDifficulty;
  }
  const tier = quest.bossTier ?? Math.max(1, getAvailableBossTier(player) || Math.floor(player.heroLevel / 5) || 1);
  return quest.baseDifficulty + tier * GameConfig.BOSS_DIFFICULTY_PER_TIER;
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

export function getItemEquipSlot(item: Item): EquipSlot | null {
  if (item.equipSlot) return item.equipSlot;
  if (item.type === 'weapon' || item.type === 'armor' || item.type === 'accessory') {
    return item.type;
  }
  return null;
}

export function isUsableItem(item: Item): boolean {
  return item.type === 'potion' || item.type === 'scroll' || item.type === 'food';
}

export function getGearUpgradeSpec(player: PlayerState, slot: 'weapon' | 'armor'): GearUpgradeSpec | null {
  const currentTier = slot === 'weapon' ? (player.weaponUpgrade ?? 0) : (player.armorUpgrade ?? 0);
  if (currentTier >= GameConfig.MAX_GEAR_UPGRADE) return null;
  const nextTier = currentTier + 1;
  const craftingLv = getSkillLevel(player, 'crafting');
  const ingredients: Array<{ itemId: string; quantity: number }> =
    slot === 'weapon'
      ? [{ itemId: 'mat_ancient_ore', quantity: nextTier >= 3 ? 2 : 1 }]
      : [{ itemId: 'mat_beast_hide', quantity: nextTier >= 3 ? 2 : 1 }];

  if (nextTier >= 3) {
    ingredients.push({ itemId: 'mat_rune_shard', quantity: 1 });
  }
  if (nextTier >= 4) {
    ingredients.push({ itemId: 'mat_shadow_dust', quantity: 1 });
  }

  return {
    slot,
    currentTier,
    nextTier,
    moneyCost: nextTier * 20_000,
    energyCost: 12 + nextTier * 2,
    ingredients,
    powerGain: getGearUpgradePowerPerTier(craftingLv),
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

export function getOnlinePriceInfo(item: Item, player: PlayerState): OnlinePriceInfo {
  const hash = deterministicHash(`online_${player.day}_${item.id}`);
  const step = hash % 14; // 0..13 -> 0.80..1.45
  const multiplier = Number((0.8 + step * 0.05).toFixed(2));
  const negotiationBonusPct = getNegotiationBonusPct(player);
  const negotiationMult = 1 + negotiationBonusPct / 100;
  const rawPrice = item.sellValue * multiplier * negotiationMult;
  const unitPrice = Math.max(500, Math.round(rawPrice / 500) * 500);
  const trend: 'UP' | 'DOWN' | 'NORMAL' =
    multiplier >= 1.15 ? 'UP' : multiplier <= 0.9 ? 'DOWN' : 'NORMAL';
  return { unitPrice, multiplier, trend, negotiationBonusPct };
}

export function getEffectiveLootSellValue(item: Item, player: PlayerState): number {
  if (item.type === 'loot' || item.type === 'material') {
    const negotiationMult = 1 + getNegotiationBonusPct(player) / 100;
    return Math.max(500, Math.round((item.sellValue * negotiationMult) / 500) * 500);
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
          const item = ITEM_MAP[entry.itemId];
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
      bestiary: { ...INITIAL_BESTIARY },
      bestiaryMilestones: {},
      bountyDay: 1,
      bounties: generateDailyBounties(1),
      dungeon: { ...INITIAL_PLAYER.dungeon, accumulatedLootIds: [] },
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
  const parsedBounties = Array.isArray(parsedPlayer.bounties) && parsedPlayer.bounties.length > 0 && parsedPlayer.bountyDay === day
    ? parsedPlayer.bounties
    : generateDailyBounties(day);

  return {
    player: {
      ...base.player,
      ...parsedPlayer,
      skills: {
        fitness: { ...INITIAL_SKILLS.fitness, ...(parsedPlayer.skills?.fitness ?? {}) },
        cooking: { ...INITIAL_SKILLS.cooking, ...(parsedPlayer.skills?.cooking ?? {}) },
        crafting: { ...INITIAL_SKILLS.crafting, ...(parsedPlayer.skills?.crafting ?? {}) },
        negotiation: { ...INITIAL_SKILLS.negotiation, ...(parsedPlayer.skills?.negotiation ?? {}) },
      },
      regionProgress: {
        ...INITIAL_REGION_PROGRESS,
        ...(parsedPlayer.regionProgress ?? {}),
      },
      regionBossCleared: {
        ...INITIAL_REGION_BOSS_CLEARED,
        ...(parsedPlayer.regionBossCleared ?? {}),
      },
      bestiary: {
        ...INITIAL_BESTIARY,
        ...(parsedPlayer.bestiary ?? {}),
      },
      bestiaryMilestones: {
        ...(parsedPlayer.bestiaryMilestones ?? {}),
      },
      bountyDay: day,
      bounties: parsedBounties,
      dungeon: {
        ...base.player.dungeon,
        ...(parsedPlayer.dungeon ?? {}),
        accumulatedLootIds: Array.isArray(parsedPlayer.dungeon?.accumulatedLootIds)
          ? parsedPlayer.dungeon.accumulatedLootIds
          : [],
      },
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
  let nextLevel = player.heroLevel;
  let nextXp = player.xp + xpGained;
  let nextAttack = player.attack;
  let nextDefense = player.defense;
  let nextHp = player.hp;
  let leveledUp = false;
  const unlockToasts: string[] = [];

  while (nextXp >= getXpToNextLevel(nextLevel)) {
    nextXp -= getXpToNextLevel(nextLevel);
    const prevLevel = nextLevel;
    nextLevel += 1;
    nextAttack += GameConfig.ATTACK_PER_LEVEL;
    nextDefense += GameConfig.DEFENSE_PER_LEVEL;
    const tempPlayer = { ...player, heroLevel: nextLevel };
    nextHp = getPlayerMaxHp(tempPlayer);
    leveledUp = true;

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
      unlockToasts.push('Terbuka: Bos "Kubah Titan Golem" (Level 10)!');
    }
    if (prevLevel < 11 && nextLevel >= 11) {
      unlockToasts.push('Terbuka: Wilayah "Kastil Bayangan" & Misi Elit "Sarang Wyrm Purba" (Level 11)!');
    }
    if (prevLevel < 15 && nextLevel >= 15) {
      unlockToasts.push('Terbuka: Bos Tertinggi "Puncak Kaisar Naga" (Level 15)!');
    }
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

  if (nextStreak >= GameConfig.STREAK_THRESHOLD_DAYS) {
    nextEnergy = Math.min(GameConfig.MAX_ENERGY, nextEnergy + GameConfig.STREAK_ENERGY_BONUS);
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
      const rewardItem = ITEM_MAP[goal.reward.itemId];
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
    if (state.player.energy < job.energyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.`,
      };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - job.energyCost),
      money: state.player.money + job.pay,
      totalMoneyEarned: state.player.totalMoneyEarned + job.pay,
    };

    const msg = `Menyelesaikan ${job.name}: +${formatRupiah(job.pay)} (-${job.energyCost} Energi).`;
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

  performRecovery(state: GameSaveData, actionId: 'EAT' | 'REST', now: number = Date.now()): ActionResult {
    const action = RECOVERY_ACTIONS.find((item) => item.id === actionId);
    if (!action) {
      return { state, ok: false, message: 'Aksi pemulihan tidak ditemukan.' };
    }
    if (state.player.money < action.moneyCost) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup untuk ${action.name} (${formatRupiah(action.moneyCost)}).`,
      };
    }

    const maxHp = getPlayerMaxHp(state.player);
    const nextEnergy = Math.min(GameConfig.MAX_ENERGY, state.player.energy + action.energyRestore);
    const nextHp = Math.min(maxHp, state.player.hp + action.hpRestore);
    const energyGain = nextEnergy - state.player.energy;
    const hpGain = nextHp - state.player.hp;
    const clearedRest = actionId === 'REST' || nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : state.player.mustRest;

    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - action.moneyCost,
      energy: nextEnergy,
      hp: nextHp,
      mustRest: clearedRest,
    };

    const msg =
      action.moneyCost > 0
        ? `${action.name}: +${energyGain} Energi, +${hpGain} HP (-${formatRupiah(action.moneyCost)}).`
        : `${action.name}: +${energyGain} Energi, +${hpGain} HP. Pahlawan siap bertualang lagi!`;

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

  performRealActivity(state: GameSaveData, activityId: string, now: number = Date.now()): ActionResult {
    const act = REAL_ACTIVITIES.find((a) => a.id === activityId);
    if (!act) {
      return { state, ok: false, message: 'Aktivitas tidak ditemukan.' };
    }
    if (state.player.energy < act.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${act.energyCost} energi.` };
    }
    if (state.player.money < act.moneyCost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(act.moneyCost)}).` };
    }

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - act.energyCost),
      money: state.player.money - act.moneyCost,
    };

    const skillRes = applySkillXp(nextPlayer, act.skillId, act.skillXpReward);
    nextPlayer = skillRes.player;

    let effectDesc = '';
    if (act.id === 'act_gym') {
      const maxHp = getPlayerMaxHp(nextPlayer);
      const nextHp = Math.min(maxHp, nextPlayer.hp + 6);
      nextPlayer.hp = nextHp;
      effectDesc = '+6 HP pulih';
    } else if (act.id === 'act_cook_focus') {
      const cookingLv = getSkillLevel(nextPlayer, 'cooking');
      const bonus = getMealFocusWinBonusPct(cookingLv);
      nextPlayer.mealWinBonusPct = bonus;
      effectDesc = `Buff +${bonus}% Peluang Menang (1 misi)`;
    } else if (act.id === 'act_cook_hearty') {
      const cookingLv = getSkillLevel(nextPlayer, 'cooking');
      const hpBuff = getMealVitalityHpBuff(cookingLv);
      nextPlayer.mealHpBuff = hpBuff;
      effectDesc = `Buff Serap ${hpBuff} luka di misi berikutnya`;
    } else if (act.id === 'act_study_library') {
      nextPlayer.libraryXpBonusPct = 35;
      effectDesc = 'Buff +35% XP pada misi berikutnya';
    } else {
      effectDesc = `Max HP kini ${getPlayerMaxHp(nextPlayer)}`;
    }

    const skillDef = SKILLS.find((s) => s.id === act.skillId);
    const skillToast = skillRes.leveledUp && skillDef
      ? `Keahlian ${skillDef.name} naik ke Level ${skillRes.newLevel}!`
      : null;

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
    if (state.player.energy < recipe.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${recipe.energyCost} energi.` };
    }
    if (state.player.money < recipe.moneyCost) {
      return { state, ok: false, message: `Biaya bengkel tidak cukup (${formatRupiah(recipe.moneyCost)}).` };
    }
    for (const ing of recipe.ingredients) {
      if (getItemQuantity(state.inventory, ing.itemId) < ing.quantity) {
        const ingName = ITEM_MAP[ing.itemId]?.name ?? ing.itemId;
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

    // Crafting level 5+ gives +1 bonus potion yield!
    const bonusYield = craftingLv >= 5 ? 1 : 0;
    const totalYield = recipe.resultQty + bonusYield;
    nextInventory = addInventoryItem(nextInventory, recipe.resultItemId, totalYield);

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - recipe.energyCost),
      money: state.player.money - recipe.moneyCost,
    };

    const skillRes = applySkillXp(nextPlayer, 'crafting', recipe.skillXpReward);
    nextPlayer = skillRes.player;

    const craftedName = ITEM_MAP[recipe.resultItemId]?.name ?? recipe.resultItemId;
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

  upgradeGear(state: GameSaveData, slot: 'weapon' | 'armor', now: number = Date.now()): ActionResult {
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
      return { state, ok: false, message: 'Perlengkapan ini sudah mencapai tingkat tempa maksimal (+5).' };
    }
    if (state.player.energy < spec.energyCost) {
      return { state, ok: false, message: `Energi tidak cukup! Butuh ${spec.energyCost} energi.` };
    }
    if (state.player.money < spec.moneyCost) {
      return { state, ok: false, message: `Uang tidak cukup (${formatRupiah(spec.moneyCost)}).` };
    }
    for (const ing of spec.ingredients) {
      if (getItemQuantity(state.inventory, ing.itemId) < ing.quantity) {
        const ingName = ITEM_MAP[ing.itemId]?.name ?? ing.itemId;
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

    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - spec.energyCost),
      money: state.player.money - spec.moneyCost,
      weaponUpgrade: slot === 'weapon' ? spec.nextTier : state.player.weaponUpgrade,
      armorUpgrade: slot === 'armor' ? spec.nextTier : state.player.armorUpgrade,
    };

    const skillRes = applySkillXp(nextPlayer, 'crafting', 22);
    nextPlayer = skillRes.player;

    const itemName = ITEM_MAP[equippedId]?.name ?? equippedId;
    const msg = `Tempa berhasil! ${itemName} kini +${spec.nextTier} (+${spec.powerGain} kekuatan tambahan).`;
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
    const maxHp = getPlayerMaxHp(state.player);
    const nextEnergy = Math.min(GameConfig.MAX_ENERGY, state.player.energy + GameConfig.NEXT_DAY_ENERGY_RESTORE);
    const nextHp = Math.min(maxHp, state.player.hp + GameConfig.NEXT_DAY_HP_RESTORE);

    const missedYesterday = state.player.lastActionDay < prevDay;
    const nextStreak = missedYesterday ? 0 : state.player.dailyStreak;

    const unlockToasts: string[] = [];
    let nextLogs = state.logs;
    const baseMsg = `Memasuki Hari ke-${nextDay}. Energi pulih menjadi ${nextEnergy}/100.`;
    nextLogs = appendLog(nextLogs, 'REAL', baseMsg, nextDay, now);

    if (prevDay < 5 && nextDay >= 5) {
      const unlockMsg = 'Terbuka: Pekerjaan baru "Kurir Ekspres" di Dunia Nyata!';
      unlockToasts.push(unlockMsg);
      nextLogs = appendLog(nextLogs, 'REAL', unlockMsg, nextDay, now + 1);
    }
    if (prevDay < 10 && nextDay >= 10) {
      const unlockMsg = 'Terbuka: Pekerjaan baru "Mentor & Tutor Privat" di Dunia Nyata!';
      unlockToasts.push(unlockMsg);
      nextLogs = appendLog(nextLogs, 'REAL', unlockMsg, nextDay, now + 2);
    }

    let pendingEvent: RandomEventDefinition | null = null;
    if (rng() < GameConfig.REAL_EVENT_CHANCE) {
      pendingEvent = pickRandomEvent('REAL', state.player.lastRealEventId, rng);
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      day: nextDay,
      energy: nextEnergy,
      hp: nextHp,
      mustRest: false,
      dailyStreak: nextStreak,
      pendingEventId: pendingEvent ? pendingEvent.id : state.player.pendingEventId,
      lastRealEventId: pendingEvent ? pendingEvent.id : state.player.lastRealEventId,
      bountyDay: nextDay,
      bounties: generateDailyBounties(nextDay),
    };

    const goalRes = evaluateGoalsAndEnding(nextPlayer, state.inventory, nextLogs, now);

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
    const item = ITEM_MAP[itemId];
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
    const finalPrice = customPrice ?? item.price;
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
    const res = GameEngine.buyItem(state, itemId, now, deal.discountedPrice);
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
    const item = ITEM_MAP[itemId];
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

  useItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = ITEM_MAP[itemId];
    if (!item || !isUsableItem(item)) {
      return { state, ok: false, message: 'Item ini tidak dapat digunakan.' };
    }
    if (getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: `Stok ${item.name} habis.` };
    }

    const nextInventory = addInventoryItem(state.inventory, itemId, -1);
    const maxHp = getPlayerMaxHp(state.player);
    let nextPlayer: PlayerState = { ...state.player };
    let msg = '';
    const effType = item.effectType ?? (item.id === 'pot_healing' ? 'HEAL_HP' : 'FOCUS_WIN');
    const effVal = item.effectValue ?? item.power;

    switch (effType) {
      case 'HEAL_HP': {
        const nextHp = Math.min(maxHp, nextPlayer.hp + effVal);
        const healed = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          hp: nextHp,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg = `Menggunakan ${item.name}: memulihkan +${healed} HP (HP ${nextHp}/${maxHp}).`;
        break;
      }
      case 'RESTORE_ENERGY': {
        const nextEnergy = Math.min(GameConfig.MAX_ENERGY, nextPlayer.energy + effVal);
        const gained = nextEnergy - nextPlayer.energy;
        nextPlayer = { ...nextPlayer, energy: nextEnergy };
        msg = `Menggunakan ${item.name}: memulihkan +${gained} Energi (${nextEnergy}/${GameConfig.MAX_ENERGY}).`;
        break;
      }
      case 'FOOD_ENERGY': {
        const nextEnergy = Math.min(GameConfig.MAX_ENERGY, nextPlayer.energy + effVal);
        const energyGain = nextEnergy - nextPlayer.energy;
        const hpBonus = item.id === 'food_bento' ? 10 : 0;
        const nextHp = Math.min(maxHp, nextPlayer.hp + hpBonus);
        const hpGain = nextHp - nextPlayer.hp;
        nextPlayer = {
          ...nextPlayer,
          energy: nextEnergy,
          hp: nextHp,
          mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
        };
        msg =
          hpBonus > 0
            ? `Menyantap ${item.name}: +${energyGain} Energi, +${hpGain} HP.`
            : `Menyantap ${item.name}: +${energyGain} Energi (${nextEnergy}/${GameConfig.MAX_ENERGY}).`;
        break;
      }
      case 'FOCUS_WIN': {
        const bonusPct = Math.round(GameConfig.POTION_WIN_CHANCE_BONUS * 100);
        nextPlayer = { ...nextPlayer, activePotionAttackBonus: bonusPct };
        msg = `Menggunakan ${item.name}: +${bonusPct}% Peluang menang untuk 1 misi berikutnya!`;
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
    const item = ITEM_MAP[itemId];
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
    const item = ITEM_MAP[itemId];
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
    const quest = QUESTS.find((q) => q.id === questId);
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
    if (state.player.heroLevel < quest.unlockLevel) {
      return {
        state,
        ok: false,
        message: `Misi ${quest.name} terbuka pada Level Pahlawan ${quest.unlockLevel}.`,
      };
    }
    if (state.player.energy < quest.energyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${quest.energyCost} energi untuk ${quest.name}.`,
      };
    }

    const heroPower = getHeroPower(state.player);
    const questTarget = getQuestTargetDifficulty(quest, state.player);
    const hasPotionBonus = state.player.activePotionAttackBonus > 0;
    const accLuckPct = getAccessoryLuckBonus(state.player);
    const mealWinBonus = state.player.mealWinBonusPct ?? 0;
    const bestiaryWinBonus = getBestiaryBonuses(state.player).winPctBonus;
    const winChance = calculateWinChance(
      heroPower,
      questTarget,
      hasPotionBonus,
      accLuckPct,
      mealWinBonus + bestiaryWinBonus
    );
    const won = rng() <= winChance;

    const shieldWasActive = state.player.shieldScrollActive;
    const treasureWasActive = state.player.treasureScrollActive;
    const mealHpBuff = state.player.mealHpBuff ?? 0;
    const libraryXpBonusPct = state.player.libraryXpBonusPct ?? 0;
    const shieldTriggered = !won && shieldWasActive;

    let nextInventory = [...state.inventory.map((e) => ({ ...e }))];
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - quest.energyCost),
      activePotionAttackBonus: 0,
      shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
      treasureScrollActive: false,
      mealWinBonusPct: 0,
      mealHpBuff: 0,
      libraryXpBonusPct: 0,
      questsWon: state.player.questsWon + (won ? 1 : 0),
      lastCompletedQuestId: quest.id,
    };

    const armorReduction = Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2);
    const rawDamage = won
      ? quest.minWinDamage + Math.floor(rng() * (quest.maxWinDamage - quest.minWinDamage + 1))
      : quest.minLossDamage + Math.floor(rng() * (quest.maxLossDamage - quest.minLossDamage + 1));
    const afterArmorDamage = Math.max(2, rawDamage - armorReduction);
    const damageTaken = shieldTriggered ? 0 : Math.max(0, afterArmorDamage - mealHpBuff);

    const bossTier = quest.difficulty === 'BOSS' ? (quest.bossTier ?? 1) : 0;
    const baseXp = won ? quest.xpReward : Math.floor(quest.xpReward * 0.25);
    const xpGained = libraryXpBonusPct > 0 ? Math.round(baseXp * (1 + libraryXpBonusPct / 100)) : baseXp;

    let lootDropped: Item | null = null;
    let bonusLoot: Item | null = null;
    let rareLootDropped: Item | null = null;
    const gainedNames: string[] = [];

    if (won && quest.lootPool.length > 0) {
      const lootId = quest.lootPool[Math.floor(rng() * quest.lootPool.length)] ?? quest.lootPool[0];
      lootDropped = ITEM_MAP[lootId] ?? null;
      if (lootDropped) {
        nextInventory = addInventoryItem(nextInventory, lootDropped.id, 1);
        gainedNames.push(lootDropped.name);
      }

      const accLootChance = getAccessoryLootBonus(state.player) / 100;
      const scrollLootChance = treasureWasActive ? GameConfig.TREASURE_SCROLL_LOOT_BONUS : 0;
      const extraDropChance = accLootChance + scrollLootChance;
      if (extraDropChance > 0 && rng() < extraDropChance) {
        const extraId = quest.lootPool[Math.floor(rng() * quest.lootPool.length)] ?? quest.lootPool[0];
        const extraItem = ITEM_MAP[extraId] ?? null;
        if (extraItem) {
          nextInventory = addInventoryItem(nextInventory, extraItem.id, 1);
          bonusLoot = extraItem;
          gainedNames.push(extraItem.name);
        }
      }

      if (quest.rareDropId) {
        const baseRareChance = quest.rareDropChance ?? GameConfig.DEFAULT_RARE_DROP_CHANCE;
        const effectiveRareChance = baseRareChance * (1 + extraDropChance);
        if (rng() < effectiveRareChance) {
          const rareItem = ITEM_MAP[quest.rareDropId] ?? null;
          if (rareItem) {
            nextInventory = addInventoryItem(nextInventory, rareItem.id, 1);
            rareLootDropped = rareItem;
            gainedNames.push(`${rareItem.name} [LANGKA]`);
          }
        }
      }

      if (quest.difficulty === 'BOSS') {
        nextInventory = addInventoryItem(nextInventory, 'pot_healing', 1);
        const bossPot = ITEM_MAP['pot_healing'] ?? null;
        if (bossPot) {
          if (!bonusLoot) bonusLoot = bossPot;
          gainedNames.push(bossPot.name);
        }
        nextPlayer.lastBossClearedTier = Math.max(nextPlayer.lastBossClearedTier, bossTier);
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
    const enemiesText = quest.enemies;
    const baseFlavor = ENEMY_FLAVOR_TEXT[quest.enemyType][won ? 'win' : 'lose'];
    const flavorText = shieldTriggered
      ? `${baseFlavor} Namun Gulungan Perisai Ajaib menyelamatkanmu tanpa goresan sedikit pun!`
      : baseFlavor;

    const report: BattleReport = {
      id: `battle_${now}_${Math.floor(Math.random() * 100_000)}`,
      day: nextPlayer.day,
      questId: quest.id,
      questName: quest.name,
      enemies: enemiesText,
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
    const unlockToasts = [...leveled.unlockToasts];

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
      const qty = rng() < 0.35 ? 2 : 1;
      nextInventory = addInventoryItem(nextInventory, matId, qty);
      const matName = ITEM_MAP[matId]?.name ?? matId;
      title = 'Menemukan Bahan Alkimia & Tempa';
      description = `Kamu mengumpulkan ${qty}× ${matName} di ${region.name}.`;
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
      const matName = ITEM_MAP[matId]?.name ?? 'Bahan';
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
      const leveled = applyXpAndLevelUp(nextPlayer, xpGain);
      nextPlayer = leveled.player;
      unlockToasts.push(...leveled.unlockToasts);
      title = 'Jalur Rahasia Terbuka!';
      description = `Menemukan jalan pintas kuno & peti kecil (+${formatRupiah(foundMoney)}, +${xpGain} XP, +35% peta).`;
    } else {
      outcomeType = 'NOTHING';
      progressGain = 15;
      title = 'Patroli Tenang';
      description = `Area ${region.name} tampak sepi, namun pemetaan wilayah tetap bertambah +15%.`;
    }

    const prevProg = nextPlayer.regionProgress?.[regionId] ?? 0;
    const nextProg = Math.min(100, prevProg + progressGain);
    nextPlayer.regionProgress = {
      ...nextPlayer.regionProgress,
      [regionId]: nextProg,
    };

    const regionCompletedNow = prevProg < 100 && nextProg >= 100;
    if (regionCompletedNow) {
      nextPlayer.money += region.exploreBonusMoney;
      nextPlayer.totalMoneyEarned += region.exploreBonusMoney;
      nextInventory = addInventoryItem(nextInventory, region.exploreBonusItemId, 1);
      const bonusItemName = ITEM_MAP[region.exploreBonusItemId]?.name ?? region.exploreBonusItemId;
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
    const mealWinBonus = state.player.mealWinBonusPct ?? 0;
    const bestiaryWinBonus = getBestiaryBonuses(state.player).winPctBonus;
    const winChance = calculateWinChance(
      heroPower,
      region.bossDifficulty,
      hasPotionBonus,
      accLuckPct,
      mealWinBonus + bestiaryWinBonus
    );
    const won = rng() <= winChance;

    const shieldWasActive = state.player.shieldScrollActive;
    const shieldTriggered = !won && shieldWasActive;
    const mealHpBuff = state.player.mealHpBuff ?? 0;
    const libraryXpBonusPct = state.player.libraryXpBonusPct ?? 0;

    let nextInventory = state.inventory.map((e) => ({ ...e }));
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - energyCost),
      activePotionAttackBonus: 0,
      shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
      treasureScrollActive: false,
      mealWinBonusPct: 0,
      mealHpBuff: 0,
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
      lootDropped = ITEM_MAP[region.bossLootId] ?? null;
      nextPlayer.regionBossCleared = {
        ...nextPlayer.regionBossCleared,
        [regionId]: true,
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

    const itemName = target.rewardItemId ? ITEM_MAP[target.rewardItemId]?.name : null;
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
      nextPlayer.energy = Math.max(0, Math.min(GameConfig.MAX_ENERGY, nextPlayer.energy + effect.energy));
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
};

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
  const bestiaryBonus = getBestiaryBonuses(state.player).winPctBonus;
  const winChance = calculateWinChance(
    heroPower,
    floorDifficulty,
    state.player.activePotionAttackBonus > 0,
    getAccessoryLuckBonus(state.player),
    (state.player.mealWinBonusPct ?? 0) + bestiaryBonus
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

    const dropName = ITEM_MAP[droppedId]?.name ?? droppedId;

    if (floor >= 3) {
      // Completed final Floor 3! Auto bank everything + clear bonus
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

  // Lost in dungeon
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
