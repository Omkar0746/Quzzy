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
                val docRef = firestore.get()
                    .collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                    .document()
                val dto = attempt.copy(
                    id = docRef.id,
                    submittedAt = if (attempt.submittedAt > 0L) attempt.submittedAt else System.currentTimeMillis()
                ).toDto()
                docRef.set(dto).await()
                Resource.Success(docRef.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to submit quiz attempt.", e)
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
}
