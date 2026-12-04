import { useState } from 'react';
import {
  Anvil,
  Award,
  BookOpen,
  Briefcase,
  ChefHat,
  Coffee,
  Dumbbell,
  Flame,
  Hammer,
  Lock,
  Moon,
  ShoppingBag,
  Sparkles,
  Store,
  Sun,
  Tag,
  TrendingDown,
  TrendingUp,
} from 'lucide-react';
import {
  GameConfig,
  ITEMS,
  ITEM_RARITY_META,
  JOBS,
  REAL_ACTIVITIES,
  RECOVERY_ACTIONS,
  SKILLS,
  WORKSHOP_RECIPES,
} from '../game/config';
import {
  formatCompactNumber,
  formatCompactRupiah,
  getCareerRankMeta,
  getDailyMarketDeals,
  getEffectiveLootSellValue,
  getEffectiveMarketDealPrice,
  getEnergyCrystalPrice,
  getEquippedArmor,
  getEquippedWeapon,
  getGearUpgradePowerPerTier,
  getGearUpgradeSpec,
  getHeroTier,
  getMealFocusWinBonusPct,
  getNegotiationBonusPct,
  getOnlinePriceInfo,
  getOwnedBusinessPerks,
  getSkillLevel,
  getSkillMilestoneBonuses,
  getSkillXpToNextLevel,
  getTierMeta,
  getTierShopStock,
  resolveItemById,
} from '../game/engine';
import type { GameSaveData, Item } from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';
import { RealWorldExtrasSection } from './RealWorldExtrasSection';
import { ScreenTitleHeader } from './ScreenTitleHeader';
import { SubTabChipRow } from './SubTabChipRow';

export type RealSubTab = 'DAILY' | 'SKILLS' | 'MARKET' | 'SOCIAL';
type ShopCategory = 'tier_stock' | 'weapon' | 'armor' | 'accessory' | 'consumable' | 'food';

interface RealWorldViewProps {
  save: GameSaveData;
  selectedSubTab?: RealSubTab;
  onSelectSubTab?: (sub: RealSubTab) => void;
  onJob: (jobId: string) => void;
  onRecovery: (actionId: string) => void;
  onAdvanceDay: () => void;
  onBuyItem: (itemId: string) => void;
  onSellItem: (itemId: string, sellAll: boolean) => void;
  onPerformActivity: (activityId: string) => void;
  onCraftRecipe: (recipeId: string) => void;
  onUpgradeGear: (slot: 'weapon' | 'armor') => void;
  onBuyMarketDeal: (itemId: string) => void;
  onSellOnline: (itemId: string, sellAll: boolean) => void;
  onDepositBank: (amount: number) => void;
  onWithdrawBank: (amount: number) => void;
  onChatFriend: (friendId: 'cook' | 'smith' | 'merchant') => void;
  onClaimWeekend: (mode: 'REST_BONUS' | 'MARKET_FESTIVAL') => void;
  onClaimQuickTask: (taskId: string) => void;
  onPromoteCareer: () => void;
  onDonateCharity: (amount: number) => void;
}

export function RealWorldView({
  save,
  selectedSubTab,
  onSelectSubTab,
  onJob,
  onRecovery,
  onAdvanceDay,
  onBuyItem,
  onSellItem,
  onPerformActivity,
  onCraftRecipe,
  onUpgradeGear,
  onBuyMarketDeal,
  onSellOnline,
  onDepositBank,
  onWithdrawBank,
  onChatFriend,
  onClaimWeekend,
  onClaimQuickTask,
  onPromoteCareer,
  onDonateCharity,
}: RealWorldViewProps) {
  const [internalSubTab, setInternalSubTab] = useState<RealSubTab>('DAILY');
  const subTab = selectedSubTab ?? internalSubTab;
  const setSubTab = (next: RealSubTab) => {
    setInternalSubTab(next);
    onSelectSubTab?.(next);
  };
  const [shopCategory, setShopCategory] = useState<ShopCategory>('tier_stock');
  const [jobCategory, setJobCategory] = useState<string>('ALL');
  const { player, inventory } = save;

  const heroTier = getHeroTier(player.heroLevel);
  const tierMeta = getTierMeta(heroTier);
  const tierShopItems = getTierShopStock(player.heroLevel, player.day);
  const careerMeta = getCareerRankMeta(player.careerRank ?? 1);

  const staticShopItems = ITEMS.filter((item) => {
    if (item.price <= 0) return false;
    if (shopCategory === 'consumable') {
      return item.type === 'potion' || item.type === 'scroll';
    }
    return item.type === shopCategory;
  });
  const shopItems = shopCategory === 'tier_stock' ? tierShopItems : staticShopItems;

  const lootEntries = inventory
    .map((entry) => ({ entry, item: resolveItemById(entry.itemId) }))
    .filter((pair): pair is { entry: { itemId: string; quantity: number }; item: Item } =>
      Boolean(pair.item && pair.item.type === 'loot' && pair.entry.quantity > 0)
    );

  const onlineEntries = inventory
    .map((entry) => ({ entry, item: resolveItemById(entry.itemId) }))
    .filter((pair): pair is { entry: { itemId: string; quantity: number }; item: Item } =>
      Boolean(pair.item && (pair.item.type === 'loot' || pair.item.type === 'material') && pair.entry.quantity > 0)
    );

  const ownedCount = (id: string) => inventory.find((e) => e.itemId === id)?.quantity ?? 0;

  const streakPct = Math.min(100, Math.round((player.dailyStreak / GameConfig.STREAK_THRESHOLD_DAYS) * 100));
  const actedToday = player.lastActionDay === player.day;
  const dailyDeals = getDailyMarketDeals(player.day);
  const negotiationPct = getNegotiationBonusPct(player);
  const equippedWeapon = getEquippedWeapon(player);
  const equippedArmor = getEquippedArmor(player);
  const weaponUpgradeSpec = getGearUpgradeSpec(player, 'weapon');
  const armorUpgradeSpec = getGearUpgradeSpec(player, 'armor');

  const skillPerks = getSkillMilestoneBonuses(player);
  const bizPerks = getOwnedBusinessPerks(player);
  const claimableTaskCount = (player.quickTasks ?? []).filter(
    (t) => !t.claimed && t.currentCount >= t.targetCount
  ).length;
  const unclaimedTaskCount = (player.quickTasks ?? []).filter((t) => !t.claimed).length;

  const jobCategories = ['ALL', ...Array.from(new Set(JOBS.map((j) => j.category ?? 'Umum')))];
  const visibleJobs = JOBS.filter((j) => jobCategory === 'ALL' || (j.category ?? 'Umum') === jobCategory);

  return (
    <div className="space-y-4">
      <ScreenTitleHeader
        title="Dunia Nyata"
        subtitle={`Hari ke-${player.day} · ${careerMeta.title}`}
        accentHex="#f59e0b"
        trailingBadge={`Gaji ×${careerMeta.payMultiplier.toFixed(2)}`}
      />

      <SubTabChipRow
        items={[
          { id: 'DAILY' as RealSubTab, label: 'Harian & Toko' },
          { id: 'SKILLS' as RealSubTab, label: 'Keahlian & Bengkel' },
          { id: 'MARKET' as RealSubTab, label: 'Pasar & Bank' },
          {
            id: 'SOCIAL' as RealSubTab,
            label: `Sosial & Tugas (${unclaimedTaskCount})`,
            hasBadge: claimableTaskCount > 0,
          },
        ]}
        selectedId={subTab}
        onSelect={setSubTab}
        accentHex="#f59e0b"
        activeTextHex="#0f0f14"
        ariaLabel="Sub-menu Dunia Nyata"
      />

      {/* Next Day CTA + Streak Card */}
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <p className="text-xs sm:text-sm text-[#a8a49c] min-w-0 flex-1 leading-relaxed">
            Cari penghasilan, naikkan peringkat karier, latih keahlian nyata, dan tempa bekal hingga Tier 20.
          </p>
          <button
            type="button"
            onClick={onAdvanceDay}
            className="press-scale min-h-[48px] px-5 py-2.5 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] font-semibold text-sm flex items-center justify-center gap-2 shrink-0 whitespace-nowrap"
          >
            <Sun className="w-4 h-4" aria-hidden="true" />
            <span>Hari Berikutnya</span>
          </button>
        </div>

        {/* Daily Login Streak */}
        <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3 space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
            <span className="flex items-center gap-1.5 font-semibold text-[#f3f1ec] tabular-nums">
              <Flame className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span>
                Runtun Harian: {player.dailyStreak}/{GameConfig.STREAK_THRESHOLD_DAYS} Hari
              </span>
            </span>
            <span className="text-[11px] text-[#a8a49c]">
              {player.streakCosmeticUnlocked ? (
                <span className="inline-flex items-center gap-1 text-[#f59e0b] font-medium">
                  <Award className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                  <span>{GameConfig.STREAK_COSMETIC_TITLE} · +{GameConfig.STREAK_ENERGY_BONUS} Energi/hr</span>
                </span>
              ) : actedToday ? (
                'Aksi hari ini tercatat · lanjutkan besok'
              ) : (
                'Lakukan min. 1 aksi hari ini'
              )}
            </span>
          </div>
          <div
            className="h-1.5 rounded-full bg-[#1a1a24] overflow-hidden"
            role="progressbar"
            aria-label="Progres runtun harian"
            aria-valuenow={Math.min(player.dailyStreak, GameConfig.STREAK_THRESHOLD_DAYS)}
            aria-valuemin={0}
            aria-valuemax={GameConfig.STREAK_THRESHOLD_DAYS}
          >
            <div
              className="h-full rounded-full bg-[#f59e0b] transition-[width] duration-200"
              style={{ width: `${streakPct}%` }}
            />
          </div>
        </div>
      </section>

      <RealWorldExtrasSection save={save} mode="WEEKEND" onClaimWeekend={onClaimWeekend} />

      {subTab === 'DAILY' && (
        <>
          <RealWorldExtrasSection save={save} mode="CAREER" onPromoteCareer={onPromoteCareer} />

          {/* Jobs */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Briefcase className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                <span>Pekerjaan Harian ({visibleJobs.length})</span>
              </h2>
              <span className="text-xs text-[#9e9a91] tabular-nums">
                Energi: {player.energy} · Gaji ×{careerMeta.payMultiplier.toFixed(2)}
              </span>
            </div>

            <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
              {jobCategories.map((cat) => (
                <button
                  key={cat}
                  type="button"
                  onClick={() => setJobCategory(cat)}
                  className={`press-scale min-h-[48px] px-3.5 py-2 rounded-xl border text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                    jobCategory === cat
                      ? 'bg-[#f59e0b] border-[#f59e0b] text-[#0f0f14]'
                      : 'bg-[#1a1a24] border-white/[0.07] text-[#a8a49c] hover:text-[#f3f1ec]'
                  }`}
                >
                  {cat === 'ALL' ? 'Semua' : cat}
                </button>
              ))}
            </div>

            {visibleJobs.length === 0 ? (
              <EmptyStateCard
                icon={Briefcase}
                title="Tidak Ada Pekerjaan"
                message="Belum ada lowongan untuk kategori yang dipilih."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                {visibleJobs.map((job) => {
                  const dayUnlocked = player.day >= job.unlockDay;
                  const reqSkillLv = job.requiredSkillLevel ?? 0;
                  const curSkillLv = job.requiredSkillId ? getSkillLevel(player, job.requiredSkillId) : 0;
                  const skillUnlocked = !job.requiredSkillId || curSkillLv >= reqSkillLv;
                  const minCareerRank = job.minCareerRank ?? 1;
                  const rankUnlocked = (player.careerRank ?? 1) >= minCareerRank;
                  const reqSkillName = job.requiredSkillId
                    ? SKILLS.find((s) => s.id === job.requiredSkillId)?.name ?? job.requiredSkillId
                    : '';
                  const isUnlocked = dayUnlocked && skillUnlocked && rankUnlocked;
                  const canAffordEnergy = player.energy >= job.energyCost;
                  const enabled = isUnlocked && canAffordEnergy;
                  const effectivePay = Math.round((job.pay * careerMeta.payMultiplier) / 500) * 500;

                  return (
                    <div
                      key={job.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-4"
                    >
                      <div className="space-y-1.5">
                        <div className="flex items-center justify-between gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] break-words min-w-0 flex-1">
                            {job.name}
                          </h3>
                          {!isUnlocked && <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />}
                        </div>
                        <p className="text-sm text-[#a8a49c]">{job.subtitle}</p>
                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                          +{formatCompactRupiah(effectivePay)} · -{job.energyCost} Energi
                        </p>
                        <div className="flex flex-wrap gap-x-2 gap-y-0.5 text-[11px] font-mono">
                          {minCareerRank > 1 && (
                            <span className={rankUnlocked ? 'text-[#4ade80]' : 'text-[#f59e0b]'}>
                              Karier #{minCareerRank}+
                            </span>
                          )}
                          {job.requiredSkillId && (
                            <span className={skillUnlocked ? 'text-[#4ade80]' : 'text-[#a78bfa]'}>
                              {reqSkillName} Lv {reqSkillLv}+
                            </span>
                          )}
                        </div>
                      </div>

                      <button
                        type="button"
                        disabled={!enabled}
                        onClick={() => onJob(job.id)}
                        className="press-scale min-h-[48px] w-full px-4 py-2.5 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 disabled:hover:bg-[#242433] disabled:hover:text-[#f3f1ec] text-[#f3f1ec] text-sm font-semibold transition-colors whitespace-nowrap"
                      >
                        {!dayUnlocked
                          ? `Buka Hari ke-${job.unlockDay}`
                          : !rankUnlocked
                            ? `Karier Peringkat ${minCareerRank}`
                            : !skillUnlocked
                              ? `${reqSkillName} Lv ${reqSkillLv}`
                              : canAffordEnergy
                                ? 'Kerjakan'
                                : 'Energi Kurang'}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </section>

          {/* Recovery Actions */}
          <section className="space-y-3">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Coffee className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Pemulihan Tenaga &amp; Luka</span>
            </h2>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {RECOVERY_ACTIONS.map((action) => {
                const reqLv = action.minLevel ?? 1;
                const meetsLv = player.heroLevel >= reqLv;
                const canAfford = meetsLv && player.money >= action.moneyCost;
                const isRest = (action.kind ?? (action.id === 'EAT' ? 'EAT' : 'REST')) === 'REST';
                const Icon = isRest ? Moon : Coffee;

                return (
                  <div
                    key={action.id}
                    className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                  >
                    <div className="flex items-start gap-3 min-w-0 flex-1">
                      <div className="w-10 h-10 rounded-xl bg-[#f59e0b]/12 text-[#f59e0b] flex items-center justify-center shrink-0 mt-0.5">
                        <Icon className="w-5 h-5" aria-hidden="true" />
                      </div>
                      <div className="min-w-0 flex-1 space-y-0.5">
                        <div className="flex flex-wrap items-center gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] break-words">{action.name}</h3>
                          {reqLv > 1 && (
                            <span className={`text-[11px] font-mono ${meetsLv ? 'text-[#4ade80]' : 'text-[#a78bfa]'}`}>
                              Lv {reqLv}+
                            </span>
                          )}
                        </div>
                        <p className="text-sm text-[#a8a49c]">{action.subtitle}</p>
                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                          +{action.energyRestore} Energi · +{action.hpRestore} HP ·{' '}
                          <span className="whitespace-nowrap">
                            {action.moneyCost > 0 ? formatCompactRupiah(action.moneyCost) : 'Gratis'}
                          </span>
                        </p>
                      </div>
                    </div>

                    <button
                      type="button"
                      disabled={!canAfford}
                      onClick={() => onRecovery(action.id)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-40 text-sm font-semibold text-[#f3f1ec] shrink-0 whitespace-nowrap"
                    >
                      {!meetsLv ? `Lv ${reqLv}` : isRest ? 'Istirahat' : 'Makan'}
                    </button>
                  </div>
                );
              })}
            </div>
          </section>

          {/* Quick Sell Loot Bridge */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Tag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                <span>Jual Cepat Jarahan Fantasi</span>
              </h2>
              <span className="text-xs text-[#9e9a91]">
                {negotiationPct > 0 ? `Bonus Negosiasi +${negotiationPct}%` : 'Cek tab Pasar & Bank untuk harga harian'}
              </span>
            </div>

            {lootEntries.length === 0 ? (
              <EmptyStateCard
                icon={Sparkles}
                title="Belum Ada Jarahan"
                message="Selesaikan misi di tab Fantasi untuk mendapat barang berharga."
              />
            ) : (
              <div className="space-y-2.5">
                {lootEntries.map(({ entry, item }) => {
                  const sellPrice = getEffectiveLootSellValue(item, player);
                  return (
                    <div
                      key={item.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                    >
                      <div className="min-w-0 flex-1 space-y-0.5">
                        <h3 className="text-base font-semibold text-[#f3f1ec] break-words">
                          {item.name}{' '}
                          <span className="text-sm font-mono text-[#f59e0b] tabular-nums">×{entry.quantity}</span>
                        </h3>
                        <p className="text-sm text-[#a8a49c]">{item.description}</p>
                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                          Nilai jual: {formatCompactRupiah(sellPrice)} / buah
                        </p>
                      </div>

                      <div className="flex flex-wrap items-center gap-2 shrink-0">
                        <button
                          type="button"
                          onClick={() => onSellItem(item.id, false)}
                          className="press-scale min-h-[48px] flex-1 sm:flex-none px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold text-[#f3f1ec] whitespace-nowrap"
                        >
                          Jual 1
                        </button>
                        {entry.quantity > 1 && (
                          <button
                            type="button"
                            onClick={() => onSellItem(item.id, true)}
                            className="press-scale min-h-[48px] flex-1 sm:flex-none px-4 py-2 rounded-xl bg-[#f59e0b]/15 hover:bg-[#f59e0b] text-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold whitespace-nowrap"
                          >
                            Jual Semua
                          </button>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}
          </section>

          {/* Shop */}
          <section className="space-y-3">
            <div className="flex flex-col gap-2">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                  <ShoppingBag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                  <span>Toko Perlengkapan &amp; Bekal</span>
                </h2>
                <span className="text-xs font-mono text-[#a78bfa]">
                  Tier {heroTier} ({tierMeta.name}) · Hari {player.day}
                </span>
              </div>

              <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar pb-0.5">
                {(
                  [
                    { id: 'tier_stock', label: `Stok Tier ${heroTier}` },
                    { id: 'weapon', label: 'Senjata' },
                    { id: 'armor', label: 'Zirah' },
                    { id: 'accessory', label: 'Aksesori' },
                    { id: 'consumable', label: 'Ramuan & Gulungan' },
                    { id: 'food', label: 'Makanan' },
                  ] as Array<{ id: ShopCategory; label: string }>
                ).map((cat) => (
                  <button
                    key={cat.id}
                    type="button"
                    onClick={() => setShopCategory(cat.id)}
                    className={`press-scale min-h-[48px] px-3.5 py-2 rounded-xl border text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                      shopCategory === cat.id
                        ? 'bg-[#f59e0b] border-[#f59e0b] text-[#0f0f14]'
                        : 'bg-[#1a1a24] border-white/[0.07] text-[#a8a49c] hover:text-[#f3f1ec]'
                    }`}
                  >
                    {cat.label}
                  </button>
                ))}
              </div>
            </div>

            {shopItems.length === 0 ? (
              <EmptyStateCard
                icon={ShoppingBag}
                title="Stok Toko Kosong"
                message="Belum ada barang tersedia pada kategori toko ini."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                {shopItems.map((item) => {
                  const reqLv = item.requiredLevel ?? 1;
                  const meetsLevel = player.heroLevel >= reqLv;
                  const herbDiscount =
                    item.type === 'potion' || item.type === 'scroll' ? bizPerks.potionScrollDiscountPct : 0;
                  const crystalPrice =
                    item.effectType === 'ENERGY_CRYSTAL' && item.crystalTier != null
                      ? getEnergyCrystalPrice(item.crystalTier, player.totalEnergyCrystalsUsed ?? 0)
                      : item.price;
                  const displayPrice =
                    herbDiscount > 0 && item.effectType !== 'ENERGY_CRYSTAL'
                      ? Math.max(1_000, Math.round((crystalPrice * (100 - herbDiscount)) / 100 / 500) * 500)
                      : crystalPrice;
                  const canBuy = meetsLevel && player.money >= displayPrice;
                  const owned = ownedCount(item.id);
                  const statLabel = formatItemEffect(item);
                  const rarity = ITEM_RARITY_META[item.rarity ?? 'COMMON'];

                  return (
                    <div
                      key={item.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                    >
                      <div className="min-w-0 flex-1 space-y-1">
                        <div className="flex flex-wrap items-baseline gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] break-words">{item.name}</h3>
                          <span className="text-[11px] font-semibold" style={{ color: rarity.colorHex }}>
                            {rarity.label}
                          </span>
                          {reqLv > 1 && (
                            <span className={`text-[11px] font-mono tabular-nums ${meetsLevel ? 'text-[#a78bfa]' : 'text-[#ef4444]'}`}>
                              Lv {reqLv}+
                            </span>
                          )}
                          {owned > 0 && (
                            <span className="text-xs text-[#9e9a91] tabular-nums shrink-0">
                              Dimiliki: {owned}
                            </span>
                          )}
                        </div>
                        <p className="text-sm text-[#a8a49c]">{item.description}</p>
                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                          {statLabel} · {formatCompactRupiah(displayPrice)}
                          {herbDiscount > 0 && (
                            <span className="text-[#4ade80] ml-1.5">(-{herbDiscount}% Toko Herba)</span>
                          )}
                        </p>
                      </div>

                      <button
                        type="button"
                        disabled={!canBuy}
                        onClick={() => onBuyItem(item.id)}
                        className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-sm font-semibold shrink-0 whitespace-nowrap"
                      >
                        {meetsLevel ? 'Beli' : `Lv ${reqLv}`}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </section>
        </>
      )}

      {subTab === 'SKILLS' && (
        <>
          <section className="space-y-3">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Sparkles className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Keahlian Dunia Nyata (Lv 1–{GameConfig.MAX_SKILL_LEVEL})</span>
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {SKILLS.map((skill) => {
                const progress = player.skills?.[skill.id] ?? { level: 1, xp: 0 };
                const needed = getSkillXpToNextLevel(progress.level);
                const pct = progress.level >= skill.maxLevel ? 100 : Math.min(100, Math.round((progress.xp / needed) * 100));
                const activeBonus =
                  skill.id === 'fitness'
                    ? `+${(progress.level - 1) * GameConfig.FITNESS_HP_PER_LEVEL + skillPerks.fitnessHpBonus} Max HP`
                    : skill.id === 'cooking'
                      ? `+${getMealFocusWinBonusPct(progress.level) + skillPerks.cookingExtraWinPct}% (${skillPerks.cookingDurationQuests} misi)`
                      : skill.id === 'crafting'
                        ? `+${getGearUpgradePowerPerTier(progress.level)}/tempa`
                        : `+${negotiationPct}% harga jual`;

                return (
                  <div
                    key={skill.id}
                    className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-2.5"
                  >
                    <div className="flex flex-wrap items-baseline justify-between gap-2">
                      <h3 className="text-base font-semibold text-[#f3f1ec]">{skill.name}</h3>
                      <span className="text-xs font-mono text-[#f59e0b] tabular-nums">
                        Lv {progress.level}/{skill.maxLevel} · {activeBonus}
                      </span>
                    </div>
                    <p className="text-xs text-[#a8a49c]">{skill.subtitle}</p>
                    <p className="text-[11px] text-[#a78bfa]">Perk: {skill.perksLabel}</p>
                    <div className="space-y-1">
                      <div className="flex justify-between text-[11px] font-mono text-[#9e9a91]">
                        <span>{skill.benefitLabel}</span>
                        <span>{progress.level >= skill.maxLevel ? 'MAKS' : `${progress.xp}/${needed} XP`}</span>
                      </div>
                      <div className="h-1.5 rounded-full bg-[#0f0f14] overflow-hidden">
                        <div className="h-full rounded-full bg-[#f59e0b]" style={{ width: `${pct}%` }} />
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </section>

          <section className="space-y-3">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Dumbbell className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Latihan, Memasak &amp; Perpustakaan</span>
            </h2>
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {REAL_ACTIVITIES.map((act) => {
                const canDo = player.energy >= act.energyCost && player.money >= act.moneyCost;
                const Icon =
                  act.category === 'FITNESS'
                    ? Dumbbell
                    : act.category === 'COOKING'
                      ? ChefHat
                      : BookOpen;

                return (
                  <div
                    key={act.id}
                    className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3"
                  >
                    <div className="flex items-start gap-3">
                      <div className="w-10 h-10 rounded-xl bg-[#f59e0b]/12 text-[#f59e0b] flex items-center justify-center shrink-0 mt-0.5">
                        <Icon className="w-5 h-5" aria-hidden="true" />
                      </div>
                      <div className="space-y-1 min-w-0 flex-1">
                        <h3 className="text-base font-semibold text-[#f3f1ec] break-words">{act.name}</h3>
                        <p className="text-xs text-[#a8a49c]">{act.subtitle}</p>
                        <p className="text-xs font-medium text-[#a78bfa]">{act.supportsText}</p>
                        <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                          Biaya: -{act.energyCost} Energi
                          {act.moneyCost > 0 ? ` · ${formatCompactRupiah(act.moneyCost)}` : ' · Gratis'} · {act.benefitPreview}
                        </p>
                      </div>
                    </div>
                    <button
                      type="button"
                      disabled={!canDo}
                      onClick={() => onPerformActivity(act.id)}
                      className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-sm font-semibold text-[#f3f1ec]"
                    >
                      {player.energy < act.energyCost
                        ? 'Energi Kurang'
                        : player.money < act.moneyCost
                          ? 'Uang Kurang'
                          : 'Lakukan Aktivitas'}
                    </button>
                  </div>
                );
              })}
            </div>
          </section>

          <section className="space-y-3">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Anvil className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Bengkel Tempa Gear (+1–+15) &amp; Racik Ramuan</span>
            </h2>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {(['weapon', 'armor'] as const).map((slot) => {
                const item = slot === 'weapon' ? equippedWeapon : equippedArmor;
                const spec = slot === 'weapon' ? weaponUpgradeSpec : armorUpgradeSpec;
                const tier = slot === 'weapon' ? (player.weaponUpgrade ?? 0) : (player.armorUpgrade ?? 0);
                const hasMaterials = spec
                  ? spec.ingredients.every((ing) => ownedCount(ing.itemId) >= ing.quantity)
                  : false;
                const canUpgrade =
                  Boolean(item) &&
                  Boolean(spec) &&
                  hasMaterials &&
                  player.energy >= (spec?.energyCost ?? 0) &&
                  player.money >= (spec?.moneyCost ?? 0);

                return (
                  <div
                    key={slot}
                    className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3"
                  >
                    <div className="space-y-1">
                      <div className="flex items-center justify-between gap-2">
                        <h3 className="text-base font-semibold text-[#f3f1ec]">
                          Tempa {slot === 'weapon' ? 'Senjata' : 'Zirah'}
                        </h3>
                        <span className="text-xs font-mono text-[#f59e0b] shrink-0">
                          +{tier}/{GameConfig.MAX_GEAR_UPGRADE_EXPANDED}
                        </span>
                      </div>
                      <p className="text-sm text-[#a8a49c]">
                        Terpasang: <strong className="text-[#f3f1ec]">{item ? item.name : 'Belum dipasang'}</strong>
                      </p>
                      {spec ? (
                        <>
                          <p className="text-xs text-[#a78bfa]">
                            Manfaat: +{formatCompactNumber(spec.powerGain)} {slot === 'weapon' ? 'Serangan' : 'Pertahanan'} (+{spec.nextTier})
                          </p>
                          <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                            Biaya: {formatCompactRupiah(spec.moneyCost)} · -{spec.energyCost} Energi
                            {spec.failureRiskPct > 0 && (
                              <span className="text-[#f87171] ml-1.5">· Risiko gagal {spec.failureRiskPct}%</span>
                            )}
                          </p>
                          <p className="text-xs text-[#9e9a91]">
                            Bahan:{' '}
                            {spec.ingredients
                              .map((ing) => `${resolveItemById(ing.itemId)?.name ?? ing.itemId} (${ownedCount(ing.itemId)}/${ing.quantity})`)
                              .join(' · ')}
                          </p>
                        </>
                      ) : (
                        <p className="text-xs text-[#f59e0b]">Sudah mencapai tingkat tempa maksimal (+15)!</p>
                      )}
                    </div>

                    <button
                      type="button"
                      disabled={!canUpgrade}
                      onClick={() => onUpgradeGear(slot)}
                      className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-sm font-semibold"
                    >
                      {!item ? 'Pasang Gear Dulu' : !spec ? 'Maksimal (+15)' : `Tempa ke +${spec.nextTier}`}
                    </button>
                  </div>
                );
              })}
            </div>

            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
              {WORKSHOP_RECIPES.map((recipe) => {
                const craftLv = player.skills?.crafting?.level ?? 1;
                const meetsSkill = craftLv >= recipe.minCraftingLevel;
                const hasIngredients = recipe.ingredients.every((ing) => ownedCount(ing.itemId) >= ing.quantity);
                const canCraft =
                  meetsSkill &&
                  hasIngredients &&
                  player.energy >= recipe.energyCost &&
                  player.money >= recipe.moneyCost;

                return (
                  <div
                    key={recipe.id}
                    className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3"
                  >
                    <div className="space-y-1">
                      <div className="flex flex-wrap items-center justify-between gap-2">
                        <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0">
                          <Hammer className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                          <span className="truncate">{recipe.name}</span>
                        </h3>
                        <span className="text-xs font-mono text-[#9e9a91] shrink-0">
                          Kerajinan Lv {recipe.minCraftingLevel}+
                        </span>
                      </div>
                      <p className="text-xs text-[#a8a49c]">{recipe.subtitle}</p>
                      <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                        Biaya: {formatCompactRupiah(recipe.moneyCost)} · -{recipe.energyCost} Energi · +{recipe.skillXpReward} XP
                      </p>
                      <p className="text-xs text-[#9e9a91]">
                        Bahan:{' '}
                        {recipe.ingredients
                          .map((ing) => `${resolveItemById(ing.itemId)?.name ?? ing.itemId} (${ownedCount(ing.itemId)}/${ing.quantity})`)
                          .join(' · ')}
                      </p>
                    </div>

                    <button
                      type="button"
                      disabled={!canCraft}
                      onClick={() => onCraftRecipe(recipe.id)}
                      className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-sm font-semibold text-[#f3f1ec]"
                    >
                      {!meetsSkill ? `Butuh Kerajinan Lv ${recipe.minCraftingLevel}` : 'Racik Ramuan'}
                    </button>
                  </div>
                );
              })}
            </div>
          </section>
        </>
      )}

      {subTab === 'MARKET' && (
        <>
          <RealWorldExtrasSection
            save={save}
            mode="BANK"
            onDepositBank={onDepositBank}
            onWithdrawBank={onWithdrawBank}
          />

          {/* Daily Rotating Discount Market */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Store className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                <span>Pasar Promo Harian (Hari ke-{player.day})</span>
              </h2>
              <span className="text-xs text-[#9e9a91]">+8 XP Negosiasi per transaksi</span>
            </div>

            {dailyDeals.length === 0 ? (
              <EmptyStateCard
                icon={Store}
                title="Belum Ada Promo Hari Ini"
                message="Promo pasar akan diperbarui kembali pada pergantian hari."
              />
            ) : (
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
                {dailyDeals.map((deal) => {
                  const { item, discountPct } = deal;
                  const finalDealPrice = getEffectiveMarketDealPrice(deal, player);
                  const reqLv = item.requiredLevel ?? 1;
                  const meetsLv = player.heroLevel >= reqLv;
                  const canBuy = meetsLv && player.money >= finalDealPrice;

                  return (
                    <div
                      key={item.id}
                      className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/35 p-4 flex flex-col justify-between gap-3"
                    >
                      <div className="space-y-1">
                        <div className="flex items-center justify-between gap-2">
                          <span className="text-xs font-mono font-bold text-[#f59e0b]">
                            DISKON -{discountPct}%
                          </span>
                          {reqLv > 1 && <span className="text-[11px] font-mono text-[#a78bfa]">Lv {reqLv}+</span>}
                        </div>
                        <h3 className="text-base font-semibold text-[#f3f1ec] break-words">{item.name}</h3>
                        <p className="text-xs text-[#a8a49c]">{item.description}</p>
                        <p className="text-xs font-mono tabular-nums pt-1">
                          <span className="line-through text-[#8e8a82] mr-2">{formatCompactRupiah(item.price)}</span>
                          <span className="text-[#f59e0b] font-semibold">{formatCompactRupiah(finalDealPrice)}</span>
                        </p>
                      </div>

                      <button
                        type="button"
                        disabled={!canBuy}
                        onClick={() => onBuyMarketDeal(item.id)}
                        className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-sm font-semibold"
                      >
                        {!meetsLv ? `Butuh Lv ${reqLv}` : 'Beli Promo'}
                      </button>
                    </div>
                  );
                })}
              </div>
            )}
          </section>

          {/* Online Selling with Daily Price Fluctuation */}
          <section className="space-y-3">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Tag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                <span>Jual Online (Fluktuasi Harian)</span>
              </h2>
              <span className="text-xs font-mono text-[#f59e0b]">
                Bonus Negosiasi: +{negotiationPct}%
              </span>
            </div>

            {onlineEntries.length === 0 ? (
              <EmptyStateCard
                icon={Sparkles}
                title="Belum Ada Barang Dijual"
                message="Belum ada jarahan atau bahan di tas untuk dijual online."
              />
            ) : (
              <div className="space-y-2.5">
                {onlineEntries.map(({ entry, item }) => {
                  const info = getOnlinePriceInfo(item, player);
                  const trendBadge =
                    info.trend === 'UP'
                      ? { label: `Naik (${Math.round(info.multiplier * 100)}%)`, color: '#4ade80', Icon: TrendingUp }
                      : info.trend === 'DOWN'
                        ? { label: `Turun (${Math.round(info.multiplier * 100)}%)`, color: '#f87171', Icon: TrendingDown }
                        : { label: `Stabil (${Math.round(info.multiplier * 100)}%)`, color: '#cbc6bc', Icon: Tag };
                  const TrendIcon = trendBadge.Icon;

                  return (
                    <div
                      key={item.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
                    >
                      <div className="min-w-0 flex-1 space-y-0.5">
                        <div className="flex flex-wrap items-center gap-2">
                          <h3 className="text-base font-semibold text-[#f3f1ec] break-words">
                            {item.name} <span className="font-mono text-[#f59e0b]">×{entry.quantity}</span>
                          </h3>
                          <span
                            className="inline-flex items-center gap-1 text-xs font-mono"
                            style={{ color: trendBadge.color }}
                          >
                            <TrendIcon className="w-3.5 h-3.5" aria-hidden="true" />
                            <span>{trendBadge.label}</span>
                          </span>
                        </div>
                        <p className="text-xs text-[#a8a49c]">
                          Harga pasar: <strong className="text-[#f3f1ec]">{formatCompactRupiah(info.unitPrice)}</strong> / buah
                        </p>
                      </div>

                      <div className="flex flex-wrap items-center gap-2 shrink-0">
                        <button
                          type="button"
                          onClick={() => onSellOnline(item.id, false)}
                          className="press-scale min-h-[48px] flex-1 sm:flex-none px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold text-[#f3f1ec] whitespace-nowrap"
                        >
                          Jual 1
                        </button>
                        {entry.quantity > 1 && (
                          <button
                            type="button"
                            onClick={() => onSellOnline(item.id, true)}
                            className="press-scale min-h-[48px] flex-1 sm:flex-none px-4 py-2 rounded-xl bg-[#f59e0b]/15 hover:bg-[#f59e0b] text-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold whitespace-nowrap"
                          >
                            Jual Semua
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

      {subTab === 'SOCIAL' && (
        <RealWorldExtrasSection
          save={save}
          mode="SOCIAL_TASKS"
          onChatFriend={onChatFriend}
          onClaimQuickTask={onClaimQuickTask}
          onDonateCharity={onDonateCharity}
        />
      )}
    </div>
  );
}

function formatItemEffect(item: Item): string {
  if (item.effectPreview) return item.effectPreview;
  if (item.type === 'weapon') return `+${formatCompactNumber(item.power)} Serangan`;
  if (item.type === 'armor') return `+${formatCompactNumber(item.power)} Pertahanan`;
  return `Efek +${formatCompactNumber(item.power)}`;
}
