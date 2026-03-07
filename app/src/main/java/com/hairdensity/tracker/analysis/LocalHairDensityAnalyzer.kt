package com.hairdensity.tracker.analysis

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.RectF
import com.hairdensity.tracker.analysis.strategy.AnalysisStrategy
import com.hairdensity.tracker.analysis.strategy.BlondeGrayStrategy
import com.hairdensity.tracker.analysis.strategy.DarkHairStrategy
import com.hairdensity.tracker.analysis.strategy.LightBrownStrategy
import com.hairdensity.tracker.analysis.strategy.RedHairStrategy
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.HairColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

@Singleton
class LocalHairDensityAnalyzer @Inject constructor() : HairDensityAnalyzer {

    private val strategies: Map<HairColor, AnalysisStrategy> = mapOf(
        HairColor.BLACK to DarkHairStrategy(blockSize = 11, cValue = 2.0),
        HairColor.DARK_BROWN to DarkHairStrategy(blockSize = 11, cValue = 1.5),
        HairColor.LIGHT_BROWN to LightBrownStrategy(blockSize = 15, cValue = 0.5),
        HairColor.RED to RedHairStrategy(),
        HairColor.BLONDE to BlondeGrayStrategy(),
        HairColor.GRAY_WHITE to BlondeGrayStrategy()
    )

    override suspend fun analyze(
        bitmap: Bitmap,
        ovalRect: RectF,
        hairColor: HairColor
    ): AnalysisResult = withContext(Dispatchers.Default) {
        val startTime = System.currentTimeMillis()
        val targetSize = AnalysisConfig.TARGET_SIZE

        // Step 1: Crop and get mask
        val (cropped, mask) = ImagePreprocessor.cropAndMask(bitmap, ovalRect, targetSize)

        // Step 2: Extract pixel arrays
        val rgbPixels = IntArray(targetSize * targetSize)
        cropped.getPixels(rgbPixels, 0, targetSize, 0, 0, targetSize, targetSize)

        val grayPixels = toGrayscale(rgbPixels)

        // Step 3: Gaussian blur for grayscale
        val blurred = gaussianBlur(grayPixels, targetSize, targetSize, AnalysisConfig.BLUR_KERNEL_SIZE)

        // Step 4: Get mask pixels and compute quality metrics
        val maskPixels = getMaskPixels(mask)
        val sharpness = computeSharpness(grayPixels, targetSize, targetSize, maskPixels)
        val contrast = computeContrast(grayPixels, maskPixels)

        // Step 5: Use strategy pattern based on hair color
        val strategy = strategies[hairColor] ?: strategies[HairColor.BLACK]!!
        val binary = strategy.analyze(blurred, rgbPixels, targetSize, targetSize, maskPixels)

        // Step 6: Count hair pixels within oval mask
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

    private fun toGrayscale(rgbPixels: IntArray): IntArray {
        val gray = IntArray(rgbPixels.size)
        for (i in rgbPixels.indices) {
            val r = Color.red(rgbPixels[i])
            val g = Color.green(rgbPixels[i])
            val b = Color.blue(rgbPixels[i])
            gray[i] = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
        }
        return gray
    }

    private fun gaussianBlur(pixels: IntArray, width: Int, height: Int, kernelSize: Int): IntArray {
        val radius = kernelSize / 2
        val temp = IntArray(pixels.size)
        val result = IntArray(pixels.size)

        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0; var count = 0
                for (k in -radius..radius) {
                    val nx = x + k
                    if (nx in 0 until width) { sum += pixels[y * width + nx]; count++ }
                }
                temp[y * width + x] = sum / count
            }
        }
        for (y in 0 until height) {
            for (x in 0 until width) {
                var sum = 0; var count = 0
                for (k in -radius..radius) {
                    val ny = y + k
                    if (ny in 0 until height) { sum += temp[ny * width + x]; count++ }
                }
                result[y * width + x] = sum / count
            }
        }

        return result
    }

    private fun getMaskPixels(mask: Bitmap): BooleanArray {
        val width = mask.width; val height = mask.height
        val pixels = IntArray(width * height)
        mask.getPixels(pixels, 0, width, 0, 0, width, height)
        return BooleanArray(pixels.size) { Color.red(pixels[it]) > 128 }
    }

    private fun computeSharpness(gray: IntArray, width: Int, height: Int, mask: BooleanArray): Double {
        var sum = 0.0; var sumSq = 0.0; var count = 0
        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val idx = y * width + x
                if (!mask[idx]) continue
                val laplacian = -4 * gray[idx] +
                    gray[(y - 1) * width + x] + gray[(y + 1) * width + x] +
                    gray[y * width + (x - 1)] + gray[y * width + (x + 1)]
                sum += laplacian; sumSq += laplacian.toDouble() * laplacian.toDouble(); count++
            }
        }
        if (count == 0) return 0.0
        val mean = sum / count
        return (sumSq / count) - (mean * mean)
    }

    private fun computeContrast(gray: IntArray, mask: BooleanArray): Double {
        var sum = 0.0; var sumSq = 0.0; var count = 0
        for (i in gray.indices) {
            if (mask[i]) {
                sum += gray[i]; sumSq += gray[i].toDouble() * gray[i].toDouble(); count++
            }
        }
        if (count == 0) return 0.0
        val mean = sum / count
        return sqrt(abs((sumSq / count) - (mean * mean)))
    }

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
