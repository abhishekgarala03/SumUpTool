package com.sumuptool.domain.usecase

import com.sumuptool.core.common.result.AppError
import com.sumuptool.core.common.result.Result
import com.sumuptool.core.network.llm.LlmClient
import com.sumuptool.core.network.llm.ChatMessage
import com.sumuptool.core.network.llm.ChatRequest
import com.sumuptool.core.network.llm.ChatResponse
import com.sumuptool.core.network.llm.StreamEvent
import com.sumuptool.core.util.cost.CostCalculator
import com.sumuptool.core.util.token.TokenEstimator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

/**
 * Issues a single chat completion. Pure delegation to the LLM client; the
 * real orchestration lives in [SummarizeUseCase] (chunking, merging, retries).
 */
public class ChatUseCase(
    private val clientFactory: (String, String) -> LlmClient,
    private val tokenEstimator: TokenEstimator,
    private val costCalculator: CostCalculator
) {
    public suspend fun complete(
        baseUrl: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.3,
        maxTokens: Int = 2048
    ): Result<ChatResponse> {
        val client = clientFactory(baseUrl, apiKey)
        val req = ChatRequest(
            model = model,
            messages = listOf(ChatMessage.system(systemPrompt), ChatMessage.user(userPrompt)),
            temperature = temperature,
            maxTokens = maxTokens,
            stream = false
        )
        return client.chat(req).also { client.close() }
    }

    public fun stream(
        baseUrl: String,
        apiKey: String,
        model: String,
        systemPrompt: String,
        userPrompt: String,
        temperature: Double = 0.3,
        maxTokens: Int = 2048
    ): Flow<StreamEvent> = flow {
        val client = clientFactory(baseUrl, apiKey)
        try {
            val req = ChatRequest(
                model = model,
                messages = listOf(ChatMessage.system(systemPrompt), ChatMessage.user(userPrompt)),
                temperature = temperature,
                maxTokens = maxTokens,
                stream = true
            )
            client.streamChat(req).collect { emit(it) }
        } catch (t: Throwable) {
            emit(StreamEvent.Error(AppError.from(t).message))
        } finally {
            client.close()
        }
    }

    public fun estimateInputTokens(systemPrompt: String, userPrompt: String): Int =
        tokenEstimator.estimateTokens(systemPrompt) + tokenEstimator.estimateTokens(userPrompt)

    public fun estimateCost(model: String, systemPrompt: String, userPrompt: String, expectedOutput: Int): Double =
        costCalculator.estimateCost(model, systemPrompt + userPrompt, expectedOutput)
}