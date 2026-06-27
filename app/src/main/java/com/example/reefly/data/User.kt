package com.example.reefly.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey val phone: String,
    val name: String,
    val lastName: String = "",
    val username: String = ""
)
