package com.sumuptool.iosbridge

import androidx.compose.ui.window.ComposeUIViewController
import com.sumuptool.core.database.DriverFactory
import com.sumuptool.core.database.SumUpDao
import com.sumuptool.core.database.SumUpDatabase
import com.sumuptool.core.datastore.IosPreferencesRepository
import com.sumuptool.core.network.PlatformResourceFetcherFactory
import com.sumuptool.core.network.fetcher.ResourceFetcher
import com.sumuptool.core.security.IosSecureStore
import com.sumuptool.core.security.SecretVault
import com.sumuptool.core.security.SecureStore
import com.sumuptool.core.util.cost.CostCalculator
import com.sumuptool.core.util.token.HeuristicTokenEstimator
import com.sumuptool.data.di.sharedDomainModule
import com.sumuptool.feature.collections.CollectionDetailViewModel
import com.sumuptool.feature.collections.CollectionsViewModel
import com.sumuptool.feature.favorites.FavoritesViewModel
import com.sumuptool.feature.history.HistoryViewModel
import com.sumuptool.feature.history.SummaryDetailViewModel
import com.sumuptool.feature.home.HomeViewModel
import com.sumuptool.feature.providers.ProvidersViewModel
import com.sumuptool.feature.search.SearchViewModel
import com.sumuptool.feature.settings.SettingsViewModel
import com.sumuptool.feature.summarize.SummarizeViewModel
import com.sumuptool.core.designsystem.theme.SumUpTheme
import com.sumuptool.navigation.SumUpNavHost
import com.sumuptool.core.datastore.PreferencesRepository as CorePrefs
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.viewmodel.dsl.viewModel
import platform.UIKit.UIViewController

/**
 * iOS-only bootstrap glue. Called from `SumUpApp.init()`.
 */
public object SharedBootstrap {
    public fun startKoin() {
        if (GlobalContext.getOrNull() != null) return
        startKoin {
            modules(
                module {
                    single { DriverFactory().createDriver() }
                    single { SumUpDatabase(get()) }
                    single { SumUpDao(get()) }
                },
                module {
                    single<SecureStore> { IosSecureStore() }
                    single { SecretVault(get()) }
                    single<CorePrefs> { IosPreferencesRepository() }
                    single<ResourceFetcher> { PlatformResourceFetcherFactory().createFetcher() }
                },
                sharedDomainModule(HeuristicTokenEstimator(), CostCalculator(HeuristicTokenEstimator())),
                module {
                    viewModel { ProvidersViewModel(get(), get(), get()) }
                    viewModel { SummarizeViewModel(get(), get(), get(), get(), get(), get()) }
                    viewModel { HistoryViewModel(get()) }
                    viewModel { SummaryDetailViewModel(get()) }
                    viewModel { HomeViewModel(get(), get()) }
                    viewModel { SearchViewModel(get()) }
                    viewModel { CollectionsViewModel(get(), get()) }
                    viewModel { CollectionDetailViewModel(get()) }
                    viewModel { FavoritesViewModel(get()) }
                    viewModel { SettingsViewModel(get(), get()) }
                }
            )
        }
    }
}

public fun MainViewController(): UIViewController = ComposeUIViewController {
    SumUpTheme {
        SumUpNavHost()
    }
}