package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.HandGesturePolicy
import com.raintegration.feature.ar.policy.HandMotionPolicy
import com.raintegration.feature.ar.state.HandGesture
import com.raintegration.feature.ar.state.HandPoint
import com.raintegration.feature.ar.state.TrackedHand
import io.github.sceneview.math.Position
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class HandDragTracker(private val orbit: OrbitTracker) {
    var hands by mutableStateOf(emptyList<TrackedHand>())
        private set
    var offset by mutableStateOf(Position())
        private set

    fun update(
        detected: List<List<HandPoint>>,
        widthPx: Int,
        heightPx: Int,
        project: (dxFraction: Float, dyFraction: Float) -> FloatArray?,
    ): HandGesture {
        val previous = hands
        val next = detected.mapIndexed { index, points ->
            val prior = previous.getOrNull(index)
            val gesture = HandGesturePolicy.classify(points, prior?.gesture ?: HandGesture.NONE)
            val raw = HandGesturePolicy.anchor(points, gesture)
            val anchor = if (prior?.gesture == gesture) HandMotionPolicy.smooth(prior.anchor, raw) else raw
            TrackedHand(points, gesture, anchor)
        }
        hands = next
        val gesture = combined(next)
        val sameHands = previous.size == next.size && combined(previous) == gesture
        if (!sameHands) return gesture
        val width = widthPx.coerceAtLeast(1)
        val height = heightPx.coerceAtLeast(1)
        when (gesture) {
            HandGesture.ZOOM -> {
                orbit.touch()
                orbit.pinch(HandMotionPolicy.zoomFactor(spread(previous), spread(next)))
            }
            HandGesture.PINCH, HandGesture.FIST -> {
                val dxPx = next[0].anchor.x - previous[0].anchor.x
                val dyPx = next[0].anchor.y - previous[0].anchor.y
                val dx = dxPx / width
                val dy = dyPx / height
                if (!HandMotionPolicy.isJump(dx, dy)) {
                    orbit.touch()
                    if (gesture == HandGesture.PINCH) {
                        project(dx, dy)?.let { offset = Position(offset.x + it[0], offset.y + it[1], offset.z + it[2]) }
                    } else {
                        orbit.drag(dxPx, 0f, width, height)
                    }
                }
            }
            HandGesture.NONE, HandGesture.OPEN -> Unit
        }
        return gesture
    }

    fun clear() {
        hands = emptyList()
    }

    private fun combined(hands: List<TrackedHand>): HandGesture = when {
        hands.size >= 2 && hands[0].gesture == HandGesture.PINCH && hands[1].gesture == HandGesture.PINCH -> HandGesture.ZOOM
        else -> hands.firstOrNull()?.gesture ?: HandGesture.NONE
    }

    private fun spread(hands: List<TrackedHand>): Float = HandGesturePolicy.distance(hands[0].anchor, hands[1].anchor)
}
