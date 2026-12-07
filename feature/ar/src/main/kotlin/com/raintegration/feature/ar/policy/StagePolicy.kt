package com.raintegration.feature.ar.policy

internal object StagePolicy {
    const val FOCAL_LENGTH_MM = 28f
    const val CAMERA_DISTANCE_METERS = 1f
    const val FLOOR_SCREEN_FRACTION = 0.68f
    private const val SENSOR_HALF_HEIGHT_MM = 12f
    const val HALF_HEIGHT_METERS = CAMERA_DISTANCE_METERS * SENSOR_HALF_HEIGHT_MM / FOCAL_LENGTH_MM
    const val CAMERA_HEIGHT_METERS = HALF_HEIGHT_METERS * (2f * FLOOR_SCREEN_FRACTION - 1f)
    const val TOP_METERS = CAMERA_HEIGHT_METERS + HALF_HEIGHT_METERS

    fun halfWidth(widthPx: Int, heightPx: Int): Float =
        if (heightPx <= 0) 0f else HALF_HEIGHT_METERS * widthPx / heightPx

    fun metersPerPixel(heightPx: Int): Float = if (heightPx <= 0) 0f else 2f * HALF_HEIGHT_METERS / heightPx

    fun worldX(xPx: Float, widthPx: Int, heightPx: Int): Float = (xPx - widthPx / 2f) * metersPerPixel(heightPx)

    fun worldY(yPx: Float, heightPx: Int): Float = CAMERA_HEIGHT_METERS + (heightPx / 2f - yPx) * metersPerPixel(heightPx)

    fun floorPx(heightPx: Int): Float = heightPx * FLOOR_SCREEN_FRACTION
}
