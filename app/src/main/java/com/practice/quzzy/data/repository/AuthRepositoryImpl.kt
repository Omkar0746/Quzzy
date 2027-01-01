package com.practice.quzzy.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.practice.quzzy.core.common.AdminIdGenerator
import com.practice.quzzy.core.common.AppPreferences
import com.practice.quzzy.core.common.DispatchersProvider
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.constants.FirestoreConstants
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.data.mapper.toDomain
import com.practice.quzzy.data.remote.dto.UserDto
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.domain.repository.AuthRepository
import dagger.Lazy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: Lazy<FirebaseAuth>,
    private val firestore: Lazy<FirebaseFirestore>,
    private val firebaseConfigChecker: FirebaseConfigChecker,
    private val appPreferences: AppPreferences,
    private val dispatchers: DispatchersProvider
) : AuthRepository {

    /**
     * Suppresses intermediate AuthStateListener emissions during account registration,
     * since FirebaseAuth automatically signs in a newly created user before we sign them out
     * to return to the Login screen.
     */
    @Volatile
    private var isRegistering: Boolean = false

    /**
     * Triggers observeCurrentUser() to attach/refresh the Firestore snapshot listener
     * after flows where AuthStateListener events were suppressed (e.g. Google sign-in).
     */
    private val sessionRefreshTrigger = MutableStateFlow(0)

    override fun observeCurrentUser(): Flow<User?> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val auth = firebaseAuth.get()
        val db = firestore.get()
        var profileRegistration: ListenerRegistration? = null
        var attachedUid: String? = null

        fun attachForCurrentUser(forceReattach: Boolean = false) {
            if (isRegistering) return
            val firebaseUser = auth.currentUser
            if (firebaseUser == null) {
                profileRegistration?.remove()
                profileRegistration = null
                attachedUid = null
                appPreferences.clearCachedUser()
                trySend(null)
                return
            }

            val uid = firebaseUser.uid
            if (!forceReattach && attachedUid == uid && profileRegistration != null) {
                return
            }

            profileRegistration?.remove()
            profileRegistration = null
            attachedUid = uid

            // Immediately emit cached session metadata so cold starts (even offline or on slow
            // networks) keep already-logged-in users inside the app without flashing Login.
            val cachedUser = appPreferences.getCachedUser(uid)
            if (cachedUser != null) {
                trySend(cachedUser)
            }

            profileRegistration = db.collection(FirestoreConstants.USERS_COLLECTION)
                .document(uid)
                .addSnapshotListener { snapshot, error ->
                    if (isRegistering) return@addSnapshotListener
                    if (error != null) {
                        // Never kick a signed-in user back to Login on transient Firestore errors.
                        val fallback = appPreferences.getCachedUser(uid)
                        if (fallback != null) {
                            trySend(fallback)
                        }
                        return@addSnapshotListener
                    }

                    if (snapshot == null) return@addSnapshotListener

                    if (!snapshot.exists()) {
                        // Ignore empty cache snapshots on cold launch; only sign out if the
                        // server confirms the user document was deleted.
                        if (!snapshot.metadata.isFromCache) {
                            appPreferences.clearCachedUser()
                            trySend(null)
                        }
                        return@addSnapshotListener
                    }

                    val user = snapshot.toObject(UserDto::class.java)?.toDomain()
                    if (user != null) {
                        appPreferences.saveCachedUser(user)
                        trySend(user)
                    }
                }
        }

        val listener = FirebaseAuth.AuthStateListener {
            attachForCurrentUser(forceReattach = false)
        }

        auth.addAuthStateListener(listener)
        val refreshJob = launch {
            sessionRefreshTrigger.collect { tick ->
                if (tick > 0) {
                    attachForCurrentUser(forceReattach = true)
                }
            }
        }

        awaitClose {
            refreshJob.cancel()
            profileRegistration?.remove()
            auth.removeAuthStateListener(listener)
        }
    }

    override suspend fun signIn(
        email: String,
        password: String,
        expectedRole: UserRole
    ): Resource<User> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val auth = firebaseAuth.get()
            val result = auth.signInWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
                ?: return@withContext Resource.Error("Authentication failed. Please try again.")

            var user = fetchUserProfile(uid)
            if (user == null) {
                auth.signOut()
                return@withContext Resource.Error(
                    "User profile not found in database. Please contact your administrator."
                )
            }

            if (user.role != expectedRole) {
                auth.signOut()
                val roleLabel = expectedRole.name.lowercase().replaceFirstChar { it.uppercase() }
                return@withContext Resource.Error(
                    "This account does not have $roleLabel access. Please switch login mode."
                )
            }

            // Backfill a unique Admin ID for existing admin accounts created before this field existed.
            if (user.role == UserRole.ADMIN && user.adminId.isNullOrBlank()) {
                val ensured = ensureAdminId(uid)
                if (ensured is Resource.Success) {
                    user = user.copy(adminId = ensured.data)
                }
            }

            appPreferences.saveCachedUser(user)
            sessionRefreshTrigger.value += 1
            Resource.Success(user)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Sign-in failed.", e)
        }
    }

    override suspend fun registerAccount(
        name: String,
        email: String,
        mobileNumber: String,
        password: String,
        role: UserRole
    ): Resource<User> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }

        isRegistering = true
        try {
            val auth = firebaseAuth.get()
            val db = firestore.get()
            val result = auth.createUserWithEmailAndPassword(email, password).await()
            val uid = result.user?.uid
                ?: return@withContext Resource.Error("Account creation failed. Please try again.")

            val generatedAdminId = if (role == UserRole.ADMIN) {
                AdminIdGenerator.generate()
            } else {
                null
            }

            val userDto = UserDto(
                id = uid,
                name = name,
                email = email,
                mobileNumber = mobileNumber,
                role = role.value,
                adminId = generatedAdminId,
                createdAt = System.currentTimeMillis()
            )

            db.collection(FirestoreConstants.USERS_COLLECTION)
                .document(uid)
                .set(userDto)
                .await()

            // Return user to Login screen instead of auto-entering dashboard.
            auth.signOut()

            Resource.Success(userDto.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            firebaseAuth.get().signOut()
            Resource.Error(e.localizedMessage ?: "Account creation failed.", e)
        } finally {
            isRegistering = false
        }
    }

    override suspend fun continueWithGoogle(
        idToken: String,
        expectedRole: UserRole
    ): Resource<User> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }

        isRegistering = true
        try {
            val auth = firebaseAuth.get()
            val db = firestore.get()
            val credential = GoogleAuthProvider.getCredential(idToken, null)
            val result = auth.signInWithCredential(credential).await()
            val firebaseUser = result.user
                ?: return@withContext Resource.Error("Google sign-in failed. Please try again.")
            val uid = firebaseUser.uid

            var existingUser = fetchUserProfile(uid)
            if (existingUser != null) {
                if (existingUser.role != expectedRole) {
                    auth.signOut()
                    val existingLabel = existingUser.role.name.lowercase()
                        .replaceFirstChar { it.uppercase() }
                    return@withContext Resource.Error(
                        "This Google account is registered as a $existingLabel. Please switch login mode."
                    )
                }
                if (existingUser.role == UserRole.ADMIN && existingUser.adminId.isNullOrBlank()) {
                    val ensured = ensureAdminId(uid)
                    if (ensured is Resource.Success) {
                        existingUser = existingUser.copy(adminId = ensured.data)
                    }
                }
                appPreferences.saveCachedUser(existingUser)
                return@withContext Resource.Success(existingUser)
            }

            val email = firebaseUser.email.orEmpty()
            val displayName = firebaseUser.displayName?.takeIf { it.isNotBlank() }
                ?: email.substringBefore("@").ifBlank { "Quzzy User" }
            val generatedAdminId = if (expectedRole == UserRole.ADMIN) {
                AdminIdGenerator.generate()
            } else {
                null
            }

            val userDto = UserDto(
                id = uid,
                name = displayName,
                email = email,
                mobileNumber = firebaseUser.phoneNumber.orEmpty(),
                role = expectedRole.value,
                adminId = generatedAdminId,
                createdAt = System.currentTimeMillis()
            )
            db.collection(FirestoreConstants.USERS_COLLECTION)
                .document(uid)
                .set(userDto)
                .await()

            // Flag newly created Google accounts so they are guided to CreatePasswordScreen immediately.
            val hasPassword = firebaseUser.providerData.any {
                it.providerId == EmailAuthProvider.PROVIDER_ID
            }
            if (!hasPassword) {
                appPreferences.setPendingPasswordSetupUid(uid)
            }

            val newUser = userDto.toDomain()
            appPreferences.saveCachedUser(newUser)
            Resource.Success(newUser)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            appPreferences.clearCachedUser()
            firebaseAuth.get().signOut()
            Resource.Error(e.localizedMessage ?: "Google sign-in failed.", e)
        } finally {
            isRegistering = false
            // Re-attach the real-time profile snapshot listener suppressed during sign-in.
            if (firebaseAuth.get().currentUser != null) {
                sessionRefreshTrigger.value += 1
            }
        }
    }

    override suspend fun ensureAdminId(userId: String): Resource<String> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                val newAdminId = AdminIdGenerator.generate()
                firestore.get()
                    .collection(FirestoreConstants.USERS_COLLECTION)
                    .document(userId)
                    .update(FirestoreConstants.FIELD_ADMIN_ID, newAdminId)
                    .await()
                Resource.Success(newAdminId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to generate Admin ID.", e)
            }
        }

    override suspend fun updateProfile(
        userId: String,
        name: String,
        mobileNumber: String
    ): Resource<User> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val docRef = firestore.get()
                .collection(FirestoreConstants.USERS_COLLECTION)
                .document(userId)
            docRef.update(
                mapOf(
                    FirestoreConstants.FIELD_NAME to name,
                    FirestoreConstants.FIELD_MOBILE_NUMBER to mobileNumber
                )
            ).await()
            val updated = docRef.get().await().toObject(UserDto::class.java)?.toDomain()
                ?: return@withContext Resource.Error("Failed to reload updated profile.")
            appPreferences.saveCachedUser(updated)
            Resource.Success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update profile.", e)
        }
    }

    override suspend fun updateProfilePhoto(
        userId: String,
        photoBase64: String?
    ): Resource<User> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val docRef = firestore.get()
                .collection(FirestoreConstants.USERS_COLLECTION)
                .document(userId)
            docRef.update(FirestoreConstants.FIELD_PHOTO_BASE64, photoBase64).await()
            val updated = docRef.get().await().toObject(UserDto::class.java)?.toDomain()
                ?: return@withContext Resource.Error("Failed to reload updated profile.")
            appPreferences.saveCachedUser(updated)
            Resource.Success(updated)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update profile photo.", e)
        }
    }

    override suspend fun sendPasswordResetEmail(email: String): Resource<Unit> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                firebaseAuth.get().sendPasswordResetEmail(email.trim()).await()
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: FirebaseAuthInvalidUserException) {
                Resource.Error("No account found with this email address.")
            } catch (_: FirebaseAuthInvalidCredentialsException) {
                Resource.Error("Please enter a valid email address.")
            } catch (e: Exception) {
                val msg = e.localizedMessage.orEmpty()
                val friendly = when {
                    msg.contains("TOO_MANY_ATTEMPTS", ignoreCase = true) ||
                        msg.contains("too many", ignoreCase = true) ->
                        "Too many reset requests. Please wait a few minutes and try again."
                    msg.contains("network", ignoreCase = true) ->
                        "Network error. Please check your internet connection."
                    else -> msg.ifBlank { "Failed to send password reset email." }
                }
                Resource.Error(friendly, e)
            }
        }

    override suspend fun hasPasswordProvider(): Boolean = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) return@withContext true
        val user = firebaseAuth.get().currentUser ?: return@withContext false
        user.providerData.any { it.providerId == EmailAuthProvider.PROVIDER_ID }
    }

    override suspend fun createPasswordForCurrentUser(newPassword: String): Resource<Unit> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            val firebaseUser = firebaseAuth.get().currentUser
                ?: return@withContext Resource.Error("No signed-in user found.")
            val email = firebaseUser.email
                ?: return@withContext Resource.Error("Account email is unavailable.")
            val uid = firebaseUser.uid
            try {
                val alreadyHasPassword = firebaseUser.providerData.any {
                    it.providerId == EmailAuthProvider.PROVIDER_ID
                }
                if (alreadyHasPassword) {
                    firebaseUser.updatePassword(newPassword).await()
                } else {
                    val credential = EmailAuthProvider.getCredential(email, newPassword)
                    firebaseUser.linkWithCredential(credential).await()
                }
                if (appPreferences.pendingPasswordSetupUid.value == uid) {
                    appPreferences.setPendingPasswordSetupUid(null)
                }
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: FirebaseAuthUserCollisionException) {
                if (appPreferences.pendingPasswordSetupUid.value == uid) {
                    appPreferences.setPendingPasswordSetupUid(null)
                }
                Resource.Error("A password credential is already linked to this account.")
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                Resource.Error("For security, please sign out and sign in again before setting a password.")
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to create password.", e)
            }
        }

    override suspend fun changePassword(
        currentPassword: String,
        newPassword: String
    ): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        val firebaseUser = firebaseAuth.get().currentUser
            ?: return@withContext Resource.Error("No signed-in user found.")
        val email = firebaseUser.email
            ?: return@withContext Resource.Error("Account email is unavailable.")
        val hasPassword = firebaseUser.providerData.any {
            it.providerId == EmailAuthProvider.PROVIDER_ID
        }
        if (!hasPassword) {
            return@withContext Resource.Error(
                "No password is set for this account yet. Use Create Password instead."
            )
        }
        try {
            val credential = EmailAuthProvider.getCredential(email, currentPassword)
            firebaseUser.reauthenticate(credential).await()
            firebaseUser.updatePassword(newPassword).await()
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (_: FirebaseAuthInvalidCredentialsException) {
            Resource.Error("Current password is incorrect.")
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            Resource.Error("Session expired. Please sign in again and retry.")
        } catch (e: Exception) {
            val msg = e.localizedMessage.orEmpty()
            val friendly = if (msg.contains("INVALID_LOGIN_CREDENTIALS", ignoreCase = true) ||
                msg.contains("wrong password", ignoreCase = true) ||
                msg.contains("incorrect", ignoreCase = true)
            ) {
                "Current password is incorrect."
            } else {
                msg.ifBlank { "Failed to change password." }
            }
            Resource.Error(friendly, e)
        }
    }

    override suspend fun deleteAccount(password: String): Resource<Unit> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            val auth = firebaseAuth.get()
            val firebaseUser = auth.currentUser
                ?: return@withContext Resource.Error("No signed-in user found.")
            val email = firebaseUser.email
                ?: return@withContext Resource.Error("Account email is unavailable.")
            val hasPasswordProvider = firebaseUser.providerData.any {
                it.providerId == EmailAuthProvider.PROVIDER_ID
            }
            val uid = firebaseUser.uid

            try {
                if (hasPasswordProvider) {
                    if (password.isBlank()) {
                        return@withContext Resource.Error("Please enter your password to confirm deletion.")
                    }
                    // Re-authenticate first so Firebase permits permanent account deletion.
                    val credential = EmailAuthProvider.getCredential(email, password)
                    firebaseUser.reauthenticate(credential).await()
                } else {
                    if (!password.trim().equals("DELETE", ignoreCase = true)) {
                        return@withContext Resource.Error("Please type DELETE to confirm permanent removal.")
                    }
                }

                val db = firestore.get()
                val userAttempts = db.collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                    .whereEqualTo(FirestoreConstants.FIELD_USER_ID, uid)
                    .get()
                    .await()
                val userReports = db.collection(FirestoreConstants.QUESTION_REPORTS_COLLECTION)
                    .whereEqualTo(FirestoreConstants.FIELD_USER_ID, uid)
                    .get()
                    .await()

                // Delete Firestore user data while still authenticated.
                val batch = db.batch()
                userAttempts.documents.forEach { batch.delete(it.reference) }
                userReports.documents.forEach { batch.delete(it.reference) }
                batch.delete(db.collection(FirestoreConstants.USERS_COLLECTION).document(uid))
                batch.commit().await()

                // Permanently delete Firebase Auth user record.
                firebaseUser.delete().await()
                appPreferences.setPendingPasswordSetupUid(null)
                appPreferences.clearCachedUser()
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (_: FirebaseAuthRecentLoginRequiredException) {
                Resource.Error("For security, please sign out and sign in again before deleting your account.")
            } catch (_: FirebaseAuthInvalidCredentialsException) {
                Resource.Error("Incorrect password. Please try again.")
            } catch (e: Exception) {
                Resource.Error(
                    e.localizedMessage ?: "Failed to delete account. Please verify your details.",
                    e
                )
            }
        }

    override suspend fun getCurrentUser(): Resource<User?> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Success(null)
        }
        try {
            val uid = firebaseAuth.get().currentUser?.uid
                ?: return@withContext Resource.Success(null)
            val fetched = fetchUserProfile(uid) ?: appPreferences.getCachedUser(uid)
            if (fetched != null) {
                appPreferences.saveCachedUser(fetched)
            }
            Resource.Success(fetched)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load current user.", e)
        }
    }

    override suspend fun signOut() {
        appPreferences.clearCachedUser()
        if (firebaseConfigChecker.isConfigured()) {
            firebaseAuth.get().signOut()
        }
    }

    private suspend fun fetchUserProfile(uid: String): User? {
        return try {
            val snapshot = firestore.get()
                .collection(FirestoreConstants.USERS_COLLECTION)
                .document(uid)
                .get()
                .await()
            snapshot.toObject(UserDto::class.java)?.toDomain()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
    }
}
