import { ArrowLeft } from 'lucide-react';
import type { ReactNode } from 'react';

interface ScreenTitleHeaderProps {
  title: string;
  subtitle?: string;
  accentHex?: string;
  trailingBadge?: string;
  onBack?: () => void;
  action?: ReactNode;
}

export function ScreenTitleHeader({
  title,
  subtitle,
  accentHex = '#f59e0b',
  trailingBadge,
  onBack,
  action,
}: ScreenTitleHeaderProps) {
  return (
    <header className="flex flex-wrap items-center justify-between gap-2 pb-1">
      <div className="flex items-center gap-2 min-w-0 flex-1">
        {onBack && (
          <button
            type="button"
            onClick={onBack}
            aria-label="Kembali"
            className="press-scale min-h-[48px] min-w-[48px] rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#f3f1ec] shrink-0"
          >
            <ArrowLeft className="w-5 h-5" aria-hidden="true" />
          </button>
        )}
        <div className="min-w-0 flex-1">
          {subtitle && (
            <p className="text-[11px] font-semibold tracking-wide truncate" style={{ color: accentHex }}>
              {subtitle}
            </p>
          )}
          <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec] leading-tight break-words">
            {title}
          </h1>
        </div>
      </div>

      {(trailingBadge || action) && (
        <div className="flex items-center gap-2 shrink-0 max-w-full">
          {trailingBadge && (
            <span
              className="rounded-xl bg-[#1a1a24] border border-white/[0.08] px-3 py-1.5 text-xs font-mono font-semibold truncate max-w-[180px]"
              style={{ color: accentHex }}
            >
              {trailingBadge}
            </span>
          )}
          {action}
        </div>
      )}
    </header>
  );
}
