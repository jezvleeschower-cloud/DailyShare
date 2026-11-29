package com.dailyshare.app.core.hardware.gps.data

import com.dailyshare.app.core.hardware.gps.domain.GpsRepository
import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel
import javax.inject.Inject

class GpsRepositoryImpl @Inject constructor(
    private val dataSource: GpsDataSource
) : GpsRepository {
    override suspend fun getCurrentLocation(): Result<LocationModel> = runCatching {
        dataSource.fetchCurrentLocation()
    }
}
