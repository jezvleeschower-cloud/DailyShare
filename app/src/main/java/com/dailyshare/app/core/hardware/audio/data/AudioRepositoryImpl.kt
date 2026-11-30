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

    @Volatile private var recorder: MediaRecorder? = null
    @Volatile private var outputFile: File? = null
    @Volatile private var player: MediaPlayer? = null
    private var startedAtMs = 0L
    private var amplitudeJob: Job? = null

    override suspend fun startRecording(): Result<Unit> = safeCall {
        withContext(Dispatchers.IO) {
            check(recorder == null) { "Already recording" }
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
            val active = recorder ?: throw IllegalStateException("Not recording")
            val file = checkNotNull(outputFile)
            amplitudeJob?.cancel()
            val durationMs = SystemClock.elapsedRealtime() - startedAtMs
            recorder = null
            outputFile = null

            try {
                active.stop()
            } catch (e: RuntimeException) {
                // MediaRecorder throws when stopped right after start (nothing recorded).
                file.delete()
                throw IOException("Recording too short")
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
                newPlayer.prepare()
                newPlayer.start()
            } catch (e: Exception) {
                newPlayer.release()
                throw e
            }
            player = newPlayer
        }
    }

    override suspend fun stopPlayback(): Result<Unit> = safeCall { releasePlayer() }

    private fun releasePlayer() {
        player?.release()
        player = null
    }

    @Suppress("DEPRECATION")
    private fun createRecorder(): MediaRecorder =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) MediaRecorder(context) else MediaRecorder()

    // Samples the loudness every 100 ms; values are normalised to 0..1 for the waveform bars.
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

    // runCatching would swallow CancellationException and break coroutine cancellation.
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
