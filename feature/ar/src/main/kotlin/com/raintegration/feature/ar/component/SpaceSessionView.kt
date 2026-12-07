package com.raintegration.feature.ar.component

import com.raintegration.core.designsystem.theme.RaColors
import com.raintegration.feature.ar.error.SandboxErrors
import com.raintegration.feature.ar.helper.SpaceGripTracker
import com.raintegration.feature.ar.helper.SpaceHandTracker
import com.raintegration.feature.ar.helper.SpaceLens
import com.raintegration.feature.ar.helper.SpacePlayground
import com.raintegration.feature.ar.model.MapDot
import com.raintegration.feature.ar.policy.SpaceGridPolicy
import com.raintegration.feature.ar.policy.SpaceViewPolicy
import com.raintegration.feature.ar.policy.ToyJuicePolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntSize
import com.google.ar.core.Config
import com.google.ar.core.TrackingState
import io.github.sceneview.ar.ARSceneView
import io.github.sceneview.ar.rememberARCameraNode
import io.github.sceneview.math.Position
import io.github.sceneview.math.Scale
import io.github.sceneview.node.Node
import io.github.sceneview.rememberEngine

@Composable
internal fun SpaceSessionView(
    state: SandboxUiState,
    actions: SandboxActions,
    playground: SpacePlayground,
    lens: SpaceLens,
    onTracking: (Boolean) -> Unit,
    onRadar: (List<MapDot>) -> Unit,
) {
    val context = LocalContext.current
    val engine = rememberEngine()
    val cameraNode = rememberARCameraNode(engine)
    val currentState by rememberUpdatedState(state)
    val currentActions by rememberUpdatedState(actions)
    val currentOnTracking by rememberUpdatedState(onTracking)
    val currentOnRadar by rememberUpdatedState(onRadar)
    val hands = remember { SpaceHandTracker(context) }
    val grips = remember { SpaceGripTracker() }
    val nodes = remember { HashMap<Int, Node>() }
    val projection = remember { FloatArray(16) }
    val clock = remember { longArrayOf(0L, 0L, 0L) }
    val tracked = remember { booleanArrayOf(false) }
    val touchReach = remember { floatArrayOf(SpaceGridPolicy.SPAWN_DISTANCE_METERS) }
    var viewSize by remember { mutableStateOf(IntSize.Zero) }

    DisposableEffect(Unit) {
        onDispose {
            hands.close()
            lens.pause()
        }
    }

    fun poseNodes(nowMs: Long) {
        val selected = playground.selectedId
        playground.bodies.forEach { toy ->
            val node = nodes[toy.id] ?: return@forEach
            val pulse = if (toy.id == selected) ToyJuicePolicy.selectionPulse(nowMs) else 1f
            val size = toy.scale * ToyJuicePolicy.popScale(nowMs - toy.bornAtMs) * pulse
            node.position = Position(toy.x, toy.y, toy.z)
            node.scale = Scale(size, size, size)
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        ARSceneView(
            modifier = Modifier.fillMaxSize().onSizeChanged { viewSize = it },
            engine = engine,
            cameraNode = cameraNode,
            planeFindingMode = Config.PlaneFindingMode.DISABLED,
            depthMode = Config.DepthMode.DISABLED,
            instantPlacementMode = Config.InstantPlacementMode.DISABLED,
            updateMode = Config.UpdateMode.LATEST_CAMERA_IMAGE,
            focusMode = Config.FocusMode.FIXED,
            sessionConfiguration = { _, config ->
                config.lightEstimationMode = Config.LightEstimationMode.DISABLED
            },
            planeRenderer = false,
            onGestureListener = null,
            cameraPermissionOverlay = null,
            arCoreAvailabilityOverlay = null,
            onSessionFailed = { currentActions.onSessionFailed(SandboxErrors.SPACE_FAILED) },
            onSessionUpdated = { _, frame ->
                val nowMs = SystemClock.elapsedRealtime()
                val seconds = ToyPhysicsPolicy.frameSeconds(if (clock[0] == 0L) 0L else nowMs - clock[0])
                clock[0] = nowMs
                val camera = frame.camera
                val tracking = camera.trackingState == TrackingState.TRACKING && viewSize.width > 0 && viewSize.height > 0
                if (tracking != tracked[0]) {
                    tracked[0] = tracking
                    currentOnTracking(tracking)
                }
                if (tracking) {
                    val pose = camera.displayOrientedPose
                    camera.getProjectionMatrix(projection, 0, SpaceViewPolicy.NEAR_METERS, SpaceViewPolicy.FAR_METERS)
                    lens.update(
                        pose.translation,
                        pose.xAxis,
                        pose.yAxis,
                        pose.zAxis,
                        projection[0],
                        projection[5],
                        viewSize.width,
                        viewSize.height,
                    )
                    hands.submit(frame, nowMs)
                    hands.take()?.let { found ->
                        val seen = hands.onView(frame, found)
                        if (seen.isNotEmpty()) clock[1] = nowMs
                        if (seen.isNotEmpty() || nowMs - clock[1] > SpaceViewPolicy.HAND_GRACE_MS) {
                            playground.hands(grips.grips(seen, lens), lens)
                        }
                    }
                } else {
                    lens.pause()
                    grips.reset()
                    playground.hands(emptyList(), lens)
                }
                playground.frame(seconds)
                poseNodes(nowMs)
                if (lens.ready && nowMs - clock[2] >= SpaceViewPolicy.RADAR_INTERVAL_MS) {
                    clock[2] = nowMs
                    currentOnRadar(playground.dots { toy -> lens.radar(toy.x, toy.z) })
                }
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
        SpaceHandCursor(grips = playground.grips)
        SandboxGestureSurface(
            onTap = { point ->
                if (lens.ready && !playground.tap(point.x, point.y, lens)) {
                    playground.create(
                        currentState.shape,
                        currentState.tint,
                        lens.point(point.x, point.y, SpaceGridPolicy.SPAWN_DISTANCE_METERS),
                        SystemClock.elapsedRealtime(),
                    )
                }
            },
            onGrab = { point ->
                val toy = if (lens.ready) playground.grab(point.x, point.y, lens) else null
                if (toy != null) touchReach[0] = lens.distance(toy.x, toy.y, toy.z)
                toy != null
            },
            onCarry = { point -> if (lens.ready) playground.carry(lens.point(point.x, point.y, touchReach[0])) },
            onDrop = playground::drop,
            onReshape = { _, _ -> },
            onReshapeEnd = {},
        )
    }
}
