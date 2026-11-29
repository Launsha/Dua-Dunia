import { GameConfig, INITIAL_PLAYER, ITEM_MAP, JOBS, QUESTS, RECOVERY_ACTIONS } from './config';
import type {
  ActionResult,
  BattleReport,
  GameLog,
  GameSaveData,
  InventoryEntry,
  Item,
  PlayerState,
  QuestDefinition,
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

export function getMaxHp(heroLevel: number): number {
  return GameConfig.BASE_MAX_HP + (heroLevel - 1) * GameConfig.HP_PER_LEVEL;
}

export function getXpToNextLevel(heroLevel: number): number {
  return heroLevel * GameConfig.XP_PER_LEVEL_MULTIPLIER;
}

export function getEquippedWeapon(player: PlayerState): Item | null {
  return player.weaponId ? ITEM_MAP[player.weaponId] ?? null : null;
}

export function getEquippedArmor(player: PlayerState): Item | null {
  return player.armorId ? ITEM_MAP[player.armorId] ?? null : null;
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
  const tier = Math.max(1, getAvailableBossTier(player) || Math.floor(player.heroLevel / 5) || 1);
  return quest.baseDifficulty + tier * GameConfig.BOSS_DIFFICULTY_PER_TIER;
}

export function calculateWinChance(
  heroPower: number,
  questDifficulty: number,
  hasPotionBonus: boolean = false
): number {
  const potionBonus = hasPotionBonus ? GameConfig.POTION_WIN_CHANCE_BONUS : 0;
  const raw = GameConfig.BASE_WIN_CHANCE + (heroPower - questDifficulty) * GameConfig.POWER_DIFF_WEIGHT + potionBonus;
  return Math.max(GameConfig.MIN_WIN_CHANCE, Math.min(GameConfig.MAX_WIN_CHANCE, raw));
}

export function createInitialSaveData(now: number = Date.now()): GameSaveData {
  return {
    player: { ...INITIAL_PLAYER },
    inventory: [
      { itemId: 'pot_healing', quantity: 1 },
    ],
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

function applyXpAndLevelUp(player: PlayerState, xpGained: number): { player: PlayerState; leveledUp: boolean } {
  let nextLevel = player.heroLevel;
  let nextXp = player.xp + xpGained;
  let nextAttack = player.attack;
  let nextDefense = player.defense;
  let nextHp = player.hp;
  let leveledUp = false;

  while (nextXp >= getXpToNextLevel(nextLevel)) {
    nextXp -= getXpToNextLevel(nextLevel);
    nextLevel += 1;
    nextAttack += GameConfig.ATTACK_PER_LEVEL;
    nextDefense += GameConfig.DEFENSE_PER_LEVEL;
    nextHp = getMaxHp(nextLevel);
    leveledUp = true;
  }

  return {
    player: {
      ...player,
      heroLevel: nextLevel,
      xp: nextXp,
      attack: nextAttack,
      defense: nextDefense,
      hp: Math.min(getMaxHp(nextLevel), nextHp),
    },
    leveledUp,
  };
}

export const GameEngine = {
  performJob(state: GameSaveData, jobId: string, now: number = Date.now()): ActionResult {
    const job = JOBS.find((item) => item.id === jobId);
    if (!job) {
      return { state, ok: false, message: 'Pekerjaan tidak ditemukan.' };
    }
    if (state.player.energy < job.energyCost) {
      return {
        state,
        ok: false,
        message: `Energi tidak cukup! Butuh ${job.energyCost} energi untuk ${job.name}.`,
      };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - job.energyCost),
      money: state.player.money + job.pay,
    };

    const msg = `Menyelesaikan ${job.name}: +${formatRupiah(job.pay)} (-${job.energyCost} Energi).`;
    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        logs: appendLog(state.logs, 'REAL', msg, nextPlayer.day, now),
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

    const maxHp = getMaxHp(state.player.heroLevel);
    const nextEnergy = Math.min(GameConfig.MAX_ENERGY, state.player.energy + action.energyRestore);
    const nextHp = Math.min(maxHp, state.player.hp + action.hpRestore);
    const energyGain = nextEnergy - state.player.energy;
    const hpGain = nextHp - state.player.hp;
    const clearedRest = actionId === 'REST' || nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : state.player.mustRest;

    const nextPlayer: PlayerState = {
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

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        logs: appendLog(state.logs, 'REAL', msg, nextPlayer.day, now),
      },
    };
  },

  advanceDay(state: GameSaveData, rng: RandomFn = Math.random, now: number = Date.now()): ActionResult {
    const nextDay = state.player.day + 1;
    const maxHp = getMaxHp(state.player.heroLevel);
    let nextEnergy = Math.min(GameConfig.MAX_ENERGY, state.player.energy + GameConfig.NEXT_DAY_ENERGY_RESTORE);
    let nextMoney = state.player.money;
    const nextHp = Math.min(maxHp, state.player.hp + GameConfig.NEXT_DAY_HP_RESTORE);

    let eventMessage: string | null = null;
    if (rng() < GameConfig.REAL_EVENT_CHANCE) {
      const roll = rng();
      if (roll < 0.25) {
        const cost = Math.min(nextMoney, 25_000);
        nextMoney -= cost;
        eventMessage = `Perbaikan Motor: Ban bocor di jalan, biaya servis ${formatRupiah(cost)}.`;
      } else if (roll < 0.5) {
        nextMoney += 40_000;
        eventMessage = 'Bonus Kinerja: Pekerjaanmu dipuji! Dapat bonus Rp 40.000.';
      } else if (roll < 0.72) {
        const tax = Math.min(nextMoney, 20_000);
        nextMoney -= tax;
        eventMessage = `Pajak Tak Terduga: Tagihan administrasi mendadak sebesar ${formatRupiah(tax)}.`;
      } else if (roll < 0.88) {
        nextEnergy = Math.min(GameConfig.MAX_ENERGY, nextEnergy + 15);
        eventMessage = 'Traktiran Teman: Dibayari kopi & sarapan pagi, +15 Energi!';
      } else {
        nextMoney += 15_000;
        eventMessage = 'Rezeki Pagi: Menemukan uang Rp 15.000 di saku jaket lama.';
      }
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      day: nextDay,
      energy: nextEnergy,
      money: nextMoney,
      hp: nextHp,
      mustRest: false,
    };

    const baseMsg = `Memasuki Hari ke-${nextDay}. Energi pulih menjadi ${nextEnergy}/100.`;
    let nextLogs = appendLog(state.logs, 'REAL', baseMsg, nextDay, now);
    if (eventMessage) {
      nextLogs = appendLog(nextLogs, 'REAL', eventMessage, nextDay, now + 1);
    }

    return {
      ok: true,
      message: eventMessage ? `${baseMsg} ${eventMessage}` : baseMsg,
      eventTriggered: eventMessage,
      state: {
        ...state,
        player: nextPlayer,
        logs: nextLogs,
      },
    };
  },

  buyItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = ITEM_MAP[itemId];
    if (!item || item.type === 'loot' || item.price <= 0) {
      return { state, ok: false, message: 'Barang tidak tersedia di toko.' };
    }
    if (state.player.money < item.price) {
      return {
        state,
        ok: false,
        message: `Uang tidak cukup untuk membeli ${item.name} (${formatRupiah(item.price)}).`,
      };
    }

    const nextInventory = addInventoryItem(state.inventory, item.id, 1);
    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money - item.price,
      weaponId: item.type === 'weapon' && !state.player.weaponId ? item.id : state.player.weaponId,
      armorId: item.type === 'armor' && !state.player.armorId ? item.id : state.player.armorId,
    };

    const autoEquipped =
      (item.type === 'weapon' && nextPlayer.weaponId === item.id && state.player.weaponId !== item.id) ||
      (item.type === 'armor' && nextPlayer.armorId === item.id && state.player.armorId !== item.id);

    const msg = autoEquipped
      ? `Membeli ${item.name} (${formatRupiah(item.price)}) dan langsung dipakai.`
      : `Membeli ${item.name} seharga ${formatRupiah(item.price)}.`;

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        inventory: nextInventory,
        logs: appendLog(state.logs, 'REAL', msg, nextPlayer.day, now),
      },
    };
  },

  equipItem(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = ITEM_MAP[itemId];
    if (!item || (item.type !== 'weapon' && item.type !== 'armor')) {
      return { state, ok: false, message: 'Item ini tidak dapat dipakai sebagai perlengkapan.' };
    }
    if (getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: 'Item tidak ada di inventori.' };
    }

    const nextPlayer: PlayerState = {
      ...state.player,
      weaponId: item.type === 'weapon' ? item.id : state.player.weaponId,
      armorId: item.type === 'armor' ? item.id : state.player.armorId,
    };
    const msg = `Memasang perlengkapan: ${item.name} (+${item.power} ${item.type === 'weapon' ? 'Serangan' : 'Pertahanan'}).`;

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        logs: appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now),
      },
    };
  },

  usePotion(state: GameSaveData, itemId: string, now: number = Date.now()): ActionResult {
    const item = ITEM_MAP[itemId];
    if (!item || item.type !== 'potion') {
      return { state, ok: false, message: 'Item ini bukan ramuan.' };
    }
    if (getItemQuantity(state.inventory, itemId) <= 0) {
      return { state, ok: false, message: 'Stok ramuan habis.' };
    }

    const nextInventory = addInventoryItem(state.inventory, itemId, -1);
    const maxHp = getMaxHp(state.player.heroLevel);
    let nextPlayer: PlayerState = { ...state.player };
    let msg = '';

    if (item.id === 'pot_healing') {
      const nextHp = Math.min(maxHp, nextPlayer.hp + item.power);
      const healed = nextHp - nextPlayer.hp;
      nextPlayer = {
        ...nextPlayer,
        hp: nextHp,
        mustRest: nextHp >= GameConfig.MIN_HP_TO_QUEST ? false : nextPlayer.mustRest,
      };
      msg = `Meminum ${item.name}: memulihkan +${healed} HP (HP ${nextHp}/${maxHp}).`;
    } else {
      const bonusPct = Math.round(GameConfig.POTION_WIN_CHANCE_BONUS * 100);
      nextPlayer = {
        ...nextPlayer,
        activePotionAttackBonus: bonusPct,
      };
      msg = `Meminum ${item.name}: +${bonusPct}% Peluang menang untuk 1 misi berikutnya!`;
    }

    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        inventory: nextInventory,
        logs: appendLog(state.logs, 'FANTASY', msg, nextPlayer.day, now),
      },
    };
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

    const nextPlayer: PlayerState = {
      ...state.player,
      money: state.player.money + earned,
      weaponId: state.player.weaponId === itemId && remainingQty <= 0 ? null : state.player.weaponId,
      armorId: state.player.armorId === itemId && remainingQty <= 0 ? null : state.player.armorId,
    };

    const msg = `Menjual ${sellCount}× ${item.name} seharga ${formatRupiah(earned)}.`;
    return {
      ok: true,
      message: msg,
      state: {
        ...state,
        player: nextPlayer,
        inventory: nextInventory,
        logs: appendLog(state.logs, 'REAL', msg, nextPlayer.day, now),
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
        message: 'Pahlawan terluka! Istirahat di Dunia Nyata atau minum Ramuan Penyembuh terlebih dahulu.',
      };
    }
    if (quest.difficulty === 'BOSS' && getAvailableBossTier(state.player) === 0) {
      return {
        state,
        ok: false,
        message: 'Misi Bos terbuka setiap mencapai kelipatan 5 level pahlawan (Lv 5, 10, 15...).',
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
    const winChance = calculateWinChance(heroPower, questTarget, hasPotionBonus);
    const won = rng() <= winChance;

    let nextInventory = [...state.inventory.map((e) => ({ ...e }))];
    let nextPlayer: PlayerState = {
      ...state.player,
      energy: Math.max(0, state.player.energy - quest.energyCost),
      activePotionAttackBonus: 0,
    };

    // Random fantasy event
    let fantasyEventText: string | null = null;
    let bonusDamage = 0;
    let bonusXp = 0;
    let bonusLoot: Item | null = null;

    if (rng() < GameConfig.FANTASY_EVENT_CHANCE) {
      const evRoll = rng();
      if (evRoll < 0.34) {
        nextInventory = addInventoryItem(nextInventory, 'pot_healing', 1);
        bonusLoot = ITEM_MAP['pot_healing'];
        fantasyEventText = 'Pedagang Langka: Pedagang misterius menghadiahkan 1 Ramuan Penyembuh.';
      } else if (evRoll < 0.67) {
        bonusDamage = 10;
        fantasyEventText = 'Penyergapan: Musuh menyerang tiba-tiba dari bayangan (-10 HP tambahan).';
      } else {
        bonusLoot = ITEM_MAP['loot_bronze_relic'];
        nextInventory = addInventoryItem(nextInventory, 'loot_bronze_relic', 1);
        bonusXp = 15;
        fantasyEventText = 'Peti Harta: Menemukan peti kuno berisi Relik Perunggu & +15 XP!';
      }
    }

    const armorReduction = Math.floor((getEquippedArmor(state.player)?.power ?? 0) * 0.2);
    const rawDamage = won
      ? quest.minWinDamage + Math.floor(rng() * (quest.maxWinDamage - quest.minWinDamage + 1))
      : quest.minLossDamage + Math.floor(rng() * (quest.maxLossDamage - quest.minLossDamage + 1));
    const damageTaken = Math.max(2, rawDamage - armorReduction) + bonusDamage;

    const bossTier = quest.difficulty === 'BOSS' ? getAvailableBossTier(state.player) : 0;
    const xpGained = (won ? (quest.difficulty === 'BOSS' ? quest.xpReward * Math.max(1, bossTier) : quest.xpReward) : Math.floor(quest.xpReward * 0.25)) + bonusXp;

    let lootDropped: Item | null = null;
    if (won && quest.lootPool.length > 0) {
      const lootId = quest.lootPool[Math.floor(rng() * quest.lootPool.length)] ?? quest.lootPool[0];
      lootDropped = ITEM_MAP[lootId] ?? null;
      if (lootDropped) {
        nextInventory = addInventoryItem(nextInventory, lootDropped.id, 1);
      }
      if (quest.difficulty === 'BOSS') {
        nextInventory = addInventoryItem(nextInventory, 'pot_healing', 1);
        nextPlayer.lastBossClearedTier = bossTier;
      }
    }

    const hpAfterBattle = Math.max(0, nextPlayer.hp - damageTaken);
    const mustRestAfterBattle = !won || hpAfterBattle < GameConfig.MIN_HP_TO_QUEST;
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

    const report: BattleReport = {
      questName: quest.name,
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
      fantasyEventText,
      timestamp: now,
    };

    const resultSummary = won
      ? `Menang di ${quest.name}! Terima ${damageTaken} kerusakan, +${xpGained} XP${lootDropped ? `, dapat ${lootDropped.name}` : ''}.`
      : `Kalah di ${quest.name}! Terima ${damageTaken} kerusakan, +${xpGained} XP. Pahlawan perlu istirahat.`;

    let nextLogs = appendLog(state.logs, 'FANTASY', resultSummary, nextPlayer.day, now);
    if (leveled.leveledUp) {
      nextLogs = appendLog(
        nextLogs,
        'FANTASY',
        `Naik Level! Pahlawan kini Level ${nextPlayer.heroLevel} (Serangan ${nextPlayer.attack}, Pertahanan ${nextPlayer.defense}).`,
        nextPlayer.day,
        now + 1
      );
    }
    if (fantasyEventText) {
      nextLogs = appendLog(nextLogs, 'FANTASY', fantasyEventText, nextPlayer.day, now + 2);
    }

    return {
      ok: true,
      message: resultSummary,
      battleReport: report,
      state: {
        player: nextPlayer,
        inventory: nextInventory,
        logs: nextLogs,
        lastBattleReport: report,
      },
    };
  },
};
