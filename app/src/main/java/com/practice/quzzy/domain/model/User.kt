package com.practice.quzzy.domain.model

data class User(
    val id: String,
    val name: String,
    val email: String,
    val mobileNumber: String = "",
    val role: UserRole,
    val adminId: String? = null,
    val photoBase64: String? = null,
    val createdAt: Long = 0L
)
