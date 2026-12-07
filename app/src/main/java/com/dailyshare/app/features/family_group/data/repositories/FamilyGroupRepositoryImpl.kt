package com.dailyshare.app.features.family_group.data.repositories

import com.dailyshare.app.core.session.InviteCodeStore
import com.dailyshare.app.features.family_group.data.datasources.remote.api.FamilyGroupApi
import com.dailyshare.app.features.family_group.data.datasources.remote.mapper.toApiValue
import com.dailyshare.app.features.family_group.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.family_group.data.datasources.remote.models.UpdateMemberRequest
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class FamilyGroupRepositoryImpl @Inject constructor(
    private val api: FamilyGroupApi,
    private val inviteCodeStore: InviteCodeStore,
) : FamilyGroupRepository {

    override suspend fun getActiveFamilyId(): Result<String?> =
        safeCall { api.getMe().families.orEmpty().firstOrNull()?.id }

    override suspend fun getFamily(familyId: String): Result<Family> =
        safeCall {
            val family = api.getFamily(familyId).toDomain()
            // Prefer the server's code; otherwise use the one saved when the family was created.
            inviteCodeStore.save(family.id, family.inviteCode)
            family.copy(inviteCode = family.inviteCode ?: inviteCodeStore.get(family.id))
        }

    override suspend fun updateMember(
        familyId: String,
        memberUserId: String,
        isSharingEnabled: Boolean?,
        role: FamilyRole?,
    ): Result<Unit> = safeCall {
        api.updateMember(
            familyId = familyId,
            memberUserId = memberUserId,
            request = UpdateMemberRequest(
                isSharingEnabled = isSharingEnabled,
                role = role?.toApiValue(),
            ),
        )
    }

    // runCatching would swallow CancellationException and break coroutine cancellation.
    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}
