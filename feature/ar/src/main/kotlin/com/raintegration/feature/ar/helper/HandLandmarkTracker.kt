package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.mapper.YuvBitmapMapper
import com.raintegration.feature.ar.state.HandPoint
import android.content.Context
import com.google.ar.core.Frame
import com.google.mediapipe.framework.image.BitmapImageBuilder
import com.google.mediapipe.tasks.core.BaseOptions
import com.google.mediapipe.tasks.vision.core.RunningMode
import com.google.mediapipe.tasks.vision.handlandmarker.HandLandmarker
import java.io.Closeable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class HandLandmarkTracker(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private val executor = Executors.newSingleThreadExecutor()
    private val busy = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)
    private val latest = AtomicReference<List<List<HandPoint>>?>(null)
    private var landmarker: HandLandmarker? = null
    private var lastAttemptMs = 0L

    init {
        executor.execute { landmarker = runCatching { HandLandmarker.createFromOptions(appContext, options()) }.getOrNull() }
    }

    fun submit(frame: Frame, nowMs: Long) {
        if (closed.get() || busy.get() || nowMs - lastAttemptMs < INTERVAL_MS) return
        val image = runCatching { frame.acquireCameraImage() }.getOrNull() ?: return
        val yuv = try {
            YuvBitmapMapper.copy(image)
        } finally {
            image.close()
        }
        busy.set(true)
        lastAttemptMs = nowMs
        executor.execute {
            try {
                val detector = landmarker ?: return@execute
                val bitmap = YuvBitmapMapper.toBitmap(yuv)
                val result = detector.detectForVideo(BitmapImageBuilder(bitmap).build(), nowMs)
                latest.set(result.landmarks().map { hand -> hand.map { HandPoint(it.x(), it.y()) } })
            } catch (_: RuntimeException) {
                latest.set(emptyList())
            } finally {
                busy.set(false)
            }
        }
    }

    fun take(): List<List<HandPoint>>? = latest.getAndSet(null)

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        executor.execute {
            landmarker?.close()
            landmarker = null
        }
        executor.shutdown()
    }

    private companion object {
        const val INTERVAL_MS = 50L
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
