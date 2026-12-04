import { useState } from 'react';
import { BookOpen, CheckCircle2, Coins, Lock, RotateCcw, ScrollText, Swords, Target, Trophy } from 'lucide-react';
import { GOALS } from '../game/config';
import { formatCompactNumber, formatCompactRupiah, getGoalProgress } from '../game/engine';
import type { GameSaveData, WorldType } from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';
import { ScreenTitleHeader } from './ScreenTitleHeader';
import { SubTabChipRow } from './SubTabChipRow';

export type LogSubTab = 'LOG' | 'GOALS';
type WorldFilter = 'ALL' | WorldType;

interface LogViewProps {
  save: GameSaveData;
  selectedSubTab?: LogSubTab;
  onSelectSubTab?: (sub: LogSubTab) => void;
  onBack?: () => void;
  onRequestNewGame: () => void;
  onVersionTap?: () => void;
  versionTapCount?: number;
}

export function LogView({
  save,
  selectedSubTab,
  onSelectSubTab,
  onBack,
  onRequestNewGame,
  onVersionTap,
  versionTapCount = 0,
}: LogViewProps) {
  const [internalSubTab, setInternalSubTab] = useState<LogSubTab>('LOG');
  const subTab = selectedSubTab ?? internalSubTab;
  const setSubTab = (next: LogSubTab) => {
    setInternalSubTab(next);
    onSelectSubTab?.(next);
  };
  const [filter, setFilter] = useState<WorldFilter>('ALL');

  const { player, inventory, logs, battleHistory } = save;
  const filtered = logs.filter((entry) => filter === 'ALL' || entry.world === filter);
  const recentBattles = (battleHistory ?? []).slice(0, 10);
  const activeGoal = GOALS[player.activeGoalIndex] ?? null;
  const activeGoalReady = activeGoal
    ? (() => {
        const p = getGoalProgress(activeGoal, player, inventory);
        return p.current >= p.target;
      })()
    : false;

  return (
    <div className="space-y-4">
      <ScreenTitleHeader
        title="Catatan & Tujuan"
        subtitle="Jurnal Perjalanan & Pencapaian"
        accentHex="#8b5cf6"
        trailingBadge={`${Math.min(player.activeGoalIndex, GOALS.length)}/${GOALS.length} Tujuan`}
        onBack={onBack}
      />

      <SubTabChipRow
        items={[
          { id: 'LOG' as LogSubTab, label: 'Catatan & Riwayat' },
          {
            id: 'GOALS' as LogSubTab,
            label: `Tujuan (${Math.min(player.activeGoalIndex, GOALS.length)}/${GOALS.length})`,
            hasBadge: activeGoalReady,
          },
        ]}
        selectedId={subTab}
        onSelect={setSubTab}
        accentHex="#8b5cf6"
        activeTextHex="#ffffff"
        ariaLabel="Sub-menu Catatan & Tujuan"
      />

      {/* Quick Action Bar */}
      <div className="flex flex-wrap items-center justify-between gap-2">
        {subTab === 'LOG' ? (
          <div className="flex items-center gap-1.5 overflow-x-auto no-scrollbar">
            {(
              [
                { id: 'ALL', label: 'Semua' },
                { id: 'REAL', label: 'Dunia Nyata' },
                { id: 'FANTASY', label: 'Fantasi' },
              ] as Array<{ id: WorldFilter; label: string }>
            ).map((tab) => (
              <button
                key={tab.id}
                type="button"
                onClick={() => setFilter(tab.id)}
                className={`press-scale min-h-[48px] px-3.5 py-2 rounded-xl border text-xs font-semibold transition-colors whitespace-nowrap shrink-0 ${
                  filter === tab.id
                    ? 'bg-[#8b5cf6]/20 border-[#8b5cf6] text-[#e9d5ff]'
                    : 'bg-[#1a1a24] border-white/[0.07] text-[#a8a49c] hover:text-[#f3f1ec]'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>
        ) : (
          <div />
        )}

        <button
          type="button"
          onClick={onRequestNewGame}
          className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#1a1a24] hover:bg-[#ef4444] border border-white/[0.08] text-[#f3f1ec] hover:text-white text-xs font-semibold flex items-center justify-center gap-2 shrink-0 whitespace-nowrap"
        >
          <RotateCcw className="w-4 h-4" aria-hidden="true" />
          <span>Permainan Baru</span>
        </button>
      </div>

      {subTab === 'GOALS' ? (
        <div className="space-y-4">
          {activeGoal ? (
            (() => {
              const progress = getGoalProgress(activeGoal, player, inventory);
              const pct = Math.min(100, Math.round((progress.current / progress.target) * 100));
              const progressLabel =
                activeGoal.type === 'SAVE_MONEY'
                  ? `${formatCompactRupiah(progress.current)} / ${formatCompactRupiah(progress.target)}`
                  : `${formatCompactNumber(progress.current)} / ${formatCompactNumber(progress.target)}`;

              return (
                <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/40 p-4 space-y-3">
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div className="space-y-1 min-w-0 flex-1">
                      <p className="text-[11px] font-semibold text-[#f59e0b] tracking-wide">
                        Tujuan Aktif #{player.activeGoalIndex + 1}
                      </p>
                      <h2 className="font-['Fraunces',Georgia,serif] text-lg font-semibold text-[#f3f1ec] break-words">
                        {activeGoal.title}
                      </h2>
                      <p className="text-sm text-[#cbc6bc]">{activeGoal.description}</p>
                    </div>
                    <span className="text-xs font-mono font-semibold text-[#f59e0b] shrink-0">
                      {pct}%
                    </span>
                  </div>

                  <div className="space-y-1.5">
                    <div className="flex flex-wrap justify-between gap-2 text-xs font-mono tabular-nums text-[#cbc6bc]">
                      <span>Progres</span>
                      <span>{progressLabel}</span>
                    </div>
                    <div
                      className="h-2.5 rounded-full bg-[#0f0f14] overflow-hidden"
                      role="progressbar"
                      aria-label={`Progres ${activeGoal.title}`}
                      aria-valuenow={progress.current}
                      aria-valuemin={0}
                      aria-valuemax={progress.target}
                    >
                      <div
                        className="h-full rounded-full bg-[#f59e0b] transition-[width] duration-200"
                        style={{ width: `${pct}%` }}
                      />
                    </div>
                  </div>

                  <div className="pt-2 border-t border-white/[0.06] text-xs text-[#a8a49c] flex flex-wrap items-center justify-between gap-2">
                    <span>Hadiah Penyelesaian:</span>
                    <strong className="text-[#f59e0b] font-semibold">{activeGoal.reward.label}</strong>
                  </div>
                </section>
              );
            })()
          ) : (
            <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/45 p-6 text-center space-y-2">
              <Trophy className="w-8 h-8 text-[#f59e0b] mx-auto" aria-hidden="true" />
              <h2 className="text-lg font-semibold text-[#f3f1ec]">Semua Tujuan Utama Selesai!</h2>
              <p className="text-sm text-[#cbc6bc]">
                Kamu telah menaklukkan seluruh rantai tujuan Dua Dunia hingga Kaisar Kosmos di Level 1000.
              </p>
            </section>
          )}

          {/* Full Goal Chain */}
          <section className="space-y-2.5">
            <h3 className="text-sm font-semibold text-[#f3f1ec]">Rantai Tujuan</h3>
            <ul className="space-y-2.5" aria-label="Daftar rantai tujuan">
              {GOALS.map((goal, idx) => {
                const isDone = idx < player.activeGoalIndex;
                const isActive = idx === player.activeGoalIndex;
                return (
                  <li
                    key={goal.id}
                    className={`rounded-2xl bg-[#1a1a24] border p-4 flex items-start justify-between gap-3 ${
                      isActive
                        ? 'border-[#f59e0b]/35'
                        : isDone
                          ? 'border-[#8b5cf6]/30 opacity-85'
                          : 'border-white/[0.06] opacity-60'
                    }`}
                  >
                    <div className="flex items-start gap-3 min-w-0 flex-1">
                      <div className="mt-0.5 shrink-0">
                        {isDone ? (
                          <CheckCircle2 className="w-5 h-5 text-[#8b5cf6]" aria-hidden="true" />
                        ) : isActive ? (
                          <Target className="w-5 h-5 text-[#f59e0b]" aria-hidden="true" />
                        ) : (
                          <Lock className="w-4 h-4 text-[#8e8a82] mt-0.5" aria-hidden="true" />
                        )}
                      </div>
                      <div className="space-y-0.5 min-w-0 flex-1">
                        <div className="text-sm font-semibold text-[#f3f1ec] break-words">
                          {idx + 1}. {goal.title}
                        </div>
                        <p className="text-xs text-[#a8a49c]">{goal.description}</p>
                        <p className="text-xs text-[#f59e0b] pt-0.5">Hadiah: {goal.reward.label}</p>
                      </div>
                    </div>
                    <span
                      className={`text-[11px] font-semibold shrink-0 whitespace-nowrap ${
                        isDone ? 'text-[#a78bfa]' : isActive ? 'text-[#f59e0b]' : 'text-[#8e8a82]'
                      }`}
                    >
                      {isDone ? 'Selesai' : isActive ? 'Aktif' : 'Menunggu'}
                    </span>
                  </li>
                );
              })}
            </ul>
          </section>
        </div>
      ) : (
        <div className="space-y-5">
          {/* Daily Income Summary Card */}
          {player.lastDailyIncomeSummary && (
            <section
              className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/40 p-4 space-y-3"
              aria-label="Ringkasan pendapatan harian"
            >
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0">
                  <Coins className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                  <span className="truncate">Keuangan Hari ke-{player.lastDailyIncomeSummary.day}</span>
                </h2>
                <span className="text-xs font-mono font-semibold text-[#4ade80] shrink-0">
                  Bersih: {player.lastDailyIncomeSummary.netBusinessIncome >= 0 ? '+' : ''}
                  {formatCompactRupiah(player.lastDailyIncomeSummary.netBusinessIncome)}
                </span>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs font-mono tabular-nums">
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82] truncate">Laba Usaha</div>
                  <div className="text-sm font-semibold text-[#f59e0b] truncate">
                    +{formatCompactRupiah(player.lastDailyIncomeSummary.netBusinessIncome)}
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82] truncate">Bunga Bank</div>
                  <div className="text-sm font-semibold text-[#4ade80] truncate">
                    +{formatCompactRupiah(player.lastDailyIncomeSummary.bankInterest)}
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82] truncate">Panen Herba</div>
                  <div className="text-sm font-semibold text-[#a78bfa] truncate">
                    +{player.lastDailyIncomeSummary.gardenHerbsGained} buah
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82] truncate">Perawatan</div>
                  <div className="text-sm font-semibold text-[#ef4444] truncate">
                    {player.lastDailyIncomeSummary.homeUpkeepCharged > 0
                      ? `-${formatCompactRupiah(player.lastDailyIncomeSummary.homeUpkeepCharged)}`
                      : 'Rp 0'}
                  </div>
                </div>
              </div>

              {player.lastDailyIncomeSummary.businessBreakdown.length > 0 && (
                <div className="pt-2 border-t border-white/[0.06] space-y-1 text-xs">
                  {player.lastDailyIncomeSummary.businessBreakdown.map((biz) => (
                    <div key={biz.id} className="flex flex-wrap items-center justify-between gap-2 text-[#cbc6bc] font-mono">
                      <span className="truncate">{biz.name}</span>
                      <span className="shrink-0">
                        +{formatCompactRupiah(biz.gross)} − {formatCompactRupiah(biz.upkeep)} ={' '}
                        <strong className={biz.net >= 0 ? 'text-[#4ade80]' : 'text-[#ef4444]'}>
                          {formatCompactRupiah(biz.net)}
                        </strong>
                      </span>
                    </div>
                  ))}
                </div>
              )}
            </section>
          )}

          {/* Detailed Fantasy Quests History */}
          <section className="space-y-3" aria-label="Riwayat pertempuran fantasi">
            <div className="flex flex-wrap items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Swords className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
                <span>Riwayat Misi Fantasi</span>
              </h2>
              <span className="text-xs text-[#9e9a91] font-mono tabular-nums">
                {recentBattles.length}/10 pertempuran
              </span>
            </div>

            {recentBattles.length === 0 ? (
              <EmptyStateCard
                icon={Swords}
                title="Belum Ada Riwayat Misi"
                message="Selesaikan misi di tab Fantasi untuk melihat ringkasan 10 pertempuran terakhir."
              />
            ) : (
              <ul className="space-y-2.5">
                {recentBattles.map((battle, index) => (
                  <li
                    key={battle.id ?? `${battle.timestamp}_${index}`}
                    className={`rounded-2xl bg-[#1a1a24] border p-4 space-y-2 ${
                      battle.won ? 'border-[#8b5cf6]/30' : 'border-[#ef4444]/30'
                    }`}
                  >
                    <div className="flex flex-wrap items-center justify-between gap-2">
                      <div className="min-w-0 flex-1">
                        <span className="text-sm font-semibold text-[#f3f1ec] break-words">
                          {battle.questName}
                        </span>
                        <span className="text-xs text-[#9e9a91] ml-2 tabular-nums whitespace-nowrap">
                          · Hari {battle.day ?? '-'}
                        </span>
                      </div>
                      <span
                        className={`text-xs font-semibold shrink-0 ${
                          battle.won ? 'text-[#a78bfa]' : 'text-[#ef4444]'
                        }`}
                      >
                        {battle.won ? 'MENANG' : 'KALAH'}
                      </span>
                    </div>

                    <div className="grid grid-cols-1 sm:grid-cols-3 gap-1.5 text-xs text-[#cbc6bc]">
                      <div className="truncate">
                        <span className="text-[#8e8a82]">Musuh: </span>
                        <span className="text-[#e6e2d8]">{battle.enemies}</span>
                      </div>
                      <div className="font-mono tabular-nums">
                        <span className="text-[#8e8a82]">Hasil: </span>
                        <span className="text-[#a78bfa]">+{formatCompactNumber(battle.xpGained)} XP</span>
                        <span className="text-[#8e8a82]"> · </span>
                        <span className="text-[#ef4444]">-{formatCompactNumber(battle.damageTaken)} HP</span>
                      </div>
                      <div className="truncate">
                        <span className="text-[#8e8a82]">Jarahan: </span>
                        <span className="text-[#f59e0b]">
                          {battle.lootSummary || battle.lootDropped?.name || 'Tidak ada'}
                        </span>
                      </div>
                    </div>
                  </li>
                ))}
              </ul>
            )}
          </section>

          {/* General Activity Diary Logs */}
          <section className="space-y-3" aria-label="Jurnal harian">
            <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <BookOpen className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Jurnal Aktivitas</span>
            </h2>

            {filtered.length === 0 ? (
              <EmptyStateCard
                icon={ScrollText}
                title="Belum Ada Catatan"
                message="Catatan harian akan muncul secara otomatis saat kamu bekerja, berbelanja, atau menjalankan misi."
              />
            ) : (
              <ul className="space-y-2.5" aria-label="Daftar catatan perjalanan">
                {filtered.map((entry) => {
                  const isFantasy = entry.world === 'FANTASY';
                  return (
                    <li
                      key={entry.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-1.5"
                    >
                      <div className="flex flex-wrap items-center justify-between gap-2 text-xs text-[#9e9a91] tabular-nums">
                        <span className={isFantasy ? 'text-[#a78bfa] font-medium' : 'text-[#f59e0b] font-medium'}>
                          {isFantasy ? 'Dunia Pedang & Sihir' : 'Dunia Nyata'} · Hari {entry.day}
                        </span>
                        <span className="font-mono">
                          {new Date(entry.timestamp).toLocaleTimeString('id-ID', {
                            hour: '2-digit',
                            minute: '2-digit',
                          })}
                        </span>
                      </div>
                      <p className="text-sm text-[#e6e2d8] leading-relaxed flex items-start gap-2">
                        <BookOpen className="w-4 h-4 text-[#8e8a82] shrink-0 mt-0.5" aria-hidden="true" />
                        <span className="min-w-0 break-words">{entry.text}</span>
                      </p>
                    </li>
                  );
                })}
              </ul>
            )}
          </section>
        </div>
      )}

      {/* Subtle clickable version footer (tap 7x for Debug Menu) */}
      <footer className="pt-1 text-center">
        <button
          type="button"
          onClick={onVersionTap}
          className="min-h-[48px] px-4 text-xs font-mono text-[#7c7870] hover:text-[#cbc6bc] rounded-xl select-none"
        >
          Versi 6.0.0 · Dua Dunia (Level 1–1000)
          {versionTapCount >= 3 && versionTapCount < 7 ? ` · (${7 - versionTapCount}× lagi)` : ''}
        </button>
      </footer>
    </div>
  );
}
