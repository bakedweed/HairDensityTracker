package com.hairdensity.tracker.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hairdensity.tracker.data.local.db.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions WHERE profile_id = :profileId ORDER BY timestamp DESC")
    fun getSessionsByProfile(profileId: Long): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions WHERE profile_id = :profileId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestSession(profileId: Long): SessionEntity?

    @Query("SELECT COUNT(*) FROM sessions WHERE profile_id = :profileId")
    suspend fun getSessionCount(profileId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity): Long

    @Delete
    suspend fun deleteSession(session: SessionEntity)
}
