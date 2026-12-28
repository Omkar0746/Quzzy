package com.practice.quzzy.domain.model

enum class ExamShift(val label: String, val timeRange: String) {
    MORNING("Morning Shift", "09:00 AM - 12:00 PM"),
    AFTERNOON("Afternoon Shift", "01:00 PM - 04:00 PM"),
    EVENING("Evening Shift", "05:00 PM - 08:00 PM"),
    UNASSIGNED("Unassigned", "Anytime");

    companion object {
        val assignableEntries: List<ExamShift> = listOf(MORNING, AFTERNOON, EVENING)

        fun fromName(raw: String?): ExamShift {
            val normalized = raw?.trim().orEmpty()
            return entries.firstOrNull {
                it.name.equals(normalized, ignoreCase = true) ||
                    it.label.equals(normalized, ignoreCase = true)
            } ?: UNASSIGNED
        }
    }
}
