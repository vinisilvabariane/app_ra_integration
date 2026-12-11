package com.raintegration.feature.music.policy

import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.roundToLong
import kotlin.math.sin

internal object MetronomePolicy {
    const val MIN_BPM = 30
    const val MAX_BPM = 240
    const val DEFAULT_BPM = 90
    const val DEFAULT_BEATS = 4
    const val MAX_BEATS = 7
    private const val CLICK_SECONDS = 0.035f
    private const val ACCENT_HZ = 1760f
    private const val BEAT_HZ = 1175f
    private const val VOLUME = 0.6f
    const val TAP_RESET_MS = 2000L
    const val SWING_DEGREES = 24.0
    val METERS = listOf(2 to "2/4", 3 to "3/4", 4 to "4/4", 6 to "6/8")
    private const val MAX_TAP_GAP_MS = 2000L

    fun clamp(bpm: Int): Int = bpm.coerceIn(MIN_BPM, MAX_BPM)

    fun framesPerBeat(bpm: Int, sampleRate: Int): Long = (sampleRate * 60.0 / clamp(bpm)).roundToLong()

    fun click(accent: Boolean, sampleRate: Int): ShortArray {
        val count = (sampleRate * CLICK_SECONDS).toInt()
        val step = (2.0 * PI * (if (accent) ACCENT_HZ else BEAT_HZ) / sampleRate).toFloat()
        val fall = count / 5f
        return ShortArray(count) { index ->
            val envelope = exp(-index / fall)
            (sin(step * index) * envelope * VOLUME * Short.MAX_VALUE).toInt().toShort()
        }
    }

    fun tapTempo(tapsMs: List<Long>): Int? {
        val gaps = tapsMs.takeLast(5).zipWithNext { a, b -> b - a }.filter { it in 1..MAX_TAP_GAP_MS }
        if (gaps.isEmpty()) return null
        val middle = gaps.sorted()[gaps.size / 2]
        return clamp((60000.0 / middle).roundToLong().toInt())
    }

    fun beatAt(frames: Long, framesPerBeat: Long): Long = if (framesPerBeat <= 0L) 0L else frames / framesPerBeat

    fun phase(frames: Long, framesPerBeat: Long): Float =
        if (framesPerBeat <= 0L) 0f else (frames % framesPerBeat).toFloat() / framesPerBeat

    fun tempoName(bpm: Int): String = when {
        bpm < 60 -> "Largo"
        bpm < 76 -> "Adagio"
        bpm < 108 -> "Andante"
        bpm < 120 -> "Moderato"
        bpm < 168 -> "Allegro"
        else -> "Presto"
    }
}
