import { useEffect, useRef, useState } from 'react';
import {
  Backpack,
  Briefcase,
  ChevronDown,
  ChevronUp,
  Heart,
  Plus,
  Sparkles,
  Swords,
  X,
  Zap,
} from 'lucide-react';
import { formatCompactNumber, isUsableItem, resolveItemById } from '../game/engine';
import type { GameSaveData, GameTab } from '../game/types';

export interface DockTabBadges {
  real?: boolean;
  fantasy?: boolean;
  relationships?: boolean;
  inventory?: boolean;
}

interface UnifiedBottomDockProps {
  save: GameSaveData;
  activeTab: GameTab;
  inSubScreen: boolean;
  inventoryCount: number;
  badges?: DockTabBadges;
  onSelectTab: (tab: Exclude<GameTab, 'LOG'>) => void;
  onUseItem: (itemId: string) => void;
  onSetSlot: (slotIndex: number, itemId: string | null) => void;
  onToggleCollapse: () => void;
  onOpenQuickRecovery: () => void;
  onHeightChange: (heightPx: number) => void;
}

const NAV_TABS: Array<{
  id: Exclude<GameTab, 'LOG'>;
  label: string;
  accent: string;
  icon: typeof Briefcase;
}> = [
  { id: 'REAL', label: 'Dunia Nyata', accent: '#f59e0b', icon: Briefcase },
  { id: 'FANTASY', label: 'Fantasi', accent: '#8b5cf6', icon: Swords },
  { id: 'RELATIONSHIPS', label: 'Hubungan', accent: '#fb7185', icon: Heart },
  { id: 'INVENTORY', label: 'Inventori', accent: '#f59e0b', icon: Backpack },
];

export function UnifiedBottomDock({
  save,
  activeTab,
  inSubScreen,
  inventoryCount,
  badges = {},
  onSelectTab,
  onUseItem,
  onSetSlot,
  onToggleCollapse,
  onOpenQuickRecovery,
  onHeightChange,
}: UnifiedBottomDockProps) {
  const dockRef = useRef<HTMLDivElement | null>(null);
  const [editingSlot, setEditingSlot] = useState<number | null>(null);

  const { player, inventory } = save;
  const slots = player.quickBarSlots ?? ['pot_healing', 'pot_stamina', 'pot_fury', 'food_onigiri'];
  const collapsed = Boolean(player.quickBarCollapsed);

  useEffect(() => {
    const el = dockRef.current;
    if (!el) return;
    const report = () => {
      onHeightChange(Math.ceil(el.getBoundingClientRect().height));
    };
    report();
    if (typeof ResizeObserver !== 'undefined') {
      const obs = new ResizeObserver(report);
      obs.observe(el);
      return () => obs.disconnect();
    }
    window.addEventListener('resize', report);
    return () => window.removeEventListener('resize', report);
  }, [onHeightChange, collapsed, editingSlot]);

  const usableInventory = inventory
    .map((entry) => ({ entry, item: resolveItemById(entry.itemId) }))
    .filter(
      (pair): pair is { entry: { itemId: string; quantity: number }; item: NonNullable<ReturnType<typeof resolveItemById>> } =>
        Boolean(pair.item && pair.entry.quantity > 0 && isUsableItem(pair.item))
    );

  return (
    <div
      ref={dockRef}
      className="fixed bottom-0 left-0 right-0 z-30 bg-[#0f0f14]/98 border-t border-white/[0.08] backdrop-blur-md safe-pb"
    >
      <div className="max-w-4xl mx-auto">
        {/* Compact Quick Bar + Quick Recovery strip */}
        <section
          aria-label="Bilah Cepat Item & Pemulihan"
          className="px-2.5 sm:px-4 pt-2 pb-1.5 border-b border-white/[0.06] space-y-2"
        >
          <div className="flex items-center justify-between gap-2">
            <button
              type="button"
              onClick={onToggleCollapse}
              aria-expanded={!collapsed}
              className="press-scale min-h-[48px] px-2.5 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.07] text-xs font-semibold text-[#cbc6bc] hover:text-[#f3f1ec] flex items-center gap-1.5 min-w-0"
            >
              <Sparkles className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span className="truncate">Bilah Cepat</span>
              {collapsed ? (
                <ChevronUp className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
              ) : (
                <ChevronDown className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
              )}
            </button>

            <button
              type="button"
              onClick={onOpenQuickRecovery}
              aria-label="Pemulihan Cepat"
              title="Pemulihan Cepat HP & Energi"
              className="press-scale min-h-[48px] px-3.5 rounded-xl bg-[#4ade80]/15 hover:bg-[#4ade80] border border-[#4ade80]/40 text-xs font-semibold text-[#4ade80] hover:text-[#0f0f14] flex items-center gap-1.5 whitespace-nowrap shrink-0 transition-colors"
            >
              <Heart className="w-4 h-4" aria-hidden="true" />
              <Zap className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Pulihkan</span>
            </button>
          </div>

          {!collapsed && (
            <div className="space-y-2">
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-1.5">
                {[0, 1, 2, 3].map((slotIdx) => {
                  const itemId = slots[slotIdx] ?? null;
                  const item = itemId ? resolveItemById(itemId) : null;
                  const qty = itemId ? (inventory.find((e) => e.itemId === itemId)?.quantity ?? 0) : 0;
                  const isPicking = editingSlot === slotIdx;

                  return (
                    <div
                      key={slotIdx}
                      className={`rounded-xl bg-[#1a1a24] border flex items-stretch min-w-0 overflow-hidden ${
                        isPicking ? 'border-[#f59e0b]/60' : 'border-white/[0.07]'
                      }`}
                    >
                      {item ? (
                        <button
                          type="button"
                          disabled={qty <= 0}
                          onClick={() => onUseItem(item.id)}
                          title={`${item.name}: ${item.effectPreview ?? item.description}`}
                          className="min-h-[48px] min-w-0 flex-1 px-2.5 py-1.5 text-left disabled:opacity-45 hover:bg-white/[0.04] transition-colors flex flex-col justify-center"
                        >
                          <span className="text-[11px] font-semibold text-[#f3f1ec] truncate block">
                            {item.name}
                          </span>
                          <span className="text-[10px] font-mono tabular-nums text-[#a8a49c] truncate block">
                            Stok: <strong className={qty > 0 ? 'text-[#f59e0b]' : 'text-[#ef4444]'}>{formatCompactNumber(qty)}</strong>
                          </span>
                        </button>
                      ) : (
                        <button
                          type="button"
                          onClick={() => setEditingSlot(isPicking ? null : slotIdx)}
                          className="min-h-[48px] min-w-0 flex-1 px-2.5 py-1.5 text-left text-[11px] text-[#8e8a82] hover:text-[#f3f1ec] flex items-center gap-1"
                        >
                          <Plus className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                          <span className="truncate">Slot {slotIdx + 1}</span>
                        </button>
                      )}

                      <button
                        type="button"
                        onClick={() => setEditingSlot(isPicking ? null : slotIdx)}
                        aria-label={`Atur slot bilah cepat ${slotIdx + 1}`}
                        className="min-h-[48px] min-w-[48px] border-l border-white/[0.06] bg-[#14141d] hover:bg-[#242433] text-[10px] font-semibold text-[#a8a49c] hover:text-[#f3f1ec] shrink-0 flex items-center justify-center"
                      >
                        {isPicking ? <X className="w-3.5 h-3.5" aria-hidden="true" /> : 'Atur'}
                      </button>
                    </div>
                  );
                })}
              </div>

              {editingSlot !== null && (
                <div className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/45 p-3 space-y-2 max-h-44 overflow-y-auto">
                  <div className="flex items-center justify-between gap-2 text-xs">
                    <span className="font-semibold text-[#f59e0b] truncate">
                      Pilih item Slot #{editingSlot + 1}
                    </span>
                    <div className="flex items-center gap-1 shrink-0">
                      {slots[editingSlot] && (
                        <button
                          type="button"
                          onClick={() => {
                            onSetSlot(editingSlot, null);
                            setEditingSlot(null);
                          }}
                          className="min-h-[48px] px-2.5 rounded-lg text-xs font-semibold text-[#ef4444] hover:bg-[#ef4444]/10"
                        >
                          Kosongkan
                        </button>
                      )}
                      <button
                        type="button"
                        onClick={() => setEditingSlot(null)}
                        aria-label="Tutup pemilih slot"
                        className="min-h-[48px] min-w-[48px] rounded-lg flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec]"
                      >
                        <X className="w-4 h-4" aria-hidden="true" />
                      </button>
                    </div>
                  </div>

                  {usableInventory.length === 0 ? (
                    <p className="text-xs text-[#9e9a91]">
                      Tidak ada ramuan, gulungan, makanan, atau kristal habis pakai di tas.
                    </p>
                  ) : (
                    <div className="flex flex-wrap gap-1.5">
                      {usableInventory.map(({ entry, item }) => (
                        <button
                          key={item.id}
                          type="button"
                          onClick={() => {
                            onSetSlot(editingSlot, item.id);
                            setEditingSlot(null);
                          }}
                          className="min-h-[48px] px-3 py-1.5 rounded-xl bg-[#0f0f14] hover:bg-[#f59e0b] hover:text-[#0f0f14] border border-white/[0.08] text-xs font-medium text-[#f3f1ec] whitespace-nowrap"
                        >
                          {item.name} (×{formatCompactNumber(entry.quantity)})
                        </button>
                      ))}
                    </div>
                  )}
                </div>
              )}
            </div>
          )}
        </section>

        {/* 4-Item Primary Bottom Navigation */}
        <nav aria-label="Navigasi utama" className="grid grid-cols-4 h-16">
          {NAV_TABS.map((tab) => {
            const isActive = !inSubScreen && activeTab === tab.id;
            const Icon = tab.icon;
            const hasBadge =
              (tab.id === 'REAL' && badges.real) ||
              (tab.id === 'FANTASY' && badges.fantasy) ||
              (tab.id === 'RELATIONSHIPS' && badges.relationships) ||
              (tab.id === 'INVENTORY' && badges.inventory);

            const labelText =
              tab.id === 'INVENTORY' && inventoryCount > 0
                ? `Tas (${inventoryCount > 99 ? '99+' : inventoryCount})`
                : tab.label;

            return (
              <button
                key={tab.id}
                type="button"
                onClick={() => onSelectTab(tab.id)}
                aria-current={isActive ? 'page' : undefined}
                className="press-scale min-h-[48px] flex flex-col items-center justify-center gap-1 px-1 transition-colors focus-visible:outline-2 focus-visible:outline-inset focus-visible:outline-[#f59e0b] relative"
                style={{
                  color: isActive ? tab.accent : '#8e8a82',
                }}
              >
                <div className="relative">
                  <Icon className="w-5 h-5" strokeWidth={isActive ? 2.3 : 1.8} aria-hidden="true" />
                  {hasBadge && (
                    <span
                      className="absolute -top-0.5 -right-1.5 w-2 h-2 rounded-full bg-[#ef4444]"
                      aria-label="Butuh perhatian"
                    />
                  )}
                </div>
                <span className="text-[10px] sm:text-[11px] font-medium leading-none truncate max-w-full tabular-nums">
                  {labelText}
                </span>
              </button>
            );
          })}
        </nav>
      </div>
    </div>
  );
}
