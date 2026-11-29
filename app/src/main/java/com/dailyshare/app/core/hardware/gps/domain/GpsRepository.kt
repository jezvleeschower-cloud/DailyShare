package com.dailyshare.app.core.hardware.gps.domain

import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel

interface GpsRepository {
    suspend fun getCurrentLocation(): Result<LocationModel>
}
