package com.raintegration.feature.ar.helper

import com.raintegration.feature.ar.error.SandboxErrors
import com.raintegration.feature.ar.model.TrackedHand
import com.raintegration.feature.ar.policy.CameraFitPolicy
import com.raintegration.feature.ar.policy.HandGesturePolicy
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Matrix
import android.os.SystemClock
import android.util.Size
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.AspectRatioStrategy
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleOwner
import java.io.Closeable
import java.util.concurrent.Executors

internal class HandCameraFeed(context: Context) : Closeable {
    private val appContext = context.applicationContext
    private val main = ContextCompat.getMainExecutor(appContext)
    private val worker = Executors.newSingleThreadExecutor()
    private val tracker = HandLandmarkTracker(appContext)
    private val turn = Matrix()
    private var provider: ProcessCameraProvider? = null
    private var previous: List<TrackedHand> = emptyList()
    @Volatile
    private var generation = 0

    @Volatile
    private var viewWidth = 0

    @Volatile
    private var viewHeight = 0

    @Volatile
    private var mirrored = false

    @Volatile
    private var closed = false

    fun resize(widthPx: Int, heightPx: Int) {
        viewWidth = widthPx
        viewHeight = heightPx
    }

    fun start(
        owner: LifecycleOwner,
        preview: PreviewView,
        front: Boolean,
        onHands: (List<TrackedHand>) -> Unit,
        onFailed: (String) -> Unit,
    ) {
        val run = ++generation
        val future = ProcessCameraProvider.getInstance(appContext)
        future.addListener({
            if (closed || run != generation) return@addListener
            runCatching {
                val cameras = future.get()
                provider = cameras
                val wanted = if (front) CameraSelector.DEFAULT_FRONT_CAMERA else CameraSelector.DEFAULT_BACK_CAMERA
                val other = if (front) CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                val selector = if (cameras.hasCamera(wanted)) wanted else other
                mirrored = selector == CameraSelector.DEFAULT_FRONT_CAMERA
                val view = Preview.Builder().setResolutionSelector(previewResolution()).build()
                view.surfaceProvider = preview.surfaceProvider
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(analysisResolution())
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                analysis.setAnalyzer(worker) { image -> analyze(image, run, onHands) }
                cameras.unbindAll()
                cameras.bindToLifecycle(owner, selector, view, analysis)
            }.onFailure { onFailed(SandboxErrors.CAMERA_FAILED) }
        }, main)
    }

    fun stop() {
        generation++
        previous = emptyList()
        provider?.unbindAll()
    }

    override fun close() {
        if (closed) return
        closed = true
        stop()
        worker.execute { tracker.close() }
        worker.shutdown()
    }

    private fun analyze(image: ImageProxy, run: Int, onHands: (List<TrackedHand>) -> Unit) {
        try {
            val width = viewWidth
            val height = viewHeight
            if (closed || run != generation || width <= 0 || height <= 0) return
            val upright = upright(image)
            val flipped = mirrored
            val before = previous
            val hands = tracker.detect(upright, SystemClock.uptimeMillis()).mapIndexed { index, landmarks ->
                val onView = landmarks.map {
                    CameraFitPolicy.viewPoint(it.x, it.y, upright.width, upright.height, width, height, flipped)
                }
                val points = HandGesturePolicy.smooth(before.getOrNull(index)?.points, onView)
                TrackedHand(points, HandGesturePolicy.pinching(points, before.getOrNull(index)?.pinching == true))
            }
            previous = hands
            main.execute { if (!closed && run == generation) onHands(hands) }
        } catch (_: RuntimeException) {
            previous = emptyList()
        } finally {
            image.close()
        }
    }

    private fun upright(image: ImageProxy): Bitmap {
        val source = image.toBitmap()
        val degrees = image.imageInfo.rotationDegrees
        if (degrees == 0) return source
        turn.setRotate(degrees.toFloat())
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, turn, true)
    }

    private companion object {
        val ANALYSIS_SIZE = Size(640, 480)

        fun previewResolution(): ResolutionSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .build()

        fun analysisResolution(): ResolutionSelector = ResolutionSelector.Builder()
            .setAspectRatioStrategy(AspectRatioStrategy.RATIO_4_3_FALLBACK_AUTO_STRATEGY)
            .setResolutionStrategy(ResolutionStrategy(ANALYSIS_SIZE, ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER))
            .build()
    }
}
