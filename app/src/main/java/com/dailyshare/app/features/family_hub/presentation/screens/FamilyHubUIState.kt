package com.dailyshare.app.features.family_hub.presentation.screens

data class FamilyHubUIState(
    val familyName: String = "Family Hub",
    val selectedMemberFilter: String? = null,
    val isLoading: Boolean = false
)
