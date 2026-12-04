import { CheckCircle2, AlertCircle, X } from 'lucide-react';
import { AnimatePresence, motion } from 'motion/react';
import type { ToastItem } from '../game/popupQueue';

interface ToastStackProps {
  toasts: ToastItem[];
  dockHeight: number;
  onDismissToast: (id: string) => void;
}

export function ToastStack({ toasts, dockHeight, onDismissToast }: ToastStackProps) {
  if (toasts.length === 0) return null;

  return (
    <div
      aria-live="polite"
      className="fixed left-0 right-0 z-40 px-3 sm:px-6 pointer-events-none"
      style={{ bottom: `${dockHeight + 8}px` }}
    >
      <div className="max-w-2xl mx-auto flex flex-col gap-2">
        <AnimatePresence initial={false}>
          {toasts.map((toast) => (
            <motion.div
              key={toast.id}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              exit={{ opacity: 0, y: 6 }}
              transition={{ duration: 0.16 }}
              role={toast.isError ? 'alert' : 'status'}
              className={`pointer-events-auto rounded-2xl border shadow-lg pl-3.5 pr-1 py-1.5 flex items-center justify-between gap-2 backdrop-blur-md ${
                toast.isError
                  ? 'bg-[#2a1216]/95 border-[#ef4444]/55 text-[#fecaca]'
                  : 'bg-[#1a1a24]/95 border-[#f59e0b]/45 text-[#f3f1ec]'
              }`}
            >
              <div className="flex items-center gap-2 min-w-0 flex-1 py-1">
                {toast.isError ? (
                  <AlertCircle className="w-4 h-4 text-[#ef4444] shrink-0" aria-hidden="true" />
                ) : (
                  <CheckCircle2 className="w-4 h-4 text-[#4ade80] shrink-0" aria-hidden="true" />
                )}
                <span className="text-xs font-medium leading-snug line-clamp-2 break-words">
                  {toast.text}
                </span>
              </div>
              <button
                type="button"
                onClick={() => onDismissToast(toast.id)}
                aria-label="Tutup notifikasi"
                className="min-h-[48px] min-w-[48px] rounded-xl flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec] shrink-0"
              >
                <X className="w-4 h-4" aria-hidden="true" />
              </button>
            </motion.div>
          ))}
        </AnimatePresence>
      </div>
    </div>
  );
}
