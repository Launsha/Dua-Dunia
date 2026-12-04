import { CloudFog, CloudRain, Dumbbell, HeartPulse, Moon, PawPrint, ShoppingBag, Sun, Users } from 'lucide-react';
import { COMPANIONS, GameConfig } from '../game/config';
import {
  formatCompactNumber,
  formatCompactRupiah,
  getActiveCompanion,
  getPlayerMaxHp,
  getTrainerBoostCost,
  getVillageMerchantStock,
  getWeatherMeta,
} from '../game/engine';
import type { GameSaveData } from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';

interface FantasyVillageSectionProps {
  save: GameSaveData;
  onToggleTimeOfDay: () => void;
  onBuyCompanion: (companionId: string) => void;
  onSetActiveCompanion: (companionId: string | null) => void;
  onUseHealer: () => void;
  onUseTrainer: (stat: 'ATK' | 'DEF') => void;
  onBuyMerchantItem: (itemId: string) => void;
}

export function FantasyVillageSection({
  save,
  onToggleTimeOfDay,
  onBuyCompanion,
  onSetActiveCompanion,
  onUseHealer,
  onUseTrainer,
  onBuyMerchantItem,
}: FantasyVillageSectionProps) {
  const { player } = save;
  const weather = getWeatherMeta(player.weather ?? 'CLEAR');
  const activeCompanion = getActiveCompanion(player);
  const maxHp = getPlayerMaxHp(player);
  const trainerCost = getTrainerBoostCost(player.trainerBoostCount ?? 0);
  const trainerMaxed = (player.trainerBoostCount ?? 0) >= GameConfig.MAX_TRAINER_BOOSTS;
  const merchantStock = getVillageMerchantStock(player.day);

  const WeatherIcon = weather.id === 'RAIN' ? CloudRain : weather.id === 'FOG' ? CloudFog : Sun;
  const isNight = player.timeOfDay === 'NIGHT';

  return (
    <div className="space-y-5">
      {/* Weather & Time of Day */}
      <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/30 p-4 sm:p-5 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1 min-w-0 flex-1">
            <p className="text-[11px] font-semibold text-[#a78bfa] tracking-wide">
              Kondisi Alam &amp; Waktu Berburu
            </p>
            <h2 className="text-lg font-semibold text-[#f3f1ec] flex items-center gap-2">
              <WeatherIcon className="w-5 h-5 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span className="truncate">
                {weather.label} · {isNight ? 'Malam Hari' : 'Siang Hari'}
              </span>
            </h2>
            <p className="text-xs text-[#a8a49c]">{weather.description}</p>
            <p className="text-xs text-[#cbc6bc]">
              {isNight
                ? 'Mode Malam aktif: Misi +6 lebih sulit, namun +25% XP & 1.5× peluang jarahan langka!'
                : 'Mode Siang aktif: Tingkat bahaya normal tanpa penalti malam.'}
            </p>
          </div>

          <button
            type="button"
            onClick={onToggleTimeOfDay}
            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] text-white text-xs font-semibold flex items-center justify-center gap-2 shrink-0 whitespace-nowrap"
          >
            {isNight ? <Sun className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" /> : <Moon className="w-4 h-4 text-[#a78bfa]" aria-hidden="true" />}
            <span>{isNight ? 'Ubah ke Siang' : 'Masuk Mode Malam'}</span>
          </button>
        </div>
      </section>

      {/* Village NPCs: Healer & Trainer */}
      <section className="space-y-3">
        <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
          <Users className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
          <span>Layanan Warga Desa Fantasi</span>
        </h3>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {/* Healer */}
          <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3">
            <div className="space-y-1">
              <div className="flex items-center justify-between gap-2">
                <h4 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0">
                  <HeartPulse className="w-4 h-4 text-[#ef4444] shrink-0" aria-hidden="true" />
                  <span className="truncate">Tabib Desa</span>
                </h4>
                <span className="text-xs font-mono text-[#cbc6bc] shrink-0 tabular-nums">
                  HP {formatCompactNumber(player.hp)}/{formatCompactNumber(maxHp)}
                </span>
              </div>
              <p className="text-xs text-[#a8a49c]">
                Memulihkan seluruh HP pahlawan sekaligus menghapus status cedera tanpa menghabiskan energi.
              </p>
              <p className="text-xs font-mono text-[#f59e0b]">Biaya: {formatCompactRupiah(GameConfig.VILLAGE_HEALER_COST)}</p>
            </div>

            <button
              type="button"
              disabled={(player.hp >= maxHp && !player.mustRest) || player.money < GameConfig.VILLAGE_HEALER_COST}
              onClick={onUseHealer}
              className="press-scale min-h-[48px] w-full px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-xs font-semibold"
            >
              {player.hp >= maxHp && !player.mustRest ? 'HP Sudah Penuh' : 'Pulihkan Penuh'}
            </button>
          </div>

          {/* Veteran Trainer */}
          <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3">
            <div className="space-y-1">
              <div className="flex items-center justify-between gap-2">
                <h4 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-1.5 min-w-0">
                  <Dumbbell className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                  <span className="truncate">Pelatih Veteran</span>
                </h4>
                <span className="text-xs font-mono text-[#a78bfa] shrink-0">
                  {player.trainerBoostCount ?? 0}/{GameConfig.MAX_TRAINER_BOOSTS} Latihan
                </span>
              </div>
              <p className="text-xs text-[#a8a49c]">
                Latihan tempur intensif untuk tambahan permanen +2 Serangan atau +2 Pertahanan.
              </p>
              <p className="text-xs font-mono text-[#f59e0b]">
                {trainerMaxed ? 'Batas latihan tercapai' : `Biaya berikut: ${formatCompactRupiah(trainerCost)}`}
              </p>
            </div>

            <div className="grid grid-cols-2 gap-2">
              <button
                type="button"
                disabled={trainerMaxed || player.money < trainerCost}
                onClick={() => onUseTrainer('ATK')}
                className="press-scale min-h-[48px] px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-xs font-semibold text-[#f3f1ec]"
              >
                +2 ATK
              </button>
              <button
                type="button"
                disabled={trainerMaxed || player.money < trainerCost}
                onClick={() => onUseTrainer('DEF')}
                className="press-scale min-h-[48px] px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] hover:text-white disabled:opacity-45 text-xs font-semibold text-[#f3f1ec]"
              >
                +2 DEF
              </button>
            </div>
          </div>
        </div>
      </section>

      {/* Village Merchant Rotating Stock */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <ShoppingBag className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />
            <span>Pedagang Keliling Desa (Hari ke-{player.day})</span>
          </h3>
          <span className="text-xs text-[#9e9a91]">Diskon 10% perlengkapan taktis</span>
        </div>

        {merchantStock.length === 0 ? (
          <EmptyStateCard
            icon={ShoppingBag}
            title="Stok Pedagang Kosong"
            message="Pedagang keliling sedang mengisi ulang barang bawaannya."
          />
        ) : (
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
            {merchantStock.map(({ item, price }) => {
              const canBuy = player.money >= price;
              return (
                <div
                  key={item.id}
                  className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 flex flex-col justify-between gap-3"
                >
                  <div className="space-y-1">
                    <h4 className="text-sm font-semibold text-[#f3f1ec] break-words">{item.name}</h4>
                    <p className="text-xs text-[#a8a49c]">{item.description}</p>
                    <p className="text-xs font-mono text-[#f59e0b]">{formatCompactRupiah(price)}</p>
                  </div>
                  <button
                    type="button"
                    disabled={!canBuy}
                    onClick={() => onBuyMerchantItem(item.id)}
                    className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-xs font-semibold text-[#f3f1ec]"
                  >
                    Beli
                  </button>
                </div>
              );
            })}
          </div>
        )}
      </section>

      {/* Companions */}
      <section className="space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <PawPrint className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
            <span>Rekan Pendamping (1 Aktif)</span>
          </h3>
          {activeCompanion && (
            <button
              type="button"
              onClick={() => onSetActiveCompanion(null)}
              className="min-h-[48px] px-3 rounded-xl bg-[#1a1a24] border border-white/[0.08] text-xs font-semibold text-[#cbc6bc] hover:text-[#f3f1ec]"
            >
              Istirahatkan ({activeCompanion.name})
            </button>
          )}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-3 gap-3">
          {COMPANIONS.map((comp) => {
            const owned = player.ownedCompanionIds?.includes(comp.id);
            const active = player.activeCompanionId === comp.id;
            const canBuy = !owned && player.money >= comp.price;

            return (
              <div
                key={comp.id}
                className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-3 ${
                  active ? 'border-[#8b5cf6]/65' : 'border-white/[0.07]'
                }`}
              >
                <div className="space-y-1">
                  <div className="flex items-center justify-between gap-2">
                    <h4 className="text-base font-semibold text-[#f3f1ec] truncate">{comp.name}</h4>
                    {active && <span className="text-[11px] font-semibold text-[#a78bfa] shrink-0">Aktif</span>}
                  </div>
                  <p className="text-xs text-[#a8a49c]">{comp.subtitle}</p>
                  <p className="text-xs font-medium text-[#f59e0b]">{comp.bonusLabel}</p>
                </div>

                {owned ? (
                  <button
                    type="button"
                    disabled={active}
                    onClick={() => onSetActiveCompanion(comp.id)}
                    className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#a78bfa] text-white text-xs font-semibold"
                  >
                    {active ? 'Menemani Saat Ini' : 'Ajak Bertualang'}
                  </button>
                ) : (
                  <button
                    type="button"
                    disabled={!canBuy}
                    onClick={() => onBuyCompanion(comp.id)}
                    className="press-scale min-h-[48px] w-full px-3 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-xs font-semibold text-[#f3f1ec]"
                  >
                    Rekrut ({formatCompactRupiah(comp.price)})
                  </button>
                )}
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
