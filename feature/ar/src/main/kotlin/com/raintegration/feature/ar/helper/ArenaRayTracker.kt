package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.ScreenRayPolicy
import com.google.ar.core.Anchor
import com.google.ar.core.Frame
import com.google.ar.core.Plane
import com.google.ar.core.Pose
import com.google.ar.core.Session
import com.google.ar.core.TrackingState

internal class ArenaRayTracker {
    private val projection = FloatArray(16)
    private var frame: Frame? = null
    private var widthPx = 0
    private var heightPx = 0

    var anchor: Anchor? = null

    fun update(latest: Frame, width: Int, height: Int) {
        frame = latest
        widthPx = width
        heightPx = height
    }

    fun isTracking(): Boolean = frame?.camera?.trackingState == TrackingState.TRACKING

    fun hasSurface(session: Session): Boolean = session.getAllTrackables(Plane::class.java).any { isFloor(it) }

    fun surfaceAnchor(xPx: Float, yPx: Float): Anchor? {
        val current = frame ?: return null
        if (!isTracking()) return null
        val hit = runCatching { current.hitTest(xPx, yPx) }.getOrDefault(emptyList()).firstOrNull { result ->
            val plane = result.trackable as? Plane
            plane != null && isFloor(plane) && plane.isPoseInPolygon(result.hitPose)
        } ?: return null
        val upright = Pose(hit.hitPose.translation, floatArrayOf(0f, 0f, 0f, 1f))
        return runCatching { hit.trackable.createAnchor(upright) }.getOrNull()
    }

    fun ray(xPx: Float, yPx: Float): FloatArray? {
        val current = frame ?: return null
        val arena = anchor ?: return null
        if (!isTracking() || widthPx <= 0 || heightPx <= 0) return null
        val camera = current.camera
        camera.getProjectionMatrix(projection, 0, NEAR_METERS, FAR_METERS)
        val pose = camera.displayOrientedPose
        val world = ScreenRayPolicy.ray(
            xPx, yPx, widthPx, heightPx, projection[0], projection[5],
            pose.translation, pose.xAxis, pose.yAxis, pose.zAxis,
        )
        val toArena = arena.pose.inverse()
        val origin = toArena.transformPoint(floatArrayOf(world[0], world[1], world[2]))
        val direction = ScreenRayPolicy.normalize(toArena.rotateVector(floatArrayOf(world[3], world[4], world[5])))
        return floatArrayOf(origin[0], origin[1], origin[2], direction[0], direction[1], direction[2])
    }

    fun centerRay(): FloatArray? = ray(widthPx / 2f, heightPx / 2f)

    fun release() {
        anchor?.detach()
        anchor = null
        frame = null
    }

    private fun isFloor(plane: Plane): Boolean =
        plane.trackingState == TrackingState.TRACKING &&
            plane.type == Plane.Type.HORIZONTAL_UPWARD_FACING &&
            plane.subsumedBy == null

    private companion object {
        const val NEAR_METERS = 0.05f
        const val FAR_METERS = 100f
    }
}
