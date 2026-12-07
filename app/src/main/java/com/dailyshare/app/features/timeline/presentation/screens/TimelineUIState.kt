package com.dailyshare.app.features.timeline.presentation.screens

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter

data class TimelineUIState(
    val selectedDate: String = LocalDate.now().format(DateTimeFormatter.ISO_LOCAL_DATE),
    val userName: String = "",
    val entries: List<TimelineEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
