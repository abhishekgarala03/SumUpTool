package com.sumuptool.core.network.factory

import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.llm.OpenAiCompatibleClient
import io.ktor.client.engine.darwin.Darwin

public actual object LlmClientFactory {
    public actual fun create(baseUrl: String, apiKey: String): LlmClient {
        val engine = Darwin.create { /* defaults */ }
        return OpenAiCompatibleClient(baseUrl, apiKey, engine)
    }
}

internal actual fun platformEngine(): HttpClientEngine = Darwin.create()