package com.practice.quzzy.core.constants

/**
 * Centralized Cloud Firestore collection and field names.
 */
object FirestoreConstants {
    // Collections
    const val USERS_COLLECTION = "users"
    const val QUIZZES_COLLECTION = "quizzes"
    const val QUESTIONS_SUBCOLLECTION = "questions"
    const val ATTEMPTS_COLLECTION = "attempts"

    // User fields
    const val FIELD_NAME = "name"
    const val FIELD_EMAIL = "email"
    const val FIELD_MOBILE_NUMBER = "mobileNumber"
    const val FIELD_ROLE = "role"
    const val FIELD_ADMIN_ID = "adminId"
    const val FIELD_PHOTO_BASE64 = "photoBase64"
    const val FIELD_CREATED_AT = "createdAt"

    // Quiz fields
    const val FIELD_QUIZ_CODE = "quizCode"
    const val FIELD_TITLE = "title"
    const val FIELD_DESCRIPTION = "description"
    const val FIELD_CATEGORY = "category"
    const val FIELD_DURATION_MINUTES = "durationMinutes"
    const val FIELD_CREATED_BY = "createdBy"
    const val FIELD_QUESTION_COUNT = "questionCount"
    const val FIELD_IS_PUBLISHED = "isPublished"
    const val FIELD_PASSING_SCORE_PERCENT = "passingScorePercent"

    // Question fields
    const val FIELD_ORDER_INDEX = "orderIndex"
    const val FIELD_IMAGE_BASE64 = "imageBase64"

    // Collections
    const val QUESTION_REPORTS_COLLECTION = "questionReports"

    // Attempt fields
    const val FIELD_USER_ID = "userId"
    const val FIELD_QUIZ_ID = "quizId"
    const val FIELD_SUBMITTED_AT = "submittedAt"
    const val FIELD_SHIFT = "shift"

    // Report fields
    const val FIELD_STATUS = "status"
}
