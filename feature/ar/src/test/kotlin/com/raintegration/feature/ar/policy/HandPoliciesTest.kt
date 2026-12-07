package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandPoint
import com.raintegration.feature.ar.model.TrackedHand
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class HandPoliciesTest {

    private fun hand(thumbToIndex: Float, shiftX: Float = 0f): List<HandPoint> =
        MutableList(HandGesturePolicy.LANDMARKS) { HandPoint(500f + shiftX, 1000f - it * 10f) }.apply {
            this[HandGesturePolicy.WRIST] = HandPoint(500f + shiftX, 1200f)
            this[HandGesturePolicy.MIDDLE_BASE] = HandPoint(500f + shiftX, 1000f)
            this[HandGesturePolicy.INDEX_TIP] = HandPoint(460f + shiftX, 800f)
            this[HandGesturePolicy.THUMB_TIP] = HandPoint(460f + shiftX + thumbToIndex, 800f)
        }

    @Test
    fun pinchNeedsFingersCloseAndReleasesLater() {
        assertTrue(HandGesturePolicy.pinching(hand(40f), wasPinching = false))
        assertFalse(HandGesturePolicy.pinching(hand(100f), wasPinching = false))
        assertTrue(HandGesturePolicy.pinching(hand(100f), wasPinching = true))
        assertFalse(HandGesturePolicy.pinching(hand(160f), wasPinching = true))
        assertFalse(HandGesturePolicy.pinching(hand(10f).take(5), wasPinching = false))
    }

    @Test
    fun gripSitsBetweenThumbAndIndex() {
        val grip = HandGesturePolicy.grip(hand(40f))
        assertEquals(480f, grip.x, 1e-3f)
        assertEquals(800f, grip.y, 1e-3f)
    }

    @Test
    fun collidersCoverFingersAndPalmScaledByHandSize() {
        val colliders = HandGesturePolicy.colliders(hand(100f))
        assertEquals(HandGesturePolicy.COLLIDERS * 3, colliders.size)
        val palm = (HandGesturePolicy.COLLIDERS - 1) * 3
        assertTrue(colliders[palm + 2] > colliders[2] * 2f)
        assertEquals(24f, colliders[2], 1e-3f)
        assertTrue((0 until HandGesturePolicy.COLLIDERS).all { colliders[it * 3 + 2] > 0f })
    }

    @Test
    fun smoothingFollowsSmallMovesAndSnapsOnJumps() {
        val before = hand(100f)
        val nudged = HandGesturePolicy.smooth(before, hand(100f, shiftX = 20f))
        assertTrue(nudged[HandGesturePolicy.WRIST].x > 500f && nudged[HandGesturePolicy.WRIST].x < 520f)
        val jumped = HandGesturePolicy.smooth(before, hand(100f, shiftX = 400f))
        assertEquals(900f, jumped[HandGesturePolicy.WRIST].x, 1e-3f)
        assertEquals(520f, HandGesturePolicy.smooth(null, hand(100f, shiftX = 20f))[HandGesturePolicy.WRIST].x, 1e-3f)
    }

    @Test
    fun cameraImageFillsTheViewAndMirrorsTheFrontCamera() {
        val center = CameraFitPolicy.viewPoint(0.5f, 0.5f, 480, 640, 1080, 2400, mirrored = false)
        assertEquals(540f, center.x, 1e-3f)
        assertEquals(1200f, center.y, 1e-3f)
        val top = CameraFitPolicy.viewPoint(0.5f, 0f, 480, 640, 1080, 2400, mirrored = false)
        assertEquals(0f, top.y, 1e-3f)
        val left = CameraFitPolicy.viewPoint(0.25f, 0.5f, 480, 640, 1080, 2400, mirrored = false)
        val mirrored = CameraFitPolicy.viewPoint(0.25f, 0.5f, 480, 640, 1080, 2400, mirrored = true)
        assertEquals(90f, left.x, 1e-3f)
        assertEquals(990f, mirrored.x, 1e-3f)
    }

    @Test
    fun stageMapsTheFloorLineToHeightZero() {
        val height = 2400
        assertEquals(0f, StagePolicy.worldY(StagePolicy.floorPx(height), height), 1e-4f)
        assertEquals(StagePolicy.TOP_METERS, StagePolicy.worldY(0f, height), 1e-4f)
        assertEquals(0f, StagePolicy.worldX(540f, 1080, height), 1e-5f)
        assertEquals(StagePolicy.halfWidth(1080, height), StagePolicy.worldX(1080f, 1080, height), 1e-4f)
        assertEquals(-StagePolicy.halfWidth(1080, height), StagePolicy.worldX(0f, 1080, height), 1e-4f)
        assertEquals(0f, StagePolicy.halfWidth(1080, 0), 0f)
    }

    @Test
    fun reachConvertsTheHandToStageMeters() {
        val reach = HandReachPolicy.reach(TrackedHand(hand(40f), pinching = true), 1080, 2400)
        assertNotNull(reach)
        assertTrue(reach!!.pinching)
        assertEquals(StagePolicy.worldX(480f, 1080, 2400), reach.x, 1e-5f)
        assertEquals(StagePolicy.worldY(800f, 2400), reach.y, 1e-5f)
        assertEquals(24f * StagePolicy.metersPerPixel(2400), reach.colliders[2], 1e-6f)
        assertNull(HandReachPolicy.reach(TrackedHand(hand(40f).take(3), pinching = false), 1080, 2400))
        assertNull(HandReachPolicy.reach(TrackedHand(hand(40f), pinching = false), 0, 0))
    }
}
