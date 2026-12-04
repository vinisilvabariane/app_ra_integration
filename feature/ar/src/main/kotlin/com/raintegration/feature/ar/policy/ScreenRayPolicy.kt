package com.raintegration.feature.ar.policy

import kotlin.math.sqrt

internal object ScreenRayPolicy {
    const val ORIGIN = 0
    const val DIRECTION = 3
    private const val MIN_DESCENT = 1e-4f

    fun ray(
        xPx: Float,
        yPx: Float,
        widthPx: Int,
        heightPx: Int,
        focalX: Float,
        focalY: Float,
        cameraPosition: FloatArray,
        cameraXAxis: FloatArray,
        cameraYAxis: FloatArray,
        cameraZAxis: FloatArray,
    ): FloatArray {
        val right = (2f * xPx / widthPx.coerceAtLeast(1) - 1f) / focalX
        val up = (1f - 2f * yPx / heightPx.coerceAtLeast(1)) / focalY
        val direction = FloatArray(3) { cameraXAxis[it] * right + cameraYAxis[it] * up - cameraZAxis[it] }
        val unit = normalize(direction)
        return floatArrayOf(cameraPosition[0], cameraPosition[1], cameraPosition[2], unit[0], unit[1], unit[2])
    }

    fun floorPoint(ray: FloatArray, maxDistance: Float): FloatArray? {
        val descent = -ray[DIRECTION + 1]
        if (descent < MIN_DESCENT || ray[ORIGIN + 1] <= 0f) return null
        val distance = ray[ORIGIN + 1] / descent
        if (distance > maxDistance) return null
        return floatArrayOf(ray[ORIGIN] + ray[DIRECTION] * distance, 0f, ray[ORIGIN + 2] + ray[DIRECTION + 2] * distance)
    }

    fun normalize(vector: FloatArray): FloatArray {
        val length = sqrt(vector[0] * vector[0] + vector[1] * vector[1] + vector[2] * vector[2])
        return if (length <= 0f) floatArrayOf(0f, 0f, -1f) else FloatArray(3) { vector[it] / length }
    }
}
