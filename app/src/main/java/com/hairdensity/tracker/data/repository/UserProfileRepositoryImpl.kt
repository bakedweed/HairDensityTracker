package com.hairdensity.tracker.data.repository

import com.hairdensity.tracker.data.local.db.dao.UserProfileDao
import com.hairdensity.tracker.data.local.db.entity.UserProfileEntity
import com.hairdensity.tracker.domain.model.Gender
import com.hairdensity.tracker.domain.model.HairColor
import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepositoryImpl @Inject constructor(
    private val dao: UserProfileDao
) : UserProfileRepository {

    override fun getActiveProfile(): Flow<UserProfile?> =
        dao.getActiveProfile().map { it?.toDomain() }

    override suspend fun getActiveProfileOnce(): UserProfile? =
        dao.getActiveProfileOnce()?.toDomain()

    override suspend fun getProfileById(id: Long): UserProfile? =
        dao.getProfileById(id)?.toDomain()

    override fun getAllProfiles(): Flow<List<UserProfile>> =
        dao.getAllProfiles().map { entities -> entities.map { it.toDomain() } }

    override suspend fun getAllProfilesOnce(): List<UserProfile> =
        dao.getAllProfilesOnce().map { it.toDomain() }

    override suspend fun saveProfile(profile: UserProfile): Long {
        if (profile.isActive) {
            dao.deactivateAll()
        }
        return dao.upsertProfile(profile.toEntity())
    }

    override suspend fun switchProfile(profileId: Long) {
        dao.deactivateAll()
        dao.activateProfile(profileId)
    }

    override suspend fun deleteProfile(profileId: Long) {
        val profile = dao.getProfileById(profileId) ?: return
        dao.deleteProfile(profile)
        // If deleted profile was active, activate first remaining
        if (profile.isActive) {
            val remaining = dao.getAllProfilesOnce()
            if (remaining.isNotEmpty()) {
                dao.activateProfile(remaining.first().id)
            }
        }
    }

    override suspend fun hasProfile(): Boolean = dao.hasProfile()

    override suspend fun getProfileCount(): Int = dao.getProfileCount()

    private fun UserProfileEntity.toDomain() = UserProfile(
        id = id,
        name = name,
        gender = Gender.valueOf(gender),
        age = age,
        treatmentStartDate = LocalDate.ofEpochDay(treatmentStartDate),
        treatmentType = treatmentType,
        hairColor = try { HairColor.valueOf(hairColor) } catch (_: Exception) { HairColor.BLACK },
        isActive = isActive
    )

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = id,
        name = name,
        gender = gender.name,
        age = age,
        treatmentStartDate = treatmentStartDate.toEpochDay(),
        treatmentType = treatmentType,
        hairColor = hairColor.name,
        isActive = isActive,
        createdAt = System.currentTimeMillis()
    )
}
