package com.sumuptool.core.network.factory

import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.llm.OpenAiCompatibleClient
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

public actual object LlmClientFactory {
    public actual fun create(baseUrl: String, apiKey: String): LlmClient {
        val engine = OkHttp.create { /* defaults */ }
        return OpenAiCompatibleClient(baseUrl, apiKey, engine)
    }
}

internal actual fun platformEngine(): HttpClientEngine = OkHttp.create()