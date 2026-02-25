package com.hairdensity.tracker.domain.repository

import android.graphics.Bitmap
import android.graphics.RectF
import com.hairdensity.tracker.domain.model.AnalysisResult

interface AnalysisRepository {
    suspend fun analyzeLocally(bitmap: Bitmap, ovalRect: RectF): AnalysisResult
    suspend fun analyzeWithCloud(bitmap: Bitmap, apiKey: String): String
}
