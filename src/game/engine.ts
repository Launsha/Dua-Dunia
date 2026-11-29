import {
  ENEMY_FLAVOR_TEXT,
  GameConfig,
  GOALS,
  INITIAL_PLAYER,
  ITEM_MAP,
  JOBS,
  QUESTS,
  RANDOM_EVENT_MAP,
  RANDOM_EVENTS,
  RECOVERY_ACTIONS,
} from './config';
import type {
  ActionResult,
  BattleReport,
  EquipSlot,
  GameLog,
  GameSaveData,
  GoalDefinition,
  InventoryEntry,
  Item,
  PlayerState,
  QuestDefinition,
  RandomEventDefinition,
  RandomEventEffect,
  WorldType,
} from './types';

export type RandomFn = () => number;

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

export function getMaxHp(heroLevel: number, accessoryHpBonus: number = 0): number {
  return GameConfig.BASE_MAX_HP + (heroLevel - 1) * GameConfig.HP_PER_LEVEL + accessoryHpBonus;
}

export function getPlayerMaxHp(player: PlayerState): number {
  return getMaxHp(player.heroLevel, getAccessoryMaxHpBonus(player));
}

export function getXpToNextLevel(heroLevel: number): number {
  return heroLevel * GameConfig.XP_PER_LEVEL_MULTIPLIER;
}

export function getHeroPower(player: PlayerState): number {
  const weaponPower = getEquippedWeapon(player)?.power ?? 0;
  const armorPower = getEquippedArmor(player)?.power ?? 0;
  return player.attack + player.defense + weaponPower + armorPower;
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
  accessoryLuckPct: number = 0
): number {
  const potionBonus = hasPotionBonus ? GameConfig.POTION_WIN_CHANCE_BONUS : 0;
  const luckBonus = accessoryLuckPct / 100;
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
    player: { ...INITIAL_PLAYER },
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
  return {
    player: {
      ...base.player,
      ...(parsed.player ?? {}),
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
  const accHpBonus = getAccessoryMaxHpBonus(player);

  while (nextXp >= getXpToNextLevel(nextLevel)) {
    nextXp -= getXpToNextLevel(nextLevel);
    const prevLevel = nextLevel;
    nextLevel += 1;
    nextAttack += GameConfig.ATTACK_PER_LEVEL;
    nextDefense += GameConfig.DEFENSE_PER_LEVEL;
    nextHp = getMaxHp(nextLevel, accHpBonus);
    leveledUp = true;

    if (prevLevel < 2 && nextLevel >= 2) {
      unlockToasts.push('Terbuka: Misi baru "Perkemahan Perampok Goblin" (Level 2)!');
    }
    if (prevLevel < 3 && nextLevel >= 3) {
      unlockToasts.push('Terbuka: Misi baru "Katakomba Abadi" (Level 3) di tab Fantasi!');
    }
    if (prevLevel < 4 && nextLevel >= 4) {
      unlockToasts.push('Terbuka: Misi baru "Rawa Miasma & Ular Raksasa" (Level 4)!');
    }
    if (prevLevel < 5 && nextLevel >= 5) {
      unlockToasts.push('Terbuka: Bos "Takhta Raja Bayangan" & "Benteng Ksatria Mati" (Level 5)!');
    }
    if (prevLevel < 7 && nextLevel >= 7) {
      unlockToasts.push('Terbuka: Misi baru "Benteng Naga Kuno" (Level 7) di tab Fantasi!');
    }
    if (prevLevel < 8 && nextLevel >= 8) {
      unlockToasts.push('Terbuka: Misi Elit "Kawah Golem Obsidian" (Level 8)!');
    }
    if (prevLevel < 10 && nextLevel >= 10) {
      unlockToasts.push('Terbuka: Bos "Kubah Titan Golem" (Level 10)!');
    }
    if (prevLevel < 11 && nextLevel >= 11) {
      unlockToasts.push('Terbuka: Misi Elit "Sarang Wyrm Purba" (Level 11)!');
    }
    if (prevLevel < 15 && nextLevel >= 15) {
      unlockToasts.push('Terbuka: Bos Tertinggi "Puncak Kaisar Naga" (Level 15)!');
    }
  }

  return {
    player: {
      ...player,
      heroLevel: nextLevel,
      xp: nextXp,
      attack: nextAttack,
      defense: nextDefense,
      hp: Math.min(getMaxHp(nextLevel, accHpBonus), nextHp),
    },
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

  buyItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = ITEM_MAP[itemId];
    if (!item || item.type === 'loot' || item.price <= 0) {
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
    if (state.player.money < item.price) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup untuk membeli ${item.name} (${formatRupiah(item.price)}).`,
      };
    }

    const nextInventory = addInventoryItem(state.inventory, item.id, 1);
    const slot = getItemEquipSlot(item);
    let nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - item.price,
      weaponId: slot === 'weapon' && !state.player.weaponId ? item.id : state.player.weaponId,
      armorId: slot === 'armor' && !state.player.armorId ? item.id : state.player.armorId,
      accessoryId: slot === 'accessory' && !state.player.accessoryId ? item.id : state.player.accessoryId,
    };

    const autoEquipped =
      (slot === 'weapon' && nextPlayer.weaponId === item.id && state.player.weaponId !== item.id) ||
      (slot === 'armor' && nextPlayer.armorId === item.id && state.player.armorId !== item.id) ||
      (slot === 'accessory' && nextPlayer.accessoryId === item.id && state.player.accessoryId !== item.id);

    const msg = autoEquipped
      ? `Membeli ${item.name} (${formatRupiah(item.price)}) dan langsung dipakai.`
      : `Membeli ${item.name} seharga ${formatRupiah(item.price)}.`;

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
    const earned = item.sellValue * sellCount;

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
    const winChance = calculateWinChance(heroPower, questTarget, hasPotionBonus, accLuckPct);
    const won = rng() <= winChance;

    const shieldWasActive = state.player.shieldScrollActive;
    const treasureWasActive = state.player.treasureScrollActive;
    const shieldTriggered = !won && shieldWasActive;

    let nextInventory = [...state.inventory.map((e) => ({ ...e }))];
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - quest.energyCost),
      activePotionAttackBonus: 0,
      shieldScrollActive: shieldTriggered ? false : state.player.shieldScrollActive,
      treasureScrollActive: false,
      questsWon: state.player.questsWon + (won ? 1 : 0),
      lastCompletedQuestId: quest.id,
    };

    const armorReduction = Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2);
    const rawDamage = won
      ? quest.minWinDamage + Math.floor(rng() * (quest.maxWinDamage - quest.minWinDamage + 1))
      : quest.minLossDamage + Math.floor(rng() * (quest.maxLossDamage - quest.minLossDamage + 1));
    const damageTaken = shieldTriggered ? 0 : Math.max(2, rawDamage - armorReduction);

    const bossTier = quest.difficulty === 'BOSS' ? (quest.bossTier ?? 1) : 0;
    const xpGained = won ? quest.xpReward : Math.floor(quest.xpReward * 0.25);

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

      // Bonus common drop via Accessory (+loot%) or Treasure Finder scroll (+50%)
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

      // Rare drop roll (5-10% base, boosted by loot accessory & treasure scroll)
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

    // Check 25% chance for interactive Fantasy modal event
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
