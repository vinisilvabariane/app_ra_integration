package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.state.ToyShape
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ToyPoliciesTest {

    @Test
    fun popGrowsPastFullSizeAndSettles() {
        assertTrue(ToyJuicePolicy.popScale(0L) < 0.1f)
        assertTrue((0L..340L step 10).any { ToyJuicePolicy.popScale(it) > 1.02f })
        assertEquals(1f, ToyJuicePolicy.popScale(340L), 1e-5f)
        assertEquals(1f, ToyJuicePolicy.popScale(5_000L), 1e-5f)
    }

    @Test
    fun squashFlattensThenFades() {
        val first = ToyJuicePolicy.squash(0L, 2f)
        assertTrue(first > 0.15f)
        assertTrue(ToyJuicePolicy.heightFactor(first) < 1f)
        assertTrue(ToyJuicePolicy.widthFactor(first) > 1f)
        assertEquals(0f, ToyJuicePolicy.squash(1_000L, 2f), 1e-5f)
        assertEquals(0f, ToyJuicePolicy.squash(-5L, 2f), 1e-5f)
        assertTrue(ToyJuicePolicy.squash(0L, 100f) <= 0.3f)
    }

    @Test
    fun comboClimbsWhileSpawningFastAndResetsAfterAPause() {
        var combo = 0
        repeat(3) { combo = ToySoundPolicy.nextCombo(combo, 300L) }
        assertEquals(3, combo)
        assertTrue(ToySoundPolicy.comboRate(3) > ToySoundPolicy.comboRate(1))
        assertEquals(0, ToySoundPolicy.nextCombo(combo, ToySoundPolicy.COMBO_WINDOW_MS + 1))
        assertTrue(ToySoundPolicy.comboRate(99) <= 2f)
    }

    @Test
    fun biggerToysSoundLowerAndHarderHitsSoundLouder() {
        assertTrue(ToySoundPolicy.impactRate(ToyShape.CUBE, 2f) < ToySoundPolicy.impactRate(ToyShape.CUBE, 1f))
        assertEquals(1f, ToySoundPolicy.impactRate(ToyShape.CUBE, 1f), 1e-4f)
        assertTrue(ToySoundPolicy.impactVolume(2f) > ToySoundPolicy.impactVolume(0.5f))
        assertEquals(1f, ToySoundPolicy.impactVolume(50f), 1e-5f)
    }

    @Test
    fun carriedToysRiseBeforeMovingSideways() {
        assertEquals(1f, ToyPhysicsPolicy.carrySidewaysFactor(0f), 1e-5f)
        assertEquals(1f, ToyPhysicsPolicy.carrySidewaysFactor(-0.2f), 1e-5f)
        assertTrue(ToyPhysicsPolicy.carrySidewaysFactor(0.1f) < 0.1f)
    }

    @Test
    fun scaleAndFrameTimeStayInBounds() {
        assertEquals(ToyPhysicsPolicy.MAX_SCALE, ToyPhysicsPolicy.scale(2f, 5f), 1e-5f)
        assertEquals(ToyPhysicsPolicy.MIN_SCALE, ToyPhysicsPolicy.scale(1f, 0.01f), 1e-5f)
        assertEquals(ToyPhysicsPolicy.MAX_FRAME_SECONDS, ToyPhysicsPolicy.frameSeconds(900L), 1e-5f)
        assertEquals(0.016f, ToyPhysicsPolicy.frameSeconds(16L), 1e-5f)
        assertTrue(ToyPhysicsPolicy.mass(ToyShape.CUBE, 2f) > ToyPhysicsPolicy.mass(ToyShape.CUBE, 1f) * 7f)
    }
}
