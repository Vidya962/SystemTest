package com.myproject.systemtest.data.repository

import com.myproject.systemtest.data.local.UserDao
import com.myproject.systemtest.data.mapper.toDomain
import com.myproject.systemtest.data.mapper.toEntity
import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.data.remote.ApiService
import com.myproject.systemtest.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

class UserRepositoryImpl @Inject constructor(
    private val apiService: ApiService,
    private val userDao: UserDao
) : UserRepository {

    override suspend fun getUsers(forceRefresh: Boolean): Result<List<User>> = withContext(Dispatchers.IO) {
        try {
            if (forceRefresh) {
                val fresh = apiService.getUsers().map { it.toDomain() }
                val favoriteIds = userDao.getFavoriteIds().toSet()
                val recentlyViewedMap = userDao.getRecentlyViewed(limit = 50).associateBy { it.id }
                val merged = fresh.map { user ->
                    user.copy(
                        isFavorite = favoriteIds.contains(user.id),
                        viewedAt = recentlyViewedMap[user.id]?.viewedAt ?: 0L
                    )
                }
                userDao.insertAll(merged.map { it.toEntity() })
                return@withContext Result.success(merged)
            }

            val cached = userDao.getAllUsers()
            if (cached.isNotEmpty()) {
                return@withContext Result.success(cached.map { it.toDomain() })
            }

            val remote = apiService.getUsers().map { it.toDomain() }
            userDao.insertAll(remote.map { it.toEntity() })
            Result.success(remote)
        } catch (e: IOException) {
            val cached = userDao.getAllUsers()
            if (cached.isNotEmpty()) Result.success(cached.map { it.toDomain() }) else Result.failure(e)
        } catch (e: Exception) {
            val cached = userDao.getAllUsers()
            if (cached.isNotEmpty()) Result.success(cached.map { it.toDomain() }) else Result.failure(e)
        }
    }

    override suspend fun toggleFavorite(userId: Int, isFavorite: Boolean): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            userDao.updateFavorite(userId, isFavorite)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun markAsViewed(userId: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            userDao.updateViewedAt(userId, System.currentTimeMillis())
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
