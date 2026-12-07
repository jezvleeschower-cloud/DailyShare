package com.dailyshare.app.core.hardware.audio.domain.usecases

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import javax.inject.Inject

class StopAudioRecordingUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    suspend operator fun invoke(): Result<AudioRecordingModel> = repository.stopRecording()
}
