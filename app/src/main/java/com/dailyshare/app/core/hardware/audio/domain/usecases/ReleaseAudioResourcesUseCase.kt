package com.dailyshare.app.core.hardware.audio.domain.usecases

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import javax.inject.Inject

class ReleaseAudioResourcesUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    operator fun invoke() = repository.releaseSync()
}
