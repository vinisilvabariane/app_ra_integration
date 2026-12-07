package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandPoint
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class SpacePoliciesTest {
    private val origin = floatArrayOf(1f, 2f, 3f)
    private val right = floatArrayOf(1f, 0f, 0f)
    private val up = floatArrayOf(0f, 1f, 0f)
    private val back = floatArrayOf(0f, 0f, 1f)

    @Test
    fun cellsSnapToTheirCenter() {
        assertEquals(0, SpaceGridPolicy.cell(0.05f))
        assertEquals(-1, SpaceGridPolicy.cell(-0.01f))
        assertEquals(0.06f, SpaceGridPolicy.center(0), 1e-4f)
        assertEquals(-0.06f, SpaceGridPolicy.center(-1), 1e-4f)
    }

    @Test
    fun cellKeysAreUnique() {
        assertNotEquals(SpaceGridPolicy.key(1, 0, 0), SpaceGridPolicy.key(0, 1, 0))
        assertNotEquals(SpaceGridPolicy.key(0, 1, 0), SpaceGridPolicy.key(0, 0, 1))
        assertNotEquals(SpaceGridPolicy.key(-1, 0, 0), SpaceGridPolicy.key(1, 0, 0))
        assertEquals(SpaceGridPolicy.key(-3, 7, 2), SpaceGridPolicy.key(-3, 7, 2))
    }

    @Test
    fun searchStartsAtTheWantedCell() {
        val first = SpaceGridPolicy.searchOrder.first()
        assertEquals(0, first[0])
        assertEquals(0, first[1])
        assertEquals(0, first[2])
    }

    @Test
    fun followNeverOvershoots() {
        assertEquals(1f, SpaceGridPolicy.follow(0f, 1f, 5f, SpaceGridPolicy.FOLLOW_GAIN), 1e-5f)
        val partial = SpaceGridPolicy.follow(0f, 1f, 0.01f, SpaceGridPolicy.FOLLOW_GAIN)
        assertTrue(partial > 0f && partial < 1f)
    }

    @Test
    fun screenPointAndProjectionAgree() {
        val world = SpaceViewPolicy.point(300f, 700f, 1080, 1920, 1.5f, 0.8f, origin, right, up, back, 0.6f)
        val dx = world[0] - origin[0]
        val dy = world[1] - origin[1]
        val dz = world[2] - origin[2]
        assertEquals(0.6f, sqrt(dx * dx + dy * dy + dz * dz), 1e-4f)
        assertTrue(dz < 0f)
        val shown = SpaceViewPolicy.project(world[0], world[1], world[2], 1080, 1920, 1.5f, 0.8f, origin, right, up, back)
        assertNotNull(shown)
        assertEquals(300f, shown!![0], 0.5f)
        assertEquals(700f, shown[1], 0.5f)
    }

    @Test
    fun screenCenterLooksStraightAhead() {
        val world = SpaceViewPolicy.point(540f, 960f, 1080, 1920, 1.5f, 0.8f, origin, right, up, back, 0.5f)
        assertEquals(1f, world[0], 1e-4f)
        assertEquals(2f, world[1], 1e-4f)
        assertEquals(2.5f, world[2], 1e-4f)
    }

    @Test
    fun pointsBehindTheCameraAreHidden() {
        assertNull(SpaceViewPolicy.project(1f, 2f, 4f, 1080, 1920, 1.5f, 0.8f, origin, right, up, back))
    }

    @Test
    fun biggerHandMeansCloser() {
        assertEquals(0.45f, SpaceViewPolicy.handDistance(200f, 1000f), 1e-4f)
        assertEquals(SpaceViewPolicy.MIN_REACH_METERS, SpaceViewPolicy.handDistance(10000f, 1000f), 1e-4f)
        assertEquals(SpaceViewPolicy.MAX_REACH_METERS, SpaceViewPolicy.handDistance(1f, 1000f), 1e-4f)
        assertEquals(SpaceViewPolicy.MAX_REACH_METERS, SpaceViewPolicy.handDistance(0f, 1000f), 1e-4f)
    }

    @Test
    fun carriedItemKeepsItsDistanceUntilTheHandMovesInDepth() {
        assertEquals(0.9f, SpaceViewPolicy.carryDistance(0.9f, 0.4f, 0.4f), 1e-4f)
        assertEquals(0.45f, SpaceViewPolicy.carryDistance(0.9f, 0.4f, 0.2f), 1e-4f)
        assertEquals(SpaceViewPolicy.MAX_CARRY_METERS, SpaceViewPolicy.carryDistance(2f, 0.2f, 1.2f), 1e-4f)
    }

    @Test
    fun radarIsRelativeToWhereThePhoneFaces() {
        val spot = SpaceViewPolicy.radar(1f, -2f, floatArrayOf(0f, 0f, 0f), right, back)
        assertEquals(1f / SpaceViewPolicy.RADAR_RANGE_METERS, spot[0], 1e-4f)
        assertEquals(2f / SpaceViewPolicy.RADAR_RANGE_METERS, spot[1], 1e-4f)
    }

    @Test
    fun quarterTurnsFollowTheImageRightEdge() {
        assertEquals(0, ImageTurnPolicy.quarterTurns(1f, 0f))
        assertEquals(1, ImageTurnPolicy.quarterTurns(0f, 1f))
        assertEquals(2, ImageTurnPolicy.quarterTurns(-1f, 0f))
        assertEquals(3, ImageTurnPolicy.quarterTurns(0f, -1f))
        assertEquals(90f, ImageTurnPolicy.degrees(1), 1e-4f)
    }

    @Test
    fun turnedPointsMapBackToTheOriginalImage() {
        assertSame(0.2f, 0.7f, ImageTurnPolicy.original(HandPoint(0.2f, 0.7f), 0))
        assertSame(0.2f, 0.7f, ImageTurnPolicy.original(HandPoint(0.3f, 0.2f), 1))
        assertSame(0.2f, 0.7f, ImageTurnPolicy.original(HandPoint(0.8f, 0.3f), 2))
        assertSame(0.2f, 0.7f, ImageTurnPolicy.original(HandPoint(0.7f, 0.8f), 3))
    }

    @Test
    fun hintAsksToMoveWhenTrackingIsLost() {
        val lost = SpaceHintPolicy.hint(tracking = false, items = 2, hands = 1, holding = true)
        val holding = SpaceHintPolicy.hint(tracking = true, items = 2, hands = 1, holding = true)
        val empty = SpaceHintPolicy.hint(tracking = true, items = 0, hands = 0, holding = false)
        assertNotEquals(lost, holding)
        assertNotEquals(holding, empty)
    }

    private fun assertSame(x: Float, y: Float, point: HandPoint) {
        assertEquals(x, point.x, 1e-4f)
        assertEquals(y, point.y, 1e-4f)
    }
}
