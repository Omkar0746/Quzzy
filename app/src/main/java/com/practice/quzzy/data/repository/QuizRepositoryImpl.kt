package com.practice.quzzy.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.practice.quzzy.core.common.DispatchersProvider
import com.practice.quzzy.core.common.QuizCodeGenerator
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.constants.FirestoreConstants
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.data.mapper.toDomain
import com.practice.quzzy.data.mapper.toDto
import com.practice.quzzy.data.remote.dto.QuestionDto
import com.practice.quzzy.data.remote.dto.QuizDto
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.repository.QuizRepository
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
class QuizRepositoryImpl @Inject constructor(
    private val firestore: Lazy<FirebaseFirestore>,
    private val firebaseConfigChecker: FirebaseConfigChecker,
    private val dispatchers: DispatchersProvider
) : QuizRepository {

    override fun observeQuizzes(publishedOnly: Boolean): Flow<Resource<List<Quiz>>> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(Resource.Loading)

        val baseRef = firestore.get().collection(FirestoreConstants.QUIZZES_COLLECTION)
        val query: Query = if (publishedOnly) {
            baseRef.whereEqualTo(FirestoreConstants.FIELD_IS_PUBLISHED, true)
                .orderBy(FirestoreConstants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
        } else {
            baseRef.orderBy(FirestoreConstants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
        }

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(Resource.Error(error.localizedMessage ?: "Failed to load quizzes.", error))
                return@addSnapshotListener
            }
            val quizzes = snapshot?.toObjects(QuizDto::class.java)?.map { it.toDomain() }.orEmpty()
            trySend(Resource.Success(quizzes))
        }

        awaitClose { registration.remove() }
    }

    override fun observeQuizzesByAdminId(
        adminId: String,
        publishedOnly: Boolean
    ): Flow<Resource<List<Quiz>>> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(Resource.Loading)

        val normalizedAdminId = adminId.trim().uppercase()
        var query: Query = firestore.get()
            .collection(FirestoreConstants.QUIZZES_COLLECTION)
            .whereEqualTo(FirestoreConstants.FIELD_ADMIN_ID, normalizedAdminId)
        if (publishedOnly) {
            query = query.whereEqualTo(FirestoreConstants.FIELD_IS_PUBLISHED, true)
        }
        query = query.orderBy(FirestoreConstants.FIELD_CREATED_AT, Query.Direction.DESCENDING)

        val registration = query.addSnapshotListener { snapshot, error ->
            if (error != null) {
                trySend(
                    Resource.Error(
                        error.localizedMessage ?: "Failed to load quizzes for Admin ID.",
                        error
                    )
                )
                return@addSnapshotListener
            }
            val quizzes = snapshot?.toObjects(QuizDto::class.java)?.map { it.toDomain() }.orEmpty()
            trySend(Resource.Success(quizzes))
        }

        awaitClose { registration.remove() }
    }

    override fun observeQuizzesByCreator(creatorUid: String): Flow<Resource<List<Quiz>>> =
        callbackFlow {
            if (!firebaseConfigChecker.isConfigured()) {
                trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
                close()
                return@callbackFlow
            }

            trySend(Resource.Loading)

            val registration = firestore.get()
                .collection(FirestoreConstants.QUIZZES_COLLECTION)
                .whereEqualTo(FirestoreConstants.FIELD_CREATED_BY, creatorUid)
                .orderBy(FirestoreConstants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(
                            Resource.Error(error.localizedMessage ?: "Failed to load quizzes.", error)
                        )
                        return@addSnapshotListener
                    }
                    val quizzes =
                        snapshot?.toObjects(QuizDto::class.java)?.map { it.toDomain() }.orEmpty()
                    trySend(Resource.Success(quizzes))
                }

            awaitClose { registration.remove() }
        }

    override suspend fun getQuizById(quizId: String): Resource<Quiz> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val snapshot = firestore.get()
                .collection(FirestoreConstants.QUIZZES_COLLECTION)
                .document(quizId)
                .get()
                .await()
            val quiz = snapshot.toObject(QuizDto::class.java)?.toDomain()
                ?: return@withContext Resource.Error("Quiz not found.")
            Resource.Success(quiz)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to load quiz.", e)
        }
    }

    override suspend fun findQuizByCode(quizCode: String): Resource<Quiz?> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                val normalizedCode = quizCode.trim().uppercase()
                val snapshot = firestore.get()
                    .collection(FirestoreConstants.QUIZZES_COLLECTION)
                    .whereEqualTo(FirestoreConstants.FIELD_QUIZ_CODE, normalizedCode)
                    .whereEqualTo(FirestoreConstants.FIELD_IS_PUBLISHED, true)
                    .limit(1)
                    .get()
                    .await()
                val quiz = snapshot.documents.firstOrNull()
                    ?.toObject(QuizDto::class.java)
                    ?.toDomain()
                Resource.Success(quiz)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to look up Quiz ID.", e)
            }
        }

    override suspend fun createQuiz(quiz: Quiz): Resource<String> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val docRef = firestore.get()
                .collection(FirestoreConstants.QUIZZES_COLLECTION)
                .document()
            val generatedQuizCode = if (quiz.quizCode.isNotBlank()) {
                quiz.quizCode.trim().uppercase()
            } else {
                QuizCodeGenerator.generate()
            }
            val dto = quiz.copy(
                id = docRef.id,
                quizCode = generatedQuizCode,
                adminId = quiz.adminId.trim().uppercase(),
                createdAt = if (quiz.createdAt > 0L) quiz.createdAt else System.currentTimeMillis()
            ).toDto()
            docRef.set(dto).await()
            Resource.Success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to create quiz.", e)
        }
    }

    override suspend fun updateQuiz(quiz: Quiz): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val docRef = firestore.get()
                .collection(FirestoreConstants.QUIZZES_COLLECTION)
                .document(quiz.id)
            val existingQuizCode = if (quiz.quizCode.isNotBlank()) {
                quiz.quizCode.trim().uppercase()
            } else {
                val snapshot = docRef.get().await()
                snapshot.getString(FirestoreConstants.FIELD_QUIZ_CODE)
                    ?.takeIf { it.isNotBlank() }
                    ?.trim()
                    ?.uppercase()
                    ?: QuizCodeGenerator.generate()
            }
            docRef.set(
                quiz.copy(
                    quizCode = existingQuizCode,
                    adminId = quiz.adminId.trim().uppercase()
                ).toDto()
            ).await()
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update quiz.", e)
        }
    }

    override suspend fun ensureQuizCode(quizId: String): Resource<String> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                val newCode = QuizCodeGenerator.generate()
                firestore.get()
                    .collection(FirestoreConstants.QUIZZES_COLLECTION)
                    .document(quizId)
                    .update(FirestoreConstants.FIELD_QUIZ_CODE, newCode)
                    .await()
                Resource.Success(newCode)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to generate Quiz ID.", e)
            }
        }

    override suspend fun deleteQuiz(quizId: String): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val db = firestore.get()
            val quizRef = db.collection(FirestoreConstants.QUIZZES_COLLECTION).document(quizId)
            val quizSnapshot = quizRef.get().await()
            val adminId = quizSnapshot.getString(FirestoreConstants.FIELD_ADMIN_ID)
                ?.trim()
                ?.uppercase()
                .orEmpty()

            val questions = quizRef.collection(FirestoreConstants.QUESTIONS_SUBCOLLECTION)
                .get()
                .await()

            val refsToDelete = mutableListOf(quizRef)
            questions.documents.forEach { refsToDelete.add(it.reference) }

            if (adminId.isNotBlank()) {
                val relatedAttempts = runCatching {
                    db.collection(FirestoreConstants.ATTEMPTS_COLLECTION)
                        .whereEqualTo(FirestoreConstants.FIELD_ADMIN_ID, adminId)
                        .whereEqualTo(FirestoreConstants.FIELD_QUIZ_ID, quizId)
                        .get()
                        .await()
                }.getOrNull()
                relatedAttempts?.documents?.forEach { refsToDelete.add(it.reference) }

                val relatedReports = runCatching {
                    db.collection(FirestoreConstants.QUESTION_REPORTS_COLLECTION)
                        .whereEqualTo(FirestoreConstants.FIELD_ADMIN_ID, adminId)
                        .whereEqualTo(FirestoreConstants.FIELD_QUIZ_ID, quizId)
                        .get()
                        .await()
                }.getOrNull()
                relatedReports?.documents?.forEach { refsToDelete.add(it.reference) }
            }

            refsToDelete.chunked(450).forEach { chunk ->
                val batch = db.batch()
                chunk.forEach { batch.delete(it) }
                batch.commit().await()
            }

            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete quiz.", e)
        }
    }

    override fun observeQuestions(quizId: String): Flow<Resource<List<Question>>> = callbackFlow {
        if (!firebaseConfigChecker.isConfigured()) {
            trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
            close()
            return@callbackFlow
        }

        trySend(Resource.Loading)

        val registration = firestore.get()
            .collection(FirestoreConstants.QUIZZES_COLLECTION)
            .document(quizId)
            .collection(FirestoreConstants.QUESTIONS_SUBCOLLECTION)
            .orderBy(FirestoreConstants.FIELD_ORDER_INDEX, Query.Direction.ASCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(Resource.Error(error.localizedMessage ?: "Failed to load questions.", error))
                    return@addSnapshotListener
                }
                val questions = snapshot?.toObjects(QuestionDto::class.java)
                    ?.map { it.toDomain() }
                    .orEmpty()
                trySend(Resource.Success(questions))
            }

        awaitClose { registration.remove() }
    }

    override suspend fun addQuestion(
        quizId: String,
        question: Question
    ): Resource<String> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val db = firestore.get()
            val quizRef = db.collection(FirestoreConstants.QUIZZES_COLLECTION).document(quizId)
            val questionRef = quizRef.collection(FirestoreConstants.QUESTIONS_SUBCOLLECTION).document()
            val dto = question.copy(id = questionRef.id, quizId = quizId).toDto()

            db.runBatch { batch ->
                batch.set(questionRef, dto)
                batch.update(quizRef, FirestoreConstants.FIELD_QUESTION_COUNT, FieldValue.increment(1))
            }.await()

            Resource.Success(questionRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to add question.", e)
        }
    }

    override suspend fun updateQuestion(
        quizId: String,
        question: Question
    ): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val dto = question.copy(quizId = quizId).toDto()
            firestore.get()
                .collection(FirestoreConstants.QUIZZES_COLLECTION)
                .document(quizId)
                .collection(FirestoreConstants.QUESTIONS_SUBCOLLECTION)
                .document(question.id)
                .set(dto)
                .await()
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update question.", e)
        }
    }

    override suspend fun deleteQuestion(
        quizId: String,
        questionId: String
    ): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            val db = firestore.get()
            val quizRef = db.collection(FirestoreConstants.QUIZZES_COLLECTION).document(quizId)
            val questionRef = quizRef.collection(FirestoreConstants.QUESTIONS_SUBCOLLECTION)
                .document(questionId)

            db.runBatch { batch ->
                batch.delete(questionRef)
                batch.update(quizRef, FirestoreConstants.FIELD_QUESTION_COUNT, FieldValue.increment(-1))
            }.await()

            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to delete question.", e)
        }
    }
}
