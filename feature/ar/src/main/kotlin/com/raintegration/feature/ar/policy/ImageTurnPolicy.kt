package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandPoint
import kotlin.math.atan2
import kotlin.math.roundToInt

internal object ImageTurnPolicy {
    private const val QUARTER_DEGREES = 90f
    private const val RADIANS_TO_DEGREES = 57.29578f

    fun quarterTurns(imageRightOnViewX: Float, imageRightOnViewY: Float): Int {
        val degrees = atan2(imageRightOnViewY, imageRightOnViewX) * RADIANS_TO_DEGREES
        return ((degrees / QUARTER_DEGREES).roundToInt() % 4 + 4) % 4
    }

    fun degrees(quarterTurns: Int): Float = quarterTurns * QUARTER_DEGREES

    fun original(turned: HandPoint, quarterTurns: Int): HandPoint = when (quarterTurns) {
        1 -> HandPoint(turned.y, 1f - turned.x)
        2 -> HandPoint(1f - turned.x, 1f - turned.y)
        3 -> HandPoint(1f - turned.y, turned.x)
        else -> turned
    }
}
