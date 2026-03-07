package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllProfilesUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    operator fun invoke(): Flow<List<UserProfile>> = repository.getAllProfiles()

    suspend fun once(): List<UserProfile> = repository.getAllProfilesOnce()
}
