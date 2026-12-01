package com.dailyshare.app.features.calendar.domain.usecases

import com.dailyshare.app.features.calendar.domain.entities.CalendarDay
import com.dailyshare.app.features.calendar.domain.entities.CalendarMonth
import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import com.dailyshare.app.features.calendar.domain.repositories.CalendarRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeCalendarRepository : CalendarRepository {
    override suspend fun getMonthActivity(year: Int, month: Int): Result<CalendarMonth> =
        Result.success(
            CalendarMonth(
                year = year,
                month = month,
                days = listOf(
                    CalendarDay("$year-${"%02d".format(month)}-01", hasPhoto = true),
                    CalendarDay("$year-${"%02d".format(month)}-15", hasAudio = true, hasReminder = true)
                )
            )
        )

    override suspend fun getDaySummary(date: String): Result<DaySummary> =
        Result.success(DaySummary(date = date, photosCount = 2, audioCount = 1))
}

class CalendarUseCasesTest {
    private val repo = FakeCalendarRepository()
    private val getMonth = GetMonthActivityUseCase(repo)
    private val getDay = GetDaySummaryUseCase(repo)

    @Test
    fun `getMonthActivity fails for invalid month`() = runBlocking {
        val result = getMonth(2026, 13)
        assertTrue(result.isFailure)
    }

    @Test
    fun `getMonthActivity succeeds for valid month`() = runBlocking {
        val result = getMonth(2026, 11)
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.days?.size)
        assertTrue(result.getOrNull()?.days?.first()?.hasPhoto == true)
    }

    @Test
    fun `getDaySummary returns correct counts`() = runBlocking {
        val result = getDay("2026-11-25")
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.photosCount)
        assertEquals(1, result.getOrNull()?.audioCount)
    }

    @Test
    fun `CalendarDay hasActivity is true when any media exists`() {
        val day = CalendarDay("2026-11-01", hasAudio = true)
        assertTrue(day.hasActivity)
    }

    @Test
    fun `CalendarDay hasActivity is false when no media`() {
        val day = CalendarDay("2026-11-02")
        assertTrue(!day.hasActivity)
    }
}
