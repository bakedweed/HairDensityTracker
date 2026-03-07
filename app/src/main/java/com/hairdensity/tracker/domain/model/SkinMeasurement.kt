package com.hairdensity.tracker.domain.model

import java.time.Instant

data class SkinMeasurement(
    val id: Long = 0,
    val profileId: Long,
    val photoPath: String,
    val skinType: String? = null,
    val conditionScore: Double = 0.0,
    val confidence: Confidence = Confidence.LOW,
    val timestamp: Instant,
    val notes: String? = null
)
