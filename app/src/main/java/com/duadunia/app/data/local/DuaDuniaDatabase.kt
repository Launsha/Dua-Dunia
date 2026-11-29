package com.duadunia.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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
        BattleHistoryEntity::class
    ],
    version = 2,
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

        fun getInstance(context: Context): DuaDuniaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuaDuniaDatabase::class.java,
                    "dua_dunia.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
