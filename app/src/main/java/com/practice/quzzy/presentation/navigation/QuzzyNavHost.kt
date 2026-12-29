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
import com.practice.quzzy.presentation.auth.screens.LoginScreen
import com.practice.quzzy.presentation.auth.screens.RegisterScreen
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.FloatingQuzzyLogo
import com.practice.quzzy.presentation.review.screens.AttemptReviewScreen
import com.practice.quzzy.presentation.user.screens.QuizPlayerScreen
import com.practice.quzzy.presentation.user.screens.UserHomeScreen
import com.practice.quzzy.ui.theme.ThemeMode

@Composable
fun QuzzyNavHost(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onToggleTheme: (isCurrentlyDark: Boolean) -> Unit,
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

    LaunchedEffect(authState.currentUser) {
        val currentUser = authState.currentUser
        val currentRoute = navController.currentDestination?.route ?: return@LaunchedEffect
        val isOnAuthScreen =
            currentRoute == Screen.Login.route || currentRoute == Screen.Register.route

        if (currentUser == null && !isOnAuthScreen) {
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
                launchSingleTop = true
            }
        } else if (currentUser != null) {
            val expectedPrefix = if (currentUser.role == UserRole.ADMIN) "admin/" else "user/"
            val isSharedRoute = currentRoute.startsWith("review/")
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

    val startDestination = when (authState.currentUser?.role) {
        UserRole.ADMIN -> Screen.AdminDashboard.route
        UserRole.USER -> Screen.UserHome.route
        null -> Screen.Login.route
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
                onToggleTheme = onToggleTheme,
                onNavigateToRegister = {
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                onToggleTheme = onToggleTheme,
                onRegistrationSuccess = {
                    navController.popBackStack(Screen.Login.route, inclusive = false)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            AdminDashboardScreen(
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                onToggleTheme = onToggleTheme,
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
                }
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
                onNavigateBack = { navController.popBackStack() }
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
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.UserHome.route) {
            UserHomeScreen(
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                onToggleTheme = onToggleTheme,
                onQuizUnlocked = { quizId, shift ->
                    navController.navigate(Screen.QuizPlayer.createRoute(quizId, shift.name))
                },
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                }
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
                onFinishClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AttemptReview.route,
            arguments = listOf(
                navArgument(Screen.AttemptReview.ARG_ATTEMPT_ID) { type = NavType.StringType }
            )
        ) {
            AttemptReviewScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
