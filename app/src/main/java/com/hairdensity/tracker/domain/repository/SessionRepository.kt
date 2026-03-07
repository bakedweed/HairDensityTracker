package com.hairdensity.tracker.domain.repository

import com.hairdensity.tracker.domain.model.Session
import kotlinx.coroutines.flow.Flow

interface SessionRepository {
    fun getSessionsByProfile(profileId: Long): Flow<List<Session>>
    suspend fun getSessionById(id: Long): Session?
    suspend fun getLatestSession(profileId: Long): Session?
    suspend fun getSessionCount(profileId: Long): Int
    suspend fun createSession(session: Session): Long
    suspend fun deleteSession(session: Session)
}
