package com.dailyshare.app.features.family_hub.data.repositories

import com.dailyshare.app.features.family_hub.data.datasources.remote.api.FamilyHubApi
import com.dailyshare.app.features.family_hub.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.CreateTaskRequest
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.UpdateTaskRequest
import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class FamilyHubRepositoryImpl @Inject constructor(
    private val api: FamilyHubApi,
) : FamilyHubRepository {

    override suspend fun getHub(
        familyId: String,
        date: String,
        memberId: String?,
    ): Result<FamilyHub> = safeCall {
        api.getHub(familyId, date, memberId).toDomain(requestedDate = date)
    }

    override suspend fun createTask(
        familyId: String,
        title: String,
        assignedToUserId: String,
        dueAt: String?,
    ): Result<Unit> = safeCall {
        api.createTask(familyId, CreateTaskRequest(title, assignedToUserId, dueAt))
    }

    override suspend fun setTaskCompleted(
        familyId: String,
        taskId: String,
        completed: Boolean,
    ): Result<Unit> = safeCall {
        api.updateTask(familyId, taskId, UpdateTaskRequest(isCompleted = completed))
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
