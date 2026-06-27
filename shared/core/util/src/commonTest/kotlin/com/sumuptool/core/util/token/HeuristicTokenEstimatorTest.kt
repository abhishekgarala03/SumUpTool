package com.sumuptool.core.util.token

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class HeuristicTokenEstimatorTest {

    @Test
    fun emptyStringReturnsZero() {
        val e = HeuristicTokenEstimator()
        assertEquals(0, e.estimateTokens(""))
    }

    @Test
    fun longTextReturnsReasonableEstimate() {
        val e = HeuristicTokenEstimator()
        val text = "x".repeat(400)
        val tokens = e.estimateTokens(text)
        // 400 chars / 4 chars-per-token = 100 tokens
        assertEquals(100, tokens)
    }

    @Test
    fun minimumTokenFloor() {
        val e = HeuristicTokenEstimator(minTokens = 2)
        assertEquals(2, e.estimateTokens("a"))
    }

    @Test
    fun customCharsPerToken() {
        val e = HeuristicTokenEstimator(charsPerToken = 5.0)
        val text = "x".repeat(500)
        assertEquals(100, e.estimateTokens(text))
    }

    @Test
    fun tinyInputsStillProducePositiveTokens() {
        val e = HeuristicTokenEstimator()
        assertTrue(e.estimateTokens("hi") > 0)
    }
}