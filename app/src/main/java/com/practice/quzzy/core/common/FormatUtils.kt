package com.practice.quzzy.core.common

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatTimestamp(epochMillis: Long): String {
    if (epochMillis <= 0L) return "Unknown date"
    val formatter = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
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
