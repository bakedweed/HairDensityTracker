package com.hairdensity.tracker.analysis.strategy

import com.hairdensity.tracker.analysis.MorphologyProcessor

class DarkHairStrategy(
    private val blockSize: Int = 11,
    private val cValue: Double = 2.0
) : AnalysisStrategy {

    override fun analyze(
        grayPixels: IntArray,
        rgbPixels: IntArray,
        width: Int,
        height: Int,
        maskPixels: BooleanArray
    ): BooleanArray {
        val binary = adaptiveThreshold(grayPixels, width, height, blockSize, cValue)
        return MorphologyProcessor.open(binary, width, height, kernelSize = 3)
    }

    private fun adaptiveThreshold(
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
