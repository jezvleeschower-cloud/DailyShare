package com.dailyshare.app.features.calendar.presentation.screens

data class CalendarUIState(
    val year: Int = 2026,
    val month: Int = 11,
    val selectedDay: Int = 25,
    val isLoading: Boolean = false
)
