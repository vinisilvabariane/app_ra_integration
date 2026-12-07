package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.helper.HandCameraFeed
import com.raintegration.feature.ar.helper.ToyPlayground
import com.raintegration.feature.ar.policy.HandReachPolicy
import com.raintegration.feature.ar.policy.StagePolicy
import com.raintegration.feature.ar.policy.ToyJuicePolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.SandboxActions
import com.raintegration.feature.ar.state.SandboxUiState
import android.os.SystemClock
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import dev.romainguy.kotlin.math.Quaternion
import io.github.sceneview.FrameRatePolicy
import io.github.sceneview.SceneView
import io.github.sceneview.SurfaceType
import io.github.sceneview.math.Position
import io.github.sceneview.math.Rotation
import io.github.sceneview.math.Scale
import io.github.sceneview.node.Node
import io.github.sceneview.rememberCameraNode
import io.github.sceneview.rememberEngine

@Composable
internal fun SandboxSessionView(state: SandboxUiState, actions: SandboxActions, playground: ToyPlayground) {
    val context = LocalContext.current
    val engine = rememberEngine()
    val cameraNode = rememberCameraNode(engine) {
        position = Position(0f, StagePolicy.CAMERA_HEIGHT_METERS, StagePolicy.CAMERA_DISTANCE_METERS)
        rotation = Rotation(0f, 0f, 0f)
        focalLength = StagePolicy.FOCAL_LENGTH_MM.toDouble()
    }
    val currentState by rememberUpdatedState(state)
    val currentActions by rememberUpdatedState(actions)
    val feed = remember { HandCameraFeed(context) }
    val nodes = remember { HashMap<Int, Node>() }
    val clock = remember { longArrayOf(0L) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    DisposableEffect(Unit) {
        onDispose { feed.close() }
    }

    LaunchedEffect(viewSize) {
        if (viewSize.width > 0 && viewSize.height > 0) {
            playground.resize(StagePolicy.halfWidth(viewSize.width, viewSize.height))
            playground.start(SystemClock.elapsedRealtime())
        }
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

    fun worldX(xPx: Float): Float = StagePolicy.worldX(xPx, viewSize.width, viewSize.height)

    fun worldY(yPx: Float): Float = StagePolicy.worldY(yPx, viewSize.height)

    Box(modifier = Modifier.fillMaxSize().onSizeChanged { viewSize = it }) {
        HandCameraView(
            feed = feed,
            front = state.frontCamera,
            onHands = { found ->
                playground.hands(found.mapNotNull { HandReachPolicy.reach(it, viewSize.width, viewSize.height) })
            },
            onFailed = { message -> currentActions.onSessionFailed(message) },
        )
        SceneView(
            modifier = Modifier.fillMaxSize(),
            surfaceType = SurfaceType.TextureSurface,
            engine = engine,
            isOpaque = false,
            frameRatePolicy = FrameRatePolicy.Continuous(),
            autoCenterContent = false,
            autoFitContent = false,
            cameraNode = cameraNode,
            cameraManipulator = null,
            onGestureListener = null,
            onFrame = {
                val nowMs = SystemClock.elapsedRealtime()
                val seconds = ToyPhysicsPolicy.frameSeconds(if (clock[0] == 0L) 0L else nowMs - clock[0])
                clock[0] = nowMs
                if (playground.started) playground.frame(seconds, nowMs)
                poseNodes(nowMs)
            },
        ) {
            val materials = remember(materialLoader) {
                RaColors.Toys.map { materialLoader.createColorInstance(it.toArgb(), 0f, 0.42f, 0.5f) }
            }
            playground.bodies.forEach { toy ->
                key(toy.id) {
                    ToyBodyNode(toy, materials[toy.tint % materials.size], nodes)
                }
            }
        }
        StageFloorLine()
        SandboxGestureSurface(
            onTap = { point ->
                playground.tap(worldX(point.x), worldY(point.y), currentState.shape, currentState.tint, SystemClock.elapsedRealtime())
            },
            onGrab = { point -> playground.grab(worldX(point.x), worldY(point.y)) },
            onCarry = { point -> playground.carry(worldX(point.x), worldY(point.y)) },
            onDrop = playground::drop,
            onReshape = playground::reshape,
            onReshapeEnd = playground::endReshape,
        )
    }
}
