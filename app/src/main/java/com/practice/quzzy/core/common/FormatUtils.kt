package com.practice.quzzy.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

fun formatTimestamp(epochMillis: Long): String {
    if (epochMillis <= 0L) return "Unknown date"
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

fun formatShortDate(epochMillis: Long): String {
    if (epochMillis <= 0L) return "—"
    val formatter = SimpleDateFormat("dd MMM", Locale.getDefault())
    return formatter.format(Date(epochMillis))
}

fun formatTimer(totalSeconds: Int): String {
    val safeSeconds = totalSeconds.coerceAtLeast(0)
    val minutes = safeSeconds / 60
    val seconds = safeSeconds % 60
    return String.format(Locale.US, "%02d:%02d", minutes, seconds)
}

fun formatQuestionCount(count: Int): String =
    if (count == 1) "1 question" else "$count questions"

fun formatAttemptCount(count: Int): String =
    if (count == 1) "1 attempt" else "$count attempts"

fun formatUnansweredCount(count: Int): String =
    if (count == 1) "1 unanswered question" else "$count unanswered questions"

fun computePercentage(score: Int, total: Int): Int {
    if (total <= 0) return 0
    return ((score.toDouble() * 100.0) / total.toDouble()).roundToInt().coerceIn(0, 100)
}
