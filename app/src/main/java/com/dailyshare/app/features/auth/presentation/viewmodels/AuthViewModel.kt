package com.dailyshare.app.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.core.hardware.notifications.domain.usecases.SyncFcmTokenUseCase
import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.usecases.RegisterUseCase
import com.dailyshare.app.features.auth.domain.usecases.SignInUseCase
import com.dailyshare.app.features.auth.presentation.screens.AuthUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val signInUseCase: SignInUseCase,
    private val registerUseCase: RegisterUseCase,
    private val syncFcmToken: SyncFcmTokenUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUIState())
    val uiState: StateFlow<AuthUIState> = _uiState.asStateFlow()

    fun onFullNameChange(value: String) = _uiState.update { it.copy(fullName = value, errorMessage = null) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, errorMessage = null) }
    fun onPasswordChange(value: String) = _uiState.update { it.copy(password = value, errorMessage = null) }
    fun togglePasswordVisibility() = _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    fun toggleAcceptedTerms(checked: Boolean) = _uiState.update { it.copy(acceptedTerms = checked, errorMessage = null) }

    /** Called by the screen right after it navigates, so returning with "back" doesn't re-trigger it. */
    fun onAuthNavigationHandled() = _uiState.update { it.copy(authNavigationHandled = true) }

    fun signIn() {
        val current = _uiState.value
        executeAuthAction { signInUseCase(current.email, current.password) }
    }

    fun register(role: String = "member") {
        val current = _uiState.value
        val apiRole = if (role.equals("FAMILY_ADMIN", ignoreCase = true) || role.equals("leader", ignoreCase = true)) {
            "leader"
        } else {
            "member"
        }
        executeAuthAction {
            registerUseCase(
                displayName = current.fullName,
                email = current.email,
                password = current.password,
                acceptedTerms = current.acceptedTerms,
                role = apiRole
            )
        }
    }

    private fun executeAuthAction(action: suspend () -> Result<UserSession>) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            action()
                .onSuccess { session ->
                    _uiState.update { it.copy(isLoading = false, session = session) }
                    launch { syncFcmToken() }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Authentication failed."
                        )
                    }
                }
        }
    }
}
