package com.hairdensity.tracker.di

import android.content.Context
import androidx.room.Room
import com.hairdensity.tracker.data.local.db.AppDatabase
import com.hairdensity.tracker.data.local.db.dao.MeasurementDao
import com.hairdensity.tracker.data.local.db.dao.SessionDao
import com.hairdensity.tracker.data.local.db.dao.SkinMeasurementDao
import com.hairdensity.tracker.data.local.db.dao.UserProfileDao
import com.hairdensity.tracker.data.local.db.migration.MIGRATION_1_2
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "hair_density_db"
        )
            .addMigrations(MIGRATION_1_2)
            .build()
    }

    @Provides
    fun provideUserProfileDao(database: AppDatabase): UserProfileDao =
        database.userProfileDao()

    @Provides
    fun provideMeasurementDao(database: AppDatabase): MeasurementDao =
        database.measurementDao()

    @Provides
    fun provideSessionDao(database: AppDatabase): SessionDao =
        database.sessionDao()

    @Provides
    fun provideSkinMeasurementDao(database: AppDatabase): SkinMeasurementDao =
        database.skinMeasurementDao()
}
