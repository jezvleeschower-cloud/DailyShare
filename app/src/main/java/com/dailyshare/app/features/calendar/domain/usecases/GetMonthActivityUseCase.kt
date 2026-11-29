package com.dailyshare.app.features.calendar.domain.usecases

import com.dailyshare.app.features.calendar.domain.entities.CalendarMonth
import com.dailyshare.app.features.calendar.domain.repositories.CalendarRepository
import javax.inject.Inject

class GetMonthActivityUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(year: Int, month: Int): Result<CalendarMonth> {
        if (month < 1 || month > 12) {
            return Result.failure(IllegalArgumentException("Invalid month: $month"))
        }
        return repository.getMonthActivity(year, month)
    }
}
