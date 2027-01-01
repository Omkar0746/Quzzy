package com.practice.quzzy.presentation.user.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.TrendingDown
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.practice.quzzy.core.common.computePercentage
import com.practice.quzzy.core.common.formatShortDate
import com.practice.quzzy.core.common.formatTimestamp
import com.practice.quzzy.domain.model.ExamShift
import com.practice.quzzy.domain.model.QuizAttempt
import com.practice.quzzy.presentation.components.AnimatedScoreRing
import com.practice.quzzy.presentation.components.GradientHeroCard
import com.practice.quzzy.presentation.user.viewmodels.HomeSearchMode
import com.practice.quzzy.presentation.user.viewmodels.LearnerBadge
import com.practice.quzzy.ui.theme.quzzyExtras

@Composable
fun SearchModeSegmentedToggle(
    selectedMode: HomeSearchMode,
    onModeSelected: (HomeSearchMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.quzzyExtras.isDark
    val trackColor = if (isDark) {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.85f)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.9f)
    }
    val thumbColor = MaterialTheme.colorScheme.primary
    val selectedIndex = if (selectedMode == HomeSearchMode.ADMIN_ID) 0 else 1

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(46.dp),
        shape = RoundedCornerShape(14.dp),
        color = trackColor,
        border = BorderStroke(1.dp, MaterialTheme.quzzyExtras.cardBorder)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / 2
            val thumbOffset by animateDpAsState(
                targetValue = tabWidth * selectedIndex,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioLowBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "searchSliderOffset"
            )

            // Physically sliding active pill thumb
            Surface(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .width(tabWidth)
                    .fillMaxHeight(),
                shape = RoundedCornerShape(10.dp),
                color = thumbColor,
                shadowElevation = if (isDark) 0.dp else 2.dp
            ) {}

            Row(modifier = Modifier.fillMaxSize()) {
                SearchModeTab(
                    label = "Admin ID",
                    icon = Icons.Rounded.Badge,
                    selected = selectedMode == HomeSearchMode.ADMIN_ID,
                    onClick = { onModeSelected(HomeSearchMode.ADMIN_ID) },
                    modifier = Modifier.weight(1f)
                )
                SearchModeTab(
                    label = "Quiz ID",
                    icon = Icons.Rounded.Bolt,
                    selected = selectedMode == HomeSearchMode.QUIZ_ID,
                    onClick = { onModeSelected(HomeSearchMode.QUIZ_ID) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun SearchModeTab(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val fg by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimary
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(220),
        label = "searchTabFg"
    )
    Row(
        modifier = modifier
            .fillMaxHeight()
            .clip(RoundedCornerShape(10.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = fg
        )
    }
}

@Composable
fun LearnerPerformanceHeroCard(
    totalAttempts: Int,
    averagePercent: Int,
    bestPercent: Int,
    passRatePercent: Int,
    passStreak: Int,
    trendAttempts: List<QuizAttempt>,
    onAttemptClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val headline = when {
        averagePercent >= 90 -> "Excellent standing"
        averagePercent >= 75 -> "Strong progress"
        averagePercent >= 50 -> "Steady momentum"
        else -> "Building consistency"
    }
    val extras = MaterialTheme.quzzyExtras

    GradientHeroCard(modifier = modifier, cornerRadius = 20.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                AnimatedScoreRing(
                    progress = averagePercent / 100f,
                    centerText = "$averagePercent%",
                    subLabel = "AVG",
                    size = 82.dp,
                    strokeWidth = 7.dp
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = headline,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )
                    Text(
                        text = "$totalAttempts completed • $passRatePercent% pass rate",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        HeroMiniPill(
                            icon = Icons.Rounded.EmojiEvents,
                            label = "Best $bestPercent%",
                            tint = extras.ringEnd
                        )
                        if (passStreak > 0) {
                            HeroMiniPill(
                                icon = Icons.Rounded.LocalFireDepartment,
                                label = "$passStreak streak",
                                tint = Color(0xFFFB923C)
                            )
                        }
                    }
                }
            }

            if (trendAttempts.size >= 2) {
                InteractiveScoreTrendCard(
                    trendAttempts = trendAttempts,
                    averagePercent = averagePercent,
                    onAttemptClick = onAttemptClick
                )
            }
        }
    }
}

@Composable
private fun HeroMiniPill(
    icon: ImageVector,
    label: String,
    tint: Color
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.16f)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun InteractiveScoreTrendCard(
    trendAttempts: List<QuizAttempt>,
    averagePercent: Int,
    onAttemptClick: (String) -> Unit
) {
    val extras = MaterialTheme.quzzyExtras
    val percentages = remember(trendAttempts) {
        trendAttempts.map { computePercentage(it.score, it.totalQuestions) }
    }
    var selectedIndex by remember(trendAttempts) { mutableStateOf<Int?>(null) }

    val latest = percentages.lastOrNull() ?: 0
    val deltaVsAvg = latest - averagePercent
    val isConsistent = percentages.distinct().size == 1
    val totalCorrect = remember(trendAttempts) { trendAttempts.sumOf { it.score } }
    val totalQuestions = remember(trendAttempts) { trendAttempts.sumOf { it.totalQuestions } }
    val minScore = percentages.minOrNull() ?: 0
    val maxScore = percentages.maxOrNull() ?: 0

    val (trendLabel, trendIcon, trendTint) = when {
        isConsistent && latest >= 50 -> Triple(
            "Consistent",
            Icons.Rounded.CheckCircle,
            Color(0xFF86EFAC)
        )
        deltaVsAvg >= 2 -> Triple(
            "+$deltaVsAvg% vs avg",
            Icons.AutoMirrored.Rounded.TrendingUp,
            Color(0xFF86EFAC)
        )
        deltaVsAvg <= -2 -> Triple(
            "$deltaVsAvg% vs avg",
            Icons.AutoMirrored.Rounded.TrendingDown,
            Color(0xFFFCD34D)
        )
        else -> Triple(
            "On average",
            Icons.AutoMirrored.Rounded.TrendingUp,
            extras.ringEnd
        )
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.11f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Header row + smart trend pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = extras.ringEnd,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Last ${trendAttempts.size} Quizzes",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.14f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = trendIcon,
                            contentDescription = null,
                            tint = trendTint,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = trendLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                            color = trendTint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Chart body: laser-aligned Y-axis labels, dashed pass line & tap overlays drawn directly with plot
            Column(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp)
                ) {
                    ScoreTrendSparkline(
                        values = percentages,
                        selectedIndex = selectedIndex,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Generous invisible tap columns aligned over the plot area (past 28.dp Y-axis)
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 28.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        trendAttempts.forEachIndexed { idx, attempt ->
                            val pct = percentages[idx]
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(8.dp))
                                    .semantics {
                                        contentDescription = "Inspect ${attempt.quizTitle}, $pct percent"
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        selectedIndex = if (selectedIndex == idx) null else idx
                                    }
                            )
                        }
                    }
                }

                // X-axis quiz & date labels aligned to the plot area
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 28.dp, end = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                        trendAttempts.forEachIndexed { idx, attempt ->
                            val isSelected = selectedIndex == idx
                            val shortTitle = attempt.quizTitle
                                .trim()
                                .split(" ")
                                .firstOrNull()
                                .orEmpty()
                                .ifBlank { "Quiz" }
                                .take(9)
                            val alignment = when {
                                trendAttempts.size == 2 && idx == 0 -> Alignment.Start
                                trendAttempts.size == 2 && idx == 1 -> Alignment.End
                                else -> Alignment.CenterHorizontally
                            }
                            Column(
                                horizontalAlignment = alignment,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        selectedIndex = if (selectedIndex == idx) null else idx
                                    }
                                    .padding(horizontal = 4.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = shortTitle,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = formatShortDate(attempt.submittedAt),
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = Color.White.copy(alpha = if (isSelected) 0.8f else 0.48f),
                                    maxLines = 1
                                )
                            }
                        }
                    }
            }

            // Interactive tooltip bar OR compact summary strip
            AnimatedContent(
                targetState = selectedIndex?.let { trendAttempts.getOrNull(it) },
                transitionSpec = {
                    (fadeIn(tween(180)) + expandVertically(tween(180))) togetherWith
                        (fadeOut(tween(120)) + shrinkVertically(tween(120)))
                },
                label = "trend_detail_bar"
            ) { selectedAttempt ->
                if (selectedAttempt != null) {
                    val pct = computePercentage(selectedAttempt.score, selectedAttempt.totalQuestions)
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onAttemptClick(selectedAttempt.id) },
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.18f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = selectedAttempt.quizTitle.ifBlank { "Untitled Quiz" },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val shiftLabel = ExamShift.fromName(selectedAttempt.shift)
                                    .takeIf { it != ExamShift.UNASSIGNED }?.label
                                val metaText = buildString {
                                    append("${selectedAttempt.score}/${selectedAttempt.totalQuestions} ($pct%)")
                                    append(" • ")
                                    append(formatShortDate(selectedAttempt.submittedAt))
                                    if (shiftLabel != null) {
                                        append(" • ")
                                        append(shiftLabel)
                                    }
                                }
                                Text(
                                    text = metaText,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.78f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White.copy(alpha = 0.92f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = "Review",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                        contentDescription = "Review attempt",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(11.dp)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.08f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$totalCorrect/$totalQuestions correct • Range $minScore%–$maxScore%",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = Color.White.copy(alpha = 0.78f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.TouchApp,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.62f),
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = "Tap point",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Color.White.copy(alpha = 0.62f)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreTrendSparkline(
    values: List<Int>,
    selectedIndex: Int?,
    modifier: Modifier = Modifier
) {
    val startColor = MaterialTheme.quzzyExtras.ringStart
    val endColor = MaterialTheme.quzzyExtras.ringEnd
    val textMeasurer = rememberTextMeasurer()
    val valueLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 10.sp,
        fontWeight = FontWeight.SemiBold
    )
    val axisLabelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 9.sp,
        fontWeight = FontWeight.Medium
    )

    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val axisW = 28.dp.toPx()
        val padRight = 18.dp.toPx()
        val padLeft = axisW + 18.dp.toPx()
        val padTop = 18.dp.toPx()
        val padBottom = 10.dp.toPx()
        val chartW = (size.width - padLeft - padRight).coerceAtLeast(1f)
        val chartH = (size.height - padTop - padBottom).coerceAtLeast(1f)
        val stepX = chartW / (values.size - 1)

        // Subtle horizontal guides (100%, 50% dashed pass mark, 0%)
        val y100 = padTop
        val y50 = padTop + chartH * 0.5f
        val y0 = padTop + chartH

        // Laser-aligned Y-axis tick labels centered vertically on each gridline
        listOf(
            Triple("100", y100, 0.55f),
            Triple("50", y50, 0.78f),
            Triple("0", y0, 0.48f)
        ).forEach { (text, yPos, alpha) ->
            val measured = textMeasurer.measure(
                text = text,
                style = axisLabelStyle.copy(color = Color.White.copy(alpha = alpha))
            )
            drawText(
                textLayoutResult = measured,
                topLeft = Offset(
                    x = (axisW - 6.dp.toPx() - measured.size.width).coerceAtLeast(0f),
                    y = (yPos - measured.size.height / 2f).coerceIn(0f, (size.height - measured.size.height).coerceAtLeast(0f))
                )
            )
        }

        drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = Offset(axisW, y100),
            end = Offset(size.width, y100),
            strokeWidth = 1.dp.toPx()
        )
        drawLine(
            color = Color.White.copy(alpha = 0.34f),
            start = Offset(axisW, y50),
            end = Offset(size.width, y50),
            strokeWidth = 1.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
        )
        // Tiny "pass" caption sitting cleanly just BELOW the 50% dashed line (zero overlap)
        val passMeasured = textMeasurer.measure(
            text = "pass",
            style = axisLabelStyle.copy(fontSize = 8.sp, color = Color.White.copy(alpha = 0.5f))
        )
        drawText(
            textLayoutResult = passMeasured,
            topLeft = Offset(
                x = (size.width - passMeasured.size.width - 2.dp.toPx()).coerceAtLeast(axisW),
                y = (y50 + 3.dp.toPx()).coerceAtMost((y0 - passMeasured.size.height).coerceAtLeast(y50))
            )
        )
        drawLine(
            color = Color.White.copy(alpha = 0.14f),
            start = Offset(axisW, y0),
            end = Offset(size.width, y0),
            strokeWidth = 1.dp.toPx()
        )

        val points = values.mapIndexed { index, v ->
            val ratio = (v.coerceIn(0, 100)) / 100f
            Offset(
                x = padLeft + index * stepX,
                y = padTop + (1f - ratio) * chartH
            )
        }

        val linePath = Path().apply {
            moveTo(points.first().x, points.first().y)
            for (i in 1 until points.size) {
                lineTo(points[i].x, points[i].y)
            }
        }

        val fillPath = Path().apply {
            addPath(linePath)
            lineTo(points.last().x, y0)
            lineTo(points.first().x, y0)
            close()
        }

        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(startColor.copy(alpha = 0.28f), Color.Transparent),
                startY = padTop,
                endY = y0
            )
        )
        drawPath(
            path = linePath,
            brush = Brush.horizontalGradient(listOf(startColor, endColor)),
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        points.forEachIndexed { idx, pt ->
            val isSelected = selectedIndex == idx
            val isLatest = idx == points.lastIndex
            val labelText = "${values[idx]}%"
            val labelColor = when {
                isSelected -> Color.White
                isLatest -> endColor
                else -> Color.White.copy(alpha = 0.8f)
            }
            val measured = textMeasurer.measure(
                text = labelText,
                style = valueLabelStyle.copy(color = labelColor)
            )
            val textX = (pt.x - measured.size.width / 2f)
                .coerceIn(0f, (size.width - measured.size.width).coerceAtLeast(0f))
            val textY = (pt.y - measured.size.height - 6.dp.toPx())
                .coerceAtLeast(0f)
            drawText(textLayoutResult = measured, topLeft = Offset(textX, textY))

            if (isSelected) {
                // Vertical subtle guide line from selected point down to 0%
                drawLine(
                    color = Color.White.copy(alpha = 0.28f),
                    start = Offset(pt.x, pt.y),
                    end = Offset(pt.x, y0),
                    strokeWidth = 1.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(6f, 6f), 0f)
                )
                drawCircle(
                    color = Color.White.copy(alpha = 0.26f),
                    radius = 10.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = startColor,
                    radius = 2.5.dp.toPx(),
                    center = pt
                )
            } else {
                val dotColor = if (isLatest) endColor else Color.White.copy(alpha = 0.92f)
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = 6.dp.toPx(),
                    center = pt
                )
                drawCircle(
                    color = dotColor,
                    radius = 3.5.dp.toPx(),
                    center = pt
                )
            }
        }
    }
}

@Composable
fun SavedAdminsCarousel(
    adminIds: List<String>,
    pinnedAdminIds: Set<String>,
    onAdminClick: (String) -> Unit,
    onTogglePinClick: (String) -> Unit,
    onRemoveClick: (String) -> Unit,
    onClearAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Saved Admins",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Clear all",
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClearAllClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            adminIds.forEach { adminId ->
                val isPinned = adminId in pinnedAdminIds
                SavedAdminCard(
                    adminId = adminId,
                    isPinned = isPinned,
                    onClick = { onAdminClick(adminId) },
                    onTogglePinClick = { onTogglePinClick(adminId) },
                    onRemoveClick = { onRemoveClick(adminId) }
                )
            }
        }
    }
}

@Composable
private fun SavedAdminCard(
    adminId: String,
    isPinned: Boolean,
    onClick: () -> Unit,
    onTogglePinClick: () -> Unit,
    onRemoveClick: () -> Unit
) {
    val extras = MaterialTheme.quzzyExtras
    val badgeColor = if (isPinned) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.secondary
    }
    Card(
        modifier = Modifier
            .width(180.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            1.dp,
            if (isPinned) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f) else extras.cardBorder
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (extras.isDark) 0.dp else 2.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(
                        if (isPinned) MaterialTheme.colorScheme.primary
                        else badgeColor.copy(alpha = 0.35f)
                    )
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(badgeColor.copy(alpha = if (extras.isDark) 0.2f else 0.1f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Badge,
                            contentDescription = null,
                            tint = badgeColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onTogglePinClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = if (isPinned) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder,
                                contentDescription = if (isPinned) "Unpin $adminId" else "Pin $adminId",
                                tint = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        IconButton(
                            onClick = onRemoveClick,
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Remove $adminId",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = adminId,
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isPinned) "Pinned • Browse" else "Tap to browse",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun AchievementBadgesStrip(
    badges: List<LearnerBadge>,
    modifier: Modifier = Modifier
) {
    val unlockedCount = badges.count { it.unlocked }
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Achievements",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f)
            ) {
                Text(
                    text = "$unlockedCount / ${badges.size}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            badges.forEach { badge ->
                AchievementBadgeCard(badge = badge)
            }
        }
    }
}

@Composable
private fun AchievementBadgeCard(badge: LearnerBadge) {
    val extras = MaterialTheme.quzzyExtras
    val (icon, accent) = when (badge.id) {
        "first" -> Icons.Rounded.PlayCircle to MaterialTheme.colorScheme.primary
        "high" -> Icons.Rounded.Star to MaterialTheme.colorScheme.primary
        "perfect" -> Icons.Rounded.WorkspacePremium to extras.success
        "streak" -> Icons.Rounded.LocalFireDepartment to extras.warning
        else -> Icons.Rounded.Explore to MaterialTheme.colorScheme.secondary
    }

    Card(
        modifier = Modifier.width(126.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (badge.unlocked) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
            }
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (badge.unlocked) accent.copy(alpha = 0.42f) else extras.cardBorder
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        if (badge.unlocked) accent.copy(alpha = if (extras.isDark) 0.18f else 0.1f)
                        else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.06f)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (badge.unlocked) icon else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (badge.unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
            Text(
                text = badge.title,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = if (badge.unlocked) MaterialTheme.colorScheme.onSurface
                else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = badge.progressLabel,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = if (badge.unlocked) accent else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun RecentResultsSection(
    attempts: List<QuizAttempt>,
    onAttemptClick: (String) -> Unit,
    onSeeAllClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Recent Results",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onSeeAllClick)
                    .padding(horizontal = 6.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "See all",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            attempts.forEach { attempt ->
                RecentResultRow(
                    attempt = attempt,
                    onClick = { onAttemptClick(attempt.id) }
                )
            }
        }
    }
}

@Composable
private fun RecentResultRow(
    attempt: QuizAttempt,
    onClick: () -> Unit
) {
    val pct = if (attempt.totalQuestions > 0) {
        computePercentage(attempt.score, attempt.totalQuestions)
    } else {
        0
    }
    val passed = pct >= 50
    val accent = if (passed) MaterialTheme.quzzyExtras.success else MaterialTheme.colorScheme.error
    val bg = if (passed) MaterialTheme.quzzyExtras.successContainer else MaterialTheme.colorScheme.errorContainer
    val shiftLabel = ExamShift.fromName(attempt.shift).takeIf { it != ExamShift.UNASSIGNED }?.label

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.quzzyExtras.cardBorder),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (MaterialTheme.quzzyExtras.isDark) 0.dp else 1.5.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "$pct%",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = attempt.quizTitle.ifBlank { "Quiz" },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val shortDate = if (attempt.submittedAt > 0L) {
                    formatTimestamp(attempt.submittedAt).substringBefore(" 20")
                } else {
                    ""
                }
                val shortShift = shiftLabel?.removeSuffix(" Shift")
                val meta = buildString {
                    append("${attempt.score}/${attempt.totalQuestions}")
                    if (!shortShift.isNullOrBlank()) append(" • $shortShift")
                    if (shortDate.isNotBlank()) append(" • $shortDate")
                }
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
            ) {
                Text(
                    text = "Review",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
        }
    }
}

@Composable
fun CollapsibleHowItWorksCard(
    expanded: Boolean,
    onToggleExpanded: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        border = if (expanded) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.38f))
        } else {
            BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
        },
        colors = CardDefaults.cardColors(
            containerColor = if (expanded) {
                MaterialTheme.colorScheme.surface
            } else {
                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            }
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = if (expanded && !MaterialTheme.quzzyExtras.isDark) 2.dp else 0.dp
        )
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpanded)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.HelpOutline,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = "How Quzzy Works",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier.padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GuideStepRow("1", "Search by Admin ID to browse all live quizzes, or switch to Quiz ID to jump straight in.")
                    GuideStepRow("2", "Pick your exam shift and enter the Quiz ID code shared by your admin to unlock.")
                    GuideStepRow("3", "Finish once, track your streak & badges, and review every question & answer.")
                }
            }
        }
    }
}

@Composable
private fun GuideStepRow(number: String, text: String) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.size(22.dp),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun NewLearnerWelcomeCard(modifier: Modifier = Modifier) {
    GradientHeroCard(modifier = modifier, cornerRadius = 22.dp) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = MaterialTheme.quzzyExtras.ringEnd,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ready for your first quiz?",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
            }
            Text(
                text = "Enter your Admin ID above to explore their live tests, or switch to Quiz ID to jump right into a test.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}
