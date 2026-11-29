package com.dailyshare.app.features.auth.data.repositories

import com.dailyshare.app.features.auth.data.datasources.remote.api.AuthApi
import com.dailyshare.app.features.auth.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.auth.data.datasources.remote.models.LoginRequestDto
import com.dailyshare.app.features.auth.data.datasources.remote.models.RegisterRequestDto
import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val api: AuthApi
) : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<UserSession> = runCatching {
        api.login(LoginRequestDto(email, password)).toDomain()
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String
    ): Result<UserSession> = runCatching {
        api.register(RegisterRequestDto(email, password, displayName)).toDomain()
    }
}
