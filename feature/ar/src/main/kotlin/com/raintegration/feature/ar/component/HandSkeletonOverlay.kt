package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.ClaramenteColors
import com.raintegration.feature.ar.policy.HandGesturePolicy
import com.raintegration.feature.ar.state.HandGesture
import com.raintegration.feature.ar.state.TrackedHand
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp

@Composable
internal fun HandSkeletonOverlay(hands: List<TrackedHand>, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val bone = 2.dp.toPx()
        val joint = 3.dp.toPx()
        val grip = 9.dp.toPx()
        hands.forEach { hand ->
            if (hand.points.size < HandGesturePolicy.LANDMARKS) return@forEach
            val active = hand.gesture == HandGesture.PINCH || hand.gesture == HandGesture.FIST
            val color = if (active) ClaramenteColors.Primary else ClaramenteColors.White
            HandGesturePolicy.bones.forEach { (from, to) ->
                val a = hand.points[from]
                val b = hand.points[to]
                drawLine(color.copy(alpha = 0.8f), Offset(a.x, a.y), Offset(b.x, b.y), strokeWidth = bone)
            }
            hand.points.forEach { drawCircle(color, joint, Offset(it.x, it.y)) }
            if (active) drawCircle(ClaramenteColors.Primary.copy(alpha = 0.5f), grip, Offset(hand.anchor.x, hand.anchor.y))
        }
    }
}
