package com.hairdensity.tracker.analysis

import kotlin.math.sqrt

object EdgeDetector {

    fun sobelMagnitude(grayPixels: IntArray, width: Int, height: Int): DoubleArray {
        val result = DoubleArray(grayPixels.size)

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                // Sobel horizontal kernel
                val gx = -1.0 * grayPixels[(y - 1) * width + (x - 1)] +
                    1.0 * grayPixels[(y - 1) * width + (x + 1)] +
                    -2.0 * grayPixels[y * width + (x - 1)] +
                    2.0 * grayPixels[y * width + (x + 1)] +
                    -1.0 * grayPixels[(y + 1) * width + (x - 1)] +
                    1.0 * grayPixels[(y + 1) * width + (x + 1)]

                // Sobel vertical kernel
                val gy = -1.0 * grayPixels[(y - 1) * width + (x - 1)] +
                    -2.0 * grayPixels[(y - 1) * width + x] +
                    -1.0 * grayPixels[(y - 1) * width + (x + 1)] +
                    1.0 * grayPixels[(y + 1) * width + (x - 1)] +
                    2.0 * grayPixels[(y + 1) * width + x] +
                    1.0 * grayPixels[(y + 1) * width + (x + 1)]

                result[y * width + x] = sqrt(gx * gx + gy * gy)
            }
        }

        return result
    }
}
