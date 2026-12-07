package com.dailyshare.app.core.hardware.camera.data

import android.content.Context
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import javax.inject.Inject

class CameraDataSource @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun createPhotoOutputUri(): String {
        val dir = File(context.cacheDir, "photos").apply { mkdirs() }
        val file = File(dir, "IMG_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file).toString()
    }
}
