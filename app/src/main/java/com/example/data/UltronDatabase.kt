package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ChatMessageEntity::class, OfflineReminderEntity::class],
    version = 1,
    exportSchema = false
)
abstract class UltronDatabase : RoomDatabase() {

    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun offlineReminderDao(): OfflineReminderDao

    companion object {
        @Volatile
        private var INSTANCE: UltronDatabase? = null

        fun getDatabase(context: Context): UltronDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    UltronDatabase::class.java,
                    "ultron_brain_database.db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}
