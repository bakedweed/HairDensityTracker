package com.hairdensity.tracker.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.hairdensity.tracker.data.local.db.converter.DateConverter
import com.hairdensity.tracker.data.local.db.dao.MeasurementDao
import com.hairdensity.tracker.data.local.db.dao.SessionDao
import com.hairdensity.tracker.data.local.db.dao.SkinMeasurementDao
import com.hairdensity.tracker.data.local.db.dao.UserProfileDao
import com.hairdensity.tracker.data.local.db.entity.MeasurementEntity
import com.hairdensity.tracker.data.local.db.entity.SessionEntity
import com.hairdensity.tracker.data.local.db.entity.SkinMeasurementEntity
import com.hairdensity.tracker.data.local.db.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        MeasurementEntity::class,
        SessionEntity::class,
        SkinMeasurementEntity::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userProfileDao(): UserProfileDao
    abstract fun measurementDao(): MeasurementDao
    abstract fun sessionDao(): SessionDao
    abstract fun skinMeasurementDao(): SkinMeasurementDao
}
