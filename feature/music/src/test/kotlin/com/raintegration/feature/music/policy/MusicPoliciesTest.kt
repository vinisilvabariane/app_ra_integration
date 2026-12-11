package com.raintegration.feature.music.policy

import com.raintegration.feature.music.model.Instrument
import com.raintegration.feature.music.model.TrainerRange
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random

class MusicPoliciesTest {
    private fun tone(hz: Float, harmonics: Boolean = false): FloatArray {
        val rate = PitchPolicy.SAMPLE_RATE
        return FloatArray(PitchPolicy.WINDOW) { index ->
            val phase = 2.0 * PI * hz * index / rate
            var value = 0.5 * sin(phase)
            if (harmonics) value += 0.3 * sin(2 * phase) + 0.2 * sin(3 * phase)
            value.toFloat()
        }
    }

    @Test
    fun detectsPureTonesAcrossGuitarRange() {
        listOf(41.2f, 82.41f, 110f, 196f, 329.63f, 440f, 880f).forEach { hz ->
            val found = PitchPolicy.detect(tone(hz))
            assertNotNull("no pitch for $hz", found)
            assertTrue("$hz -> $found", abs(found!! - hz) / hz < 0.005f)
        }
    }

    @Test
    fun detectsFundamentalOfRichTone() {
        val found = PitchPolicy.detect(tone(110f, harmonics = true))
        assertNotNull(found)
        assertEquals(110f, found!!, 0.6f)
    }

    @Test
    fun silenceHasNoPitch() {
        assertNull(PitchPolicy.detect(FloatArray(PitchPolicy.WINDOW)))
        assertNull(PitchPolicy.detect(FloatArray(PitchPolicy.WINDOW) { if (it % 2 == 0) 0.001f else -0.001f }))
    }

    @Test
    fun namesNotes() {
        assertEquals("A4", NotePolicy.label(69))
        assertEquals("E2", NotePolicy.label(40))
        assertEquals("C♯3", NotePolicy.label(49))
        assertEquals("Lá", NotePolicy.solfege(57))
        assertEquals(440f, NotePolicy.hz(69), 0.01f)
        assertEquals(82.41f, NotePolicy.hz(40), 0.01f)
    }

    @Test
    fun measuresCents() {
        assertEquals(0f, NotePolicy.cents(440f, 69), 0.01f)
        assertEquals(100f, NotePolicy.cents(NotePolicy.hz(70), 69), 0.05f)
        assertEquals(-17.0f, NotePolicy.cents(435.7f, 69), 0.5f)
        assertEquals(0f, NotePolicy.folded(880f, 69), 0.01f)
    }

    @Test
    fun picksNearestGuitarString() {
        assertEquals(40, NotePolicy.target(80f, Instrument.GUITAR))
        assertEquals(45, NotePolicy.target(112f, Instrument.GUITAR))
        assertEquals(64, NotePolicy.target(320f, Instrument.GUITAR))
        assertEquals(70, NotePolicy.target(466f, Instrument.CHROMATIC))
    }

    @Test
    fun givesTuningAdvice() {
        assertTrue(NotePolicy.inTune(4f))
        assertFalse(NotePolicy.inTune(-6f))
        assertEquals("Afinado", NotePolicy.advice(2f, false))
        assertTrue(NotePolicy.advice(-20f, false).startsWith("Aperte"))
        assertTrue(NotePolicy.advice(20f, false).startsWith("Solte"))
    }

    @Test
    fun synthesizesToneAtRequestedPitch() {
        val pcm = TonePolicy.pluck(220f, PitchPolicy.SAMPLE_RATE)
        val window = FloatArray(PitchPolicy.WINDOW) { pcm[2000 + it] / 32768f }
        assertEquals(220f, PitchPolicy.detect(window)!!, 1.5f)
    }

    @Test
    fun metronomeTiming() {
        assertEquals(44100L, MetronomePolicy.framesPerBeat(60, 44100))
        assertEquals(22050L, MetronomePolicy.framesPerBeat(120, 44100))
        assertEquals(MetronomePolicy.MAX_BPM, MetronomePolicy.clamp(999))
        assertEquals(2L, MetronomePolicy.beatAt(50000L, 22050L))
        assertEquals(0.5f, MetronomePolicy.phase(11025L, 22050L), 0.001f)
    }

    @Test
    fun tapTempoUsesMedianGap() {
        assertNull(MetronomePolicy.tapTempo(listOf(1000L)))
        assertEquals(120, MetronomePolicy.tapTempo(listOf(0L, 500L, 1000L, 1500L, 2600L)))
        assertEquals(60, MetronomePolicy.tapTempo(listOf(0L, 1000L)))
    }

    @Test
    fun trainerPicksNewNoteInRange() {
        val range = TrainerRange.LOW_VOICE
        val random = Random(7)
        repeat(50) {
            val note = TrainerPolicy.next(range, 50, random)
            assertTrue(note in range.low..range.high)
            assertTrue(note != 50)
        }
        assertTrue(TrainerPolicy.onPitch(-20f))
        assertFalse(TrainerPolicy.onPitch(30f))
    }

    @Test
    fun dialMapsCentsToAngle() {
        assertEquals(DialPolicy.START, DialPolicy.degrees(-50f), 0.01f)
        assertEquals(DialPolicy.START + DialPolicy.SWEEP / 2f, DialPolicy.degrees(0f), 0.01f)
        assertEquals(DialPolicy.START + DialPolicy.SWEEP, DialPolicy.degrees(500f), 0.01f)
    }
}
