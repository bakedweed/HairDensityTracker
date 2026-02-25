package com.hairdensity.tracker.domain.model

import java.time.Instant

data class Measurement(
    val id: Long = 0,
    val photoPath: String,
    val densityPercentage: Double,
    val hairPixels: Int,
    val totalPixels: Int,
    val confidence: Confidence,
    val timestamp: Instant,
    val notes: String? = null,
    val isCloudAnalyzed: Boolean = false,
    val cloudAnalysisText: String? = null
)
