package com.dailyshare.app.core.hardware.audio.domain.usecases

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import javax.inject.Inject

class StartAudioRecordingUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    suspend operator fun invoke(): Result<Unit> = repository.startRecording()
}
