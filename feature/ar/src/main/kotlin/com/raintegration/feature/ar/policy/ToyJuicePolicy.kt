package com.raintegration.feature.ar.policy

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.exp
import kotlin.math.sin

internal object ToyJuicePolicy {
    private const val POP_MS = 340f
    const val POP_START = 0.05f
    private const val BACK_OVERSHOOT = 1.70158f
    private const val SQUASH_MS = 420L
    private const val SQUASH_DECAY_MS = 110f
    private const val SQUASH_WOBBLES = 2.5f
    private const val SQUASH_PER_SPEED = 0.11f
    private const val MAX_SQUASH = 0.3f
    private const val SIDE_BULGE = 0.55f
    private const val PULSE_PERIOD_MS = 900f
    private const val PULSE_AMOUNT = 0.045f

    fun popScale(ageMs: Long): Float {
        if (ageMs >= POP_MS) return 1f
        val t = (ageMs / POP_MS).coerceIn(0f, 1f) - 1f
        val eased = 1f + (BACK_OVERSHOOT + 1f) * t * t * t + BACK_OVERSHOOT * t * t
        return eased.coerceAtLeast(POP_START)
    }

    fun squash(sinceImpactMs: Long, impactSpeed: Float): Float {
        if (sinceImpactMs < 0 || sinceImpactMs > SQUASH_MS) return 0f
        val amount = (impactSpeed * SQUASH_PER_SPEED).coerceAtMost(MAX_SQUASH)
        val phase = sinceImpactMs / SQUASH_MS.toFloat() * SQUASH_WOBBLES * 2f * PI.toFloat()
        return amount * exp(-sinceImpactMs / SQUASH_DECAY_MS) * cos(phase)
    }

    fun heightFactor(squash: Float): Float = 1f - squash

    fun widthFactor(squash: Float): Float = 1f + squash * SIDE_BULGE

    fun selectionPulse(nowMs: Long): Float = 1f + PULSE_AMOUNT * (0.5f + 0.5f * sin(nowMs / PULSE_PERIOD_MS * 2f * PI.toFloat()))
}
