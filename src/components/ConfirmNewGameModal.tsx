import { AlertTriangle } from 'lucide-react';

interface ConfirmNewGameModalProps {
  open: boolean;
  onConfirm: () => void;
  onCancel: () => void;
}

export function ConfirmNewGameModal({ open, onConfirm, onCancel }: ConfirmNewGameModalProps) {
  if (!open) return null;

  return (
    <div
      className="fixed inset-0 z-50 flex items-center justify-center p-4 bg-black/70"
      role="dialog"
      aria-modal="true"
      aria-labelledby="new-game-title"
    >
      <div className="w-full max-w-sm rounded-2xl bg-[#1a1a24] border border-white/10 p-6 space-y-5 shadow-2xl">
        <div className="flex items-start gap-3">
          <div className="w-10 h-10 rounded-xl bg-[#ef4444]/15 text-[#ef4444] flex items-center justify-center shrink-0">
            <AlertTriangle className="w-5 h-5" aria-hidden="true" />
          </div>
          <div className="space-y-1.5">
            <h2 id="new-game-title" className="text-base font-semibold text-[#f3f1ec]">
              Mulai Permainan Baru?
            </h2>
            <p className="text-sm text-[#a8a49c] leading-relaxed">
              Semua progres hari, uang, level pahlawan, inventori, dan catatan perjalanan akan dihapus dan dimulai ulang dari Hari ke-1.
            </p>
          </div>
        </div>

        <div className="flex items-center justify-end gap-2.5 pt-1">
          <button
            type="button"
            onClick={onCancel}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#2d2d40] text-sm font-medium text-[#e6e2d8] whitespace-nowrap"
          >
            Batal
          </button>
          <button
            type="button"
            onClick={onConfirm}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#ef4444] hover:bg-[#dc2626] text-sm font-semibold text-white whitespace-nowrap"
          >
            Ya, Mulai Baru
          </button>
        </div>
      </div>
    </div>
  );
}
