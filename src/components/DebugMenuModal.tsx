import { useEffect, useState } from 'react';
import { FlaskConical, Wrench, X } from 'lucide-react';
import { GameConfig } from '../game/config';
import type { SelfTestReport } from '../game/types';

interface DebugMenuModalProps {
  open: boolean;
  currentLevel: number;
  currentMoney: number;
  currentEnergy: number;
  currentCareerRank: number;
  maxEnergy: number;
  onApply: (overrides: { heroLevel?: number; money?: number; energy?: number; careerRank?: number }) => void;
  onRunSelfTest: () => SelfTestReport;
  onClose: () => void;
}

export function DebugMenuModal({
  open,
  currentLevel,
  currentMoney,
  currentEnergy,
  currentCareerRank,
  maxEnergy,
  onApply,
  onRunSelfTest,
  onClose,
}: DebugMenuModalProps) {
  const [levelInput, setLevelInput] = useState(String(currentLevel));
  const [moneyInput, setMoneyInput] = useState(String(currentMoney));
  const [energyInput, setEnergyInput] = useState(String(currentEnergy));
  const [careerRankInput, setCareerRankInput] = useState(String(currentCareerRank));
  const [selfTestReport, setSelfTestReport] = useState<SelfTestReport | null>(null);

  useEffect(() => {
    if (!open) return;
    setLevelInput(String(currentLevel));
    setMoneyInput(String(currentMoney));
    setEnergyInput(String(currentEnergy));
    setCareerRankInput(String(currentCareerRank));
    setSelfTestReport(null);
  }, [open, currentLevel, currentMoney, currentEnergy, currentCareerRank]);

  if (!open) return null;

  const handleSubmit = (e: React.FormEvent) => {
    e.preventDefault();
    const lv = Math.max(1, Math.min(GameConfig.MAX_HERO_LEVEL, Math.floor(Number(levelInput) || 1)));
    const mon = Math.max(0, Math.floor(Number(moneyInput) || 0));
    const eng = Math.max(0, Math.min(GameConfig.HARD_MAX_ENERGY_CAP, Math.floor(Number(energyInput) || 0)));
    const cr = Math.max(1, Math.min(GameConfig.MAX_CAREER_RANK, Math.floor(Number(careerRankInput) || 1)));
    onApply({ heroLevel: lv, money: mon, energy: eng, careerRank: cr });
    onClose();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/80"
      role="dialog"
      aria-modal="true"
      aria-labelledby="debug-modal-title"
    >
      <div className="w-full max-w-md max-h-[88vh] overflow-y-auto rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/45 p-5 space-y-4 shadow-2xl">
        <div className="flex items-center justify-between gap-2">
          <h2 id="debug-modal-title" className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Wrench className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Menu Pengembang (Pengujian)</span>
          </h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup menu pengembang"
            className="w-8 h-8 rounded-lg hover:bg-white/10 flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec]"
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>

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
              className="w-full min-h-[42px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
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
              className="w-full min-h-[42px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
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
              className="w-full min-h-[42px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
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
              className="w-full min-h-[42px] px-3 rounded-xl bg-[#0f0f14] border border-white/[0.1] text-sm font-mono text-[#f3f1ec]"
            />
          </div>

          <div className="flex flex-wrap gap-1.5 pt-1">
            <button
              type="button"
              onClick={() => {
                setLevelInput('100');
                setMoneyInput('50000000');
                setEnergyInput(String(maxEnergy));
              }}
              className="min-h-[34px] px-2.5 py-1 rounded-lg bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#a78bfa]"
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
              className="min-h-[34px] px-2.5 py-1 rounded-lg bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#a78bfa]"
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
              className="min-h-[34px] px-2.5 py-1 rounded-lg bg-[#0f0f14] border border-white/[0.08] text-xs font-mono text-[#f59e0b]"
            >
              Lv 1000
            </button>
          </div>

          <div className="pt-2 border-t border-white/[0.08] space-y-2">
            <button
              type="button"
              onClick={() => setSelfTestReport(onRunSelfTest())}
              className="w-full min-h-[40px] px-3 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-[#8b5cf6]/45 text-xs font-semibold text-[#a78bfa] flex items-center justify-center gap-2"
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
                <div className="font-semibold">{selfTestReport.summary}</div>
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
              onClick={onClose}
              className="flex-1 min-h-[44px] px-4 py-2 rounded-xl bg-[#242433] text-sm font-semibold text-[#cbc6bc]"
            >
              Batal
            </button>
            <button
              type="submit"
              className="flex-1 min-h-[44px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold"
            >
              Terapkan
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
