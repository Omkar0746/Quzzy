package com.practice.quzzy.presentation.admin.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.core.common.formatAttemptCount
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.presentation.admin.viewmodels.QuizResultsDetailViewModel
import com.practice.quzzy.presentation.auth.viewmodels.AuthViewModel
import com.practice.quzzy.presentation.components.CompactSearchBar
import com.practice.quzzy.presentation.components.InfoBadgePill
import com.practice.quzzy.presentation.components.PerformanceSummaryCard
import com.practice.quzzy.presentation.components.shareText
import com.practice.quzzy.ui.theme.quzzyExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizResultsDetailScreen(
    onAttemptClick: (String) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    detailViewModel: QuizResultsDetailViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val uiState by detailViewModel.uiState.collectAsStateWithLifecycle()
    val authState by authViewModel.uiState.collectAsStateWithLifecycle()
    val adminCode = authState.currentUser?.adminId.orEmpty()

    LaunchedEffect(adminCode) {
        detailViewModel.bindAdmin(adminCode)
    }

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var showAnalytics by remember { mutableStateOf(false) }

    LaunchedEffect(uiState.message, uiState.errorMessage) {
        val text = uiState.errorMessage ?: uiState.message
        if (text != null) {
            snackbarHostState.showSnackbar(text)
            detailViewModel.clearFeedback()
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
                            text = uiState.quiz?.title ?: "Quiz Results",
                            maxLines = 1
                        )
                        Text(
                            text = "${formatAttemptCount(uiState.allQuizAttempts.size)} • Pass mark ${uiState.passingScorePercent}%",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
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
                    if (uiState.allQuizAttempts.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val csv = detailViewModel.buildCsvReport()
                                shareText(
                                    context,
                                    "Export Results: ${uiState.quiz?.title ?: "Quiz"}",
                                    csv
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Export CSV results"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        when {
            uiState.isLoading && uiState.allQuizAttempts.isEmpty() -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            uiState.allQuizAttempts.isEmpty() -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Groups,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No exam users yet",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Once users complete this quiz, their names and scores will appear here grouped by shift.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        PerformanceSummaryCard(
                            title = uiState.quiz?.title ?: "Results Overview",
                            subtitle = "${formatAttemptCount(uiState.allQuizAttempts.size)} • ${uiState.passCount} passed (≥${uiState.passingScorePercent}%)",
                            primaryValue = "${uiState.avgScorePercent}%",
                            primaryLabel = "Avg Score",
                            progress = uiState.avgScorePercent / 100f
                        )
                    }

                    item {
                        CompactSearchBar(
                            query = uiState.searchQuery,
                            onQueryChange = detailViewModel::onSearchQueryChanged,
                            placeholder = "Search candidate name or shift"
                        )
                    }

                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = uiState.selectedShiftFilter == null,
                                onClick = { detailViewModel.onShiftFilterSelected(null) },
                                label = { Text("All (${uiState.allQuizAttempts.size})") }
                            )
                            ExamShift.entries.forEach { shift ->
                                val count = uiState.shiftCounts[shift] ?: 0
                                if (count > 0 || shift != ExamShift.UNASSIGNED) {
                                    FilterChip(
                                        selected = uiState.selectedShiftFilter == shift,
                                        onClick = { detailViewModel.onShiftFilterSelected(shift) },
                                        label = { Text("${shift.label.replace(" Shift", "")} ($count)") }
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.questionStats.isNotEmpty()) {
                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { showAnalytics = !showAnalytics },
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(
                                                imageVector = Icons.Default.Analytics,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = "Per-Question Accuracy",
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                        Text(
                                            text = if (showAnalytics) "Hide" else "View",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    if (showAnalytics) {
                                        uiState.questionStats.forEach { stat ->
                                            val barColor = scoreColor(stat.accuracyPercent)
                                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(
                                                        text = "Q${stat.questionIndex + 1}. ${stat.questionText}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        modifier = Modifier.weight(1f),
                                                        maxLines = 2
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = "${stat.accuracyPercent}% (${stat.correctCount}/${stat.totalCount})",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = barColor
                                                    )
                                                }
                                                LinearProgressIndicator(
                                                    progress = { stat.accuracyPercent / 100f },
                                                    color = barColor,
                                                    trackColor = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                    gapSize = 0.dp,
                                                    drawStopIndicator = {},
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(6.dp)
                                                        .clip(RoundedCornerShape(3.dp))
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    if (uiState.shiftGroups.isEmpty()) {
                        item {
                            Text(
                                text = "No users match the selected shift or search query.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        uiState.shiftGroups.forEach { group ->
                            item(key = "header_${group.shift.name}") {
                                ShiftGroupHeader(
                                    shift = group.shift,
                                    candidateCount = group.attempts.size
                                )
                            }

                            items(
                                items = group.attempts,
                                key = { it.id }
                            ) { attempt ->
                                val rank = uiState.rankByAttemptId[attempt.id] ?: 0
                                CandidateShiftCard(
                                    attempt = attempt,
                                    rank = rank,
                                    passingScorePercent = uiState.passingScorePercent,
                                    onReviewClick = { onAttemptClick(attempt.id) },
                                    onChangeShiftClick = { detailViewModel.openShiftEditDialog(attempt) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    uiState.shiftEditTarget?.let { target ->
        AssignShiftDialog(
            userName = target.userName.ifBlank { "Candidate" },
            currentShift = ExamShift.fromName(target.shift),
            isSaving = uiState.isUpdatingShift,
            onSelectShift = detailViewModel::assignShift,
            onDismiss = detailViewModel::dismissShiftEditDialog
        )
    }
}

@Composable
private fun ShiftGroupHeader(
    shift: ExamShift,
    candidateCount: Int
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = shiftIcon(shift),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = shift.label,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = shift.timeRange,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f)
                    )
                }
            }
            InfoBadgePill(
                text = if (candidateCount == 1) "1 user" else "$candidateCount users",
                icon = Icons.Default.Groups,
                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                contentColor = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun CandidateShiftCard(
    attempt: QuizAttempt,
    rank: Int,
    passingScorePercent: Int,
    onReviewClick: () -> Unit,
    onChangeShiftClick: () -> Unit
) {
    val percentage = computePercentage(attempt.score, attempt.totalQuestions)
    val extras = MaterialTheme.quzzyExtras
    val pillColor = scoreColor(percentage)
    val pillBg = when {
        percentage >= 75 -> extras.successContainer
        percentage >= passingScorePercent -> extras.warningContainer
        else -> MaterialTheme.colorScheme.errorContainer
    }
    val rankColor = when (rank) {
        1 -> Color(0xFFD97706)
        2 -> Color(0xFF64748B)
        3 -> Color(0xFF9A3412)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onReviewClick),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.size(34.dp),
                    shape = CircleShape,
                    color = rankColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, rankColor.copy(alpha = 0.35f))
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "#$rank",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = rankColor
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = attempt.userName.ifBlank { "Unknown User" },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = formatTimestamp(attempt.submittedAt),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Tap to review",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "• Change shift",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.clickable(onClick = onChangeShiftClick)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = pillBg
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${attempt.score}/${attempt.totalQuestions}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = pillColor
                        )
                        Text(
                            text = "$percentage%",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = pillColor
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Review answers",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AssignShiftDialog(
    userName: String,
    currentShift: ExamShift,
    isSaving: Boolean,
    onSelectShift: (ExamShift) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Assign Shift") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Select the exam shift for $userName:",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                ExamShift.entries.forEach { shift ->
                    val selected = shift == currentShift
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !isSaving) { onSelectShift(shift) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                        }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = selected,
                                onClick = { if (!isSaving) onSelectShift(shift) }
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = shift.label,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = shift.timeRange,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss, enabled = !isSaving) {
                Text("Close")
            }
        }
    )
}

@Composable
private fun shiftIcon(shift: ExamShift): ImageVector = when (shift) {
    ExamShift.MORNING -> Icons.Default.WbSunny
    ExamShift.AFTERNOON -> Icons.Default.WbTwilight
    ExamShift.EVENING -> Icons.Default.NightsStay
    ExamShift.UNASSIGNED -> Icons.Default.Schedule
}

@Composable
fun scoreColor(percentage: Int): Color = when {
    percentage >= 75 -> MaterialTheme.quzzyExtras.success
    percentage >= 50 -> MaterialTheme.quzzyExtras.warning
    else -> MaterialTheme.colorScheme.error
}
