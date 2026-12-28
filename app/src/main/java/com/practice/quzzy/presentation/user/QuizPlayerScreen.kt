package com.practice.quzzy.presentation.user

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.WindowManager
import androidx.compose.animation.AnimatedContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalTextToolbar
import androidx.compose.ui.platform.TextToolbar
import androidx.compose.ui.platform.TextToolbarStatus
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.layout.ContentScale
import com.practice.quzzy.core.common.ImageUtils
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.core.common.formatUnansweredCount
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Share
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.practice.quzzy.core.common.formatTimer
import com.practice.quzzy.domain.model.Question
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.presentation.components.AnimatedScoreRing
import com.practice.quzzy.presentation.components.CelebrationConfetti
import com.practice.quzzy.presentation.components.GradientHeroCard
import com.practice.quzzy.presentation.components.ReportQuestionDialog
import com.practice.quzzy.presentation.components.shareText
import com.practice.quzzy.ui.theme.quzzyExtras

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizPlayerScreen(
    uiState: QuizPlayerUiState,
    onSelectOption: (questionId: String, optionIndex: Int) -> Unit,
    onPreviousClick: () -> Unit,
    onNextClick: () -> Unit,
    onGoToQuestion: (Int) -> Unit,
    onReportCurrentQuestion: () -> Unit,
    onReportResultQuestion: (index: Int, question: Question) -> Unit,
    onDismissReportDialog: () -> Unit,
    onSubmitReport: (reason: String, message: String) -> Unit,
    onClearReportMessage: () -> Unit,
    onRequestSubmit: () -> Unit,
    onConfirmSubmit: () -> Unit,
    onDismissSubmitDialog: () -> Unit,
    onAppBackgrounded: () -> Unit,
    onDismissAppSwitchWarning: () -> Unit,
    onFinishClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isExamActive = !uiState.isLoading &&
        !uiState.alreadyAttempted &&
        uiState.errorMessage == null &&
        uiState.submittedAttempt == null &&
        uiState.questions.isNotEmpty()

    // Screenshot, screen-record & Recents-thumbnail protection while exam is active
    DisposableEffect(isExamActive, context) {
        val window = context.findActivity()?.window
        if (isExamActive) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        } else {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    // App-switch proctoring: warn once on 1st switch, auto-submit on 2nd switch
    DisposableEffect(lifecycleOwner, isExamActive) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && isExamActive) {
                val isRotating = context.findActivity()?.isChangingConfigurations == true
                if (!isRotating) {
                    onAppBackgrounded()
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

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
            autoSubmitReason = uiState.autoSubmitReason,
            snackbarHostState = snackbarHostState,
            onReportQuestion = onReportResultQuestion,
            onDoneClick = onFinishClick,
            modifier = modifier
        )
    } else {
        CompositionLocalProvider(LocalTextToolbar provides NoOpTextToolbar) {
        Scaffold(
            modifier = modifier.fillMaxSize(),
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = 72.dp)
                )
            },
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
                            val pulseScale = if (isLowTime) {
                                rememberInfiniteTransition(label = "timerPulse").animateFloat(
                                    initialValue = 1f,
                                    targetValue = 1.08f,
                                    animationSpec = infiniteRepeatable(
                                        tween(500, easing = FastOutSlowInEasing),
                                        RepeatMode.Reverse
                                    ),
                                    label = "pulseScale"
                                ).value
                            } else {
                                1f
                            }
                            Surface(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .scale(pulseScale),
                                shape = RoundedCornerShape(50),
                                color = if (isLowTime) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formatTimer(uiState.remainingSeconds),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isLowTime) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            MaterialTheme.colorScheme.onPrimaryContainer
                                        }
                                    )
                                }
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
                    if (uiState.currentQuestion == null) return@Scaffold
                    val progress = (uiState.currentQuestionIndex + 1f) / uiState.questions.size

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Question ${uiState.currentQuestionIndex + 1} of ${uiState.questions.size}",
                                style = MaterialTheme.typography.labelLarge
                            )
                            val warned = uiState.appSwitchCount > 0
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (warned) {
                                    MaterialTheme.colorScheme.errorContainer
                                } else {
                                    MaterialTheme.quzzyExtras.successContainer.copy(alpha = 0.7f)
                                }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (warned) Icons.Rounded.WarningAmber else Icons.Rounded.Shield,
                                        contentDescription = null,
                                        tint = if (warned) MaterialTheme.colorScheme.error else MaterialTheme.quzzyExtras.success,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (warned) "Warning 1/1" else "Protected",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (warned) MaterialTheme.colorScheme.error else MaterialTheme.quzzyExtras.success
                                    )
                                }
                            }
                            Text(
                                text = "${uiState.selectedAnswers.size} answered",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                        )

                        if (uiState.questions.size > 1) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                uiState.questions.forEachIndexed { index, q ->
                                    val isCurrent = index == uiState.currentQuestionIndex
                                    val isAnswered = q.id in uiState.selectedAnswers
                                    Surface(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clickable { onGoToQuestion(index) },
                                        shape = CircleShape,
                                        color = when {
                                            isCurrent -> MaterialTheme.colorScheme.primary
                                            isAnswered -> MaterialTheme.colorScheme.primaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        border = if (isCurrent) {
                                            BorderStroke(2.dp, MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.35f))
                                        } else {
                                            null
                                        }
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "${index + 1}",
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = when {
                                                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                                                    isAnswered -> MaterialTheme.colorScheme.onPrimaryContainer
                                                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        AnimatedContent(
                            targetState = uiState.currentQuestionIndex,
                            transitionSpec = {
                                val direction = if (targetState > initialState) 1 else -1
                                (fadeIn(tween(220)) + slideInHorizontally(tween(260)) { direction * it / 4 }) togetherWith
                                    (fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -direction * it / 4 })
                            },
                            label = "questionSlide",
                            modifier = Modifier.weight(1f)
                        ) { qIndex ->
                            val activeQuestion = uiState.questions.getOrNull(qIndex) ?: return@AnimatedContent
                            val activeSelected = uiState.selectedAnswers[activeQuestion.id]
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = activeQuestion.text,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.SemiBold
                                )

                                val questionBitmap = remember(activeQuestion.imageBase64) {
                                    ImageUtils.decodeBase64ToImageBitmap(activeQuestion.imageBase64)
                                }
                                if (questionBitmap != null) {
                                    Image(
                                        bitmap = questionBitmap,
                                        contentDescription = "Question ${qIndex + 1} image",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 220.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    )
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                activeQuestion.options.forEachIndexed { index, option ->
                                    val isSelected = activeSelected == index
                                    val borderColor by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.outlineVariant
                                        },
                                        animationSpec = tween(180),
                                        label = "optionBorder"
                                    )
                                    val bgColor by animateColorAsState(
                                        targetValue = if (isSelected) {
                                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                                        } else {
                                            MaterialTheme.colorScheme.surface
                                        },
                                        animationSpec = tween(180),
                                        label = "optionBg"
                                    )
                                    val letter = ('A' + index).toString()
                                    Surface(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectOption(activeQuestion.id, index) },
                                        shape = RoundedCornerShape(16.dp),
                                        border = BorderStroke(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = borderColor
                                        ),
                                        color = bgColor
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                modifier = Modifier.size(30.dp),
                                                shape = CircleShape,
                                                color = if (isSelected) {
                                                    MaterialTheme.colorScheme.primary
                                                } else {
                                                    MaterialTheme.colorScheme.surfaceVariant
                                                }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = letter,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) {
                                                            MaterialTheme.colorScheme.onPrimary
                                                        } else {
                                                            MaterialTheme.colorScheme.onSurfaceVariant
                                                        }
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = option,
                                                style = MaterialTheme.typography.bodyLarge,
                                                modifier = Modifier.weight(1f)
                                            )
                                            RadioButton(
                                                selected = isSelected,
                                                onClick = { onSelectOption(activeQuestion.id, index) }
                                            )
                                        }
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
                        "You have ${formatUnansweredCount(uiState.unansweredCount)}. Submit anyway?"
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

        if (uiState.showAppSwitchWarningDialog) {
            AlertDialog(
                onDismissRequest = onDismissAppSwitchWarning,
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(32.dp)
                    )
                },
                title = { Text("Final Warning (1/1)") },
                text = {
                    Text(
                        "Switching to another app is not allowed during this test. If you leave the app again, your test will be submitted automatically."
                    )
                },
                confirmButton = {
                    Button(onClick = onDismissAppSwitchWarning) {
                        Text("Return to Test")
                    }
                }
            )
        }
        } // end CompositionLocalProvider(LocalTextToolbar)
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
    autoSubmitReason: String?,
    snackbarHostState: SnackbarHostState,
    onReportQuestion: (index: Int, question: Question) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val percentage = computePercentage(attempt.score, attempt.totalQuestions)
    val headline = when {
        percentage >= 90 -> "Champion!"
        percentage >= 70 -> "Great Job!"
        percentage >= 50 -> "Good Effort!"
        else -> "Keep Practicing"
    }
    val shareScoreText = "I scored ${attempt.score}/${attempt.totalQuestions} ($percentage%) on \"${attempt.quizTitle}\" in Quzzy!"

    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Quiz Result") },
                actions = {
                    IconButton(onClick = { shareText(context, "My Quzzy Score", shareScoreText) }) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share score"
                        )
                    }
                }
            )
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
                val passed = percentage >= 50
                if (passed) {
                    GradientHeroCard {
                        CelebrationConfetti(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFDE047),
                                modifier = Modifier.size(36.dp)
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = headline,
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            AnimatedScoreRing(
                                progress = percentage / 100f,
                                centerText = "$percentage%",
                                subLabel = "${attempt.score}/${attempt.totalQuestions}",
                                size = 104.dp,
                                strokeWidth = 9.dp
                            )
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        shadowElevation = 4.dp,
                        color = Color.Transparent
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(
                                    androidx.compose.ui.graphics.Brush.linearGradient(
                                        listOf(Color(0xFFBE123C), Color(0xFFEA580C))
                                    )
                                )
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Flag,
                                    contentDescription = null,
                                    tint = Color(0xFFFED7AA),
                                    modifier = Modifier.size(34.dp)
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = headline,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                AnimatedScoreRing(
                                    progress = percentage / 100f,
                                    centerText = "$percentage%",
                                    subLabel = "${attempt.score}/${attempt.totalQuestions}",
                                    size = 104.dp,
                                    strokeWidth = 9.dp,
                                    trackColor = Color.White.copy(alpha = 0.25f),
                                    arcColors = listOf(Color(0xFFFDE68A), Color(0xFFFFFFFF))
                                )
                            }
                        }
                    }
                }
            }

            if (autoSubmitReason != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Auto-Submitted",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = autoSubmitReason,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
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
                                    MaterialTheme.quzzyExtras.success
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

private object NoOpTextToolbar : TextToolbar {
    override val status: TextToolbarStatus = TextToolbarStatus.Hidden
    override fun hide() = Unit
    override fun showMenu(
        rect: Rect,
        onCopyRequested: (() -> Unit)?,
        onPasteRequested: (() -> Unit)?,
        onCutRequested: (() -> Unit)?,
        onSelectAllRequested: (() -> Unit)?
    ) = Unit
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
