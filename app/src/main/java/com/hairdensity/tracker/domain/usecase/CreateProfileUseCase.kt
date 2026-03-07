package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.UserProfile
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import javax.inject.Inject

class CreateProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(profile: UserProfile): Long {
        require(profile.age in 10..120) { "Age must be between 10 and 120" }
        require(profile.name.isNotBlank()) { "Profile name is required" }
        return repository.saveProfile(profile.copy(isActive = true))
    }
}
