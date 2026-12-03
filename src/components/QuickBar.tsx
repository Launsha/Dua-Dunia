import { useState } from 'react';
import { ChevronDown, ChevronUp, Heart, Plus, Sparkles, X, Zap } from 'lucide-react';
import { formatCompactNumber, isUsableItem, resolveItemById } from '../game/engine';
import type { GameSaveData } from '../game/types';

interface QuickBarProps {
  save: GameSaveData;
  onUseItem: (itemId: string) => void;
  onSetSlot: (slotIndex: number, itemId: string | null) => void;
  onToggleCollapse: () => void;
  onOpenQuickRecovery: () => void;
}

export function QuickBar({ save, onUseItem, onSetSlot, onToggleCollapse, onOpenQuickRecovery }: QuickBarProps) {
  const { player, inventory } = save;
  const [editingSlot, setEditingSlot] = useState<number | null>(null);
  const slots = player.quickBarSlots ?? ['pot_healing', 'pot_stamina', 'pot_fury', 'food_onigiri'];
  const collapsed = Boolean(player.quickBarCollapsed);

  const usableInventory = inventory
    .map((entry) => ({ entry, item: resolveItemById(entry.itemId) }))
    .filter(
      (pair): pair is { entry: { itemId: string; quantity: number }; item: NonNullable<ReturnType<typeof resolveItemById>> } =>
        Boolean(pair.item && pair.entry.quantity > 0 && isUsableItem(pair.item))
    );

  return (
    <section
      aria-label="Bilah Cepat Item"
      className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] px-3.5 py-2.5 space-y-2.5"
    >
      <div className="flex items-center justify-between gap-2">
        <div className="flex items-center gap-2 text-xs font-semibold text-[#cbc6bc]">
          <Sparkles className="w-3.5 h-3.5 text-[#f59e0b]" aria-hidden="true" />
          <span>Bilah Cepat (4 Slot)</span>
        </div>

        <div className="flex items-center gap-1.5 shrink-0">
          <button
            type="button"
            onClick={onOpenQuickRecovery}
            aria-label="Pemulihan Cepat"
            title="Pemulihan Cepat HP & Energi"
            className="press-scale min-h-[32px] px-2.5 py-1 rounded-lg bg-[#4ade80]/15 hover:bg-[#4ade80] border border-[#4ade80]/35 text-[11px] font-semibold text-[#4ade80] hover:text-[#0f0f14] flex items-center gap-1 whitespace-nowrap transition-colors"
          >
            <Heart className="w-3 h-3" aria-hidden="true" />
            <Zap className="w-3 h-3" aria-hidden="true" />
            <span>Pulihkan</span>
          </button>

          <button
            type="button"
            onClick={onToggleCollapse}
            aria-expanded={!collapsed}
            className="min-h-[32px] px-2.5 py-1 rounded-lg bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.06] text-[11px] font-medium text-[#a8a49c] hover:text-[#f3f1ec] flex items-center gap-1 whitespace-nowrap"
          >
            <span>{collapsed ? 'Buka' : 'Tutup'}</span>
            {collapsed ? <ChevronDown className="w-3.5 h-3.5" aria-hidden="true" /> : <ChevronUp className="w-3.5 h-3.5" aria-hidden="true" />}
          </button>
        </div>
      </div>

      {!collapsed && (
        <div className="space-y-2.5">
          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
            {[0, 1, 2, 3].map((slotIdx) => {
              const itemId = slots[slotIdx] ?? null;
              const item = itemId ? resolveItemById(itemId) : null;
              const qty = itemId ? (inventory.find((e) => e.itemId === itemId)?.quantity ?? 0) : 0;
              const isPicking = editingSlot === slotIdx;

              return (
                <div
                  key={slotIdx}
                  className={`rounded-xl bg-[#0f0f14] border p-2 flex items-center justify-between gap-1.5 min-w-0 ${
                    isPicking ? 'border-[#f59e0b]/60' : 'border-white/[0.06]'
                  }`}
                >
                  {item ? (
                    <button
                      type="button"
                      disabled={qty <= 0}
                      onClick={() => onUseItem(item.id)}
                      title={`${item.name}: ${item.effectPreview ?? item.description}`}
                      className="min-w-0 flex-1 text-left disabled:opacity-45 hover:text-[#f59e0b] transition-colors"
                    >
                      <div className="text-xs font-semibold text-[#f3f1ec] truncate">{item.name}</div>
                      <div className="text-[11px] font-mono tabular-nums text-[#a8a49c]">
                        Stok: <span className={qty > 0 ? 'text-[#f59e0b]' : 'text-[#ef4444]'}>{formatCompactNumber(qty)}</span>
                      </div>
                    </button>
                  ) : (
                    <button
                      type="button"
                      onClick={() => setEditingSlot(isPicking ? null : slotIdx)}
                      className="min-w-0 flex-1 text-left text-xs text-[#8e8a82] hover:text-[#f3f1ec] flex items-center gap-1"
                    >
                      <Plus className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                      <span className="truncate">Slot {slotIdx + 1} Kosong</span>
                    </button>
                  )}

                  <button
                    type="button"
                    onClick={() => setEditingSlot(isPicking ? null : slotIdx)}
                    aria-label={`Atur slot bilah cepat ${slotIdx + 1}`}
                    className="w-7 h-7 rounded-lg bg-[#1a1a24] hover:bg-[#242433] border border-white/[0.06] text-[10px] font-semibold text-[#a8a49c] hover:text-[#f3f1ec] shrink-0 flex items-center justify-center"
                  >
                    {isPicking ? <X className="w-3 h-3" aria-hidden="true" /> : 'Atur'}
                  </button>
                </div>
              );
            })}
          </div>

          {editingSlot !== null && (
            <div className="rounded-xl bg-[#0f0f14] border border-[#f59e0b]/35 p-3 space-y-2">
              <div className="flex items-center justify-between gap-2 text-xs">
                <span className="font-semibold text-[#f59e0b]">
                  Pilih item untuk Slot #{editingSlot + 1}
                </span>
                <div className="flex items-center gap-2">
                  {slots[editingSlot] && (
                    <button
                      type="button"
                      onClick={() => {
                        onSetSlot(editingSlot, null);
                        setEditingSlot(null);
                      }}
                      className="text-[11px] text-[#ef4444] hover:underline"
                    >
                      Kosongkan
                    </button>
                  )}
                  <button
                    type="button"
                    onClick={() => setEditingSlot(null)}
                    className="text-[11px] text-[#9e9a91] hover:text-[#f3f1ec]"
                  >
                    Tutup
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
                      className="min-h-[34px] px-2.5 py-1 rounded-lg bg-[#1a1a24] hover:bg-[#f59e0b] hover:text-[#0f0f14] border border-white/[0.08] text-xs font-medium text-[#f3f1ec] whitespace-nowrap"
                    >
                      {item.name} (×{entry.quantity})
                    </button>
                  ))}
                </div>
              )}
            </div>
          )}
        </div>
      )}
    </section>
  );
}
