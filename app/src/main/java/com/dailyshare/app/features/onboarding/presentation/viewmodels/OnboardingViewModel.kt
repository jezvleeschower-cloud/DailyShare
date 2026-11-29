package com.dailyshare.app.features.onboarding.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.onboarding.domain.entities.AccountRole
import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily
import com.dailyshare.app.features.onboarding.domain.usecases.CreateFamilyUseCase
import com.dailyshare.app.features.onboarding.domain.usecases.JoinFamilyUseCase
import com.dailyshare.app.features.onboarding.presentation.screens.OnboardingUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val createFamilyUseCase: CreateFamilyUseCase,
    private val joinFamilyUseCase: JoinFamilyUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUIState())
    val uiState: StateFlow<OnboardingUIState> = _uiState.asStateFlow()

    fun selectRole(role: AccountRole) = _uiState.update {
        it.copy(selectedRole = role, errorMessage = null)
    }

    fun onFamilyNameChange(value: String) = _uiState.update {
        it.copy(familyName = value, errorMessage = null)
    }

    fun onInviteCodeChange(value: String) = _uiState.update {
        it.copy(inviteCode = value, errorMessage = null)
    }

    fun createFamily() {
        val current = _uiState.value
        executeOnboardingAction { createFamilyUseCase(current.familyName) }
    }

    fun joinFamily() {
        val current = _uiState.value
        executeOnboardingAction { joinFamilyUseCase(current.inviteCode) }
    }

    private fun executeOnboardingAction(action: suspend () -> Result<OnboardingFamily>) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            action()
                .onSuccess { family ->
                    _uiState.update { it.copy(isLoading = false, completedFamily = family) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unable to complete family setup."
                        )
                    }
                }
        }
    }
}
