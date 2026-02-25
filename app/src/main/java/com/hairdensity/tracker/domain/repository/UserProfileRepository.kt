package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.UserProfile
import kotlinx.coroutines.flow.Flow

interface UserProfileRepository {
    fun getProfile(): Flow<UserProfile?>
    suspend fun getProfileOnce(): UserProfile?
    suspend fun saveProfile(profile: UserProfile)
    suspend fun hasProfile(): Boolean
}
