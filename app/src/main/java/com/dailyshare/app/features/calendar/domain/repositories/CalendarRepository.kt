package com.dailyshare.app.features.calendar.domain.repositories

import com.dailyshare.app.features.calendar.domain.entities.CalendarMonth
import com.dailyshare.app.features.calendar.domain.entities.DaySummary

interface CalendarRepository {
    suspend fun getMonthActivity(year: Int, month: Int): Result<CalendarMonth>
    suspend fun getDaySummary(date: String): Result<DaySummary>
}
