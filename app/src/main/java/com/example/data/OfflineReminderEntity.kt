package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "offline_reminders")
data class OfflineReminderEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val details: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val category: String = "Task"
)
