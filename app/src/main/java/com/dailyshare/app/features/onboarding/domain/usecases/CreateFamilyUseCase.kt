package com.dailyshare.app.features.onboarding.domain.usecases

import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily
import com.dailyshare.app.features.onboarding.domain.repositories.OnboardingRepository
import javax.inject.Inject

class CreateFamilyUseCase @Inject constructor(
    private val repository: OnboardingRepository
) {
    suspend operator fun invoke(name: String): Result<OnboardingFamily> {
        val trimmedName = name.trim()
        if (trimmedName.length < 2) {
            return Result.failure(
                IllegalArgumentException("Family name must be at least 2 characters.")
            )
        }
        return repository.createFamily(trimmedName)
    }
}
