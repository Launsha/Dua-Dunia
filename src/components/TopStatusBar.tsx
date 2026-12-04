import {
  BookOpen,
  Calendar,
  CloudFog,
  CloudRain,
  Coins,
  Crown,
  Flame,
  Moon,
  RotateCcw,
  ScrollText,
  Settings,
  Shield,
  Sparkles,
  Sun,
  Sword,
  Utensils,
  Wind,
  Zap,
} from 'lucide-react';
import {
  formatCompactRupiah,
  formatRupiah,
  getHeroTier,
  getPlayerMaxEnergy,
  getWeatherMeta,
} from '../game/engine';
import type { GameTab, PlayerState } from '../game/types';

interface TopStatusBarProps {
  player: PlayerState;
  activeTab: GameTab;
  inLog: boolean;
  inSettings: boolean;
  backupDue?: boolean;
  logAttention?: boolean;
  onOpenLog: () => void;
  onOpenSettings: () => void;
  onRequestNewGame: () => void;
}

export function TopStatusBar({
  player,
  activeTab,
  inLog,
  inSettings,
  backupDue = false,
  logAttention = false,
  onOpenLog,
  onOpenSettings,
  onRequestNewGame,
}: TopStatusBarProps) {
  const { day, energy, money } = player;
  const maxEnergy = getPlayerMaxEnergy(player);
  const heroTier = getHeroTier(player.heroLevel);
  const isFantasy = activeTab === 'FANTASY';
  const accentHex = isFantasy ? '#8b5cf6' : '#f59e0b';
  const energyPct = Math.max(0, Math.min(100, Math.round((energy / Math.max(1, maxEnergy)) * 100)));
  const isLowEnergy = energy <= 20;

  const activeBuffs: Array<{ id: string; label: string; color: string; Icon: typeof Flame }> = [];
  if (player.activePotionAttackBonus > 0) {
    activeBuffs.push({
      id: 'focus',
      label: `+${player.activePotionAttackBonus}% Fokus`,
      color: '#a78bfa',
      Icon: Flame,
    });
  }
  if ((player.strengthTonicBonus ?? 0) > 0) {
    activeBuffs.push({
      id: 'tonic',
      label: `+${player.strengthTonicBonus} Kuat`,
      color: '#f59e0b',
      Icon: Sword,
    });
  }
  if (player.luckyCharmActive) {
    activeBuffs.push({
      id: 'lucky_charm',
      label: '+15% Hoki',
      color: '#4ade80',
      Icon: Sparkles,
    });
  }
  if (player.teleportScrollActive) {
    activeBuffs.push({
      id: 'teleport',
      label: '-50% Energi Misi',
      color: '#38bdf8',
      Icon: Wind,
    });
  }
  if ((player.mealWinBonusPct ?? 0) > 0) {
    activeBuffs.push({
      id: 'meal_win',
      label: `+${player.mealWinBonusPct}% Masakan`,
      color: '#f59e0b',
      Icon: Utensils,
    });
  }
  if ((player.mealHpBuff ?? 0) > 0) {
    activeBuffs.push({
      id: 'meal_hp',
      label: `Serap ${player.mealHpBuff} HP`,
      color: '#f59e0b',
      Icon: Utensils,
    });
  }
  if ((player.libraryXpBonusPct ?? 0) > 0) {
    activeBuffs.push({
      id: 'library_xp',
      label: `+${player.libraryXpBonusPct}% XP`,
      color: '#38bdf8',
      Icon: BookOpen,
    });
  }
  if (player.shieldScrollActive) {
    activeBuffs.push({
      id: 'shield',
      label: 'Perisai Misi',
      color: '#a78bfa',
      Icon: Shield,
    });
  }
  if (player.treasureScrollActive) {
    activeBuffs.push({
      id: 'treasure',
      label: '+50% Jarahan',
      color: '#f59e0b',
      Icon: Sparkles,
    });
  }
  if (isFantasy) {
    const weather = getWeatherMeta(player.weather ?? 'CLEAR');
    const WeatherIcon = weather.id === 'RAIN' ? CloudRain : weather.id === 'FOG' ? CloudFog : Sun;
    if (weather.id !== 'CLEAR') {
      activeBuffs.push({
        id: 'weather',
        label: weather.label,
        color: '#38bdf8',
        Icon: WeatherIcon,
      });
    }
    if (player.timeOfDay === 'NIGHT') {
      activeBuffs.push({
        id: 'night_mode',
        label: 'Malam (+25% XP)',
        color: '#c084fc',
        Icon: Moon,
      });
    }
  }

  return (
    <header className="sticky top-0 z-30 bg-[#0f0f14]/98 backdrop-blur-md border-b border-white/[0.07] safe-pt">
      <div className="max-w-6xl mx-auto px-2.5 sm:px-6 py-1.5 space-y-1.5 sm:space-y-0 sm:h-16 sm:flex sm:items-center sm:justify-between sm:gap-4">
        {/* Row 1 (Mobile) / Left+Actions (Desktop) */}
        <div className="flex items-center justify-between gap-2 min-w-0 sm:flex-1">
          {/* Day + Tier/Lv + Desktop Energy */}
          <div className="flex items-center gap-2 sm:gap-3 min-w-0 flex-1">
            <div className="flex items-center gap-1.5 shrink-0">
              <Calendar className="w-4 h-4 shrink-0" style={{ color: accentHex }} aria-hidden="true" />
              <span className="text-sm sm:text-base font-semibold text-[#f3f1ec] tabular-nums whitespace-nowrap">
                Hari {day}
              </span>
            </div>

            <span className="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg bg-[#1a1a24] border border-white/[0.07] text-[11px] font-mono text-[#a78bfa] shrink-0 whitespace-nowrap">
              {(player.rebirthCount ?? 0) > 0 && <Crown className="w-3 h-3 text-[#f59e0b]" aria-hidden="true" />}
              <span>
                T{heroTier}·Lv{player.heroLevel}
                {(player.rebirthCount ?? 0) > 0 ? `·R${player.rebirthCount}` : ''}
              </span>
            </span>

            {/* Desktop inline Energy */}
            <div className="hidden sm:flex items-center gap-2 flex-1 min-w-[140px] max-w-[200px]">
              <Zap
                className="w-4 h-4 shrink-0"
                style={{ color: isLowEnergy ? '#ef4444' : accentHex }}
                aria-hidden="true"
              />
              <div className="flex-1 min-w-0">
                <div className="flex items-center justify-between text-[11px] font-medium leading-none mb-1 tabular-nums">
                  <span className="text-[#9e9a91] whitespace-nowrap">Energi</span>
                  <span className={`${isLowEnergy ? 'text-[#ef4444]' : 'text-[#f3f1ec]'} whitespace-nowrap font-mono`}>
                    {energy}/{maxEnergy}
                  </span>
                </div>
                <div
                  className="h-1.5 w-full rounded-full bg-[#1a1a24] overflow-hidden"
                  role="progressbar"
                  aria-label="Energi"
                  aria-valuenow={energy}
                  aria-valuemin={0}
                  aria-valuemax={maxEnergy}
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

            {/* Desktop inline active quest buffs */}
            {activeBuffs.length > 0 && (
              <div className="hidden lg:flex items-center gap-1.5" aria-label="Buff Misi Aktif">
                {activeBuffs.slice(0, 3).map(({ id, label, color, Icon }) => (
                  <span
                    key={id}
                    title={`Buff 1 misi: ${label}`}
                    className="inline-flex items-center gap-1 px-2 py-1 rounded-lg bg-[#1a1a24] border border-white/[0.08] text-[11px] font-medium text-[#e6e2d8] whitespace-nowrap"
                  >
                    <Icon className="w-3.5 h-3.5 shrink-0" style={{ color }} aria-hidden="true" />
                    <span>{label}</span>
                  </span>
                ))}
              </div>
            )}
          </div>

          {/* Right: Money + 48x48 Utility Buttons (Log, Settings, New Game) */}
          <div className="flex items-center gap-1 sm:gap-1.5 shrink-0">
            <div className="flex items-center gap-1 px-2 sm:px-2.5 py-1.5 rounded-xl bg-[#1a1a24] border border-white/[0.06] min-h-[40px]">
              <Coins className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span className="text-xs sm:text-sm font-semibold text-[#f3f1ec] font-mono tabular-nums whitespace-nowrap">
                <span className="md:hidden">{formatCompactRupiah(money)}</span>
                <span className="hidden md:inline">{formatRupiah(money)}</span>
              </span>
            </div>

            <button
              type="button"
              onClick={(e) => {
                e.currentTarget.blur();
                onOpenLog();
              }}
              aria-label="Catatan & Tujuan"
              title="Catatan & Tujuan"
              aria-current={inLog ? 'page' : undefined}
              className={`relative press-scale min-w-[48px] min-h-[48px] rounded-xl border flex items-center justify-center transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#8b5cf6] ${
                inLog
                  ? 'bg-[#8b5cf6]/20 border-[#8b5cf6]/60 text-[#a78bfa]'
                  : 'bg-[#1a1a24] hover:bg-[#242433] border-white/[0.06] text-[#b8b3a8] hover:text-[#a78bfa]'
              }`}
            >
              <ScrollText className="w-4 h-4" aria-hidden="true" />
              {logAttention && (
                <span
                  aria-hidden="true"
                  className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-[#f59e0b]"
                />
              )}
            </button>

            <button
              type="button"
              onClick={(e) => {
                e.currentTarget.blur();
                onOpenSettings();
              }}
              aria-label="Pengaturan & Ekspor Simpanan"
              title="Pengaturan & Cadangan"
              aria-current={inSettings ? 'page' : undefined}
              className={`relative press-scale min-w-[48px] min-h-[48px] rounded-xl border flex items-center justify-center transition-colors focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#f59e0b] ${
                inSettings
                  ? 'bg-[#f59e0b]/20 border-[#f59e0b]/60 text-[#f59e0b]'
                  : 'bg-[#1a1a24] hover:bg-[#242433] border-white/[0.06] text-[#b8b3a8] hover:text-[#f59e0b]'
              }`}
            >
              <Settings className="w-4 h-4" aria-hidden="true" />
              {backupDue && (
                <span
                  aria-hidden="true"
                  className="absolute top-2.5 right-2.5 w-2 h-2 rounded-full bg-[#f59e0b]"
                />
              )}
            </button>

            <button
              type="button"
              onClick={(e) => {
                e.currentTarget.blur();
                onRequestNewGame();
              }}
              aria-label="Permainan Baru"
              title="Permainan Baru"
              className="hidden sm:flex press-scale min-w-[48px] min-h-[48px] rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.06] items-center justify-center text-[#b8b3a8] hover:text-[#ef4444] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#ef4444]"
            >
              <RotateCcw className="w-4 h-4" aria-hidden="true" />
            </button>
          </div>
        </div>

        {/* Row 2 (Mobile < sm): Full Energy Readout Always Visible */}
        <div className="sm:hidden flex items-center gap-2 pb-0.5">
          <Zap
            className="w-3.5 h-3.5 shrink-0"
            style={{ color: isLowEnergy ? '#ef4444' : accentHex }}
            aria-hidden="true"
          />
          <span className="text-xs font-medium text-[#cbc6bc] shrink-0 whitespace-nowrap font-mono tabular-nums">
            Energi <strong className={isLowEnergy ? 'text-[#ef4444]' : 'text-[#f3f1ec]'}>{energy}/{maxEnergy}</strong>
          </span>
          <div
            className="flex-1 h-1.5 rounded-full bg-[#1a1a24] overflow-hidden"
            role="progressbar"
            aria-label="Energi"
            aria-valuenow={energy}
            aria-valuemin={0}
            aria-valuemax={maxEnergy}
          >
            <div
              className="h-full rounded-full transition-[width,background-color] duration-200"
              style={{
                width: `${energyPct}%`,
                backgroundColor: isLowEnergy ? '#ef4444' : accentHex,
              }}
            />
          </div>
          <button
            type="button"
            onClick={(e) => {
              e.currentTarget.blur();
              onRequestNewGame();
            }}
            aria-label="Permainan Baru"
            title="Permainan Baru"
            className="press-scale min-w-[48px] min-h-[48px] -my-2 rounded-xl flex items-center justify-center text-[#9e9a91] hover:text-[#ef4444] shrink-0"
          >
            <RotateCcw className="w-3.5 h-3.5" aria-hidden="true" />
          </button>
        </div>
      </div>

      {/* Compact buff bar on < lg viewports */}
      {activeBuffs.length > 0 && (
        <div
          className="lg:hidden border-t border-white/[0.05] px-2.5 sm:px-6 py-1.5 flex items-center gap-1.5 overflow-x-auto no-scrollbar"
          aria-label="Buff Misi Aktif"
        >
          <span className="text-[10px] font-medium text-[#9e9a91] shrink-0">Buff:</span>
          {activeBuffs.map(({ id, label, color, Icon }) => (
            <span
              key={id}
              className="inline-flex items-center gap-1 px-2 py-0.5 rounded-lg bg-[#1a1a24] border border-white/[0.08] text-[11px] font-medium text-[#e6e2d8] shrink-0 whitespace-nowrap"
            >
              <Icon className="w-3 h-3 shrink-0" style={{ color }} aria-hidden="true" />
              <span>{label}</span>
            </span>
          ))}
        </div>
      )}
    </header>
  );
}
