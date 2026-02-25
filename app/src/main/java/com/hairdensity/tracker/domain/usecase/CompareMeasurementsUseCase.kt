package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import javax.inject.Inject

data class ComparisonResult(
    val before: Measurement,
    val after: Measurement,
    val densityChange: Double,
    val daysBetween: Long
)

class CompareMeasurementsUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(id1: Long, id2: Long): ComparisonResult? {
        val m1 = repository.getMeasurementById(id1) ?: return null
        val m2 = repository.getMeasurementById(id2) ?: return null

        val (before, after) = if (m1.timestamp.isBefore(m2.timestamp)) {
            m1 to m2
        } else {
            m2 to m1
        }

        val daysBetween = java.time.Duration.between(before.timestamp, after.timestamp).toDays()
        val densityChange = after.densityPercentage - before.densityPercentage

        return ComparisonResult(
            before = before,
            after = after,
            densityChange = Math.round(densityChange * 10.0) / 10.0,
            daysBetween = daysBetween
        )
    }
}
