package com.dailyshare.app.features.family_hub.domain.usecases

import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import javax.inject.Inject

class SetTaskCompletedUseCase @Inject constructor(
    private val repository: FamilyHubRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        taskId: String,
        completed: Boolean,
    ): Result<Unit> = repository.setTaskCompleted(familyId, taskId, completed)
}
