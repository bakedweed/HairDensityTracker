package com.hairdensity.tracker.domain.model

data class AnalysisResult(
    val densityPercentage: Double,
    val hairPixelCount: Int,
    val totalPixelCount: Int,
    val confidence: Confidence,
    val processingTimeMs: Long
)

enum class Confidence {
    HIGH,
    MEDIUM,
    LOW
}
