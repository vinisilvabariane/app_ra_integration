package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.PitchReading
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

internal object NotePolicy {
    const val A4_HZ = 440f
    const val A4_MIDI = 69
    const val IN_TUNE_CENTS = 5f
    const val CLOSE_CENTS = 15f
    private const val LN2 = 0.6931472f
    private val letters = arrayOf("C", "C♯", "D", "D♯", "E", "F", "F♯", "G", "G♯", "A", "A♯", "B")
    private val solfege = arrayOf("Dó", "Dó♯", "Ré", "Ré♯", "Mi", "Fá", "Fá♯", "Sol", "Sol♯", "Lá", "Lá♯", "Si")

    fun midi(hz: Float): Float = A4_MIDI + 12f * ln(hz / A4_HZ) / LN2

    fun hz(midi: Int): Float = A4_HZ * 2f.pow((midi - A4_MIDI) / 12f)

    fun cents(hz: Float, midi: Int): Float = 1200f * ln(hz / hz(midi)) / LN2

    fun folded(hz: Float, midi: Int): Float {
        var cents = cents(hz, midi)
        while (cents > 600f) cents -= 1200f
        while (cents < -600f) cents += 1200f
        return cents
    }

    fun read(hz: Float, instrument: Instrument): PitchReading {
        val target = target(hz, instrument)
        return PitchReading(hz, target, cents(hz, target))
    }

    fun target(hz: Float, instrument: Instrument): Int {
        if (instrument.strings.isEmpty()) return midi(hz).roundToInt()
        return instrument.strings.minBy { abs(cents(hz, it)) }
    }

    fun letter(midi: Int): String = letters[Math.floorMod(midi, 12)]

    fun solfege(midi: Int): String = solfege[Math.floorMod(midi, 12)]

    fun octave(midi: Int): Int = Math.floorDiv(midi, 12) - 1

    fun label(midi: Int): String = letter(midi) + octave(midi)

    fun inTune(cents: Float): Boolean = abs(cents) <= IN_TUNE_CENTS

    fun advice(cents: Float, chromatic: Boolean): String = when {
        inTune(cents) -> "Afinado"
        chromatic && cents < 0f -> "Abaixo da nota"
        chromatic -> "Acima da nota"
        cents < 0f -> "Aperte a corda · está baixo"
        else -> "Solte a corda · está alto"
    }
}
