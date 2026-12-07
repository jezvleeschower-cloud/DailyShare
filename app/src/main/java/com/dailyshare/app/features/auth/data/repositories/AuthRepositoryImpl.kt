package com.dailyshare.app.features.auth.data.repositories

import com.dailyshare.app.core.session.SessionManager
import com.dailyshare.app.features.auth.data.datasources.remote.api.AuthApi
import com.dailyshare.app.features.auth.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.auth.data.datasources.remote.models.LoginRequestDto
import com.dailyshare.app.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        val session = api.login(LoginRequestDto(email, password)).toDomain()
        sessionManager.saveSession(
            userId = session.userId,
            email = session.email,
            displayName = session.displayName,
            token = session.accessToken,
            role = session.role
        )
        session
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: String
    ): Result<UserSession> = runCatching {
        val session = api.register(RegisterRequestDto(email, password, displayName, role)).toDomain()
        sessionManager.saveSession(
            userId = session.userId,
            email = session.email,
            displayName = session.displayName,
            token = session.accessToken,
            role = session.role
        )
        session
    }

    override fun logout() {
        sessionManager.clearSession()
    }

    override fun currentDisplayName(): String? = sessionManager.getDisplayName()
}
