package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import javax.inject.Inject

class ToggleMemberSharingUseCase @Inject constructor(
    private val repository: FamilyGroupRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        memberUserId: String,
        enabled: Boolean,
    ): Result<Unit> = repository.updateMember(
        familyId = familyId,
        memberUserId = memberUserId,
        isSharingEnabled = enabled,
    )
}
