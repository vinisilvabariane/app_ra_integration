package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.MusicStyle
import com.raintegration.feature.music.model.ScaleKind
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TheoryPoliciesTest {
    @Test
    fun namesChords() {
        assertEquals("C", TheoryPolicy.chordName(Chord(0, ChordType.MAJOR)))
        assertEquals("C♯m7", TheoryPolicy.chordName(Chord(1, ChordType.MIN7)))
        assertEquals("G7M", TheoryPolicy.chordName(Chord(7, ChordType.MAJ7)))
        assertEquals(listOf(9, 0, 4), TheoryPolicy.chordNotes(Chord(9, ChordType.MINOR)))
    }

    @Test
    fun buildsModes() {
        assertEquals(listOf(2, 4, 5, 7, 9, 11, 0), TheoryPolicy.scaleNotes(2, ScaleKind.DORIAN))
        assertEquals(listOf("T", "st", "T", "T", "T", "st", "T"), TheoryPolicy.steps(ScaleKind.DORIAN))
        assertEquals("♯4", TheoryPolicy.degree(6, ScaleKind.LYDIAN))
        assertEquals("♭5", TheoryPolicy.degree(6, ScaleKind.LOCRIAN))
        assertEquals("♭5", TheoryPolicy.degree(6, ScaleKind.BLUES))
    }

    @Test
    fun harmonicFieldOfMajorScale() {
        val field = TheoryPolicy.harmonicField(0, ScaleKind.IONIAN).map(TheoryPolicy::chordName)
        assertEquals(listOf("C7M", "Dm7", "Em7", "F7M", "G7", "Am7", "Bm7(♭5)"), field)
        assertTrue(TheoryPolicy.harmonicField(0, ScaleKind.MINOR_PENTATONIC).isEmpty())
    }

    @Test
    fun progressionFollowsKey() {
        val pop = TheoryPolicy.progression(7, MusicStyle.POP).map(TheoryPolicy::chordName)
        assertEquals(listOf("G", "D", "Em", "C"), pop)
    }

    @Test
    fun findsOpenGuitarShapes() {
        val c = ChordShapePolicy.shapes(Instrument.GUITAR.strings, Chord(0, ChordType.MAJOR))
        assertEquals(listOf(-1, 3, 2, 0, 1, 0), c.first().frets)
        val e = ChordShapePolicy.shapes(Instrument.GUITAR.strings, Chord(4, ChordType.MAJOR))
        assertEquals(listOf(0, 2, 2, 1, 0, 0), e.first().frets)
        val am = ChordShapePolicy.shapes(Instrument.GUITAR.strings, Chord(9, ChordType.MINOR))
        assertEquals(listOf(-1, 0, 2, 2, 1, 0), am.first().frets)
    }

    @Test
    fun findsUkuleleShapes() {
        val c = ChordShapePolicy.shapes(Instrument.UKULELE.strings, Chord(0, ChordType.MAJOR))
        assertEquals(listOf(0, 0, 0, 3), c.first().frets)
    }

    @Test
    fun everyShapeContainsTheChord() {
        Instrument.entries.filter { it.strings.isNotEmpty() }.forEach { instrument ->
            (0 until 12).forEach { root ->
                ChordType.entries.forEach { type ->
                    val chord = Chord(root, type)
                    val required = type.required.map { TheoryPolicy.pc(root + it) }.toSet()
                    val shapes = ChordShapePolicy.shapes(instrument.strings, chord)
                    assertTrue(shapes.size <= ChordShapePolicy.MAX_SHAPES)
                    shapes.forEach { shape ->
                        assertTrue("$instrument $chord ${shape.frets}", shape.midis.map(TheoryPolicy::pc).containsAll(required))
                        assertTrue(shape.highest - shape.lowest < ChordShapePolicy.SPAN)
                    }
                }
            }
        }
        assertTrue(ChordShapePolicy.shapes(Instrument.GUITAR.strings, Chord(2, ChordType.MIN7)).isNotEmpty())
    }

    @Test
    fun writesTab() {
        val c = ChordShapePolicy.shapes(Instrument.GUITAR.strings, Chord(0, ChordType.MAJOR)).first()
        assertEquals("x 3 2 0 1 0", ChordShapePolicy.tab(c))
    }
}
