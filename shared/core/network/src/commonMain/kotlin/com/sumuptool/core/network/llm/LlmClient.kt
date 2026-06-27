package com.sumuptool.core.network.llm

import com.sumuptool.core.common.result.Result
import com.sumuptool.core.network.llm.dto.EmbeddingsRequest
import com.sumuptool.core.network.llm.dto.EmbeddingsResponse

/**
 * Public, OpenAI-compatible LLM client contract.
 *
 * Concrete implementations live in [OpenAiCompatibleClient] (Ktor-backed).
 */
public interface LlmClient {
    /** Returns the list of models available on the configured provider. */
    public suspend fun listModels(): Result<List<ModelInfo>>

    /** Issues a non-streaming chat completion. */
    public suspend fun chat(request: ChatRequest): Result<ChatResponse>

    /** Streams chat completion chunks. */
    public fun streamChat(request: ChatRequest): kotlinx.coroutines.flow.Flow<StreamEvent>

    /** Optional embeddings endpoint. Not all providers expose this. */
    public suspend fun embeddings(request: EmbeddingsRequest): Result<EmbeddingsResponse> {
        return Result.failure(com.sumuptool.core.common.result.AppError.NotFound("Embeddings not supported by this provider"))
    }

    public fun close()
}

public sealed interface StreamEvent {
    public data class Chunk(val delta: String) : StreamEvent
    public data class Done(val usage: Usage?) : StreamEvent
    public data class Error(val message: String) : StreamEvent
}