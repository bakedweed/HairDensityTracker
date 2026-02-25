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

    override fun getProfile(): Flow<UserProfile?> =
        dao.getProfile().map { it?.toDomain() }

    override suspend fun getProfileOnce(): UserProfile? =
        dao.getProfileOnce()?.toDomain()

    override suspend fun saveProfile(profile: UserProfile) {
        dao.upsertProfile(profile.toEntity())
    }

    override suspend fun hasProfile(): Boolean = dao.hasProfile()

    private fun UserProfileEntity.toDomain() = UserProfile(
        gender = Gender.valueOf(gender),
        age = age,
        treatmentStartDate = LocalDate.ofEpochDay(treatmentStartDate),
        treatmentType = treatmentType,
        hairColor = HairColor.valueOf(hairColor)
    )

    private fun UserProfile.toEntity() = UserProfileEntity(
        id = 1,
        gender = gender.name,
        age = age,
        treatmentStartDate = treatmentStartDate.toEpochDay(),
        treatmentType = treatmentType,
        hairColor = hairColor.name,
        createdAt = System.currentTimeMillis()
    )
}
