package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class UpdateProfileUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        userId: String,
        name: String,
        mobileNumber: String
    ): Resource<User> {
        if (userId.isBlank()) {
            return Resource.Error("Invalid user session.")
        }
        val trimmedName = name.trim()
        if (trimmedName.length < 2) {
            return Resource.Error("Name must be at least 2 characters.")
        }
        val digitsOnlyMobile = mobileNumber.filter { it.isDigit() }
        if (digitsOnlyMobile.length !in MIN_MOBILE_DIGITS..MAX_MOBILE_DIGITS) {
            return Resource.Error("Please enter a valid mobile number ($MIN_MOBILE_DIGITS–$MAX_MOBILE_DIGITS digits).")
        }
        return authRepository.updateProfile(
            userId = userId,
            name = trimmedName,
            mobileNumber = digitsOnlyMobile
        )
    }

    private companion object {
        const val MIN_MOBILE_DIGITS = 10
        const val MAX_MOBILE_DIGITS = 15
    }
}
