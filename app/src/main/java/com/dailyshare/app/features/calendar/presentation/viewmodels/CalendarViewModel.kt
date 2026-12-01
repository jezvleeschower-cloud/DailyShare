package com.dailyshare.app.features.calendar.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.calendar.domain.usecases.GetDaySummaryUseCase
import com.dailyshare.app.features.calendar.domain.usecases.GetMonthActivityUseCase
import com.dailyshare.app.features.calendar.presentation.screens.CalendarUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    private val getMonthActivityUseCase: GetMonthActivityUseCase,
    private val getDaySummaryUseCase: GetDaySummaryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalendarUIState())
    val uiState: StateFlow<CalendarUIState> = _uiState.asStateFlow()

    init {
        loadMonthActivity()
    }

    fun navigateMonth(offset: Int) {
        val current = _uiState.value
        var newMonth = current.month + offset
        var newYear = current.year
        when {
            newMonth > 12 -> { newMonth = 1; newYear++ }
            newMonth < 1  -> { newMonth = 12; newYear-- }
        }
        _uiState.update { it.copy(year = newYear, month = newMonth, activityDays = emptyList()) }
        loadMonthActivity()
    }

    fun selectDay(date: String) {
        _uiState.update { it.copy(selectedDate = date, isBottomSheetVisible = true, daySummary = null) }
        loadDaySummary(date)
    }

    fun dismissBottomSheet() = _uiState.update { it.copy(isBottomSheetVisible = false) }

    private fun loadMonthActivity() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingMonth = true, errorMessage = null) }
            getMonthActivityUseCase(current.year, current.month)
                .onSuccess { calMonth ->
                    _uiState.update { it.copy(isLoadingMonth = false, activityDays = calMonth.days) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isLoadingMonth = false, errorMessage = error.message ?: "Could not load calendar.")
                    }
                }
        }
    }

    private fun loadDaySummary(date: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoadingDay = true) }
            getDaySummaryUseCase(date)
                .onSuccess { summary ->
                    _uiState.update { it.copy(isLoadingDay = false, daySummary = summary) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoadingDay = false) }
                }
        }
    }
}
