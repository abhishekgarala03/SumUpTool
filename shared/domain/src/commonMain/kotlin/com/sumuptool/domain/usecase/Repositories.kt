package com.sumuptool.domain.usecase

import com.sumuptool.domain.model.Provider
import com.sumuptool.domain.model.ProviderConfig
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.model.SummaryCollection
import com.sumuptool.domain.model.SummaryType
import kotlinx.coroutines.flow.Flow

/**
 * Lightweight repository contracts — actual implementations live in the data layer.
 * Keeping these as interfaces in domain layer enforces dependency inversion.
 */

public interface ProviderRepository {
    public fun observe(): Flow<List<Provider>>
    public suspend fun get(id: String): Provider?
    public suspend fun upsert(provider: Provider)
    public suspend fun delete(id: String)
    public suspend fun setEnabled(id: String, enabled: Boolean)
    public suspend fun getConfig(id: String): ProviderConfig?
    public suspend fun setApiKey(providerId: String, key: String)
}

public interface ModelRepository {
    public fun observe(providerId: String): Flow<List<com.sumuptool.domain.model.ModelInfo>>
    public suspend fun upsert(model: com.sumuptool.domain.model.ModelInfo)
    public suspend fun setFavorite(id: String, providerId: String, fav: Boolean)
    public suspend fun touch(id: String, providerId: String)
}

public interface SummaryRepository {
    public fun observeAll(): Flow<List<Summary>>
    public fun observeFavorites(): Flow<List<Summary>>
    public fun observePinned(): Flow<List<Summary>>
    public fun observeCollection(id: String): Flow<List<Summary>>
    public suspend fun get(id: String): Summary?
    public suspend fun upsert(s: Summary)
    public suspend fun delete(id: String)
    public suspend fun setFavorite(id: String, fav: Boolean)
    public suspend fun setPinned(id: String, pinned: Boolean)
    public suspend fun search(query: String): List<Summary>
    public suspend fun fullTextSearch(query: String): List<Summary>
}

public interface CollectionRepository {
    public fun observe(): Flow<List<SummaryCollection>>
    public suspend fun upsert(c: SummaryCollection)
    public suspend fun delete(id: String)
}

public interface PreferencesRepository {
    public suspend fun lastProviderId(): String?
    public suspend fun lastModelId(providerId: String): String?
    public suspend fun setLastProviderId(id: String)
    public suspend fun setLastModelId(providerId: String, model: String)
    public suspend fun defaultSummaryType(): SummaryType
    public suspend fun setDefaultSummaryType(t: SummaryType)
    public suspend fun streamingEnabled(): Boolean
    public suspend fun setStreamingEnabled(enabled: Boolean)

    public fun observeStreamingEnabled(): Flow<Boolean>
    public fun observeDefaultSummaryType(): Flow<SummaryType>
    public fun observeTheme(): Flow<String>
    public fun observeFontScale(): Flow<Float>
    public fun observeAnalyticsEnabled(): Flow<Boolean>

    public suspend fun setTheme(theme: String)
    public suspend fun setFontScale(scale: Float)
    public suspend fun setAnalyticsEnabled(enabled: Boolean)
}