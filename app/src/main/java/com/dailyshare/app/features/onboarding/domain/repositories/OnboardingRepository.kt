package com.dailyshare.app.features.onboarding.domain.repositories

import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily

interface OnboardingRepository {
    suspend fun createFamily(name: String): Result<OnboardingFamily>
    suspend fun joinFamily(inviteCode: String): Result<OnboardingFamily>
}
