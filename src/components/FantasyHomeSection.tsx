import { useState } from 'react';
import { AlertTriangle, Check, Crown, Home, Lock, Palette, Sofa, Sparkles, Wrench } from 'lucide-react';
import { GameConfig, HOME_FURNITURE, HOME_ROOMS, HOME_TIERS, WALL_THEMES } from '../game/config';
import {
  formatCompactRupiah,
  getHomeBonuses,
  getHomeComfortScore,
  getHomeLuxuryCost,
  getHomeTierDef,
  getInventoryCapacity,
  getRoomUpgradeCost,
} from '../game/engine';
import type { GameSaveData, HomeTierId, RoomId, WallThemeId } from '../game/types';

interface FantasyHomeSectionProps {
  save: GameSaveData;
  onBuyHome: (tierId: HomeTierId) => void;
  onUpgradeRoom: (roomId: RoomId) => void;
  onBuyFurniture: (furnitureId: string) => void;
  onCustomizeHome: (updates: { customName?: string; wallTheme?: WallThemeId; favoriteDecorId?: string | null }) => void;
  onPayHomeUpkeep: () => void;
  onUpgradeHomeLuxury: () => void;
}

export function FantasyHomeSection({
  save,
  onBuyHome,
  onUpgradeRoom,
  onBuyFurniture,
  onCustomizeHome,
  onPayHomeUpkeep,
  onUpgradeHomeLuxury,
}: FantasyHomeSectionProps) {
  const { player } = save;
  const home = player.home;
  const currentTier = getHomeTierDef(home.tier);
  const currentTierIdx = HOME_TIERS.findIndex((t) => t.id === home.tier);
  const comfort = getHomeComfortScore(player);
  const homeBonuses = getHomeBonuses(player);
  const invCap = getInventoryCapacity(player);
  const activeTheme = WALL_THEMES.find((w) => w.id === home.wallTheme) ?? WALL_THEMES[0];
  const favDecor = home.favoriteDecorId
    ? HOME_FURNITURE.find((f) => f.id === home.favoriteDecorId) ?? null
    : null;

  const luxuryLv = player.homeLuxuryLevel ?? 0;
  const luxuryCost = getHomeLuxuryCost(luxuryLv);
  const canUpgradeLuxury = Boolean(currentTier) && luxuryLv < 10 && player.money >= luxuryCost;

  const [nameDraft, setNameDraft] = useState(home.customName);
  const [editingCustom, setEditingCustom] = useState(false);

  return (
    <div className="space-y-5">
      {/* Home Summary & Upkeep Banner */}
      <section
        className="rounded-2xl border p-4 sm:p-5 space-y-4"
        style={{
          backgroundColor: activeTheme.surfaceTintHex,
          borderColor: home.upkeepUnpaid ? 'rgba(239, 68, 68, 0.5)' : `${activeTheme.accentHex}55`,
        }}
      >
        <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
          <div className="space-y-1 min-w-0 flex-1">
            <p className="text-[11px] font-semibold tracking-wide" style={{ color: activeTheme.accentHex }}>
              Desa Fantasi · {currentTier ? `${currentTier.name} (${activeTheme.name})` : 'Belum Memiliki Rumah'}
            </p>
            <h2 className="font-['Fraunces',Georgia,serif] text-xl font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0">
              <Home className="w-5 h-5 shrink-0" style={{ color: activeTheme.accentHex }} aria-hidden="true" />
              <span className="truncate">{currentTier ? home.customName : 'Hunian Pengelana'}</span>
            </h2>
            <p className="text-sm text-[#a8a49c]">
              {currentTier
                ? `Skor Kenyamanan: ${comfort.rawScore} (+${comfort.bonusPct}% Bonus Permanen · Maks +${GameConfig.MAX_COMFORT_BONUS_PCT}%) · Kapasitas Tas: ${invCap} slot`
                : 'Beli tempat tinggal di desa fantasi untuk membangun kamar pemulihan, kebun herba, dan gudang barang.'}
            </p>
            {favDecor && (
              <p className="text-xs text-[#e6e2d8] flex items-center gap-1.5 pt-0.5">
                <Sparkles className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
                <span>Dekorasi Favorit: {favDecor.name}</span>
              </p>
            )}
          </div>

          {currentTier && (
            <div className="flex flex-wrap items-center gap-2 shrink-0">
              <button
                type="button"
                onClick={() => {
                  setNameDraft(home.customName);
                  setEditingCustom((prev) => !prev);
                }}
                className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.1] text-xs font-semibold text-[#f3f1ec] flex items-center gap-1.5"
              >
                <Palette className="w-4 h-4 shrink-0" style={{ color: activeTheme.accentHex }} aria-hidden="true" />
                <span>{editingCustom ? 'Tutup Ubah Tampilan' : 'Ubah Nama & Tema'}</span>
              </button>
            </div>
          )}
        </div>

        {/* Upkeep Alert / Status */}
        {currentTier && (
          <div
            className={`rounded-2xl border p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3 ${
              home.upkeepUnpaid
                ? 'bg-[#ef4444]/12 border-[#ef4444]/40'
                : 'bg-[#0f0f14]/80 border-white/[0.06]'
            }`}
          >
            <div className="flex items-start gap-2.5 text-xs min-w-0 flex-1">
              {home.upkeepUnpaid ? (
                <AlertTriangle className="w-4 h-4 text-[#ef4444] shrink-0 mt-0.5" aria-hidden="true" />
              ) : (
                <Check className="w-4 h-4 text-[#4ade80] shrink-0 mt-0.5" aria-hidden="true" />
              )}
              <div className="space-y-0.5 min-w-0">
                <p className="font-semibold text-[#f3f1ec]">
                  {home.upkeepUnpaid
                    ? 'Tunggakan Perawatan Mingguan! Semua bonus ruangan & kenyamanan dinonaktifkan.'
                    : `Perawatan 7 Hari sekali: ${formatCompactRupiah(currentTier.weeklyUpkeep)} (Hari ke-${home.upkeepPaidDay + GameConfig.HOME_UPKEEP_INTERVAL_DAYS})`}
                </p>
                {homeBonuses.active && (
                  <p className="text-[#a8a49c]">
                    Bonus Aktif: +{homeBonuses.bedroomHpBonus} HP/+{homeBonuses.bedroomEnergyBonus} En Istirahat · +
                    {homeBonuses.studyXpPct}% XP Belajar · +{homeBonuses.gardenHerbsDaily} Herba/hari · +
                    {homeBonuses.comfortBonusPct}% Kenyamanan
                  </p>
                )}
              </div>
            </div>

            {home.upkeepUnpaid && (
              <button
                type="button"
                disabled={player.money < currentTier.weeklyUpkeep}
                onClick={onPayHomeUpkeep}
                className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold shrink-0 whitespace-nowrap"
              >
                Lunasi ({formatCompactRupiah(currentTier.weeklyUpkeep)})
              </button>
            )}
          </div>
        )}

        {/* Home Luxury Upgrade Card */}
        {currentTier && (
          <div className="rounded-2xl bg-[#0f0f14]/85 border border-[#f59e0b]/30 p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
            <div className="space-y-0.5 min-w-0 flex-1">
              <div className="text-xs font-semibold text-[#f59e0b] flex items-center gap-1.5">
                <Crown className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                <span>Tingkat Kemewahan Rumah: Lv {luxuryLv}/10</span>
              </div>
              <p className="text-xs text-[#a8a49c]">
                Tiap tingkat menambah +8 Max Energi, +5% XP Belajar, +3 HP/+2 En istirahat, dan +4 Slot Gudang.
              </p>
            </div>
            <button
              type="button"
              disabled={!canUpgradeLuxury}
              onClick={onUpgradeHomeLuxury}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold shrink-0 whitespace-nowrap"
            >
              {luxuryLv >= 10 ? 'Kemewahan Maksimal' : `Tingkatkan (${formatCompactRupiah(luxuryCost)})`}
            </button>
          </div>
        )}

        {/* Customization Panel */}
        {currentTier && editingCustom && (
          <div className="rounded-2xl bg-[#0f0f14] border border-white/[0.08] p-4 space-y-3">
            <div className="space-y-1.5">
              <label htmlFor="home-custom-name" className="block text-xs font-semibold text-[#cbc6bc]">
                Nama Rumah
              </label>
              <div className="flex flex-col sm:flex-row gap-2">
                <input
                  id="home-custom-name"
                  type="text"
                  maxLength={28}
                  value={nameDraft}
                  onChange={(e) => setNameDraft(e.target.value)}
                  className="flex-1 min-h-[48px] px-3 rounded-xl bg-[#1a1a24] border border-white/[0.1] text-sm text-[#f3f1ec] focus-visible:outline-2 focus-visible:outline-[#8b5cf6]"
                />
                <button
                  type="button"
                  onClick={() => {
                    onCustomizeHome({ customName: nameDraft });
                    setEditingCustom(false);
                  }}
                  className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-xs font-semibold whitespace-nowrap"
                >
                  Simpan Nama
                </button>
              </div>
            </div>

            <div className="space-y-1.5">
              <span className="block text-xs font-semibold text-[#cbc6bc]">Tema Dinding</span>
              <div className="grid grid-cols-2 sm:grid-cols-4 gap-2">
                {WALL_THEMES.map((theme) => {
                  const selected = home.wallTheme === theme.id;
                  return (
                    <button
                      key={theme.id}
                      type="button"
                      onClick={() => onCustomizeHome({ wallTheme: theme.id })}
                      className={`press-scale min-h-[48px] px-3 py-2 rounded-xl border text-xs font-semibold flex items-center gap-2 ${
                        selected ? 'border-white text-[#f3f1ec]' : 'border-white/[0.08] text-[#a8a49c]'
                      }`}
                      style={{ backgroundColor: theme.surfaceTintHex }}
                    >
                      <span
                        className="w-3 h-3 rounded-sm shrink-0"
                        style={{ backgroundColor: theme.accentHex }}
                        aria-hidden="true"
                      />
                      <span className="truncate">{theme.name}</span>
                    </button>
                  );
                })}
              </div>
            </div>
          </div>
        )}
      </section>

      {/* Home Tiers */}
      <section className="space-y-3">
        <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
          <Home className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
          <span>Tingkatan Hunian (Tenda hingga Puri)</span>
        </h3>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {HOME_TIERS.map((tier, idx) => {
            const ownedOrHigher = currentTierIdx >= idx;
            const isCurrent = home.tier === tier.id;
            const meetsLevel = player.heroLevel >= tier.unlockLevel;
            const canBuy = !ownedOrHigher && meetsLevel && player.money >= tier.price;

            return (
              <div
                key={tier.id}
                className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                  isCurrent ? 'border-[#8b5cf6]/60' : 'border-white/[0.07]'
                }`}
              >
                <div className="space-y-1">
                  <div className="flex items-center justify-between gap-2">
                    <h4 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0">
                      {!meetsLevel && <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />}
                      <span className="truncate">{tier.name}</span>
                    </h4>
                    <span className="text-xs font-mono text-[#a78bfa] shrink-0">
                      {isCurrent ? 'Aktif' : `Lv ${tier.unlockLevel}+`}
                    </span>
                  </div>
                  <p className="text-xs text-[#a8a49c]">{tier.subtitle}</p>
                  <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-0.5">
                    Maks Kamar Lv {tier.maxRoomLevel} · {tier.furnitureSlots} Slot Dekorasi · Perawatan{' '}
                    {formatCompactRupiah(tier.weeklyUpkeep)}/7hr
                  </p>
                </div>

                <button
                  type="button"
                  disabled={!canBuy}
                  onClick={() => onBuyHome(tier.id)}
                  className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-xs font-semibold"
                >
                  {isCurrent
                    ? 'Hunian Saat Ini'
                    : ownedOrHigher
                      ? 'Sudah Ditingkatkan'
                      : !meetsLevel
                        ? `Buka di Level ${tier.unlockLevel}`
                        : `Beli (${formatCompactRupiah(tier.price)})`}
                </button>
              </div>
            );
          })}
        </div>
      </section>

      {/* Rooms */}
      {currentTier && (
        <section className="space-y-3">
          <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Wrench className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Ruangan Rumah</span>
          </h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {HOME_ROOMS.map((room) => {
              const curLv = home.rooms?.[room.id] ?? 0;
              const maxAllowed = Math.min(room.maxLevel, currentTier.maxRoomLevel);
              const isMaxed = curLv >= maxAllowed;
              const cost = getRoomUpgradeCost(room.id, curLv);
              const canUpgrade = !isMaxed && player.money >= cost;

              return (
                <div
                  key={room.id}
                  className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3"
                >
                  <div className="space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <h4 className="text-base font-semibold text-[#f3f1ec] min-w-0 truncate">{room.name}</h4>
                      <span className="text-xs font-mono text-[#f59e0b] shrink-0">
                        Lv {curLv}/{room.maxLevel}
                      </span>
                    </div>
                    <p className="text-xs text-[#a8a49c]">{room.subtitle}</p>
                    <p className="text-xs text-[#a78bfa]">{room.bonusPerLevelLabel}</p>
                  </div>

                  <button
                    type="button"
                    disabled={!canUpgrade}
                    onClick={() => onUpgradeRoom(room.id)}
                    className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-[#f3f1ec] text-xs font-semibold"
                  >
                    {curLv >= room.maxLevel
                      ? 'Level Maksimal'
                      : isMaxed
                        ? `Tingkatkan Hunian (Batas Lv ${maxAllowed})`
                        : `Bangun ke Lv ${curLv + 1} (${formatCompactRupiah(cost)})`}
                  </button>
                </div>
              );
            })}
          </div>
        </section>
      )}

      {/* Furniture & Comfort */}
      {currentTier && (
        <section className="space-y-3">
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Sofa className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
              <span>Perabotan &amp; Kenyamanan</span>
            </h3>
            <span className="text-xs font-mono text-[#cbc6bc]">
              Slot: {home.placedFurnitureIds.length}/{currentTier.furnitureSlots} · Bonus +{comfort.bonusPct}%/{GameConfig.MAX_COMFORT_BONUS_PCT}%
            </span>
          </div>

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {HOME_FURNITURE.map((furn) => {
              const placed = home.placedFurnitureIds.includes(furn.id);
              const isFavorite = home.favoriteDecorId === furn.id;
              const slotsFull = home.placedFurnitureIds.length >= currentTier.furnitureSlots;
              const canBuy = !placed && !slotsFull && player.money >= furn.price;

              return (
                <div
                  key={furn.id}
                  className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                    placed ? 'border-[#8b5cf6]/40' : 'border-white/[0.07]'
                  }`}
                >
                  <div className="space-y-1">
                    <div className="flex items-center justify-between gap-2">
                      <h4 className="text-sm font-semibold text-[#f3f1ec] min-w-0 truncate">{furn.name}</h4>
                      <span className="text-xs font-mono text-[#f59e0b] shrink-0">+{furn.comfortPoints} Nyaman</span>
                    </div>
                    <p className="text-xs text-[#a8a49c]">{furn.description}</p>
                    <p className="text-xs font-mono text-[#cbc6bc]">Harga: {formatCompactRupiah(furn.price)}</p>
                  </div>

                  {placed ? (
                    <div className="flex items-center gap-2">
                      <button
                        type="button"
                        disabled={isFavorite}
                        onClick={() => onCustomizeHome({ favoriteDecorId: furn.id })}
                        className="press-scale min-h-[48px] flex-1 px-3 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#8b5cf6]/25 disabled:border-[#f59e0b]/40 border border-white/[0.08] text-xs font-semibold text-[#f3f1ec]"
                      >
                        {isFavorite ? 'Favorit Aktif' : 'Jadikan Favorit'}
                      </button>
                    </div>
                  ) : (
                    <button
                      type="button"
                      disabled={!canBuy}
                      onClick={() => onBuyFurniture(furn.id)}
                      className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] disabled:opacity-45 text-white text-xs font-semibold"
                    >
                      {slotsFull ? 'Slot Dekorasi Penuh' : `Pasang (${formatCompactRupiah(furn.price)})`}
                    </button>
                  )}
                </div>
              );
            })}
          </div>
        </section>
      )}
    </div>
  );
}
