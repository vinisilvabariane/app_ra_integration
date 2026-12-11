package com.raintegration.feature.music.helper

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.policy.ChromaPolicy
import com.raintegration.feature.music.policy.ListenPolicy
import com.raintegration.feature.music.policy.NotePolicy
import com.raintegration.feature.music.policy.TheoryPolicy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.roundToInt

internal class ListenSession {
    private var hold = 0
    private var smooth = FloatArray(12)
    private var muteUntil = Long.MIN_VALUE
    private var fired = false

    var progress by mutableFloatStateOf(0f)
        private set

    var level by mutableFloatStateOf(0f)
        private set

    var heard by mutableStateOf<String?>(null)
        private set

    fun reset() {
        hold = 0
        smooth = FloatArray(12)
        fired = false
        progress = 0f
        heard = null
    }

    fun mute(untilMs: Long) {
        muteUntil = untilMs
        hold = 0
        progress = 0f
    }

    fun chord(chroma: FloatArray, level: Float, atMs: Long, target: Chord): Boolean {
        this.level = level
        if (atMs < muteUntil || fired) return false
        smooth = ChromaPolicy.smooth(smooth, chroma, ListenPolicy.SMOOTHING)
        val loud = level >= ListenPolicy.MIN_LEVEL
        heard = if (loud) ChromaPolicy.best(smooth)?.first?.let(TheoryPolicy::chordName) else null
        return advance(loud && ChromaPolicy.matches(smooth, target))
    }

    fun note(hz: Float?, level: Float, atMs: Long, midi: Int, anyOctave: Boolean): Boolean {
        this.level = level
        if (atMs < muteUntil || fired) return false
        heard = hz?.let { NotePolicy.letter(NotePolicy.midi(it).roundToInt()) }
        return advance(ListenPolicy.noteMatches(hz, midi, anyOctave))
    }

    private fun advance(matched: Boolean): Boolean {
        hold = ListenPolicy.step(hold, matched)
        progress = ListenPolicy.progress(hold)
        if (hold >= ListenPolicy.HOLD_FRAMES) {
            fired = true
            return true
        }
        return false
    }
}
