package com.dailyshare.app.features.family_group.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.usecases.ChangeMemberRoleUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import com.dailyshare.app.features.family_group.domain.usecases.InviteMemberUseCase
import com.dailyshare.app.features.family_group.domain.usecases.ToggleMemberSharingUseCase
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
    private val getFamily: GetFamilyUseCase,
    private val inviteMember: InviteMemberUseCase,
    private val toggleMemberSharing: ToggleMemberSharingUseCase,
    private val changeMemberRole: ChangeMemberRoleUseCase,
) : ViewModel() {

    // Provided by the navigation route argument "familyId" (see Screen.kt).
    private val familyId: String = checkNotNull(savedStateHandle[FAMILY_ID_ARG])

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
            getFamily(familyId).fold(
                onSuccess = { _uiState.value = FamilyGroupUiState.Success(it) },
                onFailure = { _uiState.value = FamilyGroupUiState.Error(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun onInviteMember(email: String) {
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            inviteMember(familyId, email).fold(
                onSuccess = { _messages.emit("Invitation sent") },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun onToggleSharing(member: FamilyMember, enabled: Boolean) {
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            toggleMemberSharing(familyId, member.userId, enabled).fold(
                onSuccess = { loadFamily(showLoading = false) },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    fun onChangeRole(member: FamilyMember, role: FamilyRole) {
        if (!isCurrentUserLeader()) return
        viewModelScope.launch {
            changeMemberRole(familyId, member.userId, role).fold(
                onSuccess = { loadFamily(showLoading = false) },
                onFailure = { _messages.emit(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    // Client-side guard for UX only; the server enforces the real permission (403).
    private fun isCurrentUserLeader(): Boolean =
        (_uiState.value as? FamilyGroupUiState.Success)?.family?.isLeader == true

    companion object {
        const val FAMILY_ID_ARG = "familyId"
        private const val GENERIC_ERROR = "Something went wrong"
    }
}
