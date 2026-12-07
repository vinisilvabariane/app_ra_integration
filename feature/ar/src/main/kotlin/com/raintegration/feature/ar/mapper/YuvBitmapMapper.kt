package com.raintegration.feature.ar.mapper

import com.raintegration.feature.ar.model.YuvFrame
import android.graphics.Bitmap
import android.media.Image
import java.nio.ByteBuffer

internal object YuvBitmapMapper {
    private const val TARGET_SHORT_SIDE = 360
    private const val CHROMA_OFFSET = 128
    private const val BYTE_MASK = 0xFF
    private const val OPAQUE = 0xFF shl 24

    fun copy(image: Image): YuvFrame {
        val planes = image.planes
        return YuvFrame(
            width = image.width,
            height = image.height,
            y = bytes(planes[0].buffer),
            u = bytes(planes[1].buffer),
            v = bytes(planes[2].buffer),
            yRowStride = planes[0].rowStride,
            uvRowStride = planes[1].rowStride,
            uvPixelStride = planes[1].pixelStride,
        )
    }

    fun toBitmap(frame: YuvFrame): Bitmap {
        val step = (minOf(frame.width, frame.height) / TARGET_SHORT_SIDE).coerceAtLeast(1)
        val width = frame.width / step
        val height = frame.height / step
        val pixels = IntArray(width * height)
        for (row in 0 until height) {
            val sourceY = row * step
            for (column in 0 until width) {
                val sourceX = column * step
                val luma = sample(frame.y, sourceY * frame.yRowStride + sourceX, 0)
                val chroma = (sourceY / 2) * frame.uvRowStride + (sourceX / 2) * frame.uvPixelStride
                val u = sample(frame.u, chroma, CHROMA_OFFSET) - CHROMA_OFFSET
                val v = sample(frame.v, chroma, CHROMA_OFFSET) - CHROMA_OFFSET
                val red = channel(luma + 1.402f * v)
                val green = channel(luma - 0.344f * u - 0.714f * v)
                val blue = channel(luma + 1.772f * u)
                pixels[row * width + column] = OPAQUE or (red shl 16) or (green shl 8) or blue
            }
        }
        return Bitmap.createBitmap(pixels, width, height, Bitmap.Config.ARGB_8888)
    }

    private fun bytes(buffer: ByteBuffer): ByteArray {
        val copy = ByteArray(buffer.remaining())
        buffer.get(copy)
        return copy
    }

    private fun sample(plane: ByteArray, index: Int, fallback: Int): Int =
        if (index in plane.indices) plane[index].toInt() and BYTE_MASK else fallback

    private fun channel(value: Float): Int = value.toInt().coerceIn(0, BYTE_MASK)
}
