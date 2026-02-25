package com.hairdensity.tracker.domain.model

data class DensityTrend(
    val direction: TrendDirection,
    val percentageChange: Double,
    val periodDays: Int,
    val dataPoints: List<TrendDataPoint>
)

data class TrendDataPoint(
    val timestamp: Long,
    val densityPercentage: Double
)

enum class TrendDirection {
    IMPROVING,
    DECLINING,
    STABLE
}
