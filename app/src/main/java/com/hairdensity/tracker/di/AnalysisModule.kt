package com.hairdensity.tracker.di

import com.hairdensity.tracker.analysis.GrowthLossAnalyzer
import com.hairdensity.tracker.analysis.GrowthLossAnalyzerImpl
import com.hairdensity.tracker.analysis.HairDensityAnalyzer
import com.hairdensity.tracker.analysis.LocalHairDensityAnalyzer
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalysisModule {

    @Binds
    @Singleton
    abstract fun bindHairDensityAnalyzer(
        impl: LocalHairDensityAnalyzer
    ): HairDensityAnalyzer

    @Binds
    @Singleton
    abstract fun bindGrowthLossAnalyzer(
        impl: GrowthLossAnalyzerImpl
    ): GrowthLossAnalyzer
}
