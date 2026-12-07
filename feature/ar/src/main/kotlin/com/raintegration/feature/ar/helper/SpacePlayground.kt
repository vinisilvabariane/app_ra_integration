package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.MapDot
import com.raintegration.feature.ar.model.SpaceGrip
import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.policy.SpaceGridPolicy
import com.raintegration.feature.ar.policy.SpaceViewPolicy
import com.raintegration.feature.ar.policy.ToyPhysicsPolicy
import com.raintegration.feature.ar.state.ToyShape
import com.raintegration.feature.ar.state.ToySound
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlin.math.hypot

internal class SpacePlayground(
    private val play: (sound: ToySound, volume: Float, rate: Float) -> Unit,
    private val pulse: (strong: Boolean) -> Unit,
) {
    private val map = SpaceMap()
    private var heldByTouch = false
    private var holdMeters = SpaceGridPolicy.SPAWN_DISTANCE_METERS
    private var reachAtGrab = 0f
    private var misses = 0

    val bodies = mutableStateListOf<ToyBody>()

    var selectedId by mutableStateOf<Int?>(null)
        private set

    var holding by mutableStateOf(false)
        private set

    var handsSeen by mutableIntStateOf(0)
        private set

    var grips by mutableStateOf(emptyList<SpaceGrip>())
        private set

    val isFull: Boolean get() = bodies.size >= SpaceGridPolicy.MAX_ITEMS

    fun isParked(id: Int): Boolean = map.isParked(id)

    fun create(shape: ToyShape, tint: Int, at: FloatArray, nowMs: Long): Boolean {
        if (isFull) {
            play(ToySound.DROP, 0.5f, 0.7f)
            return false
        }
        bodies.add(map.add(shape, tint, at[0], at[1], at[2], nowMs))
        play(ToySound.POP, 0.85f, 1f)
        pulse(false)
        return true
    }

    fun hands(seen: List<SpaceGrip>, lens: SpaceLens) {
        handsSeen = seen.size
        grips = seen
        if (heldByTouch) return
        val pinches = seen.filter { it.pinching }
        val held = map.heldId?.let(map::item)
        if (held != null) {
            follow(held, seen, pinches, lens)
            return
        }
        if (!lens.ready) return
        for (grip in pinches) {
            val toy = nearest(grip.screenX, grip.screenY, lens) ?: continue
            if (take(toy)) {
                holdMeters = lens.distance(toy.x, toy.y, toy.z)
                reachAtGrab = grip.reach
                misses = 0
                return
            }
        }
    }

    fun tap(xPx: Float, yPx: Float, lens: SpaceLens): Boolean {
        if (holding) return true
        val toy = nearest(xPx, yPx, lens) ?: return false
        selectedId = if (toy.id == selectedId) null else toy.id
        play(ToySound.PICK, 0.7f, 1f)
        pulse(false)
        return true
    }

    fun grab(xPx: Float, yPx: Float, lens: SpaceLens): ToyBody? {
        if (holding) return null
        val toy = nearest(xPx, yPx, lens) ?: return null
        if (!take(toy)) return null
        heldByTouch = true
        return toy
    }

    fun carry(world: FloatArray) {
        if (heldByTouch) map.carry(world[0], world[1], world[2])
    }

    fun drop() {
        if (heldByTouch) letGo()
    }

    fun deleteSelected() {
        val id = selectedId ?: return
        map.remove(id)
        bodies.removeAll { it.id == id }
        selectedId = null
        if (map.heldId == null) {
            holding = false
            heldByTouch = false
        }
        play(ToySound.POOF, 0.8f, 1f)
        pulse(false)
    }

    fun clear() {
        if (bodies.isEmpty()) return
        map.clear()
        bodies.clear()
        selectedId = null
        holding = false
        heldByTouch = false
        play(ToySound.SWEEP, 0.9f, 1f)
        pulse(true)
    }

    fun frame(seconds: Float) {
        map.step(seconds)
    }

    fun dots(place: (ToyBody) -> FloatArray): List<MapDot> = bodies.map { toy ->
        val spot = place(toy)
        MapDot(spot[0], spot[1], toy.tint, toy.id == map.heldId)
    }

    private fun follow(held: ToyBody, seen: List<SpaceGrip>, pinches: List<SpaceGrip>, lens: SpaceLens) {
        if (seen.isEmpty()) {
            letGo()
            return
        }
        if (!lens.ready) return
        val shown = lens.project(held.x, held.y, held.z)
        val grip = if (shown == null) {
            pinches.firstOrNull()
        } else {
            pinches.minByOrNull { hypot(it.screenX - shown[0], it.screenY - shown[1]) }
        }
        if (grip == null) {
            misses++
            if (misses >= SpaceViewPolicy.RELEASE_MISSES) letGo()
            return
        }
        misses = 0
        val distance = SpaceViewPolicy.carryDistance(holdMeters, reachAtGrab, grip.reach)
        val world = lens.point(grip.screenX, grip.screenY, distance)
        map.carry(world[0], world[1], world[2])
    }

    private fun take(toy: ToyBody): Boolean {
        if (!map.hold(toy.id)) return false
        selectedId = toy.id
        holding = true
        play(ToySound.PICK, 0.8f, 1.25f)
        pulse(false)
        return true
    }

    private fun letGo() {
        map.park()
        holding = false
        heldByTouch = false
        selectedId = null
        misses = 0
        play(ToySound.DROP, 0.7f, 1f)
        pulse(true)
    }

    private fun nearest(xPx: Float, yPx: Float, lens: SpaceLens): ToyBody? = bodies
        .mapNotNull { toy ->
            val shown = lens.project(toy.x, toy.y, toy.z) ?: return@mapNotNull null
            val radius = ToyPhysicsPolicy.halfHeight(toy.shape, toy.scale) * shown[2] * SpaceViewPolicy.GRAB_RADIUS_FACTOR
            val distance = hypot(shown[0] - xPx, shown[1] - yPx)
            if (distance <= radius.coerceAtLeast(SpaceViewPolicy.MIN_GRAB_RADIUS_PX)) toy to distance else null
        }
        .minByOrNull { it.second }
        ?.first
}
