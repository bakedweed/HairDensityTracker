package com.hairdensity.tracker.domain.usecase

import com.hairdensity.tracker.domain.model.Session
import com.hairdensity.tracker.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetSessionHistoryUseCase @Inject constructor(
    private val repository: SessionRepository
) {
    operator fun invoke(profileId: Long): Flow<List<Session>> =
        repository.getSessionsByProfile(profileId)

    suspend fun getById(sessionId: Long): Session? =
        repository.getSessionById(sessionId)
}
