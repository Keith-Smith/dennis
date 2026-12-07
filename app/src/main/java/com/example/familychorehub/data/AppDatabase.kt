package com.example.familychorehub.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ChoreEntity::class,
        SubTaskEntity::class,
        FamilyMemberEntity::class,
        ChoreZoneEntity::class,
        FamilySettingsEntity::class,
        ModeCheckInEntity::class,
        CashTagEntity::class,
        SafeMealEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun choreDao(): ChoreDao
    abstract fun subTaskDao(): SubTaskDao
    abstract fun familyDao(): FamilyDao
    abstract fun zoneDao(): ZoneDao
    abstract fun settingsDao(): SettingsDao
    abstract fun dennisDao(): DennisDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "family_chore_hub.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
