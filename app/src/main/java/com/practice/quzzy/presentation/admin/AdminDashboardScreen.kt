package com.practice.quzzy.presentation.admin

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.QuestionAnswer
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.practice.quzzy.core.common.formatQuestionCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.Quiz
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.domain.model.User
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    currentUser: User?,
    uiState: AdminDashboardUiState,
    onTabSelected: (AdminTab) -> Unit,
    onCreateQuizClick: () -> Unit,
    onEditQuizClick: (String) -> Unit,
    onManageQuestionsClick: (String) -> Unit,
    onGenerateQuizCode: (Quiz) -> Unit,
    onTogglePublishQuiz: (Quiz) -> Unit,
    onRequestDeleteQuiz: (Quiz) -> Unit,
    onConfirmDeleteQuiz: () -> Unit,
    onDismissDeleteDialog: () -> Unit,
    onClearFeedback: () -> Unit,
    onSignOutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current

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

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = when (uiState.selectedTab) {
                                AdminTab.QUIZZES -> "Admin Dashboard"
                                AdminTab.RESULTS -> "Quiz Results"
                                AdminTab.PROFILE -> "Admin Profile"
                            }
                        )
                        Text(
                            text = "Signed in as ${currentUser?.name.orEmpty().ifBlank { "Admin" }}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onSignOutClick) {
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
                    isLoading = uiState.isLoadingAttempts
                )

                AdminTab.PROFILE -> AdminProfileTab(
                    user = currentUser,
                    onCopyAdminId = { adminId -> copyToClipboard("Admin ID", adminId) },
                    onSignOutClick = onSignOutClick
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
}

@Composable
private fun AdminProfileTab(
    user: User?,
    onCopyAdminId: (String) -> Unit,
    onSignOutClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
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
                Icon(
                    imageVector = Icons.Default.AdminPanelSettings,
                    contentDescription = "Admin",
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(56.dp)
                )
                Spacer(modifier = Modifier.height(8.dp))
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
                Text(
                    text = "Account Details",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                ProfileDetailRow(
                    icon = Icons.Default.Person,
                    label = "Full Name",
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
            }
        }

        OutlinedButton(
            onClick = onSignOutClick,
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.error
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out")
        }
    }
}

@Composable
private fun ProfileDetailRow(
    icon: ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium
            )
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
    isLoading: Boolean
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
                    Card(modifier = Modifier.fillMaxWidth()) {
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
                            }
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
                        }
                    }
                }
            }
        }
    }
}
