package com.dailyshare.app.core.hardware.gps.data

import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel
import javax.inject.Inject

class GpsDataSource @Inject constructor() {
    suspend fun fetchCurrentLocation(): LocationModel {
        // TODO: Integrar FusedLocationProviderClient + Geocoder para nombre de lugar
        return LocationModel(
            latitude = 16.7516,
            longitude = -93.1029,
            locationName = "Ubicación pendiente de GPS"
        )
    }
}
