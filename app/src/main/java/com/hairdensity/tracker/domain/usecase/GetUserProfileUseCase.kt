package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    operator fun invoke(): Flow<UserProfile?> = repository.getActiveProfile()

    suspend fun once(): UserProfile? = repository.getActiveProfileOnce()
}
