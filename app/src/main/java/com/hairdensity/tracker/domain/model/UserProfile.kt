package com.hairdensity.tracker.domain.model

import java.time.LocalDate

data class UserProfile(
    val id: Long = 0,
    val name: String = "",
    val gender: Gender,
    val age: Int,
    val treatmentStartDate: LocalDate,
    val treatmentType: String?,
    val hairColor: HairColor = HairColor.BLACK,
    val isActive: Boolean = true
)

enum class HairColor(val displayName: String) {
    BLACK("Black"),
    DARK_BROWN("Dark Brown"),
    LIGHT_BROWN("Light Brown / Auburn"),
    RED("Red"),
    BLONDE("Blonde"),
    GRAY_WHITE("Gray / White")
}
