import { Calendar, Coins, Crown, RotateCcw, Swords, Trophy } from 'lucide-react';
import { formatCompactRupiah } from '../game/engine';
import { ScaleConfig } from '../game/scaling';

interface EndingModalProps {
  open: boolean;
  totalDays: number;
  questsWon: number;
  totalMoneyEarned: number;
  canRebirth?: boolean;
  onPlayAgain: () => void;
  onPerformRebirth?: () => void;
  onContinueExploring: () => void;
}

export function EndingModal({
  open,
  totalDays,
  questsWon,
  totalMoneyEarned,
  canRebirth = false,
  onPlayAgain,
  onPerformRebirth,
  onContinueExploring,
}: EndingModalProps) {
  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80"
      role="dialog"
      aria-modal="true"
      aria-labelledby="ending-title"
    >
      <div className="w-full max-w-md rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/40 p-6 space-y-5 shadow-2xl">
        <div className="space-y-2 text-center">
          <div className="w-12 h-12 rounded-2xl bg-[#f59e0b]/15 text-[#f59e0b] flex items-center justify-center mx-auto">
            <Trophy className="w-6 h-6" aria-hidden="true" />
          </div>
          <p className="text-xs font-semibold text-[#8b5cf6] tracking-wide">
            Puncak Level 1000 · Takhta Keabadian
          </p>
          <h2 id="ending-title" className="font-['Fraunces',Georgia,serif] text-2xl font-semibold text-[#f3f1ec]">
            Penguasa Abadi Dua Dunia
          </h2>
          <p className="text-sm text-[#cbc6bc] leading-relaxed">
            Kaisar Kosmos telah ditumbangkan di Level 1000! Keseimbangan antara kehidupan sehari-hari dan seluruh 20 alam Pedang &amp; Sihir kini abadi.
          </p>
        </div>

        <div className="grid grid-cols-3 gap-2.5 text-center font-mono tabular-nums">
          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3 space-y-1">
            <Calendar className="w-4 h-4 text-[#f59e0b] mx-auto" aria-hidden="true" />
            <div className="text-xs text-[#9e9a91]">Total Hari</div>
            <div className="text-base font-semibold text-[#f3f1ec]">{totalDays}</div>
          </div>
          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3 space-y-1">
            <Swords className="w-4 h-4 text-[#8b5cf6] mx-auto" aria-hidden="true" />
            <div className="text-xs text-[#9e9a91]">Misi Menang</div>
            <div className="text-base font-semibold text-[#f3f1ec]">{questsWon}</div>
          </div>
          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3 space-y-1">
            <Coins className="w-4 h-4 text-[#f59e0b] mx-auto" aria-hidden="true" />
            <div className="text-xs text-[#9e9a91]">Penghasilan</div>
            <div className="text-xs font-semibold text-[#f3f1ec] leading-tight pt-0.5">
              {formatCompactRupiah(totalMoneyEarned)}
            </div>
          </div>
        </div>

        <div className="flex flex-col gap-2.5">
          {canRebirth && onPerformRebirth && (
            <button
              type="button"
              onClick={onPerformRebirth}
              className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold flex items-center justify-center gap-2 whitespace-nowrap"
            >
              <Crown className="w-4 h-4" aria-hidden="true" />
              <span>Reinkarnasi (+{ScaleConfig.REBIRTH_STAT_BONUS_PCT}% Stat Permanen)</span>
            </button>
          )}
          <div className="flex flex-col sm:flex-row gap-2.5">
            <button
              type="button"
              onClick={onPlayAgain}
              className="press-scale flex-1 min-h-[48px] px-4 py-2.5 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold flex items-center justify-center gap-2 whitespace-nowrap"
            >
              <RotateCcw className="w-4 h-4" aria-hidden="true" />
              <span>Main Lagi</span>
            </button>
            <button
              type="button"
              onClick={onContinueExploring}
              className="press-scale flex-1 min-h-[48px] px-4 py-2.5 rounded-xl bg-[#242433] hover:bg-[#2e2e40] text-[#f3f1ec] text-sm font-semibold whitespace-nowrap"
            >
              Lanjut Jelajahi
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
