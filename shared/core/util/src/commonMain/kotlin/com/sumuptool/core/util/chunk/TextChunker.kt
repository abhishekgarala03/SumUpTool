package com.sumuptool.core.util.chunk

/**
 * Splits long text into chunks respecting a soft token limit and sentence boundaries.
 *
 * Implementation:
 *  - Splits into paragraphs, then sentences.
 *  - Greedily packs sentences until soft limit is reached.
 *  - Always emits non-empty chunks; the last chunk can be smaller.
 */
public class TextChunker(
    private val maxTokensPerChunk: Int = 4_000,
    private val tokenEstimator: com.sumuptool.core.util.token.TokenEstimator
) {
    public fun chunk(text: String): List<String> {
        val cleaned = text.trim().replace("\r\n", "\n").replace('\r', '\n')
        if (cleaned.isEmpty()) return emptyList()

        val paragraphs = cleaned.split("\n\n").map { it.trim() }.filter { it.isNotEmpty() }
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var currentTokens = 0

        fun flush() {
            if (current.isNotEmpty()) {
                out += current.toString().trim()
                current.clear()
                currentTokens = 0
            }
        }

        for (para in paragraphs) {
            val sentences = splitSentences(para)
            for (s in sentences) {
                val sTokens = tokenEstimator.estimateTokens(s)
                if (sTokens > maxTokensPerChunk) {
                    flush()
                    out += hardSplit(s, maxTokensPerChunk)
                    continue
                }
                if (currentTokens + sTokens > maxTokensPerChunk) flush()
                if (current.isNotEmpty()) current.append(' ')
                current.append(s)
                currentTokens += sTokens
            }
            if (current.isNotEmpty()) current.append("\n\n")
            currentTokens += 4 // approximate paragraph break cost
        }
        flush()
        return out.filter { it.isNotBlank() }
    }

    private fun splitSentences(text: String): List<String> {
        val pattern = Regex("(?<=[.!?。！？])\\s+")
        return text.split(pattern).map { it.trim() }.filter { it.isNotEmpty() }
    }

    private fun hardSplit(sentence: String, maxTokens: Int): List<String> {
        val words = sentence.split(' ')
        val out = mutableListOf<String>()
        val current = StringBuilder()
        var currentTokens = 0
        for (w in words) {
            val wt = tokenEstimator.estimateTokens(w)
            if (currentTokens + wt > maxTokens) {
                out += current.toString().trim()
                current.clear(); currentTokens = 0
            }
            if (current.isNotEmpty()) current.append(' ')
            current.append(w)
            currentTokens += wt
        }
        if (current.isNotEmpty()) out += current.toString().trim()
        return out
    }
}