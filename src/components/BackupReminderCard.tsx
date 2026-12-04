import { Download, ShieldAlert, X } from 'lucide-react';

interface BackupReminderCardProps {
  daysSinceExport: number;
  onExportNow: () => void;
  onDismiss: () => void;
}

export function BackupReminderCard({
  daysSinceExport,
  onExportNow,
  onDismiss,
}: BackupReminderCardProps) {
  return (
    <section
      aria-label="Pengingat cadangan data"
      className="rounded-2xl bg-[#f59e0b]/10 border border-[#f59e0b]/40 p-3.5 sm:p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
    >
      <div className="flex items-start gap-2.5 min-w-0">
        <ShieldAlert className="w-5 h-5 text-[#f59e0b] shrink-0 mt-0.5" aria-hidden="true" />
        <div className="space-y-0.5 min-w-0">
          <h2 className="text-sm font-semibold text-[#f3f1ec]">Pengingat Cadangan Simpanan</h2>
          <p className="text-xs text-[#e6e2d8] leading-relaxed">
            Belum ada ekspor cadangan selama {daysSinceExport} hari terakhir. Simpan file ke Downloads atau Google Drive agar progres tetap aman.
          </p>
        </div>
      </div>

      <div className="flex items-center gap-2 shrink-0">
        <button
          type="button"
          onClick={onExportNow}
          className="press-scale min-h-[48px] flex-1 sm:flex-none px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] text-[#0f0f14] text-xs font-semibold flex items-center justify-center gap-1.5 whitespace-nowrap"
        >
          <Download className="w-3.5 h-3.5" aria-hidden="true" />
          <span>Ekspor Sekarang</span>
        </button>
        <button
          type="button"
          onClick={onDismiss}
          aria-label="Tutup pengingat cadangan"
          className="min-w-[48px] min-h-[48px] rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec] shrink-0"
        >
          <X className="w-4 h-4" aria-hidden="true" />
        </button>
      </div>
    </section>
  );
}
