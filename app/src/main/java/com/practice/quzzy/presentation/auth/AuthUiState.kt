package com.practice.quzzy.presentation.auth

import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole

data class AuthUiState(
    val selectedRole: UserRole = UserRole.USER,
    val name: String = "",
    val email: String = "",
    val mobileNumber: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val isCheckingSession: Boolean = true,
    val isFirebaseConfigured: Boolean = true,
    val errorMessage: String? = null,
    val successMessage: String? = null,
    val registrationCompleted: Boolean = false,
    val currentUser: User? = null
)
