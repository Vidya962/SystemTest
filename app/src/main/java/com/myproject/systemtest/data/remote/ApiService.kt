package com.myproject.systemtest.data.remote

import com.myproject.systemtest.data.model.UserDto
import retrofit2.http.GET

interface ApiService {
    @GET("users")
    suspend fun getUsers(): List<UserDto>
}
