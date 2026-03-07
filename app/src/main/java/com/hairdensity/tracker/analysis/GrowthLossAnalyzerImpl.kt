package com.hairdensity.tracker.analysis

import com.hairdensity.tracker.domain.model.GrowthDirection
import com.hairdensity.tracker.domain.model.GrowthIndicators
import com.hairdensity.tracker.domain.model.GrowthLossResult
import com.hairdensity.tracker.domain.model.LossIndicators
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GrowthLossAnalyzerImpl @Inject constructor() : GrowthLossAnalyzer {

    override suspend fun analyze(
        profileId: Long,
        currentSessionDensities: Map<String, Double>,
        previousSessionsDensities: List<Map<String, Double>>
    ): GrowthLossResult {
        if (previousSessionsDensities.isEmpty()) {
            return GrowthLossResult(
                growthScore = 0.0,
                lossScore = 0.0,
                direction = GrowthDirection.INSUFFICIENT_DATA,
                growthIndicators = GrowthIndicators(),
                lossIndicators = LossIndicators(),
                densityChangePercent = 0.0,
                comparedSessionCount = 0
            )
        }

        // Compare current densities per angle with the average of previous sessions
        var totalChange = 0.0
        var angleCount = 0

        val perAngleChanges = mutableMapOf<String, Double>()

        for ((angle, currentDensity) in currentSessionDensities) {
            val previousDensities = previousSessionsDensities.mapNotNull { it[angle] }
            if (previousDensities.isNotEmpty()) {
                val avgPrevious = previousDensities.average()
                val change = currentDensity - avgPrevious
                perAngleChanges[angle] = change
                totalChange += change
                angleCount++
            }
        }

        val avgChange = if (angleCount > 0) totalChange / angleCount else 0.0

        // Determine growth/loss indicators based on per-angle changes
        val frontChange = perAngleChanges["FRONT"] ?: 0.0
        val crownChange = perAngleChanges["CROWN"] ?: 0.0
        val partLineChange = perAngleChanges["PART_LINE"] ?: 0.0

        val growthIndicators = GrowthIndicators(
            babyHairs = avgChange > 1.0,
            taperedEnds = avgChange > 2.0,
            reducedScalpVisibility = crownChange > 3.0,
            darkSpots = avgChange > 5.0
        )

        val lossIndicators = LossIndicators(
            recedingHairline = frontChange < -2.0,
            wideningPart = partLineChange < -2.0,
            increasedCrownVisibility = crownChange < -3.0,
            patchyAreas = perAngleChanges.values.any { it < -5.0 }
        )

        val growthScore = growthIndicators.activeCount * 25.0
        val lossScore = lossIndicators.activeCount * 25.0

        val direction = when {
            avgChange > 1.5 -> GrowthDirection.GROWTH
            avgChange < -1.5 -> GrowthDirection.LOSS
            else -> GrowthDirection.STABLE
        }

        return GrowthLossResult(
            growthScore = growthScore,
            lossScore = lossScore,
            direction = direction,
            growthIndicators = growthIndicators,
            lossIndicators = lossIndicators,
            densityChangePercent = Math.round(avgChange * 10.0) / 10.0,
            comparedSessionCount = previousSessionsDensities.size
        )
    }
}
