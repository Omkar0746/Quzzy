package com.practice.quzzy.presentation.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.formatQuestionCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.QuestionReport
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.ReportStatus
import com.practice.quzzy.domain.model.User
import com.practice.quzzy.presentation.components.DeleteAccountConfirmDialog
import com.practice.quzzy.presentation.components.EditProfileDialog
import com.practice.quzzy.presentation.components.LogoutConfirmDialog
import com.practice.quzzy.presentation.components.PhotoSourcePickerDialog
import com.practice.quzzy.presentation.components.ProfileAvatar
import com.practice.quzzy.presentation.components.ProfileDetailRow
import com.practice.quzzy.presentation.components.ProfileStatCard
import com.practice.quzzy.presentation.components.QuzzyLogo
import com.practice.quzzy.presentation.components.ResetPasswordConfirmDialog
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    currentUser: User?,
    uiState: AdminDashboardUiState,
    isUpdatingProfile: Boolean,
    profileFeedback: String?,
    profileError: String?,
    onTabSelected: (AdminTab) -> Unit,
    onCreateQuizClick: () -> Unit,
    onEditQuizClick: (String) -> Unit,
    onManageQuestionsClick: (String) -> Unit,
    onGenerateQuizCode: (Quiz) -> Unit,
    onTogglePublishQuiz: (Quiz) -> Unit,
    onRequestDeleteQuiz: (Quiz) -> Unit,
    onConfirmDeleteQuiz: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onAttemptClick: (String) -> Unit,
    onToggleReportStatus: (QuestionReport) -> Unit,
    onUpdateProfile: (name: String, mobileNumber: String, onSuccess: () -> Unit) -> Unit,
    onUpdateProfilePhoto: (photoBase64: String?) -> Unit,
    onSendPasswordReset: (onSuccess: () -> Unit) -> Unit,
    onDeleteAccount: (password: String, onSuccess: () -> Unit) -> Unit,
    onClearProfileFeedback: () -> Unit,
    onClearFeedback: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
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
                    text = { Text("New Quiz") }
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
            when (uiState.selectedTab) {
                AdminTab.QUIZZES -> AdminQuizzesTab(
                    quizzes = uiState.quizzes,
                    isLoading = uiState.isLoadingQuizzes,
                    onEditQuizClick = onEditQuizClick,
                    onManageQuestionsClick = onManageQuestionsClick,
                    onCopyQuizCode = { code -> copyToClipboard("Quiz ID", code) },
                    onGenerateQuizCode = onGenerateQuizCode,
                    onTogglePublishQuiz = onTogglePublishQuiz,
                    onRequestDeleteQuiz = onRequestDeleteQuiz
                )

                AdminTab.RESULTS -> AdminResultsTab(
                    attempts = uiState.attempts,
                    isLoading = uiState.isLoadingAttempts,
                    onAttemptClick = onAttemptClick
                )

                AdminTab.REPORTS -> AdminReportsTab(
                    reports = uiState.reports,
                    isLoading = uiState.isLoadingReports,
                    onToggleReportStatus = onToggleReportStatus
                )

                AdminTab.PROFILE -> AdminProfileTab(
                    user = currentUser,
                    totalQuizzes = uiState.quizzes.size,
                    publishedQuizzes = uiState.quizzes.count { it.isPublished },
                    totalAttempts = uiState.attempts.size,
                    isUpdatingProfile = isUpdatingProfile,
                    onPickPhotoClick = { showPhotoSourceDialog = true },
                    onRemovePhotoClick = { onUpdateProfilePhoto(null) },
                    onEditProfileClick = {
                        onClearProfileFeedback()
                        showEditProfileDialog = true
                    },
                    onResetPasswordClick = { showResetPasswordDialog = true },
                    onCopyAdminId = { adminId -> copyToClipboard("Admin ID", adminId) },
                    onSignOutClick = { showLogoutConfirmDialog = true },
                    onDeleteAccountClick = {
                        onClearProfileFeedback()
                        showDeleteAccountDialog = true
                    }
                )
            }
        }
    }

    uiState.quizToDelete?.let { quiz ->
        AlertDialog(
            onDismissRequest = onDismissDeleteDialog,
            title = { Text("Delete Quiz?") },
            text = {
                Text("This will permanently delete \"${quiz.title}\" and all of its questions.")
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
    isUpdatingProfile: Boolean,
    onPickPhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
    onCopyAdminId: (String) -> Unit,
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ProfileAvatar(
                    photoBase64 = user?.photoBase64,
                    name = user?.name.orEmpty(),
                    size = 92.dp,
                    isUpdating = isUpdatingProfile,
                    onEditPhotoClick = onPickPhotoClick
                )
                if (!user?.photoBase64.isNullOrBlank()) {
                    TextButton(
                        onClick = onRemovePhotoClick,
                        enabled = !isUpdatingProfile
                    ) {
                        Text("Remove Photo", style = MaterialTheme.typography.labelSmall)
                    }
                } else {
                    Spacer(modifier = Modifier.height(8.dp))
                }
                Text(
                    text = user?.name.orEmpty().ifBlank { "Admin" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Text(
                    text = "Administrator",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                )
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
                    IconButton(onClick = { onCopyAdminId(adminId) }) {
                        Icon(
                            imageVector = Icons.Default.ContentCopy,
                            contentDescription = "Copy Admin ID"
                        )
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
    isLoading: Boolean,
    onToggleReportStatus: (QuestionReport) -> Unit
) {
    when {
        isLoading && reports.isEmpty() -> {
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
                    text = "No question reports received yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(reports, key = { it.id }) { report ->
                    val isOpen = report.status == ReportStatus.OPEN
                    Card(modifier = Modifier.fillMaxWidth()) {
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
                                    shape = MaterialTheme.shapes.small,
                                    color = if (isOpen) {
                                        MaterialTheme.colorScheme.errorContainer
                                    } else {
                                        MaterialTheme.colorScheme.primaryContainer
                                    }
                                ) {
                                    Text(
                                        text = if (isOpen) "Open" else "Resolved",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isOpen) {
                                            MaterialTheme.colorScheme.onErrorContainer
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        },
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }

                            Text(
                                text = "Q: ${report.questionText}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )

                            AssistChip(
                                onClick = {},
                                label = { Text(report.reason) }
                            )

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

@Composable
private fun AdminQuizzesTab(
    quizzes: List<Quiz>,
    isLoading: Boolean,
    onEditQuizClick: (String) -> Unit,
    onManageQuestionsClick: (String) -> Unit,
    onCopyQuizCode: (String) -> Unit,
    onGenerateQuizCode: (Quiz) -> Unit,
    onTogglePublishQuiz: (Quiz) -> Unit,
    onRequestDeleteQuiz: (Quiz) -> Unit
) {
    when {
        isLoading && quizzes.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        quizzes.isEmpty() -> {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "No quizzes yet",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Tap \"New Quiz\" to create your first quiz.",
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
                    top = 12.dp,
                    bottom = 88.dp
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(quizzes, key = { it.id }) { quiz ->
                    AdminQuizCard(
                        quiz = quiz,
                        onEditClick = { onEditQuizClick(quiz.id) },
                        onManageQuestionsClick = { onManageQuestionsClick(quiz.id) },
                        onCopyQuizCode = onCopyQuizCode,
                        onGenerateQuizCode = { onGenerateQuizCode(quiz) },
                        onTogglePublish = { onTogglePublishQuiz(quiz) },
                        onDeleteClick = { onRequestDeleteQuiz(quiz) }
                    )
                }
            }
        }
    }
}

@Composable
private fun AdminQuizCard(
    quiz: Quiz,
    onEditClick: () -> Unit,
    onManageQuestionsClick: () -> Unit,
    onCopyQuizCode: (String) -> Unit,
    onGenerateQuizCode: () -> Unit,
    onTogglePublish: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = quiz.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (quiz.description.isNotBlank()) {
                        Text(
                            text = quiz.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                AssistChip(
                    onClick = onTogglePublish,
                    label = { Text(if (quiz.isPublished) "Published" else "Draft") }
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "${quiz.category} • ${quiz.durationMinutes} min • ${formatQuestionCount(quiz.questionCount)}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.small,
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Key,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        if (quiz.quizCode.isNotBlank()) {
                            Text(
                                text = "Quiz ID: ${quiz.quizCode}",
                                style = MaterialTheme.typography.labelLarge,
                                fontFamily = FontFamily.Monospace,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        } else {
                            Text(
                                text = "Quiz ID not assigned",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (quiz.quizCode.isNotBlank()) {
                        IconButton(
                            onClick = { onCopyQuizCode(quiz.quizCode) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Quiz ID",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    } else {
                        TextButton(onClick = onGenerateQuizCode) {
                            Text("Generate")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = quiz.isPublished,
                        onCheckedChange = { onTogglePublish() }
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (quiz.isPublished) "Live" else "Hidden",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
                Row {
                    IconButton(onClick = onManageQuestionsClick) {
                        Icon(
                            imageVector = Icons.Default.QuestionAnswer,
                            contentDescription = "Manage questions"
                        )
                    }
                    IconButton(onClick = onEditClick) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit quiz"
                        )
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete quiz",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminResultsTab(
    attempts: List<QuizAttempt>,
    isLoading: Boolean,
    onAttemptClick: (String) -> Unit
) {
    when {
        isLoading && attempts.isEmpty() -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        attempts.isEmpty() -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No quiz attempts submitted yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        else -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(attempts, key = { it.id }) { attempt ->
                    val percentage = if (attempt.totalQuestions > 0) {
                        (attempt.score * 100) / attempt.totalQuestions
                    } else {
                        0
                    }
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
                                    text = attempt.userName.ifBlank { "Unknown User" },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = formatTimestamp(attempt.submittedAt),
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
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${attempt.score}/${attempt.totalQuestions}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Text(
                                        text = "$percentage%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
