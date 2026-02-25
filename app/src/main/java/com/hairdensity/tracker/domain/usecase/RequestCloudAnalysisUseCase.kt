package com.hairdensity.tracker.domain.usecase

import android.graphics.Bitmap
import com.hairdensity.tracker.domain.repository.AnalysisRepository
import javax.inject.Inject

class RequestCloudAnalysisUseCase @Inject constructor(
    private val repository: AnalysisRepository
) {
    suspend operator fun invoke(bitmap: Bitmap, apiKey: String): Result<String> {
        return try {
            val result = repository.analyzeWithCloud(bitmap, apiKey)
            Result.success(result)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
