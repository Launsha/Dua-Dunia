import {
  BUSINESS_CATALOG,
  COMPANIONS,
  GameConfig,
  HOME_FURNITURE,
  HOME_ROOMS,
  HOME_TIERS,
  ITEM_MAP,
  ITEM_SETS,
  ITEMS,
} from './config';
import { getTierMeta, resolveDynamicItem } from './scaling';
import type {
  BusinessDefinition,
  BusinessId,
  CompanionDefinition,
  HomeTierDefinition,
  Item,
  ItemSetDefinition,
  OwnedBusinessState,
  PlayerState,
  QuestDefinition,
  QuickTaskState,
  RoomId,
  WeatherType,
} from './types';

export function resolveItemById(id: string): Item | null {
  return ITEM_MAP[id] ?? resolveDynamicItem(id);
}

export function getHomeTierDef(tierId: PlayerState['home']['tier']): HomeTierDefinition | null {
  if (!tierId) return null;
  return HOME_TIERS.find((t) => t.id === tierId) ?? null;
}

export function getRoomUpgradeCost(roomId: RoomId, currentLevel: number): number {
  const def = HOME_ROOMS.find((r) => r.id === roomId);
  if (!def) return 50_000;
  return Math.round(def.baseCost * (1 + currentLevel * 0.65));
}

export function getHomeLuxuryCost(currentLuxuryLevel: number): number {
  return Math.round((500_000 * Math.pow(2.2, Math.max(0, currentLuxuryLevel))) / 1000) * 1000;
}

export function getBusinessFranchiseCost(currentFranchiseLevel: number): number {
  return Math.round((800_000 * Math.pow(2.3, Math.max(0, currentFranchiseLevel))) / 1000) * 1000;
}

export function getHomeComfortScore(player: PlayerState): { rawScore: number; bonusPct: number } {
  const home = player.home;
  if (!home?.tier) return { rawScore: 0, bonusPct: 0 };
  let rawScore = 0;
  for (const furnId of home.placedFurnitureIds ?? []) {
    const def = HOME_FURNITURE.find((f) => f.id === furnId);
    if (def) rawScore += def.comfortPoints;
  }
  return {
    rawScore,
    bonusPct: Math.min(GameConfig.MAX_COMFORT_BONUS_PCT, rawScore),
  };
}

export function getHomeBonuses(player: PlayerState): {
  active: boolean;
  bedroomHpBonus: number;
  bedroomEnergyBonus: number;
  kitchenWinBonus: number;
  kitchenHpBuffBonus: number;
  studyXpPct: number;
  storageExtraSlots: number;
  gardenHerbsDaily: number;
  comfortBonusPct: number;
} {
  const home = player.home;
  const active = Boolean(home?.tier) && !home?.upkeepUnpaid;
  if (!active || !home) {
    return {
      active: false,
      bedroomHpBonus: 0,
      bedroomEnergyBonus: 0,
      kitchenWinBonus: 0,
      kitchenHpBuffBonus: 0,
      studyXpPct: 0,
      storageExtraSlots: 0,
      gardenHerbsDaily: 0,
      comfortBonusPct: 0,
    };
  }
  const rooms = home.rooms ?? { bedroom: 0, kitchen: 0, study: 0, storage: 0, garden: 0 };
  const luxuryLv = Math.max(0, player.homeLuxuryLevel ?? 0);
  const comfort = getHomeComfortScore(player);
  return {
    active: true,
    bedroomHpBonus: (rooms.bedroom ?? 0) * 4 + luxuryLv * 3,
    bedroomEnergyBonus: (rooms.bedroom ?? 0) * 3 + luxuryLv * 2,
    kitchenWinBonus: (rooms.kitchen ?? 0) * 2,
    kitchenHpBuffBonus: (rooms.kitchen ?? 0) * 4,
    studyXpPct: (rooms.study ?? 0) * 5 + luxuryLv * 5,
    storageExtraSlots: (rooms.storage ?? 0) * GameConfig.STORAGE_SLOTS_PER_LEVEL + luxuryLv * 4,
    gardenHerbsDaily: rooms.garden ?? 0,
    comfortBonusPct: comfort.bonusPct,
  };
}

export function getInventoryCapacity(player: PlayerState): number {
  return GameConfig.BASE_INVENTORY_CAPACITY + getHomeBonuses(player).storageExtraSlots;
}

export function getBusinessDef(id: BusinessId): BusinessDefinition | null {
  return BUSINESS_CATALOG.find((b) => b.id === id) ?? null;
}

export function getBusinessUpgradeCost(biz: OwnedBusinessState): number {
  const def = getBusinessDef(biz.id);
  if (!def) return 100_000;
  return Math.round(def.buildCost * (0.65 + biz.level * 0.45));
}

export function getBusinessDailyFinance(
  biz: OwnedBusinessState,
  franchiseLevel = 0,
  partnerBonusPct = 0
): {
  gross: number;
  upkeep: number;
  net: number;
} {
  const def = getBusinessDef(biz.id);
  if (!def) return { gross: 0, upkeep: 0, net: 0 };
  const scale = 1 + Math.max(0, biz.level - 1) * 0.45;
  const franchiseIncomeMult = 1 + Math.max(0, franchiseLevel) * 0.35;
  const franchiseUpkeepMult = 1 + Math.max(0, franchiseLevel) * 0.15;
  const partnerMult = 1 + Math.max(0, partnerBonusPct) / 100;
  const specialty = def.specialties.find((s) => s.id === biz.specialtyId) ?? def.specialties[0];
  const gross = Math.round(def.baseDailyIncome * scale * specialty.incomeMultiplier * franchiseIncomeMult * partnerMult);
  const rawUpkeep = Math.round(def.baseDailyUpkeep * scale * franchiseUpkeepMult);
  const upkeep = biz.hasManager
    ? Math.round(rawUpkeep * (1 - GameConfig.BUSINESS_MANAGER_UPKEEP_DISCOUNT))
    : rawUpkeep;
  return {
    gross,
    upkeep,
    net: gross - upkeep,
  };
}

export function getOwnedBusinessPerks(player: PlayerState): {
  hasTavern: boolean;
  hasBlacksmith: boolean;
  hasHerbShop: boolean;
  hasCaravan: boolean;
  hasFarm: boolean;
  restExtraHp: number;
  restExtraEnergy: number;
  gearUpgradeDiscountPct: number;
  potionScrollDiscountPct: number;
  lootSellBonusPct: number;
  farmHerbsDaily: number;
} {
  const owned = player.businesses ?? [];
  const tavern = owned.find((b) => b.id === 'tavern');
  const blacksmith = owned.find((b) => b.id === 'blacksmith');
  const herbShop = owned.find((b) => b.id === 'herb_shop');
  const caravan = owned.find((b) => b.id === 'caravan');
  const farm = owned.find((b) => b.id === 'farm');

  return {
    hasTavern: Boolean(tavern),
    hasBlacksmith: Boolean(blacksmith),
    hasHerbShop: Boolean(herbShop),
    hasCaravan: Boolean(caravan),
    hasFarm: Boolean(farm),
    restExtraHp: tavern ? 10 + (tavern.level - 1) * 2 : 0,
    restExtraEnergy: tavern ? 8 + (tavern.level - 1) * 2 : 0,
    gearUpgradeDiscountPct: blacksmith ? 20 : 0,
    potionScrollDiscountPct: herbShop ? 15 : 0,
    lootSellBonusPct: caravan ? 10 : 0,
    farmHerbsDaily: farm ? (farm.level >= 3 ? 2 : 1) : 0,
  };
}

export function getEquippedSetBonuses(player: PlayerState): {
  activeSets: Array<{
    set: ItemSetDefinition;
    equippedCount: number;
    twoPieceActive: boolean;
    threePieceActive: boolean;
  }>;
  attack: number;
  defense: number;
  maxHp: number;
  winPct: number;
  lootPct: number;
} {
  const equippedIds = [player.weaponId, player.armorId, player.accessoryId].filter(
    (id): id is string => Boolean(id)
  );
  const activeSets: Array<{
    set: ItemSetDefinition;
    equippedCount: number;
    twoPieceActive: boolean;
    threePieceActive: boolean;
  }> = [];
  let attack = 0;
  let defense = 0;
  let maxHp = 0;
  let winPct = 0;
  let lootPct = 0;

  for (const set of ITEM_SETS) {
    const equippedCount = set.pieceIds.filter((pid) => equippedIds.includes(pid)).length;
    if (equippedCount >= 2) {
      const twoPieceActive = equippedCount >= 2;
      const threePieceActive = equippedCount >= 3;
      activeSets.push({ set, equippedCount, twoPieceActive, threePieceActive });
      attack += (set.twoPieceBonus.attack ?? 0) + (threePieceActive ? set.threePieceBonus.attack ?? 0 : 0);
      defense += (set.twoPieceBonus.defense ?? 0) + (threePieceActive ? set.threePieceBonus.defense ?? 0 : 0);
      maxHp += (set.twoPieceBonus.maxHp ?? 0) + (threePieceActive ? set.threePieceBonus.maxHp ?? 0 : 0);
      winPct += (set.twoPieceBonus.winPct ?? 0) + (threePieceActive ? set.threePieceBonus.winPct ?? 0 : 0);
      lootPct += (set.twoPieceBonus.lootPct ?? 0) + (threePieceActive ? set.threePieceBonus.lootPct ?? 0 : 0);
    }
  }

  // Procedural Tier Sets (tier_set_1 .. tier_set_20)
  const tierSetCounts = new Map<string, string[]>();
  for (const id of equippedIds) {
    const item = resolveItemById(id);
    if (item?.setId && item.setId.startsWith('tier_set_')) {
      const existing = tierSetCounts.get(item.setId) ?? [];
      existing.push(id);
      tierSetCounts.set(item.setId, existing);
    }
  }
  for (const [setId, ids] of tierSetCounts.entries()) {
    if (ids.length >= 2) {
      const t = Math.max(1, Math.min(20, Number(setId.replace('tier_set_', '')) || 1));
      const meta = getTierMeta(t);
      const twoPieceBonus = { attack: 4 * t, defense: 4 * t, maxHp: 15 * t };
      const threePieceBonus = { winPct: 6, lootPct: 15 };
      const twoPieceActive = ids.length >= 2;
      const threePieceActive = ids.length >= 3;
      const syntheticSet: ItemSetDefinition = {
        id: setId,
        name: `Set Tier ${t} (${meta.materialPrefix})`,
        pieceIds: ids,
        twoPieceLabel: `2 Bagian: +${twoPieceBonus.attack} ATK, +${twoPieceBonus.defense} DEF, +${twoPieceBonus.maxHp} Max HP`,
        threePieceLabel: `3 Bagian: +${threePieceBonus.winPct}% Menang & +${threePieceBonus.lootPct}% Jarahan`,
        twoPieceBonus,
        threePieceBonus,
      };
      activeSets.push({ set: syntheticSet, equippedCount: ids.length, twoPieceActive, threePieceActive });
      attack += twoPieceBonus.attack;
      defense += twoPieceBonus.defense;
      maxHp += twoPieceBonus.maxHp;
      if (threePieceActive) {
        winPct += threePieceBonus.winPct;
        lootPct += threePieceBonus.lootPct;
      }
    }
  }

  return { activeSets, attack, defense, maxHp, winPct, lootPct };
}

export function getActiveCompanion(player: PlayerState): CompanionDefinition | null {
  if (!player.activeCompanionId) return null;
  return COMPANIONS.find((c) => c.id === player.activeCompanionId) ?? null;
}

export function getWeatherMeta(weather: WeatherType): {
  id: WeatherType;
  label: string;
  description: string;
  winPctBonus: number;
  exploreProgressBonus: number;
  materialBonusChance: number;
  rareBonusPct: number;
} {
  switch (weather) {
    case 'RAIN':
      return {
        id: 'RAIN',
        label: 'Hujan Deras',
        description: '-3% Peluang Menang misi, +20% peluang bahan herba saat Jelajah',
        winPctBonus: -3,
        exploreProgressBonus: 0,
        materialBonusChance: 0.2,
        rareBonusPct: 0,
      };
    case 'FOG':
      return {
        id: 'FOG',
        label: 'Kabut Tebal',
        description: '-2% Peluang Menang misi, +15% peluang drop langka & jalur rahasia',
        winPctBonus: -2,
        exploreProgressBonus: 0,
        materialBonusChance: 0,
        rareBonusPct: 15,
      };
    case 'CLEAR':
    default:
      return {
        id: 'CLEAR',
        label: 'Langit Cerah',
        description: 'Cuaca cerah tanpa penalti tempur; kondisi ideal untuk menjelajah',
        winPctBonus: 0,
        exploreProgressBonus: 0,
        materialBonusChance: 0,
        rareBonusPct: 0,
      };
  }
}

export function getSkillMilestoneBonuses(player: PlayerState): {
  fitnessHpBonus: number;
  fitnessDefBonus: number;
  cookingDurationQuests: number;
  cookingExtraWinPct: number;
  cookingExtraHpBuff: number;
  craftingCostDiscountPct: number;
  craftingExtraUpgradePower: number;
  negotiationMarketExtraDiscountPct: number;
  negotiationBankCapMultiplier: number;
  negotiationExtraSellPct: number;
} {
  const fitnessLv = player.skills?.fitness?.level ?? 1;
  const cookingLv = player.skills?.cooking?.level ?? 1;
  const craftingLv = player.skills?.crafting?.level ?? 1;
  const negLv = player.skills?.negotiation?.level ?? 1;

  const fitnessHpBonus = (fitnessLv >= 5 ? 15 : 0) + (fitnessLv >= 10 ? 30 : 0) + (fitnessLv >= 15 ? 50 : 0);
  const fitnessDefBonus = fitnessLv >= 15 ? 5 : 0;

  return {
    fitnessHpBonus,
    fitnessDefBonus,
    cookingDurationQuests: cookingLv >= 5 ? 2 : 1,
    cookingExtraWinPct: cookingLv >= 10 ? 3 : 0,
    cookingExtraHpBuff: cookingLv >= 15 ? 20 : 0,
    craftingCostDiscountPct: craftingLv >= 10 ? 15 : 0,
    craftingExtraUpgradePower: craftingLv >= 15 ? 4 : 0,
    negotiationMarketExtraDiscountPct: negLv >= 5 ? 10 : 0,
    negotiationBankCapMultiplier: negLv >= 10 ? 1.5 : 1,
    negotiationExtraSellPct: negLv >= 15 ? 10 : 0,
  };
}

export function getEffectiveBankInterestCap(player: PlayerState): number {
  const mult = getSkillMilestoneBonuses(player).negotiationBankCapMultiplier;
  return Math.round(GameConfig.BANK_DAILY_INTEREST_CAP * mult);
}

export function generateQuickTasks(day: number): QuickTaskState[] {
  return [
    {
      id: `qt_${day}_work`,
      title: 'Kerja Harian',
      description: 'Selesaikan 1 pekerjaan apa saja di Dunia Nyata',
      type: 'WORK_JOB',
      targetCount: 1,
      currentCount: 0,
      rewardMoney: 15_000,
      rewardEnergy: 10,
      rewardSkillXp: 10,
      claimed: false,
    },
    {
      id: `qt_${day}_cook`,
      title: 'Bekal Dapur',
      description: 'Masak 1 hidangan di tab Keahlian & Bengkel',
      type: 'COOK_MEAL',
      targetCount: 1,
      currentCount: 0,
      rewardMoney: 18_000,
      rewardEnergy: 8,
      rewardSkillXp: 12,
      claimed: false,
    },
    {
      id: `qt_${day}_social`,
      title: 'Sapa Kenalan',
      description: 'Ngobrol dengan 1 teman di Dunia Nyata',
      type: 'CHAT_FRIEND',
      targetCount: 1,
      currentCount: 0,
      rewardMoney: 14_000,
      rewardEnergy: 12,
      rewardSkillXp: 10,
      claimed: false,
    },
  ];
}

export function getVillageMerchantStock(day: number): Array<{ item: Item; price: number }> {
  const poolIds = [
    'pot_healing',
    'pot_stamina',
    'pot_fury',
    'pot_antidote',
    'pot_strength_tonic',
    'scr_shield',
    'scr_treasure',
    'scr_lucky_charm',
    'tool_repair_kit',
    'scr_teleport',
    'item_map_fragment',
  ];
  const pool = poolIds
    .map((id) => resolveItemById(id))
    .filter((i): i is Item => Boolean(i));
  if (pool.length === 0) return [];
  const chosen: Array<{ item: Item; price: number }> = [];
  for (let i = 0; i < 3; i++) {
    const idx = (day * 3 + i * 2) % pool.length;
    const item = pool[idx];
    if (item && !chosen.some((c) => c.item.id === item.id)) {
      const price = Math.max(5_000, Math.round((item.price * 0.9) / 500) * 500);
      chosen.push({ item, price });
    }
  }
  return chosen;
}

export function getTrainerBoostCost(currentCount: number): number {
  return 45_000 + currentCount * 25_000;
}

export function getQuestAccessStatus(
  quest: QuestDefinition,
  player: PlayerState
): { unlocked: boolean; reason: string | null; completedToday: boolean } {
  const completedToday =
    Boolean(quest.isDaily) &&
    player.dailyQuestsCompletedDay === player.day &&
    (player.dailyQuestsCompletedIds ?? []).includes(quest.id);

  if (player.heroLevel < quest.unlockLevel) {
    return {
      unlocked: false,
      reason: `Terbuka di Level ${quest.unlockLevel}`,
      completedToday,
    };
  }
  if (quest.prereqQuestId && !player.completedQuestIds?.[quest.prereqQuestId]) {
    return {
      unlocked: false,
      reason: 'Selesaikan langkah Rantai Misi sebelumnya',
      completedToday,
    };
  }
  if (quest.isHidden && quest.regionId) {
    const progress = player.regionProgress?.[quest.regionId] ?? 0;
    const revealed = Boolean(player.revealedHiddenRegions?.[quest.regionId]);
    const threshold = quest.hiddenUnlockProgress ?? 60;
    if (!revealed && progress < threshold) {
      return {
        unlocked: false,
        reason: `Misi Rahasia: capai ${threshold}% jelajah wilayah atau gunakan Fragmen Peta`,
        completedToday,
      };
    }
  }
  return { unlocked: true, reason: null, completedToday };
}
