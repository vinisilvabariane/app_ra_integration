package com.raintegration.feature.music.policy

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

internal object SpectrumPolicy {
    fun magnitudes(samples: FloatArray): FloatArray {
        val size = samples.size
        require(size >= 2 && (size and (size - 1)) == 0)
        val real = FloatArray(size) { index -> samples[index] * hann(index, size) }
        val imaginary = FloatArray(size)
        fft(real, imaginary)
        return FloatArray(size / 2) { index -> sqrt(real[index] * real[index] + imaginary[index] * imaginary[index]) }
    }

    private fun hann(index: Int, size: Int): Float = (0.5 - 0.5 * cos(2.0 * PI * index / (size - 1))).toFloat()

    private fun fft(real: FloatArray, imaginary: FloatArray) {
        val size = real.size
        var swap = 0
        for (index in 1 until size) {
            var bit = size shr 1
            while ((swap and bit) != 0) {
                swap = swap xor bit
                bit = bit shr 1
            }
            swap = swap xor bit
            if (index < swap) {
                real[index] = real[swap].also { real[swap] = real[index] }
                imaginary[index] = imaginary[swap].also { imaginary[swap] = imaginary[index] }
            }
        }
        var length = 2
        while (length <= size) {
            val angle = -2.0 * PI / length
            val stepReal = cos(angle)
            val stepImaginary = sin(angle)
            var start = 0
            while (start < size) {
                var turnReal = 1.0
                var turnImaginary = 0.0
                for (offset in 0 until length / 2) {
                    val even = start + offset
                    val odd = even + length / 2
                    val oddReal = real[odd] * turnReal - imaginary[odd] * turnImaginary
                    val oddImaginary = real[odd] * turnImaginary + imaginary[odd] * turnReal
                    real[odd] = (real[even] - oddReal).toFloat()
                    imaginary[odd] = (imaginary[even] - oddImaginary).toFloat()
                    real[even] = (real[even] + oddReal).toFloat()
                    imaginary[even] = (imaginary[even] + oddImaginary).toFloat()
                    val nextReal = turnReal * stepReal - turnImaginary * stepImaginary
                    turnImaginary = turnReal * stepImaginary + turnImaginary * stepReal
                    turnReal = nextReal
                }
                start += length
            }
            length = length shl 1
        }
    }
}
