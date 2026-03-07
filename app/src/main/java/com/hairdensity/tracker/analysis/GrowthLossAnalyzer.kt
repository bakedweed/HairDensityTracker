package com.hairdensity.tracker.analysis

import com.hairdensity.tracker.domain.model.GrowthLossResult

interface GrowthLossAnalyzer {
    suspend fun analyze(
        profileId: Long,
        currentSessionDensities: Map<String, Double>,
        previousSessionsDensities: List<Map<String, Double>>
    ): GrowthLossResult
}
