package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.SpaceViewPolicy
import kotlin.math.sqrt

internal class SpaceLens {
    private val origin = FloatArray(3)
    private val xAxis = floatArrayOf(1f, 0f, 0f)
    private val yAxis = floatArrayOf(0f, 1f, 0f)
    private val zAxis = floatArrayOf(0f, 0f, 1f)
    private var projectionX = 1f
    private var projectionY = 1f
    private var widthPx = 0
    private var heightPx = 0

    var ready = false
        private set

    val focalPx: Float get() = SpaceViewPolicy.focalPx(projectionY, heightPx)

    fun update(
        position: FloatArray,
        right: FloatArray,
        up: FloatArray,
        back: FloatArray,
        projectionX: Float,
        projectionY: Float,
        widthPx: Int,
        heightPx: Int,
    ) {
        position.copyInto(origin, endIndex = 3)
        right.copyInto(xAxis, endIndex = 3)
        up.copyInto(yAxis, endIndex = 3)
        back.copyInto(zAxis, endIndex = 3)
        this.projectionX = projectionX
        this.projectionY = projectionY
        this.widthPx = widthPx
        this.heightPx = heightPx
        ready = widthPx > 0 && heightPx > 0 && projectionX > 0f && projectionY > 0f
    }

    fun pause() {
        ready = false
    }

    fun point(xPx: Float, yPx: Float, distanceMeters: Float): FloatArray = SpaceViewPolicy.point(
        xPx, yPx, widthPx, heightPx, projectionX, projectionY, origin, xAxis, yAxis, zAxis, distanceMeters,
    )

    fun ahead(distanceMeters: Float): FloatArray = point(widthPx / 2f, heightPx / 2f, distanceMeters)

    fun project(x: Float, y: Float, z: Float): FloatArray? {
        if (!ready) return null
        return SpaceViewPolicy.project(x, y, z, widthPx, heightPx, projectionX, projectionY, origin, xAxis, yAxis, zAxis)
    }

    fun distance(x: Float, y: Float, z: Float): Float {
        val dx = x - origin[0]
        val dy = y - origin[1]
        val dz = z - origin[2]
        return sqrt(dx * dx + dy * dy + dz * dz)
    }

    fun radar(x: Float, z: Float): FloatArray = SpaceViewPolicy.radar(x, z, origin, xAxis, zAxis)
}
