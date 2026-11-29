package com.dailyshare.app.features.onboarding.presentation.screens

import com.dailyshare.app.features.onboarding.domain.entities.AccountRole

data class OnboardingUIState(
    val selectedRole: AccountRole = AccountRole.FAMILY_ADMIN,
    val familyName: String = "",
    val inviteCode: String = "",
    val isLoading: Boolean = false
)
