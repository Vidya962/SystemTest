package com.myproject.systemtest.data.model

data class User(
    val id: Int,
    val name: String,
    val username: String,
    val email: String,
    val phone: String,
    val isFavorite: Boolean = false,
    val viewedAt: Long = 0L
)
