package com.dailyshare.app.features.calendar.presentation.screens

import com.dailyshare.app.features.calendar.domain.entities.CalendarDay
import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import java.time.LocalDate

data class CalendarUIState(
    val year: Int = LocalDate.now().year,
    val month: Int = LocalDate.now().monthValue,
    val selectedDate: String = LocalDate.now().toString(),
    val activityDays: List<CalendarDay> = emptyList(),
    val daySummary: DaySummary? = null,
    val isLoadingMonth: Boolean = false,
    val isLoadingDay: Boolean = false,
    val errorMessage: String? = null,
    val isBottomSheetVisible: Boolean = false
)
