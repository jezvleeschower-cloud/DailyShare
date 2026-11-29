package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import javax.inject.Inject

class InviteMemberUseCase @Inject constructor(
    private val repository: FamilyGroupRepository,
) {
    suspend operator fun invoke(familyId: String, email: String): Result<Unit> {
        val cleanEmail = email.trim()
        if (!EMAIL_REGEX.matches(cleanEmail)) {
            return Result.failure(IllegalArgumentException("Invalid email"))
        }
        return repository.inviteMember(familyId, cleanEmail)
    }

    private companion object {
        val EMAIL_REGEX = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+\$")
    }
}
