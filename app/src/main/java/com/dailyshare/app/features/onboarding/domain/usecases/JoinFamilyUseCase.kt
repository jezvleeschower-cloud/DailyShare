package com.dailyshare.app.features.onboarding.domain.usecases

import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily
import com.dailyshare.app.features.onboarding.domain.repositories.OnboardingRepository
import javax.inject.Inject

class JoinFamilyUseCase @Inject constructor(
    private val repository: OnboardingRepository
) {
    suspend operator fun invoke(inviteCode: String): Result<OnboardingFamily> {
        val normalizedCode = inviteCode.trim().uppercase()
        if (normalizedCode.length < 4) {
            return Result.failure(
                IllegalArgumentException("Enter a valid invite code.")
            )
        }
        return repository.joinFamily(normalizedCode)
    }
}
