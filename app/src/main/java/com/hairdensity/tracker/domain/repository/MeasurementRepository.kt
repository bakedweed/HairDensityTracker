package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.Measurement
import kotlinx.coroutines.flow.Flow

interface MeasurementRepository {
    fun getAllByProfile(profileId: Long): Flow<List<Measurement>>
    fun getLatestByProfile(profileId: Long): Flow<Measurement?>
    suspend fun getLatestByProfileOnce(profileId: Long): Measurement?
    suspend fun getMeasurementById(id: Long): Measurement?
    suspend fun getMeasurementsBySession(sessionId: Long): List<Measurement>
    fun getMeasurementsBySessionFlow(sessionId: Long): Flow<List<Measurement>>
    suspend fun getMeasurementsByAngle(profileId: Long, angle: String): List<Measurement>
    suspend fun getMeasurementsSince(profileId: Long, timestampMillis: Long): List<Measurement>
    suspend fun getMeasurementCount(profileId: Long): Int
    suspend fun saveMeasurement(measurement: Measurement): Long
    suspend fun updateMeasurement(measurement: Measurement)
    suspend fun deleteMeasurement(measurement: Measurement)
}
