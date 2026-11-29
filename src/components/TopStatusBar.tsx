import { Calendar, Coins, RotateCcw, Volume2, VolumeX, Zap } from 'lucide-react';
import { GameConfig } from '../game/config';
import { formatCompactRupiah, formatRupiah } from '../game/engine';
import type { GameTab } from '../game/types';

interface TopStatusBarProps {
  day: number;
  energy: number;
  money: number;
  activeTab: GameTab;
  muted: boolean;
  onToggleMute: () => void;
  onRequestNewGame: () => void;
}

export function TopStatusBar({
  day,
  energy,
  money,
  activeTab,
  muted,
  onToggleMute,
  onRequestNewGame,
}: TopStatusBarProps) {
  const isFantasy = activeTab === 'FANTASY';
  const accentHex = isFantasy ? '#8b5cf6' : '#f59e0b';
  const energyPct = Math.max(0, Math.min(100, Math.round((energy / GameConfig.MAX_ENERGY) * 100)));
  const isLowEnergy = energy <= 20;

  return (
    <header className="sticky top-0 z-30 bg-[#0f0f14] border-b border-white/[0.07]">
      <div className="max-w-6xl mx-auto px-2.5 min-[400px]:px-3 sm:px-6 h-14 flex items-center justify-between gap-1.5 min-[400px]:gap-2.5 sm:gap-4">
        {/* Left: Day + Energy Bar */}
        <div className="flex items-center gap-2 min-[400px]:gap-2.5 sm:gap-5 flex-1 min-w-0">
          <div className="flex items-center gap-1 min-[400px]:gap-1.5 shrink-0">
            <Calendar className="w-3.5 h-3.5 min-[400px]:w-4 min-[400px]:h-4 shrink-0" style={{ color: accentHex }} aria-hidden="true" />
            <span className="text-sm sm:text-base font-semibold text-[#f3f1ec] tabular-nums whitespace-nowrap">
              Hari {day}
            </span>
          </div>

          <div className="flex items-center gap-1 min-[400px]:gap-1.5 sm:gap-2 flex-1 min-w-0 max-w-[180px]">
            <Zap
              className="w-3.5 h-3.5 min-[400px]:w-4 min-[400px]:h-4 shrink-0"
              style={{ color: isLowEnergy ? '#ef4444' : accentHex }}
              aria-hidden="true"
            />
            <div className="flex-1 min-w-0">
              <div className="flex items-center justify-between text-[11px] font-medium leading-none mb-1 tabular-nums">
                <span className="hidden min-[400px]:inline text-[#9e9a91] whitespace-nowrap">Energi</span>
                <span className={`${isLowEnergy ? 'text-[#ef4444]' : 'text-[#f3f1ec]'} whitespace-nowrap`}>
                  {energy}/{GameConfig.MAX_ENERGY}
                </span>
              </div>
              <div
                className="h-1.5 w-full rounded-full bg-[#1a1a24] overflow-hidden"
                role="progressbar"
                aria-label="Energi"
                aria-valuenow={energy}
                aria-valuemin={0}
                aria-valuemax={GameConfig.MAX_ENERGY}
              >
                <div
                  className="h-full rounded-full transition-[width,background-color] duration-200"
                  style={{
                    width: `${energyPct}%`,
                    backgroundColor: isLowEnergy ? '#ef4444' : accentHex,
                  }}
                />
              </div>
            </div>
          </div>
        </div>

        {/* Right: Money + Utility Actions */}
        <div className="flex items-center gap-1 sm:gap-2 shrink-0">
          <div className="flex items-center gap-1 px-2 min-[400px]:px-2.5 py-1.5 rounded-lg bg-[#1a1a24] border border-white/[0.06]">
            <Coins className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
            <span className="text-xs sm:text-sm font-semibold text-[#f3f1ec] font-mono tabular-nums whitespace-nowrap">
              <span className="min-[400px]:hidden">{formatCompactRupiah(money)}</span>
              <span className="hidden min-[400px]:inline">{formatRupiah(money)}</span>
            </span>
          </div>

          <button
            type="button"
            onClick={(e) => {
              e.currentTarget.blur();
              onToggleMute();
            }}
            aria-label={muted ? 'Aktifkan suara' : 'Bisukan suara'}
            title={muted ? 'Aktifkan suara (M)' : 'Bisukan suara (M)'}
            className="press-scale w-9 h-9 min-[400px]:w-11 min-[400px]:h-11 rounded-lg bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.06] flex items-center justify-center text-[#b8b3a8] hover:text-[#f3f1ec] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#f59e0b]"
          >
            {muted ? <VolumeX className="w-4 h-4" aria-hidden="true" /> : <Volume2 className="w-4 h-4" aria-hidden="true" />}
          </button>

          <button
            type="button"
            onClick={(e) => {
              e.currentTarget.blur();
              onRequestNewGame();
            }}
            aria-label="Permainan Baru"
            title="Permainan Baru"
            className="press-scale w-9 h-9 min-[400px]:w-11 min-[400px]:h-11 rounded-lg bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.06] flex items-center justify-center text-[#b8b3a8] hover:text-[#ef4444] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#ef4444]"
          >
            <RotateCcw className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>
      </div>
    </header>
  );
}
