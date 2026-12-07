package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandReach
import com.raintegration.feature.ar.model.TrackedHand

internal object HandReachPolicy {

    fun reach(hand: TrackedHand, widthPx: Int, heightPx: Int): HandReach? {
        if (hand.points.size < HandGesturePolicy.LANDMARKS || widthPx <= 0 || heightPx <= 0) return null
        val grip = HandGesturePolicy.grip(hand.points)
        val colliders = HandGesturePolicy.colliders(hand.points)
        val metersPerPixel = StagePolicy.metersPerPixel(heightPx)
        for (index in 0 until HandGesturePolicy.COLLIDERS) {
            val at = index * 3
            colliders[at] = StagePolicy.worldX(colliders[at], widthPx, heightPx)
            colliders[at + 1] = StagePolicy.worldY(colliders[at + 1], heightPx)
            colliders[at + 2] = colliders[at + 2] * metersPerPixel
        }
        return HandReach(
            x = StagePolicy.worldX(grip.x, widthPx, heightPx),
            y = StagePolicy.worldY(grip.y, heightPx),
            pinching = hand.pinching,
            colliders = colliders,
        )
    }
}
