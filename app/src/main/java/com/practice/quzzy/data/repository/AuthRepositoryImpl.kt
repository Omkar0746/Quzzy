package com.practice.quzzy.data.repository

import com.google.firebase.auth.FirebaseAuth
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
