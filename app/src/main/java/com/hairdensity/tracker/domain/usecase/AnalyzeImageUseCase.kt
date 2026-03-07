package com.hairdensity.tracker.domain.usecase

import android.graphics.Bitmap
import android.graphics.RectF
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.HairColor
import com.hairdensity.tracker.domain.repository.AnalysisRepository
import javax.inject.Inject

class AnalyzeImageUseCase @Inject constructor(
    private val analysisRepository: AnalysisRepository
) {
    suspend operator fun invoke(
        bitmap: Bitmap,
        ovalRect: RectF,
        hairColor: HairColor = HairColor.BLACK
    ): AnalysisResult {
        return analysisRepository.analyzeLocally(bitmap, ovalRect, hairColor)
    }
}
