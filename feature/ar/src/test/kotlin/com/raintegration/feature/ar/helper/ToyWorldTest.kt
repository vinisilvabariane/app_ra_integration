package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import kotlin.math.abs
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToyWorldTest {

    private fun settle(world: ToyWorld, seconds: Float = 3f, fromMs: Long = 0L): Long {
        var now = fromMs
        repeat((seconds * 60).toInt()) {
            now += 16
            world.step(1f / 60f, now)
        }
        return now
    }

    private fun pusher(x: Float, y: Float, radius: Float): FloatArray = floatArrayOf(x, y, radius)

    @Test
    fun droppedCubeRestsOnTheFloor() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.3f, 0f))
        settle(world)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, cube.y, 0.006f)
        assertEquals(0f, cube.x, 0.05f)
    }

    @Test
    fun cubesStackOnTopOfEachOther() {
        val world = ToyWorld()
        val bottom = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        val top = world.add(ToyShape.CUBE, 1, 1f, floatArrayOf(0f, 0.2f, 0f))
        settle(world, 3f, 1000L)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, bottom.y, 0.008f)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF * 3f, top.y, 0.012f)
    }

    @Test
    fun landingReportsAnImpact() {
        val world = ToyWorld()
        val ball = world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0f, 0.4f, 0f))
        var now = 0L
        val impacts = (0 until 120).flatMap {
            now += 16
            world.step(1f / 60f, now)
        }
        assertTrue(impacts.any { it.bodyId == ball.id && it.speed > ToyPhysicsPolicy.MIN_IMPACT_SPEED })
        assertTrue(ball.impactSpeed > 0f)
    }

    @Test
    fun restingBodiesStayQuiet() {
        val world = ToyWorld()
        world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        var now = settle(world, 3f)
        val impacts = (0 until 60).flatMap {
            now += 16
            world.step(1f / 60f, now)
        }
        assertTrue(impacts.isEmpty())
    }

    @Test
    fun pickFindsTheBodyUnderThePoint() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        val hit = world.pickAt(0.01f, 0.04f)
        assertNotNull(hit)
        assertEquals(cube.id, hit!!.bodyId)
        assertNull(world.pickAt(0.01f, 0.04f, skipId = cube.id))
        assertNull(world.pickAt(0.3f, 0.04f))
    }

    @Test
    fun nearestReachesOnlyCloseBodies() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        assertEquals(cube.id, world.nearest(0.06f, 0.04f, 0.03f)?.id)
        assertNull(world.nearest(0.2f, 0.04f, 0.03f))
    }

    @Test
    fun grabbedBodyFollowsTheTarget() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        world.grab(cube.id)
        world.carryTo(0.12f, 0.3f)
        settle(world, 1f, 1000L)
        assertEquals(0.12f, cube.x, 0.02f)
        assertEquals(0.3f, cube.y, 0.03f)
        world.release()
        settle(world, 2f, 2000L)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, cube.y, 0.01f)
    }

    @Test
    fun thrownBallKnocksTheCubeAway() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        world.add(ToyShape.BALL, 1, 1f, floatArrayOf(-0.5f, 0.05f, 0f), floatArrayOf(4f, 0f, 0f))
        settle(world, 2f, 1000L)
        assertTrue(cube.x > 0.02f)
    }

    @Test
    fun bodiesNeverLeaveTheStagePlane() {
        val world = ToyWorld()
        val ball = world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0f, 0.2f, 0f), floatArrayOf(0.5f, 0f, 3f))
        val cone = world.add(ToyShape.CONE, 0, 1f, floatArrayOf(0.02f, 0.5f, 0f))
        settle(world, 2f)
        assertEquals(0f, ball.z, 1e-4f)
        assertEquals(0f, cone.z, 1e-4f)
    }

    @Test
    fun wallsKeepBodiesInside() {
        val world = ToyWorld()
        world.setWalls(0.2f)
        val ball = world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0f, 0.05f, 0f), floatArrayOf(3f, 0f, 0f))
        var now = 0L
        repeat(240) {
            now += 16
            world.step(1f / 60f, now)
            assertTrue(abs(ball.x) <= 0.2f - ToyPhysicsPolicy.BALL_RADIUS + 0.02f)
        }
    }

    @Test
    fun movingFingerPushesTheCube() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        var now = settle(world, 1f)
        world.setPushers(pusher(-0.15f, 0.04f, 0.015f))
        repeat(60) { frame ->
            world.setPushers(pusher(-0.15f + frame * 0.004f, 0.04f, 0.015f))
            now += 16
            world.step(1f / 60f, now)
        }
        assertTrue(cube.x > 0.03f)
        assertEquals(0f, cube.z, 1e-4f)
    }

    private fun sweep(radius: Float): Float {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        var now = settle(world, 1f)
        repeat(40) { frame ->
            world.setPushers(pusher(-0.2f + frame * 0.003f, 0.04f, radius))
            now += 16
            world.step(1f / 60f, now)
        }
        return cube.x
    }

    @Test
    fun biggerPushersReachFurther() {
        assertTrue(sweep(0.06f) > 0.005f)
        assertEquals(0f, sweep(0.015f), 0.002f)
    }

    @Test
    fun removedPushersStopPushing() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        var now = settle(world, 1f)
        world.setPushers(pusher(-0.15f, 0.04f, 0.015f))
        world.setPushers(FloatArray(3))
        world.setPushers(pusher(0.3f, 0.3f, 0.015f))
        world.setPushers(FloatArray(3))
        repeat(60) {
            now += 16
            world.step(1f / 60f, now)
        }
        assertEquals(0f, cube.x, 0.01f)
    }

    @Test
    fun rescaleKeepsTheBodyAndGrowsIt() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        world.rescale(cube.id, 2f)
        settle(world, 2f, 1000L)
        assertEquals(1, world.size)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF * 2f, cube.y, 0.012f)
    }

    @Test
    fun removeAndClearEmptyTheWorld() {
        val world = ToyWorld()
        val first = world.add(ToyShape.CONE, 0, 1f, floatArrayOf(0f, 0.1f, 0f))
        world.add(ToyShape.CYLINDER, 0, 1f, floatArrayOf(0.3f, 0.1f, 0f))
        world.remove(first.id)
        assertEquals(1, world.size)
        world.clear()
        assertEquals(0, world.size)
    }

    @Test
    fun bodiesFarFromTheStageAreStrays() {
        val world = ToyWorld()
        world.setWalls(0.2f)
        val far = world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0.2f + ToyPhysicsPolicy.STRAY_MARGIN_METERS + 0.5f, 0.1f, 0f))
        world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0f, 0.1f, 0f))
        assertEquals(listOf(far.id), world.strays())
    }
}
