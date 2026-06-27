package com.sumuptool.domain.model

import com.sumuptool.core.common.InputKind

/**
 * Top-level domain types used by both UI and data layers.
 *
 * Keeping these distinct from SQLDelight / DTO types lets us evolve persistence
 * without churning UI code.
 */

public data class Provider(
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
    val notes: String? = null
)

public data class ProviderConfig(
    val provider: Provider,
    val apiKey: String
)

public data class ModelInfo(
    val id: String,
    val providerId: String,
    val displayName: String?,
    val isFavorite: Boolean,
    val contextWindow: Int,
    val pricingInput: Double?,
    val pricingOutput: Double?,
    val lastUsedAt: Long?
)

public enum class SummaryType(val id: String, val label: String) {
    SHORT("short", "Short"),
    NORMAL("normal", "Normal"),
    DETAILED("detailed", "Detailed"),
    EXECUTIVE("executive", "Executive"),
    BULLETS("bullets", "Bullets"),
    ELI5("eli5", "ELI5"),
    TECHNICAL("technical", "Technical"),
    RESEARCH("research", "Research"),
    STUDY("study", "Study Notes"),
    MEETING("meeting", "Meeting Notes"),
    ACTIONS("actions", "Action Items"),
    TIMELINE("timeline", "Timeline"),
    PROS_CONS("pros_cons", "Pros & Cons"),
    FAQ("faq", "FAQ"),
    HIGHLIGHTS("highlights", "Highlights"),
    TWEET("tweet", "Tweet"),
    BLOG("blog", "Blog"),
    MARKDOWN("markdown", "Markdown"),
    JSON("json", "JSON");

    public companion object {
        public fun fromId(id: String): SummaryType =
            entries.firstOrNull { it.id == id } ?: NORMAL
    }
}

public data class Summary(
    val id: String,
    val title: String,
    val inputKind: InputKind,
    val sourceUrl: String?,
    val rawText: String?,
    val cleanedText: String?,
    val summaryText: String,
    val summaryType: SummaryType,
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
    val tags: List<String>,
    val createdAt: Long,
    val updatedAt: Long
)

public data class SummaryCollection(
    val id: String,
    val name: String,
    val description: String?,
    val icon: String?,
    val color: Int?,
    val isSmart: Boolean,
    val smartQuery: String?,
    val parentId: String?,
    val position: Int,
    val createdAt: Long,
    val updatedAt: Long
)

public data class SummarizeRequest(
    val source: Source,
    val summaryType: SummaryType,
    val template: String? = null,
    val providerId: String,
    val modelId: String,
    val temperature: Double = 0.3,
    val maxTokens: Int = 2048,
    val collectionId: String? = null,
    val tags: List<String> = emptyList(),
    val title: String? = null
)

public sealed interface Source {
    public val displayUrl: String?
    public val kind: InputKind
    public data class Url(override val displayUrl: String) : Source { override val kind = com.sumuptool.core.util.url.UrlClassifier.classify(displayUrl) }
    public data class Text(val text: String) : Source { override val displayUrl: String? = null; override val kind = InputKind.MANUAL }
    public data class Clipboard(val text: String) : Source { override val displayUrl: String? = null; override val kind = InputKind.CLIPBOARD }
}

public data class SummarizeProgress(
    val phase: Phase,
    val percent: Float,
    val message: String? = null
) {
    public enum class Phase { FETCHING, EXTRACTING, CLEANING, CHUNKING, SUMMARIZING, MERGING, DONE }
}