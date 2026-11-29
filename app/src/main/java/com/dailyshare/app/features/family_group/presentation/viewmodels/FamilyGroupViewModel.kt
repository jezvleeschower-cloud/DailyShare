package com.dailyshare.app.features.family_group.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.dailyshare.app.features.family_group.presentation.screens.FamilyGroupUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class FamilyGroupViewModel @Inject constructor() : ViewModel() {
    private val _uiState = MutableStateFlow(FamilyGroupUIState())
    val uiState: StateFlow<FamilyGroupUIState> = _uiState.asStateFlow()
}
