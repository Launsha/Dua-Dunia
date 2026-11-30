import { useState } from 'react';
import { Backpack, Coffee, FlaskConical, Gem, Hammer, Layers, ScrollText, Shield, Sword, Tag } from 'lucide-react';
import { ITEM_MAP, ITEM_RARITY_META, ITEM_SETS, REGIONS } from '../game/config';
import {
  formatRupiah,
  getEffectiveLootSellValue,
  getEquippedSetBonuses,
  getInventoryCapacity,
  getItemEquipSlot,
  isUsableItem,
} from '../game/engine';
import type { GameSaveData } from '../game/types';

interface InventoryViewProps {
  save: GameSaveData;
  onEquipItem: (itemId: string) => void;
  onUseItem: (itemId: string, targetRegionId?: string) => void;
  onSellItem: (itemId: string, sellAll: boolean) => void;
}

type InventoryTab = 'ALL' | 'EQUIPMENT' | 'USABLE' | 'MATERIAL' | 'LOOT';

export function InventoryView({ save, onEquipItem, onUseItem, onSellItem }: InventoryViewProps) {
  const [tab, setTab] = useState<InventoryTab>('ALL');
  const { player, inventory } = save;
  const [fragmentRegionId, setFragmentRegionId] = useState<string>('reg_foggy_forest');

  const allEntries = inventory
    .map((entry) => ({ entry, item: ITEM_MAP[entry.itemId] }))
    .filter((pair) => pair.item && pair.entry.quantity > 0);

  const equipmentCount = allEntries.filter(({ item }) => Boolean(getItemEquipSlot(item))).length;
  const usableCount = allEntries.filter(({ item }) => isUsableItem(item)).length;
  const materialCount = allEntries.filter(({ item }) => item.type === 'material').length;
  const lootCount = allEntries.filter(({ item }) => item.type === 'loot').length;
  const storageCap = getInventoryCapacity(player);
  const setBonuses = getEquippedSetBonuses(player);
  const equippedIds = [player.weaponId, player.armorId, player.accessoryId].filter((id): id is string => Boolean(id));

  const entries = allEntries.filter(({ item }) => {
    if (tab === 'EQUIPMENT') return Boolean(getItemEquipSlot(item));
    if (tab === 'USABLE') return isUsableItem(item);
    if (tab === 'MATERIAL') return item.type === 'material';
    if (tab === 'LOOT') return item.type === 'loot';
    return true;
  });

  const unlockedRegions = REGIONS.filter((r) => player.heroLevel >= r.unlockLevel);

  return (
    <div className="space-y-5">
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 sm:p-5 space-y-3">
        <div className="flex flex-wrap items-start justify-between gap-3">
          <div className="space-y-1">
            <p className="text-[11px] font-medium text-[#f59e0b] tracking-wide">
              Tas Pahlawan &amp; Simpanan
            </p>
            <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
              Inventori
            </h1>
            <p className="text-sm text-[#a8a49c]">
              Pasang perlengkapan, gunakan ramuan atau gulungan, kelola bahan bengkel, dan jual jarahan.
            </p>
          </div>
          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] px-3 py-2 text-right font-mono shrink-0">
            <div className="text-[11px] text-[#8e8a82]">Kapasitas Tas</div>
            <div className="text-sm font-semibold text-[#f59e0b] tabular-nums">
              {allEntries.length} / {storageCap} slot
            </div>
          </div>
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

      {/* Item Sets Progress Card */}
      <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/25 p-4 space-y-2.5">
        <div className="flex items-center justify-between gap-2">
          <h2 className="text-sm font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Layers className="w-4 h-4 text-[#a78bfa]" aria-hidden="true" />
            <span>Koleksi Set Perlengkapan</span>
          </h2>
          {setBonuses.activeSets.length > 0 && (
            <span className="text-xs font-mono text-[#4ade80]">
              {setBonuses.activeSets.length} Set Aktif
            </span>
          )}
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5 text-xs">
          {ITEM_SETS.map((set) => {
            const count = set.pieceIds.filter((id) => equippedIds.includes(id)).length;
            return (
              <div
                key={set.id}
                className={`rounded-xl bg-[#0f0f14] border p-3 space-y-1 ${
                  count >= 2 ? 'border-[#c084fc]/55' : 'border-white/[0.06]'
                }`}
              >
                <div className="flex items-center justify-between gap-1 font-semibold text-[#f3f1ec]">
                  <span>{set.name}</span>
                  <span className="font-mono text-[#c084fc]">{count}/3</span>
                </div>
                <p className={count >= 2 ? 'text-[#4ade80]' : 'text-[#8e8a82]'}>2 Set: {set.twoPieceLabel}</p>
                <p className={count >= 3 ? 'text-[#c084fc]' : 'text-[#8e8a82]'}>3 Set: {set.threePieceLabel}</p>
              </div>
            );
          })}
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
            const isMapFragment = item.effectType === 'MAP_FRAGMENT';
            const usable = isUsableItem(item) || isMapFragment;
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
            const rarity = ITEM_RARITY_META[item.rarity ?? 'COMMON'];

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
                      <span className="text-[11px] font-semibold" style={{ color: rarity.colorHex }}>
                        {rarity.label}
                      </span>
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
                    {isMapFragment && (
                      <div className="pt-1 flex items-center gap-2">
                        <label htmlFor="map-fragment-region" className="text-xs text-[#a78bfa]">
                          Target wilayah:
                        </label>
                        <select
                          id="map-fragment-region"
                          value={fragmentRegionId}
                          onChange={(e) => setFragmentRegionId(e.target.value)}
                          className="min-h-[34px] px-2.5 py-1 rounded-lg bg-[#0f0f14] border border-white/[0.1] text-xs text-[#f3f1ec]"
                        >
                          {unlockedRegions.map((r) => (
                            <option key={r.id} value={r.id}>
                              {r.name}
                            </option>
                          ))}
                        </select>
                      </div>
                    )}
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
                      onClick={() => onUseItem(item.id, isMapFragment ? fragmentRegionId : undefined)}
                      className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold whitespace-nowrap"
                    >
                      {isMapFragment ? 'Buka Rahasia' : 'Gunakan'}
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
