package com.sumuptool.core.network.factory

import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.llm.OpenAiCompatibleClient
import io.ktor.client.engine.HttpClientEngine

/**
 * Factory that creates an [LlmClient] from a base URL, API key, and engine.
 *
 * Kept as an `expect` so platform code provides the right engine
 * (OkHttp on Android, Darwin on iOS).
 */
public expect object LlmClientFactory {
    public fun create(baseUrl: String, apiKey: String): LlmClient
}

internal expect fun platformEngine(): HttpClientEngine