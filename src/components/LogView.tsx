import { useState } from 'react';
import { BookOpen, CheckCircle2, Coins, Lock, RotateCcw, ScrollText, Swords, Target, Trophy } from 'lucide-react';
import { GOALS } from '../game/config';
import { formatCompactNumber, formatRupiah, getGoalProgress } from '../game/engine';
import type { GameSaveData, WorldType } from '../game/types';

interface LogViewProps {
  save: GameSaveData;
  onRequestNewGame: () => void;
  onVersionTap?: () => void;
  versionTapCount?: number;
}

type LogSubTab = 'LOG' | 'GOALS';
type WorldFilter = 'ALL' | WorldType;

export function LogView({ save, onRequestNewGame, onVersionTap, versionTapCount = 0 }: LogViewProps) {
  const [subTab, setSubTab] = useState<LogSubTab>('LOG');
  const [filter, setFilter] = useState<WorldFilter>('ALL');

  const { player, inventory, logs, battleHistory } = save;
  const filtered = logs.filter((entry) => filter === 'ALL' || entry.world === filter);
  const recentBattles = (battleHistory ?? []).slice(0, 10);
  const activeGoal = GOALS[player.activeGoalIndex] ?? null;

  return (
    <div className="space-y-5">
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="space-y-1">
          <p className="text-[11px] font-medium text-[#8b5cf6] tracking-wide">
            Jurnal Perjalanan &amp; Pencapaian
          </p>
          <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
            Catatan &amp; Tujuan
          </h1>
          <p className="text-sm text-[#a8a49c]">
            Pantau riwayat pertempuran, catatan harian, dan rantai tujuan hingga Level 1000.
          </p>
        </div>

        <button
          type="button"
          onClick={onRequestNewGame}
          className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#242433] hover:bg-[#ef4444] text-[#f3f1ec] hover:text-white text-sm font-semibold flex items-center justify-center gap-2 shrink-0 whitespace-nowrap"
        >
          <RotateCcw className="w-4 h-4" aria-hidden="true" />
          <span>Permainan Baru</span>
        </button>
      </section>

      {/* Primary Switch: Log | Goals */}
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div className="flex items-center gap-1 p-1 rounded-xl bg-[#1a1a24] border border-white/[0.07]" role="tablist" aria-label="Pilih tampilan catatan atau tujuan">
          <button
            type="button"
            role="tab"
            aria-selected={subTab === 'LOG'}
            onClick={() => setSubTab('LOG')}
            className={`press-scale min-h-[44px] px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-2 transition-colors whitespace-nowrap ${
              subTab === 'LOG'
                ? 'bg-[#8b5cf6] text-white'
                : 'text-[#a8a49c] hover:text-[#f3f1ec]'
            }`}
          >
            <ScrollText className="w-4 h-4" aria-hidden="true" />
            <span>Catatan</span>
          </button>
          <button
            type="button"
            role="tab"
            aria-selected={subTab === 'GOALS'}
            onClick={() => setSubTab('GOALS')}
            className={`press-scale min-h-[44px] px-4 py-2 rounded-lg text-sm font-semibold flex items-center gap-2 transition-colors whitespace-nowrap ${
              subTab === 'GOALS'
                ? 'bg-[#f59e0b] text-[#0f0f14]'
                : 'text-[#a8a49c] hover:text-[#f3f1ec]'
            }`}
          >
            <Target className="w-4 h-4" aria-hidden="true" />
            <span>
              Tujuan ({Math.min(player.activeGoalIndex, GOALS.length)}/{GOALS.length})
            </span>
          </button>
        </div>

        {subTab === 'LOG' && (
          <div className="flex items-center gap-1 p-1 rounded-xl bg-[#1a1a24] border border-white/[0.07]">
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
                className={`press-scale min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                  filter === tab.id
                    ? 'bg-[#8b5cf6] text-white'
                    : 'text-[#a8a49c] hover:text-[#f3f1ec]'
                }`}
              >
                {tab.label}
              </button>
            ))}
          </div>
        )}
      </div>

      {subTab === 'GOALS' ? (
        <div className="space-y-4">
          {activeGoal ? (
            (() => {
              const progress = getGoalProgress(activeGoal, player, inventory);
              const pct = Math.min(100, Math.round((progress.current / progress.target) * 100));
              const progressLabel =
                activeGoal.type === 'SAVE_MONEY'
                  ? `${formatRupiah(progress.current)} / ${formatRupiah(progress.target)}`
                  : `${formatCompactNumber(progress.current)} / ${formatCompactNumber(progress.target)}`;

              return (
                <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/40 p-5 space-y-3">
                  <div className="flex items-start justify-between gap-3">
                    <div className="space-y-1">
                      <p className="text-[11px] font-semibold text-[#f59e0b] tracking-wide">
                        Tujuan Aktif #{player.activeGoalIndex + 1}
                      </p>
                      <h2 className="font-['Fraunces',Georgia,serif] text-lg font-semibold text-[#f3f1ec]">
                        {activeGoal.title}
                      </h2>
                      <p className="text-sm text-[#cbc6bc]">{activeGoal.description}</p>
                    </div>
                    <span className="text-xs font-mono font-semibold text-[#f59e0b] shrink-0">
                      {pct}%
                    </span>
                  </div>

                  <div className="space-y-1.5">
                    <div className="flex justify-between text-xs font-mono tabular-nums text-[#cbc6bc]">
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

                  <div className="pt-1 border-t border-white/[0.06] text-xs text-[#a8a49c] flex items-center justify-between">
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
                    <div className="flex items-start gap-3 min-w-0">
                      <div className="mt-0.5 shrink-0">
                        {isDone ? (
                          <CheckCircle2 className="w-5 h-5 text-[#8b5cf6]" aria-hidden="true" />
                        ) : isActive ? (
                          <Target className="w-5 h-5 text-[#f59e0b]" aria-hidden="true" />
                        ) : (
                          <Lock className="w-4 h-4 text-[#8e8a82] mt-0.5" aria-hidden="true" />
                        )}
                      </div>
                      <div className="space-y-0.5 min-w-0">
                        <div className="text-sm font-semibold text-[#f3f1ec]">
                          {idx + 1}. {goal.title}
                        </div>
                        <p className="text-xs text-[#a8a49c]">{goal.description}</p>
                        <p className="text-xs text-[#f59e0b] pt-0.5">Hadiah: {goal.reward.label}</p>
                      </div>
                    </div>
                    <span
                      className={`text-[11px] font-semibold shrink-0 ${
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
        <div className="space-y-6">
          {/* Daily Income Summary Card */}
          {player.lastDailyIncomeSummary && (
            <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/40 p-4 sm:p-5 space-y-3" aria-label="Ringkasan pendapatan harian">
              <div className="flex flex-wrap items-center justify-between gap-2">
                <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                  <Coins className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
                  <span>Ringkasan Keuangan Hari ke-{player.lastDailyIncomeSummary.day}</span>
                </h2>
                <span className="text-xs font-mono font-semibold text-[#4ade80]">
                  Bersih Usaha: {player.lastDailyIncomeSummary.netBusinessIncome >= 0 ? '+' : ''}
                  {formatRupiah(player.lastDailyIncomeSummary.netBusinessIncome)}
                </span>
              </div>

              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs font-mono tabular-nums">
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82]">Laba Usaha</div>
                  <div className="text-sm font-semibold text-[#f59e0b]">
                    +{formatRupiah(player.lastDailyIncomeSummary.netBusinessIncome)}
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82]">Bunga Bank</div>
                  <div className="text-sm font-semibold text-[#4ade80]">
                    +{formatRupiah(player.lastDailyIncomeSummary.bankInterest)}
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82]">Panen Herba</div>
                  <div className="text-sm font-semibold text-[#a78bfa]">
                    +{player.lastDailyIncomeSummary.gardenHerbsGained} buah
                  </div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] p-2.5">
                  <div className="text-[#8e8a82]">Perawatan Rumah</div>
                  <div className="text-sm font-semibold text-[#ef4444]">
                    {player.lastDailyIncomeSummary.homeUpkeepCharged > 0
                      ? `-${formatRupiah(player.lastDailyIncomeSummary.homeUpkeepCharged)}`
                      : 'Rp 0'}
                  </div>
                </div>
              </div>

              {player.lastDailyIncomeSummary.businessBreakdown.length > 0 && (
                <div className="pt-2 border-t border-white/[0.06] space-y-1 text-xs">
                  {player.lastDailyIncomeSummary.businessBreakdown.map((biz) => (
                    <div key={biz.id} className="flex items-center justify-between text-[#cbc6bc] font-mono">
                      <span>{biz.name}</span>
                      <span>
                        +{formatRupiah(biz.gross)} − {formatRupiah(biz.upkeep)} ={' '}
                        <strong className={biz.net >= 0 ? 'text-[#4ade80]' : 'text-[#ef4444]'}>
                          {formatRupiah(biz.net)}
                        </strong>
                      </span>
                    </div>
                  ))}
                </div>
              )}
            </section>
          )}

          {/* Detailed Fantasy Quests History (Last 10 Battles) */}
          <section className="space-y-3" aria-label="Riwayat pertempuran fantasi">
            <div className="flex items-center justify-between gap-2">
              <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                <Swords className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
                <span>Riwayat Misi Fantasi (10 Terakhir)</span>
              </h2>
              <span className="text-xs text-[#9e9a91] font-mono tabular-nums">
                {recentBattles.length}/10 pertempuran
              </span>
            </div>

            {recentBattles.length === 0 ? (
              <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-6 text-center space-y-2">
                <Swords className="w-7 h-7 text-[#8e8a82] mx-auto" aria-hidden="true" />
                <h3 className="text-sm font-semibold text-[#f3f1ec]">Belum Ada Riwayat Misi</h3>
                <p className="text-xs text-[#a8a49c]">
                  Selesaikan misi di tab Fantasi untuk melihat ringkasan 10 pertempuran terakhir.
                </p>
              </div>
            ) : (
              <ul className="space-y-2.5">
                {recentBattles.map((battle, index) => (
                  <li
                    key={battle.id ?? `${battle.timestamp}_${index}`}
                    className={`rounded-2xl bg-[#1a1a24] border p-4 space-y-2 ${
                      battle.won ? 'border-[#8b5cf6]/30' : 'border-[#ef4444]/30'
                    }`}
                  >
                    <div className="flex items-center justify-between gap-2">
                      <div className="min-w-0">
                        <span className="text-sm font-semibold text-[#f3f1ec]">
                          {battle.questName}
                        </span>
                        <span className="text-xs text-[#9e9a91] ml-2 tabular-nums">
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
                      <div>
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
              <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-8 text-center space-y-2.5">
                <ScrollText className="w-8 h-8 text-[#8e8a82] mx-auto" aria-hidden="true" />
                <h3 className="text-base font-semibold text-[#f3f1ec]">Belum Ada Catatan</h3>
                <p className="text-sm text-[#a8a49c] max-w-sm mx-auto">
                  Catatan harian akan muncul secara otomatis saat kamu bekerja, berbelanja, atau menjalankan misi.
                </p>
              </div>
            ) : (
              <ul className="space-y-2.5" aria-label="Daftar catatan perjalanan">
                {filtered.map((entry) => {
                  const isFantasy = entry.world === 'FANTASY';
                  return (
                    <li
                      key={entry.id}
                      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-1.5"
                    >
                      <div className="flex items-center justify-between gap-2 text-xs text-[#9e9a91] tabular-nums">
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
                        <span>{entry.text}</span>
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
      <footer className="pt-2 text-center">
        <button
          type="button"
          onClick={onVersionTap}
          className="text-xs font-mono text-[#7c7870] hover:text-[#cbc6bc] px-3 py-2 rounded-lg select-none"
        >
          Versi 6.0.0 · Dua Dunia (Level 1–1000)
          {versionTapCount >= 3 && versionTapCount < 7 ? ` · (${7 - versionTapCount}× lagi)` : ''}
        </button>
      </footer>
    </div>
  );
}
