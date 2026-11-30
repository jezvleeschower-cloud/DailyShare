package com.dailyshare.app.features.entry_editor.domain.usecases

import com.dailyshare.app.features.entry_editor.domain.util.IsoDateTime
import com.dailyshare.app.features.family_hub.domain.usecases.CreateFamilyTaskUseCase
import javax.inject.Inject

class AssignFamilyTaskUseCase @Inject constructor(
    private val createFamilyTask: CreateFamilyTaskUseCase,
) {
    // dueTime is optional, "HH:mm"; the task is due today at that time.
    suspend operator fun invoke(
        familyId: String,
        title: String,
        assigneeId: String,
        dueTime: String,
    ): Result<Unit> {
        val dueAt = if (dueTime.isBlank()) {
            null
        } else {
            IsoDateTime.todayAt(dueTime)
                ?: return Result.failure(IllegalArgumentException("Invalid time (use HH:mm)"))
        }
        return createFamilyTask(familyId, title, assigneeId, dueAt)
    }
}
