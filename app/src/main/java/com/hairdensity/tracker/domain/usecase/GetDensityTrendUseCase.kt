package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.DensityTrend
import com.hairdensity.tracker.domain.model.TrendDataPoint
import com.hairdensity.tracker.domain.model.TrendDirection
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import java.time.Instant
import java.time.temporal.ChronoUnit
import javax.inject.Inject

class GetDensityTrendUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(profileId: Long, periodDays: Int = 30): DensityTrend {
        val since = Instant.now().minus(periodDays.toLong(), ChronoUnit.DAYS)
        val measurements = repository.getMeasurementsSince(profileId, since.toEpochMilli())

        if (measurements.isEmpty()) {
            return DensityTrend(
                direction = TrendDirection.STABLE,
                percentageChange = 0.0,
                periodDays = periodDays,
                dataPoints = emptyList()
            )
        }

        val dataPoints = measurements.map { m ->
            TrendDataPoint(
                timestamp = m.timestamp.toEpochMilli(),
                densityPercentage = m.densityPercentage
            )
        }

        val direction: TrendDirection
        val percentageChange: Double

        if (measurements.size >= 2) {
            val first = measurements.first().densityPercentage
            val last = measurements.last().densityPercentage
            percentageChange = last - first

            direction = when {
                percentageChange > 1.0 -> TrendDirection.IMPROVING
                percentageChange < -1.0 -> TrendDirection.DECLINING
                else -> TrendDirection.STABLE
            }
        } else {
            direction = TrendDirection.STABLE
            percentageChange = 0.0
        }

        return DensityTrend(
            direction = direction,
            percentageChange = Math.round(percentageChange * 10.0) / 10.0,
            periodDays = periodDays,
            dataPoints = dataPoints
        )
    }
}
