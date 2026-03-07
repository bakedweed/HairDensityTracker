package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetMeasurementHistoryUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    operator fun invoke(profileId: Long): Flow<List<Measurement>> = repository.getAllByProfile(profileId)
}
