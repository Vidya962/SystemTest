package com.myproject.systemtest.data.mapper

import com.myproject.systemtest.data.local.UserEntity
import com.myproject.systemtest.data.model.User

fun UserEntity.toDomain(): User = User(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    isFavorite = isFavorite,
    viewedAt = viewedAt
)

fun User.toEntity(): UserEntity = UserEntity(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    isFavorite = isFavorite,
    viewedAt = viewedAt
)
