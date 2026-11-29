package com.dailyshare.app.features.timeline.data.datasources.remote.api

import com.dailyshare.app.features.timeline.data.datasources.remote.models.TimelineResponseDto
import retrofit2.http.GET
import retrofit2.http.Query

interface TimelineApi {
    @GET("entries")
    suspend fun getEntries(@Query("date") date: String): TimelineResponseDto
}
