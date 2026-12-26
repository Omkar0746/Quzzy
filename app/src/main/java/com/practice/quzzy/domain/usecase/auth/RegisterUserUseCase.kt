package com.practice.quzzy.domain.usecase.auth

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import javax.inject.Inject

class RegisterUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        name: String,
        email: String,
        mobileNumber: String,
        password: String,
        confirmPassword: String,
        role: UserRole
    ): Resource<User> {
        val trimmedName = name.trim()
        val trimmedEmail = email.trim()
        val digitsOnlyMobile = mobileNumber.filter { it.isDigit() }

        if (trimmedName.length < 2) {
            return Resource.Error("Please enter your full name.")
        }
        if (trimmedEmail.isBlank() || !EMAIL_REGEX.matches(trimmedEmail)) {
            return Resource.Error("Please enter a valid email address.")
        }
        if (digitsOnlyMobile.length !in MIN_MOBILE_DIGITS..MAX_MOBILE_DIGITS) {
            return Resource.Error("Please enter a valid mobile number ($MIN_MOBILE_DIGITS–$MAX_MOBILE_DIGITS digits).")
        }
        if (password.length < MIN_PASSWORD_LENGTH) {
            return Resource.Error("Password must be at least $MIN_PASSWORD_LENGTH characters.")
        }
        if (password != confirmPassword) {
            return Resource.Error("Passwords do not match.")
        }
        return authRepository.registerAccount(
            name = trimmedName,
            email = trimmedEmail,
            mobileNumber = digitsOnlyMobile,
            password = password,
            role = role
        )
    }

    private companion object {
        const val MIN_PASSWORD_LENGTH = 6
        const val MIN_MOBILE_DIGITS = 10
        const val MAX_MOBILE_DIGITS = 15
        val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
