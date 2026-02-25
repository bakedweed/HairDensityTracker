package com.hairdensity.tracker.data.repository

import com.hairdensity.tracker.data.local.db.dao.MeasurementDao
import com.hairdensity.tracker.data.local.db.entity.MeasurementEntity
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MeasurementRepositoryImpl @Inject constructor(
    private val dao: MeasurementDao
) : MeasurementRepository {

    override fun getAllMeasurements(): Flow<List<Measurement>> =
        dao.getAllMeasurements().map { entities -> entities.map { it.toDomain() } }

    override fun getLatestMeasurement(): Flow<Measurement?> =
        dao.getLatestMeasurement().map { it?.toDomain() }

    override suspend fun getLatestMeasurementOnce(): Measurement? =
        dao.getLatestMeasurementOnce()?.toDomain()

    override suspend fun getMeasurementById(id: Long): Measurement? =
        dao.getMeasurementById(id)?.toDomain()

    override suspend fun getMeasurementsSince(timestampMillis: Long): List<Measurement> =
        dao.getMeasurementsSince(timestampMillis).map { it.toDomain() }

    override suspend fun getMeasurementCount(): Int = dao.getMeasurementCount()

    override suspend fun saveMeasurement(measurement: Measurement): Long =
        dao.insertMeasurement(measurement.toEntity())

    override suspend fun updateMeasurement(measurement: Measurement) =
        dao.updateMeasurement(measurement.toEntity())

    override suspend fun deleteMeasurement(measurement: Measurement) =
        dao.deleteMeasurement(measurement.toEntity())

    private fun MeasurementEntity.toDomain() = Measurement(
        id = id,
        photoPath = photoPath,
        densityPercentage = densityPercentage,
        hairPixels = hairPixels,
        totalPixels = totalPixels,
        confidence = Confidence.valueOf(confidence),
        timestamp = Instant.ofEpochMilli(timestamp),
        notes = notes,
        isCloudAnalyzed = isCloudAnalyzed,
        cloudAnalysisText = cloudAnalysisText
    )

    private fun Measurement.toEntity() = MeasurementEntity(
        id = id,
        photoPath = photoPath,
        densityPercentage = densityPercentage,
        hairPixels = hairPixels,
        totalPixels = totalPixels,
        confidence = confidence.name,
        timestamp = timestamp.toEpochMilli(),
        notes = notes,
        isCloudAnalyzed = isCloudAnalyzed,
        cloudAnalysisText = cloudAnalysisText
    )
}
