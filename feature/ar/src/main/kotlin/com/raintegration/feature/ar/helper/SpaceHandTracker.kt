package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.mapper.YuvBitmapMapper
import com.raintegration.feature.ar.model.HandPoint
import com.raintegration.feature.ar.policy.ImageTurnPolicy
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import com.google.ar.core.Coordinates2d
import com.google.ar.core.Frame
import java.io.Closeable
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicReference

internal class SpaceHandTracker(context: Context) : Closeable {
    private val tracker = HandLandmarkTracker(context)
    private val worker = Executors.newSingleThreadExecutor()
    private val busy = AtomicBoolean(false)
    private val closed = AtomicBoolean(false)
    private val latest = AtomicReference<List<List<HandPoint>>?>(null)
    private val probe = floatArrayOf(0.5f, 0.5f, 1f, 0.5f)
    private val probeOnView = FloatArray(4)
    private var lastAttemptMs = 0L

    fun submit(frame: Frame, nowMs: Long) {
        if (closed.get() || busy.get() || nowMs - lastAttemptMs < INTERVAL_MS) return
        frame.transformCoordinates2d(Coordinates2d.IMAGE_NORMALIZED, probe, Coordinates2d.VIEW, probeOnView)
        val turns = ImageTurnPolicy.quarterTurns(probeOnView[2] - probeOnView[0], probeOnView[3] - probeOnView[1])
        val image = runCatching { frame.acquireCameraImage() }.getOrNull() ?: return
        val yuv = try {
            YuvBitmapMapper.copy(image)
        } finally {
            image.close()
        }
        busy.set(true)
        lastAttemptMs = nowMs
        val queued = runCatching {
            worker.execute {
                try {
                    val upright = upright(YuvBitmapMapper.toBitmap(yuv), turns)
                    latest.set(
                        tracker.detect(upright, nowMs).map { hand -> hand.map { ImageTurnPolicy.original(it, turns) } },
                    )
                } catch (_: RuntimeException) {
                    latest.set(emptyList())
                } finally {
                    busy.set(false)
                }
            }
        }
        if (queued.isFailure) busy.set(false)
    }

    fun take(): List<List<HandPoint>>? = latest.getAndSet(null)

    fun onView(frame: Frame, hands: List<List<HandPoint>>): List<List<HandPoint>> = hands.map { hand ->
        val input = FloatArray(hand.size * 2)
        hand.forEachIndexed { index, point ->
            input[index * 2] = point.x
            input[index * 2 + 1] = point.y
        }
        val output = FloatArray(input.size)
        frame.transformCoordinates2d(Coordinates2d.IMAGE_NORMALIZED, input, Coordinates2d.VIEW, output)
        List(hand.size) { index -> HandPoint(output[index * 2], output[index * 2 + 1]) }
    }

    override fun close() {
        if (!closed.compareAndSet(false, true)) return
        worker.execute { tracker.close() }
        worker.shutdown()
    }

    private fun upright(source: Bitmap, quarterTurns: Int): Bitmap {
        if (quarterTurns == 0) return source
        val turn = Matrix()
        turn.setRotate(ImageTurnPolicy.degrees(quarterTurns))
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, turn, true)
    }

    private companion object {
        const val INTERVAL_MS = 50L
    }
}
