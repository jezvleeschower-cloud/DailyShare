package com.dailyshare.app.core.hardware.notifications.domain

interface FcmTokenRepository {
    suspend fun registerToken(token: String)
    suspend fun syncCurrentTokenIfLoggedIn()
    suspend fun unregisterCurrentToken()
}
