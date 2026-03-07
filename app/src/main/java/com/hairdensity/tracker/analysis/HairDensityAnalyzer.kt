package com.hairdensity.tracker.analysis

import android.graphics.Bitmap
import android.graphics.RectF
import com.hairdensity.tracker.domain.model.AnalysisResult
import com.hairdensity.tracker.domain.model.HairColor

/**
 * Interface for hair density analysis.
 * Implementations process a crown photo and return a density measurement.
 */
interface HairDensityAnalyzer {
    /**
     * Analyze a bitmap image within the specified oval region.
     *
     * @param bitmap The full camera photo
     * @param ovalRect The oval region of interest in bitmap coordinates
     * @param hairColor The user's hair color for threshold tuning
     * @return AnalysisResult with density percentage and metadata
     */
    suspend fun analyze(
        bitmap: Bitmap,
        ovalRect: RectF,
        hairColor: HairColor = HairColor.BLACK
    ): AnalysisResult
}
