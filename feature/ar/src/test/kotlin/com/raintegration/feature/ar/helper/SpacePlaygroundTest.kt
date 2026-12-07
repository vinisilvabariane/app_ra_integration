package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.SpaceGrip
import com.raintegration.feature.ar.policy.SpaceViewPolicy
import com.raintegration.feature.ar.state.ToyShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SpacePlaygroundTest {
    private val lens = SpaceLens().also {
        it.update(
            floatArrayOf(0f, 0f, 0f),
            floatArrayOf(1f, 0f, 0f),
            floatArrayOf(0f, 1f, 0f),
            floatArrayOf(0f, 0f, 1f),
            1f,
            1f,
            1000,
            1000,
        )
    }

    private fun playground(): SpacePlayground = SpacePlayground(play = { _, _, _ -> }, pulse = {})

    private fun withOneToy(): SpacePlayground = playground().also {
        it.create(ToyShape.CUBE, 0, floatArrayOf(0f, 0f, -0.5f), 0L)
        it.frame(1f)
    }

    @Test
    fun pinchOnAnItemPicksItUpWithoutMovingIt() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.3f)), lens)
        assertTrue(space.holding)
        assertEquals(1, space.handsSeen)
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.3f)), lens)
        space.frame(1f)
        assertEquals(0f, space.bodies[0].x, 1e-4f)
        assertEquals(-0.5f, space.bodies[0].z, 1e-4f)
    }

    @Test
    fun heldItemFollowsThePinchAcrossTheScreen() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.3f)), lens)
        space.hands(listOf(SpaceGrip(600f, 500f, true, 0.3f)), lens)
        space.frame(1f)
        assertEquals(0.0981f, space.bodies[0].x, 1e-3f)
        assertEquals(0f, space.bodies[0].y, 1e-4f)
    }

    @Test
    fun pullingTheHandBackBringsTheItemCloser() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.4f)), lens)
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.8f)), lens)
        space.frame(1f)
        assertEquals(-1f, space.bodies[0].z, 1e-3f)
    }

    @Test
    fun pinchFarFromEverythingHoldsNothing() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(950f, 950f, true, 0.3f)), lens)
        assertFalse(space.holding)
    }

    @Test
    fun openHandOverAnItemDoesNotPickIt() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(500f, 500f, false, 0.3f)), lens)
        assertFalse(space.holding)
    }

    @Test
    fun oneMissedPinchDoesNotDropTheItem() {
        val space = withOneToy()
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.3f)), lens)
        space.hands(listOf(SpaceGrip(500f, 500f, false, 0.3f)), lens)
        assertTrue(space.holding)
        repeat(SpaceViewPolicy.RELEASE_MISSES) { space.hands(listOf(SpaceGrip(500f, 500f, false, 0.3f)), lens) }
        assertFalse(space.holding)
    }

    @Test
    fun losingTheHandParksTheItemWhereItIs() {
        val space = withOneToy()
        val toy = space.bodies[0]
        space.hands(listOf(SpaceGrip(500f, 500f, true, 0.3f)), lens)
        space.frame(1f)
        space.hands(emptyList(), lens)
        assertFalse(space.holding)
        assertTrue(space.isParked(toy.id))
        space.frame(1f)
        assertEquals(0f, toy.x, 1e-4f)
        assertEquals(-0.5f, toy.z, 1e-4f)
    }

    @Test
    fun touchDragCarriesUntilTheFingerLifts() {
        val space = withOneToy()
        val toy = space.grab(500f, 500f, lens)
        assertEquals(space.bodies[0], toy)
        space.hands(emptyList(), lens)
        assertTrue(space.holding)
        space.carry(floatArrayOf(1f, 1f, 1f))
        space.frame(1f)
        assertEquals(1f, space.bodies[0].x, 1e-4f)
        space.drop()
        assertFalse(space.holding)
    }

    @Test
    fun tapSelectsAndDeleteRemoves() {
        val space = withOneToy()
        assertFalse(space.tap(950f, 950f, lens))
        assertTrue(space.tap(500f, 500f, lens))
        assertEquals(space.bodies[0].id, space.selectedId)
        space.deleteSelected()
        assertTrue(space.bodies.isEmpty())
        assertNull(space.selectedId)
    }
}
