export interface SubTabChipOption<T extends string> {
  id: T;
  label: string;
  hasBadge?: boolean;
}

interface SubTabChipRowProps<T extends string> {
  items: Array<SubTabChipOption<T>>;
  selectedId: T;
  onSelect: (id: T) => void;
  accentHex?: string;
  activeTextHex?: string;
  ariaLabel?: string;
}

export function SubTabChipRow<T extends string>({
  items,
  selectedId,
  onSelect,
  accentHex = '#f59e0b',
  activeTextHex = '#0f0f14',
  ariaLabel = 'Sub-menu bagian',
}: SubTabChipRowProps<T>) {
  return (
    <div
      role="tablist"
      aria-label={ariaLabel}
      className="flex items-center gap-2 overflow-x-auto no-scrollbar pb-1 -mx-1 px-1"
    >
      {items.map((item) => {
        const selected = item.id === selectedId;
        return (
          <button
            key={item.id}
            type="button"
            role="tab"
            aria-selected={selected}
            onClick={() => onSelect(item.id)}
            className={`relative press-scale min-h-[48px] px-4 py-2 rounded-xl text-xs font-semibold border transition-colors shrink-0 whitespace-nowrap flex items-center gap-1.5 ${
              selected
                ? 'border-transparent shadow-sm'
                : 'bg-[#1a1a24] hover:bg-[#242433] border-white/[0.08] text-[#cbc6bc] hover:text-[#f3f1ec]'
            }`}
            style={
              selected
                ? {
                    backgroundColor: accentHex,
                    color: activeTextHex,
                  }
                : undefined
            }
          >
            <span>{item.label}</span>
            {item.hasBadge && (
              <span
                aria-label="Butuh perhatian"
                className={`w-2 h-2 rounded-full shrink-0 ${selected ? 'bg-white' : 'bg-[#ef4444]'}`}
              />
            )}
          </button>
        );
      })}
    </div>
  );
}
