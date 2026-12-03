import { useRef, useState } from 'react';
import {
  AlertTriangle,
  CheckCircle2,
  Download,
  History,
  RotateCcw,
  Settings,
  ShieldCheck,
  Upload,
  X,
} from 'lucide-react';
import { formatCompactNumber, formatRupiah, getHeroTier, getTierMeta, ScaleConfig } from '../game/engine';
import { SAVE_STORAGE_WARNING_ID, validateAndParseImportJson } from '../game/saveExport';
import type { InternalBackupRecord, PlayerState, SaveImportPreview } from '../game/types';

interface SettingsModalProps {
  open: boolean;
  player: PlayerState;
  preImportBackup: InternalBackupRecord | null;
  autosaves: InternalBackupRecord[];
  initialPreview?: SaveImportPreview | null;
  onExportSave: () => void;
  onConfirmImport: (preview: SaveImportPreview) => void;
  onRestorePreImport: () => void;
  onRestoreAutosave: (record: InternalBackupRecord) => void;
  onClose: () => void;
}

export function SettingsModal({
  open,
  player,
  preImportBackup,
  autosaves,
  initialPreview = null,
  onExportSave,
  onConfirmImport,
  onRestorePreImport,
  onRestoreAutosave,
  onClose,
}: SettingsModalProps) {
  const fileInputRef = useRef<HTMLInputElement | null>(null);
  const [importError, setImportError] = useState<string | null>(null);
  const [pendingPreview, setPendingPreview] = useState<SaveImportPreview | null>(initialPreview);

  if (!open) return null;

  const activePreview = pendingPreview ?? initialPreview;
  const heroTier = getHeroTier(player.heroLevel);
  const tierMeta = getTierMeta(heroTier);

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
    <div
      className="fixed inset-0 z-[65] flex items-end sm:items-center justify-center bg-black/80 p-0 sm:p-4"
      role="dialog"
      aria-modal="true"
      aria-labelledby="settings-modal-title"
      onClick={onClose}
    >
      <div
        className="w-full sm:max-w-lg max-h-[88vh] flex flex-col rounded-t-2xl sm:rounded-2xl bg-[#1a1a24] border border-white/[0.1] shadow-2xl overflow-hidden"
        onClick={(e) => e.stopPropagation()}
      >
        <div className="px-4 py-3.5 border-b border-white/[0.07] flex items-center justify-between gap-2">
          <h2 id="settings-modal-title" className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Settings className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Pengaturan &amp; Cadangan Data</span>
          </h2>
          <button
            type="button"
            onClick={onClose}
            aria-label="Tutup pengaturan"
            className="w-9 h-9 rounded-lg bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec]"
          >
            <X className="w-4 h-4" aria-hidden="true" />
          </button>
        </div>

        <div className="p-4 overflow-y-auto space-y-4">
          {/* Current Status Summary */}
          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.07] p-3 flex items-center justify-between gap-3 text-xs">
            <div className="space-y-0.5">
              <div className="font-semibold text-[#f3f1ec]">
                Hari {player.day} · Level {player.heroLevel} (Tier {heroTier}: {tierMeta.name})
              </div>
              <div className="text-[#9e9a91] font-mono">
                Ekspor terakhir: {player.lastExportDay > 0 ? `Hari ke-${player.lastExportDay}` : 'Belum pernah'} · Skema v{ScaleConfig.SAVE_SCHEMA_VERSION}
              </div>
            </div>
            <span className="font-mono font-semibold text-[#f59e0b] shrink-0">
              {formatCompactNumber(player.money)}
            </span>
          </div>

          {/* Export & Import Primary Actions */}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            <button
              type="button"
              onClick={onExportSave}
              className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-sm font-semibold flex items-center justify-center gap-2"
            >
              <Download className="w-4 h-4" aria-hidden="true" />
              <span>Ekspor Simpanan</span>
            </button>

            <button
              type="button"
              onClick={() => fileInputRef.current?.click()}
              className="press-scale min-h-[48px] px-4 py-2.5 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] border border-white/[0.08] text-[#f3f1ec] text-sm font-semibold flex items-center justify-center gap-2"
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

          {/* Important Bahasa Indonesia Storage Warning */}
          <div className="rounded-xl bg-[#f59e0b]/10 border border-[#f59e0b]/35 p-3 text-xs text-[#fde68a] flex items-start gap-2 leading-relaxed">
            <AlertTriangle className="w-4 h-4 text-[#f59e0b] shrink-0 mt-0.5" aria-hidden="true" />
            <span>{SAVE_STORAGE_WARNING_ID}</span>
          </div>

          {/* Import Error */}
          {importError && (
            <div
              role="alert"
              className="rounded-xl bg-[#ef4444]/15 border border-[#ef4444]/40 p-3 text-xs text-[#fecaca]"
            >
              {importError}
            </div>
          )}

          {/* Import Preview Confirmation Card */}
          {activePreview && (
            <section className="rounded-xl bg-[#0f0f14] border border-[#8b5cf6]/50 p-3.5 space-y-3">
              <div className="flex items-center justify-between gap-2">
                <h3 className="text-sm font-semibold text-[#a78bfa] flex items-center gap-1.5">
                  <ShieldCheck className="w-4 h-4" aria-hidden="true" />
                  <span>Pratinjau File Simpanan</span>
                </h3>
                <span className="text-[11px] font-mono text-[#4ade80] flex items-center gap-1">
                  <CheckCircle2 className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>Checksum Valid</span>
                </span>
              </div>

              <div className="grid grid-cols-2 gap-2 text-xs font-mono">
                <div className="rounded-lg bg-[#1a1a24] p-2">
                  <div className="text-[#8e8a82]">Level Pahlawan</div>
                  <div className="text-sm font-semibold text-[#f3f1ec]">
                    Lv {activePreview.heroLevel} (T{activePreview.tier})
                  </div>
                  <div className="text-[11px] text-[#a78bfa] truncate">{activePreview.tierName}</div>
                </div>
                <div className="rounded-lg bg-[#1a1a24] p-2">
                  <div className="text-[#8e8a82]">Hari &amp; Uang</div>
                  <div className="text-sm font-semibold text-[#f59e0b]">Hari ke-{activePreview.day}</div>
                  <div className="text-[11px] text-[#e6e2d8] truncate">{formatRupiah(activePreview.money)}</div>
                </div>
              </div>

              <p className="text-[11px] text-[#9e9a91]">
                Skema v{activePreview.schemaVersion} · Aplikasi v{activePreview.appVersion} ·{' '}
                {new Date(activePreview.timestamp).toLocaleString('id-ID')}
                {activePreview.migratedFromOldSchema ? ' · Akan dimigrasi otomatis ke skema terbaru' : ''}
              </p>

              <p className="text-xs text-[#fde68a]">
                Mengimpor file ini akan menimpa simpanan aktif saat ini. Cadangan otomatis akan dibuat sebelum penimpaan.
              </p>

              <div className="flex items-center gap-2">
                <button
                  type="button"
                  onClick={() => {
                    setPendingPreview(null);
                    setImportError(null);
                  }}
                  className="flex-1 min-h-[42px] px-3 py-2 rounded-xl bg-[#242433] text-xs font-semibold text-[#cbc6bc]"
                >
                  Batal
                </button>
                <button
                  type="button"
                  onClick={() => {
                    onConfirmImport(activePreview);
                    setPendingPreview(null);
                  }}
                  className="flex-1 min-h-[42px] px-3 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-xs font-semibold text-white"
                >
                  Konfirmasi Timpa Data
                </button>
              </div>
            </section>
          )}

          {/* Pre-Import Undo Restore */}
          {preImportBackup && (
            <section className="rounded-xl bg-[#0f0f14] border border-white/[0.08] p-3 flex items-center justify-between gap-3">
              <div className="space-y-0.5 min-w-0">
                <div className="text-xs font-semibold text-[#f3f1ec] flex items-center gap-1.5">
                  <RotateCcw className="w-3.5 h-3.5 text-[#f59e0b]" aria-hidden="true" />
                  <span>Cadangan Pra-Impor Tersedia</span>
                </div>
                <div className="text-[11px] text-[#9e9a91] font-mono truncate">
                  Hari {preImportBackup.day} · Lv {preImportBackup.heroLevel} · {formatCompactNumber(preImportBackup.money)}
                </div>
              </div>
              <button
                type="button"
                onClick={onRestorePreImport}
                className="press-scale min-h-[40px] px-3 py-1.5 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-xs font-semibold text-[#f3f1ec] shrink-0 whitespace-nowrap"
              >
                Pulihkan Simpanan Sebelumnya
              </button>
            </section>
          )}

          {/* Rolling 3 Internal Autosaves (Every 5 Days) */}
          <section className="space-y-2">
            <h3 className="text-xs font-semibold text-[#cbc6bc] flex items-center gap-1.5">
              <History className="w-3.5 h-3.5 text-[#a78bfa]" aria-hidden="true" />
              <span>Cadangan Otomatis Internal (Setiap {ScaleConfig.AUTOSAVE_INTERVAL_DAYS} Hari, Maks {ScaleConfig.MAX_ROLLING_AUTOSAVES})</span>
            </h3>
            {autosaves.length === 0 ? (
              <p className="text-xs text-[#8e8a82] rounded-xl bg-[#0f0f14] border border-white/[0.06] p-3">
                Belum ada cadangan otomatis. Sistem akan menyimpan otomatis setiap kelipatan 5 hari permainan.
              </p>
            ) : (
              <div className="space-y-1.5">
                {autosaves.map((bk) => (
                  <div
                    key={bk.id}
                    className="rounded-xl bg-[#0f0f14] border border-white/[0.07] px-3 py-2 flex items-center justify-between gap-2 text-xs"
                  >
                    <div className="min-w-0 space-y-0.5">
                      <div className="font-semibold text-[#f3f1ec]">
                        Hari ke-{bk.day} · Lv {bk.heroLevel} (T{bk.tier})
                      </div>
                      <div className="text-[11px] font-mono text-[#9e9a91] truncate">
                        {formatCompactNumber(bk.money)} · {new Date(bk.createdAt).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' })}
                      </div>
                    </div>
                    <button
                      type="button"
                      onClick={() => onRestoreAutosave(bk)}
                      className="press-scale min-h-[36px] px-3 py-1 rounded-lg bg-[#242433] hover:bg-[#8b5cf6] text-xs font-semibold text-[#f3f1ec] shrink-0"
                    >
                      Pulihkan
                    </button>
                  </div>
                ))}
              </div>
            )}
          </section>
        </div>
      </div>
    </div>
  );
}
