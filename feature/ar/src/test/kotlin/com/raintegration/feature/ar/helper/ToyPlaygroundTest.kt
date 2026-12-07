package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.HandReach
import com.raintegration.feature.ar.policy.HandGesturePolicy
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
    ).apply { resize(HALF_WIDTH) }

    private fun run(playground: ToyPlayground, seconds: Float, fromMs: Long): Long {
        var now = fromMs
        repeat((seconds * 60).toInt()) {
            now += 16
            playground.frame(1f / 60f, now)
        }
        return now
    }

    private fun hand(x: Float, y: Float, pinching: Boolean): HandReach {
        val colliders = FloatArray(HandGesturePolicy.COLLIDERS * 3)
        for (index in 0 until HandGesturePolicy.COLLIDERS) {
            colliders[index * 3] = x
            colliders[index * 3 + 1] = y + index * 0.01f
            colliders[index * 3 + 2] = 0.012f
        }
        return HandReach(x, y, pinching, colliders)
    }

    @Test
    fun startingDropsAFewToysWithAJingleOnlyOnce() {
        val playground = playground()
        playground.start(0L)
        playground.start(10L)
        assertTrue(playground.started)
        assertEquals(3, playground.bodies.size)
        assertEquals(listOf(ToySound.START), sounds)
    }

    @Test
    fun tappingEmptySpaceCreatesAToyWithRisingPitch() {
        val playground = playground()
        playground.tap(-0.1f, 0.3f, ToyShape.BALL, 2, 100L)
        playground.tap(0.1f, 0.3f, ToyShape.CONE, 2, 300L)
        assertEquals(2, playground.bodies.size)
        assertEquals(ToyShape.CONE, playground.bodies.last().shape)
        val pops = sounds.indices.filter { sounds[it] == ToySound.POP }.map { rates[it] }
        assertEquals(2, pops.size)
        assertTrue(pops[1] > pops[0])
    }

    @Test
    fun toysAreCreatedInsideTheWalls() {
        val playground = playground()
        playground.tap(5f, -1f, ToyShape.CUBE, 0, 0L)
        val toy = playground.bodies.first()
        assertTrue(toy.x < HALF_WIDTH - ToyPhysicsPolicy.CUBE_HALF)
        assertTrue(toy.y >= ToyPhysicsPolicy.CUBE_HALF)
    }

    @Test
    fun tappingAToySelectsItAndTappingAgainClears() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        val now = run(playground, 1f, 0L)
        playground.tap(0f, 0.04f, ToyShape.CUBE, 0, now)
        assertEquals(playground.bodies.first().id, playground.selectedId)
        assertEquals(1, playground.bodies.size)
        playground.tap(0f, 0.04f, ToyShape.CUBE, 0, now + 10)
        assertNull(playground.selectedId)
    }

    @Test
    fun draggingCarriesTheToyAndDroppingReleasesIt() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        var now = run(playground, 1f, 0L)
        val toy = playground.bodies.first()
        assertTrue(playground.grab(0f, 0.04f))
        playground.carry(0.1f, 0.3f)
        now = run(playground, 1f, now)
        assertEquals(0.1f, toy.x, 0.03f)
        assertEquals(0.3f, toy.y, 0.03f)
        playground.drop()
        run(playground, 2f, now)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, toy.y, 0.012f)
        assertFalse(playground.grab(-0.15f, 0.3f))
    }

    @Test
    fun pinchingNearAToyPicksItUpAndOpeningTheHandLetsGo() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        var now = run(playground, 1f, 0L)
        val toy = playground.bodies.first()
        playground.hands(listOf(hand(0.05f, 0.05f, pinching = true)))
        assertEquals(toy.id, playground.selectedId)
        assertEquals(1, playground.handsSeen)
        playground.hands(listOf(hand(-0.08f, 0.35f, pinching = true)))
        now = run(playground, 1f, now)
        assertEquals(-0.08f, toy.x, 0.03f)
        assertEquals(0.35f, toy.y, 0.03f)
        playground.hands(listOf(hand(0.15f, 0.5f, pinching = false)))
        run(playground, 2f, now)
        assertEquals(ToyPhysicsPolicy.CUBE_HALF, toy.y, 0.012f)
        assertTrue(sounds.contains(ToySound.DROP))
    }

    @Test
    fun pinchingFarFromEveryToyGrabsNothing() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        run(playground, 1f, 0L)
        playground.hands(listOf(hand(0.15f, 0.5f, pinching = true)))
        assertNull(playground.selectedId)
        playground.hands(emptyList())
        assertEquals(0, playground.handsSeen)
    }

    @Test
    fun anOpenHandSweepsToysAside() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        var now = run(playground, 1f, 0L)
        val toy = playground.bodies.first()
        repeat(50) { frame ->
            playground.hands(listOf(hand(-0.15f + frame * 0.004f, 0.01f, pinching = false)))
            now = run(playground, 1f / 60f, now)
        }
        assertTrue(toy.x > 0.03f)
    }

    @Test
    fun deleteAndClearRemoveToys() {
        val playground = playground()
        playground.tap(0.1f, 0.1f, ToyShape.BALL, 0, 50L)
        playground.tap(-0.1f, 0.1f, ToyShape.CUBE, 0, 60L)
        val now = run(playground, 1f, 60L)
        playground.tap(-0.1f, 0.04f, ToyShape.CUBE, 0, now)
        playground.deleteSelected()
        assertEquals(1, playground.bodies.size)
        assertNull(playground.selectedId)
        playground.clear()
        assertTrue(playground.bodies.isEmpty())
        assertTrue(sounds.containsAll(listOf(ToySound.POOF, ToySound.SWEEP)))
    }

    @Test
    fun theStageNeverHoldsMoreThanTheLimit() {
        val playground = playground()
        repeat(ToyPhysicsPolicy.MAX_BODIES + 5) { index ->
            playground.tap(-0.15f + (index % 4) * 0.1f, 1f + index * 0.2f, ToyShape.BALL, 0, 10_000L + index * 5_000L)
        }
        assertEquals(ToyPhysicsPolicy.MAX_BODIES, playground.bodies.size)
        playground.throwBall(0, 900_000L)
        assertEquals(ToyPhysicsPolicy.MAX_BODIES, playground.bodies.size)
    }

    @Test
    fun thrownBallsAlternateSides() {
        val playground = playground()
        playground.throwBall(0, 0L)
        playground.throwBall(0, 10L)
        assertTrue(playground.bodies[0].x < 0f)
        assertTrue(playground.bodies[1].x > 0f)
    }

    @Test
    fun twoFingersResizeTheSelectedToy() {
        val playground = playground()
        playground.tap(0f, 0.1f, ToyShape.CUBE, 0, 0L)
        val now = run(playground, 1f, 0L)
        playground.tap(0f, 0.04f, ToyShape.CUBE, 0, now)
        playground.reshape(1.5f, 0f)
        assertEquals(1.5f, playground.bodies.first().scale, 0.001f)
        playground.reshape(10f, 0f)
        assertEquals(ToyPhysicsPolicy.MAX_SCALE, playground.bodies.first().scale, 0.001f)
    }

    private companion object {
        const val HALF_WIDTH = 0.2f
    }
}
