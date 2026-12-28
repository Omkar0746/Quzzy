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
import com.practice.quzzy.presentation.components.FloatingQuzzyLogo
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
import com.practice.quzzy.presentation.admin.QuizResultsDetailScreen
import com.practice.quzzy.presentation.admin.QuizResultsDetailViewModel
import com.practice.quzzy.presentation.auth.AuthViewModel
import com.practice.quzzy.presentation.auth.LoginScreen
import com.practice.quzzy.presentation.auth.RegisterScreen
import com.practice.quzzy.presentation.review.AttemptReviewScreen
import com.practice.quzzy.presentation.review.AttemptReviewViewModel
import com.practice.quzzy.presentation.user.QuizPlayerScreen
import com.practice.quzzy.presentation.user.QuizPlayerViewModel
import com.practice.quzzy.presentation.user.UserHomeScreen
import com.practice.quzzy.presentation.user.UserHomeViewModel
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
                uiState = authState,
                onRoleSelected = authViewModel::onRoleSelected,
                onEmailChanged = authViewModel::onEmailChanged,
                onPasswordChanged = authViewModel::onPasswordChanged,
                onSignInClick = authViewModel::signIn,
                onGoogleAuthToken = authViewModel::continueWithGoogle,
                onGoogleAuthError = authViewModel::onGoogleAuthError,
                onToggleTheme = onToggleTheme,
                onClearSuccessMessage = authViewModel::clearMessages,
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
                onGoogleAuthToken = authViewModel::continueWithGoogle,
                onGoogleAuthError = authViewModel::onGoogleAuthError,
                onToggleTheme = onToggleTheme,
                onRegistrationSuccess = {
                    authViewModel.consumeRegistrationCompleted()
                    navController.popBackStack(Screen.Login.route, inclusive = false)
                },
                onNavigateBack = {
                    authViewModel.clearMessagesForBackToLogin()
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
                isUpdatingProfile = authState.isUpdatingProfile,
                profileFeedback = authState.profileFeedback,
                profileError = authState.profileError,
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                onToggleTheme = onToggleTheme,
                onTabSelected = adminViewModel::onTabSelected,
                onQuizSearchQueryChanged = adminViewModel::onQuizSearchQueryChanged,
                onResultsSearchQueryChanged = adminViewModel::onResultsSearchQueryChanged,
                onQuizStatusFilterSelected = adminViewModel::onQuizStatusFilterSelected,
                onReportFilterSelected = adminViewModel::onReportFilterSelected,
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
                onResultQuizClick = { quizId ->
                    navController.navigate(Screen.QuizResultsDetail.createRoute(quizId))
                },
                onToggleReportStatus = adminViewModel::toggleReportStatus,
                onUpdateProfile = authViewModel::updateProfile,
                onUpdateProfilePhoto = authViewModel::updateProfilePhoto,
                onSendPasswordReset = authViewModel::sendPasswordResetEmail,
                onDeleteAccount = authViewModel::deleteAccount,
                onClearProfileFeedback = authViewModel::clearProfileFeedback,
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
                onPassingScoreChanged = editorViewModel::onPassingScoreChanged,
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
                onOpenEditDialog = questionsViewModel::openEditDialog,
                onDismissQuestionDialog = questionsViewModel::dismissQuestionDialog,
                onQuestionTextChanged = questionsViewModel::onQuestionTextChanged,
                onOptionChanged = questionsViewModel::onOptionChanged,
                onCorrectOptionSelected = questionsViewModel::onCorrectOptionSelected,
                onSetProcessingImage = questionsViewModel::setProcessingImage,
                onQuestionImageSelected = questionsViewModel::onQuestionImageSelected,
                onQuestionImageError = questionsViewModel::onQuestionImageError,
                onSaveQuestionClick = questionsViewModel::saveQuestion,
                onDeleteQuestionClick = questionsViewModel::deleteQuestion,
                onTogglePublishClick = questionsViewModel::togglePublishQuiz,
                onClearFeedback = questionsViewModel::clearFeedback,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.QuizResultsDetail.route,
            arguments = listOf(
                navArgument(Screen.QuizResultsDetail.ARG_QUIZ_ID) { type = NavType.StringType }
            )
        ) {
            val detailViewModel: QuizResultsDetailViewModel = hiltViewModel()
            val detailState by detailViewModel.uiState.collectAsStateWithLifecycle()
            val adminCode = authState.currentUser?.adminId.orEmpty()

            LaunchedEffect(adminCode) {
                detailViewModel.bindAdmin(adminCode)
            }

            QuizResultsDetailScreen(
                uiState = detailState,
                onShiftFilterSelected = detailViewModel::onShiftFilterSelected,
                onSearchQueryChanged = detailViewModel::onSearchQueryChanged,
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                },
                onEditShiftClick = detailViewModel::openShiftEditDialog,
                onDismissShiftDialog = detailViewModel::dismissShiftEditDialog,
                onAssignShift = detailViewModel::assignShift,
                onBuildCsv = detailViewModel::buildCsvReport,
                onClearFeedback = detailViewModel::clearFeedback,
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
                isUpdatingProfile = authState.isUpdatingProfile,
                profileFeedback = authState.profileFeedback,
                profileError = authState.profileError,
                themeMode = themeMode,
                onThemeModeSelected = onThemeModeSelected,
                onToggleTheme = onToggleTheme,
                onTabSelected = userViewModel::onTabSelected,
                onAdminIdInputChanged = userViewModel::onAdminIdInputChanged,
                onSearchByAdminIdClick = userViewModel::searchQuizzesByAdminId,
                onSearchRecentAdminClick = userViewModel::searchWithAdminId,
                onRemoveRecentAdminClick = userViewModel::removeRecentAdminId,
                onClearRecentAdminsClick = userViewModel::clearRecentAdminIds,
                onCategorySelected = userViewModel::onCategorySelected,
                onClearAdminSearch = userViewModel::clearAdminSearch,
                onQuizStartRequested = userViewModel::onQuizStartRequested,
                onQuizCodeInputChanged = userViewModel::onQuizCodeInputChanged,
                onShiftSelected = userViewModel::onShiftSelected,
                onVerifyAndStartQuiz = userViewModel::verifyAndStartQuiz,
                onDismissQuizCodeDialog = userViewModel::dismissQuizCodeDialog,
                onDismissAlreadyAttemptedDialog = userViewModel::dismissAlreadyAttemptedDialog,
                onQuizUnlocked = { quizId ->
                    val shift = userState.unlockedShift.name
                    userViewModel.consumeUnlockedQuiz()
                    navController.navigate(Screen.QuizPlayer.createRoute(quizId, shift))
                },
                onAttemptClick = { attemptId ->
                    navController.navigate(Screen.AttemptReview.createRoute(attemptId))
                },
                onUpdateProfile = authViewModel::updateProfile,
                onUpdateProfilePhoto = authViewModel::updateProfilePhoto,
                onSendPasswordReset = authViewModel::sendPasswordResetEmail,
                onDeleteAccount = authViewModel::deleteAccount,
                onClearProfileFeedback = authViewModel::clearProfileFeedback,
                onSignOutClick = authViewModel::signOut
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
                onGoToQuestion = playerViewModel::goToQuestion,
                onReportCurrentQuestion = playerViewModel::openReportCurrentQuestion,
                onReportResultQuestion = playerViewModel::openReportForQuestion,
                onDismissReportDialog = playerViewModel::dismissReportDialog,
                onSubmitReport = playerViewModel::submitReport,
                onClearReportMessage = playerViewModel::clearReportMessage,
                onRequestSubmit = playerViewModel::requestSubmit,
                onConfirmSubmit = playerViewModel::submitQuiz,
                onDismissSubmitDialog = playerViewModel::dismissSubmitDialog,
                onAppBackgrounded = playerViewModel::onAppBackgrounded,
                onDismissAppSwitchWarning = playerViewModel::dismissAppSwitchWarning,
                onFinishClick = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.AttemptReview.route,
            arguments = listOf(
                navArgument(Screen.AttemptReview.ARG_ATTEMPT_ID) { type = NavType.StringType }
            )
        ) {
            val reviewViewModel: AttemptReviewViewModel = hiltViewModel()
            val reviewState by reviewViewModel.uiState.collectAsStateWithLifecycle()
            val currentUser = authState.currentUser
            AttemptReviewScreen(
                uiState = reviewState,
                canReportQuestions = currentUser?.role == UserRole.USER,
                onFilterSelected = reviewViewModel::onFilterSelected,
                onOpenReportDialog = reviewViewModel::openReportDialog,
                onDismissReportDialog = reviewViewModel::dismissReportDialog,
                onSubmitReport = { reason, message ->
                    reviewViewModel.submitReport(
                        reason = reason,
                        message = message,
                        reporterId = currentUser?.id.orEmpty(),
                        reporterName = currentUser?.name.orEmpty()
                    )
                },
                onClearReportFeedback = reviewViewModel::clearReportFeedback,
                onRetryClick = reviewViewModel::loadAttempt,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
