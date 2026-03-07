package com.hairdensity.tracker.data.repository

import android.graphics.Bitmap
import android.graphics.RectF
import com.hairdensity.tracker.analysis.HairDensityAnalyzer
import com.hairdensity.tracker.data.remote.ClaudeVisionApi
import com.hairdensity.tracker.data.remote.dto.ClaudeAnalysisRequest
import com.hairdensity.tracker.data.remote.dto.ContentBlock
import com.hairdensity.tracker.data.remote.dto.ImageSource
import com.hairdensity.tracker.data.remote.dto.Message
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.HairColor
import com.hairdensity.tracker.domain.repository.AnalysisRepository
import android.util.Base64
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AnalysisRepositoryImpl @Inject constructor(
    private val analyzer: HairDensityAnalyzer,
    private val claudeApi: ClaudeVisionApi
) : AnalysisRepository {

    override suspend fun analyzeLocally(bitmap: Bitmap, ovalRect: RectF, hairColor: HairColor): AnalysisResult {
        return analyzer.analyze(bitmap, ovalRect, hairColor)
    }

    override suspend fun analyzeWithCloud(bitmap: Bitmap, apiKey: String): String {
        val base64Image = bitmapToBase64(bitmap)

        val request = ClaudeAnalysisRequest(
            model = "claude-sonnet-4-20250514",
            maxTokens = 1024,
            messages = listOf(
                Message(
                    role = "user",
                    content = listOf(
                        ContentBlock.Image(
                            type = "image",
                            source = ImageSource(
                                type = "base64",
                                mediaType = "image/jpeg",
                                data = base64Image
                            )
                        ),
                        ContentBlock.Text(
                            type = "text",
                            text = "Analyze this scalp/crown photo for hair density assessment. " +
                                "Estimate the hair density percentage (0-100%). " +
                                "Describe: 1) Hair thickness 2) Distribution uniformity " +
                                "3) Any areas of thinning or concern 4) Overall assessment. " +
                                "Be concise and clinical."
                        )
                    )
                )
            )
        )

        val response = claudeApi.analyzeImage("application/json", apiKey, request)
        return response.content.firstOrNull()?.text ?: "Analysis unavailable"
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 85, stream)
        val bytes = stream.toByteArray()
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }
}
