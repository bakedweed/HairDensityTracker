package com.hairdensity.tracker.data.repository

import com.hairdensity.tracker.data.local.db.dao.MeasurementDao
import com.hairdensity.tracker.data.local.db.entity.MeasurementEntity
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.model.PhotoAngle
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

    override fun getAllByProfile(profileId: Long): Flow<List<Measurement>> =
        dao.getAllByProfile(profileId).map { entities -> entities.map { it.toDomain() } }

    override fun getLatestByProfile(profileId: Long): Flow<Measurement?> =
        dao.getLatestByProfile(profileId).map { it?.toDomain() }

    override suspend fun getLatestByProfileOnce(profileId: Long): Measurement? =
        dao.getLatestByProfileOnce(profileId)?.toDomain()

    override suspend fun getMeasurementById(id: Long): Measurement? =
        dao.getMeasurementById(id)?.toDomain()

    override suspend fun getMeasurementsBySession(sessionId: Long): List<Measurement> =
        dao.getMeasurementsBySession(sessionId).map { it.toDomain() }

    override fun getMeasurementsBySessionFlow(sessionId: Long): Flow<List<Measurement>> =
        dao.getMeasurementsBySessionFlow(sessionId).map { entities -> entities.map { it.toDomain() } }

    override suspend fun getMeasurementsByAngle(profileId: Long, angle: String): List<Measurement> =
        dao.getMeasurementsByAngle(profileId, angle).map { it.toDomain() }

    override suspend fun getMeasurementsSince(profileId: Long, timestampMillis: Long): List<Measurement> =
        dao.getMeasurementsSince(profileId, timestampMillis).map { it.toDomain() }

    override suspend fun getMeasurementCount(profileId: Long): Int =
        dao.getMeasurementCount(profileId)

    override suspend fun saveMeasurement(measurement: Measurement): Long =
        dao.insertMeasurement(measurement.toEntity())

    override suspend fun updateMeasurement(measurement: Measurement) =
        dao.updateMeasurement(measurement.toEntity())

    override suspend fun deleteMeasurement(measurement: Measurement) =
        dao.deleteMeasurement(measurement.toEntity())

    private fun MeasurementEntity.toDomain() = Measurement(
        id = id,
        profileId = profileId,
        sessionId = sessionId,
        photoAngle = try { PhotoAngle.valueOf(photoAngle) } catch (_: Exception) { PhotoAngle.CROWN },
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
        profileId = profileId,
        sessionId = sessionId,
        photoAngle = photoAngle.name,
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
