package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sqrt

internal object ChromaPolicy {
    const val WINDOW = 8192
    const val MIN_HZ = 70f
    const val MAX_HZ = 2200f
    const val MIN_SIMILARITY = 0.8f
    const val MARGIN = 0.03f
    private const val PEAK_FLOOR = 0.04f
    private const val MAX_DRIFT = 0.4f
    private const val HARMONIC_WEIGHT = 0.6f
    private const val TINY = 1e-9f
    private val overtones = intArrayOf(0, 12, 19, 24, 28, 31)
    private val types = listOf(ChordType.MAJOR, ChordType.MINOR, ChordType.DOM7, ChordType.MIN7, ChordType.MAJ7)
    val candidates: List<Chord> = (0 until 12).flatMap { root -> types.map { Chord(root, it) } }

    fun chroma(samples: FloatArray, sampleRate: Int = PitchPolicy.SAMPLE_RATE): FloatArray {
        val bins = FloatArray(12)
        if (PitchPolicy.rms(samples) < PitchPolicy.SILENCE_RMS) return bins
        val magnitudes = SpectrumPolicy.magnitudes(samples)
        val floor = (magnitudes.maxOrNull() ?: 0f) * PEAK_FLOOR
        val resolution = sampleRate.toFloat() / samples.size
        val first = (MIN_HZ / resolution).toInt().coerceAtLeast(2)
        val last = (MAX_HZ / resolution).toInt().coerceAtMost(magnitudes.size - 2)
        for (bin in first..last) {
            val at = magnitudes[bin]
            if (at <= floor || at <= magnitudes[bin - 1] || at < magnitudes[bin + 1]) continue
            val before = ln(magnitudes[bin - 1] + TINY)
            val peak = ln(at + TINY)
            val after = ln(magnitudes[bin + 1] + TINY)
            val bend = before - 2f * peak + after
            val shift = if (abs(bend) > TINY) 0.5f * (before - after) / bend else 0f
            val midi = NotePolicy.midi((bin + shift) * resolution)
            val nearest = midi.roundToInt()
            if (abs(midi - nearest) > MAX_DRIFT) continue
            bins[Math.floorMod(nearest, 12)] += sqrt(at)
        }
        val top = bins.maxOrNull() ?: 0f
        if (top > 0f) for (index in bins.indices) bins[index] /= top
        return bins
    }

    fun template(chord: Chord): FloatArray {
        val bins = FloatArray(12)
        chord.type.intervals.forEach { interval ->
            overtones.forEachIndexed { order, offset ->
                bins[Math.floorMod(chord.root + interval + offset, 12)] += HARMONIC_WEIGHT.pow(order)
            }
        }
        return bins
    }

    fun similarity(chroma: FloatArray, chord: Chord): Float {
        val shape = template(chord)
        var dot = 0f
        var left = 0f
        var right = 0f
        for (index in 0 until 12) {
            dot += chroma[index] * shape[index]
            left += chroma[index] * chroma[index]
            right += shape[index] * shape[index]
        }
        val norm = sqrt(left) * sqrt(right)
        return if (norm > TINY) dot / norm else 0f
    }

    fun best(chroma: FloatArray): Pair<Chord, Float>? {
        if (chroma.all { it == 0f }) return null
        return candidates.map { it to similarity(chroma, it) }.maxBy { it.second }
    }

    fun matches(chroma: FloatArray, target: Chord): Boolean {
        val best = best(chroma) ?: return false
        val score = similarity(chroma, target)
        return score >= MIN_SIMILARITY && score >= best.second - MARGIN
    }

    fun smooth(previous: FloatArray, next: FloatArray, weight: Float): FloatArray =
        FloatArray(12) { index -> previous[index] * (1f - weight) + next[index] * weight }
}
