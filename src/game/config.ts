import {
  BUSINESS_CATALOG,
  BUSINESS_EVENTS,
  COMPANIONS,
  EXISTING_REGION_LOCATIONS,
  FRIENDS,
  HOME_FURNITURE,
  HOME_ROOMS,
  HOME_TIERS,
  ITEM_RARITY_META,
  ITEM_SETS,
  NEW_ITEMS,
  NEW_JOBS,
  NEW_QUESTS,
  NEW_REGIONS,
  WALL_THEMES,
} from './catalogData';
import {
  EXPANDED_JOBS,
  EXPANDED_RECOVERY_ACTIONS,
  ScaleConfig,
  createScaledRegions,
  getCareerRankMeta,
} from './scaling';
import { hydrateRelationshipsMap } from './relationshipData';
import type {
  EnemyType,
  GoalDefinition,
  Item,
  ItemRarity,
  JobDefinition,
  PlayerState,
  QuestDefinition,
  RandomEventDefinition,
  RealActivityDefinition,
  RecoveryActionDefinition,
  RegionDefinition,
  SkillDefinition,
  SkillId,
  WorkshopRecipeDefinition,
} from './types';

export {
  BUSINESS_CATALOG,
  BUSINESS_EVENTS,
  COMPANIONS,
  FRIENDS,
  HOME_FURNITURE,
  HOME_ROOMS,
  HOME_TIERS,
  ITEM_RARITY_META,
  ITEM_SETS,
  WALL_THEMES,
};

export const GameConfig = {
  // Player starting values
  INITIAL_DAY: 1,
  MAX_ENERGY: 100,
  INITIAL_ENERGY: 100,
  INITIAL_MONEY: 50_000,
  INITIAL_HERO_LEVEL: 1,
  INITIAL_XP: 0,
  BASE_MAX_HP: 100,
  HP_PER_LEVEL: 15,
  INITIAL_ATTACK: 12,
  INITIAL_DEFENSE: 8,
  ATTACK_PER_LEVEL: 3,
  DEFENSE_PER_LEVEL: 2,
  XP_PER_LEVEL_MULTIPLIER: 60,

  // Level 1-1000 Scaling Constants
  MAX_HERO_LEVEL: ScaleConfig.MAX_HERO_LEVEL,
  LEVELS_PER_TIER: ScaleConfig.LEVELS_PER_TIER,
  MAX_TIER: ScaleConfig.MAX_TIER,
  HARD_MAX_ENERGY_CAP: ScaleConfig.HARD_MAX_ENERGY_CAP,
  BASE_MAX_ENERGY: ScaleConfig.BASE_MAX_ENERGY,
  FITNESS_ENERGY_PER_LEVEL: ScaleConfig.FITNESS_ENERGY_PER_LEVEL,
  BEDROOM_ENERGY_PER_LEVEL: ScaleConfig.BEDROOM_ENERGY_PER_LEVEL,
  COMFORT_ENERGY_PER_PCT: ScaleConfig.COMFORT_ENERGY_PER_PCT,
  MAX_CRYSTALS_PER_TIER: ScaleConfig.MAX_CRYSTALS_PER_TIER,
  MAX_GEAR_UPGRADE_EXPANDED: ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED,
  FREE_REST_DAILY_LIMIT: ScaleConfig.FREE_REST_DAILY_LIMIT,
  DAILY_FIELD_REST_LIMIT: ScaleConfig.FREE_REST_DAILY_LIMIT,
  DAILY_PASSIVE_INCOME_CAP: ScaleConfig.DAILY_PASSIVE_INCOME_CAP,
  MAX_CAREER_RANK: ScaleConfig.MAX_CAREER_RANK,
  REBIRTH_STAT_BONUS_PCT: ScaleConfig.REBIRTH_STAT_BONUS_PCT,
  ENERGY_CONSUMABLE_SURCHARGE_PCT: ScaleConfig.ENERGY_CONSUMABLE_SURCHARGE_PCT,
  SAVE_SCHEMA_VERSION: ScaleConfig.SAVE_SCHEMA_VERSION,
  APP_VERSION: ScaleConfig.APP_VERSION,
  AUTOSAVE_INTERVAL_DAYS: ScaleConfig.AUTOSAVE_INTERVAL_DAYS,
  MAX_ROLLING_AUTOSAVES: ScaleConfig.MAX_ROLLING_AUTOSAVES,
  BACKUP_REMINDER_DAYS: ScaleConfig.BACKUP_REMINDER_DAYS,

  // Next day & recovery balance
  NEXT_DAY_ENERGY_RESTORE: 45,
  NEXT_DAY_HP_RESTORE: 25,
  REAL_EVENT_CHANCE: 0.35,
  FANTASY_EVENT_CHANCE: 0.25,
  BUSINESS_EVENT_CHANCE: 0.20,
  MIN_HP_TO_QUEST: 15,

  // Daily login streak balance
  STREAK_THRESHOLD_DAYS: 5,
  STREAK_ENERGY_BONUS: 5,
  STREAK_COSMETIC_TITLE: 'Pengelana Setia',

  // Battle & loot formula bounds
  MIN_WIN_CHANCE: 0.05,
  MAX_WIN_CHANCE: 0.95,
  BASE_WIN_CHANCE: 0.75,
  POWER_DIFF_WEIGHT: 0.025,
  POTION_WIN_CHANCE_BONUS: 0.10,
  TREASURE_SCROLL_LOOT_BONUS: 0.50,
  DEFAULT_RARE_DROP_CHANCE: 0.07,
  BOSS_BASE_DIFFICULTY: 37,
  BOSS_DIFFICULTY_PER_TIER: 25,
  SUGGESTED_MIN_POWER_OFFSET: 10,

  // Real World skills & upgrades
  MAX_SKILL_LEVEL: 15,
  SKILL_BASE_XP: 20,
  SKILL_XP_STEP: 15,
  FITNESS_HP_PER_LEVEL: 8,
  NEGOTIATION_BONUS_PER_LEVEL: 0.04,
  MAX_GEAR_UPGRADE: 15,
  GEAR_UPGRADE_BASE_POWER: 3,
  DUNGEON_START_ENERGY: 20,
  DUNGEON_STEP_ENERGY: 10,

  // Fantasy Life & Bank & Village constants
  HOME_UPKEEP_INTERVAL_DAYS: 7,
  MAX_COMFORT_BONUS_PCT: 10,
  BASE_INVENTORY_CAPACITY: 30,
  STORAGE_SLOTS_PER_LEVEL: 8,
  MAX_BUSINESSES: 5,
  MAX_BUSINESS_LEVEL: 5,
  BUSINESS_MANAGER_UPKEEP_DISCOUNT: 0.25,
  BANK_DAILY_INTEREST_RATE: 0.02,
  BANK_DAILY_INTEREST_CAP: 15_000,
  MAX_FRIENDSHIP_LEVEL: 5,
  FRIEND_PERK_LEVEL: 3,
  MAX_TRAINER_BOOSTS: 5,
  VILLAGE_HEALER_COST: 18_000,
  REGION_REP_MILESTONE: 50,

  // History caps
  MAX_LOG_ENTRIES: 120,
  MAX_BATTLE_HISTORY: 10,
} as const;

export const INITIAL_SKILLS: Record<SkillId, { level: number; xp: number }> = {
  fitness: { level: 1, xp: 0 },
  cooking: { level: 1, xp: 0 },
  crafting: { level: 1, xp: 0 },
  negotiation: { level: 1, xp: 0 },
};

export const INITIAL_BESTIARY: Record<EnemyType, number> = {
  GOBLIN: 0,
  BEAST: 0,
  UNDEAD: 0,
  GOLEM: 0,
  DRAGON: 0,
};

export const INITIAL_REGION_PROGRESS: Record<string, number> = {
  reg_foggy_forest: 0,
  reg_old_ruins: 0,
  reg_misty_swamp: 0,
  reg_frost_mountain: 0,
  reg_shadow_castle: 0,
  reg_sunken_temple: 0,
  reg_ember_desert: 0,
  reg_sky_isles: 0,
  ...Object.fromEntries(Array.from({ length: 12 }, (_, idx) => [`reg_tier_${idx + 9}`, 0])),
};

export const INITIAL_REGION_BOSS_CLEARED: Record<string, boolean> = {
  reg_foggy_forest: false,
  reg_old_ruins: false,
  reg_misty_swamp: false,
  reg_frost_mountain: false,
  reg_shadow_castle: false,
  reg_sunken_temple: false,
  reg_ember_desert: false,
  reg_sky_isles: false,
  ...Object.fromEntries(Array.from({ length: 12 }, (_, idx) => [`reg_tier_${idx + 9}`, false])),
};

export const INITIAL_REGION_REPUTATION: Record<string, number> = {
  reg_foggy_forest: 0,
  reg_old_ruins: 0,
  reg_misty_swamp: 0,
  reg_frost_mountain: 0,
  reg_shadow_castle: 0,
  reg_sunken_temple: 0,
  reg_ember_desert: 0,
  reg_sky_isles: 0,
  ...Object.fromEntries(Array.from({ length: 12 }, (_, idx) => [`reg_tier_${idx + 9}`, 0])),
};

export const INITIAL_PLAYER: PlayerState = {
  day: GameConfig.INITIAL_DAY,
  energy: GameConfig.INITIAL_ENERGY,
  money: GameConfig.INITIAL_MONEY,
  heroLevel: GameConfig.INITIAL_HERO_LEVEL,
  xp: GameConfig.INITIAL_XP,
  hp: GameConfig.BASE_MAX_HP,
  attack: GameConfig.INITIAL_ATTACK,
  defense: GameConfig.INITIAL_DEFENSE,
  weaponId: null,
  armorId: null,
  accessoryId: null,
  weaponUpgrade: 0,
  armorUpgrade: 0,
  mustRest: false,
  activePotionAttackBonus: 0,
  strengthTonicBonus: 0,
  luckyCharmActive: false,
  teleportScrollActive: false,
  shieldScrollActive: false,
  treasureScrollActive: false,
  mealWinBonusPct: 0,
  mealHpBuff: 0,
  mealBuffQuestsRemaining: 0,
  libraryXpBonusPct: 0,
  lastBossClearedTier: 0,
  lastCompletedQuestId: null,
  dailyStreak: 0,
  lastActionDay: 0,
  streakCosmeticUnlocked: false,
  questsWon: 0,
  totalMoneyEarned: 0,
  activeGoalIndex: 0,
  lastRealEventId: null,
  lastFantasyEventId: null,
  pendingEventId: null,
  endingShown: false,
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
  bountyDay: 0,
  bounties: [],
  dungeon: {
    active: false,
    floor: 0,
    maxFloors: 3,
    awaitingChoice: false,
    accumulatedMoney: 0,
    accumulatedXp: 0,
    accumulatedLootIds: [],
    lastFloorText: '',
  },
  home: {
    tier: null,
    customName: 'Pondok Dua Dunia',
    wallTheme: 'warm_wood',
    favoriteDecorId: null,
    rooms: { bedroom: 0, kitchen: 0, study: 0, storage: 0, garden: 0 },
    placedFurnitureIds: [],
    upkeepPaidDay: 1,
    upkeepUnpaid: false,
  },
  businesses: [],
  lastDailyIncomeSummary: null,
  bankBalance: 0,
  weekendActionClaimedDay: 0,
  friends: { cook: 0, smith: 0, merchant: 0 },
  friendLastChatDay: { cook: 0, smith: 0, merchant: 0 },
  quickTaskDay: 0,
  quickTasks: [],
  weather: 'CLEAR',
  timeOfDay: 'DAY',
  ownedCompanionIds: [],
  activeCompanionId: null,
  trainerBoostCount: 0,
  completedQuestIds: {},
  dailyQuestsCompletedDay: 1,
  dailyQuestsCompletedIds: [],
  careerRank: 1,
  daysWorkedTotal: 0,
  charityDonatedTotal: 0,
  charityRepBonusPct: 0,
  rebirthCount: 0,
  rebirthTitle: null,
  homeLuxuryLevel: 0,
  businessFranchiseLevel: 0,
  energyCrystalsUsed: {},
  totalEnergyCrystalsUsed: 0,
  permanentCrystalMaxEnergy: 0,
  dailyEnergyConsumablesUsed: 0,
  dailyFieldRestUsed: 0,
  quickBarSlots: ['pot_healing', 'pot_stamina', 'pot_fury', 'food_onigiri'],
  quickBarCollapsed: false,
  lastExportDay: 0,
  autoRestEnabled: false,
  autoRestThresholdPct: ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
  relationships: hydrateRelationshipsMap(undefined),
  dateDay: 1,
  datesTodayCount: 0,
  pendingRelationshipConflict: null,
  lastRelationshipScene: null,
};

export const BASE_ITEMS: Item[] = [
  // Weapons (5 purchasable + 1 goal reward)
  {
    id: 'wpn_wooden_dagger',
    name: 'Belati Kayu',
    type: 'weapon',
    price: 35_000,
    power: 6,
    sellValue: 17_500,
    requiredLevel: 1,
    effectType: 'ATTACK',
    effectValue: 6,
    equipSlot: 'weapon',
    effectPreview: '+6 Serangan',
    description: '+6 Serangan untuk ekspedisi awal',
  },
  {
    id: 'wpn_iron_sword',
    name: 'Pedang Besi',
    type: 'weapon',
    price: 85_000,
    power: 15,
    sellValue: 42_500,
    requiredLevel: 2,
    effectType: 'ATTACK',
    effectValue: 15,
    equipSlot: 'weapon',
    effectPreview: '+15 Serangan',
    description: '+15 Serangan baja tempa (Min. Lv 2)',
  },
  {
    id: 'wpn_silver_spear',
    name: 'Tombak Perak',
    type: 'weapon',
    price: 130_000,
    power: 22,
    sellValue: 65_000,
    requiredLevel: 3,
    effectType: 'ATTACK',
    effectValue: 22,
    equipSlot: 'weapon',
    effectPreview: '+22 Serangan',
    description: '+22 Serangan tombak ramping penembus zirah (Min. Lv 3)',
  },
  {
    id: 'wpn_eclipse_blade',
    name: 'Pedang Gerhana Langka',
    type: 'weapon',
    price: 0,
    power: 22,
    sellValue: 110_000,
    requiredLevel: 1,
    effectType: 'ATTACK',
    effectValue: 22,
    equipSlot: 'weapon',
    effectPreview: '+22 Serangan',
    description: '+22 Serangan pusaka langka hadiah pencapaian',
  },
  {
    id: 'wpn_runic_blade',
    name: 'Pedang Baja Runik',
    type: 'weapon',
    price: 190_000,
    power: 30,
    sellValue: 95_000,
    requiredLevel: 4,
    effectType: 'ATTACK',
    effectValue: 30,
    equipSlot: 'weapon',
    effectPreview: '+30 Serangan',
    description: '+30 Serangan berukir mantra kuno (Min. Lv 4)',
  },
  {
    id: 'wpn_astral_sword',
    name: 'Pedang Cahaya Astral',
    type: 'weapon',
    price: 380_000,
    power: 52,
    sellValue: 190_000,
    requiredLevel: 7,
    effectType: 'ATTACK',
    effectValue: 52,
    equipSlot: 'weapon',
    effectPreview: '+52 Serangan',
    description: '+52 Serangan penakluk raja iblis (Min. Lv 7)',
  },

  // Armors (5 purchasable)
  {
    id: 'arm_leather_vest',
    name: 'Rompi Kulit',
    type: 'armor',
    price: 30_000,
    power: 5,
    sellValue: 15_000,
    requiredLevel: 1,
    effectType: 'DEFENSE',
    effectValue: 5,
    equipSlot: 'armor',
    effectPreview: '+5 Pertahanan',
    description: '+5 Pertahanan ringan & lincah',
  },
  {
    id: 'arm_chainmail',
    name: 'Zirah Rantai',
    type: 'armor',
    price: 75_000,
    power: 13,
    sellValue: 37_500,
    requiredLevel: 2,
    effectType: 'DEFENSE',
    effectValue: 13,
    equipSlot: 'armor',
    effectPreview: '+13 Pertahanan',
    description: '+13 Pertahanan rantai besi (Min. Lv 2)',
  },
  {
    id: 'arm_shadow_mail',
    name: 'Zirah Bayangan',
    type: 'armor',
    price: 115_000,
    power: 19,
    sellValue: 57_500,
    requiredLevel: 3,
    effectType: 'DEFENSE',
    effectValue: 19,
    equipSlot: 'armor',
    effectPreview: '+19 Pertahanan',
    description: '+19 Pertahanan tenunan gelap fleksibel (Min. Lv 3)',
  },
  {
    id: 'arm_knight_plate',
    name: 'Zirah Ksatria',
    type: 'armor',
    price: 170_000,
    power: 26,
    sellValue: 85_000,
    requiredLevel: 4,
    effectType: 'DEFENSE',
    effectValue: 26,
    equipSlot: 'armor',
    effectPreview: '+26 Pertahanan',
    description: '+26 Pertahanan pelat baja penuh (Min. Lv 4)',
  },
  {
    id: 'arm_aether_cloak',
    name: 'Jubah Penjaga Aether',
    type: 'armor',
    price: 340_000,
    power: 45,
    sellValue: 170_000,
    requiredLevel: 7,
    effectType: 'DEFENSE',
    effectValue: 45,
    equipSlot: 'armor',
    effectPreview: '+45 Pertahanan',
    description: '+45 Pertahanan magis tingkat tinggi (Min. Lv 7)',
  },

  // Accessories (4 purchasable: luck, max HP, loot chance)
  {
    id: 'acc_lucky_clover_ring',
    name: 'Cincin Semanggi',
    type: 'accessory',
    price: 45_000,
    power: 6,
    sellValue: 22_500,
    requiredLevel: 1,
    effectType: 'ACC_LUCK',
    effectValue: 6,
    equipSlot: 'accessory',
    effectPreview: '+6% Keberuntungan (Peluang Menang)',
    description: 'Cincin keberuntungan +6% peluang menang di setiap misi',
  },
  {
    id: 'acc_vitality_amulet',
    name: 'Jimat Vitalitas',
    type: 'accessory',
    price: 90_000,
    power: 30,
    sellValue: 45_000,
    requiredLevel: 3,
    effectType: 'ACC_MAX_HP',
    effectValue: 30,
    equipSlot: 'accessory',
    effectPreview: '+30 Max HP',
    description: 'Amulet ruby +30 Max HP pahlawan (Min. Lv 3)',
  },
  {
    id: 'acc_treasure_compass',
    name: 'Liontin Pencari Harta',
    type: 'accessory',
    price: 150_000,
    power: 20,
    sellValue: 75_000,
    requiredLevel: 5,
    effectType: 'ACC_LOOT',
    effectValue: 20,
    equipSlot: 'accessory',
    effectPreview: '+20% Peluang Jarahan',
    description: 'Kompas kuno +20% peluang jarahan ekstra & langka (Min. Lv 5)',
  },
  {
    id: 'acc_eclipse_sigil',
    name: 'Cincin Bintang Gerhana',
    type: 'accessory',
    price: 260_000,
    power: 12,
    sellValue: 130_000,
    requiredLevel: 8,
    effectType: 'ACC_LUCK',
    effectValue: 12,
    equipSlot: 'accessory',
    effectPreview: '+12% Keberuntungan (Peluang Menang)',
    description: 'Cincin pusaka +12% peluang menang misi (Min. Lv 8)',
  },

  // Usable Potions
  {
    id: 'pot_healing',
    name: 'Ramuan Penyembuh',
    type: 'potion',
    price: 20_000,
    power: 45,
    sellValue: 10_000,
    requiredLevel: 1,
    effectType: 'HEAL_HP',
    effectValue: 45,
    equipSlot: null,
    effectPreview: 'Pulihkan +45 HP',
    description: 'Pulihkan +45 HP pahlawan seketika',
  },
  {
    id: 'pot_stamina',
    name: 'Ramuan Stamina',
    type: 'potion',
    price: 24_000,
    power: 35,
    sellValue: 12_000,
    requiredLevel: 1,
    effectType: 'RESTORE_ENERGY',
    effectValue: 35,
    equipSlot: null,
    effectPreview: 'Pulihkan +35 Energi',
    description: 'Segarkan tubuh dengan +35 Energi secara instan',
  },
  {
    id: 'pot_fury',
    name: 'Eliksir Fokus',
    type: 'potion',
    price: 35_000,
    power: 10,
    sellValue: 17_500,
    requiredLevel: 1,
    effectType: 'FOCUS_WIN',
    effectValue: 10,
    equipSlot: null,
    effectPreview: '+10% Peluang Menang (1 misi)',
    description: '+10% Peluang menang untuk 1 misi berikutnya',
  },
  {
    id: 'pot_greater_healing',
    name: 'Ramuan Pemulih Agung',
    type: 'potion',
    price: 38_000,
    power: 90,
    sellValue: 19_000,
    requiredLevel: 3,
    effectType: 'HEAL_HP',
    effectValue: 90,
    equipSlot: null,
    effectPreview: 'Pulihkan +90 HP',
    description: 'Pulihkan +90 HP pahlawan seketika (Min. Lv 3)',
  },

  // Usable Scrolls
  {
    id: 'scr_shield',
    name: 'Gulungan Perisai',
    type: 'scroll',
    price: 40_000,
    power: 1,
    sellValue: 20_000,
    requiredLevel: 1,
    effectType: 'SHIELD_SURVIVE',
    effectValue: 1,
    equipSlot: null,
    effectPreview: 'Tahan 1 kekalahan tanpa luka',
    description: 'Melindungi pahlawan agar selamat dari 1 kekalahan tanpa cedera',
  },
  {
    id: 'scr_treasure',
    name: 'Gulungan Pemburu Harta',
    type: 'scroll',
    price: 42_000,
    power: 50,
    sellValue: 21_000,
    requiredLevel: 1,
    effectType: 'TREASURE_LOOT',
    effectValue: 50,
    equipSlot: null,
    effectPreview: '+50% Jarahan misi berikutnya',
    description: '+50% peluang jarahan ekstra & langka pada misi berikutnya',
  },

  // Cheap Food (Real World shop -> usable for energy)
  {
    id: 'food_onigiri',
    name: 'Roti Panggang Hangat',
    type: 'food',
    price: 8_000,
    power: 15,
    sellValue: 4_000,
    requiredLevel: 1,
    effectType: 'FOOD_ENERGY',
    effectValue: 15,
    equipSlot: null,
    effectPreview: '+15 Energi',
    description: 'Bekal murah pengisi +15 Energi kapan saja',
  },
  {
    id: 'food_herbal_tea',
    name: 'Teh Herbal Segar',
    type: 'food',
    price: 10_000,
    power: 20,
    sellValue: 5_000,
    requiredLevel: 1,
    effectType: 'FOOD_ENERGY',
    effectValue: 20,
    equipSlot: null,
    effectPreview: '+20 Energi',
    description: 'Minuman hangat pemulih +20 Energi secara praktis',
  },
  {
    id: 'food_bento',
    name: 'Nasi Rames Komplit',
    type: 'food',
    price: 14_000,
    power: 28,
    sellValue: 7_000,
    requiredLevel: 1,
    effectType: 'FOOD_ENERGY',
    effectValue: 28,
    equipSlot: null,
    effectPreview: '+28 Energi & +10 HP',
    description: 'Makanan hemat +28 Energi dan +10 HP dari inventori',
  },

  // Gathering Materials (Found by exploring regions -> used in Workshop)
  {
    id: 'mat_forest_herb',
    name: 'Herba Hutan Kabut',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 9_000,
    effectPreview: 'Bahan Bengkel (Ramuan Penyembuh & Stamina)',
    description: 'Daun penyembuh liar dari Hutan Kabut untuk racikan ramuan',
  },
  {
    id: 'mat_beast_hide',
    name: 'Kulit Binatang Liar',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 11_000,
    effectPreview: 'Bahan Bengkel (Upgrade Zirah)',
    description: 'Kulit tebal serigala & beruang hutan untuk penguat zirah',
  },
  {
    id: 'mat_ancient_ore',
    name: 'Bijih Besi Kuno',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 16_000,
    effectPreview: 'Bahan Bengkel (Upgrade Senjata & Zirah)',
    description: 'Logam murni dari reruntuhan & pegunungan untuk menempa gear',
  },
  {
    id: 'mat_rune_shard',
    name: 'Serpihan Rune Sihir',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 18_000,
    effectPreview: 'Bahan Bengkel (Eliksir Fokus & Upgrade Gear)',
    description: 'Batu ukir bermuatan mana untuk ramuan fokus dan tempa lanjutan',
  },
  {
    id: 'mat_swamp_resin',
    name: 'Getah Rawa Bercahaya',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 20_000,
    effectPreview: 'Bahan Bengkel (Ramuan Stamina & Pemulih Agung)',
    description: 'Resin berenergi tinggi dari rawa berkabut',
  },
  {
    id: 'mat_frost_crystal',
    name: 'Kristal Embun Beku',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 26_000,
    effectPreview: 'Bahan Bengkel (Ramuan Pemulih Agung)',
    description: 'Kristal dingin pemurni energi dari Pegunungan Beku',
  },
  {
    id: 'mat_shadow_dust',
    name: 'Debu Kristal Bayangan',
    type: 'material',
    price: 0,
    power: 0,
    sellValue: 32_000,
    effectPreview: 'Bahan Bengkel (Tempa Gear +4/+5)',
    description: 'Partikel sihir pekat dari Kastil Bayangan',
  },

  // Common Loot (Fantasy drops -> sold in Real World)
  {
    id: 'loot_goblin_fang',
    name: 'Taring Goblin',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 22_000,
    description: 'Jarahan gua, dicari kolektor barang antik',
  },
  {
    id: 'loot_glowing_shroom',
    name: 'Jamur Bercahaya',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 28_000,
    description: 'Bahan alkimia langka bernilai tinggi',
  },
  {
    id: 'loot_wolf_pelt',
    name: 'Kulit Serigala Perak',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 32_000,
    description: 'Bulu tebal serigala lembah bernilai jual baik',
  },
  {
    id: 'loot_goblin_horn',
    name: 'Tanduk Komandan Goblin',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 38_000,
    description: 'Trofi pemimpin kamp goblin',
  },
  {
    id: 'loot_mana_shard',
    name: 'Kristal Mana Retak',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 50_000,
    description: 'Pecahan energi murni dari menara tua',
  },
  {
    id: 'loot_bronze_relic',
    name: 'Relik Perunggu',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 62_000,
    description: 'Artefak kerajaan kuno yang masih utuh',
  },
  {
    id: 'loot_ancient_tome',
    name: 'Kitab Kuno Katakomba',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 78_000,
    description: 'Manuskrip sihir langka dari ruang bawah tanah',
  },
  {
    id: 'loot_venom_gland',
    name: 'Kelenjar Bisa Rawa',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 82_000,
    description: 'Bahan penawar racun langka bagi tabib kota',
  },
  {
    id: 'loot_wyvern_scale',
    name: 'Sisik Wyvern',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 105_000,
    description: 'Sisik keras berkilau dari ngarai bayangan',
  },
  {
    id: 'loot_soul_stone',
    name: 'Batu Jiwa Murni',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 130_000,
    description: 'Permata berdenyut penuh sihir purba',
  },
  {
    id: 'loot_dragon_heart',
    name: 'Jantung Naga Purba',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 175_000,
    description: 'Relik panas membara dari benteng naga kuno',
  },
  {
    id: 'loot_obsidian_plate',
    name: 'Lempeng Obsidian',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 195_000,
    description: 'Pecahan tubuh golem kawah vulkanik',
  },
  {
    id: 'loot_shadow_crown',
    name: 'Mahkota Raja Bayangan',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 250_000,
    description: 'Trofi kemenangan bos jurang hitam',
  },
  {
    id: 'loot_titan_core',
    name: 'Inti Titan Purba',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 320_000,
    description: 'Jantung mekanis bercahaya dari Titan Golem',
  },
  {
    id: 'loot_emperor_scale',
    name: 'Sisik Kaisar Naga',
    type: 'loot',
    price: 0,
    power: 0,
    sellValue: 420_000,
    description: 'Sisik keemasan tak tertembus milik Kaisar Naga',
  },

  // Rare Loot Drops (5-10%, can be sold high OR equipped!)
  {
    id: 'loot_rare_goblin_charm',
    name: 'Jimat Goblin Emas',
    type: 'loot',
    price: 0,
    power: 15,
    sellValue: 95_000,
    requiredLevel: 1,
    effectType: 'ACC_LOOT',
    effectValue: 15,
    equipSlot: 'accessory',
    effectPreview: '+15% Peluang Jarahan (atau jual Rp 95rb)',
    description: 'Jarahan langka! Bisa dipakai sebagai aksesori (+15% jarahan) atau dijual mahal',
  },
  {
    id: 'loot_rare_undead_ring',
    name: 'Cincin Raja Terkutuk',
    type: 'loot',
    price: 0,
    power: 9,
    sellValue: 135_000,
    requiredLevel: 3,
    effectType: 'ACC_LUCK',
    effectValue: 9,
    equipSlot: 'accessory',
    effectPreview: '+9% Keberuntungan (atau jual Rp 135rb)',
    description: 'Jarahan langka! Bisa dipakai (+9% peluang menang, Min. Lv 3) atau dijual mahal',
  },
  {
    id: 'loot_rare_golem_core',
    name: 'Inti Kristal Golem',
    type: 'loot',
    price: 0,
    power: 40,
    sellValue: 160_000,
    requiredLevel: 4,
    effectType: 'ACC_MAX_HP',
    effectValue: 40,
    equipSlot: 'accessory',
    effectPreview: '+40 Max HP (atau jual Rp 160rb)',
    description: 'Jarahan langka! Bisa dipakai (+40 Max HP, Min. Lv 4) atau dijual mahal',
  },
  {
    id: 'loot_rare_dragon_fang_blade',
    name: 'Pedang Taring Naga',
    type: 'loot',
    price: 0,
    power: 38,
    sellValue: 220_000,
    requiredLevel: 5,
    effectType: 'ATTACK',
    effectValue: 38,
    equipSlot: 'weapon',
    effectPreview: '+38 Serangan (atau jual Rp 220rb)',
    description: 'Jarahan langka! Bisa dipakai (+38 ATK, Min. Lv 5) atau dijual sangat mahal',
  },
];

function inferDefaultRarity(item: Item): ItemRarity {
  if (item.rarity) return item.rarity;
  if (item.id.startsWith('loot_rare_')) return 'RARE';
  if (item.id === 'wpn_eclipse_blade' || item.id === 'wpn_astral_sword' || item.id === 'arm_aether_cloak' || item.id === 'acc_eclipse_sigil' || item.id === 'loot_emperor_scale' || item.id === 'loot_titan_core') return 'EPIC';
  if ((item.requiredLevel ?? 1) >= 4 || item.sellValue >= 130_000 || item.type === 'scroll') return 'RARE';
  if ((item.requiredLevel ?? 1) >= 2 || item.sellValue >= 38_000 || item.type === 'accessory') return 'UNCOMMON';
  return 'COMMON';
}

export const ITEMS: Item[] = [...BASE_ITEMS, ...NEW_ITEMS].map((item) => ({
  ...item,
  rarity: inferDefaultRarity(item),
}));

export const ITEM_MAP: Record<string, Item> = Object.fromEntries(ITEMS.map((item) => [item.id, item]));

export const JOBS: JobDefinition[] = [
  {
    id: 'job_parttime',
    name: 'Kerja Paruh Waktu',
    subtitle: 'Jaga kedai kopi sore hari',
    energyCost: 20,
    pay: 35_000,
    unlockDay: 1,
  },
  {
    id: 'job_freelance',
    name: 'Proyek Freelance',
    subtitle: 'Desain & olah data klien',
    energyCost: 35,
    pay: 70_000,
    unlockDay: 1,
  },
  {
    id: 'job_overtime',
    name: 'Lembur Kantor',
    subtitle: 'Selesaikan target proyek malam',
    energyCost: 50,
    pay: 115_000,
    unlockDay: 1,
  },
  {
    id: 'job_courier',
    name: 'Kurir Ekspres',
    subtitle: 'Antar paket cepat keliling kota',
    energyCost: 55,
    pay: 145_000,
    unlockDay: 5,
  },
  {
    id: 'job_tutor',
    name: 'Mentor & Tutor Privat',
    subtitle: 'Bimbing siswa persiapan ujian',
    energyCost: 65,
    pay: 210_000,
    unlockDay: 10,
  },
  ...NEW_JOBS,
  ...EXPANDED_JOBS,
];

export const RECOVERY_ACTIONS: RecoveryActionDefinition[] = [
  {
    id: 'EAT',
    name: 'Makan Hangat',
    subtitle: 'Nasi goreng & teh hangat',
    moneyCost: 15_000,
    energyRestore: 30,
    hpRestore: 15,
    kind: 'FOOD',
  },
  {
    id: 'REST',
    name: 'Istirahat',
    subtitle: 'Rebahan sejenak pulihkan tenaga & luka',
    moneyCost: 0,
    energyRestore: 25,
    hpRestore: 45,
    kind: 'REST',
  },
  ...EXPANDED_RECOVERY_ACTIONS,
];

export const SKILLS: SkillDefinition[] = [
  {
    id: 'fitness',
    name: 'Kebugaran',
    subtitle: 'Olahraga rutin memperkuat fisik pahlawan',
    benefitLabel: '+8 Max HP per level di atas Lv 1',
    perksLabel: 'Lv 5: +15 HP · Lv 10: +30 HP · Lv 15: +50 HP & +5 DEF',
    maxLevel: GameConfig.MAX_SKILL_LEVEL,
  },
  {
    id: 'cooking',
    name: 'Memasak',
    subtitle: 'Bekal masakan memberi buff tempur lebih kuat',
    benefitLabel: 'Buff misi +5% s/d +15% menang atau +HP serap luka',
    perksLabel: 'Lv 5: Buff bertahan 2 misi · Lv 10: +3% Menang · Lv 15: +20 Serap Luka',
    maxLevel: GameConfig.MAX_SKILL_LEVEL,
  },
  {
    id: 'crafting',
    name: 'Kerajinan',
    subtitle: 'Meracik ramuan & menempa gear +1 s/d +5',
    benefitLabel: 'Bonus tempa lebih tinggi & bonus hasil racikan',
    perksLabel: 'Lv 5: +1 Bonus Ramuan · Lv 10: -15% Biaya Bengkel · Lv 15: +4 Power Tempa',
    maxLevel: GameConfig.MAX_SKILL_LEVEL,
  },
  {
    id: 'negotiation',
    name: 'Negosiasi',
    subtitle: 'Tawar-menawar cerdas di jual beli online & bank',
    benefitLabel: '+4% harga jual jarahan per level di atas Lv 1',
    perksLabel: 'Lv 5: -10% Harga Pasar · Lv 10: +50% Batas Bunga Bank · Lv 15: +10% Harga Jual',
    maxLevel: GameConfig.MAX_SKILL_LEVEL,
  },
];

export const REAL_ACTIVITIES: RealActivityDefinition[] = [
  {
    id: 'act_jogging',
    category: 'FITNESS',
    skillId: 'fitness',
    name: 'Jogging Taman Kota',
    subtitle: 'Lari pagi ringan untuk kebugaran jangka panjang',
    supportsText: 'Mendukung Fantasi: +Max HP Pahlawan & +Kebugaran',
    benefitPreview: '+12 XP Kebugaran · Gratis',
    energyCost: 15,
    moneyCost: 0,
    skillXpReward: 12,
  },
  {
    id: 'act_gym',
    category: 'FITNESS',
    skillId: 'fitness',
    name: 'Latihan Beban di Gym',
    subtitle: 'Sesi angkat beban intensif bersama pelatih',
    supportsText: 'Mendukung Fantasi: +Max HP Pahlawan & +6 HP pulih',
    benefitPreview: '+22 XP Kebugaran · +6 HP',
    energyCost: 22,
    moneyCost: 12_000,
    skillXpReward: 22,
  },
  {
    id: 'act_cook_focus',
    category: 'COOKING',
    skillId: 'cooking',
    name: 'Masak Bekal Fokus',
    subtitle: 'Hidangan berenergi untuk mempertajam insting tempur',
    supportsText: 'Mendukung Fantasi: +5%–15% Peluang Menang (1 misi)',
    benefitPreview: 'Buff Menang 1 Misi · +16 XP Memasak',
    energyCost: 12,
    moneyCost: 12_000,
    skillXpReward: 16,
  },
  {
    id: 'act_cook_hearty',
    category: 'COOKING',
    skillId: 'cooking',
    name: 'Masak Sup Vitalitas',
    subtitle: 'Kaldu bergizi tinggi peredam luka pertarungan',
    supportsText: 'Mendukung Fantasi: Serap 15–42 luka di misi berikutnya',
    benefitPreview: 'Buff Perisai HP 1 Misi · +16 XP Memasak',
    energyCost: 12,
    moneyCost: 15_000,
    skillXpReward: 16,
  },
  {
    id: 'act_study_library',
    category: 'LIBRARY',
    skillId: 'negotiation',
    name: 'Belajar di Perpustakaan',
    subtitle: 'Pelajari taktik monster & catatan perdagangan kuno',
    supportsText: 'Mendukung Fantasi: +35% Bonus XP (1 misi) & +Negosiasi',
    benefitPreview: '+35% XP Misi Berikutnya · +14 XP Negosiasi',
    energyCost: 15,
    moneyCost: 5_000,
    skillXpReward: 14,
  },
];

export const WORKSHOP_RECIPES: WorkshopRecipeDefinition[] = [
  {
    id: 'craft_pot_healing',
    name: 'Racik Ramuan Penyembuh',
    subtitle: 'Olah Herba Hutan Kabut menjadi ramuan pemulih +45 HP',
    resultItemId: 'pot_healing',
    resultQty: 1,
    energyCost: 10,
    moneyCost: 6_000,
    ingredients: [{ itemId: 'mat_forest_herb', quantity: 2 }],
    minCraftingLevel: 1,
    skillXpReward: 15,
  },
  {
    id: 'craft_pot_stamina',
    name: 'Racik Ramuan Stamina',
    subtitle: 'Suling herba & getah rawa menjadi pengisi +35 Energi',
    resultItemId: 'pot_stamina',
    resultQty: 1,
    energyCost: 12,
    moneyCost: 8_000,
    ingredients: [
      { itemId: 'mat_forest_herb', quantity: 1 },
      { itemId: 'mat_swamp_resin', quantity: 1 },
    ],
    minCraftingLevel: 2,
    skillXpReward: 18,
  },
  {
    id: 'craft_pot_fury',
    name: 'Racik Eliksir Fokus',
    subtitle: 'Ekstrak Serpihan Rune untuk +10% peluang menang misi',
    resultItemId: 'pot_fury',
    resultQty: 1,
    energyCost: 14,
    moneyCost: 12_000,
    ingredients: [
      { itemId: 'mat_rune_shard', quantity: 1 },
      { itemId: 'mat_forest_herb', quantity: 1 },
    ],
    minCraftingLevel: 2,
    skillXpReward: 20,
  },
  {
    id: 'craft_pot_greater_healing',
    name: 'Racik Pemulih Agung',
    subtitle: 'Ramuan tingkat lanjut pemulih +90 HP dari kristal beku',
    resultItemId: 'pot_greater_healing',
    resultQty: 1,
    energyCost: 15,
    moneyCost: 14_000,
    ingredients: [
      { itemId: 'mat_frost_crystal', quantity: 1 },
      { itemId: 'mat_swamp_resin', quantity: 1 },
    ],
    minCraftingLevel: 3,
    skillXpReward: 25,
  },
];

export const REGIONS: RegionDefinition[] = createScaledRegions([
  {
    id: 'reg_foggy_forest',
    name: 'Hutan Kabut',
    subtitle: 'Hutan rimbun gerbang awal tempat goblin & serigala berkeliaran',
    unlockLevel: 1,
    exploreEnergyCost: 10,
    enemyTypes: ['GOBLIN', 'BEAST'],
    materialIds: ['mat_forest_herb', 'mat_beast_hide'],
    questIds: ['quest_easy', 'quest_beast_meadow', 'quest_goblin_camp', 'q_chain1_step1', 'q_daily_forest', 'q_hidden_forest_hollow'],
    locations: EXISTING_REGION_LOCATIONS.reg_foggy_forest,
    bossName: 'Raja Goblin Kabut',
    bossEnemyType: 'GOBLIN',
    bossDifficulty: 30,
    bossXpReward: 120,
    bossLootId: 'loot_goblin_horn',
    exploreBonusMoney: 40_000,
    exploreBonusItemId: 'pot_healing',
  },
  {
    id: 'reg_old_ruins',
    name: 'Reruntuhan Tua',
    subtitle: 'Menara & katakomba kuno yang dijaga golem serta ksatria mayat hidup',
    unlockLevel: 3,
    exploreEnergyCost: 14,
    enemyTypes: ['GOLEM', 'UNDEAD'],
    materialIds: ['mat_ancient_ore', 'mat_rune_shard'],
    questIds: ['quest_normal', 'quest_crypt', 'q_chain1_step2', 'q_daily_ruins'],
    locations: EXISTING_REGION_LOCATIONS.reg_old_ruins,
    bossName: 'Penjaga Kuil Runtuh',
    bossEnemyType: 'UNDEAD',
    bossDifficulty: 42,
    bossXpReward: 185,
    bossLootId: 'loot_ancient_tome',
    exploreBonusMoney: 65_000,
    exploreBonusItemId: 'pot_fury',
  },
  {
    id: 'reg_misty_swamp',
    name: 'Rawa Berkabut',
    subtitle: 'Lembah beracun penghasil getah energi dan sarang monster buas',
    unlockLevel: 5,
    exploreEnergyCost: 16,
    enemyTypes: ['BEAST', 'UNDEAD'],
    materialIds: ['mat_swamp_resin', 'mat_forest_herb'],
    questIds: ['quest_swamp_beasts', 'quest_hard', 'quest_undead_fort', 'quest_boss', 'q_chain1_step3'],
    locations: EXISTING_REGION_LOCATIONS.reg_misty_swamp,
    bossName: 'Hydra Rawa Beracun',
    bossEnemyType: 'BEAST',
    bossDifficulty: 54,
    bossXpReward: 260,
    bossLootId: 'loot_venom_gland',
    exploreBonusMoney: 95_000,
    exploreBonusItemId: 'scr_treasure',
  },
  {
    id: 'reg_frost_mountain',
    name: 'Pegunungan Beku',
    subtitle: 'Puncak salju tempat bijih kuno & kristal dingin terbentuk',
    unlockLevel: 8,
    exploreEnergyCost: 20,
    enemyTypes: ['GOLEM', 'DRAGON'],
    materialIds: ['mat_frost_crystal', 'mat_ancient_ore'],
    questIds: ['quest_citadel', 'quest_obsidian_golems', 'quest_boss_colossus'],
    locations: EXISTING_REGION_LOCATIONS.reg_frost_mountain,
    bossName: 'Titan Es Purba',
    bossEnemyType: 'GOLEM',
    bossDifficulty: 68,
    bossXpReward: 360,
    bossLootId: 'loot_obsidian_plate',
    exploreBonusMoney: 140_000,
    exploreBonusItemId: 'scr_shield',
  },
  {
    id: 'reg_shadow_castle',
    name: 'Kastil Bayangan',
    subtitle: 'Benteng akhir tempat naga bayangan & debu sihir gelap berkumpul',
    unlockLevel: 11,
    exploreEnergyCost: 24,
    enemyTypes: ['DRAGON', 'UNDEAD'],
    materialIds: ['mat_shadow_dust', 'mat_rune_shard'],
    questIds: ['quest_abyssal_wyrm', 'quest_boss_emperor'],
    locations: EXISTING_REGION_LOCATIONS.reg_shadow_castle,
    bossName: 'Adipati Naga Bayangan',
    bossEnemyType: 'DRAGON',
    bossDifficulty: 84,
    bossXpReward: 500,
    bossLootId: 'loot_dragon_heart',
    exploreBonusMoney: 220_000,
    exploreBonusItemId: 'pot_greater_healing',
  },
  ...NEW_REGIONS,
]);

export const REGION_MAP: Record<string, RegionDefinition> = Object.fromEntries(
  REGIONS.map((region) => [region.id, region])
);

export const BESTIARY_MILESTONES: Array<{
  id: string;
  enemyType: EnemyType;
  label: string;
  targetKills: number;
  bonusText: string;
  attackBonus: number;
  defenseBonus: number;
  maxHpBonus: number;
  winPctBonus: number;
}> = [
  {
    id: 'best_goblin_5',
    enemyType: 'GOBLIN',
    label: 'Pemburu Goblin',
    targetKills: 5,
    bonusText: '+2 Serangan permanen',
    attackBonus: 2,
    defenseBonus: 0,
    maxHpBonus: 0,
    winPctBonus: 0,
  },
  {
    id: 'best_beast_5',
    enemyType: 'BEAST',
    label: 'Penjinak Rimba',
    targetKills: 5,
    bonusText: '+10 Max HP permanen',
    attackBonus: 0,
    defenseBonus: 0,
    maxHpBonus: 10,
    winPctBonus: 0,
  },
  {
    id: 'best_undead_5',
    enemyType: 'UNDEAD',
    label: 'Penjaga Makam Suci',
    targetKills: 5,
    bonusText: '+2% Peluang Menang permanen',
    attackBonus: 0,
    defenseBonus: 0,
    maxHpBonus: 0,
    winPctBonus: 2,
  },
  {
    id: 'best_golem_5',
    enemyType: 'GOLEM',
    label: 'Penghancur Batu',
    targetKills: 5,
    bonusText: '+3 Pertahanan permanen',
    attackBonus: 0,
    defenseBonus: 3,
    maxHpBonus: 0,
    winPctBonus: 0,
  },
  {
    id: 'best_dragon_5',
    enemyType: 'DRAGON',
    label: 'Pembasmi Naga',
    targetKills: 5,
    bonusText: '+4 Serangan & +3% Menang permanen',
    attackBonus: 4,
    defenseBonus: 0,
    maxHpBonus: 0,
    winPctBonus: 3,
  },
];

export const ENEMY_LABELS: Record<EnemyType, string> = {
  GOBLIN: 'Goblin',
  BEAST: 'Binatang Buas',
  UNDEAD: 'Mayat Hidup',
  GOLEM: 'Golem',
  DRAGON: 'Naga',
};

export const ENEMY_FLAVOR_TEXT: Record<EnemyType, { win: string; lose: string }> = {
  GOBLIN: {
    win: 'Gerombolan goblin kocar-kacir meninggalkan belati karatan mereka di balik semak!',
    lose: 'Goblin licik menyergap dari dua arah dengan teriakan riuh hingga kamu terpaksa mundur.',
  },
  BEAST: {
    win: 'Auman buas mereda setelah serangan pamungkasmu membuat kawanan pemburu itu kabur ke hutan.',
    lose: 'Cakaran cepat dan taring tajam binatang buas menguras tenagamu sebelum sempat membalas.',
  },
  UNDEAD: {
    win: 'Kabut biru dingin memudar saat tulang-belulang ksatria terkutuk runtuh menjadi debu.',
    lose: 'Aura dingin makam kuno memperlambat gerakmu di hadapan pasukan mayat hidup.',
  },
  GOLEM: {
    win: 'Rune penyangga tubuh batu raksasa retak dan berhenti berdenyut dengan dentuman keras!',
    lose: 'Hantaman lengan batu sekeras baja membuat perisaimu bergetar hebat.',
  },
  DRAGON: {
    win: 'Sayap raksasa mengempas udara terakhir kali sebelum sang penguasa langit tumbang!',
    lose: 'Semburan api bayangan menyapu medan laga dan memaksamu menyelamatkan diri.',
  },
};

export const QUESTS: QuestDefinition[] = [
  // Tier 1: EASY (3 quests)
  {
    id: 'quest_easy',
    regionId: 'reg_foggy_forest',
    difficulty: 'EASY',
    enemyType: 'GOBLIN',
    name: 'Patroli Hutan Kabut',
    subtitle: 'Mudah · Hadapi gerombolan goblin pengintai di batas desa',
    enemies: 'Gerombolan Goblin',
    energyCost: 15,
    baseDifficulty: 20,
    recommendedLevel: 1,
    xpReward: 25,
    unlockLevel: 1,
    minWinDamage: 5,
    maxWinDamage: 12,
    minLossDamage: 25,
    maxLossDamage: 35,
    lootPool: ['loot_goblin_fang', 'loot_glowing_shroom'],
    rareDropId: 'loot_rare_goblin_charm',
    rareDropChance: 0.07,
  },
  {
    id: 'quest_beast_meadow',
    regionId: 'reg_foggy_forest',
    difficulty: 'EASY',
    enemyType: 'BEAST',
    name: 'Perburuan Serigala Lembah',
    subtitle: 'Mudah · Kawanan serigala perak meresahkan jalur dagang',
    enemies: 'Serigala Lembah',
    energyCost: 18,
    baseDifficulty: 23,
    recommendedLevel: 2,
    xpReward: 35,
    unlockLevel: 1,
    minWinDamage: 6,
    maxWinDamage: 14,
    minLossDamage: 26,
    maxLossDamage: 38,
    lootPool: ['loot_wolf_pelt', 'loot_glowing_shroom'],
    rareDropId: 'loot_rare_goblin_charm',
    rareDropChance: 0.07,
  },
  {
    id: 'quest_goblin_camp',
    regionId: 'reg_foggy_forest',
    difficulty: 'EASY',
    enemyType: 'GOBLIN',
    name: 'Perkemahan Perampok Goblin',
    subtitle: 'Mudah · Serbu tenda komandan goblin penjarah karavan',
    enemies: 'Komandan Goblin & Pengawal',
    energyCost: 20,
    baseDifficulty: 26,
    recommendedLevel: 2,
    xpReward: 42,
    unlockLevel: 2,
    minWinDamage: 8,
    maxWinDamage: 16,
    minLossDamage: 28,
    maxLossDamage: 40,
    lootPool: ['loot_goblin_fang', 'loot_goblin_horn'],
    rareDropId: 'loot_rare_goblin_charm',
    rareDropChance: 0.08,
  },

  // Tier 2: NORMAL (3 quests)
  {
    id: 'quest_normal',
    regionId: 'reg_old_ruins',
    difficulty: 'NORMAL',
    enemyType: 'GOLEM',
    name: 'Reruntuhan Menara Tua',
    subtitle: 'Normal · Penjaga golem batu & roh penunggu menara',
    enemies: 'Golem Penjaga & Roh Penunggu',
    energyCost: 25,
    baseDifficulty: 32,
    recommendedLevel: 3,
    xpReward: 55,
    unlockLevel: 1,
    minWinDamage: 10,
    maxWinDamage: 20,
    minLossDamage: 35,
    maxLossDamage: 50,
    lootPool: ['loot_mana_shard', 'loot_bronze_relic'],
    rareDropId: 'loot_rare_golem_core',
    rareDropChance: 0.07,
  },
  {
    id: 'quest_crypt',
    regionId: 'reg_old_ruins',
    difficulty: 'NORMAL',
    enemyType: 'UNDEAD',
    name: 'Katakomba Abadi',
    subtitle: 'Normal · Ksatria kerangka penjaga ruang bawah tanah',
    enemies: 'Ksatria Kerangka & Liche',
    energyCost: 30,
    baseDifficulty: 36,
    recommendedLevel: 3,
    xpReward: 85,
    unlockLevel: 3,
    minWinDamage: 12,
    maxWinDamage: 24,
    minLossDamage: 40,
    maxLossDamage: 55,
    lootPool: ['loot_mana_shard', 'loot_ancient_tome'],
    rareDropId: 'loot_rare_undead_ring',
    rareDropChance: 0.08,
  },
  {
    id: 'quest_swamp_beasts',
    regionId: 'reg_misty_swamp',
    difficulty: 'NORMAL',
    enemyType: 'BEAST',
    name: 'Rawa Miasma & Ular Raksasa',
    subtitle: 'Normal · Telusuri kabut beracun sarang ular purba',
    enemies: 'Basilisk Rawa',
    energyCost: 30,
    baseDifficulty: 38,
    recommendedLevel: 4,
    xpReward: 95,
    unlockLevel: 4,
    minWinDamage: 14,
    maxWinDamage: 25,
    minLossDamage: 42,
    maxLossDamage: 58,
    lootPool: ['loot_wolf_pelt', 'loot_venom_gland'],
    rareDropId: 'loot_rare_undead_ring',
    rareDropChance: 0.08,
  },

  // Tier 3: HARD (3 quests)
  {
    id: 'quest_hard',
    regionId: 'reg_misty_swamp',
    difficulty: 'HARD',
    enemyType: 'DRAGON',
    name: 'Ngarai Naga Bayangan',
    subtitle: 'Sulit · Wyvern buas penjaga jurang berangin',
    enemies: 'Wyvern Bayangan',
    energyCost: 35,
    baseDifficulty: 40,
    recommendedLevel: 5,
    xpReward: 110,
    unlockLevel: 1,
    minWinDamage: 16,
    maxWinDamage: 28,
    minLossDamage: 45,
    maxLossDamage: 65,
    lootPool: ['loot_wyvern_scale', 'loot_soul_stone'],
    rareDropId: 'loot_rare_dragon_fang_blade',
    rareDropChance: 0.06,
  },
  {
    id: 'quest_undead_fort',
    regionId: 'reg_misty_swamp',
    difficulty: 'HARD',
    enemyType: 'UNDEAD',
    name: 'Benteng Ksatria Mati',
    subtitle: 'Sulit · Rebut kembali gerbang utara dari panglima arwah',
    enemies: 'Panglima Arwah & Pengawal',
    energyCost: 38,
    baseDifficulty: 48,
    recommendedLevel: 6,
    xpReward: 145,
    unlockLevel: 5,
    minWinDamage: 17,
    maxWinDamage: 30,
    minLossDamage: 48,
    maxLossDamage: 68,
    lootPool: ['loot_ancient_tome', 'loot_soul_stone'],
    rareDropId: 'loot_rare_undead_ring',
    rareDropChance: 0.09,
  },
  {
    id: 'quest_citadel',
    regionId: 'reg_frost_mountain',
    difficulty: 'HARD',
    enemyType: 'DRAGON',
    name: 'Benteng Naga Kuno',
    subtitle: 'Sulit · Naga kuno & penjaga astral di puncak kabut',
    enemies: 'Naga Kuno & Penjaga Astral',
    energyCost: 45,
    baseDifficulty: 54,
    recommendedLevel: 7,
    xpReward: 170,
    unlockLevel: 7,
    minWinDamage: 18,
    maxWinDamage: 32,
    minLossDamage: 50,
    maxLossDamage: 72,
    lootPool: ['loot_soul_stone', 'loot_dragon_heart'],
    rareDropId: 'loot_rare_dragon_fang_blade',
    rareDropChance: 0.08,
  },

  // Tier 4: ELITE (2 quests)
  {
    id: 'quest_obsidian_golems',
    regionId: 'reg_frost_mountain',
    difficulty: 'ELITE',
    enemyType: 'GOLEM',
    name: 'Kawah Golem Obsidian',
    subtitle: 'Elit · Penjaga kawah magma dengan perisai kristal purba',
    enemies: 'Golem Obsidian Agung',
    energyCost: 48,
    baseDifficulty: 64,
    recommendedLevel: 8,
    xpReward: 230,
    unlockLevel: 8,
    minWinDamage: 20,
    maxWinDamage: 34,
    minLossDamage: 54,
    maxLossDamage: 76,
    lootPool: ['loot_obsidian_plate', 'loot_mana_shard'],
    rareDropId: 'loot_rare_golem_core',
    rareDropChance: 0.10,
  },
  {
    id: 'quest_abyssal_wyrm',
    regionId: 'reg_shadow_castle',
    difficulty: 'ELITE',
    enemyType: 'DRAGON',
    name: 'Sarang Wyrm Purba',
    subtitle: 'Elit · Tantang naga purba penimbun harta karun kuno',
    enemies: 'Wyrm Purba Jurang',
    energyCost: 52,
    baseDifficulty: 78,
    recommendedLevel: 11,
    xpReward: 310,
    unlockLevel: 11,
    minWinDamage: 22,
    maxWinDamage: 38,
    minLossDamage: 58,
    maxLossDamage: 84,
    lootPool: ['loot_dragon_heart', 'loot_wyvern_scale'],
    rareDropId: 'loot_rare_dragon_fang_blade',
    rareDropChance: 0.10,
  },

  // Tier 5: BOSS (3 different bosses, unlocking every 5 hero levels: 5, 10, 15)
  {
    id: 'quest_boss',
    regionId: 'reg_misty_swamp',
    difficulty: 'BOSS',
    enemyType: 'UNDEAD',
    name: 'Takhta Raja Bayangan',
    subtitle: 'Bos Lv 5 · Penguasa pertama alam bayangan',
    enemies: 'Raja Bayangan',
    energyCost: 40,
    baseDifficulty: GameConfig.BOSS_BASE_DIFFICULTY,
    recommendedLevel: 5,
    xpReward: 200,
    unlockLevel: 5,
    bossTier: 1,
    minWinDamage: 22,
    maxWinDamage: 36,
    minLossDamage: 55,
    maxLossDamage: 80,
    lootPool: ['loot_shadow_crown', 'loot_soul_stone'],
    rareDropId: 'loot_rare_undead_ring',
    rareDropChance: 0.10,
  },
  {
    id: 'quest_boss_colossus',
    regionId: 'reg_frost_mountain',
    difficulty: 'BOSS',
    enemyType: 'GOLEM',
    name: 'Kubah Titan Golem',
    subtitle: 'Bos Lv 10 · Raksasa penjaga gerbang inti bumi',
    enemies: 'Titan Golem Purba',
    energyCost: 50,
    baseDifficulty: GameConfig.BOSS_BASE_DIFFICULTY,
    recommendedLevel: 10,
    xpReward: 380,
    unlockLevel: 10,
    bossTier: 2,
    minWinDamage: 26,
    maxWinDamage: 42,
    minLossDamage: 62,
    maxLossDamage: 90,
    lootPool: ['loot_titan_core', 'loot_obsidian_plate'],
    rareDropId: 'loot_rare_golem_core',
    rareDropChance: 0.10,
  },
  {
    id: 'quest_boss_emperor',
    regionId: 'reg_shadow_castle',
    difficulty: 'BOSS',
    enemyType: 'DRAGON',
    name: 'Puncak Kaisar Naga',
    subtitle: 'Bos Lv 15 · Ujian tertinggi di puncak dunia sihir',
    enemies: 'Kaisar Naga Astral',
    energyCost: 60,
    baseDifficulty: GameConfig.BOSS_BASE_DIFFICULTY,
    recommendedLevel: 15,
    xpReward: 550,
    unlockLevel: 15,
    bossTier: 3,
    minWinDamage: 30,
    maxWinDamage: 48,
    minLossDamage: 70,
    maxLossDamage: 100,
    lootPool: ['loot_emperor_scale', 'loot_dragon_heart'],
    rareDropId: 'loot_rare_dragon_fang_blade',
    rareDropChance: 0.10,
  },
  ...NEW_QUESTS,
];

export const RANDOM_EVENTS: RandomEventDefinition[] = [
  // 8 Real World Events
  {
    id: 'rw_motorbike',
    world: 'REAL',
    title: 'Motor Mogok di Persimpangan',
    text: 'Sepeda motormu tiba-tiba batuk dan mati di tengah jalan berangkat kerja.',
    choices: [
      {
        id: 'pay_mechanic',
        label: 'Masuk Bengkel Kilat',
        tradeoffHint: 'Bayar Rp 25.000 · Hemat tenaga',
        minMoneyCost: 25_000,
        successText: 'Montir sigap memperbaiki busi motormu. Perjalanan lancar (-Rp 25.000).',
        successEffect: { money: -25_000 },
      },
      {
        id: 'push_self',
        label: 'Dorong & Perbaiki Sendiri',
        tradeoffHint: 'Gratis · -20 Energi',
        successText: 'Motormu kembali menyala setelah didorong cukup jauh, namun badan pegal (-20 Energi).',
        successEffect: { energy: -20 },
      },
    ],
  },
  {
    id: 'rw_neighbor',
    world: 'REAL',
    title: 'Tetangga Minta Tolong',
    text: 'Pak Budi sebelah rumah kewalahan mengangkat lemari kayu ke lantai atas.',
    choices: [
      {
        id: 'help_neighbor',
        label: 'Bantu Angkat Barang',
        tradeoffHint: '-15 Energi · Dapat +Rp 30.000',
        successText: 'Pak Budi berterima kasih dan memberimu uang lelah serta kue (+Rp 30.000, -15 Energi).',
        successEffect: { energy: -15, money: 30_000 },
      },
      {
        id: 'decline_politely',
        label: 'Maafkan, Lagi Sibuk',
        tradeoffHint: 'Aman · +5 Energi istirahat',
        successText: 'Kamu beristirahat di rumah agar siap bekerja penuh hari ini (+5 Energi).',
        successEffect: { energy: 5 },
      },
    ],
  },
  {
    id: 'rw_flash_sale',
    world: 'REAL',
    title: 'Flash Sale Toko Sebelah',
    text: 'Toko perlengkapan mengadakan obral kilat persediaan kesehatan pagi ini!',
    choices: [
      {
        id: 'buy_bundle',
        label: 'Borong Paket Promo',
        tradeoffHint: 'Bayar Rp 22.000 · +1 Ramuan & +5 Energi',
        minMoneyCost: 22_000,
        successText: 'Berhasil membeli 1 Ramuan Penyembuh diskon plus kopi hangat (+1 Ramuan, +5 Energi, -Rp 22.000).',
        successEffect: { money: -22_000, itemId: 'pot_healing', itemQty: 1, energy: 5 },
      },
      {
        id: 'skip_sale',
        label: 'Tahan Diri & Hemat',
        tradeoffHint: 'Dompet aman · +Rp 5.000 sisa kembalian',
        successText: 'Kamu memilih berhemat dan menemukan uang receh di laci (+Rp 5.000).',
        successEffect: { money: 5_000 },
      },
    ],
  },
  {
    id: 'rw_surprise_bonus',
    world: 'REAL',
    title: 'Peluang Bonus Kejutan',
    text: 'Atasan menawarkan tugas kilat berhadiah bonus besar, tapi butuh fokus ekstra.',
    choices: [
      {
        id: 'risk_bonus',
        label: 'Ambil Target Berisiko',
        tradeoffHint: '-15 Energi · Peluang 70% dapat +Rp 60.000',
        chance: 0.7,
        successText: 'Target tercapai sempurna! Bonus besar langsung cair (+Rp 60.000, -15 Energi).',
        successEffect: { energy: -15, money: 60_000 },
        failureText: 'Deadline meleset tipis, hanya dapat uang transport kecil (+Rp 10.000, -15 Energi).',
        failureEffect: { energy: -15, money: 10_000 },
      },
      {
        id: 'safe_bonus',
        label: 'Pilih Apresiasi Standar',
        tradeoffHint: 'Pasti aman · +Rp 20.000',
        successText: 'Kamu menerima bonus standar tanpa kelelahan (+Rp 20.000).',
        successEffect: { money: 20_000 },
      },
    ],
  },
  {
    id: 'rw_bad_weather',
    world: 'REAL',
    title: 'Hujan Badai Pagi Hari',
    text: 'Awan gelap menumpahkan hujan deras tepat saat kamu hendak beraktivitas.',
    choices: [
      {
        id: 'order_ride',
        label: 'Pesan Transportasi Online',
        tradeoffHint: 'Bayar Rp 18.000 · Tetap bugar (+5 Energi)',
        minMoneyCost: 18_000,
        successText: 'Tiba dengan kering dan nyaman berkat jaket dan mobil hangat (-Rp 18.000, +5 Energi).',
        successEffect: { money: -18_000, energy: 5 },
      },
      {
        id: 'brave_rain',
        label: 'Terobos Hujan Sendiri',
        tradeoffHint: 'Gratis · -15 Energi & -8 HP',
        successText: 'Basah kuyup diterjang angin dingin dan sedikit masuk angin (-15 Energi, -8 HP).',
        successEffect: { energy: -15, hp: -8 },
      },
    ],
  },
  {
    id: 'rw_old_friend',
    world: 'REAL',
    title: 'Teman Lama Mengajak Proyek',
    text: 'Rekan kuliah lamamu menghubungi dan mengajak bertemu membahas peluang usaha.',
    choices: [
      {
        id: 'treat_friend',
        label: 'Traktir Kopi & Pitching',
        tradeoffHint: 'Bayar Rp 20.000 · Peluang 65% +Rp 65.000',
        minMoneyCost: 20_000,
        chance: 0.65,
        successText: 'Diskusi membuahkan kontrak kilat! Kamu langsung dibayar uang muka (+Rp 65.000, biaya kopi -Rp 20.000).',
        successEffect: { money: 45_000 },
        failureText: 'Obrolan seru tapi proyeknya batal. Setidaknya hubungan baik terjaga (-Rp 20.000, +5 Energi).',
        failureEffect: { money: -20_000, energy: 5 },
      },
      {
        id: 'chat_briefly',
        label: 'Sapa Singkat Lewat Pesan',
        tradeoffHint: 'Hemat biaya · +10 Energi semangat',
        successText: 'Bertukar kabar singkat membuat harimu lebih bersemangat (+10 Energi).',
        successEffect: { energy: 10 },
      },
    ],
  },
  {
    id: 'rw_sudden_tax',
    world: 'REAL',
    title: 'Tagihan Administrasi Mendadak',
    text: 'Surat pemberitahuan iuran lingkungan & pajak kendaraan baru saja tiba.',
    choices: [
      {
        id: 'pay_tax_now',
        label: 'Bayar Lunas Hari Ini',
        tradeoffHint: 'Bayar Rp 25.000 · Bebas repot',
        minMoneyCost: 25_000,
        successText: 'Semua urusan administrasi beres tanpa antre (-Rp 25.000).',
        successEffect: { money: -25_000 },
      },
      {
        id: 'queue_waiver',
        label: 'Urus Keringanan di Loket',
        tradeoffHint: 'Tanpa biaya · -22 Energi antre',
        successText: 'Setelah mengantre berjam-jam, kamu mendapat pembebasan biaya tahun ini (-22 Energi).',
        successEffect: { energy: -22 },
      },
    ],
  },
  {
    id: 'rw_attic_find',
    world: 'REAL',
    title: 'Peti Tua di Gudang',
    text: 'Saat merapikan kamar, kamu menemukan jam saku tua berdebu peninggalan keluarga.',
    choices: [
      {
        id: 'polish_appraise',
        label: 'Bersihkan & Taksir Kolektor',
        tradeoffHint: '-12 Energi · Peluang 70% laku +Rp 55.000',
        chance: 0.7,
        successText: 'Kolektor terpikat kemilaunya dan membayar mahal! (+Rp 55.000, -12 Energi).',
        successEffect: { energy: -12, money: 55_000 },
        failureText: 'Ternyata hanya barang tiruan, laku murah di pasar loak (+Rp 10.000, -12 Energi).',
        failureEffect: { energy: -12, money: 10_000 },
      },
      {
        id: 'sell_as_is',
        label: 'Jual Cepat Apa Adanya',
        tradeoffHint: 'Tanpa repot · Pasti +Rp 18.000',
        successText: 'Laku cepat di lapak barang bekas terdekat (+Rp 18.000).',
        successEffect: { money: 18_000 },
      },
    ],
  },

  // 6 Fantasy World Events
  {
    id: 'fw_wandering_merchant',
    world: 'FANTASY',
    title: 'Pedagang Keliling Misterius',
    text: 'Kereta kayu bercahaya ungu melintas di jalur hutan sambil menawarkan ramuan langka.',
    choices: [
      {
        id: 'buy_elixir',
        label: 'Beli Eliksir Rahasia',
        tradeoffHint: 'Bayar Rp 25.000 · Dapat Eliksir Fokus + 15 XP',
        minMoneyCost: 25_000,
        successText: 'Pedagang tersenyum dan menyerahkan 1 Eliksir Fokus serta peta kuno (-Rp 25.000, +15 XP).',
        successEffect: { money: -25_000, itemId: 'pot_fury', itemQty: 1, xp: 15 },
      },
      {
        id: 'share_campfire',
        label: 'Berbagi Cerita di Api Unggun',
        tradeoffHint: 'Gratis · Pulihkan +15 HP & +10 Energi',
        successText: 'Sup hangat pedagang memulihkan staminamu sebelum melanjutkan perjalanan (+15 HP, +10 Energi).',
        successEffect: { hp: 15, energy: 10 },
      },
    ],
  },
  {
    id: 'fw_ambush',
    world: 'FANTASY',
    title: 'Penyergapan di Balik Kabut',
    text: 'Sekelompok perampok bayangan mengepungmu saat kamu keluar dari area misi!',
    choices: [
      {
        id: 'counter_attack',
        label: 'Balas Serang Mereka',
        tradeoffHint: '-12 HP · Peluang 65% rampas +30 XP & Taring Goblin',
        chance: 0.65,
        successText: 'Serangan balikmu berhasil memukul mundur penyergap! (+30 XP, 1x Taring Goblin, -12 HP).',
        successEffect: { hp: -12, xp: 30, itemId: 'loot_goblin_fang', itemQty: 1 },
        failureText: 'Pertarungan sengit membuatmu terluka sebelum mereka kabur (-22 HP, +10 XP).',
        failureEffect: { hp: -22, xp: 10 },
      },
      {
        id: 'smoke_escape',
        label: 'Lari Menuju Terang',
        tradeoffHint: 'Hindari luka · -15 Energi',
        successText: 'Kamu berhasil lolos dari sergapan tanpa luka berarti, walau napas terengah (-15 Energi).',
        successEffect: { energy: -15 },
      },
    ],
  },
  {
    id: 'fw_treasure_chest',
    world: 'FANTASY',
    title: 'Peti Harta Terkunci Sihir',
    text: 'Sebuah peti berukir rune berkilau di antara puing batu, disegel perangkap kuno.',
    choices: [
      {
        id: 'force_lock',
        label: 'Bongkar Segel Paksa',
        tradeoffHint: '-10 Energi · Peluang 65% dapat Relik Perunggu & +25 XP',
        chance: 0.65,
        successText: 'Segel terbuka! Kamu menemukan Relik Perunggu utuh dan catatan petualang (+25 XP, 1x Relik Perunggu, -10 Energi).',
        successEffect: { energy: -10, xp: 25, itemId: 'loot_bronze_relic', itemQty: 1 },
        failureText: 'Jarum perangkap meletus dari lubang kunci (-15 HP, -10 Energi).',
        failureEffect: { energy: -10, hp: -15 },
      },
      {
        id: 'take_outer_coins',
        label: 'Ambil Koin di Sekitar Peti',
        tradeoffHint: 'Aman tanpa risiko · +Rp 18.000',
        successText: 'Kamu mengumpulkan kepingan perak yang tercecer di luar peti (+Rp 18.000).',
        successEffect: { money: 18_000 },
      },
    ],
  },
  {
    id: 'fw_wounded_traveler',
    world: 'FANTASY',
    title: 'Pengelana yang Terluka',
    text: 'Seorang ksatria pengembara terduduk lemah bersandar di akar pohon tua.',
    choices: [
      {
        id: 'tend_wounds',
        label: 'Rawat Lukanya dengan Telaten',
        tradeoffHint: '-12 Energi · +25 XP & hadiah 1 Ramuan Penyembuh',
        successText: 'Ia berterima kasih dan memberimu ramuan cadangan serta teknik bertarung (+25 XP, 1x Ramuan Penyembuh, -12 Energi).',
        successEffect: { energy: -12, xp: 25, itemId: 'pot_healing', itemQty: 1 },
      },
      {
        id: 'share_supplies',
        label: 'Berikan Sedikit Bekal Uang',
        tradeoffHint: 'Bayar Rp 15.000 · +30 XP kehormatan',
        minMoneyCost: 15_000,
        successText: 'Ksatria itu memberkati perjalananmu dengan wawasan bertarung (+30 XP, -Rp 15.000).',
        successEffect: { money: -15_000, xp: 30 },
      },
    ],
  },
  {
    id: 'fw_cursed_shrine',
    world: 'FANTASY',
    title: 'Kuil Terkutuk di Persimpangan',
    text: 'Altar batu memancarkan energi gelap yang menggoda, menjanjikan kekuatan instan.',
    choices: [
      {
        id: 'offer_blood',
        label: 'Terima Berkah Gelap',
        tradeoffHint: '-18 HP · Peluang 60% dapat +45 XP & Kristal Mana',
        chance: 0.6,
        successText: 'Energi kuil mengalir deras dan mengkristal di tanganmu (+45 XP, 1x Kristal Mana Retak, -18 HP).',
        successEffect: { hp: -18, xp: 45, itemId: 'loot_mana_shard', itemQty: 1 },
        failureText: 'Kutukan berbalik menyengat tubuhmu tanpa hasil (-22 HP).',
        failureEffect: { hp: -22 },
      },
      {
        id: 'purify_altar',
        label: 'Bersihkan Altar dari Jauh',
        tradeoffHint: '-10 Energi · Pasti +18 XP',
        successText: 'Kabut hitam mereda dengan tenang, memberimu ketenangan batin (+18 XP, -10 Energi).',
        successEffect: { energy: -10, xp: 18 },
      },
    ],
  },
  {
    id: 'fw_rival_adventurer',
    world: 'FANTASY',
    title: 'Tantangan Petualang Saingan',
    text: 'Seorang pemburu bayaran menantangmu beradu ketangkasan demi taruhan kehormatan.',
    choices: [
      {
        id: 'accept_duel',
        label: 'Terima Duel Latihan',
        tradeoffHint: '-15 Energi · Peluang 55% menang +40 XP & +Rp 35.000',
        chance: 0.55,
        successText: 'Kamu memenangkan duel dengan telak! Sainganmu membayar taruhan (+40 XP, +Rp 35.000, -15 Energi).',
        successEffect: { energy: -15, xp: 40, money: 35_000 },
        failureText: 'Serangannya terlalu cepat, kamu tergores ringan namun tetap mendapat pengalaman (-15 Energi, -10 HP, +15 XP).',
        failureEffect: { energy: -15, hp: -10, xp: 15 },
      },
      {
        id: 'trade_intel',
        label: 'Tukar Informasi Jalur Monster',
        tradeoffHint: 'Tanpa risiko · +15 XP & +10 HP pulih',
        successText: 'Kalian bertukar peta persembunyian monster dan beristirahat sejenak (+15 XP, +10 HP).',
        successEffect: { xp: 15, hp: 10 },
      },
    ],
  },
];

export const RANDOM_EVENT_MAP: Record<string, RandomEventDefinition> = Object.fromEntries(
  [...RANDOM_EVENTS, ...BUSINESS_EVENTS].map((ev) => [ev.id, ev])
);

export const GOALS: GoalDefinition[] = [
  {
    id: 'goal_first_weapon',
    title: 'Bekal Senjata Pertama',
    description: 'Beli dan miliki senjata pertamamu di toko Dunia Nyata.',
    type: 'FIRST_WEAPON',
    target: 1,
    reward: { label: '+Rp 20.000', money: 20_000 },
  },
  {
    id: 'goal_win_5_quests',
    title: 'Penjelajah Pemula',
    description: 'Menangkan total 5 misi di Dunia Pedang & Sihir.',
    type: 'WIN_QUESTS',
    target: 5,
    reward: { label: '1x Ramuan Penyembuh', itemId: 'pot_healing', itemQty: 1 },
  },
  {
    id: 'goal_save_300k',
    title: 'Tabungan Mantap',
    description: 'Kumpulkan saldo tabungan hingga Rp 300.000.',
    type: 'SAVE_MONEY',
    target: 300_000,
    reward: { label: '1x Eliksir Fokus', itemId: 'pot_fury', itemQty: 1 },
  },
  {
    id: 'goal_hero_level_5',
    title: 'Pahlawan Level 5',
    description: 'Latih pahlawan hingga mencapai Level 5 untuk membuka misi Bos.',
    type: 'HERO_LEVEL',
    target: 5,
    reward: { label: 'Pedang Gerhana Langka (+22 ATK)', itemId: 'wpn_eclipse_blade', itemQty: 1 },
  },
  {
    id: 'goal_survive_14_days',
    title: 'Bertahan 14 Hari',
    description: 'Jalani kehidupan Dua Dunia hingga mencapai Hari ke-14.',
    type: 'SURVIVE_DAYS',
    target: 14,
    reward: { label: '+Rp 75.000', money: 75_000 },
  },
  {
    id: 'goal_defeat_boss',
    title: 'Taklukkan Takhta Raja Bayangan',
    description: 'Kalahkan Bos Tier 1 "Takhta Raja Bayangan" di tab Fantasi.',
    type: 'DEFEAT_BOSS',
    target: 1,
    reward: { label: '+Rp 250.000 & Kristal Energi I', money: 250_000, itemId: 'crys_energy_1', itemQty: 1 },
    isFinal: false,
  },
  {
    id: 'goal_tier5_hero',
    title: 'Penempa Mithril (Lv 201)',
    description: 'Capai Level 201 untuk membuka Tier 5 Tempaan Mithril.',
    type: 'HERO_LEVEL',
    target: 201,
    reward: { label: '+Rp 1.500.000', money: 1_500_000 },
    isFinal: false,
  },
  {
    id: 'goal_tier10_hero',
    title: 'Penakluk Tulang Naga (Lv 451)',
    description: 'Capai Level 451 untuk menapaki Tier 10 Sarang Tulang Naga.',
    type: 'HERO_LEVEL',
    target: 451,
    reward: { label: '+Rp 15.000.000', money: 15_000_000 },
    isFinal: false,
  },
  {
    id: 'goal_defeat_final_boss',
    title: 'Taklukkan Kaisar Kosmos (Lv 1000)',
    description: 'Tantang dan kalahkan Bos Akhir "Takhta Keabadian: Kaisar Kosmos" di Tier 20.',
    type: 'DEFEAT_FINAL_BOSS',
    target: 1,
    reward: { label: '+Rp 500jt & Tamat', money: 500_000_000 },
    isFinal: true,
  },
];

export const QUEST_MAP: Record<string, QuestDefinition> = Object.fromEntries(QUESTS.map((q) => [q.id, q]));

export function getMaxTotalSkillLevel(): number {
  return SKILLS.reduce((sum, s) => sum + s.maxLevel, 0);
}

export interface ProgressionValidationReport {
  valid: boolean;
  warnings: string[];
}

export function validateProgressionRequirements(
  overrides?: Partial<{
    maxTotalSkillLevel: number;
    goals: GoalDefinition[];
    careerRanks: Array<{
      rank: number;
      daysNeededForNext: number;
      skillSumNeededForNext: number;
      minHeroTierForNext: number;
      minTotalMoneyEarnedForNext: number;
      minDaysPlayedForNext: number;
    }>;
  }>
): ProgressionValidationReport {
  const warnings: string[] = [];
  const maxSkillSum = overrides?.maxTotalSkillLevel ?? getMaxTotalSkillLevel();

  // 1. Career rank requirements (1..50)
  const careerMetas =
    overrides?.careerRanks ??
    Array.from({ length: ScaleConfig.MAX_CAREER_RANK }, (_, idx) =>
      getCareerRankMeta(idx + 1, maxSkillSum)
    );
  let prevSkillNeeded = 0;
  for (const meta of careerMetas) {
    if (meta.skillSumNeededForNext > maxSkillSum || meta.skillSumNeededForNext < 0) {
      warnings.push(
        `Career Rank ${meta.rank}: skillSumNeededForNext (${meta.skillSumNeededForNext}) exceeds max reachable total skill level (${maxSkillSum}).`
      );
    }
    if (meta.rank < ScaleConfig.MAX_CAREER_RANK - 1 && meta.skillSumNeededForNext >= maxSkillSum) {
      warnings.push(
        `Career Rank ${meta.rank}: reaches max skill cap (${meta.skillSumNeededForNext}/${maxSkillSum}) before final Rank ${ScaleConfig.MAX_CAREER_RANK} promotion.`
      );
    }
    if (meta.skillSumNeededForNext < prevSkillNeeded) {
      warnings.push(
        `Career Rank ${meta.rank}: skill requirement decreased (${meta.skillSumNeededForNext} < ${prevSkillNeeded}).`
      );
    }
    prevSkillNeeded = meta.skillSumNeededForNext;

    if (meta.minHeroTierForNext > ScaleConfig.MAX_TIER || meta.minHeroTierForNext < 1) {
      warnings.push(
        `Career Rank ${meta.rank}: minHeroTierForNext (${meta.minHeroTierForNext}) outside 1..${ScaleConfig.MAX_TIER}.`
      );
    }
    if (meta.daysNeededForNext < 0 || meta.minDaysPlayedForNext < 0 || meta.minTotalMoneyEarnedForNext < 0) {
      warnings.push(`Career Rank ${meta.rank}: negative progression requirement detected.`);
    }
  }

  for (const job of JOBS) {
    if ((job.requiredSkillLevel ?? 0) > GameConfig.MAX_SKILL_LEVEL) {
      warnings.push(
        `Job ${job.id}: requiredSkillLevel (${job.requiredSkillLevel}) exceeds MAX_SKILL_LEVEL (${GameConfig.MAX_SKILL_LEVEL}).`
      );
    }
    if ((job.minCareerRank ?? 1) > ScaleConfig.MAX_CAREER_RANK) {
      warnings.push(
        `Job ${job.id}: minCareerRank (${job.minCareerRank}) exceeds MAX_CAREER_RANK (${ScaleConfig.MAX_CAREER_RANK}).`
      );
    }
  }

  // 2. Goals against reachable targets
  const goalsToCheck = overrides?.goals ?? GOALS;
  for (const goal of goalsToCheck) {
    if (goal.target <= 0 || !Number.isFinite(goal.target)) {
      warnings.push(`Goal ${goal.id}: invalid non-positive target (${goal.target}).`);
    }
    if (goal.type === 'HERO_LEVEL' && goal.target > ScaleConfig.MAX_HERO_LEVEL) {
      warnings.push(
        `Goal ${goal.id}: HERO_LEVEL target (${goal.target}) exceeds MAX_HERO_LEVEL (${ScaleConfig.MAX_HERO_LEVEL}).`
      );
    }
    if (
      (goal.type === 'FIRST_WEAPON' || goal.type === 'DEFEAT_BOSS' || goal.type === 'DEFEAT_FINAL_BOSS') &&
      goal.target > 1
    ) {
      warnings.push(`Goal ${goal.id}: boolean milestone target (${goal.target}) exceeds 1.`);
    }
  }

  // 3. Upgrade limits
  for (const skill of SKILLS) {
    if (skill.maxLevel < 1 || skill.maxLevel > GameConfig.MAX_SKILL_LEVEL) {
      warnings.push(
        `Skill ${skill.id}: maxLevel (${skill.maxLevel}) outside 1..${GameConfig.MAX_SKILL_LEVEL}.`
      );
    }
  }
  if (GameConfig.MAX_GEAR_UPGRADE > ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED || ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED < 1) {
    warnings.push(
      `Gear upgrade cap mismatch: MAX_GEAR_UPGRADE=${GameConfig.MAX_GEAR_UPGRADE}, EXPANDED=${ScaleConfig.MAX_GEAR_UPGRADE_EXPANDED}.`
    );
  }
  const maxRoomDefLevel = HOME_ROOMS.reduce((m, r) => Math.max(m, r.maxLevel), 0);
  for (const room of HOME_ROOMS) {
    if (room.maxLevel < 1) {
      warnings.push(`Home room ${room.id}: maxLevel (${room.maxLevel}) < 1.`);
    }
  }
  for (const tier of HOME_TIERS) {
    if (tier.unlockLevel > ScaleConfig.MAX_HERO_LEVEL) {
      warnings.push(`Home tier ${tier.id}: unlockLevel (${tier.unlockLevel}) exceeds MAX_HERO_LEVEL.`);
    }
    if (tier.maxRoomLevel > maxRoomDefLevel) {
      warnings.push(`Home tier ${tier.id}: maxRoomLevel (${tier.maxRoomLevel}) exceeds HOME_ROOMS max (${maxRoomDefLevel}).`);
    }
  }
  if (GameConfig.MAX_BUSINESS_LEVEL < 1 || BUSINESS_CATALOG.length === 0) {
    warnings.push('Business upgrade limits invalid.');
  }
  if (ScaleConfig.MAX_CRYSTALS_PER_TIER * ScaleConfig.MAX_TIER * 2 > ScaleConfig.HARD_MAX_ENERGY_CAP) {
    warnings.push('Energy crystal total cap exceeds HARD_MAX_ENERGY_CAP.');
  }
  if (GameConfig.MAX_FRIENDSHIP_LEVEL < GameConfig.FRIEND_PERK_LEVEL) {
    warnings.push('MAX_FRIENDSHIP_LEVEL is lower than FRIEND_PERK_LEVEL.');
  }

  if (warnings.length > 0) {
    for (const w of warnings) {
      console.warn('[DuaDunia][ProgressionValidation]', w);
    }
  }

  return { valid: warnings.length === 0, warnings };
}

validateProgressionRequirements();
