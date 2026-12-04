package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.mapper.WavMapper
import com.raintegration.feature.ar.policy.ToySynthPolicy
import com.raintegration.feature.ar.state.ToySound
import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import java.io.Closeable
import java.io.File
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.Executors

internal class ToySoundPlayer(context: Context) : Closeable {
    private val directory = File(context.applicationContext.cacheDir, DIRECTORY)
    private val loader = Executors.newSingleThreadExecutor()
    private val ready = ConcurrentHashMap<ToySound, Int>()
    private val pool: SoundPool = SoundPool.Builder()
        .setMaxStreams(MAX_STREAMS)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build(),
        )
        .build()

    init {
        loader.execute {
            runCatching {
                directory.mkdirs()
                ToySound.entries.forEach { sound ->
                    val file = File(directory, "${sound.fileName}.wav")
                    file.writeBytes(WavMapper.encode(ToySynthPolicy.samples(sound), ToySynthPolicy.SAMPLE_RATE))
                    ready[sound] = pool.load(file.absolutePath, 1)
                }
            }
        }
    }

    fun play(sound: ToySound, volume: Float, rate: Float) {
        val id = ready[sound] ?: return
        val level = volume.coerceIn(0f, 1f)
        runCatching { pool.play(id, level, level, 1, 0, rate.coerceIn(MIN_RATE, MAX_RATE)) }
    }

    override fun close() {
        loader.shutdownNow()
        pool.release()
    }

    private companion object {
        const val DIRECTORY = "toy-sounds"
        const val MAX_STREAMS = 8
        const val MIN_RATE = 0.5f
        const val MAX_RATE = 2f
    }
}
