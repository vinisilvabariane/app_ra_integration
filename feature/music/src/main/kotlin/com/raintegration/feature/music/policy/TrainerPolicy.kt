package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.TrainerRange
import kotlin.math.abs
import kotlin.random.Random

internal object TrainerPolicy {
    const val TOLERANCE_CENTS = 25f
    const val HOLD_MS = 1000L
    const val NEXT_AFTER_MS = 1400L
    const val TRAIL_SIZE = 140
    const val GRAPH_CENTS = 100f
    const val MAX_STEP_MS = 200L

    fun next(range: TrainerRange, previous: Int?, random: Random): Int {
        val notes = (range.low..range.high).filter { it != previous }
        return notes[random.nextInt(notes.size)]
    }

    fun onPitch(cents: Float): Boolean = abs(cents) <= TOLERANCE_CENTS

    fun advice(cents: Float?, done: Boolean): String = when {
        done -> "Acertou! Próxima nota…"
        cents == null -> "Cante ou toque a nota alvo"
        onPitch(cents) -> "Isso! Segure a nota"
        cents < 0f -> "Suba um pouco · mais agudo"
        else -> "Desça um pouco · mais grave"
    }
}
