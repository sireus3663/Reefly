package com.example.reefly.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface MessageDao {
    @Insert
    suspend fun send(message: Message)

    @Query("SELECT * FROM messages WHERE (senderPhone = :me AND receiverPhone = :them) OR (senderPhone = :them AND receiverPhone = :me) ORDER BY timestamp ASC")
    suspend fun getConversation(me: String, them: String): List<Message>

    @Query("SELECT * FROM messages WHERE (senderPhone = :me AND receiverPhone = :them) OR (senderPhone = :them AND receiverPhone = :me) ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLastMessage(me: String, them: String): Message?
}
