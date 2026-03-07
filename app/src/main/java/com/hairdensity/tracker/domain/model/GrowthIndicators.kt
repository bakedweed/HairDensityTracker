package com.hairdensity.tracker.domain.model

data class GrowthIndicators(
    val babyHairs: Boolean = false,
    val taperedEnds: Boolean = false,
    val reducedScalpVisibility: Boolean = false,
    val darkSpots: Boolean = false
) {
    val activeCount: Int
        get() = listOf(babyHairs, taperedEnds, reducedScalpVisibility, darkSpots).count { it }
}
