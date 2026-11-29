package com.dailyshare.app.features.auth.data.datasources.remote.api

import com.dailyshare.app.features.auth.data.datasources.remote.models.AuthResponseDto
import com.dailyshare.app.features.auth.data.datasources.remote.models.LoginRequestDto
import com.dailyshare.app.features.auth.data.datasources.remote.models.RegisterRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): AuthResponseDto

    @POST("auth/register")
    suspend fun register(@Body request: RegisterRequestDto): AuthResponseDto
}
