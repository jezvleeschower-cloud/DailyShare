package com.dailyshare.app.features.onboarding.data.repositories

import com.dailyshare.app.core.session.InviteCodeStore
import com.dailyshare.app.core.session.SessionManager
import com.dailyshare.app.features.onboarding.data.datasources.remote.api.OnboardingApi
import com.dailyshare.app.features.onboarding.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.onboarding.data.datasources.remote.models.CreateFamilyRequestDto
import com.dailyshare.app.features.onboarding.data.datasources.remote.models.JoinFamilyRequestDto
import com.dailyshare.app.features.onboarding.domain.entities.OnboardingFamily
import com.dailyshare.app.features.onboarding.domain.repositories.OnboardingRepository
import javax.inject.Inject

class OnboardingRepositoryImpl @Inject constructor(
    private val api: OnboardingApi,
    private val sessionManager: SessionManager,
    private val inviteCodeStore: InviteCodeStore,
) : OnboardingRepository {
    override suspend fun createFamily(name: String): Result<OnboardingFamily> = runCatching {
        api.createFamily(CreateFamilyRequestDto(name))
            .toDomain(defaultRole = "leader")
            .also {
                sessionManager.updateRole(it.role)
                inviteCodeStore.save(it.id, it.inviteCode)
            }
    }

    override suspend fun joinFamily(inviteCode: String): Result<OnboardingFamily> = runCatching {
        api.joinFamily(JoinFamilyRequestDto(inviteCode))
            .toDomain(defaultRole = "member")
            .also {
                sessionManager.updateRole(it.role)
                inviteCodeStore.save(it.id, it.inviteCode ?: inviteCode)
            }
    }
}
