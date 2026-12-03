import { Coffee, Heart, Moon, X, Zap } from 'lucide-react';
import { RECOVERY_ACTIONS } from '../game/config';
import {
  formatCompactNumber,
  formatRupiah,
  getHomeBonuses,
  getOwnedBusinessPerks,
  getPlayerMaxEnergy,
  getPlayerMaxHp,
  ScaleConfig,
} from '../game/engine';
import type { PlayerState } from '../game/types';

interface QuickRecoverySheetProps {
  open: boolean;
  player: PlayerState;
  onRecovery: (actionId: string) => void;
  onClose: () => void;
}

export function QuickRecoverySheet({ open, player, onRecovery, onClose }: QuickRecoverySheetProps) {
  if (!open) return null;

  const maxHp = getPlayerMaxHp(player);
  const maxEnergy = getPlayerMaxEnergy(player);
  const homeBonus = getHomeBonuses(player);
  const bizPerks = getOwnedBusinessPerks(player);
  const needsHp = player.hp < maxHp || player.mustRest;
  const needsEnergy = player.energy < maxEnergy;
  const freeLimit = ScaleConfig.FREE_REST_DAILY_LIMIT;
  const freeExhausted = freeLimit !== null && (player.dailyFieldRestUsed ?? 0) >= freeLimit;

  // Show free options first for one-tap access, then paid options sorted by cost
  const sortedActions = [...RECOVERY_ACTIONS].sort((a, b) => {
    if (a.moneyCost === 0 && b.moneyCost > 0) return -1;
    if (a.moneyCost > 0 && b.moneyCost === 0) return 1;
    return a.moneyCost - b.moneyCost;
  });

  return (
    <div
      className="fixed inset-0 z-[70] flex items-end sm:items-center justify-center bg-black/75 p-0 sm:p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="quick-recovery-title"
      onClick={onClose}
    >
      <div
        className="w-full sm:max-w-lg max-h-[82vh] flex flex-col rounded-t-2xl sm:rounded-2xl bg-[#1a1a24] border border-white/[0.1] shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-4 py-3.5 border-b border-white/[0.07] flex items-center justify-between gap-3">
          <div className="space-y-0.5 min-w-0">
            <h2 id="quick-recovery-title" className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Heart className="w-4 h-4 text-[#4ade80]" aria-hidden="true" />
              <span>Pemulihan Cepat</span>
            </h2>
            <div className="flex flex-wrap items-center gap-3 text-xs font-mono tabular-nums text-[#cbc6bc]">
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
              <span className="text-[#f59e0b]">{formatRupiah(player.money)}</span>
            </div>
          </div>

          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup Pemulihan Cepat"
            className="w-9 h-9 rounded-lg bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec] shrink-0"
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>

        <div className="p-3.5 overflow-y-auto space-y-2">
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

            const costText = isFree ? 'Gratis' : formatRupiah(action.moneyCost);
            const buttonText = !meetsLv
              ? `Lv ${reqLv}+`
              : !helps
                ? 'Sudah Penuh'
                : blockedByLimit
                  ? 'Batas Habis'
                  : !canAfford
                    ? costText
                    : isFree
                      ? 'Gratis'
                      : costText;

            return (
              <div
                key={action.id}
                className={`rounded-xl bg-[#0f0f14] border px-3 py-2.5 flex items-center justify-between gap-3 ${
                  enabled ? 'border-white/[0.08]' : 'border-white/[0.04] opacity-55'
                }`}
              >
                <div className="flex items-start gap-2.5 min-w-0">
                  <div
                    className={`w-9 h-9 rounded-lg flex items-center justify-center shrink-0 mt-0.5 ${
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
                  className={`press-scale min-h-[42px] px-3.5 py-1.5 rounded-xl text-xs font-semibold shrink-0 whitespace-nowrap ${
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
      </div>
    </div>
  );
}
