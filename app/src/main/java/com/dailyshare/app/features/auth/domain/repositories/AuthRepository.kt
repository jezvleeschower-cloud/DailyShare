package com.dailyshare.app.features.auth.domain.repositories

import com.dailyshare.app.features.auth.domain.entities.UserSession

interface AuthRepository {
    suspend fun signIn(email: String, password: String): Result<UserSession>
    suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: String = "member"
    ): Result<UserSession>
    fun logout()
}
