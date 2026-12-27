package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateProfilePhotoUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        userId: String,
        photoBase64: String?
    ): Resource<User> {
        if (userId.isBlank()) {
            return Resource.Error("Invalid user session.")
        }
        if (photoBase64 != null && photoBase64.length > MAX_PHOTO_BASE64_LENGTH) {
            return Resource.Error("Selected image is too large. Please pick another image.")
        }
        return authRepository.updateProfilePhoto(userId, photoBase64)
    }

    private companion object {
        const val MAX_PHOTO_BASE64_LENGTH = 280_000
    }
}
