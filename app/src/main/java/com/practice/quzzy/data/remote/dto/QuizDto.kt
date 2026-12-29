package com.practice.quzzy.data.remote.dto

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.PropertyName
import com.practice.quzzy.core.constants.FirestoreConstants

data class QuizDto(
    @DocumentId
    val id: String = "",
    val quizCode: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val durationMinutes: Int = 10,
    val passingScorePercent: Int = 50,
    val shuffleQuestions: Boolean = false,
    val showAnswersAfterSubmit: Boolean = true,
    val proctoringEnabled: Boolean = true,
    val createdBy: String = "",
    val adminId: String = "",
    val questionCount: Int = 0,
    @get:PropertyName(FirestoreConstants.FIELD_IS_PUBLISHED)
    @set:PropertyName(FirestoreConstants.FIELD_IS_PUBLISHED)
    var isPublished: Boolean = false,
    val createdAt: Long = 0L
)
