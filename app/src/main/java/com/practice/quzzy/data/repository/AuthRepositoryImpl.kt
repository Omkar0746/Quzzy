package com.practice.quzzy.data.repository

import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.practice.quzzy.core.common.AdminIdGenerator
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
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
    private val dispatchers: DispatchersProvider
) : AuthRepository {

    /**
     * Suppresses intermediate AuthStateListener emissions during account registration,
     * since FirebaseAuth automatically signs in a newly created user before we sign them out
     * to return to the Login screen.
     */
    @Volatile
    private var isRegistering: Boolean = false

    override fun observeCurrentUser(): Flow<User?> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(null)
            close()
            return@callbackFlow
        }

        val auth = firebaseAuth.get()
        var profileJob: Job? = null

        val listener = FirebaseAuth.AuthStateListener { state ->
            if (isRegistering) return@AuthStateListener
            profileJob?.cancel()
            val firebaseUser = state.currentUser
            if (firebaseUser == null) {
                trySend(null)
            } else {
                profileJob = launch(dispatchers.io) {
                    val user = fetchUserProfile(firebaseUser.uid)
                    if (!isRegistering) {
                        trySend(user)
                    }
                }
            }
        }

        auth.addAuthStateListener(listener)
        awaitClose {
            profileJob?.cancel()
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

            Resource.Success(userDto.toDomain())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            firebaseAuth.get().signOut()
            Resource.Error(e.localizedMessage ?: "Google sign-in failed.", e)
        } finally {
            isRegistering = false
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
                firebaseAuth.get().sendPasswordResetEmail(email).await()
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to send password reset email.", e)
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
            if (!hasPasswordProvider) {
                return@withContext Resource.Error(
                    "This account uses Google Sign-In and does not have a password to confirm deletion."
                )
            }
            val uid = firebaseUser.uid

            try {
                // Re-authenticate first so Firebase permits permanent account deletion.
                val credential = EmailAuthProvider.getCredential(email, password)
                firebaseUser.reauthenticate(credential).await()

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
                Resource.Success(Unit)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(
                    e.localizedMessage ?: "Failed to delete account. Please verify your password.",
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
            Resource.Success(fetchUserProfile(uid))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load current user.", e)
        }
    }

    override suspend fun signOut() {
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
