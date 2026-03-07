package com.hairdensity.tracker.domain.usecase

import javax.inject.Inject

data class TrackingTip(
    val title: String,
    val description: String,
    val icon: String
)

class GetTrackingTipsUseCase @Inject constructor() {
    operator fun invoke(): List<TrackingTip> = listOf(
        TrackingTip(
            title = "Use Natural Lighting",
            description = "Take photos near a window or outdoors. Avoid flash as it creates glare and uneven lighting that affects analysis accuracy.",
            icon = "light"
        ),
        TrackingTip(
            title = "Same Setup Every Time",
            description = "Use the same angle, distance, and lighting each session. Consistency is key for accurate comparisons over time.",
            icon = "repeat"
        ),
        TrackingTip(
            title = "Clean, Dry Hair",
            description = "Wet or oily hair clumps together, making density appear different. Always photograph clean, dry hair for best results.",
            icon = "clean"
        ),
        TrackingTip(
            title = "Track Weekly",
            description = "Hair growth is gradual. Weekly photos strike the right balance between tracking progress and seeing meaningful changes.",
            icon = "calendar"
        ),
        TrackingTip(
            title = "Follow the Silhouette Guide",
            description = "Align your head with the on-screen outline for each angle. This ensures the analysis region is consistent between sessions.",
            icon = "guide"
        ),
        TrackingTip(
            title = "Ask Someone to Help",
            description = "For crown and back-of-head photos, ask a friend or family member to take the photo for better angle and focus.",
            icon = "people"
        ),
        TrackingTip(
            title = "Review Your Trends",
            description = "Check the dashboard regularly to see your density trend chart. Growth and loss patterns become clearer over multiple sessions.",
            icon = "chart"
        )
    )
}
