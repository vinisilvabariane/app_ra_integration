package com.raintegration.feature.music.policy

import kotlin.math.abs

internal object ListenPolicy {
    const val HOLD_FRAMES = 14
    const val NOTE_CENTS = 40f
    const val SMOOTHING = 0.35f
    const val MIN_LEVEL = 0.01f
    const val MUTE_CHORD_MS = 2600L
    const val MUTE_NOTE_MS = 1800L

    fun noteMatches(hz: Float?, midi: Int, anyOctave: Boolean): Boolean {
        if (hz == null) return false
        val cents = if (anyOctave) NotePolicy.folded(hz, midi) else NotePolicy.cents(hz, midi)
        return abs(cents) <= NOTE_CENTS
    }

    fun step(hold: Int, matched: Boolean): Int = if (matched) (hold + 1).coerceAtMost(HOLD_FRAMES) else (hold - 2).coerceAtLeast(0)

    fun progress(hold: Int): Float = hold / HOLD_FRAMES.toFloat()
}
