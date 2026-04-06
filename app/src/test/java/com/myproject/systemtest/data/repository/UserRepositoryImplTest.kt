package com.myproject.systemtest.data.repository

import com.myproject.systemtest.data.local.UserDao
import com.myproject.systemtest.data.model.UserDto
import com.myproject.systemtest.data.remote.ApiService
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

class UserRepositoryImplTest {

    private val apiService: ApiService = mock()
    private val userDao: UserDao = mock()
    private val repository = UserRepositoryImpl(apiService, userDao)

    @Test
    fun getUsers_returnsSuccess_whenApiReturnsData() = runBlocking {
        whenever(userDao.getAllUsers()).thenReturn(emptyList())
        whenever(userDao.getFavoriteIds()).thenReturn(emptyList())
        whenever(userDao.getRecentlyViewed(50)).thenReturn(emptyList())
        whenever(apiService.getUsers()).thenReturn(
            listOf(
                UserDto(
                    id = 1,
                    name = "Leanne Graham",
                    username = "Bret",
                    email = "leanne@example.com",
                    phone = "1-770-736-8031"
                )
            )
        )

        val result = repository.getUsers(forceRefresh = true)
        assertTrue(result.isSuccess)
    }
}
