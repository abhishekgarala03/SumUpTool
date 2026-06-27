package com.sumuptool.core.network

import com.sumuptool.core.network.fetcher.ResourceFetcher
import io.ktor.client.engine.HttpClientEngine

public expect class PlatformHttpEngineFactory() {
    public fun createEngine(): HttpClientEngine
}

public expect class PlatformResourceFetcherFactory() {
    public fun createFetcher(): ResourceFetcher
}