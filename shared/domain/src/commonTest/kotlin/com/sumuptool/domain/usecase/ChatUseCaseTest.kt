package com.sumuptool.domain.usecase

import com.sumuptool.core.util.token.HeuristicTokenEstimator
import kotlin.test.Test
import kotlin.test.assertEquals

class ChatUseCaseTokenEstimateTest {

    @Test
    fun estimatesCombinedTokens() {
        val estimator = HeuristicTokenEstimator()
        val useCase = ChatUseCase(
            clientFactory = { _, _ -> throw IllegalStateException("not used") },
            tokenEstimator = estimator,
            costCalculator = com.sumuptool.core.util.cost.CostCalculator(estimator)
        )
        val sys = "x".repeat(40)  // 10 tokens
        val user = "y".repeat(120) // 30 tokens
        assertEquals(40, useCase.estimateInputTokens(sys, user))
    }
}