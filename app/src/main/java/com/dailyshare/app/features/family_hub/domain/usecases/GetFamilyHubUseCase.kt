package com.dailyshare.app.features.family_hub.domain.usecases

import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import javax.inject.Inject

class GetFamilyHubUseCase @Inject constructor(
    private val repository: FamilyHubRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        date: String,
        memberId: String? = null,
    ): Result<FamilyHub> = repository.getHub(familyId, date, memberId)
}
