package com.hairdensity.tracker.analysis

/**
 * Configuration constants for the hair density analysis pipeline.
 *
 * These parameters control the adaptive thresholding algorithm that
 * separates hair pixels from scalp pixels in crown photographs.
 *
 * Tuning guide:
 * - BLOCK_SIZE: Larger values for uneven lighting (must be odd)
 * - C_VALUE_DARK: For dark hair (black, dark brown) — higher = stricter hair detection
 * - C_VALUE_MEDIUM: For medium hair (brown, auburn)
 * - C_VALUE_LIGHT: For light hair (blonde, gray) — lower = more sensitive
 * - TARGET_SIZE: Balance between accuracy and speed
 */
object AnalysisConfig {
    const val TARGET_SIZE = 640
    const val BLUR_KERNEL_SIZE = 5
    const val BLOCK_SIZE = 11
    const val C_VALUE_DARK = 2.0
    const val C_VALUE_MEDIUM = 1.0
    const val C_VALUE_LIGHT = -1.0
    const val MORPH_KERNEL_SIZE = 3
    const val MIN_DENSITY = 0.0
    const val MAX_DENSITY = 100.0

    // Confidence thresholds
    const val SHARPNESS_HIGH_THRESHOLD = 100.0
    const val SHARPNESS_MEDIUM_THRESHOLD = 50.0
    const val CONTRAST_HIGH_THRESHOLD = 40.0
    const val CONTRAST_MEDIUM_THRESHOLD = 20.0
}
