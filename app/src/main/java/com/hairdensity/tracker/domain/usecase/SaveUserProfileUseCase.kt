package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import javax.inject.Inject

class SaveUserProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile): Long {
        require(profile.age in 10..120) { "Age must be between 10 and 120" }
        return repository.saveProfile(profile)
    }
}
