package com.sumuptool.android

import android.app.Application
import com.sumuptool.android.di.platformModule
import com.sumuptool.core.database.DriverFactory
import com.sumuptool.core.datastore.AndroidPreferencesRepository
import com.sumuptool.core.datastore.PreferencesRepository as CorePrefs
import com.sumuptool.core.network.PlatformResourceFetcherFactory
import com.sumuptool.core.network.fetcher.ResourceFetcher
import com.sumuptool.core.security.AndroidSecureStore
import com.sumuptool.core.security.SecretVault
import com.sumuptool.core.security.SecureStore
import com.sumuptool.core.util.cost.CostCalculator
import com.sumuptool.core.util.token.HeuristicTokenEstimator
import com.sumuptool.core.util.token.TokenEstimator
import com.sumuptool.data.di.sharedDomainModule
import com.sumuptool.domain.usecase.SummaryRepository
import com.sumuptool.domain.usecase.ProviderRepository
import com.sumuptool.domain.usecase.ModelRepository
import com.sumuptool.domain.usecase.CollectionRepository
import com.sumuptool.domain.usecase.PreferencesRepository as DomainPrefs
import com.sumuptool.feature.providers.ProvidersViewModel
import com.sumuptool.feature.summarize.SummarizeViewModel
import com.sumuptool.feature.history.HistoryViewModel
import com.sumuptool.feature.history.SummaryDetailViewModel
import com.sumuptool.feature.home.HomeViewModel
import com.sumuptool.feature.search.SearchViewModel
import com.sumuptool.feature.collections.CollectionsViewModel
import com.sumuptool.feature.collections.CollectionDetailViewModel
import com.sumuptool.feature.favorites.FavoritesViewModel
import com.sumuptool.feature.settings.SettingsViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.Dispatchers
import org.koin.core.context.startKoin
import org.koin.dsl.module
import org.koin.core.module.dsl.viewModel
import app.cash.sqldelight.db.SqlDriver
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.PreferenceDataStoreFactory

class SumUpApplication : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            modules(
                module {
                    single<SqlDriver> { DriverFactory(this@SumUpApplication).createDriver() }
                    single<com.sumuptool.core.database.SumUpDatabase> {
                        com.sumuptool.core.database.SumUpDatabase(get())
                    }
                    single<com.sumuptool.core.database.SumUpDao> { com.sumuptool.core.database.SumUpDao(get()) }
                },
                module {
                    single<SecureStore> { AndroidSecureStore(this@SumUpApplication) }
                    single<SecretVault> { SecretVault(get()) }
                    single<DataStore<Preferences>> {
                        PreferenceDataStoreFactory.create(
                            scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
                        ) { file(this@SumUpApplication.filesDir, "datastore/preferences.preferences_pb") }
                    }
                    single<CorePrefs> { AndroidPreferencesRepository(get()) }
                    single<ResourceFetcher> { PlatformResourceFetcherFactory().createFetcher() }
                },
                sharedDomainModule(HeuristicTokenEstimator(), CostCalculator(HeuristicTokenEstimator())),
                platformModule,
                module {
                    viewModel { ProvidersViewModel(get(), get()) }
                    viewModel { SummarizeViewModel(get(), get(), get(), get(), get()) }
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

private fun file(parent: java.io.File, name: String): java.io.File =
    java.io.File(parent, name).apply { parentFile?.mkdirs() }