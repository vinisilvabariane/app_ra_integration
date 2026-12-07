package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.HandPoint
import com.raintegration.feature.ar.model.SpaceGrip
import com.raintegration.feature.ar.model.TrackedHand
import com.raintegration.feature.ar.policy.HandGesturePolicy
import com.raintegration.feature.ar.policy.SpaceViewPolicy

internal class SpaceGripTracker {
    private var previous: List<TrackedHand> = emptyList()
    private val reach = ArrayList<Float>()

    fun reset() {
        previous = emptyList()
        reach.clear()
    }

    fun grips(hands: List<List<HandPoint>>, lens: SpaceLens): List<SpaceGrip> {
        val before = previous
        val tracked = hands.filter { it.size >= HandGesturePolicy.LANDMARKS }.mapIndexed { index, onView ->
            val points = HandGesturePolicy.smooth(before.getOrNull(index)?.points, onView)
            TrackedHand(points, HandGesturePolicy.pinching(points, before.getOrNull(index)?.pinching == true))
        }
        previous = tracked
        while (reach.size > tracked.size) reach.removeAt(reach.lastIndex)
        return tracked.mapIndexed { index, hand ->
            val measured = SpaceViewPolicy.handDistance(HandGesturePolicy.span(hand.points), lens.focalPx)
            val distance = if (index < reach.size) {
                reach[index] + (measured - reach[index]) * SpaceViewPolicy.REACH_SMOOTHING
            } else {
                measured
            }
            if (index < reach.size) reach[index] = distance else reach.add(distance)
            val grip = HandGesturePolicy.grip(hand.points)
            SpaceGrip(grip.x, grip.y, hand.pinching, distance)
        }
    }
}
