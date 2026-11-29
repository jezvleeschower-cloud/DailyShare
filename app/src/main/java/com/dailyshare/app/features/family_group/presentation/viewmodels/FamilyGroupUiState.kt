package com.dailyshare.app.features.family_group.presentation.viewmodels

import com.dailyshare.app.features.family_group.domain.entities.Family

sealed interface FamilyGroupUiState {
    data object Loading : FamilyGroupUiState
    data class Success(val family: Family) : FamilyGroupUiState
    data class Error(val message: String) : FamilyGroupUiState
}