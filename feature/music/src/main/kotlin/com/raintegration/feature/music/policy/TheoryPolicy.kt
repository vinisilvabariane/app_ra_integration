package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.ScaleKind

internal object TheoryPolicy {
    const val ROOT_OCTAVE_MIDI = 48
    const val FRETBOARD_FRETS = 15
    private val degreeNames = arrayOf("1", "♭2", "2", "♭3", "3", "4", "♭5", "5", "♭6", "6", "♭7", "7")
    private val intervalNames = arrayOf(
        "tônica", "2ª menor", "2ª maior", "3ª menor", "3ª maior", "4ª justa",
        "trítono", "5ª justa", "6ª menor", "6ª maior", "7ª menor", "7ª maior",
    )

    fun pc(value: Int): Int = Math.floorMod(value, 12)

    fun noteName(pc: Int): String = NotePolicy.letter(pc(pc))

    fun chordName(chord: Chord): String = noteName(chord.root) + chord.type.symbol

    fun chordNotes(chord: Chord): List<Int> = chord.type.intervals.map { pc(chord.root + it) }

    fun scaleNotes(root: Int, scale: ScaleKind): List<Int> = scale.intervals.map { pc(root + it) }

    fun degree(interval: Int, scale: ScaleKind): String {
        val step = pc(interval)
        if (step == 6 && scale.intervals.contains(7) && !scale.intervals.contains(5)) return "♯4"
        return degreeNames[step]
    }

    fun chordDegree(interval: Int): String = when (pc(interval)) {
        2 -> "9"
        else -> degreeNames[pc(interval)]
    }

    fun intervalName(interval: Int): String = intervalNames[pc(interval)]

    fun steps(scale: ScaleKind): List<String> {
        val notes = scale.intervals + 12
        return notes.zipWithNext { a, b ->
            when (b - a) {
                1 -> "st"
                2 -> "T"
                3 -> "T½"
                else -> "${b - a}st"
            }
        }
    }

    fun progression(key: Int, style: MusicStyle): List<Chord> = style.steps.map { Chord(pc(key + it.offset), it.type) }

    fun harmonicField(root: Int, scale: ScaleKind): List<Chord> {
        if (scale.intervals.size != 7) return emptyList()
        return scale.intervals.indices.map { index ->
            val at = { step: Int ->
                val position = index + step
                scale.intervals[position % 7] + 12 * (position / 7)
            }
            val base = at(0)
            val third = at(2) - base
            val fifth = at(4) - base
            val seventh = at(6) - base
            val type = when {
                third == 4 && fifth == 7 && seventh == 11 -> ChordType.MAJ7
                third == 4 && fifth == 7 -> ChordType.DOM7
                third == 3 && fifth == 7 -> ChordType.MIN7
                third == 3 && fifth == 6 && seventh == 10 -> ChordType.MIN7B5
                third == 3 && fifth == 6 -> ChordType.DIM7
                third == 4 && fifth == 8 -> ChordType.AUG
                else -> ChordType.MAJOR
            }
            Chord(pc(root + base), type)
        }
    }

    fun voiced(chord: Chord): List<Int> {
        val root = ROOT_OCTAVE_MIDI + chord.root
        return chord.type.intervals.map { root + if (it < chord.type.intervals.first()) it + 12 else it }.sorted()
    }

    fun roman(index: Int): String = arrayOf("I", "II", "III", "IV", "V", "VI", "VII")[index % 7]

    val MODES = listOf(
        ScaleKind.IONIAN,
        ScaleKind.DORIAN,
        ScaleKind.PHRYGIAN,
        ScaleKind.LYDIAN,
        ScaleKind.MIXOLYDIAN,
        ScaleKind.AEOLIAN,
        ScaleKind.LOCRIAN,
    )

    fun modeColor(kind: ScaleKind): String = when (kind) {
        ScaleKind.IONIAN -> "7 maior"
        ScaleKind.DORIAN -> "6 maior"
        ScaleKind.PHRYGIAN -> "♭2"
        ScaleKind.LYDIAN -> "♯4"
        ScaleKind.MIXOLYDIAN -> "♭7"
        ScaleKind.AEOLIAN -> "♭6"
        ScaleKind.LOCRIAN -> "♭5"
        else -> ""
    }
}
