package com.dailyshare.app.features.onboarding.data.datasources.remote.api

import com.dailyshare.app.features.onboarding.data.datasources.remote.models.CreateFamilyRequestDto
import com.dailyshare.app.features.onboarding.data.datasources.remote.models.FamilyResponseDto
import com.dailyshare.app.features.onboarding.data.datasources.remote.models.JoinFamilyRequestDto
import retrofit2.http.Body
import retrofit2.http.POST

interface OnboardingApi {
    @POST("families")
    suspend fun createFamily(@Body request: CreateFamilyRequestDto): FamilyResponseDto

    @POST("families/join")
    suspend fun joinFamily(@Body request: JoinFamilyRequestDto): FamilyResponseDto
}
