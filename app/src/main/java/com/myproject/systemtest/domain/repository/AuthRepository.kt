package com.myproject.systemtest.domain.repository

interface AuthRepository {
    fun isUserLoggedIn(): Boolean
    fun isEmailVerified(): Boolean

    suspend fun login(email: String, password: String): Result<Boolean>
    suspend fun signup(email: String, password: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    fun logout()
}
