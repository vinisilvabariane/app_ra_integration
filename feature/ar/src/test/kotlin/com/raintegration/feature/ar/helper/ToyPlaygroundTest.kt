package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.raintegration.feature.ar.state.ToySound
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ToyPlaygroundTest {

    private val sounds = ArrayList<ToySound>()
    private val rates = ArrayList<Float>()

    private fun playground() = ToyPlayground(
        play = { sound, _, rate ->
            sounds.add(sound)
            rates.add(rate)
        },
        pulse = {},
    ).apply { place(ToyShape.CUBE, 0, 0L) }

    private fun down(x: Float, z: Float) = floatArrayOf(x, 1f, z, 0f, -1f, 0f)

    private fun run(playground: ToyPlayground, seconds: Float, fromMs: Long): Long {
        var now = fromMs
        repeat((seconds * 60).toInt()) {
            now += 16
            playground.frame(1f / 60f, now)
        }
        return now
    }

    @Test
    fun placingStartsWithOneToyAndAJingle() {
        val playground = playground()
        assertTrue(playground.placed)
        assertEquals(1, playground.bodies.size)
        assertEquals(listOf(ToySound.START), sounds)
    }

    @Test
    fun tappingTheFloorCreatesAToyWithRisingPitch() {
        val playground = playground()
        playground.tap(down(0.4f, 0f), ToyShape.BALL, 2, 100L)
        playground.tap(down(0.6f, 0f), ToyShape.CONE, 2, 300L)
        assertEquals(3, playground.bodies.size)
        assertEquals(ToyShape.CONE, playground.bodies.last().shape)
        val pops = sounds.indices.filter { sounds[it] == ToySound.POP }.map { rates[it] }
        assertEquals(2, pops.size)
        assertTrue(pops[1] > pops[0])
    }

    @Test
    fun tappingAToySelectsItAndTappingAgainClears() {
        val playground = playground()
        val now = run(playground, 1f, 0L)
        playground.tap(down(0f, 0f), ToyShape.CUBE, 0, now)
        assertEquals(playground.bodies.first().id, playground.selectedId)
        assertEquals(1, playground.bodies.size)
        playground.tap(down(0f, 0f), ToyShape.CUBE, 0, now + 10)
        assertNull(playground.selectedId)
    }

    @Test
    fun draggingCarriesTheToyAndDroppingReleasesIt() {
        val playground = playground()
        var now = run(playground, 1f, 0L)
        val toy = playground.bodies.first()
        assertTrue(playground.grab(down(0f, 0f)))
        playground.carry(down(0.3f, 0.2f))
        now = run(playground, 1f, now)
        assertEquals(0.3f, toy.x, 0.03f)
        assertEquals(0.2f, toy.z, 0.03f)
        assertTrue(toy.y > ToyPhysicsPolicy.CUBE_HALF + 0.03f)
        playground.drop()
        run(playground, 2f, now)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, toy.y, 0.012f)
        assertFalse(playground.grab(down(2f, 2f)))
    }

    @Test
    fun carryingOverAnotherToyLiftsAboveIt() {
        val playground = playground()
        playground.tap(down(0.4f, 0f), ToyShape.CUBE, 1, 50L)
        var now = run(playground, 1.5f, 50L)
        val carried = playground.bodies[1]
        assertTrue(playground.grab(down(0.4f, 0f)))
        playground.carry(down(0f, 0f))
        now = run(playground, 1.5f, now)
        assertTrue(carried.y > ToyPhysicsPolicy.CUBE_HALF * 3f)
        playground.drop()
        run(playground, 2.5f, now)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF * 3f, carried.y, 0.015f)
    }

    @Test
    fun deleteAndClearRemoveToys() {
        val playground = playground()
        playground.tap(down(0.4f, 0f), ToyShape.BALL, 0, 50L)
        val now = run(playground, 1f, 50L)
        playground.tap(down(0f, 0f), ToyShape.CUBE, 0, now)
        playground.deleteSelected()
        assertEquals(1, playground.bodies.size)
        assertNull(playground.selectedId)
        playground.clear()
        assertTrue(playground.bodies.isEmpty())
        assertTrue(sounds.containsAll(listOf(ToySound.POOF, ToySound.SWEEP)))
    }

    @Test
    fun theArenaNeverHoldsMoreThanTheLimit() {
        val playground = playground()
        repeat(ToyPhysicsPolicy.MAX_BODIES + 5) { index ->
            playground.tap(down(0.2f + index * 0.12f, 1f), ToyShape.BALL, 0, 10_000L + index * 5_000L)
        }
        assertEquals(ToyPhysicsPolicy.MAX_BODIES, playground.bodies.size)
        playground.throwBall(0, 900_000L)
        assertEquals(ToyPhysicsPolicy.MAX_BODIES, playground.bodies.size)
    }

    @Test
    fun pinchingResizesTheSelectedToy() {
        val playground = playground()
        val now = run(playground, 1f, 0L)
        playground.tap(down(0f, 0f), ToyShape.CUBE, 0, now)
        playground.reshape(1.5f, 0f)
        assertEquals(1.5f, playground.bodies.first().scale, 0.001f)
        playground.reshape(10f, 0f)
        assertEquals(ToyPhysicsPolicy.MAX_SCALE, playground.bodies.first().scale, 0.001f)
    }
}
