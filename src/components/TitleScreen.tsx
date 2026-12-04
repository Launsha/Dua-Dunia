import { useEffect, useRef, useState } from 'react';
import { BookOpen, Play, RotateCcw, Settings, Upload } from 'lucide-react';
import { formatCompactRupiah } from '../game/engine';
import { validateAndParseImportJson } from '../game/saveExport';
import type { SaveImportPreview } from '../game/types';

interface TitleScreenProps {
  hasSavedProgress: boolean;
  savedDay: number;
  savedLevel: number;
  onStart: (reset: boolean) => void;
  onImportSave?: (preview: SaveImportPreview) => void;
  onOpenSettings?: () => void;
}

export function TitleScreen({
  hasSavedProgress,
  savedDay,
  savedLevel,
  onStart,
  onImportSave,
  onOpenSettings,
}: TitleScreenProps) {
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [importError, setImportError] = useState<string | null>(null);
  const [importPreview, setImportPreview] = useState<SaveImportPreview | null>(null);

  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (importPreview) return;
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        onStart(false);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [onStart, importPreview]);

  const handleFilePick = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    setImportError(null);
    try {
      const text = await file.text();
      const parsed = validateAndParseImportJson(text);
      if (!parsed.ok) {
        setImportError(parsed.error);
        setImportPreview(null);
        return;
      }
      setImportPreview(parsed.preview);
    } catch {
      setImportError('Gagal membaca file simpanan.');
    }
  };

  return (
    <main className="relative min-h-screen w-full overflow-hidden bg-[#0f0f14] text-[#f3f1ec] flex flex-col justify-between safe-pt safe-pb">
      {/* Key-Art Backdrop */}
      <div className="absolute inset-0 pointer-events-none select-none">
        <img
          src="/src/assets/images/title_key_art_1795957504814.jpg"
          alt="Meja catatan harian berlentera hangat yang terhubung ke gerbang batu dunia fantasi"
          referrerPolicy="no-referrer"
          className="h-full w-full object-cover object-right opacity-85"
        />
        <div
          className="absolute inset-0"
          style={{
            background:
              'linear-gradient(90deg, #0f0f14 0%, rgba(15,15,20,0.95) 38%, rgba(15,15,20,0.68) 64%, rgba(15,15,20,0.25) 100%)',
          }}
        />
        <div
          className="absolute inset-0"
          style={{
            background: 'linear-gradient(180deg, rgba(15,15,20,0.45) 0%, transparent 35%, rgba(15,15,20,0.88) 100%)',
          }}
        />
      </div>

      {/* Top-right Settings Gear (reachable everywhere) */}
      {onOpenSettings && (
        <div className="relative z-10 flex justify-end px-4 pt-4 sm:px-12 lg:px-20">
          <button
            type="button"
            onClick={onOpenSettings}
            aria-label="Pengaturan & Ekspor Simpanan"
            title="Pengaturan & Cadangan"
            className="press-scale min-h-[48px] min-w-[48px] rounded-2xl bg-[#1a1a24]/90 hover:bg-[#242433] border border-white/[0.1] flex items-center justify-center text-[#f3f1ec]"
          >
            <Settings className="w-5 h-5 text-[#f59e0b]" aria-hidden="true" />
          </button>
        </div>
      )}

      <div className="relative z-10 flex-1 flex items-center px-4 py-8 sm:px-12 lg:px-20">
        <div className="max-w-xl w-full space-y-7">
          {/* Custom SVG Title Lockup */}
          <div className="space-y-4">
            <svg
              viewBox="0 0 360 88"
              className="w-64 sm:w-80 max-w-full h-auto overflow-visible"
              role="img"
              aria-label="Emblem Dua Dunia"
            >
              {/* Dual-world crest: Warm Lantern Diamond + Violet Rune Blade */}
              <g transform="translate(4, 10)">
                <path
                  d="M28 4 L52 34 L28 64 L4 34 Z"
                  fill="#1a1a24"
                  stroke="#f59e0b"
                  strokeWidth="2"
                />
                <path
                  d="M28 12 L44 34 L28 56 L12 34 Z"
                  fill="none"
                  stroke="#8b5cf6"
                  strokeWidth="1.5"
                  strokeDasharray="3 2"
                />
                <path d="M28 16 L28 52" stroke="#f3f1ec" strokeWidth="2.2" strokeLinecap="round" />
                <path d="M21 40 L35 40" stroke="#f59e0b" strokeWidth="2.2" strokeLinecap="round" />
                <circle cx="28" cy="24" r="3" fill="#8b5cf6" />
              </g>
              <text
                x="72"
                y="46"
                fill="#f3f1ec"
                fontFamily="Fraunces, Georgia, serif"
                fontWeight="700"
                fontSize="38"
                letterSpacing="0.01em"
              >
                Dua Dunia
              </text>
              <text
                x="74"
                y="68"
                fill="#a8a49c"
                fontFamily="Plus Jakarta Sans, sans-serif"
                fontWeight="500"
                fontSize="13"
                letterSpacing="0.08em"
              >
                CATATAN HIDUP &amp; PEDANG SIHIR
              </text>
            </svg>

            <p className="text-sm sm:text-base text-[#cbc6bc] leading-relaxed max-w-md">
              Cari nafkah di Dunia Nyata untuk membekali pahlawanmu, lalu taklukkan misi Pedang &amp; Sihir dan jual jarahannya kembali. Satu kolam energi untuk setiap pilihan.
            </p>
          </div>

          {/* Primary & Secondary CTAs */}
          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-3 max-w-md">
            <button
              type="button"
              data-start="true"
              onClick={() => onStart(false)}
              className="press-scale min-h-[48px] px-6 py-3 rounded-2xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] font-semibold text-base flex items-center justify-center gap-2.5 shadow-lg shadow-[#f59e0b]/15 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#f59e0b]"
            >
              <Play className="w-4 h-4 fill-current shrink-0" aria-hidden="true" />
              <span className="truncate">{hasSavedProgress ? `Lanjutkan (Hari ${savedDay})` : 'Mulai Petualangan'}</span>
            </button>

            {hasSavedProgress ? (
              <button
                type="button"
                onClick={() => onStart(true)}
                className="press-scale min-h-[48px] px-5 py-3 rounded-2xl bg-[#1a1a24] hover:bg-[#242433] border border-white/10 text-[#e6e2d8] font-medium text-sm flex items-center justify-center gap-2 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#8b5cf6]"
              >
                <RotateCcw className="w-4 h-4 shrink-0" aria-hidden="true" />
                <span>Mulai Baru</span>
              </button>
            ) : (
              onImportSave && (
                <button
                  type="button"
                  onClick={() => fileInputRef.current?.click()}
                  className="press-scale min-h-[48px] px-5 py-3 rounded-2xl bg-[#1a1a24] hover:bg-[#242433] border border-[#8b5cf6]/45 text-[#e6e2d8] font-semibold text-sm flex items-center justify-center gap-2 whitespace-nowrap focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#8b5cf6]"
                >
                  <Upload className="w-4 h-4 text-[#a78bfa] shrink-0" aria-hidden="true" />
                  <span>Impor Simpanan</span>
                </button>
              )
            )}
          </div>

          <input
            ref={fileInputRef}
            type="file"
            accept=".json,application/json"
            className="hidden"
            onChange={handleFilePick}
          />

          {importError && (
            <div className="max-w-md rounded-2xl bg-[#ef4444]/15 border border-[#ef4444]/40 p-3 text-xs text-[#fecaca]">
              {importError}
            </div>
          )}

          {importPreview && onImportSave && (
            <div className="max-w-md rounded-2xl bg-[#1a1a24]/95 border border-[#8b5cf6]/50 p-4 space-y-3 shadow-xl">
              <div className="text-sm font-semibold text-[#a78bfa]">Pratinjau Simpanan yang Akan Diimpor</div>
              <div className="text-xs text-[#e6e2d8] font-mono space-y-1">
                <div>Level Pahlawan: Lv {importPreview.heroLevel} (Tier {importPreview.tier}: {importPreview.tierName})</div>
                <div>Hari ke-{importPreview.day} · Uang {formatCompactRupiah(importPreview.money)}</div>
              </div>
              <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2">
                <button
                  type="button"
                  onClick={() => setImportPreview(null)}
                  className="flex-1 min-h-[48px] px-3 py-2 rounded-xl bg-[#242433] text-xs font-semibold text-[#cbc6bc]"
                >
                  Batal
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onImportSave(importPreview);
                    setImportPreview(null);
                  }}
                  className="flex-1 min-h-[48px] px-3 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-xs font-semibold text-white"
                >
                  Muat Simpanan
                </button>
              </div>
            </div>
          )}

          {hasSavedProgress && (
            <div className="flex flex-wrap items-center gap-2 text-xs text-[#9c988f] tabular-nums">
              <BookOpen className="w-3.5 h-3.5 text-[#f59e0b]" aria-hidden="true" />
              <span>Simpanan terakhir: Hari ke-{savedDay}</span>
              <span aria-hidden="true">·</span>
              <span>Pahlawan Lv {savedLevel}</span>
            </div>
          )}
        </div>
      </div>

      {/* Flat borderless control hint line */}
      <footer className="relative z-10 px-4 pb-5 sm:px-12 lg:px-20">
        <p className="text-xs text-[#8a867e] tracking-wide leading-relaxed">
          Enter atau Spasi untuk Mulai · Tab [1–4] · Hari Berikutnya [N] · Suara [M]
        </p>
      </footer>
    </main>
  );
}
