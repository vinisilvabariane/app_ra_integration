package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Chord
import com.raintegration.feature.music.model.ChordType
import com.raintegration.feature.music.model.Lesson
import com.raintegration.feature.music.model.LessonRun
import com.raintegration.feature.music.model.QuizVisual
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ListenPoliciesTest {
    private fun strummed(chord: Chord): FloatArray {
        val shape = QuizPolicy.openShape(chord)
        assertNotNull(shape)
        val audio = TonePolicy.strum(shape!!.midis.map(NotePolicy::hz), PitchPolicy.SAMPLE_RATE)
        val start = PitchPolicy.SAMPLE_RATE / 5
        return FloatArray(ChromaPolicy.WINDOW) { index -> audio[start + index] / 32768f }
    }

    @Test
    fun spectrumFindsASineAtTheRightBin() {
        val size = 4096
        val bin = 100
        val samples = FloatArray(size) { index -> sin(2.0 * PI * bin * index / size).toFloat() }
        val magnitudes = SpectrumPolicy.magnitudes(samples)
        assertEquals(bin, magnitudes.indices.maxBy { magnitudes[it] })
    }

    @Test
    fun recognizesStrummedOpenChords() {
        val chords = listOf(
            Chord(4, ChordType.MINOR),
            Chord(9, ChordType.MINOR),
            Chord(4, ChordType.MAJOR),
            Chord(9, ChordType.MAJOR),
            Chord(0, ChordType.MAJOR),
            Chord(7, ChordType.MAJOR),
            Chord(2, ChordType.MAJOR),
            Chord(2, ChordType.MINOR),
            Chord(9, ChordType.DOM7),
            Chord(2, ChordType.DOM7),
        )
        chords.forEach { chord ->
            val chroma = ChromaPolicy.chroma(strummed(chord))
            assertTrue(TheoryPolicy.chordName(chord), ChromaPolicy.matches(chroma, chord))
        }
    }

    @Test
    fun rejectsTheWrongChord() {
        val minor = ChromaPolicy.chroma(strummed(Chord(9, ChordType.MINOR)))
        assertFalse(ChromaPolicy.matches(minor, Chord(9, ChordType.MAJOR)))
        assertFalse(ChromaPolicy.matches(minor, Chord(4, ChordType.MAJOR)))
        val major = ChromaPolicy.chroma(strummed(Chord(7, ChordType.MAJOR)))
        assertFalse(ChromaPolicy.matches(major, Chord(0, ChordType.MAJOR)))
        assertFalse(ChromaPolicy.matches(major, Chord(4, ChordType.MINOR)))
    }

    @Test
    fun silenceHearsNothing() {
        val chroma = ChromaPolicy.chroma(FloatArray(ChromaPolicy.WINDOW))
        assertNull(ChromaPolicy.best(chroma))
        assertFalse(ChromaPolicy.matches(chroma, Chord(0, ChordType.MAJOR)))
    }

    @Test
    fun noteMatchingAllowsAnyOctaveOnlyWhenAsked() {
        assertTrue(ListenPolicy.noteMatches(NotePolicy.hz(57), 57, anyOctave = false))
        assertFalse(ListenPolicy.noteMatches(NotePolicy.hz(45), 57, anyOctave = false))
        assertTrue(ListenPolicy.noteMatches(NotePolicy.hz(45), 57, anyOctave = true))
        assertFalse(ListenPolicy.noteMatches(NotePolicy.hz(58), 57, anyOctave = true))
        assertFalse(ListenPolicy.noteMatches(null, 57, anyOctave = true))
        var hold = 0
        repeat(ListenPolicy.HOLD_FRAMES) { hold = ListenPolicy.step(hold, true) }
        assertEquals(1f, ListenPolicy.progress(hold), 0.0001f)
        assertEquals(ListenPolicy.HOLD_FRAMES - 2, ListenPolicy.step(hold, false))
    }

    @Test
    fun hapticPulseTellsFlatSharpAndInTuneApart() {
        assertNull(HapticPolicy.pulse(null))
        val tuned = HapticPolicy.pulse(1f)!!
        val flat = HapticPolicy.pulse(-30f)!!
        val sharp = HapticPolicy.pulse(30f)!!
        assertEquals(2, tuned.count)
        assertTrue(flat.onMs > sharp.onMs)
        assertTrue(sharp.count > flat.count)
        assertTrue(HapticPolicy.pulse(-45f)!!.gapMs > HapticPolicy.pulse(-10f)!!.gapMs)
        assertEquals(listOf(0L, 35L, 90L, 35L, 90L, 35L), HapticPolicy.timings(sharp).toList())
    }

    @Test
    fun playQuestionsAreHeardOrSkippedWithoutLosingHearts() {
        val questions = QuizPolicy.questions(Lesson.FIRST_CHORDS, Random(3))
        assertEquals(LessonPolicy.PRACTICE_QUESTIONS, questions.size)
        assertTrue(questions.all { it.visual is QuizVisual.Play })
        var run = LessonRun(Lesson.FIRST_CHORDS, questions, hearts = LessonPolicy.HEARTS)
        assertEquals(run, LessonPolicy.pick(run, 0))
        run = LessonPolicy.advance(LessonPolicy.heard(run))
        run = LessonPolicy.skip(run)
        assertTrue(run.skipped)
        run = LessonPolicy.advance(run)
        assertFalse(run.skipped)
        run = LessonPolicy.advance(LessonPolicy.heard(run))
        run = LessonPolicy.advance(LessonPolicy.heard(run))
        assertTrue(run.done)
        assertEquals(LessonPolicy.HEARTS, run.hearts)
        assertEquals(3, run.stars)
        assertEquals(LessonPolicy.xp(3, 3), run.xp)
        val progression = QuizPolicy.questions(Lesson.PLAY_PROGRESSION, Random(5))
        assertEquals(4, progression.size)
    }
}
