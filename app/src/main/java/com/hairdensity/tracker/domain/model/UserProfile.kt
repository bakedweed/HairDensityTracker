package com.hairdensity.tracker.domain.model

import java.time.LocalDate

data class UserProfile(
    val gender: Gender,
    val age: Int,
    val treatmentStartDate: LocalDate,
    val treatmentType: String?,
    val hairColor: HairColor = HairColor.DARK
)

enum class HairColor {
    LIGHT,   // Blonde, light gray
    MEDIUM,  // Brown, auburn
    DARK     // Black, dark brown
}
