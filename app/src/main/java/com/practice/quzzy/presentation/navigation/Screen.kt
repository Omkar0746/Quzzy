package com.practice.quzzy.presentation.navigation

sealed class Screen(val route: String) {
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password?email={email}") {
        const val ARG_EMAIL = "email"
        fun createRoute(email: String = ""): String =
            "forgot_password?email=${android.net.Uri.encode(email)}"
    }
    data object CreatePassword : Screen("create_password")

    // Shared profile & security routes
    data object EditProfile : Screen("profile/edit")
    data object ChangePassword : Screen("profile/change_password")

    // Admin routes
    data object AdminDashboard : Screen("admin/dashboard")
    data object QuizEditor : Screen("admin/quiz_editor/{quizId}") {
        const val ARG_QUIZ_ID = "quizId"
        fun createRoute(quizId: String = "new"): String = "admin/quiz_editor/$quizId"
    }
    data object ManageQuestions : Screen("admin/quiz/{quizId}/questions") {
        const val ARG_QUIZ_ID = "quizId"
        fun createRoute(quizId: String): String = "admin/quiz/$quizId/questions"
    }
    data object QuizResultsDetail : Screen("admin/quiz/{quizId}/results") {
        const val ARG_QUIZ_ID = "quizId"
        fun createRoute(quizId: String): String = "admin/quiz/$quizId/results"
    }

    // User routes
    data object UserHome : Screen("user/home")
    data object QuizPlayer : Screen("user/quiz/{quizId}/play?shift={shift}") {
        const val ARG_QUIZ_ID = "quizId"
        const val ARG_SHIFT = "shift"
        fun createRoute(quizId: String, shift: String = "UNASSIGNED"): String =
            "user/quiz/$quizId/play?shift=$shift"
    }

    // Shared routes (accessible by both Admin and User)
    data object AttemptReview : Screen("review/attempt/{attemptId}") {
        const val ARG_ATTEMPT_ID = "attemptId"
        fun createRoute(attemptId: String): String = "review/attempt/$attemptId"
    }
}
