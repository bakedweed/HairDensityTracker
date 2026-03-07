package com.hairdensity.tracker.analysis.strategy

interface AnalysisStrategy {
    fun analyze(
        grayPixels: IntArray,
        rgbPixels: IntArray,
        width: Int,
        height: Int,
        maskPixels: BooleanArray
    ): BooleanArray
}
