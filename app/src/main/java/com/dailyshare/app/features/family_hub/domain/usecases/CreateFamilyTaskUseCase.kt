package com.dailyshare.app.features.family_hub.domain.usecases

import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import javax.inject.Inject

class CreateFamilyTaskUseCase @Inject constructor(
    private val repository: FamilyHubRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        title: String,
        assignedToUserId: String,
        dueAt: String? = null,
    ): Result<Unit> {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) {
            return Result.failure(IllegalArgumentException("Task title is required"))
        }
        return repository.createTask(familyId, cleanTitle, assignedToUserId, dueAt)
    }
}
