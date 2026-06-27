package com.sumuptool.core.network.llm

import com.sumuptool.core.common.result.AppError
import com.sumuptool.core.common.result.Result
import com.sumuptool.core.network.llm.dto.EmbeddingsRequest
import com.sumuptool.core.network.llm.dto.EmbeddingsResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpRequestRetry
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
// import io.ktor.client.plugins.sse.SSE
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.request.post
import io.ktor.client.request.preparePost
import io.ktor.client.request.setBody
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsChannel
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import io.ktor.serialization.kotlinx.json.json
import io.ktor.utils.io.ByteReadChannel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.serialization.json.Json

/**
 * OpenAI-compatible HTTP client.
 *
 * Used by every supported provider (OpenAI, OpenRouter, Groq, Together, Mistral,
 * DeepSeek, Fireworks, Ollama remote endpoint, LM Studio remote endpoint, and
 * Gemini's OpenAI-compatible endpoint).
 */
public class OpenAiCompatibleClient(
    private val baseUrl: String,
    private val apiKey: String,
    engine: HttpClientEngine
) : LlmClient {

    private val normalizedBase = baseUrl.trimEnd('/')

    private val json = Json {
        ignoreUnknownKeys = true
        explicitNulls = false
        encodeDefaults = false
        isLenient = true
    }

    private val client: HttpClient = HttpClient(engine) {
        expectSuccess = false
        install(ContentNegotiation) { json(json) }
        // install(SSE)
        install(HttpTimeout) {
            requestTimeoutMillis = 120_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 120_000
        }
        install(HttpRequestRetry) {
            retryOnServerErrors(maxRetries = 2)
            exponentialDelay()
        }
        defaultRequest {
            headers {
                if (apiKey.isNotBlank()) {
                    append(HttpHeaders.Authorization, "Bearer $apiKey")
                }
                append(HttpHeaders.Accept, "application/json")
            }
        }
    }

    override suspend fun listModels(): Result<List<ModelInfo>> {
        return Result.catchingSuspend {
            val resp = client.get("$normalizedBase/models")
            if (!resp.status.isSuccess()) throw mapHttpError(resp)
            val body: ModelsResponse = resp.body()
            body.data
        }
    }

    override suspend fun chat(request: ChatRequest): Result<ChatResponse> {
        return Result.catchingSuspend {
            val resp = client.post("$normalizedBase/chat/completions") {
                contentType(ContentType.Application.Json)
                setBody(request.copy(stream = false))
            }
            if (!resp.status.isSuccess()) throw mapHttpError(resp)
            resp.body<ChatResponse>()
        }
    }

    override fun streamChat(request: ChatRequest): Flow<StreamEvent> = flow {
        val response: HttpResponse = client.preparePost("$normalizedBase/chat/completions") {
            contentType(ContentType.Application.Json)
            setBody(request.copy(stream = true))
        }.execute()
        if (!response.status.isSuccess()) {
            val body = response.bodyAsText()
            emit(StreamEvent.Error("HTTP ${response.status.value}: $body"))
            return@flow
        }
        val channel: ByteReadChannel = response.bodyAsChannel()
        val parser = SseLineParser()
        var usage: Usage? = null
        while (!channel.isClosedForRead) {
            val line = channel.readUTF8Line(Int.MAX_VALUE) ?: break
            val event = parser.feed(line) ?: continue
            if (event.data == "[DONE]") break
            val chunk = runCatching { json.decodeFromString(ChatChunk.serializer(), event.data) }.getOrNull()
            if (chunk != null) {
                for (c in chunk.choices) {
                    c.delta.content?.let { emit(StreamEvent.Chunk(it)) }
                }
            }
        }
        emit(StreamEvent.Done(usage))
    }

    override suspend fun embeddings(request: EmbeddingsRequest): Result<EmbeddingsResponse> {
        return Result.catchingSuspend {
            val resp = client.post("$normalizedBase/embeddings") {
                contentType(ContentType.Application.Json)
                setBody(request)
            }
            if (!resp.status.isSuccess()) throw mapHttpError(resp)
            resp.body<EmbeddingsResponse>()
        }
    }

    override fun close() { client.close() }

    private suspend fun mapHttpError(resp: HttpResponse): Throwable {
        val text = runCatching { resp.bodyAsText() }.getOrDefault("")
        val parsed = runCatching { json.decodeFromString(ErrorResponse.serializer(), text) }.getOrNull()
        val message = parsed?.error?.message ?: text.ifBlank { resp.status.description }
        return when (resp.status) {
            HttpStatusCode.Unauthorized, HttpStatusCode.Forbidden -> AppError.Auth(message)
            HttpStatusCode.TooManyRequests -> AppError.RateLimited(message)
            HttpStatusCode.NotFound -> AppError.NotFound(message)
            else -> AppError.Http(resp.status.value, message)
        }
    }
}

private fun ByteReadChannel.isClosedForReadCompat(): Boolean = isClosedForRead