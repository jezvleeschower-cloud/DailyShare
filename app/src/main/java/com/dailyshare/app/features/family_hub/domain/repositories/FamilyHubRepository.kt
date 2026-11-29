package com.dailyshare.app.features.family_hub.domain.repositories

import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub

interface FamilyHubRepository {
    suspend fun getHub(familyId: String, date: String, memberId: String?): Result<FamilyHub>

    suspend fun createTask(
        familyId: String,
        title: String,
        assignedToUserId: String,
        dueAt: String?,
    ): Result<Unit>

    suspend fun setTaskCompleted(familyId: String, taskId: String, completed: Boolean): Result<Unit>
}
