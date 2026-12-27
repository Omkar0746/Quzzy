package com.practice.quzzy.data.mapper

import com.practice.quzzy.data.remote.dto.UserDto
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole

fun UserDto.toDomain(): User = User(
    id = id,
    name = name,
    email = email,
    mobileNumber = mobileNumber,
    role = UserRole.fromValue(role),
    adminId = adminId,
    photoBase64 = photoBase64,
    createdAt = createdAt
)

fun User.toDto(): UserDto = UserDto(
    id = id,
    name = name,
    email = email,
    mobileNumber = mobileNumber,
    role = role.value,
    adminId = adminId,
    photoBase64 = photoBase64,
    createdAt = createdAt
)
