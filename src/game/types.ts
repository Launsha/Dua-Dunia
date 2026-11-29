export type WorldType = 'REAL' | 'FANTASY';

export type ItemType = 'weapon' | 'armor' | 'potion' | 'loot';

export type QuestDifficulty = 'EASY' | 'NORMAL' | 'HARD' | 'BOSS';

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
  mustRest: boolean;
  activePotionAttackBonus: number;
  lastBossClearedTier: number;
}

export interface Item {
  id: string;
  name: string;
  type: ItemType;
  price: number;
  power: number;
  sellValue: number;
  description: string;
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
  name: string;
  subtitle: string;
  energyCost: number;
  baseDifficulty: number;
  xpReward: number;
  minLossDamage: number;
  maxLossDamage: number;
  minWinDamage: number;
  maxWinDamage: number;
  lootPool: string[];
}

export interface BattleReport {
  questName: string;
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
  fantasyEventText: string | null;
  timestamp: number;
}

export interface GameSaveData {
  player: PlayerState;
  inventory: InventoryEntry[];
  logs: GameLog[];
  lastBattleReport: BattleReport | null;
}

export interface ActionResult {
  state: GameSaveData;
  message: string;
  ok: boolean;
  battleReport?: BattleReport;
  eventTriggered?: string | null;
}
