package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.ToySound
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.pow
import kotlin.math.sin

internal object ToySynthPolicy {
    const val SAMPLE_RATE = 22050
    private const val TWO_PI = (2.0 * PI).toFloat()
    private const val PEAK = 0.82f
    private const val FADE_IN_SECONDS = 0.002f
    private const val FADE_OUT_SECONDS = 0.012f
    private const val NOISE_MULTIPLIER = 1103515245
    private const val NOISE_INCREMENT = 12345
    private const val NOISE_RANGE = 32768f
    private val startNotes = floatArrayOf(523.25f, 659.25f, 783.99f, 1046.5f)
    private val sweepNotes = floatArrayOf(783.99f, 659.25f, 523.25f, 392f)
    private val pickNotes = floatArrayOf(1318.5f, 1760f)

    fun samples(sound: ToySound): ShortArray = when (sound) {
        ToySound.START -> arpeggio(startNotes, stepSeconds = 0.085f, tailSeconds = 0.32f, decaySeconds = 0.16f)
        ToySound.SWEEP -> arpeggio(sweepNotes, stepSeconds = 0.07f, tailSeconds = 0.18f, decaySeconds = 0.1f)
        ToySound.PICK -> arpeggio(pickNotes, stepSeconds = 0.045f, tailSeconds = 0.07f, decaySeconds = 0.04f)
        ToySound.POP -> glide(0.13f, fromHz = 360f, toHz = 1020f, curve = 0.5f, decaySeconds = 0.05f, noise = 0f)
        ToySound.DROP -> glide(0.1f, fromHz = 540f, toHz = 290f, curve = 1f, decaySeconds = 0.045f, noise = 0f)
        ToySound.POOF -> glide(0.2f, fromHz = 720f, toHz = 150f, curve = 0.7f, decaySeconds = 0.07f, noise = 0.35f)
        ToySound.KNOCK -> knock()
        ToySound.THROW -> whoosh()
    }

    private fun arpeggio(notes: FloatArray, stepSeconds: Float, tailSeconds: Float, decaySeconds: Float): ShortArray {
        val total = stepSeconds * notes.size + tailSeconds
        return render(total) { t, _ ->
            var mix = 0f
            notes.forEachIndexed { index, hz ->
                val local = t - index * stepSeconds
                if (local >= 0f) mix += bell(hz, local) * exp(-local / decaySeconds)
            }
            mix * 0.6f
        }
    }

    private fun glide(seconds: Float, fromHz: Float, toHz: Float, curve: Float, decaySeconds: Float, noise: Float): ShortArray {
        var phase = 0f
        var seed = 7
        return render(seconds) { t, progress ->
            val hz = fromHz + (toHz - fromHz) * progress.pow(curve)
            phase += TWO_PI * hz / SAMPLE_RATE
            seed = seed * NOISE_MULTIPLIER + NOISE_INCREMENT
            val hiss = ((seed ushr 16) and 0x7FFF) / NOISE_RANGE * 2f - 1f
            (sin(phase) + 0.25f * sin(2f * phase) + noise * hiss * (1f - progress)) * exp(-t / decaySeconds)
        }
    }

    private fun knock(): ShortArray {
        var seed = 3
        return render(0.26f) { t, _ ->
            seed = seed * NOISE_MULTIPLIER + NOISE_INCREMENT
            val click = (((seed ushr 16) and 0x7FFF) / NOISE_RANGE * 2f - 1f) * exp(-t / 0.0015f)
            val body = sin(TWO_PI * 392f * t) * exp(-t / 0.075f)
            val ring = 0.35f * sin(TWO_PI * 1568f * t) * exp(-t / 0.02f)
            body + ring + 0.5f * click
        }
    }

    private fun whoosh(): ShortArray {
        var seed = 11
        var low = 0f
        var phase = 0f
        return render(0.22f) { _, progress ->
            seed = seed * NOISE_MULTIPLIER + NOISE_INCREMENT
            val hiss = ((seed ushr 16) and 0x7FFF) / NOISE_RANGE * 2f - 1f
            val cutoff = 0.08f + 0.5f * progress
            low += cutoff * (hiss - low)
            phase += TWO_PI * (280f + 520f * progress) / SAMPLE_RATE
            val hump = sin(PI.toFloat() * progress)
            (1.6f * low + 0.25f * sin(phase)) * hump
        }
    }

    private fun bell(hz: Float, t: Float): Float = sin(TWO_PI * hz * t) + 0.3f * sin(TWO_PI * 2f * hz * t)

    private fun render(seconds: Float, voice: (t: Float, progress: Float) -> Float): ShortArray {
        val count = (seconds * SAMPLE_RATE).toInt()
        val raw = FloatArray(count) { index -> voice(index / SAMPLE_RATE.toFloat(), index / count.toFloat()) }
        val loudest = raw.maxOf { kotlin.math.abs(it) }.coerceAtLeast(1e-6f)
        return ShortArray(count) { index ->
            val t = index / SAMPLE_RATE.toFloat()
            val fade = minOf(1f, t / FADE_IN_SECONDS, (seconds - t) / FADE_OUT_SECONDS).coerceAtLeast(0f)
            (raw[index] / loudest * PEAK * fade * Short.MAX_VALUE).toInt().toShort()
        }
    }
}
