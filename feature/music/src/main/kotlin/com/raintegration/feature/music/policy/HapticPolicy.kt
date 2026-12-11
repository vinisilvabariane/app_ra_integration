package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.HapticPulse
import kotlin.math.abs

internal object HapticPolicy {
    const val TAP_GAP_MS = 90L
    const val IDLE_MS = 250L
    private const val FAR_CENTS = 50f
    private const val NEAR_GAP_MS = 220L
    private const val FAR_GAP_MS = 900L

    fun pulse(cents: Float?): HapticPulse? = when {
        cents == null -> null
        NotePolicy.inTune(cents) -> HapticPulse(onMs = 70L, count = 2, gapMs = 1000L)
        cents < 0f -> HapticPulse(onMs = 240L, count = 1, gapMs = gap(cents))
        else -> HapticPulse(onMs = 35L, count = 3, gapMs = gap(cents))
    }

    fun timings(pulse: HapticPulse): LongArray {
        val list = mutableListOf(0L)
        repeat(pulse.count) { index ->
            if (index > 0) list += TAP_GAP_MS
            list += pulse.onMs
        }
        return list.toLongArray()
    }

    fun period(pulse: HapticPulse): Long = timings(pulse).sum() + pulse.gapMs

    fun meaning(cents: Float?): String = when {
        cents == null -> "Toque uma corda"
        NotePolicy.inTune(cents) -> "Dois toques: afinado"
        cents < 0f -> "Vibração longa: está grave, aperte a tarraxa"
        else -> "Tremidinho: está agudo, solte a tarraxa"
    }

    private fun gap(cents: Float): Long {
        val far = (abs(cents) / FAR_CENTS).coerceIn(0f, 1f)
        return NEAR_GAP_MS + ((FAR_GAP_MS - NEAR_GAP_MS) * far).toLong()
    }
}
