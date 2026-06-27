package com.sumuptool.data.di

import com.sumuptool.core.common.dispatcher.DefaultDispatcherProvider
import com.sumuptool.core.common.dispatcher.DispatcherProvider
import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.factory.LlmClientFactory
import com.sumuptool.core.util.chunk.TextChunker
import com.sumuptool.core.util.cost.CostCalculator
import com.sumuptool.core.util.token.HeuristicTokenEstimator
import com.sumuptool.core.util.token.TokenEstimator
import com.sumuptool.data.repository.CollectionRepositoryImpl
import com.sumuptool.data.repository.ModelRepositoryImpl
import com.sumuptool.data.repository.PreferencesRepositoryImpl
import com.sumuptool.data.repository.ProviderRepositoryImpl
import com.sumuptool.data.repository.SummaryRepositoryImpl
import com.sumuptool.domain.usecase.ChatUseCase
import com.sumuptool.domain.usecase.CollectionRepository
import com.sumuptool.domain.usecase.ExtractContentUseCase
import com.sumuptool.domain.usecase.ModelRepository
import com.sumuptool.domain.usecase.PreferencesRepository as DomainPreferencesRepository
import com.sumuptool.domain.usecase.ProviderRepository
import com.sumuptool.domain.usecase.SettingsUseCase
import com.sumuptool.domain.usecase.SummarizeUseCase
import com.sumuptool.domain.usecase.SummaryRepository
import org.koin.core.module.Module
import org.koin.dsl.module

/**
 * Koin module for the data + domain layers. Wire-up is shared; platform-specific
 * modules add the [SecureStore], [PreferencesRepository] (core), [ResourceFetcher],
 * and [SqlDriver] bindings.
 */
public fun sharedDomainModule(
    tokenEstimator: TokenEstimator,
    costCalculator: CostCalculator,
    clientFactory: (String, String) -> LlmClient = LlmClientFactory::create
): Module = module {
    single<TokenEstimator> { tokenEstimator }
    single<CostCalculator> { costCalculator }
    single<DispatcherProvider> { DefaultDispatcherProvider() }

    // Use cases
    factory { ChatUseCase(clientFactory, get(), get()) }
    factory { SettingsUseCase(get()) }
    factory { SummarizeUseCase(get(), get(), TextChunker(maxTokensPerChunk = 4000, tokenEstimator = get()), get(), get(), get(), clientFactory) }
    factory { ExtractContentUseCase(get(), get()) }

    // Repositories
    single<ProviderRepository> { ProviderRepositoryImpl(get(), get()) }
    single<ModelRepository> { ModelRepositoryImpl(get()) }
    single<SummaryRepository> { SummaryRepositoryImpl(get()) }
    single<CollectionRepository> { CollectionRepositoryImpl(get()) }
    single<DomainPreferencesRepository> { PreferencesRepositoryImpl(get()) }
}