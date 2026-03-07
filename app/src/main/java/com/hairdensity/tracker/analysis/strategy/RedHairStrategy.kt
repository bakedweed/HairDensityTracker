package com.hairdensity.tracker.analysis.strategy

import android.graphics.Color
import com.hairdensity.tracker.analysis.MorphologyProcessor

class RedHairStrategy : AnalysisStrategy {

    override fun analyze(
        grayPixels: IntArray,
        rgbPixels: IntArray,
        width: Int,
        height: Int,
        maskPixels: BooleanArray
    ): BooleanArray {
        // Red hair has high red channel relative to green and blue
        // Extract red-dominant pixels
        val redDominance = DoubleArray(rgbPixels.size) { i ->
            val r = Color.red(rgbPixels[i]).toDouble()
            val g = Color.green(rgbPixels[i]).toDouble()
            val b = Color.blue(rgbPixels[i]).toDouble()
            val avg = (g + b) / 2.0
            if (avg > 0) r / avg else 0.0
        }

        // Also use adaptive threshold on grayscale for darker areas
        val thresholded = adaptiveThresholdOnArray(grayPixels, width, height, blockSize = 15, c = 0.0)

        // Red channel isolation: pixel is hair if red is dominant OR it's dark enough
        val redThreshold = 1.3
        val result = BooleanArray(rgbPixels.size) { i ->
            maskPixels[i] && (redDominance[i] > redThreshold || thresholded[i])
        }

        return MorphologyProcessor.open(result, width, height, kernelSize = 3)
    }

    private fun adaptiveThresholdOnArray(
        pixels: IntArray,
        width: Int,
        height: Int,
        blockSize: Int,
        c: Double
    ): BooleanArray {
        val radius = blockSize / 2
        val result = BooleanArray(pixels.size)

        val integral = LongArray(pixels.size)
        for (y in 0 until height) {
            var rowSum = 0L
            for (x in 0 until width) {
                rowSum += pixels[y * width + x]
                integral[y * width + x] = rowSum +
                    if (y > 0) integral[(y - 1) * width + x] else 0L
            }
        }

        for (y in 0 until height) {
            for (x in 0 until width) {
                val y1 = (y - radius).coerceAtLeast(0)
                val y2 = (y + radius).coerceAtMost(height - 1)
                val x1 = (x - radius).coerceAtLeast(0)
                val x2 = (x + radius).coerceAtMost(width - 1)

                val area = (y2 - y1 + 1) * (x2 - x1 + 1)
                var sum = integral[y2 * width + x2]
                if (x1 > 0) sum -= integral[y2 * width + (x1 - 1)]
                if (y1 > 0) sum -= integral[(y1 - 1) * width + x2]
                if (x1 > 0 && y1 > 0) sum += integral[(y1 - 1) * width + (x1 - 1)]

                val localMean = sum.toDouble() / area
                result[y * width + x] = pixels[y * width + x] < (localMean - c)
            }
        }

        return result
    }
}
