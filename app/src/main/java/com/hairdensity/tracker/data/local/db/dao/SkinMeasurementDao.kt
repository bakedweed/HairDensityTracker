package com.hairdensity.tracker.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hairdensity.tracker.data.local.db.entity.SkinMeasurementEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SkinMeasurementDao {

    @Query("SELECT * FROM skin_measurements WHERE profile_id = :profileId ORDER BY timestamp DESC")
    fun getAllByProfile(profileId: Long): Flow<List<SkinMeasurementEntity>>

    @Query("SELECT * FROM skin_measurements WHERE profile_id = :profileId ORDER BY timestamp DESC LIMIT 1")
    fun getLatestByProfile(profileId: Long): Flow<SkinMeasurementEntity?>

    @Query("SELECT * FROM skin_measurements WHERE id = :id")
    suspend fun getById(id: Long): SkinMeasurementEntity?

    @Query("SELECT COUNT(*) FROM skin_measurements WHERE profile_id = :profileId")
    suspend fun getCountByProfile(profileId: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(measurement: SkinMeasurementEntity): Long

    @Delete
    suspend fun delete(measurement: SkinMeasurementEntity)
}
