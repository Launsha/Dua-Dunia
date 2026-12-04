import { useEffect, useState } from 'react';
import {
  AlertTriangle,
  Calendar,
  CheckCircle2,
  Coffee,
  Coins,
  Compass,
  Crown,
  FlaskConical,
  Heart,
  Moon,
  RotateCcw,
  Sparkles,
  Sun,
  Swords,
  Trophy,
  Wrench,
  X,
  Zap,
} from 'lucide-react';
import { GameConfig, RECOVERY_ACTIONS } from '../game/config';
import {
  formatCompactNumber,
  formatCompactRupiah,
  formatRupiah,
  getHomeBonuses,
  getOwnedBusinessPerks,
  getPlayerMaxEnergy,
  getPlayerMaxHp,
  getTierMeta,
  getHeroTier,
  RELATIONSHIP_CHARACTER_MAP,
  ScaleConfig,
} from '../game/engine';
import type { PopupPayload, QueuedPopup } from '../game/popupQueue';
import type { PlayerState, SelfTestReport } from '../game/types';

interface PopupHostProps {
  activePopup: QueuedPopup | null;
  player: PlayerState;
  onDismiss: (force?: boolean) => void;
  onOpenQuickRecovery: () => void;
  onRecovery: (actionId: string) => void;
  onSelectEventChoice: (choiceId: string) => void;
  onResolveRelConflict: (choice: 'TALK' | 'GIFT' | 'APOLOGIZE') => void;
  onClearRelScene: () => void;
  onConfirmNewGame: () => void;
  onPerformRebirth: () => void;
  onApplyDebug: (overrides: { heroLevel?: number; money?: number; energy?: number; careerRank?: number }) => void;
  onRunSelfTest: () => SelfTestReport;
}

function borderClassForPopup(payload: PopupPayload): string {
  switch (payload.kind) {
    case 'BOSS_RESULT':
      return payload.report.won ? 'border-[#8b5cf6]/55' : 'border-[#ef4444]/55';
    case 'LEVEL_UP':
    case 'ENDING':
    case 'GOAL_COMPLETE':
    case 'DEBUG_MENU':
      return 'border-[#f59e0b]/50';
    case 'AUTO_RUN_SUMMARY':
    case 'EXPLORE_OUTCOME':
      return 'border-[#8b5cf6]/50';
    case 'RANDOM_EVENT':
      return payload.event.world === 'FANTASY' ? 'border-[#8b5cf6]/50' : 'border-[#f59e0b]/50';
    case 'REL_CONFLICT':
    case 'REL_SCENE':
      return 'border-[#fb7185]/50';
    case 'QUICK_RECOVERY':
      return 'border-[#4ade80]/45';
    case 'CONFIRM_NEW_GAME':
      return 'border-[#ef4444]/50';
  }
}

function headerCopyForPopup(payload: PopupPayload): { subtitle: string; title: string; accent: string } {
  switch (payload.kind) {
    case 'BOSS_RESULT':
      return {
        subtitle: payload.report.questName,
        title: payload.report.won ? 'Bos Ditaklukkan!' : 'Mundur dari Bos',
        accent: payload.report.won ? '#a78bfa' : '#ef4444',
      };
    case 'LEVEL_UP':
      return {
        subtitle: payload.questName,
        title: `Naik ke Level ${payload.newLevel}!`,
        accent: '#f59e0b',
      };
    case 'ENDING':
      return {
        subtitle: 'Puncak Level 1000 · Takhta Keabadian',
        title: 'Penguasa Abadi Dua Dunia',
        accent: '#f59e0b',
      };
    case 'AUTO_RUN_SUMMARY':
      return {
        subtitle: `${payload.questName} (${payload.summary.runs}× Jalan)`,
        title: 'Ringkasan Misi Otomatis',
        accent: '#a78bfa',
      };
    case 'RANDOM_EVENT':
      return {
        subtitle: payload.event.world === 'FANTASY' ? 'Kejadian Acak · Fantasi' : 'Kejadian Acak · Dunia Nyata',
        title: payload.event.title,
        accent: payload.event.world === 'FANTASY' ? '#a78bfa' : '#f59e0b',
      };
    case 'REL_CONFLICT':
      return {
        subtitle: `Peristiwa Hubungan · Hari ke-${payload.conflict.createdDay}`,
        title: payload.conflict.title,
        accent: '#fb7185',
      };
    case 'REL_SCENE':
      return {
        subtitle: `${payload.scene.characterName} · Hari ke-${payload.scene.day}`,
        title: payload.scene.title,
        accent: '#fb7185',
      };
    case 'GOAL_COMPLETE':
      return {
        subtitle: 'Pencapaian Progres',
        title: 'Tujuan Tercapai!',
        accent: '#f59e0b',
      };
    case 'EXPLORE_OUTCOME':
      return {
        subtitle: 'Eksplorasi Wilayah',
        title: payload.outcome.title,
        accent: '#a78bfa',
      };
    case 'QUICK_RECOVERY':
      return {
        subtitle: 'Aksi satu ketuk untuk HP & Energi',
        title: 'Pemulihan Cepat',
        accent: '#4ade80',
      };
    case 'CONFIRM_NEW_GAME':
      return {
        subtitle: 'Konfirmasi Tindakan',
        title: 'Mulai Permainan Baru?',
        accent: '#ef4444',
      };
    case 'DEBUG_MENU':
      return {
        subtitle: 'Pengujian Nilai & Cadangan',
        title: 'Menu Pengembang',
        accent: '#f59e0b',
      };
  }
}

export function PopupHost({
  activePopup,
  player,
  onDismiss,
  onOpenQuickRecovery,
  onRecovery,
  onSelectEventChoice,
  onResolveRelConflict,
  onClearRelScene,
  onConfirmNewGame,
  onPerformRebirth,
  onApplyDebug,
  onRunSelfTest,
}: PopupHostProps) {
  if (!activePopup) return null;

  const { payload, dismissibleOutside } = activePopup;
  const header = headerCopyForPopup(payload);

  return (
    <div
      className="fixed inset-0 z-[70] flex items-end sm:items-center justify-center bg-black/80 p-0 sm:p-4 safe-pb"
      role="dialog"
      aria-modal="true"
      aria-labelledby="popup-host-title"
      onClick={() => {
        if (dismissibleOutside) onDismiss(false);
      }}
    >
      <div
        className={`w-full sm:max-w-lg max-h-[88vh] flex flex-col rounded-t-2xl sm:rounded-2xl bg-[#1a1a24] border shadow-2xl overflow-hidden ${borderClassForPopup(payload)}`}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Consistent Header with optional 48x48 Close button on right */}
        <div className="px-4 py-3 border-b border-white/[0.07] flex items-center justify-between gap-2">
          <div className="min-w-0 flex-1 space-y-0.5">
            <p className="text-[11px] font-semibold truncate" style={{ color: header.accent }}>
              {header.subtitle}
            </p>
            <h2
              id="popup-host-title"
              className="font-['Fraunces',Georgia,serif] text-lg font-semibold text-[#f3f1ec] leading-tight line-clamp-2 break-words"
            >
              {header.title}
            </h2>
          </div>

          {dismissibleOutside && (
            <button
              type="button"
              onClick={() => onDismiss(false)}
              aria-label="Tutup dialog"
              className="min-w-[48px] min-h-[48px] rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec] shrink-0"
            >
              <X className="w-4 h-4" aria-hidden="true" />
            </button>
          )}
        </div>

        {/* Scrollable Body */}
        <div className="p-4 overflow-y-auto space-y-3">
          {payload.kind === 'BOSS_RESULT' && (
            <>
              <div
                className={`rounded-2xl p-4 border space-y-1.5 ${
                  payload.report.won
                    ? 'bg-[#4ade80]/10 border-[#4ade80]/35'
                    : 'bg-[#ef4444]/10 border-[#ef4444]/35'
                }`}
              >
                <div
                  className={`text-sm font-bold ${
                    payload.report.won ? 'text-[#4ade80]' : 'text-[#ef4444]'
                  }`}
                >
                  {payload.report.won ? 'Kemenangan Gemilang!' : 'Kalah dalam Pertarungan Bos'}
                </div>
                <p className="text-sm text-[#f3f1ec]">
                  Lawan: {payload.report.enemies} (Peluang {payload.report.winChancePercent}%)
                </p>
                <p className="text-xs font-mono text-[#f59e0b] tabular-nums">
                  +{formatCompactNumber(payload.report.xpGained)} XP · -{formatCompactNumber(payload.report.damageTaken)} HP
                </p>
                <p className="text-xs text-[#cbc6bc]">Jarahan: {payload.report.lootSummary}</p>
              </div>
              <button
                type="button"
                onClick={() => onDismiss(true)}
                className="press-scale min-h-[48px] w-full rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold"
              >
                Tutup
              </button>
            </>
          )}

          {payload.kind === 'LEVEL_UP' && (() => {
            const tier = getHeroTier(payload.newLevel);
            const tierMeta = getTierMeta(tier);
            return (
              <div className="text-center space-y-3">
                <Sparkles className="w-9 h-9 text-[#f59e0b] mx-auto" aria-hidden="true" />
                <div className="text-lg font-bold text-[#f59e0b]">
                  {payload.oldLevel != null
                    ? `Level ${payload.oldLevel} → Level ${payload.newLevel}`
                    : `Mencapai Level ${payload.newLevel}`}
                </div>
                <p className="text-sm text-[#cbc6bc]">
                  Tier {tier}: {tierMeta.name}. Serangan, Pertahanan, dan Max HP meningkat permanen!
                </p>
                <button
                  type="button"
                  onClick={() => onDismiss(true)}
                  className="press-scale min-h-[48px] w-full rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold"
                >
                  Mantap!
                </button>
              </div>
            );
          })()}

          {payload.kind === 'ENDING' && (
            <div className="space-y-4">
              <div className="text-center space-y-2">
                <Trophy className="w-10 h-10 text-[#f59e0b] mx-auto" aria-hidden="true" />
                <p className="text-sm text-[#cbc6bc] leading-relaxed">
                  Kaisar Kosmos telah ditumbangkan di Level 1000! Keseimbangan antara kehidupan sehari-hari dan seluruh 20 alam Pedang &amp; Sihir kini abadi.
                </p>
              </div>
              <div className="grid grid-cols-3 gap-2 text-center font-mono tabular-nums">
                <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-2.5 space-y-1">
                  <Calendar className="w-4 h-4 text-[#f59e0b] mx-auto" aria-hidden="true" />
                  <div className="text-[11px] text-[#9e9a91]">Total Hari</div>
                  <div className="text-sm font-semibold text-[#f3f1ec]">{payload.totalDays}</div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-2.5 space-y-1">
                  <Swords className="w-4 h-4 text-[#8b5cf6] mx-auto" aria-hidden="true" />
                  <div className="text-[11px] text-[#9e9a91]">Misi Menang</div>
                  <div className="text-sm font-semibold text-[#f3f1ec]">{payload.questsWon}</div>
                </div>
                <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-2.5 space-y-1">
                  <Coins className="w-4 h-4 text-[#f59e0b] mx-auto" aria-hidden="true" />
                  <div className="text-[11px] text-[#9e9a91]">Penghasilan</div>
                  <div className="text-xs font-semibold text-[#f3f1ec]">
                    {formatCompactRupiah(payload.totalMoneyEarned)}
                  </div>
                </div>
              </div>
              <div className="flex flex-col gap-2">
                {payload.canRebirth && (
                  <button
                    type="button"
                    onClick={onPerformRebirth}
                    className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold flex items-center justify-center gap-2"
                  >
                    <Crown className="w-4 h-4" aria-hidden="true" />
                    <span>Reinkarnasi (+{ScaleConfig.REBIRTH_STAT_BONUS_PCT}% Stat Permanen)</span>
                  </button>
                )}
                <div className="flex flex-col sm:flex-row gap-2">
                  <button
                    type="button"
                    onClick={() => onDismiss(true)}
                    className="press-scale flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#2e2e40] text-[#f3f1ec] text-sm font-semibold"
                  >
                    Lanjut Jelajahi
                  </button>
                  <button
                    type="button"
                    onClick={onConfirmNewGame}
                    className="press-scale flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold flex items-center justify-center gap-2"
                  >
                    <RotateCcw className="w-4 h-4" aria-hidden="true" />
                    <span>Main Lagi</span>
                  </button>
                </div>
              </div>
            </div>
          )}

          {payload.kind === 'AUTO_RUN_SUMMARY' && (
            <div className="space-y-3">
              <div className="rounded-2xl bg-[#0f0f14] border border-white/[0.06] p-3.5 space-y-2 text-xs">
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[#9e9a91]">Menang / Kalah</span>
                  <span className="font-mono font-semibold text-[#4ade80]">
                    {payload.summary.wins} Menang · {payload.summary.losses} Kalah
                  </span>
                </div>
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[#9e9a91]">Total XP Diperoleh</span>
                  <span className="font-mono font-semibold text-[#f59e0b]">
                    +{formatCompactNumber(payload.summary.totalXp)} XP
                  </span>
                </div>
                <div className="flex items-center justify-between gap-2">
                  <span className="text-[#9e9a91]">Level Pahlawan</span>
                  <span className="font-mono font-semibold text-[#a78bfa]">Lv {payload.finalLevel}</span>
                </div>
                {((payload.summary.restsUsed ?? 0) > 0 || payload.summary.shieldUsed > 0) && (
                  <div className="flex items-center justify-between gap-2">
                    <span className="text-[#9e9a91]">Pemulihan / Perisai</span>
                    <span className="font-mono text-[#f3f1ec]">
                      {payload.summary.restsUsed ?? 0}× Istirahat · {payload.summary.shieldUsed}× Perisai
                    </span>
                  </div>
                )}
              </div>

              {payload.completedGoalTitles.length > 0 && (
                <div className="rounded-xl bg-[#f59e0b]/12 border border-[#f59e0b]/35 p-3 text-xs font-semibold text-[#f59e0b]">
                  Tujuan Selesai: {payload.completedGoalTitles.join(', ')}
                </div>
              )}

              {payload.unlockToasts.length > 0 && (
                <ul className="space-y-1 text-xs text-[#cbc6bc]">
                  {payload.unlockToasts.map((msg, idx) => (
                    <li key={idx}>• {msg}</li>
                  ))}
                </ul>
              )}

              <button
                type="button"
                onClick={() => onDismiss(true)}
                className="press-scale min-h-[48px] w-full rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold"
              >
                Tutup Ringkasan
              </button>
            </div>
          )}

          {payload.kind === 'RANDOM_EVENT' && (() => {
            const event = payload.event;
            const isFantasy = event.world === 'FANTASY';
            const accentHex = isFantasy ? '#8b5cf6' : '#f59e0b';
            return (
              <div className="space-y-3">
                <button
                  type="button"
                  onClick={onOpenQuickRecovery}
                  className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#4ade80]/15 hover:bg-[#4ade80] border border-[#4ade80]/35 text-xs font-semibold text-[#4ade80] hover:text-[#0f0f14] flex items-center justify-center gap-1.5 transition-colors"
                >
                  <Heart className="w-4 h-4" aria-hidden="true" />
                  <Zap className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Pemulihan Cepat Sebelum Memilih</span>
                </button>

                <p className="text-sm text-[#cbc6bc] leading-relaxed">{event.text}</p>

                <div className="space-y-2.5">
                  {event.choices.map((choice) => {
                    const lacksMoney = Boolean(choice.minMoneyCost && player.money < choice.minMoneyCost);
                    const hasChance = typeof choice.chance === 'number' && choice.chance < 1;
                    const chancePct = hasChance ? Math.round((choice.chance ?? 1) * 100) : null;

                    return (
                      <button
                        key={choice.id}
                        type="button"
                        disabled={lacksMoney}
                        onClick={() => onSelectEventChoice(choice.id)}
                        className="press-scale w-full text-left min-h-[56px] p-3.5 rounded-2xl bg-[#0f0f14] hover:bg-[#242433] disabled:opacity-45 border border-white/[0.08] space-y-1"
                      >
                        <div className="flex items-center justify-between gap-2">
                          <span className="text-sm font-semibold text-[#f3f1ec]">{choice.label}</span>
                          {chancePct !== null && (
                            <span className="text-xs font-mono font-semibold shrink-0" style={{ color: accentHex }}>
                              Peluang {chancePct}%
                            </span>
                          )}
                        </div>
                        <p className="text-xs text-[#9e9a91]">
                          {lacksMoney && choice.minMoneyCost
                            ? `Butuh ${formatCompactRupiah(choice.minMoneyCost)} (uang tidak cukup)`
                            : choice.tradeoffHint}
                        </p>
                      </button>
                    );
                  })}
                </div>
              </div>
            );
          })()}

          {payload.kind === 'REL_CONFLICT' && (() => {
            const primaryChar = RELATIONSHIP_CHARACTER_MAP[payload.conflict.primaryCharId];
            return (
              <div className="space-y-3">
                <div className="flex items-start gap-2.5">
                  <span className="text-2xl leading-none" aria-hidden="true">
                    {primaryChar?.avatarEmoji ?? '💬'}
                  </span>
                  <p className="text-sm text-[#cbc6bc] leading-relaxed">{payload.conflict.description}</p>
                </div>
                <div className="flex flex-col gap-2">
                  <button
                    type="button"
                    onClick={() => onResolveRelConflict('TALK')}
                    className="press-scale min-h-[48px] w-full rounded-xl bg-[#fb7185] hover:bg-[#f43f5e] text-[#0f0f14] text-xs font-semibold"
                  >
                    Bicara Baik-Baik (-12 Energi)
                  </button>
                  <button
                    type="button"
                    onClick={() => onResolveRelConflict('GIFT')}
                    className="press-scale min-h-[48px] w-full rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-xs font-semibold"
                  >
                    Kirim Tanda Perhatian (-Rp 35rb)
                  </button>
                  <button
                    type="button"
                    onClick={() => onResolveRelConflict('APOLOGIZE')}
                    className="press-scale min-h-[48px] w-full rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.1] text-[#f3f1ec] text-xs font-semibold"
                  >
                    Minta Maaf Tulus (-8 Energi)
                  </button>
                </div>
              </div>
            );
          })()}

          {payload.kind === 'REL_SCENE' && (
            <div className="space-y-3">
              <div className="rounded-2xl bg-[#0f0f14] border border-[#fb7185]/35 p-3.5 flex items-start gap-3">
                <span className="text-2xl leading-none shrink-0" aria-hidden="true">
                  {payload.scene.avatarEmoji}
                </span>
                <p className="text-sm text-[#e6e2d8] leading-relaxed">{payload.scene.text}</p>
              </div>
              <button
                type="button"
                onClick={() => {
                  onClearRelScene();
                  onDismiss(true);
                }}
                className="press-scale min-h-[48px] w-full rounded-xl bg-[#fb7185] hover:bg-[#f43f5e] text-[#0f0f14] text-sm font-semibold"
              >
                Simpan Kenangan
              </button>
            </div>
          )}

          {payload.kind === 'GOAL_COMPLETE' && (
            <div className="space-y-3">
              <div className="space-y-2">
                {payload.titles.map((title, idx) => (
                  <div
                    key={idx}
                    className="rounded-xl bg-[#0f0f14] border border-[#f59e0b]/40 p-3 flex items-center gap-2 text-sm font-semibold text-[#f3f1ec]"
                  >
                    <CheckCircle2 className="w-5 h-5 text-[#4ade80] shrink-0" aria-hidden="true" />
                    <span>{title}</span>
                  </div>
                ))}
              </div>
              <button
                type="button"
                onClick={() => onDismiss(true)}
                className="press-scale min-h-[48px] w-full rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold"
              >
                Lanjutkan
              </button>
            </div>
          )}

          {payload.kind === 'EXPLORE_OUTCOME' && (
            <div className="space-y-3">
              <div className="rounded-2xl bg-[#0f0f14] border border-[#8b5cf6]/40 p-3.5 space-y-1.5">
                <div className="flex items-center gap-1.5 text-xs font-semibold text-[#a78bfa]">
                  <Compass className="w-4 h-4" aria-hidden="true" />
                  <span>+{payload.outcome.progressGain}% Jelajah Wilayah</span>
                </div>
                <p className="text-sm text-[#cbc6bc] leading-relaxed">{payload.outcome.description}</p>
              </div>
              <button
                type="button"
                onClick={() => onDismiss(true)}
                className="press-scale min-h-[48px] w-full rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold"
              >
                Mengerti
              </button>
            </div>
          )}

          {payload.kind === 'QUICK_RECOVERY' && (
            <QuickRecoveryBody player={player} onRecovery={onRecovery} />
          )}

          {payload.kind === 'CONFIRM_NEW_GAME' && (
            <div className="space-y-4">
              <div className="flex items-start gap-3">
                <div className="w-10 h-10 rounded-xl bg-[#ef4444]/15 text-[#ef4444] flex items-center justify-center shrink-0">
                  <AlertTriangle className="w-5 h-5" aria-hidden="true" />
                </div>
                <p className="text-sm text-[#a8a49c] leading-relaxed">
                  Semua progres hari, uang, level pahlawan, inventori, dan catatan perjalanan akan dihapus dan dimulai ulang dari Hari ke-1.
                </p>
              </div>
              <div className="flex flex-col sm:flex-row gap-2">
                <button
                  type="button"
                  onClick={() => onDismiss(true)}
                  className="press-scale flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#2d2d40] text-sm font-medium text-[#e6e2d8]"
                >
                  Batal
                </button>
                <button
                  type="button"
                  onClick={onConfirmNewGame}
                  className="press-scale flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#ef4444] hover:bg-[#dc2626] text-sm font-semibold text-white"
                >
                  Ya, Mulai Baru
                </button>
              </div>
            </div>
          )}

          {payload.kind === 'DEBUG_MENU' && (
            <DebugMenuBody
              player={player}
              onApply={(overrides) => {
                onApplyDebug(overrides);
                onDismiss(true);
              }}
              onRunSelfTest={onRunSelfTest}
              onCancel={() => onDismiss(true)}
            />
          )}
        </div>
      </div>
    </div>
  );
}

function QuickRecoveryBody({
  player,
  onRecovery,
}: {
  player: PlayerState;
  onRecovery: (actionId: string) => void;
}) {
  const maxHp = getPlayerMaxHp(player);
  const maxEnergy = getPlayerMaxEnergy(player);
  const homeBonus = getHomeBonuses(player);
  const bizPerks = getOwnedBusinessPerks(player);
  const needsHp = player.hp < maxHp || player.mustRest;
  const needsEnergy = player.energy < maxEnergy;
  const freeLimit = ScaleConfig.FREE_REST_DAILY_LIMIT;
  const freeExhausted = freeLimit !== null && (player.dailyFieldRestUsed ?? 0) >= freeLimit;

  const sortedActions = [...RECOVERY_ACTIONS].sort((a, b) => {
    if (a.moneyCost === 0 && b.moneyCost > 0) return -1;
    if (a.moneyCost > 0 && b.moneyCost === 0) return 1;
    return a.moneyCost - b.moneyCost;
  });

  return (
    <div className="space-y-2.5">
      <div className="flex flex-wrap items-center justify-between gap-2 text-xs font-mono tabular-nums text-[#cbc6bc]">
        <div className="flex items-center gap-3">
          <span className="flex items-center gap-1">
            <Heart className="w-3.5 h-3.5 text-[#ef4444]" aria-hidden="true" />
            <span>
              HP {formatCompactNumber(player.hp)}/{formatCompactNumber(maxHp)}
            </span>
          </span>
          <span className="flex items-center gap-1">
            <Zap className="w-3.5 h-3.5 text-[#f59e0b]" aria-hidden="true" />
            <span>
              Energi {player.energy}/{maxEnergy}
            </span>
          </span>
        </div>
        <span className="text-[#f59e0b] font-semibold">{formatCompactRupiah(player.money)}</span>
      </div>

      {!needsHp && !needsEnergy && (
        <div className="rounded-xl bg-[#4ade80]/10 border border-[#4ade80]/30 px-3 py-2 text-xs text-[#bbf7d0]">
          HP dan Energi pahlawan saat ini sudah penuh.
        </div>
      )}

      {sortedActions.map((action) => {
        const isRest = action.id === 'REST' || action.kind === 'REST';
        const isFree = action.moneyCost <= 0;
        const reqLv = action.minLevel ?? 1;
        const meetsLv = player.heroLevel >= reqLv;
        const canAfford = player.money >= action.moneyCost;
        const extraEnergy = isRest ? homeBonus.bedroomEnergyBonus + bizPerks.restExtraEnergy : 0;
        const extraHp = isRest ? homeBonus.bedroomHpBonus + bizPerks.restExtraHp : 0;
        const totalEnergyGain = action.energyRestore + extraEnergy;
        const totalHpGain = action.hpRestore + extraHp;
        const helps = (needsHp && (totalHpGain > 0 || isRest)) || (needsEnergy && totalEnergyGain > 0);
        const blockedByLimit = isFree && freeExhausted;
        const enabled = meetsLv && canAfford && helps && !blockedByLimit;
        const Icon = isRest ? Moon : Coffee;

        const costText = isFree ? 'Gratis' : formatCompactRupiah(action.moneyCost);
        const buttonText = !meetsLv
          ? `Lv ${reqLv}+`
          : !helps
            ? 'Sudah Penuh'
            : blockedByLimit
              ? 'Batas Habis'
              : costText;

        return (
          <div
            key={action.id}
            className={`rounded-2xl bg-[#0f0f14] border px-3 py-2.5 flex flex-col sm:flex-row sm:items-center justify-between gap-2.5 ${
              enabled ? 'border-white/[0.08]' : 'border-white/[0.04] opacity-55'
            }`}
          >
            <div className="flex items-start gap-2.5 min-w-0 flex-1">
              <div
                className={`w-9 h-9 rounded-xl flex items-center justify-center shrink-0 mt-0.5 ${
                  isFree ? 'bg-[#4ade80]/15 text-[#4ade80]' : 'bg-[#f59e0b]/15 text-[#f59e0b]'
                }`}
              >
                <Icon className="w-4 h-4" aria-hidden="true" />
              </div>
              <div className="min-w-0 space-y-0.5">
                <div className="flex flex-wrap items-center gap-1.5">
                  <span className="text-sm font-semibold text-[#f3f1ec]">{action.name}</span>
                  {reqLv > 1 && (
                    <span className={`text-[11px] font-mono ${meetsLv ? 'text-[#a78bfa]' : 'text-[#ef4444]'}`}>
                      Lv {reqLv}+
                    </span>
                  )}
                </div>
                <p className="text-xs font-mono tabular-nums text-[#cbc6bc]">
                  +{totalEnergyGain} Energi · +{totalHpGain >= 9000 ? 'Penuh' : totalHpGain} HP
                </p>
              </div>
            </div>

            <button
              type="button"
              disabled={!enabled}
              onClick={() => onRecovery(action.id)}
              className={`press-scale min-h-[48px] px-4 py-2 rounded-xl text-xs font-semibold shrink-0 whitespace-nowrap ${
                isFree
                  ? 'bg-[#4ade80] hover:bg-[#86efac] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14]'
                  : 'bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14]'
              }`}
            >
              {buttonText}
            </button>
          </div>
        );
      })}
    </div>
  );
}

function DebugMenuBody({
  player,
  onApply,
  onRunSelfTest,
  onCancel,
}: {
  player: PlayerState;
  onApply: (overrides: { heroLevel?: number; money?: number; energy?: number; careerRank?: number }) => void;
  onRunSelfTest: () => SelfTestReport;
  onCancel: () => void;
}) {
  const maxEnergy = getPlayerMaxEnergy(player);
  const [levelInput, setLevelInput] = useState(String(player.heroLevel));
  const [moneyInput, setMoneyInput] = useState(String(player.money));
  const [energyInput, setEnergyInput] = useState(String(player.energy));
  const [careerRankInput, setCareerRankInput] = useState(String(player.careerRank ?? 1));
  const [selfTestReport, setSelfTestReport] = useState<SelfTestReport | null>(null);

  useEffect(() => {
    setLevelInput(String(player.heroLevel));
    setMoneyInput(String(player.money));
    setEnergyInput(String(player.energy));
    setCareerRankInput(String(player.careerRank ?? 1));
  }, [player.heroLevel, player.money, player.energy, player.careerRank]);

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const lv = Math.max(1, Math.min(GameConfig.MAX_HERO_LEVEL, Math.floor(Number(levelInput) || 1)));
    const mon = Math.max(0, Math.floor(Number(moneyInput) || 0));
    const eng = Math.max(0, Math.min(GameConfig.HARD_MAX_ENERGY_CAP, Math.floor(Number(energyInput) || 0)));
    const cr = Math.max(1, Math.min(GameConfig.MAX_CAREER_RANK, Math.floor(Number(careerRankInput) || 1)));
    onApply({ heroLevel: lv, money: mon, energy: eng, careerRank: cr });
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-3">
      <div className="space-y-1">
        <label htmlFor="dbg-level" className="block text-xs font-medium text-[#cbc6bc]">
          Level Pahlawan (1–{GameConfig.MAX_HERO_LEVEL})
        </label>
        <input
          id="dbg-level"
          type="number"
          min={1}
          max={GameConfig.MAX_HERO_LEVEL}
          value={levelInput}
          onChange={(e) => setLevelInput(e.target.value)}
          className="w-full min-h-[48px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
        />
      </div>

      <div className="space-y-1">
        <label htmlFor="dbg-money" className="block text-xs font-medium text-[#cbc6bc]">
          Uang (Rp)
        </label>
        <input
          id="dbg-money"
          type="number"
          min={0}
          value={moneyInput}
          onChange={(e) => setMoneyInput(e.target.value)}
          className="w-full min-h-[48px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
        />
      </div>

      <div className="space-y-1">
        <label htmlFor="dbg-energy" className="block text-xs font-medium text-[#cbc6bc]">
          Energi (Saat ini maks {maxEnergy})
        </label>
        <input
          id="dbg-energy"
          type="number"
          min={0}
          max={GameConfig.HARD_MAX_ENERGY_CAP}
          value={energyInput}
          onChange={(e) => setEnergyInput(e.target.value)}
          className="w-full min-h-[48px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
        />
      </div>

      <div className="space-y-1">
        <label htmlFor="dbg-career-rank" className="block text-xs font-medium text-[#cbc6bc]">
          Atur Peringkat Karier (1–{GameConfig.MAX_CAREER_RANK})
        </label>
        <input
          id="dbg-career-rank"
          type="number"
          min={1}
          max={GameConfig.MAX_CAREER_RANK}
          value={careerRankInput}
          onChange={(e) => setCareerRankInput(e.target.value)}
          className="w-full min-h-[48px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
        />
      </div>

      <div className="flex flex-wrap gap-2 pt-1">
        <button
          type="button"
          onClick={() => {
            setLevelInput('100');
            setMoneyInput('50000000');
            setEnergyInput(String(maxEnergy));
          }}
          className="min-h-[48px] px-3.5 py-2 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#a78bfa]"
        >
          Lv 100
        </button>
        <button
          type="button"
          onClick={() => {
            setLevelInput('500');
            setMoneyInput('5000000000');
            setEnergyInput(String(maxEnergy));
          }}
          className="min-h-[48px] px-3.5 py-2 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#a78bfa]"
        >
          Lv 500
        </button>
        <button
          type="button"
          onClick={() => {
            setLevelInput('1000');
            setMoneyInput('500000000000');
            setEnergyInput(String(maxEnergy));
          }}
          className="min-h-[48px] px-3.5 py-2 rounded-xl bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#f59e0b]"
        >
          Lv 1000
        </button>
      </div>

      <div className="pt-2 border-t border-white/[0.08] space-y-2">
        <button
          type="button"
          onClick={() => setSelfTestReport(onRunSelfTest())}
          className="w-full min-h-[48px] px-3 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-[#8b5cf6]/45 text-xs font-semibold text-[#a78bfa] flex items-center justify-center gap-2"
        >
          <FlaskConical className="w-4 h-4" aria-hidden="true" />
          <span>Uji Mandiri Ekspor / Hapus / Impor</span>
        </button>

        {selfTestReport && (
          <div
            className={`rounded-xl p-3 text-xs space-y-1 border ${
              selfTestReport.ok
                ? 'bg-[#4ade80]/10 border-[#4ade80]/35 text-[#bbf7d0]'
                : 'bg-[#ef4444]/15 border-[#ef4444]/40 text-[#fecaca]'
            }`}
          >
            <div className="font-semibold flex items-center gap-1.5">
              <Wrench className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
              <span>{selfTestReport.summary}</span>
            </div>
            <ul className="space-y-0.5 font-mono text-[11px] opacity-90">
              {selfTestReport.details.map((line, i) => (
                <li key={i}>{line}</li>
              ))}
            </ul>
          </div>
        )}
      </div>

      <div className="flex gap-2 pt-2">
        <button
          type="button"
          onClick={onCancel}
          className="flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] text-sm font-semibold text-[#cbc6bc]"
        >
          Batal
        </button>
        <button
          type="submit"
          className="flex-1 min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold"
        >
          Terapkan
        </button>
      </div>
    </form>
  );
}
