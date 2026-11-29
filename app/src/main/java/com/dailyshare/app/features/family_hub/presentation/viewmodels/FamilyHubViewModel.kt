package com.dailyshare.app.features.family_hub.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.dailyshare.app.features.family_hub.presentation.screens.FamilyHubUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class FamilyHubViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(FamilyHubUIState())
    val uiState: StateFlow<FamilyHubUIState> = _uiState.asStateFlow()
}
