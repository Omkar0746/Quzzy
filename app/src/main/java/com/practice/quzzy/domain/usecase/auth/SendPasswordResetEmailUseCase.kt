package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class SendPasswordResetEmailUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Resource<Unit> {
        val trimmed = email.trim()
        if (trimmed.isBlank()) {
            return Resource.Error("No email address found for this account.")
        }
        return authRepository.sendPasswordResetEmail(trimmed)
    }
}
