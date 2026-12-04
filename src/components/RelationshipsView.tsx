import { useMemo, useState } from 'react';
import {
  Briefcase,
  CalendarHeart,
  Gift,
  Heart,
  HeartHandshake,
  Home,
  MessageCircle,
  Sparkles,
  UserMinus,
  X,
} from 'lucide-react';
import {
  DATE_ACTIVITIES,
  RELATIONSHIP_CHARACTERS,
  RELATIONSHIP_CHARACTER_MAP,
  RelationshipConfig,
  formatCompactRupiah,
  getBusinessDef,
  getHomeMaxPartnerSlots,
  getMoodLabel,
  getRelationshipBenefits,
  getRelationshipStage,
  getRelationshipStageLabel,
  resolveItemById,
} from '../game/engine';
import type {
  BusinessId,
  DateActivityId,
  GameSaveData,
  ItemType,
  PartnerMood,
  RelationshipConflictChoice,
} from '../game/types';
import { EmptyStateCard } from './EmptyStateCard';
import { ScreenTitleHeader } from './ScreenTitleHeader';
import { SubTabChipRow } from './SubTabChipRow';

export type RelFilter = 'ALL' | 'REAL' | 'FANTASY' | 'PARTNERS';

interface RelationshipsViewProps {
  save: GameSaveData;
  selectedSubTab?: RelFilter;
  onSelectSubTab?: (sub: RelFilter) => void;
  onChat: (characterId: string) => void;
  onGiveGift: (characterId: string, itemId: string) => void;
  onGoOnDate: (characterId: string, dateId: DateActivityId) => void;
  onHelpQuest: (characterId: string) => void;
  onConfess: (characterId: string) => void;
  onBreakUp: (characterId: string) => void;
  onToggleHomeLiving: (characterId: string) => void;
  onAssignBusiness: (characterId: string, businessId: BusinessId | null) => void;
  onResolveConflict: (choice: RelationshipConflictChoice) => void;
  onClearScene: () => void;
}

const ITEM_TYPE_LABELS: Record<ItemType, string> = {
  weapon: 'Senjata',
  armor: 'Zirah',
  accessory: 'Aksesori',
  potion: 'Ramuan',
  scroll: 'Gulungan',
  food: 'Makanan',
  material: 'Bahan',
  loot: 'Relik/Jarahan',
};

function moodTextColor(mood: PartnerMood): string {
  switch (mood) {
    case 'HAPPY':
      return '#10b981';
    case 'UPSET':
      return '#f43f5e';
    case 'NEUTRAL':
    default:
      return '#94a3b8';
  }
}

export function RelationshipsView({
  save,
  selectedSubTab,
  onSelectSubTab,
  onChat,
  onGiveGift,
  onGoOnDate,
  onHelpQuest,
  onConfess,
  onBreakUp,
  onToggleHomeLiving,
  onAssignBusiness,
  onResolveConflict,
  onClearScene,
}: RelationshipsViewProps) {
  const [internalFilter, setInternalFilter] = useState<RelFilter>('ALL');
  const filter = selectedSubTab ?? internalFilter;
  const setFilter = (next: RelFilter) => {
    setInternalFilter(next);
    onSelectSubTab?.(next);
  };
  const [giftPickerCharId, setGiftPickerCharId] = useState<string | null>(null);
  const [datePickerCharId, setDatePickerCharId] = useState<string | null>(null);
  const [expandedStoryCharId, setExpandedStoryCharId] = useState<string | null>(null);

  const player = save.player;
  const benefits = useMemo(() => getRelationshipBenefits(player), [player]);
  const rels = player.relationships ?? {};
  const todayDates = player.dateDay === player.day ? player.datesTodayCount : 0;
  const maxHomePartnerSlots = getHomeMaxPartnerSlots(player.home?.tier ?? null);

  const giftableItems = useMemo(() => {
    return save.inventory
      .filter((entry) => entry.quantity > 0)
      .map((entry) => ({
        entry,
        item: resolveItemById(entry.itemId),
      }))
      .filter((x): x is { entry: (typeof save.inventory)[number]; item: NonNullable<ReturnType<typeof resolveItemById>> } =>
        Boolean(x.item)
      );
  }, [save.inventory]);

  const filteredChars = useMemo(() => {
    return RELATIONSHIP_CHARACTERS.filter((char) => {
      if (filter === 'REAL') return char.world === 'REAL';
      if (filter === 'FANTASY') return char.world === 'FANTASY';
      if (filter === 'PARTNERS') return Boolean(rels[char.id]?.isPartner);
      return true;
    });
  }, [filter, rels]);

  const conflict = player.pendingRelationshipConflict;
  const scene = player.lastRelationshipScene;

  return (
    <div className="space-y-4">
      <ScreenTitleHeader
        title="Hubungan & Romansa"
        subtitle="Semua karakter dewasa (18+) · Tetap lajang selalu sah"
        accentHex="#fb7185"
        trailingBadge={`${benefits.partnerCount}/${benefits.maxPartners} Pasangan`}
      />

      <SubTabChipRow
        items={[
          { id: 'ALL' as RelFilter, label: `Semua (${RELATIONSHIP_CHARACTERS.length})` },
          { id: 'REAL' as RelFilter, label: 'Dunia Nyata (6)' },
          { id: 'FANTASY' as RelFilter, label: 'Fantasi (6)' },
          {
            id: 'PARTNERS' as RelFilter,
            label: `Pasangan (${benefits.partnerCount})`,
            hasBadge: Boolean(conflict),
          },
        ]}
        selectedId={filter}
        onSelect={setFilter}
        accentHex="#fb7185"
        activeTextHex="#0f0f14"
        ariaLabel="Filter karakter hubungan"
      />

      {/* Summary & Active Benefits Card */}
      <section className="rounded-2xl bg-[#1a1a24] border border-white/[0.08] p-4 space-y-3">
        <div className="flex flex-wrap items-center justify-between gap-2 text-xs">
          <span className="font-semibold text-[#f3f1ec] flex items-center gap-1.5">
            <Heart className="w-4 h-4 text-[#fb7185] shrink-0" aria-hidden="true" />
            <span>
              {benefits.partnerCount === 0
                ? 'Status: Lajang (0/5 Pasangan)'
                : `Pasangan Aktif: ${benefits.partnerCount}/${benefits.maxPartners}`}
            </span>
          </span>
          <span className="text-[#9c968b] font-mono tabular-nums">
            Kencan Hari Ini: {todayDates}/{RelationshipConfig.MAX_DATES_PER_DAY}
          </span>
        </div>

        <div className="border-t border-white/[0.06] pt-3 grid grid-cols-2 sm:grid-cols-3 gap-2 text-xs">
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Pemulihan HP (Tabib)</div>
            <div className="font-semibold text-[#10b981] tabular-nums mt-0.5 line-clamp-2">
              +{benefits.hpRecoveryBonusPct}% (Maks {RelationshipConfig.HEALER_HP_RECOVERY_PCT_CAP}%)
            </div>
          </div>
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Harga Jual (Pedagang)</div>
            <div className="font-semibold text-[#f59e0b] tabular-nums mt-0.5 line-clamp-2">
              +{benefits.sellPriceBonusPct}% (Maks {RelationshipConfig.MERCHANT_SELL_PCT_CAP}%)
            </div>
          </div>
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Pertahanan (Ksatria)</div>
            <div className="font-semibold text-[#60a5fa] tabular-nums mt-0.5 line-clamp-2">
              +{benefits.defenseBonus} DEF
            </div>
          </div>
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Bonus XP (Penyihir)</div>
            <div className="font-semibold text-[#a78bfa] tabular-nums mt-0.5 line-clamp-2">
              +{benefits.xpBonusPct}% (Maks {RelationshipConfig.MAGE_XP_PCT_CAP}%)
            </div>
          </div>
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Buff Masakan (Koki)</div>
            <div className="font-semibold text-[#fbbf24] tabular-nums mt-0.5 line-clamp-2">
              +{benefits.mealWinBonusPct}% Menang · +{benefits.mealHpBuffBonus} Serap
            </div>
          </div>
          <div className="rounded-xl bg-[#12121a] px-3 py-2 border border-white/[0.05]">
            <div className="text-[#8e8a82] truncate">Harmoni &amp; Rumah</div>
            <div className="font-semibold text-[#f472b6] tabular-nums mt-0.5 line-clamp-2">
              {benefits.synergyPairCount} Cocok · {benefits.homeLivingCount} di Rumah
            </div>
          </div>
        </div>
      </section>

      {/* Pending Jealousy / Conflict Event Card */}
      {conflict && (
        <section className="rounded-2xl bg-[#24161e] border border-[#f43f5e]/45 p-4 space-y-3">
          <div>
            <div className="text-xs font-medium text-[#fda4af]">
              {conflict.type === 'JEALOUSY' ? 'Peristiwa Kecemburuan' : 'Ketidakcocokan Kepribadian'} · Hari ke-{conflict.createdDay}
            </div>
            <h2 className="text-base font-semibold text-[#fff1f2] mt-0.5">{conflict.title}</h2>
          </div>
          <p className="text-sm text-[#fecdd3] leading-relaxed">{conflict.description}</p>
          <div className="flex flex-col sm:flex-row flex-wrap gap-2">
            <button
              type="button"
              onClick={() => onResolveConflict('TALK')}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#1a1a24] border border-white/15 text-xs font-medium text-[#f3f1ec] hover:bg-white/10"
            >
              Bicara Baik-Baik (-{RelationshipConfig.CONFLICT_TALK_ENERGY} Energi)
            </button>
            <button
              type="button"
              onClick={() => onResolveConflict('GIFT')}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f43f5e]/20 border border-[#f43f5e]/45 text-xs font-medium text-[#ffe4e6] hover:bg-[#f43f5e]/30"
            >
              Kirim Tanda Perhatian (-{formatCompactRupiah(RelationshipConfig.CONFLICT_GIFT_MONEY)})
            </button>
            <button
              type="button"
              onClick={() => onResolveConflict('APOLOGIZE')}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#1a1a24] border border-white/15 text-xs font-medium text-[#f3f1ec] hover:bg-white/10"
            >
              Minta Maaf Tulus (-{RelationshipConfig.CONFLICT_APOLOGIZE_ENERGY} Energi)
            </button>
          </div>
        </section>
      )}

      {/* Last Wholesome Scene Card */}
      {scene && (
        <section className="rounded-2xl bg-[#1a1a24] border border-[#f472b6]/35 p-4 space-y-2">
          <div className="flex items-start justify-between gap-2">
            <div className="flex items-center gap-2.5 min-w-0 flex-1">
              <span className="text-2xl leading-none shrink-0" aria-hidden="true">
                {scene.avatarEmoji}
              </span>
              <div className="min-w-0">
                <h2 className="text-sm font-semibold text-[#f3f1ec] truncate">{scene.title}</h2>
                <div className="text-[11px] text-[#9c968b]">Hari ke-{scene.day}</div>
              </div>
            </div>
            <button
              type="button"
              onClick={onClearScene}
              aria-label="Tutup kartu adegan"
              className="min-w-[48px] min-h-[48px] flex items-center justify-center rounded-xl text-[#9c968b] hover:text-[#f3f1ec] hover:bg-white/5 shrink-0"
            >
              <X className="w-4 h-4" />
            </button>
          </div>
          <p className="text-sm text-[#e7e5e4] leading-relaxed">{scene.text}</p>
        </section>
      )}

      {/* Empty Partners Notice */}
      {filteredChars.length === 0 ? (
        <EmptyStateCard
          icon={Heart}
          title="Belum Ada Pasangan Aktif"
          message="Tetap melajang adalah pilihan sah. Atau jalin kedekatan hingga tahap Dekat (40+ Afeksi) lalu nyatakan perasaanmu!"
        />
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
          {filteredChars.map((char) => {
            const progress = rels[char.id];
            const affection = progress?.affection ?? 0;
            const isPartner = Boolean(progress?.isPartner);
            const mood = progress?.mood ?? 'NEUTRAL';
            const stage = getRelationshipStage(affection, isPartner);
            const metToday = (progress?.lastMetDay ?? 0) >= player.day;
            const datedToday = (progress?.lastDateDay ?? 0) >= player.day;
            const chapterDone = progress?.chapterUnlocked ?? 0;
            const nextChapter = char.chapters[chapterDone];

            const reqMinAff: Record<string, number> = {
              STRANGER: 0,
              FRIEND: RelationshipConfig.STAGE_FRIEND_MIN,
              CLOSE: RelationshipConfig.STAGE_CLOSE_MIN,
              SWEETHEART: RelationshipConfig.STAGE_SWEETHEART_MIN,
              PARTNER: RelationshipConfig.STAGE_PARTNER_AFFECTION_MIN,
            };
            const nextChapterMinAff = nextChapter ? reqMinAff[nextChapter.requiredStage] ?? 0 : 100;
            const canDoChapter =
              Boolean(nextChapter) &&
              !metToday &&
              (nextChapter.requiredStage === 'PARTNER'
                ? isPartner || affection >= nextChapterMinAff
                : affection >= nextChapterMinAff);

            const nextEventText = isPartner
              ? nextChapter
                ? `Bab ${nextChapter.chapter}/5: ${nextChapter.questTitle}`
                : 'Seluruh 5 bab selesai · Jaga kebahagiaan pasangan'
              : affection >= RelationshipConfig.CONFESSION_MIN_AFFECTION
                ? `Siap Nyatakan Perasaan (${RelationshipConfig.CONFESSION_ACCEPT_AFFECTION}+ untuk peluang diterima)`
                : nextChapter
                  ? `Bab ${nextChapter.chapter}/5: ${nextChapter.questTitle} (Min ${nextChapterMinAff} Afeksi)`
                  : 'Tingkatkan Afeksi dengan obrolan, hadiah & kencan';

            const giftOpen = giftPickerCharId === char.id;
            const dateOpen = datePickerCharId === char.id;
            const storyOpen = expandedStoryCharId === char.id;

            return (
              <article
                key={char.id}
                className="rounded-2xl bg-[#1a1a24] border border-white/[0.08] p-4 flex flex-col justify-between gap-3"
              >
                <div className="space-y-2.5">
                  {/* Identity Header */}
                  <div className="flex flex-wrap items-start justify-between gap-2">
                    <div className="flex items-center gap-3 min-w-0 flex-1">
                      <div
                        className="w-12 h-12 rounded-xl bg-[#12121a] border border-white/[0.08] flex items-center justify-center text-2xl shrink-0"
                        aria-hidden="true"
                      >
                        {char.avatarEmoji}
                      </div>
                      <div className="min-w-0 flex-1">
                        <h3 className="text-base font-semibold text-[#f3f1ec] truncate">{char.name}</h3>
                        <div className="text-xs text-[#9c968b] truncate">
                          {char.age} thn · {char.gender} · {char.world === 'REAL' ? 'Dunia Nyata' : 'Fantasi'}
                        </div>
                        <div className="text-xs font-medium text-[#d6d3d1] truncate">{char.occupation}</div>
                      </div>
                    </div>

                    <div className="text-right shrink-0 text-xs">
                      <div
                        className="font-semibold"
                        style={{
                          color: isPartner
                            ? '#fb7185'
                            : stage === 'CLOSE' || stage === 'SWEETHEART'
                              ? '#f59e0b'
                              : '#cbd5e1',
                        }}
                      >
                        {getRelationshipStageLabel(stage)}
                      </div>
                      <div className="font-medium mt-0.5" style={{ color: moodTextColor(mood) }}>
                        Hati: {getMoodLabel(mood)}
                      </div>
                    </div>
                  </div>

                  {/* Affection Progress Bar */}
                  <div>
                    <div className="flex justify-between text-xs mb-1">
                      <span className="text-[#9c968b]">Afeksi</span>
                      <span className="font-medium text-[#f3f1ec] tabular-nums">
                        {affection}/100 · Bab {chapterDone}/5
                      </span>
                    </div>
                    <div className="h-2 rounded-full bg-[#12121a] overflow-hidden border border-white/[0.06]">
                      <div
                        className="h-full transition-all duration-300"
                        style={{
                          width: `${Math.min(100, affection)}%`,
                          backgroundColor: isPartner ? '#fb7185' : char.world === 'FANTASY' ? '#8b5cf6' : '#f59e0b',
                        }}
                      />
                    </div>
                  </div>

                  {/* Personality, Likes/Dislikes, Benefit & Next Event */}
                  <p className="text-xs text-[#d6d3d1] leading-relaxed">{char.personality}</p>
                  <div className="text-[11px] text-[#9c968b] space-y-1 border-t border-white/[0.06] pt-2">
                    <div>
                      <span className="text-[#cbd5e1]">Peran ({char.role}):</span> {char.roleBenefitLabel}
                    </div>
                    <div>
                      <span className="text-[#10b981]">Suka:</span>{' '}
                      {char.likedGiftTypes.map((t) => ITEM_TYPE_LABELS[t]).join(', ')} ·{' '}
                      <span className="text-[#f43f5e]">Kurang suka:</span>{' '}
                      {char.dislikedGiftTypes.map((t) => ITEM_TYPE_LABELS[t]).join(', ')}
                    </div>
                    <div>
                      <span className="text-[#fbbf24]">Berikutnya:</span> {nextEventText}
                    </div>
                    {char.synergizesWith.length > 0 && (
                      <div>
                        <span className="text-[#cbd5e1]">Cocok dengan:</span>{' '}
                        {char.synergizesWith
                          .map((id) => RELATIONSHIP_CHARACTER_MAP[id]?.name ?? id)
                          .join(', ')}
                      </div>
                    )}
                  </div>
                </div>

                {/* Action Controls: 1-col < 380px, 2-col >= 380px */}
                <div className="space-y-2 pt-1">
                  <div className="grid grid-cols-1 min-[380px]:grid-cols-2 gap-2">
                    <button
                      type="button"
                      disabled={metToday}
                      onClick={() => onChat(char.id)}
                      className={`press-scale min-h-[48px] px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 border ${
                        metToday
                          ? 'bg-[#12121a] border-white/[0.05] text-[#6b7280] cursor-not-allowed'
                          : 'bg-[#12121a] border-white/15 text-[#f3f1ec] hover:bg-white/10'
                      }`}
                    >
                      <MessageCircle className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                      <span className="truncate">{metToday ? 'Sudah Bertemu' : `Ngobrol (-${RelationshipConfig.CHAT_ENERGY_COST}E)`}</span>
                    </button>

                    <button
                      type="button"
                      disabled={metToday}
                      onClick={() => {
                        setDatePickerCharId(null);
                        setGiftPickerCharId(giftOpen ? null : char.id);
                      }}
                      className={`press-scale min-h-[48px] px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 border ${
                        metToday
                          ? 'bg-[#12121a] border-white/[0.05] text-[#6b7280] cursor-not-allowed'
                          : giftOpen
                            ? 'bg-[#f59e0b]/20 border-[#f59e0b]/50 text-[#fef3c7]'
                            : 'bg-[#12121a] border-white/15 text-[#f3f1ec] hover:bg-white/10'
                      }`}
                    >
                      <Gift className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                      <span className="truncate">Hadiah (-{RelationshipConfig.GIFT_ENERGY_COST}E)</span>
                    </button>

                    <button
                      type="button"
                      disabled={datedToday || todayDates >= RelationshipConfig.MAX_DATES_PER_DAY}
                      onClick={() => {
                        setGiftPickerCharId(null);
                        setDatePickerCharId(dateOpen ? null : char.id);
                      }}
                      className={`press-scale min-h-[48px] px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 border ${
                        datedToday || todayDates >= RelationshipConfig.MAX_DATES_PER_DAY
                          ? 'bg-[#12121a] border-white/[0.05] text-[#6b7280] cursor-not-allowed'
                          : dateOpen
                            ? 'bg-[#fb7185]/20 border-[#fb7185]/50 text-[#ffe4e6]'
                            : 'bg-[#12121a] border-white/15 text-[#f3f1ec] hover:bg-white/10'
                      }`}
                    >
                      <CalendarHeart className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                      <span className="truncate">{datedToday ? 'Sudah Kencan' : 'Ajak Kencan'}</span>
                    </button>

                    {nextChapter ? (
                      <button
                        type="button"
                        disabled={!canDoChapter}
                        onClick={() => onHelpQuest(char.id)}
                        className={`press-scale min-h-[48px] px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 border ${
                          !canDoChapter
                            ? 'bg-[#12121a] border-white/[0.05] text-[#6b7280] cursor-not-allowed'
                            : 'bg-[#8b5cf6]/20 border-[#8b5cf6]/45 text-[#ede9fe] hover:bg-[#8b5cf6]/30'
                        }`}
                      >
                        <Sparkles className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                        <span className="truncate">
                          Misi Bab {nextChapter.chapter} (-{nextChapter.questEnergyCost}E)
                        </span>
                      </button>
                    ) : (
                      <button
                        type="button"
                        onClick={() => setExpandedStoryCharId(storyOpen ? null : char.id)}
                        className="press-scale min-h-[48px] px-3 py-2 rounded-xl text-xs font-medium flex items-center justify-center gap-1.5 border bg-[#12121a] border-white/15 text-[#cbd5e1]"
                      >
                        <span className="truncate">{storyOpen ? 'Tutup Kisah' : 'Lihat 5 Bab Kisah'}</span>
                      </button>
                    )}
                  </div>

                  {/* Confession or Partner Controls */}
                  {!isPartner && affection >= RelationshipConfig.CONFESSION_MIN_AFFECTION && (
                    <button
                      type="button"
                      onClick={() => onConfess(char.id)}
                      className="press-scale w-full min-h-[48px] px-3 py-2 rounded-xl text-xs font-semibold flex items-center justify-center gap-1.5 bg-[#fb7185]/20 border border-[#fb7185]/55 text-[#ffe4e6] hover:bg-[#fb7185]/30"
                    >
                      <HeartHandshake className="w-4 h-4 shrink-0" aria-hidden="true" />
                      <span>Nyatakan Perasaan (Jadi Pasangan)</span>
                    </button>
                  )}

                  {isPartner && (
                    <div className="rounded-xl bg-[#12121a] border border-white/[0.06] p-3 space-y-2 text-xs">
                      <div className="flex flex-col sm:flex-row flex-wrap items-stretch sm:items-center justify-between gap-2">
                        <button
                          type="button"
                          onClick={() => onToggleHomeLiving(char.id)}
                          disabled={!player.home?.tier || player.home.upkeepUnpaid}
                          className={`press-scale min-h-[48px] px-3 py-2 rounded-xl border flex items-center justify-center gap-1.5 ${
                            !player.home?.tier || player.home.upkeepUnpaid
                              ? 'border-white/[0.05] text-[#6b7280] cursor-not-allowed'
                              : progress?.livesInHome
                                ? 'bg-[#10b981]/15 border-[#10b981]/45 text-[#d1fae5]'
                                : 'border-white/15 text-[#e7e5e4] hover:bg-white/10'
                          }`}
                        >
                          <Home className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                          <span className="truncate">
                            {!player.home?.tier
                              ? 'Belum Ada Rumah'
                              : progress?.livesInHome
                                ? `Di Rumah (${benefits.homeLivingCount}/${maxHomePartnerSlots})`
                                : `Ajak Tinggal (${benefits.homeLivingCount}/${maxHomePartnerSlots})`}
                          </span>
                        </button>

                        <button
                          type="button"
                          onClick={() => onBreakUp(char.id)}
                          className="press-scale min-h-[48px] px-3 py-2 rounded-xl border border-white/10 text-[#fda4af] hover:bg-[#f43f5e]/15 flex items-center justify-center gap-1"
                        >
                          <UserMinus className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                          <span>Akhiri Komitmen</span>
                        </button>
                      </div>

                      {(player.businesses?.length ?? 0) > 0 && (
                        <div className="flex flex-wrap items-center gap-2">
                          <Briefcase className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
                          <label htmlFor={`biz-${char.id}`} className="text-[#9c968b] shrink-0">
                            Bantu Usaha:
                          </label>
                          <select
                            id={`biz-${char.id}`}
                            value={progress?.assignedBusinessId ?? ''}
                            onChange={(e) =>
                              onAssignBusiness(
                                char.id,
                                e.target.value ? (e.target.value as BusinessId) : null
                              )
                            }
                            className="flex-1 min-w-[140px] min-h-[48px] rounded-xl bg-[#1a1a24] border border-white/15 px-3 text-xs text-[#f3f1ec]"
                          >
                            <option value="">Tidak ditugaskan</option>
                            {player.businesses.map((biz) => {
                              const def = getBusinessDef(biz.id);
                              return (
                                <option key={biz.id} value={biz.id}>
                                  {biz.customName || def?.name || biz.id} (+{RelationshipConfig.BUSINESS_HELPER_INCOME_PCT}%)
                                </option>
                              );
                            })}
                          </select>
                        </div>
                      )}
                    </div>
                  )}

                  {/* Gift Picker Drawer */}
                  {giftOpen && (
                    <div className="rounded-xl bg-[#12121a] border border-[#f59e0b]/35 p-3 space-y-2">
                      <div className="flex items-center justify-between text-xs">
                        <span className="font-medium text-[#fef3c7]">Pilih Hadiah dari Tas:</span>
                        <button
                          type="button"
                          onClick={() => setGiftPickerCharId(null)}
                          className="min-h-[48px] px-3 text-[#9c968b] hover:text-[#f3f1ec]"
                        >
                          Tutup
                        </button>
                      </div>
                      {giftableItems.length === 0 ? (
                        <p className="text-xs text-[#9c968b]">Inventori kosong. Beli makanan, ramuan, atau kumpulkan bahan.</p>
                      ) : (
                        <div className="max-h-48 overflow-y-auto space-y-1.5">
                          {giftableItems.map(({ entry, item }) => {
                            const liked = char.likedGiftTypes.includes(item.type);
                            const disliked = char.dislikedGiftTypes.includes(item.type);
                            return (
                              <button
                                key={item.id}
                                type="button"
                                onClick={() => {
                                  onGiveGift(char.id, item.id);
                                  setGiftPickerCharId(null);
                                }}
                                className="w-full min-h-[48px] px-3 py-2 rounded-xl bg-[#1a1a24] hover:bg-white/10 border border-white/[0.07] flex items-center justify-between text-xs text-left gap-2"
                              >
                                <span className="truncate text-[#f3f1ec]">
                                  {item.name} ×{entry.quantity}
                                </span>
                                <span
                                  className="shrink-0 text-[11px]"
                                  style={{ color: liked ? '#10b981' : disliked ? '#f43f5e' : '#9c968b' }}
                                >
                                  {liked ? 'Favorit' : disliked ? 'Kurang suka' : ITEM_TYPE_LABELS[item.type]}
                                </span>
                              </button>
                            );
                          })}
                        </div>
                      )}
                    </div>
                  )}

                  {/* Date Activity Picker Drawer */}
                  {dateOpen && (
                    <div className="rounded-xl bg-[#12121a] border border-[#fb7185]/35 p-3 space-y-2">
                      <div className="flex items-center justify-between text-xs">
                        <span className="font-medium text-[#ffe4e6]">Pilih Aktivitas Kencan:</span>
                        <button
                          type="button"
                          onClick={() => setDatePickerCharId(null)}
                          className="min-h-[48px] px-3 text-[#9c968b] hover:text-[#f3f1ec]"
                        >
                          Tutup
                        </button>
                      </div>
                      <div className="space-y-1.5">
                        {DATE_ACTIVITIES.map((act) => {
                          const liked = char.likedDateIds.includes(act.id);
                          return (
                            <button
                              key={act.id}
                              type="button"
                              onClick={() => {
                                onGoOnDate(char.id, act.id);
                                setDatePickerCharId(null);
                              }}
                              className="w-full min-h-[48px] px-3 py-2 rounded-xl bg-[#1a1a24] hover:bg-white/10 border border-white/[0.07] flex items-center justify-between text-xs text-left gap-2"
                            >
                              <div className="min-w-0 flex-1">
                                <div className="font-medium text-[#f3f1ec] truncate">
                                  {act.icon} {act.name}{' '}
                                  {liked && <span className="text-[#10b981]">· Disukai</span>}
                                </div>
                                <div className="text-[11px] text-[#9c968b] truncate">{act.subtitle}</div>
                              </div>
                              <div className="shrink-0 text-right tabular-nums text-[11px] text-[#f59e0b]">
                                <div>{formatCompactRupiah(act.moneyCost)}</div>
                                <div className="text-[#9c968b]">-{act.energyCost}E</div>
                              </div>
                            </button>
                          );
                        })}
                      </div>
                    </div>
                  )}

                  {/* Story Chapters Toggle */}
                  {(storyOpen || chapterDone > 0) && (
                    <div>
                      {nextChapter && (
                        <button
                          type="button"
                          onClick={() => setExpandedStoryCharId(storyOpen ? null : char.id)}
                          className="min-h-[48px] px-2 text-xs font-medium text-[#a78bfa] hover:underline flex items-center"
                        >
                          {storyOpen ? 'Sembunyikan catatan bab' : `Baca catatan kisah (${chapterDone}/5 Bab terbuka)`}
                        </button>
                      )}
                      {storyOpen && (
                        <div className="mt-1 space-y-1.5 rounded-xl bg-[#12121a] border border-white/[0.06] p-3 text-xs">
                          <div className="text-[#9c968b]">
                            <strong className="text-[#e7e5e4]">Tujuan Pribadi:</strong> {char.personalGoal}
                          </div>
                          {char.chapters.map((ch) => {
                            const unlocked = ch.chapter <= chapterDone;
                            return (
                              <div key={ch.chapter} className="border-t border-white/[0.05] pt-1.5">
                                <div className="font-medium text-[#f3f1ec]">
                                  Bab {ch.chapter}: {ch.title}{' '}
                                  <span className="text-[11px] text-[#9c968b]">
                                    {unlocked ? '· Selesai' : `· Butuh ${getRelationshipStageLabel(ch.requiredStage)}`}
                                  </span>
                                </div>
                                {unlocked && <p className="text-[#cbd5e1] mt-0.5">{ch.storyText}</p>}
                              </div>
                            );
                          })}
                        </div>
                      )}
                    </div>
                  )}
                </div>
              </article>
            );
          })}
        </div>
      )}
    </div>
  );
}
