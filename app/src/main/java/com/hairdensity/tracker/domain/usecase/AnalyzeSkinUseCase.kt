package com.hairdensity.tracker.domain.usecase

import android.graphics.BitmapFactory
import com.hairdensity.tracker.analysis.SkinAnalyzer
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.SkinMeasurement
import com.hairdensity.tracker.domain.repository.SkinRepository
import java.time.Instant
import javax.inject.Inject

class AnalyzeSkinUseCase @Inject constructor(
    private val skinAnalyzer: SkinAnalyzer,
    private val skinRepository: SkinRepository
) {
    suspend operator fun invoke(profileId: Long, photoPath: String): SkinMeasurement {
        val bitmap = BitmapFactory.decodeFile(photoPath)
            ?: throw Exception("Failed to load skin photo")

        val result = skinAnalyzer.analyze(bitmap)
        bitmap.recycle()

        val confidence = when (result.confidence) {
            "HIGH" -> Confidence.HIGH
            "MEDIUM" -> Confidence.MEDIUM
            else -> Confidence.LOW
        }

        val measurement = SkinMeasurement(
            profileId = profileId,
            photoPath = photoPath,
            conditionScore = result.conditionScore,
            confidence = confidence,
            timestamp = Instant.now()
        )

        val id = skinRepository.save(measurement)
        return measurement.copy(id = id)
    }
}
