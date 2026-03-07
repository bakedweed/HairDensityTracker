package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.repository.UserProfileRepository
import javax.inject.Inject

class DeleteProfileUseCase @Inject constructor(
    private val repository: UserProfileRepository
) {
    suspend operator fun invoke(profileId: Long) {
        val count = repository.getProfileCount()
        require(count > 1) { "Cannot delete the last profile" }
        repository.deleteProfile(profileId)
    }
}
