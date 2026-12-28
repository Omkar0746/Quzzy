package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        expectedRole: UserRole
    ): Resource<User> {
        val trimmedEmail = email.trim()
        if (trimmedEmail.isBlank() || !EMAIL_REGEX.matches(trimmedEmail)) {
            return Resource.Error("Please enter a valid email address.")
        }
        if (password.isEmpty()) {
            return Resource.Error("Password is required.")
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Resource.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }
        return authRepository.signIn(trimmedEmail, password, expectedRole)
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
