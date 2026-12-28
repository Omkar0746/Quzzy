package com.practice.quzzy.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.practice.quzzy.core.common.DispatchersProvider
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.constants.FirestoreConstants
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.data.mapper.toDomain
import com.practice.quzzy.data.mapper.toDto
import com.practice.quzzy.data.remote.dto.QuizAttemptDto
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.repository.AttemptRepository
import dagger.Lazy
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttemptRepositoryImpl @Inject constructor(
    private val firestore: Lazy<FirebaseFirestore>,
    private val firebaseConfigChecker: FirebaseConfigChecker,
    private val dispatchers: DispatchersProvider
) : AttemptRepository {

    override suspend fun submitAttempt(attempt: QuizAttempt): Resource<String> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                // Deterministic ID guarantees one-time-only submission at Firestore rule level.
                val docId = attemptDocId(attempt.userId, attempt.quizId)
                val docRef = firestore.get()
                    .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                    .document(docId)

                val alreadyExists = docRef.get().await().exists()
                if (alreadyExists) {
                    return@withContext Resource.Error(ONE_TIME_ONLY_MESSAGE)
                }

                val dto = attempt.copy(
                    id = docId,
                    adminId = attempt.adminId.trim().uppercase(),
                    submittedAt = if (attempt.submittedAt > 0L) {
                        attempt.submittedAt
                    } else {
                        System.currentTimeMillis()
                    }
                ).toDto()
                docRef.set(dto).await()
                Resource.Success(docId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to submit quiz attempt.", e)
            }
        }

    override suspend fun updateAttemptShift(
        attemptId: String,
        shift: String
    ): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            firestore.get()
                .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                .document(attemptId)
                .update(FirestoreConstants.FIELD_SHIFT, shift.trim().uppercase())
                .await()
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update shift.", e)
        }
    }

    override suspend fun getAttemptById(attemptId: String): Resource<QuizAttempt> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                val snapshot = firestore.get()
                    .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                    .document(attemptId)
                    .get()
                    .await()
                val attempt = snapshot.toObject(QuizAttemptDto::class.java)?.toDomain()
                    ?: return@withContext Resource.Error("Attempt not found.")
                Resource.Success(attempt)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to load attempt review.", e)
            }
        }

    override suspend fun hasUserAttemptedQuiz(
        userId: String,
        quizId: String
    ): Resource<Boolean> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Success(false)
        }
        try {
            val collection = firestore.get().collection(FirestoreConstants.ATTEMPTS_COLLECTION)
            val deterministicDoc = collection.document(attemptDocId(userId, quizId)).get().await()
            if (deterministicDoc.exists()) {
                return@withContext Resource.Success(true)
            }
            // Fallback check for any legacy attempt docs created with random IDs.
            val legacyMatch = collection
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .whereEqualTo(FirestoreConstants.FIELD_QUIZ_ID, quizId)
                .limit(1)
                .get()
                .await()
            Resource.Success(!legacyMatch.isEmpty)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to verify quiz attempt status.", e)
        }
    }

    override fun observeUserAttempts(userId: String): Flow<Resource<List<QuizAttempt>>> =
        callbackFlow {
            if (!firebaseConfigChecker.isConfigured()) {
                trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
                close()
                return@callbackFlow
            }

            trySend(Resource.Loading)

            val registration = firestore.get()
                .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                .whereEqualTo(FirestoreConstants.FIELD_USER_ID, userId)
                .orderBy(FirestoreConstants.FIELD_SUBMITTED_AT, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(Resource.Error(error.localizedMessage ?: "Failed to load attempts.", error))
                        return@addSnapshotListener
                    }
                    val attempts = snapshot?.toObjects(QuizAttemptDto::class.java)
                        ?.map { it.toDomain() }
                        .orEmpty()
                    trySend(Resource.Success(attempts))
                }

            awaitClose { registration.remove() }
        }

    override fun observeAttemptsByAdminId(adminId: String): Flow<Resource<List<QuizAttempt>>> =
        callbackFlow {
            if (!firebaseConfigChecker.isConfigured()) {
                trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
                close()
                return@callbackFlow
            }

            trySend(Resource.Loading)

            val registration = firestore.get()
                .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                .whereEqualTo(FirestoreConstants.FIELD_ADMIN_ID, adminId.trim().uppercase())
                .orderBy(FirestoreConstants.FIELD_SUBMITTED_AT, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(Resource.Error(error.localizedMessage ?: "Failed to load results.", error))
                        return@addSnapshotListener
                    }
                    val attempts = snapshot?.toObjects(QuizAttemptDto::class.java)
                        ?.map { it.toDomain() }
                        .orEmpty()
                    trySend(Resource.Success(attempts))
                }

            awaitClose { registration.remove() }
        }

    override fun observeAllAttempts(): Flow<Resource<List<QuizAttempt>>> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(Resource.Loading)

        val registration = firestore.get()
            .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
            .orderBy(FirestoreConstants.FIELD_SUBMITTED_AT, Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.localizedMessage ?: "Failed to load attempts.", error))
                    return@addSnapshotListener
                }
                val attempts = snapshot?.toObjects(QuizAttemptDto::class.java)
                    ?.map { it.toDomain() }
                    .orEmpty()
                trySend(Resource.Success(attempts))
            }

        awaitClose { registration.remove() }
    }

    private companion object {
        const val ONE_TIME_ONLY_MESSAGE =
            "You have already completed this quiz. Each quiz can only be attempted once."

        fun attemptDocId(userId: String, quizId: String): String = "${userId}_${quizId}"
    }
}
