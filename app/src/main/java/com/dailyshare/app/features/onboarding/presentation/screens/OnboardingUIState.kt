package com.dailyshare.app.features.onboarding.presentation.screens

import com.dailyshare.app.features.onboarding.domain.entities.AccountRole
import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily

data class OnboardingUIState(
    val selectedRole: AccountRole = AccountRole.FAMILY_ADMIN,
    val familyName: String = "",
    val inviteCode: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val completedFamily: OnboardingFamily? = null
) {
    val isCompleted: Boolean get() = completedFamily != null
}
