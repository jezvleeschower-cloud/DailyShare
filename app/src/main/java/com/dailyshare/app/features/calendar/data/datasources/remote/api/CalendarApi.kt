package com.dailyshare.app.features.calendar.data.datasources.remote.api

import com.dailyshare.app.features.calendar.data.datasources.remote.models.CalendarMonthResponseDto
import com.dailyshare.app.features.calendar.data.datasources.remote.models.DaySummaryDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface CalendarApi {
    @GET("calendar/month")
    suspend fun getMonthActivity(
        @Query("year") year: Int,
        @Query("month") month: Int
    ): CalendarMonthResponseDto

    @GET("calendar/day/{date}")
    suspend fun getDaySummary(@Path("date") date: String): DaySummaryDto
}
