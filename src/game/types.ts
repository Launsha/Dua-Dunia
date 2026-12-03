export type WorldType = 'REAL' | 'FANTASY';

export type ItemRarity = 'COMMON' | 'UNCOMMON' | 'RARE' | 'EPIC' | 'LEGENDARY' | 'MYTHIC';

export type ItemType =
  | 'weapon'
  | 'armor'
  | 'accessory'
  | 'potion'
  | 'scroll'
  | 'food'
  | 'material'
  | 'loot';

export type EquipSlot = 'weapon' | 'armor' | 'accessory';

export type ItemEffectType =
  | 'NONE'
  | 'ATTACK'
  | 'DEFENSE'
  | 'ACC_LUCK'
  | 'ACC_MAX_HP'
  | 'ACC_LOOT'
  | 'HEAL_HP'
  | 'HEAL_PCT_HP'
  | 'RESTORE_ENERGY'
  | 'ENERGY_CRYSTAL'
  | 'FOCUS_WIN'
  | 'SHIELD_SURVIVE'
  | 'TREASURE_LOOT'
  | 'FOOD_ENERGY'
  | 'ANTIDOTE_CURE'
  | 'STRENGTH_TONIC'
  | 'LUCKY_CHARM'
  | 'REPAIR_KIT'
  | 'TELEPORT_SCROLL'
  | 'MAP_FRAGMENT';

export type QuestDifficulty = 'EASY' | 'NORMAL' | 'HARD' | 'ELITE' | 'BOSS';

export type EnemyType = 'GOBLIN' | 'BEAST' | 'UNDEAD' | 'GOLEM' | 'DRAGON';

export type SkillId = 'fitness' | 'cooking' | 'crafting' | 'negotiation';

export type GameTab = 'REAL' | 'FANTASY' | 'RELATIONSHIPS' | 'INVENTORY' | 'LOG';

export type HomeTierId = 'tent' | 'cottage' | 'house' | 'manor';

export type RoomId = 'bedroom' | 'kitchen' | 'study' | 'storage' | 'garden';

export type WallThemeId = 'warm_wood' | 'twilight_stone' | 'aether_violet' | 'royal_gold';

export type BusinessId = 'tavern' | 'blacksmith' | 'herb_shop' | 'caravan' | 'farm';

export type WeatherType = 'CLEAR' | 'RAIN' | 'FOG';

export type TimeOfDay = 'DAY' | 'NIGHT';

export type LocationEventType = 'SHRINE' | 'CAVE' | 'VILLAGE' | 'CAMP' | 'RUIN' | 'HIDDEN';

export interface SkillProgress {
  level: number;
  xp: number;
}

export interface DailyBountyState {
  id: string;
  title: string;
  description: string;
  targetType: 'DEFEAT_ENEMY' | 'EXPLORE_REGION' | 'WIN_QUEST';
  enemyType?: EnemyType;
  targetCount: number;
  currentCount: number;
  rewardMoney: number;
  rewardXp: number;
  rewardItemId?: string;
  claimed: boolean;
}

export interface DungeonRunState {
  active: boolean;
  floor: number;
  maxFloors: number;
  awaitingChoice: boolean;
  accumulatedMoney: number;
  accumulatedXp: number;
  accumulatedLootIds: string[];
  lastFloorText: string;
}

export interface HomeState {
  tier: HomeTierId | null;
  customName: string;
  wallTheme: WallThemeId;
  favoriteDecorId: string | null;
  rooms: Record<RoomId, number>;
  placedFurnitureIds: string[];
  upkeepPaidDay: number;
  upkeepUnpaid: boolean;
}

export interface OwnedBusinessState {
  id: BusinessId;
  level: number;
  customName: string;
  specialtyId: string;
  hasManager: boolean;
}

export interface DailyIncomeSummary {
  day: number;
  grossBusinessIncome: number;
  businessUpkeep: number;
  netBusinessIncome: number;
  bankInterest: number;
  homeUpkeepCharged: number;
  gardenHerbsGained: number;
  businessBreakdown: Array<{
    id: BusinessId;
    name: string;
    gross: number;
    upkeep: number;
    net: number;
  }>;
}

export interface QuickTaskState {
  id: string;
  title: string;
  description: string;
  type: 'COOK_MEAL' | 'WORK_JOB' | 'TRAIN_SKILL' | 'CHAT_FRIEND';
  targetCount: number;
  currentCount: number;
  rewardMoney: number;
  rewardEnergy: number;
  rewardSkillXp: number;
  claimed: boolean;
}

export interface HomeTierDefinition {
  id: HomeTierId;
  name: string;
  subtitle: string;
  price: number;
  weeklyUpkeep: number;
  unlockLevel: number;
  maxRoomLevel: number;
  furnitureSlots: number;
}

export interface RoomDefinition {
  id: RoomId;
  name: string;
  subtitle: string;
  bonusPerLevelLabel: string;
  baseCost: number;
  maxLevel: number;
}

export interface FurnitureDefinition {
  id: string;
  name: string;
  roomId: RoomId;
  price: number;
  comfortPoints: number;
  description: string;
}

export interface WallThemeDefinition {
  id: WallThemeId;
  name: string;
  accentHex: string;
  surfaceTintHex: string;
}

export interface BusinessSpecialtyDefinition {
  id: string;
  name: string;
  description: string;
  incomeMultiplier: number;
  bonusText: string;
}

export interface BusinessDefinition {
  id: BusinessId;
  name: string;
  subtitle: string;
  buildCost: number;
  baseDailyIncome: number;
  baseDailyUpkeep: number;
  managerCost: number;
  perkLabel: string;
  specialties: [BusinessSpecialtyDefinition, BusinessSpecialtyDefinition];
}

export interface ItemSetDefinition {
  id: string;
  name: string;
  pieceIds: string[];
  twoPieceLabel: string;
  threePieceLabel: string;
  twoPieceBonus: { attack?: number; defense?: number; maxHp?: number; winPct?: number; lootPct?: number };
  threePieceBonus: { attack?: number; defense?: number; maxHp?: number; winPct?: number; lootPct?: number };
}

export interface FriendDefinition {
  id: 'cook' | 'smith' | 'merchant';
  name: string;
  role: string;
  chatEnergyCost: number;
  perkSummary: string;
}

export interface RegionLocationDefinition {
  id: string;
  name: string;
  type: LocationEventType;
  description: string;
  energyCost: number;
  isHidden?: boolean;
}

export interface CompanionDefinition {
  id: string;
  name: string;
  subtitle: string;
  price: number;
  bonusLabel: string;
  attackBonus: number;
  winPctBonus: number;
  xpPctBonus: number;
  lootPctBonus: number;
  damageReduction: number;
}

export type RelationshipStage = 'STRANGER' | 'FRIEND' | 'CLOSE' | 'SWEETHEART' | 'PARTNER';

export type PartnerMood = 'HAPPY' | 'NEUTRAL' | 'UPSET';

export type DateActivityId = 'picnic' | 'festival' | 'training' | 'shopping';

export type RelationshipRole = 'HEALER' | 'MERCHANT' | 'KNIGHT' | 'MAGE' | 'COOK';

export interface DateActivityDefinition {
  id: DateActivityId;
  name: string;
  subtitle: string;
  icon: string;
  energyCost: number;
  moneyCost: number;
  baseAffection: number;
  likedBonusAffection: number;
  sceneTemplate: string;
}

export interface RelationshipChapterDefinition {
  chapter: number;
  title: string;
  requiredStage: RelationshipStage;
  questTitle: string;
  questEnergyCost: number;
  storyText: string;
}

export interface RelationshipCharacterDefinition {
  id: string;
  name: string;
  age: number;
  gender: 'Pria' | 'Wanita';
  world: WorldType;
  occupation: string;
  avatarEmoji: string;
  role: RelationshipRole;
  roleBenefitLabel: string;
  personality: string;
  personalGoal: string;
  likedGiftTypes: ItemType[];
  dislikedGiftTypes: ItemType[];
  likedDateIds: DateActivityId[];
  dislikedDateIds: DateActivityId[];
  synergizesWith: string[];
  clashesWith: string[];
  greetings: Record<RelationshipStage, string>;
  confessionAcceptLine: string;
  confessionDeclineLine: string;
  breakupLine: string;
  chapters: RelationshipChapterDefinition[];
}

export interface RelationshipProgressState {
  characterId: string;
  affection: number;
  isPartner: boolean;
  mood: PartnerMood;
  chapterUnlocked: number;
  lastMetDay: number;
  lastDateDay: number;
  lastAttentionDay: number;
  lowAffectionDays: number;
  giftsGiven: number;
  datesCompleted: number;
  livesInHome: boolean;
  assignedBusinessId: BusinessId | null;
}

export interface RelationshipConflictState {
  id: string;
  type: 'JEALOUSY' | 'CLASH';
  primaryCharId: string;
  secondaryCharId?: string;
  title: string;
  description: string;
  createdDay: number;
}

export type RelationshipConflictChoice = 'TALK' | 'GIFT' | 'APOLOGIZE';

export interface RelationshipSceneCard {
  id: string;
  characterId: string;
  characterName: string;
  avatarEmoji: string;
  kind: 'CHAT' | 'GIFT' | 'DATE' | 'CHAPTER' | 'CONFESSION_ACCEPT' | 'CONFESSION_DECLINE' | 'CONFLICT' | 'BREAKUP';
  title: string;
  text: string;
  day: number;
}

export interface RelationshipBenefitsSummary {
  partnerCount: number;
  maxPartners: number;
  synergyPairCount: number;
  clashPairCount: number;
  hpRecoveryBonusPct: number;
  sellPriceBonusPct: number;
  defenseBonus: number;
  xpBonusPct: number;
  mealWinBonusPct: number;
  mealHpBuffBonus: number;
  homeLivingCount: number;
  homeLivingHpBonus: number;
  homeLivingEnergyBonus: number;
  businessBonusByBizId: Partial<Record<BusinessId, number>>;
}

export interface PlayerState {
  day: number;
  energy: number;
  money: number;
  heroLevel: number;
  xp: number;
  hp: number;
  attack: number;
  defense: number;
  weaponId: string | null;
  armorId: string | null;
  accessoryId: string | null;
  weaponUpgrade: number;
  armorUpgrade: number;
  mustRest: boolean;
  activePotionAttackBonus: number;
  strengthTonicBonus: number;
  luckyCharmActive: boolean;
  teleportScrollActive: boolean;
  shieldScrollActive: boolean;
  treasureScrollActive: boolean;
  mealWinBonusPct: number;
  mealHpBuff: number;
  mealBuffQuestsRemaining: number;
  libraryXpBonusPct: number;
  lastBossClearedTier: number;
  lastCompletedQuestId: string | null;
  dailyStreak: number;
  lastActionDay: number;
  streakCosmeticUnlocked: boolean;
  questsWon: number;
  totalMoneyEarned: number;
  activeGoalIndex: number;
  lastRealEventId: string | null;
  lastFantasyEventId: string | null;
  pendingEventId: string | null;
  endingShown: boolean;
  skills: Record<SkillId, SkillProgress>;
  regionProgress: Record<string, number>;
  regionBossCleared: Record<string, boolean>;
  regionReputation: Record<string, number>;
  regionRepMilestonesClaimed: Record<string, boolean>;
  revealedHiddenRegions: Record<string, boolean>;
  visitedLocations: Record<string, boolean>;
  bestiary: Record<EnemyType, number>;
  bestiaryMilestones: Record<string, boolean>;
  bountyDay: number;
  bounties: DailyBountyState[];
  dungeon: DungeonRunState;
  // Fantasy Life & Expansions
  home: HomeState;
  businesses: OwnedBusinessState[];
  lastDailyIncomeSummary: DailyIncomeSummary | null;
  bankBalance: number;
  weekendActionClaimedDay: number;
  friends: Record<'cook' | 'smith' | 'merchant', number>;
  friendLastChatDay: Record<'cook' | 'smith' | 'merchant', number>;
  quickTaskDay: number;
  quickTasks: QuickTaskState[];
  weather: WeatherType;
  timeOfDay: TimeOfDay;
  ownedCompanionIds: string[];
  activeCompanionId: string | null;
  trainerBoostCount: number;
  completedQuestIds: Record<string, boolean>;
  dailyQuestsCompletedDay: number;
  dailyQuestsCompletedIds: string[];
  // Level 1-1000 scaling & late-game systems
  careerRank: number;
  daysWorkedTotal: number;
  charityDonatedTotal: number;
  charityRepBonusPct: number;
  rebirthCount: number;
  rebirthTitle: string | null;
  homeLuxuryLevel: number;
  businessFranchiseLevel: number;
  energyCrystalsUsed: Record<number, number>;
  totalEnergyCrystalsUsed: number;
  permanentCrystalMaxEnergy: number;
  dailyEnergyConsumablesUsed: number;
  dailyFieldRestUsed: number;
  quickBarSlots: Array<string | null>;
  quickBarCollapsed: boolean;
  lastExportDay: number;
  autoRestEnabled: boolean;
  autoRestThresholdPct: number;
  relationships: Record<string, RelationshipProgressState>;
  dateDay: number;
  datesTodayCount: number;
  pendingRelationshipConflict: RelationshipConflictState | null;
  lastRelationshipScene: RelationshipSceneCard | null;
}

export interface Item {
  id: string;
  name: string;
  type: ItemType;
  rarity?: ItemRarity;
  setId?: string;
  price: number;
  power: number;
  sellValue: number;
  description: string;
  requiredLevel?: number;
  effectType?: ItemEffectType;
  effectValue?: number;
  equipSlot?: EquipSlot | null;
  effectPreview?: string;
  tier?: number;
  crystalTier?: number;
  affix?: string | null;
}

export interface InventoryEntry {
  itemId: string;
  quantity: number;
}

export interface GameLog {
  id: string;
  world: WorldType;
  text: string;
  timestamp: number;
  day: number;
}

export interface JobDefinition {
  id: string;
  name: string;
  subtitle: string;
  energyCost: number;
  pay: number;
  unlockDay: number;
  requiredSkillId?: SkillId;
  requiredSkillLevel?: number;
  category?: string;
  minCareerRank?: number;
}

export interface RecoveryActionDefinition {
  id: string;
  name: string;
  subtitle: string;
  moneyCost: number;
  energyRestore: number;
  hpRestore: number;
  kind?: 'FOOD' | 'REST';
  minLevel?: number;
}

export interface SkillDefinition {
  id: SkillId;
  name: string;
  subtitle: string;
  benefitLabel: string;
  perksLabel: string;
  maxLevel: number;
}

export interface RealActivityDefinition {
  id: string;
  category: 'FITNESS' | 'COOKING' | 'LIBRARY';
  skillId: SkillId;
  name: string;
  subtitle: string;
  supportsText: string;
  benefitPreview: string;
  energyCost: number;
  moneyCost: number;
  skillXpReward: number;
}

export interface WorkshopRecipeDefinition {
  id: string;
  name: string;
  subtitle: string;
  resultItemId: string;
  resultQty: number;
  energyCost: number;
  moneyCost: number;
  ingredients: Array<{ itemId: string; quantity: number }>;
  minCraftingLevel: number;
  skillXpReward: number;
}

export interface RegionDefinition {
  id: string;
  tier?: number;
  name: string;
  subtitle: string;
  unlockLevel: number;
  maxLevel?: number;
  prevRegionId?: string | null;
  exploreEnergyCost: number;
  enemyTypes: EnemyType[];
  materialIds: string[];
  questIds: string[];
  locations: RegionLocationDefinition[];
  bossName: string;
  bossEnemyType: EnemyType;
  bossDifficulty: number;
  bossXpReward: number;
  bossLootId: string;
  exploreBonusMoney: number;
  exploreBonusItemId: string;
}

export interface QuestDefinition {
  id: string;
  regionId?: string;
  tier?: number;
  difficulty: QuestDifficulty;
  enemyType: EnemyType;
  name: string;
  subtitle: string;
  enemies: string;
  energyCost: number;
  baseDifficulty: number;
  recommendedLevel: number;
  xpReward: number;
  unlockLevel: number;
  bossTier?: number;
  minWinDamage: number;
  maxWinDamage: number;
  minLossDamage: number;
  maxLossDamage: number;
  lootPool: string[];
  rareDropId?: string;
  rareDropChance?: number;
  // Quest expansion properties
  chainId?: string;
  chainStep?: number;
  prereqQuestId?: string;
  chainFinalRewardMoney?: number;
  chainFinalRewardItemId?: string;
  isDaily?: boolean;
  dailyBonusMoney?: number;
  isHidden?: boolean;
  hiddenUnlockProgress?: number;
}

export interface RandomEventEffect {
  money?: number;
  energy?: number;
  hp?: number;
  xp?: number;
  itemId?: string;
  itemQty?: number;
}

export interface RandomEventChoice {
  id: string;
  label: string;
  tradeoffHint: string;
  chance?: number;
  minMoneyCost?: number;
  successText: string;
  successEffect: RandomEventEffect;
  failureText?: string;
  failureEffect?: RandomEventEffect;
}

export interface RandomEventDefinition {
  id: string;
  world: WorldType;
  title: string;
  text: string;
  choices: [RandomEventChoice, RandomEventChoice];
}

export type GoalType =
  | 'FIRST_WEAPON'
  | 'WIN_QUESTS'
  | 'SAVE_MONEY'
  | 'SURVIVE_DAYS'
  | 'HERO_LEVEL'
  | 'DEFEAT_BOSS'
  | 'DEFEAT_FINAL_BOSS';

export interface GoalReward {
  label: string;
  money?: number;
  itemId?: string;
  itemQty?: number;
}

export interface GoalDefinition {
  id: string;
  title: string;
  description: string;
  type: GoalType;
  target: number;
  reward: GoalReward;
  isFinal?: boolean;
}

export interface BattleReport {
  id?: string;
  day?: number;
  questId?: string;
  questName: string;
  enemies: string;
  enemyType?: EnemyType;
  flavorText?: string;
  difficulty: QuestDifficulty;
  won: boolean;
  heroPower: number;
  questTarget: number;
  winChancePercent: number;
  damageTaken: number;
  xpGained: number;
  leveledUp: boolean;
  newLevel: number;
  lootDropped: Item | null;
  bonusLoot: Item | null;
  rareLootDropped?: Item | null;
  shieldTriggered?: boolean;
  lootSummary: string;
  fantasyEventText: string | null;
  timestamp: number;
}

export interface ExploreOutcome {
  type: 'MATERIAL' | 'ENEMY' | 'EVENT' | 'HIDDEN_PATH' | 'NOTHING';
  title: string;
  description: string;
  progressGain: number;
  regionCompletedNow: boolean;
}

export interface GameSaveData {
  player: PlayerState;
  inventory: InventoryEntry[];
  logs: GameLog[];
  lastBattleReport: BattleReport | null;
  battleHistory: BattleReport[];
}

export interface AutoRunSummary {
  runs: number;
  wins: number;
  losses: number;
  totalXp: number;
  shieldUsed: number;
  restsUsed?: number;
}

export interface AutoRunOptions {
  autoRestEnabled?: boolean;
  autoRestThresholdPct?: number;
  minEnergyStop?: number;
}

export interface GameSettingsSnapshot {
  muted: boolean;
  activeTab: GameTab;
  autoRestEnabled: boolean;
  autoRestThresholdPct: number;
  quickBarSlots: Array<string | null>;
  quickBarCollapsed: boolean;
}

export interface SaveDataPayload {
  player: PlayerState;
  inventory: InventoryEntry[];
  logs: GameLog[];
  battleHistory: BattleReport[];
  lastBattleReport: BattleReport | null;
  settings: GameSettingsSnapshot;
}

export interface SaveExportEnvelope {
  schemaVersion: number;
  appVersion: string;
  timestamp: number;
  checksum: string;
  data: SaveDataPayload;
}

export interface SaveImportPreview {
  schemaVersion: number;
  appVersion: string;
  timestamp: number;
  heroLevel: number;
  tier: number;
  tierName: string;
  day: number;
  money: number;
  envelope: SaveExportEnvelope;
  payload: SaveDataPayload;
  migratedFromOldSchema: boolean;
}

export interface InternalBackupRecord {
  id: string;
  kind: 'AUTOSAVE' | 'PRE_IMPORT';
  day: number;
  heroLevel: number;
  tier: number;
  money: number;
  createdAt: number;
  payloadJson: string;
}

export interface SelfTestReport {
  ok: boolean;
  passedChecks: number;
  totalChecks: number;
  summary: string;
  details: string[];
}

export interface ActionResult {
  state: GameSaveData;
  message: string;
  ok: boolean;
  battleReport?: BattleReport;
  autoRunSummary?: AutoRunSummary;
  exploreOutcome?: ExploreOutcome;
  eventTriggered?: string | null;
  pendingEvent?: RandomEventDefinition | null;
  unlockToasts?: string[];
  completedGoalTitles?: string[];
  endingTriggered?: boolean;
}
