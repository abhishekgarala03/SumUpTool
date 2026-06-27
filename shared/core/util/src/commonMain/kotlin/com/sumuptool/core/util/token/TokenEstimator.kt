package com.sumuptool.core.util.token

/**
 * Lightweight, language-agnostic token estimator.
 *
 * Uses the widely accepted heuristic that ~4 English characters ≈ 1 token.
 * Better than nothing for cost estimation; for billing-critical code,
 * plug a proper BPE tokenizer in via [TokenEstimator].
 */
public interface TokenEstimator {
    public fun estimateTokens(text: String): Int
}

public class HeuristicTokenEstimator(
    private val charsPerToken: Double = 4.0,
    private val minTokens: Int = 1
) : TokenEstimator {
    override fun estimateTokens(text: String): Int {
        if (text.isEmpty()) return 0
        val raw = (text.length / charsPerToken).toInt()
        return raw.coerceAtLeast(minTokens)
    }
}