package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import javax.inject.Inject

class GetActiveFamilyIdUseCase @Inject constructor(
    private val repository: FamilyGroupRepository,
) {
    suspend operator fun invoke(): Result<String> =
        repository.getActiveFamilyId().mapCatching {
            it ?: throw IllegalStateException("You don't belong to a family group yet")
        }
}
