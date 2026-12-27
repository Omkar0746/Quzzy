package com.practice.quzzy.presentation.user

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.practice.quzzy.core.common.formatTimer
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.presentation.components.ReportQuestionDialog

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizPlayerScreen(
    uiState: QuizPlayerUiState,
    onSelectOption: (questionId: String, optionIndex: Int) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onReportCurrentQuestion: () -> Unit,
    onReportResultQuestion: (index: Int, question: Question) -> Unit,
    onDismissReportDialog: () -> Unit,
    onSubmitReport: (reason: String, message: String) -> Unit,
    onClearReportMessage: () -> Unit,
    onRequestSubmit: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onDismissSubmitDialog: () -> Unit,
    onFinishClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.reportMessage) {
        val msg = uiState.reportMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearReportMessage()
    }

    val attempt = uiState.submittedAttempt
    if (attempt != null) {
        QuizResultScreen(
            attempt = attempt,
            questions = uiState.questions,
            selectedAnswers = uiState.selectedAnswers,
            saveWarning = uiState.saveWarning,
            snackbarHostState = snackbarHostState,
            onReportQuestion = onReportResultQuestion,
            onDoneClick = onFinishClick,
            modifier = modifier
        )
    } else {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = { Text(uiState.quiz?.title ?: "Quiz") },
                    navigationIcon = {
                        IconButton(onClick = onFinishClick) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Exit quiz"
                            )
                        }
                    },
                    actions = {
                        if (uiState.questions.isNotEmpty()) {
                            IconButton(onClick = onReportCurrentQuestion) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = "Report question"
                                )
                            }
                            val isLowTime = uiState.remainingSeconds <= 60
                            Row(
                                modifier = Modifier.padding(end = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Timer,
                                    contentDescription = "Time remaining",
                                    tint = if (isLowTime) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.primary
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = formatTimer(uiState.remainingSeconds),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLowTime) {
                                        MaterialTheme.colorScheme.error
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    }
                                )
                            }
                        }
                    }
                )
            }
        ) { innerPadding ->
            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                uiState.alreadyAttempted -> {
                    AlertDialog(
                        onDismissRequest = onFinishClick,
                        title = { Text("One Attempt Only") },
                        text = {
                            Text("You have already completed this quiz. Each quiz can only be attempted once.")
                        },
                        confirmButton = {
                            Button(onClick = onFinishClick) {
                                Text("Back to Quizzes")
                            }
                        }
                    )
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(24.dp),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(onClick = onFinishClick) {
                            Text("Back to Quizzes")
                        }
                    }
                }

                else -> {
                    val question = uiState.currentQuestion ?: return@Scaffold
                    val progress = (uiState.currentQuestionIndex + 1f) / uiState.questions.size
                    val selectedOption = uiState.selectedAnswers[question.id]

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Question ${uiState.currentQuestionIndex + 1} of ${uiState.questions.size}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = "${uiState.selectedAnswers.size} answered",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = question.text,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.SemiBold
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            question.options.forEachIndexed { index, option ->
                                val isSelected = selectedOption == index
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectOption(question.id, index) },
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        }
                                    ),
                                    color = if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        MaterialTheme.colorScheme.surface
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = isSelected,
                                            onClick = { onSelectOption(question.id, index) }
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = option,
                                            style = MaterialTheme.typography.bodyLarge
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = onPreviousClick,
                                enabled = uiState.currentQuestionIndex > 0,
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Previous")
                            }
                            if (uiState.isLastQuestion) {
                                Button(
                                    onClick = onRequestSubmit,
                                    enabled = !uiState.isSubmitting,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    if (uiState.isSubmitting) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(18.dp),
                                            strokeWidth = 2.dp,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    } else {
                                        Text("Submit")
                                    }
                                }
                            } else {
                                Button(
                                    onClick = onNextClick,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("Next")
                                }
                            }
                        }
                    }
                }
            }
        }

        if (uiState.showSubmitConfirmDialog) {
            AlertDialog(
                onDismissRequest = onDismissSubmitDialog,
                title = { Text("Submit Quiz?") },
                text = {
                    Text(
                        "You have ${uiState.unansweredCount} unanswered question(s). Submit anyway?"
                    )
                },
                confirmButton = {
                    Button(onClick = onConfirmSubmit) {
                        Text("Submit")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onDismissSubmitDialog) {
                        Text("Keep Answering")
                    }
                }
            )
        }
    }

    uiState.reportQuestionTarget?.let { target ->
        ReportQuestionDialog(
            questionNumber = target.index + 1,
            questionText = target.value.text,
            isSubmitting = uiState.isSubmittingReport,
            errorMessage = uiState.reportError,
            onSubmit = onSubmitReport,
            onDismiss = onDismissReportDialog
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun QuizResultScreen(
    attempt: QuizAttempt,
    questions: List<Question>,
    selectedAnswers: Map<String, Int>,
    saveWarning: String?,
    snackbarHostState: SnackbarHostState,
    onReportQuestion: (index: Int, question: Question) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val percentage = if (attempt.totalQuestions > 0) {
        (attempt.score * 100) / attempt.totalQuestions
    } else {
        0
    }
    val passed = percentage >= 50

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(title = { Text("Quiz Result") })
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = if (passed) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.errorContainer
                        }
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (passed) "Great Job!" else "Keep Practicing",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${attempt.score} / ${attempt.totalQuestions}",
                            style = MaterialTheme.typography.displaySmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }

            if (saveWarning != null) {
                item {
                    Text(
                        text = saveWarning,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            item {
                Text(
                    text = "Answer Review",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            itemsIndexed(questions, key = { _, q -> q.id }) { index, question ->
                val userChoice = selectedAnswers[question.id]
                val isCorrect = userChoice == question.correctOptionIndex
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.Top) {
                            Icon(
                                imageVector = if (isCorrect) {
                                    Icons.Default.CheckCircle
                                } else {
                                    Icons.Default.Cancel
                                },
                                contentDescription = if (isCorrect) "Correct" else "Incorrect",
                                tint = if (isCorrect) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.error
                                },
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Q${index + 1}. ${question.text}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Your answer: ${
                                userChoice?.let { question.options.getOrNull(it) } ?: "Not answered"
                            }",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isCorrect) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.error
                            }
                        )
                        if (!isCorrect) {
                            Text(
                                text = "Correct answer: ${
                                    question.options.getOrNull(question.correctOptionIndex).orEmpty()
                                }",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            TextButton(onClick = { onReportQuestion(index, question) }) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Report Question")
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Button(
                    onClick = onDoneClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                ) {
                    Text("Back to Quizzes")
                }
            }
        }
    }
}
