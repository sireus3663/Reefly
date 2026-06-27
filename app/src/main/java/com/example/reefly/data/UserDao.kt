package com.example.reefly.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(user: User)

    @Query("SELECT * FROM users WHERE phone = :phone LIMIT 1")
    suspend fun getUser(phone: String): User?

    @Query("SELECT EXISTS(SELECT 1 FROM users WHERE phone = :phone)")
    suspend fun userExists(phone: String): Boolean

    @Query("SELECT * FROM users WHERE phone LIKE '%' || :query || '%' AND phone != :myPhone ORDER BY name")
    suspend fun searchUsers(query: String, myPhone: String): List<User>

    @Query("""
        SELECT * FROM users WHERE phone IN (
            SELECT DISTINCT senderPhone FROM messages WHERE receiverPhone = :phone
            UNION
            SELECT DISTINCT receiverPhone FROM messages WHERE senderPhone = :phone
        ) ORDER BY name
    """)
    suspend fun getContacts(phone: String): List<User>
}
