package com.sumuptool.core.database.models

import kotlinx.datetime.Clock

/** Public entity used in repositories. Mirrors the `providers` row. */
public data class ProviderEntity(
    val id: String,
    val name: String,
    val baseUrl: String,
    val enabled: Boolean,
    val defaultModel: String?,
    val temperature: Double,
    val maxTokens: Int,
    val systemPrompt: String?,
    val isFavorite: Boolean,
    val position: Int,
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val updatedAt: Long = Clock.System.now().toEpochMilliseconds(),
    val notes: String? = null
)

public data class ModelEntity(
    val id: String,
    val providerId: String,
    val displayName: String?,
    val isFavorite: Boolean,
    val lastUsedAt: Long?,
    val contextWindow: Int,
    val pricingInput: Double?,
    val pricingOutput: Double?
)

public data class SummaryEntity(
    val id: String,
    val title: String,
    val inputKind: String,
    val sourceUrl: String?,
    val rawText: String?,
    val cleanedText: String?,
    val summaryText: String,
    val summaryType: String,
    val template: String?,
    val providerId: String,
    val modelId: String,
    val inputTokens: Int,
    val outputTokens: Int,
    val costUsd: Double,
    val durationMs: Int,
    val isFavorite: Boolean,
    val isPinned: Boolean,
    val isArchived: Boolean,
    val collectionId: String?,
    val tags: String?,
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val updatedAt: Long = Clock.System.now().toEpochMilliseconds(),
    val notes: String? = null
)

public data class CollectionEntity(
    val id: String,
    val name: String,
    val description: String?,
    val icon: String?,
    val color: Int?,
    val isSmart: Boolean,
    val smartQuery: String?,
    val parentId: String?,
    val position: Int,
    val createdAt: Long = Clock.System.now().toEpochMilliseconds(),
    val updatedAt: Long = Clock.System.now().toEpochMilliseconds(),
    val notes: String? = null
)

public data class SummaryFtsEntity(
    val summaryId: String,
    val title: String,
    val summary: String,
    val sourceUrl: String,
    val tags: String
)