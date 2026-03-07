package com.hairdensity.tracker.di

import com.hairdensity.tracker.data.repository.AnalysisRepositoryImpl
import com.hairdensity.tracker.data.repository.MeasurementRepositoryImpl
import com.hairdensity.tracker.data.repository.SessionRepositoryImpl
import com.hairdensity.tracker.data.repository.SkinRepositoryImpl
import com.hairdensity.tracker.data.repository.UserProfileRepositoryImpl
import com.hairdensity.tracker.domain.repository.AnalysisRepository
import com.hairdensity.tracker.domain.repository.MeasurementRepository
import com.hairdensity.tracker.domain.repository.SessionRepository
import com.hairdensity.tracker.domain.repository.SkinRepository
import com.hairdensity.tracker.domain.repository.UserProfileRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserProfileRepository(
        impl: UserProfileRepositoryImpl
    ): UserProfileRepository

    @Binds
    @Singleton
    abstract fun bindMeasurementRepository(
        impl: MeasurementRepositoryImpl
    ): MeasurementRepository

    @Binds
    @Singleton
    abstract fun bindAnalysisRepository(
        impl: AnalysisRepositoryImpl
    ): AnalysisRepository

    @Binds
    @Singleton
    abstract fun bindSessionRepository(
        impl: SessionRepositoryImpl
    ): SessionRepository

    @Binds
    @Singleton
    abstract fun bindSkinRepository(
        impl: SkinRepositoryImpl
    ): SkinRepository
}
