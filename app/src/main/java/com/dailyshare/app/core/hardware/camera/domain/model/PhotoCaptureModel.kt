package com.dailyshare.app.core.hardware.camera.domain.model

import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel

data class PhotoCaptureModel(
    val localUri: String,
    val capturedAtIso: String,
    val location: LocationModel? = null
)
