export type WorldType = 'REAL' | 'FANTASY';

export type ItemType = 'weapon' | 'armor' | 'accessory' | 'potion' | 'scroll' | 'food' | 'loot';

export type EquipSlot = 'weapon' | 'armor' | 'accessory';

export type ItemEffectType =
  | 'NONE'
  | 'ATTACK'
  | 'DEFENSE'
  | 'ACC_LUCK'
  | 'ACC_MAX_HP'
  | 'ACC_LOOT'
  | 'HEAL_HP'
  | 'RESTORE_ENERGY'
  | 'FOCUS_WIN'
  | 'SHIELD_SURVIVE'
  | 'TREASURE_LOOT'
  | 'FOOD_ENERGY';

export type QuestDifficulty = 'EASY' | 'NORMAL' | 'HARD' | 'ELITE' | 'BOSS';

export type EnemyType = 'GOBLIN' | 'BEAST' | 'UNDEAD' | 'GOLEM' | 'DRAGON';

export type GameTab = 'REAL' | 'FANTASY' | 'INVENTORY' | 'LOG';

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
  mustRest: boolean;
  activePotionAttackBonus: number;
  shieldScrollActive: boolean;
  treasureScrollActive: boolean;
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
}

export interface Item {
  id: string;
  name: string;
  type: ItemType;
  price: number;
  power: number;
  sellValue: number;
  description: string;
  requiredLevel?: number;
  effectType?: ItemEffectType;
  effectValue?: number;
  equipSlot?: EquipSlot | null;
  effectPreview?: string;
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
}

export interface RecoveryActionDefinition {
  id: 'EAT' | 'REST';
  name: string;
  subtitle: string;
  moneyCost: number;
  energyRestore: number;
  hpRestore: number;
}

export interface QuestDefinition {
  id: string;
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
  minLossDamage: number;
  maxLossDamage: number;
  minWinDamage: number;
  maxWinDamage: number;
  lootPool: string[];
  rareDropId?: string;
  rareDropChance?: number;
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
  | 'DEFEAT_BOSS';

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

export interface GameSaveData {
  player: PlayerState;
  inventory: InventoryEntry[];
  logs: GameLog[];
  lastBattleReport: BattleReport | null;
  battleHistory: BattleReport[];
}

export interface ActionResult {
  state: GameSaveData;
  message: string;
  ok: boolean;
  battleReport?: BattleReport;
  eventTriggered?: string | null;
  pendingEvent?: RandomEventDefinition | null;
  unlockToasts?: string[];
  completedGoalTitles?: string[];
  endingTriggered?: boolean;
}
