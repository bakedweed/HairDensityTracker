package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.Measurement
import kotlinx.coroutines.flow.Flow

interface MeasurementRepository {
    fun getAllMeasurements(): Flow<List<Measurement>>
    fun getLatestMeasurement(): Flow<Measurement?>
    suspend fun getLatestMeasurementOnce(): Measurement?
    suspend fun getMeasurementById(id: Long): Measurement?
    suspend fun getMeasurementsSince(timestampMillis: Long): List<Measurement>
    suspend fun getMeasurementCount(): Int
    suspend fun saveMeasurement(measurement: Measurement): Long
    suspend fun updateMeasurement(measurement: Measurement)
    suspend fun deleteMeasurement(measurement: Measurement)
}
