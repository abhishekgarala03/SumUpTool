package com.sumuptool.core.network.fetcher

import com.sumuptool.core.common.result.Result
import io.ktor.client.HttpClient
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.UserAgent
import io.ktor.client.request.get
import io.ktor.client.request.headers
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.isSuccess

/**
 * Fetch a remote resource as text. Used for scraping public pages and downloads.
 *
 * Returns the raw bytes interpreted as UTF-8 (with lossy fallback). For binary
 * downloads (PDF, DOCX) we still use this and let the upstream parser handle it.
 */
public class ResourceFetcher(engine: HttpClientEngine) {
    private val client = HttpClient(engine) {
        install(UserAgent) { agent = "SumUpTool/1.0 (KMP)" }
        install(HttpTimeout) {
            requestTimeoutMillis = 60_000
            connectTimeoutMillis = 30_000
            socketTimeoutMillis = 60_000
        }
        expectSuccess = false
    }

    public suspend fun fetchAsText(url: String, extraHeaders: Map<String, String> = emptyMap()): Result<String> {
        return try {
            val response = client.get(url) {
                headers {
                    for ((k, v) in extraHeaders) append(k, v)
                    append(HttpHeaders.Accept, "*/*")
                }
            }
            if (!response.status.isSuccess()) {
                if (response.status == HttpStatusCode.NotFound) {
                    Result.failure(com.sumuptool.core.common.result.AppError.NotFound("HTTP 404"))
                } else {
                    Result.failure(com.sumuptool.core.common.result.AppError.Http(response.status.value, response.status.description))
                }
            } else {
                Result.success(response.bodyAsText())
            }
        } catch (t: Throwable) {
            Result.failure(com.sumuptool.core.common.result.AppError.from(t))
        }
    }

    public fun close() { client.close() }
}