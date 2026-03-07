package com.hairdensity.tracker.domain.model

import java.time.Instant

data class Session(
    val id: Long = 0,
    val profileId: Long,
    val measurements: List<Measurement> = emptyList(),
    val timestamp: Instant,
    val notes: String? = null
)
