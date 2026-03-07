package com.hairdensity.tracker.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.hairdensity.tracker.data.local.db.entity.MeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MeasurementDao {

    @Query("SELECT * FROM measurements WHERE profile_id = :profileId ORDER BY timestamp DESC")
    fun getAllByProfile(profileId: Long): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE profile_id = :profileId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestByProfile(profileId: Long): Flow<MeasurementEntity?>

    @Query("SELECT * FROM measurements WHERE profile_id = :profileId ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestByProfileOnce(profileId: Long): MeasurementEntity?

    @Query("SELECT * FROM measurements WHERE id = :id")
    suspend fun getMeasurementById(id: Long): MeasurementEntity?

    @Query("SELECT * FROM measurements WHERE session_id = :sessionId ORDER BY timestamp ASC")
    suspend fun getMeasurementsBySession(sessionId: Long): List<MeasurementEntity>

    @Query("SELECT * FROM measurements WHERE session_id = :sessionId ORDER BY timestamp ASC")
    fun getMeasurementsBySessionFlow(sessionId: Long): Flow<List<MeasurementEntity>>

    @Query("SELECT * FROM measurements WHERE profile_id = :profileId AND photo_angle = :angle ORDER BY timestamp DESC")
    suspend fun getMeasurementsByAngle(profileId: Long, angle: String): List<MeasurementEntity>

    @Query("SELECT * FROM measurements WHERE profile_id = :profileId AND timestamp >= :sinceTimestamp ORDER BY timestamp ASC")
    suspend fun getMeasurementsSince(profileId: Long, sinceTimestamp: Long): List<MeasurementEntity>

    @Query("SELECT COUNT(*) FROM measurements WHERE profile_id = :profileId")
    suspend fun getMeasurementCount(profileId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeasurement(measurement: MeasurementEntity): Long

    @Update
    suspend fun updateMeasurement(measurement: MeasurementEntity)

    @Delete
    suspend fun deleteMeasurement(measurement: MeasurementEntity)
}
