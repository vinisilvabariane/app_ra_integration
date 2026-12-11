package com.raintegration.feature.music.helper

import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.PitchPolicy
import com.raintegration.feature.music.policy.TonePolicy
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.io.Closeable
import java.util.concurrent.Executors

internal class TonePlayer : Closeable {
    private val worker = Executors.newSingleThreadExecutor()
    private var track: AudioTrack? = null

    fun play(hz: Float) = render { TonePolicy.pluck(hz, PitchPolicy.SAMPLE_RATE) }

    fun chord(midis: List<Int>) = render { TonePolicy.strum(midis.map(NotePolicy::hz), PitchPolicy.SAMPLE_RATE) }

    fun melody(midis: List<Int>) = render { TonePolicy.melody(midis.map(NotePolicy::hz), PitchPolicy.SAMPLE_RATE) }

    fun progression(chords: List<List<Int>>) =
        render { TonePolicy.progression(chords.map { it.map(NotePolicy::hz) }, PitchPolicy.SAMPLE_RATE) }

    private fun render(build: () -> ShortArray) {
        if (worker.isShutdown) return
        worker.execute {
            release()
            val data = build()
            if (data.isEmpty()) return@execute
            val created = runCatching {
                AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_MEDIA)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build(),
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(PitchPolicy.SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build(),
                    )
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .setBufferSizeInBytes(data.size * 2)
                    .build()
            }.getOrNull() ?: return@execute
            created.write(data, 0, data.size)
            created.play()
            track = created
        }
    }

    override fun close() {
        if (worker.isShutdown) return
        worker.execute { release() }
        worker.shutdown()
    }

    private fun release() {
        track?.let { runCatching { it.stop() }; it.release() }
        track = null
    }
}
