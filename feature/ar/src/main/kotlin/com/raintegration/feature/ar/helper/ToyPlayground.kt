package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.policy.ScreenRayPolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.policy.ToySoundPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.raintegration.feature.ar.state.ToySound
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

internal class ToyPlayground(
    private val play: (sound: ToySound, volume: Float, rate: Float) -> Unit,
    private val pulse: (strong: Boolean) -> Unit,
) {
    private val world = ToyWorld()
    private val cameraPosition = floatArrayOf(0f, 0.4f, 0.4f)
    private val cameraForward = floatArrayOf(0f, 0f, -1f)
    private var carrying = false
    private var combo = 0
    private var lastSpawnMs = Long.MIN_VALUE / 2
    private var pendingZoom = 1f

    val bodies = mutableStateListOf<ToyBody>()

    var selectedId by mutableStateOf<Int?>(null)
        private set

    var placed by mutableStateOf(false)
        private set

    val isFull: Boolean get() = bodies.size >= ToyPhysicsPolicy.MAX_BODIES

    fun place(shape: ToyShape, tint: Int, nowMs: Long) {
        placed = true
        play(ToySound.START, 1f, 1f)
        pulse(true)
        spawn(shape, tint, floatArrayOf(0f, 0f, 0f), nowMs, silent = true)
    }

    fun lookFrom(position: FloatArray, forward: FloatArray) {
        position.copyInto(cameraPosition)
        forward.copyInto(cameraForward)
    }

    fun tap(ray: FloatArray, shape: ToyShape, tint: Int, nowMs: Long) {
        val hit = world.pick(ray)
        if (hit != null) {
            selectedId = if (selectedId == hit.bodyId) null else hit.bodyId
            play(ToySound.PICK, 0.7f, 1f)
            pulse(false)
            return
        }
        val point = ScreenRayPolicy.floorPoint(ray, ToyPhysicsPolicy.ARENA_RADIUS_METERS) ?: return
        spawn(shape, tint, point, nowMs, silent = false)
    }

    fun grab(ray: FloatArray): Boolean {
        val hit = world.pick(ray) ?: return false
        selectedId = hit.bodyId
        carrying = true
        world.grab(hit.bodyId)
        play(ToySound.PICK, 0.8f, 1.25f)
        pulse(false)
        return true
    }

    fun carry(ray: FloatArray) {
        if (!carrying) return
        val toy = selectedId?.let(world::toy) ?: return
        val half = ToyPhysicsPolicy.halfHeight(toy.shape, toy.scale)
        val under = world.pick(ray, skipId = toy.id)
        val support = under?.let { world.toy(it.bodyId) }
        val target = if (under != null && support != null) {
            val top = support.y + ToyPhysicsPolicy.halfHeight(support.shape, support.scale)
            floatArrayOf(under.x, top + half + ToyPhysicsPolicy.STACK_GAP_METERS, under.z)
        } else {
            val floor = ScreenRayPolicy.floorPoint(ray, ToyPhysicsPolicy.ARENA_RADIUS_METERS) ?: return
            floatArrayOf(floor[0], half + ToyPhysicsPolicy.CARRY_LIFT_METERS, floor[2])
        }
        world.carryTo(target)
    }

    fun drop() {
        if (!carrying) return
        carrying = false
        world.release()
        play(ToySound.DROP, 0.6f, 1f)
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
        if (!placed) return
        if (isFull) bodies.firstOrNull { it.id != selectedId }?.let { removeToy(it.id) }
        val start = FloatArray(3) { cameraPosition[it] + cameraForward[it] * ToyPhysicsPolicy.THROW_OFFSET_METERS }
        val velocity = FloatArray(3) { cameraForward[it] * ToyPhysicsPolicy.THROW_SPEED }
        velocity[1] += ToyPhysicsPolicy.THROW_LIFT_SPEED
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
        carrying = false
        world.clear()
        bodies.clear()
        selectedId = null
        play(ToySound.SWEEP, 0.9f, 1f)
        pulse(true)
    }

    fun frame(seconds: Float, nowMs: Long) {
        if (!placed) return
        val impacts = world.step(seconds, nowMs)
        impacts.sortedByDescending { it.speed }.take(ToySoundPolicy.MAX_IMPACT_SOUNDS_PER_FRAME).forEach { impact ->
            val toy = world.toy(impact.bodyId) ?: return@forEach
            play(ToySound.KNOCK, ToySoundPolicy.impactVolume(impact.speed), ToySoundPolicy.impactRate(toy.shape, toy.scale))
        }
        if (impacts.any { it.speed >= ToySoundPolicy.STRONG_IMPACT_SPEED }) pulse(true)
        world.strays().forEach(::removeToy)
    }

    private fun spawn(shape: ToyShape, tint: Int, floor: FloatArray, nowMs: Long, silent: Boolean) {
        if (isFull) {
            play(ToySound.DROP, 0.5f, 0.7f)
            return
        }
        val height = ToyPhysicsPolicy.halfHeight(shape, 1f) + ToyPhysicsPolicy.DROP_HEIGHT_METERS
        bodies.add(world.add(shape, tint, 1f, floatArrayOf(floor[0], height, floor[2]), nowMs = nowMs))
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
            carrying = false
        }
        world.remove(id)
        bodies.removeAll { it.id == id }
    }

    private companion object {
        const val DEGREES_TO_RADIANS = (Math.PI / 180.0).toFloat()
        const val MIN_ZOOM_STEP = 0.96f
        const val MAX_ZOOM_STEP = 1.04f
    }
}
