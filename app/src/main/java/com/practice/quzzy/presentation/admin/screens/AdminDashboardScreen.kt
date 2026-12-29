package com.practice.quzzy.presentation.admin.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material3.HorizontalDivider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.presentation.admin.viewmodels.AdminDashboardViewModel
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.core.common.formatAttemptCount
import com.practice.quzzy.core.common.formatQuestionCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.ReportStatus
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.presentation.admin.viewmodels.AdminDashboardUiState
import com.practice.quzzy.presentation.admin.viewmodels.AdminTab
import com.practice.quzzy.presentation.admin.viewmodels.QuizStatusFilter
import com.practice.quzzy.presentation.admin.viewmodels.ReportFilter
import com.practice.quzzy.presentation.admin.scoreColor
import com.practice.quzzy.presentation.components.AppearanceSettingsCard
import com.practice.quzzy.presentation.components.CompactSearchBar
import com.practice.quzzy.presentation.components.DeleteAccountConfirmDialog
import com.practice.quzzy.presentation.components.EditProfileDialog
import com.practice.quzzy.presentation.components.GradientHeroCard
import com.practice.quzzy.presentation.components.InfoBadgePill
import com.practice.quzzy.presentation.components.LogoutConfirmDialog
import com.practice.quzzy.presentation.components.MiniStatTile
import com.practice.quzzy.presentation.components.PerformanceSummaryCard
import com.practice.quzzy.presentation.components.PhotoSourcePickerDialog
import com.practice.quzzy.presentation.components.ProfileAvatar
import com.practice.quzzy.presentation.components.ProfileDetailRow
import com.practice.quzzy.presentation.components.ProfileStatCard
import com.practice.quzzy.presentation.components.QuzzyLogo
import com.practice.quzzy.presentation.components.ResetPasswordConfirmDialog
import com.practice.quzzy.presentation.components.StaggeredEntrance
import com.practice.quzzy.presentation.components.ThemeToggleIconButton
import com.practice.quzzy.presentation.components.shareText
import com.practice.quzzy.ui.theme.ThemeMode
import com.practice.quzzy.ui.theme.quzzyExtras
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.round

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    onToggleTheme: (isCurrentlyDark: Boolean) -> Unit,
    onCreateQuizClick: () -> Unit,
    onEditQuizClick: (String) -> Unit,
    onManageQuestionsClick: (String) -> Unit,
    onResultQuizClick: (String) -> Unit,
    onAttemptClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    adminViewModel: AdminDashboardViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val uiState by adminViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = authState.currentUser
    val adminUid = currentUser?.id.orEmpty()
    val adminCode = currentUser?.adminId.orEmpty()

    LaunchedEffect(adminUid, adminCode) {
        adminViewModel.bindAdmin(creatorUid = adminUid, adminId = adminCode)
    }

    val isUpdatingProfile = authState.isUpdatingProfile
    val profileFeedback = authState.profileFeedback
    val profileError = authState.profileError

    val onTabSelected = adminViewModel::onTabSelected
    val onQuizSearchQueryChanged = adminViewModel::onQuizSearchQueryChanged
    val onResultsSearchQueryChanged = adminViewModel::onResultsSearchQueryChanged
    val onQuizStatusFilterSelected = adminViewModel::onQuizStatusFilterSelected
    val onReportFilterSelected = adminViewModel::onReportFilterSelected
    val onGenerateQuizCode = adminViewModel::generateQuizCode
    val onTogglePublishQuiz = adminViewModel::togglePublishQuiz
    val onRequestDeleteQuiz = adminViewModel::requestDeleteQuiz
    val onConfirmDeleteQuiz = adminViewModel::confirmDeleteQuiz
    val onDismissDeleteDialog = adminViewModel::dismissDeleteDialog
    val onToggleReportStatus = adminViewModel::toggleReportStatus
    val onUpdateProfile = authViewModel::updateProfile
    val onUpdateProfilePhoto = authViewModel::updateProfilePhoto
    val onSendPasswordReset = authViewModel::sendPasswordResetEmail
    val onDeleteAccount = authViewModel::deleteAccount
    val onClearProfileFeedback = authViewModel::clearProfileFeedback
    val onClearFeedback = adminViewModel::clearFeedback
    val onSignOutClick = { authViewModel.signOut() }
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
                    onUpdateProfilePhoto(encoded)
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
                    onUpdateProfilePhoto(encoded)
                } else {
                    snackbarHostState.showSnackbar("Could not read selected image.")
                }
            }
        }
    }

    fun copyToClipboard(label: String, value: String) {
        val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, value))
        coroutineScope.launch {
            snackbarHostState.showSnackbar("$label copied: $value")
        }
    }

    LaunchedEffect(uiState.message, uiState.errorMessage) {
        val text = uiState.errorMessage ?: uiState.message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            onClearFeedback()
        }
    }

    LaunchedEffect(profileFeedback, profileError) {
        val text = if (!showEditProfileDialog && !showDeleteAccountDialog) {
            profileError ?: profileFeedback
        } else {
            null
        }
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            onClearProfileFeedback()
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
                                    AdminTab.QUIZZES -> "Admin Dashboard"
                                    AdminTab.RESULTS -> "Quiz Results"
                                    AdminTab.REPORTS -> "Question Reports"
                                    AdminTab.PROFILE -> "Admin Profile"
                                }
                            )
                            Text(
                                text = "Signed in as ${currentUser?.name.orEmpty().ifBlank { "Admin" }}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                actions = {
                    ThemeToggleIconButton(onToggle = onToggleTheme)
                    IconButton(onClick = { showLogoutConfirmDialog = true }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out"
                        )
                    }
                }
            )
        },
        floatingActionButton = {
            if (uiState.selectedTab == AdminTab.QUIZZES) {
                ExtendedFloatingActionButton(
                    onClick = onCreateQuizClick,
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("New Quiz") },
                    modifier = Modifier.semantics { contentDescription = "Create new quiz" }
                )
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = uiState.selectedTab == AdminTab.QUIZZES,
                    onClick = { onTabSelected(AdminTab.QUIZZES) },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                    label = { Text("Quizzes") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == AdminTab.RESULTS,
                    onClick = { onTabSelected(AdminTab.RESULTS) },
                    icon = { Icon(Icons.Default.Assessment, contentDescription = null) },
                    label = { Text("Results") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == AdminTab.REPORTS,
                    onClick = { onTabSelected(AdminTab.REPORTS) },
                    icon = {
                        BadgedBox(
                            badge = {
                                if (uiState.openReportCount > 0) {
                                    Badge {
                                        Text(uiState.openReportCount.toString())
                                    }
                                }
                            }
                        ) {
                            Icon(Icons.Default.Flag, contentDescription = null)
                        }
                    },
                    label = { Text("Reports") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == AdminTab.PROFILE,
                    onClick = { onTabSelected(AdminTab.PROFILE) },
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
                label = "adminTabContent"
            ) { tab ->
                when (tab) {
                    AdminTab.QUIZZES -> AdminQuizzesTab(
                        quizzes = uiState.filteredQuizzes,
                        allQuizzes = uiState.quizzes,
                        attemptsByQuizId = remember(uiState.activeAttempts) {
                            uiState.activeAttempts.groupingBy { it.quizId }.eachCount()
                        },
                        totalAttemptCount = uiState.activeAttempts.size,
                        searchQuery = uiState.quizSearchQuery,
                        statusFilter = uiState.quizStatusFilter,
                        isLoading = uiState.isLoadingQuizzes,
                        onSearchQueryChanged = onQuizSearchQueryChanged,
                        onStatusFilterSelected = onQuizStatusFilterSelected,
                        onEditQuizClick = onEditQuizClick,
                        onManageQuestionsClick = onManageQuestionsClick,
                        onResultQuizClick = onResultQuizClick,
                        onCopyQuizCode = { code -> copyToClipboard("Quiz ID", code) },
                        onShareQuiz = { quiz ->
                            val adminId = currentUser?.adminId.orEmpty()
                            val invite = buildString {
                                appendLine("Join my quiz on Quzzy!")
                                appendLine("Quiz: ${quiz.title} (${quiz.category})")
                                appendLine("Duration: ${quiz.durationMinutes} min • ${formatQuestionCount(quiz.questionCount)}")
                                if (adminId.isNotBlank()) appendLine("Admin ID: $adminId")
                                if (quiz.quizCode.isNotBlank()) appendLine("Quiz ID: ${quiz.quizCode}")
                            }
                            shareText(context, "Quiz Invite: ${quiz.title}", invite.trim())
                        },
                        onGenerateQuizCode = onGenerateQuizCode,
                        onTogglePublishQuiz = onTogglePublishQuiz,
                        onRequestDeleteQuiz = onRequestDeleteQuiz
                    )

                    AdminTab.RESULTS -> AdminResultsTab(
                        quizzes = uiState.filteredResultsQuizzes,
                        allQuizzes = uiState.quizzes,
                        attempts = uiState.activeAttempts,
                        searchQuery = uiState.resultsSearchQuery,
                        onSearchQueryChanged = onResultsSearchQueryChanged,
                        isLoading = uiState.isLoadingAttempts || uiState.isLoadingQuizzes,
                        onQuizClick = onResultQuizClick
                    )

                    AdminTab.REPORTS -> AdminReportsTab(
                        reports = uiState.filteredReports,
                        totalCount = uiState.reports.size,
                        openCount = uiState.openReportCount,
                        selectedFilter = uiState.reportFilter,
                        isLoading = uiState.isLoadingReports,
                        onFilterSelected = onReportFilterSelected,
                        onToggleReportStatus = onToggleReportStatus
                    )

                    AdminTab.PROFILE -> AdminProfileTab(
                        user = currentUser,
                        totalQuizzes = uiState.quizzes.size,
                        publishedQuizzes = uiState.quizzes.count { it.isPublished },
                        totalAttempts = uiState.activeAttempts.size,
                        themeMode = themeMode,
                        onThemeModeSelected = onThemeModeSelected,
                        isUpdatingProfile = isUpdatingProfile,
                        onPickPhotoClick = { showPhotoSourceDialog = true },
                        onRemovePhotoClick = { onUpdateProfilePhoto(null) },
                        onEditProfileClick = {
                            onClearProfileFeedback()
                            showEditProfileDialog = true
                        },
                        onResetPasswordClick = { showResetPasswordDialog = true },
                        onCopyAdminId = { adminId -> copyToClipboard("Admin ID", adminId) },
                        onShareAdminId = { adminId ->
                            shareText(
                                context,
                                "My Quzzy Admin ID",
                                "Use my Admin ID on Quzzy to view my published quizzes:\nAdmin ID: $adminId"
                            )
                        },
                        onSignOutClick = { showLogoutConfirmDialog = true },
                        onDeleteAccountClick = {
                            onClearProfileFeedback()
                            showDeleteAccountDialog = true
                        }
                    )
                }
            }
        }
    }

    uiState.quizToDelete?.let { quiz ->
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("Delete Quiz?") },
            text = {
                Text("This will permanently delete \"${quiz.title}\", all of its questions, submitted attempts, and reports.")
            },
            confirmButton = {
                TextButton(onClick = onConfirmDeleteQuiz) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissDeleteDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    if (showEditProfileDialog && currentUser != null) {
        EditProfileDialog(
            initialName = currentUser.name,
            initialMobile = currentUser.mobileNumber,
            isSaving = isUpdatingProfile,
            errorMessage = profileError,
            onDismiss = {
                onClearProfileFeedback()
                showEditProfileDialog = false
            },
            onSave = { name, mobile ->
                onUpdateProfile(name, mobile) {
                    showEditProfileDialog = false
                }
            }
        )
    }

    if (showResetPasswordDialog && currentUser != null) {
        ResetPasswordConfirmDialog(
            email = currentUser.email,
            isSending = isUpdatingProfile,
            onDismiss = { showResetPasswordDialog = false },
            onConfirm = {
                onSendPasswordReset {
                    showResetPasswordDialog = false
                }
            }
        )
    }

    if (showPhotoSourceDialog) {
        PhotoSourcePickerDialog(
            hasExistingPhoto = !currentUser?.photoBase64.isNullOrBlank(),
            onTakePhotoClick = { cameraLauncher.launch(null) },
            onPickFromGalleryClick = {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onRemovePhotoClick = { onUpdateProfilePhoto(null) },
            onDismiss = { showPhotoSourceDialog = false }
        )
    }

    if (showLogoutConfirmDialog) {
        LogoutConfirmDialog(
            onConfirm = {
                showLogoutConfirmDialog = false
                onSignOutClick()
            },
            onDismiss = { showLogoutConfirmDialog = false }
        )
    }

    if (showDeleteAccountDialog) {
        DeleteAccountConfirmDialog(
            isDeleting = isUpdatingProfile,
            errorMessage = profileError,
            onConfirmDelete = { password ->
                onDeleteAccount(password) {
                    showDeleteAccountDialog = false
                }
            },
            onDismiss = {
                onClearProfileFeedback()
                showDeleteAccountDialog = false
            }
        )
    }
}

@Composable
private fun AdminProfileTab(
    user: User?,
    totalQuizzes: Int,
    publishedQuizzes: Int,
    totalAttempts: Int,
    themeMode: ThemeMode,
    onThemeModeSelected: (ThemeMode) -> Unit,
    isUpdatingProfile: Boolean,
    onPickPhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
    onCopyAdminId: (String) -> Unit,
    onShareAdminId: (String) -> Unit,
    onSignOutClick: () -> Unit,
    onDeleteAccountClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        GradientHeroCard {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(
                    photoBase64 = user?.photoBase64,
                    name = user?.name.orEmpty(),
                    size = 92.dp,
                    containerColor = Color.White,
                    contentColor = Color(0xFF4F46E5),
                    isUpdating = isUpdatingProfile,
                    onEditPhotoClick = onPickPhotoClick
                )
                if (!user?.photoBase64.isNullOrBlank()) {
                    TextButton(
                        onClick = onRemovePhotoClick,
                        enabled = !isUpdatingProfile
                    ) {
                        Text(
                            "Remove Photo",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                }
                Text(
                    text = user?.name.orEmpty().ifBlank { "Admin" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.2f)
                ) {
                    Text(
                        text = "Administrator",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ProfileStatCard(
                label = "Quizzes",
                value = totalQuizzes.toString(),
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                label = "Published",
                value = publishedQuizzes.toString(),
                modifier = Modifier.weight(1f)
            )
            ProfileStatCard(
                label = "Attempts",
                value = totalAttempts.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Badge,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Unique Admin ID",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = user?.adminId?.takeIf { it.isNotBlank() } ?: "Not assigned",
                            style = MaterialTheme.typography.titleMedium,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "Share this ID with users so they can find your quizzes.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                val adminId = user?.adminId
                if (!adminId.isNullOrBlank()) {
                    Row {
                        IconButton(onClick = { onCopyAdminId(adminId) }) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Admin ID"
                            )
                        }
                        IconButton(onClick = { onShareAdminId(adminId) }) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share Admin ID",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Account Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    TextButton(onClick = onEditProfileClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                }
                ProfileDetailRow(
                    icon = Icons.Default.Person,
                    label = "Full Name / Username",
                    value = user?.name.orEmpty().ifBlank { "—" }
                )
                ProfileDetailRow(
                    icon = Icons.Default.Email,
                    label = "Email",
                    value = user?.email.orEmpty().ifBlank { "—" }
                )
                ProfileDetailRow(
                    icon = Icons.Default.Phone,
                    label = "Mobile Number",
                    value = user?.mobileNumber.orEmpty().ifBlank { "Not provided" }
                )
                if ((user?.createdAt ?: 0L) > 0L) {
                    ProfileDetailRow(
                        icon = Icons.Default.CalendarMonth,
                        label = "Member Since",
                        value = formatTimestamp(user?.createdAt ?: 0L)
                    )
                }
            }
        }

        AppearanceSettingsCard(
            themeMode = themeMode,
            onThemeModeSelected = onThemeModeSelected
        )

        OutlinedButton(
            onClick = onResetPasswordClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.LockReset, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Send Password Reset Email")
        }

        OutlinedButton(
            onClick = onSignOutClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out")
        }

        OutlinedButton(
            onClick = onDeleteAccountClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.Default.DeleteForever, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Delete Account")
        }
    }
}

@Composable
private fun AdminReportsTab(
    reports: List<QuestionReport>,
    totalCount: Int,
    openCount: Int,
    selectedFilter: ReportFilter,
    isLoading: Boolean,
    onFilterSelected: (ReportFilter) -> Unit,
    onToggleReportStatus: (QuestionReport) -> Unit
) {
    val resolvedCount = (totalCount - openCount).coerceAtLeast(0)
    Column(modifier = Modifier.fillMaxSize()) {
        if (totalCount > 0) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReportFilter.entries.forEach { filter ->
                    val count = when (filter) {
                        ReportFilter.ALL -> totalCount
                        ReportFilter.OPEN -> openCount
                        ReportFilter.RESOLVED -> resolvedCount
                    }
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { onFilterSelected(filter) },
                        label = { Text("${filter.label} ($count)") }
                    )
                }
            }
        }

        when {
            isLoading && totalCount == 0 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            reports.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (totalCount == 0) {
                            "No question reports received yet."
                        } else {
                            "No ${selectedFilter.label.lowercase()} reports."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 4.dp,
                        bottom = 16.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(reports, key = { it.id }) { report ->
                        val isOpen = report.status == ReportStatus.OPEN
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = report.quizTitle,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (isOpen) {
                                            MaterialTheme.colorScheme.errorContainer
                                        } else {
                                            MaterialTheme.quzzyExtras.successContainer
                                        }
                                    ) {
                                        Text(
                                            text = if (isOpen) "Open" else "Resolved",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (isOpen) {
                                                MaterialTheme.colorScheme.onErrorContainer
                                            } else {
                                                MaterialTheme.quzzyExtras.success
                                            },
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Text(
                                    text = "Q: ${report.questionText}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )

                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = report.reason,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }

                                if (report.message.isNotBlank()) {
                                    Text(
                                        text = report.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "From: ${report.userName.ifBlank { "User" }}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (report.createdAt > 0L) {
                                            Text(
                                                text = formatTimestamp(report.createdAt),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    TextButton(onClick = { onToggleReportStatus(report) }) {
                                        Text(if (isOpen) "Mark Resolved" else "Reopen")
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
private fun AdminQuizzesTab(
    quizzes: List<Quiz>,
    allQuizzes: List<Quiz>,
    attemptsByQuizId: Map<String, Int>,
    totalAttemptCount: Int,
    searchQuery: String,
    statusFilter: QuizStatusFilter,
    isLoading: Boolean,
    onSearchQueryChanged: (String) -> Unit,
    onStatusFilterSelected: (QuizStatusFilter) -> Unit,
    onEditQuizClick: (String) -> Unit,
    onManageQuestionsClick: (String) -> Unit,
    onResultQuizClick: (String) -> Unit,
    onCopyQuizCode: (String) -> Unit,
    onShareQuiz: (Quiz) -> Unit,
    onGenerateQuizCode: (Quiz) -> Unit,
    onTogglePublishQuiz: (Quiz) -> Unit,
    onRequestDeleteQuiz: (Quiz) -> Unit
) {
    val totalQuizCount = allQuizzes.size
    val liveCount = allQuizzes.count { it.isPublished }
    val totalQuestions = allQuizzes.sumOf { it.questionCount }

    Column(modifier = Modifier.fillMaxSize()) {
        if (totalQuizCount > 0) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                StaggeredEntrance(index = 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatTile(
                            value = totalQuizCount,
                            label = "Quizzes",
                            icon = Icons.Default.Quiz,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            value = liveCount,
                            label = "Live",
                            icon = Icons.Default.Public,
                            tint = MaterialTheme.quzzyExtras.success,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            value = totalQuestions,
                            label = "Questions",
                            icon = Icons.AutoMirrored.Filled.HelpOutline,
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.weight(1f)
                        )
                        MiniStatTile(
                            value = totalAttemptCount,
                            label = "Attempts",
                            icon = Icons.Default.Groups,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                CompactSearchBar(
                    query = searchQuery,
                    onQueryChange = onSearchQueryChanged,
                    placeholder = "Search title, category or ID"
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.horizontalScroll(rememberScrollState())
                ) {
                    QuizStatusFilter.entries.forEach { filter ->
                        val count = when (filter) {
                            QuizStatusFilter.ALL -> totalQuizCount
                            QuizStatusFilter.PUBLISHED -> liveCount
                            QuizStatusFilter.DRAFT -> (totalQuizCount - liveCount).coerceAtLeast(0)
                        }
                        FilterChip(
                            selected = statusFilter == filter,
                            onClick = { onStatusFilterSelected(filter) },
                            label = { Text("${filter.label} ($count)") }
                        )
                    }
                }
            }
        }

        when {
            isLoading && totalQuizCount == 0 -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }

            totalQuizCount == 0 -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    QuzzyLogo(size = 72.dp)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "No quizzes yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tap \"New Quiz\" to create your first quiz and share its Quiz ID with learners.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            quizzes.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No quizzes match your search or filter.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 6.dp,
                        bottom = 88.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(quizzes, key = { _, q -> q.id }) { index, quiz ->
                        StaggeredEntrance(index = index) {
                            AdminQuizCard(
                                quiz = quiz,
                                attemptCount = attemptsByQuizId[quiz.id] ?: 0,
                                onEditClick = { onEditQuizClick(quiz.id) },
                                onManageQuestionsClick = { onManageQuestionsClick(quiz.id) },
                                onResultsClick = { onResultQuizClick(quiz.id) },
                                onCopyQuizCode = onCopyQuizCode,
                                onShareClick = { onShareQuiz(quiz) },
                                onGenerateQuizCode = { onGenerateQuizCode(quiz) },
                                onTogglePublish = { onTogglePublishQuiz(quiz) },
                                onDeleteClick = { onRequestDeleteQuiz(quiz) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminQuizCard(
    quiz: Quiz,
    attemptCount: Int,
    onEditClick: () -> Unit,
    onManageQuestionsClick: () -> Unit,
    onResultsClick: () -> Unit,
    onCopyQuizCode: (String) -> Unit,
    onShareClick: () -> Unit,
    onGenerateQuizCode: () -> Unit,
    onTogglePublish: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val extras = MaterialTheme.quzzyExtras
    val isLive = quiz.isPublished
    val statusColor by animateColorAsState(
        targetValue = if (isLive) extras.success else extras.warning,
        animationSpec = tween(250),
        label = "quizStatusColor"
    )
    val statusContainer by animateColorAsState(
        targetValue = if (isLive) extras.successContainer else extras.warningContainer,
        animationSpec = tween(250),
        label = "quizStatusBg"
    )
    val categoryIcon = quizCategoryIcon(quiz.category)
    val headerGradient = Brush.horizontalGradient(
        colors = listOf(
            statusColor.copy(alpha = if (extras.isDark) 0.22f else 0.14f),
            MaterialTheme.colorScheme.primary.copy(alpha = if (extras.isDark) 0.10f else 0.05f),
            Color.Transparent
        )
    )

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onManageQuestionsClick),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (isLive) {
                statusColor.copy(alpha = 0.35f)
            } else {
                MaterialTheme.colorScheme.outlineVariant
            }
        ),
        shadowElevation = if (extras.isDark) 0.dp else 3.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Tinted header band with category avatar + title + sleek animated Live/Draft toggle pill
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(headerGradient)
                    .padding(horizontal = 14.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.linearGradient(
                                        listOf(
                                            MaterialTheme.colorScheme.primary,
                                            if (isLive) statusColor else MaterialTheme.colorScheme.secondary
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = categoryIcon,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = quiz.title,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            if (quiz.description.isNotBlank()) {
                                Text(
                                    text = quiz.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            } else {
                                Text(
                                    text = quiz.category,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Custom animated status toggle pill replacing the clunky default M3 Switch
                    QuizStatusTogglePill(
                        isLive = isLive,
                        accentColor = statusColor,
                        containerColor = statusContainer,
                        onToggle = onTogglePublish
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Metadata pills strip
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    InfoBadgePill(
                        text = quiz.category,
                        icon = Icons.Default.Category,
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    InfoBadgePill(
                        text = "${quiz.durationMinutes} min",
                        icon = Icons.Default.Schedule
                    )
                    InfoBadgePill(
                        text = formatQuestionCount(quiz.questionCount),
                        icon = Icons.AutoMirrored.Filled.HelpOutline
                    )
                    InfoBadgePill(
                        text = formatAttemptCount(attemptCount),
                        icon = Icons.Default.Groups,
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                        contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                    InfoBadgePill(
                        text = "Pass ${quiz.passingScorePercent}%",
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.8f)
                    )
                }

                // Interactive Quiz ID ticket strip (tap anywhere on the ID to copy!)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = quiz.quizCode.isNotBlank()) {
                            onCopyQuizCode(quiz.quizCode)
                        },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(
                        alpha = if (extras.isDark) 0.28f else 0.42f
                    ),
                    border = BorderStroke(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Key,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (quiz.quizCode.isNotBlank()) {
                                Column {
                                    Text(
                                        text = "QUIZ ID • TAP TO COPY",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.65f)
                                    )
                                    Text(
                                        text = quiz.quizCode,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            } else {
                                Text(
                                    text = "Quiz ID not assigned",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (quiz.quizCode.isNotBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                IconButton(
                                    onClick = { onCopyQuizCode(quiz.quizCode) },
                                    modifier = Modifier.size(34.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentCopy,
                                        contentDescription = "Copy Quiz ID",
                                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier.size(17.dp)
                                    )
                                }
                                Surface(
                                    modifier = Modifier.clickable(onClick = onShareClick),
                                    shape = RoundedCornerShape(10.dp),
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Share,
                                            contentDescription = "Share quiz invite",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = "Share",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                            }
                        } else {
                            TextButton(onClick = onGenerateQuizCode) {
                                Text("Generate")
                            }
                        }
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                )

                // Clear, balanced interactive action bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onManageQuestionsClick),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = "Manage questions",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Questions",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .clickable(onClick = onResultsClick),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Insights,
                                contentDescription = "View quiz results",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Results",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable(onClick = onEditClick),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit quiz",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Surface(
                        modifier = Modifier
                            .size(36.dp)
                            .clickable(onClick = onDeleteClick),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.7f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Delete,
                                contentDescription = "Delete quiz",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun QuizStatusTogglePill(
    isLive: Boolean,
    accentColor: Color,
    containerColor: Color,
    onToggle: () -> Unit
) {
    val thumbOffset by animateDpAsState(
        targetValue = if (isLive) 20.dp else 0.dp,
        animationSpec = tween(220, easing = FastOutSlowInEasing),
        label = "statusThumbOffset"
    )
    val pulseScale = if (isLive) {
        rememberInfiniteTransition(label = "liveDotPulse").animateFloat(
            initialValue = 0.85f,
            targetValue = 1.25f,
            animationSpec = infiniteRepeatable(
                animation = tween(900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "liveDotScale"
        ).value
    } else {
        1f
    }

    Surface(
        modifier = Modifier.clickable(onClick = onToggle),
        shape = RoundedCornerShape(50),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(40.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(50))
                    .background(accentColor.copy(alpha = 0.2f))
                    .padding(2.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .offset(x = thumbOffset)
                        .scale(if (isLive) pulseScale * 0.88f else 1f)
                        .clip(CircleShape)
                        .background(accentColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isLive) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
            Text(
                text = if (isLive) "Live" else "Draft",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = accentColor
            )
        }
    }
}

private fun quizCategoryIcon(category: String): ImageVector {
    val c = category.lowercase()
    return when {
        "android" in c || "mobile" in c -> Icons.Rounded.Smartphone
        "kotlin" in c || "java" in c || "code" in c || "program" in c -> Icons.Rounded.Code
        "web" in c || "html" in c || "css" in c -> Icons.Rounded.Language
        "science" in c || "math" in c || "physics" in c -> Icons.Rounded.Science
        else -> Icons.Rounded.Quiz
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminResultsTab(
    quizzes: List<Quiz>,
    allQuizzes: List<Quiz>,
    attempts: List<QuizAttempt>,
    searchQuery: String,
    onSearchQueryChanged: (String) -> Unit,
    isLoading: Boolean,
    onQuizClick: (String) -> Unit
) {
    when {
        isLoading && allQuizzes.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        allQuizzes.isEmpty() -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Create a quiz to view results grouped by exam shift.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            val attemptsByQuiz = remember(attempts) { attempts.groupBy { it.quizId } }
            val quizById = remember(allQuizzes) { allQuizzes.associateBy { it.id } }
            val percentages = attempts.mapNotNull { attempt ->
                if (attempt.totalQuestions > 0) computePercentage(attempt.score, attempt.totalQuestions) else null
            }
            val avgPercent = if (percentages.isNotEmpty()) {
                round(percentages.average()).toInt()
            } else {
                0
            }
            val passCount = attempts.count { attempt ->
                val threshold = quizById[attempt.quizId]?.passingScorePercent ?: 50
                attempt.totalQuestions > 0 && computePercentage(attempt.score, attempt.totalQuestions) >= threshold
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    val attemptLabel = if (attempts.size == 1) "1 total attempt" else "${attempts.size} total attempts"
                    val quizLabel = if (allQuizzes.size == 1) "1 quiz" else "${allQuizzes.size} quizzes"
                    PerformanceSummaryCard(
                        title = "Results Overview",
                        subtitle = "$attemptLabel • $passCount passed • $quizLabel",
                        primaryValue = "$avgPercent%",
                        primaryLabel = "Avg Score",
                        progress = avgPercent / 100f
                    )
                }

                item {
                    CompactSearchBar(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChanged,
                        placeholder = "Search quiz title, category or ID"
                    )
                }

                item {
                    Text(
                        text = "Select a quiz to view candidates by shift",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (quizzes.isEmpty()) {
                    item {
                        Text(
                            text = "No quizzes match your search.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 16.dp)
                        )
                    }
                } else {
                    items(quizzes, key = { it.id }) { quiz ->
                        val quizAttempts = attemptsByQuiz[quiz.id].orEmpty()
                        val quizPcts = quizAttempts.mapNotNull {
                            if (it.totalQuestions > 0) computePercentage(it.score, it.totalQuestions) else null
                        }
                        val quizAvg = if (quizPcts.isNotEmpty()) {
                            round(quizPcts.average()).toInt()
                        } else {
                            0
                        }
                        val shiftBreakdown = quizAttempts
                            .groupingBy { ExamShift.fromName(it.shift) }
                            .eachCount()
                        val avgColor = scoreColor(quizAvg)
                        val avgBg = when {
                            quizAttempts.isEmpty() -> MaterialTheme.colorScheme.surfaceVariant
                            quizAvg >= 75 -> MaterialTheme.quzzyExtras.successContainer
                            quizAvg >= quiz.passingScorePercent -> MaterialTheme.quzzyExtras.warningContainer
                            else -> MaterialTheme.colorScheme.errorContainer
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onQuizClick(quiz.id) },
                            shape = RoundedCornerShape(18.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = quiz.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        InfoBadgePill(
                                            text = quiz.category,
                                            icon = Icons.Default.Category,
                                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        InfoBadgePill(
                                            text = formatAttemptCount(quizAttempts.size),
                                            icon = Icons.Default.Groups
                                        )
                                        if (shiftBreakdown.isNotEmpty()) {
                                            shiftBreakdown.entries.take(2).forEach { (shift, cnt) ->
                                                InfoBadgePill(
                                                    text = "${shift.label.replace(" Shift", "")}: $cnt",
                                                    icon = Icons.Default.Schedule
                                                )
                                            }
                                        }
                                    }
                                    Text(
                                        text = if (quizAttempts.isEmpty()) {
                                            "No candidates yet"
                                        } else {
                                            "Tap to view candidates by shift"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = avgBg
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally
                                        ) {
                                            Text(
                                                text = if (quizAttempts.isEmpty()) "—" else "$quizAvg%",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (quizAttempts.isEmpty()) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else {
                                                    avgColor
                                                }
                                            )
                                            Text(
                                                text = "Avg",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (quizAttempts.isEmpty()) {
                                                    MaterialTheme.colorScheme.onSurfaceVariant
                                                } else {
                                                    avgColor
                                                }
                                            )
                                        }
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                        contentDescription = "Open quiz results",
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
}
