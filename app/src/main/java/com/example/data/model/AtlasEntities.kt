package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val role: String, // "user" or "model"
    val text: String,
    val imagePath: String? = null, // Store reference to captured image URI if any
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "memories")
data class Memory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String, // "Personal Info", "Skills", "Goals", "Interests", "General"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "goals")
data class Goal(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // "Health", "Career", "Learning", "Personal", "Other"
    val targetValue: Float = 100f,
    val currentValue: Float = 0f,
    val dueDate: String = "",
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "achievements")
data class Achievement(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String,
    val category: String, // "Chat", "Goal", "Memory", "System"
    val timestamp: Long = System.currentTimeMillis()
)
