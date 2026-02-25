package com.hairdensity.tracker.data.remote

import com.hairdensity.tracker.data.remote.dto.ClaudeAnalysisRequest
import com.hairdensity.tracker.data.remote.dto.ClaudeAnalysisResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface ClaudeVisionApi {

    @POST("v1/messages")
    suspend fun analyzeImage(
        @Header("content-type") contentType: String,
        @Header("x-api-key") apiKey: String,
        @Body request: ClaudeAnalysisRequest,
        @Header("anthropic-version") version: String = "2023-06-01"
    ): ClaudeAnalysisResponse
}
