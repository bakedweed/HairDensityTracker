package com.hairdensity.tracker.data.local.db.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "measurements")
data class MeasurementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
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
