package com.sumuptool.core.network.llm

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
public data class ChatMessage(
    val role: String,
    val content: String,
    val name: String? = null
) {
    public companion object {
        public fun system(content: String) = ChatMessage("system", content)
        public fun user(content: String) = ChatMessage("user", content)
        public fun assistant(content: String) = ChatMessage("assistant", content)
    }
}

@Serializable
public data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double? = null,
    @SerialName("max_tokens") val maxTokens: Int? = null,
    val stream: Boolean = false,
    @SerialName("top_p") val topP: Double? = null,
    val stop: List<String>? = null,
    val user: String? = null
)

@Serializable
public data class ChatChoice(
    val index: Int,
    val message: ChatMessage,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
public data class Usage(
    @SerialName("prompt_tokens") val promptTokens: Int = 0,
    @SerialName("completion_tokens") val completionTokens: Int = 0,
    @SerialName("total_tokens") val totalTokens: Int = 0
)

@Serializable
public data class ChatResponse(
    val id: String,
    val model: String,
    val choices: List<ChatChoice>,
    val usage: Usage? = null,
    @SerialName("created") val created: Long? = null
)

@Serializable
public data class ChatChunk(
    val id: String,
    val model: String,
    val choices: List<ChatChunkChoice>
)

@Serializable
public data class ChatChunkChoice(
    val index: Int,
    val delta: ChatMessageDelta,
    @SerialName("finish_reason") val finishReason: String? = null
)

@Serializable
public data class ChatMessageDelta(
    val role: String? = null,
    val content: String? = null
)

@Serializable
public data class ModelInfo(
    val id: String,
    val owned_by: String? = null,
    val created: Long? = null
)

@Serializable
public data class ModelsResponse(
    val data: List<ModelInfo>,
    @SerialName("object") val obj: String? = null
)

@Serializable
public data class ErrorBody(
    val message: String? = null,
    val type: String? = null,
    val code: String? = null
)

@Serializable
public data class ErrorResponse(
    val error: ErrorBody? = null
)