package com.raintegration.feature.ar.policy

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScreenRayPolicyTest {

    private val position = floatArrayOf(0f, 1f, 0f)
    private val xAxis = floatArrayOf(1f, 0f, 0f)
    private val yAxis = floatArrayOf(0f, 1f, 0f)
    private val zAxis = floatArrayOf(0f, 0f, 1f)

    @Test
    fun screenCenterLooksStraightAhead() {
        val ray = ScreenRayPolicy.ray(540f, 960f, 1080, 1920, 1.5f, 1f, position, xAxis, yAxis, zAxis)
        assertArrayEquals(floatArrayOf(0f, 1f, 0f, 0f, 0f, -1f), ray, 1e-5f)
    }

    @Test
    fun rightEdgeLeansRightByTheFieldOfView() {
        val ray = ScreenRayPolicy.ray(1080f, 960f, 1080, 1920, 1f, 1f, position, xAxis, yAxis, zAxis)
        assertEquals(ray[3], -ray[5], 1e-5f)
        assertEquals(0f, ray[4], 1e-5f)
    }

    @Test
    fun topOfTheScreenPointsUp() {
        val ray = ScreenRayPolicy.ray(540f, 0f, 1080, 1920, 1f, 1f, position, xAxis, yAxis, zAxis)
        assertTrue(ray[4] > 0f)
    }

    @Test
    fun downwardRayHitsTheFloor() {
        val point = ScreenRayPolicy.floorPoint(floatArrayOf(0f, 1f, 0f, 0.6f, -0.8f, 0f), 6f)
        assertArrayEquals(floatArrayOf(0.75f, 0f, 0f), point, 1e-5f)
    }

    @Test
    fun upwardOrDistantRaysMissTheFloor() {
        assertNull(ScreenRayPolicy.floorPoint(floatArrayOf(0f, 1f, 0f, 0f, 0.2f, -0.98f), 6f))
        assertNull(ScreenRayPolicy.floorPoint(floatArrayOf(0f, 1f, 0f, 0.999f, -0.04f, 0f), 6f))
        assertNull(ScreenRayPolicy.floorPoint(floatArrayOf(0f, -0.2f, 0f, 0f, -1f, 0f), 6f))
    }
}
