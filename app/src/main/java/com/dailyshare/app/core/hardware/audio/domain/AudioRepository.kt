package com.dailyshare.app.core.hardware.audio.domain

import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel

interface AudioRepository {
    suspend fun startRecording(): Result<Unit>
    suspend fun stopRecording(): Result<AudioRecordingModel>
    suspend fun playAudio(uri: String): Result<Unit>
    suspend fun stopPlayback(): Result<Unit>
}
