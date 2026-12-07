package com.dailyshare.app.features.family_group.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.auth.domain.usecases.LogoutUseCase
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.usecases.ChangeMemberRoleUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetActiveFamilyIdUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import com.dailyshare.app.features.family_group.domain.usecases.InviteMemberUseCase
import com.dailyshare.app.features.family_group.domain.usecases.ToggleMemberSharingUseCase
import com.dailyshare.app.features.timeline.domain.usecases.ClearTimelineCacheUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FamilyGroupViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getActiveFamilyId: GetActiveFamilyIdUseCase,
    private val getFamily: GetFamilyUseCase,
    private val inviteMember: InviteMemberUseCase,
    private val toggleMemberSharing: ToggleMemberSharingUseCase,
    private val changeMemberRole: ChangeMemberRoleUseCase,
    private val clearTimelineCache: ClearTimelineCacheUseCase,
    private val logoutUseCase: LogoutUseCase,
) : ViewModel() {

    // The tab routes carry no argument, so fall back to the user's active family.
    private var familyId: String? = savedStateHandle.get<String>(FAMILY_ID_ARG)

    private val _uiState = MutableStateFlow<FamilyGroupUiState>(FamilyGroupUiState.Loading)
    val uiState: StateFlow<FamilyGroupUiState> = _uiState.asStateFlow()

    // One-off messages for snackbars (invite sent, errors on actions).
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadFamily()
    }

    fun loadFamily(showLoading: Boolean = true) {
        viewModelScope.launch {
            if (showLoading) _uiState.value = FamilyGroupUiState.Loading
            val id = familyId
                ?: getActiveFamilyId().getOrElse { return@launch showError(it) }.also { familyId = it }
            getFamily(id).fold(
                onSuccess = { _uiState.value = FamilyGroupUiState.Success(it) },
                onFailure = { showError(it) },
            )
        }
    }

    fun onInviteMember(email: String) {
        val id = familyId ?: return
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            inviteMember(id, email).fold(
                onSuccess = { _messages.emit("Invitation sent") },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun onToggleSharing(member: FamilyMember, enabled: Boolean) {
        val id = familyId ?: return
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            toggleMemberSharing(id, member.userId, enabled).fold(
                onSuccess = { loadFamily(showLoading = false) },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun onChangeRole(member: FamilyMember, role: FamilyRole) {
        val id = familyId ?: return
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            changeMemberRole(id, member.userId, role).fold(
                onSuccess = { loadFamily(showLoading = false) },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun logout(onComplete: () -> Unit) {
        viewModelScope.launch {
            clearTimelineCache()
            logoutUseCase()
            onComplete()
        }
    }

    private fun showError(error: Throwable) {
        _uiState.value = FamilyGroupUiState.Error(error.message ?: GENERIC_ERROR)
    }

    // Client-side guard for UX only; the server enforces the real permission (403).
    private fun isCurrentUserLeader(): Boolean =
        (_uiState.value as? FamilyGroupUiState.Success)?.family?.isLeader == true

    companion object {
        const val FAMILY_ID_ARG = "familyId"
        private const val GENERIC_ERROR = "Algo salió mal. Inténtalo de nuevo."
    }
}
