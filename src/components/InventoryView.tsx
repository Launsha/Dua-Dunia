import { useState } from 'react';
import { Backpack, Coffee, FlaskConical, Gem, Hammer, ScrollText, Shield, Sword, Tag } from 'lucide-react';
import { ITEM_MAP } from '../game/config';
import { formatRupiah, getEffectiveLootSellValue, getItemEquipSlot, isUsableItem } from '../game/engine';
import type { GameSaveData } from '../game/types';

interface InventoryViewProps {
  save: GameSaveData;
  onEquipItem: (itemId: string) => void;
  onUseItem: (itemId: string) => void;
  onSellItem: (itemId: string, sellAll: boolean) => void;
}

type InventoryTab = 'ALL' | 'EQUIPMENT' | 'USABLE' | 'MATERIAL' | 'LOOT';

export function InventoryView({ save, onEquipItem, onUseItem, onSellItem }: InventoryViewProps) {
  const [tab, setTab] = useState<InventoryTab>('ALL');
  const { player, inventory } = save;

  const allEntries = inventory
    .map((entry) => ({ entry, item: ITEM_MAP[entry.itemId] }))
    .filter((pair) => pair.item && pair.entry.quantity > 0);

  const equipmentCount = allEntries.filter(({ item }) => Boolean(getItemEquipSlot(item))).length;
  const usableCount = allEntries.filter(({ item }) => isUsableItem(item)).length;
  const materialCount = allEntries.filter(({ item }) => item.type === 'material').length;
  const lootCount = allEntries.filter(({ item }) => item.type === 'loot').length;

  const entries = allEntries.filter(({ item }) => {
    if (tab === 'EQUIPMENT') return Boolean(getItemEquipSlot(item));
    if (tab === 'USABLE') return isUsableItem(item);
    if (tab === 'MATERIAL') return item.type === 'material';
    if (tab === 'LOOT') return item.type === 'loot';
    return true;
  });

  return (
    <div className="space-y-5">
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 sm:p-5 space-y-3">
        <div className="space-y-1">
          <p className="text-[11px] font-medium text-[#f59e0b] tracking-wide">
            Tas Pahlawan &amp; Simpanan
          </p>
          <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
            Inventori
          </h1>
          <p className="text-sm text-[#a8a49c]">
            Pasang perlengkapan, gunakan ramuan atau makanan, kelola bahan bengkel, dan jual jarahan.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-1 p-1 rounded-xl bg-[#0f0f14] border border-white/[0.06] w-fit">
          {(
            [
              { id: 'ALL', label: `Semua (${allEntries.length})` },
              { id: 'EQUIPMENT', label: `Perlengkapan (${equipmentCount})` },
              { id: 'USABLE', label: `Habis Pakai (${usableCount})` },
              { id: 'MATERIAL', label: `Bahan (${materialCount})` },
              { id: 'LOOT', label: `Jarahan (${lootCount})` },
            ] as Array<{ id: InventoryTab; label: string }>
          ).map((itemTab) => (
            <button
              key={itemTab.id}
              type="button"
              onClick={() => setTab(itemTab.id)}
              className={`press-scale min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                tab === itemTab.id
                  ? 'bg-[#f59e0b] text-[#0f0f14]'
                  : 'text-[#a8a49c] hover:text-[#f3f1ec]'
              }`}
            >
              {itemTab.label}
            </button>
          ))}
        </div>
      </section>

      {entries.length === 0 ? (
        <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-8 text-center space-y-2.5">
          <Backpack className="w-8 h-8 text-[#8e8a82] mx-auto" aria-hidden="true" />
          <h2 className="text-base font-semibold text-[#f3f1ec]">Tas Masih Kosong</h2>
          <p className="text-sm text-[#a8a49c] max-w-sm mx-auto">
            Belum ada barang pada kategori ini. Kunjungi toko di Dunia Nyata atau jelajahi wilayah di tab Fantasi.
          </p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {entries.map(({ entry, item }) => {
            const equipSlot = getItemEquipSlot(item);
            const usable = isUsableItem(item);
            const isEquipped =
              player.weaponId === item.id ||
              player.armorId === item.id ||
              player.accessoryId === item.id;
            const upgradeTier =
              player.weaponId === item.id
                ? player.weaponUpgrade ?? 0
                : player.armorId === item.id
                  ? player.armorUpgrade ?? 0
                  : 0;
            const reqLv = item.requiredLevel ?? 1;
            const meetsLevel = player.heroLevel >= reqLv;
            const effectiveSell = getEffectiveLootSellValue(item, player);

            const Icon =
              item.type === 'weapon' || equipSlot === 'weapon'
                ? Sword
                : item.type === 'armor'
                  ? Shield
                  : item.type === 'accessory' || equipSlot === 'accessory'
                    ? Gem
                    : item.type === 'potion'
                      ? FlaskConical
                      : item.type === 'scroll'
                        ? ScrollText
                        : item.type === 'food'
                          ? Coffee
                          : item.type === 'material'
                            ? Hammer
                            : Tag;

            return (
              <div
                key={item.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
              >
                <div className="flex items-start gap-3 min-w-0">
                  <div className="w-10 h-10 rounded-xl bg-[#0f0f14] text-[#f59e0b] flex items-center justify-center shrink-0 mt-0.5">
                    <Icon className="w-5 h-5" aria-hidden="true" />
                  </div>

                  <div className="min-w-0 space-y-0.5">
                    <div className="flex flex-wrap items-baseline gap-2">
                      <h3 className="text-base font-semibold text-[#f3f1ec]">
                        {item.name}
                        {isEquipped && upgradeTier > 0 ? ` +${upgradeTier}` : ''}
                      </h3>
                      <span className="text-xs font-mono tabular-nums text-[#cbc6bc]">
                        ×{entry.quantity}
                      </span>
                      {reqLv > 1 && (
                        <span className="text-[11px] font-mono text-[#a78bfa]">
                          Min. Lv {reqLv}
                        </span>
                      )}
                      {isEquipped && (
                        <span className="text-xs font-semibold text-[#8b5cf6]">
                          · Sedang Dipakai
                        </span>
                      )}
                    </div>
                    <p className="text-sm text-[#a8a49c]">{item.description}</p>
                    <p className="text-xs text-[#9e9a91] font-mono tabular-nums">
                      {item.effectPreview ? `${item.effectPreview} · ` : ''}
                      Nilai jual: {formatRupiah(effectiveSell)}
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  {equipSlot && (
                    <button
                      type="button"
                      disabled={isEquipped || !meetsLevel}
                      onClick={() => onEquipItem(item.id)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#8e8a82] text-white text-sm font-semibold whitespace-nowrap"
                    >
                      {isEquipped ? 'Terpasang' : !meetsLevel ? `Lv ${reqLv}` : 'Pakai'}
                    </button>
                  )}

                  {usable && (
                    <button
                      type="button"
                      onClick={() => onUseItem(item.id)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold whitespace-nowrap"
                    >
                      Gunakan
                    </button>
                  )}

                  <button
                    type="button"
                    onClick={() => onSellItem(item.id, false)}
                    className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] text-[#f3f1ec] text-sm font-semibold whitespace-nowrap"
                  >
                    Jual
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
