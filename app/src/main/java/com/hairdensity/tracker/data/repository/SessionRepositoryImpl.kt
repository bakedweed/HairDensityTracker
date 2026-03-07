package com.hairdensity.tracker.data.repository

import com.hairdensity.tracker.data.local.db.dao.MeasurementDao
import com.hairdensity.tracker.data.local.db.dao.SessionDao
import com.hairdensity.tracker.data.local.db.entity.SessionEntity
import com.hairdensity.tracker.domain.model.Confidence
import com.hairdensity.tracker.domain.model.Measurement
import com.hairdensity.tracker.domain.model.PhotoAngle
import com.hairdensity.tracker.domain.model.Session
import com.hairdensity.tracker.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepositoryImpl @Inject constructor(
    private val sessionDao: SessionDao,
    private val measurementDao: MeasurementDao
) : SessionRepository {

    override fun getSessionsByProfile(profileId: Long): Flow<List<Session>> =
        sessionDao.getSessionsByProfile(profileId).map { entities ->
            entities.map { entity ->
                val measurements = measurementDao.getMeasurementsBySession(entity.id)
                entity.toDomain(measurements.map { it.toDomainMeasurement() })
            }
        }

    override suspend fun getSessionById(id: Long): Session? {
        val entity = sessionDao.getSessionById(id) ?: return null
        val measurements = measurementDao.getMeasurementsBySession(id)
        return entity.toDomain(measurements.map { it.toDomainMeasurement() })
    }

    override suspend fun getLatestSession(profileId: Long): Session? {
        val entity = sessionDao.getLatestSession(profileId) ?: return null
        val measurements = measurementDao.getMeasurementsBySession(entity.id)
        return entity.toDomain(measurements.map { it.toDomainMeasurement() })
    }

    override suspend fun getSessionCount(profileId: Long): Int =
        sessionDao.getSessionCount(profileId)

    override suspend fun createSession(session: Session): Long =
        sessionDao.insertSession(session.toEntity())

    override suspend fun deleteSession(session: Session) =
        sessionDao.deleteSession(session.toEntity())

    private fun SessionEntity.toDomain(measurements: List<Measurement>) = Session(
        id = id,
        profileId = profileId,
        measurements = measurements,
        timestamp = Instant.ofEpochMilli(timestamp),
        notes = notes
    )

    private fun Session.toEntity() = SessionEntity(
        id = id,
        profileId = profileId,
        timestamp = timestamp.toEpochMilli(),
        notes = notes
    )

    private fun com.hairdensity.tracker.data.local.db.entity.MeasurementEntity.toDomainMeasurement() = Measurement(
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
}
