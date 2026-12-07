package com.dailyshare.app.core.hardware.audio.domain.usecases

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import javax.inject.Inject

class PlayAudioUseCase @Inject constructor(
    private val repository: AudioRepository
) {
    suspend operator fun invoke(uri: String): Result<Unit> = repository.playAudio(uri)
}
