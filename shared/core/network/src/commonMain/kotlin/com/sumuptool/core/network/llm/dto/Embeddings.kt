package com.sumuptool.core.network.llm.dto

import kotlinx.serialization.Serializable

@Serializable
public data class EmbeddingsRequest(
    val model: String,
    val input: List<String>
)

@Serializable
public data class EmbeddingItem(
    val index: Int,
    val embedding: List<Float>,
    val `object`: String? = null
)

@Serializable
public data class EmbeddingsResponse(
    val data: List<EmbeddingItem>,
    val model: String? = null,
    val usage: EmbeddingUsage? = null
)

@Serializable
public data class EmbeddingUsage(
    val prompt_tokens: Int = 0,
    val total_tokens: Int = 0
)