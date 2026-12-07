package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChangeMemberRoleUseCaseTest {

    private class Repo : FamilyGroupRepository {
        var sentRole: FamilyRole? = null
        override suspend fun getActiveFamilyId(): Result<String?> = Result.success("fam")
        override suspend fun getFamily(familyId: String): Result<Family> = error("not used")
        override suspend fun updateMember(
            familyId: String,
            memberUserId: String,
            isSharingEnabled: Boolean?,
            role: FamilyRole?,
        ): Result<Unit> {
            sentRole = role
            return Result.success(Unit)
        }
    }

    @Test
    fun `a member can be promoted to leader`() = runBlocking {
        val repo = Repo()
        assertTrue(ChangeMemberRoleUseCase(repo)("fam", "u2", FamilyRole.LEADER).isSuccess)
        assertEquals(FamilyRole.LEADER, repo.sentRole)
    }

    @Test
    fun `a leader can never be demoted to member`() = runBlocking {
        val repo = Repo()
        assertTrue(ChangeMemberRoleUseCase(repo)("fam", "u1", FamilyRole.MEMBER).isFailure)
        assertNull("No debe llamar al servidor", repo.sentRole)
    }
}
