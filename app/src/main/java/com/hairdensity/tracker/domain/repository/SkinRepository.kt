package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.SkinMeasurement
import kotlinx.coroutines.flow.Flow

interface SkinRepository {
    fun getAllByProfile(profileId: Long): Flow<List<SkinMeasurement>>
    fun getLatestByProfile(profileId: Long): Flow<SkinMeasurement?>
    suspend fun getById(id: Long): SkinMeasurement?
    suspend fun getCountByProfile(profileId: Long): Int
    suspend fun save(measurement: SkinMeasurement): Long
    suspend fun delete(measurement: SkinMeasurement)
}
