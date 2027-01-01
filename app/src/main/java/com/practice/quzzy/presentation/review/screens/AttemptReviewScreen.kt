package com.practice.quzzy.presentation.review.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.domain.model.ExamShift
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.QuestionResponse
import com.practice.quzzy.domain.model.UserRole
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.AnimatedScoreRing
import com.practice.quzzy.presentation.components.ReportQuestionDialog
import com.practice.quzzy.presentation.components.shareText
import com.practice.quzzy.presentation.review.viewmodels.AttemptReviewViewModel
import com.practice.quzzy.presentation.review.viewmodels.ReviewFilter
import com.practice.quzzy.ui.theme.quzzyExtras

private val CorrectGreen = Color(0xFF1B873F)
private val CorrectGreenBg = Color(0xFFE6F4EA)
private val SkippedAmber = Color(0xFF9A6700)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttemptReviewScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    reviewViewModel: AttemptReviewViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by reviewViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val currentUser = authState.currentUser
    val canReportQuestions = currentUser?.role == UserRole.USER

    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.reportSuccessMessage) {
        val message = uiState.reportSuccessMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        reviewViewModel.clearReportFeedback()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Answer Review")
                        uiState.attempt?.let { attempt ->
                            Text(
                                text = attempt.quizTitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                actions = {
                    uiState.attempt?.let { attempt ->
                        val percentage = if (attempt.totalQuestions > 0) {
                            (attempt.score * 100) / attempt.totalQuestions
                        } else {
                            0
                        }
                        IconButton(
                            onClick = {
                                shareText(
                                    context,
                                    "Quzzy Result: ${attempt.quizTitle}",
                                    "${attempt.userName.ifBlank { "I" }} scored ${attempt.score}/${attempt.totalQuestions} ($percentage%) on \"${attempt.quizTitle}\" in Quzzy!"
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = "Share result"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        val errorMsg = uiState.errorMessage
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

            errorMsg != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = errorMsg,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(onClick = reviewViewModel::loadAttempt) {
                        Text("Retry")
                    }
                }
            }

            else -> {
                val attempt = uiState.attempt ?: return@Scaffold
                val percentage = computePercentage(attempt.score, attempt.totalQuestions)
                val passed = percentage >= 50
                val shift = ExamShift.fromName(attempt.shift)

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
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = attempt.quizTitle,
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Attempted by ${attempt.userName.ifBlank { "User" }}",
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                        Text(
                                            text = "Shift: ${shift.label}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Text(
                                            text = formatTimestamp(attempt.submittedAt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    AnimatedScoreRing(
                                        progress = percentage / 100f,
                                        centerText = "$percentage%",
                                        subLabel = "${attempt.score}/${attempt.totalQuestions}",
                                        size = 76.dp,
                                        strokeWidth = 7.dp,
                                        trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f),
                                        arcColors = if (passed) {
                                            listOf(CorrectGreen, MaterialTheme.colorScheme.primary)
                                        } else {
                                            listOf(MaterialTheme.colorScheme.error, MaterialTheme.quzzyExtras.warning)
                                        },
                                        textColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                            }
                        }
                    }

                    if (attempt.responses.isEmpty()) {
                        item {
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Text(
                                        text = "Detailed question-by-question review is saved for attempts submitted after this update.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReviewStatPill(
                                    label = "Correct",
                                    count = uiState.correctCount,
                                    color = CorrectGreen,
                                    modifier = Modifier.weight(1f)
                                )
                                ReviewStatPill(
                                    label = "Wrong",
                                    count = uiState.wrongCount,
                                    color = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.weight(1f)
                                )
                                ReviewStatPill(
                                    label = "Skipped",
                                    count = uiState.skippedCount,
                                    color = SkippedAmber,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = uiState.selectedFilter == ReviewFilter.ALL,
                                    onClick = { reviewViewModel.onFilterSelected(ReviewFilter.ALL) },
                                    label = { Text("All (${attempt.responses.size})") }
                                )
                                FilterChip(
                                    selected = uiState.selectedFilter == ReviewFilter.CORRECT,
                                    onClick = { reviewViewModel.onFilterSelected(ReviewFilter.CORRECT) },
                                    label = { Text("Correct (${uiState.correctCount})") }
                                )
                                FilterChip(
                                    selected = uiState.selectedFilter == ReviewFilter.WRONG,
                                    onClick = { reviewViewModel.onFilterSelected(ReviewFilter.WRONG) },
                                    label = { Text("Wrong (${uiState.wrongCount})") }
                                )
                                FilterChip(
                                    selected = uiState.selectedFilter == ReviewFilter.SKIPPED,
                                    onClick = { reviewViewModel.onFilterSelected(ReviewFilter.SKIPPED) },
                                    label = { Text("Skipped (${uiState.skippedCount})") }
                                )
                            }
                        }

                        if (uiState.filteredResponses.isEmpty()) {
                            item {
                                Text(
                                    text = "No questions match this filter.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 12.dp)
                                )
                            }
                        } else {
                            items(
                                items = uiState.filteredResponses,
                                key = { "${it.index}_${it.value.questionId}" }
                            ) { indexed ->
                                ResponseReviewCard(
                                    questionNumber = indexed.index + 1,
                                    response = indexed.value,
                                    showReportButton = canReportQuestions,
                                    onReportClick = { reviewViewModel.openReportDialog(indexed) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.reportTarget?.let { target ->
        ReportQuestionDialog(
            questionNumber = target.index + 1,
            questionText = target.value.questionText,
            isSubmitting = uiState.isSubmittingReport,
            errorMessage = uiState.reportError,
            onSubmit = { reason, msg ->
                reviewViewModel.submitReport(
                    reason = reason,
                    message = msg,
                    reporterId = currentUser?.id.orEmpty(),
                    reporterName = currentUser?.name.orEmpty()
                )
            },
            onDismiss = reviewViewModel::dismissReportDialog
        )
    }
}

@Composable
private fun ReviewStatPill(
    label: String,
    count: Int,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color
            )
        }
    }
}

@Composable
private fun ResponseReviewCard(
    questionNumber: Int,
    response: QuestionResponse,
    showReportButton: Boolean,
    onReportClick: () -> Unit
) {
    val statusColor = when {
        response.isCorrect -> CorrectGreen
        response.isSkipped -> SkippedAmber
        else -> MaterialTheme.colorScheme.error
    }
    val statusText = when {
        response.isCorrect -> "Correct"
        response.isSkipped -> "Skipped"
        else -> "Incorrect"
    }
    val statusIcon = when {
        response.isCorrect -> Icons.Default.CheckCircle
        response.isSkipped -> Icons.Default.RemoveCircleOutline
        else -> Icons.Default.Cancel
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = "Q$questionNumber. ${response.questionText}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = MaterialTheme.shapes.small,
                    color = statusColor.copy(alpha = 0.12f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = statusIcon,
                            contentDescription = statusText,
                            tint = statusColor,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = statusText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }
                }
            }

            val reviewBitmap = androidx.compose.runtime.remember(response.questionImageBase64) {
                ImageUtils.decodeBase64ToImageBitmap(response.questionImageBase64)
            }
            if (reviewBitmap != null) {
                Image(
                    bitmap = reviewBitmap,
                    contentDescription = "Question $questionNumber image",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 180.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                )
            }

            response.options.forEachIndexed { optionIndex, optionText ->
                val isCorrectOption = optionIndex == response.correctOptionIndex
                val isUserSelected = optionIndex == response.selectedOptionIndex
                val isWrongSelection = isUserSelected && !isCorrectOption

                val bgColor = when {
                    isCorrectOption -> CorrectGreenBg
                    isWrongSelection -> MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.65f)
                    else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                }
                val borderColor = when {
                    isCorrectOption -> CorrectGreen.copy(alpha = 0.6f)
                    isWrongSelection -> MaterialTheme.colorScheme.error.copy(alpha = 0.7f)
                    else -> Color.Transparent
                }
                val textColor = when {
                    isCorrectOption -> CorrectGreen
                    isWrongSelection -> MaterialTheme.colorScheme.error
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.small,
                    color = bgColor,
                    border = if (borderColor != Color.Transparent) {
                        BorderStroke(1.dp, borderColor)
                    } else {
                        null
                    }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            when {
                                isCorrectOption -> Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Correct answer",
                                    tint = CorrectGreen,
                                    modifier = Modifier.size(16.dp)
                                )

                                isWrongSelection -> Icon(
                                    imageVector = Icons.Default.Cancel,
                                    contentDescription = "Your wrong answer",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(16.dp)
                                )

                                else -> Spacer(modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = optionText,
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = if (isCorrectOption || isWrongSelection) {
                                    FontWeight.SemiBold
                                } else {
                                    FontWeight.Normal
                                },
                                color = textColor
                            )
                        }

                        val tag = when {
                            isCorrectOption && isUserSelected -> "Your answer ✓"
                            isCorrectOption -> "Correct answer"
                            isWrongSelection -> "Your answer"
                            else -> null
                        }
                        if (tag != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = tag,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = textColor
                            )
                        }
                    }
                }
            }

            if (showReportButton) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onReportClick) {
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
}
