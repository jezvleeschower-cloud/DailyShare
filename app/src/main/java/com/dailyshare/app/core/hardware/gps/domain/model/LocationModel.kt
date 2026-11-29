package com.dailyshare.app.core.hardware.gps.domain.model

data class LocationModel(
    val latitude: Double,
    val longitude: Double,
    val locationName: String? = null
)
