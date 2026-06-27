package com.sumuptool.data.repository

import com.sumuptool.core.database.SumUpDao
import com.sumuptool.core.database.models.CollectionEntity
import com.sumuptool.core.database.models.ModelEntity
import com.sumuptool.core.database.models.SummaryEntity
import com.sumuptool.core.datastore.PreferencesRepository as CorePrefs
import com.sumuptool.domain.model.SummaryCollection as DomainCollection
import com.sumuptool.core.common.InputKind
import com.sumuptool.domain.model.ModelInfo
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.model.SummaryType
import com.sumuptool.domain.usecase.CollectionRepository
import com.sumuptool.domain.usecase.ModelRepository
import com.sumuptool.domain.usecase.PreferencesRepository
import com.sumuptool.domain.usecase.SummaryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// =============== Provider ===============
// (defined in ProviderRepositoryImpl.kt)

// =============== Models ===============
public class ModelRepositoryImpl(private val dao: SumUpDao) : ModelRepository {
    override fun observe(providerId: String): Flow<List<ModelInfo>> =
        dao.observeModels(providerId).map { list -> list.map { it.toDomain() } }

    override suspend fun upsert(model: ModelInfo) = dao.upsertModel(model.toEntity())

    override suspend fun setFavorite(id: String, providerId: String, fav: Boolean) =
        dao.setModelFavorite(id, providerId, fav)

    override suspend fun touch(id: String, providerId: String) = dao.touchModel(id, providerId)
}

internal fun ModelEntity.toDomain(): ModelInfo = ModelInfo(
    id = id, providerId = providerId, displayName = displayName,
    isFavorite = isFavorite, contextWindow = contextWindow,
    pricingInput = pricingInput, pricingOutput = pricingOutput, lastUsedAt = lastUsedAt
)
internal fun ModelInfo.toEntity(): ModelEntity = ModelEntity(
    id = id, providerId = providerId, displayName = displayName,
    isFavorite = isFavorite, contextWindow = contextWindow,
    pricingInput = pricingInput, pricingOutput = pricingOutput, lastUsedAt = lastUsedAt
)

// =============== Summaries ===============
public class SummaryRepositoryImpl(private val dao: SumUpDao) : SummaryRepository {
    override fun observeAll(): Flow<List<Summary>> =
        dao.observeSummaries().map { list -> list.map { it.toDomain() } }
    override fun observeFavorites(): Flow<List<Summary>> =
        dao.observeFavorites().map { list -> list.map { it.toDomain() } }
    override fun observePinned(): Flow<List<Summary>> =
        dao.observePinned().map { list -> list.map { it.toDomain() } }
    override fun observeCollection(id: String): Flow<List<Summary>> =
        dao.observeCollectionSummaries(id).map { list -> list.map { it.toDomain() } }

    override suspend fun get(id: String): Summary? = dao.summaryById(id)?.toDomain()
    override suspend fun upsert(s: Summary) = dao.upsertSummary(s.toEntity())
    override suspend fun delete(id: String) = dao.deleteSummary(id)
    override suspend fun setFavorite(id: String, fav: Boolean) = dao.setSummaryFavorite(id, fav)
    override suspend fun setPinned(id: String, pinned: Boolean) = dao.setSummaryPinned(id, pinned)

    override suspend fun search(query: String): List<Summary> =
        dao.searchSummaries(query).map { it.toDomain() }
    override suspend fun fullTextSearch(query: String): List<Summary> =
        dao.ftsSearch(query).map { it.toDomain() }
}

internal fun SummaryEntity.toDomain(): Summary = Summary(
    id = id, title = title, inputKind = InputKind.fromId(inputKind),
    sourceUrl = sourceUrl, rawText = rawText, cleanedText = cleanedText,
    summaryText = summaryText, summaryType = SummaryType.fromId(summaryType),
    template = template, providerId = providerId, modelId = modelId,
    inputTokens = inputTokens.toInt(), outputTokens = outputTokens.toInt(),
    costUsd = costUsd, durationMs = durationMs.toInt(),
    isFavorite = isFavorite, isPinned = isPinned, isArchived = isArchived,
    collectionId = collectionId, tags = tags?.split(',')?.map { it.trim() }?.filter { it.isNotEmpty() } ?: emptyList(),
    createdAt = createdAt, updatedAt = updatedAt
)

internal fun Summary.toEntity(): SummaryEntity = SummaryEntity(
    id = id, title = title, inputKind = inputKind.id,
    sourceUrl = sourceUrl, rawText = rawText, cleanedText = cleanedText,
    summaryText = summaryText, summaryType = summaryType.id,
    template = template, providerId = providerId, modelId = modelId,
    inputTokens = inputTokens, outputTokens = outputTokens,
    costUsd = costUsd, durationMs = durationMs,
    isFavorite = isFavorite, isPinned = isPinned, isArchived = isArchived,
    collectionId = collectionId, tags = tags.joinToString(","),
    createdAt = createdAt, updatedAt = updatedAt
)

// =============== Collections ===============
public class CollectionRepositoryImpl(private val dao: SumUpDao) : CollectionRepository {
    override fun observe(): Flow<List<DomainCollection>> =
        dao.observeCollections().map { list -> list.map { it.toDomain() } }

    override suspend fun upsert(c: DomainCollection) = dao.upsertCollection(c.toEntity())

    override suspend fun delete(id: String) = dao.deleteCollection(id)
}

internal fun CollectionEntity.toDomain(): DomainCollection = DomainCollection(
    id = id, name = name, description = description, icon = icon,
    color = color?.toInt(), isSmart = isSmart, smartQuery = smartQuery,
    parentId = parentId, position = position, createdAt = createdAt, updatedAt = updatedAt
)

internal fun DomainCollection.toEntity(): CollectionEntity = CollectionEntity(
    id = id, name = name, description = description, icon = icon,
    color = color, isSmart = isSmart, smartQuery = smartQuery,
    parentId = parentId, position = position, createdAt = createdAt, updatedAt = updatedAt
)

// =============== Preferences ===============
private const val KEY_LAST_PROVIDER = "last_provider_id"
private const val KEY_LAST_MODEL_PREFIX = "last_model_for_"
private const val KEY_DEFAULT_TYPE = "default_summary_type"
private const val KEY_STREAMING = "streaming_enabled"
private const val KEY_THEME = "theme"
private const val KEY_FONT_SCALE = "font_scale"
private const val KEY_ANALYTICS = "analytics_enabled"

public class PreferencesRepositoryImpl(private val prefs: CorePrefs) : PreferencesRepository {
    override suspend fun lastProviderId(): String? = prefs.getString(KEY_LAST_PROVIDER)
    override suspend fun lastModelId(providerId: String): String? =
        prefs.getString(KEY_LAST_MODEL_PREFIX + providerId)

    override suspend fun setLastProviderId(id: String) { prefs.putString(KEY_LAST_PROVIDER, id) }
    override suspend fun setLastModelId(providerId: String, model: String) {
        prefs.putString(KEY_LAST_MODEL_PREFIX + providerId, model)
    }

    override suspend fun defaultSummaryType(): SummaryType =
        prefs.getString(KEY_DEFAULT_TYPE)?.let { SummaryType.fromId(it) } ?: SummaryType.NORMAL

    override suspend fun setDefaultSummaryType(t: SummaryType) {
        prefs.putString(KEY_DEFAULT_TYPE, t.id)
    }

    override suspend fun streamingEnabled(): Boolean = prefs.getBoolean(KEY_STREAMING, true)
    override suspend fun setStreamingEnabled(enabled: Boolean) {
        prefs.putBoolean(KEY_STREAMING, enabled)
    }

    override fun observeStreamingEnabled(): Flow<Boolean> =
        prefs.observeBoolean(KEY_STREAMING, true)

    override fun observeDefaultSummaryType(): Flow<SummaryType> =
        prefs.observeString(KEY_DEFAULT_TYPE, SummaryType.NORMAL.id)
            .map { it?.let { id -> SummaryType.fromId(id) } ?: SummaryType.NORMAL }

    override fun observeTheme(): Flow<String> = prefs.observeString(KEY_THEME, "system").map { it ?: "system" }
    override fun observeFontScale(): Flow<Float> = prefs.observeString(KEY_FONT_SCALE, "1.0").map { it?.toFloatOrNull() ?: 1.0f }
    override fun observeAnalyticsEnabled(): Flow<Boolean> = prefs.observeBoolean(KEY_ANALYTICS, false)

    override suspend fun setTheme(theme: String) { prefs.putString(KEY_THEME, theme) }
    override suspend fun setFontScale(scale: Float) { prefs.putString(KEY_FONT_SCALE, scale.toString()) }
    override suspend fun setAnalyticsEnabled(enabled: Boolean) { prefs.putBoolean(KEY_ANALYTICS, enabled) }
}