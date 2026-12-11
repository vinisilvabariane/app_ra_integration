package com.raintegration.feature.music.helper

import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.PitchReading
import com.raintegration.feature.music.policy.NotePolicy
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.abs

internal class PitchTracker {
    private val recent = ArrayDeque<Float>()
    private var heardMs = Long.MIN_VALUE

    var reading by mutableStateOf<PitchReading?>(null)
        private set

    var level by mutableFloatStateOf(0f)
        private set

    fun feed(hz: Float?, level: Float, nowMs: Long, instrument: Instrument) {
        this.level = level
        if (hz == null) {
            if (heardMs == Long.MIN_VALUE || nowMs - heardMs > HOLD_MS) clear()
            return
        }
        val last = recent.lastOrNull()
        if (last != null && abs(NotePolicy.midi(hz) - NotePolicy.midi(last)) > JUMP_SEMITONES) recent.clear()
        recent.addLast(hz)
        while (recent.size > SIZE) recent.removeFirst()
        heardMs = nowMs
        reading = NotePolicy.read(recent.sorted()[recent.size / 2], instrument)
    }

    fun clear() {
        recent.clear()
        reading = null
    }

    private companion object {
        const val SIZE = 5
        const val HOLD_MS = 700L
        const val JUMP_SEMITONES = 1.2f
    }
}
