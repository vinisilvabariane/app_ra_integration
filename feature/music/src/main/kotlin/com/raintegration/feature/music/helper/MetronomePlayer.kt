package com.raintegration.feature.music.helper

import com.raintegration.feature.music.policy.MetronomePolicy
import com.raintegration.feature.music.policy.PitchPolicy
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.io.Closeable

internal class MetronomePlayer : Closeable {
    private var thread: Thread? = null

    @Volatile
    private var generation = 0

    @Volatile
    private var track: AudioTrack? = null

    @Volatile
    var framesPerBeat = 0L
        private set

    fun start(bpm: Int, beats: Int) {
        stop()
        val run = ++generation
        framesPerBeat = MetronomePolicy.framesPerBeat(bpm, PitchPolicy.SAMPLE_RATE)
        val perBar = beats.coerceIn(1, MetronomePolicy.MAX_BEATS)
        thread = Thread({ play(run, framesPerBeat, perBar) }, THREAD_NAME).also { it.start() }
    }

    fun stop() {
        generation++
        thread?.join(JOIN_MS)
        thread = null
    }

    fun playedFrames(): Long {
        val current = track ?: return -1L
        return runCatching { current.playbackHeadPosition.toLong() and UNSIGNED }.getOrDefault(-1L)
    }

    override fun close() {
        stop()
    }

    private fun play(run: Int, perBeat: Long, perBar: Int) {
        val rate = PitchPolicy.SAMPLE_RATE
        val minimum = AudioTrack.getMinBufferSize(rate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT)
        val created = runCatching {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(rate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(maxOf(minimum, CHUNK * 4))
                .build()
        }.getOrNull() ?: return
        val accent = MetronomePolicy.click(true, rate)
        val normal = MetronomePolicy.click(false, rate)
        val chunk = ShortArray(CHUNK)
        var cursor = 0L
        track = created
        try {
            created.play()
            while (run == generation) {
                for (index in chunk.indices) {
                    val frame = cursor + index
                    val beat = MetronomePolicy.beatAt(frame, perBeat)
                    val position = (frame - beat * perBeat).toInt()
                    val click = if (beat % perBar == 0L) accent else normal
                    chunk[index] = if (position < click.size) click[position] else 0
                }
                created.write(chunk, 0, chunk.size)
                cursor += chunk.size
            }
        } catch (_: RuntimeException) {
        } finally {
            track = null
            runCatching {
                created.pause()
                created.flush()
            }
            created.release()
        }
    }

    private companion object {
        const val THREAD_NAME = "tocaai-metronome"
        const val CHUNK = 512
        const val JOIN_MS = 400L
        const val UNSIGNED = 0xFFFFFFFFL
    }
}
