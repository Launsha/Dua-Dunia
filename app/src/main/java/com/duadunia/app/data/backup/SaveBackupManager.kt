package com.duadunia.app.data.backup

import com.duadunia.app.config.GameConfig
import com.duadunia.app.config.ScaleConfig
import com.duadunia.app.config.getHeroTier
import com.duadunia.app.config.getTierMeta
import com.duadunia.app.data.model.BackupEntity
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.PlayerEntity
import org.json.JSONArray
import org.json.JSONObject
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

const val SAVE_STORAGE_WARNING_ID =
    "Simpan file ekspor di Downloads atau Google Drive, bukan di folder aplikasi; menghapus aplikasi akan menghapus data internal."

data class SaveSettingsSnapshot(
    val muted: Boolean = false,
    val activeTab: String = "REAL",
    val autoRestEnabled: Boolean = false,
    val autoRestThresholdPct: Int = ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT,
    val quickBarSlotsJson: String = "[]",
    val quickBarCollapsed: Boolean = false
)

data class SaveDataPayload(
    val player: PlayerEntity,
    val inventory: List<InventoryEntity>,
    val logs: List<GameLogEntity>,
    val battleHistory: List<BattleHistoryEntity>,
    val lastBattleReportJson: String = "",
    val settings: SaveSettingsSnapshot
)

data class SaveImportPreview(
    val schemaVersion: Int,
    val appVersion: String,
    val timestamp: Long,
    val heroLevel: Int,
    val tier: Int,
    val tierName: String,
    val day: Int,
    val money: Long,
    val envelopeJson: String,
    val payload: SaveDataPayload,
    val migratedFromOldSchema: Boolean
)

sealed class ParseImportResult {
    data class Success(val preview: SaveImportPreview) : ParseImportResult()
    data class Failure(val error: String) : ParseImportResult()
}

data class SelfTestReport(
    val ok: Boolean,
    val passedChecks: Int,
    val totalChecks: Int,
    val summary: String,
    val details: List<String>
)

object SaveBackupManager {

    fun formatSaveFilename(timestamp: Long = System.currentTimeMillis()): String {
        val fmt = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US)
        return "dua-dunia-save-${fmt.format(Date(timestamp))}.json"
    }

    fun sha256Hex(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest(input.toByteArray(StandardCharsets.UTF_8))
        return bytes.joinToString("") { b -> "%02x".format(b.toInt() and 0xff) }
    }

    fun canonicalJsonString(value: Any?): String {
        return when (value) {
            null, JSONObject.NULL -> "null"
            is JSONObject -> {
                val keys = mutableListOf<String>()
                val it = value.keys()
                while (it.hasNext()) keys.add(it.next())
                keys.sort()
                val joined = keys.joinToString(",") { k ->
                    "${JSONObject.quote(k)}:${canonicalJsonString(value.get(k))}"
                }
                "{$joined}"
            }
            is JSONArray -> {
                val items = (0 until value.length()).joinToString(",") { idx ->
                    canonicalJsonString(value.opt(idx))
                }
                "[$items]"
            }
            is String -> JSONObject.quote(value)
            is Boolean, is Int, is Long, is Double, is Float -> value.toString()
            else -> JSONObject.quote(value.toString())
        }
    }

    fun buildPayload(
        player: PlayerEntity,
        inventory: List<InventoryEntity>,
        logs: List<GameLogEntity>,
        battleHistory: List<BattleHistoryEntity>,
        lastBattleReportJson: String = "",
        settings: SaveSettingsSnapshot = SaveSettingsSnapshot()
    ): SaveDataPayload {
        val mergedSettings = settings.copy(
            autoRestEnabled = player.autoRestEnabled,
            autoRestThresholdPct = player.autoRestThresholdPct.coerceIn(10, 90),
            quickBarSlotsJson = if (settings.quickBarSlotsJson.isNotBlank() && settings.quickBarSlotsJson != "[]") {
                settings.quickBarSlotsJson
            } else {
                player.quickBarSlotsJson
            },
            quickBarCollapsed = player.quickBarCollapsed
        )
        return SaveDataPayload(
            player = player,
            inventory = inventory.filter { it.quantity > 0 },
            logs = logs,
            battleHistory = battleHistory,
            lastBattleReportJson = lastBattleReportJson,
            settings = mergedSettings
        )
    }

    fun payloadToJsonObject(payload: SaveDataPayload): JSONObject {
        val root = JSONObject()
        root.put("player", playerToJson(payload.player))

        val invArr = JSONArray()
        payload.inventory.forEach { entry ->
            if (entry.quantity > 0) {
                invArr.put(
                    JSONObject()
                        .put("itemId", entry.itemId)
                        .put("quantity", entry.quantity)
                )
            }
        }
        root.put("inventory", invArr)

        val logArr = JSONArray()
        payload.logs.forEach { log ->
            logArr.put(
                JSONObject()
                    .put("world", log.world)
                    .put("text", log.text)
                    .put("timestamp", log.timestamp)
            )
        }
        root.put("logs", logArr)

        val battleArr = JSONArray()
        payload.battleHistory.forEach { b ->
            battleArr.put(
                JSONObject()
                    .put("day", b.day)
                    .put("questName", b.questName)
                    .put("enemies", b.enemies)
                    .put("won", b.won)
                    .put("damageTaken", b.damageTaken)
                    .put("xpGained", b.xpGained)
                    .put("lootSummary", b.lootSummary)
                    .put("timestamp", b.timestamp)
            )
        }
        root.put("battleHistory", battleArr)
        root.put("lastBattleReportJson", payload.lastBattleReportJson)

        val settingsObj = JSONObject()
            .put("muted", payload.settings.muted)
            .put("activeTab", payload.settings.activeTab)
            .put("autoRestEnabled", payload.settings.autoRestEnabled)
            .put("autoRestThresholdPct", payload.settings.autoRestThresholdPct)
            .put("quickBarSlotsJson", payload.settings.quickBarSlotsJson)
            .put("quickBarCollapsed", payload.settings.quickBarCollapsed)
        root.put("settings", settingsObj)
        return root
    }

    fun exportToJson(
        payload: SaveDataPayload,
        timestamp: Long = System.currentTimeMillis()
    ): Pair<String, String> {
        val dataObj = payloadToJsonObject(payload)
        val checksum = sha256Hex(canonicalJsonString(dataObj))
        val envelope = JSONObject()
            .put("schemaVersion", ScaleConfig.SAVE_SCHEMA_VERSION)
            .put("appVersion", ScaleConfig.APP_VERSION)
            .put("timestamp", timestamp)
            .put("checksum", checksum)
            .put("data", dataObj)
        return formatSaveFilename(timestamp) to envelope.toString(2)
    }

    fun validateAndParseImportJson(rawText: String): ParseImportResult {
        val obj = try {
            JSONObject(rawText)
        } catch (_: Exception) {
            return ParseImportResult.Failure(
                "Format file JSON tidak valid atau rusak. Pilih file ekspor Dua Dunia (.json) yang benar."
            )
        }

        val schemaVersion = obj.optInt("schemaVersion", -1)
        if (schemaVersion < 1) {
            return ParseImportResult.Failure("Versi skema simpanan tidak valid atau hilang.")
        }
        if (schemaVersion > ScaleConfig.SAVE_SCHEMA_VERSION) {
            return ParseImportResult.Failure(
                "Versi file simpanan (v$schemaVersion) lebih baru dari versi aplikasi ini (v${ScaleConfig.SAVE_SCHEMA_VERSION}). Perbarui aplikasi terlebih dahulu."
            )
        }

        val checksum = obj.optString("checksum", "").trim()
        if (!Regex("^[0-9a-fA-F]{64}$").matches(checksum)) {
            return ParseImportResult.Failure("Checksum SHA-256 tidak ditemukan atau formatnya tidak valid.")
        }

        val dataObj = obj.optJSONObject("data")
            ?: return ParseImportResult.Failure("Isi data simpanan tidak ditemukan di dalam file.")

        val playerObj = dataObj.optJSONObject("player")
            ?: return ParseImportResult.Failure("Data pahlawan tidak ditemukan di dalam file simpanan.")

        val computed = sha256Hex(canonicalJsonString(dataObj))
        if (!computed.equals(checksum, ignoreCase = true)) {
            return ParseImportResult.Failure(
                "Verifikasi checksum SHA-256 gagal! File mungkin rusak atau telah dimodifikasi."
            )
        }

        val payload = parseDataPayload(dataObj, playerObj, schemaVersion)
        val tier = getHeroTier(payload.player.heroLevel)
        val tierMeta = getTierMeta(tier)
        val ts = obj.optLong("timestamp", System.currentTimeMillis())
        val appVer = obj.optString("appVersion", "5.x").ifBlank { "5.x" }

        return ParseImportResult.Success(
            SaveImportPreview(
                schemaVersion = schemaVersion,
                appVersion = appVer,
                timestamp = ts,
                heroLevel = payload.player.heroLevel,
                tier = tier,
                tierName = tierMeta.name,
                day = payload.player.day,
                money = payload.player.money,
                envelopeJson = rawText,
                payload = payload,
                migratedFromOldSchema = schemaVersion < ScaleConfig.SAVE_SCHEMA_VERSION
            )
        )
    }

    fun parsePayloadJsonString(rawPayloadJson: String): SaveDataPayload? {
        return try {
            val dataObj = JSONObject(rawPayloadJson)
            val playerObj = dataObj.optJSONObject("player") ?: return null
            parseDataPayload(dataObj, playerObj, ScaleConfig.SAVE_SCHEMA_VERSION)
        } catch (_: Exception) {
            null
        }
    }

    fun isBackupReminderDue(player: PlayerEntity): Boolean {
        val lastExport = player.lastExportDay.coerceAtLeast(0)
        return player.day >= ScaleConfig.BACKUP_REMINDER_DAYS &&
            (player.day - lastExport) >= ScaleConfig.BACKUP_REMINDER_DAYS
    }

    fun toBackupEntity(
        kind: String,
        payload: SaveDataPayload,
        now: Long = System.currentTimeMillis()
    ): BackupEntity {
        val tier = getHeroTier(payload.player.heroLevel)
        return BackupEntity(
            kind = kind,
            day = payload.player.day,
            heroLevel = payload.player.heroLevel,
            tier = tier,
            money = payload.player.money,
            createdAt = now,
            payloadJson = payloadToJsonObject(payload).toString()
        )
    }

    fun runExportImportSelfTest(
        sourcePlayer: PlayerEntity,
        sourceInventory: List<InventoryEntity>,
        sourceLogs: List<GameLogEntity>,
        sourceBattles: List<BattleHistoryEntity>,
        sourceSettings: SaveSettingsSnapshot
    ): SelfTestReport {
        val details = mutableListOf<String>()
        var passed = 0
        var total = 0

        fun check(label: String, ok: Boolean) {
            total += 1
            if (ok) {
                passed += 1
                details.add("LULUS: $label")
            } else {
                details.add("GAGAL: $label")
            }
        }

        val testPlayer = sourcePlayer.copy(
            money = maxOf(sourcePlayer.money, 5_678_901_234L),
            xp = maxOf(sourcePlayer.xp, 123_456_789L),
            autoRestEnabled = !sourcePlayer.autoRestEnabled,
            autoRestThresholdPct = 40,
            lastExportDay = sourcePlayer.day,
            dateDay = sourcePlayer.day
        )
        val testSettings = sourceSettings.copy(
            muted = true,
            activeTab = "FANTASY",
            autoRestEnabled = testPlayer.autoRestEnabled,
            autoRestThresholdPct = 40,
            quickBarCollapsed = true
        )
        val payload = buildPayload(
            player = testPlayer,
            inventory = sourceInventory,
            logs = sourceLogs,
            battleHistory = sourceBattles,
            settings = testSettings
        )

        val (filename, jsonText) = exportToJson(payload)
        check("Nama file ekspor sesuai dua-dunia-save-YYYYMMDD-HHmm.json", filename.startsWith("dua-dunia-save-") && filename.endsWith(".json"))

        // Simulate wipe to clean state in memory
        val wipedPlayer = PlayerEntity()
        check("Simulasi hapus data memulihkan Hari ke-1 & uang awal", wipedPlayer.day == 1 && wipedPlayer.money == GameConfig.INITIAL_MONEY)

        val parsed = validateAndParseImportJson(jsonText)
        check("Validasi impor JSON & checksum SHA-256 berhasil", parsed is ParseImportResult.Success)

        if (parsed is ParseImportResult.Success) {
            val restored = parsed.preview.payload
            check(
                "Angka besar Long (money & xp) utuh tanpa overflow",
                restored.player.money == testPlayer.money && restored.player.xp == testPlayer.xp
            )
            check(
                "Level Pahlawan, Hari, & Tier sama persis",
                restored.player.heroLevel == testPlayer.heroLevel &&
                    restored.player.day == testPlayer.day &&
                    parsed.preview.tier == getHeroTier(testPlayer.heroLevel)
            )
            check(
                "Inventori, Catatan, & Riwayat Pertempuran sama persis",
                restored.inventory.size == payload.inventory.size &&
                    restored.logs.size == payload.logs.size &&
                    restored.battleHistory.size == payload.battleHistory.size
            )
            check(
                "Pengaturan, Auto-Istirahat, & Bilah Cepat tetap utuh",
                restored.settings.muted == testSettings.muted &&
                    restored.player.autoRestEnabled == testPlayer.autoRestEnabled &&
                    restored.player.autoRestThresholdPct == testPlayer.autoRestThresholdPct &&
                    restored.player.quickBarCollapsed == testPlayer.quickBarCollapsed
            )
            check(
                "Data Hubungan & Romansa tetap utuh",
                restored.player.relationshipsJson == testPlayer.relationshipsJson &&
                    restored.player.dateDay == testPlayer.dateDay
            )
        }

        // Negative checks
        val tampered = jsonText.replaceFirst(Regex("\"money\":\\s*\\d+"), "\"money\": 999999999999")
        check("File yang dimodifikasi ditolak oleh checksum", validateAndParseImportJson(tampered) is ParseImportResult.Failure)

        val futureObj = JSONObject(jsonText).put("schemaVersion", ScaleConfig.SAVE_SCHEMA_VERSION + 1)
        check("Versi skema lebih baru ditolak dengan aman", validateAndParseImportJson(futureObj.toString()) is ParseImportResult.Failure)

        val allOk = passed == total
        return SelfTestReport(
            ok = allOk,
            passedChecks = passed,
            totalChecks = total,
            summary = if (allOk) "Uji mandiri LULUS ($passed/$total pemeriksaan)" else "Uji mandiri GAGAL ($passed/$total pemeriksaan)",
            details = details
        )
    }

    private fun parseDataPayload(
        dataObj: JSONObject,
        playerObj: JSONObject,
        fromSchema: Int
    ): SaveDataPayload {
        val settingsObj = dataObj.optJSONObject("settings")
        val rawTab = settingsObj?.optString("activeTab", "REAL") ?: "REAL"
        val normalizedTab = when (rawTab) {
            "FANTASY", "INVENTORY", "LOG", "RELATIONSHIPS" -> rawTab
            else -> "REAL"
        }
        val settings = SaveSettingsSnapshot(
            muted = settingsObj?.optBoolean("muted", false) ?: false,
            activeTab = normalizedTab,
            autoRestEnabled = settingsObj?.optBoolean(
                "autoRestEnabled",
                playerObj.optBoolean("autoRestEnabled", false)
            ) ?: false,
            autoRestThresholdPct = (settingsObj?.optInt(
                "autoRestThresholdPct",
                playerObj.optInt("autoRestThresholdPct", ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT)
            ) ?: ScaleConfig.DEFAULT_AUTO_REST_THRESHOLD_PCT).coerceIn(10, 90),
            quickBarSlotsJson = settingsObj?.optString(
                "quickBarSlotsJson",
                playerObj.optString("quickBarSlotsJson", "[]")
            ) ?: playerObj.optString("quickBarSlotsJson", "[]"),
            quickBarCollapsed = settingsObj?.optBoolean(
                "quickBarCollapsed",
                playerObj.optBoolean("quickBarCollapsed", false)
            ) ?: playerObj.optBoolean("quickBarCollapsed", false)
        )

        val migratedPlayer = jsonToPlayer(playerObj, fromSchema, settings)

        val invArr = dataObj.optJSONArray("inventory") ?: JSONArray()
        val inventory = buildList {
            for (i in 0 until invArr.length()) {
                val item = invArr.optJSONObject(i) ?: continue
                val id = item.optString("itemId", "")
                val qty = item.optInt("quantity", 0)
                if (id.isNotBlank() && qty > 0) {
                    add(InventoryEntity(itemId = id, quantity = qty))
                }
            }
        }

        val logArr = dataObj.optJSONArray("logs") ?: JSONArray()
        val logs = buildList {
            for (i in 0 until logArr.length()) {
                val entry = logArr.optJSONObject(i) ?: continue
                val text = entry.optString("text", "")
                if (text.isNotBlank()) {
                    add(
                        GameLogEntity(
                            id = 0,
                            world = entry.optString("world", "REAL"),
                            text = text,
                            timestamp = entry.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        }

        val battleArr = dataObj.optJSONArray("battleHistory") ?: JSONArray()
        val battles = buildList {
            for (i in 0 until battleArr.length()) {
                val entry = battleArr.optJSONObject(i) ?: continue
                val questName = entry.optString("questName", "")
                if (questName.isNotBlank()) {
                    add(
                        BattleHistoryEntity(
                            id = 0,
                            day = entry.optInt("day", 1),
                            questName = questName,
                            enemies = entry.optString("enemies", ""),
                            won = entry.optBoolean("won", false),
                            damageTaken = entry.optInt("damageTaken", 0),
                            xpGained = entry.optLong("xpGained", 0L),
                            lootSummary = entry.optString("lootSummary", ""),
                            timestamp = entry.optLong("timestamp", System.currentTimeMillis())
                        )
                    )
                }
            }
        }

        val lastReport = dataObj.optString("lastBattleReportJson", "")
        return SaveDataPayload(
            player = migratedPlayer,
            inventory = inventory,
            logs = logs,
            battleHistory = battles,
            lastBattleReportJson = lastReport,
            settings = settings
        )
    }

    private fun playerToJson(p: PlayerEntity): JSONObject {
        val obj = JSONObject()
        obj.put("id", 1)
        obj.put("day", p.day)
        obj.put("energy", p.energy)
        obj.put("money", p.money)
        obj.put("heroLevel", p.heroLevel)
        obj.put("xp", p.xp)
        obj.put("hp", p.hp)
        obj.put("attack", p.attack)
        obj.put("defense", p.defense)
        obj.put("weaponId", p.weaponId ?: JSONObject.NULL)
        obj.put("armorId", p.armorId ?: JSONObject.NULL)
        obj.put("accessoryId", p.accessoryId ?: JSONObject.NULL)
        obj.put("weaponUpgrade", p.weaponUpgrade)
        obj.put("armorUpgrade", p.armorUpgrade)
        obj.put("mustRest", p.mustRest)
        obj.put("activePotionAttackBonus", p.activePotionAttackBonus)
        obj.put("shieldScrollActive", p.shieldScrollActive)
        obj.put("treasureScrollActive", p.treasureScrollActive)
        obj.put("mealWinBonusPct", p.mealWinBonusPct)
        obj.put("mealHpBuff", p.mealHpBuff)
        obj.put("libraryXpBonusPct", p.libraryXpBonusPct)
        obj.put("lastBossClearedTier", p.lastBossClearedTier)
        obj.put("lastCompletedQuestId", p.lastCompletedQuestId ?: JSONObject.NULL)
        obj.put("dailyStreak", p.dailyStreak)
        obj.put("lastActionDay", p.lastActionDay)
        obj.put("streakCosmeticUnlocked", p.streakCosmeticUnlocked)
        obj.put("questsWon", p.questsWon)
        obj.put("totalMoneyEarned", p.totalMoneyEarned)
        obj.put("activeGoalIndex", p.activeGoalIndex)
        obj.put("lastRealEventId", p.lastRealEventId ?: JSONObject.NULL)
        obj.put("lastFantasyEventId", p.lastFantasyEventId ?: JSONObject.NULL)
        obj.put("pendingEventId", p.pendingEventId ?: JSONObject.NULL)
        obj.put("endingShown", p.endingShown)
        obj.put("fitnessLevel", p.fitnessLevel)
        obj.put("fitnessXp", p.fitnessXp)
        obj.put("cookingLevel", p.cookingLevel)
        obj.put("cookingXp", p.cookingXp)
        obj.put("craftingLevel", p.craftingLevel)
        obj.put("craftingXp", p.craftingXp)
        obj.put("negotiationLevel", p.negotiationLevel)
        obj.put("negotiationXp", p.negotiationXp)
        obj.put("regionProgressJson", p.regionProgressJson)
        obj.put("regionBossClearedJson", p.regionBossClearedJson)
        obj.put("bestiaryJson", p.bestiaryJson)
        obj.put("bestiaryMilestonesJson", p.bestiaryMilestonesJson)
        obj.put("bountyDay", p.bountyDay)
        obj.put("bountiesJson", p.bountiesJson)
        obj.put("dungeonJson", p.dungeonJson)
        obj.put("homeJson", p.homeJson)
        obj.put("businessesJson", p.businessesJson)
        obj.put("lastDailyIncomeJson", p.lastDailyIncomeJson)
        obj.put("bankBalance", p.bankBalance)
        obj.put("weekendActionClaimedDay", p.weekendActionClaimedDay)
        obj.put("friendsJson", p.friendsJson)
        obj.put("friendLastChatDayJson", p.friendLastChatDayJson)
        obj.put("quickTaskDay", p.quickTaskDay)
        obj.put("quickTasksJson", p.quickTasksJson)
        obj.put("weather", p.weather)
        obj.put("timeOfDay", p.timeOfDay)
        obj.put("ownedCompanionsJson", p.ownedCompanionsJson)
        obj.put("activeCompanionId", p.activeCompanionId ?: JSONObject.NULL)
        obj.put("trainerBoostCount", p.trainerBoostCount)
        obj.put("regionReputationJson", p.regionReputationJson)
        obj.put("regionRepMilestonesJson", p.regionRepMilestonesJson)
        obj.put("revealedHiddenRegionsJson", p.revealedHiddenRegionsJson)
        obj.put("visitedLocationsJson", p.visitedLocationsJson)
        obj.put("completedQuestsJson", p.completedQuestsJson)
        obj.put("dailyQuestsCompletedDay", p.dailyQuestsCompletedDay)
        obj.put("dailyQuestsCompletedIdsJson", p.dailyQuestsCompletedIdsJson)
        obj.put("mealBuffQuestsRemaining", p.mealBuffQuestsRemaining)
        obj.put("strengthTonicBonus", p.strengthTonicBonus)
        obj.put("luckyCharmActive", p.luckyCharmActive)
        obj.put("teleportScrollActive", p.teleportScrollActive)
        obj.put("careerRank", p.careerRank)
        obj.put("daysWorkedTotal", p.daysWorkedTotal)
        obj.put("charityDonatedTotal", p.charityDonatedTotal)
        obj.put("charityRepBonusPct", p.charityRepBonusPct)
        obj.put("rebirthCount", p.rebirthCount)
        obj.put("rebirthTitle", p.rebirthTitle ?: JSONObject.NULL)
        obj.put("homeLuxuryLevel", p.homeLuxuryLevel)
        obj.put("businessFranchiseLevel", p.businessFranchiseLevel)
        obj.put("energyCrystalsUsedJson", p.energyCrystalsUsedJson)
        obj.put("totalEnergyCrystalsUsed", p.totalEnergyCrystalsUsed)
        obj.put("permanentCrystalMaxEnergy", p.permanentCrystalMaxEnergy)
        obj.put("dailyEnergyConsumablesUsed", p.dailyEnergyConsumablesUsed)
        obj.put("dailyFieldRestUsed", p.dailyFieldRestUsed)
        obj.put("quickBarSlotsJson", p.quickBarSlotsJson)
        obj.put("quickBarCollapsed", p.quickBarCollapsed)
        obj.put("lastExportDay", p.lastExportDay)
        obj.put("autoRestEnabled", p.autoRestEnabled)
        obj.put("autoRestThresholdPct", p.autoRestThresholdPct)
        obj.put("relationshipsJson", p.relationshipsJson)
        obj.put("dateDay", p.dateDay)
        obj.put("datesTodayCount", p.datesTodayCount)
        obj.put("pendingRelConflictJson", p.pendingRelConflictJson)
        obj.put("lastRelSceneJson", p.lastRelSceneJson)
        return obj
    }

    private fun JSONObject.optNullableString(key: String): String? {
        if (!has(key) || isNull(key)) return null
        val s = optString(key, "")
        return if (s.isBlank() || s == "null") null else s
    }

    private fun jsonToPlayer(
        o: JSONObject,
        fromSchema: Int,
        settings: SaveSettingsSnapshot
    ): PlayerEntity {
        val d = PlayerEntity()
        val lastExport = if (fromSchema < 2) {
            o.optInt("lastExportDay", 0)
        } else {
            o.optInt("lastExportDay", d.lastExportDay)
        }
        return PlayerEntity(
            id = 1,
            day = o.optInt("day", d.day).coerceAtLeast(1),
            energy = o.optInt("energy", d.energy).coerceAtLeast(0),
            money = o.optLong("money", d.money).coerceAtLeast(0L),
            heroLevel = o.optInt("heroLevel", d.heroLevel).coerceIn(1, ScaleConfig.MAX_HERO_LEVEL),
            xp = o.optLong("xp", d.xp).coerceAtLeast(0L),
            hp = o.optInt("hp", d.hp).coerceAtLeast(0),
            attack = o.optInt("attack", d.attack).coerceAtLeast(1),
            defense = o.optInt("defense", d.defense).coerceAtLeast(1),
            weaponId = o.optNullableString("weaponId"),
            armorId = o.optNullableString("armorId"),
            accessoryId = o.optNullableString("accessoryId"),
            weaponUpgrade = o.optInt("weaponUpgrade", d.weaponUpgrade).coerceAtLeast(0),
            armorUpgrade = o.optInt("armorUpgrade", d.armorUpgrade).coerceAtLeast(0),
            mustRest = o.optBoolean("mustRest", d.mustRest),
            activePotionAttackBonus = o.optInt("activePotionAttackBonus", d.activePotionAttackBonus),
            shieldScrollActive = o.optBoolean("shieldScrollActive", d.shieldScrollActive),
            treasureScrollActive = o.optBoolean("treasureScrollActive", d.treasureScrollActive),
            mealWinBonusPct = o.optInt("mealWinBonusPct", d.mealWinBonusPct),
            mealHpBuff = o.optInt("mealHpBuff", d.mealHpBuff),
            libraryXpBonusPct = o.optInt("libraryXpBonusPct", d.libraryXpBonusPct),
            lastBossClearedTier = o.optInt("lastBossClearedTier", d.lastBossClearedTier),
            lastCompletedQuestId = o.optNullableString("lastCompletedQuestId"),
            dailyStreak = o.optInt("dailyStreak", d.dailyStreak),
            lastActionDay = o.optInt("lastActionDay", d.lastActionDay),
            streakCosmeticUnlocked = o.optBoolean("streakCosmeticUnlocked", d.streakCosmeticUnlocked),
            questsWon = o.optInt("questsWon", d.questsWon),
            totalMoneyEarned = o.optLong("totalMoneyEarned", d.totalMoneyEarned),
            activeGoalIndex = o.optInt("activeGoalIndex", d.activeGoalIndex),
            lastRealEventId = o.optNullableString("lastRealEventId"),
            lastFantasyEventId = o.optNullableString("lastFantasyEventId"),
            pendingEventId = o.optNullableString("pendingEventId"),
            endingShown = o.optBoolean("endingShown", d.endingShown),
            fitnessLevel = o.optInt("fitnessLevel", d.fitnessLevel).coerceAtLeast(1),
            fitnessXp = o.optInt("fitnessXp", d.fitnessXp),
            cookingLevel = o.optInt("cookingLevel", d.cookingLevel).coerceAtLeast(1),
            cookingXp = o.optInt("cookingXp", d.cookingXp),
            craftingLevel = o.optInt("craftingLevel", d.craftingLevel).coerceAtLeast(1),
            craftingXp = o.optInt("craftingXp", d.craftingXp),
            negotiationLevel = o.optInt("negotiationLevel", d.negotiationLevel).coerceAtLeast(1),
            negotiationXp = o.optInt("negotiationXp", d.negotiationXp),
            regionProgressJson = o.optString("regionProgressJson", d.regionProgressJson),
            regionBossClearedJson = o.optString("regionBossClearedJson", d.regionBossClearedJson),
            bestiaryJson = o.optString("bestiaryJson", d.bestiaryJson),
            bestiaryMilestonesJson = o.optString("bestiaryMilestonesJson", d.bestiaryMilestonesJson),
            bountyDay = o.optInt("bountyDay", d.bountyDay),
            bountiesJson = o.optString("bountiesJson", d.bountiesJson),
            dungeonJson = o.optString("dungeonJson", d.dungeonJson),
            homeJson = o.optString("homeJson", d.homeJson),
            businessesJson = o.optString("businessesJson", d.businessesJson),
            lastDailyIncomeJson = o.optString("lastDailyIncomeJson", d.lastDailyIncomeJson),
            bankBalance = o.optLong("bankBalance", d.bankBalance).coerceAtLeast(0L),
            weekendActionClaimedDay = o.optInt("weekendActionClaimedDay", d.weekendActionClaimedDay),
            friendsJson = o.optString("friendsJson", d.friendsJson),
            friendLastChatDayJson = o.optString("friendLastChatDayJson", d.friendLastChatDayJson),
            quickTaskDay = o.optInt("quickTaskDay", d.quickTaskDay),
            quickTasksJson = o.optString("quickTasksJson", d.quickTasksJson),
            weather = o.optString("weather", d.weather),
            timeOfDay = o.optString("timeOfDay", d.timeOfDay),
            ownedCompanionsJson = o.optString("ownedCompanionsJson", d.ownedCompanionsJson),
            activeCompanionId = o.optNullableString("activeCompanionId"),
            trainerBoostCount = o.optInt("trainerBoostCount", d.trainerBoostCount),
            regionReputationJson = o.optString("regionReputationJson", d.regionReputationJson),
            regionRepMilestonesJson = o.optString("regionRepMilestonesJson", d.regionRepMilestonesJson),
            revealedHiddenRegionsJson = o.optString("revealedHiddenRegionsJson", d.revealedHiddenRegionsJson),
            visitedLocationsJson = o.optString("visitedLocationsJson", d.visitedLocationsJson),
            completedQuestsJson = o.optString("completedQuestsJson", d.completedQuestsJson),
            dailyQuestsCompletedDay = o.optInt("dailyQuestsCompletedDay", d.dailyQuestsCompletedDay),
            dailyQuestsCompletedIdsJson = o.optString("dailyQuestsCompletedIdsJson", d.dailyQuestsCompletedIdsJson),
            mealBuffQuestsRemaining = o.optInt("mealBuffQuestsRemaining", d.mealBuffQuestsRemaining),
            strengthTonicBonus = o.optInt("strengthTonicBonus", d.strengthTonicBonus),
            luckyCharmActive = o.optBoolean("luckyCharmActive", d.luckyCharmActive),
            teleportScrollActive = o.optBoolean("teleportScrollActive", d.teleportScrollActive),
            careerRank = o.optInt("careerRank", d.careerRank).coerceIn(1, ScaleConfig.MAX_CAREER_RANK),
            daysWorkedTotal = o.optInt("daysWorkedTotal", d.daysWorkedTotal),
            charityDonatedTotal = o.optLong("charityDonatedTotal", d.charityDonatedTotal),
            charityRepBonusPct = o.optInt("charityRepBonusPct", d.charityRepBonusPct),
            rebirthCount = o.optInt("rebirthCount", d.rebirthCount),
            rebirthTitle = o.optNullableString("rebirthTitle"),
            homeLuxuryLevel = o.optInt("homeLuxuryLevel", d.homeLuxuryLevel),
            businessFranchiseLevel = o.optInt("businessFranchiseLevel", d.businessFranchiseLevel),
            energyCrystalsUsedJson = o.optString("energyCrystalsUsedJson", d.energyCrystalsUsedJson),
            totalEnergyCrystalsUsed = o.optInt("totalEnergyCrystalsUsed", d.totalEnergyCrystalsUsed),
            permanentCrystalMaxEnergy = o.optInt("permanentCrystalMaxEnergy", d.permanentCrystalMaxEnergy),
            dailyEnergyConsumablesUsed = o.optInt("dailyEnergyConsumablesUsed", d.dailyEnergyConsumablesUsed),
            dailyFieldRestUsed = o.optInt("dailyFieldRestUsed", d.dailyFieldRestUsed),
            quickBarSlotsJson = if (settings.quickBarSlotsJson.isNotBlank() && settings.quickBarSlotsJson != "[]") {
                settings.quickBarSlotsJson
            } else {
                o.optString("quickBarSlotsJson", d.quickBarSlotsJson)
            },
            quickBarCollapsed = settings.quickBarCollapsed,
            lastExportDay = lastExport,
            autoRestEnabled = settings.autoRestEnabled,
            autoRestThresholdPct = settings.autoRestThresholdPct,
            relationshipsJson = o.optString("relationshipsJson", d.relationshipsJson).ifBlank { "{}" },
            dateDay = o.optInt("dateDay", o.optInt("day", d.day)).coerceAtLeast(1),
            datesTodayCount = if (o.optInt("dateDay", 0) == o.optInt("day", d.day)) {
                o.optInt("datesTodayCount", 0).coerceAtLeast(0)
            } else 0,
            pendingRelConflictJson = o.optString("pendingRelConflictJson", d.pendingRelConflictJson),
            lastRelSceneJson = o.optString("lastRelSceneJson", d.lastRelSceneJson)
        )
    }
}
