package com.dailyshare.app.features.onboarding.domain.entities

data class OnboardingFamily(
    val id: String,
    val name: String,
    val role: String,
    val inviteCode: String? = null
)
