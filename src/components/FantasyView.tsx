import { useEffect, useState } from 'react';
import {
  AlertCircle,
  Award,
  Crown,
  Heart,
  Info,
  Lock,
  RotateCw,
  Shield,
  Sparkles,
  Sword,
  Swords,
  X,
} from 'lucide-react';
import { GameConfig, ITEM_MAP, QUESTS, QUEST_MAP } from '../game/config';
import {
  calculateWinChance,
  getAccessoryLuckBonus,
  getEquippedAccessory,
  getEquippedArmor,
  getEquippedWeapon,
  getHeroPower,
  getPlayerMaxHp,
  getQuestSuggestedMinPower,
  getQuestTargetDifficulty,
  getXpToNextLevel,
} from '../game/engine';
import type { GameSaveData, QuestDifficulty } from '../game/types';

interface FantasyViewProps {
  save: GameSaveData;
  onRunQuest: (questId: string) => void;
  onGoToRest: () => void;
  onQuickHeal: () => void;
}

type TierFilter = 'ALL' | QuestDifficulty;

const TIER_LABELS: Record<QuestDifficulty, string> = {
  EASY: 'Mudah',
  NORMAL: 'Normal',
  HARD: 'Sulit',
  ELITE: 'Elit',
  BOSS: 'Bos',
};

export function FantasyView({ save, onRunQuest, onGoToRest, onQuickHeal }: FantasyViewProps) {
  const [infoQuestId, setInfoQuestId] = useState<string | null>(null);
  const [tierFilter, setTierFilter] = useState<TierFilter>('ALL');

  const { player, inventory, lastBattleReport } = save;
  const maxHp = getPlayerMaxHp(player);
  const xpNeeded = getXpToNextLevel(player.heroLevel);
  const heroPower = getHeroPower(player);
  const weapon = getEquippedWeapon(player);
  const armor = getEquippedArmor(player);
  const accessory = getEquippedAccessory(player);
  const accLuckPct = getAccessoryLuckBonus(player);
  const healingCount = inventory.find((e) => e.itemId === 'pot_healing')?.quantity ?? 0;

  const isInjured = player.mustRest || player.hp < GameConfig.MIN_HP_TO_QUEST;
  const hpPct = Math.max(0, Math.min(100, Math.round((player.hp / maxHp) * 100)));
  const xpPct = Math.max(0, Math.min(100, Math.round((player.xp / xpNeeded) * 100)));

  const lastQuest = player.lastCompletedQuestId ? QUEST_MAP[player.lastCompletedQuestId] ?? null : null;
  const canRepeatLast =
    Boolean(lastQuest) &&
    player.heroLevel >= (lastQuest?.unlockLevel ?? 1) &&
    player.energy >= (lastQuest?.energyCost ?? 0) &&
    !isInjured;

  const visibleQuests = QUESTS.filter((q) => tierFilter === 'ALL' || q.difficulty === tierFilter);

  useEffect(() => {
    if (!infoQuestId) return;
    const onKey = (e: KeyboardEvent) => {
      if (e.key === 'Escape') setInfoQuestId(null);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [infoQuestId]);

  return (
    <div className="space-y-6">
      {/* Hero Header Card */}
      <section
        className={`rounded-2xl bg-[#1a1a24] border p-4 sm:p-5 space-y-4 ${
          player.streakCosmeticUnlocked ? 'border-[#f59e0b]/45' : 'border-[#8b5cf6]/25'
        }`}
      >
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1">
            <p className="text-[11px] font-medium text-[#8b5cf6] tracking-wide flex flex-wrap items-center gap-2">
              <span>Dunia Pedang &amp; Sihir · Level {player.heroLevel}</span>
              {player.streakCosmeticUnlocked && (
                <span className="inline-flex items-center gap-1 text-[#f59e0b]">
                  <Award className="w-3.5 h-3.5" aria-hidden="true" />
                  <span>{GameConfig.STREAK_COSMETIC_TITLE}</span>
                </span>
              )}
            </p>
            <h1 className="font-['Fraunces',Georgia,serif] text-xl sm:text-2xl font-semibold text-[#f3f1ec]">
              Ekspedisi Pahlawan
            </h1>
          </div>

          <div className="flex flex-wrap items-center gap-3 text-sm font-mono tabular-nums text-[#e6e2d8]">
            <span className="flex items-center gap-1.5">
              <Sword className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
              <span>Kekuatan {heroPower}</span>
            </span>
            {player.activePotionAttackBonus > 0 && (
              <span className="text-xs text-[#a78bfa]">
                (+{Math.round(GameConfig.POTION_WIN_CHANCE_BONUS * 100)}% Fokus)
              </span>
            )}
            {player.shieldScrollActive && (
              <span className="text-xs text-[#f59e0b]">(Perisai Aktif)</span>
            )}
            {player.treasureScrollActive && (
              <span className="text-xs text-[#f59e0b]">(+50% Jarahan)</span>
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
            Serangan: <strong className="text-[#f3f1ec]">{player.attack + (weapon?.power ?? 0)}</strong>
          </span>
          <span aria-hidden="true">·</span>
          <span>
            Pertahanan: <strong className="text-[#f3f1ec]">{player.defense + (armor?.power ?? 0)}</strong>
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
          <span aria-hidden="true">·</span>
          <span>
            Aksesori:{' '}
            <strong className="text-[#f3f1ec]">
              {accessory ? accessory.name : 'Belum ada'}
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
          <div className="flex flex-wrap items-center justify-between gap-2">
            <h2 className="text-base font-semibold text-[#f3f1ec]">
              Laporan Pertempuran: {lastBattleReport.questName}
            </h2>
            <span
              className={`text-xs font-semibold ${
                lastBattleReport.won ? 'text-[#a78bfa]' : 'text-[#ef4444]'
              }`}
            >
              {lastBattleReport.won ? 'MENANG' : lastBattleReport.shieldTriggered ? 'TERLINDUNG PERISAI' : 'KALAH'}
            </span>
          </div>

          {lastBattleReport.flavorText && (
            <p className="text-sm text-[#d8d3c9] italic">
              {lastBattleReport.flavorText}
            </p>
          )}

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
                {lastBattleReport.lootSummary || (lastBattleReport.lootDropped ? lastBattleReport.lootDropped.name : 'Tidak ada')}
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
        <div className="flex flex-wrap items-center justify-between gap-2">
          <h2 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2">
            <Swords className="w-4 h-4 text-[#8b5cf6]" aria-hidden="true" />
            <span>Pilih Misi Otomatis ({QUESTS.length})</span>
          </h2>

          {lastQuest && (
            <button
              type="button"
              disabled={!canRepeatLast}
              onClick={() => onRunQuest(lastQuest.id)}
              className="press-scale min-h-[42px] px-3.5 py-2 rounded-xl bg-[#242433] hover:bg-[#8b5cf6] disabled:opacity-45 text-[#f3f1ec] hover:text-white text-xs font-semibold flex items-center gap-1.5 whitespace-nowrap"
            >
              <RotateCw className="w-3.5 h-3.5" aria-hidden="true" />
              <span>Ulangi Misi: {lastQuest.name}</span>
            </button>
          )}
        </div>

        {/* Tier filter */}
        <div className="flex flex-wrap items-center gap-1 p-1 rounded-xl bg-[#1a1a24] border border-white/[0.07] w-fit">
          {(
            [
              { id: 'ALL', label: 'Semua' },
              { id: 'EASY', label: 'Mudah' },
              { id: 'NORMAL', label: 'Normal' },
              { id: 'HARD', label: 'Sulit' },
              { id: 'ELITE', label: 'Elit' },
              { id: 'BOSS', label: 'Bos' },
            ] as Array<{ id: TierFilter; label: string }>
          ).map((t) => (
            <button
              key={t.id}
              type="button"
              onClick={() => setTierFilter(t.id)}
              className={`press-scale min-h-[38px] px-3 py-1.5 rounded-lg text-xs font-semibold transition-colors whitespace-nowrap ${
                tierFilter === t.id
                  ? 'bg-[#8b5cf6] text-white'
                  : 'text-[#a8a49c] hover:text-[#f3f1ec]'
              }`}
            >
              {t.label}
            </button>
          ))}
        </div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {visibleQuests.map((quest) => {
            const isBoss = quest.difficulty === 'BOSS';
            const levelUnlocked = player.heroLevel >= quest.unlockLevel;
            const targetDiff = getQuestTargetDifficulty(quest, player);
            const suggestedMinPower = getQuestSuggestedMinPower(quest, player);
            const hasPotionBonus = player.activePotionAttackBonus > 0;
            const winChance = Math.round(
              calculateWinChance(heroPower, targetDiff, hasPotionBonus, accLuckPct) * 100
            );
            const hasEnergy = player.energy >= quest.energyCost;
            const canLaunch = levelUnlocked && hasEnergy && !isInjured;
            const isInfoOpen = infoQuestId === quest.id;
            const powerDeficit = Math.max(0, suggestedMinPower - heroPower);

            const commonDropNames = quest.lootPool.map((id) => ITEM_MAP[id]?.name ?? id).join(', ');
            const rareDropName = quest.rareDropId ? ITEM_MAP[quest.rareDropId]?.name : null;

            return (
              <div
                key={quest.id}
                className={`relative rounded-2xl bg-[#1a1a24] border p-4 flex flex-col justify-between gap-4 ${
                  isBoss && levelUnlocked ? 'border-[#8b5cf6]/50' : 'border-white/[0.07]'
                }`}
              >
                <div className="space-y-1.5">
                  <div className="flex items-center justify-between gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0">
                      {isBoss ? (
                        <Crown className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                      ) : !levelUnlocked ? (
                        <Lock className="w-4 h-4 text-[#8e8a82] shrink-0" aria-hidden="true" />
                      ) : null}
                      <span className="truncate">{quest.name}</span>
                    </h3>

                    <div className="flex items-center gap-1.5 shrink-0">
                      <span className="text-xs font-mono tabular-nums text-[#a78bfa]">
                        Peluang {winChance}%
                      </span>
                      <button
                        type="button"
                        onClick={() => setInfoQuestId(isInfoOpen ? null : quest.id)}
                        aria-label={`Info kekuatan minimum ${quest.name}`}
                        aria-expanded={isInfoOpen}
                        title="Info kekuatan minimum"
                        className="press-scale w-8 h-8 rounded-lg bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] flex items-center justify-center text-[#cbc6bc] hover:text-[#a78bfa]"
                      >
                        <Info className="w-3.5 h-3.5" aria-hidden="true" />
                      </button>
                    </div>
                  </div>

                  {isInfoOpen && (
                    <div
                      role="region"
                      aria-label={`Saran kekuatan ${quest.name}`}
                      className="rounded-xl bg-[#0f0f14] border border-[#8b5cf6]/45 p-3 space-y-1.5 text-xs"
                    >
                      <div className="flex items-center justify-between gap-2">
                        <span className="font-semibold text-[#a78bfa]">
                          Saran Kekuatan Misi
                        </span>
                        <button
                          type="button"
                          onClick={() => setInfoQuestId(null)}
                          aria-label={`Tutup info ${quest.name}`}
                          className="w-6 h-6 rounded-md hover:bg-white/10 flex items-center justify-center text-[#9e9a91] hover:text-[#f3f1ec]"
                        >
                          <X className="w-3.5 h-3.5" aria-hidden="true" />
                        </button>
                      </div>
                      <p className="text-[#e6e2d8]">
                        Kekuatan minimum disarankan: <strong className="font-mono text-[#f59e0b]">{suggestedMinPower}</strong>{' '}
                        (peluang ≥50%; ideal <strong className="font-mono text-[#a78bfa]">{targetDiff}</strong> untuk 75%).
                      </p>
                      <p className="text-[#9e9a91]">
                        Musuh: {quest.enemies} · Kekuatanmu: <strong className="font-mono text-[#f3f1ec]">{heroPower}</strong>{' '}
                        {powerDeficit > 0 ? `(butuh +${powerDeficit} lagi)` : '(memenuhi syarat)'}
                      </p>
                      <p className="text-[#9e9a91]">
                        Jarahan: {commonDropNames}
                        {rareDropName ? ` · Langka (${Math.round((quest.rareDropChance ?? 0.07) * 100)}%): ${rareDropName}` : ''}
                      </p>
                    </div>
                  )}

                  <p className="text-sm text-[#a8a49c]">{quest.subtitle}</p>

                  <p className="text-xs text-[#cbc6bc] font-mono tabular-nums pt-1">
                    {TIER_LABELS[quest.difficulty]} · Rekomendasi Lv {quest.recommendedLevel} · -{quest.energyCost} Energi · +{quest.xpReward} XP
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
                    {!levelUnlocked
                      ? `Buka di Level ${quest.unlockLevel}`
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
