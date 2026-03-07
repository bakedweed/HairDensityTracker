package com.hairdensity.tracker.domain.model

data class LossIndicators(
    val recedingHairline: Boolean = false,
    val wideningPart: Boolean = false,
    val increasedCrownVisibility: Boolean = false,
    val patchyAreas: Boolean = false
) {
    val activeCount: Int
        get() = listOf(recedingHairline, wideningPart, increasedCrownVisibility, patchyAreas).count { it }
}
