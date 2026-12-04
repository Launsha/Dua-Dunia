import { Award, Briefcase, Crown, Heart, Shield, Sword } from 'lucide-react';
import { GameConfig, SKILLS } from '../game/config';
import {
  formatCompactNumber,
  getActiveCompanion,
  getBestiaryBonuses,
  getCareerRankMeta,
  getEquippedAccessory,
  getEquippedArmor,
  getEquippedSetBonuses,
  getEquippedWeapon,
  getGearUpgradePowerPerTier,
  getHeroPower,
  getHeroTier,
  getPlayerMaxHp,
  getSkillLevel,
  getSkillMilestoneBonuses,
  getTierMeta,
  ScaleConfig,
} from '../game/engine';
import type { GameSaveData } from '../game/types';

interface HeroSidebarProps {
  save: GameSaveData;
  onVersionTap?: () => void;
}

export function HeroSidebar({ save, onVersionTap }: HeroSidebarProps) {
  const { player, logs } = save;
  const maxHp = getPlayerMaxHp(player);
  const heroPower = getHeroPower(player);
  const heroTier = getHeroTier(player.heroLevel);
  const tierMeta = getTierMeta(heroTier);
  const tierLevelProgress = ((player.heroLevel - 1) % ScaleConfig.LEVELS_PER_TIER) + 1;
  const tierProgressPct = Math.min(100, Math.round((tierLevelProgress / ScaleConfig.LEVELS_PER_TIER) * 100));
  const careerMeta = getCareerRankMeta(player.careerRank ?? 1);

  const weapon = getEquippedWeapon(player);
  const armor = getEquippedArmor(player);
  const accessory = getEquippedAccessory(player);
  const bestiaryBonus = getBestiaryBonuses(player);
  const setBonuses = getEquippedSetBonuses(player);
  const companion = getActiveCompanion(player);
  const skillPerks = getSkillMilestoneBonuses(player);
  const tierPower = getGearUpgradePowerPerTier(getSkillLevel(player, 'crafting'));
  const totalAttack =
    player.attack +
    (weapon?.power ?? 0) +
    (player.weaponId ? (player.weaponUpgrade ?? 0) * tierPower : 0) +
    bestiaryBonus.attackBonus +
    setBonuses.attack +
    (companion?.attackBonus ?? 0) +
    (player.strengthTonicBonus ?? 0);
  const totalDefense =
    player.defense +
    (armor?.power ?? 0) +
    (player.armorId ? (player.armorUpgrade ?? 0) * tierPower : 0) +
    bestiaryBonus.defenseBonus +
    setBonuses.defense +
    skillPerks.fitnessDefBonus;
  const recentLogs = logs.slice(0, 5);

  return (
    <aside className="hidden lg:flex flex-col gap-4 sticky top-20 self-start">
      {/* Cozy Hero Ledger Card */}
      <div
        className={`rounded-2xl bg-[#1a1a24] border overflow-hidden ${
          player.streakCosmeticUnlocked ? 'border-[#f59e0b]/45' : 'border-white/[0.07]'
        }`}
      >
        <div className="relative h-44 bg-[#0f0f14]">
          <img
            src="/src/assets/images/hero_diary_portrait_1795957504381.jpg"
            alt="Potret pengelana Dua Dunia"
            referrerPolicy="no-referrer"
            className="w-full h-full object-cover object-top"
          />
          <div
            className="absolute inset-0"
            style={{
              background: 'linear-gradient(180deg, transparent 40%, rgba(26,26,36,0.98) 100%)',
            }}
          />
          <div className="absolute bottom-3 left-4 right-4 flex items-end justify-between gap-2">
            <div className="min-w-0">
              <p className="text-[11px] font-medium text-[#f59e0b] flex items-center gap-1 truncate">
                {player.streakCosmeticUnlocked && <Award className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />}
                <span className="truncate">
                  {player.rebirthCount > 0 && player.rebirthTitle
                    ? player.rebirthTitle
                    : player.streakCosmeticUnlocked
                      ? GameConfig.STREAK_COSMETIC_TITLE
                      : 'Pengelana Dua Alam'}
                </span>
              </p>
              <h2 className="font-['Fraunces',Georgia,serif] text-lg font-semibold text-[#f3f1ec]">
                Pahlawan Lv {player.heroLevel}
              </h2>
            </div>
            <span className="text-xs font-mono tabular-nums text-[#a78bfa] shrink-0">
              Kekuatan {formatCompactNumber(heroPower)}
            </span>
          </div>
        </div>

        <div className="p-4 space-y-3 text-sm">
          {/* Tier Progress */}
          <div className="rounded-xl bg-[#0f0f14] p-2.5 space-y-1.5">
            <div className="flex items-center justify-between text-[11px] font-medium">
              <span className="text-[#a78bfa] flex items-center gap-1 truncate">
                <Crown className="w-3 h-3 shrink-0 text-[#f59e0b]" aria-hidden="true" />
                <span className="truncate">
                  Tier {heroTier}/20 · {tierMeta.name}
                </span>
              </span>
              <span className="font-mono text-[#cbc6bc] shrink-0">
                {tierLevelProgress}/{ScaleConfig.LEVELS_PER_TIER}
              </span>
            </div>
            <div className="h-1.5 rounded-full bg-[#1a1a24] overflow-hidden">
              <div
                className="h-full rounded-full bg-[#8b5cf6] transition-[width] duration-200"
                style={{ width: `${tierProgressPct}%` }}
              />
            </div>
            <div className="flex items-center justify-between text-[10px] text-[#9e9a91]">
              <span className="flex items-center gap-1 truncate">
                <Briefcase className="w-3 h-3 text-[#f59e0b]" aria-hidden="true" />
                <span className="truncate">{careerMeta.title}</span>
              </span>
              <span className="font-mono text-[#f59e0b]">×{careerMeta.payMultiplier.toFixed(2)}</span>
            </div>
          </div>

          <div className="grid grid-cols-3 gap-2 text-center font-mono tabular-nums">
            <div className="rounded-xl bg-[#0f0f14] p-2">
              <div className="text-[11px] text-[#8e8a82] flex items-center justify-center gap-1">
                <Heart className="w-3 h-3 text-[#ef4444]" aria-hidden="true" />
                <span>HP</span>
              </div>
              <div className="text-xs font-semibold text-[#f3f1ec]">
                {formatCompactNumber(player.hp)}/{formatCompactNumber(maxHp)}
              </div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-2">
              <div className="text-[11px] text-[#8e8a82] flex items-center justify-center gap-1">
                <Sword className="w-3 h-3 text-[#f59e0b]" aria-hidden="true" />
                <span>ATK</span>
              </div>
              <div className="text-xs font-semibold text-[#f3f1ec]">
                {formatCompactNumber(totalAttack)}
              </div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-2">
              <div className="text-[11px] text-[#8e8a82] flex items-center justify-center gap-1">
                <Shield className="w-3 h-3 text-[#8b5cf6]" aria-hidden="true" />
                <span>DEF</span>
              </div>
              <div className="text-xs font-semibold text-[#f3f1ec]">
                {formatCompactNumber(totalDefense)}
              </div>
            </div>
          </div>

          <div className="space-y-1 text-xs text-[#a8a49c] pt-1 border-t border-white/[0.06]">
            <div className="flex justify-between gap-2">
              <span>Senjata</span>
              <span className="text-[#f3f1ec] font-medium truncate">
                {weapon ? `${weapon.name}${player.weaponUpgrade ? ` +${player.weaponUpgrade}` : ''}` : 'Kosong'}
              </span>
            </div>
            <div className="flex justify-between gap-2">
              <span>Zirah</span>
              <span className="text-[#f3f1ec] font-medium truncate">
                {armor ? `${armor.name}${player.armorUpgrade ? ` +${player.armorUpgrade}` : ''}` : 'Kosong'}
              </span>
            </div>
            <div className="flex justify-between gap-2">
              <span>Aksesori</span>
              <span className="text-[#f3f1ec] font-medium truncate">
                {accessory ? accessory.name : 'Kosong'}
              </span>
            </div>
            {companion && (
              <div className="flex justify-between gap-2">
                <span>Rekan</span>
                <span className="text-[#a78bfa] font-medium truncate">{companion.name}</span>
              </div>
            )}
            {setBonuses.activeSets.length > 0 && (
              <div className="flex justify-between gap-2">
                <span>Set Aktif</span>
                <span className="text-[#c084fc] font-medium truncate">
                  {setBonuses.activeSets.map((s) => s.set.name).join(', ')}
                </span>
              </div>
            )}
          </div>

          <div className="grid grid-cols-2 gap-1.5 pt-2 border-t border-white/[0.06] text-[11px]">
            {SKILLS.map((s) => (
              <div key={s.id} className="flex justify-between bg-[#0f0f14] rounded-lg px-2 py-1">
                <span className="text-[#9e9a91]">{s.name}</span>
                <span className="font-mono text-[#f59e0b]">Lv {getSkillLevel(player, s.id)}</span>
              </div>
            ))}
          </div>
        </div>
      </div>

      {/* Quick Diary Feed */}
      <div className="rounded-2xl bg-[#1a1a24] border border-white/[0.07] p-4 space-y-3">
        <h3 className="text-sm font-semibold text-[#f3f1ec]">Catatan Terbaru</h3>
        <ul className="space-y-2.5">
          {recentLogs.map((log) => (
            <li key={log.id} className="text-xs leading-relaxed border-b border-white/[0.05] pb-2 last:border-b-0 last:pb-0">
              <div className="text-[11px] font-medium tabular-nums mb-0.5" style={{ color: log.world === 'FANTASY' ? '#a78bfa' : '#f59e0b' }}>
                {log.world === 'FANTASY' ? 'Fantasi' : 'Dunia Nyata'} · Hari {log.day}
              </div>
              <p className="text-[#cbc6bc]">{log.text}</p>
            </li>
          ))}
        </ul>
      </div>

      {onVersionTap && (
        <button
          type="button"
          onClick={onVersionTap}
          className="min-h-[48px] text-center text-[11px] font-mono text-[#7c7870] hover:text-[#a8a49c] px-3 rounded-xl select-none"
        >
          Dua Dunia v6.0.0 · Skala Level 1–1000
        </button>
      )}
    </aside>
  );
}
