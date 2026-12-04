package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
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
    fun rayPicksTheBodyInFront() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        val hit = world.pick(floatArrayOf(0f, 0.04f, 1f, 0f, 0f, -1f))
        assertNotNull(hit)
        assertEquals(cube.id, hit!!.bodyId)
        assertNull(world.pick(floatArrayOf(0f, 0.04f, 1f, 0f, 0f, -1f), skipId = cube.id))
        assertNull(world.pick(floatArrayOf(1f, 0.04f, 1f, 0f, 0f, -1f)))
    }

    @Test
    fun grabbedBodyFollowsTheTarget() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        world.grab(cube.id)
        world.carryTo(floatArrayOf(0.3f, 0.2f, -0.2f))
        settle(world, 1f, 1000L)
        assertEquals(0.3f, cube.x, 0.02f)
        assertEquals(0.2f, cube.y, 0.03f)
        assertEquals(-0.2f, cube.z, 0.02f)
        world.release()
        settle(world, 2f, 2000L)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, cube.y, 0.01f)
    }

    @Test
    fun thrownBallKnocksTheCubeAway() {
        val world = ToyWorld()
        val cube = world.add(ToyShape.CUBE, 0, 1f, floatArrayOf(0f, 0.05f, 0f))
        settle(world, 1f)
        world.add(ToyShape.BALL, 1, 1f, floatArrayOf(0f, 0.05f, 0.5f), floatArrayOf(0f, 0f, -4f))
        settle(world, 2f, 1000L)
        assertTrue(cube.z < -0.02f)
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
    fun bodiesFarFromTheArenaAreStrays() {
        val world = ToyWorld()
        val far = world.add(ToyShape.BALL, 0, 1f, floatArrayOf(ToyPhysicsPolicy.ARENA_RADIUS_METERS + 1f, 0.1f, 0f))
        world.add(ToyShape.BALL, 0, 1f, floatArrayOf(0f, 0.1f, 0f))
        assertEquals(listOf(far.id), world.strays())
    }
}
