package com.hairdensity.tracker.analysis

object TextureAnalyzer {

    fun localVariance(
        grayPixels: IntArray,
        width: Int,
        height: Int,
        windowSize: Int = 7
    ): DoubleArray {
        val radius = windowSize / 2
        val result = DoubleArray(grayPixels.size)

        // Integral image for sum
        val integralSum = LongArray(grayPixels.size)
        // Integral image for sum of squares
        val integralSumSq = LongArray(grayPixels.size)

        for (y in 0 until height) {
            var rowSum = 0L
            var rowSumSq = 0L
            for (x in 0 until width) {
                val v = grayPixels[y * width + x].toLong()
                rowSum += v
                rowSumSq += v * v
                integralSum[y * width + x] = rowSum +
                    if (y > 0) integralSum[(y - 1) * width + x] else 0L
                integralSumSq[y * width + x] = rowSumSq +
                    if (y > 0) integralSumSq[(y - 1) * width + x] else 0L
            }
        }

        for (y in 0 until height) {
            for (x in 0 until width) {
                val y1 = (y - radius).coerceAtLeast(0)
                val y2 = (y + radius).coerceAtMost(height - 1)
                val x1 = (x - radius).coerceAtLeast(0)
                val x2 = (x + radius).coerceAtMost(width - 1)

                val area = (y2 - y1 + 1).toLong() * (x2 - x1 + 1).toLong()

                var sum = integralSum[y2 * width + x2]
                var sumSq = integralSumSq[y2 * width + x2]
                if (x1 > 0) {
                    sum -= integralSum[y2 * width + (x1 - 1)]
                    sumSq -= integralSumSq[y2 * width + (x1 - 1)]
                }
                if (y1 > 0) {
                    sum -= integralSum[(y1 - 1) * width + x2]
                    sumSq -= integralSumSq[(y1 - 1) * width + x2]
                }
                if (x1 > 0 && y1 > 0) {
                    sum += integralSum[(y1 - 1) * width + (x1 - 1)]
                    sumSq += integralSumSq[(y1 - 1) * width + (x1 - 1)]
                }

                val mean = sum.toDouble() / area
                val meanSq = sumSq.toDouble() / area
                result[y * width + x] = (meanSq - mean * mean).coerceAtLeast(0.0)
            }
        }

        return result
    }

    fun localDensity(
        binaryPixels: BooleanArray,
        width: Int,
        height: Int,
        windowSize: Int = 9
    ): DoubleArray {
        val radius = windowSize / 2
        val result = DoubleArray(binaryPixels.size)

        // Integral image for counting true pixels
        val integral = LongArray(binaryPixels.size)
        for (y in 0 until height) {
            var rowSum = 0L
            for (x in 0 until width) {
                rowSum += if (binaryPixels[y * width + x]) 1L else 0L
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

                val area = (y2 - y1 + 1).toLong() * (x2 - x1 + 1).toLong()

                var count = integral[y2 * width + x2]
                if (x1 > 0) count -= integral[y2 * width + (x1 - 1)]
                if (y1 > 0) count -= integral[(y1 - 1) * width + x2]
                if (x1 > 0 && y1 > 0) count += integral[(y1 - 1) * width + (x1 - 1)]

                result[y * width + x] = count.toDouble() / area
            }
        }

        return result
    }
}
