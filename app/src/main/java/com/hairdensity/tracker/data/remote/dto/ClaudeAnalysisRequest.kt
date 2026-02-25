package com.hairdensity.tracker.data.remote.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class ClaudeAnalysisRequest(
    @Json(name = "model") val model: String,
    @Json(name = "max_tokens") val maxTokens: Int,
    @Json(name = "messages") val messages: List<Message>
)

@JsonClass(generateAdapter = true)
data class Message(
    @Json(name = "role") val role: String,
    @Json(name = "content") val content: List<ContentBlock>
)

sealed class ContentBlock {
    @JsonClass(generateAdapter = true)
    data class Text(
        @Json(name = "type") val type: String = "text",
        @Json(name = "text") val text: String
    ) : ContentBlock()

    @JsonClass(generateAdapter = true)
    data class Image(
        @Json(name = "type") val type: String = "image",
        @Json(name = "source") val source: ImageSource
    ) : ContentBlock()
}

@JsonClass(generateAdapter = true)
data class ImageSource(
    @Json(name = "type") val type: String = "base64",
    @Json(name = "media_type") val mediaType: String,
    @Json(name = "data") val data: String
)
