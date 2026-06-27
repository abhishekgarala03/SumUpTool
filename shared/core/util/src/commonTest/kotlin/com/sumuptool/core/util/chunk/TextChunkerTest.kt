package com.sumuptool.core.util.chunk

import com.sumuptool.core.util.token.HeuristicTokenEstimator
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TextChunkerTest {

    private val chunker = TextChunker(maxTokensPerChunk = 100, tokenEstimator = HeuristicTokenEstimator())

    @Test
    fun emptyInputReturnsEmptyList() {
        assertEquals(emptyList(), chunker.chunk(""))
    }

    @Test
    fun shortInputProducesSingleChunk() {
        val out = chunker.chunk("Hello world. This is a test.")
        assertEquals(1, out.size)
        assertTrue(out.first().contains("Hello"))
    }

    @Test
    fun longInputSplitsIntoMultipleChunks() {
        val paragraphs = (1..50).joinToString("\n\n") { i ->
            "Paragraph $i. " + "Sentence. ".repeat(30)
        }
        val out = chunker.chunk(paragraphs)
        assertTrue(out.size > 1, "Expected multiple chunks, got ${out.size}")
    }

    @Test
    fun preservesContentSemantics() {
        val text = "First sentence. Second sentence. Third sentence.\n\nFourth sentence."
        val out = chunker.chunk(text)
        val joined = out.joinToString(" ")
        assertTrue(joined.contains("First"))
        assertTrue(joined.contains("Fourth"))
    }
}