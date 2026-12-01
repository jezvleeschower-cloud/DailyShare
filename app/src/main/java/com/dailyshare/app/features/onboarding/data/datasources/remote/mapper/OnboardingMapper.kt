package com.dailyshare.app.features.onboarding.data.datasources.remote.mapper

import com.dailyshare.app.features.onboarding.data.datasources.remote.models.FamilyResponseDto
import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily

fun FamilyResponseDto.toDomain(defaultRole: String): OnboardingFamily = OnboardingFamily(
    id = id,
    name = name,
    role = myRole ?: defaultRole,
    inviteCode = inviteCode
)
