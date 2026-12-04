package com.raintegration.feature.ar.component

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged

@Composable
internal fun SandboxGestureSurface(
    onTap: (Offset) -> Unit,
    onGrab: (Offset) -> Boolean,
    onCarry: (Offset) -> Unit,
    onDrop: () -> Unit,
    onReshape: (zoom: Float, rotationDegrees: Float) -> Unit,
    onReshapeEnd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tap by rememberUpdatedState(onTap)
    val grab by rememberUpdatedState(onGrab)
    val carry by rememberUpdatedState(onCarry)
    val drop by rememberUpdatedState(onDrop)
    val reshape by rememberUpdatedState(onReshape)
    val reshapeEnd by rememberUpdatedState(onReshapeEnd)
    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    var moved = false
                    var carrying = false
                    var reshaping = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val pressed = event.changes.filter { it.pressed }
                        if (pressed.isEmpty()) break
                        if (pressed.size >= 2) {
                            if (carrying) {
                                carrying = false
                                drop()
                            }
                            moved = true
                            reshaping = true
                            reshape(event.calculateZoom(), event.calculateRotation())
                        } else if (!reshaping) {
                            val position = pressed[0].position
                            if (!moved && (position - down.position).getDistance() > viewConfiguration.touchSlop) {
                                moved = true
                                carrying = grab(down.position)
                            }
                            if (carrying) carry(position)
                        }
                        if (moved) event.changes.forEach { if (it.positionChanged()) it.consume() }
                    }
                    when {
                        carrying -> drop()
                        reshaping -> reshapeEnd()
                        !moved -> tap(down.position)
                    }
                }
            },
    )
}
