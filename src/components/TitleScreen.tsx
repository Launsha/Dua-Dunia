import { useEffect } from 'react';
import { BookOpen, Play, RotateCcw } from 'lucide-react';

interface TitleScreenProps {
  hasSavedProgress: boolean;
  savedDay: number;
  savedLevel: number;
  onStart: (reset: boolean) => void;
}

export function TitleScreen({ hasSavedProgress, savedDay, savedLevel, onStart }: TitleScreenProps) {
  useEffect(() => {
    const handleKeyDown = (e: KeyboardEvent) => {
      if (e.key === 'Enter' || e.key === ' ') {
        e.preventDefault();
        onStart(false);
      }
    };
    window.addEventListener('keydown', handleKeyDown);
    return () => window.removeEventListener('keydown', handleKeyDown);
  }, [onStart]);

  return (
    <main className="relative min-h-screen w-full overflow-hidden bg-[#0f0f14] text-[#f3f1ec] flex flex-col justify-between">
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

      <div className="relative z-10 flex-1 flex items-center px-6 py-12 sm:px-12 lg:px-20">
        <div className="max-w-xl w-full space-y-8">
          {/* Custom SVG Title Lockup */}
          <div className="space-y-4">
            <svg
              viewBox="0 0 360 88"
              className="w-72 sm:w-80 h-auto overflow-visible"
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
              className="press-scale min-h-[48px] px-6 py-3 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] font-semibold text-base flex items-center justify-center gap-2.5 shadow-lg shadow-[#f59e0b]/15 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#f59e0b]"
            >
              <Play className="w-4 h-4 fill-current" aria-hidden="true" />
              <span>{hasSavedProgress ? `Lanjutkan (Hari ${savedDay})` : 'Mulai Petualangan'}</span>
            </button>

            {hasSavedProgress && (
              <button
                type="button"
                onClick={() => onStart(true)}
                className="press-scale min-h-[48px] px-5 py-3 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/10 text-[#e6e2d8] font-medium text-sm flex items-center justify-center gap-2 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#8b5cf6]"
              >
                <RotateCcw className="w-4 h-4" aria-hidden="true" />
                <span>Mulai Baru</span>
              </button>
            )}
          </div>

          {hasSavedProgress && (
            <div className="flex items-center gap-2 text-xs text-[#9c988f] tabular-nums">
              <BookOpen className="w-3.5 h-3.5 text-[#f59e0b]" aria-hidden="true" />
              <span>Simpanan terakhir: Hari ke-{savedDay}</span>
              <span aria-hidden="true">·</span>
              <span>Pahlawan Lv {savedLevel}</span>
            </div>
          )}
        </div>
      </div>

      {/* Flat borderless control hint line */}
      <footer className="relative z-10 px-6 pb-5 sm:px-12 lg:px-20">
        <p className="text-xs text-[#8a867e] tracking-wide">
          Enter atau Spasi untuk Mulai · Tab [1–4] · Hari Berikutnya [N] · Suara [M]
        </p>
      </footer>
    </main>
  );
}
