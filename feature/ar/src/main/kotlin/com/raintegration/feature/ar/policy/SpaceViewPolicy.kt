package com.raintegration.feature.ar.policy

import kotlin.math.sqrt

internal object SpaceViewPolicy {
    const val NEAR_METERS = 0.05f
    const val FAR_METERS = 30f
    const val MIN_REACH_METERS = 0.2f
    const val MAX_REACH_METERS = 1.2f
    const val MAX_CARRY_METERS = 2.5f
    const val REACH_SMOOTHING = 0.2f
    const val RELEASE_MISSES = 3
    const val GRAB_RADIUS_FACTOR = 1.6f
    const val MIN_GRAB_RADIUS_PX = 90f
    const val RADAR_RANGE_METERS = 2f
    const val HAND_GRACE_MS = 300L
    const val RADAR_INTERVAL_MS = 100L
    private const val HAND_SIZE_METERS = 0.09f

    fun focalPx(projectionY: Float, heightPx: Int): Float = projectionY * heightPx / 2f

    fun handDistance(handSizePx: Float, focalPx: Float): Float {
        if (handSizePx <= 0f || focalPx <= 0f) return MAX_REACH_METERS
        return (HAND_SIZE_METERS * focalPx / handSizePx).coerceIn(MIN_REACH_METERS, MAX_REACH_METERS)
    }

    fun carryDistance(holdMeters: Float, reachAtGrab: Float, reachNow: Float): Float {
        if (reachAtGrab <= 0f) return holdMeters.coerceIn(MIN_REACH_METERS, MAX_CARRY_METERS)
        return (holdMeters * reachNow / reachAtGrab).coerceIn(MIN_REACH_METERS, MAX_CARRY_METERS)
    }

    fun point(
        xPx: Float,
        yPx: Float,
        widthPx: Int,
        heightPx: Int,
        projectionX: Float,
        projectionY: Float,
        origin: FloatArray,
        xAxis: FloatArray,
        yAxis: FloatArray,
        zAxis: FloatArray,
        distanceMeters: Float,
    ): FloatArray {
        val sideways = (2f * xPx / widthPx - 1f) / projectionX
        val upward = (1f - 2f * yPx / heightPx) / projectionY
        val dx = xAxis[0] * sideways + yAxis[0] * upward - zAxis[0]
        val dy = xAxis[1] * sideways + yAxis[1] * upward - zAxis[1]
        val dz = xAxis[2] * sideways + yAxis[2] * upward - zAxis[2]
        val scale = distanceMeters / sqrt(dx * dx + dy * dy + dz * dz)
        return floatArrayOf(origin[0] + dx * scale, origin[1] + dy * scale, origin[2] + dz * scale)
    }

    fun project(
        x: Float,
        y: Float,
        z: Float,
        widthPx: Int,
        heightPx: Int,
        projectionX: Float,
        projectionY: Float,
        origin: FloatArray,
        xAxis: FloatArray,
        yAxis: FloatArray,
        zAxis: FloatArray,
    ): FloatArray? {
        val dx = x - origin[0]
        val dy = y - origin[1]
        val dz = z - origin[2]
        val depth = -(dx * zAxis[0] + dy * zAxis[1] + dz * zAxis[2])
        if (depth < NEAR_METERS) return null
        val sideways = dx * xAxis[0] + dy * xAxis[1] + dz * xAxis[2]
        val upward = dx * yAxis[0] + dy * yAxis[1] + dz * yAxis[2]
        return floatArrayOf(
            (projectionX * sideways / depth + 1f) / 2f * widthPx,
            (1f - projectionY * upward / depth) / 2f * heightPx,
            focalPx(projectionY, heightPx) / depth,
        )
    }

    fun radar(x: Float, z: Float, origin: FloatArray, xAxis: FloatArray, zAxis: FloatArray): FloatArray {
        val dx = x - origin[0]
        val dz = z - origin[2]
        val rightLength = sqrt(xAxis[0] * xAxis[0] + xAxis[2] * xAxis[2]).coerceAtLeast(1e-4f)
        val aheadLength = sqrt(zAxis[0] * zAxis[0] + zAxis[2] * zAxis[2]).coerceAtLeast(1e-4f)
        val right = (dx * xAxis[0] + dz * xAxis[2]) / rightLength
        val ahead = -(dx * zAxis[0] + dz * zAxis[2]) / aheadLength
        return floatArrayOf(right / RADAR_RANGE_METERS, ahead / RADAR_RANGE_METERS)
    }
}
