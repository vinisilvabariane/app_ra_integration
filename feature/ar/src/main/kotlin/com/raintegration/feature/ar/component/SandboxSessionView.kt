package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.helper.ArenaRayTracker
import com.raintegration.feature.ar.helper.ToyPlayground
import com.raintegration.feature.ar.policy.ToyJuicePolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.policy.TrackingHintPolicy
import com.raintegration.feature.ar.state.SandboxActions
import com.raintegration.feature.ar.state.SandboxUiState
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import com.google.ar.core.Anchor
import com.google.ar.core.Config
import dev.romainguy.kotlin.math.Quaternion
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine

@Composable
internal fun SandboxSessionView(state: SandboxUiState, actions: SandboxActions, playground: ToyPlayground) {
    val engine = rememberEngine()
    val cameraNode = rememberARCameraNode(engine)
    val currentState by rememberUpdatedState(state)
    val currentActions by rememberUpdatedState(actions)
    val rays = remember { ArenaRayTracker() }
    val nodes = remember { HashMap<Int, Node>() }
    val clock = remember { longArrayOf(0L) }
    var anchor by remember { mutableStateOf<Anchor?>(null) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    DisposableEffect(Unit) {
        onDispose { rays.release() }
    }

    fun poseNodes(nowMs: Long) {
        val selected = playground.selectedId
        playground.bodies.forEach { toy ->
            val node = nodes[toy.id] ?: return@forEach
            val squash = ToyJuicePolicy.squash(nowMs - toy.impactAtMs, toy.impactSpeed)
            val pulse = if (toy.id == selected) ToyJuicePolicy.selectionPulse(nowMs) else 1f
            val size = toy.scale * ToyJuicePolicy.popScale(nowMs - toy.bornAtMs) * pulse
            val wide = size * ToyJuicePolicy.widthFactor(squash)
            node.position = Position(toy.x, toy.y, toy.z)
            node.quaternion = Quaternion(toy.qx, toy.qy, toy.qz, toy.qw)
            node.scale = Scale(wide, size * ToyJuicePolicy.heightFactor(squash), wide)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ARSceneView(
            modifier = Modifier.fillMaxSize().onSizeChanged { viewSize = it },
            engine = engine,
            cameraNode = cameraNode,
            planeFindingMode = Config.PlaneFindingMode.HORIZONTAL,
            depthMode = Config.DepthMode.DISABLED,
            instantPlacementMode = Config.InstantPlacementMode.DISABLED,
            updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE,
            focusMode = Config.FocusMode.AUTO,
            sessionConfiguration = { _, config ->
                config.lightEstimationMode = Config.LightEstimationMode.DISABLED
            },
            planeRenderer = !playground.placed,
            onGestureListener = null,
            permissionHandler = null,
            cameraPermissionOverlay = null,
            arCoreAvailabilityOverlay = null,
            onSessionFailed = { error -> currentActions.onSessionFailed(error.message) },
            onTrackingFailureChanged = { reason -> currentActions.onTrackingHint(TrackingHintPolicy.hint(reason)) },
            onSessionUpdated = { session, frame ->
                val nowMs = SystemClock.elapsedRealtime()
                val seconds = ToyPhysicsPolicy.frameSeconds(if (clock[0] == 0L) 0L else nowMs - clock[0])
                clock[0] = nowMs
                rays.update(frame, viewSize.width, viewSize.height)
                if (!playground.placed) {
                    val found = rays.hasSurface(session)
                    if (found != currentState.surfaceFound) currentActions.onSurface(found)
                }
                rays.centerRay()?.let { ray ->
                    playground.lookFrom(floatArrayOf(ray[0], ray[1], ray[2]), floatArrayOf(ray[3], ray[4], ray[5]))
                }
                playground.frame(seconds, nowMs)
                poseNodes(nowMs)
            },
        ) {
            val materials = remember(materialLoader) {
                RaColors.Toys.map { materialLoader.createColorInstance(it.toArgb(), 0f, 0.42f, 0.5f) }
            }
            anchor?.let { arena ->
                key(arena) {
                    AnchorNode(anchor = arena) {
                        playground.bodies.forEach { toy ->
                            key(toy.id) {
                                ToyBodyNode(toy, materials[toy.tint % materials.size], nodes)
                            }
                        }
                    }
                }
            }
        }
        SandboxGestureSurface(
            onTap = { point ->
                val nowMs = SystemClock.elapsedRealtime()
                if (anchor == null) {
                    rays.surfaceAnchor(point.x, point.y)?.let { created ->
                        rays.anchor = created
                        anchor = created
                        playground.place(currentState.shape, currentState.tint, nowMs)
                    }
                } else {
                    rays.ray(point.x, point.y)?.let { playground.tap(it, currentState.shape, currentState.tint, nowMs) }
                }
            },
            onGrab = { point -> rays.ray(point.x, point.y)?.let(playground::grab) ?: false },
            onCarry = { point -> rays.ray(point.x, point.y)?.let(playground::carry) },
            onDrop = playground::drop,
            onReshape = playground::reshape,
            onReshapeEnd = playground::endReshape,
        )
    }
}
