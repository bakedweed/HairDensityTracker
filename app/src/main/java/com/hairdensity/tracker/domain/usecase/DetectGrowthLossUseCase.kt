package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.analysis.GrowthLossAnalyzer
import com.hairdensity.tracker.domain.model.GrowthLossResult
import com.hairdensity.tracker.domain.model.Session
import com.hairdensity.tracker.domain.repository.SessionRepository
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class DetectGrowthLossUseCase @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val analyzer: GrowthLossAnalyzer
) {
    suspend operator fun invoke(profileId: Long): GrowthLossResult {
        val sessions = sessionRepository.getSessionsByProfile(profileId).first()

        if (sessions.size < 2) {
            return analyzer.analyze(profileId, emptyMap(), emptyList())
        }

        val currentSession = sessions.first()
        val previousSessions = sessions.drop(1).take(5) // Compare with up to 5 previous sessions

        val currentDensities = sessionToDensityMap(currentSession)
        val previousDensities = previousSessions.map { sessionToDensityMap(it) }

        return analyzer.analyze(profileId, currentDensities, previousDensities)
    }

    private fun sessionToDensityMap(session: Session): Map<String, Double> {
        return session.measurements.associate { it.photoAngle.name to it.densityPercentage }
    }
}
