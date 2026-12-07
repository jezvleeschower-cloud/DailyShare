package com.dailyshare.app.core.hardware.audio.domain.usecases

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

class ObserveAudioPlayingUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    operator fun invoke(): StateFlow<Boolean> = repository.isPlaying
}
