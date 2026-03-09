package com.example.expensetracker.network

import com.example.expensetracker.utils.Constants
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query
import retrofit2.http.Body

interface GeminiAPI {

    @POST("models/gemini-pro:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String = Constants.GEMINI_API_KEY,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// Request/Response models for Gemini
data class GeminiRequest(
    val contents: List<Content>
)

data class Content(
    val parts: List<Part>
)

data class Part(
    val text: String
)

data class GeminiResponse(
    val candidates: List<Candidate>
)

data class Candidate(
    val content: Content,
    val finishReason: String
)