import { useState } from 'react';
import { BookOpen, RotateCcw, ScrollText } from 'lucide-react';
import type { GameLog, WorldType } from '../game/types';

interface LogViewProps {
  logs: GameLog[];
  onRequestNewGame: () => void;
}

type WorldFilter = 'ALL' | WorldType;

export function LogView({ logs, onRequestNewGame }: LogViewProps) {
  const [filter, setFilter] = useState<WorldFilter>('ALL');

  const filtered = logs.filter((entry) => filter === 'ALL' || entry.world === filter);

  return (
    <div className="space-y-5">
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 sm:p-5 flex flex-col sm:flex-row sm:items-center justify-between gap-4">
        <div className="space-y-1">
          <p className="text-[11px] font-medium text-[#8b5cf6] tracking-wide">
            Jurnal Perjalanan
          </p>
          <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
            Catatan Dua Dunia
          </h1>
          <p className="text-sm text-[#a8a49c]">
            Rekaman setiap pekerjaan, kejadian tak terduga, dan pertempuranmu.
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

      {/* Filter Tabs */}
      <div className="flex items-center gap-1 p-1 rounded-xl bg-[#1a1a24] border border-white/[0.07] w-fit">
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
            className={`press-scale min-h-[40px] px-3.5 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
              filter === tab.id
                ? 'bg-[#8b5cf6] text-white'
                : 'text-[#a8a49c] hover:text-[#f3f1ec]'
            }`}
          >
            {tab.label}
          </button>
        ))}
      </div>

      {filtered.length === 0 ? (
        <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-8 text-center space-y-2.5">
          <ScrollText className="w-8 h-8 text-[#8e8a82] mx-auto" aria-hidden="true" />
          <h2 className="text-base font-semibold text-[#f3f1ec]">Belum Ada Catatan</h2>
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
    </div>
  );
}
