package com.dailyshare.app.core.hardware.camera.domain.usecases

import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import com.dailyshare.app.core.hardware.camera.domain.model.PhotoCaptureModel
import javax.inject.Inject

class CapturePhotoWithLocationUseCase @Inject constructor(
    private val repository: CameraRepository
) {
    suspend operator fun invoke(localUri: String): Result<PhotoCaptureModel> =
        repository.capturePhotoWithLocation(localUri)
}
