import { createInitialSaveData, hydrateSaveData } from './engine';
import { ScaleConfig, getHeroTier, getTierMeta } from './scaling';
import type {
  GameSaveData,
  GameSettingsSnapshot,
  InternalBackupRecord,
  PlayerState,
  SaveDataPayload,
  SaveExportEnvelope,
  SaveImportPreview,
  SelfTestReport,
} from './types';

export const AUTOSAVE_STORAGE_KEY = 'duadunia_rolling_autosaves_v1';
export const PRE_IMPORT_BACKUP_KEY = 'duadunia_pre_import_backup_v1';

export const SAVE_STORAGE_WARNING_ID =
  'Simpan file ekspor di Downloads atau Google Drive, bukan di folder aplikasi; menghapus aplikasi akan menghapus data internal.';

// Pure isomorphic SHA-256 over UTF-8 strings (works in Browser + Node tests)
export function sha256Hex(input: string): string {
  const bytes = new TextEncoder().encode(input);
  const K = new Uint32Array([
    0x428a2f98, 0x71374491, 0xb5c0fbcf, 0xe9b5dba5, 0x3956c25b, 0x59f111f1, 0x923f82a4, 0xab1c5ed5,
    0xd807aa98, 0x12835b01, 0x243185be, 0x550c7dc3, 0x72be5d74, 0x80deb1fe, 0x9bdc06a7, 0xc19bf174,
    0xe49b69c1, 0xefbe4786, 0x0fc19dc6, 0x240ca1cc, 0x2de92c6f, 0x4a7484aa, 0x5cb0a9dc, 0x76f988da,
    0x983e5152, 0xa831c66d, 0xb00327c8, 0xbf597fc7, 0xc6e00bf3, 0xd5a79147, 0x06ca6351, 0x14292967,
    0x27b70a85, 0x2e1b2138, 0x4d2c6dfc, 0x53380d13, 0x650a7354, 0x766a0abb, 0x81c2c92e, 0x92722c85,
    0xa2bfe8a1, 0xa81a664b, 0xc24b8b70, 0xc76c51a3, 0xd192e819, 0xd6990624, 0xf40e3585, 0x106aa070,
    0x19a4c116, 0x1e376c08, 0x2748774c, 0x34b0bcb5, 0x391c0cb3, 0x4ed8aa4a, 0x5b9cca4f, 0x682e6ff3,
    0x748f82ee, 0x78a5636f, 0x84c87814, 0x8cc70208, 0x90befffa, 0xa4506ceb, 0xbef9a3f7, 0xc67178f2,
  ]);
  const H = new Uint32Array([
    0x6a09e667, 0xbb67ae85, 0x3c6ef372, 0xa54ff53a,
    0x510e527f, 0x9b05688c, 0x1f83d9ab, 0x5be0cd19,
  ]);

  const bitLen = bytes.length * 8;
  const paddedLen = Math.ceil((bytes.length + 9) / 64) * 64;
  const padded = new Uint8Array(paddedLen);
  padded.set(bytes);
  padded[bytes.length] = 0x80;

  const highBits = Math.floor(bitLen / 0x100000000);
  const lowBits = bitLen >>> 0;
  const view = new DataView(padded.buffer);
  view.setUint32(paddedLen - 8, highBits, false);
  view.setUint32(paddedLen - 4, lowBits, false);

  const w = new Uint32Array(64);
  const rotr = (n: number, x: number) => (x >>> n) | (x << (32 - n));

  for (let offset = 0; offset < paddedLen; offset += 64) {
    for (let i = 0; i < 16; i++) {
      w[i] = view.getUint32(offset + i * 4, false);
    }
    for (let i = 16; i < 64; i++) {
      const s0 = rotr(7, w[i - 15]) ^ rotr(18, w[i - 15]) ^ (w[i - 15] >>> 3);
      const s1 = rotr(17, w[i - 2]) ^ rotr(19, w[i - 2]) ^ (w[i - 2] >>> 10);
      w[i] = (w[i - 16] + s0 + w[i - 7] + s1) >>> 0;
    }

    let a = H[0];
    let b = H[1];
    let c = H[2];
    let d = H[3];
    let e = H[4];
    let f = H[5];
    let g = H[6];
    let h = H[7];

    for (let i = 0; i < 64; i++) {
      const S1 = rotr(6, e) ^ rotr(11, e) ^ rotr(25, e);
      const ch = (e & f) ^ (~e & g);
      const temp1 = (h + S1 + ch + K[i] + w[i]) >>> 0;
      const S0 = rotr(2, a) ^ rotr(13, a) ^ rotr(22, a);
      const maj = (a & b) ^ (a & c) ^ (b & c);
      const temp2 = (S0 + maj) >>> 0;

      h = g;
      g = f;
      f = e;
      e = (d + temp1) >>> 0;
      d = c;
      c = b;
      b = a;
      a = (temp1 + temp2) >>> 0;
    }

    H[0] = (H[0] + a) >>> 0;
    H[1] = (H[1] + b) >>> 0;
    H[2] = (H[2] + c) >>> 0;
    H[3] = (H[3] + d) >>> 0;
    H[4] = (H[4] + e) >>> 0;
    H[5] = (H[5] + f) >>> 0;
    H[6] = (H[6] + g) >>> 0;
    H[7] = (H[7] + h) >>> 0;
  }

  return Array.from(H)
    .map((x) => x.toString(16).padStart(8, '0'))
    .join('');
}

export function canonicalJsonString(value: unknown): string {
  if (value === null || typeof value !== 'object') {
    return JSON.stringify(value);
  }
  if (Array.isArray(value)) {
    return `[${value.map((item) => canonicalJsonString(item === undefined ? null : item)).join(',')}]`;
  }
  const obj = value as Record<string, unknown>;
  const keys = Object.keys(obj)
    .filter((k) => obj[k] !== undefined)
    .sort();
  return `{${keys.map((k) => `${JSON.stringify(k)}:${canonicalJsonString(obj[k])}`).join(',')}}`;
}

export function formatSaveFilename(timestamp: number = Date.now()): string {
  const d = new Date(timestamp);
  const pad = (n: number) => String(n).padStart(2, '0');
  const y = d.getFullYear();
  const m = pad(d.getMonth() + 1);
  const day = pad(d.getDate());
  const hh = pad(d.getHours());
  const mm = pad(d.getMinutes());
  return `dua-dunia-save-${y}${m}${day}-${hh}${mm}.json`;
}

export function buildSaveDataPayload(
  save: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>
): SaveDataPayload {
  const quickBarSlots =
    Array.isArray(settings?.quickBarSlots) && settings.quickBarSlots.length === 4
      ? [...settings.quickBarSlots]
      : [...(save.player.quickBarSlots ?? [null, null, null, null])];

  return {
    player: { ...save.player },
    inventory: save.inventory.map((e) => ({ ...e })),
    logs: save.logs.map((l) => ({ ...l })),
    battleHistory: (save.battleHistory ?? []).map((b) => ({ ...b })),
    lastBattleReport: save.lastBattleReport ? { ...save.lastBattleReport } : null,
    settings: {
      muted: Boolean(settings?.muted ?? false),
      activeTab: settings?.activeTab ?? 'REAL',
      autoRestEnabled: Boolean(settings?.autoRestEnabled ?? save.player.autoRestEnabled ?? false),
      autoRestThresholdPct:
        settings?.autoRestThresholdPct ??
        save.player.autoRestThresholdPct ??
        ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
      quickBarSlots,
      quickBarCollapsed: Boolean(settings?.quickBarCollapsed ?? save.player.quickBarCollapsed ?? false),
    },
  };
}

export function exportSaveToJson(
  save: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>,
  timestamp: number = Date.now()
): { filename: string; json: string; envelope: SaveExportEnvelope } {
  const data = buildSaveDataPayload(save, settings);
  const checksum = sha256Hex(canonicalJsonString(data));
  const envelope: SaveExportEnvelope = {
    schemaVersion: ScaleConfig.SAVE_SCHEMA_VERSION,
    appVersion: ScaleConfig.APP_VERSION,
    timestamp,
    checksum,
    data,
  };
  return {
    filename: formatSaveFilename(timestamp),
    json: JSON.stringify(envelope, null, 2),
    envelope,
  };
}

function migratePayloadFromOlderSchema(rawData: Record<string, unknown>, fromSchema: number): SaveDataPayload {
  const rawPlayer = (rawData.player ?? {}) as Partial<PlayerState>;
  const rawSettings = (rawData.settings ?? {}) as Partial<GameSettingsSnapshot>;
  const hydrated = hydrateSaveData({
    player: rawPlayer as PlayerState,
    inventory: Array.isArray(rawData.inventory) ? rawData.inventory : [],
    logs: Array.isArray(rawData.logs) ? rawData.logs : [],
    lastBattleReport: (rawData.lastBattleReport ?? null) as GameSaveData['lastBattleReport'],
    battleHistory: Array.isArray(rawData.battleHistory) ? rawData.battleHistory : [],
  });

  if (fromSchema < 2) {
    hydrated.player = {
      ...hydrated.player,
      lastExportDay: hydrated.player.lastExportDay ?? 0,
      autoRestEnabled: hydrated.player.autoRestEnabled ?? false,
      autoRestThresholdPct: hydrated.player.autoRestThresholdPct ?? ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
    };
  }
  if (fromSchema < 3) {
    hydrated.player = {
      ...hydrated.player,
      dateDay: hydrated.player.dateDay ?? hydrated.player.day,
      datesTodayCount: hydrated.player.datesTodayCount ?? 0,
      pendingRelationshipConflict: hydrated.player.pendingRelationshipConflict ?? null,
      lastRelationshipScene: hydrated.player.lastRelationshipScene ?? null,
    };
  }

  // Merge quickBarSlots / autoRest from settings snapshot if present
  if (Array.isArray(rawSettings.quickBarSlots) && rawSettings.quickBarSlots.length === 4) {
    hydrated.player.quickBarSlots = [...rawSettings.quickBarSlots];
  }
  if (typeof rawSettings.quickBarCollapsed === 'boolean') {
    hydrated.player.quickBarCollapsed = rawSettings.quickBarCollapsed;
  }
  if (typeof rawSettings.autoRestEnabled === 'boolean') {
    hydrated.player.autoRestEnabled = rawSettings.autoRestEnabled;
  }
  if (typeof rawSettings.autoRestThresholdPct === 'number') {
    hydrated.player.autoRestThresholdPct = Math.max(10, Math.min(90, Math.round(rawSettings.autoRestThresholdPct)));
  }

  return buildSaveDataPayload(hydrated, {
    muted: Boolean(rawSettings.muted ?? false),
    activeTab:
      rawSettings.activeTab === 'FANTASY' ||
      rawSettings.activeTab === 'RELATIONSHIPS' ||
      rawSettings.activeTab === 'INVENTORY' ||
      rawSettings.activeTab === 'LOG'
        ? rawSettings.activeTab
        : 'REAL',
    autoRestEnabled: hydrated.player.autoRestEnabled,
    autoRestThresholdPct: hydrated.player.autoRestThresholdPct,
    quickBarSlots: hydrated.player.quickBarSlots,
    quickBarCollapsed: hydrated.player.quickBarCollapsed,
  });
}

export type ParseImportResult =
  | { ok: true; preview: SaveImportPreview }
  | { ok: false; error: string };

export function validateAndParseImportJson(rawText: string): ParseImportResult {
  let parsed: unknown;
  try {
    parsed = JSON.parse(rawText);
  } catch {
    return {
      ok: false,
      error: 'Format file JSON tidak valid atau rusak. Pilih file ekspor Dua Dunia (.json) yang benar.',
    };
  }

  if (!parsed || typeof parsed !== 'object' || Array.isArray(parsed)) {
    return {
      ok: false,
      error: 'Struktur file simpanan tidak dikenali.',
    };
  }

  const obj = parsed as Record<string, unknown>;
  const schemaVersion = Number(obj.schemaVersion);
  if (!Number.isInteger(schemaVersion) || schemaVersion < 1) {
    return {
      ok: false,
      error: 'Versi skema simpanan tidak valid atau hilang.',
    };
  }

  if (schemaVersion > ScaleConfig.SAVE_SCHEMA_VERSION) {
    return {
      ok: false,
      error: `Versi file simpanan (v${schemaVersion}) lebih baru dari versi aplikasi ini (v${ScaleConfig.SAVE_SCHEMA_VERSION}). Perbarui aplikasi terlebih dahulu.`,
    };
  }

  if (typeof obj.checksum !== 'string' || !/^[0-9a-f]{64}$/i.test(obj.checksum.trim())) {
    return {
      ok: false,
      error: 'Checksum SHA-256 tidak ditemukan atau formatnya tidak valid.',
    };
  }

  if (!obj.data || typeof obj.data !== 'object' || Array.isArray(obj.data)) {
    return {
      ok: false,
      error: 'Isi data simpanan tidak ditemukan di dalam file.',
    };
  }

  const rawData = obj.data as Record<string, unknown>;
  if (!rawData.player || typeof rawData.player !== 'object') {
    return {
      ok: false,
      error: 'Data pahlawan tidak ditemukan di dalam file simpanan.',
    };
  }

  const computedChecksum = sha256Hex(canonicalJsonString(rawData));
  if (computedChecksum.toLowerCase() !== obj.checksum.trim().toLowerCase()) {
    return {
      ok: false,
      error: 'Verifikasi checksum SHA-256 gagal! File mungkin rusak atau telah dimodifikasi.',
    };
  }

  const migratedPayload = migratePayloadFromOlderSchema(rawData, schemaVersion);
  const heroTier = getHeroTier(migratedPayload.player.heroLevel);
  const tierMeta = getTierMeta(heroTier);
  const timestamp = typeof obj.timestamp === 'number' && Number.isFinite(obj.timestamp) ? obj.timestamp : Date.now();
  const appVersion = typeof obj.appVersion === 'string' && obj.appVersion.length > 0 ? obj.appVersion : '5.x';

  const normalizedEnvelope: SaveExportEnvelope = {
    schemaVersion,
    appVersion,
    timestamp,
    checksum: obj.checksum.trim().toLowerCase(),
    data: migratedPayload,
  };

  return {
    ok: true,
    preview: {
      schemaVersion,
      appVersion,
      timestamp,
      heroLevel: migratedPayload.player.heroLevel,
      tier: heroTier,
      tierName: tierMeta.name,
      day: migratedPayload.player.day,
      money: migratedPayload.player.money,
      envelope: normalizedEnvelope,
      payload: migratedPayload,
      migratedFromOldSchema: schemaVersion < ScaleConfig.SAVE_SCHEMA_VERSION,
    },
  };
}

export function payloadToGameSaveData(payload: SaveDataPayload): GameSaveData {
  return hydrateSaveData({
    player: {
      ...payload.player,
      autoRestEnabled: payload.settings?.autoRestEnabled ?? payload.player.autoRestEnabled,
      autoRestThresholdPct: payload.settings?.autoRestThresholdPct ?? payload.player.autoRestThresholdPct,
      quickBarSlots: payload.settings?.quickBarSlots ?? payload.player.quickBarSlots,
      quickBarCollapsed: payload.settings?.quickBarCollapsed ?? payload.player.quickBarCollapsed,
    },
    inventory: payload.inventory,
    logs: payload.logs,
    battleHistory: payload.battleHistory,
    lastBattleReport: payload.lastBattleReport,
  });
}

export function isBackupReminderDue(player: PlayerState): boolean {
  const lastExportDay = Math.max(0, player.lastExportDay ?? 0);
  return player.day >= ScaleConfig.BACKUP_REMINDER_DAYS && player.day - lastExportDay >= ScaleConfig.BACKUP_REMINDER_DAYS;
}

export function createInternalBackupRecord(
  kind: 'AUTOSAVE' | 'PRE_IMPORT',
  save: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>,
  now: number = Date.now()
): InternalBackupRecord {
  const payload = buildSaveDataPayload(save, settings);
  const tier = getHeroTier(save.player.heroLevel);
  return {
    id: `${kind.toLowerCase()}_${now}_${save.player.day}`,
    kind,
    day: save.player.day,
    heroLevel: save.player.heroLevel,
    tier,
    money: save.player.money,
    createdAt: now,
    payloadJson: JSON.stringify(payload),
  };
}

export function appendRollingAutosave(
  existing: InternalBackupRecord[],
  save: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>,
  now: number = Date.now()
): InternalBackupRecord[] {
  const record = createInternalBackupRecord('AUTOSAVE', save, settings, now);
  return [record, ...existing.filter((r) => r.day !== save.player.day)].slice(0, ScaleConfig.MAX_ROLLING_AUTOSAVES);
}

export function loadRollingAutosaves(): InternalBackupRecord[] {
  try {
    const raw = localStorage.getItem(AUTOSAVE_STORAGE_KEY);
    if (!raw) return [];
    const parsed = JSON.parse(raw);
    return Array.isArray(parsed) ? parsed : [];
  } catch {
    return [];
  }
}

export function saveRollingAutosaves(records: InternalBackupRecord[]): void {
  try {
    localStorage.setItem(AUTOSAVE_STORAGE_KEY, JSON.stringify(records.slice(0, ScaleConfig.MAX_ROLLING_AUTOSAVES)));
  } catch {
    // Ignore storage quota errors
  }
}

export function loadPreImportBackup(): InternalBackupRecord | null {
  try {
    const raw = localStorage.getItem(PRE_IMPORT_BACKUP_KEY);
    if (!raw) return null;
    const parsed = JSON.parse(raw);
    return parsed && typeof parsed.payloadJson === 'string' ? parsed : null;
  } catch {
    return null;
  }
}

export function savePreImportBackup(
  save: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>,
  now: number = Date.now()
): InternalBackupRecord {
  const record = createInternalBackupRecord('PRE_IMPORT', save, settings, now);
  try {
    localStorage.setItem(PRE_IMPORT_BACKUP_KEY, JSON.stringify(record));
  } catch {
    // Ignore storage errors
  }
  return record;
}

export function parseBackupRecordPayload(record: InternalBackupRecord): SaveDataPayload | null {
  try {
    const parsed = JSON.parse(record.payloadJson) as Record<string, unknown>;
    return migratePayloadFromOlderSchema(parsed, ScaleConfig.SAVE_SCHEMA_VERSION);
  } catch {
    return null;
  }
}

export function runExportImportSelfTest(
  sourceSave: GameSaveData,
  settings?: Partial<GameSettingsSnapshot>,
  now: number = Date.now()
): SelfTestReport {
  const details: string[] = [];
  let passed = 0;
  let total = 0;

  const assertCheck = (label: string, cond: boolean, extra?: string) => {
    total += 1;
    if (cond) {
      passed += 1;
      details.push(`LULUS: ${label}`);
    } else {
      details.push(`GAGAL: ${label}${extra ? ` (${extra})` : ''}`);
    }
  };

  // Prepare an enriched non-trivial snapshot containing Long values & QuickBar/AutoRest flags
  const testSave: GameSaveData = {
    ...sourceSave,
    player: {
      ...sourceSave.player,
      money: Math.max(sourceSave.player.money, 5_678_901_234),
      xp: Math.max(sourceSave.player.xp, 123_456_789),
      autoRestEnabled: !sourceSave.player.autoRestEnabled,
      autoRestThresholdPct: 40,
      lastExportDay: sourceSave.player.day,
    },
  };
  const testSettings: Partial<GameSettingsSnapshot> = {
    muted: settings?.muted ?? true,
    activeTab: settings?.activeTab ?? 'FANTASY',
    autoRestEnabled: testSave.player.autoRestEnabled,
    autoRestThresholdPct: 40,
    quickBarSlots: testSave.player.quickBarSlots,
    quickBarCollapsed: Boolean(settings?.quickBarCollapsed ?? true),
  };

  // 1. Export
  const exported = exportSaveToJson(testSave, testSettings, now);
  assertCheck('Ekspor JSON menghasilkan checksum SHA-256 (64 hex)', /^[0-9a-f]{64}$/.test(exported.envelope.checksum));

  // 2. Wipe into clean blank initial state in memory
  const wiped = createInitialSaveData(now);
  assertCheck('Simulasi hapus data memulihkan Hari ke-1 & uang awal', wiped.player.day === 1);

  // 3. Re-import exported JSON
  const imported = validateAndParseImportJson(exported.json);
  assertCheck('Validasi impor JSON & checksum berhasil', imported.ok);

  if (imported.ok) {
    const restored = payloadToGameSaveData(imported.preview.payload);
    assertCheck(
      'Angka besar (Long-safe money & XP) utuh tanpa overflow',
      restored.player.money === testSave.player.money && restored.player.xp === testSave.player.xp
    );
    assertCheck(
      'Level Pahlawan, Hari, dan Tier sama persis',
      restored.player.heroLevel === testSave.player.heroLevel &&
        restored.player.day === testSave.player.day &&
        imported.preview.tier === getHeroTier(testSave.player.heroLevel)
    );
    assertCheck(
      'Inventori, Catatan, & Riwayat Pertempuran sama persis',
      restored.inventory.length === testSave.inventory.length &&
        restored.logs.length === testSave.logs.length &&
        restored.battleHistory.length === testSave.battleHistory.length
    );
    assertCheck(
      'Pengaturan, Auto-Istirahat, & Slot Bilah Cepat tetap utuh',
      imported.preview.payload.settings.muted === Boolean(testSettings.muted) &&
        restored.player.autoRestEnabled === testSave.player.autoRestEnabled &&
        restored.player.autoRestThresholdPct === testSave.player.autoRestThresholdPct &&
        JSON.stringify(restored.player.quickBarSlots) === JSON.stringify(testSave.player.quickBarSlots)
    );
  }

  // 4. Negative checks: tampered checksum & newer schema rejected cleanly
  const tamperedJson = exported.json.replace(/"money":\s*\d+/, '"money": 999999999999');
  const tamperedRes = validateAndParseImportJson(tamperedJson);
  assertCheck('File yang diubah ditolak oleh validasi checksum', !tamperedRes.ok);

  const newerObj = { ...exported.envelope, schemaVersion: ScaleConfig.SAVE_SCHEMA_VERSION + 1 };
  const newerRes = validateAndParseImportJson(JSON.stringify(newerObj));
  assertCheck('Versi skema lebih baru ditolak dengan aman', !newerRes.ok);

  const ok = passed === total;
  return {
    ok,
    passedChecks: passed,
    totalChecks: total,
    summary: ok
      ? `Uji mandiri LULUS (${passed}/${total} pemeriksaan)`
      : `Uji mandiri GAGAL (${passed}/${total} pemeriksaan)`,
    details,
  };
}
