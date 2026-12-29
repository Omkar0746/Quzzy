package com.practice.quzzy.domain.repository

import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    /**
     * Emits the currently signed-in [User] (with role loaded from Firestore),
     * or null when signed out.
     */
    fun observeCurrentUser(): Flow<User?>

    /**
     * Authenticates using email & password and verifies that the account's role
     * matches [expectedRole].
     */
    suspend fun signIn(
        email: String,
        password: String,
        expectedRole: UserRole
    ): Resource<User>

    /**
     * Creates a new account for the requested [role] ([UserRole.ADMIN] or [UserRole.USER]),
     * stores its profile in Firestore (generating a unique `adminId` for admins),
     * and signs out immediately so the user is routed back to the Login screen.
     */
    suspend fun registerAccount(
        name: String,
        email: String,
        mobileNumber: String,
        password: String,
        role: UserRole
    ): Resource<User>

    /**
     * Authenticates an existing account or registers a new account using a Google ID token,
     * scoped to [expectedRole]. Returns an error if an existing account belongs to the other role.
     */
    suspend fun continueWithGoogle(
        idToken: String,
        expectedRole: UserRole
    ): Resource<User>

    /**
     * Generates and persists a unique `adminId` for an existing admin account that does not have one yet.
     */
    suspend fun ensureAdminId(userId: String): Resource<String>

    suspend fun updateProfile(
        userId: String,
        name: String,
        mobileNumber: String
    ): Resource<User>

    suspend fun updateProfilePhoto(
        userId: String,
        photoBase64: String?
    ): Resource<User>

    suspend fun sendPasswordResetEmail(email: String): Resource<Unit>

    suspend fun hasPasswordProvider(): Boolean

    suspend fun createPasswordForCurrentUser(newPassword: String): Resource<Unit>

    suspend fun changePassword(currentPassword: String, newPassword: String): Resource<Unit>

    suspend fun deleteAccount(password: String): Resource<Unit>

    suspend fun getCurrentUser(): Resource<User?>

    suspend fun signOut()
}
