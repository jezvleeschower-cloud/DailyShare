package com.dailyshare.app.core.hardware.notifications.domain

interface NotificationRepository {
    suspend fun scheduleReminder(id: String, title: String, notifyTime: String): Result<Unit>
    suspend fun cancelReminder(id: String): Result<Unit>
}
