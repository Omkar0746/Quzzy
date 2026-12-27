package com.practice.quzzy.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.practice.quzzy.core.common.DispatchersProvider
import com.practice.quzzy.core.common.Resource
import com.practice.quzzy.core.constants.FirestoreConstants
import com.practice.quzzy.core.firebase.FirebaseConfigChecker
import com.practice.quzzy.data.mapper.toDomain
import com.practice.quzzy.data.mapper.toDto
import com.practice.quzzy.data.remote.dto.QuestionReportDto
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.ReportStatus
import com.practice.quzzy.domain.repository.ReportRepository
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
class ReportRepositoryImpl @Inject constructor(
    private val firestore: Lazy<FirebaseFirestore>,
    private val firebaseConfigChecker: FirebaseConfigChecker,
    private val dispatchers: DispatchersProvider
) : ReportRepository {

    override suspend fun submitReport(report: QuestionReport): Resource<String> =
        withContext(dispatchers.io) {
            if (!firebaseConfigChecker.isConfigured()) {
                return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
            }
            try {
                val docRef = firestore.get()
                    .collection(FirestoreConstants.QUESTION_REPORTS_COLLECTION)
                    .document()
                val dto = report.copy(
                    id = docRef.id,
                    adminId = report.adminId.trim().uppercase(),
                    status = ReportStatus.OPEN,
                    createdAt = if (report.createdAt > 0L) {
                        report.createdAt
                    } else {
                        System.currentTimeMillis()
                    }
                ).toDto()
                docRef.set(dto).await()
                Resource.Success(docRef.id)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Resource.Error(e.localizedMessage ?: "Failed to submit report.", e)
            }
        }

    override fun observeReportsByAdminId(adminId: String): Flow<Resource<List<QuestionReport>>> =
        callbackFlow {
            if (!firebaseConfigChecker.isConfigured()) {
                trySend(Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE))
                close()
                return@callbackFlow
            }

            trySend(Resource.Loading)

            val registration = firestore.get()
                .collection(FirestoreConstants.QUESTION_REPORTS_COLLECTION)
                .whereEqualTo(FirestoreConstants.FIELD_ADMIN_ID, adminId.trim().uppercase())
                .orderBy(FirestoreConstants.FIELD_CREATED_AT, Query.Direction.DESCENDING)
                .addSnapshotListener { snapshot, error ->
                    if (error != null) {
                        trySend(
                            Resource.Error(error.localizedMessage ?: "Failed to load reports.", error)
                        )
                        return@addSnapshotListener
                    }
                    val reports = snapshot?.toObjects(QuestionReportDto::class.java)
                        ?.map { it.toDomain() }
                        .orEmpty()
                    trySend(Resource.Success(reports))
                }

            awaitClose { registration.remove() }
        }

    override suspend fun updateReportStatus(
        reportId: String,
        status: ReportStatus
    ): Resource<Unit> = withContext(dispatchers.io) {
        if (!firebaseConfigChecker.isConfigured()) {
            return@withContext Resource.Error(FirebaseConfigChecker.NOT_CONFIGURED_MESSAGE)
        }
        try {
            firestore.get()
                .collection(FirestoreConstants.QUESTION_REPORTS_COLLECTION)
                .document(reportId)
                .update(FirestoreConstants.FIELD_STATUS, status.value)
                .await()
            Resource.Success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Resource.Error(e.localizedMessage ?: "Failed to update report status.", e)
        }
    }
}
