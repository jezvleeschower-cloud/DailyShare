package com.dailyshare.app.features.timeline.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.auth.domain.usecases.LogoutUseCase
import com.dailyshare.app.features.timeline.domain.usecases.DeleteEntryUseCase
import com.dailyshare.app.features.timeline.domain.usecases.GetTimelineEntriesUseCase
import com.dailyshare.app.features.timeline.domain.usecases.UpdateEntryUseCase
import com.dailyshare.app.features.timeline.presentation.screens.TimelineUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimelineViewModel @Inject constructor(
    private val getTimelineEntriesUseCase: GetTimelineEntriesUseCase,
    private val updateEntryUseCase: UpdateEntryUseCase,
    private val deleteEntryUseCase: DeleteEntryUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimelineUIState())
    val uiState: StateFlow<TimelineUIState> = _uiState.asStateFlow()

    init {
        loadEntries()
    }

    fun selectDate(date: String) {
        _uiState.update { it.copy(selectedDate = date, errorMessage = null) }
        loadEntries()
    }

    fun logout() {
        logoutUseCase()
    }

    fun updateEntry(entryId: String, title: String, content: String?, visibility: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            updateEntryUseCase(entryId, title, content, visibility)
                .onSuccess {
                    loadEntries()
                    onDone()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    fun deleteEntry(entryId: String, onDone: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            deleteEntryUseCase(entryId)
                .onSuccess {
                    loadEntries()
                    onDone()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    fun loadEntries() {
        val date = _uiState.value.selectedDate
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getTimelineEntriesUseCase(date)
                .onSuccess { entries ->
                    _uiState.update { it.copy(isLoading = false, entries = entries) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Could not load entries."
                        )
                    }
                }
        }
    }
}
