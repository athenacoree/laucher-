package com.cuban.sirilauncher.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

data class Message(
    val role: String,
    val content: String
)

data class OpenRouterRequest(
    val model: String = "google/gemini-2.5-flash", // free model as requested!
    val messages: List<Message>
)

data class TokenUsage(
    val prompt_tokens: Int = 0,
    val completion_tokens: Int = 0,
    val total_tokens: Int = 0
)

data class Choice(
    val message: Message
)

data class OpenRouterResponse(
    val id: String?,
    val choices: List<Choice>?,
    val usage: TokenUsage?
)

interface OpenRouterApi {
    @POST("api/v1/chat/completions")
    suspend fun getChatCompletion(
        @Header("Authorization") authHeader: String, // "Bearer sk-or-..."
        @Header("HTTP-Referer") referer: String = "https://github.com/cuban/sirilauncher",
        @Header("X-Title") title: String = "Modern Cuban Siri Launcher",
        @Body request: OpenRouterRequest
    ): OpenRouterResponse
}
