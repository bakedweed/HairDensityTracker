package com.hairdensity.tracker.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "measurements",
    foreignKeys = [
        ForeignKey(
            entity = UserProfileEntity::class,
            parentColumns = ["id"],
            childColumns = ["profile_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["session_id"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [
        Index("profile_id"),
        Index("session_id")
    ]
)
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "profile_id") val profileId: Long = 1,
    @ColumnInfo(name = "session_id") val sessionId: Long? = null,
    @ColumnInfo(name = "photo_angle") val photoAngle: String = "CROWN",
    @ColumnInfo(name = "photo_path") val photoPath: String,
    @ColumnInfo(name = "density_percentage") val densityPercentage: Double,
    @ColumnInfo(name = "hair_pixels") val hairPixels: Int,
    @ColumnInfo(name = "total_pixels") val totalPixels: Int,
    @ColumnInfo(name = "confidence") val confidence: String,
    @ColumnInfo(name = "timestamp") val timestamp: Long,
    @ColumnInfo(name = "notes") val notes: String? = null,
    @ColumnInfo(name = "is_cloud_analyzed") val isCloudAnalyzed: Boolean = false,
    @ColumnInfo(name = "cloud_analysis_text") val cloudAnalysisText: String? = null
)
