package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class CreatePasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(newPassword: String, confirmPassword: String): Resource<Unit> {
        if (newPassword.isEmpty()) {
            return Resource.Error("Please enter a password.")
        }
        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            return Resource.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }
        if (newPassword != confirmPassword) {
            return Resource.Error("Passwords do not match.")
        }
        return authRepository.createPasswordForCurrentUser(newPassword)
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
