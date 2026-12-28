package com.practice.quzzy.presentation.user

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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.formatQuestionCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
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
fun UserHomeScreen(
    currentUser: User?,
    uiState: UserHomeUiState,
    isUpdatingProfile: Boolean,
    profileFeedback: String?,
    profileError: String?,
    onTabSelected: (UserTab) -> Unit,
    onAdminIdInputChanged: (String) -> Unit,
    onSearchByAdminIdClick: () -> Unit,
    onClearAdminSearch: () -> Unit,
    onQuizStartRequested: (Quiz) -> Unit,
    onQuizCodeInputChanged: (String) -> Unit,
    onVerifyAndStartQuiz: () -> Unit,
    onDismissQuizCodeDialog: () -> Unit,
    onDismissAlreadyAttemptedDialog: () -> Unit,
    onQuizUnlocked: (String) -> Unit,
    onAttemptClick: (String) -> Unit,
    onUpdateProfile: (name: String, mobileNumber: String, onSuccess: () -> Unit) -> Unit,
    onUpdateProfilePhoto: (photoBase64: String?) -> Unit,
    onSendPasswordReset: (onSuccess: () -> Unit) -> Unit,
    onDeleteAccount: (password: String, onSuccess: () -> Unit) -> Unit,
    onClearProfileFeedback: () -> Unit,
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

    LaunchedEffect(uiState.unlockedQuizId) {
        val quizId = uiState.unlockedQuizId ?: return@LaunchedEffect
        onQuizUnlocked(quizId)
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
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.QUIZZES,
                    onClick = { onTabSelected(UserTab.QUIZZES) },
                    icon = { Icon(Icons.Default.Quiz, contentDescription = null) },
                    label = { Text("Quizzes") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.HISTORY,
                    onClick = { onTabSelected(UserTab.HISTORY) },
                    icon = { Icon(Icons.Default.History, contentDescription = null) },
                    label = { Text("History") }
                )
                NavigationBarItem(
                    selected = uiState.selectedTab == UserTab.PROFILE,
                    onClick = { onTabSelected(UserTab.PROFILE) },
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
                UserTab.QUIZZES -> UserQuizzesTab(
                    uiState = uiState,
                    onAdminIdInputChanged = onAdminIdInputChanged,
                    onSearchByAdminIdClick = onSearchByAdminIdClick,
                    onClearAdminSearch = onClearAdminSearch,
                    onQuizStartRequested = onQuizStartRequested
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
                    isUpdatingProfile = isUpdatingProfile,
                    onPickPhotoClick = { showPhotoSourceDialog = true },
                    onRemovePhotoClick = { onUpdateProfilePhoto(null) },
                    onEditProfileClick = {
                        onClearProfileFeedback()
                        showEditProfileDialog = true
                    },
                    onResetPasswordClick = { showResetPasswordDialog = true },
                    onSignOutClick = { showLogoutConfirmDialog = true },
                    onDeleteAccountClick = {
                        onClearProfileFeedback()
                        showDeleteAccountDialog = true
                    }
                )
            }
        }
    }

    uiState.quizPendingUnlock?.let { quiz ->
        AlertDialog(
            onDismissRequest = onDismissQuizCodeDialog,
            icon = { Icon(Icons.Default.Key, contentDescription = null) },
            title = { Text("Enter Quiz ID") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Enter the unique Quiz ID provided by your admin to start \"${quiz.title}\".",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = uiState.quizCodeInput,
                        onValueChange = onQuizCodeInputChanged,
                        label = { Text("Quiz ID (e.g. QZ-7K3M9P)") },
                        singleLine = true,
                        isError = uiState.quizCodeError != null,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onVerifyAndStartQuiz() }),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.quizCodeError != null) {
                        Text(
                            text = uiState.quizCodeError,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                Button(onClick = onVerifyAndStartQuiz) {
                    Text("Start Quiz")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissQuizCodeDialog) {
                    Text("Cancel")
                }
            }
        )
    }

    uiState.alreadyAttemptedQuizTitle?.let { quizTitle ->
        AlertDialog(
            onDismissRequest = onDismissAlreadyAttemptedDialog,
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
                Button(onClick = onDismissAlreadyAttemptedDialog) {
                    Text("OK")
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
private fun UserQuizzesTab(
    uiState: UserHomeUiState,
    onAdminIdInputChanged: (String) -> Unit,
    onSearchByAdminIdClick: () -> Unit,
    onClearAdminSearch: () -> Unit,
    onQuizStartRequested: (Quiz) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Search by Admin ID",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = uiState.adminIdInput,
                        onValueChange = onAdminIdInputChanged,
                        placeholder = { Text("ADM-XXXXXXXX") },
                        leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { onSearchByAdminIdClick() }),
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = onSearchByAdminIdClick,
                        modifier = Modifier.height(54.dp)
                    ) {
                        Icon(Icons.Default.Search, contentDescription = "Find quizzes")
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
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Enter an Admin ID to view quizzes",
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "You will also need the unique Quiz ID from your admin to start any quiz.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                uiState.quizzes.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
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

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.quizzes, key = { it.id }) { quiz ->
                            val isAttempted = quiz.id in uiState.attemptedQuizIds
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
                                        Text(
                                            text = quiz.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        AssistChip(
                                            onClick = {},
                                            label = { Text(quiz.category) }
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

                                    Spacer(modifier = Modifier.height(12.dp))

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${quiz.durationMinutes} min • ${formatQuestionCount(quiz.questionCount)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (isAttempted) {
                                            OutlinedButton(
                                                onClick = { onQuizStartRequested(quiz) }
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text("Completed")
                                            }
                                        } else {
                                            FilledTonalButton(
                                                onClick = { onQuizStartRequested(quiz) },
                                                enabled = quiz.questionCount > 0 && !uiState.isCheckingAttempt
                                            ) {
                                                Icon(Icons.Default.PlayArrow, contentDescription = null)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Start")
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
    isUpdatingProfile: Boolean,
    onPickPhotoClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    onResetPasswordClick: () -> Unit,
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
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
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
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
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
                    text = user?.name.orEmpty().ifBlank { "Learner" },
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Quiz User",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }
        }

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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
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
                    text = "You haven't completed any quizzes yet.",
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
                                        color = if (percentage >= 50) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.error
                                        }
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
