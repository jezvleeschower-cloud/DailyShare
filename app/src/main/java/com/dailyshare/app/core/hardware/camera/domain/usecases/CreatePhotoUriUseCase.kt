package com.dailyshare.app.core.hardware.camera.domain.usecases

import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import javax.inject.Inject

class CreatePhotoUriUseCase @Inject constructor(
    private val repository: CameraRepository
) {
    operator fun invoke(): String = repository.createPhotoOutputUri()
}
