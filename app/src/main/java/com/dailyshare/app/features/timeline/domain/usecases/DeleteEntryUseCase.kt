package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import javax.inject.Inject

class DeleteEntryUseCase @Inject constructor(
    private val repository: TimelineRepository,
    private val notificationRepository: NotificationRepository
) {
    // Also cancels its pending alarm; before, a deleted reminder still fired its notification.
    suspend operator fun invoke(entryId: String): Result<Unit> =
        repository.deleteEntry(entryId).onSuccess {
            notificationRepository.cancelReminder(entryId)
        }
}
