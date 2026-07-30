package com.cuban.sirilauncher.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sender: String, // "user", "assistant" (Siri), or "system"
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val promptTokens: Int = 0,
    val completionTokens: Int = 0,
    val source: String = "local", // "local" (CommandParser) or "openrouter"
    val mediaUri: String? = null, // URI of photos/videos suggested or retrieved
    val mediaType: String? = null // "image" or "video"
)

@Entity(tableName = "widget_layouts")
data class WidgetLayoutEntity(
    @PrimaryKey val id: String,
    val type: String, // "apps", "notifications", "quick_access", "map", "weather", "notes", "media_player", "calculator", "device_specs"
    val page: Int, // 0 for Page 1, 1 for Page 2
    val row: Int,
    val col: Int,
    val rowSpan: Int,
    val colSpan: Int
)
