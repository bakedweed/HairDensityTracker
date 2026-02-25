package com.hairdensity.tracker.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ClaudeAnalysisResponse(
    @Json(name = "id") val id: String,
    @Json(name = "content") val content: List<ResponseContent>,
    @Json(name = "model") val model: String,
    @Json(name = "stop_reason") val stopReason: String?
)

@JsonClass(generateAdapter = true)
data class ResponseContent(
    @Json(name = "type") val type: String,
    @Json(name = "text") val text: String
)
