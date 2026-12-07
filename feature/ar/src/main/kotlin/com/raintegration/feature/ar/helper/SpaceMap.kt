package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.ToyBody
import com.raintegration.feature.ar.policy.SpaceGridPolicy
import com.raintegration.feature.ar.state.ToyShape

internal class SpaceMap {
    private val items = LinkedHashMap<Int, ToyBody>()
    private val occupied = HashMap<Long, Int>()
    private val homes = HashMap<Int, Long>()
    private val targets = HashMap<Int, FloatArray>()
    private var nextId = 1

    var heldId: Int? = null
        private set

    val bodies: Collection<ToyBody> get() = items.values

    val size: Int get() = items.size

    fun item(id: Int): ToyBody? = items[id]

    fun isParked(id: Int): Boolean = homes.containsKey(id)

    fun add(shape: ToyShape, tint: Int, x: Float, y: Float, z: Float, nowMs: Long): ToyBody {
        val toy = ToyBody(nextId++, shape, tint, 1f, nowMs)
        toy.x = x
        toy.y = y
        toy.z = z
        items[toy.id] = toy
        settle(toy, x, y, z)
        return toy
    }

    fun hold(id: Int): Boolean {
        if (heldId != null || !items.containsKey(id)) return false
        homes.remove(id)?.let(occupied::remove)
        heldId = id
        return true
    }

    fun carry(x: Float, y: Float, z: Float) {
        val id = heldId ?: return
        targets[id] = floatArrayOf(x, y, z)
    }

    fun park(): ToyBody? {
        val toy = heldId?.let(items::get)
        heldId = null
        toy ?: return null
        val wanted = targets[toy.id] ?: floatArrayOf(toy.x, toy.y, toy.z)
        settle(toy, wanted[0], wanted[1], wanted[2])
        return toy
    }

    fun remove(id: Int) {
        items.remove(id) ?: return
        homes.remove(id)?.let(occupied::remove)
        targets.remove(id)
        if (heldId == id) heldId = null
    }

    fun clear() {
        items.clear()
        occupied.clear()
        homes.clear()
        targets.clear()
        heldId = null
    }

    fun step(seconds: Float) {
        items.values.forEach { toy ->
            val target = targets[toy.id] ?: return@forEach
            val gain = if (toy.id == heldId) SpaceGridPolicy.FOLLOW_GAIN else SpaceGridPolicy.SETTLE_GAIN
            toy.x = SpaceGridPolicy.follow(toy.x, target[0], seconds, gain)
            toy.y = SpaceGridPolicy.follow(toy.y, target[1], seconds, gain)
            toy.z = SpaceGridPolicy.follow(toy.z, target[2], seconds, gain)
        }
    }

    private fun settle(toy: ToyBody, x: Float, y: Float, z: Float) {
        val cellX = SpaceGridPolicy.cell(x)
        val cellY = SpaceGridPolicy.cell(y)
        val cellZ = SpaceGridPolicy.cell(z)
        val own = SpaceGridPolicy.key(cellX, cellY, cellZ)
        if (!occupied.containsKey(own)) {
            occupied[own] = toy.id
            homes[toy.id] = own
            targets[toy.id] = floatArrayOf(x, y, z)
            return
        }
        val free = SpaceGridPolicy.searchOrder.firstOrNull {
            !occupied.containsKey(SpaceGridPolicy.key(cellX + it[0], cellY + it[1], cellZ + it[2]))
        }
        if (free == null) {
            targets[toy.id] = floatArrayOf(x, y, z)
            return
        }
        val key = SpaceGridPolicy.key(cellX + free[0], cellY + free[1], cellZ + free[2])
        occupied[key] = toy.id
        homes[toy.id] = key
        targets[toy.id] = floatArrayOf(
            SpaceGridPolicy.center(cellX + free[0]),
            SpaceGridPolicy.center(cellY + free[1]),
            SpaceGridPolicy.center(cellZ + free[2]),
        )
    }
}
