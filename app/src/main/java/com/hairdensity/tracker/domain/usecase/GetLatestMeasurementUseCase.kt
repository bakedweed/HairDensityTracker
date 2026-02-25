package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetLatestMeasurementUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    operator fun invoke(): Flow<Measurement?> = repository.getLatestMeasurement()

    suspend fun once(): Measurement? = repository.getLatestMeasurementOnce()
}
