package com.dailyshare.app.features.calendar.data.repositories

import com.dailyshare.app.features.calendar.data.datasources.remote.api.CalendarApi
import com.dailyshare.app.features.calendar.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.calendar.domain.entities.CalendarMonth
import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import com.dailyshare.app.features.calendar.domain.repositories.CalendarRepository
import javax.inject.Inject

class CalendarRepositoryImpl @Inject constructor(
    private val api: CalendarApi
) : CalendarRepository {
    override suspend fun getMonthActivity(year: Int, month: Int): Result<CalendarMonth> =
        runCatching { api.getMonthActivity(year, month).toDomain() }

    override suspend fun getDaySummary(date: String): Result<DaySummary> =
        runCatching { api.getDaySummary(date).toDomain() }
}
