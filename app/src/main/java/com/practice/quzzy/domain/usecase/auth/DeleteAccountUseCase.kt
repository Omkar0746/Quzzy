package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class DeleteAccountUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(password: String): Resource<Unit> {
        if (password.isBlank()) {
            return Resource.Error("Please enter your password to confirm account deletion.")
        }
        return authRepository.deleteAccount(password)
    }
}
