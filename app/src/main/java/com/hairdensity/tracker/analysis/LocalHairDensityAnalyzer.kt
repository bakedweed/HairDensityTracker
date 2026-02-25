package com.hairdensity.tracker.analysis

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.HairColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pure Android (no OpenCV dependency) implementation of hair density analysis.
 *
 * Uses adaptive thresholding on grayscale images to separate dark hair pixels
 * from lighter scalp pixels, then calculates the ratio as density percentage.
 *
 * Pipeline:
 * 1. Crop to oval ROI & resize to standard size
 * 2. Convert to grayscale
 * 3. Apply Gaussian blur for noise reduction
 * 4. Adaptive thresholding (hair = dark pixels → detected)
 * 5. Apply oval mask
 * 6. Count hair pixels / total oval pixels = density %
 * 7. Estimate confidence from image sharpness & contrast
 */
@Singleton
class LocalHairDensityAnalyzer @Inject constructor() : HairDensityAnalyzer {

    override suspend fun analyze(
        bitmap: Bitmap,
        ovalRect: RectF,
        hairColor: HairColor
    ): AnalysisResult = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()

        val targetSize = AnalysisConfig.TARGET_SIZE

        // Step 1: Crop and get mask
        val (cropped, mask) = ImagePreprocessor.cropAndMask(bitmap, ovalRect, targetSize)

        // Step 2: Convert to grayscale array
        val grayPixels = toGrayscale(cropped)

        // Step 3: Gaussian blur
        val blurred = gaussianBlur(grayPixels, targetSize, targetSize, AnalysisConfig.BLUR_KERNEL_SIZE)

        // Step 4: Compute image quality metrics before thresholding
        val maskPixels = getMaskPixels(mask)
        val sharpness = computeSharpness(grayPixels, targetSize, targetSize, maskPixels)
        val contrast = computeContrast(grayPixels, maskPixels)

        // Step 5: Adaptive threshold
        val cValue = when (hairColor) {
            HairColor.DARK -> AnalysisConfig.C_VALUE_DARK
            HairColor.MEDIUM -> AnalysisConfig.C_VALUE_MEDIUM
            HairColor.LIGHT -> AnalysisConfig.C_VALUE_LIGHT
        }
        val binary = adaptiveThreshold(blurred, targetSize, targetSize, AnalysisConfig.BLOCK_SIZE, cValue)

        // Step 6: Apply oval mask and count pixels
        var hairPixels = 0
        var totalPixelsInOval = 0
        for (i in binary.indices) {
            if (maskPixels[i]) {
                totalPixelsInOval++
                if (binary[i]) {
                    hairPixels++
                }
            }
        }

        // Step 7: Calculate density
        val density = if (totalPixelsInOval > 0) {
            (hairPixels.toDouble() / totalPixelsInOval.toDouble()) * 100.0
        } else {
            0.0
        }.coerceIn(AnalysisConfig.MIN_DENSITY, AnalysisConfig.MAX_DENSITY)

        // Step 8: Estimate confidence
        val confidence = estimateConfidence(sharpness, contrast)

        // Cleanup
        cropped.recycle()
        mask.recycle()

        val processingTime = System.currentTimeMillis() - startTime

        AnalysisResult(
            densityPercentage = Math.round(density * 10.0) / 10.0,
            hairPixelCount = hairPixels,
            totalPixelCount = totalPixelsInOval,
            confidence = confidence,
            processingTimeMs = processingTime
        )
    }

    /**
     * Convert bitmap to grayscale intensity array (0-255).
     */
    private fun toGrayscale(bitmap: Bitmap): IntArray {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val gray = IntArray(pixels.size)
        for (i in pixels.indices) {
            val r = Color.red(pixels[i])
            val g = Color.green(pixels[i])
            val b = Color.blue(pixels[i])
            // Standard luminance weights
            gray[i] = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        }
        return gray
    }

    /**
     * Simple box-blur approximation of Gaussian blur.
     */
    private fun gaussianBlur(pixels: IntArray, width: Int, height: Int, kernelSize: Int): IntArray {
        val radius = kernelSize / 2
        val result = IntArray(pixels.size)

        // Horizontal pass
        val temp = IntArray(pixels.size)
        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0
                var count = 0
                for (k in -radius..radius) {
                    val nx = x + k
                    if (nx in 0 until width) {
                        sum += pixels[y * width + nx]
                        count++
                    }
                }
                temp[y * width + x] = sum / count
            }
        }

        // Vertical pass
        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0
                var count = 0
                for (k in -radius..radius) {
                    val ny = y + k
                    if (ny in 0 until height) {
                        sum += temp[ny * width + x]
                        count++
                    }
                }
                result[y * width + x] = sum / count
            }
        }

        return result
    }

    /**
     * Adaptive thresholding using local mean.
     * Dark pixels (hair) below (local_mean - C) are marked as true (hair detected).
     */
    private fun adaptiveThreshold(
        pixels: IntArray,
        width: Int,
        height: Int,
        blockSize: Int,
        c: Double
    ): BooleanArray {
        val radius = blockSize / 2
        val result = BooleanArray(pixels.size)

        // Compute integral image for fast local mean calculation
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
                // BINARY_INV logic: pixel is HAIR if it's DARKER than local mean - C
                result[y * width + x] = pixels[y * width + x] < (localMean - c)
            }
        }

        return result
    }

    /**
     * Get boolean mask from the mask bitmap (true = inside oval).
     */
    private fun getMaskPixels(mask: Bitmap): BooleanArray {
        val width = mask.width
        val height = mask.height
        val pixels = IntArray(width * height)
        mask.getPixels(pixels, 0, width, 0, 0, width, height)

        return BooleanArray(pixels.size) { i ->
            Color.red(pixels[i]) > 128
        }
    }

    /**
     * Compute image sharpness using Laplacian variance approximation.
     * Higher values = sharper image.
     */
    private fun computeSharpness(
        gray: IntArray,
        width: Int,
        height: Int,
        mask: BooleanArray
    ): Double {
        var sum = 0.0
        var sumSq = 0.0
        var count = 0

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val idx = y * width + x
                if (!mask[idx]) continue

                // Laplacian kernel: [0,1,0; 1,-4,1; 0,1,0]
                val laplacian = -4 * gray[idx] +
                    gray[(y - 1) * width + x] +
                    gray[(y + 1) * width + x] +
                    gray[y * width + (x - 1)] +
                    gray[y * width + (x + 1)]

                sum += laplacian
                sumSq += laplacian.toDouble() * laplacian.toDouble()
                count++
            }
        }

        if (count == 0) return 0.0
        val mean = sum / count
        return (sumSq / count) - (mean * mean) // Variance
    }

    /**
     * Compute contrast as standard deviation of pixel intensities in the oval.
     */
    private fun computeContrast(gray: IntArray, mask: BooleanArray): Double {
        var sum = 0.0
        var sumSq = 0.0
        var count = 0

        for (i in gray.indices) {
            if (mask[i]) {
                sum += gray[i]
                sumSq += gray[i].toDouble() * gray[i].toDouble()
                count++
            }
        }

        if (count == 0) return 0.0
        val mean = sum / count
        val variance = (sumSq / count) - (mean * mean)
        return sqrt(abs(variance))
    }

    /**
     * Estimate analysis confidence based on image quality metrics.
     */
    private fun estimateConfidence(sharpness: Double, contrast: Double): Confidence {
        return when {
            sharpness >= AnalysisConfig.SHARPNESS_HIGH_THRESHOLD &&
                contrast >= AnalysisConfig.CONTRAST_HIGH_THRESHOLD -> Confidence.HIGH
            sharpness >= AnalysisConfig.SHARPNESS_MEDIUM_THRESHOLD &&
                contrast >= AnalysisConfig.CONTRAST_MEDIUM_THRESHOLD -> Confidence.MEDIUM
            else -> Confidence.LOW
        }
    }
}
