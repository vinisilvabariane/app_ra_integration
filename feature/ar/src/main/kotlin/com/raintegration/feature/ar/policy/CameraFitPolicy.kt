package com.raintegration.feature.ar.policy

import com.raintegration.feature.ar.model.HandPoint

internal object CameraFitPolicy {

    fun viewPoint(
        normalizedX: Float,
        normalizedY: Float,
        imageWidth: Int,
        imageHeight: Int,
        viewWidth: Int,
        viewHeight: Int,
        mirrored: Boolean,
    ): HandPoint {
        val fill = maxOf(viewWidth / imageWidth.toFloat(), viewHeight / imageHeight.toFloat())
        val across = if (mirrored) 1f - normalizedX else normalizedX
        return HandPoint(
            x = viewWidth / 2f + (across - 0.5f) * imageWidth * fill,
            y = viewHeight / 2f + (normalizedY - 0.5f) * imageHeight * fill,
        )
    }
}
