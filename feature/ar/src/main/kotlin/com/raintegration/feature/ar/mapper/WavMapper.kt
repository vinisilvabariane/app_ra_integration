package com.raintegration.feature.ar.mapper

import java.nio.ByteBuffer
import java.nio.ByteOrder

internal object WavMapper {
    const val HEADER_BYTES = 44
    private const val BYTES_PER_SAMPLE = 2
    private const val PCM_FORMAT: Short = 1
    private const val MONO: Short = 1
    private const val BITS_PER_SAMPLE: Short = 16
    private const val FORMAT_CHUNK_BYTES = 16
    private const val RIFF_OVERHEAD_BYTES = 36

    fun encode(samples: ShortArray, sampleRate: Int): ByteArray {
        val dataBytes = samples.size * BYTES_PER_SAMPLE
        val buffer = ByteBuffer.allocate(HEADER_BYTES + dataBytes).order(ByteOrder.LITTLE_ENDIAN)
        buffer.put("RIFF".toByteArray(Charsets.US_ASCII))
        buffer.putInt(RIFF_OVERHEAD_BYTES + dataBytes)
        buffer.put("WAVE".toByteArray(Charsets.US_ASCII))
        buffer.put("fmt ".toByteArray(Charsets.US_ASCII))
        buffer.putInt(FORMAT_CHUNK_BYTES)
        buffer.putShort(PCM_FORMAT)
        buffer.putShort(MONO)
        buffer.putInt(sampleRate)
        buffer.putInt(sampleRate * BYTES_PER_SAMPLE)
        buffer.putShort(BYTES_PER_SAMPLE.toShort())
        buffer.putShort(BITS_PER_SAMPLE)
        buffer.put("data".toByteArray(Charsets.US_ASCII))
        buffer.putInt(dataBytes)
        samples.forEach { buffer.putShort(it) }
        return buffer.array()
    }
}
