package com.raintegration.feature.music.policy

import kotlin.math.abs
import kotlin.math.min
import kotlin.math.sqrt

internal object PitchPolicy {
    const val SAMPLE_RATE = 44100
    const val WINDOW = 4096
    const val HOP = 1024
    const val MIN_HZ = 38f
    const val MAX_HZ = 1400f
    const val SILENCE_RMS = 0.008f
    private const val THRESHOLD = 0.12f
    private const val TINY = 1e-9f

    fun rms(samples: FloatArray): Float {
        if (samples.isEmpty()) return 0f
        var sum = 0f
        for (value in samples) sum += value * value
        return sqrt(sum / samples.size)
    }

    fun detect(samples: FloatArray, sampleRate: Int = SAMPLE_RATE): Float? {
        if (samples.size < 64 || rms(samples) < SILENCE_RMS) return null
        val tauMin = (sampleRate / MAX_HZ).toInt().coerceAtLeast(2)
        val tauMax = min((sampleRate / MIN_HZ).toInt(), samples.size / 2)
        if (tauMax <= tauMin + 1) return null
        val width = samples.size - tauMax
        val curve = FloatArray(tauMax + 1)
        curve[0] = 1f
        var running = 0f
        for (tau in 1..tauMax) {
            var sum = 0f
            for (index in 0 until width) {
                val delta = samples[index] - samples[index + tau]
                sum += delta * delta
            }
            running += sum
            curve[tau] = if (running > TINY) sum * tau / running else 1f
        }
        var tau = tauMin
        var found = -1
        while (tau <= tauMax) {
            if (curve[tau] < THRESHOLD) {
                while (tau + 1 <= tauMax && curve[tau + 1] < curve[tau]) tau++
                found = tau
                break
            }
            tau++
        }
        if (found < 0) return null
        val refined = if (found in 1 until tauMax) {
            val before = curve[found - 1]
            val at = curve[found]
            val after = curve[found + 1]
            val bend = before - 2f * at + after
            if (abs(bend) > TINY) found + (before - after) / (2f * bend) else found.toFloat()
        } else {
            found.toFloat()
        }
        val hz = sampleRate / refined
        return if (hz in MIN_HZ..MAX_HZ) hz else null
    }
}
