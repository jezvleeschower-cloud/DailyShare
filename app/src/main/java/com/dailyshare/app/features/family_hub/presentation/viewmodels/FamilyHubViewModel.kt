package com.dailyshare.app.features.family_hub.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import java.util.Date
import java.util.Locale
import javax.inject.Inject

@HiltViewModel
class FamilyHubViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getFamilyHub: GetFamilyHubUseCase,
    private val getFamily: GetFamilyUseCase,
    private val setTaskCompleted: SetTaskCompletedUseCase,
) : ViewModel() {

    // Provided by the navigation route argument "familyId" (see Screen.kt).
    private val familyId: String = checkNotNull(savedStateHandle[FAMILY_ID_ARG])
    private val date: String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    private val _uiState = MutableStateFlow<FamilyHubUiState>(FamilyHubUiState.Loading)
    val uiState: StateFlow<FamilyHubUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private var refreshJob: Job? = null

    init {
        load()
    }

    fun retry() = load()

    fun onSelectMember(memberId: String?) {
        updateSuccess { it.copy(selectedMemberId = memberId) }
        refreshHub()
    }

    // The server enforces who may complete a task (403 is shown as a message).
    fun onToggleTask(task: HubTask, completed: Boolean) {
        viewModelScope.launch {
            setTaskCompleted(familyId, task.id, completed).fold(
                onSuccess = { refreshHub() },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    private fun load() {
        viewModelScope.launch {
            _uiState.value = FamilyHubUiState.Loading
            val members = getFamily(familyId)
                .getOrElse { return@launch showError(it) }
                .members
            val hub = getFamilyHub(familyId, date, null)
                .getOrElse { return@launch showError(it) }
            _uiState.value = FamilyHubUiState.Success(
                date = date,
                hub = hub,
                members = members,
                selectedMemberId = null,
            )
        }
    }

    // Cancels the previous request so a slow response can't overwrite a newer filter.
    private fun refreshHub() {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            val current = _uiState.value as? FamilyHubUiState.Success ?: return@launch
            getFamilyHub(familyId, current.date, current.selectedMemberId).fold(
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

    companion object {
        const val FAMILY_ID_ARG = "familyId"
        private const val GENERIC_ERROR = "Something went wrong"
    }
}
