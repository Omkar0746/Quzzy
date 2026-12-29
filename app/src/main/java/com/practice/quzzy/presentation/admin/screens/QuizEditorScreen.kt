package com.practice.quzzy.presentation.admin.screens

import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.presentation.admin.viewmodels.QuizEditorViewModel
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.InfoBadgePill
import com.practice.quzzy.presentation.components.quzzyTextFieldColors
import com.practice.quzzy.ui.theme.quzzyExtras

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

    val categoryPresets = listOf("Android", "Kotlin", "Mobile", "Web", "General", "Math", "Science")
    val durationPresets = listOf("5", "10", "15", "30", "60")
    val passingPresets = listOf(40, 50, 60, 75)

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
                .padding(horizontal = 24.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = uiState.title,
                onValueChange = editorViewModel::onTitleChanged,
                label = { Text("Quiz Title") },
                placeholder = { Text("e.g. Kotlin Coroutines Mastery") },
                leadingIcon = { Icon(Icons.Rounded.Quiz, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = quzzyTextFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.category,
                onValueChange = editorViewModel::onCategoryChanged,
                label = { Text("Category") },
                placeholder = { Text("e.g. Android, Kotlin, General") },
                leadingIcon = { Icon(Icons.Rounded.Category, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = quzzyTextFieldColors(),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categoryPresets.forEach { preset ->
                    FilterChip(
                        selected = uiState.category.equals(preset, ignoreCase = true),
                        onClick = { editorViewModel.onCategoryChanged(preset) },
                        label = { Text(preset) }
                    )
                }
            }

            OutlinedTextField(
                value = uiState.description,
                onValueChange = editorViewModel::onDescriptionChanged,
                label = { Text("Description") },
                placeholder = { Text("Briefly describe what this quiz covers...") },
                leadingIcon = { Icon(Icons.Rounded.Description, contentDescription = null) },
                minLines = 3,
                maxLines = 5,
                shape = RoundedCornerShape(16.dp),
                colors = quzzyTextFieldColors(),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = uiState.durationMinutes,
                onValueChange = editorViewModel::onDurationChanged,
                label = { Text("Duration (minutes)") },
                placeholder = { Text("e.g. 10") },
                leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = quzzyTextFieldColors(),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                durationPresets.forEach { preset ->
                    FilterChip(
                        selected = uiState.durationMinutes == preset,
                        onClick = { editorViewModel.onDurationChanged(preset) },
                        label = { Text("${preset}m") }
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Passing Score (%)",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    passingPresets.forEach { percent ->
                        FilterChip(
                            selected = uiState.passingScorePercent == percent,
                            onClick = { editorViewModel.onPassingScoreChanged(percent) },
                            label = { Text("$percent%") }
                        )
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.quzzyExtras.successContainer.copy(alpha = 0.65f)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = MaterialTheme.quzzyExtras.success,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Image questions supported on Free Plan (compressed inline).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    InfoBadgePill(
                        text = "FREE",
                        containerColor = MaterialTheme.quzzyExtras.successContainer,
                        contentColor = MaterialTheme.quzzyExtras.success
                    )
                }
            }

            val errorMsg = uiState.errorMessage
            if (errorMsg != null) {
                Text(
                    text = errorMsg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    editorViewModel.saveQuiz(
                        adminUserId = authState.currentUser?.id.orEmpty(),
                        adminCode = authState.currentUser?.adminId.orEmpty()
                    )
                },
                enabled = !uiState.isSaving,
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
        }
    }
}
