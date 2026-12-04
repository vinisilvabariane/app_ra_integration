package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.mapper.WavMapper
import com.raintegration.feature.ar.state.ToySound
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToySynthPolicyTest {

    @Test
    fun everySoundIsShortAudibleAndClickFree() {
        ToySound.entries.forEach { sound ->
            val samples = ToySynthPolicy.samples(sound)
            val seconds = samples.size / ToySynthPolicy.SAMPLE_RATE.toFloat()
            assertTrue("$sound duration $seconds", seconds in 0.05f..0.8f)
            assertTrue("$sound is silent", samples.maxOf { abs(it.toInt()) } > 20_000)
            assertEquals("$sound starts with a click", 0, samples.first().toInt())
            assertTrue("$sound ends with a click", abs(samples.last().toInt()) < 600)
        }
    }

    @Test
    fun soundsAreDeterministic() {
        assertTrue(ToySynthPolicy.samples(ToySound.THROW).contentEquals(ToySynthPolicy.samples(ToySound.THROW)))
    }

    @Test
    fun wavHeaderDescribesMono16BitPcm() {
        val samples = ShortArray(100) { it.toShort() }
        val wav = WavMapper.encode(samples, 22050)
        assertEquals(WavMapper.HEADER_BYTES + 200, wav.size)
        assertEquals("RIFF", String(wav, 0, 4, Charsets.US_ASCII))
        assertEquals("WAVE", String(wav, 8, 4, Charsets.US_ASCII))
        assertEquals(0x22, wav[24].toInt())
        assertEquals(0x56, wav[25].toInt())
        assertEquals(200, wav[40].toInt() and 0xFF)
        assertEquals(1, wav[46].toInt())
    }
}
