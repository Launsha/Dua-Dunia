import { useState } from 'react';
import { Briefcase, Building2, Check, Coins, Crown, Pencil, TrendingUp, UserCheck } from 'lucide-react';
import { BUSINESS_CATALOG, GameConfig } from '../game/config';
import {
  formatCompactRupiah,
  getBusinessDailyFinance,
  getBusinessFranchiseCost,
  getBusinessUpgradeCost,
  ScaleConfig,
} from '../game/engine';
import type { BusinessId, GameSaveData } from '../game/types';

interface FantasyBusinessSectionProps {
  save: GameSaveData;
  onBuildBusiness: (businessId: BusinessId) => void;
  onUpgradeBusiness: (businessId: BusinessId) => void;
  onHireManager: (businessId: BusinessId) => void;
  onCustomizeBusiness: (businessId: BusinessId, updates: { customName?: string; specialtyId?: string }) => void;
  onUpgradeBusinessFranchise: () => void;
}

export function FantasyBusinessSection({
  save,
  onBuildBusiness,
  onUpgradeBusiness,
  onHireManager,
  onCustomizeBusiness,
  onUpgradeBusinessFranchise,
}: FantasyBusinessSectionProps) {
  const { player } = save;
  const owned = player.businesses ?? [];
  const franchiseLv = player.businessFranchiseLevel ?? 0;
  const franchiseCost = getBusinessFranchiseCost(franchiseLv);
  const canUpgradeFranchise = owned.length > 0 && franchiseLv < 10 && player.money >= franchiseCost;

  const [editingBizId, setEditingBizId] = useState<BusinessId | null>(null);
  const [nameDraft, setNameDraft] = useState('');

  const rawNetDaily = owned.reduce((sum, b) => sum + getBusinessDailyFinance(b, franchiseLv).net, 0);
  const totalNetDaily = Math.min(ScaleConfig.DAILY_PASSIVE_INCOME_CAP, rawNetDaily);

  return (
    <div className="space-y-5">
      {/* Header Summary */}
      <section className="rounded-2xl bg-[#1a1a24] border border-[#f59e0b]/30 p-4 sm:p-5 space-y-3">
        <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3">
          <div className="space-y-1 min-w-0 flex-1">
            <p className="text-[11px] font-semibold text-[#f59e0b] tracking-wide">
              Ekonomi Desa Fantasi · Maksimal {GameConfig.MAX_BUSINESSES} Usaha · Batas {formatCompactRupiah(ScaleConfig.DAILY_PASSIVE_INCOME_CAP)}/hari
            </p>
            <h2 className="font-['Fraunces',Georgia,serif] text-xl font-semibold text-[#f3f1ec] flex items-center gap-2">
              <Building2 className="w-5 h-5 text-[#f59e0b] shrink-0" aria-hidden="true" />
              <span>Usaha &amp; Pendapatan Pasif</span>
            </h2>
            <p className="text-sm text-[#a8a49c]">
              Bangun usaha di desa untuk pendapatan pasif tiap pergantian hari serta diskon tempa, ramuan, atau jual jarahan.
            </p>
          </div>

          <div className="rounded-xl bg-[#0f0f14] border border-white/[0.06] px-4 py-2.5 sm:text-right shrink-0">
            <div className="text-[11px] text-[#8e8a82]">Estimasi Bersih/Hari</div>
            <div className="text-base font-mono font-semibold text-[#f59e0b] tabular-nums">
              +{formatCompactRupiah(totalNetDaily)}
            </div>
            <div className="text-[11px] font-mono text-[#a8a49c]">
              {owned.length}/{GameConfig.MAX_BUSINESSES} Usaha Aktif
            </div>
          </div>
        </div>

        {/* Franchise Expansion Card */}
        {owned.length > 0 && (
          <div className="rounded-2xl bg-[#0f0f14] border border-[#8b5cf6]/30 p-3.5 flex flex-col sm:flex-row sm:items-center justify-between gap-3">
            <div className="space-y-0.5 min-w-0 flex-1">
              <div className="text-xs font-semibold text-[#a78bfa] flex items-center gap-1.5">
                <Crown className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />
                <span>Jaringan Waralaba Desa: Lv {franchiseLv}/10 (+{franchiseLv * 35}% Omzet)</span>
              </div>
              <p className="text-xs text-[#a8a49c]">
                Perluas cabang usaha untuk mendongkrak laba harian hingga batas maksimal {formatCompactRupiah(ScaleConfig.DAILY_PASSIVE_INCOME_CAP)}/hari.
              </p>
            </div>
            <button
              type="button"
              disabled={!canUpgradeFranchise}
              onClick={onUpgradeBusinessFranchise}
              className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#8b5cf6] hover:bg-[#7c3aed] disabled:bg-[#242433] disabled:text-[#7c7870] text-white text-xs font-semibold shrink-0 whitespace-nowrap"
            >
              {franchiseLv >= 10 ? 'Waralaba Maksimal' : `Ekspansi (${formatCompactRupiah(franchiseCost)})`}
            </button>
          </div>
        )}
      </section>

      {/* Business Cards */}
      <div className="grid grid-cols-1 gap-3.5">
        {BUSINESS_CATALOG.map((def) => {
          const ownedBiz = owned.find((b) => b.id === def.id);
          const canBuild = !ownedBiz && owned.length < GameConfig.MAX_BUSINESSES && player.money >= def.buildCost;
          const finance = ownedBiz ? getBusinessDailyFinance(ownedBiz, franchiseLv) : null;
          const upgradeCost = ownedBiz ? getBusinessUpgradeCost(ownedBiz) : 0;
          const canUpgrade = Boolean(ownedBiz && ownedBiz.level < GameConfig.MAX_BUSINESS_LEVEL && player.money >= upgradeCost);
          const canHire = Boolean(ownedBiz && !ownedBiz.hasManager && player.money >= def.managerCost);
          const baseNet = def.baseDailyIncome - def.baseDailyUpkeep;
          const paybackDays = Math.ceil(def.buildCost / Math.max(1, baseNet));
          const isEditing = editingBizId === def.id;

          return (
            <section
              key={def.id}
              className={`rounded-2xl bg-[#1a1a24] border p-4 sm:p-5 space-y-3.5 ${
                ownedBiz ? 'border-[#f59e0b]/45' : 'border-white/[0.07]'
              }`}
            >
              <div className="flex flex-col sm:flex-row sm:items-start justify-between gap-3">
                <div className="space-y-1 min-w-0 flex-1">
                  <div className="flex flex-wrap items-center gap-2">
                    <h3 className="text-base font-semibold text-[#f3f1ec] flex items-center gap-2 min-w-0">
                      <Briefcase className="w-4 h-4 text-[#f59e0b] shrink-0" aria-hidden="true" />
                      <span className="truncate">{ownedBiz ? ownedBiz.customName : def.name}</span>
                    </h3>
                    {ownedBiz && (
                      <span className="text-xs font-mono font-semibold text-[#f59e0b]">
                        Lv {ownedBiz.level}/{GameConfig.MAX_BUSINESS_LEVEL}
                      </span>
                    )}
                    {ownedBiz?.hasManager && (
                      <span className="text-xs font-medium text-[#4ade80] inline-flex items-center gap-1">
                        <UserCheck className="w-3.5 h-3.5" aria-hidden="true" />
                        <span>Manajer Aktif (-25% biaya)</span>
                      </span>
                    )}
                  </div>
                  <p className="text-xs text-[#a8a49c]">{def.subtitle}</p>
                  <p className="text-xs font-medium text-[#a78bfa]">{def.perkLabel}</p>
                </div>

                {ownedBiz && (
                  <button
                    type="button"
                    onClick={() => {
                      setNameDraft(ownedBiz.customName);
                      setEditingBizId(isEditing ? null : def.id);
                    }}
                    className="press-scale min-h-[48px] px-3.5 py-2 rounded-xl bg-[#0f0f14] hover:bg-[#242433] border border-white/[0.08] text-xs font-semibold text-[#cbc6bc] flex items-center gap-1.5 self-start shrink-0"
                  >
                    <Pencil className="w-3.5 h-3.5" aria-hidden="true" />
                    <span>{isEditing ? 'Tutup' : 'Nama & Spesialisasi'}</span>
                  </button>
                )}
              </div>

              {!ownedBiz ? (
                <div className="flex flex-col sm:flex-row sm:items-center justify-between gap-3 pt-2 border-t border-white/[0.06]">
                  <div className="text-xs font-mono text-[#cbc6bc] tabular-nums space-y-0.5 min-w-0 flex-1">
                    <div>
                      Modal: <strong className="text-[#f3f1ec]">{formatCompactRupiah(def.buildCost)}</strong> · Laba bersih awal:{' '}
                      <strong className="text-[#4ade80]">+{formatCompactRupiah(baseNet)}/hari</strong>
                    </div>
                    <div className="text-[#9e9a91]">
                      Kotor {formatCompactRupiah(def.baseDailyIncome)} − Operasional {formatCompactRupiah(def.baseDailyUpkeep)} · Balik modal ±{paybackDays} hari
                    </div>
                  </div>

                  <button
                    type="button"
                    disabled={!canBuild}
                    onClick={() => onBuildBusiness(def.id)}
                    className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] hover:bg-[#fbbf24] disabled:bg-[#242433] disabled:text-[#7c7870] text-[#0f0f14] text-xs font-semibold shrink-0 whitespace-nowrap"
                  >
                    {owned.length >= GameConfig.MAX_BUSINESSES
                      ? 'Kuota Usaha Penuh'
                      : `Bangun (${formatCompactRupiah(def.buildCost)})`}
                  </button>
                </div>
              ) : (
                <div className="space-y-3 pt-2 border-t border-white/[0.06]">
                  {finance && (
                    <div className="grid grid-cols-1 min-[360px]:grid-cols-3 gap-2 text-xs font-mono tabular-nums">
                      <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                        <div className="text-[#8e8a82] truncate">Pendapatan</div>
                        <div className="text-sm font-semibold text-[#f3f1ec] truncate">+{formatCompactRupiah(finance.gross)}</div>
                      </div>
                      <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                        <div className="text-[#8e8a82] truncate">Biaya Harian</div>
                        <div className="text-sm font-semibold text-[#ef4444] truncate">-{formatCompactRupiah(finance.upkeep)}</div>
                      </div>
                      <div className="rounded-xl bg-[#0f0f14] p-2.5 min-w-0">
                        <div className="text-[#8e8a82] truncate">Bersih / Hari</div>
                        <div className="text-sm font-semibold text-[#4ade80] truncate">+{formatCompactRupiah(finance.net)}</div>
                      </div>
                    </div>
                  )}

                  {/* Specialty & Rename Editor */}
                  {isEditing && (
                    <div className="rounded-2xl bg-[#0f0f14] border border-white/[0.08] p-3.5 space-y-3">
                      <div className="space-y-1.5">
                        <label htmlFor={`biz-name-${def.id}`} className="block text-xs font-semibold text-[#cbc6bc]">
                          Nama Usaha Kustom
                        </label>
                        <div className="flex flex-col sm:flex-row gap-2">
                          <input
                            id={`biz-name-${def.id}`}
                            type="text"
                            maxLength={28}
                            value={nameDraft}
                            onChange={(e) => setNameDraft(e.target.value)}
                            className="flex-1 min-h-[48px] px-3 rounded-xl bg-[#1a1a24] border border-white/[0.1] text-sm text-[#f3f1ec]"
                          />
                          <button
                            type="button"
                            onClick={() => {
                              onCustomizeBusiness(def.id, { customName: nameDraft });
                              setEditingBizId(null);
                            }}
                            className="press-scale min-h-[48px] px-4 py-2 rounded-xl bg-[#f59e0b] text-[#0f0f14] text-xs font-semibold whitespace-nowrap"
                          >
                            Simpan Nama
                          </button>
                        </div>
                      </div>

                      <div className="space-y-1.5">
                        <span className="block text-xs font-semibold text-[#cbc6bc]">Pilih Spesialisasi</span>
                        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2">
                          {def.specialties.map((spec) => {
                            const active = ownedBiz.specialtyId === spec.id;
                            return (
                              <button
                                key={spec.id}
                                type="button"
                                onClick={() => onCustomizeBusiness(def.id, { specialtyId: spec.id })}
                                className={`press-scale min-h-[48px] text-left p-3 rounded-xl border text-xs space-y-0.5 ${
                                  active
                                    ? 'bg-[#f59e0b]/15 border-[#f59e0b] text-[#f3f1ec]'
                                    : 'bg-[#1a1a24] border-white/[0.08] text-[#a8a49c]'
                                }`}
                              >
                                <div className="font-semibold flex items-center justify-between gap-1">
                                  <span>{spec.name}</span>
                                  {active && <Check className="w-3.5 h-3.5 text-[#f59e0b] shrink-0" aria-hidden="true" />}
                                </div>
                                <p className="text-[11px] text-[#9e9a91]">{spec.bonusText}</p>
                              </button>
                            );
                          })}
                        </div>
                      </div>
                    </div>
                  )}

                  <div className="flex flex-col sm:flex-row flex-wrap items-stretch sm:items-center gap-2">
                    <button
                      type="button"
                      disabled={!canUpgrade}
                      onClick={() => onUpgradeBusiness(def.id)}
                      className="press-scale min-h-[48px] flex-1 px-4 py-2 rounded-xl bg-[#242433] hover:bg-[#f59e0b] hover:text-[#0f0f14] disabled:opacity-45 text-xs font-semibold text-[#f3f1ec] flex items-center justify-center gap-1.5 whitespace-nowrap"
                    >
                      <TrendingUp className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                      <span>
                        {ownedBiz.level >= GameConfig.MAX_BUSINESS_LEVEL
                          ? 'Level Maksimal (Lv 5)'
                          : `Upgrade Lv ${ownedBiz.level + 1} (${formatCompactRupiah(upgradeCost)})`}
                      </span>
                    </button>

                    {!ownedBiz.hasManager && (
                      <button
                        type="button"
                        disabled={!canHire}
                        onClick={() => onHireManager(def.id)}
                        className="press-scale min-h-[48px] flex-1 px-4 py-2 rounded-xl bg-[#8b5cf6]/20 hover:bg-[#8b5cf6] disabled:opacity-45 border border-[#8b5cf6]/40 text-xs font-semibold text-[#e9d5ff] hover:text-white flex items-center justify-center gap-1.5 whitespace-nowrap"
                      >
                        <Coins className="w-3.5 h-3.5 shrink-0" aria-hidden="true" />
                        <span>Rekrut Manajer ({formatCompactRupiah(def.managerCost)})</span>
                      </button>
                    )}
                  </div>
                </div>
              )}
            </section>
          );
        })}
      </div>
    </div>
  );
}
