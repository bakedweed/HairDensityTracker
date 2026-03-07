package com.hairdensity.tracker.domain.repository

import android.graphics.Bitmap
import android.graphics.RectF
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.HairColor

interface AnalysisRepository {
    suspend fun analyzeLocally(bitmap: Bitmap, ovalRect: RectF, hairColor: HairColor = HairColor.BLACK): AnalysisResult
    suspend fun analyzeWithCloud(bitmap: Bitmap, apiKey: String): String
}
