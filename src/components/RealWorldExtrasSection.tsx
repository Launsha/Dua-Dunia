import { useState } from 'react';
import {
  Briefcase,
  CalendarHeart,
  CheckCircle2,
  HeartHandshake,
  Landmark,
  MessageCircle,
  Sparkles,
  TrendingUp,
  Users,
} from 'lucide-react';
import { FRIENDS, GameConfig } from '../game/config';
import {
  formatCompactRupiah,
  getCareerRankMeta,
  getEffectiveBankInterestCap,
  getHeroTier,
  getMaxTotalSkillLevel,
  getSkillLevel,
  ScaleConfig,
} from '../game/engine';
import type { GameSaveData } from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';

interface RealWorldExtrasSectionProps {
  save: GameSaveData;
  mode: 'WEEKEND' | 'CAREER' | 'BANK' | 'SOCIAL_TASKS';
  onDepositBank?: (amount: number) => void;
  onWithdrawBank?: (amount: number) => void;
  onChatFriend?: (friendId: 'cook' | 'smith' | 'merchant') => void;
  onClaimWeekend?: (mode: 'REST_BONUS' | 'MARKET_FESTIVAL') => void;
  onClaimQuickTask?: (taskId: string) => void;
  onPromoteCareer?: () => void;
  onDonateCharity?: (amount: number) => void;
}

export function RealWorldExtrasSection({
  save,
  mode,
  onDepositBank,
  onWithdrawBank,
  onChatFriend,
  onClaimWeekend,
  onClaimQuickTask,
  onPromoteCareer,
  onDonateCharity,
}: RealWorldExtrasSectionProps) {
  const { player } = save;
  const [bankInput, setBankInput] = useState('25000');

  if (mode === 'WEEKEND') {
    if (player.day % 7 !== 0) return null;
    const claimed = player.weekendActionClaimedDay === player.day;

    return (
      <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/45 p-4 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <div className="space-y-0.5 min-w-0 flex-1">
            <p className="text-[11px] font-semibold text-[#f59e0b]">Akhir Pekan · Hari ke-{player.day}</p>
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <CalendarHeart className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span>Bonus Akhir Pekan (Setiap 7 Hari)</span>
            </h2>
            <p className="text-xs text-[#a8a49c]">
              Pilih salah satu kegiatan spesial akhir pekan gratis untuk memulihkan diri atau berburu bazar!
            </p>
          </div>
          {claimed && <span className="text-xs font-semibold text-[#4ade80] shrink-0">Sudah Diambil</span>}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          <button
            type="button"
            disabled={claimed}
            onClick={() => onClaimWeekend?.('REST_BONUS')}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 border border-white/[0.08] text-xs font-semibold text-[#f3f1ec]"
          >
            Tidur Siang Nyenyak (+35 Energi, +30 HP)
          </button>
          <button
            type="button"
            disabled={claimed}
            onClick={() => onClaimWeekend?.('MARKET_FESTIVAL')}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 border border-white/[0.08] text-xs font-semibold text-[#f3f1ec]"
          >
            Bazar Akhir Pekan (+Rp 35rb, +15 XP Negosiasi)
          </button>
        </div>
      </section>
    );
  }

  if (mode === 'CAREER') {
    const rank = player.careerRank ?? 1;
    const careerMeta = getCareerRankMeta(rank, getMaxTotalSkillLevel());
    const daysWorked = player.daysWorkedTotal ?? 0;
    const skillSum =
      getSkillLevel(player, 'fitness') +
      getSkillLevel(player, 'cooking') +
      getSkillLevel(player, 'crafting') +
      getSkillLevel(player, 'negotiation');
    const heroTier = getHeroTier(player.heroLevel);
    const totalEarned = player.totalMoneyEarned ?? 0;
    const isMax = rank >= ScaleConfig.MAX_CAREER_RANK;
    const hasHighRankReqs =
      !isMax &&
      (careerMeta.minHeroTierForNext > 1 ||
        careerMeta.minTotalMoneyEarnedForNext > 0 ||
        careerMeta.minDaysPlayedForNext > 0);
    const canPromote =
      !isMax &&
      daysWorked >= careerMeta.daysNeededForNext &&
      skillSum >= careerMeta.skillSumNeededForNext &&
      heroTier >= careerMeta.minHeroTierForNext &&
      totalEarned >= careerMeta.minTotalMoneyEarnedForNext &&
      player.day >= careerMeta.minDaysPlayedForNext;

    return (
      <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/30 p-4 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1 min-w-0 flex-1">
            <p className="text-[11px] font-semibold text-[#f59e0b] tracking-wide">
              Jenjang Karier Dunia Nyata (1–{ScaleConfig.MAX_CAREER_RANK})
            </p>
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Briefcase className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span className="break-words">{careerMeta.title}</span>
            </h2>
            <p className="text-xs text-[#a8a49c]">
              Pengali Gaji: <strong className="text-[#4ade80]">×{careerMeta.payMultiplier.toFixed(2)}</strong> ·{' '}
              {isMax
                ? 'Peringkat karier tertinggi tercapai!'
                : `Syarat: Kerja ${daysWorked}/${careerMeta.daysNeededForNext}× · Total Keahlian ${skillSum}/${careerMeta.skillSumNeededForNext}`}
            </p>
            {hasHighRankReqs && (
              <p className="text-[11px] text-[#a8a49c]">
                {careerMeta.minHeroTierForNext > 1 && (
                  <span>
                    Tier Pahlawan {heroTier}/{careerMeta.minHeroTierForNext} ·{' '}
                  </span>
                )}
                {careerMeta.minTotalMoneyEarnedForNext > 0 && (
                  <span>
                    Penghasilan {formatCompactRupiah(totalEarned)}/{formatCompactRupiah(careerMeta.minTotalMoneyEarnedForNext)} ·{' '}
                  </span>
                )}
                {careerMeta.minDaysPlayedForNext > 0 && (
                  <span>
                    Hari Bermain {player.day}/{careerMeta.minDaysPlayedForNext}
                  </span>
                )}
              </p>
            )}
          </div>

          <button
            type="button"
            disabled={!canPromote}
            onClick={onPromoteCareer}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold flex items-center justify-center gap-1.5 shrink-0 whitespace-nowrap"
          >
            <TrendingUp className="w-3.5 h-3.5" aria-hidden="true" />
            <span>{isMax ? 'Peringkat Puncak' : `Promosi ke #${rank + 1}`}</span>
          </button>
        </div>
      </section>
    );
  }

  if (mode === 'BANK') {
    const cap = getEffectiveBankInterestCap(player);
    const estInterest = Math.min(cap, Math.round((player.bankBalance ?? 0) * GameConfig.BANK_DAILY_INTEREST_RATE));
    const parsedAmount = Math.max(0, Math.floor(Number(bankInput) || 0));

    return (
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-2">
          <div className="space-y-0.5 min-w-0 flex-1">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Landmark className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span>Bank Kota · Tabungan Berbunga</span>
            </h2>
            <p className="text-xs text-[#a8a49c]">
              Simpan uang aman dan raih bunga {Math.round(GameConfig.BANK_DAILY_INTEREST_RATE * 100)}%/hari (maks {formatCompactRupiah(cap)}/hari).
            </p>
          </div>
          <div className="sm:text-right font-mono shrink-0">
            <div className="text-[11px] text-[#8e8a82]">Saldo Tabungan</div>
            <div className="text-base font-semibold text-[#f59e0b] tabular-nums">
              {formatCompactRupiah(player.bankBalance ?? 0)}
            </div>
            <div className="text-[11px] text-[#4ade80]">Bunga besok: +{formatCompactRupiah(estInterest)}</div>
          </div>
        </div>

        <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2">
          <label htmlFor="bank-amount-input" className="sr-only">
            Nominal Setor atau Tarik Bank
          </label>
          <input
            id="bank-amount-input"
            type="number"
            min={1000}
            step={5000}
            value={bankInput}
            onChange={(e) => setBankInput(e.target.value)}
            className="flex-1 min-h-[48px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-sm font-mono text-[#f3f1ec]"
          />
          <div className="flex items-center gap-2">
            <button
              type="button"
              disabled={parsedAmount <= 0 || player.money < parsedAmount}
              onClick={() => onDepositBank?.(parsedAmount)}
              className="press-scale flex-1 sm:flex-none min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold whitespace-nowrap"
            >
              Setor
            </button>
            <button
              type="button"
              disabled={parsedAmount <= 0 || (player.bankBalance ?? 0) < parsedAmount}
              onClick={() => onWithdrawBank?.(parsedAmount)}
              className="press-scale flex-1 sm:flex-none min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] disabled:opacity-45 text-white text-xs font-semibold whitespace-nowrap"
            >
              Tarik
            </button>
          </div>
        </div>

        <div className="flex flex-wrap items-center gap-2">
          {[25_000, 100_000, 1_000_000].map((preset) => (
            <button
              key={preset}
              type="button"
              onClick={() => setBankInput(String(preset))}
              className="min-h-[48px] px-3 py-2 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#cbc6bc] hover:text-[#f59e0b]"
            >
              {formatCompactRupiah(preset)}
            </button>
          ))}
          {player.money > 0 && (
            <button
              type="button"
              onClick={() => setBankInput(String(player.money))}
              className="min-h-[48px] px-3 py-2 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#f59e0b]"
            >
              Semua Dompet
            </button>
          )}
        </div>
      </section>
    );
  }

  // mode === 'SOCIAL_TASKS'
  const tasks = player.quickTasks ?? [];
  const donatedTotal = player.charityDonatedTotal ?? 0;
  const repBonus = player.charityRepBonusPct ?? 0;

  return (
    <div className="space-y-4">
      {/* Charity / Donasi Sosial */}
      <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/30 p-4 space-y-3">
        <div className="space-y-1">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <HeartHandshake className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
            <span>Donasi Sosial &amp; Reputasi (+25% XP Maks)</span>
          </h2>
          <p className="text-xs text-[#a8a49c]">
            Setiap Rp 50rb donasi memberi +1% XP Misi permanen (Total: {formatCompactRupiah(donatedTotal)} · Bonus +{repBonus}% XP).
          </p>
        </div>
        <div className="flex flex-wrap gap-2">
          {[50_000, 250_000, 1_000_000].map((amt) => (
            <button
              key={amt}
              type="button"
              disabled={player.money < amt}
              onClick={() => onDonateCharity?.(amt)}
              className="press-scale min-h-[48px] flex-1 min-w-[110px] px-3 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold whitespace-nowrap"
            >
              Donasi {formatCompactRupiah(amt)}
            </button>
          ))}
        </div>
      </section>

      {/* 3 Daily Quick Tasks */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Sparkles className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>3 Tugas Cepat Harian (Hari ke-{player.day})</span>
          </h2>
          <span className="text-xs text-[#9e9a91]">Hadiah uang, energi &amp; XP</span>
        </div>

        {tasks.length === 0 ? (
          <EmptyStateCard
            icon={Sparkles}
            title="Belum Ada Tugas Harian"
            message="Tugas harian akan muncul otomatis di awal hari."
          />
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            {tasks.map((task) => {
              const done = task.currentCount >= task.targetCount;
              const canClaim = done && !task.claimed;
              return (
                <div
                  key={task.id}
                  className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                    task.claimed ? 'border-[#4ade80]/30 opacity-80' : 'border-white/[0.07]'
                  }`}
                >
                  <div className="space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <h3 className="text-sm font-semibold text-[#f3f1ec] truncate">{task.title}</h3>
                      <span className="text-xs font-mono text-[#f59e0b] shrink-0">
                        {task.currentCount}/{task.targetCount}
                      </span>
                    </div>
                    <p className="text-xs text-[#a8a49c]">{task.description}</p>
                    <p className="text-[11px] font-mono text-[#cbc6bc]">
                      +{formatCompactRupiah(task.rewardMoney)} · +{task.rewardEnergy} En · +{task.rewardSkillXp} XP
                    </p>
                  </div>

                  <button
                    type="button"
                    disabled={!canClaim}
                    onClick={() => onClaimQuickTask?.(task.id)}
                    className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold flex items-center justify-center gap-1.5"
                  >
                    {task.claimed && <CheckCircle2 className="w-3.5 h-3.5 text-[#4ade80]" aria-hidden="true" />}
                    <span>{task.claimed ? 'Sudah Diklaim' : canClaim ? 'Klaim Hadiah' : 'Belum Selesai'}</span>
                  </button>
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* 3 NPC Friends */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Users className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Teman Kota &amp; Jejaring</span>
          </h2>
          <span className="text-xs text-[#9e9a91]">Lv {GameConfig.FRIEND_PERK_LEVEL}+ membuka diskon &amp; buff</span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          {FRIENDS.map((friend) => {
            const level = player.friends?.[friend.id] ?? 0;
            const chattedToday = (player.friendLastChatDay?.[friend.id] ?? 0) === player.day;
            const perkUnlocked = level >= GameConfig.FRIEND_PERK_LEVEL;
            const canChat = !chattedToday && player.energy >= friend.chatEnergyCost;

            return (
              <div
                key={friend.id}
                className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                  perkUnlocked ? 'border-[#f59e0b]/40' : 'border-white/[0.07]'
                }`}
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec] truncate">{friend.name}</h3>
                    <span className="text-xs font-mono text-[#f59e0b] shrink-0">
                      Lv {level}/{GameConfig.MAX_FRIENDSHIP_LEVEL}
                    </span>
                  </div>
                  <p className="text-xs text-[#9e9a91]">{friend.role}</p>
                  <p className={`text-xs ${perkUnlocked ? 'text-[#4ade80] font-medium' : 'text-[#a8a49c]'}`}>
                    Perk Lv 3+: {friend.perkSummary}
                  </p>
                </div>

                <button
                  type="button"
                  disabled={!canChat}
                  onClick={() => onChatFriend?.(friend.id)}
                  className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-xs font-semibold text-[#f3f1ec] flex items-center justify-center gap-1.5"
                >
                  <MessageCircle className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                  <span className="truncate">{chattedToday ? 'Sudah Ngobrol' : `Ngobrol (-${friend.chatEnergyCost}E)`}</span>
                </button>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
