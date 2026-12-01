package com.dailyshare.app.features.calendar.domain.entities

data class CalendarDay(
    val date: String,           // "YYYY-MM-DD"
    val hasPhoto: Boolean = false,
    val hasAudio: Boolean = false,
    val hasReminder: Boolean = false
) {
    val hasActivity: Boolean get() = hasPhoto || hasAudio || hasReminder
}

data class CalendarMonth(
    val year: Int,
    val month: Int,
    val days: List<CalendarDay>
)
