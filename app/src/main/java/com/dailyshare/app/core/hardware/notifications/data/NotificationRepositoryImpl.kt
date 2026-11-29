package com.dailyshare.app.core.hardware.notifications.data

import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import javax.inject.Inject

class NotificationRepositoryImpl @Inject constructor() : NotificationRepository {
    override suspend fun scheduleReminder(id: String, title: String, notifyTime: String): Result<Unit> =
        runCatching {
            // TODO: Implementar AlarmManager / WorkManager + NotificationChannel
        }

    override suspend fun cancelReminder(id: String): Result<Unit> = runCatching {
        // TODO: Cancelar recordatorio programado
    }
}
