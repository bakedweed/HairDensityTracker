package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Session
import com.hairdensity.tracker.domain.repository.SessionRepository
import java.time.Instant
import javax.inject.Inject

class CreateSessionUseCase @Inject constructor(
    private val repository: SessionRepository
) {
    suspend operator fun invoke(profileId: Long, notes: String? = null): Long {
        val session = Session(
            profileId = profileId,
            timestamp = Instant.now(),
            notes = notes
        )
        return repository.createSession(session)
    }
}
