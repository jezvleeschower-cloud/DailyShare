package com.dailyshare.app.core.hardware.camera.data

import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import com.dailyshare.app.core.hardware.camera.domain.model.PhotoCaptureModel
import com.dailyshare.app.core.hardware.gps.domain.GpsRepository
import java.time.OffsetDateTime
import javax.inject.Inject

class CameraRepositoryImpl @Inject constructor(
    private val dataSource: CameraDataSource,
    private val gpsRepository: GpsRepository
) : CameraRepository {
    override fun createPhotoOutputUri(): String = dataSource.createPhotoOutputUri()

    override suspend fun capturePhotoWithLocation(localUri: String): Result<PhotoCaptureModel> = runCatching {
        val location = gpsRepository.getCurrentLocation().getOrNull()
        PhotoCaptureModel(
            localUri = localUri,
            capturedAtIso = OffsetDateTime.now().toString(),
            location = location
        )
    }
}
