package com.hairdensity.tracker.domain.model

enum class PhotoAngle(
    val displayName: String,
    val instruction: String
) {
    FRONT(
        displayName = "Front View",
        instruction = "Hold phone at eye level, face the camera"
    ),
    CROWN(
        displayName = "Crown / Top",
        instruction = "Hold phone above head, point camera down"
    ),
    LEFT_SIDE(
        displayName = "Left Side",
        instruction = "Turn head right, capture left temple area"
    ),
    RIGHT_SIDE(
        displayName = "Right Side",
        instruction = "Turn head left, capture right temple area"
    ),
    PART_LINE(
        displayName = "Part Line",
        instruction = "Hold phone above head, center on your hair part"
    )
}
