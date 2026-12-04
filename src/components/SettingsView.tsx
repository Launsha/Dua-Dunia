import { useRef, useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  Download,
  History,
  RotateCcw,
  ShieldCheck,
  Upload,
  Volume2,
  VolumeX,
} from 'lucide-react';
import { formatCompactRupiah, formatRupiah, getHeroTier, getTierMeta, ScaleConfig } from '../game/engine';
import { SAVE_STORAGE_WARNING_ID, validateAndParseImportJson } from '../game/saveExport';
import type { InternalBackupRecord, PlayerState, SaveImportPreview } from '../game/types';
import { EmptyStateCard, ErrorStateCard } from './EmptyStateCard';
import { ScreenTitleHeader } from './ScreenTitleHeader';

interface SettingsViewProps {
  isTitleMode: boolean;
  player: PlayerState;
  muted: boolean;
  preImportBackup: InternalBackupRecord | null;
  autosaves: InternalBackupRecord[];
  versionTapCount: number;
  onBack: () => void;
  onToggleMute: () => void;
  onSetAutoRest: (enabled: boolean, thresholdPct: number) => void;
  onExportSave: () => void;
  onConfirmImport: (preview: SaveImportPreview) => void;
  onRestorePreImport: () => void;
  onRestoreAutosave: (record: InternalBackupRecord) => void;
  onVersionTap: () => void;
}

export function SettingsView({
  isTitleMode,
  player,
  muted,
  preImportBackup,
  autosaves,
  versionTapCount,
  onBack,
  onToggleMute,
  onSetAutoRest,
  onExportSave,
  onConfirmImport,
  onRestorePreImport,
  onRestoreAutosave,
  onVersionTap,
}: SettingsViewProps) {
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [importError, setImportError] = useState<string | null>(null);
  const [pendingPreview, setPendingPreview] = useState<SaveImportPreview | null>(null);

  const heroTier = getHeroTier(player.heroLevel);
  const tierMeta = getTierMeta(heroTier);
  const autoRestEnabled = Boolean(player.autoRestEnabled);
  const autoRestThresholdPct = player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT;

  const handleFileChange = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    setImportError(null);

    try {
      const text = await file.text();
      const parsed = validateAndParseImportJson(text);
      if (!parsed.ok) {
        setPendingPreview(null);
        setImportError(parsed.error);
        return;
      }
      setPendingPreview(parsed.preview);
    } catch {
      setImportError('Gagal membaca file yang dipilih.');
    }
  };

  return (
    <div className="space-y-4">
      <ScreenTitleHeader
        title="Pengaturan & Cadangan"
        subtitle="Simpanan JSON, Preferensi & Pemulihan"
        accentHex="#f59e0b"
        trailingBadge={`Skema v${ScaleConfig.SAVE_SCHEMA_VERSION}`}
        onBack={onBack}
      />

      {/* Current Status Summary */}
      {!isTitleMode && (
        <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-wrap items-center justify-between gap-3 text-xs">
          <div className="space-y-0.5 min-w-0 flex-1">
            <div className="font-semibold text-sm text-[#f3f1ec]">
              Hari {player.day} · Level {player.heroLevel} (Tier {heroTier}: {tierMeta.name})
            </div>
            <div className="text-[#9e9a91] font-mono">
              Ekspor terakhir: {player.lastExportDay > 0 ? `Hari ke-${player.lastExportDay}` : 'Belum pernah'}
            </div>
          </div>
          <span className="font-mono font-semibold text-sm text-[#f59e0b] shrink-0">
            {formatCompactRupiah(player.money)}
          </span>
        </section>
      )}

      {/* Game Preferences: Audio + Auto-Rest */}
      {!isTitleMode && (
        <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-4">
          <h2 className="text-base font-semibold text-[#f3f1ec]">Preferensi Permainan</h2>

          <div className="flex items-center justify-between gap-3">
            <div className="flex items-center gap-2.5 min-w-0 flex-1">
              {muted ? (
                <VolumeX className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              ) : (
                <Volume2 className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
              )}
              <div className="min-w-0">
                <div className="text-sm font-medium text-[#f3f1ec]">Efek Suara</div>
                <div className="text-xs text-[#9e9a91]">
                  {muted ? 'Saat ini dibisukan' : 'Suara aksi & pertempuran aktif'}
                </div>
              </div>
            </div>
            <button
              type="button"
              role="switch"
              aria-checked={!muted}
              onClick={onToggleMute}
              className={`press-scale min-h-[48px] px-4 rounded-xl text-xs font-semibold border transition-colors shrink-0 ${
                !muted
                  ? 'bg-[#f59e0b] border-[#f59e0b] text-[#0f0f14]'
                  : 'bg-[#0f0f14] border-white/[0.1] text-[#cbc6bc]'
              }`}
            >
              {muted ? 'Dibisukan' : 'Aktif'}
            </button>
          </div>

          <div className="pt-3 border-t border-white/[0.06] space-y-3">
            <div className="flex items-center justify-between gap-3">
              <div className="min-w-0 flex-1">
                <div className="text-sm font-medium text-[#f3f1ec]">Istirahat Otomatis (Auto-Run)</div>
                <div className="text-xs text-[#9e9a91]">
                  Istirahat gratis otomatis saat HP/Energi &lt; {autoRestThresholdPct}%
                </div>
              </div>
              <button
                type="button"
                role="switch"
                aria-checked={autoRestEnabled}
                onClick={() => onSetAutoRest(!autoRestEnabled, autoRestThresholdPct)}
                className={`press-scale min-h-[48px] px-4 rounded-xl text-xs font-semibold border transition-colors shrink-0 ${
                  autoRestEnabled
                    ? 'bg-[#4ade80] border-[#4ade80] text-[#0f0f14]'
                    : 'bg-[#0f0f14] border-white/[0.1] text-[#cbc6bc]'
                }`}
              >
                {autoRestEnabled ? 'Aktif' : 'Nonaktif'}
              </button>
            </div>

            <div className="flex flex-wrap gap-2">
              {[25, 35, 50].map((pct) => {
                const selected = autoRestThresholdPct === pct;
                return (
                  <button
                    key={pct}
                    type="button"
                    onClick={() => onSetAutoRest(autoRestEnabled, pct)}
                    className={`press-scale min-h-[48px] px-4 rounded-xl border text-xs font-semibold font-mono ${
                      selected
                        ? 'bg-[#f59e0b]/20 border-[#f59e0b] text-[#f59e0b]'
                        : 'bg-[#0f0f14] border-white/[0.08] text-[#a8a49c]'
                    }`}
                  >
                    Batas &lt;{pct}%
                  </button>
                );
              })}
            </div>
          </div>
        </section>
      )}

      {/* Export & Import Card */}
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-3">
        <h2 className="text-base font-semibold text-[#f3f1ec]">Ekspor &amp; Impor Simpanan (.json)</h2>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          {!isTitleMode && (
            <button
              type="button"
              onClick={onExportSave}
              className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold flex items-center justify-center gap-2"
            >
              <Download className="w-4 h-4" aria-hidden="true" />
              <span>Ekspor Simpanan</span>
            </button>
          )}

          <button
            type="button"
            onClick={() => fileInputRef.current?.click()}
            className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold flex items-center justify-center gap-2"
          >
            <Upload className="w-4 h-4" aria-hidden="true" />
            <span>Impor Simpanan</span>
          </button>
        </div>

        <input
          ref={fileInputRef}
          type="file"
          accept=".json,application/json"
          className="hidden"
          onChange={handleFileChange}
        />

        <div className="rounded-2xl bg-[#f59e0b]/10 border border-[#f59e0b]/35 p-3 text-xs text-[#fde68a] flex items-start gap-2 leading-relaxed">
          <AlertTriangle className="w-4 h-4 text-[#f59e0b] shrink-0 mt-0.5" aria-hidden="true" />
          <span>{SAVE_STORAGE_WARNING_ID}</span>
        </div>
      </section>

      {importError && (
        <ErrorStateCard title="File Simpanan Tidak Valid" message={importError} />
      )}

      {/* Import Preview Card */}
      {pendingPreview && (
        <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/50 p-4 space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="text-sm font-semibold text-[#a78bfa] flex items-center gap-1.5">
              <ShieldCheck className="w-4 h-4" aria-hidden="true" />
              <span>Pratinjau File Simpanan</span>
            </h3>
            <span className="text-[11px] font-mono text-[#4ade80] flex items-center gap-1">
              <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Checksum Valid</span>
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2 text-xs font-mono">
            <div className="rounded-xl bg-[#0f0f14] p-3">
              <div className="text-[#8e8a82]">Level Pahlawan</div>
              <div className="text-sm font-semibold text-[#f3f1ec]">
                Lv {pendingPreview.heroLevel} (T{pendingPreview.tier})
              </div>
              <div className="text-[11px] text-[#a78bfa] truncate">{pendingPreview.tierName}</div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-3">
              <div className="text-[#8e8a82]">Hari &amp; Uang</div>
              <div className="text-sm font-semibold text-[#f59e0b]">Hari ke-{pendingPreview.day}</div>
              <div className="text-[11px] text-[#e6e2d8] truncate">{formatRupiah(pendingPreview.money)}</div>
            </div>
          </div>

          <p className="text-[11px] text-[#9e9a91]">
            Skema v{pendingPreview.schemaVersion} · Aplikasi v{pendingPreview.appVersion} ·{' '}
            {new Date(pendingPreview.timestamp).toLocaleString('id-ID')}
            {pendingPreview.migratedFromOldSchema ? ' · Akan dimigrasi otomatis ke skema terbaru' : ''}
          </p>

          <p className="text-xs text-[#fde68a]">
            Mengimpor file ini akan menimpa simpanan aktif saat ini. Cadangan otomatis akan dibuat sebelum penimpaan.
          </p>

          <div className="flex flex-col sm:flex-row items-stretch sm:items-center gap-2">
            <button
              type="button"
              onClick={() => {
                setPendingPreview(null);
                setImportError(null);
              }}
              className="flex-1 min-h-[48px] px-3 py-2 rounded-xl bg-[#242433] text-xs font-semibold text-[#cbc6bc]"
            >
              Batal
            </button>
            <button
              type="button"
              onClick={() => {
                onConfirmImport(pendingPreview);
                setPendingPreview(null);
              }}
              className="flex-1 min-h-[48px] px-3 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-xs font-semibold text-white"
            >
              Konfirmasi Timpa Data
            </button>
          </div>
        </section>
      )}

      {/* Pre-Import Undo Restore */}
      {!isTitleMode && preImportBackup && (
        <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.08] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-0.5 min-w-0">
            <div className="text-sm font-semibold text-[#f3f1ec] flex items-center gap-1.5">
              <RotateCcw className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
              <span>Cadangan Pra-Impor Tersedia</span>
            </div>
            <div className="text-xs text-[#9e9a91] font-mono truncate">
              Hari {preImportBackup.day} · Lv {preImportBackup.heroLevel} · {formatCompactRupiah(preImportBackup.money)}
            </div>
          </div>
          <button
            type="button"
            onClick={onRestorePreImport}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-xs font-semibold text-[#f3f1ec] shrink-0 whitespace-nowrap"
          >
            Pulihkan Simpanan Sebelumnya
          </button>
        </section>
      )}

      {/* Rolling Autosaves */}
      {!isTitleMode && (
        <section className="space-y-2.5">
          <h3 className="text-sm font-semibold text-[#cbc6bc] flex items-center gap-1.5">
            <History className="w-4 h-4 text-[#a78bfa]" aria-hidden="true" />
            <span>
              Cadangan Otomatis (Tiap {ScaleConfig.AUTOSAVE_INTERVAL_DAYS} Hari, Maks {ScaleConfig.MAX_ROLLING_AUTOSAVES})
            </span>
          </h3>
          {autosaves.length === 0 ? (
            <EmptyStateCard
              icon={History}
              title="Belum Ada Cadangan Otomatis"
              message="Sistem akan menyimpan cadangan internal otomatis setiap kelipatan 5 hari permainan."
            />
          ) : (
            <div className="space-y-2">
              {autosaves.map((bk) => (
                <div
                  key={bk.id}
                  className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-2.5 text-xs"
                >
                  <div className="min-w-0 space-y-0.5">
                    <div className="text-sm font-semibold text-[#f3f1ec]">
                      Hari ke-{bk.day} · Lv {bk.heroLevel} (Tier {bk.tier})
                    </div>
                    <div className="text-xs font-mono text-[#9e9a91] truncate">
                      {formatCompactRupiah(bk.money)} ·{' '}
                      {new Date(bk.createdAt).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' })}
                    </div>
                  </div>
                  <button
                    type="button"
                    onClick={() => onRestoreAutosave(bk)}
                    className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] text-xs font-semibold text-[#f3f1ec] shrink-0"
                  >
                    Pulihkan
                  </button>
                </div>
              ))}
            </div>
          )}
        </section>
      )}

      {/* Version tap (7x -> Debug Menu) */}
      <footer className="pt-1 text-center">
        <button
          type="button"
          onClick={onVersionTap}
          className="min-h-[48px] px-4 text-xs font-mono text-[#7c7870] hover:text-[#cbc6bc] rounded-xl select-none"
        >
          Dua Dunia v6.0.0 · Skala Level 1–1000
          {versionTapCount >= 3 && versionTapCount < 7 ? ` · (${7 - versionTapCount}× lagi)` : ''}
        </button>
      </footer>
    </div>
  );
}
