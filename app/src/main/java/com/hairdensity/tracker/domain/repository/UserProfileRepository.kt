package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun getActiveProfile(): Flow<UserProfile?>
    suspend fun getActiveProfileOnce(): UserProfile?
    suspend fun getProfileById(id: Long): UserProfile?
    fun getAllProfiles(): Flow<List<UserProfile>>
    suspend fun getAllProfilesOnce(): List<UserProfile>
    suspend fun saveProfile(profile: UserProfile): Long
    suspend fun switchProfile(profileId: Long)
    suspend fun deleteProfile(profileId: Long)
    suspend fun hasProfile(): Boolean
    suspend fun getProfileCount(): Int
}
