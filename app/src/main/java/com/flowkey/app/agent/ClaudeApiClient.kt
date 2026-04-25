package com.flowkey.app.agent

import com.flowkey.app.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

private const val API_URL = "https://api.anthropic.com/v1/messages"
private const val MODEL_FAST = "claude-haiku-4-5-20251001"
private const val MODEL_REASON = "claude-sonnet-4-6"

@Serializable
data class ClaudeMessage(val role: String, val content: String)

@Serializable
data class ClaudeRequest(
    val model: String,
    val max_tokens: Int,
    val system: String,
    val messages: List<ClaudeMessage>,
)

@Serializable
data class ClaudeResponse(val content: List<ContentBlock>)

@Serializable
data class ContentBlock(val type: String, val text: String = "")

@Singleton
class ClaudeApiClient @Inject constructor(private val httpClient: OkHttpClient) {

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun complete(
        system: String,
        userMessage: String,
        useFastModel: Boolean = true,
        maxTokens: Int = 512,
    ): String = withContext(Dispatchers.IO) {
        val requestBody = json.encodeToString(
            ClaudeRequest(
                model = if (useFastModel) MODEL_FAST else MODEL_REASON,
                max_tokens = maxTokens,
                system = system,
                messages = listOf(ClaudeMessage("user", userMessage)),
            )
        ).toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(API_URL)
            .addHeader("x-api-key", BuildConfig.CLAUDE_API_KEY)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(requestBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext ""
            val body = response.body?.string() ?: return@withContext ""
            json.decodeFromString<ClaudeResponse>(body).content
                .firstOrNull { it.type == "text" }?.text ?: ""
        }
    }

    suspend fun chat(
        system: String,
        history: List<ClaudeMessage>,
        userMessage: String,
        maxTokens: Int = 1024,
    ): String = withContext(Dispatchers.IO) {
        val messages = history + ClaudeMessage("user", userMessage)
        val requestBody = json.encodeToString(
            ClaudeRequest(
                model = MODEL_REASON,
                max_tokens = maxTokens,
                system = system,
                messages = messages,
            )
        ).toRequestBody("application/json".toMediaType())

        val request = Request.Builder()
            .url(API_URL)
            .addHeader("x-api-key", BuildConfig.CLAUDE_API_KEY)
            .addHeader("anthropic-version", "2023-06-01")
            .addHeader("content-type", "application/json")
            .post(requestBody)
            .build()

        httpClient.newCall(request).execute().use { response ->
            if (!response.isSuccessful) return@withContext ""
            val body = response.body?.string() ?: return@withContext ""
            json.decodeFromString<ClaudeResponse>(body).content
                .firstOrNull { it.type == "text" }?.text ?: ""
        }
    }
}
