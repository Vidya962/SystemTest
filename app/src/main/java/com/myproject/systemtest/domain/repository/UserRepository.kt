package com.myproject.systemtest.domain.repository

import com.myproject.systemtest.data.model.User

interface UserRepository {
    suspend fun getUsers(forceRefresh: Boolean = false): Result<List<User>>
    suspend fun toggleFavorite(userId: Int, isFavorite: Boolean): Result<Unit>
    suspend fun markAsViewed(userId: Int): Result<Unit>
}
