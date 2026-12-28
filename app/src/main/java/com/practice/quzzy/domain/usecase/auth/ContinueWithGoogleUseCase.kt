package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class ContinueWithGoogleUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        idToken: String,
        expectedRole: UserRole
    ): Resource<User> {
        if (idToken.isBlank()) {
            return Resource.Error("Google authentication token is missing. Please try again.")
        }
        return authRepository.continueWithGoogle(idToken, expectedRole)
    }
}
