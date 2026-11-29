import { AlertCircle, Crown, Heart, Shield, Sparkles, Sword, Swords } from 'lucide-react';
import { GameConfig, QUESTS } from '../game/config';
import {
  calculateWinChance,
  getAvailableBossTier,
  getEquippedArmor,
  getEquippedWeapon,
  getHeroPower,
  getMaxHp,
  getQuestTargetDifficulty,
  getXpToNextLevel,
} from '../game/engine';
import type { GameSaveData } from '../game/types';

interface FantasyViewProps {
  save: GameSaveData;
  onRunQuest: (questId: string) => void;
  onGoToRest: () => void;
  onQuickHeal: () => void;
}

export function FantasyView({ save, onRunQuest, onGoToRest, onQuickHeal }: FantasyViewProps) {
  const { player, inventory, lastBattleReport } = save;
  const maxHp = getMaxHp(player.heroLevel);
  const xpNeeded = getXpToNextLevel(player.heroLevel);
  const heroPower = getHeroPower(player);
  const weapon = getEquippedWeapon(player);
  const armor = getEquippedArmor(player);
  const bossTier = getAvailableBossTier(player);
  const healingCount = inventory.find((e) => e.itemId === 'pot_healing')?.quantity ?? 0;

  const isInjured = player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST;
  const hpPct = Math.max(0, Math.min(100, Math.round((player.hp / maxHp) * 100)));
  const xpPct = Math.max(0, Math.min(100, Math.round((player.xp / xpNeeded) * 100)));

  return (
    <div className="space-y-6">
      {/* Hero Header Card */}
      <section className="rounded-2xl bg-[#1a1a24] border border-[#8b5cf6]/25 p-4 sm:p-5 space-y-4">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1">
            <p className="text-[11px] font-medium text-[#8b5cf6] tracking-wide">
              Dunia Pedang &amp; Sihir · Level {player.heroLevel}
            </p>
            <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
              Ekspedisi Pahlawan
            </h1>
          </div>

          <div className="flex items-center gap-4 text-sm font-mono tabular-nums text-[#e6e2d8]">
            <span className="flex items-center gap-1.5">
              <Sword className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
              <span>Kekuatan {heroPower}</span>
            </span>
            {player.activePotionAttackBonus > 0 && (
              <span className="text-xs text-[#8b5cf6]">
                (+{Math.round(GameConfig.POTION_WIN_CHANCE_BONUS * 100)}% Peluang Ramuan)
              </span>
            )}
          </div>
        </div>

        {/* HP & XP Bars */}
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-1">
          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-medium tabular-nums">
              <span className="flex items-center gap-1.5 text-[#cbc6bc]">
                <Heart className="w-3.5 h-3.5 text-[#ef4444]" aria-hidden="true" />
                <span>HP Pahlawan</span>
              </span>
              <span className="font-mono text-[#f3f1ec]">
                {player.hp}/{maxHp}
              </span>
            </div>
            <div
              className="h-2 rounded-full bg-[#0f0f14] overflow-hidden"
              role="progressbar"
              aria-label="HP Pahlawan"
              aria-valuenow={player.hp}
              aria-valuemin={0}
              aria-valuemax={maxHp}
            >
              <div
                className="h-full rounded-full transition-[width] duration-200"
                style={{
                  width: `${hpPct}%`,
                  backgroundColor: isInjured ? '#ef4444' : '#8b5cf6',
                }}
              />
            </div>
          </div>

          <div className="space-y-1.5">
            <div className="flex items-center justify-between text-xs font-medium tabular-nums">
              <span className="flex items-center gap-1.5 text-[#cbc6bc]">
                <Sparkles className="w-3.5 h-3.5 text-[#8b5cf6]" aria-hidden="true" />
                <span>Pengalaman (XP)</span>
              </span>
              <span className="font-mono text-[#f3f1ec]">
                {player.xp}/{xpNeeded}
              </span>
            </div>
            <div
              className="h-2 rounded-full bg-[#0f0f14] overflow-hidden"
              role="progressbar"
              aria-label="XP Pahlawan"
              aria-valuenow={player.xp}
              aria-valuemin={0}
              aria-valuemax={xpNeeded}
            >
              <div
                className="h-full rounded-full bg-[#8b5cf6]/80 transition-[width] duration-200"
                style={{ width: `${xpPct}%` }}
              />
            </div>
          </div>
        </div>

        {/* Equipped summary */}
        <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-xs text-[#a8a49c] pt-1 border-t border-white/[0.06] tabular-nums">
          <span>
            Serangan Dasar: <strong className="text-[#f3f1ec]">{player.attack}</strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Pertahanan Dasar: <strong className="text-[#f3f1ec]">{player.defense}</strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Senjata:{' '}
            <strong className="text-[#f3f1ec]">
              {weapon ? `${weapon.name} (+${weapon.power})` : 'Belum ada'}
            </strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Zirah:{' '}
            <strong className="text-[#f3f1ec]">
              {armor ? `${armor.name} (+${armor.power})` : 'Belum ada'}
            </strong>
          </span>
        </div>
      </section>

      {/* Rest Warning Banner when injured / defeated */}
      {isInjured && (
        <section
          role="alert"
          className="rounded-2xl bg-[#ef4444]/12 border border-[#ef4444]/35 p-4 flex flex-col sm:flex-row sm:items-center justify-between gap-3"
        >
          <div className="flex items-start gap-3">
            <AlertCircle className="w-5 h-5 text-[#ef4444] shrink-0 mt-0.5" aria-hidden="true" />
            <div className="space-y-0.5">
              <h2 className="text-sm font-semibold text-[#f3f1ec]">
                Pahlawan Terluka &amp; Harus Istirahat
              </h2>
              <p className="text-sm text-[#e6e2d8]">
                Setelah kekalahan atau HP kritis, pahlawan wajib beristirahat di Dunia Nyata atau meminum Ramuan Penyembuh sebelum misi berikutnya.
              </p>
            </div>
          </div>

          <div className="flex items-center gap-2 shrink-0">
            {healingCount > 0 && (
              <button
                type="button"
                onClick={onQuickHeal}
                className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] text-white text-sm font-semibold whitespace-nowrap"
              >
                Minum Ramuan ({healingCount})
              </button>
            )}
            <button
              type="button"
              onClick={onGoToRest}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#1a1a24] hover:bg-[#242433] border border-white/10 text-[#f3f1ec] text-sm font-semibold whitespace-nowrap"
            >
              Ke Dunia Nyata
            </button>
          </div>
        </section>
      )}

      {/* Latest Battle Report */}
      {lastBattleReport && (
        <section
          aria-live="polite"
          className={`rounded-2xl p-4 sm:p-5 border space-y-2.5 ${
            lastBattleReport.won
              ? 'bg-[#1a1a24] border-[#8b5cf6]/35'
              : 'bg-[#1a1a24] border-[#ef4444]/35'
          }`}
        >
          <div className="flex items-center justify-between gap-2">
            <h2 className="text-base font-semibold text-[#f3f1ec]">
              Laporan Pertempuran: {lastBattleReport.questName}
            </h2>
            <span
              className={`text-xs font-semibold ${
                lastBattleReport.won ? 'text-[#a78bfa]' : 'text-[#ef4444]'
              }`}
            >
              {lastBattleReport.won ? 'MENANG' : 'KALAH'}
            </span>
          </div>

          <div className="grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
            <div className="rounded-xl bg-[#0f0f14] p-2.5">
              <div className="text-[#8e8a82]">Kerusakan</div>
              <div className="text-sm font-semibold text-[#ef4444]">-{lastBattleReport.damageTaken} HP</div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-2.5">
              <div className="text-[#8e8a82]">XP Didapat</div>
              <div className="text-sm font-semibold text-[#a78bfa]">+{lastBattleReport.xpGained} XP</div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-2.5">
              <div className="text-[#8e8a82]">Jarahan</div>
              <div className="text-sm font-semibold text-[#f59e0b] truncate">
                {lastBattleReport.lootDropped ? lastBattleReport.lootDropped.name : 'Tidak ada'}
              </div>
            </div>
            <div className="rounded-xl bg-[#0f0f14] p-2.5">
              <div className="text-[#8e8a82]">Peluang Menang</div>
              <div className="text-sm font-semibold text-[#f3f1ec]">{lastBattleReport.winChancePercent}%</div>
            </div>
          </div>

          {lastBattleReport.leveledUp && (
            <p className="text-sm font-semibold text-[#a78bfa]">
              Naik Level! Pahlawan kini Level {lastBattleReport.newLevel} dan seluruh HP pulih penuh.
            </p>
          )}

          {lastBattleReport.fantasyEventText && (
            <p className="text-sm text-[#d8d3c9] pt-1 border-t border-white/[0.06]">
              {lastBattleReport.fantasyEventText}
            </p>
          )}
        </section>
      )}

      {/* Quest List */}
      <section className="space-y-3">
        <div className="flex items-center justify-between">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Swords className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
            <span>Pilih Misi Otomatis</span>
          </h2>
          <span className="text-xs text-[#9e9a91] tabular-nums">
            Bos terbuka tiap 5 level
          </span>
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {QUESTS.map((quest) => {
            const isBoss = quest.difficulty === 'BOSS';
            const bossUnlocked = !isBoss || bossTier > 0;
            const targetDiff = getQuestTargetDifficulty(quest, player);
            const hasPotionBonus = player.activePotionAttackBonus > 0;
            const winChance = Math.round(calculateWinChance(heroPower, targetDiff, hasPotionBonus) * 100);
            const hasEnergy = player.energy >= quest.energyCost;
            const canLaunch = bossUnlocked && hasEnergy && !isInjured;

            return (
              <div
                key={quest.id}
                className={`rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-4 ${
                  isBoss && bossUnlocked ? 'border-[#8b5cf6]/50' : 'border-white/[0.07]'
                }`}
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
                      {isBoss && <Crown className="w-4 h-4 text-[#f59e0b]" aria-hidden="true" />}
                      <span>
                        {isBoss && bossTier > 0 ? `${quest.name} (Tier ${bossTier})` : quest.name}
                      </span>
                    </h3>
                    <span className="text-xs font-mono tabular-nums text-[#a78bfa] shrink-0">
                      Peluang {winChance}%
                    </span>
                  </div>

                  <p className="text-sm text-[#a8a49c]">{quest.subtitle}</p>

                  <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                    -{quest.energyCost} Energi · Kesulitan {targetDiff} · +{quest.xpReward * (isBoss ? Math.max(1, bossTier) : 1)} XP
                  </p>
                </div>

                <button
                  type="button"
                  disabled={!canLaunch}
                  onClick={() => onRunQuest(quest.id)}
                  className="press-scale min-h-[48px] w-full px-4 py-2.5 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-sm font-semibold flex items-center justify-center gap-2 whitespace-nowrap"
                >
                  <Shield className="w-4 h-4" aria-hidden="true" />
                  <span>
                    {!bossUnlocked
                      ? `Buka di Level ${Math.max(5, (player.lastBossClearedTier + 1) * 5)}`
                      : isInjured
                        ? 'Butuh Istirahat'
                        : !hasEnergy
                          ? 'Energi Kurang'
                          : 'Mulai Misi'}
                  </span>
                </button>
              </div>
            );
          })}
        </div>
      </section>
    </div>
  );
}
