package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import javax.inject.Inject

class SaveMeasurementUseCase @Inject constructor(
    private val repository: MeasurementRepository
) {
    suspend operator fun invoke(measurement: Measurement): Long {
        return repository.saveMeasurement(measurement)
    }
}
