package com.dailyshare.app.features.timeline.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.dailyshare.app.features.timeline.domain.usecases.GetTimelineEntriesUseCase
import com.dailyshare.app.features.timeline.presentation.screens.TimelineUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val getTimelineEntriesUseCase: GetTimelineEntriesUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(TimelineUIState())
    val uiState: StateFlow<TimelineUIState> = _uiState.asStateFlow()
}
