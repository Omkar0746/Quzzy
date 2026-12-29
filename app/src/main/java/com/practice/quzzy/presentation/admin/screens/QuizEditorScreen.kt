package com.practice.quzzy.presentation.admin.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Grade
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.presentation.admin.viewmodels.QuizEditorViewModel
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.quzzyTextFieldColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizEditorScreen(
    onQuizSaved: (quizId: String, isNew: Boolean) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    editorViewModel: QuizEditorViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by editorViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.savedQuizId) {
        val savedId = uiState.savedQuizId ?: return@LaunchedEffect
        onQuizSaved(savedId, !uiState.isEditMode)
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = { Text(if (uiState.isEditMode) "Edit Quiz" else "Create Quiz") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        if (uiState.isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Quiz Details",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = uiState.title,
                        onValueChange = editorViewModel::onTitleChanged,
                        label = { Text("Quiz Title") },
                        placeholder = { Text("e.g. Kotlin Coroutines Test") },
                        leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = quzzyTextFieldColors(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.category,
                        onValueChange = editorViewModel::onCategoryChanged,
                        label = { Text("Category") },
                        placeholder = { Text("e.g. Android, Math, Science") },
                        leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = quzzyTextFieldColors(),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = uiState.description,
                        onValueChange = editorViewModel::onDescriptionChanged,
                        label = { Text("Instructions / Description") },
                        placeholder = { Text("Briefly describe topics or exam rules...") },
                        leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(14.dp),
                        colors = quzzyTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Timing & Scoring",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.durationMinutes,
                            onValueChange = editorViewModel::onDurationChanged,
                            label = { Text("Duration (min)") },
                            placeholder = { Text("15") },
                            leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                            supportingText = {
                                Text(formatReadableDuration(uiState.parsedDurationMinutes))
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = quzzyTextFieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        OutlinedTextField(
                            value = uiState.passingScoreInput,
                            onValueChange = editorViewModel::onPassingScoreChanged,
                            label = { Text("Pass Mark (%)") },
                            placeholder = { Text("50") },
                            leadingIcon = { Icon(Icons.Rounded.Grade, contentDescription = null) },
                            supportingText = {
                                Text("Pass at ≥${uiState.parsedPassingScore}%")
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = quzzyTextFieldColors(),
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Exam Options",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                    QuizOptionToggleRow(
                        icon = Icons.Rounded.Shuffle,
                        title = "Shuffle Questions",
                        subtitle = "Randomize question order for each student",
                        checked = uiState.shuffleQuestions,
                        onCheckedChange = editorViewModel::onShuffleQuestionsChanged
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    QuizOptionToggleRow(
                        icon = Icons.Rounded.Visibility,
                        title = "Show Answers After Submit",
                        subtitle = "Let students review correct answers on result screen",
                        checked = uiState.showAnswersAfterSubmit,
                        onCheckedChange = editorViewModel::onShowAnswersChanged
                    )
                    HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    QuizOptionToggleRow(
                        icon = Icons.Rounded.Shield,
                        title = "Exam Proctoring",
                        subtitle = "Block screenshots, copying & auto-submit on 2nd app switch",
                        checked = uiState.proctoringEnabled,
                        onCheckedChange = editorViewModel::onProctoringChanged
                    )
                }
            }

            val errorMsg = uiState.errorMessage
            if (errorMsg != null) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Button(
                onClick = {
                    editorViewModel.saveQuiz(
                        adminUserId = authState.currentUser?.id.orEmpty(),
                        adminCode = authState.currentUser?.adminId.orEmpty()
                    )
                },
                enabled = !uiState.isSaving,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                if (uiState.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(22.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(if (uiState.isEditMode) "Save Changes" else "Create & Add Questions")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun QuizOptionToggleRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}

private fun formatReadableDuration(minutes: Int): String {
    if (minutes <= 0) return "Enter 1–300"
    val hrs = minutes / 60
    val mins = minutes % 60
    return when {
        hrs == 0 -> "$mins min"
        mins == 0 -> "$hrs hr"
        else -> "$hrs hr $mins min"
    }
}
