package com.dailyshare.app.core.hardware.audio.domain

import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import kotlinx.coroutines.flow.StateFlow

interface AudioRepository {
    val isPlaying: StateFlow<Boolean>
    suspend fun startRecording(): Result<Unit>
    suspend fun stopRecording(): Result<AudioRecordingModel>
    suspend fun playAudio(uri: String): Result<Unit>
    suspend fun stopPlayback(): Result<Unit>
    fun stopPlaybackSync()
    fun releaseSync()
}
