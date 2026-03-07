package com.hairdensity.tracker.domain.model

data class GrowthLossResult(
    val growthScore: Double,
    val lossScore: Double,
    val direction: GrowthDirection,
    val growthIndicators: GrowthIndicators,
    val lossIndicators: LossIndicators,
    val densityChangePercent: Double,
    val comparedSessionCount: Int
)

enum class GrowthDirection {
    GROWTH,
    LOSS,
    STABLE,
    INSUFFICIENT_DATA
}
