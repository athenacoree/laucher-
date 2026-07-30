package com.cuban.sirilauncher.db

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface ChatDao {
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC")
    fun getAllMessagesFlow(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity): Long

    @Query("DELETE FROM chat_messages")
    suspend fun clearHistory()
}

@Dao
interface WidgetLayoutDao {
    @Query("SELECT * FROM widget_layouts")
    fun getAllLayoutsFlow(): Flow<List<WidgetLayoutEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLayouts(layouts: List<WidgetLayoutEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLayout(layout: WidgetLayoutEntity)

    @Delete
    suspend fun deleteLayout(layout: WidgetLayoutEntity)

    @Query("DELETE FROM widget_layouts")
    suspend fun clearLayouts()
}
