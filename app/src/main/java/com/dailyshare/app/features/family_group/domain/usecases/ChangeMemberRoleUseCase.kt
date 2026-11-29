package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import javax.inject.Inject

class ChangeMemberRoleUseCase @Inject constructor(
    private val repository: FamilyGroupRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        memberUserId: String,
        role: FamilyRole,
    ): Result<Unit> = repository.updateMember(
        familyId = familyId,
        memberUserId = memberUserId,
        role = role,
    )
}
