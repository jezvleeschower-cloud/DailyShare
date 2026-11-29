package com.dailyshare.app.features.calendar.domain.usecases

import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import com.dailyshare.app.features.calendar.domain.repositories.CalendarRepository
import javax.inject.Inject

class GetDaySummaryUseCase @Inject constructor(
    private val repository: CalendarRepository
) {
    suspend operator fun invoke(date: String): Result<DaySummary> =
        repository.getDaySummary(date)
}
