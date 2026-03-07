package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.repository.UserProfileRepository
import javax.inject.Inject

class SwitchProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        repository.switchProfile(profileId)
    }
}
