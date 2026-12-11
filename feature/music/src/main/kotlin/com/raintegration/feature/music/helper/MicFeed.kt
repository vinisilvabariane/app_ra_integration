package com.raintegration.feature.music.helper

import com.raintegration.feature.music.error.MusicErrors
import com.raintegration.feature.music.policy.ChromaPolicy
import com.raintegration.feature.music.policy.PitchPolicy
import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.io.Closeable

internal class MicFeed : Closeable {
    private val main = Handler(Looper.getMainLooper())
    private var thread: Thread? = null

    @Volatile
    private var generation = 0

    fun start(onPitch: (hz: Float?, level: Float, atMs: Long) -> Unit, onFailed: (String) -> Unit) =
        begin(PitchPolicy.WINDOW, onFailed) { window, level, atMs, post ->
            val hz = PitchPolicy.detect(window)
            post { onPitch(hz, level, atMs) }
        }

    fun startChroma(onChroma: (chroma: FloatArray, level: Float, atMs: Long) -> Unit, onFailed: (String) -> Unit) =
        begin(ChromaPolicy.WINDOW, onFailed) { window, level, atMs, post ->
            val chroma = ChromaPolicy.chroma(window)
            post { onChroma(chroma, level, atMs) }
        }

    fun stop() {
        generation++
        thread?.join(JOIN_MS)
        thread = null
    }

    override fun close() {
        stop()
    }

    private fun begin(size: Int, onFailed: (String) -> Unit, analyze: (FloatArray, Float, Long, (() -> Unit) -> Unit) -> Unit) {
        stop()
        val run = ++generation
        thread = Thread({ listen(run, size, onFailed, analyze) }, THREAD_NAME).also { it.start() }
    }

    @SuppressLint("MissingPermission")
    private fun listen(run: Int, size: Int, onFailed: (String) -> Unit, analyze: (FloatArray, Float, Long, (() -> Unit) -> Unit) -> Unit) {
        val deliver: (() -> Unit) -> Unit = { block -> main.post { if (run == generation) block() } }
        val rate = PitchPolicy.SAMPLE_RATE
        val minimum = AudioRecord.getMinBufferSize(rate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val record = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                rate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                maxOf(minimum, PitchPolicy.HOP * 8),
            )
        }.getOrNull()
        if (minimum <= 0 || record == null || record.state != AudioRecord.STATE_INITIALIZED) {
            record?.release()
            main.post { if (run == generation) onFailed(MusicErrors.MIC_FAILED) }
            return
        }
        val window = FloatArray(size)
        val chunk = ShortArray(PitchPolicy.HOP)
        try {
            record.startRecording()
            while (run == generation) {
                val read = record.read(chunk, 0, chunk.size)
                if (read <= 0) continue
                System.arraycopy(window, read, window, 0, window.size - read)
                val start = window.size - read
                for (index in 0 until read) window[start + index] = chunk[index] / SHORT_SCALE
                analyze(window, PitchPolicy.rms(window), SystemClock.uptimeMillis(), deliver)
            }
        } catch (_: RuntimeException) {
            main.post { if (run == generation) onFailed(MusicErrors.MIC_FAILED) }
        } finally {
            runCatching { record.stop() }
            record.release()
        }
    }

    private companion object {
        const val THREAD_NAME = "tocaai-mic"
        const val JOIN_MS = 400L
        const val SHORT_SCALE = 32768f
    }
}
