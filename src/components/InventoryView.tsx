import { useState } from 'react';
import { Backpack, FlaskConical, Shield, Sword, Tag } from 'lucide-react';
import { ITEM_MAP } from '../game/config';
import { formatRupiah } from '../game/engine';
import type { GameSaveData, ItemType } from '../game/types';

interface InventoryViewProps {
  save: GameSaveData;
  onEquipItem: (itemId: string) => void;
  onUsePotion: (itemId: string) => void;
  onSellItem: (itemId: string, sellAll: boolean) => void;
}

type FilterType = 'ALL' | ItemType;

export function InventoryView({ save, onEquipItem, onUsePotion, onSellItem }: InventoryViewProps) {
  const [filter, setFilter] = useState<FilterType>('ALL');
  const { player, inventory } = save;

  const entries = inventory
    .map((entry) => ({ entry, item: ITEM_MAP[entry.itemId] }))
    .filter((pair) => pair.item && pair.entry.quantity > 0)
    .filter((pair) => filter === 'ALL' || pair.item.type === filter);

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
            Pasang senjata atau zirah terbaik, minum ramuan, atau jual jarahan untuk menambah uang.
          </p>
        </div>

        <div className="flex flex-wrap items-center gap-1 p-1 rounded-xl bg-[#0f0f14] border border-white/[0.06] w-fit">
          {(
            [
              { id: 'ALL', label: 'Semua' },
              { id: 'weapon', label: 'Senjata' },
              { id: 'armor', label: 'Zirah' },
              { id: 'potion', label: 'Ramuan' },
              { id: 'loot', label: 'Jarahan' },
            ] as Array<{ id: FilterType; label: string }>
          ).map((tab) => (
            <button
              key={tab.id}
              type="button"
              onClick={() => setFilter(tab.id)}
              className={`press-scale min-h-[40px] px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                filter === tab.id
                  ? 'bg-[#f59e0b] text-[#0f0f14]'
                  : 'text-[#a8a49c] hover:text-[#f3f1ec]'
              }`}
            >
              {tab.label}
            </button>
          ))}
        </div>
      </section>

      {entries.length === 0 ? (
        <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-8 text-center space-y-2.5">
          <Backpack className="w-8 h-8 text-[#8e8a82] mx-auto" aria-hidden="true" />
          <h2 className="text-base font-semibold text-[#f3f1ec]">Tas Masih Kosong</h2>
          <p className="text-sm text-[#a8a49c] max-w-sm mx-auto">
            Belum ada barang pada kategori ini. Kunjungi toko di Dunia Nyata atau bawa pulang jarahan dari misi Fantasi.
          </p>
        </div>
      ) : (
        <div className="space-y-2.5">
          {entries.map(({ entry, item }) => {
            const isEquipped = player.weaponId === item.id || player.armorId === item.id;
            const Icon =
              item.type === 'weapon'
                ? Sword
                : item.type === 'armor'
                  ? Shield
                  : item.type === 'potion'
                    ? FlaskConical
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
                      <h3 className="text-base font-semibold text-[#f3f1ec]">{item.name}</h3>
                      <span className="text-xs font-mono tabular-nums text-[#cbc6bc]">
                        ×{entry.quantity}
                      </span>
                      {isEquipped && (
                        <span className="text-xs font-semibold text-[#8b5cf6]">
                          · Sedang Dipakai
                        </span>
                      )}
                    </div>
                    <p className="text-sm text-[#a8a49c]">{item.description}</p>
                    <p className="text-xs text-[#9e9a91] font-mono tabular-nums">
                      Nilai jual: {formatRupiah(item.sellValue)}
                    </p>
                  </div>
                </div>

                <div className="flex items-center gap-2 shrink-0">
                  {(item.type === 'weapon' || item.type === 'armor') && (
                    <button
                      type="button"
                      disabled={isEquipped}
                      onClick={() => onEquipItem(item.id)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#8e8a82] text-white text-sm font-semibold whitespace-nowrap"
                    >
                      {isEquipped ? 'Terpasang' : 'Pakai'}
                    </button>
                  )}

                  {item.type === 'potion' && (
                    <button
                      type="button"
                      onClick={() => onUsePotion(item.id)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold whitespace-nowrap"
                    >
                      Minum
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
