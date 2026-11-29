package com.dailyshare.app.core.hardware.audio.domain.model

data class AudioRecordingModel(
    val localUri: String,
    val durationSeconds: Int,
    val waveformData: List<Float> = emptyList()
)
