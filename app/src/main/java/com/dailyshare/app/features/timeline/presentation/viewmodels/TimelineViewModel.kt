package com.dailyshare.app.features.timeline.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.auth.domain.usecases.GetCurrentUserNameUseCase
import com.dailyshare.app.features.auth.domain.usecases.LogoutUseCase
import com.dailyshare.app.features.timeline.domain.usecases.ClearTimelineCacheUseCase
import com.dailyshare.app.features.timeline.domain.usecases.GetTimelineEntriesUseCase
import com.dailyshare.app.features.timeline.presentation.screens.TimelineUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val getTimelineEntriesUseCase: GetTimelineEntriesUseCase,
    private val clearTimelineCacheUseCase: ClearTimelineCacheUseCase,
    private val logoutUseCase: LogoutUseCase,
    getCurrentUserNameUseCase: GetCurrentUserNameUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUIState(userName = getCurrentUserNameUseCase()))
    val uiState: StateFlow<TimelineUIState> = _uiState.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadEntries()
    }

    fun selectDate(date: String) {
        if (date == _uiState.value.selectedDate) return
        // Clear the previous day's posts so they never flash under the new date.
        _uiState.update { it.copy(selectedDate = date, entries = emptyList(), errorMessage = null) }
        loadEntries()
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            clearTimelineCacheUseCase()
            logoutUseCase()
            onComplete()
        }
    }

    fun loadEntries() {
        val date = _uiState.value.selectedDate
        // Cancel any in-flight request so a slow response for an older date
        // can't overwrite the entries of the day currently selected.
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getTimelineEntriesUseCase(date)
                .onSuccess { entries ->
                    _uiState.update { it.copy(isLoading = false, entries = entries) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudieron cargar las entradas."
                        )
                    }
                }
        }
    }
}
