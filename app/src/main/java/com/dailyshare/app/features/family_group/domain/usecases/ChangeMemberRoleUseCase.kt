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
    ): Result<Unit> {
        // A leader can't be turned back into a member: the family could end up without a leader.
        if (role != FamilyRole.LEADER) {
            return Result.failure(IllegalArgumentException("Un líder no puede volver a ser miembro"))
        }
        return repository.updateMember(
            familyId = familyId,
            memberUserId = memberUserId,
            role = role,
        )
    }
}
