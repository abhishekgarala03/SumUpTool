package com.sumuptool.core.network

import com.sumuptool.core.network.fetcher.ResourceFetcher
import io.ktor.client.engine.HttpClientEngine
import io.ktor.client.engine.darwin.Darwin

public actual class PlatformHttpEngineFactory {
    public actual fun createEngine(): HttpClientEngine = Darwin.create()
}

public actual class PlatformResourceFetcherFactory {
    public actual fun createFetcher(): ResourceFetcher = ResourceFetcher(Darwin.create())
}