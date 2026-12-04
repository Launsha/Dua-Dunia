import { useEffect, useState } from 'react';
import {
  AlertCircle,
  Award,
  BookOpen,
  Compass,
  Crown,
  FastForward,
  Flame,
  Heart,
  Info,
  Lock,
  Map as MapIcon,
  MapPin,
  Moon,
  RotateCw,
  ScrollText,
  Shield,
  Skull,
  Sparkles,
  Sun,
  Sword,
  Swords,
  Tent,
  X,
  Zap,
} from 'lucide-react';
import {
  BESTIARY_MILESTONES,
  ENEMY_LABELS,
  GameConfig,
  QUESTS,
  REGIONS,
} from '../game/config';
import {
  calculateWinChance,
  formatCompactNumber,
  formatCompactRupiah,
  generateRegionDailyQuests,
  getAccessoryLuckBonus,
  getActiveCompanion,
  getBestiaryBonuses,
  getEquippedAccessory,
  getEquippedArmor,
  getEquippedSetBonuses,
  getEquippedWeapon,
  getGearUpgradePowerPerTier,
  getHeroPower,
  getHeroTier,
  getPlayerMaxHp,
  getPlayerQuestExtraWinBonusPct,
  getQuestAccessStatus,
  getQuestSuggestedMinPower,
  getQuestTargetDifficulty,
  getSkillLevel,
  getSkillMilestoneBonuses,
  getTierMeta,
  getWeatherMeta,
  getXpToNextLevel,
  resolveItemById,
  resolveQuestById,
  ScaleConfig,
} from '../game/engine';
import type {
  BusinessId,
  EnemyType,
  ExploreOutcome,
  GameSaveData,
  HomeTierId,
  QuestDefinition,
  QuestDifficulty,
  RoomId,
  WallThemeId,
} from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';
import { FantasyBusinessSection } from './FantasyBusinessSection';
import { FantasyHomeSection } from './FantasyHomeSection';
import { FantasyVillageSection } from './FantasyVillageSection';
import { ScreenTitleHeader } from './ScreenTitleHeader';
import { SubTabChipRow } from './SubTabChipRow';

export type FantasySubTab = 'MAP' | 'HOME' | 'BUSINESS' | 'VILLAGE' | 'GUILD_DUNGEON';
type TierFilter = 'ALL' | QuestDifficulty;

interface FantasyViewProps {
  save: GameSaveData;
  selectedSubTab?: FantasySubTab;
  onSelectSubTab?: (sub: FantasySubTab) => void;
  lastExploreOutcome: ExploreOutcome | null;
  onRunQuest: (questId: string) => void;
  onAutoRunQuest: (questId: string, maxRuns: number) => void;
  onSetAutoRest: (enabled: boolean, thresholdPct: number) => void;
  onOpenQuickRecovery: () => void;
  onFieldRest: () => void;
  onPerformRebirth: () => void;
  onExploreRegion: (regionId: string) => void;
  onVisitLocation: (regionId: string, locationId: string) => void;
  onUseMapFragment: (regionId: string) => void;
  onClaimRepMilestone: (regionId: string) => void;
  onChallengeRegionalBoss: (regionId: string) => void;
  onClaimBounty: (bountyId: string) => void;
  onStartDungeon: () => void;
  onContinueDungeon: () => void;
  onRetreatDungeon: () => void;
  onGoToRest: () => void;
  onQuickHeal: () => void;
  onBuyHome: (tierId: HomeTierId) => void;
  onUpgradeRoom: (roomId: RoomId) => void;
  onBuyFurniture: (furnitureId: string) => void;
  onCustomizeHome: (updates: { customName?: string; wallTheme?: WallThemeId; favoriteDecorId?: string | null }) => void;
  onPayHomeUpkeep: () => void;
  onUpgradeHomeLuxury: () => void;
  onBuildBusiness: (businessId: BusinessId) => void;
  onUpgradeBusiness: (businessId: BusinessId) => void;
  onHireManager: (businessId: BusinessId) => void;
  onCustomizeBusiness: (businessId: BusinessId, updates: { customName?: string; specialtyId?: string }) => void;
  onUpgradeBusinessFranchise: () => void;
  onToggleTimeOfDay: () => void;
  onBuyCompanion: (companionId: string) => void;
  onSetActiveCompanion: (companionId: string | null) => void;
  onUseHealer: () => void;
  onUseTrainer: (stat: 'ATK' | 'DEF') => void;
  onBuyMerchantItem: (itemId: string) => void;
}

const TIER_LABELS: Record<QuestDifficulty, string> = {
  EASY: 'Mudah',
  NORMAL: 'Normal',
  HARD: 'Sulit',
  ELITE: 'Elit',
  BOSS: 'Bos',
};

export function FantasyView({
  save,
  selectedSubTab,
  onSelectSubTab,
  lastExploreOutcome,
  onRunQuest,
  onAutoRunQuest,
  onSetAutoRest,
  onOpenQuickRecovery,
  onFieldRest,
  onPerformRebirth,
  onExploreRegion,
  onVisitLocation,
  onUseMapFragment,
  onClaimRepMilestone,
  onChallengeRegionalBoss,
  onClaimBounty,
  onStartDungeon,
  onContinueDungeon,
  onRetreatDungeon,
  onGoToRest,
  onQuickHeal,
  onBuyHome,
  onUpgradeRoom,
  onBuyFurniture,
  onCustomizeHome,
  onPayHomeUpkeep,
  onUpgradeHomeLuxury,
  onBuildBusiness,
  onUpgradeBusiness,
  onHireManager,
  onCustomizeBusiness,
  onUpgradeBusinessFranchise,
  onToggleTimeOfDay,
  onBuyCompanion,
  onSetActiveCompanion,
  onUseHealer,
  onUseTrainer,
  onBuyMerchantItem,
}: FantasyViewProps) {
  const [internalSubTab, setInternalSubTab] = useState<FantasySubTab>('MAP');
  const subTab = selectedSubTab ?? internalSubTab;
  const setSubTab = (next: FantasySubTab) => {
    setInternalSubTab(next);
    onSelectSubTab?.(next);
  };
  const [selectedRegionId, setSelectedRegionId] = useState<string>('ALL');
  const [showAllRegions, setShowAllRegions] = useState<boolean>(false);
  const [infoQuestId, setInfoQuestId] = useState<string | null>(null);
  const [tierFilter, setTierFilter] = useState<TierFilter>('ALL');

  const { player, inventory, lastBattleReport } = save;
  const maxHp = getPlayerMaxHp(player);
  const xpNeeded = getXpToNextLevel(player.heroLevel);
  const heroPower = getHeroPower(player);
  const heroTier = getHeroTier(player.heroLevel);
  const tierMeta = getTierMeta(heroTier);
  const tierLevelProgress = ((player.heroLevel - 1) % ScaleConfig.LEVELS_PER_TIER) + 1;
  const tierProgressPct = Math.min(100, Math.round((tierLevelProgress / ScaleConfig.LEVELS_PER_TIER) * 100));

  const weapon = getEquippedWeapon(player);
  const armor = getEquippedArmor(player);
  const accessory = getEquippedAccessory(player);
  const accLuckPct = getAccessoryLuckBonus(player);
  const bestiaryBonus = getBestiaryBonuses(player);
  const setBonuses = getEquippedSetBonuses(player);
  const companion = getActiveCompanion(player);
  const skillPerks = getSkillMilestoneBonuses(player);
  const craftTierPower = getGearUpgradePowerPerTier(getSkillLevel(player, 'crafting'));
  const totalAttack =
    player.attack +
    (weapon?.power ?? 0) +
    (player.weaponId ? (player.weaponUpgrade ?? 0) * craftTierPower : 0) +
    bestiaryBonus.attackBonus +
    setBonuses.attack +
    (companion?.attackBonus ?? 0) +
    (player.strengthTonicBonus ?? 0);
  const totalDefense =
    player.defense +
    (armor?.power ?? 0) +
    (player.armorId ? (player.armorUpgrade ?? 0) * craftTierPower : 0) +
    bestiaryBonus.defenseBonus +
    setBonuses.defense +
    skillPerks.fitnessDefBonus;
  const healingCount = inventory.find((e) => e.itemId === 'pot_healing')?.quantity ?? 0;
  const mapFragmentCount = inventory.find((e) => e.itemId === 'item_map_fragment')?.quantity ?? 0;

  const isInjured = player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST;
  const hpPct = Math.max(0, Math.min(100, Math.round((player.hp / Math.max(1, maxHp)) * 100)));
  const xpPct = Math.max(0, Math.min(100, Math.round((player.xp / Math.max(1, xpNeeded)) * 100)));
  const freeLimit = ScaleConfig.FREE_REST_DAILY_LIMIT;
  const fieldRestsLeft = freeLimit !== null ? Math.max(0, freeLimit - (player.dailyFieldRestUsed ?? 0)) : null;
  const autoRestEnabled = Boolean(player.autoRestEnabled);
  const autoRestThresholdPct = player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT;

  const lastQuest = player.lastCompletedQuestId
    ? resolveQuestById(player.lastCompletedQuestId, player)
    : null;
  const lastQuestAccess = lastQuest ? getQuestAccessStatus(lastQuest, player) : null;
  const lastQuestCost = lastQuest
    ? player.teleportScrollActive
      ? Math.max(5, Math.ceil(lastQuest.energyCost * 0.5))
      : lastQuest.energyCost
    : 0;
  const canRepeatLast =
    Boolean(lastQuest) &&
    Boolean(lastQuestAccess?.unlocked) &&
    player.energy >= lastQuestCost &&
    !isInjured;

  const targetRegionForDaily =
    selectedRegionId !== 'ALL'
      ? REGIONS.find((r) => r.id === selectedRegionId) ?? REGIONS[0]
      : REGIONS.find((r) => (r.tier ?? 1) === heroTier) ?? REGIONS[0];

  const dynamicQuestsForRegion = targetRegionForDaily
    ? generateRegionDailyQuests(targetRegionForDaily, player.day, player.rebirthCount ?? 0)
    : [];

  const combinedQuestsMap = new Map<string, QuestDefinition>();
  for (const q of QUESTS) {
    if (selectedRegionId === 'ALL' || q.regionId === selectedRegionId) {
      combinedQuestsMap.set(q.id, q);
    }
  }
  for (const dq of dynamicQuestsForRegion) {
    combinedQuestsMap.set(dq.id, dq);
  }
  const visibleQuests = Array.from(combinedQuestsMap.values()).filter(
    (q) => tierFilter === 'ALL' || q.difficulty === tierFilter
  );

  const visibleRegions = showAllRegions
    ? REGIONS
    : REGIONS.filter((r) => player.heroLevel >= r.unlockLevel || (r.tier ?? 1) <= heroTier + 1);

  const bounties = player.bounties ?? [];
  const claimableBounties = bounties.filter((b) => !b.claimed && b.currentCount >= b.targetCount).length;
  const dungeon = player.dungeon;
  const weather = getWeatherMeta(player.weather ?? 'CLEAR');
  const extraWinPct = getPlayerQuestExtraWinBonusPct(player);
  const canRebirth =
    player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL &&
    (player.lastBossClearedTier >= 20 || Boolean(player.regionBossCleared?.reg_tier_20));

  useEffect(() => {
    if (!infoQuestId) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setInfoQuestId(null);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [infoQuestId]);

  return (
    <div className="space-y-4">
      <ScreenTitleHeader
        title="Ekspedisi Pahlawan"
        subtitle={`Tier ${heroTier}/20 (${tierMeta.name}) · Lv ${player.heroLevel}/1000`}
        accentHex="#8b5cf6"
        trailingBadge={`Kekuatan ${formatCompactNumber(heroPower)}`}
      />

      <SubTabChipRow
        items={[
          { id: 'MAP' as FantasySubTab, label: 'Peta & Misi' },
          {
            id: 'HOME' as FantasySubTab,
            label: player.home?.upkeepUnpaid ? 'Rumah (!)' : 'Rumah',
            hasBadge: Boolean(player.home?.upkeepUnpaid),
          },
          { id: 'BUSINESS' as FantasySubTab, label: `Usaha (${(player.businesses ?? []).length}/5)` },
          { id: 'VILLAGE' as FantasySubTab, label: 'Desa & Rekan' },
          {
            id: 'GUILD_DUNGEON' as FantasySubTab,
            label: `Guild & Dungeon (${bounties.filter((b) => !b.claimed).length})`,
            hasBadge: claimableBounties > 0,
          },
        ]}
        selectedId={subTab}
        onSelect={setSubTab}
        accentHex="#8b5cf6"
        activeTextHex="#ffffff"
        ariaLabel="Sub-menu Fantasi"
      />

      {/* Hero Stats Summary Card */}
      <section
        className={`rounded-2xl bg-[#1a1a24] border p-4 sm:p-5 space-y-3.5 ${
          player.streakCosmeticUnlocked ? 'border-[#f59e0b]/45' : 'border-[#8b5cf6]/25'
        }`}
      >
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1 min-w-0 flex-1">
            {(player.rebirthCount > 0 || player.streakCosmeticUnlocked) && (
              <div className="flex flex-wrap items-center gap-2 text-xs font-semibold text-[#f59e0b]">
                {player.rebirthCount > 0 ? (
                  <span className="inline-flex items-center gap-1">
                    <Crown className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                    <span>{player.rebirthTitle}</span>
                  </span>
                ) : (
                  <span className="inline-flex items-center gap-1">
                    <Award className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                    <span>{GameConfig.STREAK_COSMETIC_TITLE}</span>
                  </span>
                )}
              </div>
            )}
            <div className="flex items-center gap-2 text-sm font-mono tabular-nums text-[#e6e2d8]">
              <Sword className="w-4 h-4 text-[#8b5cf6] shrink-0" aria-hidden="true" />
              <span>Kekuatan Tempur: {formatCompactNumber(heroPower)}</span>
            </div>
          </div>

          <button
            type="button"
            disabled={fieldRestsLeft !== null && fieldRestsLeft <= 0}
            onClick={onFieldRest}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#8b5cf6]/20 disabled:opacity-45 border border-[#8b5cf6]/35 text-xs font-semibold text-[#e9d5ff] flex items-center justify-center gap-1.5 whitespace-nowrap shrink-0"
          >
            <Tent className="w-4 h-4 text-[#a78bfa]" aria-hidden="true" />
            <span>
              {fieldRestsLeft !== null
                ? `Istirahat Lapangan (${fieldRestsLeft}/${freeLimit})`
                : 'Istirahat Lapangan (Gratis)'}
            </span>
          </button>
        </div>

        {/* Tier Progress Bar */}
        <div className="space-y-1">
          <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] font-mono text-[#9e9a91]">
            <span className="truncate">
              Progres Tier {heroTier}: {tierMeta.regionTheme}
            </span>
            <span className="shrink-0">
              {tierLevelProgress}/{ScaleConfig.LEVELS_PER_TIER} Lv ({tierProgressPct}%)
            </span>
          </div>
          <div className="h-1.5 rounded-full bg-[#0f0f14] overflow-hidden">
            <div
              className="h-full rounded-full bg-[#f59e0b] transition-[width] duration-200"
              style={{ width: `${tierProgressPct}%` }}
            />
          </div>
        </div>

        {/* HP & XP Bars */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3.5 pt-1">
          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-medium tabular-nums">
              <span className="flex items-center gap-1.5 text-[#cbc6bc]">
                <Heart className="w-3.5 h-3.5 text-[#ef4444]" aria-hidden="true" />
                <span>HP Pahlawan</span>
              </span>
              <span className="font-mono text-[#f3f1ec]">
                {formatCompactNumber(player.hp)}/{formatCompactNumber(maxHp)}
              </span>
            </div>
            <div
              className="h-2 rounded-full bg-[#0f0f14] overflow-hidden"
              role="progressbar"
              aria-label="HP Pahlawan"
              aria-valuenow={player.hp}
              aria-valuemin={0}
              aria-valuemax={maxHp}
            >
              <div
                className="h-full rounded-full transition-[width] duration-200"
                style={{
                  width: `${hpPct}%`,
                  backgroundColor: isInjured ? '#ef4444' : '#8b5cf6',
                }}
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-medium tabular-nums">
              <span className="flex items-center gap-1.5 text-[#cbc6bc]">
                <Sparkles className="w-3.5 h-3.5 text-[#8b5cf6]" aria-hidden="true" />
                <span>Pengalaman (XP)</span>
              </span>
              <span className="font-mono text-[#f3f1ec]">
                {formatCompactNumber(player.xp)}/{formatCompactNumber(xpNeeded)}
              </span>
            </div>
            <div
              className="h-2 rounded-full bg-[#0f0f14] overflow-hidden"
              role="progressbar"
              aria-label="XP Pahlawan"
              aria-valuenow={player.xp}
              aria-valuemin={0}
              aria-valuemax={xpNeeded}
            >
              <div
                className="h-full rounded-full bg-[#8b5cf6]/80 transition-[width] duration-200"
                style={{ width: `${xpPct}%` }}
              />
            </div>
          </div>
        </div>

        {/* Equipped summary */}
        <div className="flex flex-wrap items-center gap-x-3 gap-y-1 text-xs text-[#a8a49c] pt-1 border-t border-white/[0.06] tabular-nums">
          <span>
            Serangan: <strong className="text-[#f3f1ec]">{formatCompactNumber(totalAttack)}</strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Pertahanan: <strong className="text-[#f3f1ec]">{formatCompactNumber(totalDefense)}</strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Senjata:{' '}
            <strong className="text-[#f3f1ec]">
              {weapon ? `${weapon.name}${player.weaponUpgrade ? ` +${player.weaponUpgrade}` : ''}` : 'Belum ada'}
            </strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Zirah:{' '}
            <strong className="text-[#f3f1ec]">
              {armor ? `${armor.name}${player.armorUpgrade ? ` +${player.armorUpgrade}` : ''}` : 'Belum ada'}
            </strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Aksesori: <strong className="text-[#f3f1ec]">{accessory ? accessory.name : 'Belum ada'}</strong>
          </span>
        </div>
      </section>

      {/* Level 1000 Rebirth Panel */}
      {(player.heroLevel >= ScaleConfig.MAX_HERO_LEVEL || player.rebirthCount > 0) && (
        <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/45 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-0.5 min-w-0 flex-1">
            <h2 className="text-sm font-semibold text-[#f59e0b] flex items-center gap-1.5">
              <Crown className="w-4 h-4 shrink-0" aria-hidden="true" />
              <span>Reinkarnasi Abadi (Rebirth #{player.rebirthCount})</span>
            </h2>
            <p className="text-xs text-[#cbc6bc]">
              {canRebirth
                ? `Level 1000 & Kaisar Kosmos telah tercapai! Lakukan Reinkarnasi untuk memulai lagi di Lv 1 dengan +${ScaleConfig.REBIRTH_STAT_BONUS_PCT}% stat permanen kumulatif.`
                : `Bonus permanen aktif: +${(player.rebirthCount ?? 0) * ScaleConfig.REBIRTH_STAT_BONUS_PCT}% stat. Capai Level 1000 & kalahkan Kaisar Kosmos untuk Reinkarnasi berikutnya.`}
            </p>
          </div>
          <button
            type="button"
            disabled={!canRebirth}
            onClick={onPerformRebirth}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold shrink-0 whitespace-nowrap"
          >
            {canRebirth ? 'Lakukan Reinkarnasi' : 'Belum Memenuhi Syarat'}
          </button>
        </section>
      )}

      {/* Rest Warning Banner when injured / defeated */}
      {isInjured && (
        <section
          role="alert"
          className="rounded-2xl bg-[#ef4444]/12 border border-[#ef4444]/35 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
        >
          <div className="flex items-start gap-3 min-w-0 flex-1">
            <AlertCircle className="w-5 h-5 text-[#ef4444] shrink-0 mt-0.5" aria-hidden="true" />
            <div className="space-y-0.5 min-w-0">
              <h2 className="text-sm font-semibold text-[#f3f1ec]">
                Pahlawan Terluka &amp; Harus Istirahat
              </h2>
              <p className="text-sm text-[#e6e2d8]">
                Setelah kekalahan atau HP kritis, gunakan Istirahat Lapangan, minum Ramuan Penyembuh, atau beristirahat di Dunia Nyata.
              </p>
            </div>
          </div>

          <div className="flex flex-wrap items-center gap-2 shrink-0">
            {(fieldRestsLeft === null || fieldRestsLeft > 0) && (
              <button
                type="button"
                onClick={onFieldRest}
                className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold whitespace-nowrap"
              >
                {fieldRestsLeft !== null
                  ? `Istirahat Lapangan (${fieldRestsLeft})`
                  : 'Istirahat Lapangan (Gratis)'}
              </button>
            )}
            {healingCount > 0 && (
              <button
                type="button"
                onClick={onQuickHeal}
                className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold whitespace-nowrap"
              >
                Minum Ramuan ({healingCount})
              </button>
            )}
            <button
              type="button"
              onClick={onGoToRest}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/10 text-[#f3f1ec] text-sm font-semibold whitespace-nowrap"
            >
              Ke Dunia Nyata
            </button>
          </div>
        </section>
      )}

      {subTab === 'MAP' && (
        <>
          {/* Latest Explore Outcome */}
          {lastExploreOutcome && (
            <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/35 p-4 space-y-1">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="text-sm font-semibold text-[#a78bfa] flex items-center gap-1.5 min-w-0">
                  <Compass className="w-4 h-4 shrink-0" aria-hidden="true" />
                  <span className="truncate">Hasil Jelajah: {lastExploreOutcome.title}</span>
                </h2>
                <span className="text-xs font-mono text-[#f59e0b] shrink-0">
                  +{lastExploreOutcome.progressGain}% Peta
                </span>
              </div>
              <p className="text-sm text-[#e6e2d8]">{lastExploreOutcome.description}</p>
            </section>
          )}

          {/* Latest Battle Report */}
          {lastBattleReport && (
            <section
              aria-live="polite"
              className={`rounded-2xl p-4 sm:p-5 border space-y-2.5 ${
                lastBattleReport.won
                  ? 'bg-[#1a1a24] border-[#8b5cf6]/35'
                  : 'bg-[#1a1a24] border-[#ef4444]/35'
              }`}
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="text-base font-semibold text-[#f3f1ec] min-w-0 flex-1 break-words">
                  Laporan Pertempuran: {lastBattleReport.questName}
                </h2>
                <div className="flex flex-wrap items-center gap-2 shrink-0">
                  <button
                    type="button"
                    onClick={onOpenQuickRecovery}
                    className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#4ade80]/15 hover:bg-[#4ade80] border border-[#4ade80]/35 text-xs font-semibold text-[#4ade80] hover:text-[#0f0f14] flex items-center gap-1.5 whitespace-nowrap transition-colors"
                  >
                    <Heart className="w-3.5 h-3.5" aria-hidden="true" />
                    <Zap className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>Pemulihan Cepat</span>
                  </button>
                  <span
                    className={`text-xs font-semibold ${
                      lastBattleReport.won ? 'text-[#a78bfa]' : 'text-[#ef4444]'
                    }`}
                  >
                    {lastBattleReport.won ? 'MENANG' : lastBattleReport.shieldTriggered ? 'TERLINDUNG PERISAI' : 'KALAH'}
                  </span>
                </div>
              </div>

              {lastBattleReport.flavorText && (
                <p className="text-sm text-[#d8d3c9] italic">
                  {lastBattleReport.flavorText}
                </p>
              )}

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                  <div className="text-[#8e8a82] truncate">Kerusakan</div>
                  <div className="text-sm font-semibold text-[#ef4444] truncate">
                    -{formatCompactNumber(lastBattleReport.damageTaken)} HP
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                  <div className="text-[#8e8a82] truncate">XP Didapat</div>
                  <div className="text-sm font-semibold text-[#a78bfa] truncate">
                    +{formatCompactNumber(lastBattleReport.xpGained)} XP
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                  <div className="text-[#8e8a82] truncate">Jarahan</div>
                  <div className="text-sm font-semibold text-[#f59e0b] truncate">
                    {lastBattleReport.lootSummary || (lastBattleReport.lootDropped ? lastBattleReport.lootDropped.name : 'Tidak ada')}
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                  <div className="text-[#8e8a82] truncate">Peluang Menang</div>
                  <div className="text-sm font-semibold text-[#f3f1ec] truncate">{lastBattleReport.winChancePercent}%</div>
                </div>
              </div>

              {lastBattleReport.leveledUp && (
                <p className="text-sm font-semibold text-[#a78bfa]">
                  Naik Level! Pahlawan kini Level {lastBattleReport.newLevel} dan seluruh HP pulih penuh.
                </p>
              )}

              {lastBattleReport.fantasyEventText && (
                <p className="text-sm text-[#d8d3c9] pt-1 border-t border-white/[0.06]">
                  {lastBattleReport.fantasyEventText}
                </p>
              )}
            </section>
          )}

          {/* World Map (20 Scaled Regions) */}
          <section className="space-y-3">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <div className="space-y-0.5 min-w-0 flex-1">
                <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                  <MapIcon className="w-4 h-4 text-[#8b5cf6] shrink-0" aria-hidden="true" />
                  <span>Peta Dunia ({REGIONS.length} Wilayah Tier 1–20)</span>
                </h2>
                <p className="text-xs text-[#9e9a91]">
                  Cuaca: <strong className="text-[#f3f1ec]">{weather.label}</strong> ·{' '}
                  {player.timeOfDay === 'NIGHT' ? 'Malam (+6 sulit, +25% XP)' : 'Siang (Normal)'}
                </p>
              </div>
              <div className="flex flex-wrap items-center gap-2 shrink-0">
                <button
                  type="button"
                  onClick={() => setShowAllRegions((prev) => !prev)}
                  className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.08] text-xs font-semibold text-[#a78bfa] whitespace-nowrap"
                >
                  {showAllRegions ? 'Sesuai Level' : `Semua ${REGIONS.length} Wilayah`}
                </button>
                <button
                  type="button"
                  onClick={onToggleTimeOfDay}
                  className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.08] text-xs font-semibold text-[#e6e2d8] flex items-center gap-1.5 whitespace-nowrap"
                >
                  {player.timeOfDay === 'NIGHT' ? (
                    <Sun className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                  ) : (
                    <Moon className="w-4 h-4 text-[#a78bfa]" aria-hidden="true" />
                  )}
                  <span>{player.timeOfDay === 'NIGHT' ? 'Ubah Siang' : 'Mode Malam'}</span>
                </button>
              </div>
            </div>

            {visibleRegions.length === 0 ? (
              <EmptyStateCard
                icon={MapIcon}
                title="Belum Ada Wilayah Terbuka"
                message="Tingkatkan level pahlawan untuk membuka wilayah ekspedisi baru."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {visibleRegions.map((region) => {
                  const unlocked = player.heroLevel >= region.unlockLevel;
                  const progress = player.regionProgress?.[region.id] ?? 0;
                  const rep = player.regionReputation?.[region.id] ?? 0;
                  const repClaimed = Boolean(player.regionRepMilestonesClaimed?.[region.id]);
                  const repReady = rep >= GameConfig.REGION_REP_MILESTONE && !repClaimed;
                  const hiddenRevealed = Boolean(player.revealedHiddenRegions?.[region.id]) || progress >= 60;
                  const bossCleared = player.regionBossCleared?.[region.id] ?? false;
                  const bossReady = unlocked && progress >= 100;
                  const canExplore = unlocked && player.energy >= region.exploreEnergyCost;
                  const canChallengeBoss = bossReady && !isInjured && player.energy >= 25;
                  const isFiltered = selectedRegionId === region.id;
                  const matNames = region.materialIds.map((id) => resolveItemById(id)?.name ?? id).join(', ');

                  return (
                    <div
                      key={region.id}
                      className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                        isFiltered ? 'border-[#8b5cf6]/60' : 'border-white/[0.07]'
                      }`}
                    >
                      <div className="space-y-2">
                        <div className="flex flex-wrap items-center justify-between gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0 flex-1">
                            {!unlocked && <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />}
                            <span className="truncate">
                              {region.tier ? `T${region.tier} · ` : ''}
                              {region.name}
                            </span>
                          </h3>
                          <span className="text-xs font-mono text-[#a78bfa] shrink-0">
                            Lv {region.unlockLevel}+ · Rep {rep}
                          </span>
                        </div>

                        <p className="text-xs text-[#a8a49c]">{region.subtitle}</p>
                        <p className="text-xs text-[#9e9a91]">
                          Bahan Bengkel: <span className="text-[#f59e0b]">{matNames}</span>
                        </p>

                        {/* Region Exploration Progress 0-100% */}
                        <div className="space-y-1">
                          <div className="flex justify-between text-[11px] font-mono text-[#cbc6bc]">
                            <span>Eksplorasi Wilayah</span>
                            <span>{progress}%</span>
                          </div>
                          <div className="h-1.5 rounded-full bg-[#0f0f14] overflow-hidden">
                            <div
                              className="h-full rounded-full bg-[#8b5cf6] transition-[width] duration-200"
                              style={{ width: `${progress}%` }}
                            />
                          </div>
                        </div>

                        {/* 6 Region Locations */}
                        {unlocked && region.locations && region.locations.length > 0 && (
                          <div className="pt-1 space-y-1.5">
                            <div className="flex flex-wrap items-center justify-between gap-2 text-[11px] text-[#9e9a91]">
                              <span className="flex items-center gap-1">
                                <MapPin className="w-3 h-3 text-[#a78bfa]" aria-hidden="true" />
                                <span>Lokasi Jelajah (6 Titik):</span>
                              </span>
                              {mapFragmentCount > 0 && !hiddenRevealed && (
                                <button
                                  type="button"
                                  onClick={() => onUseMapFragment(region.id)}
                                  className="min-h-[48px] px-2.5 rounded-xl bg-[#f59e0b]/15 text-xs font-semibold text-[#f59e0b] hover:bg-[#f59e0b]/25"
                                >
                                  Pakai Peta Rahasia ({mapFragmentCount})
                                </button>
                              )}
                            </div>
                            <div className="grid grid-cols-1 min-[360px]:grid-cols-2 gap-1.5">
                              {region.locations.map((loc) => {
                                const locLocked = Boolean(loc.isHidden) && !hiddenRevealed;
                                const visited = Boolean(player.visitedLocations?.[loc.id]);
                                const canVisit = !locLocked && player.energy >= loc.energyCost;
                                return (
                                  <button
                                    key={loc.id}
                                    type="button"
                                    disabled={!canVisit}
                                    onClick={() => onVisitLocation(region.id, loc.id)}
                                    title={loc.description}
                                    className={`press-scale min-h-[48px] text-left px-2.5 py-2 rounded-xl border text-[11px] leading-tight transition-colors ${
                                      locLocked
                                        ? 'bg-[#0f0f14]/60 border-white/[0.04] text-[#7c7870]'
                                        : visited
                                          ? 'bg-[#0f0f14] border-[#8b5cf6]/35 text-[#cbc6bc] hover:bg-[#242433]'
                                          : 'bg-[#0f0f14] border-white/[0.08] text-[#f3f1ec] hover:border-[#8b5cf6]/60'
                                    }`}
                                  >
                                    <div className="font-medium truncate">
                                      {locLocked ? 'Rahasia (60%+)' : loc.name}
                                    </div>
                                    <div className="font-mono text-[10px] text-[#9e9a91]">
                                      -{loc.energyCost} En {visited ? '· Dikunjungi' : ''}
                                    </div>
                                  </button>
                                );
                              })}
                            </div>
                          </div>
                        )}
                      </div>

                      <div className="flex flex-wrap items-center gap-2">
                        <button
                          type="button"
                          disabled={!canExplore}
                          onClick={() => onExploreRegion(region.id)}
                          className="press-scale min-h-[48px] flex-1 px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] disabled:opacity-45 text-white text-xs font-semibold whitespace-nowrap"
                        >
                          {!unlocked ? `Buka Lv ${region.unlockLevel}` : `Jelajahi (-${region.exploreEnergyCost} En)`}
                        </button>

                        {repReady && (
                          <button
                            type="button"
                            onClick={() => onClaimRepMilestone(region.id)}
                            className="press-scale min-h-[48px] px-3 py-2 rounded-xl bg-[#4ade80]/20 hover:bg-[#4ade80] text-[#4ade80] hover:text-[#0f0f14] border border-[#4ade80]/40 text-xs font-semibold whitespace-nowrap"
                          >
                            Klaim Rep 50
                          </button>
                        )}

                        {bossReady && (
                          <button
                            type="button"
                            disabled={!canChallengeBoss}
                            onClick={() => onChallengeRegionalBoss(region.id)}
                            className="press-scale min-h-[48px] flex-1 px-3 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold whitespace-nowrap"
                          >
                            {bossCleared ? `Lawan Ulang ${region.bossName}` : `Bos: ${region.bossName}`}
                          </button>
                        )}

                        <button
                          type="button"
                          onClick={() => setSelectedRegionId(isFiltered ? 'ALL' : region.id)}
                          className={`press-scale min-h-[48px] px-3 py-2 rounded-xl border text-xs font-semibold whitespace-nowrap ${
                            isFiltered
                              ? 'bg-[#8b5cf6]/20 border-[#8b5cf6] text-[#f3f1ec]'
                              : 'bg-[#0f0f14] border-white/[0.08] text-[#cbc6bc]'
                          }`}
                        >
                          {isFiltered ? 'Semua Misi' : 'Lihat Misi'}
                        </button>
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>

          {/* Quest List (Static + Procedural Tier Quests + Auto-Run) */}
          <section className="space-y-3">
            <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0">
                <Swords className="w-4 h-4 text-[#8b5cf6] shrink-0" aria-hidden="true" />
                <span className="truncate">
                  Daftar Misi ({visibleQuests.length})
                  {selectedRegionId !== 'ALL'
                    ? ` · ${REGIONS.find((r) => r.id === selectedRegionId)?.name ?? ''}`
                    : ` · Misi Harian Tier ${heroTier}`}
                </span>
              </h2>

              <div className="flex flex-wrap items-center gap-2">
                <div className="flex items-center gap-1.5 rounded-xl bg-[#1a1a24] border border-white/[0.08] p-1 text-xs">
                  <button
                    type="button"
                    role="switch"
                    aria-checked={autoRestEnabled}
                    onClick={() => onSetAutoRest(!autoRestEnabled, autoRestThresholdPct)}
                    className={`min-h-[48px] px-3 rounded-lg font-semibold transition-colors whitespace-nowrap ${
                      autoRestEnabled
                        ? 'bg-[#4ade80] text-[#0f0f14]'
                        : 'bg-[#0f0f14] text-[#a8a49c] hover:text-[#f3f1ec]'
                    }`}
                  >
                    Auto-istirahat: {autoRestEnabled ? 'Aktif' : 'Nonaktif'}
                  </button>
                  <select
                    aria-label="Ambang auto-istirahat HP/Energi"
                    value={autoRestThresholdPct}
                    onChange={(e) => onSetAutoRest(autoRestEnabled, Number(e.target.value))}
                    className="min-h-[48px] bg-[#0f0f14] text-[#f3f1ec] border border-white/[0.08] rounded-lg px-2 text-xs font-mono"
                  >
                    <option value={25}>&lt;25%</option>
                    <option value={35}>&lt;35%</option>
                    <option value={50}>&lt;50%</option>
                  </select>
                </div>

                {lastQuest && (
                  <button
                    type="button"
                    disabled={!canRepeatLast}
                    onClick={() => onRunQuest(lastQuest.id)}
                    className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] disabled:opacity-45 text-[#f3f1ec] hover:text-white text-xs font-semibold flex items-center gap-1.5 whitespace-nowrap"
                  >
                    <RotateCw className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                    <span className="truncate max-w-[180px]">Ulangi: {lastQuest.name}</span>
                  </button>
                )}
              </div>
            </div>

            {/* Tier filter */}
            <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
              {(
                [
                  { id: 'ALL', label: 'Semua' },
                  { id: 'EASY', label: 'Mudah' },
                  { id: 'NORMAL', label: 'Normal' },
                  { id: 'HARD', label: 'Sulit' },
                  { id: 'ELITE', label: 'Elit' },
                  { id: 'BOSS', label: 'Bos' },
                ] as Array<{ id: TierFilter; label: string }>
              ).map((t) => (
                <button
                  key={t.id}
                  type="button"
                  onClick={() => setTierFilter(t.id)}
                  className={`press-scale min-h-[48px] px-3.5 py-2 rounded-xl border text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                    tierFilter === t.id
                      ? 'bg-[#8b5cf6] border-[#8b5cf6] text-white'
                      : 'bg-[#1a1a24] border-white/[0.07] text-[#a8a49c] hover:text-[#f3f1ec]'
                  }`}
                >
                  {t.label}
                </button>
              ))}
            </div>

            {visibleQuests.length === 0 ? (
              <EmptyStateCard
                icon={Swords}
                title="Tidak Ada Misi Sesuai Filter"
                message="Coba ganti filter tingkat kesulitan atau tampilkan seluruh wilayah."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {visibleQuests.map((quest) => {
                  const isBoss = quest.difficulty === 'BOSS';
                  const access = getQuestAccessStatus(quest, player);
                  const levelUnlocked = access.unlocked;
                  const targetDiff = getQuestTargetDifficulty(quest, player);
                  const suggestedMinPower = getQuestSuggestedMinPower(quest, player);
                  const hasPotionBonus = player.activePotionAttackBonus > 0;
                  const winChance = Math.round(
                    calculateWinChance(
                      heroPower,
                      targetDiff,
                      hasPotionBonus,
                      accLuckPct,
                      extraWinPct
                    ) * 100
                  );
                  const effectiveEnergyCost = player.teleportScrollActive
                    ? Math.max(5, Math.ceil(quest.energyCost * 0.5))
                    : quest.energyCost;
                  const hasEnergy = player.energy >= effectiveEnergyCost;
                  const canLaunch = levelUnlocked && hasEnergy && !isInjured;
                  const isInfoOpen = infoQuestId === quest.id;
                  const powerDeficit = Math.max(0, suggestedMinPower - heroPower);

                  const commonDropNames = quest.lootPool
                    .map((id) => resolveItemById(id)?.name ?? id)
                    .join(', ');
                  const rareDropName = quest.rareDropId
                    ? resolveItemById(quest.rareDropId)?.name ?? quest.rareDropId
                    : null;

                  return (
                    <div
                      key={quest.id}
                      className={`relative rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-4 ${
                        isBoss && levelUnlocked ? 'border-[#8b5cf6]/50' : 'border-white/[0.07]'
                      }`}
                    >
                      <div className="space-y-1.5">
                        <div className="flex items-center justify-between gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0 flex-1">
                            {isBoss ? (
                              <Crown className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                            ) : !levelUnlocked ? (
                              <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />
                            ) : null}
                            <span className="truncate">{quest.name}</span>
                          </h3>

                          <div className="flex items-center gap-1.5 shrink-0">
                            <span className="text-xs font-mono tabular-nums text-[#a78bfa]">
                              Peluang {winChance}%
                            </span>
                            <button
                              type="button"
                              onClick={() => setInfoQuestId(isInfoOpen ? null : quest.id)}
                              aria-label={`Info kekuatan minimum ${quest.name}`}
                              aria-expanded={isInfoOpen}
                              title="Info kekuatan minimum"
                              className="press-scale min-w-[48px] min-h-[48px] rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#cbc6bc] hover:text-[#a78bfa]"
                            >
                              <Info className="w-4 h-4" aria-hidden="true" />
                            </button>
                          </div>
                        </div>

                        {(quest.chainId || quest.isDaily || quest.isHidden || (quest.tier && quest.tier > 1)) && (
                          <div className="flex flex-wrap items-center gap-2 text-[11px] font-semibold">
                            {quest.tier && quest.tier > 1 && (
                              <span className="text-[#a78bfa]">Tier {quest.tier}</span>
                            )}
                            {quest.chainId && (
                              <span className="text-[#38bdf8]">Rantai Langkah {quest.chainStep}/3</span>
                            )}
                            {quest.isDaily && (
                              <span className="text-[#f59e0b]">
                                Misi Harian {access.completedToday ? '(Selesai Hari Ini)' : '(+Bonus Uang)'}
                              </span>
                            )}
                            {quest.isHidden && (
                              <span className="text-[#c084fc]">Misi Rahasia</span>
                            )}
                          </div>
                        )}

                        {isInfoOpen && (
                          <div
                            role="region"
                            aria-label={`Saran kekuatan ${quest.name}`}
                            className="rounded-2xl bg-[#0f0f14] border border-[#8b5cf6]/45 p-3 space-y-1.5 text-xs"
                          >
                            <div className="flex items-center justify-between gap-2">
                              <span className="font-semibold text-[#a78bfa]">Saran Kekuatan Misi</span>
                              <button
                                type="button"
                                onClick={() => setInfoQuestId(null)}
                                aria-label={`Tutup info ${quest.name}`}
                                className="min-w-[48px] min-h-[48px] -my-2 -mr-2 rounded-xl hover:bg-white/10 flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec]"
                              >
                                <X className="w-4 h-4" aria-hidden="true" />
                              </button>
                            </div>
                            <p className="text-[#e6e2d8]">
                              Kekuatan minimum disarankan:{' '}
                              <strong className="font-mono text-[#f59e0b]">{formatCompactNumber(suggestedMinPower)}</strong>{' '}
                              (peluang ≥50%; ideal <strong className="font-mono text-[#a78bfa]">{formatCompactNumber(targetDiff)}</strong> untuk 75%).
                            </p>
                            <p className="text-[#9e9a91]">
                              Musuh: {quest.enemies} · Kekuatanmu:{' '}
                              <strong className="font-mono text-[#f3f1ec]">{formatCompactNumber(heroPower)}</strong>{' '}
                              {powerDeficit > 0 ? `(butuh +${formatCompactNumber(powerDeficit)} lagi)` : '(memenuhi syarat)'}
                            </p>
                            <p className="text-[#9e9a91]">
                              Jarahan: {commonDropNames}
                              {rareDropName ? ` · Langka (${Math.round((quest.rareDropChance ?? 0.07) * 100)}%): ${rareDropName}` : ''}
                            </p>
                          </div>
                        )}

                        <p className="text-sm text-[#a8a49c]">{quest.subtitle}</p>

                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                          {TIER_LABELS[quest.difficulty]} · Rek. Lv {quest.recommendedLevel} · -{effectiveEnergyCost} Energi · +{formatCompactNumber(quest.xpReward)} XP
                        </p>
                      </div>

                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          disabled={!canLaunch}
                          onClick={() => onRunQuest(quest.id)}
                          className="press-scale min-h-[48px] flex-1 px-4 py-2.5 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-sm font-semibold flex items-center justify-center gap-2 whitespace-nowrap"
                        >
                          <Shield className="w-4 h-4 shrink-0" aria-hidden="true" />
                          <span className="truncate">
                            {!levelUnlocked
                              ? access.reason ?? `Buka di Level ${quest.unlockLevel}`
                              : isInjured
                                ? 'Butuh Istirahat'
                                : !hasEnergy
                                  ? 'Energi Kurang'
                                  : 'Mulai Misi'}
                          </span>
                        </button>

                        {levelUnlocked && !isBoss && (
                          <button
                            type="button"
                            disabled={!canLaunch && !autoRestEnabled}
                            onClick={() => onAutoRunQuest(quest.id, 5)}
                            title="Jalankan otomatis hingga 5 kali beruntun"
                            className="press-scale min-h-[48px] min-w-[48px] px-3.5 py-2.5 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-[#e6e2d8] text-xs font-semibold flex items-center justify-center gap-1 whitespace-nowrap shrink-0"
                          >
                            <FastForward className="w-3.5 h-3.5" aria-hidden="true" />
                            <span>5×</span>
                          </button>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </>
      )}

      {subTab === 'HOME' && (
        <FantasyHomeSection
          save={save}
          onBuyHome={onBuyHome}
          onUpgradeRoom={onUpgradeRoom}
          onBuyFurniture={onBuyFurniture}
          onCustomizeHome={onCustomizeHome}
          onPayHomeUpkeep={onPayHomeUpkeep}
          onUpgradeHomeLuxury={onUpgradeHomeLuxury}
        />
      )}

      {subTab === 'BUSINESS' && (
        <FantasyBusinessSection
          save={save}
          onBuildBusiness={onBuildBusiness}
          onUpgradeBusiness={onUpgradeBusiness}
          onHireManager={onHireManager}
          onCustomizeBusiness={onCustomizeBusiness}
          onUpgradeBusinessFranchise={onUpgradeBusinessFranchise}
        />
      )}

      {subTab === 'VILLAGE' && (
        <FantasyVillageSection
          save={save}
          onToggleTimeOfDay={onToggleTimeOfDay}
          onBuyCompanion={onBuyCompanion}
          onSetActiveCompanion={onSetActiveCompanion}
          onUseHealer={onUseHealer}
          onUseTrainer={onUseTrainer}
          onBuyMerchantItem={onBuyMerchantItem}
        />
      )}

      {subTab === 'GUILD_DUNGEON' && (
        <div className="space-y-6">
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <ScrollText className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
                <span>Papan Tugas Guild Harian (Hari ke-{player.day})</span>
              </h2>
              <span className="text-xs text-[#9e9a91]">3 buruan baru setiap hari</span>
            </div>

            {bounties.length === 0 ? (
              <EmptyStateCard
                icon={ScrollText}
                title="Belum Ada Buruan Guild"
                message="Daftar buruan harian akan muncul kembali saat memasuki hari baru."
              />
            ) : (
              <div className="space-y-3">
                {bounties.map((bounty) => {
                  const pct = Math.min(100, Math.round((bounty.currentCount / bounty.targetCount) * 100));
                  const canClaim = !bounty.claimed && bounty.currentCount >= bounty.targetCount;
                  const rewardItemName = bounty.rewardItemId
                    ? resolveItemById(bounty.rewardItemId)?.name ?? bounty.rewardItemId
                    : null;

                  return (
                    <div
                      key={bounty.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-4"
                    >
                      <div className="space-y-2 flex-1 min-w-0">
                        <div className="flex items-center justify-between gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] min-w-0 truncate">{bounty.title}</h3>
                          <span className="text-xs font-mono text-[#a78bfa] tabular-nums shrink-0">
                            {bounty.currentCount}/{bounty.targetCount}
                          </span>
                        </div>
                        <p className="text-sm text-[#a8a49c]">{bounty.description}</p>
                        <p className="text-xs font-mono text-[#f59e0b]">
                          Hadiah: {formatCompactRupiah(bounty.rewardMoney)} · +{formatCompactNumber(bounty.rewardXp)} XP
                          {rewardItemName ? ` · +1 ${rewardItemName}` : ''}
                        </p>
                        <div className="h-1.5 rounded-full bg-[#0f0f14] overflow-hidden">
                          <div className="h-full rounded-full bg-[#8b5cf6]" style={{ width: `${pct}%` }} />
                        </div>
                      </div>

                      <button
                        type="button"
                        disabled={!canClaim}
                        onClick={() => onClaimBounty(bounty.id)}
                        className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-sm font-semibold shrink-0 whitespace-nowrap"
                      >
                        {bounty.claimed ? 'Sudah Diklaim' : canClaim ? 'Klaim Hadiah' : 'Belum Selesai'}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </section>

          {/* 3-Floor Dungeon Run */}
          <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/35 p-4 sm:p-5 space-y-4">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <div className="space-y-1 min-w-0 flex-1">
                <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                  <Flame className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                  <span>Ekspedisi Dungeon (3 Lantai)</span>
                </h2>
                <p className="text-sm text-[#a8a49c]">
                  Taklukkan hingga 3 lantai beruntun. Setelah menang di tiap lantai, pilih lanjut atau mundur sambil membawa seluruh jarahan!
                </p>
              </div>
              {dungeon.active && (
                <span className="text-xs font-mono font-bold text-[#a78bfa] shrink-0">
                  Lantai {dungeon.floor}/{dungeon.maxFloors}
                </span>
              )}
            </div>

            {dungeon.lastFloorText && (
              <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3 text-sm text-[#e6e2d8]">
                {dungeon.lastFloorText}
              </div>
            )}

            {!dungeon.active ? (
              <button
                type="button"
                disabled={isInjured || player.energy < GameConfig.DUNGEON_START_ENERGY}
                onClick={onStartDungeon}
                className="press-scale min-h-[48px] px-5 py-3 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-sm font-semibold"
              >
                Masuk Dungeon Lantai 1 (-{GameConfig.DUNGEON_START_ENERGY} Energi)
              </button>
            ) : (
              <div className="space-y-3">
                <div className="grid grid-cols-1 min-[360px]:grid-cols-3 gap-2 text-xs font-mono tabular-nums">
                  <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                    <div className="text-[#8e8a82] truncate">Uang Terkumpul</div>
                    <div className="text-sm font-semibold text-[#f59e0b] truncate">
                      {formatCompactRupiah(dungeon.accumulatedMoney)}
                    </div>
                  </div>
                  <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                    <div className="text-[#8e8a82] truncate">XP Terkumpul</div>
                    <div className="text-sm font-semibold text-[#a78bfa] truncate">
                      +{formatCompactNumber(dungeon.accumulatedXp)} XP
                    </div>
                  </div>
                  <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                    <div className="text-[#8e8a82] truncate">Jarahan</div>
                    <div className="text-sm font-semibold text-[#f3f1ec] truncate">
                      {dungeon.accumulatedLootIds.length} buah
                    </div>
                  </div>
                </div>

                <div className="flex flex-col sm:flex-row flex-wrap items-stretch sm:items-center gap-2.5">
                  <button
                    type="button"
                    disabled={isInjured || player.energy < GameConfig.DUNGEON_STEP_ENERGY}
                    onClick={onContinueDungeon}
                    className="press-scale min-h-[48px] flex-1 px-4 py-2.5 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-sm font-semibold whitespace-nowrap"
                  >
                    Lanjut Lantai {dungeon.floor + 1} (-{GameConfig.DUNGEON_STEP_ENERGY} Energi)
                  </button>
                  <button
                    type="button"
                    onClick={onRetreatDungeon}
                    className="press-scale min-h-[48px] flex-1 px-4 py-2.5 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold whitespace-nowrap"
                  >
                    Mundur &amp; Simpan Jarahan
                  </button>
                </div>
              </div>
            )}
          </section>

          {/* Bestiary */}
          <section className="space-y-3">
            <div className="flex items-center justify-between">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <BookOpen className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
                <span>Bestiary &amp; Bonus Pencapaian Monster</span>
              </h2>
            </div>

            {BESTIARY_MILESTONES.length === 0 ? (
              <EmptyStateCard
                icon={BookOpen}
                title="Bestiary Belum Tersedia"
                message="Belum ada catatan monster terdaftar."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {BESTIARY_MILESTONES.map((milestone) => {
                  const kills = player.bestiary?.[milestone.enemyType as EnemyType] ?? 0;
                  const unlocked = Boolean(player.bestiaryMilestones?.[milestone.id]);
                  const pct = Math.min(100, Math.round((kills / milestone.targetKills) * 100));

                  return (
                    <div
                      key={milestone.id}
                      className={`rounded-2xl bg-[#1a1a24] border p-4 space-y-2 ${
                        unlocked ? 'border-[#8b5cf6]/50' : 'border-white/[0.07]'
                      }`}
                    >
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0">
                          <Skull className="w-4 h-4 text-[#a78bfa] shrink-0" aria-hidden="true" />
                          <span className="truncate">{ENEMY_LABELS[milestone.enemyType]}</span>
                        </h3>
                        <span className="text-xs font-mono text-[#cbc6bc] tabular-nums shrink-0">
                          {formatCompactNumber(kills)} dikalahkan
                        </span>
                      </div>
                      <p className="text-xs text-[#a8a49c]">
                        Target {milestone.label} ({Math.min(kills, milestone.targetKills)}/{milestone.targetKills}):{' '}
                        <strong className={unlocked ? 'text-[#a78bfa]' : 'text-[#f3f1ec]'}>{milestone.bonusText}</strong>
                      </p>
                      <div className="h-1.5 rounded-full bg-[#0f0f14] overflow-hidden">
                        <div className="h-full rounded-full bg-[#8b5cf6]" style={{ width: `${pct}%` }} />
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </div>
      )}
    </div>
  );
}
