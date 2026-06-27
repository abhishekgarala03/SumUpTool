package com.sumuptool.core.database

import app.cash.sqldelight.coroutines.asFlow
import com.sumuptool.core.database.models.CollectionEntity
import com.sumuptool.core.database.models.ModelEntity
import com.sumuptool.core.database.models.ProviderEntity
import com.sumuptool.core.database.models.SummaryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock

/**
 * Thin DAO over the generated SQLDelight database.
 *
 * Methods return [Flow]s for reactive UI and suspend functions for one-shot ops.
 */
public class SumUpDao(private val db: SumUpDatabase) {

    // ---------- Providers ----------
    public fun observeProviders(): Flow<List<ProviderEntity>> =
        db.sumUpQueriesQueries.selectAllProviders().mapToProviderList()

    public fun observeEnabledProviders(): Flow<List<ProviderEntity>> =
        db.providerQueriesQueries.selectEnabledProvidersOrdered().mapToProviderList()

    public suspend fun upsertProvider(p: ProviderEntity) {
        db.sumUpQueriesQueries.upsertProvider(
            id = p.id,
            name = p.name,
            base_url = p.baseUrl,
            enabled = if (p.enabled) 1L else 0L,
            default_model = p.defaultModel,
            temperature = p.temperature,
            max_tokens = p.maxTokens.toLong(),
            system_prompt = p.systemPrompt,
            is_favorite = if (p.isFavorite) 1L else 0L,
            position = p.position.toLong(),
            created_at = p.createdAt,
            updated_at = Clock.System.now().toEpochMilliseconds(),
            notes = p.notes
        )
    }

    public suspend fun deleteProvider(id: String) {
        db.sumUpQueriesQueries.deleteProvider(id)
    }

    public suspend fun setProviderEnabled(id: String, enabled: Boolean) {
        db.sumUpQueriesQueries.setProviderEnabled(if (enabled) 1L else 0L, id)
    }

    public suspend fun providerById(id: String): ProviderEntity? =
        db.providerQueriesQueries.selectProviderById(id).executeAsOneOrNull()?.toEntity()

    // ---------- Models ----------
    public fun observeModels(providerId: String): Flow<List<ModelEntity>> =
        db.sumUpQueriesQueries.selectModelsForProvider(providerId).mapToModelList()

    public suspend fun upsertModel(m: ModelEntity) {
        db.sumUpQueriesQueries.upsertModel(
            id = m.id,
            provider_id = m.providerId,
            display_name = m.displayName,
            is_favorite = if (m.isFavorite) 1L else 0L,
            last_used_at = m.lastUsedAt,
            context_window = m.contextWindow.toLong(),
            pricing_input = m.pricingInput,
            pricing_output = m.pricingOutput
        )
    }

    public suspend fun setModelFavorite(id: String, providerId: String, fav: Boolean) {
        db.sumUpQueriesQueries.setModelFavorite(if (fav) 1L else 0L, id, providerId)
    }

    public suspend fun touchModel(id: String, providerId: String) {
        db.sumUpQueriesQueries.touchModel(Clock.System.now().toEpochMilliseconds(), id, providerId)
    }

    // ---------- Summaries ----------
    public fun observeSummaries(): Flow<List<SummaryEntity>> =
        db.sumUpQueriesQueries.selectAllSummaries().mapToSummaryList()

    public fun observeFavorites(): Flow<List<SummaryEntity>> =
        db.sumUpQueriesQueries.selectFavorites().mapToSummaryList()

    public fun observePinned(): Flow<List<SummaryEntity>> =
        db.sumUpQueriesQueries.selectPinned().mapToSummaryList()

    public fun observeCollectionSummaries(collectionId: String): Flow<List<SummaryEntity>> =
        db.sumUpQueriesQueries.selectCollectionSummaries(collectionId).mapToSummaryList()

    public suspend fun upsertSummary(s: SummaryEntity) {
        db.sumUpQueriesQueries.upsertSummary(
            id = s.id,
            title = s.title,
            input_kind = s.inputKind,
            source_url = s.sourceUrl,
            raw_text = s.rawText,
            cleaned_text = s.cleanedText,
            summary_text = s.summaryText,
            summary_type = s.summaryType,
            template = s.template,
            provider_id = s.providerId,
            model_id = s.modelId,
            input_tokens = s.inputTokens.toLong(),
            output_tokens = s.outputTokens.toLong(),
            cost_usd = s.costUsd,
            duration_ms = s.durationMs.toLong(),
            is_favorite = if (s.isFavorite) 1L else 0L,
            is_pinned = if (s.isPinned) 1L else 0L,
            is_archived = if (s.isArchived) 1L else 0L,
            collection_id = s.collectionId,
            tags = s.tags,
            created_at = s.createdAt,
            updated_at = Clock.System.now().toEpochMilliseconds()
        )
        /*
        db.summaryFtsQueries.upsertFts(
            summary_id = s.id,
            title = s.title,
            summary = s.summaryText,
            source_url = s.sourceUrl ?: "",
            tags = s.tags ?: ""
        )
        */
    }

    public suspend fun deleteSummary(id: String) {
        db.sumUpQueriesQueries.deleteSummary(id)
        // db.summaryFtsQueries.deleteFts(id)
    }

    public suspend fun setSummaryFavorite(id: String, fav: Boolean) {
        db.sumUpQueriesQueries.setSummaryFavorite(if (fav) 1L else 0L, id)
    }

    public suspend fun setSummaryPinned(id: String, pinned: Boolean) {
        db.sumUpQueriesQueries.setSummaryPinned(if (pinned) 1L else 0L, id)
    }

    public suspend fun summaryById(id: String): SummaryEntity? =
        db.sumUpQueriesQueries.summaryById(id).executeAsOneOrNull()?.toEntity()

    public suspend fun searchSummaries(query: String): List<SummaryEntity> =
        db.sumUpQueriesQueries.searchByTitle("%$query%").executeAsList().map { it.toEntity() }

    public suspend fun ftsSearch(query: String): List<SummaryEntity> = emptyList()
    /*
        db.summaryFtsQueries.searchFts("$query*").executeAsList().mapNotNull {
            db.sumUpQueriesQueries.summaryById(it.summary_id).executeAsOneOrNull()?.toEntity()
        }
    */

    // ---------- Collections ----------
    public fun observeCollections(): Flow<List<CollectionEntity>> =
        db.sumUpQueriesQueries.selectAllCollections().mapToCollectionList()

    public suspend fun upsertCollection(c: CollectionEntity) {
        db.sumUpQueriesQueries.upsertCollection(
            id = c.id,
            name = c.name,
            description = c.description,
            icon = c.icon,
            color = c.color?.toLong(),
            is_smart = if (c.isSmart) 1L else 0L,
            smart_query = c.smartQuery,
            parent_id = c.parentId,
            position = c.position.toLong(),
            created_at = c.createdAt,
            updated_at = Clock.System.now().toEpochMilliseconds()
        )
    }

    public suspend fun deleteCollection(id: String) {
        db.sumUpQueriesQueries.deleteCollection(id)
    }

    // ---------- Settings KV ----------
    public suspend fun putSetting(key: String, value: String?) {
        db.sumUpQueriesQueries.putSetting(key, value)
    }

    public suspend fun getSetting(key: String): String? =
        db.sumUpQueriesQueries.getSetting(key).executeAsOneOrNull()?.value_
}