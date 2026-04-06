package com.myproject.systemtest.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface UserDao {
    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(users: List<UserEntity>)

    @Query("UPDATE users SET isFavorite = :isFavorite WHERE id = :userId")
    suspend fun updateFavorite(userId: Int, isFavorite: Boolean)

    @Query("SELECT id FROM users WHERE isFavorite = 1")
    suspend fun getFavoriteIds(): List<Int>

    @Query("UPDATE users SET viewedAt = :viewedAt WHERE id = :userId")
    suspend fun updateViewedAt(userId: Int, viewedAt: Long)

    @Query("SELECT * FROM users WHERE viewedAt > 0 ORDER BY viewedAt DESC LIMIT :limit")
    suspend fun getRecentlyViewed(limit: Int): List<UserEntity>
}
