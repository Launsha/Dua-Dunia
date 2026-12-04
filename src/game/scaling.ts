import type {
  EnemyType,
  Item,
  ItemRarity,
  JobDefinition,
  PlayerState,
  QuestDefinition,
  QuestDifficulty,
  RecoveryActionDefinition,
  RegionDefinition,
  RegionLocationDefinition,
} from './types';

export const ScaleConfig = {
  MAX_HERO_LEVEL: 1000,
  LEVELS_PER_TIER: 50,
  MAX_TIER: 20,
  HARD_MAX_ENERGY_CAP: 500,
  BASE_MAX_ENERGY: 100,
  FITNESS_ENERGY_PER_LEVEL: 6,
  BEDROOM_ENERGY_PER_LEVEL: 14,
  COMFORT_ENERGY_PER_PCT: 4,
  MAX_CRYSTALS_PER_TIER: 3,
  MAX_GEAR_UPGRADE_EXPANDED: 15,
  FREE_REST_DAILY_LIMIT: null as number | null,
  DAILY_FIELD_REST_LIMIT: null as number | null,
  DAILY_PASSIVE_INCOME_CAP: 25_000_000,
  MAX_CAREER_RANK: 50,
  MAX_TOTAL_SKILL_LEVEL: 60,
  REBIRTH_STAT_BONUS_PCT: 10,
  ENERGY_CONSUMABLE_SURCHARGE_PCT: 35,
  SAVE_SCHEMA_VERSION: 3,
  APP_VERSION: '7.0.0',
  AUTOSAVE_INTERVAL_DAYS: 5,
  MAX_ROLLING_AUTOSAVES: 3,
  BACKUP_REMINDER_DAYS: 7,
  DEFAULT_AUTO_REST_THRESHOLD_PCT: 35,
  REGION_REP_MILESTONE_STEP: 50,
} as const;

export const RelationshipConfig = {
  MIN_CHARACTER_AGE: 18,
  MAX_AFFECTION: 100,
  STAGE_FRIEND_MIN: 20,
  STAGE_CLOSE_MIN: 40,
  STAGE_SWEETHEART_MIN: 60,
  STAGE_PARTNER_AFFECTION_MIN: 80,
  CONFESSION_MIN_AFFECTION: 40,
  CONFESSION_ACCEPT_AFFECTION: 55,
  CONFESSION_ACCEPT_MIN: 55,
  CONFESSION_ACCEPT_BONUS: 12,
  MAX_PARTNERS: 5,
  MAX_DATES_PER_DAY: 2,
  CHAT_ENERGY_COST: 8,
  CHAT_AFFECTION_GAIN: 7,
  GIFT_ENERGY_COST: 4,
  GIFT_LIKED_AFFECTION: 14,
  GIFT_NEUTRAL_AFFECTION: 6,
  GIFT_DISLIKED_AFFECTION: -2,
  QUEST_CHAPTER_AFFECTION_GAIN: 12,
  DECAY_IGNORE_DAYS: 7,
  DECAY_PER_DAY: 2,
  LEAVE_LOW_AFFECTION_THRESHOLD: 15,
  LEAVE_CONSECUTIVE_DAYS: 14,
  JEALOUSY_ATTENTION_GAP_DAYS: 3,
  CONFLICT_TALK_ENERGY: 10,
  CONFLICT_GIFT_MONEY: 35_000,
  CONFLICT_APOLOGIZE_ENERGY: 5,
  // Capped tier-scaled benefit maximums
  HEALER_HP_RECOVERY_PCT_CAP: 35,
  MERCHANT_SELL_PCT_CAP: 20,
  KNIGHT_DEFENSE_CAP: 400,
  MAGE_XP_PCT_CAP: 25,
  COOK_MEAL_WIN_PCT_CAP: 10,
  COOK_MEAL_HP_BUFF_CAP: 30,
  HOME_LIVING_HP_PER_PARTNER: 3,
  HOME_LIVING_ENERGY_PER_PARTNER: 3,
  HOME_LIVING_BONUS_CAP: 15,
  BUSINESS_HELPER_INCOME_PCT: 12,
  BUSINESS_HELPER_PCT_CAP: 25,
} as const;

export interface TierMeta {
  tier: number;
  name: string;
  materialPrefix: string;
  regionTheme: string;
  minLevel: number;
  maxLevel: number;
}

export const TIER_METAS: TierMeta[] = [
  { tier: 1, name: 'Perintis Kayu & Besi', materialPrefix: 'Besi', regionTheme: 'Hutan Kabut', minLevel: 1, maxLevel: 50 },
  { tier: 2, name: 'Penjelajah Perunggu', materialPrefix: 'Perunggu', regionTheme: 'Reruntuhan Tua', minLevel: 51, maxLevel: 100 },
  { tier: 3, name: 'Ksatria Baja', materialPrefix: 'Baja', regionTheme: 'Rawa Berkabut', minLevel: 101, maxLevel: 150 },
  { tier: 4, name: 'Penjaga Perak', materialPrefix: 'Perak', regionTheme: 'Pegunungan Beku', minLevel: 151, maxLevel: 200 },
  { tier: 5, name: 'Tempaan Mithril', materialPrefix: 'Mithril', regionTheme: 'Kastil Bayangan', minLevel: 201, maxLevel: 250 },
  { tier: 6, name: 'Kristal Samudra', materialPrefix: 'Kristal', regionTheme: 'Kuil Bawah Laut', minLevel: 251, maxLevel: 300 },
  { tier: 7, name: 'Bara Obsidian', materialPrefix: 'Obsidian', regionTheme: 'Gurun Bara Abadi', minLevel: 301, maxLevel: 350 },
  { tier: 8, name: 'Rune Aether', materialPrefix: 'Rune', regionTheme: 'Kepulauan Langit', minLevel: 351, maxLevel: 400 },
  { tier: 9, name: 'Sisik Wyvern', materialPrefix: 'Sisik Wyvern', regionTheme: 'Lembah Wyvern', minLevel: 401, maxLevel: 450 },
  { tier: 10, name: 'Tulang Naga', materialPrefix: 'Tulang Naga', regionTheme: 'Sarang Tulang Naga', minLevel: 451, maxLevel: 500 },
  { tier: 11, name: 'Badai Perak', materialPrefix: 'Badai Perak', regionTheme: 'Puncak Halberd Badai', minLevel: 501, maxLevel: 550 },
  { tier: 12, name: 'Surya Abadi', materialPrefix: 'Bara Surya', regionTheme: 'Kawah Matahari', minLevel: 551, maxLevel: 600 },
  { tier: 13, name: 'Jurang Abyss', materialPrefix: 'Abyssal', regionTheme: 'Palung Kegelapan', minLevel: 601, maxLevel: 650 },
  { tier: 14, name: 'Adamantin Murni', materialPrefix: 'Adamantin', regionTheme: 'Benteng Adamantin', minLevel: 651, maxLevel: 700 },
  { tier: 15, name: 'Bintang Jatuh', materialPrefix: 'Bintang Jatuh', regionTheme: 'Dataran Meteor', minLevel: 701, maxLevel: 750 },
  { tier: 16, name: 'Kaca Kehampaan', materialPrefix: 'Voidglass', regionTheme: 'Cermin Kehampaan', minLevel: 751, maxLevel: 800 },
  { tier: 17, name: 'Orichalcum Kuno', materialPrefix: 'Orichalcum', regionTheme: 'Kota Emas Hilang', minLevel: 801, maxLevel: 850 },
  { tier: 18, name: 'Baja Kronos', materialPrefix: 'Chronosteel', regionTheme: 'Menara Waktu', minLevel: 851, maxLevel: 900 },
  { tier: 19, name: 'Cahaya Serafim', materialPrefix: 'Serafim', regionTheme: 'Gerbang Fajar Suci', minLevel: 901, maxLevel: 950 },
  { tier: 20, name: 'Penguasa Selestial', materialPrefix: 'Selestial', regionTheme: 'Takhta Keabadian', minLevel: 951, maxLevel: 1000 },
];

interface AffixSpec {
  id: string;
  label: string;
  bonusType: 'NONE' | 'ACC_MAX_HP' | 'ACC_LUCK' | 'ACC_LOOT';
  powerMult: number;
}

const AFFIX_LIST: AffixSpec[] = [
  { id: '0', label: '', bonusType: 'NONE', powerMult: 1.0 },
  { id: '1', label: 'Kebesaran Vitalitas', bonusType: 'ACC_MAX_HP', powerMult: 1.06 },
  { id: '2', label: 'Keberuntungan', bonusType: 'ACC_LUCK', powerMult: 1.08 },
  { id: '3', label: 'Ketangkasan', bonusType: 'ACC_LOOT', powerMult: 1.08 },
];

const ROMAN_TIERS = ['I', 'II', 'III', 'IV', 'V', 'VI', 'VII', 'VIII', 'IX', 'X'] as const;

const RARITY_MULT_MAP: Record<ItemRarity, { label: string; mult: number }> = {
  COMMON: { label: 'Umum', mult: 1.0 },
  UNCOMMON: { label: 'Tak Umum', mult: 1.35 },
  RARE: { label: 'Langka', mult: 1.85 },
  EPIC: { label: 'Epik', mult: 2.6 },
  LEGENDARY: { label: 'Legendaris', mult: 3.6 },
  MYTHIC: { label: 'Mitologis', mult: 5.0 },
};

export function getHeroTier(level: number): number {
  const safe = Math.max(1, Math.min(ScaleConfig.MAX_HERO_LEVEL, Math.floor(level)));
  return Math.min(ScaleConfig.MAX_TIER, Math.floor((safe - 1) / ScaleConfig.LEVELS_PER_TIER) + 1);
}

export function getTierMeta(tier: number): TierMeta {
  const idx = Math.max(0, Math.min(TIER_METAS.length - 1, Math.floor(tier) - 1));
  return TIER_METAS[idx];
}

/**
 * Smooth XP curve ~ level^1.8. Lv 1 => 60, Lv 1000 => ~12.56M.
 */
export function getScaledXpToNextLevel(level: number): number {
  const safe = Math.max(1, Math.floor(level));
  return Math.round(50 * Math.pow(safe, 1.8) + 10);
}

/**
 * Single economy multiplier curve used across Tiers 1-20.
 */
export function getEconomyScaleMultiplier(tier: number): number {
  const t = Math.max(1, Math.min(ScaleConfig.MAX_TIER, Math.floor(tier)));
  return Math.round(Math.pow(1.42, t - 1) * 10000) / 10000;
}

export function getHeroBaseAttackAtLevel(level: number, rebirthCount = 0): number {
  const base = 12 + Math.max(0, level - 1) * 3;
  const mult = 1 + Math.max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100);
  return Math.round(base * mult);
}

export function getHeroBaseDefenseAtLevel(level: number, rebirthCount = 0): number {
  const base = 8 + Math.max(0, level - 1) * 2;
  const mult = 1 + Math.max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100);
  return Math.round(base * mult);
}

export function getHeroBaseMaxHpAtLevel(level: number, rebirthCount = 0): number {
  const base = 100 + Math.max(0, level - 1) * 15;
  const mult = 1 + Math.max(0, rebirthCount) * (ScaleConfig.REBIRTH_STAT_BONUS_PCT / 100);
  return Math.round(base * mult);
}

function formatOneDecimal(num: number): string {
  const rounded = Math.round(num * 10) / 10;
  const str = rounded.toFixed(1);
  return str.endsWith('.0') ? str.slice(0, -2) : str;
}

export function formatCompactNumber(value: number): string {
  const safe = Math.max(0, Math.round(value));
  if (safe >= 1_000_000_000_000) return `${formatOneDecimal(safe / 1_000_000_000_000)}T`;
  if (safe >= 1_000_000_000) return `${formatOneDecimal(safe / 1_000_000_000)}B`;
  if (safe >= 1_000_000) return `${formatOneDecimal(safe / 1_000_000)}M`;
  if (safe >= 1_000) return `${formatOneDecimal(safe / 1_000)}K`;
  return String(safe);
}

export function formatRupiahScaled(amount: number): string {
  const safe = Math.max(0, Math.round(amount));
  if (safe >= 1_000_000_000) {
    return `Rp ${formatCompactNumber(safe)}`;
  }
  return `Rp ${safe.toLocaleString('id-ID')}`;
}

export function formatCompactRupiahScaled(amount: number): string {
  const safe = Math.max(0, Math.round(amount));
  if (safe >= 1_000_000_000) {
    return `Rp ${formatCompactNumber(safe)}`;
  }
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

export function deterministicScaleHash(input: string): number {
  let h = 2166136261 >>> 0;
  for (let i = 0; i < input.length; i++) {
    h ^= input.charCodeAt(i);
    h = Math.imul(h, 16777619) >>> 0;
  }
  return h & 0x7fffffff;
}

// ==================== ENERGY CRYSTALS & MAX ENERGY 500 ====================

export function getCrystalMaxEnergyGain(crystalTier: number): number {
  const t = Math.max(1, Math.min(10, Math.floor(crystalTier)));
  return Math.round(2 + ((t - 1) * 13) / 9);
}

export function getEnergyCrystalPrice(crystalTier: number, totalUsed = 0): number {
  const t = Math.max(1, Math.min(10, Math.floor(crystalTier)));
  const base = Math.round(65_000 * Math.pow(1.48, t - 1));
  const scalingMult = 1 + Math.max(0, totalUsed) * 0.25;
  return Math.round((base * scalingMult) / 500) * 500;
}

export function getCrystalActivationCost(crystalTier: number, totalUsed: number): number {
  const base = Math.round(5_000 * Math.pow(1.4, Math.max(0, crystalTier - 1)));
  const mult = 1 + Math.max(0, totalUsed) * 0.25;
  return Math.round((base * mult) / 500) * 500;
}

export function getEnergyCrystalItem(crystalTier: number): Item {
  const t = Math.max(1, Math.min(10, Math.floor(crystalTier)));
  const roman = ROMAN_TIERS[t - 1];
  const gain = getCrystalMaxEnergyGain(t);
  const price = getEnergyCrystalPrice(t, 0);
  const rarity: ItemRarity =
    t >= 9 ? 'MYTHIC' : t >= 7 ? 'LEGENDARY' : t >= 5 ? 'EPIC' : t >= 3 ? 'RARE' : 'UNCOMMON';
  return {
    id: `crys_energy_${t}`,
    name: `Kristal Energi ${roman}`,
    type: 'potion',
    rarity,
    price,
    power: gain,
    sellValue: Math.round(price * 0.5),
    requiredLevel: Math.max(1, (t - 1) * 100 + 1),
    effectType: 'ENERGY_CRYSTAL',
    effectValue: gain,
    equipSlot: null,
    effectPreview: `+${gain} Max Energi permanen (Maks 3/Tier)`,
    description: `Kristal energi murni tingkat ${roman}. Menambah kapasitas maksimal energi secara permanen (+${gain} Max Energi, Maks 3/Tier).`,
    tier: t * 2,
    crystalTier: t,
  };
}

export const ENERGY_CRYSTAL_ITEMS: Item[] = Array.from({ length: 10 }, (_, idx) =>
  getEnergyCrystalItem(idx + 1)
);

export function getEnergyConsumableDailySurchargeFactor(usesToday: number): number {
  return 1 + Math.max(0, usesToday) * (ScaleConfig.ENERGY_CONSUMABLE_SURCHARGE_PCT / 100);
}

export interface MaxEnergyBreakdown {
  base: number;
  fitness: number;
  bedroom: number;
  comfort: number;
  crystals: number;
  uncappedTotal: number;
  total: number;
  isMaxCapped: boolean;
}

export function getMaxEnergyBreakdown(
  player: PlayerState,
  bedroomLevel: number,
  homeComfortBonusPct: number,
  homeActive: boolean
): MaxEnergyBreakdown {
  const fitness = Math.max(0, (player.skills?.fitness?.level ?? 1) - 1) * ScaleConfig.FITNESS_ENERGY_PER_LEVEL;
  const activeBedroomLv = homeActive ? bedroomLevel : 0;
  const luxuryBonus = homeActive ? Math.max(0, player.homeLuxuryLevel ?? 0) * 8 : 0;
  const bedroom = activeBedroomLv * ScaleConfig.BEDROOM_ENERGY_PER_LEVEL + luxuryBonus;
  const comfort = homeActive ? Math.min(10, homeComfortBonusPct) * ScaleConfig.COMFORT_ENERGY_PER_PCT : 0;
  const crystals = Math.max(0, player.permanentCrystalMaxEnergy ?? 0);
  const tierBonus = Math.max(0, getHeroTier(player.heroLevel) - 1) * 3;
  const uncappedTotal = ScaleConfig.BASE_MAX_ENERGY + fitness + bedroom + comfort + crystals + tierBonus;
  const total = Math.min(ScaleConfig.HARD_MAX_ENERGY_CAP, uncappedTotal);
  return {
    base: ScaleConfig.BASE_MAX_ENERGY,
    fitness: fitness + tierBonus,
    bedroom,
    comfort,
    crystals,
    uncappedTotal,
    total,
    isMaxCapped: uncappedTotal >= ScaleConfig.HARD_MAX_ENERGY_CAP,
  };
}

// ==================== PROCEDURAL ITEMS (TIER 1-20) ====================

const BASE_WEAPON_WORDS = ['Pedang', 'Tombak', 'Kapak'] as const;
const BASE_ARMOR_WORDS = ['Zirah', 'Jubah', 'Pelat'] as const;
const BASE_ACC_WORDS = ['Cincin', 'Jimat', 'Kalung'] as const;

export function createProceduralGearId(
  slot: 'weapon' | 'armor' | 'accessory',
  tier: number,
  rarity: ItemRarity,
  affixIdx = 0
): string {
  return `proc_${slot}_t${tier}_${rarity}_${affixIdx}`;
}

const PROC_GEAR_REGEX =
  /^proc_(weapon|armor|accessory)_t(\d+)_(COMMON|UNCOMMON|RARE|EPIC|LEGENDARY|MYTHIC)_(\d+)$/;

export function resolveDynamicItem(id: string): Item | null {
  if (id.startsWith('crys_energy_')) {
    const t = Number(id.slice('crys_energy_'.length));
    if (Number.isInteger(t) && t >= 1 && t <= 10) return getEnergyCrystalItem(t);
    return null;
  }

  if (id.startsWith('pot_tier_heal_')) {
    const parsed = Number(id.slice('pot_tier_heal_'.length)) || 1;
    const ct = Math.max(1, Math.min(10, Math.floor(parsed)));
    const roman = ROMAN_TIERS[ct - 1];
    const pct = Math.min(85, 25 + (ct - 1) * 6);
    const tierMult = getEconomyScaleMultiplier(ct * 2 - 1);
    const price = Math.round((15_000 * tierMult) / 500) * 500;
    const rarity: ItemRarity =
      ct >= 8 ? 'LEGENDARY' : ct >= 5 ? 'EPIC' : ct >= 3 ? 'RARE' : 'UNCOMMON';
    return {
      id,
      name: `Ramuan Pulih ${roman}`,
      type: 'potion',
      rarity,
      price,
      power: pct,
      sellValue: Math.round(price * 0.5),
      requiredLevel: Math.max(1, (ct - 1) * 100 + 1),
      effectType: 'HEAL_PCT_HP',
      effectValue: pct,
      equipSlot: null,
      effectPreview: `Pulihkan +${pct}% Max HP`,
      description: `Ramuan alkimia kelas ${roman} yang memulihkan ${pct}% HP maksimal pahlawan seketika.`,
      tier: ct * 2 - 1,
    };
  }

  if (id.startsWith('pot_tier_stam_')) {
    const parsed = Number(id.slice('pot_tier_stam_'.length)) || 1;
    const ct = Math.max(1, Math.min(10, Math.floor(parsed)));
    const roman = ROMAN_TIERS[ct - 1];
    const gain = 30 + (ct - 1) * 12;
    const tierMult = getEconomyScaleMultiplier(ct * 2 - 1);
    const price = Math.round((18_000 * tierMult) / 500) * 500;
    const rarity: ItemRarity =
      ct >= 8 ? 'LEGENDARY' : ct >= 5 ? 'EPIC' : ct >= 3 ? 'RARE' : 'UNCOMMON';
    return {
      id,
      name: `Tonik Stamina ${roman}`,
      type: 'potion',
      rarity,
      price,
      power: gain,
      sellValue: Math.round(price * 0.5),
      requiredLevel: Math.max(1, (ct - 1) * 100 + 1),
      effectType: 'RESTORE_ENERGY',
      effectValue: gain,
      equipSlot: null,
      effectPreview: `+${gain} Energi`,
      description: `Ramuan penyegar tubuh kelas ${roman} untuk mengisi ulang +${gain} energi petualangan.`,
      tier: ct * 2 - 1,
    };
  }

  if (id.startsWith('food_tier_meal_')) {
    const parsed = Number(id.slice('food_tier_meal_'.length)) || 1;
    const ct = Math.max(1, Math.min(10, Math.floor(parsed)));
    const roman = ROMAN_TIERS[ct - 1];
    const gain = 20 + (ct - 1) * 10;
    const tierMult = getEconomyScaleMultiplier(ct * 2 - 1);
    const price = Math.round((12_000 * tierMult) / 500) * 500;
    const rarity: ItemRarity = ct >= 7 ? 'RARE' : ct >= 4 ? 'UNCOMMON' : 'COMMON';
    return {
      id,
      name: `Bekal Santapan ${roman}`,
      type: 'food',
      rarity,
      price,
      power: gain,
      sellValue: Math.round(price * 0.5),
      requiredLevel: 1,
      effectType: 'FOOD_ENERGY',
      effectValue: gain,
      equipSlot: null,
      effectPreview: `+${gain} Energi & +${gain} HP`,
      description: `Bekal makanan padat gizi kelas ${roman} (+${gain} Energi & +${gain} HP) kapan saja.`,
      tier: ct * 2 - 1,
    };
  }

  if (id === 'food_cooked_meal') {
    return {
      id: 'food_cooked_meal',
      name: 'Ransum Masakan Rumah',
      type: 'food',
      rarity: 'UNCOMMON',
      price: 18_000,
      power: 25,
      sellValue: 9_000,
      requiredLevel: 1,
      effectType: 'FOOD_ENERGY',
      effectValue: 25,
      equipSlot: null,
      effectPreview: '+25 Energi & +20 HP',
      description: 'Masakan bergizi hasil olahan dapur Dunia Nyata (+25 Energi & +20 HP).',
      tier: 1,
    };
  }

  if (id.startsWith('mat_tier_')) {
    const parsed = Number(id.slice('mat_tier_'.length)) || 9;
    const t = Math.max(1, Math.min(20, Math.floor(parsed)));
    const meta = getTierMeta(t);
    const price = Math.round((8_000 * getEconomyScaleMultiplier(t)) / 500) * 500;
    const rarity: ItemRarity = t >= 17 ? 'MYTHIC' : t >= 13 ? 'EPIC' : 'RARE';
    return {
      id,
      name: `Esensi ${meta.materialPrefix}`,
      type: 'material',
      rarity,
      price: 0,
      power: t * 5,
      sellValue: Math.round(price * 0.6),
      requiredLevel: 1,
      effectType: 'NONE',
      effectValue: 0,
      equipSlot: null,
      effectPreview: `Bahan Tempa Tier ${t}`,
      description: `Bahan tempa tingkat tinggi dari ${meta.regionTheme} (Tier ${t}).`,
      tier: t,
    };
  }

  if (id.startsWith('loot_tier_')) {
    const parsed = Number(id.slice('loot_tier_'.length)) || 9;
    const t = Math.max(1, Math.min(20, Math.floor(parsed)));
    const meta = getTierMeta(t);
    const value = Math.round((28_000 * getEconomyScaleMultiplier(t)) / 500) * 500;
    const rarity: ItemRarity = t >= 17 ? 'MYTHIC' : t >= 13 ? 'LEGENDARY' : 'RARE';
    return {
      id,
      name: `Relik ${meta.materialPrefix}`,
      type: 'loot',
      rarity,
      price: 0,
      power: t * 8,
      sellValue: value,
      requiredLevel: 1,
      effectType: 'NONE',
      effectValue: 0,
      equipSlot: null,
      effectPreview: `Relik bernilai Tier ${t}`,
      description: `Relik langka berharga tinggi dari wilayah Tier ${t}.`,
      tier: t,
    };
  }

  const match = PROC_GEAR_REGEX.exec(id);
  if (!match) return null;

  const slot = match[1] as 'weapon' | 'armor' | 'accessory';
  const tier = Math.max(1, Math.min(ScaleConfig.MAX_TIER, Number(match[2]) || 1));
  const rarity = match[3] as ItemRarity;
  const rarityMeta = RARITY_MULT_MAP[rarity] ?? RARITY_MULT_MAP.COMMON;
  const affixIdx = Math.max(0, Math.min(AFFIX_LIST.length - 1, Number(match[4]) || 0));
  const meta = getTierMeta(tier);
  const affix = AFFIX_LIST[affixIdx];
  const reqLevel = meta.minLevel;

  const nounChoices =
    slot === 'weapon' ? BASE_WEAPON_WORDS : slot === 'armor' ? BASE_ARMOR_WORDS : BASE_ACC_WORDS;
  const noun = nounChoices[(tier + affixIdx) % nounChoices.length];
  const name = affix.label ? `${noun} ${meta.materialPrefix} (${affix.label})` : `${noun} ${meta.materialPrefix}`;

  const baseGearPower = Math.round((8 + (tier - 1) * 14) * rarityMeta.mult * affix.powerMult);
  const econ = getEconomyScaleMultiplier(tier);
  const basePrice = slot === 'weapon' ? 42_000 : slot === 'armor' ? 38_000 : 48_000;
  const price =
    Math.round((basePrice * econ * rarityMeta.mult * (affixIdx > 0 ? 1.12 : 1)) / 500) * 500;
  const sellValue = Math.round(price * 0.5);

  let effectType: Item['effectType'];
  let effectValue: number;
  let descBonus: string;

  if (slot === 'weapon') {
    effectType = 'ATTACK';
    effectValue = baseGearPower;
    descBonus = `+${effectValue} Serangan • Set Tier ${tier}`;
  } else if (slot === 'armor') {
    effectType = 'DEFENSE';
    effectValue = baseGearPower;
    descBonus = `+${effectValue} Pertahanan • Set Tier ${tier}`;
  } else {
    const accModes: Array<'ACC_LUCK' | 'ACC_MAX_HP' | 'ACC_LOOT'> = ['ACC_LUCK', 'ACC_MAX_HP', 'ACC_LOOT'];
    const accMode = affix.bonusType !== 'NONE' ? affix.bonusType : accModes[tier % 3];
    effectType = accMode;
    if (accMode === 'ACC_LUCK') {
      effectValue = Math.min(28, Math.round(4 + tier * 0.9 * rarityMeta.mult * 0.65));
      descBonus = `+${effectValue}% Peluang Menang • Set Tier ${tier}`;
    } else if (accMode === 'ACC_MAX_HP') {
      effectValue = Math.round((25 + tier * 35) * rarityMeta.mult);
      descBonus = `+${effectValue} Max HP • Set Tier ${tier}`;
    } else {
      effectValue = Math.min(45, Math.round(8 + tier * 1.4 * rarityMeta.mult * 0.6));
      descBonus = `+${effectValue}% Peluang Jarahan • Set Tier ${tier}`;
    }
  }

  return {
    id,
    name,
    type: slot,
    rarity,
    setId: `tier_set_${tier}`,
    price,
    power: slot === 'accessory' ? effectValue : baseGearPower,
    sellValue,
    requiredLevel: reqLevel,
    effectType,
    effectValue,
    equipSlot: slot,
    effectPreview: descBonus,
    description: `${descBonus} • Perlengkapan ${rarityMeta.label} Tier ${tier} (Min. Lv ${reqLevel}).`,
    tier,
    affix: affix.label || null,
  };
}

export function getTierShopStock(heroLevel: number, day: number): Item[] {
  const tier = getHeroTier(heroLevel);
  const consumableTier = Math.max(1, Math.min(10, Math.ceil(tier / 2)));
  const poolRarities: ItemRarity[] = ['COMMON', 'UNCOMMON', 'RARE', 'EPIC'];
  const items: Item[] = [];
  const slots: Array<'weapon' | 'armor' | 'accessory'> = ['weapon', 'armor', 'accessory'];

  slots.forEach((slot, idx) => {
    const h = deterministicScaleHash(`shop_${day}_${tier}_${slot}_${idx}`);
    const rarity = poolRarities[h % (tier >= 5 ? 4 : 3)];
    const affix = h % AFFIX_LIST.length;
    const item = resolveDynamicItem(createProceduralGearId(slot, tier, rarity, affix));
    if (item) items.push(item);
  });

  const extraH = deterministicScaleHash(`shop_extra_${day}_${tier}`);
  const extraRarity: ItemRarity = extraH % 10 === 0 ? 'LEGENDARY' : 'RARE';
  const extraSlot = slots[extraH % slots.length];
  const extraGear = resolveDynamicItem(
    createProceduralGearId(extraSlot, tier, extraRarity, (extraH >>> 2) % AFFIX_LIST.length)
  );
  if (extraGear && !items.some((x) => x.id === extraGear.id)) {
    items.push(extraGear);
  }

  const heal = resolveDynamicItem(`pot_tier_heal_${consumableTier}`);
  const stam = resolveDynamicItem(`pot_tier_stam_${consumableTier}`);
  const food = resolveDynamicItem(`food_tier_meal_${consumableTier}`);
  if (heal) items.push(heal);
  if (stam) items.push(stam);
  if (food) items.push(food);
  items.push(getEnergyCrystalItem(consumableTier));

  return items;
}

// ==================== 20 REGIONS & DAILY SEEDED QUESTS ====================

export function createScaledRegions(baseRegions: RegionDefinition[]): RegionDefinition[] {
  const out: RegionDefinition[] = baseRegions.map((reg, idx) => {
    const tier = idx + 1;
    const minLevel = (tier - 1) * ScaleConfig.LEVELS_PER_TIER + 1;
    const maxLevel = tier * ScaleConfig.LEVELS_PER_TIER;
    return {
      ...reg,
      tier,
      unlockLevel: minLevel,
      maxLevel,
      prevRegionId: idx > 0 ? baseRegions[idx - 1].id : null,
    };
  });

  const enemyCycle: EnemyType[] = ['BEAST', 'DRAGON', 'UNDEAD', 'GOLEM', 'GOBLIN'];
  for (let t = baseRegions.length + 1; t <= ScaleConfig.MAX_TIER; t++) {
    const meta = getTierMeta(t);
    const prevId = out[out.length - 1].id;
    const minLevel = meta.minLevel;
    const maxLevel = meta.maxLevel;
    const recMidLv = minLevel + 25;
    const midPower = 20 + (recMidLv - 1) * 5;
    const econ = getEconomyScaleMultiplier(t);
    const id = `reg_tier_${t}`;
    const matId = `mat_tier_${t}`;
    const lootId = `loot_tier_${t}`;
    const mainEnemy = enemyCycle[t % enemyCycle.length];
    const locations: RegionLocationDefinition[] = [
      { id: `loc_t${t}_shrine`, name: `Kuil ${meta.materialPrefix}`, type: 'SHRINE', description: `Altar kuno yang memancarkan energi ${meta.materialPrefix}.`, energyCost: 10 },
      { id: `loc_t${t}_cave`, name: `Gua ${meta.regionTheme}`, type: 'CAVE', description: `Tambang tersembunyi kaya ${meta.materialPrefix}.`, energyCost: 12 },
      { id: `loc_t${t}_camp`, name: `Pos Penjelajah T${t}`, type: 'CAMP', description: 'Kamp perintis untuk memulihkan tenaga.', energyCost: 8 },
      { id: `loc_t${t}_ruin`, name: `Gerbang ${meta.materialPrefix}`, type: 'RUIN', description: `Reruntuhan penjaga kuno Tier ${t}.`, energyCost: 14 },
      { id: `loc_t${t}_village`, name: `Pos Pengawal ${t}`, type: 'VILLAGE', description: `Tempat penukaran kabar & reputasi Tier ${t}.`, energyCost: 8 },
      { id: `loc_t${t}_hidden`, name: `Relung Rahasia ${meta.materialPrefix}`, type: 'HIDDEN', description: `Ruang terlarang berharta Tier ${t}.`, energyCost: 16, isHidden: true },
    ];

    out.push({
      id,
      tier: t,
      name: meta.regionTheme,
      subtitle: `Wilayah Tier ${t} (Lv ${minLevel}–${maxLevel}) bernuansa ${meta.materialPrefix}`,
      unlockLevel: minLevel,
      maxLevel,
      prevRegionId: prevId,
      exploreEnergyCost: 12 + Math.min(12, Math.floor(t / 2)),
      enemyTypes: [mainEnemy, enemyCycle[(t + 1) % enemyCycle.length]],
      materialIds: [matId, t >= 10 ? 'mat_shadow_dust' : 'mat_rune_shard'],
      questIds: [],
      locations,
      bossName: t === 20 ? 'Takhta Keabadian: Kaisar Kosmos' : `Penguasa ${meta.regionTheme}`,
      bossEnemyType: t === 20 ? 'DRAGON' : mainEnemy,
      bossDifficulty: midPower + 45 + t * 6,
      bossXpReward: Math.max(200, Math.round(getScaledXpToNextLevel(maxLevel) * 0.25)),
      bossLootId: lootId,
      exploreBonusMoney: Math.round(60_000 * econ),
      exploreBonusItemId: `crys_energy_${Math.max(1, Math.min(10, Math.ceil(t / 2)))}`,
    });
  }

  return out;
}

interface ProcDiffTemplate {
  diff: QuestDifficulty;
  label: string;
  levelOffset: number;
  powerOffset: number;
  energy: number;
  xpFrac: number;
  rareChance: number;
}

const PROC_DIFFICULTIES: ProcDiffTemplate[] = [
  { diff: 'EASY', label: 'Patroli', levelOffset: 3, powerOffset: 0, energy: 14, xpFrac: 0.22, rareChance: 0.06 },
  { diff: 'EASY', label: 'Pembersihan', levelOffset: 8, powerOffset: 2, energy: 16, xpFrac: 0.28, rareChance: 0.08 },
  { diff: 'NORMAL', label: 'Ekspedisi', levelOffset: 16, powerOffset: 10, energy: 20, xpFrac: 0.36, rareChance: 0.1 },
  { diff: 'NORMAL', label: 'Pengawalan', levelOffset: 24, powerOffset: 14, energy: 22, xpFrac: 0.44, rareChance: 0.12 },
  { diff: 'HARD', label: 'Penyerbuan', levelOffset: 34, powerOffset: 20, energy: 26, xpFrac: 0.56, rareChance: 0.15 },
  { diff: 'ELITE', label: 'Ujian Elit', levelOffset: 44, powerOffset: 26, energy: 30, xpFrac: 0.72, rareChance: 0.2 },
];

export function generateRegionDailyQuests(
  region: RegionDefinition,
  day: number,
  rebirthCount = 0
): QuestDefinition[] {
  const tier = region.tier ?? 1;
  const meta = getTierMeta(tier);
  const quests: QuestDefinition[] = [];
  const prefix = `proc_q_${region.id}_d${day}_r${rebirthCount}`;
  const slots: Array<'weapon' | 'armor' | 'accessory'> = ['weapon', 'armor', 'accessory'];

  PROC_DIFFICULTIES.forEach((template, i) => {
    const h = deterministicScaleHash(`${prefix}_${i}`);
    const recLevel = Math.min(ScaleConfig.MAX_HERO_LEVEL, region.unlockLevel + template.levelOffset);
    const enemyType =
      region.enemyTypes.length > 0 ? region.enemyTypes[h % region.enemyTypes.length] : 'BEAST';
    const expPower = 20 + (recLevel - 1) * 5;
    const rarityPick: ItemRarity =
      template.diff === 'ELITE' ? 'EPIC' : template.diff === 'HARD' ? 'RARE' : 'UNCOMMON';
    const rareGearId = createProceduralGearId(
      slots[h % slots.length],
      tier,
      rarityPick,
      (h >>> 3) % AFFIX_LIST.length
    );

    quests.push({
      id: `${prefix}_${i}`,
      regionId: region.id,
      tier,
      difficulty: template.diff,
      enemyType,
      name: `${template.label} ${meta.materialPrefix} #${i + 1}`,
      subtitle: `Misi harian Tier ${tier} di ${region.name} melawan ancaman ${enemyType.toLowerCase()}.`,
      enemies: `Kawanan ${meta.materialPrefix} (${enemyType})`,
      energyCost: template.energy,
      baseDifficulty: expPower + template.powerOffset,
      recommendedLevel: recLevel,
      xpReward: Math.max(20, Math.round(getScaledXpToNextLevel(recLevel) * template.xpFrac)),
      unlockLevel: region.unlockLevel,
      minWinDamage: 6 + tier * 4,
      maxWinDamage: 14 + tier * 7,
      minLossDamage: 20 + tier * 10,
      maxLossDamage: 32 + tier * 16,
      lootPool: [...region.materialIds, region.bossLootId],
      rareDropId: rareGearId,
      rareDropChance: template.rareChance,
      isDaily: i === 2,
      dailyBonusMoney: Math.round(25_000 * getEconomyScaleMultiplier(tier)),
    });
  });

  const bossLevel = region.maxLevel ?? tier * ScaleConfig.LEVELS_PER_TIER;
  const expBossPower = 20 + (bossLevel - 1) * 5;
  quests.push({
    id: `quest_boss_t${tier}`,
    regionId: region.id,
    tier,
    difficulty: 'BOSS',
    enemyType: region.bossEnemyType,
    name: region.bossName,
    subtitle:
      tier === 20
        ? 'Pertarungan pamungkas Level 1000 melawan Kaisar Kosmos di Takhta Keabadian!'
        : `Bos Wilayah Tier ${tier} yang menjaga gerbang menuju wilayah berikutnya.`,
    enemies: region.bossName,
    energyCost: 30,
    baseDifficulty: expBossPower + 38,
    recommendedLevel: bossLevel,
    xpReward: Math.max(250, Math.round(getScaledXpToNextLevel(bossLevel) * 1.1)),
    unlockLevel: Math.max(1, region.unlockLevel),
    bossTier: tier,
    minWinDamage: 14 + tier * 8,
    maxWinDamage: 26 + tier * 14,
    minLossDamage: 35 + tier * 16,
    maxLossDamage: 55 + tier * 24,
    lootPool: [region.bossLootId, ...region.materialIds],
    rareDropId: createProceduralGearId('weapon', tier, tier === 20 ? 'MYTHIC' : 'LEGENDARY', 1),
    rareDropChance: 0.45,
  });

  return quests;
}

export function resolveDynamicQuest(
  questId: string,
  regions: RegionDefinition[],
  day: number,
  rebirthCount = 0
): QuestDefinition | null {
  if (questId.startsWith('quest_boss_t')) {
    const tier = Number(questId.slice('quest_boss_t'.length));
    if (!Number.isFinite(tier)) return null;
    const reg = regions.find((r) => r.tier === tier);
    if (!reg) return null;
    return generateRegionDailyQuests(reg, day, rebirthCount).find((q) => q.id === questId) ?? null;
  }
  if (questId.startsWith('proc_q_')) {
    for (const reg of regions) {
      if (questId.includes(reg.id)) {
        const found = generateRegionDailyQuests(reg, day, rebirthCount).find((q) => q.id === questId);
        if (found) return found;
      }
    }
  }
  return null;
}

// ==================== CAREER RANK 1-50 & LATE-GAME JOBS & RECOVERY ====================

const CAREER_TITLE_BRACKETS = [
  'Magang',
  'Asisten Muda',
  'Staf Operasional',
  'Spesialis Senior',
  'Kepala Divisi',
  'Manajer Wilayah',
  'Direktur Muda',
  'Wakil Presiden',
  'Eksekutif Senior',
  'CEO Konglomerat',
] as const;

export interface CareerRankMeta {
  rank: number;
  title: string;
  daysNeededForNext: number;
  skillSumNeededForNext: number;
  minHeroTierForNext: number;
  minTotalMoneyEarnedForNext: number;
  minDaysPlayedForNext: number;
  payMultiplier: number;
}

export function getCareerRankMeta(
  rank: number,
  maxTotalSkillLevel: number = ScaleConfig.MAX_TOTAL_SKILL_LEVEL
): CareerRankMeta {
  const safe = Math.max(1, Math.min(ScaleConfig.MAX_CAREER_RANK, Math.floor(rank)));
  const bracketIdx = Math.max(0, Math.min(CAREER_TITLE_BRACKETS.length - 1, Math.floor((safe - 1) / 5)));
  const mult = Math.round((1 + (safe - 1) * 0.14) * 100) / 100;
  const maxSkillCap = Math.max(4, Math.floor(maxTotalSkillLevel));
  const skillSumNeededForNext =
    safe >= ScaleConfig.MAX_CAREER_RANK
      ? maxSkillCap
      : safe === ScaleConfig.MAX_CAREER_RANK - 1
        ? maxSkillCap
        : Math.min(
            maxSkillCap - 1,
            6 + Math.round(((safe - 1) / (ScaleConfig.MAX_CAREER_RANK - 2)) * (maxSkillCap - 6))
          );
  const minHeroTierForNext =
    safe < 25
      ? 1
      : Math.min(ScaleConfig.MAX_TIER, 2 + Math.round(((Math.min(49, safe) - 25) / 24) * 13));
  const minDaysPlayedForNext = safe < 20 ? 0 : 20 + (safe - 20) * 2;
  const minTotalMoneyEarnedForNext =
    safe < 20
      ? 0
      : Math.round((500_000 * Math.pow(100, (Math.min(49, safe) - 20) / 29)) / 100_000) * 100_000;

  return {
    rank: safe,
    title: `${CAREER_TITLE_BRACKETS[bracketIdx]} (Peringkat ${safe})`,
    daysNeededForNext: safe * 2,
    skillSumNeededForNext,
    minHeroTierForNext,
    minTotalMoneyEarnedForNext,
    minDaysPlayedForNext,
    payMultiplier: mult,
  };
}

export const EXPANDED_JOBS: JobDefinition[] = [
  { id: 'job_deliv_bike', name: 'Kurir Sepeda Kota', subtitle: 'Kirim dokumen kilat antar distrik', energyCost: 24, pay: 90_000, unlockDay: 2, category: 'Pengiriman', minCareerRank: 2 },
  { id: 'job_deliv_van', name: 'Supir Kargo Logistik', subtitle: 'Distribusi barang niaga antar kota', energyCost: 38, pay: 240_000, unlockDay: 5, category: 'Pengiriman', minCareerRank: 8 },
  { id: 'job_deliv_fleet', name: 'Manajer Armada Ekspedisi', subtitle: 'Atur rute logistik lintas provinsi', energyCost: 48, pay: 620_000, unlockDay: 8, category: 'Pengiriman', minCareerRank: 20 },

  { id: 'job_cafe_pastry', name: 'Pembuat Roti Artisan', subtitle: 'Panggang croissant & roti pagi', energyCost: 26, pay: 110_000, unlockDay: 3, requiredSkillId: 'cooking', requiredSkillLevel: 2, category: 'Kafe', minCareerRank: 4 },
  { id: 'job_cafe_roaster', name: 'Roaster Biji Kopi', subtitle: 'Sertifikasi sangrai kopi premium', energyCost: 34, pay: 290_000, unlockDay: 6, requiredSkillId: 'cooking', requiredSkillLevel: 4, category: 'Kafe', minCareerRank: 12 },
  { id: 'job_cafe_owner', name: 'Konsultan Menu Resto', subtitle: 'Rancang menu bintang lima untuk jaringan kafe', energyCost: 44, pay: 740_000, unlockDay: 10, requiredSkillId: 'cooking', requiredSkillLevel: 8, category: 'Kafe', minCareerRank: 25 },

  { id: 'job_design_ui', name: 'Desainer Antarmuka Web', subtitle: 'Rancang tampilan aplikasi modern', energyCost: 30, pay: 185_000, unlockDay: 4, requiredSkillId: 'crafting', requiredSkillLevel: 3, category: 'Desain', minCareerRank: 6 },
  { id: 'job_design_brand', name: 'Direktur Seni Kreatif', subtitle: 'Pimpin proyek identitas merek besar', energyCost: 42, pay: 490_000, unlockDay: 7, requiredSkillId: 'crafting', requiredSkillLevel: 6, category: 'Desain', minCareerRank: 16 },
  { id: 'job_design_studio', name: 'Arsitek Konsep Studio', subtitle: 'Karya visual flagship bernilai tinggi', energyCost: 52, pay: 1_150_000, unlockDay: 12, requiredSkillId: 'crafting', requiredSkillLevel: 10, category: 'Desain', minCareerRank: 30 },

  { id: 'job_teach_bootcamp', name: 'Instruktur Kelas Keahlian', subtitle: 'Ajarkan kelas karier intensif', energyCost: 32, pay: 220_000, unlockDay: 4, category: 'Pendidikan', minCareerRank: 7 },
  { id: 'job_teach_lecturer', name: 'Dosen Tamu Industri', subtitle: 'Kuliah umum manajemen dan teknologi', energyCost: 40, pay: 560_000, unlockDay: 8, requiredSkillId: 'negotiation', requiredSkillLevel: 5, category: 'Pendidikan', minCareerRank: 18 },
  { id: 'job_teach_dean', name: 'Kurator Akademi Nasional', subtitle: 'Penyusun kurikulum sertifikasi eksekutif', energyCost: 50, pay: 1_350_000, unlockDay: 14, category: 'Pendidikan', minCareerRank: 34 },

  { id: 'job_trade_broker', name: 'Pialang Komoditas', subtitle: 'Pantau bursa barang dan mata uang', energyCost: 36, pay: 380_000, unlockDay: 6, requiredSkillId: 'negotiation', requiredSkillLevel: 4, category: 'Perdagangan', minCareerRank: 14 },
  { id: 'job_trade_fund', name: 'Manajer Portofolio Aset', subtitle: 'Kelola investasi lintas sektor besar', energyCost: 54, pay: 1_750_000, unlockDay: 12, requiredSkillId: 'negotiation', requiredSkillLevel: 9, category: 'Perdagangan', minCareerRank: 38 },

  { id: 'job_mgmt_director', name: 'Direktur Operasional', subtitle: 'Optimalkan rantai pasok dan tim skala besar', energyCost: 50, pay: 1_450_000, unlockDay: 10, category: 'Manajemen', minCareerRank: 32 },
  { id: 'job_mgmt_exec', name: 'Eksekutif Puncak Korporat', subtitle: 'Ambil keputusan strategis tingkat konglomerat', energyCost: 60, pay: 2_800_000, unlockDay: 16, category: 'Manajemen', minCareerRank: 45 },
];

export const EXPANDED_RECOVERY_ACTIONS: RecoveryActionDefinition[] = [
  { id: 'SNACK', name: 'Jajan Ringan', subtitle: 'Kopi susu & roti cepat saji', moneyCost: 12_000, energyRestore: 22, hpRestore: 10, kind: 'FOOD' },
  { id: 'HOME_MEAL', name: 'Masakan Rumahan', subtitle: 'Makan hangat bergizi seimbang', moneyCost: 28_000, energyRestore: 45, hpRestore: 25, kind: 'FOOD' },
  { id: 'RESTAURANT', name: 'Restoran Bintang', subtitle: 'Hidangan spesial pemulih stamina penuh', moneyCost: 75_000, energyRestore: 85, hpRestore: 55, kind: 'FOOD', minLevel: 25 },
  { id: 'HOTEL', name: 'Menginap di Hotel', subtitle: 'Kamar nyaman tanpa gangguan', moneyCost: 140_000, energyRestore: 140, hpRestore: 9999, kind: 'REST', minLevel: 50 },
  { id: 'SPA', name: 'Spa & Terapi Mewah', subtitle: 'Pemulihan total energi & kebugaran', moneyCost: 260_000, energyRestore: 240, hpRestore: 9999, kind: 'REST', minLevel: 100 },
  { id: 'NAP', name: 'Tidur Siang Singkat', subtitle: 'Istirahat gratis pulihkan sebagian tenaga', moneyCost: 0, energyRestore: 28, hpRestore: 45, kind: 'REST' },
  { id: 'SLEEP', name: 'Tidur Nyenyak Malam', subtitle: 'Pulihkan lebih banyak tenaga & luka', moneyCost: 0, energyRestore: 55, hpRestore: 120, kind: 'REST' },
  { id: 'WEEKEND_RETREAT', name: 'Retret Pegunungan', subtitle: 'Liburan relaksasi pemulih besar', moneyCost: 110_000, energyRestore: 180, hpRestore: 9999, kind: 'REST', minLevel: 50 },
];
