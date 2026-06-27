package com.sumuptool.core.util.cost

import com.sumuptool.core.util.token.TokenEstimator

/**
 * Models the price of tokens for a given model.
 * Both [inputPricePer1k] and [outputPricePer1k] are in USD.
 */
public data class ModelPricing(
    val modelId: String,
    val inputPricePer1k: Double,
    val outputPricePer1k: Double
)

/**
 * Rough cost calculator. Returns the cost in USD.
 * Pricing table can be extended at runtime by the user.
 */
public class CostCalculator(
    private val tokenEstimator: TokenEstimator,
    private val pricingTable: Map<String, ModelPricing> = emptyMap(),
    private val defaultInputPricePer1k: Double = 0.01,
    private val defaultOutputPricePer1k: Double = 0.03
) {
    public fun estimateCost(modelId: String, inputText: String, expectedOutputTokens: Int): Double {
        val inputTokens = tokenEstimator.estimateTokens(inputText)
        val pricing = pricingTable[modelId]
        val inputRate = pricing?.inputPricePer1k ?: defaultInputPricePer1k
        val outputRate = pricing?.outputPricePer1k ?: defaultOutputPricePer1k
        return (inputTokens / 1000.0) * inputRate + (expectedOutputTokens / 1000.0) * outputRate
    }
}