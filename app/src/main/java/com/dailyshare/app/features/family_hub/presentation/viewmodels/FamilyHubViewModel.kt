package com.dailyshare.app.features.family_hub.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.family_group.domain.usecases.GetActiveFamilyIdUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import com.dailyshare.app.features.family_hub.domain.entities.HubTask
import com.dailyshare.app.features.family_hub.domain.usecases.GetFamilyHubUseCase
import com.dailyshare.app.features.family_hub.domain.usecases.SetTaskCompletedUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class FamilyHubViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getActiveFamilyId: GetActiveFamilyIdUseCase,
    private val getFamilyHub: GetFamilyHubUseCase,
    private val getFamily: GetFamilyUseCase,
    private val setTaskCompleted: SetTaskCompletedUseCase,
) : ViewModel() {

    // The tab routes carry no argument, so fall back to the user's active family.
    private var familyId: String? = savedStateHandle.get<String>(FAMILY_ID_ARG)
    private val today: String = formatDate(Date())

    private val _uiState = MutableStateFlow<FamilyHubUiState>(FamilyHubUiState.Loading)
    val uiState: StateFlow<FamilyHubUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var refreshJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    /** Reloads the visible day (e.g. after coming back from publishing). */
    fun refresh() {
        if (_uiState.value is FamilyHubUiState.Success) refreshHub() else load()
    }

    fun onSelectMember(memberId: String?) {
        updateSuccess { it.copy(selectedMemberId = memberId) }
        refreshHub()
    }

    // Moves the visible day forward or backward and reloads the feed.
    fun onShiftDate(days: Int) {
        val current = _uiState.value as? FamilyHubUiState.Success ?: return
        val parsed = SimpleDateFormat(DATE_PATTERN, Locale.US).parse(current.date) ?: return
        val shifted = Calendar.getInstance().apply {
            time = parsed
            add(Calendar.DAY_OF_MONTH, days)
        }.time
        updateSuccess { it.copy(date = formatDate(shifted)) }
        refreshHub()
    }

    // The server enforces who may complete a task (403 is shown as a message).
    fun onToggleTask(task: HubTask, completed: Boolean) {
        val id = familyId ?: return
        viewModelScope.launch {
            setTaskCompleted(id, task.id, completed).fold(
                onSuccess = { refreshHub() },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = FamilyHubUiState.Loading
            val id = familyId
                ?: getActiveFamilyId().getOrElse { return@launch showError(it) }.also { familyId = it }
            val members = getFamily(id)
                .getOrElse { return@launch showError(it) }
                .members
            val hub = getFamilyHub(id, today, null)
                .getOrElse { return@launch showError(it) }
            _uiState.value = FamilyHubUiState.Success(
                date = today,
                hub = hub,
                members = members,
                selectedMemberId = null,
            )
        }
    }

    // Cancels the previous request so a slow response can't overwrite a newer filter or day.
    private fun refreshHub() {
        val id = familyId ?: return
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val current = _uiState.value as? FamilyHubUiState.Success ?: return@launch
            getFamilyHub(id, current.date, current.selectedMemberId).fold(
                onSuccess = { hub -> updateSuccess { it.copy(hub = hub) } },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    private fun showError(error: Throwable) {
        _uiState.value = FamilyHubUiState.Error(error.message ?: GENERIC_ERROR)
    }

    private fun updateSuccess(transform: (FamilyHubUiState.Success) -> FamilyHubUiState.Success) {
        _uiState.update { if (it is FamilyHubUiState.Success) transform(it) else it }
    }

    private fun formatDate(date: Date): String = SimpleDateFormat(DATE_PATTERN, Locale.US).format(date)

    companion object {
        const val FAMILY_ID_ARG = "familyId"
        private const val DATE_PATTERN = "yyyy-MM-dd"
        private const val GENERIC_ERROR = "Algo salió mal. Inténtalo de nuevo."
    }
}
