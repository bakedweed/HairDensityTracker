package com.hairdensity.tracker.analysis.strategy

import com.hairdensity.tracker.analysis.EdgeDetector
import com.hairdensity.tracker.analysis.MorphologyProcessor
import com.hairdensity.tracker.analysis.TextureAnalyzer

class BlondeGrayStrategy : AnalysisStrategy {

    override fun analyze(
        grayPixels: IntArray,
        rgbPixels: IntArray,
        width: Int,
        height: Int,
        maskPixels: BooleanArray
    ): BooleanArray {
        // For blonde/gray hair, brightness-based detection fails.
        // Instead, use texture analysis: hair areas have more texture than smooth scalp.

        // 1. Local variance (texture measure) — high variance = hair strands
        val variance = TextureAnalyzer.localVariance(grayPixels, width, height, windowSize = 7)
        val varianceThreshold = 80.0

        // 2. Edge density — hair areas have more edges
        val edges = EdgeDetector.sobelMagnitude(grayPixels, width, height)
        val edgeDensity = TextureAnalyzer.localDensity(
            BooleanArray(edges.size) { edges[it] > 20.0 },
            width, height, windowSize = 9
        )
        val edgeDensityThreshold = 0.15

        // Combine texture + edge density
        val result = BooleanArray(grayPixels.size) { i ->
            maskPixels[i] && (variance[i] > varianceThreshold || edgeDensity[i] > edgeDensityThreshold)
        }

        // Cleanup
        val opened = MorphologyProcessor.open(result, width, height, kernelSize = 3)
        return MorphologyProcessor.close(opened, width, height, kernelSize = 5)
    }
}
