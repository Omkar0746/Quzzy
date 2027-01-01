package com.practice.quzzy.presentation.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.presentation.admin.screens.AdminDashboardScreen
import com.practice.quzzy.presentation.admin.screens.ManageQuestionsScreen
import com.practice.quzzy.presentation.admin.screens.QuizEditorScreen
import com.practice.quzzy.presentation.admin.screens.QuizResultsDetailScreen
import com.practice.quzzy.presentation.auth.screens.CreatePasswordScreen
import com.practice.quzzy.presentation.auth.screens.ForgotPasswordScreen
import com.practice.quzzy.presentation.auth.screens.LoginScreen
import com.practice.quzzy.presentation.auth.screens.RegisterScreen
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.FloatingQuzzyLogo
import com.practice.quzzy.presentation.profile.screens.ChangePasswordScreen
import com.practice.quzzy.presentation.profile.screens.EditProfileScreen
import com.practice.quzzy.presentation.review.screens.AttemptReviewScreen
import com.practice.quzzy.presentation.user.screens.QuizPlayerScreen
import com.practice.quzzy.presentation.user.screens.UserHomeScreen
import com.practice.quzzy.ui.theme.ThemeMode

@Composable
fun QuzzyNavHost(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    dynamicColorEnabled: Boolean,
    onDynamicColorChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (authState.isCheckingSession) {
        Column(
            modifier = modifier.fillMaxSize(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FloatingQuzzyLogo(size = 88.dp)
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Quzzy",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(20.dp))
            CircularProgressIndicator()
        }
        return
    }

    LaunchedEffect(authState.currentUser, authState.pendingPasswordSetup) {
        val currentUser = authState.currentUser
        val currentRoute = navController.currentDestination?.route ?: return@LaunchedEffect
        val isPublicAuthRoute = currentRoute == Screen.Login.route ||
            currentRoute == Screen.Register.route ||
            currentRoute.startsWith("forgot_password")

        if (currentUser == null && !isPublicAuthRoute) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (currentUser != null) {
            if (authState.pendingPasswordSetup) {
                if (currentRoute != Screen.CreatePassword.route) {
                    navController.navigate(Screen.CreatePassword.route) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
                return@LaunchedEffect
            }

            val expectedPrefix = if (currentUser.role == UserRole.ADMIN) "admin/" else "user/"
            val isSharedRoute = currentRoute.startsWith("review/") ||
                currentRoute.startsWith("profile/") ||
                currentRoute.startsWith("forgot_password")
            if (!isSharedRoute && !currentRoute.startsWith(expectedPrefix)) {
                val targetRoute = if (currentUser.role == UserRole.ADMIN) {
                    Screen.AdminDashboard.route
                } else {
                    Screen.UserHome.route
                }
                navController.navigate(targetRoute) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            }
        }
    }

    val startDestination = when {
        authState.currentUser == null -> Screen.Login.route
        authState.pendingPasswordSetup -> Screen.CreatePassword.route
        authState.currentUser?.role == UserRole.ADMIN -> Screen.AdminDashboard.route
        else -> Screen.UserHome.route
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(260)) + slideInHorizontally(
                animationSpec = tween(280),
                initialOffsetX = { it / 6 }
            )
        },
        exitTransition = {
            fadeOut(animationSpec = tween(200)) + slideOutHorizontally(
                animationSpec = tween(260),
                targetOffsetX = { -it / 8 }
            )
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(260)) + slideInHorizontally(
                animationSpec = tween(280),
                initialOffsetX = { -it / 6 }
            )
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(200)) + slideOutHorizontally(
                animationSpec = tween(260),
                targetOffsetX = { it / 6 }
            )
        }
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                },
                onNavigateToForgotPassword = { email ->
                    navController.navigate(Screen.ForgotPassword.createRoute(email))
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onRegistrationSuccess = {
                    navController.popBackStack(Screen.Login.route, inclusive = false)
                },
                onNavigateBack = {
                    authViewModel.clearMessagesForBackToLogin()
                    navController.popBackStack()
                },
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.ForgotPassword.route,
            arguments = listOf(
                navArgument(Screen.ForgotPassword.ARG_EMAIL) {
                    type = NavType.StringType
                    defaultValue = ""
                }
            )
        ) { backStackEntry ->
            val prefillEmail = backStackEntry.arguments?.getString(Screen.ForgotPassword.ARG_EMAIL).orEmpty()
            ForgotPasswordScreen(
                prefillEmail = prefillEmail,
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(Screen.CreatePassword.route) {
            CreatePasswordScreen(
                onFinished = {
                    val target = if (authState.currentUser?.role == UserRole.ADMIN) {
                        Screen.AdminDashboard.route
                    } else {
                        Screen.UserHome.route
                    }
                    navController.navigate(target) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                },
                authViewModel = authViewModel
            )
        }

        composable(Screen.EditProfile.route) {
            EditProfileScreen(
                onProfileSaved = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(Screen.ChangePassword.route) {
            ChangePasswordScreen(
                onForgotPasswordClick = { email ->
                    navController.navigate(Screen.ForgotPassword.createRoute(email))
                },
                onPasswordUpdated = { navController.popBackStack() },
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                dynamicColorEnabled = dynamicColorEnabled,
                onDynamicColorChanged = onDynamicColorChanged,
                onCreateQuizClick = {
                    navController.navigate(Screen.QuizEditor.createRoute("new"))
                },
                onEditQuizClick = { quizId ->
                    navController.navigate(Screen.QuizEditor.createRoute(quizId))
                },
                onManageQuestionsClick = { quizId ->
                    navController.navigate(Screen.ManageQuestions.createRoute(quizId))
                },
                onResultQuizClick = { quizId ->
                    navController.navigate(Screen.QuizResultsDetail.createRoute(quizId))
                },
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                },
                onEditProfileClick = {
                    navController.navigate(Screen.EditProfile.route)
                },
                onChangePasswordClick = {
                    navController.navigate(Screen.ChangePassword.route)
                },
                onForgotPasswordClick = { email ->
                    navController.navigate(Screen.ForgotPassword.createRoute(email))
                },
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.QuizEditor.route,
            arguments = listOf(navArgument(Screen.QuizEditor.ARG_QUIZ_ID) { type = NavType.StringType })
        ) {
            QuizEditorScreen(
                onQuizSaved = { savedQuizId, isNew ->
                    if (isNew) {
                        navController.navigate(Screen.ManageQuestions.createRoute(savedQuizId)) {
                            popUpTo(Screen.QuizEditor.route) { inclusive = true }
                        }
                    } else {
                        navController.popBackStack()
                    }
                },
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.ManageQuestions.route,
            arguments = listOf(
                navArgument(Screen.ManageQuestions.ARG_QUIZ_ID) { type = NavType.StringType }
            )
        ) {
            ManageQuestionsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.QuizResultsDetail.route,
            arguments = listOf(
                navArgument(Screen.QuizResultsDetail.ARG_QUIZ_ID) { type = NavType.StringType }
            )
        ) {
            QuizResultsDetailScreen(
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                },
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(Screen.UserHome.route) {
            UserHomeScreen(
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                dynamicColorEnabled = dynamicColorEnabled,
                onDynamicColorChanged = onDynamicColorChanged,
                onQuizUnlocked = { quizId, shift ->
                    navController.navigate(Screen.QuizPlayer.createRoute(quizId, shift.name))
                },
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                },
                onEditProfileClick = {
                    navController.navigate(Screen.EditProfile.route)
                },
                onChangePasswordClick = {
                    navController.navigate(Screen.ChangePassword.route)
                },
                onForgotPasswordClick = { email ->
                    navController.navigate(Screen.ForgotPassword.createRoute(email))
                },
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.QuizPlayer.route,
            arguments = listOf(
                navArgument(Screen.QuizPlayer.ARG_QUIZ_ID) { type = NavType.StringType },
                navArgument(Screen.QuizPlayer.ARG_SHIFT) {
                    type = NavType.StringType
                    defaultValue = "UNASSIGNED"
                }
            )
        ) {
            QuizPlayerScreen(
                onFinishClick = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }

        composable(
            route = Screen.AttemptReview.route,
            arguments = listOf(
                navArgument(Screen.AttemptReview.ARG_ATTEMPT_ID) { type = NavType.StringType }
            )
        ) {
            AttemptReviewScreen(
                onNavigateBack = { navController.popBackStack() },
                authViewModel = authViewModel
            )
        }
    }
}
