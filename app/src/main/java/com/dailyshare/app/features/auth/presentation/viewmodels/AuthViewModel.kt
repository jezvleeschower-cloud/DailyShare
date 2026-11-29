package com.dailyshare.app.features.auth.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import com.dailyshare.app.features.auth.presentation.screens.AuthUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(AuthUIState())
    val uiState: StateFlow<AuthUIState> = _uiState.asStateFlow()
}
