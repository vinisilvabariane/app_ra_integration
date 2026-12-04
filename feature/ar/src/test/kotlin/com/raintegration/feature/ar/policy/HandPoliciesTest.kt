package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.HandGesture
import com.raintegration.feature.ar.state.HandPoint
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Test

class HandPoliciesTest {

    private fun hand(vararg overrides: Pair<Int, HandPoint>): List<HandPoint> {
        val points = MutableList(HandGesturePolicy.LANDMARKS) { index ->
            HandPoint(100f + (index % 5) * 30f, 400f - (index / 4) * 60f)
        }
        points[HandGesturePolicy.WRIST] = HandPoint(200f, 500f)
        points[HandGesturePolicy.MIDDLE_BASE] = HandPoint(200f, 400f)
        points[HandGesturePolicy.THUMB_TIP] = HandPoint(80f, 380f)
        points[HandGesturePolicy.INDEX_TIP] = HandPoint(160f, 300f)
        points[HandGesturePolicy.MIDDLE_TIP] = HandPoint(200f, 290f)
        points[HandGesturePolicy.RING_TIP] = HandPoint(240f, 300f)
        points[HandGesturePolicy.PINKY_TIP] = HandPoint(280f, 330f)
        overrides.forEach { (index, point) -> points[index] = point }
        return points
    }

    @Test
    fun spreadFingersAreAnOpenHand() {
        assertEquals(HandGesture.OPEN, HandGesturePolicy.classify(hand(), HandGesture.NONE))
    }

    @Test
    fun thumbTouchingIndexIsAPinch() {
        val pinch = hand(HandGesturePolicy.THUMB_TIP to HandPoint(165f, 310f))
        assertEquals(HandGesture.PINCH, HandGesturePolicy.classify(pinch, HandGesture.OPEN))
    }

    @Test
    fun pinchHoldsUntilFingersSeparateClearly() {
        val loose = hand(HandGesturePolicy.THUMB_TIP to HandPoint(160f, 340f))
        assertEquals(HandGesture.OPEN, HandGesturePolicy.classify(loose, HandGesture.OPEN))
        assertEquals(HandGesture.PINCH, HandGesturePolicy.classify(loose, HandGesture.PINCH))
    }

    @Test
    fun foldedFingersAreAFist() {
        val fist = hand(
            HandGesturePolicy.INDEX_TIP to HandPoint(180f, 420f),
            HandGesturePolicy.MIDDLE_TIP to HandPoint(200f, 420f),
            HandGesturePolicy.RING_TIP to HandPoint(220f, 425f),
            HandGesturePolicy.PINKY_TIP to HandPoint(235f, 435f),
        )
        assertEquals(HandGesture.FIST, HandGesturePolicy.classify(fist, HandGesture.NONE))
    }

    @Test
    fun incompleteHandIsIgnored() {
        assertEquals(HandGesture.NONE, HandGesturePolicy.classify(hand().take(5), HandGesture.OPEN))
    }

    @Test
    fun pinchAnchorIsBetweenThumbAndIndex() {
        val pinch = hand(HandGesturePolicy.THUMB_TIP to HandPoint(170f, 310f))
        assertEquals(HandPoint(165f, 305f), HandGesturePolicy.anchor(pinch, HandGesture.PINCH))
    }

    @Test
    fun movingAcrossTheWholeViewMovesAcrossTheWholeFrustum() {
        val delta = HandMotionPolicy.translation(
            dxFraction = 0.5f,
            dyFraction = 0f,
            depth = 2f,
            focalX = 2f,
            focalY = 1f,
            cameraXAxis = floatArrayOf(1f, 0f, 0f),
            cameraYAxis = floatArrayOf(0f, 1f, 0f),
        )
        assertArrayEquals(floatArrayOf(1f, 0f, 0f), delta, 1e-5f)
    }

    @Test
    fun movingDownOnScreenMovesDownInTheWorld() {
        val delta = HandMotionPolicy.translation(0f, 0.1f, 1f, 1f, 1f, floatArrayOf(1f, 0f, 0f), floatArrayOf(0f, 1f, 0f))
        assertEquals(-0.2f, delta[1], 1e-5f)
    }

    @Test
    fun depthIsMeasuredAlongTheCameraForwardAxis() {
        val depth = HandMotionPolicy.depth(floatArrayOf(0f, 0f, -0.5f), floatArrayOf(0f, 0f, 0f), floatArrayOf(0f, 0f, 1f))
        assertEquals(0.5f, depth, 1e-5f)
    }

    @Test
    fun handsSpreadingApartZoomIn() {
        assertEquals(1.5f, HandMotionPolicy.zoomFactor(100f, 150f), 1e-5f)
        assertEquals(1f, HandMotionPolicy.zoomFactor(0f, 150f), 1e-5f)
    }

    @Test
    fun suddenJumpsAreIgnored() {
        assertEquals(true, HandMotionPolicy.isJump(0.4f, 0f))
        assertEquals(false, HandMotionPolicy.isJump(0.05f, 0.05f))
    }
}
