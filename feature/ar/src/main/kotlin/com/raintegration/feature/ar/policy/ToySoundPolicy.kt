package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.ToyShape
import kotlin.math.pow

internal object ToySoundPolicy {
    const val COMBO_WINDOW_MS = 1400L
    const val MAX_IMPACT_SOUNDS_PER_FRAME = 3
    const val STRONG_IMPACT_SPEED = 1.3f
    private const val MIN_RATE = 0.5f
    private const val MAX_RATE = 2f
    private const val MIN_VOLUME = 0.12f
    private const val FULL_VOLUME_SPEED = 2.6f
    private const val SEMITONES_PER_OCTAVE = 12f
    private val pentatonic = intArrayOf(0, 2, 4, 7, 9, 12, 14, 16)
    private val shapeSemitones = mapOf(ToyShape.CUBE to 0, ToyShape.BALL to 7, ToyShape.CYLINDER to -5, ToyShape.CONE to 4)

    fun nextCombo(previous: Int, sinceLastMs: Long): Int =
        if (sinceLastMs in 0..COMBO_WINDOW_MS) (previous + 1).coerceAtMost(pentatonic.lastIndex) else 0

    fun comboRate(combo: Int): Float = rate(pentatonic[combo.coerceIn(0, pentatonic.lastIndex)].toFloat())

    fun impactRate(shape: ToyShape, scale: Float): Float {
        val size = -SEMITONES_PER_OCTAVE * log2(scale.coerceAtLeast(0.1f))
        return rate((shapeSemitones[shape] ?: 0) + size)
    }

    fun impactVolume(speed: Float): Float = (speed / FULL_VOLUME_SPEED).coerceIn(MIN_VOLUME, 1f)

    private fun rate(semitones: Float): Float = 2f.pow(semitones / SEMITONES_PER_OCTAVE).coerceIn(MIN_RATE, MAX_RATE)

    private fun log2(value: Float): Float = kotlin.math.ln(value) / kotlin.math.ln(2f)
}
