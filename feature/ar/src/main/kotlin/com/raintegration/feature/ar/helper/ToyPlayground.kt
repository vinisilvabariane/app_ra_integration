package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.HandReach
import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.policy.HandGesturePolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.policy.ToySoundPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.raintegration.feature.ar.state.ToySound
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.hypot

internal class ToyPlayground(
    private val play: (sound: ToySound, volume: Float, rate: Float) -> Unit,
    private val pulse: (strong: Boolean) -> Unit,
) {
    private val world = ToyWorld()
    private val pushers = FloatArray(ToyPhysicsPolicy.MAX_PUSHERS * 3)
    private var halfWidth = DEFAULT_HALF_WIDTH_METERS
    private var carrier = CARRIER_NONE
    private var combo = 0
    private var lastSpawnMs = Long.MIN_VALUE / 2
    private var pendingZoom = 1f
    private var throwFromLeft = true

    val bodies = mutableStateListOf<ToyBody>()

    var selectedId by mutableStateOf<Int?>(null)
        private set

    var started by mutableStateOf(false)
        private set

    var handsSeen by mutableIntStateOf(0)
        private set

    val isFull: Boolean get() = bodies.size >= ToyPhysicsPolicy.MAX_BODIES

    fun resize(halfWidthMeters: Float) {
        if (halfWidthMeters <= 0f) return
        halfWidth = halfWidthMeters
        world.setWalls(halfWidthMeters)
    }

    fun start(nowMs: Long) {
        if (started) return
        started = true
        play(ToySound.START, 1f, 1f)
        pulse(true)
        STARTERS.forEachIndexed { index, shape ->
            val x = (index - (STARTERS.size - 1) / 2f) * halfWidth * STARTER_SPREAD
            spawn(shape, STARTER_TINTS[index], x, STARTER_HEIGHT_METERS + index * STARTER_STAGGER_METERS, nowMs, silent = true)
        }
    }

    fun tap(x: Float, y: Float, shape: ToyShape, tint: Int, nowMs: Long) {
        val hit = world.pickAt(x, y)
        if (hit != null) {
            selectedId = if (selectedId == hit.bodyId) null else hit.bodyId
            play(ToySound.PICK, 0.7f, 1f)
            pulse(false)
            return
        }
        spawn(shape, tint, x, y, nowMs, silent = false)
    }

    fun grab(x: Float, y: Float): Boolean {
        if (carrier != CARRIER_NONE) return false
        val hit = world.pickAt(x, y) ?: return false
        take(hit.bodyId, CARRIER_TOUCH)
        return true
    }

    fun carry(x: Float, y: Float) {
        if (carrier == CARRIER_TOUCH) world.carryTo(x, y)
    }

    fun drop() {
        if (carrier == CARRIER_TOUCH) letGo()
    }

    fun hands(reaches: List<HandReach>) {
        handsSeen = reaches.size
        val held = if (carrier == CARRIER_HAND) selectedId?.let(world::toy) else null
        val pinches = reaches.filter { it.pinching }
        when {
            held != null -> {
                val grip = pinches.minByOrNull { hypot(it.x - held.x, it.y - held.y) }
                if (grip != null) world.carryTo(grip.x, grip.y) else letGo()
            }
            carrier == CARRIER_HAND -> letGo()
            carrier == CARRIER_NONE -> pinches.firstNotNullOfOrNull { grip ->
                world.nearest(grip.x, grip.y, ToyPhysicsPolicy.GRAB_REACH_METERS)?.also {
                    take(it.id, CARRIER_HAND)
                    world.carryTo(grip.x, grip.y)
                }
            }
        }
        pushers.fill(0f)
        reaches.take(MAX_HANDS).forEachIndexed { hand, reach ->
            if (!reach.pinching) reach.colliders.copyInto(pushers, hand * HandGesturePolicy.COLLIDERS * 3)
        }
        world.setPushers(pushers)
    }

    fun reshape(zoom: Float, rotationDegrees: Float) {
        val toy = selectedId?.let(world::toy) ?: return
        if (rotationDegrees != 0f) world.turn(toy.id, -rotationDegrees * DEGREES_TO_RADIANS)
        pendingZoom *= zoom
        if (pendingZoom in MIN_ZOOM_STEP..MAX_ZOOM_STEP) return
        val next = ToyPhysicsPolicy.scale(toy.scale, pendingZoom)
        pendingZoom = 1f
        if (next != toy.scale) world.rescale(toy.id, next)
    }

    fun endReshape() {
        pendingZoom = 1f
    }

    fun throwBall(tint: Int, nowMs: Long) {
        if (isFull) bodies.firstOrNull { it.id != selectedId }?.let { removeToy(it.id) }
        val side = if (throwFromLeft) -1f else 1f
        throwFromLeft = !throwFromLeft
        val start = floatArrayOf(side * (halfWidth - ToyPhysicsPolicy.SPAWN_MARGIN_METERS), ToyPhysicsPolicy.THROW_HEIGHT_METERS, 0f)
        val velocity = floatArrayOf(-side * ToyPhysicsPolicy.THROW_SPEED * THROW_ACROSS, -ToyPhysicsPolicy.THROW_SPEED * THROW_DOWN, 0f)
        bodies.add(world.add(ToyShape.BALL, tint, ToyPhysicsPolicy.THROW_SCALE, start, velocity, nowMs))
        play(ToySound.THROW, 0.9f, 1f)
        pulse(false)
    }

    fun deleteSelected() {
        val id = selectedId ?: return
        removeToy(id)
        play(ToySound.POOF, 0.8f, 1f)
        pulse(false)
    }

    fun clear() {
        if (bodies.isEmpty()) return
        carrier = CARRIER_NONE
        world.clear()
        bodies.clear()
        selectedId = null
        play(ToySound.SWEEP, 0.9f, 1f)
        pulse(true)
    }

    fun frame(seconds: Float, nowMs: Long) {
        val impacts = world.step(seconds, nowMs)
        impacts.sortedByDescending { it.speed }.take(ToySoundPolicy.MAX_IMPACT_SOUNDS_PER_FRAME).forEach { impact ->
            val toy = world.toy(impact.bodyId) ?: return@forEach
            play(ToySound.KNOCK, ToySoundPolicy.impactVolume(impact.speed), ToySoundPolicy.impactRate(toy.shape, toy.scale))
        }
        if (impacts.any { it.speed >= ToySoundPolicy.STRONG_IMPACT_SPEED }) pulse(true)
        world.strays().forEach(::removeToy)
    }

    private fun take(id: Int, by: Int) {
        selectedId = id
        carrier = by
        world.grab(id)
        play(ToySound.PICK, 0.8f, 1.25f)
        pulse(false)
    }

    private fun letGo() {
        carrier = CARRIER_NONE
        world.release()
        play(ToySound.DROP, 0.6f, 1f)
    }

    private fun spawn(shape: ToyShape, tint: Int, x: Float, y: Float, nowMs: Long, silent: Boolean) {
        if (isFull) {
            play(ToySound.DROP, 0.5f, 0.7f)
            return
        }
        val half = ToyPhysicsPolicy.halfHeight(shape, 1f)
        val reach = (halfWidth - half - ToyPhysicsPolicy.SPAWN_MARGIN_METERS).coerceAtLeast(0f)
        bodies.add(world.add(shape, tint, 1f, floatArrayOf(x.coerceIn(-reach, reach), y.coerceAtLeast(half), 0f), nowMs = nowMs))
        combo = ToySoundPolicy.nextCombo(combo, nowMs - lastSpawnMs)
        lastSpawnMs = nowMs
        if (!silent) {
            play(ToySound.POP, 0.85f, ToySoundPolicy.comboRate(combo))
            pulse(false)
        }
    }

    private fun removeToy(id: Int) {
        if (selectedId == id) {
            selectedId = null
            carrier = CARRIER_NONE
        }
        world.remove(id)
        bodies.removeAll { it.id == id }
    }

    private companion object {
        const val DEGREES_TO_RADIANS = (Math.PI / 180.0).toFloat()
        const val MIN_ZOOM_STEP = 0.96f
        const val MAX_ZOOM_STEP = 1.04f
        const val DEFAULT_HALF_WIDTH_METERS = 0.19f
        const val MAX_HANDS = 2
        const val CARRIER_NONE = 0
        const val CARRIER_TOUCH = 1
        const val CARRIER_HAND = 2
        const val STARTER_SPREAD = 0.55f
        const val STARTER_HEIGHT_METERS = 0.25f
        const val STARTER_STAGGER_METERS = 0.06f
        const val THROW_ACROSS = 0.8f
        const val THROW_DOWN = 0.6f
        val STARTERS = listOf(ToyShape.CUBE, ToyShape.BALL, ToyShape.CYLINDER)
        val STARTER_TINTS = listOf(0, 4, 2)
    }
}
