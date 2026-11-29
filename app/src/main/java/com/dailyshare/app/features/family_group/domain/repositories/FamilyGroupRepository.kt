package com.dailyshare.app.features.family_group.domain.repositories

import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole

interface FamilyGroupRepository {
    suspend fun getFamily(familyId: String): Result<Family>
    suspend fun inviteMember(familyId: String, email: String): Result<Unit>
    suspend fun updateMember(
        familyId: String,
        memberUserId: String,
        isSharingEnabled: Boolean? = null,
        role: FamilyRole? = null,
    ): Result<Unit>
}
