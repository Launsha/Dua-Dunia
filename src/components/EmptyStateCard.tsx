import { AlertCircle, Loader2, type LucideIcon } from 'lucide-react';

interface EmptyStateCardProps {
  icon: LucideIcon;
  title: string;
  message: string;
}

export function EmptyStateCard({ icon: Icon, title, message }: EmptyStateCardProps) {
  return (
    <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-6 text-center space-y-2">
      <Icon className="w-7 h-7 text-[#8e8a82] mx-auto" aria-hidden="true" />
      <h3 className="text-sm font-semibold text-[#f3f1ec]">{title}</h3>
      <p className="text-xs text-[#a8a49c] max-w-sm mx-auto leading-relaxed">{message}</p>
    </div>
  );
}

export function LoadingStateCard({ label = 'Memuat data permainan...' }: { label?: string }) {
  return (
    <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-6 flex flex-col items-center justify-center gap-2 text-center">
      <Loader2 className="w-6 h-6 text-[#f59e0b] animate-spin" aria-hidden="true" />
      <p className="text-xs font-medium text-[#cbc6bc]">{label}</p>
    </div>
  );
}

interface ErrorStateCardProps {
  title: string;
  message: string;
  onRetry?: () => void;
}

export function ErrorStateCard({ title, message, onRetry }: ErrorStateCardProps) {
  return (
    <div
      role="alert"
      className="rounded-2xl bg-[#ef4444]/12 border border-[#ef4444]/40 p-4 space-y-2"
    >
      <div className="flex items-start gap-2.5">
        <AlertCircle className="w-5 h-5 text-[#ef4444] shrink-0 mt-0.5" aria-hidden="true" />
        <div className="space-y-0.5 min-w-0 flex-1">
          <h3 className="text-sm font-semibold text-[#fecaca]">{title}</h3>
          <p className="text-xs text-[#fecaca]/90 leading-relaxed">{message}</p>
        </div>
      </div>
      {onRetry && (
        <button
          type="button"
          onClick={onRetry}
          className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#ef4444]/20 hover:bg-[#ef4444]/30 text-xs font-semibold text-white"
        >
          Coba Lagi
        </button>
      )}
    </div>
  );
}
