package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.HandGesture
import com.raintegration.feature.ar.state.HandPoint
import kotlin.math.hypot

internal object HandGesturePolicy {
    const val LANDMARKS = 21
    const val WRIST = 0
    const val THUMB_TIP = 4
    const val INDEX_TIP = 8
    const val MIDDLE_BASE = 9
    const val MIDDLE_TIP = 12
    const val RING_TIP = 16
    const val PINKY_TIP = 20
    private const val PINCH_ENTER_RATIO = 0.35f
    private const val PINCH_EXIT_RATIO = 0.5f
    private const val FOLDED_TIP_RATIO = 1.25f
    private val fingerTips = listOf(INDEX_TIP, MIDDLE_TIP, RING_TIP, PINKY_TIP)

    val bones: List<Pair<Int, Int>> = listOf(
        0 to 1, 1 to 2, 2 to 3, 3 to 4,
        0 to 5, 5 to 6, 6 to 7, 7 to 8,
        5 to 9, 9 to 10, 10 to 11, 11 to 12,
        9 to 13, 13 to 14, 14 to 15, 15 to 16,
        13 to 17, 0 to 17, 17 to 18, 18 to 19, 19 to 20,
    )

    fun classify(points: List<HandPoint>, previous: HandGesture): HandGesture {
        if (points.size < LANDMARKS) return HandGesture.NONE
        val size = distance(points[WRIST], points[MIDDLE_BASE])
        if (size <= 0f) return HandGesture.NONE
        val folded = fingerTips.all { distance(points[it], points[WRIST]) / size < FOLDED_TIP_RATIO }
        if (folded) return HandGesture.FIST
        val pinchLimit = if (previous == HandGesture.PINCH) PINCH_EXIT_RATIO else PINCH_ENTER_RATIO
        val pinch = distance(points[THUMB_TIP], points[INDEX_TIP]) / size
        return if (pinch < pinchLimit) HandGesture.PINCH else HandGesture.OPEN
    }

    fun anchor(points: List<HandPoint>, gesture: HandGesture): HandPoint =
        if (gesture == HandGesture.PINCH) {
            midpoint(points[THUMB_TIP], points[INDEX_TIP])
        } else {
            points[MIDDLE_BASE]
        }

    fun distance(a: HandPoint, b: HandPoint): Float = hypot(a.x - b.x, a.y - b.y)

    private fun midpoint(a: HandPoint, b: HandPoint): HandPoint = HandPoint((a.x + b.x) / 2f, (a.y + b.y) / 2f)
}
