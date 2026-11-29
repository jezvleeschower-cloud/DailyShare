package com.dailyshare.app.core.hardware.camera.domain

import com.dailyshare.app.core.hardware.camera.domain.model.PhotoCaptureModel

interface CameraRepository {
    suspend fun capturePhotoWithLocation(): Result<PhotoCaptureModel>
}
