package com.sumuptool.domain.usecase

import com.sumuptool.core.common.dispatcher.DispatcherProvider
import com.sumuptool.core.common.result.AppError
import com.sumuptool.core.common.result.Result
import com.sumuptool.core.common.result.Result.Companion.map
import com.sumuptool.core.network.llm.ChatMessage
import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.llm.StreamEvent
import com.sumuptool.core.util.chunk.TextChunker
import com.sumuptool.core.util.cost.CostCalculator
import com.sumuptool.core.util.token.TokenEstimator
import com.sumuptool.domain.model.Source
import com.sumuptool.domain.model.SummarizeProgress
import com.sumuptool.domain.model.SummarizeRequest
import com.sumuptool.domain.model.Summary
import com.sumuptool.domain.model.SummaryType
import com.sumuptool.domain.prompt.PromptTemplates
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onEach
import kotlinx.datetime.Clock
import kotlin.time.Duration
import kotlin.time.measureTime

/**
 * The headline use case — orchestrates the entire pipeline:
 *
 * 1. Extract text from the [Source] (URL → fetch + clean, text → trim)
 * 2. Chunk if oversized
 * 3. Per-chunk: build a chunk-level prompt and call the LLM
 * 4. Merge chunk summaries into one final summary
 * 5. Return the final [Summary]
 *
 * Emits [SummarizeProgress] events for UI feedback.
 */
public class SummarizeUseCase(
    private val extractContent: ExtractContentUseCase,
    private val chatUseCase: ChatUseCase,
    private val chunker: TextChunker,
    private val tokenEstimator: TokenEstimator,
    private val costCalculator: CostCalculator,
    private val dispatchers: DispatcherProvider,
    private val clientFactory: (String, String) -> LlmClient,
    private val now: () -> Long = { Clock.System.now().toEpochMilliseconds() }
) {

    public sealed interface Event {
        public data class Progress(val progress: SummarizeProgress) : Event
        public data class Chunk(val index: Int, val total: Int, val chunk: String) : Event
        public data class Finished(val summary: Summary) : Event
        public data class Failed(val error: AppError) : Event
    }

    public operator fun invoke(
        request: SummarizeRequest,
        baseUrl: String,
        apiKey: String,
        streaming: Boolean = true
    ): Flow<Event> = flow {
        val started = now()

        // 1. Extract
        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.FETCHING, 0.05f)))
        val extracted = extractContent(request.source)
        if (extracted is Result.Failure) {
            emit(Event.Failed(extracted.error)); return@flow
        }
        val content = (extracted as Result.Success).value

        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.CLEANING, 0.15f)))
        val cleaned = content.text.trim()
        if (cleaned.isEmpty() && content.note != null) {
            emit(Event.Failed(AppError.Validation(content.note))); return@flow
        }
        if (cleaned.isEmpty()) {
            emit(Event.Failed(AppError.Validation("No content to summarize."))); return@flow
        }

        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.CHUNKING, 0.25f)))
        val chunks = chunker.chunk(cleaned)
        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.SUMMARIZING, 0.35f)))

        val chunkSummaries = mutableListOf<String>()
        chunks.forEachIndexed { index, chunk ->
            emit(Event.Chunk(index, chunks.size, chunk))
            val chunkPrompt = PromptTemplates.userPrompt(chunk, request.summaryType)
            val chunkSystem = PromptTemplates.systemPrompt(request.summaryType) +
                    "\n\n" + PromptTemplates.chunkInstructions(request.summaryType, index + 1, chunks.size)
            val r = chatUseCase.complete(
                baseUrl = baseUrl, apiKey = apiKey,
                model = request.modelId, systemPrompt = chunkSystem, userPrompt = chunkPrompt,
                temperature = request.temperature, maxTokens = request.maxTokens
            )
            when (r) {
                is Result.Success -> chunkSummaries += r.value.choices.firstOrNull()?.message?.content
                    ?: ""
                is Result.Failure -> {
                    emit(Event.Failed(r.error)); return@flow
                }
            }
        }

        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.MERGING, 0.85f)))
        val finalText: String = if (chunkSummaries.size == 1) {
            chunkSummaries.first()
        } else {
            val merged = mergeChunkSummaries(baseUrl, apiKey, request, chunkSummaries)
            when (merged) {
                is Result.Success -> merged.value
                is Result.Failure -> { emit(Event.Failed(merged.error)); return@flow }
            }
        }

        val inputTokens = tokenEstimator.estimateTokens(cleaned)
        val outputTokens = tokenEstimator.estimateTokens(finalText)
        val cost = costCalculator.estimateCost(request.modelId, cleaned, outputTokens)
        val duration = (now() - started).toInt()

        val summary = Summary(
            id = generateId(),
            title = request.title ?: defaultTitle(request, content.url),
            inputKind = request.source.kind,
            sourceUrl = request.source.displayUrl,
            rawText = if (cleaned.length > 10_000) cleaned.take(10_000) + "…" else cleaned,
            cleanedText = cleaned,
            summaryText = finalText,
            summaryType = request.summaryType,
            template = request.template,
            providerId = request.providerId,
            modelId = request.modelId,
            inputTokens = inputTokens,
            outputTokens = outputTokens,
            costUsd = cost,
            durationMs = duration,
            isFavorite = false,
            isPinned = false,
            isArchived = false,
            collectionId = request.collectionId,
            tags = request.tags,
            createdAt = now(),
            updatedAt = now()
        )
        emit(Event.Progress(SummarizeProgress(SummarizeProgress.Phase.DONE, 1.0f)))
        emit(Event.Finished(summary))
    }.flowOn(dispatchers.default)

    private suspend fun mergeChunkSummaries(
        baseUrl: String,
        apiKey: String,
        request: SummarizeRequest,
        chunkSummaries: List<String>
    ): Result<String> {
        val mergedUser = buildString {
            appendLine("Combine the following chunk summaries into one coherent final summary.")
            appendLine()
            chunkSummaries.forEachIndexed { i, s ->
                appendLine("--- Chunk ${i + 1} ---")
                appendLine(s)
                appendLine()
            }
        }
        val sys = PromptTemplates.systemPrompt(request.summaryType) + "\n\n" +
                PromptTemplates.mergeInstructions(request.summaryType)
        return chatUseCase.complete(
            baseUrl = baseUrl, apiKey = apiKey,
            model = request.modelId, systemPrompt = sys,
            userPrompt = mergedUser,
            temperature = request.temperature, maxTokens = request.maxTokens
        ).map { it.choices.firstOrNull()?.message?.content ?: "" }
    }

    private fun defaultTitle(request: SummarizeRequest, url: String?): String {
        val u = request.source.displayUrl ?: url
        return when (val src = request.source) {
            is Source.Url -> u?.substringAfter("://")?.substringBefore('?')?.trim('/')?.replace('/', ' ')
                ?.replace('-', ' ')?.takeIf { it.isNotBlank() } ?: "Untitled"
            is Source.Text -> src.text.lineSequence().firstOrNull()?.take(80)?.ifBlank { "Notes" } ?: "Notes"
            is Source.Clipboard -> "Clipboard — ${src.text.take(40)}"
        }
    }

    private fun generateId(): String {
        // Cheap unique-enough id; swap for kotlinx-uuid in production if needed.
        return now().toString(36) + "-" + (0..Int.MAX_VALUE).random().toString(36)
    }
}