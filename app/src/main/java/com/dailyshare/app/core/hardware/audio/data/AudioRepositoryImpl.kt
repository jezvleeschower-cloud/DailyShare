package com.dailyshare.app.core.hardware.audio.data

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import android.net.Uri
import android.os.Build
import android.os.SystemClock
import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.Collections
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class AudioRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : AudioRepository {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val amplitudes: MutableList<Float> = Collections.synchronizedList(mutableListOf())

    private val _isPlaying = MutableStateFlow(false)
    override val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    @Volatile private var recorder: MediaRecorder? = null
    @Volatile private var outputFile: File? = null
    @Volatile private var player: MediaPlayer? = null
    private var startedAtMs = 0L
    private var amplitudeJob: Job? = null

    override suspend fun startRecording(): Result<Unit> = safeCall {
        withContext(Dispatchers.IO) {
            check(recorder == null) { "Ya se está grabando" }
            val dir = File(context.cacheDir, "audio").apply { mkdirs() }
            val file = File(dir, "voice_${System.currentTimeMillis()}.m4a")
            val newRecorder = createRecorder()
            try {
                newRecorder.apply {
                    setAudioSource(MediaRecorder.AudioSource.MIC)
                    setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
                    setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
                    setAudioEncodingBitRate(AUDIO_BIT_RATE)
                    setAudioSamplingRate(AUDIO_SAMPLE_RATE)
                    setOutputFile(file.absolutePath)
                    prepare()
                    start()
                }
            } catch (e: Exception) {
                newRecorder.release()
                file.delete()
                throw e
            }
            recorder = newRecorder
            outputFile = file
            startedAtMs = SystemClock.elapsedRealtime()
            amplitudes.clear()
            amplitudeJob = scope.launch { sampleAmplitude(newRecorder) }
        }
    }

    override suspend fun stopRecording(): Result<AudioRecordingModel> = safeCall {
        withContext(Dispatchers.IO) {
            val active = recorder ?: throw IllegalStateException("No hay grabación activa")
            val file = checkNotNull(outputFile)
            amplitudeJob?.cancel()
            val durationMs = SystemClock.elapsedRealtime() - startedAtMs
            recorder = null
            outputFile = null

            try {
                active.stop()
            } catch (e: RuntimeException) {
                file.delete()
                throw IOException("La grabación es demasiado corta")
            } finally {
                active.release()
            }

            AudioRecordingModel(
                localUri = Uri.fromFile(file).toString(),
                durationSeconds = Math.round(durationMs / 1000f),
                waveformData = downsample(synchronized(amplitudes) { amplitudes.toList() }, WAVEFORM_BARS),
            )
        }
    }

    override suspend fun playAudio(uri: String): Result<Unit> = safeCall {
        withContext(Dispatchers.IO) {
            releasePlayer()
            val newPlayer = MediaPlayer()
            try {
                newPlayer.setDataSource(context, Uri.parse(uri))
                newPlayer.setOnCompletionListener { releasePlayer() }
                newPlayer.setOnErrorListener { _, _, _ ->
                    releasePlayer()
                    true
                }
                newPlayer.prepare()
                newPlayer.start()
                player = newPlayer
                _isPlaying.value = true
            } catch (e: Exception) {
                newPlayer.release()
                _isPlaying.value = false
                throw e
            }
        }
    }

    override suspend fun stopPlayback(): Result<Unit> = safeCall { releasePlayer() }

    override fun stopPlaybackSync() {
        releasePlayer()
    }

    override fun releaseSync() {
        releasePlayer()
        amplitudeJob?.cancel()
        amplitudeJob = null
        val activeRecorder = recorder
        val file = outputFile
        recorder = null
        outputFile = null
        if (activeRecorder != null) {
            runCatching { activeRecorder.stop() }
            runCatching { activeRecorder.release() }
        }
        file?.delete()
    }

    private fun releasePlayer() {
        player?.release()
        player = null
        _isPlaying.value = false
    }

    @Suppress("DEPRECATION")
    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()

    private suspend fun sampleAmplitude(active: MediaRecorder) {
        while (scope.isActive) {
            val amplitude = try {
                active.maxAmplitude
            } catch (e: IllegalStateException) {
                return
            }
            amplitudes += (amplitude / MAX_AMPLITUDE).coerceIn(0f, 1f)
            delay(SAMPLE_INTERVAL_MS)
        }
    }

    private fun downsample(samples: List<Float>, bars: Int): List<Float> {
        if (samples.size <= bars) return samples
        val chunk = samples.size / bars.toFloat()
        return List(bars) { index ->
            val from = (index * chunk).toInt()
            val to = ((index + 1) * chunk).toInt().coerceIn(from + 1, samples.size)
            samples.subList(from, to).maxOrNull() ?: 0f
        }
    }

    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

    private companion object {
        const val AUDIO_BIT_RATE = 128_000
        const val AUDIO_SAMPLE_RATE = 44_100
        const val MAX_AMPLITUDE = 32_767f
        const val SAMPLE_INTERVAL_MS = 100L
        const val WAVEFORM_BARS = 32
    }
}
