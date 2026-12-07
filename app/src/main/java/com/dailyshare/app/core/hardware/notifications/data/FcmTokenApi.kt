package com.dailyshare.app.core.hardware.notifications.data

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

@Serializable
data class FcmTokenRequestDto(
    val token: String,
    val platform: String = "android"
)

interface FcmTokenApi {
    @POST("devices")
    suspend fun registerFcmToken(@Body request: FcmTokenRequestDto)

    @DELETE("devices/{token}")
    suspend fun unregisterFcmToken(@Path("token") token: String)
}
