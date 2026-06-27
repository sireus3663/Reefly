package com.example.reefly.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderPhone: String,
    val receiverPhone: String,
    val text: String,
    val timestamp: Long = System.currentTimeMillis()
)
