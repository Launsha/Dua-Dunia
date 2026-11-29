import { useState } from 'react';
import { Award, Briefcase, Coffee, Flame, Lock, Moon, ShoppingBag, Sparkles, Sun, Tag } from 'lucide-react';
import { GameConfig, ITEMS, ITEM_MAP, JOBS, RECOVERY_ACTIONS } from '../game/config';
import { formatRupiah } from '../game/engine';
import type { GameSaveData, Item } from '../game/types';

interface RealWorldViewProps {
  save: GameSaveData;
  onJob: (jobId: string) => void;
  onRecovery: (actionId: 'EAT' | 'REST') => void;
  onAdvanceDay: () => void;
  onBuyItem: (itemId: string) => void;
  onSellItem: (itemId: string, sellAll: boolean) => void;
}

type ShopCategory = 'weapon' | 'armor' | 'accessory' | 'consumable' | 'food';

export function RealWorldView({
  save,
  onJob,
  onRecovery,
  onAdvanceDay,
  onBuyItem,
  onSellItem,
}: RealWorldViewProps) {
  const [shopCategory, setShopCategory] = useState<ShopCategory>('weapon');
  const { player, inventory } = save;

  const shopItems = ITEMS.filter((item) => {
    if (item.price <= 0) return false;
    if (shopCategory === 'consumable') {
      return item.type === 'potion' || item.type === 'scroll';
    }
    return item.type === shopCategory;
  });

  const lootEntries = inventory
    .map((entry) => ({ entry, item: ITEM_MAP[entry.itemId] }))
    .filter((pair) => pair.item && pair.item.type === 'loot' && pair.entry.quantity > 0);

  const ownedCount = (id: string) => inventory.find((e) => e.itemId === id)?.quantity ?? 0;

  const streakPct = Math.min(100, Math.round((player.dailyStreak / GameConfig.STREAK_THRESHOLD_DAYS) * 100));
  const actedToday = player.lastActionDay === player.day;

  return (
    <div className="space-y-6">
      {/* Section Header + Next Day Primary CTA */}
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 sm:p-5 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
          <div className="space-y-1">
            <p className="text-[11px] font-medium text-[#f59e0b] tracking-wide">
              Dunia Nyata · Hari ke-{player.day}
            </p>
            <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
              Kehidupan Sehari-hari
            </h1>
            <p className="text-sm text-[#a8a49c]">
              Cari penghasilan, jaga energi, dan beli perlengkapan untuk pahlawanmu.
            </p>
          </div>

          <button
            type="button"
            onClick={onAdvanceDay}
            className="press-scale min-h-[48px] px-5 py-3 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] font-semibold text-sm flex items-center justify-center gap-2 shrink-0 whitespace-nowrap"
          >
            <Sun className="w-4 h-4" aria-hidden="true" />
            <span>Hari Berikutnya</span>
          </button>
        </div>

        {/* Daily Login Streak */}
        <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3.5 space-y-2">
          <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
            <span className="flex items-center gap-1.5 font-semibold text-[#f3f1ec] tabular-nums">
              <Flame className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>
                Runtun Harian: {player.dailyStreak}/{GameConfig.STREAK_THRESHOLD_DAYS} Hari
              </span>
            </span>
            <span className="text-[11px] text-[#a8a49c]">
              {player.streakCosmeticUnlocked ? (
                <span className="inline-flex items-center gap-1 text-[#f59e0b] font-medium">
                  <Award className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>{GameConfig.STREAK_COSMETIC_TITLE} · +{GameConfig.STREAK_ENERGY_BONUS} Energi/hari</span>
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

      {/* Jobs */}
      <section className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Briefcase className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Pekerjaan Harian</span>
          </h2>
          <span className="text-xs text-[#9e9a91] tabular-nums">Energi tersisa: {player.energy}</span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          {JOBS.map((job) => {
            const isUnlocked = player.day >= job.unlockDay;
            const canAffordEnergy = player.energy >= job.energyCost;
            const enabled = isUnlocked && canAffordEnergy;
            return (
              <div
                key={job.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-4"
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec]">{job.name}</h3>
                    {!isUnlocked && <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />}
                  </div>
                  <p className="text-sm text-[#a8a49c]">{job.subtitle}</p>
                  <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                    +{formatRupiah(job.pay)} · -{job.energyCost} Energi
                  </p>
                </div>

                <button
                  type="button"
                  disabled={!enabled}
                  onClick={() => onJob(job.id)}
                  className="press-scale min-h-[48px] w-full px-4 py-2.5 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 disabled:hover:bg-[#242433] disabled:hover:text-[#f3f1ec] text-[#f3f1ec] text-sm font-semibold transition-colors whitespace-nowrap"
                >
                  {!isUnlocked
                    ? `Buka Hari ke-${job.unlockDay}`
                    : canAffordEnergy
                      ? 'Kerjakan'
                      : 'Energi Kurang'}
                </button>
              </div>
            );
          })}
        </div>
      </section>

      {/* Recovery Actions */}
      <section className="space-y-3">
        <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
          <Coffee className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
          <span>Pemulihan Tenaga &amp; Luka</span>
        </h2>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {RECOVERY_ACTIONS.map((action) => {
            const canAfford = player.money >= action.moneyCost;
            const Icon = action.id === 'EAT' ? Coffee : Moon;
            return (
              <div
                key={action.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex items-center justify-between gap-3"
              >
                <div className="flex items-start gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-xl bg-[#f59e0b]/12 text-[#f59e0b] flex items-center justify-center shrink-0 mt-0.5">
                    <Icon className="w-5 h-5" aria-hidden="true" />
                  </div>
                  <div className="min-w-0 space-y-0.5">
                    <h3 className="text-base font-semibold text-[#f3f1ec]">{action.name}</h3>
                    <p className="text-sm text-[#a8a49c]">{action.subtitle}</p>
                    <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                      +{action.energyRestore} Energi · +{action.hpRestore} HP ·{' '}
                      <span className="whitespace-nowrap">
                        {action.moneyCost > 0 ? formatRupiah(action.moneyCost) : 'Gratis'}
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
                  {action.id === 'EAT' ? 'Makan' : 'Istirahat'}
                </button>
              </div>
            );
          })}
        </div>
      </section>

      {/* Sell Loot Bridge (Fantasy -> Real World Money) */}
      <section className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Tag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Jual Jarahan Fantasi</span>
          </h2>
          <span className="text-xs text-[#9e9a91]">Tukar hasil misi menjadi uang</span>
        </div>

        {lootEntries.length === 0 ? (
          <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-6 text-center space-y-2">
            <Sparkles className="w-6 h-6 text-[#8e8a82] mx-auto" aria-hidden="true" />
            <p className="text-sm text-[#a8a49c]">
              Belum ada jarahan untuk dijual. Selesaikan misi di tab Fantasi untuk mendapat barang berharga.
            </p>
          </div>
        ) : (
          <div className="space-y-2.5">
            {lootEntries.map(({ entry, item }) => (
              <div
                key={item.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex items-center justify-between gap-3"
              >
                <div className="min-w-0 space-y-0.5">
                  <h3 className="text-base font-semibold text-[#f3f1ec]">
                    {item.name}{' '}
                    <span className="text-sm font-mono text-[#f59e0b] tabular-nums">×{entry.quantity}</span>
                  </h3>
                  <p className="text-sm text-[#a8a49c]">{item.description}</p>
                  <p className="text-xs text-[#cbc6bc] font-mono tabular-nums">
                    Nilai jual: {formatRupiah(item.sellValue)} / buah
                  </p>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  <button
                    type="button"
                    onClick={() => onSellItem(item.id, false)}
                    className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold text-[#f3f1ec] whitespace-nowrap"
                  >
                    Jual 1
                  </button>
                  {entry.quantity > 1 && (
                    <button
                      type="button"
                      onClick={() => onSellItem(item.id, true)}
                      className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#f59e0b]/15 hover:bg-[#f59e0b] text-[#f59e0b] hover:text-[#0f0f14] text-sm font-semibold whitespace-nowrap"
                    >
                      Jual Semua
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </section>

      {/* Shop */}
      <section className="space-y-3">
        <div className="flex flex-col gap-2">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <ShoppingBag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Toko Perlengkapan &amp; Bekal</span>
          </h2>

          {/* Interactive category filter buttons */}
          <div className="flex flex-wrap items-center gap-1 p-1 rounded-xl bg-[#1a1a24] border border-white/[0.07] self-start">
            {(
              [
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
                className={`press-scale min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                  shopCategory === cat.id
                    ? 'bg-[#f59e0b] text-[#0f0f14]'
                    : 'text-[#a8a49c] hover:text-[#f3f1ec]'
                }`}
              >
                {cat.label}
              </button>
            ))}
          </div>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {shopItems.map((item) => {
            const reqLv = item.requiredLevel ?? 1;
            const meetsLevel = player.heroLevel >= reqLv;
            const canBuy = meetsLevel && player.money >= item.price;
            const owned = ownedCount(item.id);
            const statLabel = formatItemEffect(item);

            return (
              <div
                key={item.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex items-center justify-between gap-3"
              >
                <div className="min-w-0 space-y-1">
                  <div className="flex flex-wrap items-baseline gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec] truncate">{item.name}</h3>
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
                    {statLabel} · {formatRupiah(item.price)}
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
      </section>
    </div>
  );
}

function formatItemEffect(item: Item): string {
  if (item.effectPreview) return item.effectPreview;
  if (item.type === 'weapon') return `+${item.power} Serangan`;
  if (item.type === 'armor') return `+${item.power} Pertahanan`;
  return `Efek +${item.power}`;
}
