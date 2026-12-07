package com.dailyshare.app.core.hardware.gps.domain.usecases

import com.dailyshare.app.core.hardware.gps.domain.GpsRepository
import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel
import javax.inject.Inject

class GetCurrentLocationUseCase @Inject constructor(
    private val repository: GpsRepository
) {
    suspend operator fun invoke(): Result<LocationModel> = repository.getCurrentLocation()
}
