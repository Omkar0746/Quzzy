package com.practice.quzzy.domain.model

enum class UserRole(val value: String) {
    ADMIN("ADMIN"),
    USER("USER");

    companion object {
        fun fromValue(value: String?): UserRole =
            entries.firstOrNull { it.value.equals(value, ignoreCase = true) } ?: USER
    }
}
