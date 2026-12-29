package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class ChangePasswordUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        currentPassword: String,
        newPassword: String,
        confirmPassword: String
    ): Resource<Unit> {
        if (currentPassword.isEmpty()) {
            return Resource.Error("Please enter your current password.")
        }
        if (newPassword.isEmpty()) {
            return Resource.Error("Please enter a new password.")
        }
        if (newPassword.length < MIN_PASSWORD_LENGTH) {
            return Resource.Error("New password must be at least $MIN_PASSWORD_LENGTH characters.")
        }
        if (newPassword == currentPassword) {
            return Resource.Error("New password must be different from your current password.")
        }
        if (newPassword != confirmPassword) {
            return Resource.Error("New passwords do not match.")
        }
        return authRepository.changePassword(currentPassword, newPassword)
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
    }
}
