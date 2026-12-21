package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val role: String, // "user", "model", "system"
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val modelUsed: String = "gemini-2.0-flash",
    val language: String = "English", // "English", "Hindi", "Hinglish", "Code"
    val isVoice: Boolean = false,
    val isCodeBlock: Boolean = false,
    val hasScreenData: Boolean = false
)
