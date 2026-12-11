package com.raintegration.feature.music.policy

internal object DialPolicy {
    const val SPAN = 50f
    const val START = 200f
    const val SWEEP = 140f
    const val TICK = 5f

    fun degrees(cents: Float): Float = START + (cents.coerceIn(-SPAN, SPAN) + SPAN) / (2f * SPAN) * SWEEP
}
