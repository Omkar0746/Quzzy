package com.practice.quzzy.presentation.user.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VpnKey
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.core.common.formatQuestionCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.AppearanceSettingsCard
import com.practice.quzzy.presentation.components.CompactSearchBar
import com.practice.quzzy.presentation.components.DeleteAccountConfirmDialog
import com.practice.quzzy.presentation.components.EditProfileDialog
import com.practice.quzzy.presentation.components.GradientHeroCard
import com.practice.quzzy.presentation.components.InfoBadgePill
import com.practice.quzzy.presentation.components.LogoutConfirmDialog
import com.practice.quzzy.presentation.components.PerformanceSummaryCard
import com.practice.quzzy.presentation.components.PhotoSourcePickerDialog
import com.practice.quzzy.presentation.components.ProfileAccountHeroCard
import com.practice.quzzy.presentation.components.ProfileAvatar
import com.practice.quzzy.presentation.components.ProfileDetailRow
import com.practice.quzzy.presentation.components.ProfileSettingsRow
import com.practice.quzzy.presentation.components.ProfileStatCard
import com.practice.quzzy.presentation.components.QuzzyLogo
import com.practice.quzzy.presentation.components.StaggeredEntrance
import com.practice.quzzy.presentation.components.quzzyTextFieldColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.rounded.Bolt
import com.practice.quzzy.presentation.user.components.AchievementBadgesStrip
import com.practice.quzzy.presentation.user.components.CollapsibleHowItWorksCard
import com.practice.quzzy.presentation.user.components.LearnerPerformanceHeroCard
import com.practice.quzzy.presentation.user.components.NewLearnerWelcomeCard
import com.practice.quzzy.presentation.user.components.RecentResultsSection
import com.practice.quzzy.presentation.user.components.SavedAdminsCarousel
import com.practice.quzzy.presentation.user.components.SearchModeSegmentedToggle
import com.practice.quzzy.presentation.user.viewmodels.HomeSearchMode
import com.practice.quzzy.presentation.user.viewmodels.QuizStatusFilter
import com.practice.quzzy.presentation.user.viewmodels.UserHomeUiState
import com.practice.quzzy.presentation.user.viewmodels.UserHomeViewModel
import com.practice.quzzy.presentation.user.viewmodels.UserTab
import com.practice.quzzy.ui.theme.ThemeMode
import com.practice.quzzy.ui.theme.quzzyExtras
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserHomeScreen(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    dynamicColorEnabled: Boolean,
    onDynamicColorChanged: (Boolean) -> Unit,
    onQuizUnlocked: (quizId: String, shift: ExamShift) -> Unit,
    onAttemptClick: (String) -> Unit,
    onEditProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onForgotPasswordClick: (email: String) -> Unit,
    modifier: Modifier = Modifier,
    userViewModel: UserHomeViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val uiState by userViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = authState.currentUser
    val userId = currentUser?.id.orEmpty()

    LaunchedEffect(userId) {
        userViewModel.bindUser(userId)
    }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

    var showEditProfileDialog by remember { mutableStateOf(false) }
    var showResetPasswordDialog by remember { mutableStateOf(false) }
    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }
    var showDeleteAccountDialog by remember { mutableStateOf(false) }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            coroutineScope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    ImageUtils.encodeBitmapToBase64(bitmap)
                }
                if (encoded != null) {
                    authViewModel.updateProfilePhoto(encoded)
                } else {
                    snackbarHostState.showSnackbar("Could not process captured photo.")
                }
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val encoded = withContext(Dispatchers.IO) {
                    ImageUtils.encodeUriToBase64(context, uri)
                }
                if (encoded != null) {
                    authViewModel.updateProfilePhoto(encoded)
                } else {
                    snackbarHostState.showSnackbar("Could not read selected image.")
                }
            }
        }
    }

    LaunchedEffect(uiState.unlockedQuizId) {
        val quizId = uiState.unlockedQuizId ?: return@LaunchedEffect
        val shift = uiState.unlockedShift
        userViewModel.consumeUnlockedQuiz()
        onQuizUnlocked(quizId, shift)
    }

    LaunchedEffect(authState.profileFeedback, authState.profileError) {
        val text = if (!showEditProfileDialog && !showDeleteAccountDialog) {
            authState.profileError ?: authState.profileFeedback
        } else {
            null
        }
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            authViewModel.clearProfileFeedback()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        QuzzyLogo(size = 36.dp)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = when (uiState.selectedTab) {
                                    UserTab.QUIZZES -> "Find Quizzes"
                                    UserTab.HISTORY -> "Attempt History"
                                    UserTab.PROFILE -> "Profile"
                                }
                            )
                            Text(
                                text = "Hello, ${currentUser?.name.orEmpty().ifBlank { "Learner" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.QUIZZES,
                    onClick = { userViewModel.onTabSelected(UserTab.QUIZZES) },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                    label = { Text("Quizzes") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.HISTORY,
                    onClick = { userViewModel.onTabSelected(UserTab.HISTORY) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.PROFILE,
                    onClick = { userViewModel.onTabSelected(UserTab.PROFILE) },
                    icon = { Icon(Icons.Default.Person, contentDescription = null) },
                    label = { Text("Profile") }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = {
                    fadeIn(tween(220)) togetherWith fadeOut(tween(160))
                },
                label = "userTabContent"
            ) { tab ->
                when (tab) {
                    UserTab.QUIZZES -> UserQuizzesTab(
                        uiState = uiState,
                        onSearchModeSelected = userViewModel::onSearchModeSelected,
                        onAdminIdInputChanged = userViewModel::onAdminIdInputChanged,
                        onDirectQuizIdInputChanged = userViewModel::onDirectQuizIdInputChanged,
                        onSearchByAdminIdClick = userViewModel::searchQuizzesByAdminId,
                        onJoinByQuizCodeClick = userViewModel::joinByDirectQuizCode,
                        onSearchRecentAdminClick = userViewModel::searchWithAdminId,
                        onTogglePinAdminClick = userViewModel::togglePinAdminId,
                        onRemoveRecentAdminClick = userViewModel::removeRecentAdminId,
                        onClearRecentAdminsClick = userViewModel::clearRecentAdminIds,
                        onCategorySelected = userViewModel::onCategorySelected,
                        onStatusFilterSelected = userViewModel::onStatusFilterSelected,
                        onRefreshQuizzes = userViewModel::refreshActiveAdminQuizzes,
                        onClearAdminSearch = userViewModel::clearAdminSearch,
                        onQuizStartRequested = userViewModel::onQuizStartRequested,
                        onAttemptReviewClick = onAttemptClick,
                        onSeeAllHistoryClick = { userViewModel.onTabSelected(UserTab.HISTORY) }
                    )

                    UserTab.HISTORY -> UserHistoryTab(
                        attempts = uiState.attempts,
                        isLoading = uiState.isLoadingAttempts,
                        errorMessage = uiState.errorMessage,
                        onAttemptClick = onAttemptClick
                    )

                    UserTab.PROFILE -> UserProfileTab(
                        user = currentUser,
                        attempts = uiState.attempts,
                        themeMode = themeMode,
                        onThemeModeSelected = onThemeModeSelected,
                        dynamicColorEnabled = dynamicColorEnabled,
                        onDynamicColorChanged = onDynamicColorChanged,
                        hasPasswordProvider = authState.hasPasswordProvider,
                        isUpdatingProfile = authState.isUpdatingProfile,
                        onPickPhotoClick = { showPhotoSourceDialog = true },
                        onEditProfileClick = onEditProfileClick,
                        onChangePasswordClick = onChangePasswordClick,
                        onSignOutClick = { showLogoutConfirmDialog = true },
                        onDeleteAccountClick = {
                            authViewModel.clearProfileFeedback()
                            showDeleteAccountDialog = true
                        }
                    )
                }
            }
        }
    }

    uiState.quizPendingUnlock?.let { quiz ->
        AlertDialog(
            onDismissRequest = userViewModel::dismissQuizCodeDialog,
            icon = { Icon(Icons.Default.Key, contentDescription = null) },
            title = { Text("Enter Quiz ID") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Enter the unique Quiz ID provided by your admin to start \"${quiz.title}\".",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = uiState.quizCodeInput,
                        onValueChange = userViewModel::onQuizCodeInputChanged,
                        label = { Text("Quiz ID") },
                        placeholder = { Text("e.g. QZ-7K3M9P") },
                        leadingIcon = { Icon(Icons.Rounded.VpnKey, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        colors = quzzyTextFieldColors(),
                        isError = uiState.quizCodeError != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { userViewModel.verifyAndStartQuiz() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Assigned Exam Shift",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ExamShift.assignableEntries.forEach { shift ->
                                FilterChip(
                                    selected = uiState.selectedShift == shift,
                                    onClick = { userViewModel.onShiftSelected(shift) },
                                    label = { Text(shift.label.replace(" Shift", "")) }
                                )
                            }
                        }
                        Text(
                            text = uiState.selectedShift.timeRange,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Exam protection: screenshots & copying are disabled. Leaving the app twice auto-submits.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                    val codeError = uiState.quizCodeError
                    if (codeError != null) {
                        Text(
                            text = codeError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = userViewModel::verifyAndStartQuiz) {
                    Text("Start Quiz")
                }
            },
            dismissButton = {
                TextButton(onClick = userViewModel::dismissQuizCodeDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    uiState.alreadyAttemptedQuizTitle?.let { quizTitle ->
        AlertDialog(
            onDismissRequest = userViewModel::dismissAlreadyAttemptedDialog,
            icon = {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("One Attempt Only") },
            text = {
                Text(
                    "You have already completed \"$quizTitle\". Each quiz can only be attempted once."
                )
            },
            confirmButton = {
                Button(onClick = userViewModel::dismissAlreadyAttemptedDialog) {
                    Text("OK")
                }
            }
        )
    }

    if (showEditProfileDialog && currentUser != null) {
        EditProfileDialog(
            initialName = currentUser.name,
            initialMobile = currentUser.mobileNumber,
            isSaving = authState.isUpdatingProfile,
            errorMessage = authState.profileError,
            onDismiss = {
                authViewModel.clearProfileFeedback()
                showEditProfileDialog = false
            },
            onSave = { name, mobile ->
                authViewModel.updateProfile(name, mobile) {
                    showEditProfileDialog = false
                }
            }
        )
    }

    if (showPhotoSourceDialog) {
        PhotoSourcePickerDialog(
            photoBase64 = currentUser?.photoBase64,
            name = currentUser?.name.orEmpty(),
            onTakePhotoClick = { cameraLauncher.launch(null) },
            onPickFromGalleryClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemovePhotoClick = { authViewModel.updateProfilePhoto(null) },
            onDismiss = { showPhotoSourceDialog = false }
        )
    }

    if (showLogoutConfirmDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutConfirmDialog = false
                authViewModel.signOut()
            },
            onDismiss = { showLogoutConfirmDialog = false }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmDialog(
            isDeleting = authState.isUpdatingProfile,
            errorMessage = authState.profileError,
            hasPasswordProvider = authState.hasPasswordProvider,
            onForgotPasswordClick = { onForgotPasswordClick(currentUser?.email.orEmpty()) },
            onConfirmDelete = { password ->
                authViewModel.deleteAccount(password) {
                    showDeleteAccountDialog = false
                }
            },
            onDismiss = {
                authViewModel.clearProfileFeedback()
                showDeleteAccountDialog = false
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun UserQuizzesTab(
    uiState: UserHomeUiState,
    onSearchModeSelected: (HomeSearchMode) -> Unit,
    onAdminIdInputChanged: (String) -> Unit,
    onDirectQuizIdInputChanged: (String) -> Unit,
    onSearchByAdminIdClick: () -> Unit,
    onJoinByQuizCodeClick: () -> Unit,
    onSearchRecentAdminClick: (String) -> Unit,
    onTogglePinAdminClick: (String) -> Unit,
    onRemoveRecentAdminClick: (String) -> Unit,
    onClearRecentAdminsClick: () -> Unit,
    onCategorySelected: (String) -> Unit,
    onStatusFilterSelected: (QuizStatusFilter) -> Unit,
    onRefreshQuizzes: () -> Unit,
    onClearAdminSearch: () -> Unit,
    onQuizStartRequested: (Quiz) -> Unit,
    onAttemptReviewClick: (String) -> Unit,
    onSeeAllHistoryClick: () -> Unit
) {
    val attemptsByQuiz = remember(uiState.attempts) {
        uiState.attempts.associateBy { it.quizId }
    }
    var howItWorksExpanded by remember(uiState.attempts.isEmpty()) {
        mutableStateOf(uiState.attempts.isEmpty())
    }
    var userToggledHowItWorks by remember { mutableStateOf(false) }
    val homeScrollState = rememberScrollState()

    LaunchedEffect(howItWorksExpanded, userToggledHowItWorks) {
        if (howItWorksExpanded && userToggledHowItWorks) {
            // Smoothly follow the expand animation so all 3 steps are immediately visible.
            delay(140.milliseconds)
            homeScrollState.animateScrollTo(homeScrollState.maxValue)
            delay(240.milliseconds)
            homeScrollState.animateScrollTo(homeScrollState.maxValue)
            userToggledHowItWorks = false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(10.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.quzzyExtras.cardBorder),
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (MaterialTheme.quzzyExtras.isDark) 0.dp else 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SearchModeSegmentedToggle(
                    selectedMode = uiState.searchMode,
                    onModeSelected = onSearchModeSelected
                )

                AnimatedContent(
                    targetState = uiState.searchMode,
                    transitionSpec = {
                        val forward = targetState == HomeSearchMode.QUIZ_ID
                        (slideInHorizontally(tween(240)) { if (forward) it / 4 else -it / 4 } + fadeIn(tween(200))) togetherWith
                            (slideOutHorizontally(tween(200)) { if (forward) -it / 4 else it / 4 } + fadeOut(tween(160)))
                    },
                    label = "searchModeInput"
                ) { mode ->
                    if (mode == HomeSearchMode.ADMIN_ID) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactSearchBar(
                                query = uiState.adminIdInput,
                                onQueryChange = onAdminIdInputChanged,
                                placeholder = "ADM-XXXXXXXX",
                                leadingIcon = Icons.Default.Badge,
                                onSearch = onSearchByAdminIdClick,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onSearchByAdminIdClick,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(46.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = "Find quizzes",
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Find")
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            CompactSearchBar(
                                query = uiState.directQuizIdInput,
                                onQueryChange = onDirectQuizIdInputChanged,
                                placeholder = "QZ-XXXXXX",
                                leadingIcon = Icons.Rounded.Bolt,
                                onSearch = onJoinByQuizCodeClick,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = onJoinByQuizCodeClick,
                                enabled = !uiState.isFindingByQuizCode,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 14.dp),
                                modifier = Modifier.height(46.dp)
                            ) {
                                if (uiState.isFindingByQuizCode) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Join quiz",
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Join")
                                }
                            }
                        }
                    }
                }

                if (uiState.activeAdminId != null) {
                    InputChip(
                        selected = true,
                        onClick = onClearAdminSearch,
                        label = {
                            Text(
                                text = "Admin: ${uiState.activeAdminId}",
                                fontFamily = FontFamily.Monospace
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Clear filter",
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    )
                }

                if (uiState.searchErrorMessage != null) {
                    Text(
                        text = uiState.searchErrorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        if (uiState.activeAdminId != null) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(top = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                QuizStatusFilter.entries.forEach { status ->
                    FilterChip(
                        selected = uiState.statusFilter == status,
                        onClick = { onStatusFilterSelected(status) },
                        label = { Text(status.label) }
                    )
                }
                if (uiState.availableCategories.isNotEmpty()) {
                    uiState.availableCategories.filter { it != "All" }.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory.equals(category, ignoreCase = true),
                            onClick = {
                                val next = if (uiState.selectedCategory.equals(category, ignoreCase = true)) {
                                    "All"
                                } else {
                                    category
                                }
                                onCategorySelected(next)
                            },
                            label = { Text(category) }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            when {
                uiState.isLoadingQuizzes -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                uiState.activeAdminId == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(homeScrollState)
                            .padding(bottom = 18.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        if (uiState.attempts.isNotEmpty()) {
                            StaggeredEntrance(index = 0) {
                                LearnerPerformanceHeroCard(
                                    totalAttempts = uiState.attempts.size,
                                    averagePercent = uiState.averagePercent,
                                    bestPercent = uiState.bestPercent,
                                    passRatePercent = uiState.passRatePercent,
                                    passStreak = uiState.currentPassStreak,
                                    trendAttempts = uiState.recentTrendAttempts,
                                    onAttemptClick = onAttemptReviewClick
                                )
                            }
                        } else {
                            StaggeredEntrance(index = 0) {
                                NewLearnerWelcomeCard()
                            }
                        }

                        if (uiState.orderedSavedAdminIds.isNotEmpty()) {
                            StaggeredEntrance(index = 1) {
                                SavedAdminsCarousel(
                                    adminIds = uiState.orderedSavedAdminIds,
                                    pinnedAdminIds = uiState.pinnedAdminIds,
                                    onAdminClick = onSearchRecentAdminClick,
                                    onTogglePinClick = onTogglePinAdminClick,
                                    onRemoveClick = onRemoveRecentAdminClick,
                                    onClearAllClick = onClearRecentAdminsClick
                                )
                            }
                        }

                        if (uiState.attempts.isNotEmpty()) {
                            StaggeredEntrance(index = 2) {
                                AchievementBadgesStrip(badges = uiState.badges)
                            }

                            StaggeredEntrance(index = 3) {
                                RecentResultsSection(
                                    attempts = uiState.recentAttempts,
                                    onAttemptClick = onAttemptReviewClick,
                                    onSeeAllClick = onSeeAllHistoryClick
                                )
                            }
                        }

                        StaggeredEntrance(index = 4) {
                            CollapsibleHowItWorksCard(
                                expanded = howItWorksExpanded,
                                onToggleExpanded = {
                                    userToggledHowItWorks = !howItWorksExpanded
                                    howItWorksExpanded = !howItWorksExpanded
                                }
                            )
                        }
                    }
                }

                uiState.quizzes.isEmpty() -> {
                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefreshQuizzes,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No published quizzes found for ${uiState.activeAdminId}.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                uiState.filteredQuizzes.isEmpty() -> {
                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefreshQuizzes,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No quizzes match the selected filters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                else -> {
                    PullToRefreshBox(
                        isRefreshing = uiState.isRefreshing,
                        onRefresh = onRefreshQuizzes,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(bottom = 16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(uiState.filteredQuizzes, key = { _, q -> q.id }) { index, quiz ->
                            val existingAttempt = attemptsByQuiz[quiz.id]
                            val isAttempted = existingAttempt != null
                            val accentColor = if (isAttempted) {
                                MaterialTheme.quzzyExtras.success
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                            StaggeredEntrance(index = index) {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(
                                            enabled = isAttempted || (quiz.questionCount > 0 && !uiState.isCheckingAttempt)
                                        ) { onQuizStartRequested(quiz) },
                                    shape = RoundedCornerShape(18.dp),
                                    elevation = CardDefaults.cardElevation(
                                        defaultElevation = if (MaterialTheme.quzzyExtras.isDark) 0.dp else 2.dp
                                    )
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(4.dp)
                                                .background(accentColor)
                                        )
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(14.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = quiz.title,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(8.dp))
                                                InfoBadgePill(
                                                    text = quiz.category,
                                                    icon = Icons.Default.Category,
                                                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                                )
                                            }

                                            if (quiz.description.isNotBlank()) {
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = quiz.description,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Spacer(modifier = Modifier.height(10.dp))

                                            FlowRow(
                                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                                verticalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                InfoBadgePill(
                                                    text = "${quiz.durationMinutes} min",
                                                    icon = Icons.Default.Schedule
                                                )
                                                InfoBadgePill(
                                                    text = formatQuestionCount(quiz.questionCount),
                                                    icon = Icons.AutoMirrored.Filled.HelpOutline
                                                )
                                                if (existingAttempt != null && existingAttempt.totalQuestions > 0) {
                                                    val pct = computePercentage(existingAttempt.score, existingAttempt.totalQuestions)
                                                    InfoBadgePill(
                                                        text = "Score: ${existingAttempt.score}/${existingAttempt.totalQuestions} ($pct%)",
                                                        icon = Icons.Default.EmojiEvents,
                                                        containerColor = MaterialTheme.quzzyExtras.successContainer,
                                                        contentColor = MaterialTheme.quzzyExtras.success
                                                    )
                                                }
                                            }

                                            Spacer(modifier = Modifier.height(12.dp))

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                if (isAttempted && existingAttempt != null) {
                                                    OutlinedButton(
                                                        onClick = { onQuizStartRequested(quiz) },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.CheckCircle,
                                                            contentDescription = null,
                                                            tint = MaterialTheme.quzzyExtras.success,
                                                            modifier = Modifier.size(18.dp)
                                                        )
                                                        Spacer(modifier = Modifier.width(6.dp))
                                                        Text("Done")
                                                    }
                                                    FilledTonalButton(
                                                        onClick = { onAttemptReviewClick(existingAttempt.id) },
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Text("Review Answers")
                                                    }
                                                } else {
                                                    FilledTonalButton(
                                                        onClick = { onQuizStartRequested(quiz) },
                                                        enabled = quiz.questionCount > 0 && !uiState.isCheckingAttempt,
                                                        shape = RoundedCornerShape(12.dp)
                                                    ) {
                                                        Icon(Icons.Default.PlayArrow, contentDescription = null)
                                                        Spacer(modifier = Modifier.width(4.dp))
                                                        Text("Start Quiz")
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserProfileTab(
    user: User?,
    attempts: List<QuizAttempt>,
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    dynamicColorEnabled: Boolean,
    onDynamicColorChanged: (Boolean) -> Unit,
    hasPasswordProvider: Boolean,
    isUpdatingProfile: Boolean,
    onPickPhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onChangePasswordClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    val percentages = attempts.mapNotNull { attempt ->
        if (attempt.totalQuestions > 0) (attempt.score * 100) / attempt.totalQuestions else null
    }
    val averagePercent = if (percentages.isNotEmpty()) "${percentages.average().toInt()}%" else "—"
    val bestPercent = if (percentages.isNotEmpty()) "${percentages.max()}%" else "—"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        ProfileAccountHeroCard(
            photoBase64 = user?.photoBase64,
            name = user?.name.orEmpty().ifBlank { "Learner" },
            roleLabel = "Quiz User",
            email = user?.email.orEmpty(),
            mobileNumber = user?.mobileNumber.orEmpty(),
            memberSinceText = if ((user?.createdAt ?: 0L) > 0L) {
                formatTimestamp(user?.createdAt ?: 0L)
            } else {
                null
            },
            isUpdatingProfile = isUpdatingProfile,
            onPickPhotoClick = onPickPhotoClick,
            onEditProfileClick = onEditProfileClick
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard(
                label = "Taken",
                value = attempts.size.toString(),
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                label = "Avg Score",
                value = averagePercent,
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                label = "Best Score",
                value = bestPercent,
                modifier = Modifier.weight(1f)
            )
        }

        AppearanceSettingsCard(
            themeMode = themeMode,
            onThemeModeSelected = onThemeModeSelected,
            dynamicColorEnabled = dynamicColorEnabled,
            onDynamicColorChanged = onDynamicColorChanged
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileSettingsRow(
                    icon = Icons.Default.Edit,
                    title = "Update Profile",
                    subtitle = "Edit your name, mobile number & photo",
                    onClick = onEditProfileClick
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfileSettingsRow(
                    icon = Icons.Default.LockReset,
                    title = if (hasPasswordProvider) "Change Password" else "Create Password",
                    subtitle = if (hasPasswordProvider) {
                        "Update password using your current password"
                    } else {
                        "Set a password for email sign-in too"
                    },
                    onClick = onChangePasswordClick
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp)
        ) {
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                ProfileSettingsRow(
                    icon = Icons.AutoMirrored.Filled.Logout,
                    title = "Sign Out",
                    subtitle = "Log out of this account",
                    tint = MaterialTheme.colorScheme.secondary,
                    showChevron = false,
                    onClick = onSignOutClick
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                ProfileSettingsRow(
                    icon = Icons.Default.DeleteForever,
                    title = "Delete Account",
                    subtitle = "Permanently remove your account & data",
                    tint = MaterialTheme.colorScheme.error,
                    showChevron = false,
                    onClick = onDeleteAccountClick
                )
            }
        }
    }
}

@Composable
private fun UserHistoryTab(
    attempts: List<QuizAttempt>,
    isLoading: Boolean,
    errorMessage: String?,
    onAttemptClick: (String) -> Unit
) {
    when {
        isLoading && attempts.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        errorMessage != null && attempts.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        attempts.isEmpty() -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.History,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "No attempt history",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "You haven't completed any quizzes yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            val percentages = attempts.mapNotNull { attempt ->
                if (attempt.totalQuestions > 0) computePercentage(attempt.score, attempt.totalQuestions) else null
            }
            val avgPercent = if (percentages.isNotEmpty()) {
                kotlin.math.round(percentages.average()).toInt()
            } else {
                0
            }
            val bestPercent = percentages.maxOrNull() ?: 0

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    PerformanceSummaryCard(
                        title = "Your Progress",
                        subtitle = "${attempts.size} completed • Best score $bestPercent%",
                        primaryValue = "$avgPercent%",
                        primaryLabel = "Average",
                        progress = avgPercent / 100f
                    )
                }
                items(attempts, key = { it.id }) { attempt ->
                    val percentage = computePercentage(attempt.score, attempt.totalQuestions)
                    val scoreTint = when {
                        percentage >= 75 -> MaterialTheme.quzzyExtras.success
                        percentage >= 50 -> MaterialTheme.quzzyExtras.warning
                        else -> MaterialTheme.colorScheme.error
                    }
                    val scoreBg = when {
                        percentage >= 75 -> MaterialTheme.quzzyExtras.successContainer
                        percentage >= 50 -> MaterialTheme.quzzyExtras.warningContainer
                        else -> MaterialTheme.colorScheme.errorContainer
                    }
                    val shift = ExamShift.fromName(attempt.shift)
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAttemptClick(attempt.id) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = attempt.quizTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${shift.label} • ${formatTimestamp(attempt.submittedAt)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Tap to review answers",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = scoreBg
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = "${attempt.score}/${attempt.totalQuestions}",
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = scoreTint
                                        )
                                        Text(
                                            text = "$percentage%",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = scoreTint
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Review answers",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
