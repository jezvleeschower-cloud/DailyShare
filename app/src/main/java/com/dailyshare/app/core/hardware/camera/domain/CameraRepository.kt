package com.dailyshare.app.core.hardware.camera.domain

import com.dailyshare.app.core.hardware.camera.domain.model.PhotoCaptureModel

interface CameraRepository {
    fun createPhotoOutputUri(): String
    suspend fun capturePhotoWithLocation(localUri: String): Result<PhotoCaptureModel>
}
