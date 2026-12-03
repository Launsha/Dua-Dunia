package com.duadunia.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.duadunia.app.data.model.BackupEntity
import com.duadunia.app.data.model.BattleHistoryEntity
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity

@Database(
    entities = [
        PlayerEntity::class,
        ItemEntity::class,
        InventoryEntity::class,
        GameLogEntity::class,
        BattleHistoryEntity::class,
        BackupEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class DuaDuniaDatabase : RoomDatabase() {
    abstract fun dao(): DuaDuniaDao

    companion object {
        @Volatile
        private var INSTANCE: DuaDuniaDatabase? = null

        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN dailyStreak INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN lastActionDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN streakCosmeticUnlocked INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN questsWon INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN totalMoneyEarned INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN activeGoalIndex INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN lastRealEventId TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN lastFantasyEventId TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN pendingEventId TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN endingShown INTEGER NOT NULL DEFAULT 0")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `battle_history` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `day` INTEGER NOT NULL,
                        `questName` TEXT NOT NULL,
                        `enemies` TEXT NOT NULL,
                        `won` INTEGER NOT NULL,
                        `damageTaken` INTEGER NOT NULL,
                        `xpGained` INTEGER NOT NULL,
                        `lootSummary` TEXT NOT NULL,
                        `timestamp` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN accessoryId TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN shieldScrollActive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN treasureScrollActive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN lastCompletedQuestId TEXT")

                db.execSQL("ALTER TABLE items ADD COLUMN requiredLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE items ADD COLUMN effectType TEXT NOT NULL DEFAULT 'NONE'")
                db.execSQL("ALTER TABLE items ADD COLUMN effectValue INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE items ADD COLUMN equipSlot TEXT")
                db.execSQL("ALTER TABLE items ADD COLUMN description TEXT NOT NULL DEFAULT ''")
            }
        }

        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN weaponUpgrade INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN armorUpgrade INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN mealWinBonusPct INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN mealHpBuff INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN libraryXpBonusPct INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN fitnessLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN fitnessXp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN cookingLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN cookingXp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN craftingLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN craftingXp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN negotiationLevel INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN negotiationXp INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN regionProgressJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN regionBossClearedJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN bestiaryJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN bestiaryMilestonesJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN bountyDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN bountiesJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN dungeonJson TEXT NOT NULL DEFAULT '{}'")
            }
        }

        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN homeJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN businessesJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN lastDailyIncomeJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player ADD COLUMN bankBalance INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN weekendActionClaimedDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN friendsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN friendLastChatDayJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN quickTaskDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN quickTasksJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN weather TEXT NOT NULL DEFAULT 'CLEAR'")
                db.execSQL("ALTER TABLE player ADD COLUMN timeOfDay TEXT NOT NULL DEFAULT 'DAY'")
                db.execSQL("ALTER TABLE player ADD COLUMN ownedCompanionsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN activeCompanionId TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN trainerBoostCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN regionReputationJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN regionRepMilestonesJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN revealedHiddenRegionsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN visitedLocationsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN completedQuestsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN dailyQuestsCompletedDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN dailyQuestsCompletedIdsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN mealBuffQuestsRemaining INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN strengthTonicBonus INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN luckyCharmActive INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN teleportScrollActive INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE items ADD COLUMN rarity TEXT NOT NULL DEFAULT 'COMMON'")
                db.execSQL("ALTER TABLE items ADD COLUMN setId TEXT")
            }
        }

        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN careerRank INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN daysWorkedTotal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN charityDonatedTotal INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN charityRepBonusPct INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN rebirthCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN rebirthTitle TEXT")
                db.execSQL("ALTER TABLE player ADD COLUMN homeLuxuryLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN businessFranchiseLevel INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN energyCrystalsUsedJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN totalEnergyCrystalsUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN permanentCrystalMaxEnergy INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN dailyEnergyConsumablesUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN dailyFieldRestUsed INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN quickBarSlotsJson TEXT NOT NULL DEFAULT '[]'")
                db.execSQL("ALTER TABLE player ADD COLUMN quickBarCollapsed INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE items ADD COLUMN tier INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE items ADD COLUMN crystalTier INTEGER")
                db.execSQL("ALTER TABLE items ADD COLUMN affix TEXT")
            }
        }

        val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN lastExportDay INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN autoRestEnabled INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN autoRestThresholdPct INTEGER NOT NULL DEFAULT 35")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `internal_backups` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `kind` TEXT NOT NULL,
                        `day` INTEGER NOT NULL,
                        `heroLevel` INTEGER NOT NULL,
                        `tier` INTEGER NOT NULL,
                        `money` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL,
                        `payloadJson` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE player ADD COLUMN relationshipsJson TEXT NOT NULL DEFAULT '{}'")
                db.execSQL("ALTER TABLE player ADD COLUMN dateDay INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE player ADD COLUMN datesTodayCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE player ADD COLUMN pendingRelConflictJson TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE player ADD COLUMN lastRelSceneJson TEXT NOT NULL DEFAULT ''")
            }
        }

        fun getInstance(context: Context): DuaDuniaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuaDuniaDatabase::class.java,
                    "dua_dunia.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
