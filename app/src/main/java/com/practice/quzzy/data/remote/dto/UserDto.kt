package com.practice.quzzy.data.remote.dto

import com.google.firebase.firestore.DocumentId

data class UserDto(
    @DocumentId
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val role: String = "USER",
    val adminId: String? = null,
    val photoBase64: String? = null,
    val createdAt: Long = 0L
)
