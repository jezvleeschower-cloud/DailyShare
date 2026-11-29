package com.dailyshare.app.core.hardware.audio.data

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import javax.inject.Inject

class AudioRepositoryImpl @Inject constructor() : AudioRepository {
    override suspend fun startRecording(): Result<Unit> = runCatching {
        // TODO: Implementar MediaRecorder
    }

    override suspend fun stopRecording(): Result<AudioRecordingModel> = runCatching {
        AudioRecordingModel(
            localUri = "",
            durationSeconds = 0,
            waveformData = listOf(0.2f, 0.5f, 0.8f, 0.4f)
        )
    }

    override suspend fun playAudio(uri: String): Result<Unit> = runCatching {
        // TODO: Implementar MediaPlayer / ExoPlayer
    }

    override suspend fun stopPlayback(): Result<Unit> = runCatching {
        // TODO: Detener reproducción
    }
}
