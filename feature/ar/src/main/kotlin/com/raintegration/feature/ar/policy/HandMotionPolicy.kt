package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.HandPoint
import kotlin.math.abs

internal object HandMotionPolicy {
    private const val SMOOTHING = 0.5f
    private const val MIN_DEPTH_METERS = 0.1f
    private const val MIN_SPREAD_PX = 1f
    private const val MAX_STEP_FRACTION = 0.25f

    fun smooth(previous: HandPoint?, next: HandPoint): HandPoint =
        if (previous == null) {
            next
        } else {
            HandPoint(previous.x + (next.x - previous.x) * SMOOTHING, previous.y + (next.y - previous.y) * SMOOTHING)
        }

    fun isJump(dxFraction: Float, dyFraction: Float): Boolean =
        abs(dxFraction) > MAX_STEP_FRACTION || abs(dyFraction) > MAX_STEP_FRACTION

    fun depth(target: FloatArray, camera: FloatArray, cameraZAxis: FloatArray): Float {
        val along = (0..2).sumOf { ((target[it] - camera[it]) * cameraZAxis[it]).toDouble() }.toFloat()
        return (-along).coerceAtLeast(MIN_DEPTH_METERS)
    }

    fun translation(
        dxFraction: Float,
        dyFraction: Float,
        depth: Float,
        focalX: Float,
        focalY: Float,
        cameraXAxis: FloatArray,
        cameraYAxis: FloatArray,
    ): FloatArray {
        val right = 2f * dxFraction / focalX * depth
        val up = -2f * dyFraction / focalY * depth
        return FloatArray(3) { cameraXAxis[it] * right + cameraYAxis[it] * up }
    }

    fun zoomFactor(previousSpread: Float, spread: Float): Float =
        if (previousSpread < MIN_SPREAD_PX || spread < MIN_SPREAD_PX) 1f else spread / previousSpread
}
