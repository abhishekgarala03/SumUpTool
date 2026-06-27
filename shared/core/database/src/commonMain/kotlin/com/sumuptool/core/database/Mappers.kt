package com.sumuptool.core.database

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.sumuptool.core.database.models.CollectionEntity
import com.sumuptool.core.database.models.ModelEntity
import com.sumuptool.core.database.models.ProviderEntity
import com.sumuptool.core.database.models.SummaryEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Maps generated SQLDelight rows to public entity models.
 */
public fun Providers.toEntity(): ProviderEntity = ProviderEntity(
    id = id, name = name, baseUrl = base_url, enabled = enabled == 1L,
    defaultModel = default_model, temperature = temperature, maxTokens = max_tokens.toInt(),
    systemPrompt = system_prompt, isFavorite = is_favorite == 1L, position = position.toInt(),
    createdAt = created_at, updatedAt = updated_at, notes = notes
)

public fun Models.toEntity(): ModelEntity = ModelEntity(
    id = id, providerId = provider_id, displayName = display_name,
    isFavorite = is_favorite == 1L, lastUsedAt = last_used_at,
    contextWindow = context_window.toInt(), pricingInput = pricing_input, pricingOutput = pricing_output
)

public fun Summaries.toEntity(): SummaryEntity = SummaryEntity(
    id = id, title = title, inputKind = input_kind, sourceUrl = source_url,
    rawText = raw_text, cleanedText = cleaned_text, summaryText = summary_text,
    summaryType = summary_type, template = template, providerId = provider_id, modelId = model_id,
    inputTokens = input_tokens.toInt(), outputTokens = output_tokens.toInt(),
    costUsd = cost_usd, durationMs = duration_ms.toInt(),
    isFavorite = is_favorite == 1L, isPinned = is_pinned == 1L, isArchived = is_archived == 1L,
    collectionId = collection_id, tags = tags, createdAt = created_at, updatedAt = updated_at,
    notes = notes
)

public fun Collections.toEntity(): CollectionEntity = CollectionEntity(
    id = id, name = name, description = description, icon = icon,
    color = color?.toInt(), isSmart = is_smart == 1L, smartQuery = smart_query,
    parentId = parent_id, position = position.toInt(), createdAt = created_at, updatedAt = updated_at,
    notes = notes
)

internal fun app.cash.sqldelight.Query<Providers>.mapToProviderList(): Flow<List<ProviderEntity>> =
    asFlow().mapToList(kotlinx.coroutines.Dispatchers.Default).map { list -> list.map { it.toEntity() } }

internal fun app.cash.sqldelight.Query<Models>.mapToModelList(): Flow<List<ModelEntity>> =
    asFlow().mapToList(kotlinx.coroutines.Dispatchers.Default).map { list -> list.map { it.toEntity() } }

internal fun app.cash.sqldelight.Query<Summaries>.mapToSummaryList(): Flow<List<SummaryEntity>> =
    asFlow().mapToList(kotlinx.coroutines.Dispatchers.Default).map { list -> list.map { it.toEntity() } }

internal fun app.cash.sqldelight.Query<Collections>.mapToCollectionList(): Flow<List<CollectionEntity>> =
    asFlow().mapToList(kotlinx.coroutines.Dispatchers.Default).map { list -> list.map { it.toEntity() } }