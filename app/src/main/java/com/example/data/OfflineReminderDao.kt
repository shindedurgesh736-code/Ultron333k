package com.example.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OfflineReminderDao {

    @Query("SELECT * FROM offline_reminders ORDER BY timestamp DESC")
    fun getAllReminders(): Flow<List<OfflineReminderEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminder(reminder: OfflineReminderEntity): Long

    @Update
    suspend fun updateReminder(reminder: OfflineReminderEntity)

    @Delete
    suspend fun deleteReminder(reminder: OfflineReminderEntity)

    @Query("DELETE FROM offline_reminders WHERE id = :id")
    suspend fun deleteById(id: Long)
}
