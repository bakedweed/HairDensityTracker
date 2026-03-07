package com.hairdensity.tracker.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.hairdensity.tracker.data.local.db.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {

    @Query("SELECT * FROM user_profile WHERE is_active = 1 LIMIT 1")
    fun getActiveProfile(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE is_active = 1 LIMIT 1")
    suspend fun getActiveProfileOnce(): UserProfileEntity?

    @Query("SELECT * FROM user_profile WHERE id = :id")
    suspend fun getProfileById(id: Long): UserProfileEntity?

    @Query("SELECT * FROM user_profile ORDER BY created_at ASC")
    fun getAllProfiles(): Flow<List<UserProfileEntity>>

    @Query("SELECT * FROM user_profile ORDER BY created_at ASC")
    suspend fun getAllProfilesOnce(): List<UserProfileEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProfile(profile: UserProfileEntity): Long

    @Query("UPDATE user_profile SET is_active = 0")
    suspend fun deactivateAll()

    @Query("UPDATE user_profile SET is_active = 1 WHERE id = :profileId")
    suspend fun activateProfile(profileId: Long)

    @Delete
    suspend fun deleteProfile(profile: UserProfileEntity)

    @Query("SELECT COUNT(*) > 0 FROM user_profile")
    suspend fun hasProfile(): Boolean

    @Query("SELECT COUNT(*) FROM user_profile")
    suspend fun getProfileCount(): Int
}
