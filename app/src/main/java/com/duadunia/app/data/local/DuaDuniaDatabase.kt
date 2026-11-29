package com.duadunia.app.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.duadunia.app.data.model.GameLogEntity
import com.duadunia.app.data.model.InventoryEntity
import com.duadunia.app.data.model.ItemEntity
import com.duadunia.app.data.model.PlayerEntity

@Database(
    entities = [
        PlayerEntity::class,
        ItemEntity::class,
        InventoryEntity::class,
        GameLogEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class DuaDuniaDatabase : RoomDatabase() {
    abstract fun dao(): DuaDuniaDao

    companion object {
        @Volatile
        private var INSTANCE: DuaDuniaDatabase? = null

        fun getInstance(context: Context): DuaDuniaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    DuaDuniaDatabase::class.java,
                    "dua_dunia.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
