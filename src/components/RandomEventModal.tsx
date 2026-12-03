import { Heart, Sparkles, Sun, Zap } from 'lucide-react';
import { formatRupiah } from '../game/engine';
import type { RandomEventDefinition } from '../game/types';

interface RandomEventModalProps {
  event: RandomEventDefinition | null;
  playerMoney: number;
  onSelectChoice: (choiceId: string) => void;
  onOpenQuickRecovery?: () => void;
}

export function RandomEventModal({
  event,
  playerMoney,
  onSelectChoice,
  onOpenQuickRecovery,
}: RandomEventModalProps) {
  if (!event) return null;

  const isFantasy = event.world === 'FANTASY';
  const accentHex = isFantasy ? '#8b5cf6' : '#f59e0b';

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/75"
      role="dialog"
      aria-modal="true"
      aria-labelledby="random-event-title"
    >
      <div
        className="w-full max-w-md rounded-2xl bg-[#1a1a24] p-5 sm:p-6 space-y-5 shadow-2xl border"
        style={{ borderColor: `${accentHex}55` }}
      >
        <div className="space-y-2">
          <div className="flex items-center justify-between gap-2">
            <div className="flex items-center gap-2 text-xs font-semibold" style={{ color: accentHex }}>
              {isFantasy ? (
                <Sparkles className="w-4 h-4 shrink-0" aria-hidden="true" />
              ) : (
                <Sun className="w-4 h-4 shrink-0" aria-hidden="true" />
              )}
              <span>{isFantasy ? 'Kejadian Acak · Dunia Fantasi' : 'Kejadian Acak · Dunia Nyata'}</span>
            </div>

            {onOpenQuickRecovery && (
              <button
                type="button"
                onClick={onOpenQuickRecovery}
                className="press-scale min-h-[32px] px-2.5 py-1 rounded-lg bg-[#4ade80]/15 hover:bg-[#4ade80] border border-[#4ade80]/35 text-[11px] font-semibold text-[#4ade80] hover:text-[#0f0f14] flex items-center gap-1 shrink-0"
              >
                <Heart className="w-3 h-3" aria-hidden="true" />
                <Zap className="w-3 h-3" aria-hidden="true" />
                <span>Pemulihan Cepat</span>
              </button>
            )}
          </div>

          <h2 id="random-event-title" className="font-['Fraunces',Georgia,serif] text-xl font-semibold text-[#f3f1ec]">
            {event.title}
          </h2>

          <p className="text-sm text-[#cbc6bc] leading-relaxed">{event.text}</p>
        </div>

        <div className="space-y-2.5">
          {event.choices.map((choice) => {
            const lacksMoney = Boolean(choice.minMoneyCost && playerMoney < choice.minMoneyCost);
            const hasChance = typeof choice.chance === 'number' && choice.chance < 1;
            const chancePct = hasChance ? Math.round((choice.chance ?? 1) * 100) : null;

            return (
              <button
                key={choice.id}
                type="button"
                disabled={lacksMoney}
                onClick={() => onSelectChoice(choice.id)}
                className="press-scale w-full text-left min-h-[56px] p-3.5 rounded-xl bg-[#0f0f14] hover:bg-[#242433] disabled:opacity-45 disabled:hover:bg-[#0f0f14] border border-white/[0.08] transition-colors space-y-1"
              >
                <div className="flex items-center justify-between gap-2">
                  <span className="text-sm font-semibold text-[#f3f1ec]">{choice.label}</span>
                  {chancePct !== null && (
                    <span
                      className="text-xs font-mono font-semibold shrink-0"
                      style={{ color: accentHex }}
                    >
                      Peluang {chancePct}%
                    </span>
                  )}
                </div>
                <p className="text-xs text-[#9e9a91]">
                  {lacksMoney && choice.minMoneyCost
                    ? `Butuh ${formatRupiah(choice.minMoneyCost)} (uang tidak cukup)`
                    : choice.tradeoffHint}
                </p>
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
}
