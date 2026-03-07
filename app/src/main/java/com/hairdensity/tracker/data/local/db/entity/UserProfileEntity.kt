package com.hairdensity.tracker.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "gender") val gender: String,
    @ColumnInfo(name = "age") val age: Int,
    @ColumnInfo(name = "treatment_start_date") val treatmentStartDate: Long,
    @ColumnInfo(name = "treatment_type") val treatmentType: String?,
    @ColumnInfo(name = "hair_color") val hairColor: String = "BLACK",
    @ColumnInfo(name = "is_active") val isActive: Boolean = true,
    @ColumnInfo(name = "name") val name: String = "",
    @ColumnInfo(name = "created_at") val createdAt: Long
)
