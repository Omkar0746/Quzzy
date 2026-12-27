package com.practice.quzzy.presentation.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.presentation.admin.AdminDashboardScreen
import com.practice.quzzy.presentation.admin.AdminDashboardViewModel
import com.practice.quzzy.presentation.admin.ManageQuestionsScreen
import com.practice.quzzy.presentation.admin.ManageQuestionsViewModel
import com.practice.quzzy.presentation.admin.QuizEditorScreen
import com.practice.quzzy.presentation.admin.QuizEditorViewModel
import com.practice.quzzy.presentation.auth.AuthViewModel
import com.practice.quzzy.presentation.auth.LoginScreen
import com.practice.quzzy.presentation.auth.RegisterScreen
import com.practice.quzzy.presentation.user.QuizPlayerScreen
import com.practice.quzzy.presentation.user.QuizPlayerViewModel
import com.practice.quzzy.presentation.user.UserHomeScreen
import com.practice.quzzy.presentation.user.UserHomeViewModel

@Composable
fun QuzzyNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    if (authState.isCheckingSession) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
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
            if (!currentRoute.startsWith(expectedPrefix)) {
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
        modifier = modifier
    ) {
        composable(Screen.Login.route) {
            LoginScreen(
                uiState = authState,
                onRoleSelected = authViewModel::onRoleSelected,
                onEmailChanged = authViewModel::onEmailChanged,
                onPasswordChanged = authViewModel::onPasswordChanged,
                onSignInClick = authViewModel::signIn,
                onNavigateToRegister = {
                    authViewModel.clearMessages()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                uiState = authState,
                onNameChanged = authViewModel::onNameChanged,
                onEmailChanged = authViewModel::onEmailChanged,
                onMobileNumberChanged = authViewModel::onMobileNumberChanged,
                onPasswordChanged = authViewModel::onPasswordChanged,
                onConfirmPasswordChanged = authViewModel::onConfirmPasswordChanged,
                onRegisterClick = authViewModel::registerAccount,
                onRegistrationSuccess = {
                    authViewModel.consumeRegistrationCompleted()
                    navController.popBackStack(Screen.Login.route, inclusive = false)
                },
                onNavigateBack = {
                    authViewModel.clearMessages()
                    navController.popBackStack()
                }
            )
        }

        composable(Screen.AdminDashboard.route) {
            val adminViewModel: AdminDashboardViewModel = hiltViewModel()
            val adminState by adminViewModel.uiState.collectAsStateWithLifecycle()
            val adminUid = authState.currentUser?.id.orEmpty()
            val adminCode = authState.currentUser?.adminId.orEmpty()

            LaunchedEffect(adminUid, adminCode) {
                adminViewModel.bindAdmin(creatorUid = adminUid, adminId = adminCode)
            }

            AdminDashboardScreen(
                currentUser = authState.currentUser,
                uiState = adminState,
                onTabSelected = adminViewModel::onTabSelected,
                onCreateQuizClick = {
                    navController.navigate(Screen.QuizEditor.createRoute("new"))
                },
                onEditQuizClick = { quizId ->
                    navController.navigate(Screen.QuizEditor.createRoute(quizId))
                },
                onManageQuestionsClick = { quizId ->
                    navController.navigate(Screen.ManageQuestions.createRoute(quizId))
                },
                onGenerateQuizCode = adminViewModel::generateQuizCode,
                onTogglePublishQuiz = adminViewModel::togglePublishQuiz,
                onRequestDeleteQuiz = adminViewModel::requestDeleteQuiz,
                onConfirmDeleteQuiz = adminViewModel::confirmDeleteQuiz,
                onDismissDeleteDialog = adminViewModel::dismissDeleteDialog,
                onClearFeedback = adminViewModel::clearFeedback,
                onSignOutClick = authViewModel::signOut
            )
        }

        composable(
            route = Screen.QuizEditor.route,
            arguments = listOf(navArgument(Screen.QuizEditor.ARG_QUIZ_ID) { type = NavType.StringType })
        ) {
            val editorViewModel: QuizEditorViewModel = hiltViewModel()
            val editorState by editorViewModel.uiState.collectAsStateWithLifecycle()
            QuizEditorScreen(
                uiState = editorState,
                onTitleChanged = editorViewModel::onTitleChanged,
                onDescriptionChanged = editorViewModel::onDescriptionChanged,
                onCategoryChanged = editorViewModel::onCategoryChanged,
                onDurationChanged = editorViewModel::onDurationChanged,
                onSaveClick = {
                    editorViewModel.saveQuiz(
                        adminUserId = authState.currentUser?.id.orEmpty(),
                        adminCode = authState.currentUser?.adminId.orEmpty()
                    )
                },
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
            val questionsViewModel: ManageQuestionsViewModel = hiltViewModel()
            val questionsState by questionsViewModel.uiState.collectAsStateWithLifecycle()
            ManageQuestionsScreen(
                uiState = questionsState,
                onOpenAddDialog = questionsViewModel::openAddDialog,
                onDismissAddDialog = questionsViewModel::dismissAddDialog,
                onQuestionTextChanged = questionsViewModel::onQuestionTextChanged,
                onOptionChanged = questionsViewModel::onOptionChanged,
                onCorrectOptionSelected = questionsViewModel::onCorrectOptionSelected,
                onAddQuestionClick = questionsViewModel::addQuestion,
                onDeleteQuestionClick = questionsViewModel::deleteQuestion,
                onTogglePublishClick = questionsViewModel::togglePublishQuiz,
                onClearFeedback = questionsViewModel::clearFeedback,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.UserHome.route) {
            val userViewModel: UserHomeViewModel = hiltViewModel()
            val userState by userViewModel.uiState.collectAsStateWithLifecycle()
            val userId = authState.currentUser?.id.orEmpty()

            LaunchedEffect(userId) {
                userViewModel.bindUser(userId)
            }

            UserHomeScreen(
                currentUser = authState.currentUser,
                uiState = userState,
                onTabSelected = userViewModel::onTabSelected,
                onAdminIdInputChanged = userViewModel::onAdminIdInputChanged,
                onSearchByAdminIdClick = userViewModel::searchQuizzesByAdminId,
                onClearAdminSearch = userViewModel::clearAdminSearch,
                onQuizStartRequested = userViewModel::onQuizStartRequested,
                onQuizCodeInputChanged = userViewModel::onQuizCodeInputChanged,
                onVerifyAndStartQuiz = userViewModel::verifyAndStartQuiz,
                onDismissQuizCodeDialog = userViewModel::dismissQuizCodeDialog,
                onDismissAlreadyAttemptedDialog = userViewModel::dismissAlreadyAttemptedDialog,
                onQuizUnlocked = { quizId ->
                    userViewModel.consumeUnlockedQuiz()
                    navController.navigate(Screen.QuizPlayer.createRoute(quizId))
                },
                onSignOutClick = authViewModel::signOut
            )
        }

        composable(
            route = Screen.QuizPlayer.route,
            arguments = listOf(
                navArgument(Screen.QuizPlayer.ARG_QUIZ_ID) { type = NavType.StringType }
            )
        ) {
            val playerViewModel: QuizPlayerViewModel = hiltViewModel()
            val playerState by playerViewModel.uiState.collectAsStateWithLifecycle()
            val currentUser = authState.currentUser

            LaunchedEffect(currentUser?.id, currentUser?.name) {
                playerViewModel.bindUser(
                    userId = currentUser?.id.orEmpty(),
                    userName = currentUser?.name.orEmpty()
                )
            }

            QuizPlayerScreen(
                uiState = playerState,
                onSelectOption = playerViewModel::selectOption,
                onPreviousClick = playerViewModel::previousQuestion,
                onNextClick = playerViewModel::nextQuestion,
                onRequestSubmit = playerViewModel::requestSubmit,
                onConfirmSubmit = playerViewModel::submitQuiz,
                onDismissSubmitDialog = playerViewModel::dismissSubmitDialog,
                onFinishClick = { navController.popBackStack() }
            )
        }
    }
}
