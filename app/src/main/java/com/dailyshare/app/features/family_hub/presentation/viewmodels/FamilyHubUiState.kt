package com.dailyshare.app.features.family_hub.presentation.viewmodels

import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.entities.HubTask

sealed interface FamilyHubUiState {
    data object Loading : FamilyHubUiState
    data class Error(val message: String) : FamilyHubUiState
    data class Success(
        val date: String,
        val hub: FamilyHub,
        val members: List<FamilyMember>,
        // null means the "All" filter.
        val selectedMemberId: String?,
    ) : FamilyHubUiState {
        val pendingTasks: List<HubTask> get() = hub.tasks.filterNot { it.isCompleted }
        val completedTasks: List<HubTask> get() = hub.tasks.filter { it.isCompleted }
    }
}
