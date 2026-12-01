package com.dailyshare.app.features.onboarding.domain.usecases

import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily
import com.dailyshare.app.features.onboarding.domain.repositories.OnboardingRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeOnboardingRepository : OnboardingRepository {
    override suspend fun createFamily(name: String): Result<OnboardingFamily> {
        return Result.success(
            OnboardingFamily(
                id = "f1",
                name = name,
                role = "leader",
                inviteCode = "DS-9482-FAM"
            )
        )
    }

    override suspend fun joinFamily(inviteCode: String): Result<OnboardingFamily> {
        return Result.success(
            OnboardingFamily(
                id = "f1",
                name = "Rivera Family",
                role = "member",
                inviteCode = inviteCode
            )
        )
    }
}

class OnboardingUseCasesTest {
    private val repository = FakeOnboardingRepository()
    private val createFamilyUseCase = CreateFamilyUseCase(repository)
    private val joinFamilyUseCase = JoinFamilyUseCase(repository)

    @Test
    fun `createFamily fails when name is blank or too short`() = runBlocking {
        val result = createFamilyUseCase(" ")
        assertTrue(result.isFailure)
    }

    @Test
    fun `createFamily trims name and succeeds`() = runBlocking {
        val result = createFamilyUseCase("  Rivera Family  ")
        assertTrue(result.isSuccess)
        assertEquals("Rivera Family", result.getOrNull()?.name)
        assertEquals("leader", result.getOrNull()?.role)
    }

    @Test
    fun `joinFamily fails when invite code is too short`() = runBlocking {
        val result = joinFamilyUseCase("ab")
        assertTrue(result.isFailure)
    }

    @Test
    fun `joinFamily normalizes invite code to uppercase and succeeds`() = runBlocking {
        val result = joinFamilyUseCase(" ds-9482-fam ")
        assertTrue(result.isSuccess)
        assertEquals("DS-9482-FAM", result.getOrNull()?.inviteCode)
        assertEquals("member", result.getOrNull()?.role)
    }
}
