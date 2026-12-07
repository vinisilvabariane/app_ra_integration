package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.model.HandPoint
import android.content.Context
import android.graphics.Bitmap
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import java.io.Closeable

internal class HandLandmarkTracker(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private var landmarker: HandLandmarker? = null
    private var unavailable = false
    private var lastTimestampMs = 0L

    fun detect(upright: Bitmap, timestampMs: Long): List<List<HandPoint>> {
        val detector = landmarker ?: create() ?: return emptyList()
        val stamp = maxOf(timestampMs, lastTimestampMs + 1)
        lastTimestampMs = stamp
        return runCatching {
            detector.detectForVideo(BitmapImageBuilder(upright).build(), stamp)
                .landmarks()
                .map { hand -> hand.map { HandPoint(it.x(), it.y()) } }
        }.getOrDefault(emptyList())
    }

    override fun close() {
        landmarker?.close()
        landmarker = null
        unavailable = true
    }

    private fun create(): HandLandmarker? {
        if (unavailable) return null
        val created = runCatching { HandLandmarker.createFromOptions(appContext, options()) }.getOrNull()
        if (created == null) unavailable = true
        landmarker = created
        return created
    }

    private companion object {
        const val MODEL_ASSET = "hand/hand_landmarker.task"
        const val MAX_HANDS = 2
        const val MIN_CONFIDENCE = 0.5f

        fun options(): HandLandmarker.HandLandmarkerOptions = HandLandmarker.HandLandmarkerOptions.builder()
            .setBaseOptions(BaseOptions.builder().setModelAssetPath(MODEL_ASSET).build())
            .setRunningMode(RunningMode.VIDEO)
            .setNumHands(MAX_HANDS)
            .setMinHandDetectionConfidence(MIN_CONFIDENCE)
            .setMinHandPresenceConfidence(MIN_CONFIDENCE)
            .setMinTrackingConfidence(MIN_CONFIDENCE)
            .build()
    }
}
