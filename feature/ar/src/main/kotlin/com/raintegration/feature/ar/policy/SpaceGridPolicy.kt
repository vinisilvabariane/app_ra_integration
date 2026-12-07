package com.raintegration.feature.ar.policy

import kotlin.math.floor

internal object SpaceGridPolicy {
    const val CELL_METERS = 0.12f
    const val MAX_ITEMS = 24
    const val SPAWN_DISTANCE_METERS = 0.5f
    const val FOLLOW_GAIN = 14f
    const val SETTLE_GAIN = 9f
    private const val SEARCH_RADIUS = 3
    private const val AXIS_BITS = 20
    private const val AXIS_OFFSET = 1 shl (AXIS_BITS - 1)
    private const val AXIS_MASK = (1L shl AXIS_BITS) - 1L

    val searchOrder: List<IntArray> = buildList {
        for (x in -SEARCH_RADIUS..SEARCH_RADIUS) {
            for (y in -SEARCH_RADIUS..SEARCH_RADIUS) {
                for (z in -SEARCH_RADIUS..SEARCH_RADIUS) add(intArrayOf(x, y, z))
            }
        }
    }.sortedBy { it[0] * it[0] + it[1] * it[1] + it[2] * it[2] }

    fun cell(meters: Float): Int = floor(meters / CELL_METERS).toInt()

    fun center(cell: Int): Float = (cell + 0.5f) * CELL_METERS

    fun key(x: Int, y: Int, z: Int): Long =
        (axis(x) shl (AXIS_BITS * 2)) or (axis(y) shl AXIS_BITS) or axis(z)

    fun follow(current: Float, target: Float, seconds: Float, gain: Float): Float =
        current + (target - current) * (seconds * gain).coerceIn(0f, 1f)

    private fun axis(cell: Int): Long = (cell + AXIS_OFFSET).toLong() and AXIS_MASK
}
