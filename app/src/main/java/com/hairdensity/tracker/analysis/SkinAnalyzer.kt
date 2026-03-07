package com.hairdensity.tracker.analysis

import android.graphics.Bitmap
import android.graphics.Color
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.abs
import kotlin.math.sqrt

data class SkinAnalysisResult(
    val conditionScore: Double,
    val evenness: Double,
    val confidence: String
)

@Singleton
class SkinAnalyzer @Inject constructor() {

    suspend fun analyze(bitmap: Bitmap): SkinAnalysisResult = withContext(Dispatchers.Default) {
        val targetSize = 320
        val scaled = Bitmap.createScaledBitmap(bitmap, targetSize, targetSize, true)

        val pixels = IntArray(targetSize * targetSize)
        scaled.getPixels(pixels, 0, targetSize, 0, 0, targetSize, targetSize)

        // Analyze skin evenness via color variance
        var sumR = 0.0; var sumG = 0.0; var sumB = 0.0
        var sumRSq = 0.0; var sumGSq = 0.0; var sumBSq = 0.0
        var count = 0

        for (pixel in pixels) {
            val r = Color.red(pixel).toDouble()
            val g = Color.green(pixel).toDouble()
            val b = Color.blue(pixel).toDouble()
            sumR += r; sumG += g; sumB += b
            sumRSq += r * r; sumGSq += g * g; sumBSq += b * b
            count++
        }

        val meanR = sumR / count; val meanG = sumG / count; val meanB = sumB / count
        val varR = (sumRSq / count) - (meanR * meanR)
        val varG = (sumGSq / count) - (meanG * meanG)
        val varB = (sumBSq / count) - (meanB * meanB)

        val totalVariance = sqrt(abs(varR) + abs(varG) + abs(varB))

        // Lower variance = more even skin
        val evenness = (100.0 - totalVariance.coerceAtMost(100.0)).coerceIn(0.0, 100.0)

        // Simple condition score based on evenness
        val conditionScore = evenness

        val confidence = when {
            count > 50000 -> "HIGH"
            count > 20000 -> "MEDIUM"
            else -> "LOW"
        }

        if (scaled != bitmap) scaled.recycle()

        SkinAnalysisResult(
            conditionScore = Math.round(conditionScore * 10.0) / 10.0,
            evenness = Math.round(evenness * 10.0) / 10.0,
            confidence = confidence
        )
    }
}
