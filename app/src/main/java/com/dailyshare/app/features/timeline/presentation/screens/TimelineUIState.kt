package com.dailyshare.app.features.timeline.presentation.screens

import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry

data class TimelineUIState(
    val selectedDate: String = "2026-11-25",
    val entries: List<TimelineEntry> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)
