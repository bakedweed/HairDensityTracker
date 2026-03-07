package com.hairdensity.tracker.data.repository

import com.hairdensity.tracker.data.local.db.dao.SkinMeasurementDao
import com.hairdensity.tracker.data.local.db.entity.SkinMeasurementEntity
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.SkinMeasurement
import com.hairdensity.tracker.domain.repository.SkinRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SkinRepositoryImpl @Inject constructor(
    private val dao: SkinMeasurementDao
) : SkinRepository {

    override fun getAllByProfile(profileId: Long): Flow<List<SkinMeasurement>> =
        dao.getAllByProfile(profileId).map { entities -> entities.map { it.toDomain() } }

    override fun getLatestByProfile(profileId: Long): Flow<SkinMeasurement?> =
        dao.getLatestByProfile(profileId).map { it?.toDomain() }

    override suspend fun getById(id: Long): SkinMeasurement? =
        dao.getById(id)?.toDomain()

    override suspend fun getCountByProfile(profileId: Long): Int =
        dao.getCountByProfile(profileId)

    override suspend fun save(measurement: SkinMeasurement): Long =
        dao.insert(measurement.toEntity())

    override suspend fun delete(measurement: SkinMeasurement) =
        dao.delete(measurement.toEntity())

    private fun SkinMeasurementEntity.toDomain() = SkinMeasurement(
        id = id,
        profileId = profileId,
        photoPath = photoPath,
        skinType = skinType,
        conditionScore = conditionScore,
        confidence = try { Confidence.valueOf(confidence) } catch (_: Exception) { Confidence.LOW },
        timestamp = Instant.ofEpochMilli(timestamp),
        notes = notes
    )

    private fun SkinMeasurement.toEntity() = SkinMeasurementEntity(
        id = id,
        profileId = profileId,
        photoPath = photoPath,
        skinType = skinType,
        conditionScore = conditionScore,
        confidence = confidence.name,
        timestamp = timestamp.toEpochMilli(),
        notes = notes
    )
}
