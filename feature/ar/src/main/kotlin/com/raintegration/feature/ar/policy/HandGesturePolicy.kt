package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandPoint
import kotlin.math.hypot

internal object HandGesturePolicy {
    const val LANDMARKS = 21
    const val WRIST = 0
    const val THUMB_TIP = 4
    const val INDEX_BASE = 5
    const val INDEX_TIP = 8
    const val MIDDLE_BASE = 9
    const val PINKY_BASE = 17
    const val COLLIDERS = 11
    const val SMOOTHING = 0.55f
    private const val PINCH_ENTER_RATIO = 0.38f
    private const val PINCH_EXIT_RATIO = 0.6f
    private const val FINGER_RADIUS_RATIO = 0.12f
    private const val PALM_RADIUS_RATIO = 0.42f
    private val fingerJoints = intArrayOf(3, 4, 6, 8, 10, 12, 14, 16, 18, 20)

    fun size(points: List<HandPoint>): Float = distance(points[WRIST], points[MIDDLE_BASE])

    fun span(points: List<HandPoint>): Float = maxOf(
        maxOf(distance(points[WRIST], points[INDEX_BASE]), distance(points[WRIST], points[MIDDLE_BASE])),
        maxOf(distance(points[WRIST], points[PINKY_BASE]), distance(points[INDEX_BASE], points[PINKY_BASE])),
    )

    fun pinching(points: List<HandPoint>, wasPinching: Boolean): Boolean {
        if (points.size < LANDMARKS) return false
        val size = size(points)
        if (size <= 0f) return false
        val limit = if (wasPinching) PINCH_EXIT_RATIO else PINCH_ENTER_RATIO
        return distance(points[THUMB_TIP], points[INDEX_TIP]) / size < limit
    }

    fun grip(points: List<HandPoint>): HandPoint = HandPoint(
        (points[THUMB_TIP].x + points[INDEX_TIP].x) / 2f,
        (points[THUMB_TIP].y + points[INDEX_TIP].y) / 2f,
    )

    fun colliders(points: List<HandPoint>): FloatArray {
        val size = size(points)
        val values = FloatArray(COLLIDERS * 3)
        fingerJoints.forEachIndexed { index, joint ->
            values[index * 3] = points[joint].x
            values[index * 3 + 1] = points[joint].y
            values[index * 3 + 2] = size * FINGER_RADIUS_RATIO
        }
        val palm = (COLLIDERS - 1) * 3
        values[palm] = (points[WRIST].x + points[INDEX_BASE].x + points[PINKY_BASE].x) / 3f
        values[palm + 1] = (points[WRIST].y + points[INDEX_BASE].y + points[PINKY_BASE].y) / 3f
        values[palm + 2] = size * PALM_RADIUS_RATIO
        return values
    }

    fun smooth(previous: List<HandPoint>?, current: List<HandPoint>): List<HandPoint> {
        if (previous == null || previous.size != current.size) return current
        val jump = distance(previous[WRIST], current[WRIST])
        if (jump > size(current)) return current
        return current.mapIndexed { index, point ->
            HandPoint(
                previous[index].x + (point.x - previous[index].x) * SMOOTHING,
                previous[index].y + (point.y - previous[index].y) * SMOOTHING,
            )
        }
    }

    fun distance(a: HandPoint, b: HandPoint): Float = hypot(a.x - b.x, a.y - b.y)
}
