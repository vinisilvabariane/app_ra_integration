package com.raintegration.feature.music.policy

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

internal object TonePolicy {
    const val SECONDS = 1.6f
    private const val VOLUME = 0.45f
    private const val ATTACK_SECONDS = 0.008f
    private const val DECAY = 2.4f
    private const val HARMONIC_DECAY = 0.9f
    private val harmonics = floatArrayOf(1f, 0.55f, 0.32f, 0.18f, 0.1f, 0.06f)

    fun pluck(hz: Float, sampleRate: Int, seconds: Float = SECONDS): ShortArray {
        val count = (sampleRate * seconds).toInt()
        val step = (2.0 * PI * hz / sampleRate).toFloat()
        val total = harmonics.sum()
        val tail = (count / 20).coerceAtLeast(1)
        return ShortArray(count) { index ->
            val time = index.toFloat() / sampleRate
            val attack = (time / ATTACK_SECONDS).coerceAtMost(1f)
            val left = count - index
            val fade = if (left < tail) left.toFloat() / tail else 1f
            val envelope = attack * exp(-DECAY * time) * fade
            var value = 0f
            harmonics.forEachIndexed { order, weight ->
                value += weight * exp(-order * HARMONIC_DECAY * time) * sin(step * (order + 1) * index)
            }
            (value / total * envelope * VOLUME * Short.MAX_VALUE).toInt().toShort()
        }
    }

    fun strum(hzs: List<Float>, sampleRate: Int, gapSeconds: Float = STRUM_GAP_SECONDS): ShortArray {
        val gap = (sampleRate * gapSeconds).toInt()
        return mix(hzs.mapIndexed { index, hz -> index * gap to pluck(hz, sampleRate, CHORD_SECONDS) }, hzs.size)
    }

    fun melody(hzs: List<Float>, sampleRate: Int, stepSeconds: Float = MELODY_STEP_SECONDS): ShortArray {
        val step = (sampleRate * stepSeconds).toInt()
        return mix(hzs.mapIndexed { index, hz -> index * step to pluck(hz, sampleRate, NOTE_SECONDS) }, 2)
    }

    fun progression(chords: List<List<Float>>, sampleRate: Int, stepSeconds: Float = PROGRESSION_STEP_SECONDS): ShortArray {
        val step = (sampleRate * stepSeconds).toInt()
        val gap = (sampleRate * STRUM_GAP_SECONDS).toInt()
        val parts = chords.flatMapIndexed { index, hzs ->
            hzs.mapIndexed { voice, hz -> index * step + voice * gap to pluck(hz, sampleRate, CHORD_SECONDS) }
        }
        return mix(parts, chords.maxOfOrNull { it.size } ?: 1)
    }

    private fun mix(parts: List<Pair<Int, ShortArray>>, voices: Int): ShortArray {
        if (parts.isEmpty()) return ShortArray(0)
        val length = parts.maxOf { it.first + it.second.size }
        val sum = FloatArray(length)
        parts.forEach { (offset, data) -> data.forEachIndexed { index, value -> sum[offset + index] += value.toFloat() } }
        val gain = 1f / kotlin.math.sqrt(voices.coerceAtLeast(1).toFloat())
        return ShortArray(length) { index ->
            (sum[index] * gain).coerceIn(Short.MIN_VALUE.toFloat(), Short.MAX_VALUE.toFloat()).toInt().toShort()
        }
    }

    private const val CHORD_SECONDS = 2.4f
    private const val NOTE_SECONDS = 0.9f
    private const val STRUM_GAP_SECONDS = 0.032f
    private const val MELODY_STEP_SECONDS = 0.3f
    private const val PROGRESSION_STEP_SECONDS = 1.1f
}
