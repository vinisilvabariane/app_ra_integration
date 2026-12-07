package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.policy.SpaceGridPolicy
import com.raintegration.feature.ar.state.ToyShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs

class SpaceMapTest {
    @Test
    fun newItemParksWhereItWasPut() {
        val map = SpaceMap()
        val toy = map.add(ToyShape.CUBE, 0, 0.05f, 0.05f, 0.05f, 0L)
        map.step(1f)
        assertTrue(map.isParked(toy.id))
        assertEquals(0.05f, toy.x, 1e-4f)
        assertEquals(0.05f, toy.y, 1e-4f)
        assertEquals(0.05f, toy.z, 1e-4f)
    }

    @Test
    fun twoItemsNeverShareACell() {
        val map = SpaceMap()
        val first = map.add(ToyShape.CUBE, 0, 0.05f, 0.05f, 0.05f, 0L)
        val second = map.add(ToyShape.BALL, 1, 0.05f, 0.05f, 0.05f, 0L)
        map.step(1f)
        val gap = abs(first.x - second.x) + abs(first.y - second.y) + abs(first.z - second.z)
        assertTrue(gap > SpaceGridPolicy.CELL_METERS / 2f)
        assertTrue(map.isParked(first.id) && map.isParked(second.id))
    }

    @Test
    fun heldItemFollowsTheHandAndParksWhereReleased() {
        val map = SpaceMap()
        val toy = map.add(ToyShape.CUBE, 0, 0.05f, 0.05f, 0.05f, 0L)
        assertTrue(map.hold(toy.id))
        assertFalse(map.isParked(toy.id))
        map.carry(1f, 1f, 1f)
        map.step(1f)
        assertEquals(1f, toy.x, 1e-4f)
        assertEquals(toy, map.park())
        assertNull(map.heldId)
        map.step(1f)
        assertTrue(map.isParked(toy.id))
        assertEquals(1f, toy.x, 1e-4f)
        assertEquals(1f, toy.y, 1e-4f)
        assertEquals(1f, toy.z, 1e-4f)
    }

    @Test
    fun pickingUpFreesTheCell() {
        val map = SpaceMap()
        val first = map.add(ToyShape.CUBE, 0, 0.05f, 0.05f, 0.05f, 0L)
        map.hold(first.id)
        val second = map.add(ToyShape.BALL, 1, 0.05f, 0.05f, 0.05f, 0L)
        map.step(1f)
        assertEquals(0.05f, second.x, 1e-4f)
        assertEquals(0.05f, second.y, 1e-4f)
        assertEquals(0.05f, second.z, 1e-4f)
    }

    @Test
    fun onlyOneItemIsHeldAtATime() {
        val map = SpaceMap()
        val first = map.add(ToyShape.CUBE, 0, 0f, 0f, 0f, 0L)
        val second = map.add(ToyShape.CUBE, 0, 1f, 0f, 0f, 0L)
        assertTrue(map.hold(first.id))
        assertFalse(map.hold(second.id))
        assertEquals(first.id, map.heldId)
    }

    @Test
    fun removingAnItemFreesItsCell() {
        val map = SpaceMap()
        val first = map.add(ToyShape.CUBE, 0, 0.05f, 0.05f, 0.05f, 0L)
        map.remove(first.id)
        val second = map.add(ToyShape.BALL, 1, 0.05f, 0.05f, 0.05f, 0L)
        map.step(1f)
        assertEquals(1, map.size)
        assertEquals(0.05f, second.x, 1e-4f)
    }
}
