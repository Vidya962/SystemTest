package com.myproject.systemtest.data.mapper

import com.myproject.systemtest.data.model.User
import com.myproject.systemtest.data.model.UserDto

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    username = username,
    email = email,
    phone = phone,
    isFavorite = false
)
